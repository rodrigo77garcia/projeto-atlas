import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../../shared/widgets/empty_state_card.dart';
import '../../../../shared/widgets/page_header.dart';
import '../../domain/entities/driver_platform.dart';
import '../../domain/entities/vehicle.dart';
import '../providers/driver_providers.dart';
import '../widgets/driver_operational_tabs.dart';

class DriverPage extends ConsumerStatefulWidget {
  const DriverPage({super.key});
  @override
  ConsumerState<DriverPage> createState() => _DriverPageState();
}

class _DriverPageState extends ConsumerState<DriverPage> {
  @override
  void initState() {
    super.initState();
    Future.microtask(() => ref.read(driverControllerProvider.notifier).load());
  }

  @override
  Widget build(BuildContext context) {
    final state = ref.watch(driverControllerProvider);
    return DefaultTabController(
        length: 5,
        child: SingleChildScrollView(
            padding: const EdgeInsets.all(24),
            child: Center(
                child: ConstrainedBox(
                    constraints: const BoxConstraints(maxWidth: 1120),
                    child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          const PageHeader(
                              title: 'Driver',
                              subtitle:
                                  'Manage your operation, costs, and work results.'),
                          const SizedBox(height: 16),
                          const TabBar(isScrollable: true, tabs: [
                            Tab(
                                icon: Icon(Icons.directions_car_outlined),
                                text: 'Vehicles'),
                            Tab(
                                icon: Icon(Icons.apps_outlined),
                                text: 'Platforms'),
                            Tab(
                                icon: Icon(Icons.route_outlined),
                                text: 'Rides'),
                            Tab(
                                icon: Icon(Icons.local_gas_station_outlined),
                                text: 'Fuel'),
                            Tab(
                                icon: Icon(Icons.build_outlined),
                                text: 'Maintenance')
                          ]),
                          const SizedBox(height: 16),
                          SizedBox(
                              height: 560,
                              child: switch (state.status) {
                                DriverStatus.initial ||
                                DriverStatus.loading =>
                                  const Center(
                                      child: CircularProgressIndicator()),
                                DriverStatus.failure => Center(
                                      child: Column(
                                          mainAxisSize: MainAxisSize.min,
                                          children: [
                                        const Icon(Icons.error_outline,
                                            size: 48),
                                        const SizedBox(height: 8),
                                        Text(state.message ??
                                            'Unable to load driver data.'),
                                        TextButton.icon(
                                            onPressed: () => ref
                                                .read(driverControllerProvider
                                                    .notifier)
                                                .load(force: true),
                                            icon: const Icon(Icons.refresh),
                                            label: const Text('Retry'))
                                      ])),
                                DriverStatus.loaded => TabBarView(children: [
                                    _VehiclesTab(state: state),
                                    _PlatformsTab(state: state),
                                    RidesTab(state: state),
                                    FuelTab(state: state),
                                    MaintenanceTab(state: state),
                                  ]),
                              })
                        ])))));
  }
}

class _VehiclesTab extends ConsumerWidget {
  const _VehiclesTab({required this.state});
  final DriverState state;
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final content = state.vehicles.isEmpty
        ? ListView(children: const [
            EmptyStateCard(
                icon: Icons.directions_car_outlined,
                title: 'No vehicles yet',
                message: 'Add the vehicle used for your driver operation.')
          ])
        : ListView.separated(
            itemCount: state.vehicles.length,
            separatorBuilder: (_, __) => const SizedBox(height: 8),
            itemBuilder: (context, index) {
              final item = state.vehicles[index];
              return Card(
                  child: ListTile(
                      leading:
                          const CircleAvatar(child: Icon(Icons.directions_car)),
                      title: Text(item.nickname),
                      subtitle: Text(
                          '${item.brand} ${item.model} · ${item.modelYear} · ${item.averageConsumptionKmPerLiter.toStringAsFixed(1)} km/L'),
                      trailing: Wrap(children: [
                        IconButton(
                            tooltip: 'Edit vehicle',
                            icon: const Icon(Icons.edit_outlined),
                            onPressed: () =>
                                _open(context, ref, vehicle: item)),
                        IconButton(
                            tooltip: 'Delete vehicle',
                            icon: const Icon(Icons.delete_outline),
                            onPressed: () => _delete(context, ref, item))
                      ])));
            });
    return Column(children: [
      Align(
          alignment: Alignment.centerRight,
          child: FilledButton.icon(
              onPressed: state.isMutating ? null : () => _open(context, ref),
              icon: const Icon(Icons.add),
              label: const Text('Add vehicle'))),
      const SizedBox(height: 12),
      Expanded(
          child: RefreshIndicator(
              onRefresh: () =>
                  ref.read(driverControllerProvider.notifier).load(force: true),
              child: content))
    ]);
  }

  Future<void> _open(BuildContext context, WidgetRef ref,
      {Vehicle? vehicle}) async {
    final result = await showDialog<bool>(
        context: context,
        barrierDismissible: false,
        builder: (_) => _VehicleDialog(
            vehicle: vehicle,
            onSave: (values) => ref
                .read(driverControllerProvider.notifier)
                .saveVehicle(
                    uuid: vehicle?.uuid,
                    nickname: values.nickname,
                    plate: values.plate,
                    brand: values.brand,
                    model: values.model,
                    manufactureYear: values.manufactureYear,
                    modelYear: values.modelYear,
                    fuelType: values.fuelType,
                    consumption: values.consumption)));
    if (context.mounted && result == true) {
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(
          content:
              Text(vehicle == null ? 'Vehicle created.' : 'Vehicle updated.')));
    }
  }

  Future<void> _delete(
      BuildContext context, WidgetRef ref, Vehicle item) async {
    if (await _confirm(context, 'Delete ${item.nickname}?') != true) {
      return;
    }
    final error = await ref
        .read(driverControllerProvider.notifier)
        .deleteVehicle(item.uuid);
    if (context.mounted) {
      ScaffoldMessenger.of(context)
          .showSnackBar(SnackBar(content: Text(error ?? 'Vehicle deleted.')));
    }
  }
}

