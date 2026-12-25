import 'server_url_store.dart';

ServerUrlStore createPlatformServerUrlStore() => MemoryServerUrlStore();

String? readBrowserOrigin() => null;

Future<ConnectLinkPayload?> consumeInitialConnectLink() async => null;

String? readServerQueryParam() => null;

void clearServerQueryParam() {}
