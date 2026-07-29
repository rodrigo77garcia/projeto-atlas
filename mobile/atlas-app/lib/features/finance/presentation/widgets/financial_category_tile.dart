import 'package:flutter/material.dart';

import '../../domain/entities/financial_category.dart';
import '../../domain/enums/category_type.dart';

class FinancialCategoryTile extends StatelessWidget {
  const FinancialCategoryTile({
    required this.category,
    required this.onEdit,
    required this.onDelete,
    super.key,
  });

  final FinancialCategory category;
  final VoidCallback onEdit;
  final VoidCallback onDelete;

  @override
  Widget build(BuildContext context) {
    final color = _parseColor(category.color);
    final colorScheme = Theme.of(context).colorScheme;
    final effectiveColor = color ?? colorScheme.primary;

    return Card(
      margin: EdgeInsets.zero,
      child: ListTile(
        leading: CircleAvatar(
          backgroundColor: effectiveColor.withValues(alpha: 0.12),
          foregroundColor: effectiveColor,
          child: Icon(_iconFor(category)),
        ),
        title: Text(category.name),
        subtitle: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: <Widget>[
            Text(category.type.label),
            if (category.description?.isNotEmpty == true)
              Text(category.description!),
          ],
        ),
        trailing: Wrap(
          spacing: 4,
          children: <Widget>[
            IconButton(
              tooltip: 'Edit category',
              onPressed: onEdit,
              icon: const Icon(Icons.edit_outlined),
            ),
            IconButton(
              tooltip: 'Deactivate category',
              onPressed: onDelete,
              icon: const Icon(Icons.delete_outline),
            ),
          ],
        ),
      ),
    );
  }

  IconData _iconFor(FinancialCategory category) {
    final icon = category.icon?.trim().toLowerCase();
    return switch (icon) {
      'car' || 'vehicle' => Icons.directions_car_outlined,
      'food' || 'meal' => Icons.restaurant_outlined,
      'fuel' || 'gas' => Icons.local_gas_station_outlined,
      'home' || 'house' => Icons.home_outlined,
      'work' || 'job' => Icons.work_outline,
      _ => category.type == CategoryType.income
          ? Icons.trending_up
          : Icons.trending_down,
    };
  }

  Color? _parseColor(String? value) {
    final color = value?.trim();
    if (color == null || !RegExp(r'^#[0-9A-Fa-f]{6}$').hasMatch(color)) {
      return null;
    }
    return Color(int.parse('FF${color.substring(1)}', radix: 16));
  }
}
