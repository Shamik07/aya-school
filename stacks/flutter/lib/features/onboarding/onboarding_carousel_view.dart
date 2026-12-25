import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

import '../../app/routes.dart';

/// Interactive 3-role onboarding showcase (`Teach.`, `Learn.`, `Manage.`).
///
/// Editorial Chalk & Timber split-stage layout pairing real bundled Aya product
/// previews on a deep chalkboard stage with role-ring identity cues
/// (`AyaRoleRingGroup`), reduced-motion transitions (`AyaMotion.durationOf`),
/// and direct conversion CTAs into live role demos, School QR scanning, or
/// adult registration.
class OnboardingCarouselView extends StatefulWidget {
  const OnboardingCarouselView({
    this.onFinished,
    this.onTryDemoRole,
    this.onScanQr,
    this.onRegister,
    this.isDemoAvailable = false,
    super.key,
  });

  final VoidCallback? onFinished;
  final Future<void> Function(String roleKey)? onTryDemoRole;
  final Future<void> Function(BuildContext context)? onScanQr;
  final VoidCallback? onRegister;
  final bool isDemoAvailable;

  @override
  State<OnboardingCarouselView> createState() => _OnboardingCarouselViewState();
}

class _OnboardingCarouselViewState extends State<OnboardingCarouselView> {
  final PageController _controller = PageController();
  int _pageIndex = 0;
  bool _launchingDemo = false;

