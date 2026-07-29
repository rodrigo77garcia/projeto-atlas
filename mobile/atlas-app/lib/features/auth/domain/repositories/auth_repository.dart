import '../entities/authenticated_user.dart';

abstract interface class AuthRepository {
  Future<AuthenticatedUser> register({
    required String name,
    required String email,
    required String password,
  });

  Future<AuthenticatedUser> login({
    required String email,
    required String password,
  });

  Future<AuthenticatedUser> getCurrentUser();

  Future<void> logout();

  Future<bool> hasStoredToken();
  Future<AuthenticatedUser> updateProfile(
      {required String name, required String email});
}
