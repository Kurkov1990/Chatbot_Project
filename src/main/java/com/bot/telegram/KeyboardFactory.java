package com.bot.telegram;

import com.bot.model.Bank;
import com.bot.model.CurrencyCode;
import com.bot.model.NotificationStatus;
import com.bot.model.UserSettings;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.ArrayList;
import java.util.List;

import static com.bot.telegram.MenuText.*;


public class KeyboardFactory {
    public static ReplyKeyboard startKeyboard() {
        ReplyKeyboardMarkup k = new ReplyKeyboardMarkup();
        k.setResizeKeyboard(true);
        KeyboardRow r = new KeyboardRow();
        r.add(new KeyboardButton(START_BUTTON));
        k.setKeyboard(List.of(r));
        return k;
    }

    public static ReplyKeyboard mainKeyboard() {
        ReplyKeyboardMarkup k = new ReplyKeyboardMarkup();
        k.setResizeKeyboard(true);
        KeyboardRow r = new KeyboardRow();
        r.add(new KeyboardButton(MAIN_GET_INFO));
        r.add(new KeyboardButton(MAIN_SETTINGS));
        k.setKeyboard(List.of(r));
        return k;
    }

    public static ReplyKeyboard settingsKeyboard() {
        ReplyKeyboardMarkup k = new ReplyKeyboardMarkup();
        k.setResizeKeyboard(true);
        KeyboardRow r1 = new KeyboardRow();
        r1.add(new KeyboardButton(SCALE));
        r1.add(new KeyboardButton(BANK));
        KeyboardRow r2 = new KeyboardRow();
        r2.add(new KeyboardButton(CURRENCY));
        r2.add(new KeyboardButton(NOTIFY_TIME));
        KeyboardRow r3 = new KeyboardRow();
        r3.add(new KeyboardButton(BACK));
        k.setKeyboard(List.of(r1, r2, r3));
        return k;
    }

    public static ReplyKeyboard scaleKeyboard(UserSettings u) {
        ReplyKeyboardMarkup k = new ReplyKeyboardMarkup();
        k.setResizeKeyboard(true);
        KeyboardRow r1 = new KeyboardRow();
        r1.add(new KeyboardButton(labelScale(2, u.getScale())));
        r1.add(new KeyboardButton(labelScale(3, u.getScale())));
        r1.add(new KeyboardButton(labelScale(4, u.getScale())));
        KeyboardRow r2 = new KeyboardRow();
        r2.add(new KeyboardButton(BACK));
        k.setKeyboard(List.of(r1, r2));
        return k;
    }

    private static String labelScale(int v, int cur) {
        return (v == cur ? "✅ " : "") + v;
    }

    public static ReplyKeyboard bankKeyboard(UserSettings u) {
        ReplyKeyboardMarkup k = new ReplyKeyboardMarkup();
        k.setResizeKeyboard(true);
        KeyboardRow r1 = new KeyboardRow();
        for (Bank b : Bank.values()) {
            boolean on = b == u.getBank();
            r1.add(new KeyboardButton((on ? "✅ " : "") + b.name()));
        }
        KeyboardRow r2 = new KeyboardRow();
        r2.add(new KeyboardButton(BACK));
        k.setKeyboard(List.of(r1, r2));
        return k;
    }

    public static ReplyKeyboard currencyKeyboard(UserSettings u) {
        ReplyKeyboardMarkup k = new ReplyKeyboardMarkup();
        k.setResizeKeyboard(true);
        KeyboardRow r1 = new KeyboardRow();
        for (CurrencyCode c : CurrencyCode.values()) {
            boolean on = u.getCurrencies().contains(c);
            r1.add(new KeyboardButton((on ? "✅ " : "") + c.name()));
        }
        KeyboardRow r2 = new KeyboardRow();
        r2.add(new KeyboardButton(BACK));
        k.setKeyboard(List.of(r1, r2));
        return k;
    }

    public static ReplyKeyboard notifyKeyboard(UserSettings u) {
        ReplyKeyboardMarkup k = new ReplyKeyboardMarkup();
        k.setResizeKeyboard(true);
        List<KeyboardRow> rows = new ArrayList<>();
        KeyboardRow r1 = new KeyboardRow();
        for (int h = 9; h <= 18; h++) {
            if (r1.size() == 4) {
                rows.add(r1);
                r1 = new KeyboardRow();
            }
            boolean on = u.getNotificationStatus() == NotificationStatus.ENABLED && u.getNotifyHour() == h;
            r1.add(new KeyboardButton((on ? "✅ " : "") + h + ":00"));
        }
        rows.add(r1);
        KeyboardRow rx = new KeyboardRow();
        boolean dis = u.getNotificationStatus() == NotificationStatus.DISABLED;
        rx.add(new KeyboardButton((dis ? "✅ " : "") + DISABLE_NOTIF));
        rows.add(rx);
        KeyboardRow back = new KeyboardRow();
        back.add(new KeyboardButton(BACK));
        rows.add(back);
        k.setKeyboard(rows);
        return k;
    }
}
