import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';

class AtlasPlaceholderPage extends StatelessWidget {
  const AtlasPlaceholderPage({
    required this.title,
    required this.subtitle,
    this.actions = const <AtlasPlaceholderAction>[],
    super.key,
  });

  final String title;
  final String subtitle;
  final List<AtlasPlaceholderAction> actions;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Scaffold(
      body: SafeArea(
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 420),
            child: Padding(
              padding: const EdgeInsets.all(24),
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: <Widget>[
                  Icon(
                    Icons.account_balance_wallet_outlined,
                    size: 56,
                    color: colorScheme.primary,
                  ),
                  const SizedBox(height: 24),
                  Text(
                    title,
                    textAlign: TextAlign.center,
                    style: Theme.of(context).textTheme.headlineMedium,
                  ),
                  const SizedBox(height: 12),
                  Text(
                    subtitle,
                    textAlign: TextAlign.center,
                    style: Theme.of(context).textTheme.bodyLarge,
                  ),
                  if (actions.isNotEmpty) ...<Widget>[
                    const SizedBox(height: 32),
                    for (final action in actions) ...<Widget>[
                      FilledButton(
                        onPressed: () => context.go(action.route),
                        child: Text(action.label),
                      ),
                      const SizedBox(height: 12),
                    ],
                  ],
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}

class AtlasPlaceholderAction {
  const AtlasPlaceholderAction({
    required this.label,
    required this.route,
  });

  final String label;
  final String route;
}
