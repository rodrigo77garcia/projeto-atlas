class Vehicle {
  const Vehicle(
      {required this.uuid,
      required this.nickname,
      required this.brand,
      required this.model,
      required this.manufactureYear,
      required this.modelYear,
      required this.fuelType,
      required this.averageConsumptionKmPerLiter,
      required this.active,
      this.plate});
  final String uuid;
  final String nickname;
  final String? plate;
  final String brand;
  final String model;
  final int manufactureYear;
  final int modelYear;
  final String fuelType;
  final double averageConsumptionKmPerLiter;
  final bool active;
  factory Vehicle.fromJson(Map<String, dynamic> json) => Vehicle(
      uuid: json['uuid'] as String,
      nickname: json['nickname'] as String,
      plate: json['plate'] as String?,
      brand: json['brand'] as String,
      model: json['model'] as String,
      manufactureYear: json['manufactureYear'] as int,
      modelYear: json['modelYear'] as int,
      fuelType: json['fuelType'] as String,
      averageConsumptionKmPerLiter:
          (json['averageConsumptionKmPerLiter'] as num).toDouble(),
      active: json['active'] as bool? ?? true);
}
