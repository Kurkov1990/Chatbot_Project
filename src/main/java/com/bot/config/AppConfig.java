package com.bot.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public record AppConfig(String botUsername, String botToken, String defaultBank, String defaultCurrencies,
                        int defaultScale, int defaultNotifyHour, String defaultNotifyStatus, String dbUrl,
                        String dbUser, String dbPassword, String dbSchema) {

    public static AppConfig load(String file) throws IOException {
        Properties p = new Properties();
        Path path = Path.of(file);
        if (Files.exists(path)) try (FileInputStream in = new FileInputStream(file)) {
            p.load(in);
        }
        p.putAll(System.getenv());
        String username = val(p, "BOT_USERNAME", "CurrencyRatesUA_Bot");
        String token = val(p, "BOT_TOKEN", "8452694612:AAH_1PRgfUj7vSKp9pQhrmEdkBfwmnP29h0");
        String bank = val(p, "DEFAULT_BANK", "PRIVAT");
        String cur = val(p, "DEFAULT_CURRENCIES", "USD,EUR");
        int scale = Integer.parseInt(val(p, "DEFAULT_SCALE", "2"));
        int hour = Integer.parseInt(val(p, "DEFAULT_NOTIFY_HOUR", "9"));
        String status = val(p, "DEFAULT_NOTIFY_STATUS", "ENABLED");
        String url = val(p, "DB_URL", "jdbc:postgresql://localhost:5432/currencybot");
        String user = val(p, "DB_USER", "postgres");
        String pwd = val(p, "DB_PASSWORD", "123456");
        String sch = val(p, "DB_SCHEMA", "public");
        return new AppConfig(username, token, bank, cur, scale, hour, status, url, user, pwd, sch);
    }

    private static String val(Properties p, String key, String def) {
        String v = p.getProperty(key);
        if (v == null) v = System.getenv(key);
        return v != null ? v.trim() : def;
    }
}
