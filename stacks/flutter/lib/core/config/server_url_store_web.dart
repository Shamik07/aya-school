import 'dart:js_interop';

import 'app_config.dart';
import 'server_url_store.dart';

const String _kServerUrlStorageKey = 'aya_server_url_override';
const String _kAllowInsecureLanStorageKey = 'aya_allow_insecure_lan';

@JS('window.localStorage')
external _JSLocalStorage? get _localStorage;

@JS('window.location')
external _JSLocation? get _location;

@JS('window.history')
external _JSHistory? get _history;

@JS('window.__ayaInitialConnect')
external _JSInitialConnect? get _initialConnect;

@JS('window.__ayaInitialConnect')
external set _initialConnect(_JSInitialConnect? value);

extension type _JSLocalStorage._(JSObject _) implements JSObject {
  external String? getItem(String key);
  external void setItem(String key, String value);
  external void removeItem(String key);
}

extension type _JSLocation._(JSObject _) implements JSObject {
  external String get origin;
  external String get pathname;
  external String get search;
  external String get hash;
}

extension type _JSHistory._(JSObject _) implements JSObject {
  external JSAny? get state;
  external void replaceState(JSAny? data, String unused, String? url);
}

extension type _JSInitialConnect._(JSObject _) implements JSObject {
  external String? get server;
  external String? get pair;
}

/// Browser `window.localStorage` store so a custom school server survives tab refreshes.
final class WebServerUrlStore implements ServerUrlStore {
  String? _fallbackUrl;
  bool _fallbackAllowInsecureLan = false;

  @override
  Future<void> init() async {}

  @override
  String? readServerUrl() {
    try {
      final storage = _localStorage;
      if (storage != null) {
        final stored = storage.getItem(_kServerUrlStorageKey);
        if (stored != null && stored.trim().isNotEmpty) {
          _fallbackUrl = stored.trim();
          return _fallbackUrl;
        }
        return null;
      }
    } catch (_) {
      // Sandboxed or private-mode contexts may block storage access.
    }
    return _fallbackUrl;
  }

  @override
  void writeServerUrl(String? url) {
    final normalized = (url == null || url.trim().isEmpty) ? null : url.trim();
    _fallbackUrl = normalized;
    try {
      final storage = _localStorage;
      if (storage != null) {
        if (normalized == null) {
          storage.removeItem(_kServerUrlStorageKey);
        } else {
          storage.setItem(_kServerUrlStorageKey, normalized);
        }
      }
    } catch (_) {
      // Fall back to in-memory storage if localStorage throws.
    }
  }

  @override
  bool readAllowInsecureLan() {
    try {
      final storage = _localStorage;
      if (storage != null) {
        final raw = storage.getItem(_kAllowInsecureLanStorageKey);
        _fallbackAllowInsecureLan = raw == 'true';
        return _fallbackAllowInsecureLan;
      }
    } catch (_) {
      // Sandboxed or private-mode contexts may block storage access.
    }
    return _fallbackAllowInsecureLan;
  }

  @override
  void writeAllowInsecureLan(bool allow) {
    _fallbackAllowInsecureLan = allow;
    try {
      final storage = _localStorage;
      if (storage != null) {
        if (!allow) {
          storage.removeItem(_kAllowInsecureLanStorageKey);
        } else {
          storage.setItem(_kAllowInsecureLanStorageKey, 'true');
        }
      }
    } catch (_) {
      // Fall back to in-memory storage if localStorage throws.
    }
  }

  @override
  bool readHasSeenOnboarding() => true;

  @override
  void writeHasSeenOnboarding(bool seen) {}
}

ServerUrlStore createPlatformServerUrlStore() => WebServerUrlStore();

String? readBrowserOrigin() {
  try {
    final origin = _location?.origin;
    if (origin == null || origin.isEmpty || origin == 'null') return null;
    return origin;
  } catch (_) {
    return null;
  }
}

String? _readParamFromQuery(String rawQuery, String key) {
  if (rawQuery.isEmpty) return null;
  final params = Uri.splitQueryString(rawQuery);
  final value = params[key]?.trim();
  return (value == null || value.isEmpty) ? null : value;
}

String? _normalizeServer(String? raw) {
  if (raw == null) return null;
  final normalized = AppConfig.normalizeBaseUrl(raw);
  return normalized.isEmpty ? null : normalized;
}

String? _normalizeToken(String? raw) {
  if (raw == null) return null;
  final trimmed = raw.trim();
  return trimmed.isEmpty ? null : trimmed;
}

