import 'package:atlas_app/core/error/app_exception.dart';
import 'package:atlas_app/features/auth/domain/entities/authenticated_user.dart';
import 'package:atlas_app/features/auth/domain/repositories/auth_repository.dart';
import 'package:atlas_app/features/auth/presentation/providers/auth_controller.dart';
import 'package:atlas_app/features/auth/presentation/providers/auth_providers.dart';
import 'package:atlas_app/features/auth/presentation/providers/auth_state.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('stored token and valid current user authenticates session', () async {
    final repository = FakeAuthRepository(hasToken: true);
    final container = ProviderContainer(
      overrides: [
        authRepositoryProvider.overrideWithValue(repository),
      ],
    );
    addTearDown(container.dispose);

    await container.read(authControllerProvider.notifier).initializeSession();

    final state = container.read(authControllerProvider);
    expect(state.status, AuthStatus.authenticated);
    expect(state.user?.email, 'ana@atlas.com');
  });

  test('stored token and 401 removes token', () async {
    final repository = FakeAuthRepository(
      hasToken: true,
      currentUserException: const UnauthorizedException(
        message: 'Unauthorized',
        status: 401,
      ),
    );
    final container = ProviderContainer(
      overrides: [
        authRepositoryProvider.overrideWithValue(repository),
      ],
    );
    addTearDown(container.dispose);

    await container.read(authControllerProvider.notifier).initializeSession();

    expect(container.read(authControllerProvider).status,
        AuthStatus.unauthenticated);
    expect(repository.logoutCalled, isTrue);
  });

  test('network failure during initialization is distinguished from 401',
      () async {
    final repository = FakeAuthRepository(
      hasToken: true,
      currentUserException: const NetworkException(
        message: 'Network unavailable',
        code: 'NETWORK_UNAVAILABLE',
      ),
    );
    final container = ProviderContainer(
      overrides: [
        authRepositoryProvider.overrideWithValue(repository),
      ],
    );
    addTearDown(container.dispose);

    await container.read(authControllerProvider.notifier).initializeSession();

    final state = container.read(authControllerProvider);
    expect(state.status, AuthStatus.failure);
    expect(state.code, 'NETWORK_UNAVAILABLE');
    expect(repository.logoutCalled, isFalse);
  });
}

class FakeAuthRepository implements AuthRepository {
  FakeAuthRepository({
    this.hasToken = false,
    this.currentUserException,
  });

  bool hasToken;
  Object? currentUserException;
  bool logoutCalled = false;

  static const user = AuthenticatedUser(
    uuid: 'user-uuid',
    name: 'Ana Atlas',
    email: 'ana@atlas.com',
    enabled: true,
  );

  @override
  Future<AuthenticatedUser> getCurrentUser() async {
    final exception = currentUserException;
    if (exception != null) {
      throw exception;
    }
    return user;
  }

  @override
  Future<bool> hasStoredToken() async {
    return hasToken;
  }

  @override
  Future<AuthenticatedUser> updateProfile(
          {required String name, required String email}) async =>
      AuthenticatedUser(
          uuid: user.uuid, name: name, email: email, enabled: user.enabled);

  @override
  Future<AuthenticatedUser> login({
    required String email,
    required String password,
  }) async {
    return user;
  }

  @override
  Future<void> logout() async {
    logoutCalled = true;
    hasToken = false;
  }

  @override
  Future<AuthenticatedUser> register({
    required String name,
    required String email,
    required String password,
  }) async {
    return user;
  }
}
