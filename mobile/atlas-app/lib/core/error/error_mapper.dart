import 'package:dio/dio.dart';

import 'api_error_model.dart';
import 'app_exception.dart';

class ErrorMapper {
  const ErrorMapper._();

  static AppException fromDioException(DioException exception) {
    final response = exception.response;
    final data = response?.data;

    if (data is Map<String, dynamic>) {
      final apiError = ApiErrorModel.fromJson(data);
      final message = _messageFor(apiError);

      if (response?.statusCode == 401) {
        return UnauthorizedException(
          message: message,
          code: apiError.code,
          status: apiError.status,
          apiError: apiError,
        );
      }

      return AppException(
        message: message,
        code: apiError.code,
        status: apiError.status,
        apiError: apiError,
      );
    }

    if (exception.type == DioExceptionType.connectionTimeout ||
        exception.type == DioExceptionType.receiveTimeout ||
        exception.type == DioExceptionType.sendTimeout) {
      return const NetworkException(
        message: 'The request timed out. Please try again.',
        code: 'NETWORK_TIMEOUT',
      );
    }

    if (exception.type == DioExceptionType.connectionError) {
      return const NetworkException(
        message: 'Unable to connect. Check your internet connection.',
        code: 'NETWORK_UNAVAILABLE',
      );
    }

    if (response?.statusCode == 401) {
      return const UnauthorizedException(
        message: 'Invalid credentials or expired session.',
        code: 'UNAUTHORIZED',
        status: 401,
      );
    }

    return const AppException(
      message: 'Unexpected error. Please try again.',
      code: 'UNEXPECTED_ERROR',
    );
  }

  static String _messageFor(ApiErrorModel error) {
    return switch (error.code) {
      'IDENTITY_001' => 'A user with this email already exists.',
      'IDENTITY_002' => 'Invalid email or password.',
      'IDENTITY_003' => 'Invalid email or password.',
      'FINANCE_005' =>
        'This system category is managed by Atlas and cannot be changed here.',
      'VALIDATION_001' => error.message,
      _ => error.message.isNotEmpty ? error.message : 'Unexpected error.',
    };
  }
}
