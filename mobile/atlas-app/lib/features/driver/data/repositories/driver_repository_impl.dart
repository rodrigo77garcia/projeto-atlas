import 'package:dio/dio.dart';

import '../../../../core/error/error_mapper.dart';
import '../../domain/entities/driver_platform.dart';
import '../../domain/entities/vehicle.dart';
import '../../domain/entities/ride.dart';
import '../../domain/entities/fuel_record.dart';
import '../../domain/entities/maintenance_record.dart';
import '../../domain/repositories/driver_repository.dart';
import '../datasource/driver_remote_data_source.dart';

class DriverRepositoryImpl implements DriverRepository {
  const DriverRepositoryImpl(this._source);
  final DriverRemoteDataSource _source;
  static const _vehicles = '/api/v1/driver/vehicles';
  static const _platforms = '/api/v1/driver/platforms';
  static const _rides = '/api/v1/driver/rides';
  static const _fuel = '/api/v1/driver/fuel';
  static const _maintenance = '/api/v1/driver/maintenance';
  Future<T> _map<T>(Future<T> Function() operation) async {
    try {
      return await operation();
    } on DioException catch (error) {
      throw ErrorMapper.fromDioException(error);
    }
  }

  @override
  Future<List<Vehicle>> getVehicles() => _map(() async =>
      (await _source.list(_vehicles)).map(Vehicle.fromJson).toList());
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
          required double averageConsumptionKmPerLiter}) =>
      _map(() async => Vehicle.fromJson(await _source.save(
          _vehicles,
          {
            'nickname': nickname,
            'plate': plate,
            'brand': brand,
            'model': model,
            'manufactureYear': manufactureYear,
            'modelYear': modelYear,
            'fuelType': fuelType,
            'averageConsumptionKmPerLiter': averageConsumptionKmPerLiter
          },
          uuid: uuid)));
  @override
  Future<void> deleteVehicle(String uuid) =>
      _map(() => _source.delete(_vehicles, uuid));
  @override
  Future<List<DriverPlatform>> getPlatforms() => _map(() async =>
      (await _source.list(_platforms)).map(DriverPlatform.fromJson).toList());
  @override
  Future<DriverPlatform> savePlatform({String? uuid, required String name}) =>
      _map(() async => DriverPlatform.fromJson(
          await _source.save(_platforms, {'name': name}, uuid: uuid)));
  @override
  Future<void> deletePlatform(String uuid) =>
      _map(() => _source.delete(_platforms, uuid));

  @override
  Future<List<Ride>> getRides() => _map(
      () async => (await _source.list(_rides)).map(Ride.fromJson).toList());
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
      _map(() async => Ride.fromJson(await _source.save(
          _rides,
          {
            'vehicleUuid': vehicleUuid,
            'platformUuid': platformUuid,
            'startedAt': startedAt.toUtc().toIso8601String(),
            'finishedAt': finishedAt?.toUtc().toIso8601String(),
            'distanceKm': distanceKm,
            'grossAmount': grossAmount,
            'tipsAmount': tipsAmount,
            'tollAmount': tollAmount,
            'notes': notes
          },
          uuid: uuid)));
  @override
  Future<Ride> completeRide(String uuid,
          {required DateTime finishedAt,
          required double distanceKm,
          required double grossAmount,
          required double tipsAmount,
          required double tollAmount}) =>
      _map(() async =>
          Ride.fromJson(await _source.save('$_rides/$uuid/complete', {
            'finishedAt': finishedAt.toUtc().toIso8601String(),
            'distanceKm': distanceKm,
            'grossAmount': grossAmount,
            'tipsAmount': tipsAmount,
            'tollAmount': tollAmount
          })));
  @override
  Future<Ride> cancelRide(String uuid) => _map(() async =>
      Ride.fromJson(await _source.save('$_rides/$uuid/cancel', const {})));
  @override
  Future<void> deleteRide(String uuid) =>
      _map(() => _source.delete(_rides, uuid));

  @override
  Future<List<FuelRecord>> getFuelRecords() => _map(() async =>
      (await _source.list(_fuel)).map(FuelRecord.fromJson).toList());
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
      _map(() async => FuelRecord.fromJson(await _source.save(
          _fuel,
          {
            'vehicleUuid': vehicleUuid,
            'liters': liters,
            'pricePerLiter': pricePerLiter,
            'totalAmount': totalAmount,
            'odometerKm': odometerKm,
            'occurredAt': occurredAt.toUtc().toIso8601String(),
            'fullTank': fullTank,
            'notes': notes
          },
          uuid: uuid)));
  @override
  Future<void> deleteFuel(String uuid) =>
      _map(() => _source.delete(_fuel, uuid));

  @override
  Future<List<MaintenanceRecord>> getMaintenanceRecords() =>
      _map(() async => (await _source.list(_maintenance))
          .map(MaintenanceRecord.fromJson)
          .toList());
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
      _map(() async => MaintenanceRecord.fromJson(await _source.save(
          _maintenance,
          {
            'vehicleUuid': vehicleUuid,
            'maintenanceType': maintenanceType,
            'description': description,
            'amount': amount,
            'odometerKm': odometerKm,
            'occurredAt': occurredAt.toUtc().toIso8601String(),
            'nextServiceOdometerKm': nextServiceOdometerKm,
            'nextServiceDate': nextServiceDate?.toUtc().toIso8601String(),
            'workshop': workshop,
            'notes': notes
          },
          uuid: uuid)));
  @override
  Future<void> deleteMaintenance(String uuid) =>
      _map(() => _source.delete(_maintenance, uuid));
}
