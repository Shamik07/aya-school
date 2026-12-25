import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_aya/core/api/api_exception.dart';
import 'package:flutter_aya/core/api/aya_api_client.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

void main() {
  group('AyaApiClient', () {
    test(
      'normalizes base URL, attaches Bearer token, and parses JSON',
      () async {
        late http.Request captured;
        final client = AyaApiClient(
          baseUrl: 'https://api.aya.shamik.app///',
          httpClient: MockClient((request) async {
            captured = request;
            return http.Response(
              jsonEncode({'status': 'ok'}),
              200,
              headers: {'content-type': 'application/json'},
            );
          }),
        );
        await client.setToken('tok-123');

        final res = await client.getJson('/api/v1/health');
        expect(res['status'], 'ok');
        expect(
          captured.url.toString(),
          'https://api.aya.shamik.app/api/v1/health',
        );
        expect(captured.headers['authorization'], 'Bearer tok-123');
      },
    );

    test(
      'parses standard error envelope and triggers session expiry on 401',
      () async {
        var expiredCount = 0;
        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          onSessionExpired: () => expiredCount += 1,
          httpClient: MockClient((_) async {
            return http.Response(
              jsonEncode({
                'error': {
                  'code': 'session_revoked',
                  'message': 'Session has been revoked.',
                  'details': <String, dynamic>{},
                },
              }),
              401,
            );
          }),
        );
        await client.setToken('expired-tok');

        await expectLater(
          client.getJson('/api/v1/auth/me'),
          throwsA(
            isA<ApiException>()
                .having((e) => e.statusCode, 'statusCode', 401)
                .having((e) => e.code, 'code', 'session_revoked'),
          ),
        );
        expect(expiredCount, 1);
        expect(await client.readStoredToken(), isNull);
      },
    );
  });
}
