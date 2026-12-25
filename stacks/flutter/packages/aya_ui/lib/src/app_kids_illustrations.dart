import 'dart:math' as math;

import 'package:flutter/material.dart';

/// Cheerful sunlit pastel tile tones for Young Kids OS (`DESIGN.md` §4.1).
enum AppKidsTilePalette { peach, mint, sky, sun, berry, lavender }

/// Color bundle for a single Young Kids OS tile card.
@immutable
class AyaKidsTileColors {
  const AyaKidsTileColors({
    required this.cardBackground,
    required this.border,
    required this.wellBackground,
    required this.ink,
  });

  final Color cardBackground;
  final Color border;
  final Color wellBackground;
  final Color ink;
}

/// Hand-crafted sunlit Young Kids OS palette (`DESIGN.md` §4.1, Light-only).
abstract final class AyaKidsPalette {
  static const Color canvas = Color(0xFFFFFBF5);
  static const Color cardSurface = Color(0xFFFFFFFF);
  static const Color primaryInk = Color(0xFF1E293B);
  static const Color secondaryInk = Color(0xFF475569);
  static const Color borderNeutral = Color(0xFFF3E2CE);

  static const AyaKidsTileColors peach = AyaKidsTileColors(
    cardBackground: Color(0xFFFFF3E8),
    border: Color(0xFFFED7AA),
    wellBackground: Color(0xFFFFEDD5),
    ink: Color(0xFFC2410C),
  );

  static const AyaKidsTileColors mint = AyaKidsTileColors(
    cardBackground: Color(0xFFECFDF5),
    border: Color(0xFFA7F3D0),
    wellBackground: Color(0xFFD1FAE5),
    ink: Color(0xFF047857),
  );

  static const AyaKidsTileColors sky = AyaKidsTileColors(
    cardBackground: Color(0xFFEFF6FF),
    border: Color(0xFFBFDBFE),
    wellBackground: Color(0xFFDBEAFE),
    ink: Color(0xFF1D4ED8),
  );

  static const AyaKidsTileColors sun = AyaKidsTileColors(
    cardBackground: Color(0xFFFEF9E7),
    border: Color(0xFFFDE68A),
    wellBackground: Color(0xFFFEF3C7),
    ink: Color(0xFFB45309),
  );

  static const AyaKidsTileColors berry = AyaKidsTileColors(
    cardBackground: Color(0xFFFDF2F8),
    border: Color(0xFFFBCFE8),
    wellBackground: Color(0xFFFCE7F3),
    ink: Color(0xFFBE185D),
  );

  static const AyaKidsTileColors lavender = AyaKidsTileColors(
    cardBackground: Color(0xFFF5F3FF),
    border: Color(0xFFDDD6FE),
    wellBackground: Color(0xFFEDE9FE),
    ink: Color(0xFF6D28D9),
  );

  static AyaKidsTileColors tokensFor(AppKidsTilePalette palette) =>
      switch (palette) {
        AppKidsTilePalette.peach => peach,
        AppKidsTilePalette.mint => mint,
        AppKidsTilePalette.sky => sky,
        AppKidsTilePalette.sun => sun,
        AppKidsTilePalette.berry => berry,
        AppKidsTilePalette.lavender => lavender,
      };
}

/// Offline custom vector illustration subjects for all 12 Kids tiles + Today at School strip.
enum AppKidsIllustrationKind {
  videos,
  games,
  books,
  apps,
  friends,
  teachers,
  mom,
  dad,
  badges,
  photos,
  switchAccount,
  exit,
  circleTime,
  art,
  lunch,
  home,
}

/// Crisp offline `CustomPainter` vector artwork for Young Kids OS.
class AppKidsIllustration extends StatelessWidget {
  const AppKidsIllustration({
    required this.kind,
    this.size = 38,
    this.accentColor,
    super.key,
  });

  final AppKidsIllustrationKind kind;
  final double size;
  final Color? accentColor;

  @override
  Widget build(BuildContext context) {
    final resolvedAccent = accentColor ?? Theme.of(context).colorScheme.primary;
    return SizedBox.square(
      dimension: size,
      child: CustomPaint(
        painter: _KidsIllustrationPainter(kind: kind, accent: resolvedAccent),
      ),
    );
  }
}

class _KidsIllustrationPainter extends CustomPainter {
  const _KidsIllustrationPainter({required this.kind, required this.accent});

  final AppKidsIllustrationKind kind;
  final Color accent;

