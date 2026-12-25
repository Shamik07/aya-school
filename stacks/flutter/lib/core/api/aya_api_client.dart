import 'dart:async';
import 'dart:convert';
import 'dart:typed_data';

import 'package:http/http.dart' as http;

import '../config/app_config.dart';
import 'api_exception.dart';
import 'aya_system_status.dart';

abstract interface class TokenStore {
  Future<String?> readToken();
  Future<void> writeToken(String? token);
}

final class MemoryTokenStore implements TokenStore {
  String? _token;

  @override
  Future<String?> readToken() async => _token;

  @override
  Future<void> writeToken(String? token) async {
    _token = token;
  }
}

final class ApiBytesResponse {
  const ApiBytesResponse({
    required this.bytes,
    required this.headers,
    required this.statusCode,
  });

  final Uint8List bytes;
  final Map<String, String> headers;
  final int statusCode;

  String? header(String name) {
    final lower = name.toLowerCase();
    for (final entry in headers.entries) {
      if (entry.key.toLowerCase() == lower) {
        return entry.value;
      }
    }
    return null;
  }
}

/// Pure-Dart REST/OpenAPI HTTP client for `/api/v1/*`.
final class AyaApiClient {
  AyaApiClient({
    required String baseUrl,
    http.Client? httpClient,
    TokenStore? tokenStore,
    void Function()? onSessionExpired,
    this.systemStatus,
  }) : baseUrl = AppConfig.normalizeBaseUrl(baseUrl),
       _ownsHttp = httpClient == null,
       _http = httpClient ?? http.Client(),
       _tokens = tokenStore ?? MemoryTokenStore(),
       _onSessionExpired = onSessionExpired;

  final String baseUrl;
  final bool _ownsHttp;
  final http.Client _http;
  final TokenStore _tokens;
  final AyaSystemStatusNotifier? systemStatus;
  void Function()? _onSessionExpired;
  final List<void Function()> _sessionExpiredListeners = <void Function()>[];
  String? _bearerToken;
  int _sessionGeneration = 0;

  set onSessionExpired(void Function()? callback) {
    _onSessionExpired = callback;
  }

  void addSessionExpiredListener(void Function() listener) {
    if (!_sessionExpiredListeners.contains(listener)) {
      _sessionExpiredListeners.add(listener);
    }
  }

  void removeSessionExpiredListener(void Function() listener) {
    _sessionExpiredListeners.remove(listener);
  }

  Future<String?> readStoredToken() async {
    final token = _bearerToken ?? await _tokens.readToken();
    if (token != null && token.isNotEmpty) {
      _bearerToken = token;
      return token;
    }
    return null;
  }

  Future<void> setToken(String? token) async {
    _sessionGeneration += 1;
    _bearerToken = (token == null || token.isEmpty) ? null : token;
    await _tokens.writeToken(_bearerToken);
  }

  void close() {
    if (_ownsHttp) {
      _http.close();
    }
  }

  Future<Map<String, dynamic>> getJson(
    String path, {
    Map<String, String>? query,
    bool requireAuth = true,
  }) async {
    return _request(
      method: 'GET',
      path: path,
      query: query,
      requireAuth: requireAuth,
    );
  }

  Future<Map<String, dynamic>> postJson(
    String path,
    Map<String, dynamic> body, {
    bool requireAuth = true,
  }) async {
    return _request(
      method: 'POST',
      path: path,
      body: body,
      requireAuth: requireAuth,
    );
  }

  Future<Map<String, dynamic>> putJson(
    String path,
    Map<String, dynamic> body, {
    bool requireAuth = true,
  }) async {
    return _request(
      method: 'PUT',
      path: path,
      body: body,
      requireAuth: requireAuth,
    );
  }

  Future<Map<String, dynamic>> patchJson(
    String path,
    Map<String, dynamic> body, {
    bool requireAuth = true,
  }) async {
    return _request(
      method: 'PATCH',
      path: path,
      body: body,
      requireAuth: requireAuth,
    );
  }

  Future<Map<String, dynamic>> deleteJson(
    String path, {
    Map<String, String>? query,
    Map<String, dynamic>? body,
    bool requireAuth = true,
  }) async {
    return _request(
      method: 'DELETE',
      path: path,
      query: query,
      body: body,
      requireAuth: requireAuth,
    );
  }

