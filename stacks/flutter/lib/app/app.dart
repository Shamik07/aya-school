import 'dart:async';
import 'dart:collection';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';

import '../core/api/aya_api_client.dart';
import '../core/api/aya_system_status.dart';
import '../core/api/platform_token_store.dart';
import '../core/auth/auth_api.dart';
import '../core/auth/auth_failure.dart';
import '../core/auth/http_auth_api.dart';
import '../core/auth/mock_auth_api.dart';
import '../core/auth/session.dart';
import '../core/config/app_config.dart';
import '../core/config/server_probe.dart';
import '../core/config/server_url_store.dart';
import '../core/config/url_sync.dart';
import '../core/diagnostics/diagnostics.dart';
import '../core/dms/dms_api.dart';
import '../core/dms/file_download_adapter.dart';
import '../core/dms/file_picker_adapter.dart';
import '../core/dms/http_dms_api.dart';
import '../core/dms/mock_dms_api.dart';
import '../core/exams_eval/exam_eval_api.dart';
import '../core/exams_eval/http_exam_eval_api.dart';
import '../core/exams_eval/mock_exam_eval_api.dart';
import '../core/finance/finance_payroll_api.dart';
import '../core/finance/http_finance_payroll_api.dart';
import '../core/finance/mock_finance_payroll_api.dart';
import '../core/learning/http_learning_engine_api.dart';
import '../core/learning/learning_engine_api.dart';
import '../core/learning/mock_learning_engine_api.dart';
import '../core/masters/http_masters_api.dart';
import '../core/masters/masters_api.dart';
import '../core/masters/mock_masters_api.dart';
import '../core/microsite_transit/http_microsite_transit_api.dart';
import '../core/microsite_transit/microsite_transit_api.dart';
import '../core/microsite_transit/mock_microsite_transit_api.dart';
import '../core/ops/http_ops_api.dart';
import '../core/ops/mock_ops_api.dart';
import '../core/ops/ops_api.dart';
import '../core/profile/http_profile_api.dart';
import '../core/profile/mock_profile_api.dart';
import '../core/profile/profile_api.dart';
import '../core/school/http_school_api.dart';
import '../core/school/mock_school_api.dart';
import '../core/school/school_api.dart';
import '../core/social_messaging/http_social_messaging_api.dart';
import '../core/social_messaging/mock_social_messaging_api.dart';
import '../core/social_messaging/social_messaging_api.dart';
import '../core/workflows_hiring/http_workflows_hiring_api.dart';
import '../core/workflows_hiring/mock_workflows_hiring_api.dart';
import '../core/workflows_hiring/workflows_hiring_api.dart';
import '../features/alumni/alumni_view.dart';
import '../features/auth/registration_flow_view.dart';
import '../features/auth/server_connect_sheet.dart';
import '../features/auth/sign_in_view.dart';
import '../features/campus_ops/campus_ops_view.dart';
import '../features/campus_social/campus_social_view.dart';
import '../features/config/configuration_error_view.dart';
import '../features/dashboard/dashboard_view.dart';
import '../features/dms/dms_detail_view.dart';
import '../features/evaluations/evaluations_view.dart';
import '../features/exams/exams_view.dart';
import '../features/feedback/feedback_view.dart';
import '../features/fees/fees_view.dart';
import '../features/home/guest_explorer_view.dart';
import '../features/home/home_shell_view.dart';
import '../features/home/workspace_hub_view.dart';
import '../features/kids/junior_kids_home_view.dart';
import '../features/learning/learning_hub_view.dart';
import '../features/messages/messages_view.dart';
import '../features/microsite/guest_microsite_view.dart';
import '../features/notices/notice_composer_view.dart';
import '../features/notices/notice_detail_view.dart';
import '../features/onboarding/onboarding_carousel_view.dart';
import '../features/profile/self_profile_view.dart';
import '../features/profile/user_profile_view.dart';
import '../features/requests/leave_requests_view.dart';
import '../features/school_ops/school_ops_view.dart';
import '../features/settings/settings_view.dart';
import '../features/transit_map/transit_map_view.dart';
import '../features/vacancies/vacancies_view.dart';
import '../features/workflows/workflows_view.dart';
import 'demo_account.dart';
import 'routes.dart';

class AppServices {
  AppServices({
    required this.authApi,
    required this.schoolApi,
    OpsApi? opsApi,
    ProfileApi? profileApi,
    DmsApi? dmsApi,
    LearningEngineApi? learningEngineApi,
    ExamEvalApi? examEvalApi,
    FinancePayrollApi? financePayrollApi,
    WorkflowsHiringApi? workflowsHiringApi,
    SocialMessagingApi? socialMessagingApi,
    MicrositeTransitApi? micrositeTransitApi,
    MastersApi? mastersApi,
    FilePickerAdapter? filePicker,
    FileDownloadAdapter? fileDownloader,
    AyaSystemStatusNotifier? systemStatus,
    this.healthFetcher,
    this.apiBaseUrl = '',
    this.hasServerOverride = false,
    this.allowInsecureLan = false,
    this.serverUrlStore,
    this.serverProbe,
    this.rebuildForServerUrl,
    this.onScanQr,
    this.onOpenConnectQr,
    VoidCallback? onDispose,
    ValueNotifier<ThemeMode>? themeModeNotifier,
    Diagnostics? diagnostics,
    this.demoAccounts,
    this.isDemoShowcase = false,
    this.sessionExpiredListenable,
    this.configurationError,
  }) : _onDispose = onDispose,
       opsApi = opsApi ?? MockOpsApi(authApi: authApi),
       profileApi =
           profileApi ??
           MockProfileApi(
             authApi: authApi,
             opsApi: opsApi ?? MockOpsApi(authApi: authApi),
           ),
       dmsApi = dmsApi ?? MockDmsApi(authApi: authApi),
       learningEngineApi =
           learningEngineApi ?? MockLearningEngineApi(authApi: authApi),
       examEvalApi = examEvalApi ?? MockExamEvalApi(authApi: authApi),
       financePayrollApi =
           financePayrollApi ?? MockFinancePayrollApi(authApi: authApi),
       workflowsHiringApi =
           workflowsHiringApi ?? MockWorkflowsHiringApi(authApi: authApi),
       socialMessagingApi =
           socialMessagingApi ?? MockSocialMessagingApi(authApi: authApi),
       micrositeTransitApi =
           micrositeTransitApi ?? MockMicrositeTransitApi(authApi: authApi),
       mastersApi = mastersApi ?? MockMastersApi(),
       filePicker = filePicker ?? MemoryFilePickerAdapter(),
       fileDownloader = fileDownloader ?? MemoryFileDownloadAdapter(),
       systemStatus = systemStatus ?? AyaSystemStatusNotifier(),
       themeModeNotifier =
           themeModeNotifier ?? ValueNotifier<ThemeMode>(ThemeMode.light),
       diagnostics =
           diagnostics ??
           (kDebugMode ? const LocalDiagnostics() : const NoopDiagnostics());

