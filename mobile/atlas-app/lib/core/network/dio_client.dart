import 'package:dio/dio.dart';

import '../config/app_config.dart';
import 'auth_interceptor.dart';

class DioClient {
  DioClient({
    required AuthInterceptor authInterceptor,
  }) : dio = Dio(
          BaseOptions(
            baseUrl: AppConfig.apiBaseUrl,
            connectTimeout: const Duration(seconds: 10),
            receiveTimeout: const Duration(seconds: 20),
            sendTimeout: const Duration(seconds: 10),
            headers: const <String, Object>{
              'Accept': 'application/json',
              'Content-Type': 'application/json',
            },
          ),
        ) {
    dio.interceptors.add(authInterceptor);
  }

  final Dio dio;
}
