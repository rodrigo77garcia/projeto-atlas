import 'package:atlas_app/app/atlas_app.dart';
import 'package:atlas_app/app/router/app_router.dart';
import 'package:atlas_app/features/auth/domain/entities/authenticated_user.dart';
import 'package:atlas_app/features/auth/domain/repositories/auth_repository.dart';
import 'package:atlas_app/features/auth/presentation/providers/auth_providers.dart';
import 'package:atlas_app/features/finance/domain/entities/financial_category.dart';
import 'package:atlas_app/features/finance/domain/enums/category_type.dart';
import 'package:atlas_app/features/finance/domain/repositories/financial_category_repository.dart';
import 'package:atlas_app/features/finance/presentation/providers/financial_category_providers.dart';
import 'package:atlas_app/features/finance/domain/entities/financial_analytics.dart';
import 'package:atlas_app/features/finance/domain/entities/financial_transaction.dart';
import 'package:atlas_app/features/finance/domain/enums/transaction_type.dart';
import 'package:atlas_app/features/finance/domain/repositories/financial_transaction_repository.dart';
import 'package:atlas_app/features/finance/presentation/providers/financial_transaction_providers.dart';
import 'package:atlas_app/features/finance/domain/entities/financial_account.dart';
import 'package:atlas_app/features/finance/domain/repositories/financial_account_repository.dart';
import 'package:atlas_app/features/finance/presentation/providers/financial_account_providers.dart';
import 'package:atlas_app/features/driver/domain/entities/driver_platform.dart';
import 'package:atlas_app/features/driver/domain/entities/vehicle.dart';
import 'package:atlas_app/features/driver/domain/entities/ride.dart';
import 'package:atlas_app/features/driver/domain/entities/fuel_record.dart';
import 'package:atlas_app/features/driver/domain/entities/maintenance_record.dart';
import 'package:atlas_app/features/driver/domain/repositories/driver_repository.dart';
import 'package:atlas_app/features/driver/presentation/providers/driver_providers.dart';
import 'package:atlas_app/features/profile/domain/entities/driver_profile.dart';
import 'package:atlas_app/features/profile/domain/repositories/profile_repository.dart';
import 'package:atlas_app/features/profile/presentation/providers/profile_providers.dart';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('authenticated user sees shell and dashboard initially',
      (tester) async {
    await _pumpApp(tester, FakeAuthRepository(hasToken: true));
    await tester.pumpAndSettle();

    expect(find.text('Dashboard'), findsWidgets);
    expect(find.text('Welcome, Ana Atlas'), findsOneWidget);
    expect(find.text('Financial Summary'), findsOneWidget);
  });

  testWidgets('NavigationBar appears on compact width', (tester) async {
    await _pumpApp(
      tester,
      FakeAuthRepository(hasToken: true),
      size: const Size(390, 844),
    );
    await tester.pumpAndSettle();

    expect(find.byType(NavigationBar), findsOneWidget);
    expect(find.byType(NavigationRail), findsNothing);
  });

  testWidgets('NavigationRail appears on wide width', (tester) async {
    await _pumpApp(
      tester,
      FakeAuthRepository(hasToken: true),
      size: const Size(1200, 900),
    );
    await tester.pumpAndSettle();

    expect(find.byType(NavigationRail), findsOneWidget);
    expect(find.byType(NavigationBar), findsNothing);
  });

  testWidgets('navigates to Finance', (tester) async {
    await _pumpApp(tester, FakeAuthRepository(hasToken: true));
    await tester.pumpAndSettle();

    await tester.tap(find.text('Finance').last);
    await tester.pumpAndSettle();

    expect(find.text('Finance'), findsWidgets);
    expect(find.text('Categories'), findsOneWidget);
    expect(find.text('Transactions'), findsOneWidget);
  });

  testWidgets('navigates to Driver', (tester) async {
    await _pumpApp(tester, FakeAuthRepository(hasToken: true));
    await tester.pumpAndSettle();

    await tester.tap(find.text('Driver').last);
    await tester.pumpAndSettle();

    expect(find.text('Driver'), findsWidgets);
    expect(find.text('Vehicles'), findsOneWidget);
    expect(find.text('Maintenance'), findsOneWidget);
  });

  testWidgets('navigates to Profile and shows real user data', (tester) async {
    await _pumpApp(tester, FakeAuthRepository(hasToken: true));
    await tester.pumpAndSettle();

    await tester.tap(find.text('Profile').last);
    await tester.pumpAndSettle();

    expect(find.text('Profile'), findsWidgets);
    expect(find.text('Ana Atlas'), findsOneWidget);
    expect(find.text('ana@atlas.com'), findsOneWidget);
    expect(find.text('Active'), findsOneWidget);
  });

  testWidgets('logout from Profile uses existing auth flow', (tester) async {
    final repository = FakeAuthRepository(hasToken: true);
    await _pumpApp(tester, repository);
    await tester.pumpAndSettle();

    await tester.tap(find.text('Profile').last);
    await tester.pumpAndSettle();
    await tester.tap(find.widgetWithText(FilledButton, 'Logout'));
    await tester.pumpAndSettle();

    expect(repository.logoutCalls, 1);
    expect(find.text('Sign in to continue'), findsOneWidget);
  });

  testWidgets('protected route remains inaccessible without authentication',
      (tester) async {
    await _pumpApp(
      tester,
      FakeAuthRepository(),
      initialLocation: '/finance',
    );
    await tester.pumpAndSettle();

    expect(find.text('Sign in to continue'), findsOneWidget);
    expect(find.text('Summary'), findsNothing);
  });

  testWidgets('direct URL preserves authenticated destination', (tester) async {
    await _pumpApp(
      tester,
      FakeAuthRepository(hasToken: true),
      initialLocation: '/finance',
    );
    await tester.pumpAndSettle();

    expect(find.text('Finance'), findsWidgets);
    expect(find.text('Categories'), findsOneWidget);
  });

  testWidgets('switching tabs keeps a single shell', (tester) async {
    await _pumpApp(tester, FakeAuthRepository(hasToken: true));
    await tester.pumpAndSettle();

    expect(find.byType(NavigationBar), findsOneWidget);

    await tester.tap(find.text('Finance').last);
    await tester.pumpAndSettle();
    await tester.tap(find.text('Driver').last);
    await tester.pumpAndSettle();
    await tester.tap(find.text('Dashboard').last);
    await tester.pumpAndSettle();

    expect(find.byType(NavigationBar), findsOneWidget);
    expect(find.text('Welcome, Ana Atlas'), findsOneWidget);
  });
}

