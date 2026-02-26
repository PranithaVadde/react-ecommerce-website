-- PostgreSQL schema for ecommerce application

CREATE TABLE account (
    account_id       SERIAL PRIMARY KEY,
    account_name     VARCHAR(255),
    account_password VARCHAR(255),
    account_is_seller INT DEFAULT 0,
    account_is_admin  INT DEFAULT 0,
    account_image     BYTEA,
    account_address   VARCHAR(255),
    account_first_name VARCHAR(255),
    account_last_name  VARCHAR(255),
    account_email      VARCHAR(255),
    account_phone      VARCHAR(10)
);

CREATE TABLE category (
    category_id              SERIAL PRIMARY KEY,
    category_name            VARCHAR(255),
    category_number_product  INT DEFAULT 0
);

CREATE TABLE product (
    product_id          SERIAL PRIMARY KEY,
    product_name        VARCHAR(255),
    product_image       BYTEA,
    product_price       FLOAT,
    product_description VARCHAR(3000),
    fk_category_id      INT REFERENCES category(category_id),
    fk_account_id       INT REFERENCES account(account_id),
    product_is_deleted  BOOLEAN DEFAULT false,
    product_amount      INT DEFAULT 0
);

CREATE TABLE "order" (
    order_id       SERIAL PRIMARY KEY,
    fk_account_id  INT REFERENCES account(account_id),
    order_total    FLOAT,
    order_date     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Note: order_detail_id added so SELECT * column indices 3,4,5 map correctly
-- to fk_product_id, product_quantity, product_price in the DAO layer
CREATE TABLE order_detail (
    order_detail_id  SERIAL PRIMARY KEY,
    fk_order_id      INT REFERENCES "order"(order_id),
    fk_product_id    INT REFERENCES product(product_id),
    product_quantity INT,
    product_price    FLOAT
);
