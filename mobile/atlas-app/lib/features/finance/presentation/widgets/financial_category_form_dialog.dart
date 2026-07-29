import 'package:flutter/material.dart';

import '../../domain/entities/financial_category.dart';
import '../../domain/enums/category_type.dart';

typedef FinancialCategorySubmit = Future<String?> Function({
  required String name,
  required CategoryType type,
  String? description,
  String? icon,
  String? color,
});

class FinancialCategoryFormDialog extends StatefulWidget {
  const FinancialCategoryFormDialog({
    required this.onSubmit,
    this.initialCategory,
    super.key,
  });

  final FinancialCategory? initialCategory;
  final FinancialCategorySubmit onSubmit;

  @override
  State<FinancialCategoryFormDialog> createState() =>
      _FinancialCategoryFormDialogState();
}

class _FinancialCategoryFormDialogState
    extends State<FinancialCategoryFormDialog> {
  final _formKey = GlobalKey<FormState>();
  late final TextEditingController _nameController;
  late final TextEditingController _descriptionController;
  late final TextEditingController _iconController;
  late final TextEditingController _colorController;
  late CategoryType? _type;
  bool _isSubmitting = false;
  String? _errorMessage;

  @override
  void initState() {
    super.initState();
    final category = widget.initialCategory;
    _nameController = TextEditingController(text: category?.name);
    _descriptionController = TextEditingController(text: category?.description);
    _iconController = TextEditingController(text: category?.icon);
    _colorController = TextEditingController(text: category?.color);
    _type = category?.type;
  }

  @override
  void dispose() {
    _nameController.dispose();
    _descriptionController.dispose();
    _iconController.dispose();
    _colorController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final isEditing = widget.initialCategory != null;

    return AlertDialog(
      title: Text(isEditing ? 'Edit category' : 'Create category'),
      content: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 520),
        child: SingleChildScrollView(
          child: Form(
            key: _formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: <Widget>[
                TextFormField(
                  controller: _nameController,
                  enabled: !_isSubmitting,
                  decoration: const InputDecoration(
                    labelText: 'Name',
                    prefixIcon: Icon(Icons.label_outline),
                  ),
                  textInputAction: TextInputAction.next,
                  validator: _validateName,
                ),
                const SizedBox(height: 16),
                DropdownButtonFormField<CategoryType>(
                  initialValue: _type,
                  decoration: const InputDecoration(
                    labelText: 'Type',
                    prefixIcon: Icon(Icons.swap_vert),
                  ),
                  items: CategoryType.values
                      .map(
                        (type) => DropdownMenuItem<CategoryType>(
                          value: type,
                          child: Text(type.label),
                        ),
                      )
                      .toList(),
                  onChanged: _isSubmitting
                      ? null
                      : (value) => setState(() => _type = value),
                  validator: (value) =>
                      value == null ? 'Type is required.' : null,
                ),
                const SizedBox(height: 16),
                TextFormField(
                  controller: _descriptionController,
                  enabled: !_isSubmitting,
                  decoration: const InputDecoration(
                    labelText: 'Description',
                    prefixIcon: Icon(Icons.notes_outlined),
                  ),
                  maxLines: 2,
                ),
                const SizedBox(height: 16),
                TextFormField(
                  controller: _iconController,
                  enabled: !_isSubmitting,
                  decoration: const InputDecoration(
                    labelText: 'Icon',
                    helperText:
                        'Optional text, such as food, fuel, home, work.',
                    prefixIcon: Icon(Icons.insert_emoticon_outlined),
                  ),
                ),
                const SizedBox(height: 16),
                TextFormField(
                  controller: _colorController,
                  enabled: !_isSubmitting,
                  decoration: const InputDecoration(
                    labelText: 'Color',
                    helperText: 'Optional hexadecimal value, such as #1C6B5A.',
                    prefixIcon: Icon(Icons.palette_outlined),
                  ),
                  validator: _validateColor,
                ),
                if (_errorMessage != null) ...<Widget>[
                  const SizedBox(height: 16),
                  Align(
                    alignment: Alignment.centerLeft,
                    child: Text(
                      _errorMessage!,
                      style: TextStyle(
                        color: Theme.of(context).colorScheme.error,
                      ),
                    ),
                  ),
                ],
              ],
            ),
          ),
        ),
      ),
      actions: <Widget>[
        TextButton(
          onPressed: _isSubmitting ? null : () => Navigator.of(context).pop(),
          child: const Text('Cancel'),
        ),
        FilledButton(
          onPressed: _isSubmitting ? null : _submit,
          child: _isSubmitting
              ? const SizedBox.square(
                  dimension: 18,
                  child: CircularProgressIndicator(strokeWidth: 2),
                )
              : Text(isEditing ? 'Save' : 'Create'),
        ),
      ],
    );
  }

  String? _validateName(String? value) {
    final name = value?.trim() ?? '';
    if (name.isEmpty) {
      return 'Name is required.';
    }
    if (name.length > 100) {
      return 'Name must have at most 100 characters.';
    }
    return null;
  }

  String? _validateColor(String? value) {
    final color = value?.trim() ?? '';
    if (color.isEmpty) {
      return null;
    }
    if (!RegExp(r'^#[0-9A-Fa-f]{6}$').hasMatch(color)) {
      return 'Use hexadecimal format, such as #FFAA00.';
    }
    return null;
  }

  Future<void> _submit() async {
    if (!_formKey.currentState!.validate()) {
      return;
    }

    setState(() {
      _isSubmitting = true;
      _errorMessage = null;
    });

    final error = await widget.onSubmit(
      name: _nameController.text.trim(),
      type: _type!,
      description: _descriptionController.text.trim(),
      icon: _iconController.text.trim(),
      color: _colorController.text.trim(),
    );

    if (!mounted) {
      return;
    }

    if (error == null) {
      Navigator.of(context).pop(true);
      return;
    }

    setState(() {
      _isSubmitting = false;
      _errorMessage = error;
    });
  }
}
