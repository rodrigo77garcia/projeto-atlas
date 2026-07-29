import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../../core/error/app_exception.dart';
import '../../../../core/network/network_providers.dart';
import '../../data/datasource/financial_transaction_remote_data_source.dart';
import '../../data/repositories/financial_transaction_repository_impl.dart';
import '../../domain/entities/financial_transaction.dart';
import '../../domain/enums/transaction_type.dart';
import '../../domain/repositories/financial_transaction_repository.dart';
import 'financial_transaction_state.dart';

final financialTransactionRemoteDataSourceProvider = Provider(
    (ref) => FinancialTransactionRemoteDataSource(ref.watch(dioProvider)));
final financialTransactionRepositoryProvider =
    Provider<FinancialTransactionRepository>((ref) =>
        FinancialTransactionRepositoryImpl(
            ref.watch(financialTransactionRemoteDataSourceProvider)));
final financialTransactionControllerProvider =
    NotifierProvider<FinancialTransactionController, FinancialTransactionState>(
        FinancialTransactionController.new);

class FinancialTransactionController
    extends Notifier<FinancialTransactionState> {
  @override
  FinancialTransactionState build() =>
      const FinancialTransactionState.initial();
  FinancialTransactionRepository get _repository =>
      ref.read(financialTransactionRepositoryProvider);

  Future<void> load({bool force = false}) async {
    if (!force &&
        (state.status == FinancialTransactionStatus.loaded ||
            state.status == FinancialTransactionStatus.empty)) {
      return;
    }
    state = state.copyWith(
        status: FinancialTransactionStatus.loading, clearMessage: true);
    try {
      final values = await Future.wait<dynamic>([
        _repository.getTransactions(),
        _repository.getSummary(),
        _repository.getCategorySummary(),
        _repository.getMonthlySummary()
      ]);
      final transactions = (values[0] as List<FinancialTransaction>)
        ..sort((a, b) => b.occurredAt.compareTo(a.occurredAt));
      state = FinancialTransactionState(
          status: transactions.isEmpty
              ? FinancialTransactionStatus.empty
              : FinancialTransactionStatus.loaded,
          transactions: transactions,
          summary: values[1],
          categories: values[2],
          monthly: values[3]);
    } on AppException catch (error) {
      state = FinancialTransactionState(
          status: FinancialTransactionStatus.failure, message: error.message);
    } catch (_) {
      state = const FinancialTransactionState(
          status: FinancialTransactionStatus.failure,
          message: 'Unable to load financial data. Please try again.');
    }
  }

  void search(String value) => state = state.copyWith(query: value);
  void filter(TransactionType? value) =>
      state = state.copyWith(typeFilter: value, clearTypeFilter: value == null);
  void period({DateTime? from, DateTime? to, bool clear = false}) =>
      state = state.copyWith(fromDate: from, toDate: to, clearPeriod: clear);

  Future<String?> save(
      {String? uuid,
      required String categoryUuid,
      required double amount,
      required TransactionType type,
      required DateTime occurredAt,
      String? description}) async {
    state = state.copyWith(isMutating: true, clearMessage: true);
    try {
      if (uuid == null) {
        await _repository.create(
            categoryUuid: categoryUuid,
            amount: amount,
            type: type,
            occurredAt: occurredAt,
            description: description);
      } else {
        await _repository.update(
            uuid: uuid,
            categoryUuid: categoryUuid,
            amount: amount,
            type: type,
            occurredAt: occurredAt,
            description: description);
      }
      state = state.copyWith(
          isMutating: false, status: FinancialTransactionStatus.initial);
      await load(force: true);
      return null;
    } on AppException catch (error) {
      state = state.copyWith(isMutating: false, message: error.message);
      return error.message;
    }
  }

  Future<String?> delete(String uuid) async {
    state = state.copyWith(isMutating: true);
    try {
      await _repository.delete(uuid);
      state = state.copyWith(
          isMutating: false, status: FinancialTransactionStatus.initial);
      await load(force: true);
      return null;
    } on AppException catch (error) {
      state = state.copyWith(isMutating: false, message: error.message);
      return error.message;
    }
  }
}
