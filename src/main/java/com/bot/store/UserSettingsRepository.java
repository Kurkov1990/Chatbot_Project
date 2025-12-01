package com.bot.store;

import com.bot.model.UserSettings;

import java.util.List;
import java.util.Optional;

public interface UserSettingsRepository {
    void save(UserSettings u);

    Optional<UserSettings> load(long chatId);

    List<UserSettings> loadAll();
}
