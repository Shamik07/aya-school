import 'dart:typed_data';
import 'dart:ui' as ui;

import 'package:flutter/gestures.dart' show DragStartBehavior;
import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';

/// Interactive teacher grading tools for [AppAnnotationCanvas].
enum AppAnnotationTool {
  redPen(label: 'Red pen', icon: Icons.edit_outlined),
  highlighter(label: 'Highlighter', icon: Icons.border_color_outlined),
  checkStamp(label: 'Check stamp', icon: Icons.check_circle_outline),
  crossStamp(label: 'Cross stamp', icon: Icons.cancel_outlined),
  textCallout(label: 'Text callout', icon: Icons.add_comment_outlined),
  panZoom(label: 'Pan & zoom', icon: Icons.pan_tool_outlined);

  const AppAnnotationTool({required this.label, required this.icon});

  final String label;
  final IconData icon;

  static AppAnnotationTool fromName(String? raw) {
    for (final tool in AppAnnotationTool.values) {
      if (tool.name == raw) return tool;
    }
    return AppAnnotationTool.redPen;
  }
}

/// Serializable annotation record placed on an [AppAnnotationCanvas].
@immutable
sealed class AppAnnotationItem {
  const AppAnnotationItem({required this.id, required this.tool});

  final String id;
  final AppAnnotationTool tool;

  /// Serializes this annotation item to a JSON-encodable map.
  Map<String, dynamic> toJson();

  /// Restores an [AppAnnotationItem] from a decoded JSON map.
  factory AppAnnotationItem.fromJson(Map<String, dynamic> json) {
    final tool = AppAnnotationTool.fromName(json['tool'] as String?);
    return switch (tool) {
      AppAnnotationTool.redPen ||
      AppAnnotationTool.highlighter => AppAnnotationStroke.fromJson(json),
      AppAnnotationTool.checkStamp ||
      AppAnnotationTool.crossStamp => AppAnnotationStamp.fromJson(json),
      AppAnnotationTool.textCallout => AppAnnotationCallout.fromJson(json),
      AppAnnotationTool.panZoom => AppAnnotationStroke.fromJson(json),
    };
  }
}

/// Freehand red-pen or highlighter stroke on an answer sheet.
@immutable
final class AppAnnotationStroke extends AppAnnotationItem {
  const AppAnnotationStroke({
    required super.id,
    required this.points,
    super.tool = AppAnnotationTool.redPen,
    this.strokeWidth = 4.0,
    this.colorArgb,
  });

  final List<Offset> points;
  final double strokeWidth;
  final int? colorArgb;

  AppAnnotationStroke copyWith({
    String? id,
    AppAnnotationTool? tool,
    List<Offset>? points,
    double? strokeWidth,
    int? colorArgb,
  }) => AppAnnotationStroke(
    id: id ?? this.id,
    tool: tool ?? this.tool,
    points: points ?? this.points,
    strokeWidth: strokeWidth ?? this.strokeWidth,
    colorArgb: colorArgb ?? this.colorArgb,
  );

  factory AppAnnotationStroke.fromJson(Map<String, dynamic> json) {
    final rawTool = AppAnnotationTool.fromName(json['tool'] as String?);
    final effectiveTool =
        rawTool == AppAnnotationTool.highlighter
            ? AppAnnotationTool.highlighter
            : AppAnnotationTool.redPen;
    final rawPoints = json['points'];
    final parsedPoints = <Offset>[];
    if (rawPoints is List<dynamic>) {
      for (final entry in rawPoints) {
        if (entry is Map<dynamic, dynamic>) {
          final dx = (entry['x'] as num?)?.toDouble();
          final dy = (entry['y'] as num?)?.toDouble();
          if (dx != null && dy != null) {
            parsedPoints.add(Offset(dx, dy));
          }
        }
      }
    }
    return AppAnnotationStroke(
      id: (json['id'] as String?) ?? 'stroke_0',
      tool: effectiveTool,
      points: List<Offset>.unmodifiable(parsedPoints),
      strokeWidth: ((json['strokeWidth'] as num?)?.toDouble() ?? 4.0).clamp(
        1.0,
        32.0,
      ),
      colorArgb: (json['colorArgb'] as num?)?.toInt(),
    );
  }

