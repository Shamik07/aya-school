import 'package:flutter/material.dart';

/// Material 3 timed quiz/exam countdown pill with progress ring/bar and urgent state.
class AppCountdownTimerPill extends StatelessWidget {
  const AppCountdownTimerPill({
    required this.remainingSeconds,
    this.totalSeconds,
    this.urgentThresholdSeconds = 10,
    this.showProgressBar = true,
    this.isPaused = false,
    this.label,
    this.semanticLabel = 'Time remaining',
    super.key,
  }) : assert(urgentThresholdSeconds >= 0);

  /// Remaining countdown duration in whole seconds (negative values clamp to `0`).
  final int remainingSeconds;

  /// Optional total duration in seconds used to compute progress (`0.0..1.0`).
  final int? totalSeconds;

  /// Threshold at or below which the pill switches to urgent `errorContainer` styling.
  final int urgentThresholdSeconds;

  /// Whether to render a compact inline progress bar alongside the progress ring.
  final bool showProgressBar;

  /// Indicates whether the countdown timer is currently paused.
  final bool isPaused;

  /// Optional leading text label (for example, `'Time left'`).
  final String? label;

  /// Screen-reader announcement prefix.
  final String semanticLabel;

  /// Whether this pill is currently in the urgent countdown threshold (`<= urgentThresholdSeconds`).
  bool get isUrgent => clampedSeconds <= urgentThresholdSeconds;

  /// Remaining seconds clamped to `>= 0`.
  int get clampedSeconds => remainingSeconds < 0 ? 0 : remainingSeconds;

  /// Formats [seconds] as `MM:SS` (for example, `05:30` or `00:09`).
  static String formatMmSs(int seconds) {
    final safe = seconds < 0 ? 0 : seconds;
    final minutes = safe ~/ 60;
    final secs = safe % 60;
    final mm = minutes.toString().padLeft(2, '0');
    final ss = secs.toString().padLeft(2, '0');
    return '$mm:$ss';
  }

  double get _progress {
    final total = totalSeconds;
    if (total == null || total <= 0) {
      return clampedSeconds > 0 ? 1.0 : 0.0;
    }
    return (clampedSeconds / total).clamp(0.0, 1.0);
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final urgent = isUrgent;
    final formatted = formatMmSs(clampedSeconds);
    final progress = _progress;

    final backgroundColor =
        urgent ? scheme.errorContainer : scheme.secondaryContainer;
    final foregroundColor =
        urgent ? scheme.onErrorContainer : scheme.onSecondaryContainer;
    final accentColor = urgent ? scheme.error : scheme.primary;
    final borderColor = urgent ? scheme.error : scheme.outlineVariant;
    final trackColor =
        urgent
            ? scheme.onErrorContainer.withValues(alpha: 0.2)
            : scheme.onSecondaryContainer.withValues(alpha: 0.2);

    final resolvedSemantics = [
      semanticLabel,
      if (isPaused) 'Paused',
      if (urgent) 'Urgent',
    ].join(', ');

    return Semantics(
      container: true,
      liveRegion: urgent,
      label: resolvedSemantics,
      value: formatted,
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 200),
        curve: Curves.easeOut,
        decoration: BoxDecoration(
          color: backgroundColor,
          borderRadius: BorderRadius.circular(999),
          border: Border.all(color: borderColor, width: urgent ? 1.5 : 1.0),
        ),
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
        child: ExcludeSemantics(
          child: Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              SizedBox.square(
                dimension: 18,
                child: Stack(
                  alignment: Alignment.center,
                  children: [
                    CircularProgressIndicator(
                      value: progress,
                      strokeWidth: 2.2,
                      backgroundColor: trackColor,
                      valueColor: AlwaysStoppedAnimation<Color>(
                        urgent ? foregroundColor : accentColor,
                      ),
                    ),
                    Icon(
                      isPaused
                          ? Icons.pause_rounded
                          : (urgent
                              ? Icons.alarm_rounded
                              : Icons.timer_outlined),
                      size: 11,
                      color: foregroundColor,
                    ),
                  ],
                ),
              ),
              if (label != null && label!.trim().isNotEmpty) ...[
                const SizedBox(width: 8),
                Text(
                  label!.trim(),
                  style: theme.textTheme.labelMedium?.copyWith(
                    color: foregroundColor,
                    fontWeight: FontWeight.w500,
                  ),
                ),
              ],
              const SizedBox(width: 8),
              Text(
                formatted,
                style: theme.textTheme.labelLarge?.copyWith(
                  color: foregroundColor,
                  fontWeight: FontWeight.w700,
                  fontFeatures: const <FontFeature>[
                    FontFeature.tabularFigures(),
                  ],
                ),
              ),
              if (showProgressBar &&
                  totalSeconds != null &&
                  totalSeconds! > 0) ...[
                const SizedBox(width: 8),
                SizedBox(
                  width: 36,
                  child: ClipRRect(
                    borderRadius: BorderRadius.circular(999),
                    child: LinearProgressIndicator(
                      value: progress,
                      minHeight: 4,
                      backgroundColor: trackColor,
                      valueColor: AlwaysStoppedAnimation<Color>(
                        foregroundColor,
                      ),
                    ),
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
