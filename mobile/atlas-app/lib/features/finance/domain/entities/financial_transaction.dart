import '../enums/transaction_source.dart';
import '../enums/transaction_type.dart';

class FinancialTransaction {
  const FinancialTransaction({
    required this.uuid,
    required this.categoryUuid,
    required this.amount,
    required this.type,
    required this.source,
    required this.occurredAt,
    required this.active,
    this.description,
  });

  final String uuid;
  final String categoryUuid;
  final double amount;
  final TransactionType type;
  final TransactionSource source;
  final DateTime occurredAt;
  final String? description;
  final bool active;
}