  Future<Map<String, dynamic>> postMultipart(
    String path, {
    required String fileField,
    required String filename,
    required List<int> bytes,
    Map<String, String> fields = const <String, String>{},
    Map<String, String>? query,
    bool requireAuth = true,
  }) async {
    final generationAtStart = _sessionGeneration;
    final uri = AppConfig.buildApiUri(baseUrl, path, query);
    final request = http.MultipartRequest('POST', uri);
    request.headers['accept'] = 'application/json';
    if (requireAuth) {
      final token = await readStoredToken();
      if (token != null && token.isNotEmpty) {
        request.headers['authorization'] = 'Bearer $token';
      }
    }
    request.fields.addAll(fields);
    request.files.add(
      http.MultipartFile.fromBytes(fileField, bytes, filename: filename),
    );

    final http.Response response;
    try {
      final streamed = await _http
          .send(request)
          .timeout(const Duration(seconds: 30));
      response = await http.Response.fromStream(streamed);
    } catch (err) {
      _maybeMarkOffline(err);
      rethrow;
    }
    return _handleJsonResponse(
      response: response,
      requireAuth: requireAuth,
      generationAtStart: generationAtStart,
    );
  }

  Future<ApiBytesResponse> getBytes(
    String path, {
    Map<String, String>? query,
    bool requireAuth = true,
  }) async {
    final headers = <String, String>{'accept': '*/*'};
    final generationAtStart = _sessionGeneration;
    if (requireAuth) {
      final token = await readStoredToken();
      if (token != null && token.isNotEmpty) {
        headers['authorization'] = 'Bearer $token';
      }
    }

    final uri = AppConfig.buildApiUri(baseUrl, path, query);
    final http.Response response;
    try {
      response = await _http
          .get(uri, headers: headers)
          .timeout(const Duration(seconds: 30));
    } catch (err) {
      _maybeMarkOffline(err);
      rethrow;
    }

    if (response.statusCode == 401) {
      final decoded = _tryDecodeJsonMap(response.body);
      await _handleUnauthorized(
        requireAuth: requireAuth,
        generationAtStart: generationAtStart,
      );
      throw _buildException(response.statusCode, decoded, 'unauthenticated');
    }

    if (response.statusCode == 503) {
      final decoded = _tryDecodeJsonMap(response.body);
      _handleMaintenanceIfPresent(response, decoded);
      throw _buildException(
        response.statusCode,
        decoded,
        'service_unavailable',
      );
    }

    if (response.statusCode < 200 || response.statusCode >= 300) {
      final decoded = _tryDecodeJsonMap(response.body);
      throw _buildException(response.statusCode, decoded, 'request_failed');
    }

    systemStatus?.markOnline();
    return ApiBytesResponse(
      bytes: response.bodyBytes,
      headers: response.headers,
      statusCode: response.statusCode,
    );
  }

  Future<Map<String, dynamic>> _request({
    required String method,
    required String path,
    Map<String, String>? query,
    Map<String, dynamic>? body,
    required bool requireAuth,
  }) async {
    final headers = <String, String>{'accept': 'application/json'};
    final generationAtStart = _sessionGeneration;
    if (requireAuth) {
      final token = await readStoredToken();
      if (token != null && token.isNotEmpty) {
        headers['authorization'] = 'Bearer $token';
      }
    }

    final uri = AppConfig.buildApiUri(baseUrl, path, query);
    late final http.Response response;
    try {
      if (method == 'GET') {
        response = await _http
            .get(uri, headers: headers)
            .timeout(const Duration(seconds: 10));
      } else if (method == 'POST') {
        headers['content-type'] = 'application/json';
        response = await _http
            .post(
              uri,
              headers: headers,
              body: jsonEncode(body ?? const <String, dynamic>{}),
            )
            .timeout(const Duration(seconds: 10));
      } else if (method == 'PATCH') {
        headers['content-type'] = 'application/json';
        response = await _http
            .patch(
              uri,
              headers: headers,
              body: jsonEncode(body ?? const <String, dynamic>{}),
            )
            .timeout(const Duration(seconds: 10));
      } else if (method == 'DELETE') {
        if (body != null) {
          headers['content-type'] = 'application/json';
        }
        response = await _http
            .delete(
              uri,
              headers: headers,
              body: body == null ? null : jsonEncode(body),
            )
            .timeout(const Duration(seconds: 10));
      } else {
        throw UnsupportedError('Unsupported HTTP method $method');
      }
    } catch (err) {
      _maybeMarkOffline(err);
      rethrow;
    }

    return _handleJsonResponse(
      response: response,
      requireAuth: requireAuth,
      generationAtStart: generationAtStart,
    );
  }