  @override
  Map<String, dynamic> toJson() => <String, dynamic>{
    'id': id,
    'tool': tool.name,
    'strokeWidth': strokeWidth,
    if (colorArgb != null) 'colorArgb': colorArgb,
    'points': points
        .map((p) => <String, double>{'x': p.dx, 'y': p.dy})
        .toList(growable: false),
  };
}

/// Check (✓) or Cross (✗) grading stamp placed on an answer sheet.
@immutable
final class AppAnnotationStamp extends AppAnnotationItem {
  const AppAnnotationStamp({
    required super.id,
    required super.tool,
    required this.position,
    this.size = 28.0,
  }) : assert(
         tool == AppAnnotationTool.checkStamp ||
             tool == AppAnnotationTool.crossStamp,
       );

  final Offset position;
  final double size;

  AppAnnotationStamp copyWith({
    String? id,
    AppAnnotationTool? tool,
    Offset? position,
    double? size,
  }) => AppAnnotationStamp(
    id: id ?? this.id,
    tool: tool ?? this.tool,
    position: position ?? this.position,
    size: size ?? this.size,
  );

  factory AppAnnotationStamp.fromJson(Map<String, dynamic> json) {
    final rawTool = AppAnnotationTool.fromName(json['tool'] as String?);
    final effectiveTool =
        rawTool == AppAnnotationTool.crossStamp
            ? AppAnnotationTool.crossStamp
            : AppAnnotationTool.checkStamp;
    return AppAnnotationStamp(
      id: (json['id'] as String?) ?? 'stamp_0',
      tool: effectiveTool,
      position: Offset(
        (json['x'] as num?)?.toDouble() ?? 0,
        (json['y'] as num?)?.toDouble() ?? 0,
      ),
      size: ((json['size'] as num?)?.toDouble() ?? 28.0).clamp(16.0, 96.0),
    );
  }

  @override
  Map<String, dynamic> toJson() => <String, dynamic>{
    'id': id,
    'tool': tool.name,
    'x': position.dx,
    'y': position.dy,
    'size': size,
  };
}

/// Draggable mark & comment label callout (for example, `'+4 Good step'`).
@immutable
final class AppAnnotationCallout extends AppAnnotationItem {
  const AppAnnotationCallout({
    required super.id,
    required this.position,
    required this.label,
  }) : super(tool: AppAnnotationTool.textCallout);

  final Offset position;
  final String label;

  AppAnnotationCallout copyWith({
    String? id,
    Offset? position,
    String? label,
  }) => AppAnnotationCallout(
    id: id ?? this.id,
    position: position ?? this.position,
    label: label ?? this.label,
  );

  factory AppAnnotationCallout.fromJson(Map<String, dynamic> json) =>
      AppAnnotationCallout(
        id: (json['id'] as String?) ?? 'callout_0',
        position: Offset(
          (json['x'] as num?)?.toDouble() ?? 0,
          (json['y'] as num?)?.toDouble() ?? 0,
        ),
        label: ((json['label'] as String?) ?? '+1').trim(),
      );

  @override
  Map<String, dynamic> toJson() => <String, dynamic>{
    'id': id,
    'tool': tool.name,
    'x': position.dx,
    'y': position.dy,
    'label': label,
  };
}

/// State controller for [AppAnnotationCanvas] managing undo/redo, JSON I/O, and PNG export.
class AppAnnotationController extends ChangeNotifier {
  AppAnnotationController({
    List<AppAnnotationItem> initialItems = const <AppAnnotationItem>[],
    AppAnnotationTool initialTool = AppAnnotationTool.redPen,
    double initialStrokeWidth = 4.0,
    String initialCalloutText = '+1 Good step',
  }) : _items = List<AppAnnotationItem>.of(initialItems),
       _activeTool = initialTool,
       _strokeWidth = initialStrokeWidth.clamp(1.0, 24.0),
       _pendingCalloutText = initialCalloutText;

