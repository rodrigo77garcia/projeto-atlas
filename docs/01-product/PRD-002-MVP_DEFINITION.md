# PRD-002 — MVP Definition

## 1. Executive Summary

The Atlas MVP is the first product release designed to help users make better financial decisions from the first day of use.

The MVP is focused on ride-hailing drivers, a user group that frequently works with variable income, recurring operational costs, debt exposure, and limited visibility into real profit. The product will help these users understand their financial situation, identify relevant cost pressure, define simple goals, and receive basic AI-assisted recommendations.

The MVP must remain simple. Its purpose is not to reproduce a traditional financial control application with generic tracking features. Its purpose is to transform financial data into practical decisions that help users act with more clarity.

## 2. Product Objective

The MVP solves the problem of financial decision-making without reliable visibility.

Many independent workers know how much money enters their account, but they do not clearly understand how much remains after work-related costs, debt commitments, personal withdrawals, and recurring obligations. As a result, they often make daily and weekly decisions based on perception rather than data.

The MVP should help the user answer:

- Am I actually making money from my work?
- Which expenses are reducing my result the most?
- Am I moving toward or away from my financial goal?
- What should I review or adjust next?

The product objective is to provide a minimum set of capabilities that converts basic financial records into useful guidance for action.

## 3. Product Philosophy

"Atlas transforms financial data into intelligent decisions."

Atlas does not exist only to register information. Registration is a means, not the product outcome.

The product exists to help users make better financial decisions. Every record, summary, dashboard, goal, category, and AI recommendation must contribute to clearer judgment about money, work, debt, cost, or planning.

If a feature only stores information but does not improve understanding or decision-making, it should be reconsidered.

## 4. Problem Statement

Ride-hailing drivers and independent workers often operate with financial uncertainty.

The main problems are:

- difficulty knowing real profit after work-related costs;
- fragmented or inconsistent financial organization;
- excessive debt or lack of visibility into debt commitments;
- absence of simple planning for weekly and monthly goals;
- decisions made without reliable financial data;
- difficulty separating gross revenue from usable income;
- limited awareness of which costs are harming profitability;
- low confidence when deciding whether to work more, reduce costs, pay debt, or adjust goals.

The MVP must reduce this uncertainty without overwhelming the user with complex financial processes.

## 5. Target Audience

### Initial Audience

The initial audience is ride-hailing drivers.

This includes full-time drivers, part-time drivers, and drivers who work across multiple platforms. These users need practical visibility into revenue, expenses, vehicle-related costs, goals, and financial pressure.

### Future Audience

The future audience includes:

- independent professionals;
- MEIs;
- small entrepreneurs.

The MVP should be specific enough to solve the initial driver's problem, but disciplined enough to support future adaptation to other autonomous work profiles.

## 6. User Needs

The MVP should address the following user needs:

- know net profit, not only gross revenue;
- control work-related expenses;
- understand which categories consume the most money;
- track a simple financial goal;
- identify whether work results are improving or worsening;
- understand debt pressure and repayment priorities at a basic level;
- receive recommendations that explain what deserves attention;
- make daily and weekly decisions with more confidence;
- review financial performance without needing advanced financial knowledge.

## 7. North Star Metric

The official North Star Metric for Atlas is:

"Help users make better financial decisions."

This metric represents the product's core value. Atlas succeeds when users can use their own financial data to make clearer, more responsible, and more useful decisions.

Because this metric is qualitative at its highest level, it should be monitored through observable indicators, including:

- frequency of financial review sessions;
- number of users who calculate monthly profit;
- number of users who create financial goals;
- number of users who create debt plans or debt review actions;
- number of AI recommendations viewed;
- number of AI recommendations accepted or marked as useful;
- user-reported improvement in financial clarity;
- repeated weekly usage after initial setup.

The North Star Metric should guide prioritization. Features that do not contribute to better financial decisions should not be prioritized for the MVP.

## 8. Success Metrics (KPIs)

The MVP should use the following KPIs to evaluate adoption, engagement, and decision support value:

| KPI | Purpose |
|---|---|
| Daily Active Users | Measures daily engagement and whether the product supports frequent financial awareness. |
| Weekly Active Users | Measures recurring usage and whether users return for financial review. |
| Financial records created | Measures whether users are willing to provide the data required for decision support. |
| Monthly profit calculated | Measures whether the product is helping users understand real financial results. |
| Financial goals created | Measures whether users are using Atlas for planning, not only recording. |
| Debt plans created | Measures whether users are addressing debt pressure through structured review. |
| AI recommendations viewed | Measures exposure to decision-support guidance. |
| AI recommendations accepted | Measures perceived usefulness of AI-assisted recommendations. |

These KPIs should be interpreted together. High record creation without profit calculation or recommendation engagement may indicate that the product is behaving like a traditional tracker rather than a decision-support system.

