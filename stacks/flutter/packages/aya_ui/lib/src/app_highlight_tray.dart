import 'package:flutter/material.dart';

import 'app_theme.dart';

/// Semantic tone for a "Right Now" highlight item.
enum AyaHighlightTone { primary, positive, warning, urgent }

/// Single item in [AyaHighlightTray] (calm unified surface + 6px status dot).
@immutable
class AyaHighlightItem {
  const AyaHighlightItem({
    required this.id,
    required this.label,
    required this.icon,
    this.tone = AyaHighlightTone.primary,
    this.isLive = false,
    this.onTap,
  });

  final String id;
  final String label;
  final IconData icon;
  final AyaHighlightTone tone;
  final bool isLive;
  final VoidCallback? onTap;
}

/// Horizontal "Right Now" highlight tray capped at 8 items and hidden when empty.
class AyaHighlightTray extends StatelessWidget {
  const AyaHighlightTray({
    required this.items,
    this.padding = const EdgeInsets.symmetric(vertical: 2),
    super.key,
  });

  final List<AyaHighlightItem> items;
  final EdgeInsetsGeometry padding;

  @override
  Widget build(BuildContext context) {
    if (items.isEmpty) return const SizedBox.shrink();
    final visible = items.take(8).toList(growable: false);
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);

    return Padding(
      padding: padding,
      child: SingleChildScrollView(
        scrollDirection: Axis.horizontal,
        child: Row(
          children: [
            for (var i = 0; i < visible.length; i++) ...[
              if (i > 0) const SizedBox(width: 8),
              _HighlightPill(
                item: visible[i],
                theme: theme,
                scheme: scheme,
                surfaces: surfaces,
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class _HighlightPill extends StatelessWidget {
  const _HighlightPill({
    required this.item,
    required this.theme,
    required this.scheme,
    required this.surfaces,
  });

  final AyaHighlightItem item;
  final ThemeData theme;
  final ColorScheme scheme;
  final AyaSurfaceTokens surfaces;

  @override
  Widget build(BuildContext context) {
    final dotColor = switch (item.tone) {
      AyaHighlightTone.primary => scheme.primary,
      AyaHighlightTone.positive => const Color(0xFF16A34A),
      AyaHighlightTone.warning => const Color(0xFFD97706),
      AyaHighlightTone.urgent => const Color(0xFFDC2626),
    };

    return Semantics(
      button: item.onTap != null,
      label: item.label,
      child: Material(
        color: surfaces.card,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(8),
          side: BorderSide(color: surfaces.cardBorder),
        ),
        child: InkWell(
          borderRadius: BorderRadius.circular(8),
          onTap: item.onTap,
          child: ConstrainedBox(
            constraints: const BoxConstraints(minHeight: 36),
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
              child: Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  Container(
                    width: 6,
                    height: 6,
                    decoration: BoxDecoration(
                      color: dotColor,
                      shape: BoxShape.circle,
                    ),
                  ),
                  const SizedBox(width: 7),
                  Text(
                    item.label,
                    style: AppTheme.dataTextStyle(
                      theme.textTheme.labelMedium?.copyWith(
                        color: scheme.onSurface,
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                    maxLines: 1,
                    softWrap: false,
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
