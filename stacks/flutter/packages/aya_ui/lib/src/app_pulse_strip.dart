import 'package:flutter/material.dart';

import 'app_theme.dart';

/// A single IST day entry for [AppSparklineCard].
final class AppAttendancePoint {
  const AppAttendancePoint({required this.label, required this.pct});

  final String label;
  final double pct;
}

/// A single month entry for [AppMiniBarCard].
final class AppCashFlowPoint {
  const AppCashFlowPoint({
    required this.month,
    required this.income,
    required this.expense,
  });

  final String month;
  final double income;
  final double expense;
}

/// Pure-Flutter 7-day attendance sparkline card with a quiet dotted 90% line.
class AppSparklineCard extends StatelessWidget {
  const AppSparklineCard({
    required this.title,
    required this.headlineValue,
    required this.subtitle,
    required this.points,
    this.targetPct = 90,
    super.key,
  });

  final String title;
  final String headlineValue;
  final String subtitle;
  final List<AppAttendancePoint> points;
  final double targetPct;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    return _PulseCardShell(
      title: title,
      headlineValue: headlineValue,
      subtitle: subtitle,
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          SizedBox(
            height: 32,
            child: CustomPaint(
              painter: _SparklinePainter(
                values: [for (final p in points) p.pct.clamp(0, 100)],
                lineColor: scheme.primary,
                fillColor: scheme.primary.withValues(alpha: 0.12),
                refColor: surfaces.mutedInk.withValues(alpha: 0.45),
                targetPct: targetPct,
              ),
              size: Size.infinite,
            ),
          ),
          if (points.length >= 2) ...[
            const SizedBox(height: 4),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text(
                  points.first.label,
                  style: theme.textTheme.labelSmall?.copyWith(
                    color: surfaces.mutedInk,
                    fontSize: 10,
                  ),
                ),
                Text(
                  '${targetPct.round()}% target',
                  style: theme.textTheme.labelSmall?.copyWith(
                    color: surfaces.mutedInk,
                    fontSize: 10,
                  ),
                ),
                Text(
                  points.last.label,
                  style: theme.textTheme.labelSmall?.copyWith(
                    color: surfaces.mutedInk,
                    fontSize: 10,
                  ),
                ),
              ],
            ),
          ],
        ],
      ),
    );
  }
}

/// Pure-Flutter horizontal Fee Collection progress bar card (calm copy).
class AppCollectionProgressCard extends StatelessWidget {
  const AppCollectionProgressCard({
    required this.title,
    required this.headlineValue,
    required this.subtitle,
    required this.progress,
    this.pendingLabel,
    super.key,
  });

  final String title;
  final String headlineValue;
  final String subtitle;
  final double progress;
  final String? pendingLabel;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final clamped = progress.clamp(0.0, 1.0);
    return _PulseCardShell(
      title: title,
      headlineValue: headlineValue,
      subtitle: subtitle,
      child: Column(
        mainAxisAlignment: MainAxisAlignment.end,
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          ClipRRect(
            borderRadius: BorderRadius.circular(999),
            child: LinearProgressIndicator(
              value: clamped,
              minHeight: 8,
              backgroundColor: scheme.surfaceContainer,
              valueColor: AlwaysStoppedAnimation<Color>(scheme.primary),
            ),
          ),
          if (pendingLabel != null && pendingLabel!.isNotEmpty) ...[
            const SizedBox(height: 8),
            Text(
              pendingLabel!,
              maxLines: 1,
              overflow: TextOverflow.ellipsis,
              style: AppTheme.dataTextStyle(
                theme.textTheme.labelSmall?.copyWith(color: surfaces.mutedInk),
              ),
            ),
          ],
        ],
      ),
    );
  }
}

/// Pure-Flutter 3-month Income vs Expense paired mini-bar card.
class AppMiniBarCard extends StatelessWidget {
  const AppMiniBarCard({
    required this.title,
    required this.headlineValue,
    required this.subtitle,
    required this.months,
    super.key,
  });

  final String title;
  final String headlineValue;
  final String subtitle;
  final List<AppCashFlowPoint> months;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    return _PulseCardShell(
      title: title,
      headlineValue: headlineValue,
      subtitle: subtitle,
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          SizedBox(
            height: 32,
            child: CustomPaint(
              painter: _PairedBarsPainter(
                months: months,
                incomeColor: scheme.primary,
                expenseColor: surfaces.mutedInk.withValues(alpha: 0.45),
              ),
              size: Size.infinite,
            ),
          ),
          if (months.isNotEmpty) ...[
            const SizedBox(height: 4),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                for (final m in months)
                  Text(
                    m.month,
                    style: theme.textTheme.labelSmall?.copyWith(
                      color: surfaces.mutedInk,
                      fontSize: 10,
                    ),
                  ),
              ],
            ),
          ],
        ],
      ),
    );
  }
}

class _PulseCardShell extends StatelessWidget {
  const _PulseCardShell({
    required this.title,
    required this.headlineValue,
    required this.subtitle,
    required this.child,
  });

