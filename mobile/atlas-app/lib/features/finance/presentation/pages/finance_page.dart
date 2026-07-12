import 'package:flutter/material.dart';

import '../../../../shared/widgets/empty_state_card.dart';
import '../../../../shared/widgets/page_header.dart';

class FinancePage extends StatelessWidget {
  const FinancePage({super.key});

  @override
  Widget build(BuildContext context) {
    return SingleChildScrollView(
      padding: const EdgeInsets.all(24),
      child: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 1120),
          child: const Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: <Widget>[
              PageHeader(
                title: 'Finance',
                subtitle:
                    'The financial workspace will organize summaries, categories, and transactions.',
              ),
              SizedBox(height: 24),
              EmptyStateCard(
                icon: Icons.insights_outlined,
                title: 'Summary',
                message:
                    'Financial summary cards will be connected in a dedicated Finance sprint.',
              ),
              SizedBox(height: 16),
              EmptyStateCard(
                icon: Icons.category_outlined,
                title: 'Categories',
                message:
                    'Income and expense category management will appear here later.',
              ),
              SizedBox(height: 16),
              EmptyStateCard(
                icon: Icons.receipt_long_outlined,
                title: 'Transactions',
                message:
                    'Income and expense transactions are intentionally not loaded in this sprint.',
              ),
            ],
          ),
        ),
      ),
    );
  }
}
