import 'package:flutter/foundation.dart';

const String _rawApiBaseUrl = String.fromEnvironment('AYA_API_BASE_URL');
const bool _sameOriginFlag = bool.fromEnvironment(
  'AYA_SAME_ORIGIN',
  defaultValue: false,
);
const bool _useMockFlag = bool.fromEnvironment('AYA_USE_MOCK');
const bool _demoShowcaseFlag = bool.fromEnvironment(
  'AYA_DEMO_SHOWCASE',
  defaultValue: false,
);
const String _rawSentryDsn = String.fromEnvironment('SENTRY_DSN');

enum BaseUrlValidationFailure {
  empty,
  invalidUrl,
  httpsRequired,
  publicHttpRejected,
}

final class BaseUrlValidationResult {
  const BaseUrlValidationResult.valid(this.normalizedUrl)
    : failure = null,
      errorMessage = null;

  const BaseUrlValidationResult.invalid({
    required this.failure,
    required this.errorMessage,
  }) : normalizedUrl = '';

  final String normalizedUrl;
  final BaseUrlValidationFailure? failure;
  final String? errorMessage;

  bool get isValid => failure == null;
}

/// Runtime configuration resolved from compile-time `--dart-define` flags
/// plus an optional user-selected school server URL override.
final class AppConfig {
  const AppConfig._({
    required this.apiBaseUrl,
    required this.useMock,
    required this.isReleaseMode,
    this.defaultApiBaseUrl = '',
    this.hasServerOverride = false,
    this.allowInsecureLan = false,
    this.demoShowcase = false,
    bool rawDemoShowcaseFlag = false,
    bool rawUseMockFlag = false,
    this.sentryDsn = '',
    this.configurationError,
  }) : _rawDemoShowcaseFlag = rawDemoShowcaseFlag,
       _rawUseMockFlag = rawUseMockFlag;

  factory AppConfig.fromEnvironment({
    bool? isReleaseOverride,
    String? overrideBaseUrl,
    String? browserOrigin,
    bool allowInsecureLan = false,
  }) {
    return AppConfig.resolve(
      rawApiBaseUrl: _rawApiBaseUrl,
      useMockFlag: _useMockFlag,
      isReleaseMode: isReleaseOverride ?? kReleaseMode,
      demoShowcaseFlag: _demoShowcaseFlag,
      rawSentryDsn: _rawSentryDsn,
      sameOriginFlag: _sameOriginFlag,
      browserOrigin: browserOrigin,
      overrideBaseUrl: overrideBaseUrl,
      allowInsecureLan: allowInsecureLan,
    );
  }

