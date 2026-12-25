import 'dart:math' as math;

import 'package:flutter/material.dart';

/// 2-tier optical clean-room Pulli Kolam Crest (`1C-Kolam C`, D15 Plaster · Chalkboard · Teak).
///
/// - Display (`size >= 44`): Matte Chalkboard Green (`#1F362B`) tile with notched
///   Warm Sunlit Timber (`#D8A575`) corner frame enclosing the symmetrical Plaster
///   (`#F5EFE6`) Pulli Kolam diamond knot and sunlit timber pulli dots.
/// - Micro (`size < 44`): Borderless tile with thickened strokes so the knot stays
///   razor-sharp in top bars, rails, and compact badges.
class AyaBrandMark extends StatelessWidget {
  const AyaBrandMark({
    this.size = 28,
    this.showWordmark = false,
    this.wordmarkText = 'Aya',
    this.monochrome = false,
    this.color,
    this.surfaceColor,
    this.dotColor,
    super.key,
  });

  /// Square dimension of the geometric emblem.
  final double size;

  /// Whether to render the `Aya` wordmark beside the emblem.
  final bool showWordmark;

  /// Optional custom wordmark text (defaults to `'Aya'`).
  final String wordmarkText;

  /// Uses high-contrast monochrome styling (for dark Slateboard / editorial panels).
  final bool monochrome;

  /// Optional override for the emblem tile background.
  final Color? color;

  /// Optional override for the Pulli Kolam linework inside the emblem.
  final Color? surfaceColor;

  /// Optional override for the pulli dots and display frame.
  final Color? dotColor;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final bg =
        color ??
        (monochrome ? AyaEditorialTokens.surface : AyaEditorialTokens.surface);
    final line =
        surfaceColor ??
        (monochrome ? AyaEditorialTokens.ink : AyaEditorialTokens.ink);
    final accent =
        dotColor ??
        (monochrome ? AyaEditorialTokens.brass : AyaEditorialTokens.brass);
    final wordColor = monochrome ? AyaEditorialTokens.ink : scheme.onSurface;
    final isDisplay = size >= 44;

    final emblem = SizedBox(
      width: size,
      height: size,
      child: CustomPaint(
        painter: _PulliKolamPainter(
          background: bg,
          lineColor: line,
          accentColor: accent,
          showFrame: isDisplay,
        ),
      ),
    );

    if (!showWordmark) {
      return emblem;
    }

    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        emblem,
        SizedBox(width: size * 0.34),
        Text(
          wordmarkText,
          style: theme.textTheme.titleLarge?.copyWith(
            fontFamily: 'PlusJakartaSans',
            package: 'aya_ui',
            fontWeight: FontWeight.w700,
            fontSize: size * 0.64,
            letterSpacing: -0.4,
            height: 1.0,
            color: wordColor,
          ),
        ),
      ],
    );
  }
}

/// Editorial Plaster · Chalkboard · Teak panel tokens exported from `aya_ui`
/// so app views never hardcode raw `Color(...)` literals (`check-guardrails.ts`).
abstract final class AyaEditorialTokens {
  static const Color surface = Color(0xFF1F362B);
  static const Color border = Color(0xFF2E4D3E);
  static const Color glowStart = Color(0xFF274537);
  static const Color glowEnd = Color(0xFF14241C);
  static const Color ink = Color(0xFFF5EFE6);
  static const Color inkBody = Color(0xD9F5EFE6);
  static const Color inkMuted = Color(0xB3F5EFE6);
  static const Color inkSubtle = Color(0xCCF5EFE6);
  static const Color brass = Color(0xFFD8A575);
  static const Color teak = Color(0xFF865B39);
  static const Color deepTeak = Color(0xFF6F4120);
  static const Color wellBackground = Color(0x1FF5EFE6);
  static const Color wellBorder = Color(0x33D8A575);
  static const Color wellIcon = Color(0xFFD8A575);
  // Multi-role spectrum tints for editorial sign-in highlights
  static const Color roleEmeraldTint = Color(0xFFA3C2B0);
  static const Color roleAmberTint = Color(0xFFD8A575);
  static const Color roleIndigoTint = Color(0xFFB98253);
  static const Color warmCanvas = Color(0xFFF5EFE6);
}

class _PulliKolamPainter extends CustomPainter {
  const _PulliKolamPainter({
    required this.background,
    required this.lineColor,
    required this.accentColor,
    required this.showFrame,
  });