  final GlobalKey _repaintBoundaryKey = GlobalKey();
  final List<AppAnnotationItem> _items;
  final List<List<AppAnnotationItem>> _undoStack = <List<AppAnnotationItem>>[];
  final List<List<AppAnnotationItem>> _redoStack = <List<AppAnnotationItem>>[];

  AppAnnotationTool _activeTool;
  double _strokeWidth;
  String _pendingCalloutText;
  AppAnnotationStroke? _draftStroke;
  int _nextIdCounter = 1;

  /// Key attached to the [RepaintBoundary] of the mounted [AppAnnotationCanvas].
  GlobalKey get repaintBoundaryKey => _repaintBoundaryKey;

  /// Current committed annotation items in paint order.
  List<AppAnnotationItem> get items =>
      List<AppAnnotationItem>.unmodifiable(_items);

  /// Convenience view of committed pen and highlighter strokes.
  List<AppAnnotationStroke> get strokes =>
      _items.whereType<AppAnnotationStroke>().toList(growable: false);

  /// In-progress stroke while the pointer is actively dragging, if any.
  AppAnnotationStroke? get activeDraftStroke => _draftStroke;

  AppAnnotationTool get activeTool => _activeTool;

  set activeTool(AppAnnotationTool value) {
    if (_activeTool == value) return;
    _activeTool = value;
    notifyListeners();
  }

  double get strokeWidth => _strokeWidth;

  set strokeWidth(double value) {
    final clamped = value.clamp(1.0, 24.0);
    if (_strokeWidth == clamped) return;
    _strokeWidth = clamped;
    notifyListeners();
  }

  String get pendingCalloutText => _pendingCalloutText;

  set pendingCalloutText(String value) {
    if (_pendingCalloutText == value) return;
    _pendingCalloutText = value;
    notifyListeners();
  }

  bool get canUndo => _undoStack.isNotEmpty;
  bool get canRedo => _redoStack.isNotEmpty;
  bool get isEmpty => _items.isEmpty && _draftStroke == null;
  int get itemCount => _items.length;

  String _allocateId(String prefix) {
    final id = '${prefix}_${_nextIdCounter++}';
    return id;
  }

  void _pushUndoSnapshot() {
    _undoStack.add(List<AppAnnotationItem>.unmodifiable(_items));
    _redoStack.clear();
  }

  /// Begins an interactive freehand stroke for `redPen` or `highlighter`.
  void startStroke(Offset point) {
    if (_activeTool != AppAnnotationTool.redPen &&
        _activeTool != AppAnnotationTool.highlighter) {
      return;
    }
    _draftStroke = AppAnnotationStroke(
      id: _allocateId('stroke'),
      tool: _activeTool,
      strokeWidth: _strokeWidth,
      points: <Offset>[point],
    );
    notifyListeners();
  }

  /// Appends a point to the active draft stroke.
  void appendStrokePoint(Offset point) {
    final current = _draftStroke;
    if (current == null) return;
    _draftStroke = current.copyWith(points: <Offset>[...current.points, point]);
    notifyListeners();
  }

  /// Commits the active draft stroke to history.
  void endStroke() {
    final current = _draftStroke;
    if (current == null) return;
    _draftStroke = null;
    if (current.points.isEmpty) {
      notifyListeners();
      return;
    }
    _pushUndoSnapshot();
    _items.add(
      current.copyWith(points: List<Offset>.unmodifiable(current.points)),
    );
    notifyListeners();
  }

  /// Places a check (✓) or cross (✗) stamp at [position].
  void placeStamp(
    Offset position, {
    AppAnnotationTool? stampTool,
    double size = 28.0,
  }) {
    final resolvedTool = stampTool ?? _activeTool;
    if (resolvedTool != AppAnnotationTool.checkStamp &&
        resolvedTool != AppAnnotationTool.crossStamp) {
      return;
    }
    _pushUndoSnapshot();
    _items.add(
      AppAnnotationStamp(
        id: _allocateId('stamp'),
        tool: resolvedTool,
        position: position,
        size: size,
      ),
    );
    notifyListeners();
  }

