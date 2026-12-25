import 'dart:js_interop';

import 'aya_api_client.dart';
import 'platform_token_store.dart';

@JS('window.sessionStorage')
external _JSSessionStorage? get _sessionStorage;

@JS('window.location')
external _JSLocation? get _location;

@JS('window.history')
external _JSHistory? get _history;

extension type _JSSessionStorage._(JSObject _) implements JSObject {
  external String? getItem(String key);
  external void setItem(String key, String value);
  external void removeItem(String key);
}

extension type _JSLocation._(JSObject _) implements JSObject {
  external String get pathname;
  external String get search;
  external String get hash;
}

extension type _JSHistory._(JSObject _) implements JSObject {
  external JSAny? get state;
  external void replaceState(JSAny? data, String unused, String? url);
}

/// Browser `window.sessionStorage` token store scoped by server origin so
/// switching servers never leaks a token across origins within the same tab.
final class WebSessionTokenStore implements TokenStore {
  WebSessionTokenStore([String apiBaseUrl = '']) {
    _scoped = OriginScopedTokenStore(
      apiBaseUrl: apiBaseUrl,
      readRaw: _readStorage,
      writeRaw: _writeStorage,
      removeRaw: _removeStorage,
    );
  }

  late final OriginScopedTokenStore _scoped;
  String? _fallbackEncoded;

  String get origin => _scoped.origin;

  String? _readStorage(String key) {
    try {
      final storage = _sessionStorage;
      if (storage != null) {
        final stored = storage.getItem(key);
        _fallbackEncoded = stored;
        return stored;
      }
    } catch (_) {
      // Sandboxed or private-mode contexts may block storage access.
    }
    return _fallbackEncoded;
  }

  void _writeStorage(String key, String value) {
    _fallbackEncoded = value;
    try {
      _sessionStorage?.setItem(key, value);
    } catch (_) {
      // Fall back to in-memory storage if sessionStorage throws.
    }
  }

  void _removeStorage(String key) {
    _fallbackEncoded = null;
    try {
      _sessionStorage?.removeItem(key);
    } catch (_) {
      // Fall back to in-memory storage if sessionStorage throws.
    }
  }

  @override
  Future<String?> readToken() => _scoped.readToken();

  @override
  Future<void> writeToken(String? token) => _scoped.writeToken(token);
}

TokenStore createPlatformTokenStore([String apiBaseUrl = '']) =>
    WebSessionTokenStore(apiBaseUrl);

String _stripDemoFromQuery(String rawQuery) {
  if (rawQuery.isEmpty) return '';
  final params = Map<String, String>.from(Uri.splitQueryString(rawQuery));
  if (!params.containsKey('demo')) {
    return rawQuery;
  }
  params.remove('demo');
  if (params.isEmpty) return '';
  return Uri(queryParameters: params).query;
}

void clearDemoQueryParam() {
  try {
    final loc = _location;
    final hist = _history;
    if (loc == null || hist == null) return;

    final pathname = loc.pathname;
    final search = loc.search;
    final hash = loc.hash;

    var nextSearch = search;
    if (search.isNotEmpty) {
      final rawSearch = search.startsWith('?') ? search.substring(1) : search;
      final stripped = _stripDemoFromQuery(rawSearch);
      nextSearch = stripped.isEmpty ? '' : '?$stripped';
    }

    var nextHash = hash;
    final hashQueryIdx = hash.indexOf('?');
    if (hashQueryIdx >= 0 && hashQueryIdx + 1 < hash.length) {
      final hashPrefix = hash.substring(0, hashQueryIdx);
      final rawHashQuery = hash.substring(hashQueryIdx + 1);
      final strippedHashQuery = _stripDemoFromQuery(rawHashQuery);
      nextHash =
          strippedHashQuery.isEmpty
              ? hashPrefix
              : '$hashPrefix?$strippedHashQuery';
    }

    if (nextSearch == search && nextHash == hash) return;
    final nextUrl = '$pathname$nextSearch$nextHash';
    final existingState = hist.state;
    hist.replaceState(existingState, '', nextUrl.isEmpty ? '/' : nextUrl);
  } catch (_) {
    // Ignore history API restrictions in embedded/sandboxed frames.
  }
}
