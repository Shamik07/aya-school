import 'dart:async' show unawaited;
import 'dart:math' as math;

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

/// Interactive 3D Y-axis perspective flashcard for study and spaced-repetition review.
class AppFlipCard3D extends StatefulWidget {
  const AppFlipCard3D({
    required this.front,
    required this.back,
    this.isFlipped,
    this.initialFlipped = false,
    this.onFlipChanged,
    this.subjectLabel,
    this.chapterLabel,
    this.cardIndexLabel,
    this.frontSideLabel = 'Front',
    this.backSideLabel = 'Back',
    this.isFavorite = false,
    this.onFavoriteChanged,
    this.minHeight = 240,
    this.flipDuration = const Duration(milliseconds: 150),
    this.semanticLabel,
    this.focusNode,
    this.autofocus = false,
    super.key,
  }) : assert(minHeight >= 120);

  /// Front-face content (question, term, or prompt).
  final Widget front;

  /// Back-face content (answer, explanation, or worked solution).
  final Widget back;

  /// Controlled flipped state. Omit (`null`) for uncontrolled tap/keyboard flipping.
  final bool? isFlipped;

  /// Initial side when [isFlipped] is omitted (`false` = front, `true` = back).
  final bool initialFlipped;

  /// Fired whenever the user flips the card via tap, Space, or Enter.
  final ValueChanged<bool>? onFlipChanged;

  /// Optional subject pill shown in the card header (for example, `'Physics'`).
  final String? subjectLabel;

  /// Optional chapter pill shown in the card header (for example, `'Ch. 4 Optics'`).
  final String? chapterLabel;

  /// Optional progress counter shown in the header (for example, `'3 / 20'`).
  final String? cardIndexLabel;

  /// Subtle side badge label shown on the front face.
  final String frontSideLabel;

  /// Subtle side badge label shown on the back face.
  final String backSideLabel;

  /// Whether this flashcard is marked as a favorite/starred card.
  final bool isFavorite;

  /// Optional callback enabling the header star toggle button.
  final ValueChanged<bool>? onFavoriteChanged;

  /// Minimum card height (`>= 120`, default `240` on 8-pt grid).
  final double minHeight;

  /// Duration of the 3D Y-axis perspective rotation (`240ms` default).
  final Duration flipDuration;

  /// Optional custom screen-reader label override.
  final String? semanticLabel;

  /// Optional focus node for keyboard navigation.
  final FocusNode? focusNode;

  /// Whether this card requests initial keyboard focus.
  final bool autofocus;

  @override
  State<AppFlipCard3D> createState() => _AppFlipCard3DState();
}

