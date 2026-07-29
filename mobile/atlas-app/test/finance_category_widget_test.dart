import 'dart:async';

import 'package:atlas_app/core/error/app_exception.dart';
import 'package:atlas_app/features/finance/domain/entities/financial_category.dart';
import 'package:atlas_app/features/finance/domain/enums/category_type.dart';
import 'package:atlas_app/features/finance/domain/repositories/financial_category_repository.dart';
import 'package:atlas_app/features/finance/presentation/pages/finance_page.dart';
import 'package:atlas_app/features/finance/presentation/providers/financial_category_providers.dart';
import 'package:atlas_app/features/finance/domain/entities/financial_analytics.dart';
import 'package:atlas_app/features/finance/domain/entities/financial_transaction.dart';
import 'package:atlas_app/features/finance/domain/enums/transaction_type.dart';
import 'package:atlas_app/features/finance/domain/repositories/financial_transaction_repository.dart';
import 'package:atlas_app/features/finance/presentation/providers/financial_transaction_providers.dart';
import 'package:atlas_app/features/finance/presentation/widgets/financial_category_form_dialog.dart';
import 'package:atlas_app/features/finance/domain/entities/financial_account.dart';
import 'package:atlas_app/features/finance/domain/repositories/financial_account_repository.dart';
import 'package:atlas_app/features/finance/presentation/providers/financial_account_providers.dart';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('FinancePage mostra loading', (tester) async {
    final repository = FakeFinancialCategoryRepository(
      pendingCategories: Completer<List<FinancialCategory>>(),
    );

    await tester.pumpWidget(_app(repository));
    await tester.pump();

    expect(find.byType(CircularProgressIndicator), findsOneWidget);
  });

  testWidgets('FinancePage mostra empty state', (tester) async {
    await tester.pumpWidget(_app(FakeFinancialCategoryRepository()));
    await tester.pumpAndSettle();

    expect(find.text('No categories yet'), findsOneWidget);
  });

  testWidgets('FinancePage mostra lista', (tester) async {
    await tester.pumpWidget(
      _app(FakeFinancialCategoryRepository(
        categories: [_category('1', 'Fuel', CategoryType.expense)],
      )),
    );
    await tester.pumpAndSettle();

    expect(find.text('Fuel'), findsOneWidget);
    expect(find.text('Expense'), findsOneWidget);
  });

  testWidgets('formulario valida nome', (tester) async {
    await tester.pumpWidget(_dialogApp());

    await tester.tap(find.text('Create'));
    await tester.pumpAndSettle();

    expect(find.text('Name is required.'), findsOneWidget);
  });

  testWidgets('formulario exige type', (tester) async {
    await tester.pumpWidget(_dialogApp());

    await tester.enterText(find.byType(TextFormField).first, 'Fuel');
    await tester.tap(find.text('Create'));
    await tester.pumpAndSettle();

    expect(find.text('Type is required.'), findsOneWidget);
  });

  testWidgets('criacao chama controller', (tester) async {
    final repository = FakeFinancialCategoryRepository();
    await tester.pumpWidget(_app(repository));
    await tester.pumpAndSettle();

    await tester.tap(find.text('Create category'));
    await tester.pumpAndSettle();
    await tester.enterText(find.byType(TextFormField).first, 'Fuel');
    await _selectType(tester, 'Expense');
    await tester.tap(find.text('Create').last);
    await tester.pumpAndSettle();

    expect(repository.createdNames, contains('Fuel'));
    expect(find.text('Fuel'), findsOneWidget);
  });

  testWidgets('edicao preenche campos', (tester) async {
    await tester.pumpWidget(
      _app(FakeFinancialCategoryRepository(
        categories: [_category('1', 'Fuel', CategoryType.expense)],
      )),
    );
    await tester.pumpAndSettle();

    await tester.tap(find.byTooltip('Edit category'));
    await tester.pumpAndSettle();

    final nameField = tester.widget<TextFormField>(
      find.byType(TextFormField).first,
    );
    expect(nameField.controller?.text, 'Fuel');
    expect(find.text('Edit category'), findsOneWidget);
  });

  testWidgets('exclusao exige confirmacao', (tester) async {
    final repository = FakeFinancialCategoryRepository(
      categories: [_category('1', 'Fuel', CategoryType.expense)],
    );
    await tester.pumpWidget(_app(repository));
    await tester.pumpAndSettle();

    await tester.tap(find.byTooltip('Deactivate category'));
    await tester.pumpAndSettle();

    expect(find.text('Deactivate category?'), findsOneWidget);
    expect(repository.deletedUuids, isEmpty);

    await tester.tap(find.text('Deactivate'));
    await tester.pumpAndSettle();

    expect(repository.deletedUuids, contains('1'));
  });

  testWidgets('erro FINANCE_005 e exibido com mensagem segura', (tester) async {
    final repository = FakeFinancialCategoryRepository(
      categories: [_category('1', 'Driver Ride Income', CategoryType.income)],
      deleteException: const AppException(
        message:
            'This system category is managed by Atlas and cannot be changed here.',
        code: 'FINANCE_005',
      ),
    );
    await tester.pumpWidget(_app(repository));
    await tester.pumpAndSettle();

    await tester.tap(find.byTooltip('Deactivate category'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Deactivate'));
    await tester.pumpAndSettle();

    expect(
      find.text(
        'This system category is managed by Atlas and cannot be changed here.',
      ),
      findsOneWidget,
    );
  });
}

Widget _app(FinancialCategoryRepository repository) {
  return ProviderScope(
    overrides: [
      financialCategoryRepositoryProvider.overrideWithValue(repository),
      financialTransactionRepositoryProvider.overrideWithValue(
        FakeFinancialTransactionRepository(),
      ),
      financialAccountRepositoryProvider.overrideWithValue(
        FakeFinancialAccountRepository(),
      ),
    ],
    child: MaterialApp(
      theme: ThemeData(useMaterial3: true),
      home: const Scaffold(
        body: FinancePage(),
      ),
    ),
  );
}

class FakeFinancialAccountRepository implements FinancialAccountRepository {
  @override
  Future<List<FinancialAccount>> getAccounts() async => [];
  @override
  Future<FinancialAccount> save(
          {String? uuid,
          required String name,
          required FinancialAccountType type,
          required String currency,
          required double initialBalance,
          required double currentBalance}) =>
      throw UnimplementedError();
  @override
  Future<void> delete(String uuid) => throw UnimplementedError();
}

class FakeFinancialTransactionRepository
    implements FinancialTransactionRepository {
  @override
  Future<List<FinancialTransaction>> getTransactions() async => [];
  @override
  Future<FinancialSummary> getSummary() async =>
      const FinancialSummary(totalIncome: 0, totalExpense: 0, netBalance: 0);
  @override
  Future<List<CategorySummary>> getCategorySummary() async => [];
  @override
  Future<List<MonthlySummary>> getMonthlySummary() async => [];
  @override
  Future<FinancialTransaction> create(
          {required String categoryUuid,
          required double amount,
          required TransactionType type,
          required DateTime occurredAt,
          String? description}) =>
      throw UnimplementedError();
  @override
  Future<FinancialTransaction> update(
          {required String uuid,
          required String categoryUuid,
          required double amount,
          required TransactionType type,
          required DateTime occurredAt,
          String? description}) =>
      throw UnimplementedError();
  @override
  Future<void> delete(String uuid) => throw UnimplementedError();
}

Widget _dialogApp() {
  return MaterialApp(
    theme: ThemeData(useMaterial3: true),
    home: Scaffold(
      body: FinancialCategoryFormDialog(
        onSubmit: ({
          required name,
          required type,
          description,
          icon,
          color,
        }) async {
          return null;
        },
      ),
    ),
  );
}

Future<void> _selectType(WidgetTester tester, String label) async {
  await tester.tap(find.byType(DropdownButtonFormField<CategoryType>));
  await tester.pumpAndSettle();
  await tester.tap(find.text(label).last);
  await tester.pumpAndSettle();
}

class FakeFinancialCategoryRepository implements FinancialCategoryRepository {
  FakeFinancialCategoryRepository({
    this.categories = const <FinancialCategory>[],
    this.pendingCategories,
    this.deleteException,
  });

  List<FinancialCategory> categories;
  Completer<List<FinancialCategory>>? pendingCategories;
  Object? deleteException;
  List<String> createdNames = <String>[];
  List<String> deletedUuids = <String>[];

  @override
  Future<List<FinancialCategory>> getCategories() {
    final pending = pendingCategories;
    if (pending != null) {
      return pending.future;
    }
    return Future.value(categories);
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
    createdNames.add(name);
    final category = _category('created-${createdNames.length}', name, type);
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
    final updated = _category(uuid, name, type);
    categories = categories
        .map((category) => category.uuid == uuid ? updated : category)
        .toList();
    return updated;
  }

  @override
  Future<void> deleteCategory(String uuid) async {
    final exception = deleteException;
    if (exception != null) {
      throw exception;
    }
    deletedUuids.add(uuid);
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
