import '../entities/financial_account.dart';

abstract class FinancialAccountRepository {
  Future<List<FinancialAccount>> getAccounts();
  Future<FinancialAccount> save(
      {String? uuid,
      required String name,
      required FinancialAccountType type,
      required String currency,
      required double initialBalance,
      required double currentBalance});
  Future<void> delete(String uuid);
}
