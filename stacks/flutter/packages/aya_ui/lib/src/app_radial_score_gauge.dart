import 'dart:math' as math;

import 'package:flutter/material.dart';

/// Semantic Material 3 accent role for [AppRadialScoreGauge] and [AppGaugeSegment].
enum AppGaugeTone { primary, secondary, tertiary, error }

/// Dimension segment for multi-ring or segmented 360-degree [AppRadialScoreGauge] views.
@immutable
class AppGaugeSegment {
  const AppGaugeSegment({
    required this.label,
    required this.value,
    this.tone = AppGaugeTone.primary,
    this.color,
  }) : assert(value >= 0.0);

  /// Creates an [AppGaugeSegment] from a `0..100` percentage score.
  factory AppGaugeSegment.fromPercentage({
    required String label,
    required double percentage,
    AppGaugeTone tone = AppGaugeTone.primary,
    Color? color,
  }) => AppGaugeSegment(
    label: label,
    value: (percentage / 100.0).clamp(0.0, 1.0),
    tone: tone,
    color: color,
  );

  /// Dimension title (for example, `'Conceptual Clarity'` or `'Punctuality'`).
  final String label;

  /// Normalized score in `0.0..1.0` (values `> 1.0` up to `100.0` are clamped to `1.0`).
  final double value;

  /// Semantic M3 palette role when [color] is omitted.
  final AppGaugeTone tone;

  /// Optional explicit ring color override.
  final Color? color;

  double get normalizedValue => value.clamp(0.0, 1.0);

  int get roundedPercentage => (normalizedValue * 100).round();
}

/// Multi-ring or single-ring Material 3 radial mastery and 360-evaluation gauge.
class AppRadialScoreGauge extends StatelessWidget {
  const AppRadialScoreGauge({
    this.value,
    this.percentage,
    this.centerLabel,
    this.subtitle,
    this.segments,
    this.multiRing = true,
    this.showLegend = true,
    this.size = 176,
    this.strokeWidth = 14,
    this.tone = AppGaugeTone.primary,
    this.animationDuration = const Duration(milliseconds: 220),
    this.semanticLabel = 'Score gauge',
    super.key,
  }) : assert(size >= 88),
       assert(strokeWidth >= 4);

  /// Normalized score in `0.0..1.0`. Ignored if [percentage] is supplied.
  final double? value;

  /// Percentage score in `0..100`. Takes precedence over [value] if supplied.
  final double? percentage;

  /// Prominent center readout (defaults to formatted `'NN%'`).
  final String? centerLabel;

  /// Secondary caption rendered below [centerLabel] or the gauge.
  final String? subtitle;

  /// Optional multi-dimension segments (such as 5-axis 360-degree evaluations).
  final List<AppGaugeSegment>? segments;

  /// Draws concentric `FitChart`-style nested rings when `true`, or equal-angle arc slices when `false`.
  final bool multiRing;

  /// Whether to render an accessible dimension legend beneath multi-segment gauges.
  final bool showLegend;

  /// Diameter of the radial gauge canvas (`>= 88`, default `176` on 8-pt grid).
  final double size;

  /// Arc thickness in single-ring mode.
  final double strokeWidth;

  /// Semantic color tone in single-ring mode.
  final AppGaugeTone tone;

  /// Smooth value transition duration (`220ms` default).
  final Duration animationDuration;

  /// Screen-reader subject label.
  final String semanticLabel;

  double get _resolvedProgress {
    if (percentage != null) {
      return (percentage! / 100.0).clamp(0.0, 1.0);
    }
    if (value != null) {
      return value!.clamp(0.0, 1.0);
    }
    final segs = segments;
    if (segs != null && segs.isNotEmpty) {
      var sum = 0.0;
      for (final seg in segs) {
        sum += seg.normalizedValue;
      }
      return (sum / segs.length).clamp(0.0, 1.0);
    }
    return 0.0;
  }

  static Color _resolveToneColor(
    AppGaugeTone tone,
    ColorScheme scheme, {
    int fallbackIndex = 0,
  }) => switch (tone) {
    AppGaugeTone.primary => switch (fallbackIndex % 4) {
      0 => scheme.primary,
      1 => scheme.secondary,
      2 => scheme.tertiary,
      _ => scheme.inversePrimary,
    },
    AppGaugeTone.secondary => scheme.secondary,
    AppGaugeTone.tertiary => scheme.tertiary,
    AppGaugeTone.error => scheme.error,
  };

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final progress = _resolvedProgress;
    final percentInt = (progress * 100).round();
    final effectiveCenterLabel = centerLabel ?? '$percentInt%';
    final segs = segments ?? const <AppGaugeSegment>[];
    final hasSegments = segs.isNotEmpty;

