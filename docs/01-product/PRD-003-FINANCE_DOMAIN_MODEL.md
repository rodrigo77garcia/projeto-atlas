# PRD-003 - Finance Domain Model

## 1. Purpose

This document defines the conceptual product model for the Atlas Finance domain.

Its purpose is to establish the core financial concepts, entities, relationships, business rules, MVP boundaries, and decision-support goals before any technical implementation begins.

This document does not define APIs, database schemas, JPA mappings, SQL scripts, backend classes, or infrastructure details.

## 2. Domain Overview

The Finance domain is responsible for organizing the user's financial information and transforming it into useful understanding.

In the MVP, this domain must help users record income and expenses, classify financial activity, understand account balances, and review basic monthly results. Its primary role is not bookkeeping completeness. Its primary role is decision support.

The Finance domain must remain simple enough for ride-hailing drivers to use consistently, while being general enough to evolve later for independent professionals, MEIs, and small entrepreneurs.

## 3. Core Concepts

| Concept | Definition |
|---|---|
| Financial Category | A classification used to organize income or expense transactions into understandable groups. |
| Financial Account | A place where money is tracked, such as cash, checking account, savings account, credit card, digital wallet, or another financial container. |
| Financial Transaction | A financial event that changes or represents movement in the user's financial records. |
| Transaction Type | The classification that identifies whether a transaction is income, expense, or transfer. |
| Balance | The amount of money available or represented in a financial account after financial movements are considered. |
| Monthly Summary | A period-based view that consolidates income, expenses, balance movement, and net result for a given month. |

## 4. Entities

### FinancialCategory

FinancialCategory represents how the user organizes financial records.

| Field | Description |
|---|---|
| uuid | Public identifier for the category. |
| name | User-facing category name. |
| type | Indicates whether the category is used for income or expenses. |
| description | Optional explanation of the category purpose. |
| active | Indicates whether the category can receive new transactions. |
| createdAt | Date and time when the category was created. |
| updatedAt | Date and time when the category was last updated. |

### FinancialAccount

FinancialAccount represents a financial container where balances are tracked.

| Field | Description |
|---|---|
| uuid | Public identifier for the account. |
| name | User-facing account name. |
| type | Account classification. |
| initialBalance | Balance defined when the account is created. |
| currentBalance | Current account balance after financial movements are considered. |
| active | Indicates whether the account can receive new transactions. |
| createdAt | Date and time when the account was created. |
| updatedAt | Date and time when the account was last updated. |

### FinancialTransaction

FinancialTransaction represents a financial movement or financial record.

| Field | Description |
|---|---|
| uuid | Public identifier for the transaction. |
| account | Account associated with the transaction. |
| category | Category associated with the transaction. |
| type | Indicates whether the transaction is income, expense, or transfer. |
| amount | Positive monetary amount of the transaction. |
| occurredAt | Date and time when the financial event occurred. |
| description | Optional user-facing description. |
| source | Origin of the transaction. |
| createdAt | Date and time when the transaction was created. |
| updatedAt | Date and time when the transaction was last updated. |

## 5. Enums

### CategoryType

| Value | Meaning |
|---|---|
| INCOME | Category used for income records. |
| EXPENSE | Category used for expense records. |

### AccountType

| Value | Meaning |
|---|---|
| CASH | Physical money controlled by the user. |
| CHECKING | Checking or current bank account. |
| SAVINGS | Savings account. |
| CREDIT_CARD | Credit card account or credit-based spending container. |
| DIGITAL_WALLET | Digital wallet or app-based balance. |
| OTHER | Account type not covered by the predefined options. |

### TransactionType

| Value | Meaning |
|---|---|
| INCOME | Money entering the user's financial context. |
| EXPENSE | Money leaving the user's financial context. |
| TRANSFER | Money moved between financial accounts. |

### TransactionSource

