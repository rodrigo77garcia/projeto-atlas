import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../../shared/widgets/empty_state_card.dart';
import '../../domain/entities/fuel_record.dart';
import '../../domain/entities/maintenance_record.dart';
import '../../domain/entities/ride.dart';
import '../providers/driver_providers.dart';

class RidesTab extends ConsumerWidget {
  const RidesTab({super.key, required this.state});
  final DriverState state;
  @override
  Widget build(BuildContext context, WidgetRef ref) => _RecordsLayout(
      addLabel: 'Add ride',
      onAdd: state.vehicles.isEmpty || state.platforms.isEmpty
          ? null
          : () => _edit(context, ref),
      onRefresh: () =>
          ref.read(driverControllerProvider.notifier).load(force: true),
      empty: const EmptyStateCard(
          icon: Icons.route_outlined,
          title: 'No rides yet',
          message: 'Add vehicles and platforms, then register each ride.'),
      children: state.rides
          .map((item) => Card(
              child: ListTile(
                  leading: CircleAvatar(
                      child: Icon(item.status == 'COMPLETED'
                          ? Icons.check
                          : Icons.route)),
                  title: Text(
                      'R\$ ${item.grossAmount.toStringAsFixed(2)} · ${item.distanceKm.toStringAsFixed(1)} km'),
                  subtitle: Text('${_date(item.startedAt)} · ${item.status}'),
                  trailing: PopupMenuButton<String>(
                      onSelected: (action) =>
                          _action(context, ref, item, action),
                      itemBuilder: (_) => [
                            if (item.status == 'IN_PROGRESS') ...const [
                              PopupMenuItem(
                                  value: 'complete', child: Text('Complete')),
                              PopupMenuItem(
                                  value: 'cancel', child: Text('Cancel ride'))
                            ],
                            const PopupMenuItem(
                                value: 'edit', child: Text('Edit')),
                            const PopupMenuItem(
                                value: 'delete', child: Text('Delete'))
                          ]))))
          .toList());
  Future<void> _edit(BuildContext context, WidgetRef ref, {Ride? ride}) async {
    final result = await showDialog<bool>(
        context: context,
        barrierDismissible: false,
        builder: (_) => _RideDialog(state: state, ride: ride));
    if (context.mounted && result == true) {
      _snack(context, ride == null ? 'Ride created.' : 'Ride updated.');
    }
  }

  Future<void> _action(
      BuildContext context, WidgetRef ref, Ride ride, String action) async {
    final controller = ref.read(driverControllerProvider.notifier);
    String? error;
    if (action == 'edit') {
      await _edit(context, ref, ride: ride);
      return;
    }
    if (action == 'complete') {
      final values = await showDialog<_CompleteRideValues>(
          context: context, builder: (_) => _CompleteRideDialog(ride: ride));
      if (values == null) return;
      error = await controller.completeRide(ride.uuid,
          finishedAt: DateTime.now(),
          distanceKm: values.distance,
          grossAmount: values.gross,
          tipsAmount: values.tips,
          tollAmount: values.toll);
    }
    if (action == 'cancel') error = await controller.cancelRide(ride.uuid);
    if (action == 'delete') {
      if (!context.mounted) {
        return;
      }
      if (await _confirm(context, 'Delete ride?') != true) {
        return;
      }
      if (!context.mounted) {
        return;
      }
      error = await controller.deleteRide(ride.uuid);
    }
    if (context.mounted) _snack(context, error ?? 'Ride updated.');
  }
}

