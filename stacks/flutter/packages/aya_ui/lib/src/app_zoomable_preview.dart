import 'package:flutter/material.dart';

/// Pinch and scroll zoomable document/image preview surface with zoom and metadata toolbar.
class AppZoomableImagePreview extends StatefulWidget {
  const AppZoomableImagePreview({
    this.imageProvider,
    this.child,
    this.title,
    this.metadataLabel,
    this.badge,
    this.actions = const <Widget>[],
    this.controller,
    this.minScale = 0.5,
    this.maxScale = 4.0,
    this.zoomStep = 0.5,
    this.semanticLabel = 'Zoomable document preview',
    super.key,
  }) : assert(imageProvider != null || child != null),
       assert(minScale > 0 && maxScale > minScale),
       assert(zoomStep > 0);

  /// Image provider for scanned documents or photos when [child] is omitted.
  final ImageProvider? imageProvider;

  /// Custom preview widget (such as a rendered page surface) when [imageProvider] is omitted.
  final Widget? child;

  /// Optional document title shown in the toolbar.
  final String? title;

  /// Optional metadata caption (for example, `'Page 1 of 2 · 1.2 MB · Verified'`).
  final String? metadataLabel;

  /// Optional status or expiry badge displayed in the toolbar.
  final Widget? badge;

  /// Additional action buttons appended to the zoom toolbar.
  final List<Widget> actions;

  /// Optional external [TransformationController].
  final TransformationController? controller;

  final double minScale;
  final double maxScale;
  final double zoomStep;
  final String semanticLabel;

  @override
  State<AppZoomableImagePreview> createState() =>
      _AppZoomableImagePreviewState();
}

class _AppZoomableImagePreviewState extends State<AppZoomableImagePreview> {
  TransformationController? _internalController;

  TransformationController get _controller =>
      widget.controller ?? (_internalController ??= TransformationController());

  @override
  void didUpdateWidget(covariant AppZoomableImagePreview oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.controller != null && _internalController != null) {
      _internalController!.dispose();
      _internalController = null;
    }
  }

  @override
  void dispose() {
    _internalController?.dispose();
    super.dispose();
  }

  double get _currentScale => _controller.value.getMaxScaleOnAxis();

  bool get _isIdentity => _controller.value.isIdentity();

  void _applyScale(double targetScale) {
    final clamped = targetScale.clamp(widget.minScale, widget.maxScale);
    _controller.value = Matrix4.diagonal3Values(clamped, clamped, 1);
  }

  void _zoomIn() => _applyScale(_currentScale + widget.zoomStep);

  void _zoomOut() => _applyScale(_currentScale - widget.zoomStep);

  void _resetZoom() {
    _controller.value = Matrix4.identity();
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final hasTitle = widget.title != null && widget.title!.trim().isNotEmpty;
    final hasMetadata =
        widget.metadataLabel != null && widget.metadataLabel!.trim().isNotEmpty;

    final previewChild =
        widget.child ??
        Image(
          image: widget.imageProvider!,
          fit: BoxFit.contain,
          semanticLabel: widget.semanticLabel,
          errorBuilder:
              (context, _, _) => Center(
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Icon(
                      Icons.broken_image_outlined,
                      size: 32,
                      color: scheme.onSurfaceVariant,
                    ),
                    const SizedBox(height: 8),
                    Text(
                      'Preview unavailable',
                      style: theme.textTheme.bodyMedium?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                ),
              ),
        );

    return Card(
      clipBehavior: Clip.antiAlias,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          DecoratedBox(
            decoration: BoxDecoration(
              color: scheme.surfaceContainerLow,
              border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
            ),
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
              child: ListenableBuilder(
                listenable: _controller,
                builder: (context, _) {
                  final scale = _currentScale;
                  final percentage = (scale * 100).round();
                  final canZoomOut = scale > widget.minScale + 0.001;
                  final canZoomIn = scale < widget.maxScale - 0.001;
                  final canReset = !_isIdentity;

                  return Wrap(
                    alignment: WrapAlignment.spaceBetween,
                    crossAxisAlignment: WrapCrossAlignment.center,
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      if (hasTitle || hasMetadata || widget.badge != null)
                        Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            Flexible(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  if (hasTitle)
                                    Text(
                                      widget.title!.trim(),
                                      style: theme.textTheme.titleSmall
                                          ?.copyWith(
                                            fontWeight: FontWeight.w600,
                                            color: scheme.onSurface,
                                          ),
                                      maxLines: 1,
                                      overflow: TextOverflow.ellipsis,
                                    ),
                                  if (hasMetadata)
                                    Text(
                                      widget.metadataLabel!.trim(),
                                      style: theme.textTheme.bodySmall
                                          ?.copyWith(
                                            color: scheme.onSurfaceVariant,
                                          ),
                                      maxLines: 1,
                                      overflow: TextOverflow.ellipsis,
                                    ),
                                ],
                              ),
                            ),
                            if (widget.badge != null) ...[
                              const SizedBox(width: 8),
                              widget.badge!,
                            ],
                          ],
                        )
                      else
                        const SizedBox.shrink(),
                      Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          IconButton(
                            tooltip: 'Zoom out',
                            onPressed: canZoomOut ? _zoomOut : null,
                            icon: const Icon(Icons.zoom_out),
                          ),
                          ConstrainedBox(
                            constraints: const BoxConstraints(minWidth: 48),
                            child: Text(
                              '$percentage%',
                              textAlign: TextAlign.center,
                              style: theme.textTheme.labelLarge?.copyWith(
                                color: scheme.onSurface,
                                fontWeight: FontWeight.w600,
                              ),
                            ),
                          ),
                          IconButton(
                            tooltip: 'Zoom in',
                            onPressed: canZoomIn ? _zoomIn : null,
                            icon: const Icon(Icons.zoom_in),
                          ),
                          IconButton(
                            tooltip: 'Reset zoom',
                            onPressed: canReset ? _resetZoom : null,
                            icon: const Icon(Icons.restart_alt),
                          ),
                          ...widget.actions,
                        ],
                      ),
                    ],
                  );
                },
              ),
            ),
          ),
          Expanded(
            child: ColoredBox(
              color: scheme.surfaceContainerLowest,
              child: Semantics(
                label: widget.semanticLabel,
                child: InteractiveViewer(
                  transformationController: _controller,
                  minScale: widget.minScale,
                  maxScale: widget.maxScale,
                  boundaryMargin: const EdgeInsets.all(48),
                  child: Center(child: previewChild),
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}
