import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../../core/error/app_exception.dart';
import '../../../../core/network/network_providers.dart';
import '../../../../core/events/data_change_event.dart';
import '../../data/datasource/driver_remote_data_source.dart';
import '../../data/repositories/driver_repository_impl.dart';
import '../../domain/entities/driver_platform.dart';
import '../../domain/entities/vehicle.dart';
import '../../domain/entities/ride.dart';
import '../../domain/entities/fuel_record.dart';
import '../../domain/entities/maintenance_record.dart';
import '../../domain/repositories/driver_repository.dart';

enum DriverStatus { initial, loading, loaded, failure }

class DriverState {
  const DriverState(
      {required this.status,
      this.vehicles = const [],
      this.platforms = const [],
      this.rides = const [],
      this.fuelRecords = const [],
      this.maintenanceRecords = const [],
      this.message,
      this.isMutating = false});
  const DriverState.initial() : this(status: DriverStatus.initial);
  final DriverStatus status;
  final List<Vehicle> vehicles;
  final List<DriverPlatform> platforms;
  final List<Ride> rides;
  final List<FuelRecord> fuelRecords;
  final List<MaintenanceRecord> maintenanceRecords;
  final String? message;
  final bool isMutating;
  DriverState copyWith(
          {DriverStatus? status,
          List<Vehicle>? vehicles,
          List<DriverPlatform>? platforms,
          List<Ride>? rides,
          List<FuelRecord>? fuelRecords,
          List<MaintenanceRecord>? maintenanceRecords,
          String? message,
          bool? isMutating}) =>
      DriverState(
          status: status ?? this.status,
          vehicles: vehicles ?? this.vehicles,
          platforms: platforms ?? this.platforms,
          rides: rides ?? this.rides,
          fuelRecords: fuelRecords ?? this.fuelRecords,
          maintenanceRecords: maintenanceRecords ?? this.maintenanceRecords,
          message: message,
          isMutating: isMutating ?? this.isMutating);
}

final driverRemoteDataSourceProvider =
    Provider((ref) => DriverRemoteDataSource(ref.watch(dioProvider)));
final driverRepositoryProvider = Provider<DriverRepository>(
    (ref) => DriverRepositoryImpl(ref.watch(driverRemoteDataSourceProvider)));
final driverControllerProvider =
    NotifierProvider<DriverController, DriverState>(DriverController.new);

class DriverController extends Notifier<DriverState> {
  @override
  DriverState build() => const DriverState.initial();
  DriverRepository get _repository => ref.read(driverRepositoryProvider);
  Future<void> load({bool force = false}) async {
    if (!force && state.status == DriverStatus.loaded) return;
    state = state.copyWith(status: DriverStatus.loading);
    try {
      final results = await Future.wait<dynamic>([
        _repository.getVehicles(),
        _repository.getPlatforms(),
        _repository.getRides(),
        _repository.getFuelRecords(),
        _repository.getMaintenanceRecords(),
      ]);
      state = DriverState(
          status: DriverStatus.loaded,
          vehicles: results[0],
          platforms: results[1],
          rides: results[2],
          fuelRecords: results[3],
          maintenanceRecords: results[4]);
    } on AppException catch (error) {
      state = DriverState(status: DriverStatus.failure, message: error.message);
    } catch (_) {
      state = const DriverState(
          status: DriverStatus.failure, message: 'Unable to load driver data.');
    }
  }

  Future<String?> saveVehicle(
          {String? uuid,
          required String nickname,
          String? plate,
          required String brand,
          required String model,
          required int manufactureYear,
          required int modelYear,
          required String fuelType,
          required double consumption}) =>
      _mutate(() => _repository.saveVehicle(
          uuid: uuid,
          nickname: nickname,
          plate: plate,
          brand: brand,
          model: model,
          manufactureYear: manufactureYear,
          modelYear: modelYear,
          fuelType: fuelType,
          averageConsumptionKmPerLiter: consumption));
  Future<String?> deleteVehicle(String uuid) =>
      _mutate(() => _repository.deleteVehicle(uuid));
  Future<String?> savePlatform({String? uuid, required String name}) =>
      _mutate(() => _repository.savePlatform(uuid: uuid, name: name));
  Future<String?> deletePlatform(String uuid) =>
      _mutate(() => _repository.deletePlatform(uuid));
  Future<String?> saveRide(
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
      _mutate(
          () => _repository.saveRide(
              uuid: uuid,
              vehicleUuid: vehicleUuid,
              platformUuid: platformUuid,
              startedAt: startedAt,
              finishedAt: finishedAt,
              distanceKm: distanceKm,
              grossAmount: grossAmount,
              tipsAmount: tipsAmount,
              tollAmount: tollAmount,
              notes: notes),
          financeChanged: true);
  Future<String?> completeRide(String uuid,
          {required DateTime finishedAt,
          required double distanceKm,
          required double grossAmount,
          required double tipsAmount,
          required double tollAmount}) =>
      _mutate(
          () => _repository.completeRide(uuid,
              finishedAt: finishedAt,
              distanceKm: distanceKm,
              grossAmount: grossAmount,
              tipsAmount: tipsAmount,
              tollAmount: tollAmount),
          financeChanged: true);
  Future<String?> cancelRide(String uuid) =>
      _mutate(() => _repository.cancelRide(uuid), financeChanged: true);
  Future<String?> deleteRide(String uuid) =>
      _mutate(() => _repository.deleteRide(uuid), financeChanged: true);
  Future<String?> saveFuel(
          {String? uuid,
          required String vehicleUuid,
          required double liters,
          required double pricePerLiter,
          required double totalAmount,
          required double odometerKm,
          required DateTime occurredAt,
          required bool fullTank,
          String? notes}) =>
      _mutate(
          () => _repository.saveFuel(
              uuid: uuid,
              vehicleUuid: vehicleUuid,
              liters: liters,
              pricePerLiter: pricePerLiter,
              totalAmount: totalAmount,
              odometerKm: odometerKm,
              occurredAt: occurredAt,
              fullTank: fullTank,
              notes: notes),
          financeChanged: true);
  Future<String?> deleteFuel(String uuid) =>
      _mutate(() => _repository.deleteFuel(uuid), financeChanged: true);
  Future<String?> saveMaintenance(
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
      _mutate(
          () => _repository.saveMaintenance(
              uuid: uuid,
              vehicleUuid: vehicleUuid,
              maintenanceType: maintenanceType,
              description: description,
              amount: amount,
              odometerKm: odometerKm,
              occurredAt: occurredAt,
              nextServiceOdometerKm: nextServiceOdometerKm,
              nextServiceDate: nextServiceDate,
              workshop: workshop,
              notes: notes),
          financeChanged: true);
  Future<String?> deleteMaintenance(String uuid) =>
      _mutate(() => _repository.deleteMaintenance(uuid), financeChanged: true);
  Future<String?> _mutate(Future<Object?> Function() operation,
      {bool financeChanged = false}) async {
    state = state.copyWith(isMutating: true);
    try {
      await operation();
      ref.read(dataChangeEventProvider.notifier).publish(DataDomain.driver);
      if (financeChanged) {
        ref.read(dataChangeEventProvider.notifier).publish(DataDomain.finance);
      }
      state = state.copyWith(isMutating: false, status: DriverStatus.initial);
      await load(force: true);
      return null;
    } on AppException catch (error) {
      state = state.copyWith(isMutating: false, message: error.message);
      return error.message;
    }
  }
}