Future<void> _pumpApp(
  WidgetTester tester,
  AuthRepository repository, {
  String initialLocation = '/',
  Size size = const Size(600, 900),
}) async {
  tester.view.physicalSize = size;
  tester.view.devicePixelRatio = 1;
  addTearDown(tester.view.resetPhysicalSize);
  addTearDown(tester.view.resetDevicePixelRatio);

  await tester.pumpWidget(
    ProviderScope(
      overrides: [
        authRepositoryProvider.overrideWithValue(repository),
        appInitialLocationProvider.overrideWithValue(initialLocation),
        financialCategoryRepositoryProvider.overrideWithValue(
          FakeFinancialCategoryRepository(),
        ),
        financialTransactionRepositoryProvider.overrideWithValue(
          FakeFinancialTransactionRepository(),
        ),
        financialAccountRepositoryProvider.overrideWithValue(
          FakeFinancialAccountRepository(),
        ),
        driverRepositoryProvider.overrideWithValue(FakeDriverRepository()),
        profileRepositoryProvider.overrideWithValue(FakeProfileRepository()),
      ],
      child: const AtlasApp(),
    ),
  );
}

class FakeFinancialAccountRepository implements FinancialAccountRepository {
  @override
  Future<List<FinancialAccount>> getAccounts() async => [];
  @override
  Future<FinancialAccount> save(
          {String? uuid,
          required String name,
          required FinancialAccountType type,
          required String currency,
          required double initialBalance,
          required double currentBalance}) =>
      throw UnimplementedError();
  @override
  Future<void> delete(String uuid) => throw UnimplementedError();
}

class FakeProfileRepository implements ProfileRepository {
  @override
  Future<DriverProfile?> getDriverProfile() async => null;
  @override
  Future<DriverProfile> saveDriverProfile(
          {required String workMode,
          required int weeklyHours,
          String? city}) async =>
      DriverProfile(
          uuid: 'profile',
          workMode: workMode,
          weeklyHours: weeklyHours,
          city: city);
}

class FakeDriverRepository implements DriverRepository {
  @override
  Future<List<Vehicle>> getVehicles() async => [];
  @override
  Future<List<DriverPlatform>> getPlatforms() async => [];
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
  Future<List<Ride>> getRides() async => [];
  @override
  Future<List<FuelRecord>> getFuelRecords() async => [];
  @override
  Future<List<MaintenanceRecord>> getMaintenanceRecords() async => [];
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

class FakeFinancialTransactionRepository
    implements FinancialTransactionRepository {
  @override
  Future<List<FinancialTransaction>> getTransactions() async => [];
  @override
  Future<FinancialSummary> getSummary() async =>
      const FinancialSummary(totalIncome: 0, totalExpense: 0, netBalance: 0);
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

class FakeAuthRepository implements AuthRepository {
  FakeAuthRepository({this.hasToken = false});

  bool hasToken;
  int logoutCalls = 0;

  static const user = AuthenticatedUser(
    uuid: 'user-uuid',
    name: 'Ana Atlas',
    email: 'ana@atlas.com',
    enabled: true,
  );

  @override
  Future<AuthenticatedUser> getCurrentUser() async {
    return user;
  }

  @override
  Future<bool> hasStoredToken() async {
    return hasToken;
  }

  @override
  Future<AuthenticatedUser> updateProfile(
          {required String name, required String email}) async =>
      AuthenticatedUser(
          uuid: user.uuid, name: name, email: email, enabled: user.enabled);

  @override
  Future<AuthenticatedUser> login({
    required String email,
    required String password,
  }) async {
    hasToken = true;
    return user;
  }

  @override
  Future<void> logout() async {
    logoutCalls += 1;
    hasToken = false;
  }

  @override
  Future<AuthenticatedUser> register({
    required String name,
    required String email,
    required String password,
  }) async {
    hasToken = true;
    return user;
  }
}

class FakeFinancialCategoryRepository implements FinancialCategoryRepository {
  @override
  Future<List<FinancialCategory>> getCategories() async {
    return <FinancialCategory>[];
  }

  @override
  Future<FinancialCategory> getCategory(String uuid) {
    throw UnimplementedError();
  }

  @override
  Future<FinancialCategory> createCategory({
    required String name,
    required CategoryType type,
    String? description,
    String? icon,
    String? color,
  }) {
    throw UnimplementedError();
  }

  @override
  Future<FinancialCategory> updateCategory({
    required String uuid,
    required String name,
    required CategoryType type,
    String? description,
    String? icon,
    String? color,
  }) {
    throw UnimplementedError();
  }

  @override
  Future<void> deleteCategory(String uuid) {
    throw UnimplementedError();
  }
}
