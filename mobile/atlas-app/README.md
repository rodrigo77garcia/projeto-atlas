# Atlas App

Atlas App is the Flutter client for the Atlas Financial Decision Support platform.

The current mobile foundation includes the authentication flow against the Atlas backend using JWT Bearer tokens, Riverpod, GoRouter, Dio, Flutter Secure Storage, and Material 3.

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

## Routes

| Route | Access |
|---|---|
| `/` | Splash/session initialization |
| `/login` | Public when unauthenticated |
| `/register` | Public when unauthenticated |
| `/home` | Requires authentication |

Authenticated users are redirected away from `/login` and `/register` to `/home`.

## Run On Web

```bash
flutter pub get
flutter run -d chrome --dart-define=ATLAS_API_BASE_URL=http://localhost:8080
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
- No Finance or Driver UI.
- No dashboard functionality beyond showing authenticated user data.
- No API calls outside authentication.
