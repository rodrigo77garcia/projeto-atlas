import '../enums/category_type.dart';

class FinancialCategory {
  const FinancialCategory({
    required this.uuid,
    required this.name,
    required this.type,
    required this.active,
    required this.createdAt,
    required this.updatedAt,
    this.description,
    this.icon,
    this.color,
  });

  final String uuid;
  final String name;
  final CategoryType type;
  final String? description;
  final String? icon;
  final String? color;
  final bool active;
  final DateTime createdAt;
  final DateTime updatedAt;
}
