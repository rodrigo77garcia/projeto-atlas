import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../../core/error/app_exception.dart';
import '../../../../core/network/network_providers.dart';
import '../../data/datasource/financial_category_remote_data_source.dart';
import '../../data/repositories/financial_category_repository_impl.dart';
import '../../domain/entities/financial_category.dart';
import '../../domain/enums/category_type.dart';
import '../../domain/repositories/financial_category_repository.dart';
import 'financial_category_state.dart';

final financialCategoryRemoteDataSourceProvider =
    Provider<FinancialCategoryRemoteDataSource>((ref) {
  return FinancialCategoryRemoteDataSource(ref.watch(dioProvider));
});

final financialCategoryRepositoryProvider =
    Provider<FinancialCategoryRepository>((ref) {
  return FinancialCategoryRepositoryImpl(
    ref.watch(financialCategoryRemoteDataSourceProvider),
  );
});

final financialCategoryControllerProvider =
    NotifierProvider<FinancialCategoryController, FinancialCategoryState>(
        FinancialCategoryController.new);

class FinancialCategoryController extends Notifier<FinancialCategoryState> {
  @override
  FinancialCategoryState build() {
    return const FinancialCategoryState.initial();
  }

  Future<void> loadCategories({bool force = false}) async {
    if (!force &&
        (state.status == FinancialCategoryStatus.loaded ||
            state.status == FinancialCategoryStatus.empty)) {
      return;
    }

    state = state.copyWith(
      status: FinancialCategoryStatus.loading,
      clearMessage: true,
    );

    try {
      final categories = await _repository.getCategories();
      final sorted = _sorted(categories);
      state = FinancialCategoryState(
        status: sorted.isEmpty
            ? FinancialCategoryStatus.empty
            : FinancialCategoryStatus.loaded,
        categories: sorted,
      );
    } on AppException catch (exception) {
      state = FinancialCategoryState(
        status: FinancialCategoryStatus.failure,
        message: exception.message,
        code: exception.code,
      );
    } catch (_) {
      state = const FinancialCategoryState(
        status: FinancialCategoryStatus.failure,
        message: 'Unable to load categories. Please try again.',
        code: 'FINANCE_CATEGORY_LOAD_FAILED',
      );
    }
  }

  Future<void> retry() {
    return loadCategories(force: true);
  }

  Future<String?> createCategory({
    required String name,
    required CategoryType type,
    String? description,
    String? icon,
    String? color,
  }) async {
    state = state.copyWith(isMutating: true, clearMessage: true);
    try {
      final category = await _repository.createCategory(
        name: name,
        type: type,
        description: description,
        icon: icon,
        color: color,
      );
      final categories = _sorted(<FinancialCategory>[
        ...state.categories,
        category,
      ]);
      state = FinancialCategoryState(
        status: categories.isEmpty
            ? FinancialCategoryStatus.empty
            : FinancialCategoryStatus.loaded,
        categories: categories,
      );
      return null;
    } on AppException catch (exception) {
      state = state.copyWith(
        message: exception.message,
        code: exception.code,
        isMutating: false,
      );
      return exception.message;
    } catch (_) {
      const message = 'Unable to create category. Please try again.';
      state = state.copyWith(
        message: message,
        code: 'FINANCE_CATEGORY_CREATE_FAILED',
        isMutating: false,
      );
      return message;
    }
  }

  Future<String?> updateCategory({
    required String uuid,
    required String name,
    required CategoryType type,
    String? description,
    String? icon,
    String? color,
  }) async {
    state = state.copyWith(isMutating: true, clearMessage: true);
    try {
      final updated = await _repository.updateCategory(
        uuid: uuid,
        name: name,
        type: type,
        description: description,
        icon: icon,
        color: color,
      );
      final categories = _sorted(
        state.categories
            .map((category) => category.uuid == uuid ? updated : category)
            .toList(),
      );
      state = FinancialCategoryState(
        status: categories.isEmpty
            ? FinancialCategoryStatus.empty
            : FinancialCategoryStatus.loaded,
        categories: categories,
      );
      return null;
    } on AppException catch (exception) {
      state = state.copyWith(
        message: exception.message,
        code: exception.code,
        isMutating: false,
      );
      return exception.message;
    } catch (_) {
      const message = 'Unable to update category. Please try again.';
      state = state.copyWith(
        message: message,
        code: 'FINANCE_CATEGORY_UPDATE_FAILED',
        isMutating: false,
      );
      return message;
    }
  }

  Future<String?> deleteCategory(String uuid) async {
    state = state.copyWith(isMutating: true, clearMessage: true);
    try {
      await _repository.deleteCategory(uuid);
      final categories =
          state.categories.where((category) => category.uuid != uuid).toList();
      state = FinancialCategoryState(
        status: categories.isEmpty
            ? FinancialCategoryStatus.empty
            : FinancialCategoryStatus.loaded,
        categories: categories,
      );
      return null;
    } on AppException catch (exception) {
      state = state.copyWith(
        message: exception.message,
        code: exception.code,
        isMutating: false,
      );
      return exception.message;
    } catch (_) {
      const message = 'Unable to delete category. Please try again.';
      state = state.copyWith(
        message: message,
        code: 'FINANCE_CATEGORY_DELETE_FAILED',
        isMutating: false,
      );
      return message;
    }
  }

  FinancialCategoryRepository get _repository =>
      ref.read(financialCategoryRepositoryProvider);

  List<FinancialCategory> _sorted(List<FinancialCategory> categories) {
    final sorted = [...categories];
    sorted.sort((left, right) {
      final typeComparison = left.type.apiValue.compareTo(right.type.apiValue);
      if (typeComparison != 0) {
        return typeComparison;
      }
      return left.name.toLowerCase().compareTo(right.name.toLowerCase());
    });
    return sorted;
  }
}
