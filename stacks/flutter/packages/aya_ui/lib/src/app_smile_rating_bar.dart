import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

/// Five canonical classroom & lesson feedback tiers replacing legacy `SmileRating`.
enum AppSmileRatingLevel {
  needsHelp(
    rating: 1,
    label: 'Needs Help',
    icon: Icons.sentiment_very_dissatisfied_rounded,
  ),
  unclear(
    rating: 2,
    label: 'Unclear',
    icon: Icons.sentiment_dissatisfied_rounded,
  ),
  okay(rating: 3, label: 'Okay', icon: Icons.sentiment_neutral_rounded),
  good(rating: 4, label: 'Good', icon: Icons.sentiment_satisfied_rounded),
  lovedIt(
    rating: 5,
    label: 'Loved It',
    icon: Icons.sentiment_very_satisfied_rounded,
  );

  const AppSmileRatingLevel({
    required this.rating,
    required this.label,
    required this.icon,
  });

  /// Integer score in `1..5`.
  final int rating;

  /// Human-readable tier caption.
  final String label;

  /// Expressive Material rounded sentiment vector icon.
  final IconData icon;

  /// Resolves an integer `1..5` into its [AppSmileRatingLevel], or `null` if out of range.
  static AppSmileRatingLevel? fromRating(int? value) {
    if (value == null) return null;
    for (final level in AppSmileRatingLevel.values) {
      if (level.rating == value) return level;
    }
    return null;
  }
}

/// Accessible 5-tier Material 3 smile-rating selector and distribution summary bar.
class AppSmileRatingBar extends StatelessWidget {
  const AppSmileRatingBar({
    this.selectedRating,
    this.onRatingChanged,
    this.readOnly = false,
    this.showLabels = true,
    this.distributionCounts,
    this.semanticLabel = 'Lesson rating',
    super.key,
  }) : assert(
         selectedRating == null || (selectedRating >= 1 && selectedRating <= 5),
       );

  /// Named constructor for read-only aggregate 5-tier rating distribution summary mode.
  const AppSmileRatingBar.distribution({
    required Map<int, int> counts,
    this.semanticLabel = 'Rating distribution summary',
    super.key,
  }) : selectedRating = null,
       onRatingChanged = null,
       readOnly = true,
       showLabels = true,
       distributionCounts = counts;

  /// Active selected rating (`1..5`), or `null` when unrated.
  final int? selectedRating;

  /// Callback invoked when the user selects a tier (`1..5`).
  final ValueChanged<int>? onRatingChanged;

  /// Disables selection interaction while preserving high-contrast visual display.
  final bool readOnly;

  /// Whether to render the tier caption beneath each face icon in selector mode.
  final bool showLabels;

  /// Optional per-rating (`1..5`) response counts enabling read-only distribution bar mode.
  final Map<int, int>? distributionCounts;

  /// Group accessibility label announced by screen readers.
  final String semanticLabel;

  static const Duration _microDuration = Duration(milliseconds: 150);

  (Color background, Color foreground, Color border) _tokensForLevel(
    AppSmileRatingLevel level,
    ColorScheme scheme, {
    required bool selected,
  }) {
    if (!selected) {
      return (
        scheme.surfaceContainerLow,
        scheme.onSurfaceVariant,
        scheme.outlineVariant,
      );
    }
    return switch (level) {
      AppSmileRatingLevel.needsHelp => (
        scheme.errorContainer,
        scheme.onErrorContainer,
        scheme.error,
      ),
      AppSmileRatingLevel.unclear => (
        scheme.tertiaryContainer,
        scheme.onTertiaryContainer,
        scheme.tertiary,
      ),
      AppSmileRatingLevel.okay => (
        scheme.secondaryContainer,
        scheme.onSecondaryContainer,
        scheme.secondary,
      ),
      AppSmileRatingLevel.good => (
        scheme.primaryContainer,
        scheme.onPrimaryContainer,
        scheme.primary,
      ),
      AppSmileRatingLevel.lovedIt => (
        scheme.primary,
        scheme.onPrimary,
        scheme.primary,
      ),
    };
  }

