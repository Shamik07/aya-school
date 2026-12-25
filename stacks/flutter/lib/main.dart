import 'dart:async';

import 'package:app_links/app_links.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';

import 'app/app.dart';
import 'core/config/app_config.dart';
import 'core/config/server_url_store.dart';
import 'core/diagnostics/diagnostics.dart';
import 'core/diagnostics/sentry_diagnostics.dart';
import 'features/auth/qr_scanner_sheet.dart';
import 'features/settings/connect_qr_sheet.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  final serverUrlStore = createPlatformServerUrlStore();
  await serverUrlStore.init();
  final savedServerUrl = serverUrlStore.readServerUrl();
  final allowInsecureLan = serverUrlStore.readAllowInsecureLan();

  final config = AppConfig.fromEnvironment(
    overrideBaseUrl: savedServerUrl,
    browserOrigin: readBrowserOrigin(),
    allowInsecureLan: allowInsecureLan,
  );
  final diagnostics =
      SentryDiagnostics.fromDsn(
        config.sentryDsn,
        environment: kReleaseMode ? 'production' : 'development',
      ) ??
      (kDebugMode ? const LocalDiagnostics() : const NoopDiagnostics());

  FlutterError.onError = (details) {
    diagnostics.recordError(
      DiagnosticEvent.appError,
      details.exception,
      details.stack ?? StackTrace.current,
    );
    FlutterError.presentError(details);
  };
  PlatformDispatcher.instance.onError = (error, stack) {
    diagnostics.recordError(DiagnosticEvent.appError, error, stack);
    return false;
  };

  ConnectLinkPayload? pendingConnectLink;
  Stream<ConnectLinkPayload>? connectLinkStream;
  if (kIsWeb) {
    pendingConnectLink = await consumeInitialConnectLink();
  } else {
    final appLinks = AppLinks();
    try {
      final initialUri = await appLinks.getInitialLink();
      if (initialUri != null) {
        pendingConnectLink = ConnectLinkPayload.tryParse(initialUri.toString());
      }
    } catch (_) {
      // Deep links may be unsupported on some platforms or unit contexts.
    }
    connectLinkStream =
        appLinks.uriLinkStream
            .handleError((Object _) {})
            .map((uri) => ConnectLinkPayload.tryParse(uri.toString()))
            .where((payload) => payload != null)
            .cast<ConnectLinkPayload>();
  }

  final services = AppServices.fromConfig(
    config,
    diagnostics: diagnostics,
    serverUrlStore: serverUrlStore,
    onScanQr: QrScannerSheet.show,
    onOpenConnectQr:
        (ctx, svc) => ConnectQrSheet.show(
          ctx,
          authApi: svc.authApi,
          opsApi: svc.opsApi,
          currentServerUrl: svc.apiBaseUrl,
        ),
  );

  runApp(
    AyaApp(
      services: services,
      pendingConnectLink: pendingConnectLink,
      connectLinkStream: connectLinkStream,
    ),
  );
}
