-- ============================================================
-- FILE: db/schema.sql
-- CRM Sales Data Warehouse — Schema Definition
-- ============================================================

CREATE DATABASE IF NOT EXISTS crm_warehouse;
USE crm_warehouse;

-- Drop existing tables (in correct order due to FK)
DROP TABLE IF EXISTS sales_pipeline;
DROP TABLE IF EXISTS sales_teams;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS accounts;

-- 1. ACCOUNTS (from accounts.xml)
-- PK = account name (unique company name)
CREATE TABLE accounts (
    account           VARCHAR(100) PRIMARY KEY,
    sector            VARCHAR(50),
    year_established  INT,
    revenue           DECIMAL(15,2),
    employees         INT,
    office_location   VARCHAR(100),
    subsidiary_of     VARCHAR(100)
);

-- 2. PRODUCTS (from products.csv)
-- PK = product name (unique product name)
CREATE TABLE products (
    product       VARCHAR(100) PRIMARY KEY,
    series        VARCHAR(50),
    sales_price   DECIMAL(10,2)
);

-- 3. SALES TEAMS (from sales_teams.xml)
-- PK = sales_agent name (unique agent name)
CREATE TABLE sales_teams (
    sales_agent     VARCHAR(100) PRIMARY KEY,
    manager         VARCHAR(100),
    regional_office VARCHAR(50)
);

-- 4. SALES PIPELINE (from sales_pipeline.csv)
-- PK = opportunity_id
CREATE TABLE sales_pipeline (
    opportunity_id  VARCHAR(50)  PRIMARY KEY,
    sales_agent     VARCHAR(100),
    product         VARCHAR(100),
    account         VARCHAR(100),
    deal_stage      VARCHAR(50),
    engage_date     DATE,
    close_date      DATE,
    close_value     DECIMAL(12,2),
    FOREIGN KEY (sales_agent) REFERENCES sales_teams(sales_agent),
    FOREIGN KEY (product)     REFERENCES products(product),
    FOREIGN KEY (account)     REFERENCES accounts(account)
);