    final semanticValue = [
      effectiveCenterLabel,
      if (subtitle != null && subtitle!.trim().isNotEmpty) subtitle!.trim(),
      for (final seg in segs) '${seg.label}: ${seg.roundedPercentage}%',
    ].join(', ');

    final resolvedSegmentColors = <Color>[
      for (var i = 0; i < segs.length; i++)
        segs[i].color ??
            _resolveToneColor(
              segs[i].tone,
              scheme,
              fallbackIndex: segs[i].tone == AppGaugeTone.primary ? i : 0,
            ),
    ];

    final singleColor = _resolveToneColor(tone, scheme);

    return Semantics(
      container: true,
      label: semanticLabel,
      value: semanticValue,
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          TweenAnimationBuilder<double>(
            tween: Tween<double>(begin: progress, end: progress),
            duration: animationDuration,
            curve: Curves.easeOutCubic,
            builder: (context, animatedFactor, _) {
              final scaleFactor =
                  progress > 0
                      ? (animatedFactor / progress).clamp(0.0, 1.0)
                      : 1.0;

              return SizedBox.square(
                dimension: size,
                child: Stack(
                  alignment: Alignment.center,
                  children: [
                    Positioned.fill(
                      child: CustomPaint(
                        painter: _RadialScoreGaugePainter(
                          progress: animatedFactor,
                          singleColor: singleColor,
                          trackColor: scheme.surfaceContainerHighest,
                          strokeWidth: strokeWidth,
                          segments: segs,
                          segmentColors: resolvedSegmentColors,
                          segmentScale: scaleFactor,
                          multiRing: multiRing,
                        ),
                      ),
                    ),
                    ExcludeSemantics(
                      child: ConstrainedBox(
                        constraints: BoxConstraints(
                          maxWidth:
                              size * (hasSegments && multiRing ? 0.44 : 0.64),
                        ),
                        child: Column(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            Text(
                              effectiveCenterLabel,
                              textAlign: TextAlign.center,
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                              style: (hasSegments && multiRing
                                      ? theme.textTheme.titleLarge
                                      : theme.textTheme.headlineSmall)
                                  ?.copyWith(
                                    color: scheme.onSurface,
                                    fontWeight: FontWeight.w700,
                                    fontFeatures: const <FontFeature>[
                                      FontFeature.tabularFigures(),
                                    ],
                                  ),
                            ),
                            if (subtitle != null &&
                                subtitle!.trim().isNotEmpty &&
                                !(hasSegments && multiRing && size < 160)) ...[
                              const SizedBox(height: 4),
                              Text(
                                subtitle!.trim(),
                                textAlign: TextAlign.center,
                                maxLines: 2,
                                overflow: TextOverflow.ellipsis,
                                style: theme.textTheme.labelSmall?.copyWith(
                                  color: scheme.onSurfaceVariant,
                                ),
                              ),
                            ],
                          ],
                        ),
                      ),
                    ),
                  ],
                ),
              );
            },
          ),
          if (hasSegments && showLegend) ...[
            const SizedBox(height: 16),
            ExcludeSemantics(
              child: Wrap(
                spacing: 12,
                runSpacing: 8,
                alignment: WrapAlignment.center,
                children: [
                  for (var i = 0; i < segs.length; i++)
                    _SegmentLegendChip(
                      label: segs[i].label,
                      percentage: segs[i].roundedPercentage,
                      color: resolvedSegmentColors[i],
                    ),
                ],
              ),
            ),
          ],
        ],
      ),
    );
  }
}

class _SegmentLegendChip extends StatelessWidget {
  const _SegmentLegendChip({
    required this.label,
    required this.percentage,
    required this.color,
  });

  final String label;
  final int percentage;
  final Color color;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        DecoratedBox(
          decoration: BoxDecoration(color: color, shape: BoxShape.circle),
          child: const SizedBox.square(dimension: 10),
        ),
        const SizedBox(width: 6),
        Text(
          '$label ($percentage%)',
          style: theme.textTheme.labelMedium?.copyWith(
            color: scheme.onSurface,
            fontWeight: FontWeight.w500,
          ),
        ),
      ],
    );
  }
}

class _RadialScoreGaugePainter extends CustomPainter {
  const _RadialScoreGaugePainter({
    required this.progress,
    required this.singleColor,
    required this.trackColor,
    required this.strokeWidth,
    required this.segments,
    required this.segmentColors,
    required this.segmentScale,
    required this.multiRing,
  });

