import '../../domain/entities/authenticated_user.dart';

enum AuthStatus {
  initial,
  loading,
  authenticated,
  unauthenticated,
  failure,
}

class AuthState {
  const AuthState({
    required this.status,
    this.user,
    this.message,
    this.code,
  });

  const AuthState.initial() : this(status: AuthStatus.initial);

  const AuthState.loading({AuthenticatedUser? user})
      : this(status: AuthStatus.loading, user: user);

  const AuthState.authenticated(AuthenticatedUser user)
      : this(status: AuthStatus.authenticated, user: user);

  const AuthState.unauthenticated() : this(status: AuthStatus.unauthenticated);

  const AuthState.failure({
    required String message,
    String? code,
    AuthenticatedUser? user,
  }) : this(
            status: AuthStatus.failure,
            message: message,
            code: code,
            user: user);

  final AuthStatus status;
  final AuthenticatedUser? user;
  final String? message;
  final String? code;

  bool get isAuthenticated =>
      status == AuthStatus.authenticated && user != null;
}
