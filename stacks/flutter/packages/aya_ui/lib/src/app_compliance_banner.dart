import 'package:flutter/material.dart';

/// Semantic urgency tiers for the DMS 2.0 Compliance Expiry Radar.
enum AppExpiryUrgency {
  /// Past expiry date (`daysRemaining < 0`).
  expired(defaultLabel: 'Expired', icon: Icons.error_outline),

  /// Expiring within 0–7 days (`daysRemaining <= 7`).
  critical(defaultLabel: 'Critical', icon: Icons.gpp_maybe_outlined),

  /// Expiring within 8–14 days (`daysRemaining <= 14`).
  warning(defaultLabel: 'Warning', icon: Icons.warning_amber_rounded),

  /// Expiring within 15–30 days (`daysRemaining <= 30`).
  upcoming(defaultLabel: 'Upcoming', icon: Icons.schedule_outlined),

  /// Active with more than 30 days remaining (`daysRemaining > 30`).
  valid(defaultLabel: 'Valid', icon: Icons.verified_outlined);

  const AppExpiryUrgency({required this.defaultLabel, required this.icon});

  final String defaultLabel;
  final IconData icon;

  /// Classifies [daysRemaining] into an [AppExpiryUrgency] tier.
  static AppExpiryUrgency fromDaysRemaining(int daysRemaining) {
    if (daysRemaining < 0) return AppExpiryUrgency.expired;
    if (daysRemaining <= 7) return AppExpiryUrgency.critical;
    if (daysRemaining <= 14) return AppExpiryUrgency.warning;
    if (daysRemaining <= 30) return AppExpiryUrgency.upcoming;
    return AppExpiryUrgency.valid;
  }

  /// Classifies [expiryDate] relative to [referenceDate] (defaults to `DateTime.now()`).
  static AppExpiryUrgency fromExpiryDate(
    DateTime expiryDate, {
    DateTime? referenceDate,
  }) => fromDaysRemaining(
    daysBetween(referenceDate ?? DateTime.now(), expiryDate),
  );

  /// Calendar-day delta from [from] to [to].
  static int daysBetween(DateTime from, DateTime to) {
    final start = DateTime.utc(from.year, from.month, from.day);
    final end = DateTime.utc(to.year, to.month, to.day);
    return end.difference(start).inDays;
  }
}

/// Accessible Material 3 urgency pill for DMS 2.0 Compliance Expiry Radar & Custody status.
class AppExpiryBadge extends StatelessWidget {
  const AppExpiryBadge({
    this.urgency,
    this.daysRemaining,
    this.label,
    this.showIcon = true,
    super.key,
  }) : assert(urgency != null || daysRemaining != null);

  /// Builds an [AppExpiryBadge] directly from an [expiryDate].
  factory AppExpiryBadge.fromExpiryDate({
    required DateTime expiryDate,
    DateTime? referenceDate,
    String? label,
    bool showIcon = true,
    Key? key,
  }) {
    final days = AppExpiryUrgency.daysBetween(
      referenceDate ?? DateTime.now(),
      expiryDate,
    );
    return AppExpiryBadge(
      urgency: AppExpiryUrgency.fromDaysRemaining(days),
      daysRemaining: days,
      label: label,
      showIcon: showIcon,
      key: key,
    );
  }

  final AppExpiryUrgency? urgency;
  final int? daysRemaining;
  final String? label;
  final bool showIcon;

  AppExpiryUrgency get resolvedUrgency =>
      urgency ?? AppExpiryUrgency.fromDaysRemaining(daysRemaining!);

