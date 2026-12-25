import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:mobile_scanner/mobile_scanner.dart';

/// Adaptive QR scanner + paste-link/pairing-code sheet.
///
/// Uses `mobile_scanner` only on Web, Android, iOS, and macOS, while keeping
/// a manual URL / connect-link / pairing-code input visible right beside the
/// camera viewport so desktop users without cameras or denied permissions can
/// always proceed.
abstract final class QrScannerSheet {
  static bool supportsLiveCamera({
    bool? isWebOverride,
    TargetPlatform? platformOverride,
  }) {
    final isWeb = isWebOverride ?? kIsWeb;
    if (isWeb) return true;
    final platform = platformOverride ?? defaultTargetPlatform;
    return platform == TargetPlatform.android ||
        platform == TargetPlatform.iOS ||
        platform == TargetPlatform.macOS;
  }

  static Future<String?> show(
    BuildContext context, {
    Widget Function(BuildContext context, ValueChanged<String> onCodeDetected)?
    scannerBuilder,
    @visibleForTesting bool? isWebOverride,
    @visibleForTesting TargetPlatform? platformOverride,
  }) {
    return AppAdaptiveSheet.show<String>(
      context: context,
      title: 'Scan QR or paste link',
      subtitle:
          'Point your camera at an Aya Connect QR code, or paste a link or pairing code.',
      maxDialogWidth: 740,
      builder:
          (sheetCtx) => _QrScannerSheetBody(
            scannerBuilder: scannerBuilder,
            isWebOverride: isWebOverride ?? kIsWeb,
            platformOverride: platformOverride ?? defaultTargetPlatform,
          ),
    );
  }
}

class _QrScannerSheetBody extends StatefulWidget {
  const _QrScannerSheetBody({
    required this.scannerBuilder,
    required this.isWebOverride,
    required this.platformOverride,
  });

  final Widget Function(
    BuildContext context,
    ValueChanged<String> onCodeDetected,
  )?
  scannerBuilder;
  final bool isWebOverride;
  final TargetPlatform platformOverride;

  @override
  State<_QrScannerSheetBody> createState() => _QrScannerSheetBodyState();
}

class _QrScannerSheetBodyState extends State<_QrScannerSheetBody> {
  final TextEditingController _manualCtrl = TextEditingController();
  MobileScannerController? _scannerController;
  bool _delivered = false;
  bool _cameraFailed = false;
  String? _manualError;

  bool get _cameraSupported => QrScannerSheet.supportsLiveCamera(
    isWebOverride: widget.isWebOverride,
    platformOverride: widget.platformOverride,
  );

  @override
  void initState() {
    super.initState();
    if (_cameraSupported && widget.scannerBuilder == null) {
      _scannerController = MobileScannerController(
        detectionSpeed: DetectionSpeed.noDuplicates,
        formats: const <BarcodeFormat>[BarcodeFormat.qrCode],
      );
    }
  }

  @override
  void dispose() {
    _manualCtrl.dispose();
    final ctrl = _scannerController;
    if (ctrl != null) {
      unawaited(ctrl.dispose());
    }
    super.dispose();
  }

  void _deliverValue(String raw) {
    final trimmed = raw.trim();
    if (trimmed.isEmpty) {
      setState(() {
        _manualError =
            'Paste a school connect link, server URL, or pairing code.';
      });
      return;
    }
    if (_delivered || !mounted) return;
    _delivered = true;
    Navigator.of(context).pop(trimmed);
  }