class FuelTab extends ConsumerWidget {
  const FuelTab({super.key, required this.state});
  final DriverState state;
  @override
  Widget build(BuildContext context, WidgetRef ref) => _RecordsLayout(
      addLabel: 'Add fuel',
      onAdd: state.vehicles.isEmpty ? null : () => _edit(context, ref),
      onRefresh: () =>
          ref.read(driverControllerProvider.notifier).load(force: true),
      empty: const EmptyStateCard(
          icon: Icons.local_gas_station_outlined,
          title: 'No fuel records yet',
          message:
              'Register fill-ups to calculate consumption and fuel costs.'),
      children: state.fuelRecords
          .map((item) => Card(
              child: ListTile(
                  leading:
                      const CircleAvatar(child: Icon(Icons.local_gas_station)),
                  title: Text(
                      '${item.liters.toStringAsFixed(2)} L · R\$ ${item.totalAmount.toStringAsFixed(2)}'),
                  subtitle: Text(
                      '${_date(item.occurredAt)} · ${item.odometerKm.toStringAsFixed(0)} km'),
                  trailing: Wrap(children: [
                    IconButton(
                        tooltip: 'Edit fuel',
                        icon: const Icon(Icons.edit_outlined),
                        onPressed: () => _edit(context, ref, record: item)),
                    IconButton(
                        tooltip: 'Delete fuel',
                        icon: const Icon(Icons.delete_outline),
                        onPressed: () => _delete(context, ref, item))
                  ]))))
          .toList());
  Future<void> _edit(BuildContext context, WidgetRef ref,
      {FuelRecord? record}) async {
    final result = await showDialog<bool>(
        context: context,
        barrierDismissible: false,
        builder: (_) => _FuelDialog(state: state, record: record));
    if (context.mounted && result == true) {
      _snack(context, record == null ? 'Fuel registered.' : 'Fuel updated.');
    }
  }

  Future<void> _delete(
      BuildContext context, WidgetRef ref, FuelRecord item) async {
    if (await _confirm(context, 'Delete fuel record?') != true) return;
    final error =
        await ref.read(driverControllerProvider.notifier).deleteFuel(item.uuid);
    if (context.mounted) _snack(context, error ?? 'Fuel record deleted.');
  }
}

class MaintenanceTab extends ConsumerWidget {
  const MaintenanceTab({super.key, required this.state});
  final DriverState state;
  @override
  Widget build(BuildContext context, WidgetRef ref) => _RecordsLayout(
      addLabel: 'Add maintenance',
      onAdd: state.vehicles.isEmpty ? null : () => _edit(context, ref),
      onRefresh: () =>
          ref.read(driverControllerProvider.notifier).load(force: true),
      empty: const EmptyStateCard(
          icon: Icons.build_outlined,
          title: 'No maintenance records yet',
          message: 'Register services and upcoming maintenance.'),
      children: state.maintenanceRecords
          .map((item) => Card(
              child: ListTile(
                  leading: const CircleAvatar(child: Icon(Icons.build)),
                  title: Text(item.description?.isNotEmpty == true
                      ? item.description!
                      : item.maintenanceType),
                  subtitle: Text(
                      '${_date(item.occurredAt)} · ${item.odometerKm.toStringAsFixed(0)} km'),
                  trailing: Wrap(children: [
                    Text('R\$ ${item.amount.toStringAsFixed(2)}'),
                    IconButton(
                        tooltip: 'Edit maintenance',
                        icon: const Icon(Icons.edit_outlined),
                        onPressed: () => _edit(context, ref, record: item)),
                    IconButton(
                        tooltip: 'Delete maintenance',
                        icon: const Icon(Icons.delete_outline),
                        onPressed: () => _delete(context, ref, item))
                  ]))))
          .toList());
  Future<void> _edit(BuildContext context, WidgetRef ref,
      {MaintenanceRecord? record}) async {
    final result = await showDialog<bool>(
        context: context,
        barrierDismissible: false,
        builder: (_) => _MaintenanceDialog(state: state, record: record));
    if (context.mounted && result == true) {
      _snack(context,
          record == null ? 'Maintenance registered.' : 'Maintenance updated.');
    }
  }

  Future<void> _delete(
      BuildContext context, WidgetRef ref, MaintenanceRecord item) async {
    if (await _confirm(context, 'Delete maintenance record?') != true) return;
    final error = await ref
        .read(driverControllerProvider.notifier)
        .deleteMaintenance(item.uuid);
    if (context.mounted) _snack(context, error ?? 'Maintenance deleted.');
  }
}

