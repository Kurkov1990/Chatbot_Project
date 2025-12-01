package com.bot.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.EnumSet;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSettings {
    private long chatId;
    private String username;
    private Bank bank;
    private EnumSet<CurrencyCode> currencies;
    private int scale;
    private int notifyHour;
    private NotificationStatus notificationStatus;

    public static UserSettings defaults(
            long chatId,
            String username,
            Bank bank,
            EnumSet<CurrencyCode> currencies,
            int scale,
            int notifyHour,
            NotificationStatus status
    ) {
        return UserSettings.builder()
                .chatId(chatId)
                .username(username)
                .bank(bank)
                .currencies(currencies)
                .scale(scale)
                .notifyHour(notifyHour)
                .notificationStatus(status)
                .build();
    }
}
