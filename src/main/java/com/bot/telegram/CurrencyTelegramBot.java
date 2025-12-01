package com.bot.telegram;

import com.bot.config.AppConfig;
import com.bot.model.Bank;
import com.bot.model.CurrencyCode;
import com.bot.model.NotificationStatus;
import com.bot.model.UserSettings;
import com.bot.rate.RateFormatter;
import com.bot.rate.RateService;
import com.bot.store.UserSettingsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.bot.telegram.MenuText.*;

public class CurrencyTelegramBot extends TelegramLongPollingBot {
    private static final Logger log = LoggerFactory.getLogger(CurrencyTelegramBot.class);

    private final AppConfig cfg;
    private final UserSettingsRepository store;
    private final RateService rates;
    private final Map<Long, UserSession> sessions = new HashMap<>();

    public CurrencyTelegramBot(AppConfig cfg, UserSettingsRepository store, RateService rates) {
        this.cfg = cfg;
        this.store = store;
        this.rates = rates;
    }

    @Override
    public String getBotUsername() {
        return cfg.botUsername();
    }

    @Override
    public String getBotToken() {
        return cfg.botToken();
    }

    private UserSession session(Long chatId) {
        return sessions.computeIfAbsent(chatId, id -> new UserSession());
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) return;

        String text = update.getMessage().getText();
        Long chatId = update.getMessage().getChatId();
        String username = Optional.ofNullable(update.getMessage().getFrom().getUserName()).orElse("user");

        UserSettings user = store.load(chatId).orElseGet(() -> defaults(chatId, username));
        store.save(user);

        UserSession ss = session(chatId);

        if (START_BUTTON.equalsIgnoreCase(text)) {
            ss.setState(State.MAIN_MENU);
            send(chatId, WELCOME, KeyboardFactory.mainKeyboard());
            return;
        }