## 9. MVP Scope

The MVP scope is organized using MoSCoW prioritization.

### MUST HAVE

| Feature | Product Value |
|---|---|
| Authentication | Allows users to access their financial context securely and return to their records over time. |
| Profile | Captures basic user context required to personalize summaries and recommendations. |
| Vehicle registration | Connects the user's work reality to vehicle-related costs and profitability analysis. |
| Income records | Allows the product to understand gross revenue and work performance. |
| Expense records | Allows the product to identify cost pressure and calculate net results. |
| Categories | Gives structure to financial data so the user can understand where money is going. |
| Dashboard | Provides a simple view of the user's current financial situation. |
| Financial summary | Converts income and expenses into net result, trends, and period-based understanding. |
| AI with basic recommendations | Transforms financial data into decision-support guidance and next-step suggestions. |

### SHOULD HAVE

| Feature | Product Value |
|---|---|
| Financial planning | Helps users connect current behavior to future financial outcomes. |
| Goals | Gives users a concrete target for income, savings, debt reduction, or cost control. |
| Notifications | Supports consistency when users need reminders to review or update information. |
| Reminders | Reduces forgotten records and encourages regular financial review. |

### COULD HAVE

| Feature | Product Value |
|---|---|
| Gamification | May increase engagement if it supports healthy financial behavior without trivializing the user's situation. |
| Export | May help users use their information outside Atlas when needed. |
| Advanced reports | May provide deeper analysis after the core decision-support value is validated. |

### WON'T HAVE (MVP)

| Feature | Reason |
|---|---|
| Open Finance | Requires integration complexity and regulatory maturity beyond the MVP scope. |
| PIX | Would move the MVP toward payments rather than decision support. |
| Marketplace | Would distract from validating the core financial intelligence proposition. |
| Digital Bank | Atlas is not a banking product in the MVP. |
| Card | Card products are outside the initial decision-support scope. |
| Investments | Investment features introduce complexity and advice risk outside the MVP. |
| Automatic integrations | Manual input is sufficient to validate the core value before integration investment. |

## 10. User Stories

### Authentication

As a ride-hailing driver, I want to create and access my account so that my financial information remains available and protected over time.

### Profile

As a ride-hailing driver, I want to define my basic profile so that Atlas can understand my work context and provide more relevant financial summaries.

### Vehicle Registration

As a ride-hailing driver, I want to register my vehicle so that Atlas can relate my work activity to vehicle-related expenses and profitability.

### Income Records

As a ride-hailing driver, I want to record my income so that I can understand how much money my work generates.

### Expense Records

As a ride-hailing driver, I want to record my expenses so that I can understand which costs reduce my real profit.

### Categories

As a ride-hailing driver, I want my income and expenses organized by category so that I can identify patterns and cost pressure.

### Dashboard

As a ride-hailing driver, I want to see a simple dashboard so that I can quickly understand my current financial situation.

### Financial Summary

As a ride-hailing driver, I want to see a financial summary so that I can compare income, expenses, and net result for a selected period.

### AI With Basic Recommendations

As a ride-hailing driver, I want to receive basic AI recommendations so that I can decide what to review, reduce, adjust, or prioritize next.

## 11. Functional Requirements

The MVP must support the following functional requirements:

| Requirement | Description |
|---|---|
| User account access | The product must allow users to create and access their own financial workspace. |
| Basic profile setup | The product must collect basic information about the user's work profile. |
| Vehicle setup | The product must allow the user to register vehicle information relevant to financial analysis. |
| Income registration | The product must allow users to record income values by date and source. |
| Expense registration | The product must allow users to record expense values by date and category. |
| Category organization | The product must provide categories that make financial records understandable. |
| Dashboard view | The product must show a concise overview of current financial status. |
| Financial summary | The product must calculate and present income, expenses, and estimated net result. |
| Goal support | The product should allow users to define at least one simple financial goal when available in the MVP flow. |
| Debt review support | The product should help users identify debt pressure without acting as a debt negotiation service. |
| AI recommendations | The product must provide basic recommendations based on user financial data. |
| Recommendation feedback | The product should allow users to indicate whether a recommendation was useful or accepted. |

Functional requirements must remain focused on product behavior and user value. Technical implementation details must be defined separately.

## 12. Non Functional Requirements

The MVP must consider the following non-functional requirements from a product perspective:

| Area | Requirement |
|---|---|
| Performance | Key screens should feel responsive enough for frequent daily or weekly use. |
| Availability | The product should be reliable enough to support recurring financial review. |
| Security | User financial information must be protected and accessed only by the appropriate user. |
| LGPD | Personal and financial data must be handled with transparency, consent, purpose limitation, and respect for user privacy. |
| Usability | The experience must be understandable for users with limited financial literacy. |
| Scalability | The product model should support future expansion beyond ride-hailing drivers without forcing premature complexity into the MVP. |

