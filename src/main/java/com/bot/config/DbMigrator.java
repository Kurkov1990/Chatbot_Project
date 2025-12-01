package com.bot.config;

import org.flywaydb.core.Flyway;

import javax.sql.DataSource;

public final class DbMigrator {
    private DbMigrator() {
    }

    public static void migrate(DataSource ds, String schema) {
        Flyway.configure().dataSource(ds).schemas(schema).locations("classpath:db/migration").baselineOnMigrate(true).load().migrate();
    }

    public static void setSearchPath(DataSource ds, String schema) {
        if (schema == null || schema.isBlank()) return;
        try (var c = ds.getConnection(); var st = c.createStatement()) {
            st.execute("SET search_path TO " + schema);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set search_path to " + schema, e);
        }
    }
}
