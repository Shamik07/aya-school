import 'package:flutter/material.dart';

import 'app_breakpoints.dart';
import 'app_status_badge.dart';
import 'app_theme.dart';

/// Material 3 KPI card displaying a metric label, value, icon, and optional status badge.
class AppMetricCard extends StatelessWidget {
  const AppMetricCard({
    required this.label,
    required this.value,
    required this.icon,
    this.subtitle,
    this.badge,
    this.onTap,
    super.key,
  });

  final String label;
  final String value;
  final IconData icon;
  final String? subtitle;
  final AppStatusBadge? badge;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final role = AppTheme.roleOf(context);
    final radius = BorderRadius.circular(role.cardRadius);

    final body = Padding(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        mainAxisSize: MainAxisSize.min,
        children: [
          Row(
            children: [
              DecoratedBox(
                decoration: BoxDecoration(
                  color: scheme.primaryContainer,
                  borderRadius: BorderRadius.circular(12),
                ),
                child: Padding(
                  padding: const EdgeInsets.all(8),
                  child: Icon(icon, size: 20, color: scheme.onPrimaryContainer),
                ),
              ),
              const SizedBox(width: 8),
              if (badge != null)
                Expanded(
                  child: Align(alignment: Alignment.centerRight, child: badge!),
                ),
            ],
          ),
          const SizedBox(height: 16),
          Text(
            value,
            style: AppTheme.dataTextStyle(
              theme.textTheme.headlineSmall?.copyWith(
                fontWeight: FontWeight.w700,
                color: scheme.onSurface,
              ),
            ),
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
          ),
          const SizedBox(height: 4),
          Text(
            label,
            style: theme.textTheme.bodyMedium?.copyWith(
              color: scheme.onSurfaceVariant,
            ),
            maxLines: 2,
            overflow: TextOverflow.ellipsis,
          ),
          if (subtitle != null && subtitle!.isNotEmpty) ...[
            const SizedBox(height: 4),
            Text(
              subtitle!,
              style: AppTheme.dataTextStyle(
                theme.textTheme.bodySmall?.copyWith(color: surfaces.mutedInk),
              ),
              maxLines: 2,
              overflow: TextOverflow.ellipsis,
            ),
          ],
        ],
      ),
    );

    return DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: radius,
        border: Border.all(color: surfaces.cardBorder),
        boxShadow: surfaces.cardShadows,
      ),
      child: Material(
        color: Colors.transparent,
        borderRadius: radius,
        clipBehavior: Clip.antiAlias,
        child: onTap == null ? body : InkWell(onTap: onTap, child: body),
      ),
    );
  }
}

/// Compact horizontal Desktop KPI tile constrained to `maxHeight <= 84px` (`DESIGN.md` §1).
class AyaCompactKpiTile extends StatelessWidget {
  const AyaCompactKpiTile({
    required this.label,
    required this.value,
    required this.icon,
    this.deltaLabel,
    this.deltaTone,
    this.urgent = false,
    this.onTap,
    super.key,
  });

  final String label;
  final String value;
  final IconData icon;
  final String? deltaLabel;
  final AppStatusTone? deltaTone;
  final bool urgent;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final radius = BorderRadius.circular(12);

    final iconBg = urgent ? scheme.errorContainer : scheme.primaryContainer;
    final iconFg = urgent ? scheme.onErrorContainer : scheme.onPrimaryContainer;
    final borderColor = surfaces.cardBorder;

    final effectiveTone =
        deltaTone ?? (urgent ? AppStatusTone.error : AppStatusTone.neutral);
    final (deltaBg, deltaFg) = switch (effectiveTone) {
      AppStatusTone.primary => (
        scheme.primaryContainer,
        scheme.onPrimaryContainer,
      ),
      AppStatusTone.neutral => (
        scheme.surfaceContainer,
        scheme.onSurfaceVariant,
      ),
      AppStatusTone.warning => (
        const Color(0xFFFEF3C7),
        const Color(0xFF92400E),
      ),
      AppStatusTone.positive => (
        const Color(0xFFDCFCE7),
        const Color(0xFF166534),
      ),
      AppStatusTone.error => (scheme.errorContainer, scheme.onErrorContainer),
    };

    final body = ConstrainedBox(
      constraints: const BoxConstraints(
        minHeight: 64,
        maxHeight: AyaBreakpoints.desktopKpiStripMaxHeight,
      ),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 10),
        child: Row(
          children: [
            DecoratedBox(
              decoration: BoxDecoration(
                color: iconBg,
                borderRadius: BorderRadius.circular(8),
              ),
              child: SizedBox.square(
                dimension: 36,
                child: Icon(icon, size: 18, color: iconFg),
              ),
            ),
            const SizedBox(width: 12),
            Expanded(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Row(
                    children: [
                      if (urgent) ...[
                        Container(
                          width: 6,
                          height: 6,
                          decoration: BoxDecoration(
                            color:
                                effectiveTone == AppStatusTone.warning
                                    ? const Color(0xFFD97706)
                                    : scheme.error,
                            shape: BoxShape.circle,
                          ),
                        ),
                        const SizedBox(width: 6),
                      ],
                      Expanded(
                        child: Text(
                          label,
                          style: theme.textTheme.labelMedium?.copyWith(
                            color: scheme.onSurfaceVariant,
                            fontWeight: FontWeight.w500,
                          ),
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 2),
                  Row(
                    children: [
                      Flexible(
                        child: Text(
                          value,
                          style: AppTheme.dataTextStyle(
                            theme.textTheme.titleLarge?.copyWith(
                              color: scheme.onSurface,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                        ),
                      ),
                      if (deltaLabel != null && deltaLabel!.isNotEmpty) ...[
                        const SizedBox(width: 8),
                        DecoratedBox(
                          decoration: BoxDecoration(
                            color: deltaBg,
                            borderRadius: BorderRadius.circular(6),
                          ),
                          child: Padding(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 7,
                              vertical: 2,
                            ),
                            child: Text(
                              deltaLabel!,
                              style: AppTheme.dataTextStyle(
                                theme.textTheme.labelSmall?.copyWith(
                                  color: deltaFg,
                                  fontWeight: FontWeight.w600,
                                ),
                              ),
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                            ),
                          ),
                        ),
                      ],
                    ],
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );

    return DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: radius,
        border: Border.all(color: borderColor),
        boxShadow: surfaces.cardShadows,
      ),
      child: Material(
        color: Colors.transparent,
        borderRadius: radius,
        clipBehavior: Clip.antiAlias,
        child: onTap == null ? body : InkWell(onTap: onTap, child: body),
      ),
    );
  }
}
