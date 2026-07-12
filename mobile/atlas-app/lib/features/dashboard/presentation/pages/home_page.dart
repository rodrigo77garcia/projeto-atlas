import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../auth/presentation/providers/auth_controller.dart';
import '../../../../shared/widgets/page_header.dart';
import '../../../../shared/widgets/section_card.dart';

class HomePage extends ConsumerWidget {
  const HomePage({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final authState = ref.watch(authControllerProvider);
    final user = authState.user;

    return SingleChildScrollView(
      padding: const EdgeInsets.all(24),
      child: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 1120),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: <Widget>[
              PageHeader(
                title:
                    user == null ? 'Welcome to Atlas' : 'Welcome, ${user.name}',
                subtitle:
                    'Your financial decision support workspace is being prepared.',
              ),
              const SizedBox(height: 24),
              LayoutBuilder(
                builder: (context, constraints) {
                  final cardWidth = constraints.maxWidth >= 900
                      ? (constraints.maxWidth - 32) / 3
                      : constraints.maxWidth;

                  return Wrap(
                    spacing: 16,
                    runSpacing: 16,
                    children: <Widget>[
                      SizedBox(
                        width: cardWidth,
                        child: const SectionCard(
                          icon: Icons.account_balance_wallet_outlined,
                          title: 'Financial Summary',
                          description:
                              'Income, expenses, and balance will appear here after the Finance module is connected.',
                        ),
                      ),
                      SizedBox(
                        width: cardWidth,
                        child: const SectionCard(
                          icon: Icons.directions_car_outlined,
                          title: 'Driver Summary',
                          description:
                              'Vehicles, rides, fuel, and maintenance indicators will appear in future Driver sprints.',
                        ),
                      ),
                      SizedBox(
                        width: cardWidth,
                        child: const SectionCard(
                          icon: Icons.psychology_outlined,
                          title: 'Insights',
                          description:
                              'Decision support insights will be introduced when analytics and AI features are ready.',
                        ),
                      ),
                    ],
                  );
                },
              ),
            ],
          ),
        ),
      ),
    );
  }
}