  final Color background;
  final Color lineColor;
  final Color accentColor;
  final bool showFrame;

  @override
  void paint(Canvas canvas, Size size) {
    final s = size.width / 72.0;
    canvas.save();
    canvas.scale(s, size.height / 72.0);

    final tileRect = RRect.fromRectAndRadius(
      const Rect.fromLTWH(0, 0, 72, 72),
      const Radius.circular(16),
    );
    canvas.drawRRect(tileRect, Paint()..color = background);

    if (showFrame) {
      final framePath =
          Path()
            ..moveTo(14, 5)
            ..lineTo(58, 5)
            ..quadraticBezierTo(58, 14, 67, 14)
            ..lineTo(67, 58)
            ..quadraticBezierTo(58, 58, 58, 67)
            ..lineTo(14, 67)
            ..quadraticBezierTo(14, 58, 5, 58)
            ..lineTo(5, 14)
            ..quadraticBezierTo(14, 14, 14, 5)
            ..close();
      canvas.drawPath(
        framePath,
        Paint()
          ..color = accentColor
          ..style = PaintingStyle.stroke
          ..strokeWidth = 1.8,
      );
    }

    final knotPaint =
        Paint()
          ..color = lineColor
          ..style = PaintingStyle.stroke
          ..strokeWidth = showFrame ? 2.3 : 3.2
          ..strokeCap = StrokeCap.round
          ..strokeJoin = StrokeJoin.round;

    // Rotated center diamond (18x18 rx=3 around 36,36)
    canvas.save();
    canvas.translate(36, 36);
    canvas.rotate(math.pi / 4);
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        const Rect.fromLTWH(-9, -9, 18, 18),
        const Radius.circular(3),
      ),
      knotPaint,
    );
    canvas.restore();

    // Vertical Pulli Kolam continuous loop
    final verticalLoop =
        Path()
          ..moveTo(36, 14)
          ..cubicTo(39.5, 14, 41.5, 17, 39.5, 20.5)
          ..lineTo(26, 34)
          ..cubicTo(22.5, 37.5, 22.5, 34.5, 26, 38)
          ..lineTo(39.5, 51.5)
          ..cubicTo(41.5, 55, 39.5, 58, 36, 58)
          ..cubicTo(32.5, 58, 30.5, 55, 32.5, 51.5)
          ..lineTo(46, 38)
          ..cubicTo(49.5, 34.5, 49.5, 37.5, 46, 34)
          ..lineTo(32.5, 20.5)
          ..cubicTo(30.5, 17, 32.5, 14, 36, 14)
          ..close();
    canvas.drawPath(verticalLoop, knotPaint);

    // Horizontal Pulli Kolam continuous loop
    final horizontalLoop =
        Path()
          ..moveTo(14, 36)
          ..cubicTo(14, 32.5, 17, 30.5, 20.5, 32.5)
          ..lineTo(34, 46)
          ..cubicTo(37.5, 49.5, 34.5, 49.5, 38, 46)
          ..lineTo(51.5, 32.5)
          ..cubicTo(55, 30.5, 58, 32.5, 58, 36)
          ..cubicTo(58, 39.5, 55, 41.5, 51.5, 39.5)
          ..lineTo(38, 26)
          ..cubicTo(34.5, 22.5, 37.5, 22.5, 34, 26)
          ..lineTo(20.5, 39.5)
          ..cubicTo(17, 41.5, 14, 39.5, 14, 36)
          ..close();
    canvas.drawPath(horizontalLoop, knotPaint);

    // 5 Antique Brass pulli dots
    final dotPaint =
        Paint()
          ..color = accentColor
          ..style = PaintingStyle.fill;
    final centerR = showFrame ? 2.1 : 2.4;
    final outerR = showFrame ? 1.7 : 2.1;
    canvas.drawCircle(const Offset(36, 36), centerR, dotPaint);
    canvas.drawCircle(const Offset(36, 18.5), outerR, dotPaint);
    canvas.drawCircle(const Offset(36, 53.5), outerR, dotPaint);
    canvas.drawCircle(const Offset(18.5, 36), outerR, dotPaint);
    canvas.drawCircle(const Offset(53.5, 36), outerR, dotPaint);

    canvas.restore();
  }

  @override
  bool shouldRepaint(covariant _PulliKolamPainter oldDelegate) =>
      oldDelegate.background != background ||
      oldDelegate.lineColor != lineColor ||
      oldDelegate.accentColor != accentColor ||
      oldDelegate.showFrame != showFrame;
}
