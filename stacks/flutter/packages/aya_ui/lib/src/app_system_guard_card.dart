import 'package:flutter/material.dart';

import 'app_theme.dart';

/// Slim non-blocking offline status banner (`DESIGN.md` §4.6).
class AyaOfflineBanner extends StatelessWidget {
  const AyaOfflineBanner({
    this.message = "You're offline — showing saved info",
    this.onRetry,
    super.key,
  });

  final String message;
  final VoidCallback? onRetry;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    return Material(
      color: scheme.tertiaryContainer,
      child: DecoratedBox(
        decoration: BoxDecoration(
          border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
        ),
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 6),
          child: Row(
            children: [
              Icon(
                Icons.wifi_off_outlined,
                size: 16,
                color: scheme.onTertiaryContainer,
              ),
              const SizedBox(width: 8),
              Expanded(
                child: Text(
                  message,
                  style: theme.textTheme.labelMedium?.copyWith(
                    color: scheme.onTertiaryContainer,
                    fontWeight: FontWeight.w600,
                  ),
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                ),
              ),
              if (onRetry != null)
                TextButton(
                  onPressed: onRetry,
                  style: TextButton.styleFrom(
                    foregroundColor: scheme.onTertiaryContainer,
                    minimumSize: const Size(48, 36),
                    padding: const EdgeInsets.symmetric(horizontal: 12),
                  ),
                  child: const Text('Retry'),
                ),
            ],
          ),
        ),
      ),
    );
  }
}

/// Dismissible top banner for optional app updates (`DESIGN.md` §4.6).
class AyaUpdateBanner extends StatelessWidget {
  const AyaUpdateBanner({
    this.message = 'A new version of Aya is available.',
    this.updateLabel = 'Update',
    this.dismissLabel = 'Dismiss',
    this.onUpdate,
    this.onDismiss,
    super.key,
  });

  final String message;
  final String updateLabel;
  final String dismissLabel;
  final VoidCallback? onUpdate;
  final VoidCallback? onDismiss;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    return Material(
      color: scheme.primaryContainer,
      child: DecoratedBox(
        decoration: BoxDecoration(
          border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
        ),
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 6),
          child: Row(
            children: [
              Icon(
                Icons.system_update_outlined,
                size: 16,
                color: scheme.onPrimaryContainer,
              ),
              const SizedBox(width: 8),
              Expanded(
                child: Text(
                  message,
                  style: theme.textTheme.labelMedium?.copyWith(
                    color: scheme.onPrimaryContainer,
                    fontWeight: FontWeight.w600,
                  ),
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                ),
              ),
              if (onUpdate != null)
                TextButton(
                  onPressed: onUpdate,
                  style: TextButton.styleFrom(
                    foregroundColor: scheme.onPrimaryContainer,
                    minimumSize: const Size(48, 36),
                    padding: const EdgeInsets.symmetric(horizontal: 12),
                  ),
                  child: Text(updateLabel),
                ),
              if (onDismiss != null)
                TextButton(
                  onPressed: onDismiss,
                  style: TextButton.styleFrom(
                    foregroundColor: scheme.onPrimaryContainer,
                    minimumSize: const Size(48, 36),
                    padding: const EdgeInsets.symmetric(horizontal: 10),
                  ),
                  child: Text(dismissLabel),
                ),
            ],
          ),
        ),
      ),
    );
  }
}

/// Guard state kinds matching `DESIGN.md` §4.6.
enum AyaSystemGuardKind {
  blocked,
  maintenance,
  updateRequired,
  unrecognizedRole,
  forbidden,
  sessionExpired,
}

/// Calm full-card guard for blocked, maintenance, update, unknown-role, session-expired, or 403 states.
class AyaSystemGuardCard extends StatelessWidget {
  const AyaSystemGuardCard({
    required this.kind,
    required this.title,
    required this.message,
    this.primaryLabel,
    this.onPrimary,
    this.secondaryLabel,
    this.onSecondary,
    super.key,
  });

  final AyaSystemGuardKind kind;
  final String title;
  final String message;
  final String? primaryLabel;
  final VoidCallback? onPrimary;
  final String? secondaryLabel;
  final VoidCallback? onSecondary;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final (icon, iconBg, iconFg) = switch (kind) {
      AyaSystemGuardKind.blocked => (
        Icons.block_outlined,
        scheme.errorContainer,
        scheme.onErrorContainer,
      ),
      AyaSystemGuardKind.maintenance => (
        Icons.build_circle_outlined,
        scheme.tertiaryContainer,
        scheme.onTertiaryContainer,
      ),
      AyaSystemGuardKind.updateRequired => (
        Icons.system_update_outlined,
        scheme.primaryContainer,
        scheme.onPrimaryContainer,
      ),
      AyaSystemGuardKind.unrecognizedRole => (
        Icons.help_outline,
        scheme.errorContainer,
        scheme.onErrorContainer,
      ),
      AyaSystemGuardKind.forbidden => (
        Icons.lock_outline,
        scheme.errorContainer,
        scheme.onErrorContainer,
      ),
      AyaSystemGuardKind.sessionExpired => (
        Icons.lock_clock_outlined,
        scheme.primaryContainer,
        scheme.onPrimaryContainer,
      ),
    };

    return Center(
      child: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 460),
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: DecoratedBox(
            decoration: BoxDecoration(
              color: surfaces.card,
              borderRadius: BorderRadius.circular(16),
              border: Border.all(color: surfaces.cardBorder),
              boxShadow: surfaces.cardShadows,
            ),
            child: Padding(
              padding: const EdgeInsets.all(24),
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  DecoratedBox(
                    decoration: BoxDecoration(
                      color: iconBg,
                      borderRadius: BorderRadius.circular(16),
                    ),
                    child: SizedBox.square(
                      dimension: 56,
                      child: Icon(icon, size: 28, color: iconFg),
                    ),
                  ),
                  const SizedBox(height: 16),
                  Text(
                    title,
                    style: theme.textTheme.titleLarge?.copyWith(
                      fontWeight: FontWeight.w700,
                      color: scheme.onSurface,
                    ),
                    textAlign: TextAlign.center,
                  ),
                  const SizedBox(height: 8),
                  Text(
                    message,
                    style: theme.textTheme.bodyMedium?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                    textAlign: TextAlign.center,
                  ),
                  if (primaryLabel != null && onPrimary != null) ...[
                    const SizedBox(height: 24),
                    SizedBox(
                      width: double.infinity,
                      child: FilledButton(
                        onPressed: onPrimary,
                        child: Text(primaryLabel!),
                      ),
                    ),
                  ],
                  if (secondaryLabel != null && onSecondary != null) ...[
                    const SizedBox(height: 8),
                    SizedBox(
                      width: double.infinity,
                      child: OutlinedButton(
                        onPressed: onSecondary,
                        child: Text(secondaryLabel!),
                      ),
                    ),
                  ],
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}
