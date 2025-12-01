CREATE TABLE IF NOT EXISTS user_settings
(
    chat_id       BIGINT PRIMARY KEY,
    username      TEXT,
    bank          TEXT NOT NULL,
    currencies    TEXT,
    scale         INT  NOT NULL,
    notify_hour   INT  NOT NULL,
    notify_status TEXT NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_user_notify ON user_settings (notify_status, notify_hour);
