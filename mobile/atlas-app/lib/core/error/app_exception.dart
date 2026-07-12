import 'api_error_model.dart';

class AppException implements Exception {
  const AppException({
    required this.message,
    this.code,
    this.status,
    this.apiError,
  });

  final String message;
  final String? code;
  final int? status;
  final ApiErrorModel? apiError;

  @override
  String toString() => message;
}

class NetworkException extends AppException {
  const NetworkException({
    required super.message,
    super.code,
    super.status,
    super.apiError,
  });
}

class UnauthorizedException extends AppException {
  const UnauthorizedException({
    required super.message,
    super.code,
    super.status,
    super.apiError,
  });
}
