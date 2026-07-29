import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../domain/entities/financial_transaction.dart';
import '../../domain/enums/transaction_type.dart';
import '../providers/financial_category_providers.dart';
import '../providers/financial_transaction_providers.dart';
import '../providers/financial_transaction_state.dart';

class FinancialTransactionsSection extends ConsumerWidget {
  const FinancialTransactionsSection({super.key});

  String _money(double value) => 'R\$ ${value.toStringAsFixed(2)}';

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final state = ref.watch(financialTransactionControllerProvider);
    final controller =
        ref.read(financialTransactionControllerProvider.notifier);
    return Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
      if (state.summary != null) ...[
        LayoutBuilder(builder: (context, constraints) {
          final width = constraints.maxWidth >= 720
              ? (constraints.maxWidth - 32) / 3
              : constraints.maxWidth;
          return Wrap(spacing: 16, runSpacing: 12, children: [
            _Kpi(
                width: width,
                label: 'Income',
                value: _money(state.summary!.totalIncome),
                icon: Icons.trending_up,
                color: Colors.green),
            _Kpi(
                width: width,
                label: 'Expenses',
                value: _money(state.summary!.totalExpense),
                icon: Icons.trending_down,
                color: Colors.red),
            _Kpi(
                width: width,
                label: 'Net result',
                value: _money(state.summary!.netBalance),
                icon: Icons.account_balance_wallet_outlined,
                color: state.summary!.netBalance >= 0
                    ? Colors.blue
                    : Colors.orange),
          ]);
        }),
        const SizedBox(height: 24),
      ],
      Row(children: [
        Expanded(
            child: Text('Transactions',
                style: Theme.of(context).textTheme.titleLarge)),
        IconButton(
            tooltip: 'Refresh',
            onPressed: () => controller.load(force: true),
            icon: const Icon(Icons.refresh)),
        FilledButton.icon(
            onPressed: state.isMutating ? null : () => _openForm(context, ref),
            icon: const Icon(Icons.add),
            label: const Text('Add')),
      ]),
      const SizedBox(height: 12),
      Wrap(spacing: 12, runSpacing: 12, children: [
        SizedBox(
            width: 320,
            child: TextField(
                onChanged: controller.search,
                decoration: const InputDecoration(
                    prefixIcon: Icon(Icons.search),
                    labelText: 'Search transactions'))),
        DropdownButton<TransactionType?>(
            value: state.typeFilter,
            hint: const Text('All types'),
            items: const [
              DropdownMenuItem(value: null, child: Text('All types')),
              DropdownMenuItem(
                  value: TransactionType.income, child: Text('Income')),
              DropdownMenuItem(
                  value: TransactionType.expense, child: Text('Expense'))
            ],
            onChanged: controller.filter),
        OutlinedButton.icon(
          onPressed: () => _pickPeriod(context, state, controller),
          icon: const Icon(Icons.date_range_outlined),
          label: Text(state.fromDate == null
              ? 'All dates'
              : '${state.fromDate!.day}/${state.fromDate!.month}/${state.fromDate!.year} – '
                  '${state.toDate!.day}/${state.toDate!.month}/${state.toDate!.year}'),
        ),
        if (state.fromDate != null)
          IconButton(
            tooltip: 'Clear period',
            onPressed: () => controller.period(clear: true),
            icon: const Icon(Icons.filter_alt_off_outlined),
          ),
      ]),
      const SizedBox(height: 16),
      switch (state.status) {
        FinancialTransactionStatus.initial ||
        FinancialTransactionStatus.loading =>
          const Padding(
              padding: EdgeInsets.symmetric(vertical: 24),
              child: LinearProgressIndicator()),
        FinancialTransactionStatus.failure => _Message(
            icon: Icons.error_outline,
            text: state.message ?? 'Unable to load transactions.',
            action: () => controller.load(force: true)),
        FinancialTransactionStatus.empty => const _Message(
            icon: Icons.receipt_long_outlined,
            text: 'No transactions yet. Add income or an expense to begin.'),
        FinancialTransactionStatus.loaded => state.visibleTransactions.isEmpty
            ? const _Message(
                icon: Icons.search_off,
                text: 'No transactions match these filters.')
            : Column(
                children: state.visibleTransactions
                    .map((item) => Card(
                        child: ListTile(
                            leading: CircleAvatar(
                                child: Icon(item.type == TransactionType.income
                                    ? Icons.arrow_downward
                                    : Icons.arrow_upward)),
                            title: Text(item.description?.isNotEmpty == true
                                ? item.description!
                                : item.source.apiValue),
                            subtitle: Text(
                                '${item.occurredAt.day.toString().padLeft(2, '0')}/'
                                '${item.occurredAt.month.toString().padLeft(2, '0')}/${item.occurredAt.year} · ${item.source.apiValue}'),
                            trailing: Wrap(
                                crossAxisAlignment: WrapCrossAlignment.center,
                                children: [
                                  Text(
                                      '${item.type == TransactionType.expense ? '-' : '+'}${_money(item.amount)}'),
                                  IconButton(
                                      tooltip: 'Edit',
                                      icon: const Icon(Icons.edit_outlined),
                                      onPressed: () => _openForm(context, ref,
                                          transaction: item)),
                                  IconButton(
                                      tooltip: 'Delete',
                                      icon: const Icon(Icons.delete_outline),
                                      onPressed: () =>
                                          _delete(context, ref, item)),
                                ]))))
                    .toList()),
      },
      if (state.monthly.isNotEmpty) ...[
        const SizedBox(height: 24),
        Text('Monthly history', style: Theme.of(context).textTheme.titleLarge),
        const SizedBox(height: 12),
        ...state.monthly.map((item) => ListTile(
            title: Text(item.month),
            subtitle: LinearProgressIndicator(
                value: item.income <= 0
                    ? 0
                    : (item.expense / item.income).clamp(0, 1)),
            trailing: Text(_money(item.netBalance)))),
      ],
    ]);
  }

  Future<void> _pickPeriod(
      BuildContext context,
      FinancialTransactionState state,
      FinancialTransactionController controller) async {
    final range = await showDateRangePicker(
      context: context,
      firstDate: DateTime(2000),
      lastDate: DateTime.now(),
      initialDateRange: state.fromDate == null
          ? null
          : DateTimeRange(start: state.fromDate!, end: state.toDate!),
    );
    if (range != null) {
      controller.period(from: range.start, to: range.end);
    }
  }

  Future<void> _openForm(BuildContext context, WidgetRef ref,
      {FinancialTransaction? transaction}) async {
    final categories = ref.read(financialCategoryControllerProvider).categories;
    if (categories.isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(const SnackBar(
          content: Text('Create a category before adding a transaction.')));
      return;
    }
    final result = await showDialog<bool>(
        context: context,
        barrierDismissible: false,
        builder: (_) => _TransactionDialog(
            transaction: transaction,
            categories: categories
                .map((item) => (
                      uuid: item.uuid,
                      name: item.name,
                      type: item.type.apiValue
                    ))
                .toList(),
            onSave: (
                    {required categoryUuid,
                    required amount,
                    required type,
                    required occurredAt,
                    description}) =>
                ref.read(financialTransactionControllerProvider.notifier).save(
                    uuid: transaction?.uuid,
                    categoryUuid: categoryUuid,
                    amount: amount,
                    type: type,
                    occurredAt: occurredAt,
                    description: description)));
    if (context.mounted && result == true) {
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(
          content: Text(transaction == null
              ? 'Transaction created.'
              : 'Transaction updated.')));
    }
  }

  Future<void> _delete(
      BuildContext context, WidgetRef ref, FinancialTransaction item) async {
    final confirmed = await showDialog<bool>(
        context: context,
        builder: (_) => AlertDialog(
                title: const Text('Delete transaction?'),
                content: const Text('This transaction will become inactive.'),
                actions: [
                  TextButton(
                      onPressed: () => Navigator.pop(context, false),
                      child: const Text('Cancel')),
                  FilledButton(
                      onPressed: () => Navigator.pop(context, true),
                      child: const Text('Delete'))
                ]));
    if (confirmed != true) return;
    final error = await ref
        .read(financialTransactionControllerProvider.notifier)
        .delete(item.uuid);
    if (context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(error ?? 'Transaction deleted.')));
    }
  }
}

