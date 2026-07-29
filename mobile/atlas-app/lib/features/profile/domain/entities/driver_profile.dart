class DriverProfile {
  const DriverProfile(
      {required this.uuid,
      required this.workMode,
      required this.weeklyHours,
      this.city});
  final String uuid;
  final String workMode;
  final int weeklyHours;
  final String? city;
}
