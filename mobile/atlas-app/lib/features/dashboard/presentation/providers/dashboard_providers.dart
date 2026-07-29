import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../../core/error/app_exception.dart';
import '../../../../core/events/data_change_event.dart';
import '../../../driver/domain/entities/fuel_record.dart';
import '../../../driver/domain/entities/ride.dart';
import '../../../driver/presentation/providers/driver_providers.dart';
import '../../../finance/domain/entities/financial_analytics.dart';
import '../../../finance/presentation/providers/financial_transaction_providers.dart';

enum DashboardStatus { initial, loading, loaded, failure }

class DashboardState {
  const DashboardState(
      {required this.status,
      this.income = 0,
      this.expense = 0,
      this.profit = 0,
      this.distanceKm = 0,
      this.consumptionKmPerLiter = 0,
      this.vehicleCount = 0,
      this.platformCount = 0,
      this.completedRides = 0,
      this.message});
  const DashboardState.initial() : this(status: DashboardStatus.initial);
  final DashboardStatus status;
  final double income;
  final double expense;
  final double profit;
  final double distanceKm;
  final double consumptionKmPerLiter;
  final int vehicleCount;
  final int platformCount;
  final int completedRides;
  final String? message;
}

final dashboardControllerProvider =
    NotifierProvider<DashboardController, DashboardState>(
        DashboardController.new);

class DashboardController extends Notifier<DashboardState> {
  @override
  DashboardState build() {
    ref.listen<DataChangeEvent?>(dataChangeEventProvider, (_, event) {
      if (event != null) load(force: true);
    });
    return const DashboardState.initial();
  }

  Future<void> load({bool force = false}) async {
    if (!force && state.status == DashboardStatus.loaded) return;
    state = const DashboardState(status: DashboardStatus.loading);
    try {
      final finance = ref.read(financialTransactionRepositoryProvider);
      final driver = ref.read(driverRepositoryProvider);
      final values = await Future.wait<dynamic>([
        finance.getSummary(),
        driver.getVehicles(),
        driver.getPlatforms(),
        driver.getRides(),
        driver.getFuelRecords()
      ]);
      final summary = values[0] as FinancialSummary;
      final rides = (values[3] as List<Ride>)
          .where((ride) => ride.status == 'COMPLETED')
          .toList();
      final fuel = values[4] as List<FuelRecord>;
      final distance =
          rides.fold<double>(0, (total, ride) => total + ride.distanceKm);
      final liters =
          fuel.fold<double>(0, (total, record) => total + record.liters);
      state = DashboardState(
          status: DashboardStatus.loaded,
          income: summary.totalIncome,
          expense: summary.totalExpense,
          profit: summary.netBalance,
          distanceKm: distance,
          consumptionKmPerLiter: liters <= 0 ? 0 : distance / liters,
          vehicleCount: (values[1] as List).length,
          platformCount: (values[2] as List).length,
          completedRides: rides.length);
    } on AppException catch (error) {
      state = DashboardState(
          status: DashboardStatus.failure, message: error.message);
    } catch (_) {
      state = const DashboardState(
          status: DashboardStatus.failure,
          message: 'Unable to load dashboard indicators.');
    }
  }
}
