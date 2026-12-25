import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter_aya/app/routes.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/dms/mock_dms_api.dart';
import 'package:flutter_aya/core/microsite_transit/mock_microsite_transit_api.dart';
import 'package:flutter_aya/core/ops/mock_ops_api.dart';
import 'package:flutter_aya/features/campus_ops/campus_ops_view.dart';
import 'package:flutter_aya/features/microsite/guest_microsite_view.dart';
import 'package:flutter_aya/features/transit_map/transit_map_view.dart';
import 'package:flutter_aya/features/transit_map/transit_map_view_model.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group(
    'Stage 4 Phase 2B — S4.4 Microsite, S4.5 Maps/Locate, S4.6 Medical/Approvals/Support/Diagnostics',
    () {
      testWidgets(
        'S4.4 (Mobile 390x844): Unauthenticated visitor browses 14-Tab Guest School Microsite, views FlutterMap campus pin, and submits Public Enquiry',
        (tester) async {
          tester.view.physicalSize = const Size(390, 844);
          tester.view.devicePixelRatio = 1;
          addTearDown(tester.view.resetPhysicalSize);
          addTearDown(tester.view.resetDevicePixelRatio);

          final auth = MockAuthApi();
          final micrositeApi = MockMicrositeTransitApi(authApi: auth);

          await tester.pumpWidget(
            MaterialApp(
              theme: AppTheme.light,
              home: GuestMicrositeView(
                authApi: auth,
                micrositeTransitApi: micrositeApi,
                enableNetworkMapTiles: false,
              ),
            ),
          );
          await tester.pumpAndSettle();

          expect(find.textContaining('Aya Demo Academy'), findsWidgets);
          expect(find.text('Atal Robotics & Maker Studio'), findsOneWidget);

          // Browse tabs across the 14-Tab Microsite (7 primary + More overflow menu)
          for (final (tabKey, menuLabel, expectedText) in [
            ('microsite_tab_founders', 'Founders', 'Dr. Raghavendra Kulkarni'),
            ('microsite_tab_principal', 'Principal', 'Dr. Asha Nair'),
            ('microsite_tab_teachers', 'Teachers', 'Kabir Sharma'),
            ('microsite_tab_staff', 'Staff', 'Nikhil Joshi'),
            ('microsite_tab_alumni', 'Alumni', 'Sana Qureshi'),
            (
              'microsite_tab_coursesFees',
              'Courses & Fees',
              'Primary Wing Annual Plan (Grades 1-5)',
            ),
            (
              'microsite_tab_results',
              'Results',
              'CBSE Class X Board Examination 2026',
            ),
            (
              'microsite_tab_gallery',
              'Gallery',
              'Annual Science & Robotics Exhibition',
            ),
            ('microsite_tab_reviews', 'Reviews', 'Meera P.'),
            (
              'microsite_tab_vacancies',
              'Vacancies',
              'Mathematics Teacher (Middle School)',
            ),
            (
              'microsite_tab_contact',
              'Contact',
              'Admissions & Campus Tour Desk',
            ),
          ]) {
            final chip = find.byKey(ValueKey<String>(tabKey));
            if (chip.evaluate().isNotEmpty) {
              await tester.ensureVisible(chip);
              await tester.tap(chip);
            } else {
              final moreMenu = find.byTooltip('More school sections');
              await tester.ensureVisible(moreMenu);
              await tester.tap(moreMenu);
              await tester.pumpAndSettle();
              await tester.tap(find.text(menuLabel).last);
            }
            await tester.pumpAndSettle();
            expect(find.textContaining(expectedText), findsWidgets);
          }

          // Location Map tab renders zero-network FlutterMap
          final mapChip = find.byKey(
            const ValueKey<String>('microsite_tab_locationMap'),
          );
          await tester.ensureVisible(mapChip);
          await tester.tap(mapChip);
          await tester.pumpAndSettle();
          expect(find.byType(FlutterMap), findsOneWidget);

          // Enquire Now tab submits public lead enquiry
          final enquireChip = find.byKey(
            const ValueKey<String>('microsite_tab_enquireNow'),
          );
          await tester.ensureVisible(enquireChip);
          await tester.tap(enquireChip);
          await tester.pumpAndSettle();

          await tester.enterText(
            find.widgetWithText(TextFormField, 'Parent / Visitor Full Name'),
            'Sunita Rao',
          );
          await tester.enterText(
            find.widgetWithText(TextFormField, 'Email or Mobile Phone'),
            'sunita.rao@aya.example.test',
          );
          await tester.enterText(
            find.widgetWithText(
              TextFormField,
              'Questions or Preferred Visit Day',
            ),
            'Interested in Grade 5 admission for 2027-28.',
          );
          final submitEnquiryBtn = find.text('Submit Admission Enquiry');
          await tester.ensureVisible(submitEnquiryBtn);
          await tester.tap(submitEnquiryBtn);
          await tester.pumpAndSettle();
          expect(find.textContaining('Received'), findsOneWidget);
        },
      );

      testWidgets(
        'S4.4 (Desktop 1280x800): School Admin updates CMS section (PUT /microsite/{section}) and Main Super-Admin manages Google Schools Lead Pipeline',
        (tester) async {
          tester.view.physicalSize = const Size(1280, 800);
          tester.view.devicePixelRatio = 1;
          addTearDown(tester.view.resetPhysicalSize);
          addTearDown(tester.view.resetDevicePixelRatio);

          final auth = MockAuthApi();
          await auth.signIn(
            identifier: MockAuthApi.adminIdentifier,
            password: MockAuthApi.demoPassword,
          );
          await auth.switchContext(schoolId: 1, role: AyaRole.schoolAdmin);
          final micrositeApi = MockMicrositeTransitApi(authApi: auth);

          await tester.pumpWidget(
            MaterialApp(
              theme: AppTheme.light,
              home: GuestMicrositeView(
                authApi: auth,
                micrositeTransitApi: micrositeApi,
                enableNetworkMapTiles: false,
              ),
            ),
          );
          await tester.pumpAndSettle();

          expect(find.text('Edit School Page'), findsOneWidget);
          await tester.tap(find.text('Edit School Page'));
          await tester.pumpAndSettle();

          await tester.enterText(
            find.widgetWithText(TextFormField, 'Featured Highlight Title'),
            'Rooftop Solar Observatory',
          );
          final publishBtn = find.text('Publish CMS Section');
          await tester.ensureVisible(publishBtn);
          await tester.tap(publishBtn);
          await tester.pumpAndSettle();
          expect(find.text('Rooftop Solar Observatory'), findsOneWidget);

          // Switch session to Main Super-Admin and test Google Schools Lead Pipeline
          await auth.signIn(
            identifier: MockAuthApi.founderIdentifier,
            password: MockAuthApi.demoPassword,
          );
          await tester.pumpWidget(
            MaterialApp(
              key: const ValueKey<String>('founder-microsite-app'),
              theme: AppTheme.light,
              home: GuestMicrositeView(
                authApi: auth,
                micrositeTransitApi: micrositeApi,
                enableNetworkMapTiles: false,
              ),
            ),
          );
          await tester.pumpAndSettle();

          await tester.tap(find.text('Google Schools Leads'));
          await tester.pumpAndSettle();
          expect(
            find.textContaining('Sahyadri Heritage Vidyalaya'),
            findsOneWidget,
          );

          await tester.tap(find.text('Add Prospect School'));
          await tester.pumpAndSettle();
          await tester.enterText(
            find.widgetWithText(TextFormField, 'School Name'),
            'Malabar Coastal Academy',
          );
          await tester.tap(find.text('Save Prospect Lead'));
          await tester.pumpAndSettle();
          expect(
            find.textContaining('Malabar Coastal Academy'),
            findsOneWidget,
          );

          await tester.tap(find.text('Advance to Contacted').first);
          await tester.pumpAndSettle();
          expect(find.text('Contacted'), findsWidgets);
        },
      );

      testWidgets(
        'S4.5 (Desktop 1280x800): Public Map of Schools FlutterMap discovery + School Bus, Driver & Route Stop CRUD',
        (tester) async {
          tester.view.physicalSize = const Size(1280, 800);
          tester.view.devicePixelRatio = 1;
          addTearDown(tester.view.resetPhysicalSize);
          addTearDown(tester.view.resetDevicePixelRatio);

          final auth = MockAuthApi();
          await auth.signIn(
            identifier: MockAuthApi.adminIdentifier,
            password: MockAuthApi.demoPassword,
          );
          await auth.switchContext(schoolId: 1, role: AyaRole.schoolAdmin);
          final transitApi = MockMicrositeTransitApi(authApi: auth);
          final dmsApi = MockDmsApi(authApi: auth);

          int? navigatedMicrositeSchoolId;

          await tester.pumpWidget(
            MaterialApp(
              theme: AppTheme.light,
              onGenerateRoute: (settings) {
                if (settings.name == AppRoutes.guestMicrosite) {
                  navigatedMicrositeSchoolId = settings.arguments as int?;
                  return MaterialPageRoute<void>(
                    settings: settings,
                    builder:
                        (_) => GuestMicrositeView(
                          authApi: auth,
                          micrositeTransitApi: transitApi,
                          initialGuestSchoolId: navigatedMicrositeSchoolId,
                          enableNetworkMapTiles: false,
                        ),
                  );
                }
                return MaterialPageRoute<void>(
                  builder:
                      (_) => TransitMapView(
                        authApi: auth,
                        micrositeTransitApi: transitApi,
                        dmsApi: dmsApi,
                        enableNetworkMapTiles: false,
                      ),
                );
              },
            ),
          );
          await tester.pumpAndSettle();

          // Public Map of Schools renders FlutterMap + selected school card
          expect(find.byType(FlutterMap), findsOneWidget);
          final openMicrositeBtn = find.text('Open School Page');
          await tester.ensureVisible(openMicrositeBtn);
          await tester.pumpAndSettle();
          await tester.tap(openMicrositeBtn);
          await tester.pumpAndSettle();
          expect(navigatedMicrositeSchoolId, 1);
          await tester.pageBack();
          await tester.pumpAndSettle();

          // Switch to School Bus Fleet & Routes
          final fleetTabChip = find.text('School Bus Fleet & Routes');
          await tester.ensureVisible(fleetTabChip);
          await tester.pumpAndSettle();
          await tester.tap(fleetTabChip);
          await tester.pumpAndSettle();
          expect(find.textContaining('MH-02-AB-1024'), findsWidgets);

          // Create a new School Bus
          final addBusBtn = find.text('Add School Bus');
          await tester.ensureVisible(addBusBtn);
          await tester.pumpAndSettle();
          await tester.tap(addBusBtn);
          await tester.pumpAndSettle();
          await tester.enterText(
            find.widgetWithText(TextFormField, 'Bus Name'),
            'West Hills Shuttle',
          );
          await tester.enterText(
            find.widgetWithText(
              TextFormField,
              'Registration Plate (e.g. MH-12-CD-3090)',
            ),
            'MH-12-WH-4096',
          );
          await tester.enterText(
            find.widgetWithText(TextFormField, 'Route Title'),
            'Route 3 • Bavdhan - Campus',
          );
          await tester.tap(find.text('Create Bus'));
          await tester.pumpAndSettle();
          expect(find.textContaining('West Hills Shuttle'), findsWidgets);

          // Add Driver to the new bus
          final addDriverBtn = find.text('Add Driver');
          await tester.ensureVisible(addDriverBtn);
          await tester.tap(addDriverBtn);
          await tester.pumpAndSettle();
          await tester.enterText(
            find.widgetWithText(TextFormField, 'Driver Full Name'),
            'Dinesh More',
          );
          await tester.enterText(
            find.widgetWithText(TextFormField, 'Heavy Motor Driving License #'),
            'MH12-2019-778899',
          );
          await tester.tap(find.text('Save Driver'));
          await tester.pumpAndSettle();
          expect(find.text('Dinesh More'), findsOneWidget);

          // Add Route Stop to the new bus
          final addStopBtn = find.text('Add Route Stop');
          await tester.ensureVisible(addStopBtn);
          await tester.tap(addStopBtn);
          await tester.pumpAndSettle();
          await tester.enterText(
            find.widgetWithText(TextFormField, 'Stop Name'),
            'Bavdhan Chandni Chowk',
          );
          await tester.tap(find.text('Save Route Stop'));
          await tester.pumpAndSettle();
          expect(find.text('Bavdhan Chandni Chowk'), findsOneWidget);
        },
      );

      testWidgets(
        'S4.5 (Mobile 390x844): Guardian Locate My Child privacy toggle end-to-end (default OFF -> coordinates hidden -> Opt-In ON -> live FlutterMap & 24h badge -> Opt-In OFF -> hidden immediately)',
        (tester) async {
          tester.view.physicalSize = const Size(390, 844);
          tester.view.devicePixelRatio = 1;
          addTearDown(tester.view.resetPhysicalSize);
          addTearDown(tester.view.resetDevicePixelRatio);

          final auth = MockAuthApi();
          await auth.signIn(
            identifier: MockAuthApi.guardianIdentifier,
            password: MockAuthApi.demoPassword,
          );
          final transitApi = MockMicrositeTransitApi(authApi: auth);

          await tester.pumpWidget(
            MaterialApp(
              theme: AppTheme.light,
              home: TransitMapView(
                authApi: auth,
                micrositeTransitApi: transitApi,
                initialTab: TransitHubTab.locateMyChild,
                enableNetworkMapTiles: false,
              ),
            ),
          );
          await tester.pumpAndSettle();

          // Default OFF -> coordinates & live FlutterMap are strictly hidden!
          expect(find.text('Location Sharing Disabled'), findsOneWidget);
          expect(
            find.byKey(const ValueKey<String>('locate_my_child_live_map')),
            findsNothing,
          );
          expect(find.textContaining('Live Pin:'), findsNothing);

          // Guardian toggles Opt-In ON -> live FlutterMap marker & 24h retention badge appear!
          final consentSwitch = find.byKey(
            const ValueKey<String>('guardian_location_opt_in_switch'),
          );
          await tester.ensureVisible(consentSwitch);
          await tester.tap(consentSwitch);
          await tester.pumpAndSettle();

          expect(find.text('Location Sharing Disabled'), findsNothing);
          expect(
            find.byKey(const ValueKey<String>('locate_my_child_live_map')),
            findsOneWidget,
          );
          expect(
            find.byKey(const ValueKey<String>('locate_my_child_active_marker')),
            findsOneWidget,
          );
          expect(find.text('24h Rolling Retention'), findsOneWidget);

          // Guardian cannot emit GPS pings (vehicle/attendant staff only)
          expect(find.text('Simulate / Refresh GPS Ping'), findsNothing);
          expect(find.text('Refresh Location'), findsNothing);

          // Guardian toggles Opt-In OFF -> coordinates & live map hidden immediately!
          await tester.ensureVisible(consentSwitch);
          await tester.tap(consentSwitch);
          await tester.pumpAndSettle();

          expect(find.text('Location Sharing Disabled'), findsOneWidget);
          expect(
            find.byKey(const ValueKey<String>('locate_my_child_live_map')),
            findsNothing,
          );
          expect(find.textContaining('Live Pin:'), findsNothing);
        },
      );

      testWidgets(
        'S4.6 (Desktop 1280x800): Detailed Medical Emergency Profile edit, Multi-Tier Approval decisions, ClientShamik Founder Support thread, and API Diagnostics',
        (tester) async {
          tester.view.physicalSize = const Size(1280, 800);
          tester.view.devicePixelRatio = 1;
          addTearDown(tester.view.resetPhysicalSize);
          addTearDown(tester.view.resetDevicePixelRatio);

          final auth = MockAuthApi();
          await auth.signIn(
            identifier: MockAuthApi.adminIdentifier,
            password: MockAuthApi.demoPassword,
          );
          await auth.switchContext(schoolId: 1, role: AyaRole.schoolAdmin);

          final opsApi = MockOpsApi(authApi: auth);
          final transitApi = MockMicrositeTransitApi(authApi: auth);
          final dmsApi = MockDmsApi(authApi: auth);

          await tester.pumpWidget(
            MaterialApp(
              theme: AppTheme.light,
              home: CampusOpsView(
                authApi: auth,
                opsApi: opsApi,
                micrositeTransitApi: transitApi,
                dmsApi: dmsApi,
              ),
            ),
          );
          await tester.pumpAndSettle();

          // Regression invariant: defaults to Holidays showing 'Winter Break'
          expect(find.text('Winter Break'), findsOneWidget);

          // 1. Detailed Medical Profiles
          await tester.tap(find.text('Medical Profiles'));
          await tester.pumpAndSettle();
          expect(find.text('Asha Patel'), findsOneWidget);
          expect(find.text('Blood: O+'), findsOneWidget);

          await tester.tap(
            find.byKey(const ValueKey<String>('edit_medical_student_1001')),
          );
          await tester.pumpAndSettle();
          await tester.enterText(
            find.widgetWithText(TextFormField, 'Allergies'),
            'Peanuts, Tree Nuts, Dust',
          );
          final saveMedBtn = find.text('Save Medical Profile');
          await tester.ensureVisible(saveMedBtn);
          await tester.tap(saveMedBtn);
          await tester.pumpAndSettle();
          expect(
            find.textContaining('Peanuts, Tree Nuts, Dust'),
            findsOneWidget,
          );

          // 2. Multi-Tier Approvals
          ScaffoldMessenger.of(
            tester.element(find.byType(CampusOpsView)),
          ).clearSnackBars();
          await tester.pumpAndSettle();

          final approvalsChip = find.text('Approvals');
          await tester.ensureVisible(approvalsChip);
          await tester.tap(approvalsChip);
          await tester.pumpAndSettle();
          expect(find.text('Geometry Kit Replenishment'), findsOneWidget);
          expect(find.text('STEM Workshop Reimbursement'), findsOneWidget);

          // 1-click Approve on Principal tier item #1
          await tester.tap(
            find.byKey(const ValueKey<String>('approve_item_principal_1')),
          );
          await tester.pumpAndSettle();
          expect(find.text('approved'), findsWidgets);

          // Reject with Note on HR tier item #3
          final rejectHrBtn = find.byKey(
            const ValueKey<String>('reject_item_hr_3'),
          );
          await tester.ensureVisible(rejectHrBtn);
          await tester.tap(rejectHrBtn);
          await tester.pumpAndSettle();
          await tester.enterText(
            find.widgetWithText(TextFormField, 'Decision / Follow-Up Note'),
            'Attach itemized GST invoice scan first.',
          );
          await tester.tap(find.text('Confirm Rejection'));
          await tester.pumpAndSettle();
          expect(
            find.textContaining('Attach itemized GST invoice scan first.'),
            findsOneWidget,
          );

          // 3. Founder Support (`ClientShamik` + AppContextThreadPanel)
          ScaffoldMessenger.of(
            tester.element(find.byType(CampusOpsView)),
          ).clearSnackBars();
          await tester.pumpAndSettle();

          final supportChip = find.text('Aya Support');
          await tester.ensureVisible(supportChip);
          await tester.pumpAndSettle();
          await tester.tap(supportChip);
          await tester.pumpAndSettle();
          expect(find.byType(AppContextThreadPanel), findsOneWidget);

          final newTicketBtn = find.text('New Support Ticket');
          await tester.ensureVisible(newTicketBtn);
          await tester.pumpAndSettle();
          await tester.tap(newTicketBtn);
          await tester.pumpAndSettle();
          await tester.enterText(
            find.widgetWithText(TextFormField, 'Ticket Subject'),
            'Bulk Bus Route CSV Import',
          );
          await tester.enterText(
            find.widgetWithText(
              TextFormField,
              'Issue / Feature Request Details',
            ),
            'Can we import 18 Kothrud bus stops from CSV?',
          );
          await tester.tap(find.text('Submit Ticket'));
          await tester.pumpAndSettle();
          expect(find.text('Bulk Bus Route CSV Import'), findsWidgets);

          // Post a follow-up message in the embedded support_founder thread
          final threadInput = find.byKey(
            const ValueKey<String>('aya_thread_composer_input'),
          );
          await tester.ensureVisible(threadInput);
          await tester.enterText(
            threadInput,
            'Attached sample route coordinates for Pune.',
          );
          await tester.pumpAndSettle();
          final sendBtn = find.byKey(
            const ValueKey<String>('aya_thread_send_button'),
          );
          await tester.ensureVisible(sendBtn);
          await tester.tap(sendBtn);
          await tester.pumpAndSettle();
          expect(
            find.text('Attached sample route coordinates for Pune.'),
            findsWidgets,
          );

          // 4. API Diagnostics Dashboard is strictly hidden from non-main_admin roles
          expect(find.text('API Diagnostics'), findsNothing);
        },
      );
    },
  );
}
