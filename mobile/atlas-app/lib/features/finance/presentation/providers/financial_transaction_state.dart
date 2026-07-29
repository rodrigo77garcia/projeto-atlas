import '../../domain/entities/financial_analytics.dart';
import '../../domain/entities/financial_transaction.dart';
import '../../domain/enums/transaction_type.dart';

enum FinancialTransactionStatus { initial, loading, loaded, empty, failure }

class FinancialTransactionState {
  const FinancialTransactionState(
      {required this.status,
      this.transactions = const [],
      this.summary,
      this.categories = const [],
      this.monthly = const [],
      this.message,
      this.isMutating = false,
      this.query = '',
      this.typeFilter,
      this.fromDate,
      this.toDate});
  const FinancialTransactionState.initial()
      : this(status: FinancialTransactionStatus.initial);
  final FinancialTransactionStatus status;
  final List<FinancialTransaction> transactions;
  final FinancialSummary? summary;
  final List<CategorySummary> categories;
  final List<MonthlySummary> monthly;
  final String? message;
  final bool isMutating;
  final String query;
  final TransactionType? typeFilter;
  final DateTime? fromDate;
  final DateTime? toDate;

  List<FinancialTransaction> get visibleTransactions =>
      transactions.where((item) {
        final matchesType = typeFilter == null || item.type == typeFilter;
        final normalized = query.trim().toLowerCase();
        final matchesQuery = normalized.isEmpty ||
            (item.description ?? '').toLowerCase().contains(normalized) ||
            item.source.apiValue.toLowerCase().contains(normalized);
        final localDate = item.occurredAt.toLocal();
        final matchesFrom = fromDate == null ||
            !localDate.isBefore(
                DateTime(fromDate!.year, fromDate!.month, fromDate!.day));
        final matchesTo = toDate == null ||
            localDate.isBefore(
                DateTime(toDate!.year, toDate!.month, toDate!.day + 1));
        return matchesType && matchesQuery && matchesFrom && matchesTo;
      }).toList();

  FinancialTransactionState copyWith(
          {FinancialTransactionStatus? status,
          List<FinancialTransaction>? transactions,
          FinancialSummary? summary,
          List<CategorySummary>? categories,
          List<MonthlySummary>? monthly,
          String? message,
          bool clearMessage = false,
          bool? isMutating,
          String? query,
          TransactionType? typeFilter,
          bool clearTypeFilter = false,
          DateTime? fromDate,
          DateTime? toDate,
          bool clearPeriod = false}) =>
      FinancialTransactionState(
          status: status ?? this.status,
          transactions: transactions ?? this.transactions,
          summary: summary ?? this.summary,
          categories: categories ?? this.categories,
          monthly: monthly ?? this.monthly,
          message: clearMessage ? null : message ?? this.message,
          isMutating: isMutating ?? this.isMutating,
          query: query ?? this.query,
          typeFilter: clearTypeFilter ? null : typeFilter ?? this.typeFilter,
          fromDate: clearPeriod ? null : fromDate ?? this.fromDate,
          toDate: clearPeriod ? null : toDate ?? this.toDate);
}
