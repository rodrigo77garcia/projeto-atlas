import '../../domain/entities/financial_category.dart';

enum FinancialCategoryStatus {
  initial,
  loading,
  loaded,
  empty,
  failure,
}

class FinancialCategoryState {
  const FinancialCategoryState({
    required this.status,
    this.categories = const <FinancialCategory>[],
    this.message,
    this.code,
    this.isMutating = false,
  });

  const FinancialCategoryState.initial()
      : this(status: FinancialCategoryStatus.initial);

  final FinancialCategoryStatus status;
  final List<FinancialCategory> categories;
  final String? message;
  final String? code;
  final bool isMutating;

  FinancialCategoryState copyWith({
    FinancialCategoryStatus? status,
    List<FinancialCategory>? categories,
    String? message,
    String? code,
    bool? isMutating,
    bool clearMessage = false,
  }) {
    return FinancialCategoryState(
      status: status ?? this.status,
      categories: categories ?? this.categories,
      message: clearMessage ? null : message ?? this.message,
      code: clearMessage ? null : code ?? this.code,
      isMutating: isMutating ?? this.isMutating,
    );
  }
}