These requirements should support trust. A financial decision-support product cannot create value if users do not trust it with their data and attention.

## 13. User Journey

The MVP user journey should guide the user from setup to decision as quickly as possible.

Registration
-> Vehicle registration
-> Financial goal definition
-> Income registration
-> Expense registration
-> Dashboard
-> AI recommendation
-> Decision-making

The journey should avoid unnecessary setup before value is delivered. The user should reach a meaningful financial summary and at least one useful recommendation as early as possible.

## 14. Definition of MVP Success

The MVP can be considered successful when it demonstrates that users can make clearer financial decisions with Atlas than they could without it.

Success should be evidenced by:

- users completing initial setup;
- users recording enough data to calculate financial results;
- users understanding their net profit for a period;
- users creating at least one financial goal or debt review action;
- users viewing and accepting AI recommendations;
- users returning weekly for financial review;
- users reporting increased clarity about their financial situation;
- the product remaining simple enough for repeated use.

The MVP does not need to prove every future business model or integration strategy. It must prove that Atlas can turn basic financial data into useful decision support.

## 15. Out of Scope

The following items are outside the MVP scope:

- Open Finance;
- PIX;
- marketplace;
- digital banking;
- card products;
- investments;
- automatic integrations;
- tax filing;
- accounting services;
- debt negotiation;
- credit products;
- advanced forecasting;
- multi-business management;
- full support for non-driver professional categories.

These exclusions protect the MVP from becoming too broad before the core value proposition is validated.

## 16. Risks

The main product risks are:

| Risk | Impact |
|---|---|
| Users may not record data consistently | The product may not have enough information to generate useful summaries or recommendations. |
| Users may expect financial advice instead of decision support | Trust and compliance risk may increase if AI guidance is misunderstood. |
| The MVP may become too complex | The product may fail to deliver first-day value if too many features are included. |
| Low financial literacy may reduce comprehension | Users may need simpler explanations and clearer guidance than expected. |
| AI recommendations may feel generic | Users may not perceive enough value if recommendations do not connect to their actual data. |
| Manual input may limit engagement | Users may abandon the product if the effort to maintain records feels higher than the value received. |
| Debt-related features may create sensitivity | Debt support must be framed carefully and avoid promises, pressure, or negotiation claims. |

Risks should be managed through focused scope, clear language, responsible AI boundaries, user validation, and continuous product review.

## 17. Future Evolution

Atlas should evolve in stages after MVP validation.

MVP
-> Finance Module
-> Recovery Module
-> Intelligence Module
-> Open Finance
-> Platform Expansion

The expected evolution is:

| Stage | Product Direction |
|---|---|
| MVP | Validate that users can make better decisions from basic financial records and AI-assisted guidance. |
| Finance Module | Expand financial organization, summaries, goals, and planning capabilities. |
| Recovery Module | Add deeper support for debt awareness, recovery planning, and financial stabilization. |
| Intelligence Module | Provide more advanced insights, scenarios, patterns, and personalized recommendations. |
| Open Finance | Introduce regulated financial data integrations when the product and governance are ready. |
| Platform Expansion | Adapt Atlas to other independent professionals, MEIs, and small entrepreneurs. |

Future evolution should depend on evidence from MVP usage, not assumptions about feature demand.

## 18. Product Principles

Every MVP feature must answer the following question:

"Which better financial decision will the user be able to make after using this feature?"

If the answer is not clear, the feature should be reevaluated.

The MVP should follow these product principles:

- decision support before data storage;
- clarity before feature volume;
- first-day value before advanced automation;
- user trust before aggressive engagement;
- responsible AI before impressive AI;
- simple workflows before complete workflows;
- measurable behavior before broad expansion.

## 19. Value Proposition

Users would choose Atlas because it helps them understand what to do with their financial information.

Spreadsheets can store numbers. Traditional financial applications can categorize transactions. Atlas should go further by helping independent workers interpret their numbers and make better decisions.

Atlas solves the problem of financial uncertainty by combining:

- work-context financial organization;
- net result visibility;
- goal and debt awareness;
- simple dashboards;
- AI-assisted recommendations;
- decision-oriented guidance.

For ride-hailing drivers, Atlas should answer practical questions that generic tools often do not answer clearly: whether the work is profitable, which costs are hurting results, whether the user is moving toward a goal, and what should be reviewed next.

## 20. Final Vision

Atlas is not a financial control system.

Atlas is a Financial Decision Support System.

Its mission is to transform financial data into intelligent decisions using Artificial Intelligence.

The MVP is the first step in proving that this mission can create real value for users from the first day of use.
