import 'package:dio/dio.dart';

import '../../../../core/error/error_mapper.dart';
import '../models/authenticated_user_model.dart';
import '../models/login_request.dart';
import '../models/login_response.dart';
import '../models/register_request.dart';

class AuthRemoteDataSource {
  const AuthRemoteDataSource(this._dio);

  final Dio _dio;

  Future<void> register(RegisterRequest request) async {
    try {
      await _dio.post<void>(
        '/api/v1/auth/register',
        data: request.toJson(),
      );
    } on DioException catch (exception) {
      throw ErrorMapper.fromDioException(exception);
    }
  }

  Future<LoginResponse> login(LoginRequest request) async {
    try {
      final response = await _dio.post<Map<String, dynamic>>(
        '/api/v1/auth/login',
        data: request.toJson(),
      );

      return LoginResponse.fromJson(response.data!);
    } on DioException catch (exception) {
      throw ErrorMapper.fromDioException(exception);
    }
  }

  Future<AuthenticatedUserModel> getCurrentUser() async {
    try {
      final response = await _dio.get<Map<String, dynamic>>('/api/v1/auth/me');

      return AuthenticatedUserModel.fromJson(response.data!);
    } on DioException catch (exception) {
      throw ErrorMapper.fromDioException(exception);
    }
  }
}
