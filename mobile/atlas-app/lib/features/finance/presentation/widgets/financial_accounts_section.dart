import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../domain/entities/financial_account.dart';
import '../providers/financial_account_providers.dart';

class FinancialAccountsSection extends ConsumerWidget {
  const FinancialAccountsSection({super.key});
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final state = ref.watch(financialAccountControllerProvider);
    return Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
      Row(children: [
        Expanded(
            child: Text('Accounts',
                style: Theme.of(context).textTheme.titleLarge)),
        FilledButton.icon(
            onPressed: state.isMutating ? null : () => _form(context, ref),
            icon: const Icon(Icons.add),
            label: const Text('Create account'))
      ]),
      const SizedBox(height: 12),
      if (state.status == FinancialAccountStatus.loading)
        const Center(child: CircularProgressIndicator())
      else if (state.status == FinancialAccountStatus.failure)
        _Message(state.message ?? 'Unable to load accounts.',
            action: () => ref
                .read(financialAccountControllerProvider.notifier)
                .load(force: true))
      else if (state.status == FinancialAccountStatus.empty ||
          state.status == FinancialAccountStatus.initial)
        const _Message(
            'No accounts yet. Create one to track where your money is held.')
      else
        ...state.accounts.map((account) => Card(
            child: ListTile(
                leading: const Icon(Icons.account_balance_wallet_outlined),
                title: Text(account.name),
                subtitle: Text(
                    '${account.type.label} · ${account.currency} ${account.currentBalance.toStringAsFixed(2)}'),
                trailing: MenuAnchor(
                    builder: (context, controller, child) => IconButton(
                        onPressed: controller.open,
                        icon: const Icon(Icons.more_vert)),
                    menuChildren: [
                      MenuItemButton(
                          onPressed: () => _form(context, ref, account),
                          child: const Text('Edit')),
                      MenuItemButton(
                          onPressed: () => _delete(context, ref, account),
                          child: const Text('Deactivate'))
                    ])))),
    ]);
  }

  Future<void> _form(BuildContext context, WidgetRef ref,
      [FinancialAccount? account]) async {
    final name = TextEditingController(text: account?.name);
    final currency = TextEditingController(text: account?.currency ?? 'BRL');
    final initial = TextEditingController(
        text: account?.initialBalance.toStringAsFixed(2) ?? '0.00');
    final current = TextEditingController(
        text: account?.currentBalance.toStringAsFixed(2) ?? '0.00');
    var type = account?.type ?? FinancialAccountType.checking;
    final submitted = await showDialog<bool>(
        context: context,
        builder: (dialogContext) => StatefulBuilder(
            builder: (context, setState) => AlertDialog(
                    title: Text(
                        account == null ? 'Create account' : 'Edit account'),
                    content: SizedBox(
                        width: 420,
                        child:
                            Column(mainAxisSize: MainAxisSize.min, children: [
                          TextField(
                              controller: name,
                              decoration:
                                  const InputDecoration(labelText: 'Name')),
                          DropdownButtonFormField(
                              initialValue: type,
                              decoration:
                                  const InputDecoration(labelText: 'Type'),
                              items: FinancialAccountType.values
                                  .map((v) => DropdownMenuItem(
                                      value: v, child: Text(v.label)))
                                  .toList(),
                              onChanged: (v) => setState(() => type = v!)),
                          TextField(
                              controller: currency,
                              maxLength: 3,
                              textCapitalization: TextCapitalization.characters,
                              decoration:
                                  const InputDecoration(labelText: 'Currency')),
                          Row(children: [
                            Expanded(
                                child: TextField(
                                    controller: initial,
                                    keyboardType:
                                        const TextInputType.numberWithOptions(
                                            decimal: true),
                                    decoration: const InputDecoration(
                                        labelText: 'Initial balance'))),
                            const SizedBox(width: 12),
                            Expanded(
                                child: TextField(
                                    controller: current,
                                    keyboardType:
                                        const TextInputType.numberWithOptions(
                                            decimal: true),
                                    decoration: const InputDecoration(
                                        labelText: 'Current balance')))
                          ])
                        ])),
                    actions: [
                      TextButton(
                          onPressed: () => Navigator.pop(dialogContext, false),
                          child: const Text('Cancel')),
                      FilledButton(
                          onPressed: () => Navigator.pop(dialogContext, true),
                          child: const Text('Save'))
                    ])));
    if (submitted != true || !context.mounted) {
      return;
    }
    final error = await ref
        .read(financialAccountControllerProvider.notifier)
        .save(
            uuid: account?.uuid,
            name: name.text.trim(),
            type: type,
            currency: currency.text.trim().toUpperCase(),
            initialBalance:
                double.tryParse(initial.text.replaceAll(',', '.')) ?? 0,
            currentBalance:
                double.tryParse(current.text.replaceAll(',', '.')) ?? 0);
    if (context.mounted) {
      ScaffoldMessenger.of(context)
          .showSnackBar(SnackBar(content: Text(error ?? 'Account saved.')));
    }
  }

  Future<void> _delete(
      BuildContext context, WidgetRef ref, FinancialAccount account) async {
    final confirmed = await showDialog<bool>(
        context: context,
        builder: (c) => AlertDialog(
                title: const Text('Deactivate account?'),
                content: Text(account.name),
                actions: [
                  TextButton(
                      onPressed: () => Navigator.pop(c, false),
                      child: const Text('Cancel')),
                  FilledButton(
                      onPressed: () => Navigator.pop(c, true),
                      child: const Text('Deactivate'))
                ]));
    if (confirmed != true) {
      return;
    }
    final error = await ref
        .read(financialAccountControllerProvider.notifier)
        .delete(account.uuid);
    if (context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(error ?? 'Account deactivated.')));
    }
  }
}

class _Message extends StatelessWidget {
  const _Message(this.text, {this.action});
  final String text;
  final VoidCallback? action;
  @override
  Widget build(BuildContext context) => Card(
      child: Padding(
          padding: const EdgeInsets.all(16),
          child: Row(children: [
            Expanded(child: Text(text)),
            if (action != null)
              TextButton(onPressed: action, child: const Text('Retry'))
          ])));
}
