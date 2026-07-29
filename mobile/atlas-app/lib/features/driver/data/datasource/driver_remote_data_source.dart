import 'package:dio/dio.dart';

class DriverRemoteDataSource {
  const DriverRemoteDataSource(this._dio);
  final Dio _dio;
  Future<List<Map<String, dynamic>>> list(String path) async =>
      (await _dio.get<List<dynamic>>(path)).data!.cast<Map<String, dynamic>>();
  Future<Map<String, dynamic>> save(String path, Map<String, dynamic> data,
      {String? uuid}) async {
    final response = uuid == null
        ? await _dio.post<Map<String, dynamic>>(path, data: data)
        : await _dio.put<Map<String, dynamic>>('$path/$uuid', data: data);
    return response.data!;
  }

  Future<void> delete(String path, String uuid) =>
      _dio.delete<void>('$path/$uuid');
}
