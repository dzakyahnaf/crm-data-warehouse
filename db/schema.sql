-- ============================================================
-- FILE: db/schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS crm_warehouse;
USE crm_warehouse;

-- 1. ACCOUNTS
CREATE TABLE IF NOT EXISTS accounts (
    account_id    VARCHAR(50)  PRIMARY KEY,
    account       VARCHAR(100) NOT NULL,
    sector        VARCHAR(50),
    year_established INT,
    revenue       DECIMAL(15,2),
    employees     INT,
    office_location VARCHAR(100),
    subsidiary_of VARCHAR(100)
);

-- 2. PRODUCTS
CREATE TABLE IF NOT EXISTS products (
    product_id    VARCHAR(50)  PRIMARY KEY,
    product       VARCHAR(100) NOT NULL,
    series        VARCHAR(50),
    sales_price   DECIMAL(10,2)
);

-- 3. SALES TEAMS
CREATE TABLE IF NOT EXISTS sales_teams (
    sales_agent_id VARCHAR(50) PRIMARY KEY,
    sales_agent    VARCHAR(100) NOT NULL,
    manager        VARCHAR(100),
    regional_office VARCHAR(50)
);

-- 4. SALES PIPELINE (OPPORTUNITIES)
CREATE TABLE IF NOT EXISTS sales_pipeline (
    opportunity_id  VARCHAR(50)  PRIMARY KEY,
    sales_agent     VARCHAR(100),
    product_id      VARCHAR(50),
    account_id      VARCHAR(50),
    deal_stage      VARCHAR(50),  -- prospecting, engaging, won, lost
    engage_date     DATE,
    close_date      DATE,
    close_value     DECIMAL(12,2),
    FOREIGN KEY (product_id)  REFERENCES products(product_id),
    FOREIGN KEY (account_id)  REFERENCES accounts(account_id)
);
