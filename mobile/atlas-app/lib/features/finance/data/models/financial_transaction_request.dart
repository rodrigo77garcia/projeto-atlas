import '../../domain/enums/transaction_source.dart';
import '../../domain/enums/transaction_type.dart';

class FinancialTransactionRequest {
  const FinancialTransactionRequest({
    required this.categoryUuid,
    required this.amount,
    required this.type,
    required this.occurredAt,
    this.description,
  });
  final String categoryUuid;
  final double amount;
  final TransactionType type;
  final DateTime occurredAt;
  final String? description;

  Map<String, dynamic> toJson() => <String, dynamic>{
        'categoryUuid': categoryUuid,
        'amount': amount,
        'type': type.apiValue,
        'source': TransactionSource.manual.apiValue,
        'occurredAt': occurredAt.toUtc().toIso8601String(),
        'description': description,
      };
}
