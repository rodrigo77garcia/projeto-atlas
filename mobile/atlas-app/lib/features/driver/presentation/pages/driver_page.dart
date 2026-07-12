import 'package:flutter/material.dart';

import '../../../../shared/widgets/empty_state_card.dart';
import '../../../../shared/widgets/page_header.dart';

class DriverPage extends StatelessWidget {
  const DriverPage({super.key});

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
                title: 'Driver',
                subtitle:
                    'Operational information for app drivers will be organized here.',
              ),
              SizedBox(height: 24),
              EmptyStateCard(
                icon: Icons.directions_car_outlined,
                title: 'Vehicles',
                message:
                    'Vehicle management will be connected in a future sprint.',
              ),
              SizedBox(height: 16),
              EmptyStateCard(
                icon: Icons.apps_outlined,
                title: 'Platforms',
                message:
                    'Driver platform management will be introduced without consuming APIs in this sprint.',
              ),
              SizedBox(height: 16),
              EmptyStateCard(
                icon: Icons.route_outlined,
                title: 'Rides',
                message: 'Ride registration and summaries are not loaded yet.',
              ),
              SizedBox(height: 16),
              EmptyStateCard(
                icon: Icons.local_gas_station_outlined,
                title: 'Fuel',
                message:
                    'Fuel records will be connected after the Driver UI foundation.',
              ),
              SizedBox(height: 16),
              EmptyStateCard(
                icon: Icons.build_outlined,
                title: 'Maintenance',
                message:
                    'Maintenance records will be connected in a later sprint.',
              ),
            ],
          ),
        ),
      ),
    );
  }
}
