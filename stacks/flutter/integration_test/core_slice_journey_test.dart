import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_aya/app/app.dart';
import 'package:integration_test/integration_test.dart';

void main() {
  IntegrationTestWidgetsFlutterBinding.ensureInitialized();

  testWidgets('core slice journey across attendance, notices, and timetable', (
    tester,
  ) async {
    tester.testTextInput.register();
    addTearDown(tester.testTextInput.unregister);

    await tester.pumpWidget(AyaApp(services: AppServices.mock()));
    await tester.pumpAndSettle();

    await tester.tap(find.text('Sign in'));
    await tester.pumpAndSettle();
    expect(find.text('Aya Demo Academy'), findsOneWidget);

    await tester.tap(find.text('Notices'));
    await tester.pumpAndSettle();
    expect(find.text('Welcome to Aya Demo Academy'), findsOneWidget);

    await tester.tap(find.text('New Notice'));
    await tester.pumpAndSettle();
    await tester.enterText(
      find.bySemanticsLabel('Title'),
      'Assembly Timing Update',
    );
    await tester.enterText(
      find.bySemanticsLabel('Description'),
      'Friday assembly starts at 8:15 AM.',
    );
    await tester.tap(find.text('Publish Notice'));
    await tester.pumpAndSettle();
    expect(find.text('Assembly Timing Update'), findsOneWidget);

    await tester.tap(find.text('Timetable'));
    await tester.pumpAndSettle();
    expect(find.text('Mathematics'), findsOneWidget);

    await tester.tap(find.text('Sign out'));
    await tester.pumpAndSettle();
    expect(find.text('Sign in to Aya'), findsOneWidget);
  });
}
