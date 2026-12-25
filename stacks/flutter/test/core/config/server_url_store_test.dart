import 'dart:io';

import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_aya/core/api/platform_token_store.dart';
import 'package:flutter_aya/core/api/platform_token_store_io.dart';
import 'package:flutter_aya/core/config/server_url_store.dart';
import 'package:flutter_aya/core/config/server_url_store_io.dart';

void main() {
  group('IoServerUrlStore', () {
    test(
      'persists serverUrl and allowInsecureLan atomically across instances',
      () async {
        final tempDir = await Directory.systemTemp.createTemp('aya_url_store_');
        addTearDown(() async {
          if (tempDir.existsSync()) {
            await tempDir.delete(recursive: true);
          }
        });

        final storeA = IoServerUrlStore(directory: tempDir);
        await storeA.init();
        expect(storeA.readServerUrl(), isNull);
        expect(storeA.readAllowInsecureLan(), isFalse);

        storeA.writeServerUrl('https://school.example.edu');
        storeA.writeAllowInsecureLan(true);

        final configFile = File('${tempDir.path}/aya_server_config.json');
        final tmpFile = File('${tempDir.path}/aya_server_config.json.tmp');
        expect(configFile.existsSync(), isTrue);
        expect(tmpFile.existsSync(), isFalse);

        final storeB = IoServerUrlStore(directory: tempDir);
        await storeB.init();
        expect(storeB.readServerUrl(), 'https://school.example.edu');
        expect(storeB.readAllowInsecureLan(), isTrue);

        storeB.writeServerUrl(null);
        storeB.writeAllowInsecureLan(false);

        final storeC = IoServerUrlStore(directory: tempDir);
        await storeC.init();
        expect(storeC.readServerUrl(), isNull);
        expect(storeC.readAllowInsecureLan(), isFalse);
      },
    );

    test('degrades cleanly on MissingPluginException and corrupt JSON', () async {
      // Without platform channel bindings, init() falls back to memory cleanly.
      final fallbackStore = IoServerUrlStore();
      await fallbackStore.init();
      fallbackStore.writeServerUrl('https://fallback.example.edu');
      expect(fallbackStore.readServerUrl(), 'https://fallback.example.edu');

      final tempDir = await Directory.systemTemp.createTemp('aya_corrupt_');
      addTearDown(() async {
        if (tempDir.existsSync()) {
          await tempDir.delete(recursive: true);
        }
      });
      final corruptFile = File('${tempDir.path}/aya_server_config.json');
      corruptFile.writeAsStringSync('{not valid json');

      final corruptStore = IoServerUrlStore(directory: tempDir);
      await corruptStore.init();
      expect(corruptStore.readServerUrl(), isNull);
      expect(corruptStore.readAllowInsecureLan(), isFalse);
    });
  });

  group('ConnectLinkPayload & buildConnectUrl', () {
    test(
      'parses web query, fragment pairing, custom scheme, bare URLs, and raw tokens',
      () {
        final webQuery = ConnectLinkPayload.tryParse(
          'https://aya.shamik.app/app/?server=https%3A%2F%2Fschool.example.edu%2F',
        );
        expect(webQuery?.serverUrl, 'https://school.example.edu');
        expect(webQuery?.pairingToken, isNull);

        final webFrag = ConnectLinkPayload.tryParse(
          'https://aya.shamik.app/app/#/?server=https%3A%2F%2Fschool.example.edu&pair=tok_abc123',
        );
        expect(webFrag?.serverUrl, 'https://school.example.edu');
        expect(webFrag?.pairingToken, 'tok_abc123');

        // `?pair=` query param is NOT honored on https:// URLs (only fragment).
        final webQueryPairIgnored = ConnectLinkPayload.tryParse(
          'https://aya.shamik.app/app/?server=https%3A%2F%2Fschool.example.edu&pair=leaked_query_tok',
        );
        expect(webQueryPairIgnored?.serverUrl, 'https://school.example.edu');
        expect(webQueryPairIgnored?.pairingToken, isNull);

        final customFrag = ConnectLinkPayload.tryParse(
          'aya://connect?server=https%3A%2F%2Fschool.example.edu#pair=tok_native_1',
        );
        expect(customFrag?.serverUrl, 'https://school.example.edu');
        expect(customFrag?.pairingToken, 'tok_native_1');

        final customQueryFallback = ConnectLinkPayload.tryParse(
          'aya://connect?server=https%3A%2F%2Fschool.example.edu&pair=tok_native_2',
        );
        expect(customQueryFallback?.serverUrl, 'https://school.example.edu');
        expect(customQueryFallback?.pairingToken, 'tok_native_2');

        final sameOriginRouteFrag = ConnectLinkPayload.tryParse(
          '#/?pair=tok_same_origin_1',
        );
        expect(sameOriginRouteFrag?.serverUrl, isNull);
        expect(sameOriginRouteFrag?.pairingToken, 'tok_same_origin_1');

        final sameOriginBareFrag = ConnectLinkPayload.tryParse(
          '#pair=tok_same_origin_2',
        );
        expect(sameOriginBareFrag?.serverUrl, isNull);
        expect(sameOriginBareFrag?.pairingToken, 'tok_same_origin_2');

        final bareOrigin = ConnectLinkPayload.tryParse(
          'https://campus.example.org///',
        );
        expect(bareOrigin?.serverUrl, 'https://campus.example.org');
        expect(bareOrigin?.pairingToken, isNull);

        final rawToken = ConnectLinkPayload.tryParse(
          '0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef',
        );
        expect(rawToken?.serverUrl, isNull);
        expect(
          rawToken?.pairingToken,
          '0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef',
        );

        expect(ConnectLinkPayload.tryParse(''), isNull);
        expect(ConnectLinkPayload.tryParse('short-token'), isNull);
        expect(ConnectLinkPayload.tryParse('ftp://school.example.edu'), isNull);
        expect(
          ConnectLinkPayload.tryParse('aya://other?server=https://x.com'),
          isNull,
        );
      },
    );

    test(
      'buildConnectUrl emits query for School Connect and fragment for Pairing',
      () {
        final connectOnly = buildConnectUrl(
          serverUrl: 'https://school.example.edu/',
        );
        expect(
          connectOnly,
          'https://aya.shamik.app/app/?server=https%3A%2F%2Fschool.example.edu',
        );

        final pairing = buildConnectUrl(
          serverUrl: 'https://school.example.edu/',
          pairingToken: 'secret_pair_token_123',
          webAppOrigin: 'https://portal.school.edu/',
        );
        expect(
          pairing,
          'https://portal.school.edu/app/#/?server=https%3A%2F%2Fschool.example.edu&pair=secret_pair_token_123',
        );
        // Round-trip verification.
        final parsed = ConnectLinkPayload.tryParse(pairing);
        expect(parsed?.serverUrl, 'https://school.example.edu');
        expect(parsed?.pairingToken, 'secret_pair_token_123');
      },
    );
  });

  group('OriginScopedTokenStore', () {
    test(
      'isolates tokens across different server origins and normalizes defaults',
      () async {
        final backingStorage = <String, String>{};

        OriginScopedTokenStore storeFor(String origin) =>
            OriginScopedTokenStore(
              apiBaseUrl: origin,
              readRaw: (key) => backingStorage[key],
              writeRaw: (key, value) => backingStorage[key] = value,
              removeRaw: (key) => backingStorage.remove(key),
            );

        final originA = storeFor('https://school-a.example.edu:443/');
        final originACanonical = storeFor('HTTPS://SCHOOL-A.EXAMPLE.EDU');
        final originB = storeFor('https://school-b.example.edu');

        await originA.writeToken('token-for-school-a');
        expect(await originA.readToken(), 'token-for-school-a');
        expect(await originACanonical.readToken(), 'token-for-school-a');

        // Different origin reading shared sessionStorage must receive null!
        expect(await originB.readToken(), isNull);

        // Legacy unscoped raw string in sessionStorage must also fail closed.
        backingStorage[OriginScopedTokenStore.defaultStorageKey] =
            'legacy-unscoped-token';
        expect(await originA.readToken(), isNull);

        await originB.writeToken('token-for-school-b');
        expect(await originB.readToken(), 'token-for-school-b');
        expect(await originA.readToken(), isNull);

        await originB.writeToken(null);
        expect(await originB.readToken(), isNull);
      },
    );
  });

  group('SecureTokenStore', () {
    test(
      'persists origin-scoped tokens across instances and degrades cleanly without plugin',
      () async {
        // Without mock platform instance, MissingPluginException degrades to memory.
        final fallbackStore = SecureTokenStore('https://fallback.example.edu');
        expect(await fallbackStore.readToken(), isNull);
        await fallbackStore.writeToken('mem-tok-1');
        expect(await fallbackStore.readToken(), 'mem-tok-1');
        await fallbackStore.writeToken(null);
        expect(await fallbackStore.readToken(), isNull);

        FlutterSecureStorage.setMockInitialValues(<String, String>{});

        final schoolA = SecureTokenStore('https://school-a.example.edu:443/');
        final schoolACanonical = SecureTokenStore(
          'HTTPS://SCHOOL-A.EXAMPLE.EDU',
        );
        final schoolB = SecureTokenStore('https://school-b.example.edu');

        await schoolA.writeToken('secure-tok-a');
        expect(await schoolACanonical.readToken(), 'secure-tok-a');
        expect(await schoolB.readToken(), isNull);

        // Fresh instance reads persisted value from mock secure storage.
        final relaunchedA = SecureTokenStore('https://school-a.example.edu');
        expect(await relaunchedA.readToken(), 'secure-tok-a');

        await relaunchedA.writeToken(null);
        expect(await schoolA.readToken(), isNull);

        // Legacy unscoped raw token must fail closed.
        FlutterSecureStorage.setMockInitialValues(<String, String>{
          OriginScopedTokenStore.defaultStorageKey: 'legacy-unscoped-token',
        });
        final afterLegacy = SecureTokenStore('https://school-a.example.edu');
        expect(await afterLegacy.readToken(), isNull);
      },
    );
  });
}
