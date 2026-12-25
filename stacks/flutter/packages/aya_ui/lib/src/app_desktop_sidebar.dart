import 'package:flutter/material.dart';

import 'app_breakpoints.dart';
import 'app_theme.dart';

/// A single navigation destination inside [AyaDesktopSidebar].
@immutable
class AyaSidebarItem {
  const AyaSidebarItem({
    required this.id,
    required this.label,
    required this.icon,
    this.selectedIcon,
    this.badgeCount = 0,
    this.shortcutHint,
    this.group,
  });

  final String id;
  final String label;
  final IconData icon;
  final IconData? selectedIcon;
  final int badgeCount;
  final String? shortcutHint;
  final String? group;
}

/// Collapsible grouped desktop sidebar (`248px <-> 64px`) matching `DESIGN.md` §3.
class AyaDesktopSidebar extends StatelessWidget {
  const AyaDesktopSidebar({
    required this.items,
    required this.selectedId,
    required this.onSelect,
    required this.collapsed,
    required this.onToggleCollapse,
    this.header,
    this.collapsedHeader,
    this.searchLauncher,
    this.collapsedSearchLauncher,
    this.footer,
    this.collapsedFooter,
    this.brandTitle = 'Aya',
    super.key,
  });

  final List<AyaSidebarItem> items;
  final String selectedId;
  final ValueChanged<String> onSelect;
  final bool collapsed;
  final VoidCallback onToggleCollapse;
  final Widget? header;
  final Widget? collapsedHeader;
  final Widget? searchLauncher;
  final Widget? collapsedSearchLauncher;
  final Widget? footer;
  final Widget? collapsedFooter;
  final String brandTitle;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final targetWidth =
        collapsed
            ? AyaBreakpoints.sidebarCollapsedWidth
            : AyaBreakpoints.sidebarExpandedWidth;

    final grouped = <String?, List<AyaSidebarItem>>{};
    for (final item in items) {
      grouped.putIfAbsent(item.group, () => <AyaSidebarItem>[]).add(item);
    }

    return AnimatedContainer(
      duration: AyaMotion.durationOf(context, AyaMotion.fast),
      curve: AyaMotion.easeOut,
      width: targetWidth,
      clipBehavior: Clip.hardEdge,
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        border: Border(
          top: BorderSide(color: scheme.primary, width: 2.5),
          right: BorderSide(color: scheme.outlineVariant),
        ),
      ),
      child: LayoutBuilder(
        builder: (context, constraints) {
          final isNarrow = collapsed || constraints.maxWidth < 160;
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Padding(
                padding: EdgeInsets.fromLTRB(
                  isNarrow ? 8 : 12,
                  12,
                  isNarrow ? 8 : 12,
                  8,
                ),
                child:
                    isNarrow
                        ? (collapsedHeader ??
                            Center(
                              child: Tooltip(
                                message: brandTitle,
                                child: CircleAvatar(
                                  radius: 18,
                                  backgroundColor: scheme.primaryContainer,
                                  foregroundColor: scheme.onPrimaryContainer,
                                  child: Text(
                                    brandTitle.isNotEmpty
                                        ? brandTitle
                                            .substring(0, 1)
                                            .toUpperCase()
                                        : 'A',
                                    style: theme.textTheme.labelLarge?.copyWith(
                                      fontWeight: FontWeight.w700,
                                    ),
                                  ),
                                ),
                              ),
                            ))
                        : (header ??
                            Padding(
                              padding: const EdgeInsets.symmetric(
                                horizontal: 4,
                                vertical: 4,
                              ),
                              child: Text(
                                brandTitle,
                                style: theme.textTheme.titleMedium?.copyWith(
                                  fontWeight: FontWeight.w700,
                                  color: scheme.onSurface,
                                ),
                                maxLines: 1,
                                overflow: TextOverflow.ellipsis,
                              ),
                            )),
              ),
              if (isNarrow
                  ? collapsedSearchLauncher != null
                  : searchLauncher != null)
                Padding(
                  padding: EdgeInsets.fromLTRB(
                    isNarrow ? 8 : 10,
                    2,
                    isNarrow ? 8 : 10,
                    6,
                  ),
                  child: isNarrow ? collapsedSearchLauncher : searchLauncher,
                ),
              Expanded(
                child: ListView(
                  padding: EdgeInsets.symmetric(
                    horizontal: isNarrow ? 8 : 10,
                    vertical: 4,
                  ),
                  children: [
                    for (final entry in grouped.entries) ...[
                      if (!isNarrow &&
                          entry.key != null &&
                          entry.key!.isNotEmpty) ...[
                        Padding(
                          padding: const EdgeInsets.fromLTRB(10, 12, 10, 4),
                          child: Text(
                            entry.key!.toUpperCase(),
                            style: theme.textTheme.labelSmall?.copyWith(
                              fontSize: 11,
                              fontWeight: FontWeight.w700,
                              letterSpacing: 0.6,
                              color: surfaces.mutedInk,
                            ),
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                          ),
                        ),
                      ],
                      if (isNarrow && entry != grouped.entries.first)
                        const Padding(
                          padding: EdgeInsets.symmetric(vertical: 4),
                          child: Divider(height: 1),
                        ),
                      for (final item in entry.value)
                        _SidebarNavTile(
                          item: item,
                          selected: item.id == selectedId,
                          collapsed: isNarrow,
                          onTap: () => onSelect(item.id),
                        ),
                    ],
                  ],
                ),
              ),
              const Divider(height: 1),
              if (isNarrow ? collapsedFooter != null : footer != null)
                Padding(
                  padding: EdgeInsets.fromLTRB(
                    isNarrow ? 8 : 10,
                    8,
                    isNarrow ? 8 : 10,
                    4,
                  ),
                  child: isNarrow ? collapsedFooter : footer,
                ),
              Padding(
                padding: EdgeInsets.fromLTRB(
                  isNarrow ? 8 : 10,
                  0,
                  isNarrow ? 8 : 10,
                  8,
                ),
                child:
                    isNarrow
                        ? IconButton(
                          tooltip: 'Expand sidebar (⌘/Ctrl+B)',
                          onPressed: onToggleCollapse,
                          icon: const Icon(Icons.chevron_right, size: 18),
                        )
                        : TextButton.icon(
                          onPressed: onToggleCollapse,
                          style: TextButton.styleFrom(
                            alignment: Alignment.centerLeft,
                            minimumSize: const Size(0, 44),
                            padding: const EdgeInsets.symmetric(
                              horizontal: 10,
                              vertical: 6,
                            ),
                            shape: RoundedRectangleBorder(
                              borderRadius: BorderRadius.circular(8),
                            ),
                            foregroundColor: surfaces.mutedInk,
                          ),
                          icon: const Icon(Icons.chevron_left, size: 16),
                          label: Text(
                            'Collapse',
                            style: theme.textTheme.labelSmall?.copyWith(
                              color: surfaces.mutedInk,
                              fontWeight: FontWeight.w500,
                            ),
                          ),
                        ),
              ),
            ],
          );
        },
      ),
    );
  }
}

