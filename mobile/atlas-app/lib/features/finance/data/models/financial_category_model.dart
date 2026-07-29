import '../../domain/entities/financial_category.dart';
import '../../domain/enums/category_type.dart';

class FinancialCategoryModel {
  const FinancialCategoryModel({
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

  factory FinancialCategoryModel.fromJson(Map<String, dynamic> json) {
    return FinancialCategoryModel(
      uuid: json['uuid'] as String,
      name: json['name'] as String,
      type: CategoryType.fromApi(json['type'] as String),
      description: json['description'] as String?,
      icon: json['icon'] as String?,
      color: json['color'] as String?,
      active: json['active'] as bool,
      createdAt: DateTime.parse(json['createdAt'] as String),
      updatedAt: DateTime.parse(json['updatedAt'] as String),
    );
  }

  FinancialCategory toEntity() {
    return FinancialCategory(
      uuid: uuid,
      name: name,
      type: type,
      description: description,
      icon: icon,
      color: color,
      active: active,
      createdAt: createdAt,
      updatedAt: updatedAt,
    );
  }
}