Future<ConnectLinkPayload?> consumeInitialConnectLink() async {
  String? server;
  String? pair;
  try {
    final captured = _initialConnect;
    if (captured != null) {
      server = _normalizeServer(captured.server);
      pair = _normalizeToken(captured.pair);
      _initialConnect = null;
    }
  } catch (_) {
    // Ignore JS interop read failures and fall back to location parsing.
  }

  final fromLocation = _readConnectParamsFromLocation();
  server ??= fromLocation?.serverUrl;
  pair ??= fromLocation?.pairingToken;

  _stripParamsFromLocation(const <String>['server', 'pair']);

  if (server == null && pair == null) return null;
  return ConnectLinkPayload(serverUrl: server, pairingToken: pair);
}

ConnectLinkPayload? _readConnectParamsFromLocation() {
  try {
    final loc = _location;
    if (loc == null) return null;

    String? server;
    String? pair;

    final search = loc.search;
    if (search.isNotEmpty) {
      final raw = search.startsWith('?') ? search.substring(1) : search;
      server = _normalizeServer(_readParamFromQuery(raw, 'server'));
    }

    final hash = loc.hash;
    final qIdx = hash.indexOf('?');
    if (qIdx >= 0 && qIdx + 1 < hash.length) {
      final hashQuery = hash.substring(qIdx + 1);
      server ??= _normalizeServer(_readParamFromQuery(hashQuery, 'server'));
      pair ??= _normalizeToken(_readParamFromQuery(hashQuery, 'pair'));
    } else if (hash.startsWith('#') && hash.length > 1) {
      final fragBody = hash.substring(1);
      if (!fragBody.startsWith('/') && fragBody.contains('=')) {
        server ??= _normalizeServer(_readParamFromQuery(fragBody, 'server'));
        pair ??= _normalizeToken(_readParamFromQuery(fragBody, 'pair'));
      }
    }

    if (server == null && pair == null) return null;
    return ConnectLinkPayload(serverUrl: server, pairingToken: pair);
  } catch (_) {
    return null;
  }
}

String? readServerQueryParam() {
  try {
    final captured = _initialConnect;
    final capturedServer = _normalizeServer(captured?.server);
    if (capturedServer != null) return capturedServer;
  } catch (_) {
    // Fallback to location.
  }
  return _readConnectParamsFromLocation()?.serverUrl;
}

String _stripKeysFromQuery(String rawQuery, List<String> keys) {
  if (rawQuery.isEmpty) return '';
  final params = Map<String, String>.from(Uri.splitQueryString(rawQuery));
  var changed = false;
  for (final key in keys) {
    if (params.remove(key) != null) {
      changed = true;
    }
  }
  if (!changed) return rawQuery;
  if (params.isEmpty) return '';
  return Uri(queryParameters: params).query;
}

void _stripParamsFromLocation(List<String> keys) {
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
      final stripped = _stripKeysFromQuery(rawSearch, keys);
      nextSearch = stripped.isEmpty ? '' : '?$stripped';
    }

    var nextHash = hash;
    final hashQueryIdx = hash.indexOf('?');
    if (hashQueryIdx >= 0 && hashQueryIdx + 1 < hash.length) {
      final hashPrefix = hash.substring(0, hashQueryIdx);
      final rawHashQuery = hash.substring(hashQueryIdx + 1);
      final strippedHashQuery = _stripKeysFromQuery(rawHashQuery, keys);
      if (strippedHashQuery.isEmpty) {
        nextHash = (hashPrefix == '#' || hashPrefix == '#/') ? '' : hashPrefix;
      } else {
        nextHash = '$hashPrefix?$strippedHashQuery';
      }
    } else if (hash.startsWith('#') && hash.length > 1) {
      final fragBody = hash.substring(1);
      if (!fragBody.startsWith('/') && fragBody.contains('=')) {
        final strippedFrag = _stripKeysFromQuery(fragBody, keys);
        nextHash = strippedFrag.isEmpty ? '' : '#$strippedFrag';
      }
    }

    if (nextSearch == search && nextHash == hash) return;
    final nextUrl = '$pathname$nextSearch$nextHash';
    hist.replaceState(hist.state, '', nextUrl.isEmpty ? '/' : nextUrl);
  } catch (_) {
    // Ignore history API restrictions in embedded/sandboxed frames.
  }
}

void clearServerQueryParam() {
  _stripParamsFromLocation(const <String>['server']);
}
