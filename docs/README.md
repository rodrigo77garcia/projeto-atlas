# Atlas Documentation

## Welcome

This is the official documentation entry point for the Atlas project.

The purpose of this documentation is to provide clear project context, product direction, technical governance, delivery structure, and collaboration guidance for contributors and AI agents working on Atlas.

## Documentation Philosophy

Documentation is treated as part of the product.

Atlas documentation must provide shared understanding before implementation begins. It should make decisions traceable, reduce ambiguity, support review, and keep product, architecture, engineering, delivery, and AI-assisted work aligned over time.

Documentation should be objective, maintained, reviewed, and versioned according to its role in the project.

## Documentation Structure

| Directory | Purpose |
|---|---|
| `00-context` | Foundational project context, principles, governance, shared definitions, technology stack, and project organization. |
| `01-product` | Product vision, requirements, personas, discovery material, validation scope, and product planning. |
| `02-architecture` | Architecture principles, system views, boundaries, and architecture planning material. |
| `03-engineering` | Engineering standards, implementation guidelines, quality practices, and development process documentation. |
| `04-prompts` | Approved prompts, prompt templates, and prompt workflow material. |
| `05-sprints` | Sprint planning, sprint scope, sprint execution records, and sprint reviews. |
| `06-api` | API documentation, interface planning, contracts, and related API decisions. |
| `07-database` | Database documentation, data modeling references, migration planning, and data governance material. |
| `08-roadmap` | Roadmap planning, delivery themes, and future direction. |
| `09-meetings` | Meeting notes, alignment records, and discussion summaries. |
| `10-decisions` | Operational and project decisions that are not Architecture Decision Records. |
| `11-research` | Research notes, discovery findings, technical investigations, and validation material. |
| `99-ai-context` | Context and guidance for AI-assisted work on Atlas. |

## Reading Order

1. Atlas Manifest
2. Product Vision
3. Project Principles
4. Technology Stack
5. Project Structure
6. AI Development Guide
7. Prompt Standard
8. Coding Standard
9. ADRs
10. Sprint Documentation

## Documentation Status

| Document ID | Document | Status | Version |
|---|---|---|---|
| DOC-001 | Atlas Manifest | Approved | 1.0 |
| PRD-001 | Product Vision | Approved | 1.0 |
| DOC-002 | Project Principles | Approved | 1.0 |
| DOC-003 | Technology Stack | Approved | 1.0 |
| DOC-004 | Project Structure | Approved | 1.0 |
| PRD-002 | MVP Scope | Draft | 0.1 |
| ADR-0000 | ADR Template | Active Template | 1.0 |
| AI-GUIDE | AI Development Guide | Draft | 0.1 |
| PROMPT-STD | Prompt Standard | Draft | 0.1 |
| CODE-STD | Coding Standard | Draft | 0.1 |

## How Documentation Evolves

Documentation evolves through a controlled review flow:

Document -> Review -> Approval -> Commit

Documents should not become operational references until they have been reviewed and approved according to their purpose and impact.

## Contribution Guidelines

- Every documentation change must be reviewed.
- Documents should follow versioning appropriate to their role and maturity.
- Architecture decisions must be recorded through ADRs.
- Documentation updates should remain objective, concise, and aligned with approved project context.
- Changes that affect delivery, architecture, technology, governance, or product scope should be traceable.

## AI Collaboration

AI agents working on Atlas must consult the official project context before proposing, planning, reviewing, or modifying project work.

At minimum, AI agents should consult:

- Atlas Manifest
- Product Vision
- Project Principles
- Technology Stack
- Coding Standard
- ADRs

AI-assisted work must remain aligned with approved documentation, explicit scope, and human review.
