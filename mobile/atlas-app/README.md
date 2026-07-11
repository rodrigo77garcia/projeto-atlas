# Atlas App

Atlas App is the Flutter client for the Atlas Financial Decision Support platform.

This module currently contains only the executable technical foundation for future mobile work. It does not implement authentication, API integration, finance workflows, driver workflows, token storage, or business features.

## Requirements

- Flutter stable
- Dart SDK provided by Flutter
- VS Code with Flutter and Dart extensions
- Chrome for Flutter Web validation
- Android Studio and Android SDK for Android Emulator execution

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

## API Configuration

The app reads the backend base URL from `ATLAS_API_BASE_URL`.

| Environment | Value |
|---|---|
| Flutter Web | `http://localhost:8080` |
| Android Emulator | `http://10.0.2.2:8080` |

The current sprint only prepares configuration. No HTTP calls are implemented.

## Structure

```text
lib/
  app/
    atlas_app.dart
    router/
    theme/
  core/
    config/
    constants/
    error/
    network/
    security/
    utils/
  features/
    auth/
    dashboard/
    finance/
    driver/
  shared/
    widgets/
    models/
    providers/
```

## Quality Commands

```bash
flutter pub get
dart format .
flutter analyze
flutter test
```
