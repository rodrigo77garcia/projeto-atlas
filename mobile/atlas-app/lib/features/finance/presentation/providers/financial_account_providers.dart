import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../../core/error/app_exception.dart';
import '../../../../core/network/network_providers.dart';
import '../../data/datasource/financial_account_remote_data_source.dart';
import '../../data/repositories/financial_account_repository_impl.dart';
import '../../domain/entities/financial_account.dart';
import '../../domain/repositories/financial_account_repository.dart';

final financialAccountRepositoryProvider = Provider<FinancialAccountRepository>(
    (ref) => FinancialAccountRepositoryImpl(
        FinancialAccountRemoteDataSource(ref.watch(dioProvider))));
final financialAccountControllerProvider =
    NotifierProvider<FinancialAccountController, FinancialAccountState>(
        FinancialAccountController.new);

enum FinancialAccountStatus { initial, loading, loaded, empty, failure }

class FinancialAccountState {
  const FinancialAccountState(
      {this.status = FinancialAccountStatus.initial,
      this.accounts = const [],
      this.message,
      this.isMutating = false});
  final FinancialAccountStatus status;
  final List<FinancialAccount> accounts;
  final String? message;
  final bool isMutating;
}

class FinancialAccountController extends Notifier<FinancialAccountState> {
  @override
  FinancialAccountState build() => const FinancialAccountState();
  FinancialAccountRepository get _repository =>
      ref.read(financialAccountRepositoryProvider);
  Future<void> load({bool force = false}) async {
    if (!force &&
        (state.status == FinancialAccountStatus.loaded ||
            state.status == FinancialAccountStatus.empty)) {
      return;
    }
    state = FinancialAccountState(
        status: FinancialAccountStatus.loading, accounts: state.accounts);
    try {
      final values = await _repository.getAccounts();
      values.sort((a, b) => a.name.compareTo(b.name));
      state = FinancialAccountState(
          status: values.isEmpty
              ? FinancialAccountStatus.empty
              : FinancialAccountStatus.loaded,
          accounts: values);
    } on AppException catch (e) {
      state = FinancialAccountState(
          status: FinancialAccountStatus.failure, message: e.message);
    } catch (_) {
      state = const FinancialAccountState(
          status: FinancialAccountStatus.failure,
          message: 'Unable to load accounts.');
    }
  }

  Future<String?> save(
      {String? uuid,
      required String name,
      required FinancialAccountType type,
      required String currency,
      required double initialBalance,
      required double currentBalance}) async {
    state = FinancialAccountState(
        status: state.status, accounts: state.accounts, isMutating: true);
    try {
      await _repository.save(
          uuid: uuid,
          name: name,
          type: type,
          currency: currency,
          initialBalance: initialBalance,
          currentBalance: currentBalance);
      await load(force: true);
      return null;
    } on AppException catch (e) {
      state = FinancialAccountState(
          status: state.status, accounts: state.accounts, message: e.message);
      return e.message;
    } catch (_) {
      const message = 'Unable to save account.';
      state = FinancialAccountState(
          status: state.status, accounts: state.accounts, message: message);
      return message;
    }
  }

  Future<String?> delete(String uuid) async {
    try {
      await _repository.delete(uuid);
      await load(force: true);
      return null;
    } on AppException catch (e) {
      return e.message;
    } catch (_) {
      return 'Unable to deactivate account.';
    }
  }
}
