CREATE TABLE subscriptions (
    id            BIGSERIAL PRIMARY KEY,
    user_id       BIGINT       NOT NULL,
    service_name  VARCHAR(255) NOT NULL,
    tariff_name   VARCHAR(255) NOT NULL,
    price         NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    start_date    TIMESTAMP WITH TIME ZONE NOT NULL,
    end_date      TIMESTAMP WITH TIME ZONE NOT NULL,
    status        VARCHAR(32)  NOT NULL,
    CONSTRAINT subscriptions_status_check
        CHECK (status IN ('ACTIVE', 'PAUSED', 'CANCELED', 'EXPIRED')),
    CONSTRAINT subscriptions_dates_check
        CHECK (end_date > start_date)
);

CREATE INDEX idx_subscriptions_user_id      ON subscriptions (user_id);
CREATE INDEX idx_subscriptions_service_name ON subscriptions (service_name);
CREATE INDEX idx_subscriptions_status       ON subscriptions (status);
CREATE INDEX idx_subscriptions_end_date     ON subscriptions (end_date);