class _Kpi extends StatelessWidget {
  const _Kpi(
      {required this.width,
      required this.label,
      required this.value,
      required this.icon,
      required this.color});
  final double width;
  final String label;
  final String value;
  final IconData icon;
  final Color color;
  @override
  Widget build(BuildContext context) => SizedBox(
      width: width,
      child: Card(
          child: Padding(
              padding: const EdgeInsets.all(16),
              child: Row(children: [
                Icon(icon, color: color),
                const SizedBox(width: 12),
                Expanded(
                    child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                      Text(label),
                      Text(value, style: Theme.of(context).textTheme.titleLarge)
                    ]))
              ]))));
}

class _Message extends StatelessWidget {
  const _Message({required this.icon, required this.text, this.action});
  final IconData icon;
  final String text;
  final VoidCallback? action;
  @override
  Widget build(BuildContext context) => Card(
      child: Padding(
          padding: const EdgeInsets.all(24),
          child: Row(children: [
            Icon(icon),
            const SizedBox(width: 12),
            Expanded(child: Text(text)),
            if (action != null)
              TextButton(onPressed: action, child: const Text('Retry'))
          ])));
}

typedef _CategoryOption = ({String uuid, String name, String type});
typedef _SaveTransaction = Future<String?> Function(
    {required String categoryUuid,
    required double amount,
    required TransactionType type,
    required DateTime occurredAt,
    String? description});

