import 'package:atlas_app/app/atlas_app.dart';
import 'package:atlas_app/app/router/app_router.dart';
import 'package:atlas_app/features/auth/domain/entities/authenticated_user.dart';
import 'package:atlas_app/features/auth/domain/repositories/auth_repository.dart';
import 'package:atlas_app/features/auth/presentation/providers/auth_providers.dart';
import 'package:atlas_app/features/profile/domain/entities/driver_profile.dart';
import 'package:atlas_app/features/profile/domain/repositories/profile_repository.dart';
import 'package:atlas_app/features/profile/presentation/providers/profile_providers.dart';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('LoginPage validates required fields', (tester) async {
    await _pumpApp(tester, FakeAuthRepository());
    await tester.pumpAndSettle();

    await tester.tap(find.text('Sign in'));
    await tester.pump();

    expect(find.text('Email is required.'), findsOneWidget);
    expect(find.text('Password is required.'), findsOneWidget);
  });

  testWidgets('RegisterPage validates password confirmation', (tester) async {
    await _pumpApp(tester, FakeAuthRepository());
    await tester.pumpAndSettle();

    await tester.tap(find.widgetWithText(TextButton, 'Create account'));
    await tester.pumpAndSettle();

    await tester.enterText(
      find.widgetWithText(TextFormField, 'Name'),
      'Ana Atlas',
    );
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Email'),
      'ana@atlas.com',
    );
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Password'),
      'secret',
    );
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Confirm password'),
      'different',
    );
    await tester.tap(find.widgetWithText(FilledButton, 'Create account'));
    await tester.pump();

    expect(find.text('Passwords do not match.'), findsOneWidget);
  });

  testWidgets('HomePage shows authenticated user', (tester) async {
    await _pumpApp(tester, FakeAuthRepository(hasToken: true));
    await tester.pumpAndSettle();

    expect(find.text('Welcome, Ana Atlas'), findsOneWidget);
    expect(find.text('Financial Summary'), findsOneWidget);
    expect(find.text('Driver Summary'), findsOneWidget);
    expect(find.text('Insights'), findsOneWidget);
  });

  testWidgets('navigation protects home for unauthenticated user',
      (tester) async {
    await _pumpApp(tester, FakeAuthRepository());
    await tester.pumpAndSettle();

    expect(find.text('Sign in to continue'), findsOneWidget);
    expect(find.text('Welcome, Ana Atlas'), findsNothing);
  });

  testWidgets('authenticated user does not remain on login', (tester) async {
    await _pumpApp(tester, FakeAuthRepository(hasToken: true));
    await tester.pumpAndSettle();

    expect(find.text('Welcome, Ana Atlas'), findsOneWidget);
    expect(find.text('Sign in to continue'), findsNothing);
  });

  testWidgets('successful registration navigates to home', (tester) async {
    await _pumpApp(tester, FakeAuthRepository());
    await tester.pumpAndSettle();

    await tester.tap(find.widgetWithText(TextButton, 'Create account'));
    await tester.pumpAndSettle();

    await tester.enterText(
      find.widgetWithText(TextFormField, 'Name'),
      'Ana Atlas',
    );
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Email'),
      'ana@atlas.com',
    );
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Password'),
      'secret123',
    );
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Confirm password'),
      'secret123',
    );
    await tester.tap(find.widgetWithText(FilledButton, 'Create account'));
    await tester.pumpAndSettle();

    expect(find.text('Welcome, Ana Atlas'), findsOneWidget);
    expect(find.text('Financial Summary'), findsOneWidget);
  });

  testWidgets('logout returns authenticated user to login', (tester) async {
    await _pumpApp(tester, FakeAuthRepository(hasToken: true));
    await tester.pumpAndSettle();

    await tester.tap(find.text('Profile'));
    await tester.pumpAndSettle();

    await tester.tap(find.widgetWithText(FilledButton, 'Logout'));
    await tester.pumpAndSettle();

    expect(find.text('Sign in to continue'), findsOneWidget);
    expect(find.text('Welcome, Ana Atlas'), findsNothing);
  });
}

Future<void> _pumpApp(
  WidgetTester tester,
  AuthRepository repository, {
  String initialLocation = '/',
  Size? size,
}) async {
  if (size != null) {
    tester.view.physicalSize = size;
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);
  }

  await tester.pumpWidget(
    ProviderScope(
      overrides: [
        authRepositoryProvider.overrideWithValue(repository),
        profileRepositoryProvider.overrideWithValue(FakeProfileRepository()),
        appInitialLocationProvider.overrideWithValue(initialLocation),
      ],
      child: const AtlasApp(),
    ),
  );
}

class FakeProfileRepository implements ProfileRepository {
  @override
  Future<DriverProfile?> getDriverProfile() async => null;
  @override
  Future<DriverProfile> saveDriverProfile(
          {required String workMode,
          required int weeklyHours,
          String? city}) async =>
      DriverProfile(
          uuid: 'profile',
          workMode: workMode,
          weeklyHours: weeklyHours,
          city: city);
}

class FakeAuthRepository implements AuthRepository {
  FakeAuthRepository({this.hasToken = false});

  bool hasToken;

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
  Future<AuthenticatedUser> updateProfile(
          {required String name, required String email}) async =>
      AuthenticatedUser(
          uuid: user.uuid, name: name, email: email, enabled: user.enabled);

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