        switch (ss.getState()) {
            case START -> {
                ss.setState(State.START);
                send(chatId, APP_TITLE, KeyboardFactory.startKeyboard());
            }
            case MAIN_MENU -> handleMainMenu(chatId, text, user, ss);
            case SETTINGS -> handleSettings(chatId, text, user, ss);
            case SETTINGS_SCALE -> handleScale(chatId, text, user, ss);
            case SETTINGS_BANK -> handleBank(chatId, text, user, ss);
            case SETTINGS_CURRENCY -> handleCurrency(chatId, text, user, ss);
            case SETTINGS_NOTIFY_TIME -> handleNotify(chatId, text, user, ss);
        }
    }

    private UserSettings defaults(long chatId, String username) {
        Bank bank = Bank.valueOf(cfg.defaultBank());

        EnumSet<CurrencyCode> cur = Stream.of(cfg.defaultCurrencies().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toUpperCase)
                .map(CurrencyCode::valueOf)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(CurrencyCode.class)));

        return UserSettings.defaults(
                chatId,
                username,
                bank,
                cur,
                cfg.defaultScale(),
                cfg.defaultNotifyHour(),
                NotificationStatus.valueOf(cfg.defaultNotifyStatus())
        );
    }

    private void handleMainMenu(Long chatId, String text, UserSettings u, UserSession ss) {
        if (MAIN_GET_INFO.equals(text)) {
            sendInfo(chatId, u);
        } else if (MAIN_SETTINGS.equals(text)) {
            ss.setState(State.SETTINGS);
            send(chatId, SETTINGS_TITLE, KeyboardFactory.settingsKeyboard());
        } else {
            send(chatId, WELCOME, KeyboardFactory.mainKeyboard());
        }
    }

    private void handleSettings(Long chatId, String text, UserSettings u, UserSession ss) {
        switch (text) {
            case SCALE -> {
                ss.setState(State.SETTINGS_SCALE);
                send(chatId, SCALE, KeyboardFactory.scaleKeyboard(u));
            }
            case BANK -> {
                ss.setState(State.SETTINGS_BANK);
                send(chatId, BANK, KeyboardFactory.bankKeyboard(u));
            }
            case CURRENCY -> {
                ss.setState(State.SETTINGS_CURRENCY);
                send(chatId, CURRENCY, KeyboardFactory.currencyKeyboard(u));
            }
            case NOTIFY_TIME -> {
                ss.setState(State.SETTINGS_NOTIFY_TIME);
                send(chatId, NOTIFY_TIME, KeyboardFactory.notifyKeyboard(u));
            }
            case BACK -> {
                ss.setState(State.MAIN_MENU);
                send(chatId, WELCOME, KeyboardFactory.mainKeyboard());
            }
            default -> send(chatId, SETTINGS_TITLE, KeyboardFactory.settingsKeyboard());
        }
    }

    private void handleScale(Long chatId, String text, UserSettings u, UserSession ss) {
        if (BACK.equals(text)) {
            ss.setState(State.SETTINGS);
            send(chatId, SETTINGS_TITLE, KeyboardFactory.settingsKeyboard());
            return;
        }
        try {
            int val = Integer.parseInt(text.replace("✅", " ").trim());
            if (val == 2 || val == 3 || val == 4) {
                u.setScale(val);
                store.save(u);
            } else {
                log.warn("Unsupported scale '{}' for chat {}", val, chatId);
            }
        } catch (NumberFormatException nfe) {
            log.warn("Failed to parse scale from text '{}' for chat {}", text, chatId);
        }
        send(chatId, SCALE, KeyboardFactory.scaleKeyboard(u));
    }

    private void handleBank(Long chatId, String text, UserSettings u, UserSession ss) {
        if (BACK.equals(text)) {
            ss.setState(State.SETTINGS);
            send(chatId, SETTINGS_TITLE, KeyboardFactory.settingsKeyboard());
            return;
        }
        String normalized = text.replace("✅", " ").trim().toUpperCase();
        try {
            u.setBank(Bank.valueOf(normalized));
            store.save(u);
        } catch (IllegalArgumentException iae) {
            log.warn("Unknown bank '{}' for chat {}", normalized, chatId);
        }
        send(chatId, BANK, KeyboardFactory.bankKeyboard(u));
    }

    private void handleCurrency(Long chatId, String text, UserSettings u, UserSession ss) {
        if (BACK.equals(text)) {
            ss.setState(State.SETTINGS);
            send(chatId, SETTINGS_TITLE, KeyboardFactory.settingsKeyboard());
            return;
        }
        String normalized = text.replace("✅", " ").trim().toUpperCase();
        try {
            CurrencyCode code = CurrencyCode.valueOf(normalized);
            EnumSet<CurrencyCode> set = EnumSet.copyOf(u.getCurrencies());
            if (set.contains(code)) set.remove(code); else set.add(code);
            u.setCurrencies(set);
            store.save(u);
        } catch (IllegalArgumentException iae) {
            log.warn("Unknown currency '{}' for chat {}", normalized, chatId);
        }
        send(chatId, CURRENCY, KeyboardFactory.currencyKeyboard(u));
    }

    private void handleNotify(Long chatId, String text, UserSettings u, UserSession ss) {
        if (BACK.equals(text)) {
            ss.setState(State.SETTINGS);
            send(chatId, SETTINGS_TITLE, KeyboardFactory.settingsKeyboard());
            return;
        }
        String normalized = text.replace("✅", " ").trim();
        if (DISABLE_NOTIF.equals(normalized)) {
            u.setNotificationStatus(NotificationStatus.DISABLED);
            store.save(u);
        } else if (normalized.matches("\\d{1,2}:00")) {
            try {
                int hour = Integer.parseInt(normalized.split(":")[0]);
                if (hour < 0 || hour > 23) {
                    log.warn("Invalid hour '{}' for chat {}", hour, chatId);
                } else {
                    u.setNotifyHour(hour);
                    u.setNotificationStatus(NotificationStatus.ENABLED);
                    store.save(u);
                }
            } catch (NumberFormatException nfe) {
                log.warn("Failed to parse hour from '{}', chat {}", normalized, chatId);
            }
        } else {
            log.warn("Unknown notify command '{}', chat {}", normalized, chatId);
        }
        send(chatId, NOTIFY_TIME, KeyboardFactory.notifyKeyboard(u));
    }

    private void sendInfo(Long chatId, UserSettings u) {
        Map<CurrencyCode, BigDecimal> all = rates.getRates(u.getBank());

        Map<CurrencyCode, BigDecimal> filtered = u.getCurrencies().stream()
                .collect(Collectors.toMap(
                        c -> c,
                        all::get,
                        (a, b) -> a,
                        () -> new EnumMap<>(CurrencyCode.class)
                ));

        String body = filtered.isEmpty()
                ? "(Не вибрано жодної валюти)"
                : RateFormatter.format(filtered, u.getScale());

        send(chatId, "Банк: " + u.getBank() + "\n" + body, KeyboardFactory.mainKeyboard());
    }

    public void send(Long chatId, String text, ReplyKeyboard kb) {
        try {
            execute(SendMessage.builder()
                    .chatId(chatId.toString())
                    .text(text)
                    .replyMarkup(kb)
                    .build());
        } catch (TelegramApiException e) {
            log.error("Failed to send message to chat {}: {}", chatId, e.getMessage(), e);
        }
    }
}
