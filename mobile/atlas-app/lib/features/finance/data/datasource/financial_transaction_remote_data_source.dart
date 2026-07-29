import 'package:dio/dio.dart';

import '../../domain/entities/financial_analytics.dart';
import '../models/financial_transaction_model.dart';
import '../models/financial_transaction_request.dart';

class FinancialTransactionRemoteDataSource {
  const FinancialTransactionRemoteDataSource(this._dio);
  final Dio _dio;

  Future<List<FinancialTransactionModel>> getTransactions() async {
    final response =
        await _dio.get<List<dynamic>>('/api/v1/finance/transactions');
    return response.data!
        .cast<Map<String, dynamic>>()
        .map(FinancialTransactionModel.fromJson)
        .toList();
  }

  Future<FinancialTransactionModel> create(
      FinancialTransactionRequest request) async {
    final response = await _dio.post<Map<String, dynamic>>(
        '/api/v1/finance/transactions',
        data: request.toJson());
    return FinancialTransactionModel.fromJson(response.data!);
  }

  Future<FinancialTransactionModel> update(
      String uuid, FinancialTransactionRequest request) async {
    final response = await _dio.put<Map<String, dynamic>>(
        '/api/v1/finance/transactions/$uuid',
        data: request.toJson());
    return FinancialTransactionModel.fromJson(response.data!);
  }

  Future<void> delete(String uuid) =>
      _dio.delete<void>('/api/v1/finance/transactions/$uuid');

  Future<FinancialSummary> getSummary() async {
    final data =
        (await _dio.get<Map<String, dynamic>>('/api/v1/finance/summary')).data!;
    return FinancialSummary(
      totalIncome: (data['totalIncome'] as num).toDouble(),
      totalExpense: (data['totalExpense'] as num).toDouble(),
      netBalance: (data['netBalance'] as num).toDouble(),
    );
  }

  Future<List<CategorySummary>> getCategorySummary() async {
    final data =
        (await _dio.get<List<dynamic>>('/api/v1/finance/summary/categories'))
            .data!;
    return data
        .cast<Map<String, dynamic>>()
        .map((item) => CategorySummary(
              categoryUuid: item['categoryUuid'] as String,
              categoryName: item['categoryName'] as String,
              categoryType: item['categoryType'] as String,
              amount: (item['amount'] as num).toDouble(),
            ))
        .toList();
  }

  Future<List<MonthlySummary>> getMonthlySummary() async {
    final data =
        (await _dio.get<List<dynamic>>('/api/v1/finance/summary/monthly'))
            .data!;
    return data
        .cast<Map<String, dynamic>>()
        .map((item) => MonthlySummary(
              month: item['month'] as String,
              income: (item['income'] as num).toDouble(),
              expense: (item['expense'] as num).toDouble(),
              netBalance: (item['netBalance'] as num).toDouble(),
            ))
        .toList();
  }
}
