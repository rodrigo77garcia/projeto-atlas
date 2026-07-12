class ApiErrorModel {
  const ApiErrorModel({
    required this.timestamp,
    required this.status,
    required this.code,
    required this.error,
    required this.message,
    required this.path,
    required this.traceId,
  });

  factory ApiErrorModel.fromJson(Map<String, dynamic> json) {
    return ApiErrorModel(
      timestamp: json['timestamp'] as String? ?? '',
      status: json['status'] as int? ?? 0,
      code: json['code'] as String? ?? 'UNKNOWN',
      error: json['error'] as String? ?? 'Unexpected error',
      message: json['message'] as String? ?? 'Unexpected error',
      path: json['path'] as String? ?? '',
      traceId: json['traceId'] as String? ?? '',
    );
  }

  final String timestamp;
  final int status;
  final String code;
  final String error;
  final String message;
  final String path;
  final String traceId;
}