class _TransactionDialog extends StatefulWidget {
  const _TransactionDialog(
      {required this.categories, required this.onSave, this.transaction});
  final List<_CategoryOption> categories;
  final _SaveTransaction onSave;
  final FinancialTransaction? transaction;
  @override
  State<_TransactionDialog> createState() => _TransactionDialogState();
}

class _TransactionDialogState extends State<_TransactionDialog> {
  final _formKey = GlobalKey<FormState>();
  late final TextEditingController _amount;
  late final TextEditingController _description;
  late String _categoryUuid;
  late TransactionType _type;
  late DateTime _date;
  bool _saving = false;
  @override
  void initState() {
    super.initState();
    final item = widget.transaction;
    _categoryUuid = item?.categoryUuid ?? widget.categories.first.uuid;
    _type = item?.type ?? TransactionType.expense;
    _date = item?.occurredAt ?? DateTime.now();
    _amount = TextEditingController(text: item?.amount.toStringAsFixed(2));
    _description = TextEditingController(text: item?.description);
  }

  @override
  void dispose() {
    _amount.dispose();
    _description.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => AlertDialog(
          title: Text(widget.transaction == null
              ? 'Add transaction'
              : 'Edit transaction'),
          content: SizedBox(
              width: 440,
              child: Form(
                  key: _formKey,
                  child: Column(mainAxisSize: MainAxisSize.min, children: [
                    DropdownButtonFormField<String>(
                        initialValue: _categoryUuid,
                        decoration:
                            const InputDecoration(labelText: 'Category'),
                        items: widget.categories
                            .map((item) => DropdownMenuItem(
                                value: item.uuid, child: Text(item.name)))
                            .toList(),
                        onChanged: (value) => _categoryUuid = value!),
                    const SizedBox(height: 12),
                    DropdownButtonFormField<TransactionType>(
                        initialValue: _type,
                        decoration: const InputDecoration(labelText: 'Type'),
                        items: const [
                          DropdownMenuItem(
                              value: TransactionType.income,
                              child: Text('Income')),
                          DropdownMenuItem(
                              value: TransactionType.expense,
                              child: Text('Expense'))
                        ],
                        onChanged: (value) => _type = value!),
                    const SizedBox(height: 12),
                    TextFormField(
                        controller: _amount,
                        keyboardType: const TextInputType.numberWithOptions(
                            decimal: true),
                        decoration: const InputDecoration(labelText: 'Amount'),
                        validator: (value) {
                          final amount = double.tryParse(
                              (value ?? '').replaceAll(',', '.'));
                          return amount == null || amount <= 0
                              ? 'Enter an amount greater than zero.'
                              : null;
                        }),
                    const SizedBox(height: 12),
                    TextFormField(
                        controller: _description,
                        decoration: const InputDecoration(
                            labelText: 'Description (optional)'),
                        maxLength: 255),
                    TextButton.icon(
                        onPressed: _pickDate,
                        icon: const Icon(Icons.calendar_today),
                        label:
                            Text('${_date.day}/${_date.month}/${_date.year}')),
                  ]))),
          actions: [
            TextButton(
                onPressed: _saving ? null : () => Navigator.pop(context),
                child: const Text('Cancel')),
            FilledButton(
                onPressed: _saving ? null : _submit,
                child: Text(_saving ? 'Saving…' : 'Save'))
          ]);
  Future<void> _pickDate() async {
    final value = await showDatePicker(
        context: context,
        initialDate: _date,
        firstDate: DateTime(2000),
        lastDate: DateTime.now());
    if (value != null) setState(() => _date = value);
  }

  Future<void> _submit() async {
    if (!_formKey.currentState!.validate()) return;
    setState(() => _saving = true);
    final error = await widget.onSave(
        categoryUuid: _categoryUuid,
        amount: double.parse(_amount.text.replaceAll(',', '.')),
        type: _type,
        occurredAt: _date,
        description:
            _description.text.trim().isEmpty ? null : _description.text.trim());
    if (!mounted) return;
    if (error == null) {
      Navigator.pop(context, true);
    } else {
      setState(() => _saving = false);
      ScaffoldMessenger.of(context)
          .showSnackBar(SnackBar(content: Text(error)));
    }
  }
}
