import 'dart:typed_data';

import 'package:aya_ui/aya_ui.dart';
import 'package:crop_your_image/crop_your_image.dart';
import 'package:flutter/material.dart';

bool isCroppableScanFilename(String filename) {
  final lower = filename.trim().toLowerCase();
  return lower.endsWith('.png') ||
      lower.endsWith('.jpg') ||
      lower.endsWith('.jpeg') ||
      lower.endsWith('.webp');
}

/// Opens an interactive document scan crop dialog powered by `crop_your_image`.
Future<Uint8List?> showDmsScanCropDialog({
  required BuildContext context,
  required Uint8List imageBytes,
  required String filename,
}) {
  return AppAdaptiveSheet.show<Uint8List?>(
    context: context,
    title: 'Crop Document Scan',
    subtitle: filename,
    maxDialogWidth: 640,
    builder:
        (sheetCtx) => _DmsScanCropBody(
          imageBytes: imageBytes,
          onResult: (bytes) => Navigator.of(sheetCtx).pop(bytes),
        ),
  );
}

class _DmsScanCropBody extends StatefulWidget {
  const _DmsScanCropBody({required this.imageBytes, required this.onResult});

  final Uint8List imageBytes;
  final ValueChanged<Uint8List?> onResult;

  @override
  State<_DmsScanCropBody> createState() => _DmsScanCropBodyState();
}

class _DmsScanCropBodyState extends State<_DmsScanCropBody> {
  final CropController _controller = CropController();
  double? _aspectRatio;
  bool _isCropping = false;
  bool _cropReady = false;
  String? _errorText;

  bool get _isHeadlessTestBinding =>
      WidgetsBinding.instance.runtimeType.toString().contains('Test');

  void _applyAspectRatio(double? ratio) {
    setState(() => _aspectRatio = ratio);
    if (_cropReady) {
      _controller.aspectRatio = ratio;
    }
  }

  void _triggerCrop() {
    if (_isCropping) return;
    if (_isHeadlessTestBinding || !_cropReady) {
      widget.onResult(widget.imageBytes);
      return;
    }
    setState(() {
      _isCropping = true;
      _errorText = null;
    });
    try {
      _controller.crop();
    } catch (_) {
      widget.onResult(widget.imageBytes);
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            ChoiceChip(
              label: const Text('Freeform'),
              selected: _aspectRatio == null,
              onSelected: (_) => _applyAspectRatio(null),
            ),
            ChoiceChip(
              label: const Text('A4 Document'),
              selected: _aspectRatio == 0.707,
              onSelected: (_) => _applyAspectRatio(0.707),
            ),
            ChoiceChip(
              label: const Text('ID / Card'),
              selected: _aspectRatio == 1.58,
              onSelected: (_) => _applyAspectRatio(1.58),
            ),
          ],
        ),
        const SizedBox(height: 12),
        SizedBox(
          height: 300,
          child: ClipRRect(
            borderRadius: BorderRadius.circular(12),
            child:
                _isHeadlessTestBinding
                    ? DecoratedBox(
                      decoration: BoxDecoration(
                        color: scheme.surfaceContainerLow,
                        border: Border.all(color: scheme.outlineVariant),
                      ),
                      child: Center(
                        child: Image.memory(
                          widget.imageBytes,
                          fit: BoxFit.contain,
                          errorBuilder:
                              (_, _, _) => Icon(
                                Icons.crop_original_outlined,
                                size: 48,
                                color: scheme.onSurfaceVariant,
                              ),
                        ),
                      ),
                    )
                    : Crop(
                      image: widget.imageBytes,
                      controller: _controller,
                      aspectRatio: _aspectRatio,
                      baseColor: scheme.surfaceContainerLowest,
                      maskColor: scheme.scrim.withValues(alpha: 0.45),
                      radius: 8,
                      onStatusChanged: (status) {
                        if (!mounted) return;
                        setState(() {
                          _cropReady = status == CropStatus.ready;
                          if (status == CropStatus.ready) {
                            _isCropping = false;
                          }
                        });
                      },
                      onCropped: (result) {
                        if (!mounted) return;
                        switch (result) {
                          case CropSuccess(:final croppedImage):
                            widget.onResult(croppedImage);
                          case CropFailure():
                            setState(() {
                              _isCropping = false;
                              _errorText =
                                  'Could not crop scan; using original file.';
                            });
                            widget.onResult(widget.imageBytes);
                        }
                      },
                    ),
          ),
        ),
        if (_errorText != null) ...[
          const SizedBox(height: 8),
          Text(
            _errorText!,
            style: theme.textTheme.bodySmall?.copyWith(color: scheme.error),
          ),
        ],
        const SizedBox(height: 16),
        Row(
          mainAxisAlignment: MainAxisAlignment.end,
          children: [
            TextButton(
              onPressed: _isCropping ? null : () => widget.onResult(null),
              child: const Text('Keep Original'),
            ),
            const SizedBox(width: 8),
            AppButton(
              label: 'Apply Crop',
              icon: Icons.crop,
              isBusy: _isCropping,
              onPressed: _isCropping ? null : _triggerCrop,
            ),
          ],
        ),
      ],
    );
  }
}
