class AuthenticatedUser {
  const AuthenticatedUser({
    required this.uuid,
    required this.name,
    required this.email,
    required this.enabled,
  });

  final String uuid;
  final String name;
  final String email;
  final bool enabled;
}