  KeyEventResult _handleArrowKeys(KeyEvent event) {
    if (readOnly || onRatingChanged == null || event is! KeyDownEvent) {
      return KeyEventResult.ignored;
    }
    final current = selectedRating ?? 3;
    if (event.logicalKey == LogicalKeyboardKey.arrowRight ||
        event.logicalKey == LogicalKeyboardKey.arrowUp) {
      final next = (current + 1).clamp(1, 5);
      if (next != selectedRating) onRatingChanged!(next);
      return KeyEventResult.handled;
    }
    if (event.logicalKey == LogicalKeyboardKey.arrowLeft ||
        event.logicalKey == LogicalKeyboardKey.arrowDown) {
      final prev = (current - 1).clamp(1, 5);
      if (prev != selectedRating) onRatingChanged!(prev);
      return KeyEventResult.handled;
    }
    return KeyEventResult.ignored;
  }

  @override
  Widget build(BuildContext context) {
    if (distributionCounts != null) {
      return _SmileDistributionSummary(
        counts: distributionCounts!,
        semanticLabel: semanticLabel,
        resolveTokens: _tokensForLevel,
      );
    }

    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final interactive = !readOnly && onRatingChanged != null;

    return Semantics(
      container: true,
      label: semanticLabel,
      child: Focus(
        canRequestFocus: false,
        onKeyEvent: (_, event) => _handleArrowKeys(event),
        child: LayoutBuilder(
          builder: (context, constraints) {
            // Use equal-width Row slots when >= 360px, or cleanly wrapping tiles below 360px.
            final useWrap = constraints.maxWidth < 340;
            final tiles = <Widget>[
              for (final level in AppSmileRatingLevel.values)
                _SmileOptionTile(
                  level: level,
                  selected: selectedRating == level.rating,
                  showLabel: showLabels,
                  interactive: interactive,
                  duration: _microDuration,
                  tokens: _tokensForLevel(
                    level,
                    scheme,
                    selected: selectedRating == level.rating,
                  ),
                  onSelect:
                      interactive ? () => onRatingChanged!(level.rating) : null,
                ),
            ];

            if (useWrap) {
              return Wrap(
                spacing: 8,
                runSpacing: 8,
                alignment: WrapAlignment.center,
                children: [
                  for (final tile in tiles) SizedBox(width: 92, child: tile),
                ],
              );
            }

            return Row(
              children: [
                for (var i = 0; i < tiles.length; i++) ...[
                  if (i > 0) const SizedBox(width: 8),
                  Expanded(child: tiles[i]),
                ],
              ],
            );
          },
        ),
      ),
    );
  }
}

class _SmileOptionTile extends StatefulWidget {
  const _SmileOptionTile({
    required this.level,
    required this.selected,
    required this.showLabel,
    required this.interactive,
    required this.duration,
    required this.tokens,
    required this.onSelect,
  });

  final AppSmileRatingLevel level;
  final bool selected;
  final bool showLabel;
  final bool interactive;
  final Duration duration;
  final (Color, Color, Color) tokens;
  final VoidCallback? onSelect;

  @override
  State<_SmileOptionTile> createState() => _SmileOptionTileState();
}

class _SmileOptionTileState extends State<_SmileOptionTile> {
  bool _focused = false;
  bool _pressed = false;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final (bg, fg, borderColor) = widget.tokens;
    final radius = BorderRadius.circular(12);

    final targetScale = _pressed ? 0.96 : (widget.selected ? 1.05 : 1.0);

