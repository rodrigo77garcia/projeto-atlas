import 'package:dio/dio.dart';

import '../security/token_storage.dart';

class AuthInterceptor extends Interceptor {
  AuthInterceptor({
    required TokenStorage tokenStorage,
    Dio? retryClient,
    Future<String?> Function()? refreshAccessToken,
    Future<void> Function()? onUnauthorized,
  })  : _tokenStorage = tokenStorage,
        _retryClient = retryClient,
        _refreshAccessToken = refreshAccessToken,
        _onUnauthorized = onUnauthorized;

  final TokenStorage _tokenStorage;
  final Future<void> Function()? _onUnauthorized;
  final Dio? _retryClient;
  final Future<String?> Function()? _refreshAccessToken;
  Future<String?>? _activeRefresh;

  static const Set<String> _publicPaths = <String>{
    '/api/v1/auth/login',
    '/api/v1/auth/register',
    '/api/v1/auth/refresh',
    '/api/v1/auth/logout',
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
      final request = err.requestOptions;
      if (request.extra['atlasRetried'] != true &&
          _retryClient != null &&
          _refreshAccessToken != null) {
        _activeRefresh ??= _refreshAccessToken();
        final token = await _activeRefresh;
        _activeRefresh = null;
        if (token != null && token.isNotEmpty) {
          request.extra['atlasRetried'] = true;
          request.headers['Authorization'] = 'Bearer $token';
          try {
            final response = await _retryClient.fetch<dynamic>(request);
            handler.resolve(response);
            return;
          } on DioException {
            // The original 401 is propagated after session invalidation.
          }
        }
      }
      await _tokenStorage.clearTokens();
      await _onUnauthorized?.call();
    }

    handler.next(err);
  }

  bool _isPublicRequest(RequestOptions options) {
    return _publicPaths.contains(options.path);
  }
}
