CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,

    idempotency_key VARCHAR(100) UNIQUE NOT NULL,
    request_hash VARCHAR(64) NOT NULL,

    payment_id VARCHAR(50) UNIQUE NOT NULL,
    user_id BIGINT NOT NULL,
    booking_id BIGINT NOT NULL,

    amount NUMERIC(12,2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'INR',

    payment_method VARCHAR(30),
    payment_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    transaction_id VARCHAR(100),
    gateway_name VARCHAR(50),
    gateway_order_id VARCHAR(100),
    failure_reason VARCHAR(255),

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    paid_at TIMESTAMP,

    CONSTRAINT chk_payment_amount
        CHECK (amount > 0),

    CONSTRAINT chk_payment_status
        CHECK (payment_status IN (
            'PENDING', 'SUCCESS', 'FAILED', 'REFUNDED'
        )),

    CONSTRAINT chk_payment_method
        CHECK (payment_method IN (
            'UPI', 'CARD', 'NET_BANKING', 'WALLET'
        ))
);

CREATE INDEX idx_payments_user_id
ON payments(user_id);

CREATE INDEX idx_payments_booking_id
ON payments(booking_id);

CREATE INDEX idx_payments_status
ON payments(payment_status);