  /// Places a draggable mark/comment callout at [position].
  void placeTextCallout(Offset position, {String? label}) {
    final text = (label ?? _pendingCalloutText).trim();
    final resolvedLabel = text.isEmpty ? '+1' : text;
    _pushUndoSnapshot();
    _items.add(
      AppAnnotationCallout(
        id: _allocateId('callout'),
        position: position,
        label: resolvedLabel,
      ),
    );
    notifyListeners();
  }

  /// Captures a history checkpoint prior to dragging an existing callout.
  void beginCalloutDrag() {
    _pushUndoSnapshot();
  }

  /// Updates an existing callout's position by [delta] or to [newPosition].
  void updateCalloutPosition(
    String id,
    Offset newPosition, {
    bool recordHistory = false,
  }) {
    final idx = _items.indexWhere((item) => item.id == id);
    if (idx < 0) return;
    final existing = _items[idx];
    if (existing is! AppAnnotationCallout) return;
    if (recordHistory) {
      _pushUndoSnapshot();
    }
    _items[idx] = existing.copyWith(position: newPosition);
    notifyListeners();
  }

  /// Updates the text label of an existing [AppAnnotationCallout].
  void updateCalloutLabel(String id, String newLabel) {
    final trimmed = newLabel.trim();
    if (trimmed.isEmpty) return;
    final idx = _items.indexWhere((item) => item.id == id);
    if (idx < 0) return;
    final existing = _items[idx];
    if (existing is! AppAnnotationCallout) return;
    _pushUndoSnapshot();
    _items[idx] = existing.copyWith(label: trimmed);
    notifyListeners();
  }

  /// Adds an arbitrary [AppAnnotationItem] to the canvas with undo support.
  void addItem(AppAnnotationItem item) {
    _pushUndoSnapshot();
    _items.add(item);
    notifyListeners();
  }

  /// Reverts the most recent annotation change.
  void undo() {
    if (_undoStack.isEmpty) return;
    _redoStack.add(List<AppAnnotationItem>.unmodifiable(_items));
    final previous = _undoStack.removeLast();
    _items
      ..clear()
      ..addAll(previous);
    notifyListeners();
  }

  /// Re-applies the most recently undone annotation change.
  void redo() {
    if (_redoStack.isEmpty) return;
    _undoStack.add(List<AppAnnotationItem>.unmodifiable(_items));
    final next = _redoStack.removeLast();
    _items
      ..clear()
      ..addAll(next);
    notifyListeners();
  }

  /// Clears all annotations from the canvas (undoable).
  void clear() {
    if (_items.isEmpty && _draftStroke == null) return;
    if (_items.isNotEmpty) {
      _pushUndoSnapshot();
      _items.clear();
    }
    _draftStroke = null;
    notifyListeners();
  }

  /// Replaces all annotations from decoded `annotations_json` payload.
  void loadFromJson(List<dynamic> rawItems) {
    final loaded = <AppAnnotationItem>[];
    for (final raw in rawItems) {
      if (raw is Map<String, dynamic>) {
        loaded.add(AppAnnotationItem.fromJson(raw));
      } else if (raw is Map<dynamic, dynamic>) {
        loaded.add(
          AppAnnotationItem.fromJson(
            raw.map((key, value) => MapEntry(key.toString(), value)),
          ),
        );
      }
    }
    _undoStack.clear();
    _redoStack.clear();
    _draftStroke = null;
    _items
      ..clear()
      ..addAll(loaded);
    _nextIdCounter = loaded.length + 1;
    notifyListeners();
  }

  /// Serializes all committed annotation items for `annotations_json` storage.
  List<Map<String, dynamic>> toJson() =>
      _items.map((item) => item.toJson()).toList(growable: false);

  /// Rasterizes the annotated answer sheet into PNG bytes via the attached [RepaintBoundary].
  Future<Uint8List?> exportPngBytes({double pixelRatio = 2.0}) async {
    assert(pixelRatio > 0);
    final renderObject = _repaintBoundaryKey.currentContext?.findRenderObject();
    if (renderObject is! RenderRepaintBoundary) return null;
    final image = await renderObject.toImage(pixelRatio: pixelRatio);
    try {
      final byteData = await image.toByteData(format: ui.ImageByteFormat.png);
      return byteData?.buffer.asUint8List();
    } finally {
      image.dispose();
    }
  }
}