  Future<Map<String, dynamic>> _handleJsonResponse({
    required http.Response response,
    required bool requireAuth,
    required int generationAtStart,
  }) async {
    final decoded = _tryDecodeJsonMap(response.body);

    if (response.statusCode == 401) {
      await _handleUnauthorized(
        requireAuth: requireAuth,
        generationAtStart: generationAtStart,
      );
      throw _buildException(response.statusCode, decoded, 'unauthenticated');
    }

    if (response.statusCode == 503) {
      _handleMaintenanceIfPresent(response, decoded);
      throw _buildException(
        response.statusCode,
        decoded,
        'service_unavailable',
      );
    }

    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw _buildException(response.statusCode, decoded, 'request_failed');
    }

    systemStatus?.markOnline();
    return decoded;
  }

  void _maybeMarkOffline(Object error) {
    if (error is http.ClientException ||
        error is TimeoutException ||
        error.runtimeType.toString().contains('SocketException') ||
        error.toString().contains('SocketException')) {
      systemStatus?.markOffline();
    }
  }

  void _handleMaintenanceIfPresent(
    http.Response response,
    Map<String, dynamic> decoded,
  ) {
    String? maintHeader;
    String? retryHeader;
    for (final entry in response.headers.entries) {
      final key = entry.key.toLowerCase();
      if (key == 'x-aya-maintenance') maintHeader = entry.value;
      if (key == 'retry-after') retryHeader = entry.value;
    }
    final err = decoded['error'];
    final errMap = err is Map<String, dynamic> ? err : null;
    final code = errMap?['code'] as String?;
    final details =
        errMap?['details'] is Map<String, dynamic>
            ? errMap!['details'] as Map<String, dynamic>
            : const <String, dynamic>{};

    final isMaint =
        (maintHeader?.toLowerCase() == 'true') ||
        code == 'system_maintenance' ||
        details['maintenance'] == true;
    if (!isMaint) return;

    final message =
        (errMap?['message'] as String?) ??
        'Aya is undergoing brief scheduled maintenance. Please retry shortly.';
    final rawRetry = details['retry_after'] ?? retryHeader;
    final retryAfter =
        rawRetry is int
            ? rawRetry
            : (rawRetry is num
                ? rawRetry.toInt()
                : int.tryParse(rawRetry?.toString() ?? ''));
    systemStatus?.setMaintenance(message, retryAfterSeconds: retryAfter);
  }

  Future<void> _handleUnauthorized({
    required bool requireAuth,
    required int generationAtStart,
  }) async {
    if (requireAuth && generationAtStart == _sessionGeneration) {
      final hadToken = _bearerToken != null;
      _sessionGeneration += 1;
      _bearerToken = null;
      await _tokens.writeToken(null);
      if (hadToken) {
        for (final listener in List<void Function()>.of(
          _sessionExpiredListeners,
        )) {
          listener();
        }
        _onSessionExpired?.call();
      }
    }
  }

  Map<String, dynamic> _tryDecodeJsonMap(String body) {
    if (body.trim().isEmpty) {
      return <String, dynamic>{};
    }
    try {
      final parsed = jsonDecode(body);
      if (parsed is Map<String, dynamic>) {
        return parsed;
      }
    } catch (_) {
      // Non-JSON error bodies fall back to status-based ApiException.
    }
    return <String, dynamic>{};
  }

  ApiException _buildException(
    int statusCode,
    Map<String, dynamic> payload,
    String fallbackCode,
  ) {
    final err = payload['error'];
    if (err is Map<String, dynamic>) {
      final code = (err['code'] as String?) ?? fallbackCode;
      final message =
          (err['message'] as String?) ?? 'Request failed ($statusCode).';
      final details =
          err['details'] is Map<String, dynamic>
              ? err['details'] as Map<String, dynamic>
              : const <String, dynamic>{};
      return ApiException(
        statusCode: statusCode,
        code: code,
        message: message,
        details: details,
      );
    }
    return ApiException(
      statusCode: statusCode,
      code: fallbackCode,
      message: 'Request failed ($statusCode).',
    );
  }
}
