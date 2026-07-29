import 'package:atlas_app/core/error/app_exception.dart';
import 'package:atlas_app/features/finance/domain/entities/financial_category.dart';
import 'package:atlas_app/features/finance/domain/enums/category_type.dart';
import 'package:atlas_app/features/finance/domain/repositories/financial_category_repository.dart';
import 'package:atlas_app/features/finance/presentation/providers/financial_category_providers.dart';
import 'package:atlas_app/features/finance/presentation/providers/financial_category_state.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('controller carrega lista', () async {
    final container = _container(FakeFinancialCategoryRepository(
      categories: [_category('2', 'Fuel', CategoryType.expense)],
    ));

    await container
        .read(financialCategoryControllerProvider.notifier)
        .loadCategories();

    final state = container.read(financialCategoryControllerProvider);
    expect(state.status, FinancialCategoryStatus.loaded);
    expect(state.categories.single.name, 'Fuel');
  });

  test('controller representa estado vazio', () async {
    final container = _container(FakeFinancialCategoryRepository());

    await container
        .read(financialCategoryControllerProvider.notifier)
        .loadCategories();

    expect(
      container.read(financialCategoryControllerProvider).status,
      FinancialCategoryStatus.empty,
    );
  });

  test('controller representa erro', () async {
    final container = _container(FakeFinancialCategoryRepository(
      loadException: const AppException(message: 'Load failed'),
    ));

    await container
        .read(financialCategoryControllerProvider.notifier)
        .loadCategories();

    final state = container.read(financialCategoryControllerProvider);
    expect(state.status, FinancialCategoryStatus.failure);
    expect(state.message, 'Load failed');
  });

  test('create atualiza a lista', () async {
    final container = _container(FakeFinancialCategoryRepository());

    final error = await container
        .read(financialCategoryControllerProvider.notifier)
        .createCategory(name: 'Fuel', type: CategoryType.expense);

    final state = container.read(financialCategoryControllerProvider);
    expect(error, isNull);
    expect(state.categories.single.name, 'Fuel');
  });

  test('update atualiza o item correto', () async {
    final container = _container(FakeFinancialCategoryRepository(
      categories: [
        _category('1', 'Fuel', CategoryType.expense),
        _category('2', 'Rides', CategoryType.income),
      ],
    ));
    await container
        .read(financialCategoryControllerProvider.notifier)
        .loadCategories();

    await container
        .read(financialCategoryControllerProvider.notifier)
        .updateCategory(
          uuid: '1',
          name: 'Fuel Updated',
          type: CategoryType.expense,
        );

    final categories =
        container.read(financialCategoryControllerProvider).categories;
    expect(categories.firstWhere((category) => category.uuid == '1').name,
        'Fuel Updated');
  });

  test('delete remove o item da lista ativa', () async {
    final container = _container(FakeFinancialCategoryRepository(
      categories: [_category('1', 'Fuel', CategoryType.expense)],
    ));
    await container
        .read(financialCategoryControllerProvider.notifier)
        .loadCategories();

    await container
        .read(financialCategoryControllerProvider.notifier)
        .deleteCategory('1');

    final state = container.read(financialCategoryControllerProvider);
    expect(state.status, FinancialCategoryStatus.empty);
    expect(state.categories, isEmpty);
  });
}

ProviderContainer _container(FinancialCategoryRepository repository) {
  final container = ProviderContainer(
    overrides: [
      financialCategoryRepositoryProvider.overrideWithValue(repository),
    ],
  );
  addTearDown(container.dispose);
  return container;
}

class FakeFinancialCategoryRepository implements FinancialCategoryRepository {
  FakeFinancialCategoryRepository({
    this.categories = const <FinancialCategory>[],
    this.loadException,
  });

  List<FinancialCategory> categories;
  Object? loadException;

  @override
  Future<List<FinancialCategory>> getCategories() async {
    final exception = loadException;
    if (exception != null) {
      throw exception;
    }
    return categories;
  }

  @override
  Future<FinancialCategory> getCategory(String uuid) async {
    return categories.firstWhere((category) => category.uuid == uuid);
  }

  @override
  Future<FinancialCategory> createCategory({
    required String name,
    required CategoryType type,
    String? description,
    String? icon,
    String? color,
  }) async {
    final category = _category('created-${categories.length}', name, type);
    categories = [...categories, category];
    return category;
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
    final category = _category(uuid, name, type);
    categories = categories
        .map((current) => current.uuid == uuid ? category : current)
        .toList();
    return category;
  }

  @override
  Future<void> deleteCategory(String uuid) async {
    categories = categories.where((category) => category.uuid != uuid).toList();
  }
}

FinancialCategory _category(String uuid, String name, CategoryType type) {
  final now = DateTime.parse('2026-07-12T12:00:00Z');
  return FinancialCategory(
    uuid: uuid,
    name: name,
    type: type,
    description: 'Description',
    icon: 'fuel',
    color: '#1C6B5A',
    active: true,
    createdAt: now,
    updatedAt: now,
  );
}