class _SidebarNavTile extends StatelessWidget {
  const _SidebarNavTile({
    required this.item,
    required this.selected,
    required this.collapsed,
    required this.onTap,
  });

  final AyaSidebarItem item;
  final bool selected;
  final bool collapsed;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final fg = selected ? scheme.onPrimaryContainer : scheme.onSurfaceVariant;
    final iconData = selected ? (item.selectedIcon ?? item.icon) : item.icon;

    final leadingIcon = SizedBox(
      width: 24,
      height: 24,
      child: Center(
        child: Stack(
          clipBehavior: Clip.none,
          children: [
            Icon(iconData, size: collapsed ? 22 : 20, color: fg),
            if (collapsed && item.badgeCount > 0)
              Positioned(
                right: -3,
                top: -3,
                child: Container(
                  width: 8,
                  height: 8,
                  decoration: BoxDecoration(
                    color: scheme.error,
                    shape: BoxShape.circle,
                  ),
                ),
              ),
          ],
        ),
      ),
    );

    final tile = Material(
      color: selected ? scheme.primaryContainer : Colors.transparent,
      borderRadius: BorderRadius.circular(8),
      child: InkWell(
        borderRadius: BorderRadius.circular(8),
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 8),
          child: Row(
            mainAxisAlignment:
                collapsed ? MainAxisAlignment.center : MainAxisAlignment.start,
            children: [
              leadingIcon,
              if (!collapsed) ...[
                const SizedBox(width: 10),
                Expanded(
                  child: Text(
                    item.label,
                    style: theme.textTheme.labelLarge?.copyWith(
                      color:
                          selected
                              ? scheme.onPrimaryContainer
                              : scheme.onSurface,
                      fontWeight: selected ? FontWeight.w600 : FontWeight.w500,
                    ),
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
                ),
                if (item.badgeCount > 0) ...[
                  const SizedBox(width: 6),
                  DecoratedBox(
                    decoration: BoxDecoration(
                      color: scheme.errorContainer,
                      borderRadius: BorderRadius.circular(999),
                    ),
                    child: Padding(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 6,
                        vertical: 2,
                      ),
                      child: Text(
                        item.badgeCount > 99 ? '99+' : '${item.badgeCount}',
                        style: AppTheme.dataTextStyle(
                          theme.textTheme.labelSmall?.copyWith(
                            color: scheme.onErrorContainer,
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                      ),
                    ),
                  ),
                ],
              ],
            ],
          ),
        ),
      ),
    );

    final semanticLabel =
        item.badgeCount > 0
            ? '${item.label}, ${item.badgeCount > 99 ? '99+' : item.badgeCount} pending'
            : item.label;
    final wrappedTile = Semantics(
      button: true,
      selected: selected,
      label: semanticLabel,
      onTap: onTap,
      child: ExcludeSemantics(child: tile),
    );

    if (collapsed) {
      return Padding(
        padding: const EdgeInsets.symmetric(vertical: 2),
        child: Tooltip(message: semanticLabel, child: wrappedTile),
      );
    }
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 2),
      child: wrappedTile,
    );
  }
}
