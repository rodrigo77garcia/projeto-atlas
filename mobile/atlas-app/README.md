# Atlas App

Atlas App is the Flutter client for the Atlas Financial Decision Support platform.

The current mobile foundation includes the authentication flow against the Atlas backend using JWT Bearer tokens, Riverpod, GoRouter, Dio, Flutter Secure Storage, Material 3, and the initial authenticated application shell.

## Requirements

- Flutter stable
- Dart SDK provided by Flutter
- VS Code with Flutter and Dart extensions
- Chrome for Flutter Web validation
- Android Studio and Android SDK for Android Emulator execution
- Atlas backend running locally
- PostgreSQL running through the local Atlas environment

## Authentication Architecture

Authentication is organized by feature and by responsibility:

```text
lib/
  core/
    error/
    network/
    security/
  features/
    auth/
      data/
        datasource/
        models/
        repositories/
      domain/
        entities/
        repositories/
      presentation/
        pages/
        providers/
        widgets/
```

The main flow is:

```text
Login/Register page
-> AuthController
-> AuthRepository
-> AuthRemoteDataSource
-> Dio
-> Atlas backend
-> Flutter Secure Storage
-> /api/v1/auth/me
-> Authenticated state
-> GoRouter redirect
```

The access token is stored only through `TokenStorage` and `SecureTokenStorage`. It is not exposed in widgets, logs, messages, or UI state.

## API Configuration

The app reads the backend base URL from `ATLAS_API_BASE_URL`.

| Environment | Value |
|---|---|
| Flutter Web | `http://localhost:8080` |
| Android Emulator | `http://10.0.2.2:8080` |

Run with:

```bash
flutter run -d chrome --dart-define=ATLAS_API_BASE_URL=http://localhost:8080
```

For Flutter Web, the backend must allow CORS from the local Flutter web origin. If CORS is blocked, fix it in the backend configuration instead of bypassing browser security.

## Backend Execution

From the repository root:

```bash
docker compose --env-file .env.example up -d
cd backend/atlas-api
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

The backend must expose:

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `GET /api/v1/auth/me`

## Session Flow

On startup, the app checks for a stored token.

- No token: user is sent to `/login`.
- Valid token: app calls `/api/v1/auth/me` and sends the user to `/home`.
- HTTP 401: stored token is removed and the user is sent to `/login`.
- Temporary network failure: the app reports a recoverable failure without automatically deleting a stored token.

Logout removes the stored access token and redirects to `/login`.

## Authenticated Area

Authenticated users enter a permanent shell that separates navigation, layout, and feature content.

```text
lib/
  app/
    router/
  core/
    constants/
  features/
    dashboard/
    finance/
    driver/
    profile/
  shared/
    widgets/
      authenticated_shell.dart
      empty_state_card.dart
      page_header.dart
      section_card.dart
```

The shell is implemented with `StatefulShellRoute.indexedStack` so each main destination has an independent navigation branch and can be reached directly by URL on Flutter Web.

## Routes

| Route | Access |
|---|---|
| `/` | Splash/session initialization |
| `/login` | Public when unauthenticated |
| `/register` | Public when unauthenticated |
| `/home` | Authenticated Dashboard |
| `/finance` | Authenticated Finance placeholder |
| `/driver` | Authenticated Driver placeholder |
| `/profile` | Authenticated Profile |

Authenticated users are redirected away from `/login` and `/register` to `/home`.
Unauthenticated users are redirected to `/login` when trying to access protected routes.

## Main Destinations

| Destination | Route | Current Scope |
|---|---|---|
| Dashboard | `/home` | Greeting and foundation cards for Financial Summary, Driver Summary, and Insights |
| Finance | `/finance` | Placeholder sections for Summary, Categories, and Transactions |
| Driver | `/driver` | Placeholder sections for Vehicles, Platforms, Rides, Fuel, and Maintenance |
| Profile | `/profile` | Real authenticated user data and logout |

No Finance or Driver API calls are made by the mobile app in this stage.

## Responsive Navigation

The authenticated shell switches navigation by width:

| Width | Navigation |
|---|---|
| `< 800` | Bottom `NavigationBar` |
| `>= 800` | Side `NavigationRail` |

The breakpoint is centralized in `core/constants/layout_breakpoints.dart`.

## Run On Web

```bash
flutter pub get
flutter run -d chrome --dart-define=ATLAS_API_BASE_URL=http://localhost:8080
```

Direct web URLs are supported after authentication:

```text
http://localhost:<port>/home
http://localhost:<port>/finance
http://localhost:<port>/driver
http://localhost:<port>/profile
```

## Run On Android Emulator

```bash
flutter pub get
flutter run -d emulator --dart-define=ATLAS_API_BASE_URL=http://10.0.2.2:8080
```

## Quality Commands

```bash
flutter pub get
dart format .
flutter analyze
flutter test
flutter build web --dart-define=ATLAS_API_BASE_URL=http://localhost:8080
```

## Current Limitations

- No refresh token.
- No biometric authentication.
- No social login.
- No offline cache.
- No Finance or Driver endpoint consumption.
- No charts, filters, pagination, or CRUD screens.
- No financial values are displayed until backend-backed feature screens are implemented.
- No API calls outside authentication.

## Next Modules

- Finance mobile screens.
- Driver mobile screens.
- Dashboard analytics integration.
- Mobile validation for authenticated data entry flows.