class _RecordsLayout extends StatelessWidget {
  const _RecordsLayout(
      {required this.addLabel,
      required this.onAdd,
      required this.onRefresh,
      required this.empty,
      required this.children});
  final String addLabel;
  final VoidCallback? onAdd;
  final Future<void> Function() onRefresh;
  final Widget empty;
  final List<Widget> children;
  @override
  Widget build(BuildContext context) => Column(children: [
        Align(
            alignment: Alignment.centerRight,
            child: FilledButton.icon(
                onPressed: onAdd,
                icon: const Icon(Icons.add),
                label: Text(addLabel))),
        const SizedBox(height: 12),
        Expanded(
            child: RefreshIndicator(
                onRefresh: onRefresh,
                child:
                    ListView(children: children.isEmpty ? [empty] : children)))
      ]);
}

class _RideDialog extends StatefulWidget {
  const _RideDialog({required this.state, this.ride});
  final DriverState state;
  final Ride? ride;
  @override
  State<_RideDialog> createState() => _RideDialogState();
}

class _RideDialogState extends State<_RideDialog> {
  late String vehicle;
  late String platform;
  late final List<TextEditingController> fields;
  bool saving = false;
  @override
  void initState() {
    super.initState();
    final r = widget.ride;
    vehicle = r?.vehicleUuid ?? widget.state.vehicles.first.uuid;
    platform = r?.platformUuid ?? widget.state.platforms.first.uuid;
    fields = [
      r?.distanceKm,
      r?.grossAmount,
      r?.tipsAmount,
      r?.tollAmount,
      r?.notes
    ].map((v) => TextEditingController(text: v?.toString() ?? '')).toList();
  }

  @override
  void dispose() {
    for (final f in fields) {
      f.dispose();
    }
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => AlertDialog(
      title: Text(widget.ride == null ? 'Add ride' : 'Edit ride'),
      content: SizedBox(
          width: 480,
          child: Column(mainAxisSize: MainAxisSize.min, children: [
            DropdownButtonFormField(
                initialValue: vehicle,
                decoration: const InputDecoration(labelText: 'Vehicle'),
                items: widget.state.vehicles
                    .map((v) => DropdownMenuItem(
                        value: v.uuid, child: Text(v.nickname)))
                    .toList(),
                onChanged: (v) => vehicle = v!),
            const SizedBox(height: 10),
            DropdownButtonFormField(
                initialValue: platform,
                decoration: const InputDecoration(labelText: 'Platform'),
                items: widget.state.platforms
                    .map((p) =>
                        DropdownMenuItem(value: p.uuid, child: Text(p.name)))
                    .toList(),
                onChanged: (v) => platform = v!),
            for (var i = 0; i < 5; i++) ...[
              const SizedBox(height: 10),
              TextField(
                  controller: fields[i],
                  keyboardType:
                      i < 4 ? TextInputType.number : TextInputType.text,
                  decoration: InputDecoration(
                      labelText: [
                    'Distance km',
                    'Gross amount',
                    'Tips',
                    'Tolls',
                    'Notes'
                  ][i]))
            ]
          ])),
      actions: _actions(context, saving, _save));
  Future<void> _save() async {
    setState(() => saving = true);
    final n = fields
        .map((f) => double.tryParse(f.text.replaceAll(',', '.')))
        .toList();
    final error = await context.readDriver.saveRide(
        uuid: widget.ride?.uuid,
        vehicleUuid: vehicle,
        platformUuid: platform,
        startedAt: widget.ride?.startedAt ?? DateTime.now(),
        distanceKm: n[0],
        grossAmount: n[1],
        tipsAmount: n[2],
        tollAmount: n[3],
        notes: _text(fields[4]));
    _finish(error);
  }

  void _finish(String? error) {
    if (!mounted) return;
    if (error == null) {
      Navigator.pop(context, true);
    } else {
      setState(() => saving = false);
      _snack(context, error);
    }
  }
}

typedef _CompleteRideValues = ({
  double distance,
  double gross,
  double tips,
  double toll
});

class _CompleteRideDialog extends StatefulWidget {
  const _CompleteRideDialog({required this.ride});
  final Ride ride;
  @override
  State<_CompleteRideDialog> createState() => _CompleteRideDialogState();
}

class _CompleteRideDialogState extends State<_CompleteRideDialog> {
  late final List<TextEditingController> fields = [
    widget.ride.distanceKm,
    widget.ride.grossAmount,
    widget.ride.tipsAmount,
    widget.ride.tollAmount
  ].map((v) => TextEditingController(text: v.toString())).toList();
  @override
  Widget build(BuildContext context) => AlertDialog(
          title: const Text('Complete ride'),
          content: Column(mainAxisSize: MainAxisSize.min, children: [
            for (var i = 0; i < 4; i++)
              TextField(
                  controller: fields[i],
                  keyboardType: TextInputType.number,
                  decoration: InputDecoration(
                      labelText: [
                    'Distance km',
                    'Gross amount',
                    'Tips',
                    'Tolls'
                  ][i]))
          ]),
          actions: [
            TextButton(
                onPressed: () => Navigator.pop(context),
                child: const Text('Cancel')),
            FilledButton(
                onPressed: () => Navigator.pop(context, (
                      distance: _number(fields[0]),
                      gross: _number(fields[1]),
                      tips: _number(fields[2]),
                      toll: _number(fields[3])
                    )),
                child: const Text('Complete'))
          ]);
}

class _FuelDialog extends StatefulWidget {
  const _FuelDialog({required this.state, this.record});
  final DriverState state;
  final FuelRecord? record;
  @override
  State<_FuelDialog> createState() => _FuelDialogState();
}

class _FuelDialogState extends State<_FuelDialog> {
  late String vehicle;
  late bool full;
  late final List<TextEditingController> fields;
  bool saving = false;
  @override
  void initState() {
    super.initState();
    final r = widget.record;
    vehicle = r?.vehicleUuid ?? widget.state.vehicles.first.uuid;
    full = r?.fullTank ?? true;
    fields = [
      r?.liters,
      r?.pricePerLiter,
      r?.totalAmount,
      r?.odometerKm,
      r?.notes
    ].map((v) => TextEditingController(text: v?.toString() ?? '')).toList();
  }

