import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';

import '../../core/config/app_config.dart';
import '../../core/config/server_probe.dart';
import '../../core/config/server_url_store.dart';

final class ServerConnectSelection {
  const ServerConnectSelection({
    required this.serverUrl,
    required this.allowInsecureLan,
    this.pairingToken,
    this.probeResult,
  });

  /// Normalized verified server origin, or `null` when resetting to default.
  final String? serverUrl;
  final bool allowInsecureLan;
  final String? pairingToken;
  final ServerProbeResult? probeResult;
}

abstract final class ServerConnectSheet {
  static Future<ServerConnectSelection?> show({
    required BuildContext context,
    String currentServerUrl = '',
    bool hasServerOverride = false,
    bool allowInsecureLan = false,
    bool isSignedIn = false,
    ServerProbe? serverProbe,
    ConnectLinkPayload? initialPayload,
    Future<String?> Function(BuildContext context)? onScanQr,
    @visibleForTesting bool? isWebOverride,
    @visibleForTesting String? browserOriginOverride,
  }) {
    return AppAdaptiveSheet.show<ServerConnectSelection>(
      context: context,
      title: 'School server',
      subtitle:
          'Verify and connect to a self-hosted Aya server before signing in.',
      maxDialogWidth: 560,
      builder:
          (sheetCtx) => _ServerConnectSheetBody(
            currentServerUrl: currentServerUrl,
            hasServerOverride: hasServerOverride,
            allowInsecureLan: allowInsecureLan,
            isSignedIn: isSignedIn,
            serverProbe: serverProbe ?? ServerProbe(),
            initialPayload: initialPayload,
            onScanQr: onScanQr,
            isWebOverride: isWebOverride ?? kIsWeb,
            browserOriginOverride: browserOriginOverride,
          ),
    );
  }
}

class _ServerConnectSheetBody extends StatefulWidget {
  const _ServerConnectSheetBody({
    required this.currentServerUrl,
    required this.hasServerOverride,
    required this.allowInsecureLan,
    required this.isSignedIn,
    required this.serverProbe,
    required this.initialPayload,
    required this.onScanQr,
    required this.isWebOverride,
    required this.browserOriginOverride,
  });

  final String currentServerUrl;
  final bool hasServerOverride;
  final bool allowInsecureLan;
  final bool isSignedIn;
  final ServerProbe serverProbe;
  final ConnectLinkPayload? initialPayload;
  final Future<String?> Function(BuildContext context)? onScanQr;
  final bool isWebOverride;
  final String? browserOriginOverride;

  @override
  State<_ServerConnectSheetBody> createState() =>
      _ServerConnectSheetBodyState();
}

class _ServerConnectSheetBodyState extends State<_ServerConnectSheetBody> {
  late final TextEditingController _inputCtrl;
  late bool _allowInsecureLan = widget.allowInsecureLan;
  String? _pairingToken;
  bool _isProbing = false;
  String? _probeError;
  ServerProbeFailureKind? _probeFailureKind;
  ServerProbeResult? _verifiedResult;

  @override
  void initState() {
    super.initState();
    final initial = widget.initialPayload;
    _pairingToken = initial?.pairingToken;
    final initialUrl =
        (initial != null && initial.hasServerUrl)
            ? initial.serverUrl!
            : widget.currentServerUrl;
    _inputCtrl = TextEditingController(text: initialUrl);

    if (initial != null) {
      if (initial.hasServerUrl) {
        WidgetsBinding.instance.addPostFrameCallback((_) {
          if (mounted) {
            unawaited(_probeUrl(initial.serverUrl!));
          }
        });
      } else if (initial.hasPairingToken &&
          widget.currentServerUrl.trim().isNotEmpty) {
        WidgetsBinding.instance.addPostFrameCallback((_) {
          if (mounted) {
            unawaited(_probeUrl(widget.currentServerUrl));
          }
        });
      }
    }
  }

  @override
  void dispose() {
    _inputCtrl.dispose();
    super.dispose();
  }