  factory AppServices.mock({
    Diagnostics? diagnostics,
    FilePickerAdapter? filePicker,
    FileDownloadAdapter? fileDownloader,
    ServerUrlStore? serverUrlStore,
    ServerProbe? serverProbe,
    AppServices Function(String? nextServerUrl, {bool allowInsecureLan})?
    rebuildForServerUrl,
    Future<String?> Function(BuildContext context)? onScanQr,
    Future<void> Function(BuildContext context, AppServices services)?
    onOpenConnectQr,
  }) {
    final auth = MockAuthApi();
    final ops = MockOpsApi(authApi: auth);
    final dms = MockDmsApi(authApi: auth);
    return AppServices(
      authApi: auth,
      schoolApi: MockSchoolApi(authApi: auth),
      opsApi: ops,
      profileApi: MockProfileApi(authApi: auth, opsApi: ops),
      dmsApi: dms,
      learningEngineApi: MockLearningEngineApi(authApi: auth, opsApi: ops),
      examEvalApi: MockExamEvalApi(authApi: auth, dmsApi: dms),
      financePayrollApi: MockFinancePayrollApi(authApi: auth, dmsApi: dms),
      workflowsHiringApi: MockWorkflowsHiringApi(authApi: auth),
      socialMessagingApi: MockSocialMessagingApi(authApi: auth),
      micrositeTransitApi: MockMicrositeTransitApi(authApi: auth),
      filePicker: filePicker ?? MemoryFilePickerAdapter(),
      fileDownloader: fileDownloader ?? MemoryFileDownloadAdapter(),
      serverUrlStore: serverUrlStore,
      serverProbe: serverProbe,
      rebuildForServerUrl: rebuildForServerUrl,
      onScanQr: onScanQr,
      onOpenConnectQr: onOpenConnectQr,
      diagnostics: diagnostics,
      demoAccounts: DemoAccount.presets,
    );
  }

  factory AppServices.configurationFailure(
    String message, {
    Diagnostics? diagnostics,
    bool allowInsecureLan = false,
    ServerUrlStore? serverUrlStore,
    ServerProbe? serverProbe,
    AppServices Function(String? nextServerUrl, {bool allowInsecureLan})?
    rebuildForServerUrl,
    Future<String?> Function(BuildContext context)? onScanQr,
    Future<void> Function(BuildContext context, AppServices services)?
    onOpenConnectQr,
  }) {
    final auth = MockAuthApi();
    return AppServices(
      authApi: auth,
      schoolApi: MockSchoolApi(authApi: auth),
      allowInsecureLan: allowInsecureLan,
      serverUrlStore: serverUrlStore,
      serverProbe: serverProbe,
      rebuildForServerUrl: rebuildForServerUrl,
      onScanQr: onScanQr,
      onOpenConnectQr: onOpenConnectQr,
      diagnostics: diagnostics,
      configurationError: message,
    );
  }

  factory AppServices.fromConfig(
    AppConfig config, {
    Diagnostics? diagnostics,
    ServerUrlStore? serverUrlStore,
    ServerProbe? serverProbe,
    Future<String?> Function(BuildContext context)? onScanQr,
    Future<void> Function(BuildContext context, AppServices services)?
    onOpenConnectQr,
  }) {
    final store = serverUrlStore ?? MemoryServerUrlStore();
    final probe = serverProbe ?? ServerProbe();
    AppServices rebuild(String? nextUrl, {bool allowInsecureLan = false}) =>
        AppServices.fromConfig(
          config.withServerOverride(
            nextUrl,
            allowInsecureLan: allowInsecureLan,
          ),
          diagnostics: diagnostics,
          serverUrlStore: store,
          serverProbe: probe,
          onScanQr: onScanQr,
          onOpenConnectQr: onOpenConnectQr,
        );

    if (!config.isConfigured) {
      return AppServices.configurationFailure(
        config.configurationError!,
        diagnostics: diagnostics,
        allowInsecureLan: config.allowInsecureLan,
        serverUrlStore: store,
        serverProbe: probe,
        rebuildForServerUrl: rebuild,
        onScanQr: onScanQr,
        onOpenConnectQr: onOpenConnectQr,
      );
    }
    if (config.useMock) {
      return AppServices.mock(
        diagnostics: diagnostics,
        serverUrlStore: store,
        serverProbe: probe,
        rebuildForServerUrl: rebuild,
        onScanQr: onScanQr,
        onOpenConnectQr: onOpenConnectQr,
      );
    }
    final expiredNotifier = ValueNotifier<int>(0);
    final status = AyaSystemStatusNotifier();
    final client = AyaApiClient(
      baseUrl: config.apiBaseUrl,
      tokenStore: createPlatformTokenStore(config.apiBaseUrl),
      systemStatus: status,
      onSessionExpired: () {
        status.markSessionExpired();
        expiredNotifier.value += 1;
      },
    );
    final authApi = HttpAuthApi(client);
    return AppServices(
      authApi: authApi,
      schoolApi: HttpSchoolApi(client),
      opsApi: HttpOpsApi(client),
      profileApi: HttpProfileApi(client),
      dmsApi: HttpDmsApi(client),
      learningEngineApi: HttpLearningEngineApi(client),
      examEvalApi: HttpExamEvalApi(client),
      financePayrollApi: HttpFinancePayrollApi(client),
      workflowsHiringApi: HttpWorkflowsHiringApi(client),
      socialMessagingApi: HttpSocialMessagingApi(client),
      micrositeTransitApi: HttpMicrositeTransitApi(client),
      mastersApi: HttpMastersApi(client),
      filePicker: const PlatformFilePickerAdapter(),
      fileDownloader: const PlatformFileDownloadAdapter(),
      systemStatus: status,
      healthFetcher: () => client.getJson('/api/v1/health', requireAuth: false),
      apiBaseUrl: config.apiBaseUrl,
      hasServerOverride: config.hasServerOverride,
      allowInsecureLan: config.allowInsecureLan,
      serverUrlStore: store,
      serverProbe: probe,
      rebuildForServerUrl: rebuild,
      onScanQr: onScanQr,
      onOpenConnectQr: onOpenConnectQr,
      onDispose: () {
        client.close();
        WidgetsBinding.instance.addPostFrameCallback((_) {
          expiredNotifier.dispose();
          status.dispose();
        });
      },
      diagnostics: diagnostics,
      demoAccounts:
          (config.useMock || config.demoShowcase) ? DemoAccount.presets : null,
      isDemoShowcase: config.demoShowcase && !config.useMock,
      sessionExpiredListenable: expiredNotifier,
    );
  }

  final AuthApi authApi;
  final SchoolApi schoolApi;
  final OpsApi opsApi;
  final ProfileApi profileApi;
  final DmsApi dmsApi;
  final LearningEngineApi learningEngineApi;
  final ExamEvalApi examEvalApi;
  final FinancePayrollApi financePayrollApi;
  final WorkflowsHiringApi workflowsHiringApi;
  final SocialMessagingApi socialMessagingApi;
  final MicrositeTransitApi micrositeTransitApi;
  final MastersApi mastersApi;
  final FilePickerAdapter filePicker;
  final FileDownloadAdapter fileDownloader;
  final AyaSystemStatusNotifier systemStatus;
  final Future<Map<String, dynamic>> Function()? healthFetcher;
  final String apiBaseUrl;
  final bool hasServerOverride;
  final bool allowInsecureLan;
  final ServerUrlStore? serverUrlStore;
  final ServerProbe? serverProbe;
  final AppServices Function(String? nextServerUrl, {bool allowInsecureLan})?
  rebuildForServerUrl;
  final Future<String?> Function(BuildContext context)? onScanQr;
  final Future<void> Function(BuildContext context, AppServices services)?
  onOpenConnectQr;
  final VoidCallback? _onDispose;
  final ValueNotifier<ThemeMode> themeModeNotifier;
  final Diagnostics diagnostics;
  final List<DemoAccount>? demoAccounts;
  final bool isDemoShowcase;
  final Listenable? sessionExpiredListenable;
  final String? configurationError;

  void dispose() {
    _onDispose?.call();
  }
}

class AyaApp extends StatefulWidget {
  const AyaApp({
    super.key,
    required this.services,
    this.initialDemoRoleOverride,
    this.pendingConnectLink,
    this.connectLinkStream,
    this.onScanQr,
    this.onOpenConnectQr,
  });

