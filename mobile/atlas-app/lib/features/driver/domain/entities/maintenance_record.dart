class MaintenanceRecord {
  const MaintenanceRecord(
      {required this.uuid,
      required this.vehicleUuid,
      required this.maintenanceType,
      required this.amount,
      required this.odometerKm,
      required this.occurredAt,
      required this.active,
      this.description,
      this.nextServiceOdometerKm,
      this.nextServiceDate,
      this.workshop,
      this.notes});
  final String uuid;
  final String vehicleUuid;
  final String maintenanceType;
  final String? description;
  final double amount;
  final double odometerKm;
  final DateTime occurredAt;
  final double? nextServiceOdometerKm;
  final DateTime? nextServiceDate;
  final String? workshop;
  final String? notes;
  final bool active;
  factory MaintenanceRecord.fromJson(Map<String, dynamic> json) =>
      MaintenanceRecord(
          uuid: json['uuid'] as String,
          vehicleUuid: json['vehicleUuid'] as String,
          maintenanceType: json['maintenanceType'] as String,
          description: json['description'] as String?,
          amount: (json['amount'] as num).toDouble(),
          odometerKm: (json['odometerKm'] as num).toDouble(),
          occurredAt: DateTime.parse(json['occurredAt'] as String),
          nextServiceOdometerKm:
              (json['nextServiceOdometerKm'] as num?)?.toDouble(),
          nextServiceDate: json['nextServiceDate'] == null
              ? null
              : DateTime.parse(json['nextServiceDate'] as String),
          workshop: json['workshop'] as String?,
          notes: json['notes'] as String?,
          active: json['active'] as bool? ?? true);
}