  Future<void> _applyRawInputAndProbe(String rawInput) async {
    if (_isProbing) return;
    final trimmed = rawInput.trim();
    if (trimmed.isEmpty) {
      if (_pairingToken != null &&
          _pairingToken!.isNotEmpty &&
          widget.currentServerUrl.trim().isNotEmpty) {
        await _probeUrl(widget.currentServerUrl);
        return;
      }
      setState(() {
        _probeError =
            'Enter a school server URL, connect link, or pairing code.';
        _probeFailureKind = ServerProbeFailureKind.invalidUrl;
      });
      return;
    }

    final parsed = ConnectLinkPayload.tryParse(trimmed);
    if (parsed == null) {
      await _probeUrl(trimmed);
      return;
    }

    if (parsed.hasServerUrl) {
      final isExplicitConnectLink =
          trimmed.startsWith('#') ||
          trimmed.startsWith('/#') ||
          trimmed.toLowerCase().startsWith('aya:') ||
          trimmed.contains('server=');
      if (isExplicitConnectLink) {
        _pairingToken = parsed.pairingToken;
      } else if (parsed.hasPairingToken) {
        _pairingToken = parsed.pairingToken;
      }
      _inputCtrl.text = parsed.serverUrl!;
      await _probeUrl(parsed.serverUrl!);
      return;
    }

    if (parsed.hasPairingToken) {
      setState(() {
        _pairingToken = parsed.pairingToken;
      });
      if (widget.currentServerUrl.trim().isNotEmpty) {
        _inputCtrl.text = widget.currentServerUrl;
        await _probeUrl(widget.currentServerUrl);
      } else {
        _inputCtrl.clear();
        setState(() {
          _probeError =
              'One-time pairing code detected. Enter your school server URL to continue.';
          _probeFailureKind = ServerProbeFailureKind.invalidUrl;
        });
      }
    }
  }

  Future<void> _probeUrl(String rawUrl) async {
    if (!mounted) return;
    setState(() {
      _isProbing = true;
      _probeError = null;
      _probeFailureKind = null;
      _verifiedResult = null;
    });

    final outcome = await widget.serverProbe.probe(
      rawUrl,
      allowInsecureLan: _allowInsecureLan,
    );
    if (!mounted) return;

    if (outcome.isSuccess) {
      setState(() {
        _isProbing = false;
        _probeError = null;
        _probeFailureKind = null;
        _verifiedResult = outcome.result;
      });
      return;
    }

    setState(() {
      _isProbing = false;
      _probeError = outcome.errorMessage ?? 'Could not verify school server.';
      _probeFailureKind = outcome.failureKind;
      _verifiedResult = null;
    });
  }

  Future<void> _handleScanQr() async {
    final scanner = widget.onScanQr;
    if (scanner == null || _isProbing) return;
    final scanned = await scanner(context);
    if (!mounted || scanned == null || scanned.trim().isEmpty) return;
    await _applyRawInputAndProbe(scanned);
  }

  String _formatHostPort(String serverUrl, {String fallback = ''}) {
    final normalized = AppConfig.normalizeBaseUrl(serverUrl);
    if (normalized.isEmpty) return fallback;
    final uri = Uri.tryParse(normalized);
    if (uri == null || uri.host.isEmpty) return normalized;
    final hasNonDefaultPort =
        uri.hasPort &&
        !((uri.scheme == 'https' && uri.port == 443) ||
            (uri.scheme == 'http' && uri.port == 80));
    return hasNonDefaultPort ? '${uri.host}:${uri.port}' : uri.host;
  }