  final AppServices services;
  final String? initialDemoRoleOverride;
  final ConnectLinkPayload? pendingConnectLink;
  final Stream<ConnectLinkPayload>? connectLinkStream;
  final Future<String?> Function(BuildContext context)? onScanQr;
  final Future<void> Function(BuildContext context, AppServices services)?
  onOpenConnectQr;

  @override
  State<AyaApp> createState() => _AyaAppState();
}

class _AyaAppState extends State<AyaApp> {
  GlobalKey<NavigatorState> _navigatorKey = GlobalKey<NavigatorState>();
  final Queue<ConnectLinkPayload> _pendingConnectLinks =
      Queue<ConnectLinkPayload>();
  late AppServices services = widget.services;
  StreamSubscription<ConnectLinkPayload>? _connectLinkSub;
  AyaUrlState? _startupRouteInfo;
  String? _startupRoute;
  String? _pairingError;
  bool _hydrating = true;
  bool _consumedDemoOverride = false;
  bool _reauthSheetOpen = false;
  bool _connectSheetOpen = false;
  bool _connectCheckScheduled = false;
  bool _ownsCurrentServices = false;
  int _appInstanceEpoch = 0;

  Future<String?> Function(BuildContext context)? get _effectiveOnScanQr =>
      widget.onScanQr ?? services.onScanQr;

  Future<void> Function(BuildContext context)? get _settingsOpenConnectQr {
    final fn = widget.onOpenConnectQr ?? services.onOpenConnectQr;
    if (fn == null) return null;
    final activeServices = services;
    return (ctx) => fn(ctx, activeServices);
  }

  @override
  void initState() {
    super.initState();
    _readStartupRoute();
    if (widget.pendingConnectLink != null) {
      _pendingConnectLinks.add(widget.pendingConnectLink!);
    }
    _connectLinkSub = widget.connectLinkStream?.listen(_enqueueConnectLink);
    services.sessionExpiredListenable?.addListener(_handleSessionExpired);
    services.authApi.sessionListenable.addListener(_handleSessionChanged);
    _handleSessionChanged();
    _hydrate();
  }

  void _readStartupRoute() {
    final defaultName =
        WidgetsBinding.instance.platformDispatcher.defaultRouteName;
    final info = AyaUrlSync.readState(defaultName);
    _startupRouteInfo = info;
    _startupRoute = info.routeName ?? AppRoutes.sanitizeRouteName(defaultName);
  }

