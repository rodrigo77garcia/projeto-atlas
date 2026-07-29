import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';

import '../security/secure_token_storage.dart';
import '../security/session_invalidation.dart';
import '../security/token_storage.dart';
import 'auth_interceptor.dart';
import 'dio_client.dart';
import '../config/app_config.dart';

final flutterSecureStorageProvider = Provider<FlutterSecureStorage>((ref) {
  return const FlutterSecureStorage();
});

final tokenStorageProvider = Provider<TokenStorage>((ref) {
  return SecureTokenStorage(ref.watch(flutterSecureStorageProvider));
});

final authInterceptorProvider = Provider<AuthInterceptor>((ref) {
  final tokenStorage = ref.watch(tokenStorageProvider);
  final sessionClient = Dio(BaseOptions(
      baseUrl: AppConfig.apiBaseUrl,
      connectTimeout: const Duration(seconds: 10),
      receiveTimeout: const Duration(seconds: 20)));
  return AuthInterceptor(
    tokenStorage: tokenStorage,
    retryClient: sessionClient,
    refreshAccessToken: () async {
      final refreshToken = await tokenStorage.readRefreshToken();
      if (refreshToken == null || refreshToken.isEmpty) return null;
      try {
        final response = await sessionClient.post<Map<String, dynamic>>(
            '/api/v1/auth/refresh',
            data: <String, String>{'refreshToken': refreshToken});
        final data = response.data!;
        final accessToken = data['accessToken'] as String;
        await tokenStorage.saveAccessToken(accessToken);
        await tokenStorage.saveRefreshToken(data['refreshToken'] as String);
        return accessToken;
      } on DioException {
        await tokenStorage.clearTokens();
        return null;
      }
    },
    onUnauthorized: () async {
      ref.read(sessionInvalidationProvider.notifier).invalidate();
    },
  );
});

final dioProvider = Provider<Dio>((ref) {
  return DioClient(
    authInterceptor: ref.watch(authInterceptorProvider),
  ).dio;
});
