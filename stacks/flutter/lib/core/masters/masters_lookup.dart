import 'masters_api.dart';
import 'masters_models.dart';

/// Cached lookup helper that reads live `/api/v1/masters` options and falls
/// back gracefully to built-in defaults if offline or empty.
final class MastersLookup {
  MastersLookup(this._api);

  final MastersApi _api;
  final Map<String, List<MasterValueItem>> _cache =
      <String, List<MasterValueItem>>{};

  void invalidate([String? category]) {
    if (category == null) {
      _cache.clear();
    } else {
      _cache.remove(category);
    }
  }

  Future<List<MasterValueItem>> getCategory(
    String category, {
    required List<MasterValueItem> fallback,
  }) async {
    final cached = _cache[category];
    if (cached != null && cached.isNotEmpty) {
      return cached;
    }

    try {
      final result = await _api.listMasters(categories: <String>[category]);
      final items = result[category] ?? const <MasterValueItem>[];
      if (items.isNotEmpty) {
        final active = items
            .where((item) => item.isActive)
            .toList(growable: false);
        if (active.isNotEmpty) {
          _cache[category] = active;
          return active;
        }
      }
    } catch (_) {
      // Keep forms usable offline or when masters are temporarily unavailable.
    }

    return fallback;
  }

  static List<MasterValueItem> fallbackItems(
    String category,
    List<(String, String)> pairs,
  ) {
    return List<MasterValueItem>.generate(
      pairs.length,
      (index) => MasterValueItem(
        id: -(index + 1),
        category: category,
        code: pairs[index].$1,
        label: pairs[index].$2,
        sortOrder: (index + 1) * 10,
        isSystem: true,
      ),
      growable: false,
    );
  }
}