  @override
  void didUpdateWidget(covariant AyaApp oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.connectLinkStream != oldWidget.connectLinkStream) {
      unawaited(_connectLinkSub?.cancel());
      _connectLinkSub = widget.connectLinkStream?.listen(_enqueueConnectLink);
    }
    if (widget.pendingConnectLink != null &&
        widget.pendingConnectLink != oldWidget.pendingConnectLink) {
      _enqueueConnectLink(widget.pendingConnectLink!);
    }
    if (widget.services != oldWidget.services) {
      final previousServices = services;
      final shouldDisposePrevious = _ownsCurrentServices;
      previousServices.sessionExpiredListenable?.removeListener(
        _handleSessionExpired,
      );
      previousServices.authApi.sessionListenable.removeListener(
        _handleSessionChanged,
      );
      services = widget.services;
      _ownsCurrentServices = false;
      _pairingError = null;
      _appInstanceEpoch += 1;
      _navigatorKey = GlobalKey<NavigatorState>();
      services.sessionExpiredListenable?.addListener(_handleSessionExpired);
      services.authApi.sessionListenable.addListener(_handleSessionChanged);
      _handleSessionChanged();
      if (shouldDisposePrevious) {
        previousServices.dispose();
      }
      _hydrate();
    }
  }

  @override
  void dispose() {
    unawaited(_connectLinkSub?.cancel());
    services.sessionExpiredListenable?.removeListener(_handleSessionExpired);
    services.authApi.sessionListenable.removeListener(_handleSessionChanged);
    if (_ownsCurrentServices) {
      services.dispose();
    }
    super.dispose();
  }

  void _enqueueConnectLink(ConnectLinkPayload payload) {
    if (!mounted) return;
    _pendingConnectLinks.add(payload);
    _schedulePendingConnectLinkCheck();
  }

  void _schedulePendingConnectLinkCheck() {
    if (_connectCheckScheduled || _pendingConnectLinks.isEmpty) return;
    _connectCheckScheduled = true;
    WidgetsBinding.instance.addPostFrameCallback((_) {
      _connectCheckScheduled = false;
      unawaited(_maybePresentPendingConnectLink());
    });
    WidgetsBinding.instance.ensureVisualUpdate();
  }

  Future<void> _maybePresentPendingConnectLink() async {
    if (!mounted ||
        _hydrating ||
        _connectSheetOpen ||
        _pendingConnectLinks.isEmpty) {
      return;
    }
    final navContext = _navigatorKey.currentContext;
    if (navContext == null || !navContext.mounted) {
      _schedulePendingConnectLinkCheck();
      return;
    }
    final payload = _pendingConnectLinks.removeFirst();
    _connectSheetOpen = true;
    ServerConnectSelection? selection;
    try {
      selection = await ServerConnectSheet.show(
        context: navContext,
        currentServerUrl: services.apiBaseUrl,
        hasServerOverride: services.hasServerOverride,
        allowInsecureLan: services.allowInsecureLan,
        isSignedIn: services.authApi.currentSession != null,
        serverProbe: services.serverProbe ?? ServerProbe(),
        initialPayload: payload,
        onScanQr: _effectiveOnScanQr,
      );
    } finally {
      _connectSheetOpen = false;
    }
    if (!mounted) return;
    if (selection != null) {
      await _switchServerUrl(
        selection.serverUrl,
        allowInsecureLan: selection.allowInsecureLan,
        pairingToken: selection.pairingToken,
      );
    }
    if (mounted && _pendingConnectLinks.isNotEmpty) {
      _schedulePendingConnectLinkCheck();
    }
  }

  void _handleSessionChanged() {
    if (services.authApi.currentSession == null) {
      services.systemStatus.clearCache();
    }
  }

  void _handleSessionExpired() {
    if (!mounted) return;
    services.systemStatus.markSessionExpired();
    final session = services.authApi.currentSession;
    final navContext = _navigatorKey.currentContext;
    if (session == null || navContext == null) {
      services.systemStatus.clearSessionExpired();
      _navigatorKey.currentState?.pushNamedAndRemoveUntil(
        AppRoutes.signIn,
        (_) => false,
      );
      return;
    }
    if (_reauthSheetOpen) return;
    _reauthSheetOpen = true;
    final initialIdentifier =
        session.user.email.isNotEmpty ? session.user.email : session.user.phone;
    unawaited(
      AppAdaptiveSheet.show<void>(
        context: navContext,
        title: 'Session expired',
        subtitle:
            'Sign back in to continue without losing your place or unsaved notes.',
        isDismissible: false,
        builder:
            (sheetContext) => _ReauthSheetBody(
              initialIdentifier: initialIdentifier,
              authApi: services.authApi,
              systemStatus: services.systemStatus,
              onSignedIn: () => Navigator.of(sheetContext).pop(),
              onSignOut: () async {
                services.systemStatus.clearSessionExpired();
                await services.authApi.signOut();
                if (sheetContext.mounted) {
                  Navigator.of(sheetContext).pop();
                }
                unawaited(
                  _navigatorKey.currentState?.pushNamedAndRemoveUntil(
                    AppRoutes.signIn,
                    (_) => false,
                  ),
                );
              },
            ),
      ).whenComplete(() {
        _reauthSheetOpen = false;
      }),
    );
  }

  Future<void> _checkHealth() async {
    final fetcher = services.healthFetcher;
    if (fetcher == null) return;
    final activeServices = services;
    try {
      final payload = await fetcher();
      if (!mounted || !identical(services, activeServices)) return;
      activeServices.systemStatus.applyHealthPayload(payload);
    } catch (_) {
      // AyaApiClient already reports network / 503 maintenance states.
    }
  }

  String? _consumeDemoQueryParam() {
    if (!_consumedDemoOverride) {
      _consumedDemoOverride = true;
      final override = widget.initialDemoRoleOverride?.trim();
      if (override != null && override.isNotEmpty) {
        return override;
      }
      final fromStartup = _startupRouteInfo?.demoRole?.trim();
      if (fromStartup != null && fromStartup.isNotEmpty) {
        return fromStartup;
      }
    }
    final direct = Uri.base.queryParameters['demo'];
    if (direct != null && direct.trim().isNotEmpty) {
      return direct.trim();
    }
    final frag = Uri.base.fragment;
    final qIdx = frag.indexOf('?');
    if (qIdx >= 0 && qIdx + 1 < frag.length) {
      final fragParams = Uri.splitQueryString(frag.substring(qIdx + 1));
      final fromFrag = fragParams['demo'];
      if (fromFrag != null && fromFrag.trim().isNotEmpty) {
        return fromFrag.trim();
      }
    }
    return null;
  }

  Future<Session> _enterDemoAccount(
    AppServices activeServices,
    DemoAccount account,
  ) async {
    if (account.identifier == MockAuthApi.guestIdentifier) {
      if (activeServices.authApi.currentSession != null) {
        await activeServices.authApi.signOut();
      }
      return activeServices.authApi.enterGuestExplorer();
    }
    return activeServices.authApi.signIn(
      identifier: account.identifier,
      password: account.password,
    );
  }

  void _hydrate() {
    if (services.configurationError != null) {
      _hydrating = false;
      _schedulePendingConnectLinkCheck();
      return;
    }
    _hydrating = true;
    var completedSync = false;
    final activeServices = services;
    final presets = activeServices.demoAccounts;
    final suppressDemoOverride =
        activeServices.hasServerOverride ||
        widget.pendingConnectLink != null ||
        _pendingConnectLinks.isNotEmpty;
    final rawDemo =
        (!suppressDemoOverride && presets != null && presets.isNotEmpty)
            ? _consumeDemoQueryParam()
            : null;
    final matchedDemo =
        rawDemo != null ? DemoAccount.matchQueryRole(rawDemo, presets!) : null;
    if (matchedDemo != null) {
      clearDemoQueryParam();
    }
    final Future<Session?> hydrateFuture =
        matchedDemo != null
            ? _enterDemoAccount(activeServices, matchedDemo)
            : activeServices.authApi.restoreSession();
    unawaited(
      hydrateFuture
          .then((_) {
            completedSync = true;
            _handleSessionChanged();
            if (mounted && identical(services, activeServices) && _hydrating) {
              setState(() => _hydrating = false);
            }
            _schedulePendingConnectLinkCheck();
          })
          .catchError((Object error, StackTrace stack) {
            completedSync = true;
            activeServices.diagnostics.recordError(
              DiagnosticEvent.appError,
              error,
              stack,
            );
            if (mounted && identical(services, activeServices) && _hydrating) {
              setState(() => _hydrating = false);
            }
            _schedulePendingConnectLinkCheck();
          }),
    );
    if (completedSync) {
      _hydrating = false;
      _schedulePendingConnectLinkCheck();
    }
    unawaited(_checkHealth());
  }

  static bool _isPublicRoute(String? routeName) =>
      routeName != null && AppRoutes.publicRoutes.contains(routeName);

  static bool _isInternalStaffOnlyRoute(String? routeName) =>
      routeName == AppRoutes.schoolOps || routeName == AppRoutes.workflows;

  static bool _isFamilyOrAlumniRole(AyaRole role) =>
      role == AyaRole.guardian ||
      role == AyaRole.student ||
      role == AyaRole.exStudent;

  bool get _shouldAutoShowOnboarding {
    if (kIsWeb) return false;
    final isMobile =
        defaultTargetPlatform == TargetPlatform.android ||
        defaultTargetPlatform == TargetPlatform.iOS;
    if (!isMobile) return false;
    return !(services.serverUrlStore?.readHasSeenOnboarding() ?? true);
  }

  String _resolveInitialRoute() {
    final session = services.authApi.currentSession;
    final requested = _startupRoute;
    if (session == null) {
      if (requested != null && _isPublicRoute(requested)) {
        return requested;
      }
      if (_shouldAutoShowOnboarding) {
        return AppRoutes.onboarding;
      }
      return AppRoutes.signIn;
    }
    final active = session.activeContext;
    if (active.role == AyaRole.guest) {
      if (requested == AppRoutes.guestMicrosite ||
          requested == AppRoutes.settings ||
          requested == AppRoutes.onboarding ||
          (requested == AppRoutes.profile && session.user.userId > 0)) {
        return requested!;
      }
      return AppRoutes.guestExplorer;
    }
    if (active.isJuniorKids) {
      return requested == AppRoutes.juniorKids
          ? AppRoutes.juniorKids
          : AppRoutes.home;
    }
    if (!active.hasSchool) {
      return requested == AppRoutes.profile
          ? AppRoutes.profile
          : AppRoutes.home;
    }
    if (requested != null &&
        requested != AppRoutes.signIn &&
        AppRoutes.deepLinkableAuthenticatedRoutes.contains(requested) &&
        !(_isFamilyOrAlumniRole(active.role) &&
            _isInternalStaffOnlyRoute(requested))) {
      return requested;
    }
    return AppRoutes.home;
  }

  List<Route<dynamic>> _generateInitialRoutes(String initialRouteName) {
    final target =
        AppRoutes.sanitizeRouteName(initialRouteName) ?? _resolveInitialRoute();
    final session = services.authApi.currentSession;

    if (session == null) {
      final signInRoute = _generateRoute(
        const RouteSettings(name: AppRoutes.signIn),
      );
      if (target != AppRoutes.signIn && _isPublicRoute(target)) {
        return [signInRoute, _generateRoute(RouteSettings(name: target))];
      }
      return [signInRoute];
    }

    final active = session.activeContext;
    if (active.role == AyaRole.guest) {
      final explorerRoute = _generateRoute(
        const RouteSettings(name: AppRoutes.guestExplorer),
      );
      if (target == AppRoutes.guestMicrosite ||
          target == AppRoutes.settings ||
          target == AppRoutes.onboarding ||
          (target == AppRoutes.profile && session.user.userId > 0)) {
        return [explorerRoute, _generateRoute(RouteSettings(name: target))];
      }
      return [explorerRoute];
    }

    final homeRoute = _generateRoute(const RouteSettings(name: AppRoutes.home));
    if (active.isJuniorKids) {
      return [homeRoute];
    }
    if (!active.hasSchool) {
      if (target == AppRoutes.profile) {
        return [homeRoute, _generateRoute(RouteSettings(name: target))];
      }
      return [homeRoute];
    }

    if (target != AppRoutes.home &&
        target != AppRoutes.signIn &&
        AppRoutes.deepLinkableAuthenticatedRoutes.contains(target) &&
        !(_isFamilyOrAlumniRole(active.role) &&
            _isInternalStaffOnlyRoute(target))) {
      return [homeRoute, _generateRoute(RouteSettings(name: target))];
    }
    return [homeRoute];
  }

  Route<dynamic> _generateRoute(RouteSettings settings) {
    final session = services.authApi.currentSession;
    final hasSession = session != null;
    final routeName =
        AppRoutes.sanitizeRouteName(settings.name) ?? settings.name;

    if (!hasSession) {
      if (!_isPublicRoute(routeName)) {
        return MaterialPageRoute<void>(
          settings: const RouteSettings(name: AppRoutes.signIn),
          builder: (_) => _signInView(),
        );
      }
    } else {
      final active = session.activeContext;

      // Containment 1: Guest Explorer cannot mount protected ERP routes.
      if (active.role == AyaRole.guest) {
        if (routeName == AppRoutes.guestMicrosite) {
          final guestSchoolId =
              settings.arguments is int ? settings.arguments as int : null;
          return MaterialPageRoute<void>(
            settings: RouteSettings(
              name: AppRoutes.guestMicrosite,
              arguments: settings.arguments,
            ),
            builder:
                (_) => GuestMicrositeView(
                  authApi: services.authApi,
                  opsApi: services.opsApi,
                  micrositeTransitApi: services.micrositeTransitApi,
                  dmsApi: services.dmsApi,
                  filePicker: services.filePicker,
                  fileDownloader: services.fileDownloader,
                  initialGuestSchoolId: guestSchoolId,
                  diagnostics: services.diagnostics,
                ),
          );
        }
        if (routeName == AppRoutes.register) {
          final initialSchoolId =
              settings.arguments is int ? settings.arguments as int : null;
          return MaterialPageRoute<void>(
            settings: RouteSettings(
              name: AppRoutes.register,
              arguments: settings.arguments,
            ),
            builder: (_) => _registrationView(initialSchoolId: initialSchoolId),
          );
        }
        if (routeName == AppRoutes.home) {
          return MaterialPageRoute<void>(
            settings: const RouteSettings(name: AppRoutes.home),
            builder: (_) => _homeView(),
          );
        }
        if (routeName == AppRoutes.settings) {
          return MaterialPageRoute<void>(
            settings: const RouteSettings(name: AppRoutes.settings),
            builder: (_) => _settingsView(),
          );
        }
        if (routeName == AppRoutes.onboarding) {
          return MaterialPageRoute<void>(
            settings: const RouteSettings(name: AppRoutes.onboarding),
            builder: (_) => _onboardingView(),
          );
        }
        if (routeName == AppRoutes.profile && session.user.userId > 0) {
          return MaterialPageRoute<void>(
            settings: const RouteSettings(name: AppRoutes.profile),
            builder: (_) => _selfProfileView(),
          );
        }
        final initialSchoolId =
            settings.arguments is int
                ? settings.arguments as int
                : (_startupRouteInfo?.exploreSchoolId ??
                    _startupRouteInfo?.schoolId);
        return MaterialPageRoute<void>(
          settings: const RouteSettings(name: AppRoutes.guestExplorer),
          builder:
              (_) => GuestExplorerView(
                authApi: services.authApi,
                opsApi: services.opsApi,
                diagnostics: services.diagnostics,
                initialSchoolId: initialSchoolId,
              ),
        );
      }

      // Containment 2: Junior Kids cannot escape AppRoutes.home / AppRoutes.juniorKids.
      if (active.isJuniorKids &&
          routeName != AppRoutes.home &&
          routeName != AppRoutes.juniorKids) {
        return MaterialPageRoute<void>(
          settings: const RouteSettings(name: AppRoutes.home),
          builder: (_) => _homeView(),
        );
      }

      // Containment 3: Users without a selected school cannot bypass HomeShellView's picker.
      if (!active.hasSchool &&
          routeName != AppRoutes.home &&
          routeName != AppRoutes.profile &&
          routeName != AppRoutes.onboarding) {
        return MaterialPageRoute<void>(
          settings: const RouteSettings(name: AppRoutes.home),
          builder: (_) => _homeView(),
        );
      }

      // Containment 4: Authenticated visits to '/' land on HomeShellView so back buttons never hit SignInView.
      if (routeName == AppRoutes.signIn) {
        return MaterialPageRoute<void>(
          settings: const RouteSettings(name: AppRoutes.home),
          builder: (_) => _homeView(),
        );
      }

      // Containment 5: Family & Alumni roles cannot open internal staff-only School Ops or Staff Workflows routes.
      if (_isFamilyOrAlumniRole(active.role) &&
          _isInternalStaffOnlyRoute(routeName)) {
        return MaterialPageRoute<void>(
          settings: const RouteSettings(name: AppRoutes.home),
          builder: (_) => _homeView(),
        );
      }
    }

    final normalizedSettings = RouteSettings(
      name: routeName,
      arguments: settings.arguments,
    );

    switch (routeName) {
      case AppRoutes.signIn:
        return MaterialPageRoute<void>(
          settings: const RouteSettings(name: AppRoutes.signIn),
          builder: (_) => _signInView(),
        );
      case AppRoutes.register:
        final initialSchoolId =
            settings.arguments is int ? settings.arguments as int : null;
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder: (_) => _registrationView(initialSchoolId: initialSchoolId),
        );
      case AppRoutes.guestExplorer:
        final initialSchoolId =
            settings.arguments is int
                ? settings.arguments as int
                : (_startupRouteInfo?.exploreSchoolId ??
                    _startupRouteInfo?.schoolId);
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => GuestExplorerView(
                authApi: services.authApi,
                opsApi: services.opsApi,
                diagnostics: services.diagnostics,
                initialSchoolId: initialSchoolId,
              ),
        );
      case AppRoutes.onboarding:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder: (_) => _onboardingView(),
        );
      case AppRoutes.profile:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder: (_) => _selfProfileView(),
        );
      case AppRoutes.userProfile:
        int? targetSchoolId;
        int? targetPrimeId;
        final args = settings.arguments;
        if (args is UserProfileRouteArgs) {
          targetSchoolId = args.schoolId;
          targetPrimeId = args.primeId;
        } else if (args is Map<String, dynamic>) {
          targetSchoolId = args['schoolId'] as int?;
          targetPrimeId = args['primeId'] as int?;
        }
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => UserProfileView(
                authApi: services.authApi,
                profileApi: services.profileApi,
                schoolId: targetSchoolId,
                primeId: targetPrimeId,
                apiBaseUrl: services.apiBaseUrl,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.home:
        return MaterialPageRoute<void>(
          settings: const RouteSettings(name: AppRoutes.home),
          builder: (_) => _homeView(),
        );
      case AppRoutes.juniorKids:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => JuniorKidsHomeView(
                authApi: services.authApi,
                opsApi: services.opsApi,
                diagnostics: services.diagnostics,
                isBlocked:
                    services.authApi.currentSession?.isUserBlocked == true,
              ),
        );
      case AppRoutes.noticeDetail:
        final noticeId =
            settings.arguments is int ? settings.arguments as int : null;
        if (noticeId == null) {
          return MaterialPageRoute<void>(
            settings: const RouteSettings(name: AppRoutes.home),
            builder: (_) => _homeView(),
          );
        }
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => NoticeDetailView(
                schoolApi: services.schoolApi,
                noticeId: noticeId,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.createNotice:
        return MaterialPageRoute<bool>(
          settings: normalizedSettings,
          builder:
              (_) => NoticeComposerView(
                authApi: services.authApi,
                schoolApi: services.schoolApi,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.dmsDetail:
        final docId =
            settings.arguments is int ? settings.arguments as int : null;
        if (docId == null) {
          return MaterialPageRoute<void>(
            settings: const RouteSettings(name: AppRoutes.home),
            builder: (_) => _homeView(),
          );
        }
        return MaterialPageRoute<bool>(
          settings: normalizedSettings,
          builder:
              (_) => DmsDetailView(
                authApi: services.authApi,
                dmsApi: services.dmsApi,
                filePicker: services.filePicker,
                fileDownloader: services.fileDownloader,
                documentId: docId,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.dashboard:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => DashboardView(
                authApi: services.authApi,
                opsApi: services.opsApi,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.schoolOps:
        final activeRole = services.authApi.currentSession?.activeContext.role;
        if (activeRole == AyaRole.teacher ||
            _isFamilyOrAlumniRole(activeRole ?? AyaRole.unknown)) {
          return MaterialPageRoute<void>(
            settings: const RouteSettings(name: AppRoutes.home),
            builder: (_) => _homeView(),
          );
        }
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => SchoolOpsView(
                authApi: services.authApi,
                opsApi: services.opsApi,
                dmsApi: services.dmsApi,
                filePicker: services.filePicker,
                fileDownloader: services.fileDownloader,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.fees:
        final activeCtx = services.authApi.currentSession?.activeContext;
        final canAccessFees = switch (activeCtx?.role) {
          AyaRole.schoolAdmin ||
          AyaRole.principal ||
          AyaRole.trustee ||
          AyaRole.guardian ||
          AyaRole.mainAdmin => true,
          AyaRole.staff =>
            activeCtx?.staffDepartment == AyaStaffDepartment.accountsFinance,
          _ => false,
        };
        if (!canAccessFees) {
          return MaterialPageRoute<void>(
            settings: const RouteSettings(name: AppRoutes.home),
            builder: (_) => _homeView(),
          );
        }
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => FeesView(
                authApi: services.authApi,
                opsApi: services.opsApi,
                financePayrollApi: services.financePayrollApi,
                mastersApi: services.mastersApi,
                dmsApi: services.dmsApi,
                filePicker: services.filePicker,
                fileDownloader: services.fileDownloader,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.exams:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => ExamsView(
                authApi: services.authApi,
                opsApi: services.opsApi,
                examEvalApi: services.examEvalApi,
                dmsApi: services.dmsApi,
                filePicker: services.filePicker,
                fileDownloader: services.fileDownloader,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.evaluations:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => EvaluationsView(
                authApi: services.authApi,
                opsApi: services.opsApi,
                examEvalApi: services.examEvalApi,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.feedback:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => FeedbackView(
                authApi: services.authApi,
                opsApi: services.opsApi,
                learningEngineApi: services.learningEngineApi,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.learning:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => LearningHubView(
                authApi: services.authApi,
                opsApi: services.opsApi,
                learningEngineApi: services.learningEngineApi,
                dmsApi: services.dmsApi,
                filePicker: services.filePicker,
                fileDownloader: services.fileDownloader,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.workflows:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => WorkflowsView(
                authApi: services.authApi,
                workflowsHiringApi: services.workflowsHiringApi,
                dmsApi: services.dmsApi,
                filePicker: services.filePicker,
                fileDownloader: services.fileDownloader,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.vacancies:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => VacanciesView(
                authApi: services.authApi,
                workflowsHiringApi: services.workflowsHiringApi,
                dmsApi: services.dmsApi,
                filePicker: services.filePicker,
                fileDownloader: services.fileDownloader,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.alumni:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => AlumniView(
                authApi: services.authApi,
                workflowsHiringApi: services.workflowsHiringApi,
                dmsApi: services.dmsApi,
                filePicker: services.filePicker,
                fileDownloader: services.fileDownloader,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.messages:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => MessagesView(
                authApi: services.authApi,
                socialMessagingApi: services.socialMessagingApi,
                dmsApi: services.dmsApi,
                filePicker: services.filePicker,
                fileDownloader: services.fileDownloader,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.campusSocial:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => CampusSocialView(
                authApi: services.authApi,
                socialMessagingApi: services.socialMessagingApi,
                dmsApi: services.dmsApi,
                filePicker: services.filePicker,
                fileDownloader: services.fileDownloader,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.guestMicrosite:
        final guestSchoolId =
            settings.arguments is int ? settings.arguments as int : null;
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => GuestMicrositeView(
                authApi: services.authApi,
                opsApi: services.opsApi,
                micrositeTransitApi: services.micrositeTransitApi,
                dmsApi: services.dmsApi,
                filePicker: services.filePicker,
                fileDownloader: services.fileDownloader,
                initialGuestSchoolId: guestSchoolId,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.transitMap:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => TransitMapView(
                authApi: services.authApi,
                opsApi: services.opsApi,
                micrositeTransitApi: services.micrositeTransitApi,
                dmsApi: services.dmsApi,
                filePicker: services.filePicker,
                fileDownloader: services.fileDownloader,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.leaveRequests:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder: (_) => LeaveRequestsView(authApi: services.authApi),
        );
      case AppRoutes.campusOps:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder:
              (_) => CampusOpsView(
                authApi: services.authApi,
                opsApi: services.opsApi,
                micrositeTransitApi: services.micrositeTransitApi,
                mastersApi: services.mastersApi,
                dmsApi: services.dmsApi,
                filePicker: services.filePicker,
                fileDownloader: services.fileDownloader,
                diagnostics: services.diagnostics,
              ),
        );
      case AppRoutes.settings:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder: (_) => _settingsView(),
        );
      case AppRoutes.workspace:
        return MaterialPageRoute<void>(
          settings: normalizedSettings,
          builder: (_) => WorkspaceHubView(authApi: services.authApi),
        );
      default:
        return MaterialPageRoute<void>(
          settings: RouteSettings(
            name: hasSession ? AppRoutes.home : AppRoutes.signIn,
          ),
          builder: (_) => hasSession ? _homeView() : _signInView(),
        );
    }
  }

  @override
  Widget build(BuildContext context) {
    final configError = services.configurationError;
    if (configError != null) {
      if (_pendingConnectLinks.isNotEmpty && !_connectSheetOpen) {
        _schedulePendingConnectLinkCheck();
      }
      return MaterialApp(
        key: const ValueKey('config-error-app'),
        navigatorKey: _navigatorKey,
        title: 'Aya',
        debugShowCheckedModeBanner: false,
        theme: AppTheme.light,
        darkTheme: AppTheme.dark,
        home: ConfigurationErrorView(message: configError),
      );
    }

    if (_hydrating) {
      return MaterialApp(
        key: const ValueKey('hydrating-app'),
        title: 'Aya',
        debugShowCheckedModeBanner: false,
        theme: AppTheme.light,
        darkTheme: AppTheme.dark,
        home: Scaffold(
          appBar: AppBar(title: const Text('Aya')),
          body: const Padding(
            padding: EdgeInsets.all(24),
            child: AppSkeletonList(label: 'Checking your session'),
          ),
        ),
      );
    }

    if (_pendingConnectLinks.isNotEmpty && !_connectSheetOpen) {
      _schedulePendingConnectLinkCheck();
    }

    return ListenableBuilder(
      listenable: Listenable.merge([
        services.authApi.sessionListenable,
        services.themeModeNotifier,
        services.systemStatus,
      ]),
      builder: (context, _) {
        final activeRoleTheme =
            services.authApi.currentSession?.activeContext.roleThemeId ??
            AyaRoleThemeId.teacher;

        return MaterialApp(
          key: ValueKey('ready-app-$_appInstanceEpoch'),
          navigatorKey: _navigatorKey,
          title: 'Aya',
          debugShowCheckedModeBanner: false,
          themeMode: services.themeModeNotifier.value,
          themeAnimationDuration: AyaMotion.durationOf(
            context,
            AyaMotion.context,
          ),
          themeAnimationCurve: AyaMotion.easeOut,
          theme: AppTheme.lightFor(role: activeRoleTheme),
          darkTheme: AppTheme.darkFor(role: activeRoleTheme),
          builder:
              (context, child) => _SystemGuardHost(
                status: services.systemStatus,
                onRetryHealth: () => unawaited(_checkHealth()),
                child: child,
              ),
          initialRoute: _resolveInitialRoute(),
          onGenerateInitialRoutes: _generateInitialRoutes,
          onGenerateRoute: _generateRoute,
        );
      },
    );
  }

  Future<void> _switchServerUrl(
    String? nextServerUrl, {
    bool allowInsecureLan = false,
    String? pairingToken,
  }) async {
    final rebuild = services.rebuildForServerUrl;
    if (rebuild == null) return;
    final normalized =
        nextServerUrl == null
            ? null
            : AppConfig.normalizeBaseUrl(nextServerUrl);
    if (normalized != null &&
        normalized.isNotEmpty &&
        !AppConfig.isValidBaseUrl(
          normalized,
          allowInsecureLan: allowInsecureLan,
        )) {
      return;
    }
    final target =
        (normalized == null || normalized.isEmpty) ? null : normalized;

    final oldServices = services;
    final oldAuth = oldServices.authApi;
    final hadSession = oldAuth.currentSession != null;

    oldServices.systemStatus.clearSessionExpired();
    if (oldAuth is HttpAuthApi) {
      oldAuth.clearCachedSession();
    }

    if (hadSession || oldAuth is! HttpAuthApi) {
      try {
        await oldAuth.signOut().timeout(const Duration(seconds: 2));
      } catch (_) {
        // Switching servers proceeds even if the previous host hangs or fails.
      }
    }
    if (oldAuth is HttpAuthApi) {
      try {
        await oldAuth.clearLocalSession();
      } catch (_) {
        // Ignore storage errors during server tear-down.
      }
    }

    PaintingBinding.instance.imageCache.clear();
    PaintingBinding.instance.imageCache.clearLiveImages();
    _startupRoute = null;
    _startupRouteInfo = null;
    _pairingError = null;

    final effectiveAllowInsecureLan = target == null ? false : allowInsecureLan;
    oldServices.serverUrlStore?.writeAllowInsecureLan(
      effectiveAllowInsecureLan,
    );
    oldServices.serverUrlStore?.writeServerUrl(target);
    if (!mounted) return;

    final nextServices = rebuild(
      target,
      allowInsecureLan: effectiveAllowInsecureLan,
    );
    oldServices.sessionExpiredListenable?.removeListener(_handleSessionExpired);
    oldServices.authApi.sessionListenable.removeListener(_handleSessionChanged);

    final cleanPairToken = pairingToken?.trim() ?? '';
    setState(() {
      services = nextServices;
      _ownsCurrentServices = true;
      _hydrating = true;
      _appInstanceEpoch += 1;
      _navigatorKey = GlobalKey<NavigatorState>();
      services.sessionExpiredListenable?.addListener(_handleSessionExpired);
      services.authApi.sessionListenable.addListener(_handleSessionChanged);
      _handleSessionChanged();
    });

    oldServices.dispose();

    if (cleanPairToken.isNotEmpty) {
      await _completePairingExchange(nextServices, cleanPairToken);
    } else {
      _hydrate();
    }
  }

  Future<void> _completePairingExchange(
    AppServices activeServices,
    String pairingToken,
  ) async {
    try {
      await activeServices.authApi.exchangePairingToken(
        pairingToken: pairingToken,
      );
      _handleSessionChanged();
      if (mounted && identical(services, activeServices)) {
        setState(() {
          _pairingError = null;
          _hydrating = false;
        });
        _schedulePendingConnectLinkCheck();
      }
    } catch (error, stack) {
      activeServices.diagnostics.recordError(
        DiagnosticEvent.authSignInFailed,
        error,
        stack,
      );
      final message = _formatPairingError(error);
      if (mounted && identical(services, activeServices)) {
        setState(() {
          _pairingError = message;
          _hydrating = false;
        });
        _schedulePendingConnectLinkCheck();
      }
    }
    unawaited(_checkHealth());
  }

  static String _formatPairingError(Object error) {
    if (error is AuthFailure) {
      final msg = error.message?.trim();
      if (msg != null && msg.isNotEmpty) {
        return msg;
      }
    }
    return 'This sign-in link has expired, was already used, or could not be verified. Sign in with your password instead.';
  }

  Future<void> _launchDemoFromEntry(String roleKey) async {
    final presets = services.demoAccounts;
    if (presets == null || presets.isEmpty) return;
    final match = DemoAccount.matchQueryRole(roleKey, presets) ?? presets.first;
    services.serverUrlStore?.writeHasSeenOnboarding(true);
    try {
      await services.authApi.signIn(
        identifier: match.identifier,
        password: match.password,
      );
      unawaited(
        _navigatorKey.currentState?.pushNamedAndRemoveUntil(
          AppRoutes.home,
          (_) => false,
        ),
      );
    } catch (error, stack) {
      services.diagnostics.recordError(
        DiagnosticEvent.authSignInFailed,
        error,
        stack,
      );
    }
  }

  Future<void> _scanQrFromEntry(BuildContext context) async {
    final scanner = _effectiveOnScanQr;
    if (scanner == null || services.rebuildForServerUrl == null) return;
    final raw = await scanner(context);
    if (!mounted || raw == null || raw.trim().isEmpty) return;
    final payload = ConnectLinkPayload.tryParse(raw);
    if (payload != null) {
      services.serverUrlStore?.writeHasSeenOnboarding(true);
      _enqueueConnectLink(payload);
    }
  }

  Widget _onboardingView() {
    final hasDemo =
        services.demoAccounts != null && services.demoAccounts!.isNotEmpty;
    final canScanQr =
        _effectiveOnScanQr != null && services.rebuildForServerUrl != null;
    return OnboardingCarouselView(
      isDemoAvailable: hasDemo,
      onFinished: () {
        services.serverUrlStore?.writeHasSeenOnboarding(true);
        final nav = _navigatorKey.currentState;
        if (nav == null) return;
        if (nav.canPop()) {
          nav.pop();
        } else {
          unawaited(
            nav.pushNamedAndRemoveUntil(AppRoutes.signIn, (_) => false),
          );
        }
      },
      onTryDemoRole: hasDemo ? _launchDemoFromEntry : null,
      onScanQr: canScanQr ? _scanQrFromEntry : null,
      onRegister: () {
        services.serverUrlStore?.writeHasSeenOnboarding(true);
        unawaited(_navigatorKey.currentState?.pushNamed(AppRoutes.register));
      },
    );
  }

  Widget _registrationView({int? initialSchoolId}) {
    final hasDemo =
        services.demoAccounts != null && services.demoAccounts!.isNotEmpty;
    final canScanQr =
        _effectiveOnScanQr != null && services.rebuildForServerUrl != null;
    return RegistrationFlowView(
      authApi: services.authApi,
      opsApi: services.opsApi,
      initialSchoolId: initialSchoolId,
      diagnostics: services.diagnostics,
      onScanQr: canScanQr ? _scanQrFromEntry : null,
      onExploreDemo: hasDemo ? () => _launchDemoFromEntry('teacher') : null,
    );
  }

  Widget _signInView() => SignInView(
    authApi: services.authApi,
    demoAccounts: services.demoAccounts,
    isDemoShowcase: services.isDemoShowcase,
    currentServerUrl: services.apiBaseUrl,
    hasServerOverride: services.hasServerOverride,
    allowInsecureLan: services.allowInsecureLan,
    serverProbe: services.serverProbe,
    onChangeServerUrl:
        services.rebuildForServerUrl == null ? null : _switchServerUrl,
    onScanQr: _effectiveOnScanQr,
    initialError: _pairingError,
    diagnostics: services.diagnostics,
  );

  Widget _settingsView() => SettingsView(
    authApi: services.authApi,
    opsApi: services.opsApi,
    financePayrollApi: services.financePayrollApi,
    mastersApi: services.mastersApi,
    dmsApi: services.dmsApi,
    filePicker: services.filePicker,
    fileDownloader: services.fileDownloader,
    themeModeNotifier: services.themeModeNotifier,
    currentServerUrl: services.apiBaseUrl,
    hasServerOverride: services.hasServerOverride,
    allowInsecureLan: services.allowInsecureLan,
    serverProbe: services.serverProbe,
    onChangeServerUrl:
        services.rebuildForServerUrl == null ? null : _switchServerUrl,
    onScanQr: _effectiveOnScanQr,
    onOpenConnectQr: _settingsOpenConnectQr,
    diagnostics: services.diagnostics,
  );

  Widget _selfProfileView() => SelfProfileView(
    authApi: services.authApi,
    profileApi: services.profileApi,
    filePicker: services.filePicker,
    apiBaseUrl: services.apiBaseUrl,
    diagnostics: services.diagnostics,
  );

  Widget _homeView() => HomeShellView(
    authApi: services.authApi,
    schoolApi: services.schoolApi,
    opsApi: services.opsApi,
    dmsApi: services.dmsApi,
    learningEngineApi: services.learningEngineApi,
    financePayrollApi: services.financePayrollApi,
    mastersApi: services.mastersApi,
    filePicker: services.filePicker,
    fileDownloader: services.fileDownloader,
    themeModeNotifier: services.themeModeNotifier,
    currentServerUrl: services.apiBaseUrl,
    hasServerOverride: services.hasServerOverride,
    allowInsecureLan: services.allowInsecureLan,
    serverProbe: services.serverProbe,
    onChangeServerUrl:
        services.rebuildForServerUrl == null ? null : _switchServerUrl,
    onScanQr: _effectiveOnScanQr,
    onOpenConnectQr: _settingsOpenConnectQr,
    isDemoShowcase: services.isDemoShowcase,
    diagnostics: services.diagnostics,
  );
}

class _SystemGuardHost extends StatelessWidget {
  const _SystemGuardHost({
    required this.status,
    required this.onRetryHealth,
    required this.child,
  });

  final AyaSystemStatusNotifier status;
  final VoidCallback onRetryHealth;
  final Widget? child;

  @override
  Widget build(BuildContext context) {
    final baseChild = child ?? const SizedBox.shrink();
    if (status.isMaintenance) {
      final retrySec = status.maintenanceRetryAfterSeconds;
      final etaNote =
          retrySec != null && retrySec > 0
              ? '\nEstimated recovery in ~${(retrySec / 60).ceil()} min.'
              : '';
      return Stack(
        children: [
          baseChild,
          Positioned.fill(
            child: Scaffold(
              body: AyaSystemGuardCard(
                kind: AyaSystemGuardKind.maintenance,
                title: 'Scheduled maintenance',
                message:
                    '${status.maintenanceMessage ?? 'Aya is undergoing brief scheduled maintenance.'}$etaNote',
                primaryLabel: 'Retry',
                onPrimary: onRetryHealth,
              ),
            ),
          ),
        ],
      );
    }

    if (status.isUpdateRequired) {
      return Stack(
        children: [
          baseChild,
          Positioned.fill(
            child: Scaffold(
              body: AyaSystemGuardCard(
                kind: AyaSystemGuardKind.updateRequired,
                title: 'Update required',
                message:
                    'A newer version of Aya (build ${status.minAppVersion}) is required to continue safely.',
                primaryLabel: 'Check again',
                onPrimary: onRetryHealth,
              ),
            ),
          ),
        ],
      );
    }

    if (!status.isOffline && !status.isUpdateOptional) {
      return baseChild;
    }

    return Column(
      children: [
        if (status.isOffline)
          SafeArea(
            bottom: false,
            child: AyaOfflineBanner(onRetry: onRetryHealth),
          ),
        if (status.isUpdateOptional)
          SafeArea(
            top: !status.isOffline,
            bottom: false,
            child: AyaUpdateBanner(
              onUpdate: onRetryHealth,
              onDismiss: status.dismissOptionalUpdate,
            ),
          ),
        Expanded(child: baseChild),
      ],
    );
  }
}

class _ReauthSheetBody extends StatefulWidget {
  const _ReauthSheetBody({
    required this.initialIdentifier,
    required this.authApi,
    required this.systemStatus,
    required this.onSignedIn,
    required this.onSignOut,
  });

  final String initialIdentifier;
  final AuthApi authApi;
  final AyaSystemStatusNotifier systemStatus;
  final VoidCallback onSignedIn;
  final Future<void> Function() onSignOut;

  @override
  State<_ReauthSheetBody> createState() => _ReauthSheetBodyState();
}

class _ReauthSheetBodyState extends State<_ReauthSheetBody> {
  late final TextEditingController _identifierController =
      TextEditingController(text: widget.initialIdentifier);
  final TextEditingController _passwordController = TextEditingController();
  bool _obscurePassword = true;
  bool _submitting = false;
  String? _error;

  @override
  void dispose() {
    _identifierController.dispose();
    _passwordController.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    final identifier = _identifierController.text.trim();
    final password = _passwordController.text;
    if (identifier.isEmpty || password.isEmpty) {
      setState(() => _error = 'Enter your email or phone and password.');
      return;
    }
    setState(() {
      _submitting = true;
      _error = null;
    });
    try {
      await widget.authApi.signIn(identifier: identifier, password: password);
      widget.systemStatus.clearSessionExpired();
      if (mounted) widget.onSignedIn();
    } catch (error) {
      if (!mounted) return;
      setState(() {
        _submitting = false;
        _error = error.toString();
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        if (_error != null) ...[
          DecoratedBox(
            decoration: BoxDecoration(
              color: scheme.errorContainer,
              borderRadius: BorderRadius.circular(12),
            ),
            child: Padding(
              padding: const EdgeInsets.all(12),
              child: Text(
                _error!,
                style: Theme.of(
                  context,
                ).textTheme.bodySmall?.copyWith(color: scheme.onErrorContainer),
              ),
            ),
          ),
          const SizedBox(height: 12),
        ],
        TextField(
          controller: _identifierController,
          enabled: !_submitting,
          decoration: const InputDecoration(
            labelText: 'Email or phone',
            prefixIcon: Icon(Icons.person_outline_rounded),
          ),
        ),
        const SizedBox(height: 12),
        TextField(
          controller: _passwordController,
          enabled: !_submitting,
          obscureText: _obscurePassword,
          onSubmitted: (_) => unawaited(_submit()),
          decoration: InputDecoration(
            labelText: 'Password',
            prefixIcon: const Icon(Icons.lock_outline_rounded),
            suffixIcon: IconButton(
              onPressed:
                  () => setState(() => _obscurePassword = !_obscurePassword),
              tooltip: _obscurePassword ? 'Show password' : 'Hide password',
              icon: Icon(
                _obscurePassword
                    ? Icons.visibility_outlined
                    : Icons.visibility_off_outlined,
              ),
            ),
          ),
        ),
        const SizedBox(height: 20),
        Row(
          children: [
            TextButton(
              onPressed:
                  _submitting ? null : () => unawaited(widget.onSignOut()),
              child: const Text('Sign out'),
            ),
            const Spacer(),
            FilledButton(
              onPressed: _submitting ? null : () => unawaited(_submit()),
              child: Text(_submitting ? 'Signing in...' : 'Sign in'),
            ),
          ],
        ),
      ],
    );
  }
}