  @override
  void paint(Canvas canvas, Size size) {
    canvas.save();
    canvas.scale(size.width / 100, size.height / 100);

    final stroke =
        Paint()
          ..color = const Color(0xFF1E293B)
          ..style = PaintingStyle.stroke
          ..strokeWidth = 4.2
          ..strokeCap = StrokeCap.round
          ..strokeJoin = StrokeJoin.round;

    final accentFill =
        Paint()
          ..color = accent
          ..style = PaintingStyle.fill;

    final softAccentFill =
        Paint()
          ..color = accent.withValues(alpha: 0.22)
          ..style = PaintingStyle.fill;

    final whiteFill =
        Paint()
          ..color = const Color(0xFFFFFFFF)
          ..style = PaintingStyle.fill;

    final warmGold =
        Paint()
          ..color = const Color(0xFFF59E0B)
          ..style = PaintingStyle.fill;

    switch (kind) {
      case AppKidsIllustrationKind.videos:
        final screen = RRect.fromRectAndRadius(
          const Rect.fromLTWH(12, 22, 76, 56),
          const Radius.circular(14),
        );
        canvas.drawRRect(screen, whiteFill);
        canvas.drawRRect(screen, softAccentFill);
        canvas.drawRRect(screen, stroke);
        final play =
            Path()
              ..moveTo(41, 36)
              ..lineTo(66, 50)
              ..lineTo(41, 64)
              ..close();
        canvas.drawPath(play, accentFill);
        canvas.drawPath(play, stroke);
        _drawSparkle(canvas, const Offset(80, 18), 7, warmGold);

      case AppKidsIllustrationKind.games:
        final pad = RRect.fromRectAndRadius(
          const Rect.fromLTWH(12, 28, 76, 46),
          const Radius.circular(22),
        );
        canvas.drawRRect(pad, whiteFill);
        canvas.drawRRect(pad, softAccentFill);
        canvas.drawRRect(pad, stroke);
        canvas.drawLine(const Offset(26, 51), const Offset(42, 51), stroke);
        canvas.drawLine(const Offset(34, 43), const Offset(34, 59), stroke);
        canvas.drawCircle(const Offset(66, 44), 5.5, accentFill);
        canvas.drawCircle(const Offset(75, 56), 5.5, warmGold);

      case AppKidsIllustrationKind.books:
        final leftPage =
            Path()
              ..moveTo(50, 28)
              ..quadraticBezierTo(30, 20, 12, 28)
              ..lineTo(12, 74)
              ..quadraticBezierTo(30, 66, 50, 74)
              ..close();
        final rightPage =
            Path()
              ..moveTo(50, 28)
              ..quadraticBezierTo(70, 20, 88, 28)
              ..lineTo(88, 74)
              ..quadraticBezierTo(70, 66, 50, 74)
              ..close();
        canvas.drawPath(leftPage, whiteFill);
        canvas.drawPath(rightPage, softAccentFill);
        canvas.drawPath(leftPage, stroke);
        canvas.drawPath(rightPage, stroke);
        final ribbon =
            Path()
              ..moveTo(62, 25)
              ..lineTo(72, 25)
              ..lineTo(72, 50)
              ..lineTo(67, 45)
              ..lineTo(62, 50)
              ..close();
        canvas.drawPath(ribbon, accentFill);

      case AppKidsIllustrationKind.apps:
        const rects = [
          Rect.fromLTWH(16, 16, 30, 30),
          Rect.fromLTWH(54, 16, 30, 30),
          Rect.fromLTWH(16, 54, 30, 30),
          Rect.fromLTWH(54, 54, 30, 30),
        ];
        final fills = [accentFill, warmGold, softAccentFill, whiteFill];
        for (var i = 0; i < rects.length; i++) {
          final rr = RRect.fromRectAndRadius(
            rects[i],
            const Radius.circular(8),
          );
          canvas.drawRRect(rr, fills[i]);
          canvas.drawRRect(rr, stroke);
        }

      case AppKidsIllustrationKind.friends:
        canvas.drawCircle(const Offset(34, 36), 13, softAccentFill);
        canvas.drawCircle(const Offset(34, 36), 13, stroke);
        canvas.drawArc(
          const Rect.fromLTWH(16, 54, 36, 30),
          math.pi,
          math.pi,
          false,
          stroke,
        );
        canvas.drawCircle(const Offset(66, 38), 12, whiteFill);
        canvas.drawCircle(const Offset(66, 38), 12, stroke);
        canvas.drawArc(
          const Rect.fromLTWH(48, 56, 36, 28),
          math.pi,
          math.pi,
          false,
          stroke,
        );
        _drawSparkle(canvas, const Offset(50, 16), 8, accentFill);

      case AppKidsIllustrationKind.teachers:
        final board = RRect.fromRectAndRadius(
          const Rect.fromLTWH(14, 18, 72, 46),
          const Radius.circular(8),
        );
        canvas.drawRRect(board, softAccentFill);
        canvas.drawRRect(board, stroke);
        canvas.drawCircle(const Offset(36, 44), 10, whiteFill);
        canvas.drawCircle(const Offset(36, 44), 10, stroke);
        canvas.drawLine(const Offset(54, 34), const Offset(76, 34), stroke);
        canvas.drawLine(const Offset(54, 46), const Offset(72, 46), stroke);
        canvas.drawArc(
          const Rect.fromLTWH(20, 62, 32, 24),
          math.pi,
          math.pi,
          false,
          stroke,
        );

      case AppKidsIllustrationKind.mom:
        canvas.drawCircle(const Offset(50, 42), 20, softAccentFill);
        canvas.drawCircle(const Offset(50, 42), 20, stroke);
        canvas.drawArc(
          const Rect.fromLTWH(24, 66, 52, 28),
          math.pi,
          math.pi,
          false,
          stroke,
        );
        canvas.drawCircle(const Offset(43, 40), 2.8, accentFill);
        canvas.drawCircle(const Offset(57, 40), 2.8, accentFill);
        canvas.drawArc(
          const Rect.fromLTWH(41, 44, 18, 11),
          0.15,
          math.pi - 0.3,
          false,
          stroke,
        );
        _drawHeart(canvas, const Offset(78, 22), 11, accentFill);

      case AppKidsIllustrationKind.dad:
        canvas.drawCircle(const Offset(50, 42), 20, softAccentFill);
        canvas.drawCircle(const Offset(50, 42), 20, stroke);
        canvas.drawArc(
          const Rect.fromLTWH(24, 66, 52, 28),
          math.pi,
          math.pi,
          false,
          stroke,
        );
        canvas.drawRRect(
          RRect.fromRectAndRadius(
            const Rect.fromLTWH(35, 34, 12, 9),
            const Radius.circular(3),
          ),
          stroke,
        );
        canvas.drawRRect(
          RRect.fromRectAndRadius(
            const Rect.fromLTWH(53, 34, 12, 9),
            const Radius.circular(3),
          ),
          stroke,
        );
        canvas.drawLine(const Offset(47, 38), const Offset(53, 38), stroke);
        canvas.drawArc(
          const Rect.fromLTWH(41, 47, 18, 10),
          0.15,
          math.pi - 0.3,
          false,
          stroke,
        );
        _drawSparkle(canvas, const Offset(78, 20), 8, warmGold);

      case AppKidsIllustrationKind.badges:
        canvas.drawCircle(const Offset(50, 40), 22, warmGold);
        canvas.drawCircle(const Offset(50, 40), 22, stroke);
        _drawSparkle(canvas, const Offset(50, 40), 10, whiteFill);
        final leftTail =
            Path()
              ..moveTo(38, 60)
              ..lineTo(30, 86)
              ..lineTo(44, 78)
              ..lineTo(48, 62);
        final rightTail =
            Path()
              ..moveTo(62, 60)
              ..lineTo(70, 86)
              ..lineTo(56, 78)
              ..lineTo(52, 62);
        canvas.drawPath(leftTail, accentFill);
        canvas.drawPath(rightTail, accentFill);
        canvas.drawPath(leftTail, stroke);
        canvas.drawPath(rightTail, stroke);

      case AppKidsIllustrationKind.photos:
        final frame = RRect.fromRectAndRadius(
          const Rect.fromLTWH(14, 20, 72, 60),
          const Radius.circular(12),
        );
        canvas.drawRRect(frame, whiteFill);
        canvas.drawRRect(frame, stroke);
        final mountain =
            Path()
              ..moveTo(22, 68)
              ..lineTo(42, 46)
              ..lineTo(56, 60)
              ..lineTo(68, 48)
              ..lineTo(78, 68)
              ..close();
        canvas.drawPath(mountain, softAccentFill);
        canvas.drawPath(mountain, stroke);
        canvas.drawCircle(const Offset(66, 34), 6.5, warmGold);

      case AppKidsIllustrationKind.switchAccount:
        canvas.drawCircle(const Offset(50, 50), 28, softAccentFill);
        canvas.drawArc(
          const Rect.fromLTWH(22, 22, 56, 56),
          -0.3,
          2.2,
          false,
          stroke,
        );
        canvas.drawArc(
          const Rect.fromLTWH(22, 22, 56, 56),
          2.8,
          2.2,
          false,
          stroke,
        );
        canvas.drawCircle(const Offset(50, 50), 9, accentFill);

      case AppKidsIllustrationKind.exit:
        final door = RRect.fromRectAndRadius(
          const Rect.fromLTWH(22, 16, 42, 68),
          const Radius.circular(8),
        );
        canvas.drawRRect(door, softAccentFill);
        canvas.drawRRect(door, stroke);
        canvas.drawLine(const Offset(54, 50), const Offset(84, 50), stroke);
        canvas.drawLine(const Offset(74, 40), const Offset(84, 50), stroke);
        canvas.drawLine(const Offset(74, 60), const Offset(84, 50), stroke);
        canvas.drawCircle(const Offset(34, 50), 3.5, accentFill);

      case AppKidsIllustrationKind.circleTime:
        canvas.drawCircle(const Offset(50, 44), 17, warmGold);
        canvas.drawCircle(const Offset(50, 44), 17, stroke);
        for (var i = 0; i < 8; i++) {
          final angle = i * math.pi / 4;
          final p1 = Offset(
            50 + math.cos(angle) * 24,
            44 + math.sin(angle) * 24,
          );
          final p2 = Offset(
            50 + math.cos(angle) * 31,
            44 + math.sin(angle) * 31,
          );
          canvas.drawLine(p1, p2, stroke);
        }
        canvas.drawCircle(const Offset(30, 80), 6, accentFill);
        canvas.drawCircle(const Offset(50, 82), 6, softAccentFill);
        canvas.drawCircle(const Offset(70, 80), 6, accentFill);

      case AppKidsIllustrationKind.art:
        canvas.drawOval(const Rect.fromLTWH(16, 22, 68, 56), whiteFill);
        canvas.drawOval(const Rect.fromLTWH(16, 22, 68, 56), stroke);
        canvas.drawCircle(const Offset(36, 40), 6, accentFill);
        canvas.drawCircle(const Offset(56, 36), 6, warmGold);
        canvas.drawCircle(const Offset(66, 52), 6, softAccentFill);
        canvas.drawCircle(const Offset(40, 60), 7, stroke);

      case AppKidsIllustrationKind.lunch:
        final box = RRect.fromRectAndRadius(
          const Rect.fromLTWH(18, 34, 64, 46),
          const Radius.circular(14),
        );
        canvas.drawRRect(box, softAccentFill);
        canvas.drawRRect(box, stroke);
        canvas.drawLine(const Offset(50, 34), const Offset(50, 80), stroke);
        canvas.drawCircle(const Offset(35, 57), 9, accentFill);
        canvas.drawCircle(const Offset(66, 57), 8, warmGold);
        canvas.drawLine(const Offset(35, 20), const Offset(35, 28), stroke);
        canvas.drawLine(const Offset(52, 18), const Offset(52, 28), stroke);

      case AppKidsIllustrationKind.home:
        final roof =
            Path()
              ..moveTo(14, 48)
              ..lineTo(50, 18)
              ..lineTo(86, 48)
              ..close();
        final walls = RRect.fromRectAndRadius(
          const Rect.fromLTWH(24, 48, 52, 36),
          const Radius.circular(6),
        );
        canvas.drawRRect(walls, whiteFill);
        canvas.drawRRect(walls, stroke);
        canvas.drawPath(roof, softAccentFill);
        canvas.drawPath(roof, stroke);
        final door = RRect.fromRectAndRadius(
          const Rect.fromLTWH(42, 60, 16, 24),
          const Radius.circular(4),
        );
        canvas.drawRRect(door, accentFill);
        canvas.drawRRect(door, stroke);
    }

    canvas.restore();
  }

