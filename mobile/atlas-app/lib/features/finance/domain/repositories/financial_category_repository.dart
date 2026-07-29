import '../entities/financial_category.dart';
import '../enums/category_type.dart';

abstract class FinancialCategoryRepository {
  Future<List<FinancialCategory>> getCategories();

  Future<FinancialCategory> getCategory(String uuid);

  Future<FinancialCategory> createCategory({
    required String name,
    required CategoryType type,
    String? description,
    String? icon,
    String? color,
  });

  Future<FinancialCategory> updateCategory({
    required String uuid,
    required String name,
    required CategoryType type,
    String? description,
    String? icon,
    String? color,
  });

  Future<void> deleteCategory(String uuid);
}