/// Interactive red-pen grading and handwritten answer-sheet annotation surface.
class AppAnnotationCanvas extends StatefulWidget {
  const AppAnnotationCanvas({
    this.controller,
    this.backgroundImage,
    this.backgroundChild,
    this.showToolbar = true,
    this.readOnly = false,
    this.strokeWidthPresets = const <double>[2.0, 4.0, 8.0],
    this.onChanged,
    this.semanticLabel = 'Answer sheet annotation canvas',
    super.key,
  });

  final AppAnnotationController? controller;
  final ImageProvider? backgroundImage;
  final Widget? backgroundChild;
  final bool showToolbar;
  final bool readOnly;
  final List<double> strokeWidthPresets;
  final ValueChanged<List<AppAnnotationItem>>? onChanged;
  final String semanticLabel;

  @override
  State<AppAnnotationCanvas> createState() => _AppAnnotationCanvasState();
}

class _AppAnnotationCanvasState extends State<AppAnnotationCanvas> {
  AppAnnotationController? _internalController;
  late final TextEditingController _calloutTextController;
  int _lastReportedCount = 0;

  AppAnnotationController get _controller =>
      widget.controller ?? (_internalController ??= AppAnnotationController());

  @override
  void initState() {
    super.initState();
    _calloutTextController = TextEditingController(
      text: _controller.pendingCalloutText,
    );
    _lastReportedCount = _controller.itemCount;
    _controller.addListener(_handleControllerChanged);
  }

