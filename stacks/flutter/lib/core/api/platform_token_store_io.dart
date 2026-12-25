import 'dart:convert';

import 'package:flutter/services.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';

import 'aya_api_client.dart';
import 'platform_token_store.dart';

const FlutterSecureStorage _defaultSecureStorage = FlutterSecureStorage(
  aOptions: AndroidOptions(resetOnError: true),
  iOptions: IOSOptions(
    accessibility: KeychainAccessibility.first_unlock_this_device,
  ),
  mOptions: MacOsOptions(
    accessibility: KeychainAccessibility.first_unlock_this_device,
    // Login keychain works in both ad-hoc/unsigned dev builds and signed builds
    // without requiring keychain-access-groups provisioning.
    usesDataProtectionKeychain: false,
  ),
);

/// OS-encrypted, origin-scoped [TokenStore] for Android, iOS, macOS, Linux,
/// and Windows backed by `flutter_secure_storage`.
///
/// Falls back cleanly to in-memory storage if the platform channel is
/// unavailable (for example in headless VM unit tests).
final class SecureTokenStore implements TokenStore {
  SecureTokenStore([
    String apiBaseUrl = '',
    FlutterSecureStorage? storage,
    this.storageKey = OriginScopedTokenStore.defaultStorageKey,
  ]) : origin = normalizeTokenOrigin(apiBaseUrl),
       _storage = storage ?? _defaultSecureStorage;

  final String origin;
  final String storageKey;
  final FlutterSecureStorage _storage;
  String? _fallbackEncoded;

  @override
  Future<String?> readToken() async {
    String? raw;
    try {
      raw = await _storage.read(key: storageKey);
      _fallbackEncoded = raw;
    } on MissingPluginException {
      raw = _fallbackEncoded;
    } on PlatformException {
      raw = _fallbackEncoded;
    } catch (_) {
      raw = _fallbackEncoded;
    }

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
      _fallbackEncoded = null;
      try {
        await _storage.delete(key: storageKey);
      } on MissingPluginException {
        // Headless VM tests without platform channels stay in-memory safely.
      } on PlatformException {
        // Keep in-memory state cleared even if secure storage throws.
      } catch (_) {
        // Keep in-memory state cleared even if secure storage throws.
      }
      return;
    }

    final encoded = jsonEncode(<String, String>{
      'origin': origin,
      'token': normalized,
    });
    _fallbackEncoded = encoded;
    try {
      await _storage.write(key: storageKey, value: encoded);
    } on MissingPluginException {
      // Headless VM tests without platform channels stay in-memory safely.
    } on PlatformException {
      // Keep token usable in memory for this session if keystore write fails.
    } catch (_) {
      // Keep token usable in memory for this session if keystore write fails.
    }
  }
}

TokenStore createPlatformTokenStore([String apiBaseUrl = '']) =>
    SecureTokenStore(apiBaseUrl);

void clearDemoQueryParam() {}
