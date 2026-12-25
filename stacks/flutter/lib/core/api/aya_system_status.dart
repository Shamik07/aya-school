import 'package:flutter/foundation.dart';

import '../auth/session.dart';
import '../config/app_config.dart';

/// Reactive root system guard state (`DESIGN.md` §4.6, `SPEC.md` §4.7):
/// - Offline / Unreachable banner + session-scoped read-only cache
/// - System Maintenance (`HTTP 503` / `X-Aya-Maintenance`)
/// - Mandatory & Optional App Update (`UpdateCheck` vs `AppConfig.appBuildNumber`)
/// - Session Expired (`HTTP 401`) re-auth prompt
final class AyaSystemStatusNotifier extends ChangeNotifier {
  AyaSystemStatusNotifier({int? currentBuildNumber})
    : currentBuildNumber = currentBuildNumber ?? AppConfig.appBuildNumber;

  final int currentBuildNumber;

  bool _isOffline = false;
  String? _maintenanceMessage;
  int? _maintenanceRetryAfterSeconds;
  int? _minAppVersion;
  int? _currentAppVersion;
  bool _updateBannerDismissed = false;
  bool _sessionExpiredPending = false;

  final Map<String, Object?> _sessionCache = <String, Object?>{};

  bool get isOffline => _isOffline;
  String? get maintenanceMessage => _maintenanceMessage;
  int? get maintenanceRetryAfterSeconds => _maintenanceRetryAfterSeconds;
  int? get minAppVersion => _minAppVersion;
  int? get currentAppVersion => _currentAppVersion;
  bool get updateBannerDismissed => _updateBannerDismissed;
  bool get sessionExpiredPending => _sessionExpiredPending;

  bool get isMaintenance => _maintenanceMessage != null;

  bool get isUpdateRequired =>
      _minAppVersion != null && currentBuildNumber < _minAppVersion!;

  bool get isUpdateOptional =>
      !isUpdateRequired &&
      !_updateBannerDismissed &&
      _currentAppVersion != null &&
      currentBuildNumber < _currentAppVersion!;

  static String cacheScopeFor(Session? session) {
    if (session == null) return 'anon:0:none:0';
    return '${session.user.userId}:'
        '${session.activeContext.schoolId ?? 0}:'
        '${session.activeContext.role.wireValue}:'
        '${session.activeContext.studentId ?? 0}';
  }

  void writeCache(String scopeKey, String endpointKey, Object? value) {
    _sessionCache['$scopeKey|$endpointKey'] = value;
  }

  T? readCache<T>(String scopeKey, String endpointKey) {
    final val = _sessionCache['$scopeKey|$endpointKey'];
    return val is T ? val : null;
  }

  void clearCache() {
    if (_sessionCache.isNotEmpty) {
      _sessionCache.clear();
    }
  }

  void markOffline() {
    if (_isOffline) return;
    _isOffline = true;
    notifyListeners();
  }

  void markOnline() {
    var changed = false;
    if (_isOffline) {
      _isOffline = false;
      changed = true;
    }
    if (_maintenanceMessage != null) {
      _maintenanceMessage = null;
      _maintenanceRetryAfterSeconds = null;
      changed = true;
    }
    if (changed) notifyListeners();
  }

  void setMaintenance(String message, {int? retryAfterSeconds}) {
    _maintenanceMessage =
        message.trim().isEmpty
            ? 'Aya is undergoing brief scheduled maintenance.'
            : message.trim();
    _maintenanceRetryAfterSeconds = retryAfterSeconds;
    _isOffline = false;
    notifyListeners();
  }

  void clearMaintenance() {
    if (_maintenanceMessage == null && _maintenanceRetryAfterSeconds == null) {
      return;
    }
    _maintenanceMessage = null;
    _maintenanceRetryAfterSeconds = null;
    notifyListeners();
  }

  void applyHealthPayload(Map<String, dynamic> json) {
    var changed = false;
    if (_isOffline) {
      _isOffline = false;
      changed = true;
    }

    final isMaint = json['maintenance'] == true;
    if (isMaint) {
      _maintenanceMessage =
          (json['message'] as String?)?.trim() ??
          'Aya is undergoing brief scheduled maintenance.';
      _maintenanceRetryAfterSeconds = _readIntOrNull(json['retry_after']);
      changed = true;
    } else if (_maintenanceMessage != null) {
      _maintenanceMessage = null;
      _maintenanceRetryAfterSeconds = null;
      changed = true;
    }

    final nextMin = _readIntOrNull(json['min_app_version']);
    final nextCurrent = _readIntOrNull(json['current_app_version']);
    if (nextMin != _minAppVersion) {
      _minAppVersion = nextMin;
      changed = true;
    }
    if (nextCurrent != _currentAppVersion) {
      _currentAppVersion = nextCurrent;
      if (nextCurrent != null && currentBuildNumber < nextCurrent) {
        _updateBannerDismissed = false;
      }
      changed = true;
    }

    if (changed) notifyListeners();
  }

  void dismissOptionalUpdate() {
    if (_updateBannerDismissed) return;
    _updateBannerDismissed = true;
    notifyListeners();
  }

  void markSessionExpired() {
    clearCache();
    if (_sessionExpiredPending) return;
    _sessionExpiredPending = true;
    notifyListeners();
  }

  void clearSessionExpired() {
    if (!_sessionExpiredPending) return;
    _sessionExpiredPending = false;
    notifyListeners();
  }

  int? _readIntOrNull(Object? raw) {
    if (raw is int) return raw;
    if (raw is num) return raw.toInt();
    if (raw is String) return int.tryParse(raw.trim());
    return null;
  }
}
