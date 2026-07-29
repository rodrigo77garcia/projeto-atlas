class DriverPlatform {
  const DriverPlatform(
      {required this.uuid, required this.name, required this.active});
  final String uuid;
  final String name;
  final bool active;
  factory DriverPlatform.fromJson(Map<String, dynamic> json) => DriverPlatform(
      uuid: json['uuid'] as String,
      name: json['name'] as String,
      active: json['active'] as bool? ?? true);
}
