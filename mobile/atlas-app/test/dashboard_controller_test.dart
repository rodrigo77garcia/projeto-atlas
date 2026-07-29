import 'package:atlas_app/features/dashboard/presentation/providers/dashboard_providers.dart';
import 'package:atlas_app/features/driver/domain/entities/driver_platform.dart';
import 'package:atlas_app/features/driver/domain/entities/fuel_record.dart';
import 'package:atlas_app/features/driver/domain/entities/maintenance_record.dart';
import 'package:atlas_app/features/driver/domain/entities/ride.dart';
import 'package:atlas_app/features/driver/domain/entities/vehicle.dart';
import 'package:atlas_app/features/driver/domain/repositories/driver_repository.dart';
import 'package:atlas_app/features/driver/presentation/providers/driver_providers.dart';
import 'package:atlas_app/features/finance/domain/entities/financial_analytics.dart';
import 'package:atlas_app/features/finance/domain/entities/financial_transaction.dart';
import 'package:atlas_app/features/finance/domain/enums/transaction_type.dart';
import 'package:atlas_app/features/finance/domain/repositories/financial_transaction_repository.dart';
import 'package:atlas_app/features/finance/presentation/providers/financial_transaction_providers.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('combines finance and driver metrics', () async {
    final container = ProviderContainer(overrides: [
      financialTransactionRepositoryProvider
          .overrideWithValue(_FinanceRepository()),
      driverRepositoryProvider.overrideWithValue(_DriverRepository()),
    ]);
    addTearDown(container.dispose);
    await container.read(dashboardControllerProvider.notifier).load();
    final state = container.read(dashboardControllerProvider);
    expect(state.status, DashboardStatus.loaded);
    expect(state.income, 1000);
    expect(state.profit, 600);
    expect(state.distanceKm, 120);
    expect(state.consumptionKmPerLiter, 12);
    expect(state.vehicleCount, 1);
    expect(state.platformCount, 1);
  });
}

class _FinanceRepository implements FinancialTransactionRepository {
  @override
  Future<FinancialSummary> getSummary() async => const FinancialSummary(
      totalIncome: 1000, totalExpense: 400, netBalance: 600);
  @override
  Future<List<FinancialTransaction>> getTransactions() async => [];
  @override
  Future<List<CategorySummary>> getCategorySummary() async => [];
  @override
  Future<List<MonthlySummary>> getMonthlySummary() async => [];
  @override
  Future<FinancialTransaction> create(
          {required String categoryUuid,
          required double amount,
          required TransactionType type,
          required DateTime occurredAt,
          String? description}) =>
      throw UnimplementedError();
  @override
  Future<FinancialTransaction> update(
          {required String uuid,
          required String categoryUuid,
          required double amount,
          required TransactionType type,
          required DateTime occurredAt,
          String? description}) =>
      throw UnimplementedError();
  @override
  Future<void> delete(String uuid) => throw UnimplementedError();
}

class _DriverRepository implements DriverRepository {
  @override
  Future<List<Vehicle>> getVehicles() async => [
        const Vehicle(
            uuid: 'v',
            nickname: 'Car',
            brand: 'Brand',
            model: 'Model',
            manufactureYear: 2024,
            modelYear: 2025,
            fuelType: 'FLEX',
            averageConsumptionKmPerLiter: 12,
            active: true)
      ];
  @override
  Future<List<DriverPlatform>> getPlatforms() async =>
      [const DriverPlatform(uuid: 'p', name: 'Uber', active: true)];
  @override
  Future<List<Ride>> getRides() async => [
        Ride(
            uuid: 'r',
            vehicleUuid: 'v',
            platformUuid: 'p',
            startedAt: DateTime.utc(2026),
            status: 'COMPLETED',
            active: true,
            distanceKm: 120)
      ];
  @override
  Future<List<FuelRecord>> getFuelRecords() async => [
        FuelRecord(
            uuid: 'f',
            vehicleUuid: 'v',
            liters: 10,
            pricePerLiter: 5,
            totalAmount: 50,
            odometerKm: 1000,
            occurredAt: DateTime.utc(2026),
            fullTank: true,
            active: true)
      ];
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
          required double averageConsumptionKmPerLiter}) =>
      throw UnimplementedError();
  @override
  Future<void> deleteVehicle(String uuid) => throw UnimplementedError();
  @override
  Future<DriverPlatform> savePlatform({String? uuid, required String name}) =>
      throw UnimplementedError();
  @override
  Future<void> deletePlatform(String uuid) => throw UnimplementedError();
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
