import 'package:flutter/material.dart';

/// Material 3 document/file card with MIME icon, metadata, status badge, and actions.
class AppFileTile extends StatelessWidget {
  const AppFileTile({
    required this.title,
    this.subtitle,
    this.mimeType,
    this.icon,
    this.sizeLabel,
    this.versionLabel,
    this.dateLabel,
    this.metadata,
    this.badge,
    this.trailing,
    this.actions = const <Widget>[],
    this.onTap,
    super.key,
  });

  final String title;
  final String? subtitle;
  final String? mimeType;
  final IconData? icon;
  final String? sizeLabel;
  final String? versionLabel;
  final String? dateLabel;
  final String? metadata;
  final Widget? badge;
  final Widget? trailing;
  final List<Widget> actions;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final resolvedIcon = icon ?? iconForMimeType(mimeType);
    final resolvedMetadata = _buildMetadataLine();

    final iconBox = DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.secondaryContainer,
        borderRadius: BorderRadius.circular(12),
      ),
      child: Padding(
        padding: const EdgeInsets.all(10),
        child: Icon(resolvedIcon, size: 22, color: scheme.onSecondaryContainer),
      ),
    );

    List<Widget> buildTitleAndMetaChildren() => <Widget>[
      Text(
        title,
        style: theme.textTheme.titleSmall?.copyWith(
          fontWeight: FontWeight.w600,
          color: scheme.onSurface,
        ),
        maxLines: 2,
        overflow: TextOverflow.ellipsis,
      ),
      if (subtitle != null && subtitle!.isNotEmpty) ...[
        const SizedBox(height: 4),
        Text(
          subtitle!,
          style: theme.textTheme.bodySmall?.copyWith(
            color: scheme.onSurfaceVariant,
          ),
          maxLines: 2,
          overflow: TextOverflow.ellipsis,
        ),
      ],
      if (resolvedMetadata != null) ...[
        const SizedBox(height: 6),
        Text(
          resolvedMetadata,
          style: theme.textTheme.bodySmall?.copyWith(
            color: scheme.onSurfaceVariant,
          ),
          maxLines: 2,
          overflow: TextOverflow.ellipsis,
        ),
      ],
    ];

    final content = LayoutBuilder(
      builder: (context, constraints) {
        final hasTrailingOrActions = trailing != null || actions.isNotEmpty;
        final useTwoRowLayout =
            constraints.maxWidth < 520 && hasTrailingOrActions;

        if (useTwoRowLayout) {
          return Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              mainAxisSize: MainAxisSize.min,
              children: [
                Row(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    iconBox,
                    const SizedBox(width: 12),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        mainAxisSize: MainAxisSize.min,
                        children: buildTitleAndMetaChildren(),
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 8),
                Row(
                  children: [
                    if (badge != null) Flexible(child: badge!),
                    const Spacer(),
                    if (trailing != null) trailing!,
                    ...actions,
                  ],
                ),
              ],
            ),
          );
        }

        return Padding(
          padding: const EdgeInsets.all(16),
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              iconBox,
              const SizedBox(width: 16),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    ...buildTitleAndMetaChildren(),
                    if (badge != null) ...[const SizedBox(height: 8), badge!],
                  ],
                ),
              ),
              if (hasTrailingOrActions) ...[
                const SizedBox(width: 8),
                Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [if (trailing != null) trailing!, ...actions],
                ),
              ],
            ],
          ),
        );
      },
    );

    return Card(
      clipBehavior: Clip.antiAlias,
      child: onTap == null ? content : InkWell(onTap: onTap, child: content),
    );
  }

  String? _buildMetadataLine() {
    if (metadata != null && metadata!.trim().isNotEmpty) {
      return metadata!.trim();
    }
    final parts = [
      if (versionLabel != null && versionLabel!.trim().isNotEmpty)
        versionLabel!.trim(),
      if (sizeLabel != null && sizeLabel!.trim().isNotEmpty) sizeLabel!.trim(),
      if (dateLabel != null && dateLabel!.trim().isNotEmpty) dateLabel!.trim(),
    ];
    if (parts.isEmpty) return null;
    return parts.join(' \u00B7 ');
  }

  /// Resolves a Material icon matching common document MIME types.
  static IconData iconForMimeType(String? mimeType) {
    final normalized = mimeType?.toLowerCase().trim() ?? '';
    if (normalized == 'application/pdf' || normalized.endsWith('/pdf')) {
      return Icons.picture_as_pdf_outlined;
    }
    if (normalized.startsWith('image/')) {
      return Icons.image_outlined;
    }
    if (normalized == 'text/csv' ||
        normalized.contains('spreadsheet') ||
        normalized.contains('excel')) {
      return Icons.table_chart_outlined;
    }
    if (normalized.contains('wordprocessingml') ||
        normalized.contains('msword')) {
      return Icons.description_outlined;
    }
    if (normalized.startsWith('text/')) {
      return Icons.article_outlined;
    }
    return Icons.insert_drive_file_outlined;
  }
}