  factory AppConfig.resolve({
    required String rawApiBaseUrl,
    required bool useMockFlag,
    required bool isReleaseMode,
    bool demoShowcaseFlag = false,
    String rawSentryDsn = '',
    bool sameOriginFlag = false,
    String? browserOrigin,
    String? overrideBaseUrl,
    bool allowInsecureLan = false,
  }) {
    final normalizedEnv = normalizeBaseUrl(rawApiBaseUrl);
    final normalizedBrowserOrigin = normalizeBaseUrl(browserOrigin ?? '');
    final defaultUrl =
        normalizedEnv.isNotEmpty
            ? normalizedEnv
            : (sameOriginFlag &&
                    isValidBaseUrl(
                      normalizedBrowserOrigin,
                      allowInsecureLan: allowInsecureLan,
                    )
                ? normalizedBrowserOrigin
                : '');
    final normalizedOverride = normalizeBaseUrl(overrideBaseUrl ?? '');

    if (normalizedOverride.isNotEmpty) {
      final error = validateBaseUrl(
        normalizedOverride,
        allowInsecureLan: allowInsecureLan,
      );
      if (error == null) {
        return AppConfig._(
          apiBaseUrl: normalizedOverride,
          defaultApiBaseUrl: defaultUrl,
          hasServerOverride: true,
          allowInsecureLan: allowInsecureLan,
          useMock: false,
          isReleaseMode: isReleaseMode,
          demoShowcase: false,
          rawDemoShowcaseFlag: demoShowcaseFlag,
          rawUseMockFlag: useMockFlag,
          sentryDsn: rawSentryDsn.trim(),
        );
      }
      // Ignore invalid persisted overrides only when a valid default exists.
      if (defaultUrl.isEmpty) {
        return AppConfig._(
          apiBaseUrl: '',
          useMock: false,
          isReleaseMode: isReleaseMode,
          allowInsecureLan: allowInsecureLan,
          rawDemoShowcaseFlag: demoShowcaseFlag,
          rawUseMockFlag: useMockFlag,
          configurationError: error,
        );
      }
    }

    if (defaultUrl.isNotEmpty) {
      final error = validateBaseUrl(
        defaultUrl,
        allowInsecureLan: allowInsecureLan,
      );
      if (error != null) {
        return AppConfig._(
          apiBaseUrl: '',
          useMock: false,
          isReleaseMode: isReleaseMode,
          allowInsecureLan: allowInsecureLan,
          rawDemoShowcaseFlag: demoShowcaseFlag,
          rawUseMockFlag: useMockFlag,
          configurationError: error,
        );
      }
      return AppConfig._(
        apiBaseUrl: defaultUrl,
        defaultApiBaseUrl: defaultUrl,
        useMock: false,
        isReleaseMode: isReleaseMode,
        allowInsecureLan: allowInsecureLan,
        demoShowcase: demoShowcaseFlag,
        rawDemoShowcaseFlag: demoShowcaseFlag,
        rawUseMockFlag: useMockFlag,
        sentryDsn: rawSentryDsn.trim(),
      );
    }

    if (isReleaseMode) {
      return AppConfig._(
        apiBaseUrl: '',
        useMock: false,
        isReleaseMode: true,
        allowInsecureLan: allowInsecureLan,
        rawDemoShowcaseFlag: demoShowcaseFlag,
        rawUseMockFlag: useMockFlag,
        configurationError:
            'AYA_API_BASE_URL is required in release builds. Pass --dart-define=AYA_API_BASE_URL=<api-origin> or --dart-define=AYA_SAME_ORIGIN=true for same-origin web hosting.',
      );
    }

    if (useMockFlag) {
      return AppConfig._(
        apiBaseUrl: '',
        useMock: true,
        isReleaseMode: false,
        allowInsecureLan: allowInsecureLan,
        demoShowcase: demoShowcaseFlag,
        rawDemoShowcaseFlag: demoShowcaseFlag,
        rawUseMockFlag: useMockFlag,
      );
    }

    return AppConfig._(
      apiBaseUrl: '',
      useMock: false,
      isReleaseMode: false,
      allowInsecureLan: allowInsecureLan,
      rawDemoShowcaseFlag: demoShowcaseFlag,
      rawUseMockFlag: useMockFlag,
      configurationError:
          'AYA_API_BASE_URL is not configured. Pass --dart-define=AYA_API_BASE_URL=http://127.0.0.1:8080, or --dart-define=AYA_USE_MOCK=true for dev mock mode.',
    );
  }

  final String apiBaseUrl;
  final String defaultApiBaseUrl;
  final bool hasServerOverride;
  final bool allowInsecureLan;
  final bool useMock;
  final bool isReleaseMode;
  final bool demoShowcase;
  final bool _rawDemoShowcaseFlag;
  final bool _rawUseMockFlag;
  final String sentryDsn;
  final String? configurationError;

  static const int appBuildNumber = int.fromEnvironment(
    'AYA_APP_BUILD_NUMBER',
    defaultValue: 100,
  );

  bool get isConfigured => configurationError == null;