class _PlatformsTab extends ConsumerWidget {
  const _PlatformsTab({required this.state});
  final DriverState state;
  @override
  Widget build(BuildContext context, WidgetRef ref) => Column(children: [
        Align(
            alignment: Alignment.centerRight,
            child: FilledButton.icon(
                onPressed: state.isMutating ? null : () => _open(context, ref),
                icon: const Icon(Icons.add),
                label: const Text('Add platform'))),
        const SizedBox(height: 12),
        Expanded(
            child: RefreshIndicator(
                onRefresh: () => ref
                    .read(driverControllerProvider.notifier)
                    .load(force: true),
                child: state.platforms.isEmpty
                    ? ListView(children: const [
                        EmptyStateCard(
                            icon: Icons.apps_outlined,
                            title: 'No platforms yet',
                            message:
                                'Add Uber, 99, InDrive, or another work platform.')
                      ])
                    : ListView.builder(
                        itemCount: state.platforms.length,
                        itemBuilder: (context, index) {
                          final item = state.platforms[index];
                          return Card(
                              child: ListTile(
                                  leading: const Icon(Icons.apps),
                                  title: Text(item.name),
                                  trailing: Wrap(children: [
                                    IconButton(
                                        tooltip: 'Edit platform',
                                        icon: const Icon(Icons.edit_outlined),
                                        onPressed: () => _open(context, ref,
                                            platform: item)),
                                    IconButton(
                                        tooltip: 'Delete platform',
                                        icon: const Icon(Icons.delete_outline),
                                        onPressed: () =>
                                            _delete(context, ref, item))
                                  ])));
                        })))
      ]);
  Future<void> _open(BuildContext context, WidgetRef ref,
      {DriverPlatform? platform}) async {
    final input = TextEditingController(text: platform?.name);
    final key = GlobalKey<FormState>();
    final result = await showDialog<bool>(
        context: context,
        builder: (_) => AlertDialog(
                title:
                    Text(platform == null ? 'Add platform' : 'Edit platform'),
                content: Form(
                    key: key,
                    child: TextFormField(
                        controller: input,
                        decoration: const InputDecoration(labelText: 'Name'),
                        validator: (value) => (value ?? '').trim().length < 2
                            ? 'Enter at least two characters.'
                            : null)),
                actions: [
                  TextButton(
                      onPressed: () => Navigator.pop(context),
                      child: const Text('Cancel')),
                  FilledButton(
                      onPressed: () async {
                        if (!key.currentState!.validate()) return;
                        final error = await ref
                            .read(driverControllerProvider.notifier)
                            .savePlatform(
                                uuid: platform?.uuid, name: input.text.trim());
                        if (!context.mounted) return;
                        if (error == null) Navigator.pop(context, true);
                      },
                      child: const Text('Save'))
                ]));
    input.dispose();
    if (context.mounted && result == true) {
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(
          content: Text(
              platform == null ? 'Platform created.' : 'Platform updated.')));
    }
  }

  Future<void> _delete(
      BuildContext context, WidgetRef ref, DriverPlatform item) async {
    if (await _confirm(context, 'Delete ${item.name}?') != true) {
      return;
    }
    final error = await ref
        .read(driverControllerProvider.notifier)
        .deletePlatform(item.uuid);
    if (context.mounted) {
      ScaffoldMessenger.of(context)
          .showSnackBar(SnackBar(content: Text(error ?? 'Platform deleted.')));
    }
  }
}

