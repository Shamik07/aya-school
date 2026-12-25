import 'package:flutter/material.dart';

enum AppStatusTone { neutral, primary, warning, error, positive }

/// Compact status badge enforcing the fixed Status Ramp (`DESIGN.md` v2.2),
/// strictly separated from Role Accents so `Pending` is always amber everywhere.
class AppStatusBadge extends StatelessWidget {
  const AppStatusBadge({
    required this.label,
    this.tone = AppStatusTone.neutral,
    this.icon,
    super.key,
  });

  final String label;
  final AppStatusTone tone;
  final IconData? icon;

  /// Fixed Status Ramp indicator dot color (`DESIGN.md` v2.2/v2.3),
  /// separated from role accents so status signals stay identical across roles.
  static Color dotColor(
    AppStatusTone tone, {
    required bool isDark,
    required ColorScheme scheme,
  }) => switch (tone) {
    AppStatusTone.neutral =>
      isDark ? const Color(0xFF94A3B8) : const Color(0xFF64748B),
    AppStatusTone.primary => scheme.primary,
    AppStatusTone.warning =>
      isDark ? const Color(0xFFFBBF24) : const Color(0xFFD97706),
    AppStatusTone.positive =>
      isDark ? const Color(0xFF4ADE80) : const Color(0xFF16A34A),
    AppStatusTone.error =>
      isDark ? const Color(0xFFF87171) : const Color(0xFFDC2626),
  };

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final isDark = theme.brightness == Brightness.dark;

    final (background, foreground) = switch (tone) {
      AppStatusTone.neutral =>
        isDark
            ? (const Color(0xFF1E293B), const Color(0xFF94A3B8))
            : (const Color(0xFFF1F5F9), const Color(0xFF475569)),
      AppStatusTone.primary => (
        scheme.primaryContainer,
        scheme.onPrimaryContainer,
      ),
      AppStatusTone.warning =>
        isDark
            ? (const Color(0xFF451A03), const Color(0xFFFDE68A))
            : (const Color(0xFFFEF3C7), const Color(0xFF92400E)),
      AppStatusTone.positive =>
        isDark
            ? (const Color(0xFF052E16), const Color(0xFF86EFAC))
            : (const Color(0xFFDCFCE7), const Color(0xFF166534)),
      AppStatusTone.error =>
        isDark
            ? (const Color(0xFF450A0A), const Color(0xFFFCA5A5))
            : (const Color(0xFFFEE2E2), const Color(0xFF991B1B)),
    };

    return DecoratedBox(
      decoration: BoxDecoration(
        color: background,
        borderRadius: BorderRadius.circular(6),
      ),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            if (icon != null) ...[
              Icon(icon, size: 13, color: foreground),
              const SizedBox(width: 4),
            ],
            Flexible(
              child: Text(
                label,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: theme.textTheme.labelSmall?.copyWith(
                  color: foreground,
                  fontWeight: FontWeight.w600,
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
