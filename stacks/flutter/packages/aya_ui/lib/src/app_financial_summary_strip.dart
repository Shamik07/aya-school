import 'dart:math' as math;

import 'package:flutter/material.dart';

import 'app_radial_score_gauge.dart';

/// Single financial ledger KPI metric item rendered in [AppFinancialSummaryStrip].
@immutable
class AppFinancialKpiItem {
  const AppFinancialKpiItem({
    required this.label,
    required this.value,
    this.deltaLabel,
    this.icon,
    this.tone = AppGaugeTone.primary,
  });

  /// Metric caption (for example, `'Total Invoiced'` or `'Pending UTR Verification'`).
  final String label;

  /// Formatted currency or count value (for example, `'₹12,40,000'`).
  final String value;

  /// Optional variance or period badge (for example, `'+14.2% MoM'` or `'4 awaiting'`).
  final String? deltaLabel;

  /// Optional leading Material icon.
  final IconData? icon;

  /// Semantic Material 3 container tone.
  final AppGaugeTone tone;
}

/// Responsive Material 3 financial ledger KPI strip (`S3.1`, `S3.2`, `S3.3`).
///
/// Adapts across `< 600px` (2-column grid), `600px–839px` (3-column grid),
/// and `>= 840px` (horizontal 4-column row/strip).
class AppFinancialSummaryStrip extends StatelessWidget {
  const AppFinancialSummaryStrip({
    required this.items,
    this.spacing = 12,
    this.runSpacing = 12,
    this.wideColumns = 4,
    this.onItemTap,
    this.semanticLabel = 'Financial ledger summary',
    super.key,
  }) : assert(wideColumns >= 1);

  /// Ledger KPI tiles to display.
  final List<AppFinancialKpiItem> items;

  /// Horizontal gap between columns (`12px` default on 8-pt grid).
  final double spacing;

  /// Vertical gap between rows (`12px` default on 8-pt grid).
  final double runSpacing;

  /// Maximum columns per row on wide viewports (`>= 840px`, defaults to `4`).
  final int wideColumns;

  /// Optional tap callback supplying the tapped item index.
  final ValueChanged<int>? onItemTap;

  /// Screen-reader container label.
  final String semanticLabel;

  /// Computes the responsive column count for [maxWidth] and [itemCount].
  static int resolveColumnCount(
    double maxWidth, {
    required int itemCount,
    int wideColumns = 4,
  }) {
    if (itemCount <= 1 || maxWidth < 260) return 1;
    if (maxWidth < 600) return 2;
    if (maxWidth < 840) return math.min(3, itemCount);
    return math.min(wideColumns, itemCount);
  }

  @override
  Widget build(BuildContext context) {
    if (items.isEmpty) return const SizedBox.shrink();

    return Semantics(
      container: true,
      label: semanticLabel,
      child: LayoutBuilder(
        builder: (context, constraints) {
          final columns = resolveColumnCount(
            constraints.maxWidth,
            itemCount: items.length,
            wideColumns: wideColumns,
          );
          final rowCount = (items.length / columns).ceil();

          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            mainAxisSize: MainAxisSize.min,
            children: [
              for (var rowIndex = 0; rowIndex < rowCount; rowIndex++) ...[
                Row(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    for (var colIndex = 0; colIndex < columns; colIndex++) ...[
                      Expanded(
                        child: _buildCell(rowIndex * columns + colIndex),
                      ),
                      if (colIndex < columns - 1) SizedBox(width: spacing),
                    ],
                  ],
                ),
                if (rowIndex < rowCount - 1) SizedBox(height: runSpacing),
              ],
            ],
          );
        },
      ),
    );
  }

  Widget _buildCell(int index) {
    if (index >= items.length) {
      return const SizedBox.shrink();
    }
    return _FinancialKpiTile(
      key: ValueKey<String>('aya_financial_kpi_$index'),
      item: items[index],
      onTap: onItemTap == null ? null : () => onItemTap!(index),
    );
  }
}

class _FinancialKpiTile extends StatelessWidget {
  const _FinancialKpiTile({required this.item, this.onTap, super.key});

  final AppFinancialKpiItem item;
  final VoidCallback? onTap;

  static (Color background, Color foreground) _resolveTonePair(
    AppGaugeTone tone,
    ColorScheme scheme,
  ) => switch (tone) {
    AppGaugeTone.primary => (
      scheme.primaryContainer,
      scheme.onPrimaryContainer,
    ),
    AppGaugeTone.secondary => (
      scheme.secondaryContainer,
      scheme.onSecondaryContainer,
    ),
    AppGaugeTone.tertiary => (
      scheme.tertiaryContainer,
      scheme.onTertiaryContainer,
    ),
    AppGaugeTone.error => (scheme.errorContainer, scheme.onErrorContainer),
  };

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final (toneBg, toneFg) = _resolveTonePair(item.tone, scheme);
    final hasDelta =
        item.deltaLabel != null && item.deltaLabel!.trim().isNotEmpty;

    final content = Padding(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        mainAxisSize: MainAxisSize.min,
        children: [
          if (item.icon != null || hasDelta) ...[
            Row(
              children: [
                if (item.icon != null)
                  DecoratedBox(
                    decoration: BoxDecoration(
                      color: toneBg,
                      borderRadius: BorderRadius.circular(12),
                    ),
                    child: Padding(
                      padding: const EdgeInsets.all(8),
                      child: Icon(item.icon, size: 18, color: toneFg),
                    ),
                  ),
                const Spacer(),
                if (hasDelta)
                  Flexible(
                    child: DecoratedBox(
                      decoration: BoxDecoration(
                        color: toneBg,
                        borderRadius: BorderRadius.circular(999),
                      ),
                      child: Padding(
                        padding: const EdgeInsets.symmetric(
                          horizontal: 10,
                          vertical: 4,
                        ),
                        child: Text(
                          item.deltaLabel!.trim(),
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: theme.textTheme.labelSmall?.copyWith(
                            color: toneFg,
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                      ),
                    ),
                  ),
              ],
            ),
            const SizedBox(height: 12),
          ],
          Text(
            item.value,
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: theme.textTheme.titleLarge?.copyWith(
              fontWeight: FontWeight.w700,
              color: scheme.onSurface,
              fontFeatures: const <FontFeature>[FontFeature.tabularFigures()],
            ),
          ),
          const SizedBox(height: 4),
          Text(
            item.label,
            maxLines: 2,
            overflow: TextOverflow.ellipsis,
            style: theme.textTheme.bodyMedium?.copyWith(
              color: scheme.onSurfaceVariant,
            ),
          ),
        ],
      ),
    );

    return Card(
      clipBehavior: Clip.antiAlias,
      child: onTap == null ? content : InkWell(onTap: onTap, child: content),
    );
  }
}