Future<bool?> _confirm(BuildContext context, String title) => showDialog<bool>(
    context: context,
    builder: (_) => AlertDialog(
            title: Text(title),
            content: const Text('This record will become inactive.'),
            actions: [
              TextButton(
                  onPressed: () => Navigator.pop(context, false),
                  child: const Text('Cancel')),
              FilledButton(
                  onPressed: () => Navigator.pop(context, true),
                  child: const Text('Delete'))
            ]));

typedef _VehicleValues = ({
  String nickname,
  String? plate,
  String brand,
  String model,
  int manufactureYear,
  int modelYear,
  String fuelType,
  double consumption
});

class _VehicleDialog extends StatefulWidget {
  const _VehicleDialog({this.vehicle, required this.onSave});
  final Vehicle? vehicle;
  final Future<String?> Function(_VehicleValues) onSave;
  @override
  State<_VehicleDialog> createState() => _VehicleDialogState();
}

class _VehicleDialogState extends State<_VehicleDialog> {
  final key = GlobalKey<FormState>();
  late final List<TextEditingController> fields;
  late String fuel;
  bool saving = false;
  @override
  void initState() {
    super.initState();
    final v = widget.vehicle;
    fuel = v?.fuelType ?? 'FLEX';
    fields = [
      v?.nickname,
      v?.plate,
      v?.brand,
      v?.model,
      v?.manufactureYear.toString(),
      v?.modelYear.toString(),
      v?.averageConsumptionKmPerLiter.toString()
    ].map((value) => TextEditingController(text: value)).toList();
  }

  @override
  void dispose() {
    for (final field in fields) {
      field.dispose();
    }
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => AlertDialog(
          title: Text(widget.vehicle == null ? 'Add vehicle' : 'Edit vehicle'),
          content: SizedBox(
              width: 520,
              child: Form(
                  key: key,
                  child: SingleChildScrollView(
                      child: Column(children: [
                    for (var i = 0; i < 7; i++) ...[
                      TextFormField(
                          controller: fields[i],
                          keyboardType: i >= 4
                              ? TextInputType.number
                              : TextInputType.text,
                          decoration: InputDecoration(
                              labelText: [
                            'Nickname',
                            'Plate (optional)',
                            'Brand',
                            'Model',
                            'Manufacture year',
                            'Model year',
                            'Average consumption (km/L)'
                          ][i]),
                          validator: (value) {
                            if (i == 1) {
                              return null;
                            }
                            if ((value ?? '').trim().isEmpty) {
                              return 'Required.';
                            }
                            if (i == 4 || i == 5) {
                              final year = int.tryParse(value!);
                              if (year == null || year < 1950) {
                                return 'Enter a valid year.';
                              }
                            }
                            if (i == 6 &&
                                (double.tryParse(value!.replaceAll(',', '.')) ??
                                        0) <=
                                    0) {
                              return 'Enter a value greater than zero.';
                            }
                            return null;
                          }),
                      const SizedBox(height: 10)
                    ],
                    DropdownButtonFormField<String>(
                        initialValue: fuel,
                        decoration:
                            const InputDecoration(labelText: 'Fuel type'),
                        items: const [
                          'GASOLINE',
                          'ETHANOL',
                          'FLEX',
                          'DIESEL',
                          'ELECTRIC',
                          'HYBRID'
                        ]
                            .map((value) => DropdownMenuItem(
                                value: value, child: Text(value)))
                            .toList(),
                        onChanged: (value) => fuel = value!)
                  ])))),
          actions: [
            TextButton(
                onPressed: saving ? null : () => Navigator.pop(context),
                child: const Text('Cancel')),
            FilledButton(
                onPressed: saving ? null : _save,
                child: Text(saving ? 'Saving…' : 'Save'))
          ]);
  Future<void> _save() async {
    if (!key.currentState!.validate()) return;
    setState(() => saving = true);
    final error = await widget.onSave((
      nickname: fields[0].text.trim(),
      plate: fields[1].text.trim().isEmpty ? null : fields[1].text.trim(),
      brand: fields[2].text.trim(),
      model: fields[3].text.trim(),
      manufactureYear: int.parse(fields[4].text),
      modelYear: int.parse(fields[5].text),
      fuelType: fuel,
      consumption: double.parse(fields[6].text.replaceAll(',', '.'))
    ));
    if (!mounted) return;
    if (error == null) {
      Navigator.pop(context, true);
    } else {
      setState(() => saving = false);
      ScaffoldMessenger.of(context)
          .showSnackBar(SnackBar(content: Text(error)));
    }
  }
}
