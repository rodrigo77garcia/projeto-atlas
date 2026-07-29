class FuelRecord {
  const FuelRecord(
      {required this.uuid,
      required this.vehicleUuid,
      required this.liters,
      required this.pricePerLiter,
      required this.totalAmount,
      required this.odometerKm,
      required this.occurredAt,
      required this.fullTank,
      required this.active,
      this.notes});
  final String uuid;
  final String vehicleUuid;
  final double liters;
  final double pricePerLiter;
  final double totalAmount;
  final double odometerKm;
  final DateTime occurredAt;
  final bool fullTank;
  final String? notes;
  final bool active;
  factory FuelRecord.fromJson(Map<String, dynamic> json) => FuelRecord(
      uuid: json['uuid'] as String,
      vehicleUuid: json['vehicleUuid'] as String,
      liters: (json['liters'] as num).toDouble(),
      pricePerLiter: (json['pricePerLiter'] as num).toDouble(),
      totalAmount: (json['totalAmount'] as num).toDouble(),
      odometerKm: (json['odometerKm'] as num).toDouble(),
      occurredAt: DateTime.parse(json['occurredAt'] as String),
      fullTank: json['fullTank'] as bool,
      active: json['active'] as bool? ?? true,
      notes: json['notes'] as String?);
}
