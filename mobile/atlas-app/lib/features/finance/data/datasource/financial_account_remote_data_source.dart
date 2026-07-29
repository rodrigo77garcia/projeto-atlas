import 'package:dio/dio.dart';
import '../../domain/entities/financial_account.dart';

class FinancialAccountRemoteDataSource {
  const FinancialAccountRemoteDataSource(this._dio);
  final Dio _dio;
  Future<List<Map<String, dynamic>>> list() async =>
      (await _dio.get<List<dynamic>>('/api/v1/finance/accounts'))
          .data!
          .cast<Map<String, dynamic>>();
  Future<Map<String, dynamic>> save(
      {String? uuid,
      required String name,
      required FinancialAccountType type,
      required String currency,
      required double initialBalance,
      required double currentBalance}) async {
    final data = <String, dynamic>{
      'name': name,
      'type': type.apiValue,
      'currency': currency,
      'initialBalance': initialBalance,
      'currentBalance': currentBalance
    };
    final response = uuid == null
        ? await _dio.post<Map<String, dynamic>>('/api/v1/finance/accounts',
            data: data)
        : await _dio.put<Map<String, dynamic>>('/api/v1/finance/accounts/$uuid',
            data: data);
    return response.data!;
  }

  Future<void> delete(String uuid) =>
      _dio.delete<void>('/api/v1/finance/accounts/$uuid');
}
