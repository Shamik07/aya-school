import 'dart:async';
import 'dart:convert';

import 'package:http/http.dart' as http;

import 'app_config.dart';

enum ServerProbeFailureKind {
  invalidUrl,
  httpsRequired,
  publicHttpRejected,
  corsOrNetworkError,
  incompatibleServer,
  maintenance,
}

final class ServerProbeResult {
  const ServerProbeResult({
    required this.serverUrl,
    required this.service,
    this.apiProtocolVersion = 1,
    this.serverName = 'Aya School Server',
    this.schoolDisplayName,
    this.pairingEnabled = false,
    this.oidcEnabled = false,
    this.pushEnabled = false,
  });

  final String serverUrl;
  final String service;
  final int apiProtocolVersion;
  final String serverName;
  final String? schoolDisplayName;
  final bool pairingEnabled;
  final bool oidcEnabled;
  final bool pushEnabled;
}

final class ServerProbeOutcome {
  const ServerProbeOutcome.success(this.result)
    : failureKind = null,
      errorMessage = null;

  const ServerProbeOutcome.failure({
    required this.failureKind,
    required this.errorMessage,
  }) : result = null;

  final ServerProbeResult? result;
  final ServerProbeFailureKind? failureKind;
  final String? errorMessage;

  bool get isSuccess => result != null && failureKind == null;
}

/// Pure-Dart pre-connect server verifier calling unauthenticated `GET /api/v1/health`.
final class ServerProbe {
  ServerProbe({
    http.Client? httpClient,
    this.timeout = const Duration(seconds: 8),
  }) : _httpClient = httpClient;

  final http.Client? _httpClient;
  final Duration timeout;

  Future<ServerProbeOutcome> probe(
    String rawUrl, {
    bool allowInsecureLan = false,
  }) async {
    final validation = AppConfig.inspectBaseUrl(
      rawUrl,
      allowInsecureLan: allowInsecureLan,
    );
    if (!validation.isValid) {
      final kind = switch (validation.failure!) {
        BaseUrlValidationFailure.empty || BaseUrlValidationFailure.invalidUrl =>
          ServerProbeFailureKind.invalidUrl,
        BaseUrlValidationFailure.httpsRequired =>
          ServerProbeFailureKind.httpsRequired,
        BaseUrlValidationFailure.publicHttpRejected =>
          ServerProbeFailureKind.publicHttpRejected,
      };
      return ServerProbeOutcome.failure(
        failureKind: kind,
        errorMessage: validation.errorMessage ?? 'Invalid server URL.',
      );
    }

    final normalizedUrl = validation.normalizedUrl;
    final healthUri = AppConfig.buildApiUri(normalizedUrl, '/api/v1/health');
    final ownsClient = _httpClient == null;
    final client = _httpClient ?? http.Client();

    late final http.Response response;
    try {
      response = await client
          .get(
            healthUri,
            headers: const <String, String>{'accept': 'application/json'},
          )
          .timeout(timeout);
    } on TimeoutException {
      return const ServerProbeOutcome.failure(
        failureKind: ServerProbeFailureKind.corsOrNetworkError,
        errorMessage:
            'Timed out connecting to server health endpoint. Check the URL, network connectivity, or CORS settings.',
      );
    } catch (_) {
      return const ServerProbeOutcome.failure(
        failureKind: ServerProbeFailureKind.corsOrNetworkError,
        errorMessage:
            'Could not reach server. Check the URL, HTTPS certificate, network connectivity, or CORS settings.',
      );
    } finally {
      if (ownsClient) {
        client.close();
      }
    }

    final payload = _tryDecodeJsonMap(response.body);

    // Check 503 system_maintenance before inspecting service identity.
    if (response.statusCode == 503 &&
        _isMaintenanceResponse(response, payload)) {
      final errObj = payload?['error'];
      final errMsg =
          errObj is Map<String, dynamic>
              ? (errObj['message'] as String?)?.trim()
              : null;
      final topMsg = (payload?['message'] as String?)?.trim();
      final message =
          (errMsg != null && errMsg.isNotEmpty)
              ? errMsg
              : ((topMsg != null && topMsg.isNotEmpty)
                  ? topMsg
                  : 'This server is undergoing scheduled maintenance. Please retry shortly.');
      return ServerProbeOutcome.failure(
        failureKind: ServerProbeFailureKind.maintenance,
        errorMessage: message,
      );
    }

    if (response.statusCode != 200 || payload == null) {
      return ServerProbeOutcome.failure(
        failureKind: ServerProbeFailureKind.incompatibleServer,
        errorMessage:
            'Server returned HTTP ${response.statusCode} instead of a valid Aya health response.',
      );
    }

    final status = (payload['status'] as String?)?.trim().toLowerCase() ?? '';
    final service = (payload['service'] as String?)?.trim() ?? '';
    if (status != 'ok' || !service.toLowerCase().startsWith('aya')) {
      return const ServerProbeOutcome.failure(
        failureKind: ServerProbeFailureKind.incompatibleServer,
        errorMessage:
            'This URL does not appear to be a compatible Aya School server.',
      );
    }

    final rawProtocolVersion = payload['api_protocol_version'];
    final protocolVersion =
        rawProtocolVersion == null ? 1 : _readIntOrNull(rawProtocolVersion);
    if (protocolVersion == null || protocolVersion != 1) {
      return const ServerProbeOutcome.failure(
        failureKind: ServerProbeFailureKind.incompatibleServer,
        errorMessage:
            'This Aya server uses an unsupported API protocol version.',
      );
    }

    final rawServerName = (payload['server_name'] as String?)?.trim() ?? '';
    final rawSchoolName =
        (payload['school_display_name'] as String?)?.trim() ?? '';

    return ServerProbeOutcome.success(
      ServerProbeResult(
        serverUrl: normalizedUrl,
        service: service,
        apiProtocolVersion: protocolVersion,
        serverName:
            rawServerName.isNotEmpty ? rawServerName : 'Aya School Server',
        schoolDisplayName: rawSchoolName.isNotEmpty ? rawSchoolName : null,
        pairingEnabled: payload['pairing_enabled'] == true,
        oidcEnabled: payload['oidc_enabled'] == true,
        pushEnabled: payload['push_enabled'] == true,
      ),
    );
  }

  static bool _isMaintenanceResponse(
    http.Response response,
    Map<String, dynamic>? payload,
  ) {
    for (final entry in response.headers.entries) {
      if (entry.key.toLowerCase() == 'x-aya-maintenance' &&
          entry.value.trim().toLowerCase() == 'true') {
        return true;
      }
    }
    if (payload == null) return false;
    if (payload['maintenance'] == true) return true;
    final err = payload['error'];
    if (err is Map<String, dynamic>) {
      if (err['code'] == 'system_maintenance') return true;
      final details = err['details'];
      if (details is Map<String, dynamic> && details['maintenance'] == true) {
        return true;
      }
    }
    return false;
  }

  static Map<String, dynamic>? _tryDecodeJsonMap(String body) {
    if (body.trim().isEmpty) return null;
    try {
      final decoded = jsonDecode(body);
      return decoded is Map<String, dynamic> ? decoded : null;
    } catch (_) {
      return null;
    }
  }

  static int? _readIntOrNull(Object? raw) {
    if (raw is int) return raw;
    if (raw is num) return raw.toInt();
    if (raw is String) return int.tryParse(raw.trim());
    return null;
  }
}
