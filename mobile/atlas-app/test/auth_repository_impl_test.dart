import 'package:atlas_app/core/error/app_exception.dart';
import 'package:atlas_app/core/security/token_storage.dart';
import 'package:atlas_app/features/auth/data/datasource/auth_remote_data_source.dart';
import 'package:atlas_app/features/auth/data/repositories/auth_repository_impl.dart';
import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('successful login saves token', () async {
    final tokenStorage = InMemoryTokenStorage();
    final repository = AuthRepositoryImpl(
      remoteDataSource: AuthRemoteDataSource(_dioForSuccessfulAuth()),
      tokenStorage: tokenStorage,
    );

    final user = await repository.login(
      email: 'ana@atlas.com',
      password: 'secret',
    );

    expect(user.email, 'ana@atlas.com');
    expect(await tokenStorage.readAccessToken(), 'valid-token');
  });

  test('invalid login does not save token', () async {
    final tokenStorage = InMemoryTokenStorage();
    final repository = AuthRepositoryImpl(
      remoteDataSource: AuthRemoteDataSource(_dioForInvalidLogin()),
      tokenStorage: tokenStorage,
    );

    await expectLater(
      repository.login(email: 'ana@atlas.com', password: 'wrong'),
      throwsA(isA<UnauthorizedException>()),
    );
    expect(await tokenStorage.readAccessToken(), isNull);
  });

  test('registration performs automatic login', () async {
    final tokenStorage = InMemoryTokenStorage();
    final repository = AuthRepositoryImpl(
      remoteDataSource: AuthRemoteDataSource(_dioForSuccessfulAuth()),
      tokenStorage: tokenStorage,
    );

    final user = await repository.register(
      name: 'Ana Atlas',
      email: 'ana@atlas.com',
      password: 'secret',
    );

    expect(user.name, 'Ana Atlas');
    expect(await tokenStorage.readAccessToken(), 'valid-token');
  });

  test('logout removes token', () async {
    final tokenStorage = InMemoryTokenStorage();
    await tokenStorage.saveAccessToken('valid-token');
    final repository = AuthRepositoryImpl(
      remoteDataSource: AuthRemoteDataSource(_dioForSuccessfulAuth()),
      tokenStorage: tokenStorage,
    );

    await repository.logout();

    expect(await tokenStorage.readAccessToken(), isNull);
  });
}

Dio _dioForSuccessfulAuth() {
  return Dio(
    BaseOptions(baseUrl: 'http://localhost:8080'),
  )..interceptors.add(_SuccessfulAuthInterceptor());
}

Dio _dioForInvalidLogin() {
  return Dio(
    BaseOptions(baseUrl: 'http://localhost:8080'),
  )..interceptors.add(_InvalidLoginInterceptor());
}

class _SuccessfulAuthInterceptor extends Interceptor {
  @override
  void onRequest(RequestOptions options, RequestInterceptorHandler handler) {
    if (options.path == '/api/v1/auth/register') {
      handler.resolve(
        Response<void>(requestOptions: options, statusCode: 201),
      );
      return;
    }

    if (options.path == '/api/v1/auth/login') {
      handler.resolve(
        Response<Map<String, dynamic>>(
          requestOptions: options,
          statusCode: 200,
          data: <String, dynamic>{
            'accessToken': 'valid-token',
            'tokenType': 'Bearer',
            'expiresIn': 3600,
          },
        ),
      );
      return;
    }

    if (options.path == '/api/v1/auth/me') {
      handler.resolve(
        Response<Map<String, dynamic>>(
          requestOptions: options,
          statusCode: 200,
          data: <String, dynamic>{
            'uuid': 'user-uuid',
            'name': 'Ana Atlas',
            'email': 'ana@atlas.com',
            'enabled': true,
          },
        ),
      );
      return;
    }

    handler.reject(DioException(requestOptions: options));
  }
}

class _InvalidLoginInterceptor extends Interceptor {
  @override
  void onRequest(RequestOptions options, RequestInterceptorHandler handler) {
    handler.reject(
      DioException(
        requestOptions: options,
        response: Response<Map<String, dynamic>>(
          requestOptions: options,
          statusCode: 401,
          data: <String, dynamic>{
            'timestamp': '2026-07-11T12:00:00Z',
            'status': 401,
            'code': 'IDENTITY_003',
            'error': 'Invalid credentials',
            'message': 'Invalid email or password.',
            'path': options.path,
            'traceId': 'trace',
          },
        ),
      ),
    );
  }
}

class InMemoryTokenStorage implements TokenStorage {
  String? token;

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
}
