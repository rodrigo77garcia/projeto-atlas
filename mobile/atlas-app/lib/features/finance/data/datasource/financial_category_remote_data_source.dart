import 'package:dio/dio.dart';

import '../models/financial_category_model.dart';
import '../models/financial_category_request.dart';

class FinancialCategoryRemoteDataSource {
  const FinancialCategoryRemoteDataSource(this._dio);

  final Dio _dio;

  Future<List<FinancialCategoryModel>> getCategories() async {
    final response =
        await _dio.get<List<dynamic>>('/api/v1/finance/categories');

    return response.data!
        .cast<Map<String, dynamic>>()
        .map(FinancialCategoryModel.fromJson)
        .toList();
  }

  Future<FinancialCategoryModel> getCategory(String uuid) async {
    final response = await _dio.get<Map<String, dynamic>>(
      '/api/v1/finance/categories/$uuid',
    );

    return FinancialCategoryModel.fromJson(response.data!);
  }

  Future<FinancialCategoryModel> createCategory(
    FinancialCategoryRequest request,
  ) async {
    final response = await _dio.post<Map<String, dynamic>>(
      '/api/v1/finance/categories',
      data: request.toJson(),
    );

    return FinancialCategoryModel.fromJson(response.data!);
  }

  Future<FinancialCategoryModel> updateCategory(
    String uuid,
    FinancialCategoryRequest request,
  ) async {
    final response = await _dio.put<Map<String, dynamic>>(
      '/api/v1/finance/categories/$uuid',
      data: request.toJson(),
    );

    return FinancialCategoryModel.fromJson(response.data!);
  }

  Future<void> deleteCategory(String uuid) async {
    await _dio.delete<void>('/api/v1/finance/categories/$uuid');
  }
}
