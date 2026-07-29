enum TransactionSource {
  manual('MANUAL'),
  driver('DRIVER'),
  recovery('RECOVERY'),
  system('SYSTEM'),
  import('IMPORT');

  const TransactionSource(this.apiValue);
  final String apiValue;

  static TransactionSource fromApi(String value) => TransactionSource.values
      .firstWhere((item) => item.apiValue == value, orElse: () => manual);
}
