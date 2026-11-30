-- =============================================
-- SaveSphere: Initial Database Schema
-- Migration: V1
-- =============================================

-- 1. USERS

CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. CATEGORIES
CREATE TABLE categories(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE, -- NULL = system category
    category_name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL,

    CONSTRAINT chk_category_type
        CHECK (type IN('INCOME', 'EXPENSE'))
);

-- 3. INCOME
CREATE TABLE income(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_id BIGINT REFERENCES categories(id) ON DELETE SET NULL,
    amount NUMERIC(12,2) NOT NULL,
    income_date DATE NOT NULL,
    description VARCHAR(500),

    CONSTRAINT chk_income_amount
        CHECK (amount > 0)
);

-- 4. EXPENSES
CREATE TABLE expenses(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_id BIGINT REFERENCES categories(id) ON DELETE SET NULL,
    amount NUMERIC(12, 2) NOT NULL,
    expense_date DATE NOT NULL,
    description VARCHAR(500) NOT NULL,

    CONSTRAINT chk_expense_amount CHECK (amount >  0)

);

-- 5. BUDGET
CREATE TABLE budgets(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_id BIGINT NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
    amount NUMERIC(12, 2) NOT NULL,
    budget_month DATE NOT NULL,

    CONSTRAINT chk_budget_amount CHECK (amount > 0),
    CONSTRAINT chk_budget_month
        CHECK (EXTRACT(DAY FROM budget_month) = 1),
    CONSTRAINT uq_budget_user_category_month
        UNIQUE(user_id, category_id, budget_month)
);

-- 6. SAVINGS GOALS
CREATE TABLE savings_goals(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    goal_name VARCHAR(150) NOT NULL,
    target_amount NUMERIC(12, 2) NOT NULL,
    deadline DATE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_savings_target CHECK (target_amount > 0)
);

-- 7. SAVINGS CONTRIBUTION
CREATE TABLE savings_contribution(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    goal_id BIGINT NOT NULL REFERENCES savings_goals(id) ON DELETE CASCADE,
    amount NUMERIC(12, 2) NOT NULL,
    contribution_date DATE NOT NULL,
    description VARCHAR(500) NOT NULL,

    CONSTRAINT chk_contribution_amount CHECK (amount > 0)
);

-- =============================================
-- INDEXES
-- =============================================

CREATE INDEX idx_income_user_date
    ON income(user_id, income_date);

CREATE INDEX idx_expenses_user_date
    ON expenses(user_id, expense_date);

CREATE INDEX idx_budget_user_month
    ON budgets(user_id, budget_month);

CREATE INDEX idx_savings_goals_user
    ON savings_goals(user_id);

CREATE INDEX idx_savings_contribution_goals
    ON savings_contribution(goal_id);

-- Prevent duplicate personal categories for the same user
CREATE UNIQUE INDEX uq_personal_category
    ON categories(user_id, LOWER(category_name), type)
    WHERE user_id IS NOT NULL;

-- Prevent duplicate system categories
CREATE UNIQUE INDEX uq_system_category
    ON categories(LOWER(category_name), type)
    WHERE user_id IS NULL;

CREATE INDEX idx_categories_user
    ON categories(user_id);
