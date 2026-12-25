import 'aya_api_client.dart';

TokenStore createPlatformTokenStore([String apiBaseUrl = '']) =>
    MemoryTokenStore();

void clearDemoQueryParam() {}
