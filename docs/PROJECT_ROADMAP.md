# Atlas Platform — Release Candidate Roadmap

This document is the execution source of truth for the Atlas v1.0.0 release
candidate. An item is complete only when its implementation, automated tests,
documentation, and relevant build gates are green.

## Current baseline

- [x] Modular-monolith Spring Boot foundation
- [x] Identity registration, login, current-user endpoint, JWT authentication
- [x] Flutter authentication, session bootstrap, logout, responsive shell
- [x] Finance categories backend and Flutter CRUD
- [x] Finance transactions and analytics backend
- [x] Driver vehicles, platforms, rides, fuel, and maintenance backend
- [x] Ride-completed application event and Finance listener
- [x] Self-contained backend verification with isolated test database

## RC workstreams

### Finance

- [x] Transactions CRUD in Flutter
- [x] Period filters and search
- [x] Summary KPIs and category/month analytics
- [x] Charts and responsive layouts
- [x] Loading, empty, error, refresh, and mutation feedback states
- [x] Accounts: explicit CRUD domain contract with ownership and soft deletion

### Driver

- [x] Vehicles CRUD in Flutter
- [x] Platforms CRUD in Flutter
- [x] Rides CRUD, complete, and cancel in Flutter
- [x] Fuel CRUD in Flutter
- [x] Maintenance CRUD in Flutter
- [x] Driver dashboard and analytics
- [x] Loading, empty, error, refresh, and mutation feedback states

### Driver → Finance

- [x] Completed rides create idempotent Finance income
- [x] Fuel registration creates idempotent Finance expense
- [x] Maintenance registration creates idempotent Finance expense
- [x] Automatic UI refresh after cross-domain changes
- [x] Integration tests for all event flows

### Identity and Profile

- [x] Registration, login, current session, logout
- [x] Refresh-token rotation and revocation
- [x] Complete editable driver profile
- [x] Session-expiry recovery tests

### Dashboard and UX

- [x] Revenue, expense, profit, consumption, distance, vehicle, and platform KPIs
- [x] Mobile, tablet, desktop responsive validation
- [x] Material 3 consistency and accessible interaction states
- [x] Shared loading, skeleton, empty, error, dialog, and snackbar patterns

### Quality and release

- [x] `flutter analyze`
- [x] `flutter test`
- [x] `flutter build web`
- [x] `mvn clean verify`
- [x] No actionable warnings, debt markers, dead code, or dead imports
- [x] Coverage reports and release statistics
- [x] Root, backend, mobile, API, and architecture documentation current
- [x] Release candidate review and v1.0.0 recommendation

## Definition of done

The release candidate is ready only when every RC item above is checked, all
quality commands pass against the supported local environment, and remaining
risks are explicitly documented. Commits and tags remain a maintainer action.