| Value | Meaning |
|---|---|
| MANUAL | Transaction created directly by the user. |
| DRIVER | Transaction related to future Driver module activity. |
| RECOVERY | Transaction related to future Recovery module activity. |
| SYSTEM | Transaction generated or suggested by Atlas system behavior. |
| IMPORT | Transaction imported from an external or automated source. |

## 6. Relationships

| Relationship | Description |
|---|---|
| User owns many accounts | Each authenticated user may maintain multiple financial accounts. |
| User owns many categories | Each authenticated user may maintain multiple financial categories. |
| Account has many transactions | Each transaction must be associated with an account. |
| Category has many transactions | Each income or expense transaction must be associated with a category. |
| Transaction may later be linked to Driver module entities | Future Driver module records may generate or reference finance transactions. |

The Finance domain must preserve user ownership across all records. Financial data must not be shared between users unless a future approved product capability explicitly defines a controlled sharing model.

## 7. Business Rules

| Rule | Description |
|---|---|
| Positive amount | Transaction amount must be positive. |
| Income balance effect | Income increases the balance of the associated account. |
| Expense balance effect | Expense decreases the balance of the associated account. |
| Transfer balance effect | Transfer moves money between accounts. |
| Inactive category restriction | Inactive categories cannot receive new transactions. |
| Inactive account restriction | Inactive accounts cannot receive new transactions. |
| User ownership | Transactions must belong to the authenticated user. |
| Future system categories | System categories may exist in the future to support standard classification and decision support. |

These rules define expected product behavior only. Implementation details must be defined in future technical sprints.

## 8. MVP Scope

The MVP Finance scope includes:

| Capability | Product Value |
|---|---|
| Categories | Helps users understand where money comes from and where money goes. |
| Accounts | Gives users a simple structure for tracking balances. |
| Income transactions | Allows users to understand gross earnings. |
| Expense transactions | Allows users to understand cost pressure and spending patterns. |
| Basic monthly summary | Converts financial records into income, expenses, balance view, and net result for a selected month. |

The MVP must prioritize clarity, low-friction usage, and decision support over advanced financial completeness.

## 9. Out of Scope

The following capabilities are outside the Finance MVP scope:

| Capability | Reason |
|---|---|
| Investments | Introduces financial advice complexity outside the MVP decision-support baseline. |
| Credit card invoice closing | Requires statement cycles, payment logic, and reconciliation complexity. |
| Bank reconciliation | Requires external account matching and accounting workflows beyond the MVP. |
| Open Finance | Requires regulated integration maturity and additional governance. |
| PIX | Moves the product toward payment operations rather than decision support. |
| Automatic import | Adds integration complexity before validating manual decision-support value. |
| Multi-currency | Adds complexity that is not required for the initial user segment. |
| Taxes | Requires tax-specific rules and compliance boundaries outside the MVP. |

## 10. Decision Support Goals

The Finance domain must help the user answer practical questions.

| Question | Finance Domain Contribution |
|---|---|
| How much did I earn? | Consolidates income transactions by period. |
| How much did I spend? | Consolidates expense transactions by period and category. |
| How much is left? | Uses account balances and monthly result to show remaining money. |
| Where is my money going? | Groups expenses by category to reveal spending concentration. |
| Am I improving financially? | Compares monthly summaries and helps identify positive or negative trends. |

The domain should always serve the broader Atlas principle that financial records are useful only when they improve understanding and decision-making.

## 11. Future Evolution

The Finance domain is expected to evolve through controlled integration with other Atlas modules.

| Future Area | Expected Evolution |
|---|---|
| Driver module | Driver activity, vehicle costs, platform income, and operational records may be connected to finance transactions. |
| Recovery module | Debt awareness and financial recovery plans may use finance data to prioritize actions and track progress. |
| Intelligence module | AI-assisted insights may analyze patterns, summaries, categories, and financial behavior to provide recommendations. |
| Open Finance | Regulated financial integrations may eventually reduce manual input and improve data completeness when the platform is ready. |

Future evolution must remain aligned with user value, privacy, security, and documented architecture decisions.
