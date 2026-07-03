CREATE TABLE customers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL,
    mobile VARCHAR(20) NOT NULL,
    address VARCHAR(500) NOT NULL,
    city VARCHAR(80) NOT NULL,
    state VARCHAR(80) NOT NULL,
    pin_code VARCHAR(10) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE properties (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES customers(id),
    property_type VARCHAR(40) NOT NULL,
    property_address VARCHAR(700) NOT NULL,
    area NUMERIC(12,2) NOT NULL,
    ownership_type VARCHAR(80) NOT NULL,
    purpose VARCHAR(160) NOT NULL,
    latitude NUMERIC(10,7),
    longitude NUMERIC(10,7)
);

CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    tracking_id VARCHAR(20) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL REFERENCES customers(id),
    property_id BIGINT NOT NULL REFERENCES properties(id),
    payment_mode VARCHAR(40) NOT NULL,
    payment_status VARCHAR(40) NOT NULL,
    report_status VARCHAR(40) NOT NULL,
    current_status VARCHAR(40) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE uploaded_documents (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id),
    file_name VARCHAR(180) NOT NULL,
    original_name VARCHAR(180) NOT NULL,
    cloudinary_url VARCHAR(800) NOT NULL,
    file_type VARCHAR(20) NOT NULL,
    uploaded_at TIMESTAMP NOT NULL
);

CREATE TABLE reports (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE REFERENCES orders(id),
    cloudinary_url VARCHAR(800) NOT NULL,
    remarks VARCHAR(1000),
    locked BOOLEAN NOT NULL DEFAULT TRUE,
    uploaded_at TIMESTAMP NOT NULL
);

CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id),
    razorpay_order_id VARCHAR(120),
    razorpay_payment_id VARCHAR(120),
    amount NUMERIC(12,2) NOT NULL,
    status VARCHAR(40) NOT NULL,
    payment_date TIMESTAMP,
    payment_mode VARCHAR(40) NOT NULL
);

CREATE TABLE status_history (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id),
    status VARCHAR(40) NOT NULL,
    remarks VARCHAR(1000),
    updated_by VARCHAR(120) NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE admin_users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(80) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(40) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE
);

INSERT INTO admin_users (username, password, role, enabled) VALUES ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ROLE_ADMIN', TRUE);
