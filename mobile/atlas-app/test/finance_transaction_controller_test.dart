import 'package:atlas_app/features/finance/domain/entities/financial_analytics.dart';
import 'package:atlas_app/features/finance/domain/entities/financial_transaction.dart';
import 'package:atlas_app/features/finance/domain/enums/transaction_source.dart';
import 'package:atlas_app/features/finance/domain/enums/transaction_type.dart';
import 'package:atlas_app/features/finance/domain/repositories/financial_transaction_repository.dart';
import 'package:atlas_app/features/finance/presentation/providers/financial_transaction_providers.dart';
import 'package:atlas_app/features/finance/presentation/providers/financial_transaction_state.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('load combines transactions and analytics and sorts newest first',
      () async {
    final repository = FakeTransactionRepository(transactions: [
      _transaction('old', DateTime.utc(2026, 1, 1), TransactionType.expense),
      _transaction('new', DateTime.utc(2026, 2, 1), TransactionType.income),
    ]);
    final container = ProviderContainer(overrides: [
      financialTransactionRepositoryProvider.overrideWithValue(repository),
    ]);
    addTearDown(container.dispose);

    await container
        .read(financialTransactionControllerProvider.notifier)
        .load();
    final state = container.read(financialTransactionControllerProvider);

    expect(state.status, FinancialTransactionStatus.loaded);
    expect(state.transactions.first.uuid, 'new');
    expect(state.summary?.netBalance, 60);
    expect(repository.analyticsCalls, 3);
  });

  test('search and type filters compose without mutating source data',
      () async {
    final repository = FakeTransactionRepository(transactions: [
      _transaction('1', DateTime.utc(2026, 1, 1), TransactionType.expense,
          description: 'Fuel'),
      _transaction('2', DateTime.utc(2026, 1, 2), TransactionType.income,
          description: 'Uber ride'),
    ]);
    final container = ProviderContainer(overrides: [
      financialTransactionRepositoryProvider.overrideWithValue(repository),
    ]);
    addTearDown(container.dispose);
    final controller =
        container.read(financialTransactionControllerProvider.notifier);
    await controller.load();

    controller.search('ride');
    controller.filter(TransactionType.income);
    controller.period(
      from: DateTime(2026, 1, 1),
      to: DateTime(2026, 1, 2),
    );
    final state = container.read(financialTransactionControllerProvider);

    expect(state.visibleTransactions.map((item) => item.uuid), ['2']);
    expect(state.transactions, hasLength(2));
  });

  test('save reloads transactions and analytics', () async {
    final repository = FakeTransactionRepository();
    final container = ProviderContainer(overrides: [
      financialTransactionRepositoryProvider.overrideWithValue(repository),
    ]);
    addTearDown(container.dispose);
    final controller =
        container.read(financialTransactionControllerProvider.notifier);
    await controller.load();

    final error = await controller.save(
        categoryUuid: 'category',
        amount: 25,
        type: TransactionType.expense,
        occurredAt: DateTime.utc(2026, 3, 1),
        description: 'Oil');

    expect(error, isNull);
    expect(repository.transactions, hasLength(1));
    expect(container.read(financialTransactionControllerProvider).status,
        FinancialTransactionStatus.loaded);
  });
}

FinancialTransaction _transaction(
        String uuid, DateTime date, TransactionType type,
        {String? description}) =>
    FinancialTransaction(
        uuid: uuid,
        categoryUuid: 'category',
        amount: 20,
        type: type,
        source: TransactionSource.manual,
        occurredAt: date,
        active: true,
        description: description);

class FakeTransactionRepository implements FinancialTransactionRepository {
  FakeTransactionRepository({this.transactions = const []});
  List<FinancialTransaction> transactions;
  int analyticsCalls = 0;

  @override
  Future<List<FinancialTransaction>> getTransactions() async =>
      [...transactions];
  @override
  Future<FinancialSummary> getSummary() async {
    analyticsCalls++;
    return const FinancialSummary(
        totalIncome: 100, totalExpense: 40, netBalance: 60);
  }

  @override
  Future<List<CategorySummary>> getCategorySummary() async {
    analyticsCalls++;
    return [];
  }

  @override
  Future<List<MonthlySummary>> getMonthlySummary() async {
    analyticsCalls++;
    return [];
  }

  @override
  Future<FinancialTransaction> create(
      {required String categoryUuid,
      required double amount,
      required TransactionType type,
      required DateTime occurredAt,
      String? description}) async {
    final item = FinancialTransaction(
        uuid: 'created',
        categoryUuid: categoryUuid,
        amount: amount,
        type: type,
        source: TransactionSource.manual,
        occurredAt: occurredAt,
        active: true,
        description: description);
    transactions = [...transactions, item];
    return item;
  }

  @override
  Future<FinancialTransaction> update(
          {required String uuid,
          required String categoryUuid,
          required double amount,
          required TransactionType type,
          required DateTime occurredAt,
          String? description}) async =>
      create(
          categoryUuid: categoryUuid,
          amount: amount,
          type: type,
          occurredAt: occurredAt,
          description: description);
  @override
  Future<void> delete(String uuid) async {
    transactions = transactions.where((item) => item.uuid != uuid).toList();
  }
}
