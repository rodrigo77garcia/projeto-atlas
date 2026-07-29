enum CategoryType {
  income,
  expense;

  String get apiValue {
    return switch (this) {
      CategoryType.income => 'INCOME',
      CategoryType.expense => 'EXPENSE',
    };
  }

  String get label {
    return switch (this) {
      CategoryType.income => 'Income',
      CategoryType.expense => 'Expense',
    };
  }

  static CategoryType fromApi(String value) {
    return switch (value) {
      'INCOME' => CategoryType.income,
      'EXPENSE' => CategoryType.expense,
      _ => throw ArgumentError('Unsupported category type: $value'),
    };
  }
}
