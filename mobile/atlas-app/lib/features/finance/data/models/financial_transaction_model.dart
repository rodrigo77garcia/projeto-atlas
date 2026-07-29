import '../../domain/entities/financial_transaction.dart';
import '../../domain/enums/transaction_source.dart';
import '../../domain/enums/transaction_type.dart';

class FinancialTransactionModel {
  const FinancialTransactionModel(this.json);
  final Map<String, dynamic> json;

  factory FinancialTransactionModel.fromJson(Map<String, dynamic> json) =>
      FinancialTransactionModel(json);

  FinancialTransaction toEntity() => FinancialTransaction(
        uuid: json['uuid'] as String,
        categoryUuid: json['categoryUuid'] as String,
        amount: (json['amount'] as num).toDouble(),
        type: TransactionType.fromApi(json['type'] as String),
        source: TransactionSource.fromApi(json['source'] as String),
        occurredAt: DateTime.parse(json['occurredAt'] as String),
        description: json['description'] as String?,
        active: json['active'] as bool? ?? true,
      );
}
