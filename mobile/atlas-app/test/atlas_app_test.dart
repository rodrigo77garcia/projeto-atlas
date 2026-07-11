import 'package:atlas_app/app/atlas_app.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('initializes AtlasApp', (tester) async {
    await tester.pumpWidget(const AtlasApp());

    final app = tester.widget<MaterialApp>(find.byType(MaterialApp));
    expect(app.title, 'Atlas');
    expect(app.debugShowCheckedModeBanner, isFalse);
    expect(find.text('Atlas technical bootstrap'), findsOneWidget);
  });

  testWidgets('shows SplashPage on startup', (tester) async {
    await tester.pumpWidget(const AtlasApp());

    expect(find.text('SplashPage'), findsOneWidget);
  });

  testWidgets('navigates to LoginPage', (tester) async {
    await tester.pumpWidget(const AtlasApp());

    await tester.tap(find.text('Login').first);
    await tester.pumpAndSettle();

    expect(find.text('LoginPage'), findsOneWidget);
  });
}