class _AppFlipCard3DState extends State<AppFlipCard3D>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;
  late final CurvedAnimation _curvedAnimation;
  late bool _uncontrolledFlipped;

  bool get _effectiveIsFlipped => widget.isFlipped ?? _uncontrolledFlipped;

  bool get _canFlip => widget.isFlipped == null || widget.onFlipChanged != null;

  @override
  void initState() {
    super.initState();
    _uncontrolledFlipped = widget.initialFlipped;
    _controller = AnimationController(
      vsync: this,
      duration: widget.flipDuration,
      value: _effectiveIsFlipped ? 1.0 : 0.0,
    );
    _curvedAnimation = CurvedAnimation(
      parent: _controller,
      curve: Curves.easeOut,
    );
  }

  @override
  void didUpdateWidget(covariant AppFlipCard3D oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.flipDuration != widget.flipDuration) {
      _controller.duration = widget.flipDuration;
    }
    if (widget.isFlipped != null && widget.isFlipped != oldWidget.isFlipped) {
      _animateTo(widget.isFlipped!);
    }
  }

  @override
  void dispose() {
    _curvedAnimation.dispose();
    _controller.dispose();
    super.dispose();
  }

  void _animateTo(bool flipped) {
    if (flipped) {
      unawaited(_controller.forward());
    } else {
      unawaited(_controller.reverse());
    }
  }

  void _handleFlipTrigger() {
    if (!_canFlip) return;
    final next = !_effectiveIsFlipped;
    if (widget.isFlipped == null) {
      setState(() => _uncontrolledFlipped = next);
      _animateTo(next);
    }
    widget.onFlipChanged?.call(next);
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final isLight = theme.brightness == Brightness.light;
    final cardRadius = BorderRadius.circular(16);

    return AnimatedBuilder(
      animation: _curvedAnimation,
      builder: (context, _) {
        final angle = _curvedAnimation.value * math.pi;
        final showingFront = angle <= (math.pi / 2);
        // Subtracting pi on the back half keeps the back face completely
        // un-mirrored at rest (angle == pi => rotationY == 0).
        final effectiveAngle = showingFront ? angle : (angle - math.pi);
        final sideLabel =
            showingFront ? widget.frontSideLabel : widget.backSideLabel;

        final resolvedSemanticLabel =
            widget.semanticLabel ??
            [
              if (widget.subjectLabel != null &&
                  widget.subjectLabel!.trim().isNotEmpty)
                widget.subjectLabel!.trim(),
              if (widget.chapterLabel != null &&
                  widget.chapterLabel!.trim().isNotEmpty)
                widget.chapterLabel!.trim(),
              'Flashcard ($sideLabel side)',
              if (_canFlip) 'Activate to flip card',
            ].join(', ');

        final faceSurfaceColor =
            showingFront
                ? (isLight
                    ? scheme.surfaceContainerLowest
                    : scheme.surfaceContainerLow)
                : (isLight
                    ? scheme.surfaceContainerLow
                    : scheme.surfaceContainer);

        final borderColor =
            showingFront ? scheme.outlineVariant : scheme.primary;

        final matrix =
            Matrix4.identity()
              ..setEntry(3, 2, 0.001)
              ..rotateY(effectiveAngle);

        return Transform(
          alignment: Alignment.center,
          transform: matrix,
          child: Semantics(
            container: true,
            label: resolvedSemanticLabel,
            child: ConstrainedBox(
              constraints: BoxConstraints(minHeight: widget.minHeight),
              child: Material(
                color: faceSurfaceColor,
                shape: RoundedRectangleBorder(
                  borderRadius: cardRadius,
                  side: BorderSide(color: borderColor),
                ),
                clipBehavior: Clip.antiAlias,
                child: Focus(
                  onKeyEvent: (node, event) {
                    if (!_canFlip || event is! KeyDownEvent) {
                      return KeyEventResult.ignored;
                    }
                    final focusedCtx =
                        FocusManager.instance.primaryFocus?.context;
                    if (focusedCtx != null &&
                        focusedCtx.widget is EditableText) {
                      return KeyEventResult.ignored;
                    }
                    if (!node.hasFocus) {
                      return KeyEventResult.ignored;
                    }
                    if (event.logicalKey == LogicalKeyboardKey.space ||
                        event.logicalKey == LogicalKeyboardKey.enter) {
                      _handleFlipTrigger();
                      return KeyEventResult.handled;
                    }
                    return KeyEventResult.ignored;
                  },
                  child: InkWell(
                    focusNode: widget.focusNode,
                    autofocus: widget.autofocus,
                    borderRadius: cardRadius,
                    onTap: _canFlip ? _handleFlipTrigger : null,
                    child: Padding(
                      padding: const EdgeInsets.all(24),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        mainAxisAlignment: MainAxisAlignment.spaceBetween,
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          _FlipCardHeader(
                            subjectLabel: widget.subjectLabel,
                            chapterLabel: widget.chapterLabel,
                            cardIndexLabel: widget.cardIndexLabel,
                            sideLabel: sideLabel,
                            showingFront: showingFront,
                            isFavorite: widget.isFavorite,
                            onFavoriteChanged: widget.onFavoriteChanged,
                          ),
                          const SizedBox(height: 16),
                          KeyedSubtree(
                            key: ValueKey<bool>(showingFront),
                            child: showingFront ? widget.front : widget.back,
                          ),
                          const SizedBox(height: 16),
                          Row(
                            mainAxisAlignment: MainAxisAlignment.end,
                            children: [
                              Icon(
                                Icons.flip_outlined,
                                size: 16,
                                color: scheme.onSurfaceVariant,
                              ),
                              const SizedBox(width: 6),
                              Text(
                                showingFront
                                    ? 'Tap or press Space to reveal'
                                    : 'Tap or press Space to see prompt',
                                style: theme.textTheme.labelSmall?.copyWith(
                                  color: scheme.onSurfaceVariant,
                                ),
                              ),
                            ],
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
              ),
            ),
          ),
        );
      },
    );
  }
}

class _FlipCardHeader extends StatelessWidget {
  const _FlipCardHeader({
    required this.subjectLabel,
    required this.chapterLabel,
    required this.cardIndexLabel,
    required this.sideLabel,
    required this.showingFront,
    required this.isFavorite,
    required this.onFavoriteChanged,
  });

  final String? subjectLabel;
  final String? chapterLabel;
  final String? cardIndexLabel;
  final String sideLabel;
  final bool showingFront;
  final bool isFavorite;
  final ValueChanged<bool>? onFavoriteChanged;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final hasSubject = subjectLabel != null && subjectLabel!.trim().isNotEmpty;
    final hasChapter = chapterLabel != null && chapterLabel!.trim().isNotEmpty;
    final hasIndex =
        cardIndexLabel != null && cardIndexLabel!.trim().isNotEmpty;

    final sideBg =
        showingFront ? scheme.secondaryContainer : scheme.primaryContainer;
    final sideFg =
        showingFront ? scheme.onSecondaryContainer : scheme.onPrimaryContainer;

    return Row(
      children: [
        Expanded(
          child: Wrap(
            spacing: 8,
            runSpacing: 8,
            crossAxisAlignment: WrapCrossAlignment.center,
            children: [
              _HeaderPill(
                label: sideLabel,
                background: sideBg,
                foreground: sideFg,
              ),
              if (hasSubject)
                _HeaderPill(
                  label: subjectLabel!.trim(),
                  background: scheme.primaryContainer,
                  foreground: scheme.onPrimaryContainer,
                ),
              if (hasChapter)
                _HeaderPill(
                  label: chapterLabel!.trim(),
                  background: scheme.surfaceContainerHighest,
                  foreground: scheme.onSurfaceVariant,
                ),
              if (hasIndex)
                Text(
                  cardIndexLabel!.trim(),
                  style: theme.textTheme.labelMedium?.copyWith(
                    color: scheme.onSurfaceVariant,
                    fontWeight: FontWeight.w600,
                  ),
                ),
            ],
          ),
        ),
        if (onFavoriteChanged != null)
          IconButton(
            tooltip: isFavorite ? 'Remove from favorites' : 'Add to favorites',
            onPressed: () => onFavoriteChanged!(!isFavorite),
            icon: Icon(
              isFavorite ? Icons.star_rounded : Icons.star_outline_rounded,
              color: isFavorite ? scheme.primary : scheme.onSurfaceVariant,
            ),
          ),
      ],
    );
  }
}

class _HeaderPill extends StatelessWidget {
  const _HeaderPill({
    required this.label,
    required this.background,
    required this.foreground,
  });

  final String label;
  final Color background;
  final Color foreground;

  @override
  Widget build(BuildContext context) => DecoratedBox(
    decoration: BoxDecoration(
      color: background,
      borderRadius: BorderRadius.circular(999),
    ),
    child: Padding(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
      child: Text(
        label,
        style: Theme.of(context).textTheme.labelMedium?.copyWith(
          color: foreground,
          fontWeight: FontWeight.w600,
        ),
      ),
    ),
  );
}
