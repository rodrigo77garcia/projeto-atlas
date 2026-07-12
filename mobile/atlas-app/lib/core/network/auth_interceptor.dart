import 'package:dio/dio.dart';

import '../security/token_storage.dart';

class AuthInterceptor extends Interceptor {
  AuthInterceptor({
    required TokenStorage tokenStorage,
    Future<void> Function()? onUnauthorized,
  })  : _tokenStorage = tokenStorage,
        _onUnauthorized = onUnauthorized;

  final TokenStorage _tokenStorage;
  final Future<void> Function()? _onUnauthorized;

  static const Set<String> _publicPaths = <String>{
    '/api/v1/auth/login',
    '/api/v1/auth/register',
  };

  @override
  Future<void> onRequest(
    RequestOptions options,
    RequestInterceptorHandler handler,
  ) async {
    if (!_isPublicRequest(options)) {
      final token = await _tokenStorage.readAccessToken();
      if (token != null && token.isNotEmpty) {
        options.headers['Authorization'] = 'Bearer $token';
      }
    }

    handler.next(options);
  }

  @override
  Future<void> onError(
    DioException err,
    ErrorInterceptorHandler handler,
  ) async {
    if (err.response?.statusCode == 401 &&
        !_isPublicRequest(err.requestOptions)) {
      await _tokenStorage.clearAccessToken();
      await _onUnauthorized?.call();
    }

    handler.next(err);
  }

  bool _isPublicRequest(RequestOptions options) {
    return _publicPaths.contains(options.path);
  }
}
