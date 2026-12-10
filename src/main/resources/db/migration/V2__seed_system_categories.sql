-- SYSTEM INCOME CATEGORIES

INSERT INTO categories (user_id, category_name, type)
VALUES
    (NULL, 'Salary', 'INCOME'),
    (NULL, 'Freelance', 'INCOME'),
    (NULL, 'Investment Income', 'INCOME'),
    (NULL, 'Other Income', 'INCOME');

-- SYSTEM EXPENSE CATEGORIES

INSERT INTO categories (user_id, category_name, type)
VALUES
    (NULL, 'Housing', 'EXPENSE'),
    (NULL, 'Groceries', 'EXPENSE'),
    (NULL, 'Transportation', 'EXPENSE'),
    (NULL, 'Utilities', 'EXPENSE'),
    (NULL, 'Healthcare', 'EXPENSE'),
    (NULL, 'Education', 'EXPENSE'),
    (NULL, 'Entertainment', 'EXPENSE'),
    (NULL, 'Shopping', 'EXPENSE'),
    (NULL, 'Personal Care', 'EXPENSE'),
    (NULL, 'Travel','EXPENSE'),
    (NULL, 'Debt Payment', 'EXPENSE'),
    (NULL, 'Other Expenses', 'EXPENSE');