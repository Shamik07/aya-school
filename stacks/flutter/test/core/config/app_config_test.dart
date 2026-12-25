import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_aya/app/demo_account.dart';
import 'package:flutter_aya/app/routes.dart';
import 'package:flutter_aya/core/api/platform_token_store.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/config/app_config.dart';
import 'package:flutter_aya/core/config/server_url_store.dart';

void main() {
  group('AppConfig', () {
    test('normalizes trailing slashes from AYA_API_BASE_URL', () {
      final config = AppConfig.resolve(
        rawApiBaseUrl: 'https://school.example.edu///  ',
        useMockFlag: false,
        isReleaseMode: true,
      );

      expect(config.isConfigured, isTrue);
      expect(config.apiBaseUrl, 'https://school.example.edu');
      expect(config.useMock, isFalse);
      expect(
        AppConfig.buildApiUri(config.apiBaseUrl, '/api/v1/health').toString(),
        'https://school.example.edu/api/v1/health',
      );
    });

    test('fails closed in release mode when AYA_API_BASE_URL is empty', () {
      final config = AppConfig.resolve(
        rawApiBaseUrl: '',
        useMockFlag: true,
        isReleaseMode: true,
      );

      expect(config.isConfigured, isFalse);
      expect(config.useMock, isFalse);
      expect(config.configurationError, contains('AYA_API_BASE_URL'));
    });

    test(
      'fails closed in debug mode unless AYA_USE_MOCK or URL is explicit',
      () {
        final unconfigured = AppConfig.resolve(
          rawApiBaseUrl: '',
          useMockFlag: false,
          isReleaseMode: false,
        );
        expect(unconfigured.isConfigured, isFalse);
        expect(unconfigured.useMock, isFalse);

        final explicitMock = AppConfig.resolve(
          rawApiBaseUrl: '',
          useMockFlag: true,
          isReleaseMode: false,
        );
        expect(explicitMock.isConfigured, isTrue);
        expect(explicitMock.useMock, isTrue);
      },
    );

    test(
      'rejects invalid URL scheme, userinfo, query, fragment, and control chars',
      () {
        final badScheme = AppConfig.resolve(
          rawApiBaseUrl: 'ftp://school.example.edu',
          useMockFlag: false,
          isReleaseMode: false,
        );
        expect(badScheme.isConfigured, isFalse);
        expect(
          badScheme.configurationError,
          contains('Invalid AYA_API_BASE_URL'),
        );

        expect(
          AppConfig.validateBaseUrl('https://school.edu@evil.tld'),
          isNotNull,
        );
        expect(
          AppConfig.validateBaseUrl('https://user:pass@school.edu'),
          isNotNull,
        );
        expect(
          AppConfig.validateBaseUrl('https://school.example.edu?foo=bar'),
          isNotNull,
        );
        expect(
          AppConfig.validateBaseUrl('https://school.example.edu#frag'),
          isNotNull,
        );
        expect(
          AppConfig.validateBaseUrl('https://school.example.edu\x00'),
          isNotNull,
        );
        expect(
          AppConfig.validateBaseUrl('https://school\n.example.edu'),
          isNotNull,
        );
        expect(
          AppConfig.validateBaseUrl('https://school. example.edu'),
          isNotNull,
        );
      },
    );

    test(
      'enforces locked HTTP policy for loopback, LAN opt-in, and public hosts',
      () {
        // HTTPS always allowed.
        expect(AppConfig.isValidBaseUrl('https://school.example.edu'), isTrue);

        // Loopback & Android emulator auto-allowed without allowInsecureLan.
        expect(AppConfig.isValidBaseUrl('http://localhost:8080'), isTrue);
        expect(AppConfig.isValidBaseUrl('http://127.0.0.1:8080'), isTrue);
        expect(AppConfig.isValidBaseUrl('http://[::1]:8080'), isTrue);
        expect(AppConfig.isValidBaseUrl('http://10.0.2.2:8080'), isTrue);

        // Private LAN HTTP rejected by default.
        expect(AppConfig.isValidBaseUrl('http://192.168.1.50:8080'), isFalse);
        expect(AppConfig.isValidBaseUrl('http://10.0.0.12:8080'), isFalse);
        expect(AppConfig.isValidBaseUrl('http://172.16.4.10:8080'), isFalse);
        expect(AppConfig.isValidBaseUrl('http://169.254.1.10:8080'), isFalse);
        expect(
          AppConfig.isValidBaseUrl('http://[fd12:3456:789a::1]:8080'),
          isFalse,
        );
        expect(AppConfig.isValidBaseUrl('http://[fe80::1]:8080'), isFalse);
        expect(AppConfig.isValidBaseUrl('http://school.local:8080'), isFalse);
        expect(AppConfig.isValidBaseUrl('http://school.lan:8080'), isFalse);

        // Private LAN HTTP allowed ONLY when allowInsecureLan == true.
        expect(
          AppConfig.isValidBaseUrl(
            'http://192.168.1.50:8080',
            allowInsecureLan: true,
          ),
          isTrue,
        );
        expect(
          AppConfig.isValidBaseUrl(
            'http://10.20.30.40:8080',
            allowInsecureLan: true,
          ),
          isTrue,
        );
        expect(
          AppConfig.isValidBaseUrl(
            'http://172.16.0.1:8080',
            allowInsecureLan: true,
          ),
          isTrue,
        );
        expect(
          AppConfig.isValidBaseUrl(
            'http://172.31.255.254:8080',
            allowInsecureLan: true,
          ),
          isTrue,
        );
        expect(
          AppConfig.isValidBaseUrl(
            'http://169.254.10.20',
            allowInsecureLan: true,
          ),
          isTrue,
        );
        expect(
          AppConfig.isValidBaseUrl(
            'http://[fd12:3456:789a::1]:8080',
            allowInsecureLan: true,
          ),
          isTrue,
        );
        expect(
          AppConfig.isValidBaseUrl(
            'http://[fe80::1]:8080',
            allowInsecureLan: true,
          ),
          isTrue,
        );
        expect(
          AppConfig.isValidBaseUrl(
            'http://school.local:8080',
            allowInsecureLan: true,
          ),
          isTrue,
        );
        expect(
          AppConfig.isValidBaseUrl('http://school.lan', allowInsecureLan: true),
          isTrue,
        );

        // Public HTTP ALWAYS rejected even when allowInsecureLan == true.
        expect(
          AppConfig.isValidBaseUrl(
            'http://example.com',
            allowInsecureLan: true,
          ),
          isFalse,
        );
        expect(
          AppConfig.isValidBaseUrl('http://8.8.8.8', allowInsecureLan: true),
          isFalse,
        );
        expect(
          AppConfig.isValidBaseUrl('http://172.32.0.1', allowInsecureLan: true),
          isFalse,
        );
        expect(
          AppConfig.isValidBaseUrl(
            'http://172.15.255.255',
            allowInsecureLan: true,
          ),
          isFalse,
        );
        expect(
          AppConfig.isValidBaseUrl(
            'http://192.169.1.1',
            allowInsecureLan: true,
          ),
          isFalse,
        );
      },
    );

    test(
      'forces demoShowcase false on server override and preserves raw flag across reset',
      () {
        final showcaseEnabled = AppConfig.resolve(
          rawApiBaseUrl: 'https://aya.shamik.app',
          useMockFlag: false,
          isReleaseMode: true,
          demoShowcaseFlag: true,
        );
        expect(showcaseEnabled.isConfigured, isTrue);
        expect(showcaseEnabled.demoShowcase, isTrue);
        expect(showcaseEnabled.hasServerOverride, isFalse);

        final overridden = showcaseEnabled.withServerOverride(
          'https://campus.example.edu',
        );
        expect(overridden.hasServerOverride, isTrue);
        expect(overridden.apiBaseUrl, 'https://campus.example.edu');
        expect(overridden.demoShowcase, isFalse);

        // Resetting override restores raw demoShowcase flag.
        final reset = overridden.withServerOverride(null);
        expect(reset.hasServerOverride, isFalse);
        expect(reset.apiBaseUrl, 'https://aya.shamik.app');
        expect(reset.demoShowcase, isTrue);

        // Persisted override at startup also forces demoShowcase false.
        final startupOverride = AppConfig.resolve(
          rawApiBaseUrl: 'https://aya.shamik.app',
          useMockFlag: false,
          isReleaseMode: true,
          demoShowcaseFlag: true,
          overrideBaseUrl: 'https://campus.example.edu',
        );
        expect(startupOverride.hasServerOverride, isTrue);
        expect(startupOverride.demoShowcase, isFalse);
      },
    );

    test('propagates allowInsecureLan through withServerOverride', () {
      final base = AppConfig.resolve(
        rawApiBaseUrl: 'https://aya.shamik.app',
        useMockFlag: false,
        isReleaseMode: true,
      );
      final lanOverride = base.withServerOverride(
        'http://192.168.1.50:8080',
        allowInsecureLan: true,
      );
      expect(lanOverride.hasServerOverride, isTrue);
      expect(lanOverride.allowInsecureLan, isTrue);
      expect(lanOverride.apiBaseUrl, 'http://192.168.1.50:8080');

      final reset = lanOverride.withServerOverride(
        null,
        allowInsecureLan: false,
      );
      expect(reset.hasServerOverride, isFalse);
      expect(reset.allowInsecureLan, isFalse);
      expect(reset.apiBaseUrl, 'https://aya.shamik.app');
    });

    test(
      'sanitizes startup route names, demo role query aliases, and token store',
      () async {
        expect(
          AppRoutes.sanitizeRouteName('#/fees?tab=receipts'),
          AppRoutes.fees,
        );
        expect(AppRoutes.sanitizeRouteName('/messages/'), AppRoutes.messages);
        expect(AppRoutes.sanitizeRouteName('/?demo=teacher'), AppRoutes.signIn);
        expect(AppRoutes.sanitizeRouteName('   '), isNull);

        expect(
          DemoAccount.matchQueryRole('parent', DemoAccount.presets)?.identifier,
          MockAuthApi.guardianIdentifier,
        );
        expect(
          DemoAccount.matchQueryRole('kids', DemoAccount.presets)?.identifier,
          MockAuthApi.juniorIdentifier,
        );
        expect(
          DemoAccount.matchQueryRole('staff', DemoAccount.presets)?.identifier,
          MockAuthApi.staffRegistrarIdentifier,
        );

        final store = createPlatformTokenStore('https://aya.shamik.app');
        expect(await store.readToken(), isNull);
        await store.writeToken('session-tok-1');
        expect(await store.readToken(), 'session-tok-1');
        await store.writeToken(null);
        expect(await store.readToken(), isNull);
        clearDemoQueryParam();
      },
    );

    test(
      'supports same-origin web fallback and runtime school server override',
      () {
        final sameOrigin = AppConfig.resolve(
          rawApiBaseUrl: '',
          useMockFlag: false,
          isReleaseMode: true,
          sameOriginFlag: true,
          browserOrigin: 'https://aya.school.example.edu/',
        );
        expect(sameOrigin.isConfigured, isTrue);
        expect(sameOrigin.apiBaseUrl, 'https://aya.school.example.edu');
        expect(sameOrigin.hasServerOverride, isFalse);

        final overridden = sameOrigin.withServerOverride(
          'https://campus.example.org///',
        );
        expect(overridden.isConfigured, isTrue);
        expect(overridden.apiBaseUrl, 'https://campus.example.org');
        expect(overridden.defaultApiBaseUrl, 'https://aya.school.example.edu');
        expect(overridden.hasServerOverride, isTrue);

        final reset = overridden.withServerOverride(null);
        expect(reset.apiBaseUrl, 'https://aya.school.example.edu');
        expect(reset.hasServerOverride, isFalse);

        final invalidIgnored = AppConfig.resolve(
          rawApiBaseUrl: 'https://aya.school.example.edu',
          useMockFlag: false,
          isReleaseMode: true,
          overrideBaseUrl: 'ftp://bad.example.edu',
        );
        expect(invalidIgnored.isConfigured, isTrue);
        expect(invalidIgnored.apiBaseUrl, 'https://aya.school.example.edu');
        expect(invalidIgnored.hasServerOverride, isFalse);

        final urlStore = createPlatformServerUrlStore();
        expect(urlStore.readServerUrl(), isNull);
        urlStore.writeServerUrl('https://campus.example.org');
        expect(urlStore.readServerUrl(), 'https://campus.example.org');
        urlStore.writeAllowInsecureLan(true);
        expect(urlStore.readAllowInsecureLan(), isTrue);
        urlStore.writeServerUrl(null);
        urlStore.writeAllowInsecureLan(false);
        expect(urlStore.readServerUrl(), isNull);
        expect(urlStore.readAllowInsecureLan(), isFalse);
        expect(readBrowserOrigin(), isNull);
        expect(readServerQueryParam(), isNull);
        clearServerQueryParam();
      },
    );
  });
}
