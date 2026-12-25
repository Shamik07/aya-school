import 'dart:convert';

import '../config/app_config.dart';
import 'aya_api_client.dart';
import 'platform_token_store_stub.dart'
    if (dart.library.js_interop) 'platform_token_store_web.dart'
    if (dart.library.io) 'platform_token_store_io.dart'
    as impl;

/// Creates a platform-appropriate [TokenStore] scoped to [apiBaseUrl]:
/// - Web: persists origin-scoped `aya_access_token` JSON in `window.sessionStorage`.
/// - Native (Android/iOS/macOS/Linux/Windows): persists origin-scoped JSON via
///   `flutter_secure_storage`, falling back to memory in headless VM tests.
/// - Other: uses in-memory [MemoryTokenStore].
TokenStore createPlatformTokenStore([String apiBaseUrl = '']) =>
    impl.createPlatformTokenStore(apiBaseUrl);

/// Removes any `?demo=<role>` query parameter from the active browser URL via
/// `window.history.replaceState` while preserving pathname and hash. No-op on VM/mobile.
void clearDemoQueryParam() => impl.clearDemoQueryParam();

/// Normalizes [apiBaseUrl] into a canonical origin/base key for token scoping.
String normalizeTokenOrigin(String apiBaseUrl) {
  final normalized = AppConfig.normalizeBaseUrl(apiBaseUrl);
  if (normalized.isEmpty) return '';
  final uri = Uri.tryParse(normalized);
  if (uri == null || uri.scheme.isEmpty || uri.host.isEmpty) {
    return normalized.toLowerCase();
  }
  final scheme = uri.scheme.toLowerCase();
  final rawHost = uri.host.toLowerCase();
  final host =
      (rawHost.contains(':') && !rawHost.startsWith('['))
          ? '[$rawHost]'
          : rawHost;
  final isDefaultPort =
      !uri.hasPort ||
      (scheme == 'http' && uri.port == 80) ||
      (scheme == 'https' && uri.port == 443);
  final portSuffix = isDefaultPort ? '' : ':${uri.port}';
  final path = uri.path.replaceAll(RegExp(r'/+$'), '');
  return '$scheme://$host$portSuffix$path';
}

/// Origin-scoped [TokenStore] storing `{"origin": ..., "token": ...}` via injected
/// storage callbacks so Web `sessionStorage` isolation can also be unit-tested on VM.
final class OriginScopedTokenStore implements TokenStore {
  OriginScopedTokenStore({
    required String apiBaseUrl,
    required String? Function(String key) readRaw,
    required void Function(String key, String value) writeRaw,
    required void Function(String key) removeRaw,
    this.storageKey = defaultStorageKey,
  }) : origin = normalizeTokenOrigin(apiBaseUrl),
       _readRaw = readRaw,
       _writeRaw = writeRaw,
       _removeRaw = removeRaw;

  static const String defaultStorageKey = 'aya_access_token';

  final String origin;
  final String storageKey;
  final String? Function(String key) _readRaw;
  final void Function(String key, String value) _writeRaw;
  final void Function(String key) _removeRaw;

  @override
  Future<String?> readToken() async {
    final raw = _readRaw(storageKey);
    if (raw == null || raw.isEmpty) {
      return null;
    }
    try {
      final decoded = jsonDecode(raw);
      if (decoded is! Map<String, dynamic>) {
        return null;
      }
      final storedOrigin = (decoded['origin'] as String?) ?? '';
      final storedToken = (decoded['token'] as String?) ?? '';
      if (storedOrigin != origin || storedToken.isEmpty) {
        return null;
      }
      return storedToken;
    } catch (_) {
      return null;
    }
  }

  @override
  Future<void> writeToken(String? token) async {
    final normalized = (token == null || token.isEmpty) ? null : token;
    if (normalized == null) {
      _removeRaw(storageKey);
      return;
    }
    _writeRaw(
      storageKey,
      jsonEncode(<String, String>{'origin': origin, 'token': normalized}),
    );
  }
}
