import '../../app/routes.dart';
import 'url_sync_stub.dart'
    if (dart.library.js_interop) 'url_sync_web.dart'
    as impl;

/// Parsed startup / active URL state combining route path and query parameters.
final class AyaUrlState {
  const AyaUrlState({
    required this.routeName,
    this.queryParameters = const <String, String>{},
    this.tab,
    this.schoolId,
    this.studentId,
    this.exploreSchoolId,
    this.demoRole,
  });

  final String? routeName;
  final Map<String, String> queryParameters;
  final String? tab;
  final int? schoolId;
  final int? studentId;
  final int? exploreSchoolId;
  final String? demoRole;
}

/// Platform-safe browser URL synchronization (`url_sync_web.dart` on Web, no-op on VM/mobile).
abstract final class AyaUrlSync {
  static Uri? currentUri() => impl.currentUri();

  static Map<String, String> readQueryParameters() =>
      impl.readQueryParameters();

  static void replaceUrl({
    String? path,
    Map<String, String?>? queryParameters,
  }) => impl.replaceUrl(path: path, queryParameters: queryParameters);

  /// Reads the current browser URL (when available) and [fallbackRouteName]
  /// without discarding query parameters such as `?tab=`, `?school=`, `?student=`,
  /// `?schoolId=`, `?demo=`, or `/app/explore/<id>`.
  static AyaUrlState readState([String? fallbackRouteName]) {
    final uri = currentUri();
    if (uri != null) {
      return parseUri(uri, fallbackRouteName: fallbackRouteName);
    }
    final parsed = AppRoutes.parseInitialRoute(fallbackRouteName);
    return AyaUrlState(
      routeName: parsed.routeName,
      queryParameters: parsed.queryParameters,
      tab: parsed.tab,
      schoolId: parsed.schoolId,
      studentId: parsed.studentId,
      exploreSchoolId: parsed.exploreSchoolId,
      demoRole: parsed.demoRole,
    );
  }

  /// Parses an arbitrary [uri] and optional [fallbackRouteName] into [AyaUrlState].
  static AyaUrlState parseUri(Uri uri, {String? fallbackRouteName}) {
    final parsed = AppRoutes.parseInitialRoute(fallbackRouteName, baseUri: uri);
    return AyaUrlState(
      routeName: parsed.routeName,
      queryParameters: parsed.queryParameters,
      tab: parsed.tab,
      schoolId: parsed.schoolId,
      studentId: parsed.studentId,
      exploreSchoolId: parsed.exploreSchoolId,
      demoRole: parsed.demoRole,
    );
  }
}
