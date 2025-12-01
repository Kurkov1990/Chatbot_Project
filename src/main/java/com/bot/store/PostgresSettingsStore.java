package com.bot.store;

import com.bot.model.Bank;
import com.bot.model.CurrencyCode;
import com.bot.model.NotificationStatus;
import com.bot.model.UserSettings;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

public class PostgresSettingsStore implements UserSettingsRepository {
    private final DataSource ds;
    private final String schema;

    public PostgresSettingsStore(DataSource ds, String schema) {
        this.ds = ds;
        this.schema = (schema == null || schema.isBlank()) ? "public" : schema;
    }

    @Override
    public void save(UserSettings u) {
        String sql = "INSERT INTO " + schema + ".user_settings(chat_id,username,bank,currencies,scale,notify_hour,notify_status) " +
                "VALUES (?,?,?,?,?,?,?) " +
                "ON CONFLICT (chat_id) DO UPDATE SET username=EXCLUDED.username, bank=EXCLUDED.bank, currencies=EXCLUDED.currencies, scale=EXCLUDED.scale, notify_hour=EXCLUDED.notify_hour, notify_status=EXCLUDED.notify_status";
        try (var c = ds.getConnection(); var ps = c.prepareStatement(sql)) {
            ps.setLong(1, u.getChatId());
            ps.setString(2, u.getUsername());
            ps.setString(3, u.getBank().name());
            ps.setString(4, toCsv(u.getCurrencies()));
            ps.setInt(5, u.getScale());
            ps.setInt(6, u.getNotifyHour());
            ps.setString(7, u.getNotificationStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("save failed", e);
        }
    }

    @Override
    public Optional<UserSettings> load(long chatId) {
        String sql = "SELECT * FROM " + schema + ".user_settings WHERE chat_id=?";
        try (var c = ds.getConnection(); var ps = c.prepareStatement(sql)) {
            ps.setLong(1, chatId);
            try (var rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("load failed", e);
        }
        return Optional.empty();
    }

    @Override
    public List<UserSettings> loadAll() {
        String sql = "SELECT * FROM " + schema + ".user_settings";
        List<UserSettings> list = new ArrayList<>();
        try (var c = ds.getConnection(); var ps = c.prepareStatement(sql); var rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("loadAll failed", e);
        }
    }

    private static String toCsv(EnumSet<CurrencyCode> set) {
        if (set == null || set.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (CurrencyCode c : set) {
            if (sb.length() > 0) sb.append(',');
            sb.append(c.name());
        }
        return sb.toString();
    }

    private static EnumSet<CurrencyCode> fromCsv(String csv) {
        EnumSet<CurrencyCode> set = EnumSet.noneOf(CurrencyCode.class);
        if (csv == null || csv.isBlank()) return set;
        for (String s : csv.split(",")) {
            s = s.trim();
            if (!s.isEmpty()) set.add(CurrencyCode.valueOf(s));
        }
        return set;
    }

    private static UserSettings map(ResultSet rs) throws SQLException {
        return UserSettings.builder()
                .chatId(rs.getLong("chat_id"))
                .username(rs.getString("username"))
                .bank(Bank.valueOf(rs.getString("bank")))
                .currencies(fromCsv(rs.getString("currencies")))
                .scale(rs.getInt("scale"))
                .notifyHour(rs.getInt("notify_hour"))
                .notificationStatus(NotificationStatus.valueOf(rs.getString("notify_status")))
                .build();
    }
}
