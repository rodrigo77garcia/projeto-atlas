import 'package:dio/dio.dart';
import '../../../../core/error/error_mapper.dart';
import '../../domain/entities/financial_account.dart';
import '../../domain/repositories/financial_account_repository.dart';
import '../datasource/financial_account_remote_data_source.dart';

class FinancialAccountRepositoryImpl implements FinancialAccountRepository {
  const FinancialAccountRepositoryImpl(this._remote);
  final FinancialAccountRemoteDataSource _remote;
  FinancialAccount _map(Map<String, dynamic> json) => FinancialAccount(
      uuid: json['uuid'] as String,
      name: json['name'] as String,
      type: FinancialAccountType.fromApi(json['type'] as String),
      currency: json['currency'] as String,
      initialBalance: (json['initialBalance'] as num).toDouble(),
      currentBalance: (json['currentBalance'] as num).toDouble());
  @override
  Future<List<FinancialAccount>> getAccounts() async {
    try {
      return (await _remote.list()).map(_map).toList();
    } on DioException catch (e) {
      throw ErrorMapper.fromDioException(e);
    }
  }

  @override
  Future<FinancialAccount> save(
      {String? uuid,
      required String name,
      required FinancialAccountType type,
      required String currency,
      required double initialBalance,
      required double currentBalance}) async {
    try {
      return _map(await _remote.save(
          uuid: uuid,
          name: name,
          type: type,
          currency: currency,
          initialBalance: initialBalance,
          currentBalance: currentBalance));
    } on DioException catch (e) {
      throw ErrorMapper.fromDioException(e);
    }
  }

  @override
  Future<void> delete(String uuid) async {
    try {
      await _remote.delete(uuid);
    } on DioException catch (e) {
      throw ErrorMapper.fromDioException(e);
    }
  }
}
