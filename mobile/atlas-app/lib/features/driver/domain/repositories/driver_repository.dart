import '../entities/driver_platform.dart';
import '../entities/vehicle.dart';
import '../entities/ride.dart';
import '../entities/fuel_record.dart';
import '../entities/maintenance_record.dart';

abstract class DriverRepository {
  Future<List<Vehicle>> getVehicles();
  Future<Vehicle> saveVehicle(
      {String? uuid,
      required String nickname,
      String? plate,
      required String brand,
      required String model,
      required int manufactureYear,
      required int modelYear,
      required String fuelType,
      required double averageConsumptionKmPerLiter});
  Future<void> deleteVehicle(String uuid);
  Future<List<DriverPlatform>> getPlatforms();
  Future<DriverPlatform> savePlatform({String? uuid, required String name});
  Future<void> deletePlatform(String uuid);
  Future<List<Ride>> getRides();
  Future<Ride> saveRide(
      {String? uuid,
      required String vehicleUuid,
      required String platformUuid,
      required DateTime startedAt,
      DateTime? finishedAt,
      double? distanceKm,
      double? grossAmount,
      double? tipsAmount,
      double? tollAmount,
      String? notes});
  Future<Ride> completeRide(String uuid,
      {required DateTime finishedAt,
      required double distanceKm,
      required double grossAmount,
      required double tipsAmount,
      required double tollAmount});
  Future<Ride> cancelRide(String uuid);
  Future<void> deleteRide(String uuid);
  Future<List<FuelRecord>> getFuelRecords();
  Future<FuelRecord> saveFuel(
      {String? uuid,
      required String vehicleUuid,
      required double liters,
      required double pricePerLiter,
      required double totalAmount,
      required double odometerKm,
      required DateTime occurredAt,
      required bool fullTank,
      String? notes});
  Future<void> deleteFuel(String uuid);
  Future<List<MaintenanceRecord>> getMaintenanceRecords();
  Future<MaintenanceRecord> saveMaintenance(
      {String? uuid,
      required String vehicleUuid,
      required String maintenanceType,
      String? description,
      required double amount,
      required double odometerKm,
      required DateTime occurredAt,
      double? nextServiceOdometerKm,
      DateTime? nextServiceDate,
      String? workshop,
      String? notes});
  Future<void> deleteMaintenance(String uuid);
}
