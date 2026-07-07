# PRD-002: MVP Scope

## 1. Executive Summary

This document defines the initial MVP scope for Atlas.

The MVP should help ride-hailing drivers organize basic financial information, understand real work results, and receive practical guidance for better financial decisions. It should prioritize clarity, trust, and repeated use over automation depth or broad feature coverage.

The MVP is not intended to be a complete accounting, tax, banking, or debt management product. It is the first validated product step toward a broader financial intelligence platform for independent professionals.

## 2. MVP Objective

The objective of the MVP is to validate whether Atlas can help ride-hailing drivers understand their income, costs, and net results with enough clarity to support better daily and weekly decisions.

The MVP should answer three user questions:

- How much did I really earn after work-related costs?
- Which costs are reducing my result the most?
- What practical action should I consider next?

## 3. Target User

The initial MVP user is a ride-hailing driver who works full-time, part-time, or across multiple platforms such as Uber, 99, or InDrive.

The product should assume that the user may have limited financial organization, inconsistent records, and different levels of comfort with technology. The experience should be simple enough for manual input and review without requiring external integrations in the first release.

## 4. Core User Problems

The MVP should focus on the following problems:

- Drivers often know gross revenue but not real net result.
- Fuel, maintenance, fees, financing, and personal withdrawals may be mixed together.
- Weekly or monthly performance may be hard to understand without organized records.
- Small recurring costs may create waste that is difficult to notice.
- Users may need explanations in plain language, not only numbers and charts.

## 5. In Scope

The MVP includes the following product capabilities:

- User onboarding focused on the driver's work context.
- Manual income registration.
- Manual expense registration.
- Basic expense categorization for ride-hailing work.
- Simple dashboard with income, costs, and estimated net result.
- Period-based review for daily, weekly, and monthly visibility.
- Basic identification of cost pressure or unusual expense concentration.
- Educational explanations for financial concepts used in the product.
- AI-assisted summaries that explain records and suggest review points.
- Clear boundaries stating that Atlas provides guidance, not guaranteed financial outcomes.

## 6. Out of Scope

The MVP excludes the following capabilities:

- Direct bank integrations.
- Direct ride-hailing platform integrations.
- Automated receipt scanning.
- Tax filing or official accounting reports.
- Debt negotiation.
- Credit products, banking products, or investment products.
- Advanced forecasting.
- Multi-business support.
- Full support for non-driver professional categories.
- Production billing or subscription management.

These areas may be reconsidered after the core value proposition is validated.

## 7. Functional Requirements

### FR-001: Driver Profile

The product should allow the user to define basic work context, including whether they drive full-time, part-time, or across multiple platforms.

### FR-002: Income Tracking

The product should allow the user to record income entries with date, amount, source platform, and optional notes.

### FR-003: Expense Tracking

The product should allow the user to record expense entries with date, amount, category, and optional notes.

### FR-004: Financial Summary

The product should calculate and display income, expenses, and estimated net result for selected periods.

### FR-005: Cost Visibility

The product should show expense distribution by category to help users identify where money is going.

### FR-006: Review Guidance

The product should provide simple explanations and review prompts based on the user's recorded data.

### FR-007: AI-Assisted Explanation

The product may use AI to summarize financial records, explain patterns, and suggest points for user review.

AI output must be framed as educational guidance and decision support, not as professional financial advice or guaranteed outcome.

## 8. Non-Functional Requirements

- The product should be usable with manual data input.
- The experience should be understandable for users with low financial literacy.
- Financial calculations should be transparent and explainable.
- Sensitive user data should be handled with privacy and security as core requirements.
- MVP implementation should keep product, domain, application, infrastructure, and AI concerns separated.
- Future integrations should not be assumed as required for MVP usability.

## 9. Data Concepts

The MVP should introduce the following product-level data concepts:

- User.
- Driver profile.
- Platform.
- Income entry.
- Expense entry.
- Expense category.
- Financial period.
- Financial summary.
- AI insight.

These concepts are product analysis material. They should not be treated as approved database schemas or implementation contracts until architecture and data modeling documents are created.

## 10. Success Criteria

The MVP should be considered successful if it demonstrates that users can:

- Complete an initial financial setup.
- Register income and expenses with low friction.
- Understand estimated net result for a selected period.
- Identify at least one relevant cost or waste opportunity.
- Return to the product for repeated financial review.
- Report improved clarity about their financial situation.

## 11. Validation Questions

The MVP should help validate the following questions:

- Do ride-hailing drivers see enough value in manual financial organization?
- Which financial records are easiest and hardest for users to maintain?
- Which expense categories matter most in real driver routines?
- Does a simple net result view improve user understanding?
- Do AI-assisted explanations increase clarity without creating overreliance?
- What must be automated before the product can scale?

## 12. Risks

Key MVP risks include:

- Manual data entry may reduce engagement.
- Users may enter incomplete or inaccurate records.
- Financial explanations may be misunderstood as advice.
- The MVP may become too broad if discovery findings are added without prioritization.
- AI-assisted guidance may introduce trust, accuracy, or compliance concerns if not constrained.
- Drivers across different cities, vehicle types, and work routines may need different assumptions.

## 13. Open Questions

- Which expense categories should be included in the first approved taxonomy?
- Should vehicle financing and personal withdrawals be included in the first release?
- What is the minimum onboarding flow required to create useful summaries?
- Which AI insight types are safe and useful enough for MVP?
- Which metrics should be tracked from the first implementation sprint?

## 14. Related Documents

- `docs/00-context/ATLAS_MANIFEST.md`
- `docs/01-product/PRD-001-PRODUCT_VISION.md`
- `docs/02-architecture/SYSTEM_OVERVIEW.md`
- `docs/08-roadmap/ROADMAP.md`