  AppConfig withServerOverride(String? rawOverride, {bool? allowInsecureLan}) {
    final nextAllowInsecureLan = allowInsecureLan ?? this.allowInsecureLan;
    final normalized = normalizeBaseUrl(rawOverride ?? '');
    if (normalized.isEmpty) {
      return AppConfig.resolve(
        rawApiBaseUrl: defaultApiBaseUrl,
        useMockFlag: _rawUseMockFlag,
        isReleaseMode: isReleaseMode,
        demoShowcaseFlag: _rawDemoShowcaseFlag,
        rawSentryDsn: sentryDsn,
        allowInsecureLan: nextAllowInsecureLan,
      );
    }
    return AppConfig.resolve(
      rawApiBaseUrl: defaultApiBaseUrl,
      useMockFlag: _rawUseMockFlag,
      isReleaseMode: isReleaseMode,
      demoShowcaseFlag: _rawDemoShowcaseFlag,
      rawSentryDsn: sentryDsn,
      overrideBaseUrl: normalized,
      allowInsecureLan: nextAllowInsecureLan,
    );
  }

  static bool isValidBaseUrl(String raw, {bool allowInsecureLan = false}) =>
      validateBaseUrl(raw, allowInsecureLan: allowInsecureLan) == null;

  static String? validateBaseUrl(String raw, {bool allowInsecureLan = false}) {
    return inspectBaseUrl(raw, allowInsecureLan: allowInsecureLan).errorMessage;
  }

  static BaseUrlValidationResult inspectBaseUrl(
    String raw, {
    bool allowInsecureLan = false,
  }) {
    final normalized = normalizeBaseUrl(raw);
    if (normalized.isEmpty) {
      return const BaseUrlValidationResult.invalid(
        failure: BaseUrlValidationFailure.empty,
        errorMessage:
            'Enter your school server URL (for example https://school.example.edu).',
      );
    }
    if (RegExp(r'[\s\x00-\x1f\x7f]').hasMatch(normalized)) {
      return const BaseUrlValidationResult.invalid(
        failure: BaseUrlValidationFailure.invalidUrl,
        errorMessage:
            'Invalid AYA_API_BASE_URL: whitespace and control characters are not allowed.',
      );
    }
    if (normalized.contains('?') || normalized.contains('#')) {
      return const BaseUrlValidationResult.invalid(
        failure: BaseUrlValidationFailure.invalidUrl,
        errorMessage:
            'Invalid AYA_API_BASE_URL: server URL must not include query parameters or fragments.',
      );
    }

    final uri = Uri.tryParse(normalized);
    final validScheme =
        uri != null && (uri.scheme == 'http' || uri.scheme == 'https');
    if (!validScheme || uri.host.isEmpty) {
      return BaseUrlValidationResult.invalid(
        failure: BaseUrlValidationFailure.invalidUrl,
        errorMessage:
            'Invalid AYA_API_BASE_URL "$normalized". Expected an http(s) origin such as https://api.example.edu.',
      );
    }
    if (uri.userInfo.isNotEmpty) {
      return const BaseUrlValidationResult.invalid(
        failure: BaseUrlValidationFailure.invalidUrl,
        errorMessage:
            'Invalid AYA_API_BASE_URL: server URL must not contain userinfo or credentials.',
      );
    }
    if (uri.hasQuery || uri.hasFragment) {
      return const BaseUrlValidationResult.invalid(
        failure: BaseUrlValidationFailure.invalidUrl,
        errorMessage:
            'Invalid AYA_API_BASE_URL: server URL must not include query parameters or fragments.',
      );
    }

    if (uri.scheme == 'https') {
      return BaseUrlValidationResult.valid(normalized);
    }

    final host = uri.host.toLowerCase();
    if (isLoopbackOrEmulatorHost(host)) {
      return BaseUrlValidationResult.valid(normalized);
    }

    if (!allowInsecureLan) {
      if (isPrivateLanHost(host)) {
        return BaseUrlValidationResult.invalid(
          failure: BaseUrlValidationFailure.httpsRequired,
          errorMessage:
              'HTTPS is required for "$normalized". Enable local network HTTP testing to connect to a private LAN server.',
        );
      }
      return BaseUrlValidationResult.invalid(
        failure: BaseUrlValidationFailure.httpsRequired,
        errorMessage:
            'HTTPS is required for "$normalized". Use https:// (http:// is only allowed for localhost or opt-in private LAN servers).',
      );
    }

    if (isPrivateLanHost(host)) {
      return BaseUrlValidationResult.valid(normalized);
    }

    return BaseUrlValidationResult.invalid(
      failure: BaseUrlValidationFailure.publicHttpRejected,
      errorMessage:
          'Public HTTP servers are not allowed ("$normalized"). Use https:// instead.',
    );
  }