  @override
  void didUpdateWidget(covariant AppAnnotationCanvas oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.controller != widget.controller) {
      (oldWidget.controller ?? _internalController)?.removeListener(
        _handleControllerChanged,
      );
      if (widget.controller != null && _internalController != null) {
        _internalController!.dispose();
        _internalController = null;
      }
      _calloutTextController.text = _controller.pendingCalloutText;
      _lastReportedCount = _controller.itemCount;
      _controller.addListener(_handleControllerChanged);
    }
  }

  @override
  void dispose() {
    _controller.removeListener(_handleControllerChanged);
    _internalController?.dispose();
    _calloutTextController.dispose();
    super.dispose();
  }

  void _handleControllerChanged() {
    if (_calloutTextController.text != _controller.pendingCalloutText) {
      _calloutTextController.value = TextEditingValue(
        text: _controller.pendingCalloutText,
        selection: TextSelection.collapsed(
          offset: _controller.pendingCalloutText.length,
        ),
      );
    }
    if (_controller.itemCount != _lastReportedCount) {
      _lastReportedCount = _controller.itemCount;
      widget.onChanged?.call(_controller.items);
    }
  }

  void _handleTapUp(TapUpDetails details) {
    if (widget.readOnly) return;
    final pos = details.localPosition;
    switch (_controller.activeTool) {
      case AppAnnotationTool.checkStamp:
      case AppAnnotationTool.crossStamp:
        _controller.placeStamp(pos);
      case AppAnnotationTool.textCallout:
        _controller.placeTextCallout(pos);
      case AppAnnotationTool.redPen:
      case AppAnnotationTool.highlighter:
        _controller.startStroke(pos);
        _controller.endStroke();
      case AppAnnotationTool.panZoom:
        break;
    }
  }

  void _handlePanStart(DragStartDetails details) {
    if (widget.readOnly) return;
    final tool = _controller.activeTool;
    if (tool == AppAnnotationTool.redPen ||
        tool == AppAnnotationTool.highlighter) {
      _controller.startStroke(details.localPosition);
    }
  }

  void _handlePanUpdate(DragUpdateDetails details) {
    if (widget.readOnly) return;
    if (_controller.activeDraftStroke != null) {
      _controller.appendStrokePoint(details.localPosition);
    }
  }

  void _handlePanEnd(DragEndDetails details) {
    if (widget.readOnly) return;
    if (_controller.activeDraftStroke != null) {
      _controller.endStroke();
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return Card(
      clipBehavior: Clip.antiAlias,
      child: ListenableBuilder(
        listenable: _controller,
        builder: (context, _) {
          final tool = _controller.activeTool;
          final isPanZoom =
              widget.readOnly || tool == AppAnnotationTool.panZoom;
          final callouts = _controller.items
              .whereType<AppAnnotationCallout>()
              .toList(growable: false);

          final backgroundLayer =
              widget.backgroundChild ??
              (widget.backgroundImage != null
                  ? Image(
                    image: widget.backgroundImage!,
                    fit: BoxFit.contain,
                    errorBuilder:
                        (context, _, _) => _DefaultAnswerSheetBackdrop(
                          label: 'Answer sheet preview unavailable',
                        ),
                  )
                  : const _DefaultAnswerSheetBackdrop(
                    label: 'Answer sheet grading surface',
                  ));

          final annotatedSurface = RepaintBoundary(
            key: _controller.repaintBoundaryKey,
            child: ColoredBox(
              color: scheme.surfaceContainerLowest,
              child: Stack(
                fit: StackFit.expand,
                children: [
                  Positioned.fill(child: backgroundLayer),
                  Positioned.fill(
                    child: GestureDetector(
                      key: const ValueKey<String>('aya_annotation_gesture_pad'),
                      behavior: HitTestBehavior.opaque,
                      onTapUp: isPanZoom ? null : _handleTapUp,
                      onPanStart:
                          (!isPanZoom &&
                                  (tool == AppAnnotationTool.redPen ||
                                      tool == AppAnnotationTool.highlighter))
                              ? _handlePanStart
                              : null,
                      onPanUpdate:
                          (!isPanZoom &&
                                  (tool == AppAnnotationTool.redPen ||
                                      tool == AppAnnotationTool.highlighter))
                              ? _handlePanUpdate
                              : null,
                      onPanEnd:
                          (!isPanZoom &&
                                  (tool == AppAnnotationTool.redPen ||
                                      tool == AppAnnotationTool.highlighter))
                              ? _handlePanEnd
                              : null,
                      child: CustomPaint(
                        painter: _AppAnnotationPainter(
                          items: _controller.items,
                          draftStroke: _controller.activeDraftStroke,
                          redPenColor: const Color(0xFFC62828),
                          highlighterColor: const Color(0x59FFB300),
                          checkColor: const Color(0xFF1B7A43),
                          crossColor: const Color(0xFFC62828),
                        ),
                      ),
                    ),
                  ),
                  for (final callout in callouts)
                    Positioned(
                      left: callout.position.dx,
                      top: callout.position.dy,
                      child: GestureDetector(
                        key: ValueKey<String>('callout_${callout.id}'),
                        behavior: HitTestBehavior.opaque,
                        dragStartBehavior: DragStartBehavior.down,
                        onPanStart:
                            widget.readOnly
                                ? null
                                : (_) => _controller.beginCalloutDrag(),
                        onPanUpdate:
                            widget.readOnly
                                ? null
                                : (details) =>
                                    _controller.updateCalloutPosition(
                                      callout.id,
                                      callout.position + details.delta,
                                    ),
                        child: _CalloutChip(label: callout.label),
                      ),
                    ),
                ],
              ),
            ),
          );

          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              if (widget.showToolbar && !widget.readOnly)
                _GradingToolbar(
                  controller: _controller,
                  calloutTextController: _calloutTextController,
                  strokeWidthPresets: widget.strokeWidthPresets,
                ),
              Expanded(
                child: Semantics(
                  label: widget.semanticLabel,
                  value: '${_controller.itemCount} annotations',
                  child: InteractiveViewer(
                    panEnabled: isPanZoom,
                    scaleEnabled: isPanZoom,
                    minScale: 0.75,
                    maxScale: 4.0,
                    child: annotatedSurface,
                  ),
                ),
              ),
            ],
          );
        },
      ),
    );
  }
}

