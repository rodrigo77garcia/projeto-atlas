import 'package:atlas_app/core/error/app_exception.dart';
import 'package:atlas_app/features/finance/data/datasource/financial_category_remote_data_source.dart';
import 'package:atlas_app/features/finance/data/repositories/financial_category_repository_impl.dart';
import 'package:atlas_app/features/finance/domain/enums/category_type.dart';
import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('repository lista categorias', () async {
    final repository = _repository(_FinanceCategoryInterceptor());

    final categories = await repository.getCategories();

    expect(categories, hasLength(2));
    expect(categories.first.name, 'Fuel');
  });

  test('repository cria categoria', () async {
    final repository = _repository(_FinanceCategoryInterceptor());

    final category = await repository.createCategory(
      name: 'Ride Income',
      type: CategoryType.income,
    );

    expect(category.name, 'Ride Income');
    expect(category.type, CategoryType.income);
  });

  test('repository atualiza categoria', () async {
    final repository = _repository(_FinanceCategoryInterceptor());

    final category = await repository.updateCategory(
      uuid: 'category-1',
      name: 'Fuel Updated',
      type: CategoryType.expense,
    );

    expect(category.name, 'Fuel Updated');
  });

  test('repository exclui categoria', () async {
    final interceptor = _FinanceCategoryInterceptor();
    final repository = _repository(interceptor);

    await repository.deleteCategory('category-1');

    expect(interceptor.deletedUuid, 'category-1');
  });

  test('repository maps FINANCE_005 safely', () async {
    final repository =
        _repository(_FinanceCategoryInterceptor(finance005: true));

    await expectLater(
      repository.deleteCategory('technical-category'),
      throwsA(
        isA<AppException>().having(
          (exception) => exception.message,
          'message',
          'This system category is managed by Atlas and cannot be changed here.',
        ),
      ),
    );
  });

  test('repository maps unauthorized response to global auth exception',
      () async {
    final repository =
        _repository(_FinanceCategoryInterceptor(unauthorized: true));

    await expectLater(
      repository.getCategories(),
      throwsA(isA<UnauthorizedException>()),
    );
  });
}

FinancialCategoryRepositoryImpl _repository(Interceptor interceptor) {
  final dio = Dio(BaseOptions(baseUrl: 'http://localhost:8080'))
    ..interceptors.add(interceptor);
  return FinancialCategoryRepositoryImpl(
    FinancialCategoryRemoteDataSource(dio),
  );
}

class _FinanceCategoryInterceptor extends Interceptor {
  _FinanceCategoryInterceptor({
    this.finance005 = false,
    this.unauthorized = false,
  });

  final bool finance005;
  final bool unauthorized;
  String? deletedUuid;

  @override
  void onRequest(RequestOptions options, RequestInterceptorHandler handler) {
    if (unauthorized) {
      handler.reject(
        DioException(
          requestOptions: options,
          response: _apiError(options, 401, 'IDENTITY_003', 'Unauthorized'),
        ),
      );
      return;
    }

    if (finance005) {
      handler.reject(
        DioException(
          requestOptions: options,
          response: _apiError(
            options,
            409,
            'FINANCE_005',
            'Technical financial category cannot be modified.',
          ),
        ),
      );
      return;
    }

    if (options.method == 'GET' &&
        options.path == '/api/v1/finance/categories') {
      handler.resolve(
        Response<List<dynamic>>(
          requestOptions: options,
          statusCode: 200,
          data: <Map<String, dynamic>>[
            _categoryJson('category-1', 'Fuel', 'EXPENSE'),
            _categoryJson('category-2', 'Rides', 'INCOME'),
          ],
        ),
      );
      return;
    }

    if (options.method == 'POST') {
      final data = options.data as Map<String, dynamic>;
      handler.resolve(
        Response<Map<String, dynamic>>(
          requestOptions: options,
          statusCode: 201,
          data: _categoryJson(
              'category-3', data['name'] as String, data['type'] as String),
        ),
      );
      return;
    }

    if (options.method == 'PUT') {
      final data = options.data as Map<String, dynamic>;
      handler.resolve(
        Response<Map<String, dynamic>>(
          requestOptions: options,
          statusCode: 200,
          data: _categoryJson(
            'category-1',
            data['name'] as String,
            data['type'] as String,
          ),
        ),
      );
      return;
    }

    if (options.method == 'DELETE') {
      deletedUuid = options.path.split('/').last;
      handler.resolve(Response<void>(requestOptions: options, statusCode: 204));
      return;
    }

    handler.reject(DioException(requestOptions: options));
  }
}

Response<Map<String, dynamic>> _apiError(
  RequestOptions options,
  int status,
  String code,
  String message,
) {
  return Response<Map<String, dynamic>>(
    requestOptions: options,
    statusCode: status,
    data: <String, dynamic>{
      'timestamp': '2026-07-12T12:00:00Z',
      'status': status,
      'code': code,
      'error': message,
      'message': message,
      'path': options.path,
      'traceId': 'trace',
    },
  );
}

Map<String, dynamic> _categoryJson(String uuid, String name, String type) {
  return <String, dynamic>{
    'uuid': uuid,
    'name': name,
    'type': type,
    'description': 'Category description',
    'icon': 'fuel',
    'color': '#1C6B5A',
    'active': true,
    'createdAt': '2026-07-12T12:00:00Z',
    'updatedAt': '2026-07-12T12:00:00Z',
  };
}
