import '../../domain/enums/category_type.dart';

class FinancialCategoryRequest {
  const FinancialCategoryRequest({
    required this.name,
    required this.type,
    this.description,
    this.icon,
    this.color,
  });

  final String name;
  final CategoryType type;
  final String? description;
  final String? icon;
  final String? color;

  Map<String, dynamic> toJson() {
    return <String, dynamic>{
      'name': name,
      'type': type.apiValue,
      'description': _blankToNull(description),
      'icon': _blankToNull(icon),
      'color': _blankToNull(color),
    };
  }

  String? _blankToNull(String? value) {
    final trimmed = value?.trim();
    if (trimmed == null || trimmed.isEmpty) {
      return null;
    }
    return trimmed;
  }
}
