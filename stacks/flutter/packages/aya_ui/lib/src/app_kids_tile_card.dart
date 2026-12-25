import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import 'app_breakpoints.dart';
import 'app_kids_illustrations.dart';

/// Semantic Material 3 container tone for [AppKidsTileCard] icon badges.
enum AppKidsTileTone { primary, secondary, tertiary }

/// Tactile "Storybook Toybox" tile (`DESIGN.md` v2.2).
///
/// Uses a warm sunlit paper top stage (`#FFFDF9`) so gouache spot illustrations
/// show zero warm-halo seams against cool pastel tints, paired with a cheerful
/// pastel footer band and chunky `4px` Duolingo-style 3D bottom lip.
class AppKidsTileCard extends StatefulWidget {
  const AppKidsTileCard({
    required this.title,
    required this.icon,
    this.subtitle,
    this.badgeLabel,
    this.tone = AppKidsTileTone.primary,
    this.palette,
    this.illustration,
    this.minHeight = 112,
    this.semanticLabel,
    this.onTap,
    super.key,
  }) : assert(minHeight >= 112);

  final String title;
  final IconData icon;
  final String? subtitle;
  final String? badgeLabel;
  final AppKidsTileTone tone;
  final AppKidsTilePalette? palette;
  final Widget? illustration;
  final double minHeight;
  final String? semanticLabel;
  final VoidCallback? onTap;

  @override
  State<AppKidsTileCard> createState() => _AppKidsTileCardState();
}

class _AppKidsTileCardState extends State<AppKidsTileCard> {
  static const Duration _pressDuration = Duration(milliseconds: 85);
  static const Duration _releaseDuration = Duration(milliseconds: 220);

  bool _pressed = false;
  bool _hovered = false;

  void _setPressed(bool value) {
    if (_pressed == value) return;
    if (value) {
      HapticFeedback.lightImpact();
    }
    setState(() => _pressed = value);
  }