  void _drawSparkle(Canvas canvas, Offset center, double radius, Paint paint) {
    final path =
        Path()
          ..moveTo(center.dx, center.dy - radius)
          ..lineTo(center.dx + radius * 0.32, center.dy - radius * 0.32)
          ..lineTo(center.dx + radius, center.dy)
          ..lineTo(center.dx + radius * 0.32, center.dy + radius * 0.32)
          ..lineTo(center.dx, center.dy + radius)
          ..lineTo(center.dx - radius * 0.32, center.dy + radius * 0.32)
          ..lineTo(center.dx - radius, center.dy)
          ..lineTo(center.dx - radius * 0.32, center.dy - radius * 0.32)
          ..close();
    canvas.drawPath(path, paint);
  }

  void _drawHeart(Canvas canvas, Offset center, double r, Paint paint) {
    final path =
        Path()
          ..moveTo(center.dx, center.dy + r * 0.7)
          ..cubicTo(
            center.dx - r * 1.4,
            center.dy - r * 0.2,
            center.dx - r * 0.6,
            center.dy - r * 1.1,
            center.dx,
            center.dy - r * 0.3,
          )
          ..cubicTo(
            center.dx + r * 0.6,
            center.dy - r * 1.1,
            center.dx + r * 1.4,
            center.dy - r * 0.2,
            center.dx,
            center.dy + r * 0.7,
          )
          ..close();
    canvas.drawPath(path, paint);
  }

  @override
  bool shouldRepaint(covariant _KidsIllustrationPainter oldDelegate) =>
      oldDelegate.kind != kind || oldDelegate.accent != accent;
}
