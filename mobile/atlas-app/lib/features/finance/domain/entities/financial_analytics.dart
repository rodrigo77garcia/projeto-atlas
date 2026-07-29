class FinancialSummary {
  const FinancialSummary({
    required this.totalIncome,
    required this.totalExpense,
    required this.netBalance,
  });
  final double totalIncome;
  final double totalExpense;
  final double netBalance;
}

class CategorySummary {
  const CategorySummary({
    required this.categoryUuid,
    required this.categoryName,
    required this.categoryType,
    required this.amount,
  });
  final String categoryUuid;
  final String categoryName;
  final String categoryType;
  final double amount;
}

class MonthlySummary {
  const MonthlySummary({
    required this.month,
    required this.income,
    required this.expense,
    required this.netBalance,
  });
  final String month;
  final double income;
  final double expense;
  final double netBalance;
}