  final double progress;
  final Color singleColor;
  final Color trackColor;
  final double strokeWidth;
  final List<AppGaugeSegment> segments;
  final List<Color> segmentColors;
  final double segmentScale;
  final bool multiRing;

  static const double _startAngle = -math.pi / 2;
  static const double _fullSweep = math.pi * 2;

  @override
  void paint(Canvas canvas, Size size) {
    final center = Offset(size.width / 2, size.height / 2);
    final outerRadius = math.min(size.width, size.height) / 2;

    if (segments.isEmpty) {
      _paintSingleRing(canvas, center, outerRadius);
      return;
    }

    if (multiRing) {
      _paintConcentricRings(canvas, center, outerRadius);
    } else {
      _paintSegmentedSlices(canvas, center, outerRadius);
    }
  }

  void _paintSingleRing(Canvas canvas, Offset center, double outerRadius) {
    final radius = outerRadius - (strokeWidth / 2);
    if (radius <= 0) return;
    final rect = Rect.fromCircle(center: center, radius: radius);

    final trackPaint =
        Paint()
          ..color = trackColor
          ..strokeWidth = strokeWidth
          ..style = PaintingStyle.stroke;

    canvas.drawCircle(center, radius, trackPaint);

    if (progress <= 0) return;
    final activePaint =
        Paint()
          ..color = singleColor
          ..strokeWidth = strokeWidth
          ..strokeCap = StrokeCap.round
          ..style = PaintingStyle.stroke;

    canvas.drawArc(
      rect,
      _startAngle,
      _fullSweep * progress.clamp(0.0, 1.0),
      false,
      activePaint,
    );
  }

  void _paintConcentricRings(Canvas canvas, Offset center, double outerRadius) {
    final count = segments.length;
    final minInnerClear = outerRadius * 0.44;
    final availableBand = math.max(16.0, outerRadius - minInnerClear - 4.0);
    const gap = 3.0;
    final totalGaps = gap * (count - 1);
    final ringWidth = ((availableBand - totalGaps) / count).clamp(4.0, 14.0);

    for (var i = 0; i < count; i++) {
      final radius = outerRadius - (ringWidth / 2) - i * (ringWidth + gap);
      if (radius <= 8) break;
      final rect = Rect.fromCircle(center: center, radius: radius);

      final trackPaint =
          Paint()
            ..color = trackColor
            ..strokeWidth = ringWidth
            ..style = PaintingStyle.stroke;
      canvas.drawCircle(center, radius, trackPaint);

      final val = (segments[i].normalizedValue * segmentScale).clamp(0.0, 1.0);
      if (val <= 0) continue;

      final activePaint =
          Paint()
            ..color = segmentColors[i]
            ..strokeWidth = ringWidth
            ..strokeCap = StrokeCap.round
            ..style = PaintingStyle.stroke;
      canvas.drawArc(rect, _startAngle, _fullSweep * val, false, activePaint);
    }
  }

  void _paintSegmentedSlices(Canvas canvas, Offset center, double outerRadius) {
    final count = segments.length;
    final radius = outerRadius - (strokeWidth / 2);
    if (radius <= 0) return;
    final rect = Rect.fromCircle(center: center, radius: radius);

    final gapRadians = count > 1 ? 0.08 : 0.0;
    final sliceSweep = (_fullSweep - gapRadians * count) / count;
    if (sliceSweep <= 0) return;

    for (var i = 0; i < count; i++) {
      final sliceStart = _startAngle + i * (sliceSweep + gapRadians);
      final trackPaint =
          Paint()
            ..color = trackColor
            ..strokeWidth = strokeWidth
            ..strokeCap = StrokeCap.butt
            ..style = PaintingStyle.stroke;
      canvas.drawArc(rect, sliceStart, sliceSweep, false, trackPaint);

      final val = (segments[i].normalizedValue * segmentScale).clamp(0.0, 1.0);
      if (val <= 0) continue;

      final activePaint =
          Paint()
            ..color = segmentColors[i]
            ..strokeWidth = strokeWidth
            ..strokeCap = StrokeCap.butt
            ..style = PaintingStyle.stroke;
      canvas.drawArc(rect, sliceStart, sliceSweep * val, false, activePaint);
    }
  }

  @override
  bool shouldRepaint(covariant _RadialScoreGaugePainter oldDelegate) =>
      oldDelegate.progress != progress ||
      oldDelegate.singleColor != singleColor ||
      oldDelegate.trackColor != trackColor ||
      oldDelegate.strokeWidth != strokeWidth ||
      oldDelegate.multiRing != multiRing ||
      oldDelegate.segmentScale != segmentScale ||
      !identical(oldDelegate.segments, segments);
}
