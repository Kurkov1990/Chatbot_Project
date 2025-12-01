package com.bot;

import com.bot.config.AppConfig;
import com.bot.config.DataSourceFactory;
import com.bot.config.DbMigrator;
import com.bot.rate.RateServiceImpl;
import com.bot.rate.provider.MonoRateProvider;
import com.bot.rate.provider.NbuRateProvider;
import com.bot.rate.provider.PrivatRateProvider;
import com.bot.schedule.NotificationService;
import com.bot.store.PostgresSettingsStore;
import com.bot.store.UserSettingsRepository;
import com.bot.telegram.CurrencyTelegramBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import javax.sql.DataSource;

public class Main {
    public static void main(String[] args) throws Exception {
        AppConfig cfg = AppConfig.load("config.properties");

        DataSource ds = DataSourceFactory.create(cfg.dbUrl(), cfg.dbUser(), cfg.dbPassword());
        DbMigrator.migrate(ds, cfg.dbSchema());
        DbMigrator.setSearchPath(ds, cfg.dbSchema());

        UserSettingsRepository store = new PostgresSettingsStore(ds, cfg.dbSchema());

        var rateService = new RateServiceImpl(new NbuRateProvider(), new PrivatRateProvider(), new MonoRateProvider());
        CurrencyTelegramBot bot = new CurrencyTelegramBot(cfg, store, rateService);

        TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
        api.registerBot(bot);

        new NotificationService(store, rateService, bot).start();
        System.out.println("Bot started: @" + cfg.botUsername());
    }
}

