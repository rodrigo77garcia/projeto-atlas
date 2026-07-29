import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../../core/error/app_exception.dart';
import '../../../../core/security/session_invalidation.dart';
import 'auth_providers.dart';
import 'auth_state.dart';

final authControllerProvider =
    NotifierProvider<AuthController, AuthState>(AuthController.new);

class AuthController extends Notifier<AuthState> {
  @override
  AuthState build() {
    ref.listen<int>(sessionInvalidationProvider, (_, __) {
      state = const AuthState.unauthenticated();
    });

    return const AuthState.initial();
  }

  Future<void> initializeSession() async {
    if (state.status == AuthStatus.loading) {
      return;
    }

    state = AuthState.loading(user: state.user);
    final repository = ref.read(authRepositoryProvider);

    try {
      final hasToken = await repository.hasStoredToken();
      if (!hasToken) {
        state = const AuthState.unauthenticated();
        return;
      }

      final user = await repository.getCurrentUser();
      state = AuthState.authenticated(user);
    } on UnauthorizedException catch (_) {
      await repository.logout();
      state = const AuthState.unauthenticated();
    } on AppException catch (exception) {
      state = AuthState.failure(
        message: exception.message,
        code: exception.code,
        user: state.user,
      );
    } catch (_) {
      state = const AuthState.failure(
        message: 'Unable to restore the session. Please try again.',
        code: 'SESSION_INITIALIZATION_FAILED',
      );
    }
  }

  Future<void> register({
    required String name,
    required String email,
    required String password,
  }) async {
    state = AuthState.loading(user: state.user);

    try {
      final user = await ref.read(authRepositoryProvider).register(
            name: name,
            email: email,
            password: password,
          );
      state = AuthState.authenticated(user);
    } on AppException catch (exception) {
      state = AuthState.failure(
        message: exception.message,
        code: exception.code,
      );
    } catch (_) {
      state = const AuthState.failure(
        message: 'Unable to create the account. Please try again.',
        code: 'REGISTER_FAILED',
      );
    }
  }

  Future<void> login({
    required String email,
    required String password,
  }) async {
    state = AuthState.loading(user: state.user);

    try {
      final user = await ref.read(authRepositoryProvider).login(
            email: email,
            password: password,
          );
      state = AuthState.authenticated(user);
    } on AppException catch (exception) {
      state = AuthState.failure(
        message: exception.message,
        code: exception.code,
      );
    } catch (_) {
      state = const AuthState.failure(
        message: 'Unable to sign in. Please try again.',
        code: 'LOGIN_FAILED',
      );
    }
  }

  Future<void> logout() async {
    state = AuthState.loading(user: state.user);
    await ref.read(authRepositoryProvider).logout();
    state = const AuthState.unauthenticated();
  }

  Future<String?> updateProfile(
      {required String name, required String email}) async {
    final current = state.user;
    state = AuthState.loading(user: current);
    try {
      final user = await ref
          .read(authRepositoryProvider)
          .updateProfile(name: name, email: email);
      state = AuthState.authenticated(user);
      return null;
    } on AppException catch (exception) {
      state = AuthState.failure(
          message: exception.message, code: exception.code, user: current);
      return exception.message;
    } catch (_) {
      const message = 'Unable to update profile. Please try again.';
      state = AuthState.failure(
          message: message, code: 'PROFILE_UPDATE_FAILED', user: current);
      return message;
    }
  }
}
