package com.bot.util;

import java.time.LocalDateTime;
import java.time.ZoneId;

public final class KyTime {
    public static final ZoneId KYIV = ZoneId.of("Europe/Kyiv");

    private KyTime() {
    }

    public static LocalDateTime now() {
        return LocalDateTime.now(KYIV);
    }

    public static boolean isTopOfHour() {
        return now().getMinute() == 0;
    }

    public static int hour() {
        return now().getHour();
    }
}
