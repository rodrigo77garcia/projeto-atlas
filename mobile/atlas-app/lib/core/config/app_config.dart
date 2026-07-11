class AppConfig {
  const AppConfig._();

  static const String apiBaseUrl = String.fromEnvironment(
    'ATLAS_API_BASE_URL',
    defaultValue: 'http://localhost:8080',
  );
}
