package com.bot.schedule;

import com.bot.model.CurrencyCode;
import com.bot.model.NotificationStatus;
import com.bot.model.UserSettings;
import com.bot.rate.RateFormatter;
import com.bot.rate.RateService;
import com.bot.store.UserSettingsRepository;
import com.bot.telegram.CurrencyTelegramBot;
import com.bot.util.KyTime;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static com.bot.rate.RateFormatter.format;

public class NotificationService {
    private final UserSettingsRepository store;
    private final RateService rates;
    private final CurrencyTelegramBot bot;
    private final ScheduledExecutorService exec = Executors.newSingleThreadScheduledExecutor();

    public NotificationService(UserSettingsRepository store, RateService rates, CurrencyTelegramBot bot) {
        this.store = store;
        this.rates = rates;
        this.bot = bot;
    }

    public void start() {
        exec.scheduleAtFixedRate(this::tick, 0, 1, TimeUnit.MINUTES);
    }

    private void tick() {
        if (!KyTime.isTopOfHour()) return;
        int hour = KyTime.hour();

        for (UserSettings u : store.loadAll()) {
            if (u.getNotificationStatus() == NotificationStatus.ENABLED && u.getNotifyHour() == hour) {
                Map<CurrencyCode, BigDecimal> all = rates.getRates(u.getBank());

                Map<CurrencyCode, BigDecimal> filtered = new EnumMap<>(CurrencyCode.class);
                for (CurrencyCode c : u.getCurrencies()) {
                    filtered.put(c, all.get(c));
                }

                String body = filtered.isEmpty()
                        ? "(Не вибрано жодної валюти)"
                        : format(filtered, u.getScale());

                bot.send(u.getChatId(), "(Розсилка) Банк: " + u.getBank() + "\n" + body, null);
            }
        }
    }

}
