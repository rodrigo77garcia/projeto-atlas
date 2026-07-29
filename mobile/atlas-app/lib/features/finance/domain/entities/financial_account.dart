enum FinancialAccountType {
  cash('CASH', 'Cash'),
  checking('CHECKING', 'Checking'),
  savings('SAVINGS', 'Savings'),
  digitalWallet('DIGITAL_WALLET', 'Digital wallet'),
  creditCard('CREDIT_CARD', 'Credit card');

  const FinancialAccountType(this.apiValue, this.label);
  final String apiValue;
  final String label;
  static FinancialAccountType fromApi(String value) =>
      values.firstWhere((type) => type.apiValue == value);
}

class FinancialAccount {
  const FinancialAccount(
      {required this.uuid,
      required this.name,
      required this.type,
      required this.currency,
      required this.initialBalance,
      required this.currentBalance});
  final String uuid;
  final String name;
  final FinancialAccountType type;
  final String currency;
  final double initialBalance;
  final double currentBalance;
}
