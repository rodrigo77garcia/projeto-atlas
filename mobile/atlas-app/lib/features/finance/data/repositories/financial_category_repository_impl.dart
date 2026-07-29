import 'package:dio/dio.dart';

import '../../../../core/error/error_mapper.dart';
import '../../domain/entities/financial_category.dart';
import '../../domain/enums/category_type.dart';
import '../../domain/repositories/financial_category_repository.dart';
import '../datasource/financial_category_remote_data_source.dart';
import '../models/financial_category_request.dart';

class FinancialCategoryRepositoryImpl implements FinancialCategoryRepository {
  const FinancialCategoryRepositoryImpl(this._remoteDataSource);

  final FinancialCategoryRemoteDataSource _remoteDataSource;

  @override
  Future<List<FinancialCategory>> getCategories() async {
    try {
      final categories = await _remoteDataSource.getCategories();
      return categories.map((category) => category.toEntity()).toList();
    } on DioException catch (exception) {
      throw ErrorMapper.fromDioException(exception);
    }
  }

  @override
  Future<FinancialCategory> getCategory(String uuid) async {
    try {
      return (await _remoteDataSource.getCategory(uuid)).toEntity();
    } on DioException catch (exception) {
      throw ErrorMapper.fromDioException(exception);
    }
  }

  @override
  Future<FinancialCategory> createCategory({
    required String name,
    required CategoryType type,
    String? description,
    String? icon,
    String? color,
  }) async {
    try {
      final request = FinancialCategoryRequest(
        name: name,
        type: type,
        description: description,
        icon: icon,
        color: color,
      );
      return (await _remoteDataSource.createCategory(request)).toEntity();
    } on DioException catch (exception) {
      throw ErrorMapper.fromDioException(exception);
    }
  }

  @override
  Future<FinancialCategory> updateCategory({
    required String uuid,
    required String name,
    required CategoryType type,
    String? description,
    String? icon,
    String? color,
  }) async {
    try {
      final request = FinancialCategoryRequest(
        name: name,
        type: type,
        description: description,
        icon: icon,
        color: color,
      );
      return (await _remoteDataSource.updateCategory(uuid, request)).toEntity();
    } on DioException catch (exception) {
      throw ErrorMapper.fromDioException(exception);
    }
  }

  @override
  Future<void> deleteCategory(String uuid) async {
    try {
      await _remoteDataSource.deleteCategory(uuid);
    } on DioException catch (exception) {
      throw ErrorMapper.fromDioException(exception);
    }
  }
}