  static const List<_OnboardingSlide> _slides = <_OnboardingSlide>[
    _OnboardingSlide(
      stepLabel: '01 Teach',
      nextLabel: 'Next: Learn',
      eyebrow: '01 • FOR EDUCATORS',
      title: 'Teach.',
      headline: 'Lead every class with calm clarity.',
      body:
          'Take daily roll in seconds, share class notices, and keep homework and timetables organized in one workspace.',
      bullets: <String>[
        '10-second mark-absentees-only roll call',
        'Class notices, homework & timetable in one view',
        'Keeps working smoothly when school Wi-Fi drops',
      ],
      previewAsset: 'assets/images/onboarding/teacher-desktop.webp',
      previewCaption: 'Educator Today Workstation',
      stageHighlightLabel: '10s roll call',
      stageHighlightDetail: 'Mark only absentees · instant Daily Pulse',
      demoRoleKey: 'teacher',
      demoCtaLabel: 'Try Teacher Demo',
      ringGroup: AyaRoleRingGroup.educator,
      icon: Icons.school_outlined,
    ),
    _OnboardingSlide(
      stepLabel: '02 Learn',
      nextLabel: 'Next: Kids',
      eyebrow: '02 • FOR STUDENTS',
      title: 'Learn.',
      headline: 'Every class, assignment, and exam in one calm brief.',
      body:
          'Students see today’s schedule, open homework, quick quizzes, and study videos without social-feed distractions.',
      bullets: <String>[
        'Daily Study Brief with classes, homework & exams',
        'Quick practice quizzes, videos & Word Duel games',
        'Zero ads, zero tracking, and distraction-free focus',
      ],
      previewAsset: 'assets/images/onboarding/student-desktop.webp',
      previewCaption: 'Student Today & Study Brief',
      stageHighlightLabel: 'Study Brief',
      stageHighlightDetail: 'Homework · quizzes · zero distractions',
      demoRoleKey: 'student',
      demoCtaLabel: 'Try Student Demo',
      ringGroup: AyaRoleRingGroup.student,
      icon: Icons.menu_book_outlined,
    ),
    _OnboardingSlide(
      stepLabel: '03 Kids',
      nextLabel: 'Next: Parents',
      eyebrow: '03 • FOR YOUNG KIDS',
      title: 'Play & Grow.',
      headline: 'A sunlit visual board built for early learners.',
      body:
          'Pre-readers explore stories, games, phonics, and class photos with big tactile tiles — safely locked behind a Grown-Up Gate.',
      bullets: <String>[
        'Today at School visual strip (Circle Time → Home)',
        '1-tap safe calls to verified Mom & Dad numbers',
        'Grown-Up Gate (math or Parent PIN) to exit or switch',
      ],
      previewAsset: 'assets/images/onboarding/kids-desktop.webp',
      previewCaption: 'Storybook Young Kids OS',
      stageHighlightLabel: 'Grown-Up Gate',
      stageHighlightDetail: 'Ad-free · zero camera biometrics · safe calls',
      demoRoleKey: 'kids',
      demoCtaLabel: 'Try Young Kids Demo',
      ringGroup: AyaRoleRingGroup.student,
      icon: Icons.child_care_outlined,
    ),
    _OnboardingSlide(
      stepLabel: '04 Parents',
      nextLabel: 'Next: Manage',
      eyebrow: '04 • FOR FAMILIES',
      title: 'Stay in Sync.',
      headline: 'Follow every child’s school day in one tap.',
      body:
          'Switch between siblings without logging out, read school notices, and pay fees directly to the school via UPI.',
      bullets: <String>[
        'Switch between children in one tap — zero re-login',
        'Direct UPI fee receipts with ₹0 gateway fees',
        '1-tap Parent Digest & WhatsApp summary preview',
      ],
      previewAsset: 'assets/images/onboarding/parent-desktop.webp',
      previewCaption: 'Parent Daily Pulse & Fees',
      stageHighlightLabel: 'Parent Digest',
      stageHighlightDetail: '1-tap child switcher · ₹0 direct UPI receipts',
      demoRoleKey: 'parent',
      demoCtaLabel: 'Try Parent Demo',
      ringGroup: AyaRoleRingGroup.parent,
      icon: Icons.family_restroom_outlined,
    ),
    _OnboardingSlide(
      stepLabel: '05 Manage',
      nextLabel: 'Get started',
      eyebrow: '05 • FOR SCHOOL LEADERS & STAFF',
      title: 'Manage.',
      headline: 'Run admissions, fees, and records with zero clutter.',
      body:
          'Each department sees only the tools and approvals they need, backed by verified school document vaults.',
      bullets: <String>[
        '8:30 AM morning pulse across every class & department',
        'UDISE+ CSV import and verified document vault',
        'Print School Connect QRs to onboard staff in 60 seconds',
      ],
      previewAsset: 'assets/images/onboarding/principal-desktop.webp',
      previewCaption: 'Principal & Office Control Desk',
      stageHighlightLabel: '8:30 AM Pulse',
      stageHighlightDetail: 'UDISE+ import · 60-second School QR setup',
      demoRoleKey: 'principal',
      demoCtaLabel: 'Try Principal Demo',
      ringGroup: AyaRoleRingGroup.leadership,
      icon: Icons.account_balance_outlined,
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

  void _selectSlide(int index) {
    if (index == _pageIndex || index < 0 || index >= _slides.length) return;
    setState(() => _pageIndex = index);
    if (_controller.hasClients) {
      final duration = AyaMotion.durationOf(
        context,
        const Duration(milliseconds: 220),
      );
      if (duration == Duration.zero) {
        _controller.jumpToPage(index);
      } else {
        unawaited(
          _controller.animateToPage(
            index,
            duration: duration,
            curve: Curves.easeOut,
          ),
        );
      }
    }
  }

  void _next() {
    if (_pageIndex + 1 >= _slides.length) {
      _complete();
      return;
    }
    _selectSlide(_pageIndex + 1);
  }

  Future<void> _handleTryDemo(_OnboardingSlide slide) async {
    final handler = widget.onTryDemoRole;
    if (handler == null || _launchingDemo) return;
    setState(() => _launchingDemo = true);
    try {
      await handler(slide.demoRoleKey);
    } finally {
      if (mounted) {
        setState(() => _launchingDemo = false);
      }
    }
  }

  Future<void> _handleScanQr() async {
    final handler = widget.onScanQr;
    if (handler == null || _launchingDemo) return;
    await handler(context);
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);

    return Scaffold(
      appBar: AppBar(
        scrolledUnderElevation: 0,
        title: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            const AyaBrandMark(size: 24, showWordmark: false),
            const SizedBox(width: 8),
            Flexible(
              child: Text(
                MediaQuery.sizeOf(context).width < 430
                    ? 'Welcome'
                    : 'Welcome to Aya',
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
              ),
            ),
          ],
        ),
        actions: [
          if (widget.onScanQr != null)
            Padding(
              padding: const EdgeInsets.only(right: 4),
              child: OutlinedButton.icon(
                style: OutlinedButton.styleFrom(
                  minimumSize: const Size(0, 36),
                  padding: const EdgeInsets.symmetric(horizontal: 12),
                  side: BorderSide(color: surfaces.cardBorder),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(999),
                  ),
                ),
                onPressed:
                    _launchingDemo ? null : () => unawaited(_handleScanQr()),
                icon: const Icon(Icons.qr_code_scanner_outlined, size: 16),
                label: const Text('Scan QR'),
              ),
            ),
          TextButton(
            onPressed: _launchingDemo ? null : _complete,
            child: const Text('Skip'),
          ),
          const SizedBox(width: 12),
        ],
      ),
      body: SafeArea(
        child: LayoutBuilder(
          builder: (context, constraints) {
            final isWide =
                constraints.maxWidth >= AyaBreakpoints.authSplitMin &&
                constraints.maxHeight >= 520;
            if (isWide) {
              return _buildWideShowcase(
                context,
                theme,
                scheme,
                surfaces,
                constraints.maxWidth,
                constraints.maxHeight,
              );
            }
            return _buildCompactShowcase(context, theme, scheme, surfaces);
          },
        ),
      ),
    );
  }

  Widget _buildWideShowcase(
    BuildContext context,
    ThemeData theme,
    ColorScheme scheme,
    AyaSurfaceTokens surfaces,
    double viewportWidth,
    double viewportHeight,
  ) {
    final slide = _slides[_pageIndex];
    final isLast = _pageIndex == _slides.length - 1;
    final isDark = theme.brightness == Brightness.dark;
    final ringColor = _ringColorFor(slide.ringGroup, theme.brightness);
    final switchDuration = AyaMotion.durationOf(
      context,
      const Duration(milliseconds: 220),
    );
    final hasDemo = widget.isDemoAvailable && widget.onTryDemoRole != null;

    // Signature Chalkboard Green editorial stage in light mode; elevated
    // charcoal slate in dark mode so the framed Aya UI pops cleanly.
    final stageBg = isDark ? scheme.surfaceContainerHigh : scheme.primary;
    final stageFg = isDark ? scheme.onSurface : scheme.onPrimary;
    final stageMuted =
        isDark
            ? scheme.onSurfaceVariant
            : scheme.onPrimary.withValues(alpha: 0.78);
    final stageChipBg =
        isDark
            ? surfaces.card.withValues(alpha: 0.9)
            : scheme.onPrimary.withValues(alpha: 0.12);
    final stageChipBorder =
        isDark ? surfaces.cardBorder : scheme.onPrimary.withValues(alpha: 0.22);

    final isLargeDesktop = viewportWidth >= 1400 && viewportHeight >= 860;
    final cardMaxWidth = isLargeDesktop ? 1400.0 : 1120.0;
    final cardMinHeight = isLargeDesktop ? 700.0 : 560.0;
    final stagePad = isLargeDesktop ? 36.0 : 24.0;
    final rightPadH = isLargeDesktop ? 40.0 : 30.0;
    final rightPadV = isLargeDesktop ? 36.0 : 24.0;
    return Center(
      child: SingleChildScrollView(
        padding: const EdgeInsets.symmetric(horizontal: 28, vertical: 20),
        child: ConstrainedBox(
          constraints: BoxConstraints(
            maxWidth: cardMaxWidth,
            minHeight: cardMinHeight,
          ),
          child: Container(
            decoration: BoxDecoration(
              color: surfaces.card,
              borderRadius: BorderRadius.circular(24),
              border: Border.all(color: surfaces.cardBorder),
              boxShadow: surfaces.cardShadows,
            ),
            clipBehavior: Clip.antiAlias,
            child: IntrinsicHeight(
              child: Row(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  // Left editorial product stage (58%)
                  Expanded(
                    flex: 13,
                    child: Container(
                      decoration: BoxDecoration(
                        color: stageBg,
                        gradient: LinearGradient(
                          begin: Alignment.topLeft,
                          end: Alignment.bottomRight,
                          colors: [
                            stageBg,
                            Color.lerp(
                              stageBg,
                              scheme.scrim,
                              isDark ? 0.22 : 0.18,
                            )!,
                          ],
                        ),
                      ),
                      padding: EdgeInsets.all(stagePad),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          Row(
                            children: [
                              Expanded(
                                child: Align(
                                  alignment: Alignment.centerLeft,
                                  child: Container(
                                    padding: const EdgeInsets.symmetric(
                                      horizontal: 12,
                                      vertical: 6,
                                    ),
                                    decoration: BoxDecoration(
                                      color: stageChipBg,
                                      borderRadius: BorderRadius.circular(999),
                                      border: Border.all(
                                        color: stageChipBorder,
                                      ),
                                    ),
                                    child: Row(
                                      mainAxisSize: MainAxisSize.min,
                                      children: [
                                        Container(
                                          width: 8,
                                          height: 8,
                                          decoration: BoxDecoration(
                                            color:
                                                isDark
                                                    ? ringColor
                                                    : slide.ringGroup.darkRing,
                                            shape: BoxShape.circle,
                                          ),
                                        ),
                                        const SizedBox(width: 8),
                                        Flexible(
                                          child: Text(
                                            slide.previewCaption,
                                            maxLines: 1,
                                            overflow: TextOverflow.ellipsis,
                                            style: theme.textTheme.labelMedium
                                                ?.copyWith(
                                                  color: stageFg,
                                                  fontWeight: FontWeight.w600,
                                                ),
                                          ),
                                        ),
                                      ],
                                    ),
                                  ),
                                ),
                              ),
                              const SizedBox(width: 10),
                              Text(
                                '0${_pageIndex + 1} / 0${_slides.length}',
                                style: AppTheme.tabular(
                                  theme.textTheme.labelSmall?.copyWith(
                                    color: stageMuted,
                                    fontWeight: FontWeight.w600,
                                  ),
                                ),
                              ),
                            ],
                          ),
                          const SizedBox(height: 18),
                          AnimatedSwitcher(
                            duration: switchDuration,
                            child: _ProductPreviewFrame(
                              key: ValueKey<String>(slide.previewAsset),
                              slide: slide,
                              assetPath: slide.previewAsset,
                              ringColor: ringColor,
                              isWide: true,
                            ),
                          ),
                          const SizedBox(height: 18),
                          Container(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 14,
                              vertical: 10,
                            ),
                            decoration: BoxDecoration(
                              color: stageChipBg,
                              borderRadius: BorderRadius.circular(12),
                              border: Border.all(color: stageChipBorder),
                            ),
                            child: Row(
                              children: [
                                Icon(
                                  slide.icon,
                                  size: 16,
                                  color:
                                      isDark
                                          ? ringColor
                                          : slide.ringGroup.darkRing,
                                ),
                                const SizedBox(width: 10),
                                Text(
                                  slide.stageHighlightLabel,
                                  style: theme.textTheme.labelMedium?.copyWith(
                                    color: stageFg,
                                    fontWeight: FontWeight.w700,
                                  ),
                                ),
                                const SizedBox(width: 8),
                                Expanded(
                                  child: Text(
                                    slide.stageHighlightDetail,
                                    maxLines: 1,
                                    overflow: TextOverflow.ellipsis,
                                    style: theme.textTheme.bodySmall?.copyWith(
                                      color: stageMuted,
                                    ),
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                  VerticalDivider(width: 1, color: surfaces.cardBorder),
                  // Right narrative & actions pane (42%)
                  Expanded(
                    flex: 9,
                    child: Padding(
                      padding: EdgeInsets.fromLTRB(
                        rightPadH,
                        rightPadV,
                        rightPadH,
                        rightPadV,
                      ),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        children: [
                          _RoleStepPills(
                            slides: _slides,
                            activeIndex: _pageIndex,
                            onSelect: _selectSlide,
                          ),
                          SizedBox(height: isLargeDesktop ? 32 : 22),
                          AnimatedSwitcher(
                            duration: switchDuration,
                            child: _SlideCopyBlock(
                              key: ValueKey<int>(_pageIndex),
                              slide: slide,
                              ringColor: ringColor,
                              isWide: isLargeDesktop,
                            ),
                          ),
                          const Spacer(),
                          const SizedBox(height: 24),
                          if (hasDemo) ...[
                            AppButton(
                              label: slide.demoCtaLabel,
                              icon: Icons.play_arrow_rounded,
                              variant: AppButtonVariant.filled,
                              isBusy: _launchingDemo,
                              expand: true,
                              onPressed: () => unawaited(_handleTryDemo(slide)),
                            ),
                            const SizedBox(height: 10),
                            if (isLast && widget.onScanQr != null) ...[
                              AppButton(
                                label: 'Scan School QR',
                                icon: Icons.qr_code_scanner_outlined,
                                variant: AppButtonVariant.outlined,
                                expand: true,
                                onPressed:
                                    _launchingDemo
                                        ? null
                                        : () => unawaited(_handleScanQr()),
                              ),
                              const SizedBox(height: 8),
                            ],
                            Row(
                              mainAxisAlignment: MainAxisAlignment.spaceBetween,
                              children: [
                                if (widget.onRegister != null)
                                  TextButton(
                                    onPressed:
                                        _launchingDemo
                                            ? null
                                            : widget.onRegister,
                                    child: const Text('Register'),
                                  )
                                else
                                  const SizedBox.shrink(),
                                TextButton.icon(
                                  onPressed: _launchingDemo ? null : _next,
                                  icon: Icon(
                                    isLast
                                        ? Icons.arrow_forward
                                        : Icons.chevron_right,
                                    size: 18,
                                  ),
                                  iconAlignment: IconAlignment.end,
                                  label: Text(isLast ? 'Get started' : 'Next'),
                                ),
                              ],
                            ),
                          ] else ...[
                            if (isLast && widget.onScanQr != null) ...[
                              AppButton(
                                label: 'Scan School QR',
                                icon: Icons.qr_code_scanner_outlined,
                                variant: AppButtonVariant.outlined,
                                expand: true,
                                onPressed:
                                    _launchingDemo
                                        ? null
                                        : () => unawaited(_handleScanQr()),
                              ),
                              const SizedBox(height: 10),
                            ],
                            AppButton(
                              label: isLast ? 'Get started' : 'Next',
                              icon:
                                  isLast
                                      ? Icons.arrow_forward
                                      : Icons.chevron_right,
                              expand: true,
                              onPressed: _launchingDemo ? null : _next,
                            ),
                            if (widget.onRegister != null) ...[
                              const SizedBox(height: 8),
                              Center(
                                child: TextButton(
                                  onPressed:
                                      _launchingDemo ? null : widget.onRegister,
                                  child: const Text('Register for a school'),
                                ),
                              ),
                            ],
                          ],
                        ],
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildCompactShowcase(
    BuildContext context,
    ThemeData theme,
    ColorScheme scheme,
    AyaSurfaceTokens surfaces,
  ) {
    final slide = _slides[_pageIndex];
    final isLast = _pageIndex == _slides.length - 1;
    final isDark = theme.brightness == Brightness.dark;
    final motionDuration = AyaMotion.durationOf(context, AppTheme.fastMotion);
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (!mounted || !_controller.hasClients) return;
      if (_controller.page?.round() != _pageIndex) {
        _controller.jumpToPage(_pageIndex);
      }
    });

    final stageBg = isDark ? scheme.surfaceContainerHigh : scheme.primary;

    return Center(
      child: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 600),
        child: Padding(
          padding: const EdgeInsets.fromLTRB(16, 8, 16, 16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              _RoleStepPills(
                slides: _slides,
                activeIndex: _pageIndex,
                onSelect: _selectSlide,
              ),
              const SizedBox(height: 12),
              Expanded(
                child: PageView.builder(
                  controller: _controller,
                  itemCount: _slides.length,
                  onPageChanged: (index) => setState(() => _pageIndex = index),
                  itemBuilder: (context, index) {
                    final item = _slides[index];
                    final ringColor = _ringColorFor(
                      item.ringGroup,
                      theme.brightness,
                    );
                    return Container(
                      decoration: BoxDecoration(
                        color: surfaces.card,
                        borderRadius: BorderRadius.circular(20),
                        border: Border.all(color: surfaces.cardBorder),
                        boxShadow: surfaces.cardShadows,
                      ),
                      clipBehavior: Clip.antiAlias,
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        children: [
                          Expanded(
                            flex: 5,
                            child: Container(
                              color: stageBg,
                              padding: const EdgeInsets.all(14),
                              child: _ProductPreviewFrame(
                                slide: item,
                                assetPath: item.previewAsset,
                                ringColor: ringColor,
                                isWide: false,
                              ),
                            ),
                          ),
                          Expanded(
                            flex: 6,
                            child: SingleChildScrollView(
                              padding: const EdgeInsets.all(18),
                              child: _SlideCopyBlock(
                                slide: item,
                                ringColor: ringColor,
                                isWide: false,
                              ),
                            ),
                          ),
                        ],
                      ),
                    );
                  },
                ),
              ),
              const SizedBox(height: 14),
              if (widget.isDemoAvailable && widget.onTryDemoRole != null) ...[
                AppButton(
                  label: slide.demoCtaLabel,
                  icon: Icons.play_arrow_rounded,
                  variant: AppButtonVariant.outlined,
                  isBusy: _launchingDemo,
                  expand: true,
                  onPressed: () => unawaited(_handleTryDemo(slide)),
                ),
                const SizedBox(height: 10),
              ],
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Row(
                    children: [
                      for (var i = 0; i < _slides.length; i++) ...[
                        AnimatedContainer(
                          duration: motionDuration,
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
                        if (i + 1 < _slides.length) const SizedBox(width: 6),
                      ],
                    ],
                  ),
                  AppButton(
                    label: isLast ? 'Get started' : 'Next',
                    icon: isLast ? Icons.arrow_forward : Icons.chevron_right,
                    onPressed: _launchingDemo ? null : _next,
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _RoleStepPills extends StatelessWidget {
  const _RoleStepPills({
    required this.slides,
    required this.activeIndex,
    required this.onSelect,
  });

  final List<_OnboardingSlide> slides;
  final int activeIndex;
  final ValueChanged<int> onSelect;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);

    return Container(
      padding: const EdgeInsets.all(4),
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        borderRadius: BorderRadius.circular(18),
        border: Border.all(color: surfaces.cardBorder),
      ),
      child: Wrap(
        spacing: 4,
        runSpacing: 4,
        children: [
          for (var i = 0; i < slides.length; i++)
            Builder(
              builder: (context) {
                final slide = slides[i];
                final isSelected = i == activeIndex;
                final accent = _ringColorFor(slide.ringGroup, theme.brightness);
                return InkWell(
                  borderRadius: BorderRadius.circular(999),
                  onTap: () => onSelect(i),
                  child: AnimatedContainer(
                    duration: AyaMotion.durationOf(
                      context,
                      AppTheme.fastMotion,
                    ),
                    padding: const EdgeInsets.symmetric(
                      horizontal: 9,
                      vertical: 6,
                    ),
                    decoration: BoxDecoration(
                      color: isSelected ? surfaces.card : Colors.transparent,
                      borderRadius: BorderRadius.circular(999),
                      border: Border.all(
                        color:
                            isSelected
                                ? accent.withValues(alpha: 0.65)
                                : Colors.transparent,
                      ),
                    ),
                    child: Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Container(
                          width: 7,
                          height: 7,
                          decoration: BoxDecoration(
                            color: isSelected ? accent : scheme.outlineVariant,
                            shape: BoxShape.circle,
                          ),
                        ),
                        const SizedBox(width: 6),
                        Text(
                          slide.stepLabel,
                          style: theme.textTheme.labelMedium?.copyWith(
                            color:
                                isSelected
                                    ? scheme.onSurface
                                    : surfaces.mutedInk,
                            fontWeight:
                                isSelected ? FontWeight.w700 : FontWeight.w500,
                          ),
                        ),
                      ],
                    ),
                  ),
                );
              },
            ),
        ],
      ),
    );
  }
}

class _SlideCopyBlock extends StatelessWidget {
  const _SlideCopyBlock({
    required this.slide,
    required this.ringColor,
    required this.isWide,
    super.key,
  });

  final _OnboardingSlide slide;
  final Color ringColor;
  final bool isWide;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    final titleStyle = AppTheme.displayTextStyle(
      isWide ? theme.textTheme.displayMedium : theme.textTheme.displaySmall,
    )?.copyWith(
      fontSize: isWide ? 44 : null,
      fontWeight: FontWeight.w700,
      letterSpacing: -0.9,
      height: 1.05,
    );

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      mainAxisSize: MainAxisSize.min,
      children: [
        Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            Icon(slide.icon, size: isWide ? 17 : 15, color: ringColor),
            const SizedBox(width: 6),
            Flexible(
              child: Text(
                slide.eyebrow,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: theme.textTheme.labelMedium?.copyWith(
                  color: ringColor,
                  fontWeight: FontWeight.w700,
                  letterSpacing: 0.7,
                ),
              ),
            ),
          ],
        ),
        const SizedBox(height: 12),
        Text(slide.title, style: titleStyle),
        const SizedBox(height: 12),
        Text(
          slide.headline,
          style: (isWide
                  ? theme.textTheme.titleLarge
                  : theme.textTheme.titleMedium)
              ?.copyWith(fontWeight: FontWeight.w600, height: 1.3),
        ),
        const SizedBox(height: 10),
        Text(
          slide.body,
          style: (isWide
                  ? theme.textTheme.bodyLarge
                  : theme.textTheme.bodyMedium)
              ?.copyWith(color: scheme.onSurfaceVariant, height: 1.5),
        ),
        const SizedBox(height: 24),
        for (final bullet in slide.bullets) ...[
          Padding(
            padding: const EdgeInsets.only(bottom: 12),
            child: Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Container(
                  width: isWide ? 24 : 20,
                  height: isWide ? 24 : 20,
                  margin: const EdgeInsets.only(top: 1),
                  decoration: BoxDecoration(
                    color: scheme.primary.withValues(alpha: 0.10),
                    shape: BoxShape.circle,
                  ),
                  child: Icon(
                    Icons.check_rounded,
                    size: isWide ? 15 : 13,
                    color: scheme.primary,
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: Text(
                    bullet,
                    style: (isWide
                            ? theme.textTheme.bodyLarge
                            : theme.textTheme.bodyMedium)
                        ?.copyWith(color: scheme.onSurface, height: 1.35),
                  ),
                ),
              ],
            ),
          ),
        ],
      ],
    );
  }
}

class _ProductPreviewFrame extends StatelessWidget {
  const _ProductPreviewFrame({
    required this.slide,
    required this.assetPath,
    required this.ringColor,
    required this.isWide,
    super.key,
  });

  final _OnboardingSlide slide;
  final String assetPath;
  final Color ringColor;
  final bool isWide;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);

    final image = Image.asset(
      assetPath,
      fit: BoxFit.contain,
      alignment: Alignment.topCenter,
      filterQuality: FilterQuality.high,
      errorBuilder:
          (_, __, ___) => Center(
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  Icon(slide.icon, size: 36, color: ringColor),
                  const SizedBox(height: 8),
                  Text(
                    slide.previewCaption,
                    style: theme.textTheme.titleSmall,
                    textAlign: TextAlign.center,
                  ),
                ],
              ),
            ),
          ),
    );

    return Container(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: scheme.onSurface.withValues(alpha: 0.14)),
        boxShadow: [
          BoxShadow(
            color: scheme.scrim.withValues(alpha: 0.28),
            blurRadius: 28,
            offset: const Offset(0, 14),
          ),
        ],
      ),
      clipBehavior: Clip.antiAlias,
      child: Column(
        mainAxisSize: isWide ? MainAxisSize.min : MainAxisSize.max,
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 7),
            decoration: BoxDecoration(
              color: scheme.surfaceContainer,
              border: Border(bottom: BorderSide(color: surfaces.cardBorder)),
            ),
            child: Row(
              children: [
                for (var i = 0; i < 3; i++) ...[
                  Container(
                    width: 7,
                    height: 7,
                    decoration: BoxDecoration(
                      color: scheme.outlineVariant,
                      shape: BoxShape.circle,
                    ),
                  ),
                  if (i < 2) const SizedBox(width: 5),
                ],
                const SizedBox(width: 10),
                Expanded(
                  child: Text(
                    'aya.shamik.app/app',
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: theme.textTheme.labelSmall?.copyWith(
                      color: surfaces.mutedInk,
                      fontWeight: FontWeight.w500,
                    ),
                  ),
                ),
              ],
            ),
          ),
          if (isWide)
            AspectRatio(aspectRatio: 16 / 10, child: image)
          else
            Expanded(child: image),
        ],
      ),
    );
  }
}

Color _ringColorFor(AyaRoleRingGroup group, Brightness brightness) =>
    brightness == Brightness.dark ? group.darkRing : group.lightRing;

final class _OnboardingSlide {
  const _OnboardingSlide({
    required this.stepLabel,
    required this.nextLabel,
    required this.eyebrow,
    required this.title,
    required this.headline,
    required this.body,
    required this.bullets,
    required this.previewAsset,
    required this.previewCaption,
    required this.stageHighlightLabel,
    required this.stageHighlightDetail,
    required this.demoRoleKey,
    required this.demoCtaLabel,
    required this.ringGroup,
    required this.icon,
  });

  final String stepLabel;
  final String nextLabel;
  final String eyebrow;
  final String title;
  final String headline;
  final String body;
  final List<String> bullets;
  final String previewAsset;
  final String previewCaption;
  final String stageHighlightLabel;
  final String stageHighlightDetail;
  final String demoRoleKey;
  final String demoCtaLabel;
  final AyaRoleRingGroup ringGroup;
  final IconData icon;
}
