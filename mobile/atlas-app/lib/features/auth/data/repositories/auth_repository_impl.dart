import '../../../../core/security/token_storage.dart';
import '../../domain/entities/authenticated_user.dart';
import '../../domain/repositories/auth_repository.dart';
import '../datasource/auth_remote_data_source.dart';
import '../models/login_request.dart';
import '../models/register_request.dart';

class AuthRepositoryImpl implements AuthRepository {
  const AuthRepositoryImpl({
    required AuthRemoteDataSource remoteDataSource,
    required TokenStorage tokenStorage,
  })  : _remoteDataSource = remoteDataSource,
        _tokenStorage = tokenStorage;

  final AuthRemoteDataSource _remoteDataSource;
  final TokenStorage _tokenStorage;

  @override
  Future<AuthenticatedUser> register({
    required String name,
    required String email,
    required String password,
  }) async {
    await _remoteDataSource.register(
      RegisterRequest(name: name, email: email, password: password),
    );

    try {
      return await login(email: email, password: password);
    } catch (_) {
      await _tokenStorage.clearAccessToken();
      rethrow;
    }
  }

  @override
  Future<AuthenticatedUser> login({
    required String email,
    required String password,
  }) async {
    final response = await _remoteDataSource.login(
      LoginRequest(email: email, password: password),
    );

    await _tokenStorage.saveAccessToken(response.accessToken);

    try {
      return await _remoteDataSource.getCurrentUser();
    } catch (_) {
      await _tokenStorage.clearAccessToken();
      rethrow;
    }
  }

  @override
  Future<AuthenticatedUser> getCurrentUser() {
    return _remoteDataSource.getCurrentUser();
  }

  @override
  Future<void> logout() {
    return _tokenStorage.clearAccessToken();
  }

  @override
  Future<bool> hasStoredToken() async {
    final token = await _tokenStorage.readAccessToken();
    return token != null && token.isNotEmpty;
  }
}