  void _setHovered(bool value) {
    if (_hovered == value) return;
    setState(() => _hovered = value);
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final isLight = theme.brightness == Brightness.light;
    final enabled = widget.onTap != null;

    final paletteTokens =
        widget.palette != null
            ? AyaKidsPalette.tokensFor(widget.palette!)
            : null;

    final (badgeBg, badgeFg, bandColor, borderColor) =
        paletteTokens != null && isLight
            ? (
              paletteTokens.wellBackground,
              paletteTokens.ink,
              paletteTokens.cardBackground,
              paletteTokens.border,
            )
            : switch (widget.tone) {
              AppKidsTileTone.primary => (
                scheme.primaryContainer,
                scheme.onPrimaryContainer,
                isLight
                    ? Color.alphaBlend(
                      scheme.primaryContainer.withValues(alpha: 0.45),
                      scheme.surfaceContainerLowest,
                    )
                    : scheme.surfaceContainerLow,
                scheme.outlineVariant,
              ),
              AppKidsTileTone.secondary => (
                scheme.secondaryContainer,
                scheme.onSecondaryContainer,
                isLight
                    ? Color.alphaBlend(
                      scheme.secondaryContainer.withValues(alpha: 0.45),
                      scheme.surfaceContainerLowest,
                    )
                    : scheme.surfaceContainerLow,
                scheme.outlineVariant,
              ),
              AppKidsTileTone.tertiary => (
                scheme.tertiaryContainer,
                scheme.onTertiaryContainer,
                isLight
                    ? Color.alphaBlend(
                      scheme.tertiaryContainer.withValues(alpha: 0.45),
                      scheme.surfaceContainerLowest,
                    )
                    : scheme.surfaceContainerLow,
                scheme.outlineVariant,
              ),
            };

    final topPaperColor =
        isLight ? const Color(0xFFFFFDF9) : scheme.surfaceContainerLow;
    final borderRadius = BorderRadius.circular(22);
    final resolvedLabel =
        widget.semanticLabel ??
        [
          widget.title,
          if (widget.subtitle != null && widget.subtitle!.isNotEmpty)
            widget.subtitle!,
          if (widget.badgeLabel != null && widget.badgeLabel!.isNotEmpty)
            widget.badgeLabel!,
        ].join(', ');

    final titleStyle = theme.textTheme.titleMedium?.copyWith(
      fontFamily: 'Nunito',
      package: 'aya_ui',
      fontSize: 16.5,
      height: 1.2,
      color: isLight ? AyaKidsPalette.primaryInk : scheme.onSurface,
      fontWeight: FontWeight.w800,
    );
    final subtitleStyle = theme.textTheme.bodySmall?.copyWith(
      fontFamily: 'Nunito',
      package: 'aya_ui',
      fontSize: 12,
      height: 1.2,
      color: isLight ? AyaKidsPalette.secondaryInk : scheme.onSurfaceVariant,
      fontWeight: FontWeight.w600,
    );
    final pillStyle = theme.textTheme.labelSmall?.copyWith(
      fontFamily: 'Nunito',
      package: 'aya_ui',
      fontSize: 11,
      color: badgeFg,
      fontWeight: FontWeight.w800,
    );

    final reduced = AyaMotion.isReduced(context);
    final motionDuration = AyaMotion.durationOf(
      context,
      _pressed ? _pressDuration : _releaseDuration,
    );
    final motionCurve = _pressed ? Curves.easeOut : AyaMotion.springRelease;
    final double cardDy =
        (reduced || !enabled)
            ? 0.0
            : (_pressed ? 3.5 : (_hovered ? -1.5 : 0.0));
    final double artScale =
        (reduced || !enabled)
            ? 1.0
            : (_pressed ? 0.94 : (_hovered ? 1.06 : 1.0));

    final foregroundCard = Material(
      color: topPaperColor,
      shape: RoundedRectangleBorder(
        borderRadius: borderRadius,
        side: BorderSide(color: borderColor, width: isLight ? 2 : 1),
      ),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        borderRadius: borderRadius,
        hoverColor: Colors.transparent,
        highlightColor: Colors.transparent,
        splashColor: badgeBg.withValues(alpha: 0.35),
        onTap: widget.onTap,
        onHighlightChanged: enabled ? _setPressed : null,
        child: ExcludeSemantics(
          child: LayoutBuilder(
            builder: (context, constraints) {
              final compactCard =
                  constraints.hasBoundedWidth && constraints.maxWidth < 185;
              final artSize = compactCard ? 86.0 : 108.0;
              return Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Flexible(
                    child: Stack(
                      children: [
                        Center(
                          child: Padding(
                            padding: EdgeInsets.fromLTRB(
                              compactCard ? 8 : 12,
                              compactCard ? 10 : 14,
                              compactCard ? 8 : 12,
                              compactCard ? 4 : 6,
                            ),
                            child: AnimatedScale(
                              scale: artScale,
                              duration: motionDuration,
                              curve: motionCurve,
                              child:
                                  widget.illustration != null
                                      ? SizedBox.square(
                                        dimension: artSize,
                                        child: widget.illustration,
                                      )
                                      : Container(
                                        width: artSize * 0.72,
                                        height: artSize * 0.72,
                                        decoration: BoxDecoration(
                                          color: badgeBg,
                                          borderRadius: BorderRadius.circular(
                                            20,
                                          ),
                                        ),
                                        child: Icon(
                                          widget.icon,
                                          size: compactCard ? 32 : 40,
                                          color: badgeFg,
                                        ),
                                      ),
                            ),
                          ),
                        ),
                        if (widget.badgeLabel != null &&
                            widget.badgeLabel!.isNotEmpty)
                          Positioned(
                            top: 9,
                            right: 9,
                            child: DecoratedBox(
                              decoration: BoxDecoration(
                                color: badgeBg,
                                borderRadius: BorderRadius.circular(999),
                              ),
                              child: Padding(
                                padding: const EdgeInsets.symmetric(
                                  horizontal: 9,
                                  vertical: 3,
                                ),
                                child: Text(
                                  widget.badgeLabel!,
                                  style: pillStyle,
                                  maxLines: 1,
                                  softWrap: false,
                                ),
                              ),
                            ),
                          ),
                      ],
                    ),
                  ),
                  ExcludeSemantics(
                    child: Container(
                      padding: EdgeInsets.fromLTRB(
                        10,
                        compactCard ? 8 : 10,
                        10,
                        compactCard ? 10 : 12,
                      ),
                      decoration: BoxDecoration(
                        color: bandColor,
                        border: Border(
                          top: BorderSide(
                            color: borderColor.withValues(alpha: 0.65),
                            width: 1,
                          ),
                        ),
                      ),
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Text(
                            widget.title,
                            style: titleStyle,
                            textAlign: TextAlign.center,
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                          ),
                          if (widget.subtitle != null &&
                              widget.subtitle!.isNotEmpty) ...[
                            const SizedBox(height: 1),
                            Text(
                              widget.subtitle!,
                              style: subtitleStyle,
                              textAlign: TextAlign.center,
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                            ),
                          ],
                        ],
                      ),
                    ),
                  ),
                ],
              );
            },
          ),
        ),
      ),
    );

    return Semantics(
      button: true,
      enabled: enabled,
      label: resolvedLabel,
      child: RepaintBoundary(
        child: MouseRegion(
          onEnter: enabled ? (_) => _setHovered(true) : null,
          onExit: enabled ? (_) => _setHovered(false) : null,
          cursor: enabled ? SystemMouseCursors.click : MouseCursor.defer,
          child: ConstrainedBox(
            constraints: BoxConstraints(minHeight: widget.minHeight),
            child: Stack(
              clipBehavior: Clip.none,
              children: [
                if (isLight)
                  Positioned(
                    left: 0,
                    right: 0,
                    top: 4,
                    bottom: -4,
                    child: DecoratedBox(
                      decoration: BoxDecoration(
                        color: borderColor,
                        borderRadius: borderRadius,
                      ),
                    ),
                  ),
                AnimatedContainer(
                  duration: motionDuration,
                  curve: motionCurve,
                  transform: Matrix4.translationValues(0, cardDy, 0),
                  child: foregroundCard,
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
