import 'package:dio/dio.dart';

import '../../../../core/error/error_mapper.dart';
import '../../domain/entities/financial_analytics.dart';
import '../../domain/entities/financial_transaction.dart';
import '../../domain/enums/transaction_type.dart';
import '../../domain/repositories/financial_transaction_repository.dart';
import '../datasource/financial_transaction_remote_data_source.dart';
import '../models/financial_transaction_request.dart';

class FinancialTransactionRepositoryImpl
    implements FinancialTransactionRepository {
  const FinancialTransactionRepositoryImpl(this._source);
  final FinancialTransactionRemoteDataSource _source;

  @override
  Future<List<FinancialTransaction>> getTransactions() =>
      _map(() async => (await _source.getTransactions())
          .map((item) => item.toEntity())
          .toList());

  FinancialTransactionRequest _request(String categoryUuid, double amount,
          TransactionType type, DateTime occurredAt, String? description) =>
      FinancialTransactionRequest(
          categoryUuid: categoryUuid,
          amount: amount,
          type: type,
          occurredAt: occurredAt,
          description: description);

  @override
  Future<FinancialTransaction> create(
          {required String categoryUuid,
          required double amount,
          required TransactionType type,
          required DateTime occurredAt,
          String? description}) =>
      _map(() async => (await _source.create(
              _request(categoryUuid, amount, type, occurredAt, description)))
          .toEntity());

  @override
  Future<FinancialTransaction> update(
          {required String uuid,
          required String categoryUuid,
          required double amount,
          required TransactionType type,
          required DateTime occurredAt,
          String? description}) =>
      _map(() async => (await _source.update(uuid,
              _request(categoryUuid, amount, type, occurredAt, description)))
          .toEntity());

  @override
  Future<void> delete(String uuid) => _map(() => _source.delete(uuid));
  @override
  Future<FinancialSummary> getSummary() => _map(_source.getSummary);
  @override
  Future<List<CategorySummary>> getCategorySummary() =>
      _map(_source.getCategorySummary);
  @override
  Future<List<MonthlySummary>> getMonthlySummary() =>
      _map(_source.getMonthlySummary);

  Future<T> _map<T>(Future<T> Function() operation) async {
    try {
      return await operation();
    } on DioException catch (exception) {
      throw ErrorMapper.fromDioException(exception);
    }
  }
}