  void _handleBarcodeCapture(BarcodeCapture capture) {
    if (_delivered) return;
    for (final barcode in capture.barcodes) {
      final raw = barcode.rawValue?.trim();
      if (raw != null && raw.isNotEmpty) {
        _deliverValue(raw);
        return;
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        final isWide = constraints.maxWidth >= 560;
        final scannerPanel = _buildCameraPanel(context);
        final manualPanel = _buildManualPanel(context);

        if (isWide) {
          return IntrinsicHeight(
            child: Row(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Expanded(flex: 11, child: scannerPanel),
                const SizedBox(width: 16),
                Expanded(flex: 10, child: manualPanel),
              ],
            ),
          );
        }

        return Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [scannerPanel, const SizedBox(height: 16), manualPanel],
        );
      },
    );
  }

  Widget _buildCameraPanel(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);

    if (!_cameraSupported) {
      return _CameraFallbackCard(
        icon: Icons.desktop_windows_outlined,
        title: 'Camera QR scanning is unavailable on this desktop platform',
        message:
            'Paste the school connect link, server URL, or one-time pairing code on the side.',
      );
    }

    final customBuilder = widget.scannerBuilder;
    return DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.canvas,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: surfaces.cardBorder),
      ),
      child: ClipRRect(
        borderRadius: BorderRadius.circular(13),
        child: AspectRatio(
          aspectRatio: 1.15,
          child:
              customBuilder != null
                  ? customBuilder(context, _deliverValue)
                  : Stack(
                    fit: StackFit.expand,
                    children: [
                      MobileScanner(
                        controller: _scannerController,
                        onDetect: _handleBarcodeCapture,
                        placeholderBuilder:
                            (_) => Center(
                              child: Column(
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  Icon(
                                    Icons.qr_code_scanner_outlined,
                                    size: 32,
                                    color: scheme.onSurfaceVariant,
                                  ),
                                  const SizedBox(height: 8),
                                  Text(
                                    'Starting camera...',
                                    style: theme.textTheme.bodySmall?.copyWith(
                                      color: scheme.onSurfaceVariant,
                                    ),
                                  ),
                                ],
                              ),
                            ),
                        errorBuilder: (_, error) {
                          if (!_cameraFailed) {
                            WidgetsBinding.instance.addPostFrameCallback((_) {
                              if (mounted && !_cameraFailed) {
                                setState(() => _cameraFailed = true);
                              }
                            });
                          }
                          return _CameraFallbackCard(
                            icon:
                                error.errorCode ==
                                        MobileScannerErrorCode.permissionDenied
                                    ? Icons.no_photography_outlined
                                    : Icons.videocam_off_outlined,
                            title:
                                error.errorCode ==
                                        MobileScannerErrorCode.permissionDenied
                                    ? 'Camera permission denied'
                                    : 'Camera unavailable',
                            message:
                                'Allow camera access in system settings or paste your connect link or pairing code instead.',
                          );
                        },
                      ),
                      if (!_cameraFailed)
                        IgnorePointer(
                          child: Center(
                            child: Container(
                              width: 168,
                              height: 168,
                              decoration: BoxDecoration(
                                borderRadius: BorderRadius.circular(16),
                                border: Border.all(
                                  color: scheme.primary,
                                  width: 2.5,
                                ),
                              ),
                            ),
                          ),
                        ),
                    ],
                  ),
        ),
      ),
    );
  }

  Widget _buildManualPanel(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);

    return DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.canvas,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: surfaces.cardBorder),
      ),
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              children: [
                Icon(Icons.link_outlined, size: 18, color: scheme.primary),
                const SizedBox(width: 8),
                Expanded(
                  child: Text(
                    'Paste link or code',
                    style: theme.textTheme.titleSmall?.copyWith(
                      fontWeight: FontWeight.w600,
                      color: scheme.onSurface,
                    ),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 6),
            Text(
              'Works with aya://connect links, web connect URLs, server origins, or one-time pairing codes.',
              style: theme.textTheme.bodySmall?.copyWith(
                color: scheme.onSurfaceVariant,
              ),
            ),
            const SizedBox(height: 12),
            AppTextField(
              label: 'Connect link, URL, or pairing code',
              controller: _manualCtrl,
              keyboardType: TextInputType.url,
              textInputAction: TextInputAction.done,
              hintText: 'https://school.example.edu',
              onSubmitted: _deliverValue,
            ),
            if (_manualError != null) ...[
              const SizedBox(height: 10),
              Text(
                _manualError!,
                style: theme.textTheme.bodySmall?.copyWith(
                  color: scheme.error,
                  fontWeight: FontWeight.w600,
                ),
              ),
            ],
            const SizedBox(height: 12),
            AppButton(
              label: 'Use link or code',
              icon: Icons.check_circle_outline,
              expand: true,
              onPressed: () => _deliverValue(_manualCtrl.text),
            ),
          ],
        ),
      ),
    );
  }
}

class _CameraFallbackCard extends StatelessWidget {
  const _CameraFallbackCard({
    required this.icon,
    required this.title,
    required this.message,
  });

  final IconData icon;
  final String title;
  final String message;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    return DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.canvas,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: surfaces.cardBorder),
      ),
      child: Padding(
        padding: const EdgeInsets.all(20),
        child: Center(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(icon, size: 34, color: scheme.onSurfaceVariant),
              const SizedBox(height: 10),
              Text(
                title,
                textAlign: TextAlign.center,
                style: theme.textTheme.titleSmall?.copyWith(
                  fontWeight: FontWeight.w600,
                  color: scheme.onSurface,
                ),
              ),
              const SizedBox(height: 6),
              Text(
                message,
                textAlign: TextAlign.center,
                style: theme.textTheme.bodySmall?.copyWith(
                  color: scheme.onSurfaceVariant,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
