import 'package:dio/dio.dart';
import '../../../../core/error/error_mapper.dart';
import '../../domain/entities/driver_profile.dart';
import '../../domain/repositories/profile_repository.dart';

class ProfileRepositoryImpl implements ProfileRepository {
  const ProfileRepositoryImpl(this._dio);
  final Dio _dio;
  DriverProfile _map(Map<String, dynamic> json) => DriverProfile(
      uuid: json['uuid'] as String,
      workMode: json['workMode'] as String,
      weeklyHours: json['weeklyHours'] as int,
      city: json['city'] as String?);
  @override
  Future<DriverProfile?> getDriverProfile() async {
    try {
      final response =
          await _dio.get<Map<String, dynamic>>('/api/v1/driver/profile');
      return response.statusCode == 204 || response.data == null
          ? null
          : _map(response.data!);
    } on DioException catch (error) {
      throw ErrorMapper.fromDioException(error);
    }
  }

  @override
  Future<DriverProfile> saveDriverProfile(
      {required String workMode,
      required int weeklyHours,
      String? city}) async {
    try {
      final response = await _dio
          .put<Map<String, dynamic>>('/api/v1/driver/profile', data: {
        'workMode': workMode,
        'weeklyHours': weeklyHours,
        'city': city
      });
      return _map(response.data!);
    } on DioException catch (error) {
      throw ErrorMapper.fromDioException(error);
    }
  }
}