  final String title;
  final String headlineValue;
  final String subtitle;
  final Widget child;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final surfaces = AppTheme.surfaceOf(context);
    return DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: surfaces.cardBorder),
        boxShadow: surfaces.cardShadows,
      ),
      child: SizedBox(
        height: 136,
        child: Padding(
          padding: const EdgeInsets.all(14),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Row(
                children: [
                  Expanded(
                    child: Text(
                      title,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: theme.textTheme.labelMedium?.copyWith(
                        color: surfaces.mutedInk,
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                  ),
                  const SizedBox(width: 8),
                  Text(
                    subtitle,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: theme.textTheme.labelSmall?.copyWith(
                      color: surfaces.mutedInk,
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 2),
              Text(
                headlineValue,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: AppTheme.dataTextStyle(
                  theme.textTheme.titleLarge?.copyWith(
                    fontWeight: FontWeight.w700,
                  ),
                ),
              ),
              const Spacer(),
              child,
            ],
          ),
        ),
      ),
    );
  }
}

class _SparklinePainter extends CustomPainter {
  _SparklinePainter({
    required this.values,
    required this.lineColor,
    required this.fillColor,
    required this.refColor,
    required this.targetPct,
  });

  final List<double> values;
  final Color lineColor;
  final Color fillColor;
  final Color refColor;
  final double targetPct;

  @override
  void paint(Canvas canvas, Size size) {
    final minVal = 60.0;
    final maxVal = 100.0;
    double yFor(double v) =>
        size.height -
        ((v.clamp(minVal, maxVal) - minVal) / (maxVal - minVal)) * size.height;

    // Dotted target reference line (e.g. 90%).
    final refY = yFor(targetPct);
    final refPaint =
        Paint()
          ..color = refColor
          ..strokeWidth = 1;
    const dashWidth = 4.0;
    const dashGap = 4.0;
    for (double x = 0; x < size.width; x += dashWidth + dashGap) {
      canvas.drawLine(
        Offset(x, refY),
        Offset((x + dashWidth).clamp(0, size.width), refY),
        refPaint,
      );
    }

    if (values.isEmpty) return;
    final step = values.length == 1 ? 0.0 : size.width / (values.length - 1);
    final linePath = Path();
    final fillPath = Path();
    for (var i = 0; i < values.length; i++) {
      final x = values.length == 1 ? size.width / 2 : i * step;
      final y = yFor(values[i]);
      if (i == 0) {
        linePath.moveTo(x, y);
        fillPath.moveTo(x, size.height);
        fillPath.lineTo(x, y);
      } else {
        linePath.lineTo(x, y);
        fillPath.lineTo(x, y);
      }
    }
    fillPath.lineTo(
      values.length == 1 ? size.width / 2 : size.width,
      size.height,
    );
    fillPath.close();

    canvas.drawPath(fillPath, Paint()..color = fillColor);
    canvas.drawPath(
      linePath,
      Paint()
        ..color = lineColor
        ..style = PaintingStyle.stroke
        ..strokeWidth = 2
        ..strokeCap = StrokeCap.round
        ..strokeJoin = StrokeJoin.round,
    );
  }

  @override
  bool shouldRepaint(covariant _SparklinePainter oldDelegate) =>
      oldDelegate.values != values ||
      oldDelegate.lineColor != lineColor ||
      oldDelegate.targetPct != targetPct;
}

class _PairedBarsPainter extends CustomPainter {
  _PairedBarsPainter({
    required this.months,
    required this.incomeColor,
    required this.expenseColor,
  });

  final List<AppCashFlowPoint> months;
  final Color incomeColor;
  final Color expenseColor;

  @override
  void paint(Canvas canvas, Size size) {
    if (months.isEmpty) return;
    var maxVal = 1.0;
    for (final m in months) {
      if (m.income > maxVal) maxVal = m.income;
      if (m.expense > maxVal) maxVal = m.expense;
    }
    final groupWidth = size.width / months.length;
    final barWidth = (groupWidth * 0.28).clamp(6.0, 22.0);
    const gap = 4.0;
    final incomePaint = Paint()..color = incomeColor;
    final expensePaint = Paint()..color = expenseColor;
    for (var i = 0; i < months.length; i++) {
      final centerX = groupWidth * i + groupWidth / 2;
      final incH = (months[i].income / maxVal) * size.height;
      final expH = (months[i].expense / maxVal) * size.height;
      canvas.drawRRect(
        RRect.fromRectAndRadius(
          Rect.fromLTWH(
            centerX - barWidth - gap / 2,
            size.height - incH,
            barWidth,
            incH,
          ),
          const Radius.circular(3),
        ),
        incomePaint,
      );
      canvas.drawRRect(
        RRect.fromRectAndRadius(
          Rect.fromLTWH(centerX + gap / 2, size.height - expH, barWidth, expH),
          const Radius.circular(3),
        ),
        expensePaint,
      );
    }
  }

  @override
  bool shouldRepaint(covariant _PairedBarsPainter oldDelegate) =>
      oldDelegate.months != months ||
      oldDelegate.incomeColor != incomeColor ||
      oldDelegate.expenseColor != expenseColor;
}
