import 'dart:convert';
import 'dart:io';

import 'package:flutter/services.dart';
import 'package:path_provider/path_provider.dart';

import 'server_url_store.dart';

const String _kServerConfigFilename = 'aya_server_config.json';

/// File-backed [ServerUrlStore] for Android, iOS, macOS, Linux, and Windows.
/// Falls back cleanly to in-memory storage if `path_provider` is unavailable
/// (for example in unit tests running without platform channels).
final class IoServerUrlStore implements ServerUrlStore {
  IoServerUrlStore({Directory? directory}) : _overrideDirectory = directory;

  final Directory? _overrideDirectory;
  File? _configFile;
  String? _serverUrl;
  bool _allowInsecureLan = false;
  bool _hasSeenOnboarding = false;
  bool _initialized = false;

  @override
  Future<void> init() async {
    if (_initialized && _configFile != null) return;
    _initialized = true;
    try {
      final dir = _overrideDirectory ?? await getApplicationSupportDirectory();
      final file = File(
        '${dir.path}${Platform.pathSeparator}$_kServerConfigFilename',
      );
      _configFile = file;
      if (file.existsSync()) {
        final raw = file.readAsStringSync();
        if (raw.trim().isNotEmpty) {
          final decoded = jsonDecode(raw);
          if (decoded is Map<String, dynamic>) {
            final rawUrl = decoded['serverUrl'];
            if (rawUrl is String && rawUrl.trim().isNotEmpty) {
              _serverUrl = rawUrl.trim();
            } else {
              _serverUrl = null;
            }
            final rawLan = decoded['allowInsecureLan'];
            if (rawLan is bool) {
              _allowInsecureLan = rawLan;
            }
            final rawOnboarding = decoded['hasSeenOnboarding'];
            if (rawOnboarding is bool) {
              _hasSeenOnboarding = rawOnboarding;
            }
          }
        }
      }
    } on MissingPluginException {
      // Headless VM tests without platform channels stay in-memory safely.
    } catch (_) {
      // Corrupt config or restricted filesystem degrades gracefully.
    }
  }

  @override
  String? readServerUrl() => _serverUrl;

  @override
  void writeServerUrl(String? url) {
    _serverUrl = (url == null || url.trim().isEmpty) ? null : url.trim();
    _persistSync();
  }

  @override
  bool readAllowInsecureLan() => _allowInsecureLan;

  @override
  void writeAllowInsecureLan(bool allow) {
    _allowInsecureLan = allow;
    _persistSync();
  }

  @override
  bool readHasSeenOnboarding() => _hasSeenOnboarding;

  @override
  void writeHasSeenOnboarding(bool seen) {
    _hasSeenOnboarding = seen;
    _persistSync();
  }

  void _persistSync() {
    final file = _configFile;
    if (file == null) return;
    try {
      file.parent.createSync(recursive: true);
      final tmpFile = File('${file.path}.tmp');
      final encoded = jsonEncode(<String, dynamic>{
        'serverUrl': _serverUrl,
        'allowInsecureLan': _allowInsecureLan,
        'hasSeenOnboarding': _hasSeenOnboarding,
      });
      tmpFile.writeAsStringSync(encoded, flush: true);
      tmpFile.renameSync(file.path);
    } catch (_) {
      // Preserve in-memory state if disk persistence fails.
    }
  }
}

ServerUrlStore createPlatformServerUrlStore() => IoServerUrlStore();

String? readBrowserOrigin() => null;

Future<ConnectLinkPayload?> consumeInitialConnectLink() async => null;

String? readServerQueryParam() => null;

void clearServerQueryParam() {}
