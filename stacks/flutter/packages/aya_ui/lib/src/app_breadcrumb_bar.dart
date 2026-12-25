import 'package:flutter/material.dart';

/// A single hierarchy step inside [AppBreadcrumbBar].
@immutable
class AppBreadcrumbNode {
  const AppBreadcrumbNode({
    required this.id,
    required this.label,
    this.icon,
    this.semanticLabel,
  });

  final String id;
  final String label;
  final IconData? icon;
  final String? semanticLabel;

  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      other is AppBreadcrumbNode &&
          other.id == id &&
          other.label == label &&
          other.icon == icon &&
          other.semanticLabel == semanticLabel;

  @override
  int get hashCode => Object.hash(id, label, icon, semanticLabel);
}

/// Horizontally scrollable, keyboard-accessible hierarchy breadcrumb bar.
class AppBreadcrumbBar extends StatelessWidget {
  const AppBreadcrumbBar({
    required this.nodes,
    this.onNodeTap,
    this.leading,
    this.trailing,
    this.padding = const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
    super.key,
  });

  final List<AppBreadcrumbNode> nodes;
  final ValueChanged<AppBreadcrumbNode>? onNodeTap;
  final Widget? leading;
  final Widget? trailing;
  final EdgeInsetsGeometry padding;

  @override
  Widget build(BuildContext context) {
    if (nodes.isEmpty && leading == null && trailing == null) {
      return const SizedBox.shrink();
    }

    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return Semantics(
      container: true,
      label: 'Breadcrumb navigation',
      child: DecoratedBox(
        decoration: BoxDecoration(
          color: scheme.surface,
          border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
        ),
        child: Padding(
          padding: padding,
          child: Row(
            children: [
              if (leading != null) ...[leading!, const SizedBox(width: 8)],
              Expanded(
                child: SingleChildScrollView(
                  scrollDirection: Axis.horizontal,
                  child: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      for (var index = 0; index < nodes.length; index++) ...[
                        if (index > 0)
                          ExcludeSemantics(
                            child: Padding(
                              padding: const EdgeInsets.symmetric(
                                horizontal: 4,
                              ),
                              child: Icon(
                                Icons.chevron_right,
                                size: 18,
                                color: scheme.onSurfaceVariant,
                              ),
                            ),
                          ),
                        _BreadcrumbChip(
                          node: nodes[index],
                          isCurrent: index == nodes.length - 1,
                          onTap:
                              onNodeTap == null
                                  ? null
                                  : () => onNodeTap!(nodes[index]),
                        ),
                      ],
                    ],
                  ),
                ),
              ),
              if (trailing != null) ...[const SizedBox(width: 8), trailing!],
            ],
          ),
        ),
      ),
    );
  }
}

class _BreadcrumbChip extends StatelessWidget {
  const _BreadcrumbChip({
    required this.node,
    required this.isCurrent,
    this.onTap,
  });

  final AppBreadcrumbNode node;
  final bool isCurrent;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final background =
        isCurrent ? scheme.secondaryContainer : scheme.surfaceContainerLow;
    final foreground =
        isCurrent ? scheme.onSecondaryContainer : scheme.onSurface;
    final borderRadius = BorderRadius.circular(12);

    return Semantics(
      button: onTap != null,
      selected: isCurrent,
      label: node.semanticLabel ?? node.label,
      child: Material(
        color: background,
        shape: RoundedRectangleBorder(
          borderRadius: borderRadius,
          side: BorderSide(
            color: isCurrent ? Colors.transparent : scheme.outlineVariant,
          ),
        ),
        clipBehavior: Clip.antiAlias,
        child: InkWell(
          borderRadius: borderRadius,
          onTap: onTap,
          child: ConstrainedBox(
            constraints: const BoxConstraints(minHeight: 36),
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
              child: Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  if (node.icon != null) ...[
                    Icon(node.icon, size: 16, color: foreground),
                    const SizedBox(width: 6),
                  ],
                  Text(
                    node.label,
                    style: theme.textTheme.labelLarge?.copyWith(
                      color: foreground,
                      fontWeight: isCurrent ? FontWeight.w600 : FontWeight.w500,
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
}