class _GradingToolbar extends StatelessWidget {
  const _GradingToolbar({
    required this.controller,
    required this.calloutTextController,
    required this.strokeWidthPresets,
  });

  final AppAnnotationController controller;
  final TextEditingController calloutTextController;
  final List<double> strokeWidthPresets;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final activeTool = controller.activeTool;

    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
      ),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          mainAxisSize: MainAxisSize.min,
          children: [
            Wrap(
              spacing: 8,
              runSpacing: 8,
              crossAxisAlignment: WrapCrossAlignment.center,
              children: [
                for (final tool in AppAnnotationTool.values)
                  _ToolButton(
                    tool: tool,
                    selected: activeTool == tool,
                    onTap: () => controller.activeTool = tool,
                  ),
                const SizedBox(width: 4),
                for (final preset in strokeWidthPresets)
                  ChoiceChip(
                    label: Text('${preset.round()}px'),
                    tooltip: 'Stroke width ${preset.round()}px',
                    selected: (controller.strokeWidth - preset).abs() < 0.1,
                    onSelected: (_) => controller.strokeWidth = preset,
                  ),
                IconButton(
                  tooltip: 'Undo annotation',
                  onPressed: controller.canUndo ? controller.undo : null,
                  icon: const Icon(Icons.undo),
                ),
                IconButton(
                  tooltip: 'Redo annotation',
                  onPressed: controller.canRedo ? controller.redo : null,
                  icon: const Icon(Icons.redo),
                ),
                IconButton(
                  tooltip: 'Clear annotations',
                  onPressed: !controller.isEmpty ? controller.clear : null,
                  icon: const Icon(Icons.delete_sweep_outlined),
                ),
              ],
            ),
            if (activeTool == AppAnnotationTool.textCallout) ...[
              const SizedBox(height: 8),
              SizedBox(
                width: 280,
                child: TextField(
                  key: const ValueKey<String>('aya_annotation_callout_input'),
                  controller: calloutTextController,
                  decoration: const InputDecoration(
                    isDense: true,
                    labelText: 'Callout stamp text',
                    hintText: '+4 Good step',
                    contentPadding: EdgeInsets.symmetric(
                      horizontal: 12,
                      vertical: 10,
                    ),
                  ),
                  onChanged: (val) => controller.pendingCalloutText = val,
                ),
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class _ToolButton extends StatelessWidget {
  const _ToolButton({
    required this.tool,
    required this.selected,
    required this.onTap,
  });

  final AppAnnotationTool tool;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    final bg = selected ? scheme.primaryContainer : scheme.surfaceContainerHigh;
    final fg = selected ? scheme.onPrimaryContainer : scheme.onSurface;

    return Semantics(
      button: true,
      selected: selected,
      label: tool.label,
      child: Tooltip(
        message: tool.label,
        child: Material(
          color: bg,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(12),
            side: BorderSide(
              color: selected ? scheme.primary : scheme.outlineVariant,
            ),
          ),
          clipBehavior: Clip.antiAlias,
          child: InkWell(
            onTap: onTap,
            child: SizedBox(
              width: 44,
              height: 44,
              child: Icon(tool.icon, size: 20, color: fg),
            ),
          ),
        ),
      ),
    );
  }
}

class _CalloutChip extends StatelessWidget {
  const _CalloutChip({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.errorContainer,
        borderRadius: BorderRadius.circular(999),
        border: Border.all(color: scheme.error, width: 1.5),
      ),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
        child: Text(
          label,
          style: theme.textTheme.labelMedium?.copyWith(
            color: scheme.onErrorContainer,
            fontWeight: FontWeight.w700,
          ),
        ),
      ),
    );
  }
}

class _DefaultAnswerSheetBackdrop extends StatelessWidget {
  const _DefaultAnswerSheetBackdrop({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    return Center(
      child: Text(
        label,
        style: theme.textTheme.bodyMedium?.copyWith(
          color: scheme.onSurfaceVariant,
        ),
      ),
    );
  }
}

class _AppAnnotationPainter extends CustomPainter {
  const _AppAnnotationPainter({
    required this.items,
    required this.draftStroke,
    required this.redPenColor,
    required this.highlighterColor,
    required this.checkColor,
    required this.crossColor,
  });

