import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../auth/presentation/providers/auth_controller.dart';
import '../../../../shared/widgets/page_header.dart';
import '../providers/dashboard_providers.dart';

class HomePage extends ConsumerStatefulWidget {
  const HomePage({super.key});
  @override
  ConsumerState<HomePage> createState() => _HomePageState();
}

class _HomePageState extends ConsumerState<HomePage> {
  @override
  void initState() {
    super.initState();
    Future.microtask(
        () => ref.read(dashboardControllerProvider.notifier).load());
  }

  @override
  Widget build(BuildContext context) {
    final user = ref.watch(authControllerProvider).user;
    final state = ref.watch(dashboardControllerProvider);
    return RefreshIndicator(
        onRefresh: () =>
            ref.read(dashboardControllerProvider.notifier).load(force: true),
        child: SingleChildScrollView(
            physics: const AlwaysScrollableScrollPhysics(),
            padding: const EdgeInsets.all(24),
            child: Center(
                child: ConstrainedBox(
                    constraints: const BoxConstraints(maxWidth: 1120),
                    child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          PageHeader(
                              title: user == null
                                  ? 'Atlas Dashboard'
                                  : 'Welcome, ${user.name}',
                              subtitle:
                                  'Your financial and driver operation at a glance.'),
                          const SizedBox(height: 24),
                          Text('Financial Summary',
                              style: Theme.of(context).textTheme.titleLarge),
                          const SizedBox(height: 12),
                          switch (state.status) {
                            DashboardStatus.initial ||
                            DashboardStatus.loading =>
                              const _DashboardSkeleton(),
                            DashboardStatus.failure => _DashboardError(
                                message: state.message,
                                retry: () => ref
                                    .read(dashboardControllerProvider.notifier)
                                    .load(force: true)),
                            DashboardStatus.loaded =>
                              _DashboardContent(state: state),
                          },
                          const SizedBox(height: 24),
                          Text('Driver Summary',
                              style: Theme.of(context).textTheme.titleLarge),
                          const SizedBox(height: 4),
                          const Text(
                              'Distance, consumption, rides, vehicles, and platforms are included in the indicators above.'),
                          const SizedBox(height: 20),
                          Text('Insights',
                              style: Theme.of(context).textTheme.titleLarge),
                          const SizedBox(height: 4),
                          Text(state.status == DashboardStatus.loaded
                              ? state.profit >= 0
                                  ? 'Your recorded operation is currently profitable.'
                                  : 'Expenses exceed revenue in the recorded period.'
                              : 'Insights become available when dashboard data is loaded.'),
                        ])))));
  }
}

class _DashboardContent extends StatelessWidget {
  const _DashboardContent({required this.state});
  final DashboardState state;
  String money(double value) => 'R\$ ${value.toStringAsFixed(2)}';
  @override
  Widget build(BuildContext context) =>
      LayoutBuilder(builder: (context, constraints) {
        final columns = constraints.maxWidth >= 900
            ? 4
            : constraints.maxWidth >= 560
                ? 2
                : 1;
        final width = (constraints.maxWidth - (columns - 1) * 16) / columns;
        final items = [
          ('Revenue', money(state.income), Icons.trending_up, Colors.green),
          ('Expenses', money(state.expense), Icons.trending_down, Colors.red),
          (
            'Profit',
            money(state.profit),
            Icons.account_balance_wallet_outlined,
            Colors.blue
          ),
          (
            'Consumption',
            '${state.consumptionKmPerLiter.toStringAsFixed(1)} km/L',
            Icons.local_gas_station,
            Colors.orange
          ),
          (
            'Distance',
            '${state.distanceKm.toStringAsFixed(1)} km',
            Icons.route,
            Colors.indigo
          ),
          (
            'Vehicles',
            '${state.vehicleCount}',
            Icons.directions_car,
            Colors.teal
          ),
          ('Platforms', '${state.platformCount}', Icons.apps, Colors.purple),
          (
            'Completed rides',
            '${state.completedRides}',
            Icons.check_circle_outline,
            Colors.cyan
          ),
        ];
        return Wrap(
            spacing: 16,
            runSpacing: 16,
            children: items
                .map((item) => SizedBox(
                    width: width,
                    child: Card(
                        child: Padding(
                            padding: const EdgeInsets.all(20),
                            child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Icon(item.$3, color: item.$4),
                                  const SizedBox(height: 16),
                                  Text(item.$1),
                                  const SizedBox(height: 4),
                                  Text(item.$2,
                                      style: Theme.of(context)
                                          .textTheme
                                          .headlineSmall)
                                ])))))
                .toList());
      });
}

class _DashboardSkeleton extends StatelessWidget {
  const _DashboardSkeleton();
  @override
  Widget build(BuildContext context) =>
      Wrap(spacing: 16, runSpacing: 16, children: [
        for (var i = 0; i < 8; i++)
          Container(
              width: 240,
              height: 130,
              decoration: BoxDecoration(
                  color: Theme.of(context).colorScheme.surfaceContainerHighest,
                  borderRadius: BorderRadius.circular(12)))
      ]);
}

class _DashboardError extends StatelessWidget {
  const _DashboardError({this.message, required this.retry});
  final String? message;
  final VoidCallback retry;
  @override
  Widget build(BuildContext context) => Card(
      child: Padding(
          padding: const EdgeInsets.all(24),
          child: Row(children: [
            const Icon(Icons.error_outline),
            const SizedBox(width: 12),
            Expanded(child: Text(message ?? 'Unable to load dashboard.')),
            TextButton.icon(
                onPressed: retry,
                icon: const Icon(Icons.refresh),
                label: const Text('Retry'))
          ])));
}
