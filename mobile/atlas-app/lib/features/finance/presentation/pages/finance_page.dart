import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../domain/entities/financial_category.dart';
import '../../../../shared/widgets/page_header.dart';
import '../providers/financial_category_providers.dart';
import '../providers/financial_category_state.dart';
import '../widgets/financial_category_form_dialog.dart';
import '../widgets/financial_category_tile.dart';
import '../widgets/financial_transactions_section.dart';
import '../providers/financial_transaction_providers.dart';
import '../../../../core/events/data_change_event.dart';
import '../providers/financial_account_providers.dart';
import '../widgets/financial_accounts_section.dart';

class FinancePage extends ConsumerStatefulWidget {
  const FinancePage({super.key});

  @override
  ConsumerState<FinancePage> createState() => _FinancePageState();
}

class _FinancePageState extends ConsumerState<FinancePage> {
  @override
  void initState() {
    super.initState();
    Future.microtask(
      () async {
        await ref
            .read(financialCategoryControllerProvider.notifier)
            .loadCategories();
        await ref.read(financialTransactionControllerProvider.notifier).load();
        await ref.read(financialAccountControllerProvider.notifier).load();
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    ref.listen<DataChangeEvent?>(dataChangeEventProvider, (_, event) {
      if (event?.domain == DataDomain.finance) {
        ref
            .read(financialTransactionControllerProvider.notifier)
            .load(force: true);
        ref
            .read(financialCategoryControllerProvider.notifier)
            .loadCategories(force: true);
        ref.read(financialAccountControllerProvider.notifier).load(force: true);
      }
    });
    final state = ref.watch(financialCategoryControllerProvider);

    return SingleChildScrollView(
      padding: const EdgeInsets.all(24),
      child: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 1120),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: <Widget>[
              const PageHeader(
                title: 'Finance',
                subtitle:
                    'Manage the categories that organize income and expenses.',
              ),
              const SizedBox(height: 24),
              const FinancialAccountsSection(),
              const SizedBox(height: 32),
              _CategoriesSection(
                state: state,
                onCreate: () => _openCategoryForm(context),
                onEdit: (category) => _openCategoryForm(
                  context,
                  category: category,
                ),
                onDelete: (category) => _confirmDelete(context, category),
                onRetry: () => ref
                    .read(financialCategoryControllerProvider.notifier)
                    .retry(),
              ),
              const SizedBox(height: 32),
              const FinancialTransactionsSection(),
            ],
          ),
        ),
      ),
    );
  }

  Future<void> _openCategoryForm(
    BuildContext context, {
    FinancialCategory? category,
  }) async {
    final controller = ref.read(financialCategoryControllerProvider.notifier);
    final result = await showDialog<bool>(
      context: context,
      barrierDismissible: false,
      builder: (context) {
        return FinancialCategoryFormDialog(
          initialCategory: category,
          onSubmit: ({
            required name,
            required type,
            description,
            icon,
            color,
          }) {
            if (category == null) {
              return controller.createCategory(
                name: name,
                type: type,
                description: description,
                icon: icon,
                color: color,
              );
            }

            return controller.updateCategory(
              uuid: category.uuid,
              name: name,
              type: type,
              description: description,
              icon: icon,
              color: color,
            );
          },
        );
      },
    );

    if (!context.mounted || result != true) {
      return;
    }

    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(
          category == null ? 'Category created.' : 'Category updated.',
        ),
      ),
    );
  }

  Future<void> _confirmDelete(
    BuildContext context,
    FinancialCategory category,
  ) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: const Text('Deactivate category?'),
          content: Text(
            '${category.name} will become inactive and will no longer appear in the active category list.',
          ),
          actions: <Widget>[
            TextButton(
              onPressed: () => Navigator.of(context).pop(false),
              child: const Text('Cancel'),
            ),
            FilledButton(
              onPressed: () => Navigator.of(context).pop(true),
              child: const Text('Deactivate'),
            ),
          ],
        );
      },
    );

    if (confirmed != true || !context.mounted) {
      return;
    }

    final error = await ref
        .read(financialCategoryControllerProvider.notifier)
        .deleteCategory(category.uuid);

    if (!context.mounted) {
      return;
    }

    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(error ?? 'Category deactivated.'),
      ),
    );
  }
}

class _CategoriesSection extends StatelessWidget {
  const _CategoriesSection({
    required this.state,
    required this.onCreate,
    required this.onEdit,
    required this.onDelete,
    required this.onRetry,
  });

  final FinancialCategoryState state;
  final VoidCallback onCreate;
  final ValueChanged<FinancialCategory> onEdit;
  final ValueChanged<FinancialCategory> onDelete;
  final VoidCallback onRetry;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: <Widget>[
        Row(
          children: <Widget>[
            Expanded(
              child: Text(
                'Categories',
                style: Theme.of(context).textTheme.titleLarge,
              ),
            ),
            FilledButton.icon(
              onPressed: state.isMutating ? null : onCreate,
              icon: const Icon(Icons.add),
              label: const Text('Create category'),
            ),
          ],
        ),
        const SizedBox(height: 16),
        switch (state.status) {
          FinancialCategoryStatus.initial ||
          FinancialCategoryStatus.loading =>
            const Center(
              child: Padding(
                padding: EdgeInsets.all(24),
                child: CircularProgressIndicator(),
              ),
            ),
          FinancialCategoryStatus.failure => _InlineState(
              icon: Icons.error_outline,
              title: 'Unable to load categories',
              message: state.message ??
                  'Unable to load categories. Please try again.',
              action: OutlinedButton.icon(
                onPressed: onRetry,
                icon: const Icon(Icons.refresh),
                label: const Text('Retry'),
              ),
            ),
          FinancialCategoryStatus.empty => const _InlineState(
              icon: Icons.category_outlined,
              title: 'No categories yet',
              message:
                  'Create income and expense categories to organize your financial records.',
            ),
          FinancialCategoryStatus.loaded => _CategoryList(
              categories: state.categories,
              onEdit: onEdit,
              onDelete: onDelete,
            ),
        },
      ],
    );
  }
}

class _InlineState extends StatelessWidget {
  const _InlineState({
    required this.icon,
    required this.title,
    required this.message,
    this.action,
  });

  final IconData icon;
  final String title;
  final String message;
  final Widget? action;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        border: Border.all(color: colorScheme.outlineVariant),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: <Widget>[
          Icon(icon, color: colorScheme.primary),
          const SizedBox(height: 12),
          Text(title, style: Theme.of(context).textTheme.titleMedium),
          const SizedBox(height: 4),
          Text(message),
          if (action != null) ...<Widget>[
            const SizedBox(height: 16),
            action!,
          ],
        ],
      ),
    );
  }
}

class _CategoryList extends StatelessWidget {
  const _CategoryList({
    required this.categories,
    required this.onEdit,
    required this.onDelete,
  });

  final List<FinancialCategory> categories;
  final ValueChanged<FinancialCategory> onEdit;
  final ValueChanged<FinancialCategory> onDelete;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: <Widget>[
        for (final category in categories) ...<Widget>[
          FinancialCategoryTile(
            category: category,
            onEdit: () => onEdit(category),
            onDelete: () => onDelete(category),
          ),
          if (category != categories.last) const SizedBox(height: 12),
        ],
      ],
    );
  }
}