  @override
  Widget build(BuildContext context) => AlertDialog(
      title: Text(widget.record == null ? 'Add fuel' : 'Edit fuel'),
      content: SizedBox(
          width: 460,
          child: Column(mainAxisSize: MainAxisSize.min, children: [
            DropdownButtonFormField(
                initialValue: vehicle,
                decoration: const InputDecoration(labelText: 'Vehicle'),
                items: widget.state.vehicles
                    .map((v) => DropdownMenuItem(
                        value: v.uuid, child: Text(v.nickname)))
                    .toList(),
                onChanged: (v) => vehicle = v!),
            for (var i = 0; i < 5; i++)
              TextField(
                  controller: fields[i],
                  keyboardType:
                      i < 4 ? TextInputType.number : TextInputType.text,
                  decoration: InputDecoration(
                      labelText: [
                    'Liters',
                    'Price per liter',
                    'Total amount',
                    'Odometer km',
                    'Notes'
                  ][i])),
            SwitchListTile(
                value: full,
                onChanged: (v) => setState(() => full = v),
                title: const Text('Full tank'))
          ])),
      actions: _actions(context, saving, _save));
  Future<void> _save() async {
    setState(() => saving = true);
    final error = await context.readDriver.saveFuel(
        uuid: widget.record?.uuid,
        vehicleUuid: vehicle,
        liters: _number(fields[0]),
        pricePerLiter: _number(fields[1]),
        totalAmount: _number(fields[2]),
        odometerKm: _number(fields[3]),
        occurredAt: widget.record?.occurredAt ?? DateTime.now(),
        fullTank: full,
        notes: _text(fields[4]));
    if (!mounted) return;
    if (error == null) {
      Navigator.pop(context, true);
    } else {
      setState(() => saving = false);
      _snack(context, error);
    }
  }
}

class _MaintenanceDialog extends StatefulWidget {
  const _MaintenanceDialog({required this.state, this.record});
  final DriverState state;
  final MaintenanceRecord? record;
  @override
  State<_MaintenanceDialog> createState() => _MaintenanceDialogState();
}

class _MaintenanceDialogState extends State<_MaintenanceDialog> {
  late String vehicle;
  late String type;
  late final List<TextEditingController> fields;
  bool saving = false;
  @override
  void initState() {
    super.initState();
    final r = widget.record;
    vehicle = r?.vehicleUuid ?? widget.state.vehicles.first.uuid;
    type = r?.maintenanceType ?? 'PREVENTIVE';
    fields = [
      r?.description,
      r?.amount,
      r?.odometerKm,
      r?.nextServiceOdometerKm,
      r?.workshop,
      r?.notes
    ].map((v) => TextEditingController(text: v?.toString() ?? '')).toList();
  }

