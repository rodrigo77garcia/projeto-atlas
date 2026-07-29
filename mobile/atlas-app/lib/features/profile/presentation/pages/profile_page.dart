import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../../shared/widgets/page_header.dart';
import '../../../auth/presentation/providers/auth_controller.dart';
import '../providers/profile_providers.dart';

class ProfilePage extends ConsumerStatefulWidget {
  const ProfilePage({super.key});

  @override
  ConsumerState<ProfilePage> createState() => _ProfilePageState();
}

class _ProfilePageState extends ConsumerState<ProfilePage> {
  @override
  void initState() {
    super.initState();
    Future.microtask(() => ref.read(profileControllerProvider.notifier).load());
  }

  @override
  Widget build(BuildContext context) {
    final user = ref.watch(authControllerProvider).user;
    final driverProfile = ref.watch(profileControllerProvider);

    return SingleChildScrollView(
      padding: const EdgeInsets.all(24),
      child: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 720),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: <Widget>[
              const PageHeader(
                title: 'Profile',
                subtitle: 'Your authenticated Atlas account information.',
              ),
              const SizedBox(height: 16),
              Wrap(
                spacing: 12,
                runSpacing: 12,
                children: [
                  OutlinedButton.icon(
                    onPressed: user == null
                        ? null
                        : () => _edit(context, ref, user.name, user.email),
                    icon: const Icon(Icons.edit_outlined),
                    label: const Text('Edit profile'),
                  ),
                  FilledButton.icon(
                    onPressed: () =>
                        ref.read(authControllerProvider.notifier).logout(),
                    icon: const Icon(Icons.logout),
                    label: const Text('Logout'),
                  ),
                ],
              ),
              const SizedBox(height: 20),
              Card(
                margin: EdgeInsets.zero,
                child: Padding(
                  padding: const EdgeInsets.all(20),
                  child: driverProfile.status == ProfileStatus.loading ||
                          driverProfile.status == ProfileStatus.initial
                      ? const LinearProgressIndicator()
                      : Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text('Driver work context',
                                style: Theme.of(context).textTheme.titleMedium),
                            const SizedBox(height: 12),
                            _ProfileRow(
                                label: 'Work mode',
                                value: driverProfile.profile?.workMode ==
                                        'FULL_TIME'
                                    ? 'Full time'
                                    : driverProfile.profile?.workMode ==
                                            'PART_TIME'
                                        ? 'Part time'
                                        : 'Not configured'),
                            const Divider(height: 24),
                            _ProfileRow(
                                label: 'Hours/week',
                                value: driverProfile.profile?.weeklyHours
                                        .toString() ??
                                    '-'),
                            const Divider(height: 24),
                            _ProfileRow(
                                label: 'City',
                                value: driverProfile.profile?.city ?? '-'),
                            const SizedBox(height: 16),
                            OutlinedButton.icon(
                              onPressed: () => _editDriver(context),
                              icon: const Icon(Icons.work_outline),
                              label: Text(driverProfile.profile == null
                                  ? 'Configure work context'
                                  : 'Edit work context'),
                            ),
                          ],
                        ),
                ),
              ),
              const SizedBox(height: 24),
              Card(
                margin: EdgeInsets.zero,
                child: Padding(
                  padding: const EdgeInsets.all(20),
                  child: Column(
                    children: <Widget>[
                      _ProfileRow(label: 'Name', value: user?.name ?? '-'),
                      const Divider(height: 24),
                      _ProfileRow(label: 'Email', value: user?.email ?? '-'),
                      const Divider(height: 24),
                      _ProfileRow(
                        label: 'Status',
                        value: user?.enabled == true ? 'Active' : 'Inactive',
                      ),
                    ],
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Future<void> _edit(
      BuildContext context, WidgetRef ref, String name, String email) async {
    final nameController = TextEditingController(text: name);
    final emailController = TextEditingController(text: email);
    final formKey = GlobalKey<FormState>();
    var saving = false;
    final result = await showDialog<bool>(
        context: context,
        barrierDismissible: false,
        builder: (dialogContext) => StatefulBuilder(
            builder: (context, setState) => AlertDialog(
                    title: const Text('Edit profile'),
                    content: SizedBox(
                        width: 420,
                        child: Form(
                            key: formKey,
                            child: Column(
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  TextFormField(
                                      controller: nameController,
                                      decoration: const InputDecoration(
                                          labelText: 'Name'),
                                      validator: (value) =>
                                          (value ?? '').trim().isEmpty
                                              ? 'Name is required.'
                                              : null),
                                  const SizedBox(height: 12),
                                  TextFormField(
                                      controller: emailController,
                                      decoration: const InputDecoration(
                                          labelText: 'Email'),
                                      keyboardType: TextInputType.emailAddress,
                                      validator: (value) {
                                        final text = (value ?? '').trim();
                                        return !text.contains('@') ||
                                                !text.contains('.')
                                            ? 'Enter a valid email.'
                                            : null;
                                      })
                                ]))),
                    actions: [
                      TextButton(
                          onPressed: saving
                              ? null
                              : () => Navigator.pop(dialogContext),
                          child: const Text('Cancel')),
                      FilledButton(
                          onPressed: saving
                              ? null
                              : () async {
                                  if (!formKey.currentState!.validate()) return;
                                  setState(() => saving = true);
                                  final error = await ref
                                      .read(authControllerProvider.notifier)
                                      .updateProfile(
                                          name: nameController.text.trim(),
                                          email: emailController.text.trim());
                                  if (!dialogContext.mounted) {
                                    return;
                                  }
                                  if (error == null) {
                                    Navigator.pop(dialogContext, true);
                                  } else {
                                    setState(() => saving = false);
                                    ScaffoldMessenger.of(dialogContext)
                                        .showSnackBar(
                                            SnackBar(content: Text(error)));
                                  }
                                },
                          child: Text(saving ? 'Saving…' : 'Save'))
                    ])));
    nameController.dispose();
    emailController.dispose();
    if (context.mounted && result == true) {
      ScaffoldMessenger.of(context)
          .showSnackBar(const SnackBar(content: Text('Profile updated.')));
    }
  }

  Future<void> _editDriver(BuildContext context) async {
    final current = ref.read(profileControllerProvider).profile;
    var workMode = current?.workMode ?? 'FULL_TIME';
    final hours =
        TextEditingController(text: current?.weeklyHours.toString() ?? '40');
    final city = TextEditingController(text: current?.city);
    final key = GlobalKey<FormState>();
    final result = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => StatefulBuilder(
        builder: (context, setState) => AlertDialog(
          title: const Text('Driver work context'),
          content: SizedBox(
            width: 420,
            child: Form(
              key: key,
              child: Column(mainAxisSize: MainAxisSize.min, children: [
                DropdownButtonFormField<String>(
                  initialValue: workMode,
                  decoration: const InputDecoration(labelText: 'Work mode'),
                  items: const [
                    DropdownMenuItem(
                        value: 'FULL_TIME', child: Text('Full time')),
                    DropdownMenuItem(
                        value: 'PART_TIME', child: Text('Part time')),
                  ],
                  onChanged: (value) => setState(() => workMode = value!),
                ),
                const SizedBox(height: 12),
                TextFormField(
                  controller: hours,
                  keyboardType: TextInputType.number,
                  decoration: const InputDecoration(labelText: 'Weekly hours'),
                  validator: (value) {
                    final number = int.tryParse(value ?? '');
                    return number == null || number < 1 || number > 168
                        ? 'Enter a value from 1 to 168.'
                        : null;
                  },
                ),
                const SizedBox(height: 12),
                TextFormField(
                  controller: city,
                  decoration:
                      const InputDecoration(labelText: 'City (optional)'),
                  maxLength: 120,
                ),
              ]),
            ),
          ),
          actions: [
            TextButton(
                onPressed: () => Navigator.pop(dialogContext),
                child: const Text('Cancel')),
            FilledButton(
              onPressed: () async {
                if (!key.currentState!.validate()) {
                  return;
                }
                final error = await ref
                    .read(profileControllerProvider.notifier)
                    .save(
                      workMode: workMode,
                      weeklyHours: int.parse(hours.text),
                      city: city.text.trim().isEmpty ? null : city.text.trim(),
                    );
                if (!dialogContext.mounted) {
                  return;
                }
                if (error == null) {
                  Navigator.pop(dialogContext, true);
                } else {
                  ScaffoldMessenger.of(dialogContext)
                      .showSnackBar(SnackBar(content: Text(error)));
                }
              },
              child: const Text('Save'),
            ),
          ],
        ),
      ),
    );
    hours.dispose();
    city.dispose();
    if (context.mounted && result == true) {
      ScaffoldMessenger.of(context)
          .showSnackBar(const SnackBar(content: Text('Work context updated.')));
    }
  }
}

class _ProfileRow extends StatelessWidget {
  const _ProfileRow({
    required this.label,
    required this.value,
  });

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: <Widget>[
        SizedBox(
          width: 96,
          child: Text(
            label,
            style: Theme.of(context).textTheme.labelLarge,
          ),
        ),
        Expanded(child: Text(value)),
      ],
    );
  }
}
