import 'dart:js_interop';

@JS('window.location')
external _JSLocation? get _location;

@JS('window.history')
external _JSHistory? get _history;

extension type _JSLocation._(JSObject _) implements JSObject {
  external String get href;
  external String get pathname;
  external String get search;
  external String get hash;
}

extension type _JSHistory._(JSObject _) implements JSObject {
  external JSAny? get state;
  external void replaceState(JSAny? data, String unused, String? url);
}

Uri? currentUri() {
  try {
    final href = _location?.href;
    if (href == null || href.isEmpty) return Uri.base;
    return Uri.tryParse(href) ?? Uri.base;
  } catch (_) {
    return Uri.base;
  }
}

Map<String, String> readQueryParameters() {
  final uri = currentUri();
  if (uri == null) return const <String, String>{};
  final params = <String, String>{...uri.queryParameters};
  final frag = uri.fragment;
  final qIdx = frag.indexOf('?');
  if (qIdx >= 0 && qIdx + 1 < frag.length) {
    params.addAll(Uri.splitQueryString(frag.substring(qIdx + 1)));
  }
  return Map<String, String>.unmodifiable(params);
}

void replaceUrl({String? path, Map<String, String?>? queryParameters}) {
  try {
    final loc = _location;
    final hist = _history;
    if (loc == null || hist == null) return;

    var nextPathname = loc.pathname;
    if (path != null && path.trim().isNotEmpty) {
      final cleanPath = path.trim();
      nextPathname = cleanPath.startsWith('/') ? cleanPath : '/$cleanPath';
    }

    final currentSearch = loc.search;
    final rawSearch =
        currentSearch.startsWith('?')
            ? currentSearch.substring(1)
            : currentSearch;
    final searchParams =
        rawSearch.isEmpty
            ? <String, String>{}
            : Map<String, String>.from(Uri.splitQueryString(rawSearch));

    var nextHash = loc.hash;
    if (queryParameters != null) {
      for (final entry in queryParameters.entries) {
        final value = entry.value;
        if (value == null || value.isEmpty) {
          searchParams.remove(entry.key);
        } else {
          searchParams[entry.key] = value;
        }
      }

      // Keep hash query string consistent if any updated/cleared keys lived there.
      final hashQueryIdx = nextHash.indexOf('?');
      if (hashQueryIdx >= 0 && hashQueryIdx + 1 < nextHash.length) {
        final hashPrefix = nextHash.substring(0, hashQueryIdx);
        final hashParams = Map<String, String>.from(
          Uri.splitQueryString(nextHash.substring(hashQueryIdx + 1)),
        );
        for (final key in queryParameters.keys) {
          hashParams.remove(key);
        }
        nextHash =
            hashParams.isEmpty
                ? hashPrefix
                : '$hashPrefix?${Uri(queryParameters: hashParams).query}';
      }
    }

    final nextSearch =
        searchParams.isEmpty
            ? ''
            : '?${Uri(queryParameters: searchParams).query}';
    final nextUrl = '$nextPathname$nextSearch$nextHash';
    final existingState = hist.state;
    hist.replaceState(existingState, '', nextUrl.isEmpty ? '/' : nextUrl);
  } catch (_) {
    // Ignore history API restrictions in embedded/sandboxed frames.
  }
}
