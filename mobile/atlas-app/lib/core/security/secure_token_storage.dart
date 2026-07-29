import 'package:flutter_secure_storage/flutter_secure_storage.dart';

import 'token_storage.dart';

class SecureTokenStorage implements TokenStorage {
  const SecureTokenStorage(this._storage);

  static const String _accessTokenKey = 'atlas.access_token';
  static const String _refreshTokenKey = 'atlas.refresh_token';

  final FlutterSecureStorage _storage;

  @override
  Future<void> saveAccessToken(String token) {
    return _storage.write(key: _accessTokenKey, value: token);
  }

  @override
  Future<String?> readAccessToken() {
    return _storage.read(key: _accessTokenKey);
  }

  @override
  Future<void> clearAccessToken() {
    return _storage.delete(key: _accessTokenKey);
  }

  @override
  Future<void> saveRefreshToken(String token) =>
      _storage.write(key: _refreshTokenKey, value: token);
  @override
  Future<String?> readRefreshToken() => _storage.read(key: _refreshTokenKey);
  @override
  Future<void> clearRefreshToken() => _storage.delete(key: _refreshTokenKey);
  @override
  Future<void> clearTokens() async {
    await Future.wait<void>([clearAccessToken(), clearRefreshToken()]);
  }
}
