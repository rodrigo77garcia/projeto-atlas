enum TransactionType {
  income('INCOME'),
  expense('EXPENSE');

  const TransactionType(this.apiValue);
  final String apiValue;

  static TransactionType fromApi(String value) =>
      TransactionType.values.firstWhere((item) => item.apiValue == value);
}
