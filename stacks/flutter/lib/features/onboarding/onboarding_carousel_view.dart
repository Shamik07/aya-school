import 'dart:async';
import 'dart:math' as math;

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

import '../../app/routes.dart';

/// Optional 3-slide offline onboarding carousel (`Teach.`, `Learn.`, `Manage.`).
///
/// Uses offline `CustomPainter` vector scenes and `Theme.of(context).colorScheme`
/// tokens (`DESIGN.md` §2 & §4).
class OnboardingCarouselView extends StatefulWidget {
  const OnboardingCarouselView({this.onFinished, super.key});

  final VoidCallback? onFinished;

  @override
  State<OnboardingCarouselView> createState() => _OnboardingCarouselViewState();
}

class _OnboardingCarouselViewState extends State<OnboardingCarouselView> {
  final PageController _controller = PageController();
  int _pageIndex = 0;

  static const List<_OnboardingSlide> _slides = <_OnboardingSlide>[
    _OnboardingSlide(
      eyebrow: '01 • FOR EDUCATORS',
      title: 'Teach.',
      headline: 'Lead every class with calm clarity.',
      body:
          'Take daily roll in seconds, share class notices, and keep homework and timetables organized in one workspace.',
      kind: _OnboardingArtKind.teach,
    ),
    _OnboardingSlide(
      eyebrow: '02 • FOR STUDENTS & FAMILIES',
      title: 'Learn.',
      headline: 'Stay in sync on homework, exams, and school days.',
      body:
          'Parents follow progress across children in one tap, while Young Kids enjoy a safe, illustrated visual board.',
      kind: _OnboardingArtKind.learn,
    ),
    _OnboardingSlide(
      eyebrow: '03 • FOR SCHOOL LEADERS & STAFF',
      title: 'Manage.',
      headline: 'Run admissions, fees, and records with zero clutter.',
      body:
          'Each department sees only the tools and approvals they need, backed by verified school document vaults.',
      kind: _OnboardingArtKind.manage,
    ),
  ];

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  void _complete() {
    if (widget.onFinished != null) {
      widget.onFinished!();
      return;
    }
    final nav = Navigator.of(context);
    if (nav.canPop()) {
      nav.pop();
    } else {
      unawaited(nav.pushNamedAndRemoveUntil(AppRoutes.signIn, (_) => false));
    }
  }

