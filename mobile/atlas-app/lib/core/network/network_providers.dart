import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';

import '../security/secure_token_storage.dart';
import '../security/session_invalidation.dart';
import '../security/token_storage.dart';
import 'auth_interceptor.dart';
import 'dio_client.dart';

final flutterSecureStorageProvider = Provider<FlutterSecureStorage>((ref) {
  return const FlutterSecureStorage();
});

final tokenStorageProvider = Provider<TokenStorage>((ref) {
  return SecureTokenStorage(ref.watch(flutterSecureStorageProvider));
});

final authInterceptorProvider = Provider<AuthInterceptor>((ref) {
  return AuthInterceptor(
    tokenStorage: ref.watch(tokenStorageProvider),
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
