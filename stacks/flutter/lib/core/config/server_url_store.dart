import 'app_config.dart';
import 'server_url_store_stub.dart'
    if (dart.library.js_interop) 'server_url_store_web.dart'
    if (dart.library.io) 'server_url_store_io.dart'
    as impl;

/// Parsed server-connect / one-time pairing payload from a QR code, deep link,
/// browser launch link, or pasted user input.
final class ConnectLinkPayload {
  const ConnectLinkPayload({this.serverUrl, this.pairingToken});

  final String? serverUrl;
  final String? pairingToken;

  bool get hasServerUrl => serverUrl != null && serverUrl!.isNotEmpty;
  bool get hasPairingToken => pairingToken != null && pairingToken!.isNotEmpty;

  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      other is ConnectLinkPayload &&
          other.serverUrl == serverUrl &&
          other.pairingToken == pairingToken;

  @override
  int get hashCode => Object.hash(serverUrl, pairingToken);

  @override
  String toString() =>
      'ConnectLinkPayload(serverUrl: $serverUrl, pairingToken: ${hasPairingToken ? "***" : null})';

  /// Parses connect links, custom `aya://connect` URIs, same-origin fragment
  /// pairing links (`#/?pair=...` / `#pair=...`), bare server origins, or raw
  /// manual pairing tokens (length >= 32).
  static ConnectLinkPayload? tryParse(String raw) {
    final trimmed = raw.trim();
    if (trimmed.isEmpty) return null;
    if (RegExp(r'[\x00-\x1f\x7f]').hasMatch(trimmed)) return null;

    // Same-origin fragment pairing links such as `#/?pair=<tok>` or `#pair=<tok>`.
    if (trimmed.startsWith('#') || trimmed.startsWith('/#')) {
      final frag =
          trimmed.startsWith('/#')
              ? trimmed.substring(2)
              : trimmed.substring(1);
      final params = _parseFragmentParams(frag);
      final server = _cleanNullableServer(params['server']);
      final pair = _cleanNullableToken(params['pair']);
      if (server == null && pair == null) return null;
      return ConnectLinkPayload(serverUrl: server, pairingToken: pair);
    }

    final uri = Uri.tryParse(trimmed);
    if (uri != null && uri.hasScheme) {
      final scheme = uri.scheme.toLowerCase();
      if (scheme == 'aya') {
        final host = uri.host.toLowerCase();
        final isConnectRoute =
            host == 'connect' ||
            (host.isEmpty && (uri.path == 'connect' || uri.path == '/connect'));
        if (!isConnectRoute) return null;
        final fragParams = _parseFragmentParams(uri.fragment);
        final server = _cleanNullableServer(
          fragParams['server'] ?? uri.queryParameters['server'],
        );
        // `?pair=` query fallback is accepted ONLY on custom `aya:` scheme.
        final pair = _cleanNullableToken(
          fragParams['pair'] ?? uri.queryParameters['pair'],
        );
        if (server == null && pair == null) return null;
        return ConnectLinkPayload(serverUrl: server, pairingToken: pair);
      }

      if (scheme == 'http' || scheme == 'https') {
        if (uri.host.isEmpty) return null;
        final queryServer = _cleanNullableServer(uri.queryParameters['server']);
        final fragParams = _parseFragmentParams(uri.fragment);
        final fragServer = _cleanNullableServer(fragParams['server']);
        final fragPair = _cleanNullableToken(fragParams['pair']);
        final resolvedServer = fragServer ?? queryServer;
        if (resolvedServer != null || fragPair != null) {
          return ConnectLinkPayload(
            serverUrl: resolvedServer,
            pairingToken: fragPair,
          );
        }
        return ConnectLinkPayload(
          serverUrl: AppConfig.normalizeBaseUrl(trimmed),
        );
      }

      return null;
    }

    // Raw manual pairing token (no whitespace or URL delimiters, >= 32 chars).
    if (trimmed.length >= 32 && !RegExp(r'[\s/?#:]').hasMatch(trimmed)) {
      return ConnectLinkPayload(pairingToken: trimmed);
    }
    return null;
  }

