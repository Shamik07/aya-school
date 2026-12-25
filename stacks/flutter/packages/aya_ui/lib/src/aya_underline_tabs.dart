import 'package:flutter/material.dart';

import 'app_breakpoints.dart';
import 'app_theme.dart';

/// A single tab entry for [AyaUnderlineTabs].
@immutable
class AyaUnderlineTab {
  const AyaUnderlineTab({required this.key, required this.label, this.count});

  final String key;
  final String label;
  final int? count;
}

/// Linear / GitHub-style horizontal underline tabs with a GPU-sliding indicator
/// bar (`180ms`, zero sibling text-width jitter).
class AyaUnderlineTabs extends StatefulWidget {
  const AyaUnderlineTabs({
    required this.tabs,
    required this.selectedKey,
    required this.onSelected,
    this.horizontalPadding = 16,
    this.height = 48,
    super.key,
  });

  final List<AyaUnderlineTab> tabs;
  final String selectedKey;
  final ValueChanged<String> onSelected;
  final double horizontalPadding;
  final double height;

  @override
  State<AyaUnderlineTabs> createState() => _AyaUnderlineTabsState();
}

class _AyaUnderlineTabsState extends State<AyaUnderlineTabs> {
  final GlobalKey _rowKey = GlobalKey();
  final Map<String, GlobalKey> _tabKeys = <String, GlobalKey>{};
  double? _indicatorLeft;
  double? _indicatorWidth;

  @override
  void initState() {
    super.initState();
    _syncKeys();
    _scheduleMeasure();
  }

  @override
  void didUpdateWidget(covariant AyaUnderlineTabs oldWidget) {
    super.didUpdateWidget(oldWidget);
    _syncKeys();
    _scheduleMeasure();
  }

  void _syncKeys() {
    final activeKeys = widget.tabs.map((t) => t.key).toSet();
    _tabKeys.removeWhere((key, _) => !activeKeys.contains(key));
    for (final tab in widget.tabs) {
      _tabKeys.putIfAbsent(tab.key, GlobalKey.new);
    }
  }

  void _scheduleMeasure() {
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (!mounted) return;
      _measureSelectedTab();
    });
  }

  void _measureSelectedTab() {
    final rowCtx = _rowKey.currentContext;
    final tabCtx = _tabKeys[widget.selectedKey]?.currentContext;
    if (rowCtx == null || tabCtx == null) return;
    final rowBox = rowCtx.findRenderObject();
    final tabBox = tabCtx.findRenderObject();
    if (rowBox is! RenderBox ||
        tabBox is! RenderBox ||
        !rowBox.attached ||
        !tabBox.attached) {
      return;
    }
    final offset = tabBox.localToGlobal(Offset.zero, ancestor: rowBox);
    final width = tabBox.size.width;
    if (_indicatorLeft == offset.dx && _indicatorWidth == width) return;
    setState(() {
      _indicatorLeft = offset.dx;
      _indicatorWidth = width;
    });
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final animDuration = AyaMotion.durationOf(context, AyaMotion.state);
    const indicatorCurve = Cubic(0.2, 0.0, 0.0, 1.0);

    return Container(
      constraints: BoxConstraints(minHeight: widget.height),
      decoration: BoxDecoration(
        border: Border(bottom: BorderSide(color: surfaces.cardBorder)),
      ),
      child: SingleChildScrollView(
        scrollDirection: Axis.horizontal,
        padding: EdgeInsets.symmetric(horizontal: widget.horizontalPadding),
        child: Stack(
          alignment: Alignment.bottomLeft,
          children: [
            Row(
              key: _rowKey,
              crossAxisAlignment: CrossAxisAlignment.center,
              children: [
                for (final tab in widget.tabs)
                  _UnderlineTabItem(
                    key: _tabKeys[tab.key],
                    tab: tab,
                    selected: tab.key == widget.selectedKey,
                    showFallbackBar:
                        tab.key == widget.selectedKey &&
                        _indicatorWidth == null,
                    scheme: scheme,
                    theme: theme,
                    surfaces: surfaces,
                    onTap: () => widget.onSelected(tab.key),
                  ),
              ],
            ),
            if (_indicatorLeft != null && _indicatorWidth != null)
              AnimatedPositioned(
                duration: animDuration,
                curve: indicatorCurve,
                left: _indicatorLeft!,
                width: _indicatorWidth!,
                bottom: 0,
                height: 2,
                child: DecoratedBox(
                  decoration: BoxDecoration(
                    color: scheme.primary,
                    borderRadius: const BorderRadius.vertical(
                      top: Radius.circular(2),
                    ),
                  ),
                ),
              ),
          ],
        ),
      ),
    );
  }
}

class _UnderlineTabItem extends StatelessWidget {
  const _UnderlineTabItem({
    required this.tab,
    required this.selected,
    required this.showFallbackBar,
    required this.scheme,
    required this.theme,
    required this.surfaces,
    required this.onTap,
    super.key,
  });

  final AyaUnderlineTab tab;
  final bool selected;
  final bool showFallbackBar;
  final ColorScheme scheme;
  final ThemeData theme;
  final AyaSurfaceTokens surfaces;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final labelStyle = theme.textTheme.labelLarge?.copyWith(
      fontSize: 13,
      fontWeight: FontWeight.w600,
      color: selected ? scheme.onSurface : scheme.onSurfaceVariant,
    );

    final tabLabel =
        tab.count != null ? '${tab.label}, ${tab.count}' : tab.label;

    return Semantics(
      button: true,
      selected: selected,
      label: tabLabel,
      onTap: onTap,
      child: ExcludeSemantics(
        child: InkWell(
          onTap: onTap,
          borderRadius: const BorderRadius.vertical(top: Radius.circular(6)),
          child: Container(
            constraints: const BoxConstraints(minHeight: 48, minWidth: 48),
            alignment: Alignment.center,
            padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 10),
            decoration: BoxDecoration(
              border: Border(
                bottom: BorderSide(
                  color: showFallbackBar ? scheme.primary : Colors.transparent,
                  width: 2,
                ),
              ),
            ),
            child: Row(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.center,
              children: [
                Text(
                  tab.label,
                  style: labelStyle,
                  maxLines: 1,
                  softWrap: false,
                ),
                if (tab.count != null) ...[
                  const SizedBox(width: 6),
                  Text(
                    '${tab.count}',
                    style: AppTheme.dataTextStyle(
                      theme.textTheme.labelSmall?.copyWith(
                        fontSize: 11,
                        fontWeight: FontWeight.w600,
                        color: selected ? scheme.primary : surfaces.mutedInk,
                      ),
                    ),
                  ),
                ],
              ],
            ),
          ),
        ),
      ),
    );
  }
}
