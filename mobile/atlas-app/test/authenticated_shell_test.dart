import 'package:atlas_app/app/atlas_app.dart';
import 'package:atlas_app/app/router/app_router.dart';
import 'package:atlas_app/features/auth/domain/entities/authenticated_user.dart';
import 'package:atlas_app/features/auth/domain/repositories/auth_repository.dart';
import 'package:atlas_app/features/auth/presentation/providers/auth_providers.dart';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('authenticated user sees shell and dashboard initially',
      (tester) async {
    await _pumpApp(tester, FakeAuthRepository(hasToken: true));
    await tester.pumpAndSettle();

    expect(find.text('Dashboard'), findsWidgets);
    expect(find.text('Welcome, Ana Atlas'), findsOneWidget);
    expect(find.text('Financial Summary'), findsOneWidget);
  });

  testWidgets('NavigationBar appears on compact width', (tester) async {
    await _pumpApp(
      tester,
      FakeAuthRepository(hasToken: true),
      size: const Size(390, 844),
    );
    await tester.pumpAndSettle();

    expect(find.byType(NavigationBar), findsOneWidget);
    expect(find.byType(NavigationRail), findsNothing);
  });

  testWidgets('NavigationRail appears on wide width', (tester) async {
    await _pumpApp(
      tester,
      FakeAuthRepository(hasToken: true),
      size: const Size(1200, 900),
    );
    await tester.pumpAndSettle();

    expect(find.byType(NavigationRail), findsOneWidget);
    expect(find.byType(NavigationBar), findsNothing);
  });

  testWidgets('navigates to Finance', (tester) async {
    await _pumpApp(tester, FakeAuthRepository(hasToken: true));
    await tester.pumpAndSettle();

    await tester.tap(find.text('Finance').last);
    await tester.pumpAndSettle();

    expect(find.text('Finance'), findsWidgets);
    expect(find.text('Categories'), findsOneWidget);
    expect(find.text('Transactions'), findsOneWidget);
  });

  testWidgets('navigates to Driver', (tester) async {
    await _pumpApp(tester, FakeAuthRepository(hasToken: true));
    await tester.pumpAndSettle();

    await tester.tap(find.text('Driver').last);
    await tester.pumpAndSettle();

    expect(find.text('Driver'), findsWidgets);
    expect(find.text('Vehicles'), findsOneWidget);
    expect(find.text('Maintenance'), findsOneWidget);
  });

  testWidgets('navigates to Profile and shows real user data', (tester) async {
    await _pumpApp(tester, FakeAuthRepository(hasToken: true));
    await tester.pumpAndSettle();

    await tester.tap(find.text('Profile').last);
    await tester.pumpAndSettle();

    expect(find.text('Profile'), findsWidgets);
    expect(find.text('Ana Atlas'), findsOneWidget);
    expect(find.text('ana@atlas.com'), findsOneWidget);
    expect(find.text('Active'), findsOneWidget);
  });

  testWidgets('logout from Profile uses existing auth flow', (tester) async {
    final repository = FakeAuthRepository(hasToken: true);
    await _pumpApp(tester, repository);
    await tester.pumpAndSettle();

    await tester.tap(find.text('Profile').last);
    await tester.pumpAndSettle();
    await tester.tap(find.widgetWithText(FilledButton, 'Logout'));
    await tester.pumpAndSettle();

    expect(repository.logoutCalls, 1);
    expect(find.text('Sign in to continue'), findsOneWidget);
  });

  testWidgets('protected route remains inaccessible without authentication',
      (tester) async {
    await _pumpApp(
      tester,
      FakeAuthRepository(),
      initialLocation: '/finance',
    );
    await tester.pumpAndSettle();

    expect(find.text('Sign in to continue'), findsOneWidget);
    expect(find.text('Summary'), findsNothing);
  });

  testWidgets('direct URL preserves authenticated destination', (tester) async {
    await _pumpApp(
      tester,
      FakeAuthRepository(hasToken: true),
      initialLocation: '/finance',
    );
    await tester.pumpAndSettle();

    expect(find.text('Finance'), findsWidgets);
    expect(find.text('Categories'), findsOneWidget);
  });

  testWidgets('switching tabs keeps a single shell', (tester) async {
    await _pumpApp(tester, FakeAuthRepository(hasToken: true));
    await tester.pumpAndSettle();

    expect(find.byType(NavigationBar), findsOneWidget);

    await tester.tap(find.text('Finance').last);
    await tester.pumpAndSettle();
    await tester.tap(find.text('Driver').last);
    await tester.pumpAndSettle();
    await tester.tap(find.text('Dashboard').last);
    await tester.pumpAndSettle();

    expect(find.byType(NavigationBar), findsOneWidget);
    expect(find.text('Welcome, Ana Atlas'), findsOneWidget);
  });
}

Future<void> _pumpApp(
  WidgetTester tester,
  AuthRepository repository, {
  String initialLocation = '/',
  Size size = const Size(600, 900),
}) async {
  tester.view.physicalSize = size;
  tester.view.devicePixelRatio = 1;
  addTearDown(tester.view.resetPhysicalSize);
  addTearDown(tester.view.resetDevicePixelRatio);

  await tester.pumpWidget(
    ProviderScope(
      overrides: [
        authRepositoryProvider.overrideWithValue(repository),
        appInitialLocationProvider.overrideWithValue(initialLocation),
      ],
      child: const AtlasApp(),
    ),
  );
}

class FakeAuthRepository implements AuthRepository {
  FakeAuthRepository({this.hasToken = false});

  bool hasToken;
  int logoutCalls = 0;

  static const user = AuthenticatedUser(
    uuid: 'user-uuid',
    name: 'Ana Atlas',
    email: 'ana@atlas.com',
    enabled: true,
  );

  @override
  Future<AuthenticatedUser> getCurrentUser() async {
    return user;
  }

  @override
  Future<bool> hasStoredToken() async {
    return hasToken;
  }

  @override
  Future<AuthenticatedUser> login({
    required String email,
    required String password,
  }) async {
    hasToken = true;
    return user;
  }

  @override
  Future<void> logout() async {
    logoutCalls += 1;
    hasToken = false;
  }

  @override
  Future<AuthenticatedUser> register({
    required String name,
    required String email,
    required String password,
  }) async {
    hasToken = true;
    return user;
  }
}