  static Map<String, String> _parseFragmentParams(String fragment) {
    if (fragment.isEmpty) return const <String, String>{};
    final qIdx = fragment.indexOf('?');
    if (qIdx >= 0 && qIdx + 1 < fragment.length) {
      return Uri.splitQueryString(fragment.substring(qIdx + 1));
    }
    if (!fragment.startsWith('/') && fragment.contains('=')) {
      return Uri.splitQueryString(fragment);
    }
    return const <String, String>{};
  }

  static String? _cleanNullableServer(String? raw) {
    if (raw == null) return null;
    final normalized = AppConfig.normalizeBaseUrl(raw);
    return normalized.isEmpty ? null : normalized;
  }

  static String? _cleanNullableToken(String? raw) {
    if (raw == null) return null;
    final trimmed = raw.trim();
    return trimmed.isEmpty ? null : trimmed;
  }
}

/// Builds a shareable Web connect URL for [serverUrl], placing any
/// [pairingToken] strictly in the URL fragment (`#/?server=...&pair=...`).
String buildConnectUrl({
  required String serverUrl,
  String? pairingToken,
  String? webAppOrigin,
}) {
  final normalizedServer = AppConfig.normalizeBaseUrl(serverUrl);
  final rawOrigin =
      (webAppOrigin != null &&
              AppConfig.normalizeBaseUrl(webAppOrigin).isNotEmpty)
          ? AppConfig.normalizeBaseUrl(webAppOrigin)
          : (readBrowserOrigin() ?? 'https://aya.shamik.app');
  final appBase = rawOrigin.endsWith('/app') ? rawOrigin : '$rawOrigin/app';
  final encodedServer = Uri.encodeQueryComponent(normalizedServer);
  final cleanToken = pairingToken?.trim() ?? '';
  if (cleanToken.isNotEmpty) {
    final encodedPair = Uri.encodeQueryComponent(cleanToken);
    return '$appBase/#/?server=$encodedServer&pair=$encodedPair';
  }
  return '$appBase/?server=$encodedServer';
}

/// Persists an optional runtime school server URL override and private-LAN
/// HTTP toggle (`AYA_API_BASE_URL` remains the default).
abstract interface class ServerUrlStore {
  Future<void> init();
  String? readServerUrl();
  void writeServerUrl(String? url);
  bool readAllowInsecureLan();
  void writeAllowInsecureLan(bool allow);
  bool readHasSeenOnboarding();
  void writeHasSeenOnboarding(bool seen);
}

final class MemoryServerUrlStore implements ServerUrlStore {
  MemoryServerUrlStore([
    this._url,
    this._allowInsecureLan = false,
    this._hasSeenOnboarding = true,
  ]);

  String? _url;
  bool _allowInsecureLan;
  bool _hasSeenOnboarding;

  @override
  Future<void> init() async {}

  @override
  String? readServerUrl() => _url;

  @override
  void writeServerUrl(String? url) {
    _url = (url == null || url.trim().isEmpty) ? null : url.trim();
  }

  @override
  bool readAllowInsecureLan() => _allowInsecureLan;

  @override
  void writeAllowInsecureLan(bool allow) {
    _allowInsecureLan = allow;
  }

  @override
  bool readHasSeenOnboarding() => _hasSeenOnboarding;

  @override
  void writeHasSeenOnboarding(bool seen) {
    _hasSeenOnboarding = seen;
  }
}

/// Creates a platform-appropriate [ServerUrlStore]:
/// - Web: persists `aya_server_url_override` in `window.localStorage`.
/// - IO (Android/iOS/Desktop): persists JSON atomically in Application Support.
/// - Fallback / Tests: in-memory [MemoryServerUrlStore].
ServerUrlStore createPlatformServerUrlStore() =>
    impl.createPlatformServerUrlStore();

/// Returns `window.location.origin` on Web when available, or `null` on VM/mobile.
String? readBrowserOrigin() => impl.readBrowserOrigin();

/// Reads and clears any initial connect/pairing payload from browser launch state
/// or URL parameters on Web. Returns `null` on VM/mobile.
Future<ConnectLinkPayload?> consumeInitialConnectLink() =>
    impl.consumeInitialConnectLink();

/// Legacy compatibility helper: reads `?server=<origin>` on Web.
String? readServerQueryParam() => impl.readServerQueryParam();

/// Legacy compatibility helper: strips `?server=<origin>` on Web.
void clearServerQueryParam() => impl.clearServerQueryParam();
