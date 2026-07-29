import '../entities/financial_analytics.dart';
import '../entities/financial_transaction.dart';
import '../enums/transaction_type.dart';

abstract class FinancialTransactionRepository {
  Future<List<FinancialTransaction>> getTransactions();
  Future<FinancialTransaction> create(
      {required String categoryUuid,
      required double amount,
      required TransactionType type,
      required DateTime occurredAt,
      String? description});
  Future<FinancialTransaction> update(
      {required String uuid,
      required String categoryUuid,
      required double amount,
      required TransactionType type,
      required DateTime occurredAt,
      String? description});
  Future<void> delete(String uuid);
  Future<FinancialSummary> getSummary();
  Future<List<CategorySummary>> getCategorySummary();
  Future<List<MonthlySummary>> getMonthlySummary();
}
