import 'dart:async';
import 'dart:collection';
import 'dart:convert';
import 'dart:math';

import 'package:http/http.dart' as http;

import 'diagnostics.dart';

/// Parsed Sentry DSN components for the Store API endpoint.
final class ParsedSentryDsn {
  const ParsedSentryDsn({
    required this.scheme,
    required this.host,
    required this.publicKey,
    required this.projectId,
    this.port,
    this.prefix = '',
  });

  final String scheme;
  final String host;
  final int? port;
  final String publicKey;
  final String projectId;
  final String prefix;

  Uri get storeUri => Uri(
    scheme: scheme,
    host: host,
    port: port,
    path: '$prefix/api/$projectId/store/',
  );

  static ParsedSentryDsn? tryParse(String raw) {
    final trimmed = raw.trim();
    if (trimmed.isEmpty) return null;
    final uri = Uri.tryParse(trimmed);
    if (uri == null ||
        (uri.scheme != 'http' && uri.scheme != 'https') ||
        uri.host.isEmpty) {
      return null;
    }
    final userInfo = uri.userInfo.split(':');
    final publicKey = userInfo.isNotEmpty ? userInfo.first.trim() : '';
    if (publicKey.isEmpty) return null;

    final segments = uri.pathSegments.where((s) => s.isNotEmpty).toList();
    if (segments.isEmpty) return null;
    final projectId = segments.removeLast();
    if (!RegExp(r'^\d+$').hasMatch(projectId)) return null;

    final prefix = segments.isEmpty ? '' : '/${segments.join('/')}';
    return ParsedSentryDsn(
      scheme: uri.scheme,
      host: uri.host,
      port: uri.hasPort ? uri.port : null,
      publicKey: publicKey,
      projectId: projectId,
      prefix: prefix,
    );
  }
}

/// Zero-dependency Sentry Store API adapter implementing [Diagnostics].
///
/// Records only privacy-safe [DiagnosticEvent] breadcrumbs and scrubs emails
/// and phone numbers from exception messages. Never throws on network errors.
final class SentryDiagnostics implements Diagnostics {
  SentryDiagnostics({
    required ParsedSentryDsn dsn,
    this.environment = 'production',
    this.release = '1.0.0',
    http.Client? client,
    this.maxBreadcrumbs = 30,
  }) : _dsn = dsn,
       _client = client ?? http.Client();

  final ParsedSentryDsn _dsn;
  final String environment;
  final String release;
  final http.Client _client;
  final int maxBreadcrumbs;
  final Queue<Map<String, String>> _breadcrumbs = Queue<Map<String, String>>();
  final Random _random = Random();

  static SentryDiagnostics? fromDsn(
    String rawDsn, {
    String environment = 'production',
    String release = '1.0.0',
    http.Client? client,
  }) {
    final parsed = ParsedSentryDsn.tryParse(rawDsn);
    if (parsed == null) return null;
    return SentryDiagnostics(
      dsn: parsed,
      environment: environment,
      release: release,
      client: client,
    );
  }

  List<Map<String, String>> get breadcrumbs =>
      List<Map<String, String>>.unmodifiable(_breadcrumbs);

  @override
  void record(DiagnosticEvent event) {
    _addBreadcrumb(event);
  }

  @override
  void recordError(DiagnosticEvent event, Object error, StackTrace stackTrace) {
    _addBreadcrumb(event);
    unawaited(sendError(event, error, stackTrace));
  }

  Future<bool> sendError(
    DiagnosticEvent event,
    Object error,
    StackTrace stackTrace,
  ) async {
    try {
      final payload = <String, Object?>{
        'event_id': _randomHex32(),
        'timestamp': DateTime.now().toUtc().toIso8601String(),
        'platform': 'other',
        'level': 'error',
        'environment': environment,
        'release': release,
        'tags': <String, String>{'aya_event': event.name},
        'breadcrumbs': <String, Object?>{
          'values': _breadcrumbs.toList(growable: false),
        },
        'exception': <String, Object?>{
          'values': <Map<String, String>>[
            <String, String>{
              'type': error.runtimeType.toString(),
              'value': scrubMessage(error.toString()),
            },
          ],
        },
      };

      final response = await _client
          .post(
            _dsn.storeUri,
            headers: <String, String>{
              'Content-Type': 'application/json',
              'X-Sentry-Auth':
                  'Sentry sentry_version=7, sentry_client=aya-flutter/1.0, sentry_key=${_dsn.publicKey}',
            },
            body: jsonEncode(payload),
          )
          .timeout(const Duration(seconds: 2));

      return response.statusCode >= 200 && response.statusCode < 300;
    } catch (_) {
      return false;
    }
  }

  void _addBreadcrumb(DiagnosticEvent event) {
    if (_breadcrumbs.length >= maxBreadcrumbs) {
      _breadcrumbs.removeFirst();
    }
    _breadcrumbs.add(<String, String>{
      'timestamp': DateTime.now().toUtc().toIso8601String(),
      'category': 'aya.event',
      'message': event.name,
      'level': event == DiagnosticEvent.appError ? 'error' : 'info',
    });
  }

  String _randomHex32() {
    final buf = StringBuffer();
    for (var i = 0; i < 32; i++) {
      buf.write(_random.nextInt(16).toRadixString(16));
    }
    return buf.toString();
  }

  static String scrubMessage(String message) {
    var scrubbed = message.replaceAll(
      RegExp(r'[A-Z0-9._%+\-]+@[A-Z0-9.\-]+\.[A-Z]{2,}', caseSensitive: false),
      '[redacted-email]',
    );
    scrubbed = scrubbed.replaceAll(
      RegExp(r'\b(?:\+?\d[\d\-\s]{8,14}\d)\b'),
      '[redacted-phone]',
    );
    if (scrubbed.length > 500) {
      scrubbed = scrubbed.substring(0, 500);
    }
    return scrubbed;
  }
}
