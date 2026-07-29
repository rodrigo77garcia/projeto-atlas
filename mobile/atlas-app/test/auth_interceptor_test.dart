import 'package:atlas_app/core/network/auth_interceptor.dart';
import 'package:atlas_app/core/security/token_storage.dart';
import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('adds bearer token to protected requests', () async {
    final tokenStorage = InMemoryTokenStorage()..token = 'valid-token';
    final dio = _dioWith(
      AuthInterceptor(tokenStorage: tokenStorage),
      (options, handler) {
        expect(options.headers['Authorization'], 'Bearer valid-token');
        handler
            .resolve(Response<void>(requestOptions: options, statusCode: 200));
      },
    );

    await dio.get<void>('/api/v1/auth/me');
  });

  test('does not add bearer token to public auth requests', () async {
    final tokenStorage = InMemoryTokenStorage()..token = 'valid-token';
    final dio = _dioWith(
      AuthInterceptor(tokenStorage: tokenStorage),
      (options, handler) {
        expect(options.headers.containsKey('Authorization'), isFalse);
        handler
            .resolve(Response<void>(requestOptions: options, statusCode: 200));
      },
    );

    await dio.post<void>('/api/v1/auth/login');
  });

  test('clears token after protected request returns 401', () async {
    final tokenStorage = InMemoryTokenStorage()..token = 'valid-token';
    var notified = false;
    final dio = Dio(BaseOptions(baseUrl: 'http://localhost:8080'))
      ..interceptors.add(
        AuthInterceptor(
          tokenStorage: tokenStorage,
          onUnauthorized: () async {
            notified = true;
          },
        ),
      )
      ..httpClientAdapter = _UnauthorizedAdapter();

    await expectLater(
      dio.get<void>('/api/v1/auth/me'),
      throwsA(isA<DioException>()),
    );
    expect(await tokenStorage.readAccessToken(), isNull);
    expect(notified, isTrue);
  });

  test('refreshes and retries once after protected request returns 401', () async {
    final tokenStorage = InMemoryTokenStorage()
      ..token = 'expired-token'
      ..refreshToken = 'refresh-token';
    final retryClient = Dio(BaseOptions(baseUrl: 'http://localhost:8080'))
      ..httpClientAdapter = _SuccessfulRetryAdapter();
    var refreshCalls = 0;
    var notified = false;
    final dio = Dio(BaseOptions(baseUrl: 'http://localhost:8080'))
      ..interceptors.add(AuthInterceptor(
        tokenStorage: tokenStorage,
        retryClient: retryClient,
        refreshAccessToken: () async {
          refreshCalls += 1;
          tokenStorage.token = 'renewed-token';
          return 'renewed-token';
        },
        onUnauthorized: () async => notified = true,
      ))
      ..httpClientAdapter = _UnauthorizedAdapter();

    final response = await dio.get<String>('/api/v1/auth/me');

    expect(response.statusCode, 200);
    expect(response.data, '"recovered"');
    expect(refreshCalls, 1);
    expect(notified, isFalse);
    expect(await tokenStorage.readAccessToken(), 'renewed-token');
  });
}

Dio _dioWith(
  AuthInterceptor authInterceptor,
  void Function(RequestOptions, RequestInterceptorHandler) onRequest,
) {
  return Dio(BaseOptions(baseUrl: 'http://localhost:8080'))
    ..interceptors.add(authInterceptor)
    ..interceptors.add(_RequestInterceptor(onRequest));
}

class _RequestInterceptor extends Interceptor {
  _RequestInterceptor(this._onRequest);

  final void Function(RequestOptions, RequestInterceptorHandler) _onRequest;

  @override
  void onRequest(RequestOptions options, RequestInterceptorHandler handler) {
    _onRequest(options, handler);
  }
}

class _UnauthorizedAdapter implements HttpClientAdapter {
  @override
  void close({bool force = false}) {}

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<List<int>>? requestStream,
    Future<void>? cancelFuture,
  ) async {
    return ResponseBody.fromString('', 401);
  }
}

class _SuccessfulRetryAdapter implements HttpClientAdapter {
  @override
  void close({bool force = false}) {}

  @override
  Future<ResponseBody> fetch(RequestOptions options,
      Stream<List<int>>? requestStream, Future<void>? cancelFuture) async {
    expect(options.headers['Authorization'], 'Bearer renewed-token');
    expect(options.extra['atlasRetried'], isTrue);
    return ResponseBody.fromString('"recovered"', 200,
        headers: {Headers.contentTypeHeader: ['application/json']});
  }
}

class InMemoryTokenStorage implements TokenStorage {
  String? token;
  String? refreshToken;

  @override
  Future<void> clearAccessToken() async {
    token = null;
  }

  @override
  Future<String?> readAccessToken() async {
    return token;
  }

  @override
  Future<void> saveAccessToken(String token) async {
    this.token = token;
  }

  @override
  Future<void> saveRefreshToken(String token) async {
    refreshToken = token;
  }

  @override
  Future<String?> readRefreshToken() async => refreshToken;
  @override
  Future<void> clearRefreshToken() async {
    refreshToken = null;
  }

  @override
  Future<void> clearTokens() async {
    token = null;
    refreshToken = null;
  }
}
