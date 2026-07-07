# ADR-0002 - Authentication Strategy

## Status

Proposed

## Context

Atlas is a financial decision support platform that will handle sensitive personal and financial information.

The MVP includes authentication as a required capability because users must be able to access their own financial context securely, return to their records over time, and trust that their information is protected.

Authentication must be defined before implementing login, registration, JWT handling, refresh tokens, mobile token storage, or service-to-service communication. A clear strategy reduces security risk, prevents inconsistent implementation, and creates an explicit foundation for future Identity work.

## Decision

Atlas will adopt an authentication strategy based on:

| Area | Decision |
| --- | --- |
| Backend security framework | Spring Security |
| Password hashing | BCrypt |
| Access token | JWT Access Token |
| Refresh token | Prepared for future implementation |
| Backend session model | Stateless authentication |

The backend will not rely on server-side HTTP sessions for API authentication. Authenticated requests will be authorized using signed JWT access tokens after the authentication flow is implemented in a future sprint.

## Rationale

Spring Security is part of the approved Atlas technology stack and provides a mature, extensible foundation for authentication, authorization, password handling, and request filtering.

JWT is appropriate for Atlas because the platform is expected to serve mobile clients and future service integrations through APIs. A stateless token model reduces server-side session dependency, supports horizontal scaling, and keeps authentication concerns explicit at the API boundary.

This strategy also aligns with the Atlas principles of security, privacy, maintainability, and incremental delivery. It allows the project to begin with a focused MVP authentication model while preserving a path toward more advanced capabilities such as refresh tokens, roles, permissions, OAuth2, social login, MFA, and service authentication.

## Access Token Strategy

The access token will represent a short-lived authentication credential issued after successful user authentication.

It will be sent by the client with protected API requests and validated by the backend using Spring Security. The access token should contain only the minimum claims required to identify the authenticated subject and support authorization decisions.

Access tokens must have expiration times. They must not be treated as permanent credentials.

Protected requests must send the access token using the HTTP Authorization header:

```text
Authorization: Bearer <access-token>
```

## Authentication Flow

The expected authentication flow is:

1. User submits credentials.
2. Backend validates the credentials.
3. Password is verified using BCrypt.
4. A JWT Access Token is generated.
5. The client stores the token securely.
6. The client sends the token in the Authorization header.
7. Spring Security validates the JWT on protected requests.
8. Future refresh token support will issue new access tokens when appropriate.

## Refresh Token Strategy

Refresh token support will be prepared as part of the authentication architecture but may be implemented in a separate sprint.

The refresh token will allow clients to request a new access token without requiring the user to log in again every time the access token expires.

Refresh tokens require additional security controls, including storage strategy, expiration policy, revocation behavior, rotation rules, and protection against reuse. These controls should be defined before implementation.

## Password Strategy

Atlas will use BCrypt to hash user passwords.

Plain-text passwords must never be stored, logged, returned through APIs, exposed in DTO responses, or included in tokens.

Password verification must compare the submitted password against the stored BCrypt hash using a secure password encoder. Password policy rules may evolve in future sprints, but the storage strategy must use secure one-way hashing from the beginning.

## Mobile Token Storage

The Flutter mobile application must store authentication tokens using Flutter Secure Storage.

Tokens must not be stored in plain local files, insecure preferences, logs, analytics payloads, or UI state intended for long-term persistence.

Mobile token handling must consider device security, logout behavior, token expiration, and future refresh token revocation.

## AI Service Authentication

The AI service must not assume unrestricted access to backend APIs or user financial data.

Future communication between the backend and the AI service should use a controlled service authentication mechanism, such as a service token or another approved service-to-service authentication approach.

The AI service authentication model must protect user context, limit access scope, and remain aligned with Atlas privacy and responsible AI principles.

## Security Principles

Atlas authentication must follow these principles:

- never store passwords in plain text;
- tokens must have expiration;
- sensitive endpoints must require authentication;
- secrets must come from environment variables;
- production must not use default credentials.

## Alternatives Considered

| Alternative | Reason Not Chosen Now |
| --- | --- |
| Server-side sessions | Less aligned with stateless API access for mobile clients and future service integrations. |
| Full OAuth2 from the beginning | Adds complexity before the MVP authentication needs are fully implemented and validated. |
| Social login in the MVP | Not required for the initial MVP and may distract from core financial decision-support value. |
| Simple API Key | Insufficient for user authentication, mobile sessions, password-based login, and future authorization needs. |

These alternatives may be revisited when product needs, integration requirements, or security requirements justify them.

## Consequences

Positive consequences:

- aligns authentication with the approved backend stack;
- supports stateless API authentication;
- works well with mobile clients;
- prepares the platform for horizontal scalability;
- creates a clear foundation for future roles, permissions, and service authentication;
- avoids storing passwords in a reversible format.

Negative consequences:

- JWT validation and token lifecycle management must be implemented carefully;
- refresh token support introduces additional security and revocation complexity;
- mobile token storage must be handled with discipline;
- stateless authentication makes token invalidation more complex than server-side sessions;
- future authorization rules must be designed explicitly and tested thoroughly.

## Future Evolution

The authentication strategy may evolve through future ADRs and implementation sprints.

Expected future evolution includes:

- refresh token implementation;
- roles;
- permissions;
- OAuth2;
- social login;
- MFA;
- service-to-service authentication.

Each major addition should be documented, reviewed, and implemented incrementally to preserve security, maintainability, and alignment with the Atlas product vision.

## Decision Summary

| Item | Decision |
| --- | --- |
| Password Hash | BCrypt |
| Authentication | JWT |
| Session | Stateless |
| Mobile Storage | Flutter Secure Storage |
| Backend Framework | Spring Security |
| Refresh Token | Future implementation |
| OAuth2 | Out of MVP scope |
| MFA | Out of MVP scope |