  static bool isLoopbackOrEmulatorHost(String host) {
    final normalized = _stripIpv6Brackets(host.trim().toLowerCase());
    if (normalized == 'localhost' ||
        normalized == '127.0.0.1' ||
        normalized == '10.0.2.2' ||
        normalized == '::1') {
      return true;
    }
    if (normalized.contains(':')) {
      try {
        final bytes = Uri.parseIPv6Address(normalized);
        var isV6Loopback = bytes[15] == 1;
        for (var i = 0; i < 15; i += 1) {
          if (bytes[i] != 0) {
            isV6Loopback = false;
            break;
          }
        }
        return isV6Loopback;
      } catch (_) {
        return false;
      }
    }
    return false;
  }

  static bool isPrivateLanHost(String host) {
    final normalized = _stripIpv6Brackets(host.trim().toLowerCase());
    if (normalized.isEmpty) return false;
    if (isLoopbackOrEmulatorHost(normalized)) return true;

    final ipv4 = _parseIpv4(normalized);
    if (ipv4 != null) {
      final a = ipv4[0];
      final b = ipv4[1];
      if (a == 10) return true; // 10.0.0.0/8
      if (a == 172 && b >= 16 && b <= 31) return true; // 172.16.0.0/12
      if (a == 192 && b == 168) return true; // 192.168.0.0/16
      if (a == 169 && b == 254) return true; // 169.254.0.0/16 link-local
      if (a == 127) return true; // 127.0.0.0/8
      return false;
    }

    if (normalized.contains(':')) {
      try {
        final bytes = Uri.parseIPv6Address(normalized);
        final isUla = (bytes[0] & 0xfe) == 0xfc; // fc00::/7
        final isLinkLocal =
            bytes[0] == 0xfe && (bytes[1] & 0xc0) == 0x80; // fe80::/10
        return isUla || isLinkLocal;
      } catch (_) {
        return false;
      }
    }

    if (!normalized.contains('..') &&
        ((normalized.endsWith('.local') && normalized.length > 6) ||
            (normalized.endsWith('.lan') && normalized.length > 4))) {
      return true;
    }
    return false;
  }

  static String _stripIpv6Brackets(String host) {
    if (host.startsWith('[') && host.endsWith(']') && host.length > 2) {
      return host.substring(1, host.length - 1);
    }
    return host;
  }

  static List<int>? _parseIpv4(String host) {
    final parts = host.split('.');
    if (parts.length != 4) return null;
    final octets = <int>[];
    for (final part in parts) {
      if (!RegExp(r'^\d{1,3}$').hasMatch(part)) return null;
      final value = int.tryParse(part);
      if (value == null || value < 0 || value > 255) return null;
      octets.add(value);
    }
    return octets;
  }

  static String normalizeBaseUrl(String raw) {
    return raw.trim().replaceAll(RegExp(r'/+$'), '');
  }

  static Uri buildApiUri(
    String normalizedBaseUrl,
    String apiPath, [
    Map<String, String>? queryParameters,
  ]) {
    final base = normalizeBaseUrl(normalizedBaseUrl);
    final suffix = apiPath.startsWith('/') ? apiPath : '/$apiPath';
    final uri = Uri.parse('$base$suffix');
    if (queryParameters == null || queryParameters.isEmpty) {
      return uri;
    }
    return uri.replace(queryParameters: queryParameters);
  }
}