  String _resolvedBrowserOrigin() {
    final override = widget.browserOriginOverride?.trim();
    if (override != null && override.isNotEmpty) return override;
    return readBrowserOrigin() ?? 'https://aya.shamik.app';
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final verified = _verifiedResult;

    if (verified != null) {
      return _buildConfirmationStep(
        context,
        theme: theme,
        scheme: scheme,
        surfaces: surfaces,
        verified: verified,
      );
    }

    final hasPairingToken =
        _pairingToken != null && _pairingToken!.trim().isNotEmpty;

    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        if (hasPairingToken) ...[
          DecoratedBox(
            decoration: BoxDecoration(
              color: surfaces.canvas,
              borderRadius: BorderRadius.circular(10),
              border: Border.all(color: surfaces.cardBorder),
            ),
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
              child: Row(
                children: [
                  const Expanded(
                    child: AppStatusBadge(
                      label: 'One-time sign-in link attached',
                      tone: AppStatusTone.warning,
                      icon: Icons.key_outlined,
                    ),
                  ),
                  TextButton(
                    style: TextButton.styleFrom(
                      minimumSize: const Size(0, 30),
                      padding: const EdgeInsets.symmetric(horizontal: 8),
                    ),
                    onPressed:
                        _isProbing
                            ? null
                            : () => setState(() => _pairingToken = null),
                    child: const Text('Clear'),
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 12),
        ],
        AppTextField(
          label: 'Server URL, connect link, or pairing code',
          controller: _inputCtrl,
          keyboardType: TextInputType.url,
          textInputAction: TextInputAction.done,
          enabled: !_isProbing,
          hintText: 'https://school.example.edu',
          prefixIcon: const Icon(Icons.dns_outlined),
          onSubmitted: (val) => unawaited(_applyRawInputAndProbe(val)),
        ),
        if (!widget.isWebOverride) ...[
          const SizedBox(height: 12),
          Material(
            color: surfaces.canvas,
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(10),
              side: BorderSide(color: surfaces.cardBorder),
            ),
            clipBehavior: Clip.antiAlias,
            child: SwitchListTile(
              contentPadding: const EdgeInsets.symmetric(
                horizontal: 12,
                vertical: 4,
              ),
              title: Text(
                'Allow HTTP on local network (LAN testing)',
                style: theme.textTheme.bodyMedium?.copyWith(
                  fontWeight: FontWeight.w600,
                ),
              ),
              subtitle: Text(
                'Permits http:// only for private LAN addresses. Public http:// is always blocked.',
                style: theme.textTheme.bodySmall?.copyWith(
                  color: scheme.onSurfaceVariant,
                ),
              ),
              value: _allowInsecureLan,
              onChanged:
                  _isProbing
                      ? null
                      : (val) => setState(() {
                        _allowInsecureLan = val;
                        _probeError = null;
                        _probeFailureKind = null;
                      }),
            ),
          ),
        ],
        if (_probeError != null) ...[
          const SizedBox(height: 12),
          DecoratedBox(
            decoration: BoxDecoration(
              color: scheme.errorContainer,
              borderRadius: BorderRadius.circular(12),
            ),
            child: Padding(
              padding: const EdgeInsets.all(12),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Semantics(
                    liveRegion: true,
                    child: Text(
                      _probeError!,
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: scheme.onErrorContainer,
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                  ),
                  if (_probeFailureKind ==
                          ServerProbeFailureKind.corsOrNetworkError &&
                      widget.isWebOverride) ...[
                    const SizedBox(height: 6),
                    Text(
                      'If your server is online, ensure ${_resolvedBrowserOrigin()} is included in AYA_ALLOWED_ORIGINS on the server and reload.',
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: scheme.onErrorContainer,
                      ),
                    ),
                  ],
                ],
              ),
            ),
          ),
        ],
        const SizedBox(height: 16),
        AppButton(
          label: _isProbing ? 'Verifying server...' : 'Verify server',
          icon: Icons.verified_outlined,
          isBusy: _isProbing,
          expand: true,
          onPressed:
              _isProbing
                  ? null
                  : () => unawaited(_applyRawInputAndProbe(_inputCtrl.text)),
        ),
        if (widget.onScanQr != null) ...[
          const SizedBox(height: 10),
          AppButton(
            label: 'Scan QR Code',
            icon: Icons.qr_code_scanner_outlined,
            variant: AppButtonVariant.outlined,
            expand: true,
            onPressed: _isProbing ? null : () => unawaited(_handleScanQr()),
          ),
        ],
        if (widget.hasServerOverride) ...[
          const SizedBox(height: 8),
          TextButton(
            onPressed:
                _isProbing
                    ? null
                    : () => Navigator.of(context).pop(
                      ServerConnectSelection(
                        serverUrl: null,
                        allowInsecureLan: false,
                      ),
                    ),
            child: const Text('Use default server'),
          ),
        ],
      ],
    );
  }

  Widget _buildConfirmationStep(
    BuildContext context, {
    required ThemeData theme,
    required ColorScheme scheme,
    required AyaSurfaceTokens surfaces,
    required ServerProbeResult verified,
  }) {
    final uri = Uri.tryParse(verified.serverUrl);
    final isHttps = uri?.scheme == 'https';
    final hostLabel = _formatHostPort(
      verified.serverUrl,
      fallback: verified.serverUrl,
    );
    final hasPairingToken =
        _pairingToken != null && _pairingToken!.trim().isNotEmpty;
    final currentHost = _formatHostPort(
      widget.currentServerUrl,
      fallback: 'your current server',
    );

    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        DecoratedBox(
          decoration: BoxDecoration(
            color: surfaces.canvas,
            borderRadius: BorderRadius.circular(12),
            border: Border.all(color: surfaces.cardBorder),
          ),
          child: Padding(
            padding: const EdgeInsets.all(14),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    Expanded(
                      child: SelectableText(
                        hostLabel,
                        style: TextStyle(
                          fontFamily: 'monospace',
                          fontSize: theme.textTheme.titleMedium?.fontSize ?? 15,
                          height: theme.textTheme.titleMedium?.height,
                          fontWeight: FontWeight.w700,
                          color: scheme.onSurface,
                        ),
                      ),
                    ),
                    const SizedBox(width: 8),
                    AppStatusBadge(
                      label: isHttps ? 'HTTPS' : 'Local HTTP',
                      tone:
                          isHttps
                              ? AppStatusTone.positive
                              : AppStatusTone.warning,
                      icon: isHttps ? Icons.lock_outline : Icons.lan_outlined,
                    ),
                  ],
                ),
                const SizedBox(height: 8),
                Text(
                  verified.serverName,
                  maxLines: 2,
                  overflow: TextOverflow.ellipsis,
                  style: theme.textTheme.bodyMedium?.copyWith(
                    fontWeight: FontWeight.w600,
                    color: scheme.onSurface,
                  ),
                ),
                if (verified.schoolDisplayName != null &&
                    verified.schoolDisplayName!.isNotEmpty) ...[
                  const SizedBox(height: 4),
                  Text(
                    verified.schoolDisplayName!,
                    maxLines: 2,
                    overflow: TextOverflow.ellipsis,
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                  ),
                ],
                const SizedBox(height: 10),
                Wrap(
                  spacing: 8,
                  runSpacing: 6,
                  children: [
                    AppStatusBadge(
                      label: 'API v${verified.apiProtocolVersion}',
                      tone: AppStatusTone.neutral,
                    ),
                    if (verified.oidcEnabled)
                      const AppStatusBadge(
                        label: 'Google Sign-In',
                        tone: AppStatusTone.primary,
                        icon: Icons.verified_user_outlined,
                      ),
                    if (verified.pushEnabled)
                      const AppStatusBadge(
                        label: 'Push',
                        tone: AppStatusTone.neutral,
                        icon: Icons.notifications_outlined,
                      ),
                    if (verified.pairingEnabled)
                      const AppStatusBadge(
                        label: 'QR Pairing',
                        tone: AppStatusTone.neutral,
                        icon: Icons.qr_code_2,
                      ),
                  ],
                ),
              ],
            ),
          ),
        ),
        if (widget.isSignedIn) ...[
          const SizedBox(height: 12),
          DecoratedBox(
            decoration: BoxDecoration(
              color: scheme.secondaryContainer,
              borderRadius: BorderRadius.circular(10),
            ),
            child: Padding(
              padding: const EdgeInsets.all(12),
              child: Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Icon(
                    Icons.logout_outlined,
                    size: 18,
                    color: scheme.onSecondaryContainer,
                  ),
                  const SizedBox(width: 8),
                  Expanded(
                    child: Text(
                      'You are signed in to $currentHost. Switching servers will sign you out.',
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: scheme.onSecondaryContainer,
                        fontWeight: FontWeight.w500,
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
        ],
        if (hasPairingToken) ...[
          const SizedBox(height: 12),
          DecoratedBox(
            decoration: BoxDecoration(
              color: surfaces.canvas,
              borderRadius: BorderRadius.circular(10),
              border: Border.all(color: surfaces.cardBorder),
            ),
            child: Padding(
              padding: const EdgeInsets.all(12),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const AppStatusBadge(
                    label: 'One-time sign-in link',
                    tone: AppStatusTone.warning,
                    icon: Icons.warning_amber_rounded,
                  ),
                  const SizedBox(height: 6),
                  Text(
                    'This link will also sign you in. Only continue if you trust the sender.',
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: scheme.onSurface,
                      fontWeight: FontWeight.w500,
                    ),
                  ),
                ],
              ),
            ),
          ),
        ],
        const SizedBox(height: 16),
        AppButton(
          label: hasPairingToken ? 'Connect & Sign In' : 'Connect',
          icon: Icons.check_circle_outline,
          expand: true,
          onPressed:
              () => Navigator.of(context).pop(
                ServerConnectSelection(
                  serverUrl: verified.serverUrl,
                  allowInsecureLan: _allowInsecureLan,
                  pairingToken: _pairingToken,
                  probeResult: verified,
                ),
              ),
        ),
        const SizedBox(height: 8),
        Row(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            TextButton(
              onPressed: () => setState(() => _verifiedResult = null),
              child: const Text('Edit server URL'),
            ),
            if (widget.hasServerOverride) ...[
              Text('·', style: TextStyle(color: surfaces.mutedInk)),
              TextButton(
                onPressed:
                    () => Navigator.of(context).pop(
                      ServerConnectSelection(
                        serverUrl: null,
                        allowInsecureLan: false,
                      ),
                    ),
                child: const Text('Use default server'),
              ),
            ],
          ],
        ),
      ],
    );
  }
}