  final List<AppAnnotationItem> items;
  final AppAnnotationStroke? draftStroke;
  final Color redPenColor;
  final Color highlighterColor;
  final Color checkColor;
  final Color crossColor;

  @override
  void paint(Canvas canvas, Size size) {
    for (final item in items) {
      switch (item) {
        case AppAnnotationStroke():
          _paintStroke(canvas, item);
        case AppAnnotationStamp():
          _paintStamp(canvas, item);
        case AppAnnotationCallout():
          // Rendered as draggable M3 pill overlay inside the RepaintBoundary.
          break;
      }
    }
    if (draftStroke != null) {
      _paintStroke(canvas, draftStroke!);
    }
  }

  void _paintStroke(Canvas canvas, AppAnnotationStroke stroke) {
    if (stroke.points.isEmpty) return;
    final isHighlighter = stroke.tool == AppAnnotationTool.highlighter;
    final resolvedColor =
        stroke.colorArgb != null
            ? Color(stroke.colorArgb!)
            : (isHighlighter ? highlighterColor : redPenColor);
    final effectiveWidth =
        isHighlighter ? stroke.strokeWidth * 3.2 : stroke.strokeWidth;

    final paint =
        Paint()
          ..color = resolvedColor
          ..strokeWidth = effectiveWidth
          ..strokeCap = isHighlighter ? StrokeCap.square : StrokeCap.round
          ..strokeJoin = StrokeJoin.round
          ..style = PaintingStyle.stroke;

    if (stroke.points.length == 1) {
      canvas.drawCircle(
        stroke.points.first,
        effectiveWidth / 2,
        Paint()..color = resolvedColor,
      );
      return;
    }

    final path = Path()..moveTo(stroke.points.first.dx, stroke.points.first.dy);
    for (var i = 1; i < stroke.points.length; i++) {
      final prev = stroke.points[i - 1];
      final curr = stroke.points[i];
      final mid = Offset((prev.dx + curr.dx) / 2, (prev.dy + curr.dy) / 2);
      path.quadraticBezierTo(prev.dx, prev.dy, mid.dx, mid.dy);
    }
    path.lineTo(stroke.points.last.dx, stroke.points.last.dy);
    canvas.drawPath(path, paint);
  }

  void _paintStamp(Canvas canvas, AppAnnotationStamp stamp) {
    final radius = stamp.size / 2;
    final center = stamp.position;
    final isCheck = stamp.tool == AppAnnotationTool.checkStamp;
    final color = isCheck ? checkColor : crossColor;

    final ringPaint =
        Paint()
          ..color = color.withValues(alpha: 0.14)
          ..style = PaintingStyle.fill;
    final strokePaint =
        Paint()
          ..color = color
          ..strokeWidth = 3.0
          ..strokeCap = StrokeCap.round
          ..strokeJoin = StrokeJoin.round
          ..style = PaintingStyle.stroke;

    canvas.drawCircle(center, radius, ringPaint);
    canvas.drawCircle(center, radius, strokePaint..strokeWidth = 2.0);

    strokePaint.strokeWidth = 3.0;
    if (isCheck) {
      final path =
          Path()
            ..moveTo(center.dx - radius * 0.45, center.dy + radius * 0.02)
            ..lineTo(center.dx - radius * 0.10, center.dy + radius * 0.38)
            ..lineTo(center.dx + radius * 0.48, center.dy - radius * 0.34);
      canvas.drawPath(path, strokePaint);
    } else {
      final d = radius * 0.38;
      canvas.drawLine(
        Offset(center.dx - d, center.dy - d),
        Offset(center.dx + d, center.dy + d),
        strokePaint,
      );
      canvas.drawLine(
        Offset(center.dx + d, center.dy - d),
        Offset(center.dx - d, center.dy + d),
        strokePaint,
      );
    }
  }

  @override
  bool shouldRepaint(covariant _AppAnnotationPainter oldDelegate) =>
      !identical(oldDelegate.items, items) ||
      oldDelegate.draftStroke != draftStroke;
}
