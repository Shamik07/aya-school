import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_aya/core/config/server_probe.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

void main() {
  group('ServerProbe', () {
    test('returns ServerProbeResult on 200 ok Aya health payload', () async {
      final probe = ServerProbe(
        httpClient: MockClient((request) async {
          expect(
            request.url.toString(),
            'https://school.example.edu/api/v1/health',
          );
          return http.Response(
            jsonEncode({
              'status': 'ok',
              'service': 'aya-php',
              'api_protocol_version': 1,
              'server_name': 'Greenwood High',
              'school_display_name': 'Greenwood Academy',
              'pairing_enabled': true,
              'oidc_enabled': true,
              'push_enabled': false,
            }),
            200,
          );
        }),
      );

      final outcome = await probe.probe('https://school.example.edu///');
      expect(outcome.isSuccess, isTrue);
      expect(outcome.result?.serverUrl, 'https://school.example.edu');
      expect(outcome.result?.service, 'aya-php');
      expect(outcome.result?.apiProtocolVersion, 1);
      expect(outcome.result?.serverName, 'Greenwood High');
      expect(outcome.result?.schoolDisplayName, 'Greenwood Academy');
      expect(outcome.result?.pairingEnabled, isTrue);
      expect(outcome.result?.oidcEnabled, isTrue);
      expect(outcome.result?.pushEnabled, isFalse);
    });

    test('detects 503 system_maintenance before service check', () async {
      final probe = ServerProbe(
        httpClient: MockClient((_) async {
          return http.Response(
            jsonEncode({
              'error': {
                'code': 'system_maintenance',
                'message': 'Nightly backup in progress.',
                'details': <String, dynamic>{},
              },
            }),
            503,
            headers: const {'x-aya-maintenance': 'true'},
          );
        }),
      );

      final outcome = await probe.probe('https://school.example.edu');
      expect(outcome.isSuccess, isFalse);
      expect(outcome.failureKind, ServerProbeFailureKind.maintenance);
      expect(outcome.errorMessage, 'Nightly backup in progress.');
    });

    test('rejects non-Aya or incompatible server responses', () async {
      final nonAyaProbe = ServerProbe(
        httpClient: MockClient((_) async {
          return http.Response(
            jsonEncode({'status': 'ok', 'service': 'nginx-other'}),
            200,
          );
        }),
      );
      final nonAya = await nonAyaProbe.probe('https://school.example.edu');
      expect(nonAya.isSuccess, isFalse);
      expect(nonAya.failureKind, ServerProbeFailureKind.incompatibleServer);

      final badVersionProbe = ServerProbe(
        httpClient: MockClient((_) async {
          return http.Response(
            jsonEncode({
              'status': 'ok',
              'service': 'aya-php',
              'api_protocol_version': 99,
            }),
            200,
          );
        }),
      );
      final badVersion = await badVersionProbe.probe(
        'https://school.example.edu',
      );
      expect(badVersion.isSuccess, isFalse);
      expect(badVersion.failureKind, ServerProbeFailureKind.incompatibleServer);

      final htmlProbe = ServerProbe(
        httpClient: MockClient(
          (_) async => http.Response('<html>404</html>', 404),
        ),
      );
      final htmlOutcome = await htmlProbe.probe('https://school.example.edu');
      expect(htmlOutcome.isSuccess, isFalse);
      expect(
        htmlOutcome.failureKind,
        ServerProbeFailureKind.incompatibleServer,
      );
    });

    test(
      'classifies URL policy violations before making network requests',
      () async {
        var networkCalled = false;
        final probe = ServerProbe(
          httpClient: MockClient((_) async {
            networkCalled = true;
            return http.Response('{}', 200);
          }),
        );

        final invalid = await probe.probe('https://school.edu@evil.tld');
        expect(invalid.failureKind, ServerProbeFailureKind.invalidUrl);
        expect(networkCalled, isFalse);

        final httpsReq = await probe.probe('http://192.168.1.50:8080');
        expect(httpsReq.failureKind, ServerProbeFailureKind.httpsRequired);
        expect(networkCalled, isFalse);

        final publicHttp = await probe.probe(
          'http://example.com',
          allowInsecureLan: true,
        );
        expect(
          publicHttp.failureKind,
          ServerProbeFailureKind.publicHttpRejected,
        );
        expect(networkCalled, isFalse);
      },
    );

    test('maps timeout and client exceptions to corsOrNetworkError', () async {
      final timeoutProbe = ServerProbe(
        timeout: const Duration(milliseconds: 20),
        httpClient: MockClient((_) async {
          await Future<void>.delayed(const Duration(milliseconds: 100));
          return http.Response('{}', 200);
        }),
      );
      final timeoutOutcome = await timeoutProbe.probe(
        'https://school.example.edu',
      );
      expect(
        timeoutOutcome.failureKind,
        ServerProbeFailureKind.corsOrNetworkError,
      );

      final errorProbe = ServerProbe(
        httpClient: MockClient((_) async {
          throw http.ClientException('XMLHttpRequest error.');
        }),
      );
      final errorOutcome = await errorProbe.probe('https://school.example.edu');
      expect(
        errorOutcome.failureKind,
        ServerProbeFailureKind.corsOrNetworkError,
      );
    });
  });
}
