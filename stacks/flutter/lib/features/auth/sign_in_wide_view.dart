import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

/// Unified single-card editorial split for wide viewports (`DESIGN.md` v2.2).
///
/// Uses a `Stack` (`Positioned.fill` background split + foreground form row)
/// so the full-bleed classroom still-life panel and sign-in form match height
/// edge-to-edge with zero bottom gap — without `IntrinsicHeight`, keeping
/// `LayoutBuilder` inside `form` fully supported.
class SignInWideView extends StatelessWidget {
  const SignInWideView({super.key, required this.form});

  final Widget form;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final surfaces = AppTheme.surfaceOf(context);
    return Container(
      constraints: const BoxConstraints(minHeight: 620),
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(20),
        border: Border.all(color: surfaces.cardBorder),
        boxShadow: surfaces.cardShadows,
      ),
      clipBehavior: Clip.antiAlias,
      child: Stack(
        children: [
          Positioned.fill(
            child: Row(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Expanded(
                  flex: 11,
                  child: Stack(
                    fit: StackFit.expand,
                    children: [
                      Image.asset(
                        'assets/images/signin-editorial.jpg',
                        fit: BoxFit.cover,
                        alignment: Alignment.center,
                        errorBuilder:
                            (_, _, _) => const DecoratedBox(
                              decoration: BoxDecoration(
                                gradient: RadialGradient(
                                  center: Alignment(-0.7, -0.8),
                                  radius: 1.45,
                                  colors: [
                                    AyaEditorialTokens.glowStart,
                                    AyaEditorialTokens.surface,
                                    AyaEditorialTokens.glowEnd,
                                  ],
                                ),
                              ),
                            ),
                      ),
                      // Light upper wall breathes with zero dark top vignette;
                      // smooth lower gradient keeps the cream headline & brass
                      // eyebrow AAA readable over the chalkboard wainscoting.
                      DecoratedBox(
                        decoration: BoxDecoration(
                          gradient: LinearGradient(
                            begin: Alignment.topCenter,
                            end: Alignment.bottomCenter,
                            stops: const [0.0, 0.42, 0.72, 1.0],
                            colors: [
                              Colors.transparent,
                              Colors.transparent,
                              AyaEditorialTokens.glowEnd.withValues(
                                alpha: 0.55,
                              ),
                              AyaEditorialTokens.glowEnd.withValues(
                                alpha: 0.86,
                              ),
                            ],
                          ),
                        ),
                      ),
                      Padding(
                        padding: const EdgeInsets.symmetric(
                          horizontal: 40,
                          vertical: 40,
                        ),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            // Always dark ink on the sunlit plaster top wall,
                            // even when the app is in dark mode.
                            Theme(
                              data: theme.copyWith(
                                colorScheme: theme.colorScheme.copyWith(
                                  onSurface: AyaEditorialTokens.glowEnd,
                                ),
                              ),
                              child: const AyaBrandMark(
                                size: 32,
                                showWordmark: true,
                                monochrome: false,
                              ),
                            ),
                            Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  'TEACH. LEARN. MANAGE.',
                                  style: theme.textTheme.labelSmall?.copyWith(
                                    color: AyaEditorialTokens.brass,
                                    letterSpacing: 1.4,
                                    fontWeight: FontWeight.w600,
                                  ),
                                ),
                                const SizedBox(height: 12),
                                Text(
                                  'One calm place for every school day.',
                                  style: AppTheme.displayTextStyle(
                                    theme.textTheme.displaySmall?.copyWith(
                                      fontSize: 36,
                                      height: 1.06,
                                      letterSpacing: -1.1,
                                      color: AyaEditorialTokens.ink,
                                      fontWeight: FontWeight.w600,
                                    ),
                                  ),
                                ),
                                const SizedBox(height: 12),
                                Text(
                                  'Attendance, fees, notices, and daily learning, quiet by design.',
                                  style: theme.textTheme.bodyMedium?.copyWith(
                                    fontSize: 14.5,
                                    height: 1.45,
                                    color: AyaEditorialTokens.inkBody,
                                  ),
                                ),
                                const SizedBox(height: 20),
                                const Wrap(
                                  spacing: 10,
                                  runSpacing: 6,
                                  crossAxisAlignment: WrapCrossAlignment.center,
                                  children: [
                                    _EditorialMicroItem(label: '10s roll call'),
                                    _EditorialMicroDivider(),
                                    _EditorialMicroItem(label: 'Direct UPI'),
                                    _EditorialMicroDivider(),
                                    _EditorialMicroItem(label: 'Daily Pulse'),
                                  ],
                                ),
                              ],
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                ),
                const Expanded(flex: 10, child: SizedBox.shrink()),
              ],
            ),
          ),
          ConstrainedBox(
            constraints: const BoxConstraints(minHeight: 620),
            child: Row(
              crossAxisAlignment: CrossAxisAlignment.center,
              children: [
                const Expanded(flex: 11, child: SizedBox.shrink()),
                Expanded(
                  flex: 10,
                  child: Padding(
                    padding: const EdgeInsets.symmetric(horizontal: 12),
                    child: form,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _EditorialMicroItem extends StatelessWidget {
  const _EditorialMicroItem({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    return Text(
      label,
      style: Theme.of(context).textTheme.labelMedium?.copyWith(
        color: AyaEditorialTokens.inkMuted,
        letterSpacing: 0.2,
        fontWeight: FontWeight.w500,
      ),
    );
  }
}

class _EditorialMicroDivider extends StatelessWidget {
  const _EditorialMicroDivider();

  @override
  Widget build(BuildContext context) {
    return Container(
      width: 3,
      height: 3,
      decoration: BoxDecoration(
        shape: BoxShape.circle,
        color: AyaEditorialTokens.brass.withValues(alpha: 0.8),
      ),
    );
  }
}
