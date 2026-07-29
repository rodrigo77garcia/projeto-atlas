class Ride {
  const Ride(
      {required this.uuid,
      required this.vehicleUuid,
      required this.platformUuid,
      required this.startedAt,
      required this.status,
      required this.active,
      this.finishedAt,
      this.distanceKm = 0,
      this.grossAmount = 0,
      this.tipsAmount = 0,
      this.tollAmount = 0,
      this.notes});
  final String uuid;
  final String vehicleUuid;
  final String platformUuid;
  final DateTime startedAt;
  final DateTime? finishedAt;
  final double distanceKm;
  final double grossAmount;
  final double tipsAmount;
  final double tollAmount;
  final String status;
  final String? notes;
  final bool active;
  factory Ride.fromJson(Map<String, dynamic> json) => Ride(
      uuid: json['uuid'] as String,
      vehicleUuid: json['vehicleUuid'] as String,
      platformUuid: json['platformUuid'] as String,
      startedAt: DateTime.parse(json['startedAt'] as String),
      finishedAt: json['finishedAt'] == null
          ? null
          : DateTime.parse(json['finishedAt'] as String),
      distanceKm: (json['distanceKm'] as num?)?.toDouble() ?? 0,
      grossAmount: (json['grossAmount'] as num?)?.toDouble() ?? 0,
      tipsAmount: (json['tipsAmount'] as num?)?.toDouble() ?? 0,
      tollAmount: (json['tollAmount'] as num?)?.toDouble() ?? 0,
      status: json['status'] as String,
      notes: json['notes'] as String?,
      active: json['active'] as bool? ?? true);
}
