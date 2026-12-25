final class AppRouteInfo {
  const AppRouteInfo({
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

abstract final class AppRoutes {
  static const signIn = '/';
  static const register = '/register';
  static const guestExplorer = '/guest';
  static const explore = '/app/explore';
  static const onboarding = '/onboarding';
  static const profile = '/profile';
  static const userProfile = '/users/profile';
  static const home = '/home';
  static const juniorKids = '/kids';
  static const noticeDetail = '/notices/detail';
  static const createNotice = '/notices/create';
  static const dmsDetail = '/dms/detail';
  static const dmsVerify = '/dms/verify';
  static const dashboard = '/dashboard';
  static const schoolOps = '/school-ops';
  static const fees = '/fees';
  static const exams = '/exams';
  static const evaluations = '/evaluations';
  static const feedback = '/feedback';
  static const learning = '/learning';
  static const workflows = '/workflows';
  static const vacancies = '/vacancies';
  static const alumni = '/alumni';
  static const messages = '/messages';
  static const campusSocial = '/campus-social';
  static const guestMicrosite = '/guest-microsite';
  static const transitMap = '/transit-map';
  static const campusOps = '/campus-ops';
  static const leaveRequests = '/requests';
  static const settings = '/settings';
  static const workspace = '/workspace';

  static const Set<String> publicRoutes = <String>{
    signIn,
    register,
    guestExplorer,
    guestMicrosite,
    onboarding,
    explore,
  };

  /// Deep-linkable standalone routes that require no positional route arguments.
  static const Set<String> deepLinkableAuthenticatedRoutes = <String>{
    home,
    juniorKids,
    profile,
    userProfile,
    createNotice,
    dashboard,
    schoolOps,
    fees,
    exams,
    evaluations,
    feedback,
    learning,
    workflows,
    vacancies,
    alumni,
    messages,
    campusSocial,
    guestMicrosite,
    transitMap,
    campusOps,
    leaveRequests,
    settings,
    workspace,
  };

  /// Normalizes browser startup or hash route names (stripping `#`, query parameters,
  /// and trailing slashes while preserving `'/'`, and mapping `/app/explore/*`
  /// aliases to [guestExplorer]).
  static String? sanitizeRouteName(String? raw) {
    final cleaned = _cleanRoutePath(raw);
    if (cleaned == null) return null;
    if (cleaned == explore || cleaned.startsWith('$explore/')) {
      return guestExplorer;
    }
    return cleaned;
  }

  /// Parses an initial route string and optional [baseUri] while preserving
  /// query parameters (`tab`, `school`, `student`, `schoolId`, `demo`) and
  /// `/app/explore/<schoolId>` path arguments before [sanitizeRouteName] strips them.
  static AppRouteInfo parseInitialRoute(String? routeName, {Uri? baseUri}) {
    final params = <String, String>{};
    if (baseUri != null) {
      params.addAll(baseUri.queryParameters);
      final frag = baseUri.fragment;
      final fragQueryIdx = frag.indexOf('?');
      if (fragQueryIdx >= 0 && fragQueryIdx + 1 < frag.length) {
        params.addAll(Uri.splitQueryString(frag.substring(fragQueryIdx + 1)));
      }
    }

    if (routeName != null) {
      final raw = routeName.trim();
      final qIdx = raw.indexOf('?');
      if (qIdx >= 0 && qIdx + 1 < raw.length) {
        var queryPart = raw.substring(qIdx + 1);
        final nestedHash = queryPart.indexOf('#');
        if (nestedHash >= 0) {
          queryPart = queryPart.substring(0, nestedHash);
        }
        if (queryPart.isNotEmpty) {
          params.addAll(Uri.splitQueryString(queryPart));
        }
      }
    }

    final cleanRoutePath = _cleanRoutePath(routeName);
    final basePath =
        baseUri != null &&
                (baseUri.scheme == 'http' || baseUri.scheme == 'https')
            ? _cleanRoutePath(baseUri.path)
            : null;
    final fragPath =
        baseUri != null && baseUri.fragment.isNotEmpty
            ? _cleanRoutePath(baseUri.fragment)
            : null;

    var exploreSchoolId = _extractExploreSchoolId(cleanRoutePath);
    exploreSchoolId ??= _extractExploreSchoolId(fragPath);
    exploreSchoolId ??= _extractExploreSchoolId(basePath);

    var resolvedRoute = sanitizeRouteName(routeName);
    if ((resolvedRoute == null || resolvedRoute == signIn) &&
        fragPath != null &&
        fragPath != signIn) {
      resolvedRoute = sanitizeRouteName(fragPath);
    }
    if ((resolvedRoute == null || resolvedRoute == signIn) &&
        basePath != null &&
        (basePath == explore || basePath.startsWith('$explore/'))) {
      resolvedRoute = guestExplorer;
    }

    final schoolId = _readPositiveInt(params['school'] ?? params['schoolId']);
    final studentId = _readPositiveInt(params['student']);
    exploreSchoolId ??= _readPositiveInt(
      params['schoolId'] ?? params['school'],
    );

    final rawTab = params['tab']?.trim();
    final rawDemo = params['demo']?.trim();

    return AppRouteInfo(
      routeName: resolvedRoute,
      queryParameters: Map<String, String>.unmodifiable(params),
      tab: (rawTab != null && rawTab.isNotEmpty) ? rawTab : null,
      schoolId: schoolId,
      studentId: studentId,
      exploreSchoolId: exploreSchoolId,
      demoRole: (rawDemo != null && rawDemo.isNotEmpty) ? rawDemo : null,
    );
  }

  static String? _cleanRoutePath(String? raw) {
    if (raw == null) return null;
    var cleaned = raw.trim();
    if (cleaned.startsWith('#')) {
      cleaned = cleaned.substring(1).trim();
    }
    final queryIndex = cleaned.indexOf('?');
    if (queryIndex >= 0) {
      cleaned = cleaned.substring(0, queryIndex);
    }
    final hashIndex = cleaned.indexOf('#');
    if (hashIndex >= 0) {
      cleaned = cleaned.substring(0, hashIndex);
    }
    if (cleaned.isEmpty) return null;
    if (!cleaned.startsWith('/')) {
      cleaned = '/$cleaned';
    }
    while (cleaned.length > 1 && cleaned.endsWith('/')) {
      cleaned = cleaned.substring(0, cleaned.length - 1);
    }
    return cleaned;
  }

  static int? _extractExploreSchoolId(String? cleanPath) {
    if (cleanPath == null || !cleanPath.startsWith('$explore/')) {
      return null;
    }
    final tail = cleanPath.substring(explore.length + 1);
    final firstSegment = tail.split('/').firstOrNull?.trim() ?? '';
    return _readPositiveInt(firstSegment);
  }

  static int? _readPositiveInt(String? raw) {
    if (raw == null) return null;
    final parsed = int.tryParse(raw.trim());
    return (parsed != null && parsed > 0) ? parsed : null;
  }
}