  String get resolvedLabel {
    if (label != null && label!.trim().isNotEmpty) return label!.trim();
    final tier = resolvedUrgency;
    final days = daysRemaining;
    if (days == null) return tier.defaultLabel;
    if (days < 0) return 'Expired (${days.abs()}d ago)';
    if (days == 0) return '${tier.defaultLabel} (Today)';
    return '${tier.defaultLabel} (${days}d)';
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final tier = resolvedUrgency;

    final (background, foreground, borderColor) = switch (tier) {
      AppExpiryUrgency.expired => (scheme.error, scheme.onError, scheme.error),
      AppExpiryUrgency.critical => (
        scheme.errorContainer,
        scheme.onErrorContainer,
        scheme.error,
      ),
      AppExpiryUrgency.warning => (
        const Color(0xFFFEF3C7),
        const Color(0xFF92400E),
        const Color(0xFFF59E0B).withValues(alpha: 0.45),
      ),
      AppExpiryUrgency.upcoming => (
        scheme.secondaryContainer,
        scheme.onSecondaryContainer,
        Colors.transparent,
      ),
      AppExpiryUrgency.valid => (
        scheme.primaryContainer,
        scheme.onPrimaryContainer,
        Colors.transparent,
      ),
    };

    final displayLabel = resolvedLabel;

    return Semantics(
      label: 'Compliance status: $displayLabel',
      child: DecoratedBox(
        decoration: BoxDecoration(
          color: background,
          borderRadius: BorderRadius.circular(999),
          border:
              borderColor == Colors.transparent
                  ? null
                  : Border.all(color: borderColor),
        ),
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
          child: Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              if (showIcon) ...[
                Icon(tier.icon, size: 14, color: foreground),
                const SizedBox(width: 4),
              ],
              Text(
                displayLabel,
                style: theme.textTheme.labelMedium?.copyWith(
                  color: foreground,
                  fontWeight: FontWeight.w600,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

/// Material 3 compliance and physical custody summary banner for DMS 2.0 vaults.
class AppComplianceBanner extends StatelessWidget {
  const AppComplianceBanner({
    required this.title,
    required this.message,
    this.urgency = AppExpiryUrgency.valid,
    this.daysRemaining,
    this.custodyLabel,
    this.trailingAction,
    this.onTap,
    super.key,
  });

  final String title;
  final String message;
  final AppExpiryUrgency urgency;
  final int? daysRemaining;

  /// Optional physical original custody callout (for example, `'Vault Safe B-14'`).
  final String? custodyLabel;

  final Widget? trailingAction;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final resolvedTier =
        daysRemaining != null
            ? AppExpiryUrgency.fromDaysRemaining(daysRemaining!)
            : urgency;

    final (containerBg, accentFg, borderSide) = switch (resolvedTier) {
      AppExpiryUrgency.expired || AppExpiryUrgency.critical => (
        scheme.errorContainer,
        scheme.onErrorContainer,
        BorderSide(color: scheme.error),
      ),
      AppExpiryUrgency.warning => (
        const Color(0xFFFEF3C7),
        const Color(0xFF92400E),
        const BorderSide(color: Color(0xFFF59E0B)),
      ),
      AppExpiryUrgency.upcoming => (
        scheme.secondaryContainer,
        scheme.onSecondaryContainer,
        BorderSide(color: scheme.outlineVariant),
      ),
      AppExpiryUrgency.valid => (
        scheme.surfaceContainerLow,
        scheme.onSurface,
        BorderSide(color: scheme.outlineVariant),
      ),
    };

    final content = Padding(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        mainAxisSize: MainAxisSize.min,
        children: [
          Wrap(
            spacing: 8,
            runSpacing: 8,
            crossAxisAlignment: WrapCrossAlignment.center,
            children: [
              AppExpiryBadge(
                urgency: resolvedTier,
                daysRemaining: daysRemaining,
              ),
              if (custodyLabel != null && custodyLabel!.trim().isNotEmpty)
                DecoratedBox(
                  decoration: BoxDecoration(
                    color: scheme.surfaceContainerHighest,
                    borderRadius: BorderRadius.circular(999),
                  ),
                  child: Padding(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 10,
                      vertical: 4,
                    ),
                    child: Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Icon(
                          Icons.inventory_2_outlined,
                          size: 14,
                          color: scheme.onSurfaceVariant,
                        ),
                        const SizedBox(width: 4),
                        Text(
                          custodyLabel!.trim(),
                          style: theme.textTheme.labelMedium?.copyWith(
                            color: scheme.onSurfaceVariant,
                            fontWeight: FontWeight.w600,
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
            ],
          ),
          const SizedBox(height: 12),
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      title,
                      style: theme.textTheme.titleSmall?.copyWith(
                        color: accentFg,
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(
                      message,
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: accentFg,
                      ),
                    ),
                  ],
                ),
              ),
              if (trailingAction != null) ...[
                const SizedBox(width: 12),
                trailingAction!,
              ],
            ],
          ),
        ],
      ),
    );

    final borderRadius = BorderRadius.circular(16);
    return Material(
      color: containerBg,
      shape: RoundedRectangleBorder(
        borderRadius: borderRadius,
        side: borderSide,
      ),
      clipBehavior: Clip.antiAlias,
      child:
          onTap == null
              ? content
              : InkWell(
                borderRadius: borderRadius,
                onTap: onTap,
                child: content,
              ),
    );
  }
}