  void _next() {
    if (_pageIndex + 1 >= _slides.length) {
      _complete();
      return;
    }
    unawaited(
      _controller.animateToPage(
        _pageIndex + 1,
        duration: const Duration(milliseconds: 220),
        curve: Curves.easeOut,
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final isLast = _pageIndex == _slides.length - 1;

    return Scaffold(
      appBar: AppBar(
        title: const Text('Welcome to Aya'),
        actions: [
          TextButton(onPressed: _complete, child: const Text('Skip')),
          const SizedBox(width: 8),
        ],
      ),
      body: SafeArea(
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 680),
            child: Padding(
              padding: const EdgeInsets.all(24),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Expanded(
                    child: PageView.builder(
                      controller: _controller,
                      itemCount: _slides.length,
                      onPageChanged:
                          (index) => setState(() => _pageIndex = index),
                      itemBuilder: (context, index) {
                        final slide = _slides[index];
                        return Container(
                          decoration: BoxDecoration(
                            color: surfaces.card,
                            borderRadius: BorderRadius.circular(20),
                            border: Border.all(color: surfaces.cardBorder),
                            boxShadow: surfaces.cardShadows,
                          ),
                          padding: const EdgeInsets.all(24),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.stretch,
                            children: [
                              Expanded(
                                child: Container(
                                  decoration: BoxDecoration(
                                    color: scheme.surfaceContainer,
                                    borderRadius: BorderRadius.circular(16),
                                  ),
                                  padding: const EdgeInsets.all(20),
                                  child: CustomPaint(
                                    painter: _OnboardingVectorPainter(
                                      kind: slide.kind,
                                      primary: scheme.primary,
                                      primaryContainer: scheme.primaryContainer,
                                      tertiary: scheme.tertiary,
                                      tertiaryContainer:
                                          scheme.tertiaryContainer,
                                      surface: surfaces.card,
                                      border: surfaces.cardBorder,
                                      ink: scheme.onSurface,
                                    ),
                                    child: const SizedBox.expand(),
                                  ),
                                ),
                              ),
                              const SizedBox(height: 24),
                              Text(
                                slide.eyebrow,
                                style: theme.textTheme.labelMedium?.copyWith(
                                  color: scheme.primary,
                                  fontWeight: FontWeight.w700,
                                ),
                              ),
                              const SizedBox(height: 6),
                              Text(
                                slide.title,
                                style: AppTheme.displayTextStyle(
                                  theme.textTheme.displaySmall,
                                ),
                              ),
                              const SizedBox(height: 6),
                              Text(
                                slide.headline,
                                style: theme.textTheme.titleMedium,
                              ),
                              const SizedBox(height: 8),
                              Text(
                                slide.body,
                                style: theme.textTheme.bodyMedium?.copyWith(
                                  color: scheme.onSurfaceVariant,
                                ),
                              ),
                            ],
                          ),
                        );
                      },
                    ),
                  ),
                  const SizedBox(height: 20),
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Row(
                        children: [
                          for (var i = 0; i < _slides.length; i++) ...[
                            AnimatedContainer(
                              duration: AppTheme.fastMotion,
                              width: i == _pageIndex ? 24 : 8,
                              height: 8,
                              decoration: BoxDecoration(
                                color:
                                    i == _pageIndex
                                        ? scheme.primary
                                        : scheme.outlineVariant,
                                borderRadius: BorderRadius.circular(999),
                              ),
                            ),
                            if (i + 1 < _slides.length)
                              const SizedBox(width: 6),
                          ],
                        ],
                      ),
                      AppButton(
                        label: isLast ? 'Get started' : 'Next',
                        icon:
                            isLast ? Icons.arrow_forward : Icons.chevron_right,
                        onPressed: _next,
                      ),
                    ],
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}

enum _OnboardingArtKind { teach, learn, manage }

final class _OnboardingSlide {
  const _OnboardingSlide({
    required this.eyebrow,
    required this.title,
    required this.headline,
    required this.body,
    required this.kind,
  });

  final String eyebrow;
  final String title;
  final String headline;
  final String body;
  final _OnboardingArtKind kind;
}

class _OnboardingVectorPainter extends CustomPainter {
  const _OnboardingVectorPainter({
    required this.kind,
    required this.primary,
    required this.primaryContainer,
    required this.tertiary,
    required this.tertiaryContainer,
    required this.surface,
    required this.border,
    required this.ink,
  });

  final _OnboardingArtKind kind;
  final Color primary;
  final Color primaryContainer;
  final Color tertiary;
  final Color tertiaryContainer;
  final Color surface;
  final Color border;
  final Color ink;

  @override
  void paint(Canvas canvas, Size size) {
    final w = size.width;
    final h = size.height;
    final cx = w / 2;
    final cy = h / 2;

    final cardPaint = Paint()..color = surface;
    final strokePaint =
        Paint()
          ..color = border
          ..style = PaintingStyle.stroke
          ..strokeWidth = 2;
    final accentPaint = Paint()..color = primary;
    final accentSoftPaint = Paint()..color = primaryContainer;
    final altPaint = Paint()..color = tertiary;
    final altSoftPaint = Paint()..color = tertiaryContainer;

    final unit = math.min(w, h);
    final cardRect = RRect.fromRectAndRadius(
      Rect.fromCenter(
        center: Offset(cx, cy),
        width: unit * 0.84,
        height: unit * 0.62,
      ),
      const Radius.circular(16),
    );
    canvas.drawRRect(cardRect, cardPaint);
    canvas.drawRRect(cardRect, strokePaint);

    switch (kind) {
      case _OnboardingArtKind.teach:
        // Classroom board + check rows
        final headerRect = RRect.fromRectAndRadius(
          Rect.fromLTWH(
            cardRect.left + 18,
            cardRect.top + 18,
            cardRect.width - 36,
            cardRect.height * 0.28,
          ),
          const Radius.circular(10),
        );
        canvas.drawRRect(headerRect, accentSoftPaint);
        for (var i = 0; i < 3; i++) {
          final y = headerRect.bottom + 14 + i * (cardRect.height * 0.16);
          canvas.drawCircle(
            Offset(cardRect.left + 28, y + 6),
            6,
            i == 0 ? accentPaint : altPaint,
          );
          canvas.drawRRect(
            RRect.fromRectAndRadius(
              Rect.fromLTWH(
                cardRect.left + 44,
                y + 1,
                cardRect.width * (0.58 - i * 0.1),
                10,
              ),
              const Radius.circular(5),
            ),
            Paint()..color = ink.withValues(alpha: 0.16),
          );
        }
      case _OnboardingArtKind.learn:
        // Book pages + glowing star badge
        final leftPage = RRect.fromRectAndRadius(
          Rect.fromLTWH(
            cardRect.left + 20,
            cardRect.top + 22,
            (cardRect.width - 48) / 2,
            cardRect.height - 44,
          ),
          const Radius.circular(10),
        );
        final rightPage = RRect.fromRectAndRadius(
          Rect.fromLTWH(
            leftPage.right + 8,
            cardRect.top + 22,
            (cardRect.width - 48) / 2,
            cardRect.height - 44,
          ),
          const Radius.circular(10),
        );
        canvas.drawRRect(leftPage, accentSoftPaint);
        canvas.drawRRect(rightPage, altSoftPaint);
        canvas.drawCircle(
          Offset(rightPage.center.dx, rightPage.center.dy),
          unit * 0.1,
          altPaint,
        );
      case _OnboardingArtKind.manage:
        // 3 KPI bars + clean dashboard grid
        final barWidth = (cardRect.width - 64) / 3;
        final heights = [0.46, 0.68, 0.56];
        for (var i = 0; i < 3; i++) {
          final barH = (cardRect.height - 48) * heights[i];
          final barX = cardRect.left + 20 + i * (barWidth + 12);
          final barY = cardRect.bottom - 20 - barH;
          canvas.drawRRect(
            RRect.fromRectAndRadius(
              Rect.fromLTWH(barX, barY, barWidth, barH),
              const Radius.circular(8),
            ),
            i == 1 ? accentPaint : (i == 2 ? altPaint : accentSoftPaint),
          );
        }
    }
  }

  @override
  bool shouldRepaint(covariant _OnboardingVectorPainter oldDelegate) =>
      oldDelegate.kind != kind || oldDelegate.primary != primary;
}
