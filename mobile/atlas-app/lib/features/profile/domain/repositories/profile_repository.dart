import '../entities/driver_profile.dart';

abstract interface class ProfileRepository {
  Future<DriverProfile?> getDriverProfile();
  Future<DriverProfile> saveDriverProfile(
      {required String workMode, required int weeklyHours, String? city});
}