    return Semantics(
      button: widget.interactive,
      enabled: widget.interactive,
      selected: widget.selected,
      label: '${widget.level.rating}: ${widget.level.label}',
      child: AnimatedScale(
        scale: targetScale,
        duration: widget.duration,
        curve: Curves.easeOut,
        child: AnimatedContainer(
          duration: widget.duration,
          curve: Curves.easeOut,
          constraints: const BoxConstraints(minHeight: 56, minWidth: 52),
          decoration: BoxDecoration(
            color: bg,
            borderRadius: radius,
            border: Border.all(
              color: _focused ? scheme.primary : borderColor,
              width: (widget.selected || _focused) ? 2 : 1,
            ),
          ),
          child: Material(
            type: MaterialType.transparency,
            child: InkWell(
              key: ValueKey<String>('aya_smile_rating_${widget.level.rating}'),
              borderRadius: radius,
              onTap: widget.onSelect,
              onFocusChange: (val) => setState(() => _focused = val),
              onHighlightChanged:
                  widget.interactive
                      ? (val) => setState(() => _pressed = val)
                      : null,
              child: Padding(
                padding: const EdgeInsets.symmetric(
                  horizontal: 8,
                  vertical: 10,
                ),
                child: ExcludeSemantics(
                  child: Column(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Icon(widget.level.icon, size: 28, color: fg),
                      if (widget.showLabel) ...[
                        const SizedBox(height: 6),
                        Text(
                          widget.level.label,
                          textAlign: TextAlign.center,
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: theme.textTheme.labelSmall?.copyWith(
                            color: fg,
                            fontWeight:
                                widget.selected
                                    ? FontWeight.w700
                                    : FontWeight.w600,
                          ),
                        ),
                      ],
                    ],
                  ),
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}

class _SmileDistributionSummary extends StatelessWidget {
  const _SmileDistributionSummary({
    required this.counts,
    required this.semanticLabel,
    required this.resolveTokens,
  });

  final Map<int, int> counts;
  final String semanticLabel;
  final (Color, Color, Color) Function(
    AppSmileRatingLevel level,
    ColorScheme scheme, {
    required bool selected,
  })
  resolveTokens;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    var totalResponses = 0;
    var weightedSum = 0;
    for (final level in AppSmileRatingLevel.values) {
      final count = (counts[level.rating] ?? 0).clamp(0, 1 << 30);
      totalResponses += count;
      weightedSum += count * level.rating;
    }
    final average = totalResponses > 0 ? (weightedSum / totalResponses) : 0.0;

    return Semantics(
      container: true,
      label:
          '$semanticLabel, ${average.toStringAsFixed(1)} out of 5 across $totalResponses responses',
      child: DecoratedBox(
        decoration: BoxDecoration(
          color: scheme.surfaceContainerLow,
          borderRadius: BorderRadius.circular(16),
          border: Border.all(color: scheme.outlineVariant),
        ),
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            mainAxisSize: MainAxisSize.min,
            children: [
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Text(
                    '${average.toStringAsFixed(1)} / 5.0',
                    style: theme.textTheme.titleMedium?.copyWith(
                      color: scheme.onSurface,
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  Text(
                    '$totalResponses ${totalResponses == 1 ? 'response' : 'responses'}',
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 12),
              for (final level in AppSmileRatingLevel.values.reversed) ...[
                Padding(
                  padding: const EdgeInsets.symmetric(vertical: 4),
                  child: _DistributionRow(
                    level: level,
                    count: (counts[level.rating] ?? 0).clamp(0, 1 << 30),
                    total: totalResponses,
                    barColor: resolveTokens(level, scheme, selected: true).$3,
                  ),
                ),
              ],
            ],
          ),
        ),
      ),
    );
  }
}

class _DistributionRow extends StatelessWidget {
  const _DistributionRow({
    required this.level,
    required this.count,
    required this.total,
    required this.barColor,
  });

  final AppSmileRatingLevel level;
  final int count;
  final int total;
  final Color barColor;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final ratio = total > 0 ? (count / total).clamp(0.0, 1.0) : 0.0;

    return Row(
      children: [
        Icon(level.icon, size: 18, color: scheme.onSurfaceVariant),
        const SizedBox(width: 8),
        SizedBox(
          width: 80,
          child: Text(
            level.label,
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: theme.textTheme.labelMedium?.copyWith(
              color: scheme.onSurface,
            ),
          ),
        ),
        const SizedBox(width: 8),
        Expanded(
          child: ClipRRect(
            borderRadius: BorderRadius.circular(999),
            child: LinearProgressIndicator(
              value: ratio,
              minHeight: 8,
              backgroundColor: scheme.surfaceContainerHighest,
              valueColor: AlwaysStoppedAnimation<Color>(barColor),
            ),
          ),
        ),
        const SizedBox(width: 12),
        SizedBox(
          width: 32,
          child: Text(
            '$count',
            textAlign: TextAlign.end,
            style: theme.textTheme.labelMedium?.copyWith(
              color: scheme.onSurfaceVariant,
              fontWeight: FontWeight.w600,
            ),
          ),
        ),
      ],
    );
  }
}