  @override
  Widget build(BuildContext context) => AlertDialog(
      title:
          Text(widget.record == null ? 'Add maintenance' : 'Edit maintenance'),
      content: SizedBox(
          width: 480,
          child: SingleChildScrollView(
              child: Column(mainAxisSize: MainAxisSize.min, children: [
            DropdownButtonFormField(
                initialValue: vehicle,
                decoration: const InputDecoration(labelText: 'Vehicle'),
                items: widget.state.vehicles
                    .map((v) => DropdownMenuItem(
                        value: v.uuid, child: Text(v.nickname)))
                    .toList(),
                onChanged: (v) => vehicle = v!),
            DropdownButtonFormField(
                initialValue: type,
                decoration: const InputDecoration(labelText: 'Type'),
                items: const [
                  'PREVENTIVE',
                  'CORRECTIVE',
                  'INSPECTION',
                  'TIRE',
                  'OIL_CHANGE',
                  'OTHER'
                ]
                    .map((v) => DropdownMenuItem(value: v, child: Text(v)))
                    .toList(),
                onChanged: (v) => type = v!),
            for (var i = 0; i < 6; i++)
              TextField(
                  controller: fields[i],
                  keyboardType: i >= 1 && i <= 3
                      ? TextInputType.number
                      : TextInputType.text,
                  decoration: InputDecoration(
                      labelText: [
                    'Description',
                    'Amount',
                    'Odometer km',
                    'Next service km',
                    'Workshop',
                    'Notes'
                  ][i]))
          ]))),
      actions: _actions(context, saving, _save));
  Future<void> _save() async {
    setState(() => saving = true);
    final error = await context.readDriver.saveMaintenance(
        uuid: widget.record?.uuid,
        vehicleUuid: vehicle,
        maintenanceType: type,
        description: _text(fields[0]),
        amount: _number(fields[1]),
        odometerKm: _number(fields[2]),
        occurredAt: widget.record?.occurredAt ?? DateTime.now(),
        nextServiceOdometerKm: double.tryParse(fields[3].text),
        workshop: _text(fields[4]),
        notes: _text(fields[5]));
    if (!mounted) return;
    if (error == null) {
      Navigator.pop(context, true);
    } else {
      setState(() => saving = false);
      _snack(context, error);
    }
  }
}

extension on BuildContext {
  DriverController get readDriver =>
      ProviderScope.containerOf(this).read(driverControllerProvider.notifier);
}

List<Widget> _actions(BuildContext context, bool saving, VoidCallback save) => [
      TextButton(
          onPressed: saving ? null : () => Navigator.pop(context),
          child: const Text('Cancel')),
      FilledButton(
          onPressed: saving ? null : save,
          child: Text(saving ? 'Saving…' : 'Save'))
    ];
double _number(TextEditingController value) =>
    double.tryParse(value.text.replaceAll(',', '.')) ?? 0;
String? _text(TextEditingController value) =>
    value.text.trim().isEmpty ? null : value.text.trim();
String _date(DateTime value) =>
    '${value.toLocal().day.toString().padLeft(2, '0')}/${value.toLocal().month.toString().padLeft(2, '0')}/${value.toLocal().year}';
void _snack(BuildContext context, String message) =>
    ScaffoldMessenger.of(context)
        .showSnackBar(SnackBar(content: Text(message)));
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
