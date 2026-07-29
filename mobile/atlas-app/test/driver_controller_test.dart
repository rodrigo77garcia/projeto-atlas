import 'package:atlas_app/features/driver/domain/entities/driver_platform.dart';
import 'package:atlas_app/features/driver/domain/entities/vehicle.dart';
import 'package:atlas_app/features/driver/domain/entities/ride.dart';
import 'package:atlas_app/features/driver/domain/entities/fuel_record.dart';
import 'package:atlas_app/features/driver/domain/entities/maintenance_record.dart';
import 'package:atlas_app/features/driver/domain/repositories/driver_repository.dart';
import 'package:atlas_app/features/driver/presentation/providers/driver_providers.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('loads vehicles and platforms together', () async {
    final repository = FakeDriverRepository();
    final container = ProviderContainer(overrides: [
      driverRepositoryProvider.overrideWithValue(repository),
    ]);
    addTearDown(container.dispose);

    await container.read(driverControllerProvider.notifier).load();
    final state = container.read(driverControllerProvider);

    expect(state.status, DriverStatus.loaded);
    expect(state.vehicles.single.nickname, 'Atlas Car');
    expect(state.platforms.single.name, 'Uber');
  });

  test('vehicle mutation refreshes driver state', () async {
    final repository = FakeDriverRepository();
    final container = ProviderContainer(overrides: [
      driverRepositoryProvider.overrideWithValue(repository),
    ]);
    addTearDown(container.dispose);
    final controller = container.read(driverControllerProvider.notifier);
    await controller.load();

    final error = await controller.saveVehicle(
        nickname: 'Work Car',
        brand: 'Fiat',
        model: 'Argo',
        manufactureYear: 2024,
        modelYear: 2025,
        fuelType: 'FLEX',
        consumption: 12);

    expect(error, isNull);
    expect(container.read(driverControllerProvider).vehicles.last.nickname,
        'Work Car');
  });
}

class FakeDriverRepository implements DriverRepository {
  List<Vehicle> vehicles = [
    const Vehicle(
        uuid: 'vehicle-1',
        nickname: 'Atlas Car',
        brand: 'Toyota',
        model: 'Corolla',
        manufactureYear: 2022,
        modelYear: 2023,
        fuelType: 'FLEX',
        averageConsumptionKmPerLiter: 11,
        active: true)
  ];
  List<DriverPlatform> platforms = [
    const DriverPlatform(uuid: 'platform-1', name: 'Uber', active: true)
  ];
  @override
  Future<List<Vehicle>> getVehicles() async => [...vehicles];
  @override
  Future<List<DriverPlatform>> getPlatforms() async => [...platforms];
  @override
  Future<List<Ride>> getRides() async => [];
  @override
  Future<List<FuelRecord>> getFuelRecords() async => [];
  @override
  Future<List<MaintenanceRecord>> getMaintenanceRecords() async => [];
  @override
  Future<Vehicle> saveVehicle(
      {String? uuid,
      required String nickname,
      String? plate,
      required String brand,
      required String model,
      required int manufactureYear,
      required int modelYear,
      required String fuelType,
      required double averageConsumptionKmPerLiter}) async {
    final value = Vehicle(
        uuid: uuid ?? 'vehicle-2',
        nickname: nickname,
        plate: plate,
        brand: brand,
        model: model,
        manufactureYear: manufactureYear,
        modelYear: modelYear,
        fuelType: fuelType,
        averageConsumptionKmPerLiter: averageConsumptionKmPerLiter,
        active: true);
    vehicles = [...vehicles.where((item) => item.uuid != uuid), value];
    return value;
  }

  @override
  Future<void> deleteVehicle(String uuid) async {
    vehicles = vehicles.where((item) => item.uuid != uuid).toList();
  }

  @override
  Future<DriverPlatform> savePlatform(
      {String? uuid, required String name}) async {
    final value =
        DriverPlatform(uuid: uuid ?? 'platform-2', name: name, active: true);
    platforms = [...platforms.where((item) => item.uuid != uuid), value];
    return value;
  }

  @override
  Future<void> deletePlatform(String uuid) async {
    platforms = platforms.where((item) => item.uuid != uuid).toList();
  }

  @override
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
          String? notes}) =>
      throw UnimplementedError();
  @override
  Future<Ride> completeRide(String uuid,
          {required DateTime finishedAt,
          required double distanceKm,
          required double grossAmount,
          required double tipsAmount,
          required double tollAmount}) =>
      throw UnimplementedError();
  @override
  Future<Ride> cancelRide(String uuid) => throw UnimplementedError();
  @override
  Future<void> deleteRide(String uuid) => throw UnimplementedError();
  @override
  Future<FuelRecord> saveFuel(
          {String? uuid,
          required String vehicleUuid,
          required double liters,
          required double pricePerLiter,
          required double totalAmount,
          required double odometerKm,
          required DateTime occurredAt,
          required bool fullTank,
          String? notes}) =>
      throw UnimplementedError();
  @override
  Future<void> deleteFuel(String uuid) => throw UnimplementedError();
  @override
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
          String? notes}) =>
      throw UnimplementedError();
  @override
  Future<void> deleteMaintenance(String uuid) => throw UnimplementedError();
}
