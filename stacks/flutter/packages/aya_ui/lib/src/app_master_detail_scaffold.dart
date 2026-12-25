import 'dart:math' as math;

import 'package:flutter/material.dart';

import 'app_adaptive_sheet.dart';
import 'app_breakpoints.dart';
import 'app_states.dart';

/// Adaptive Material 3 Master-Detail and optional 3-pane Hierarchy Explorer scaffold.
///
/// - Compact (`< 720px`): displays [master] as a focused single-pane view, swapping
///   smoothly (`150ms` ease-out) to [detail] with a back header when an item is selected.
/// - Medium/Expanded (`>= 720px`): displays a 2-pane Material 3 Master-Detail split
///   with a `1px` [VerticalDivider] and an [AppEmptyState] placeholder when unselected.
/// - Wide (`>= 1120px` with [leadingTreePane]): renders an inline collapsible hierarchy
///   tree column before [master]; on narrower screens, exposes [leadingTreePane] via an
///   adaptive modal sheet/dialog trigger.
class AppMasterDetailScaffold extends StatefulWidget {
  const AppMasterDetailScaffold({
    required this.master,
    this.detail,
    this.hasSelection,
    this.onClearSelection,
    this.detailTitle,
    this.detailActions = const <Widget>[],
    this.backTooltip = 'Back to list',
    this.masterWidth = 384,
    this.masterFlex,
    this.detailFlex = 2,
    this.leadingTreePane,
    this.treeTitle = 'Hierarchy',
    this.treeIcon = Icons.account_tree_outlined,
    this.treeWidth = 264,
    this.initiallyTreeExpanded = true,
    this.topBar,
    this.emptyDetail,
    this.emptyDetailTitle = 'Select an item to inspect',
    this.emptyDetailMessage =
        'Choose a record from the list to view details, documents, or actions.',
    this.emptyDetailIcon = Icons.vertical_split_outlined,
    super.key,
  }) : assert(masterWidth >= 280),
       assert(treeWidth >= 200);

  /// Width threshold (`720px`) separating single-pane mobile from 2-pane split view.
  static const double splitBreakpoint = AyaBreakpoints.splitDetailMin;

  /// Width threshold (`1120px`) enabling an inline 3rd column for [leadingTreePane].
  static const double treeInlineBreakpoint = 1120;

  static const Duration _transitionDuration = AyaMotion.fast;

  final Widget master;
  final Widget? detail;

  /// Whether an item is currently selected. Defaults to `detail != null`.
  final bool? hasSelection;

  /// Invoked when the user navigates back from [detail] on compact viewports (`< 720px`).
  final VoidCallback? onClearSelection;

  /// Title shown in the compact detail navigation bar (`< 720px`).
  final String? detailTitle;

  /// Optional actions shown in the compact detail navigation bar (`< 720px`).
  final List<Widget> detailActions;

  /// Tooltip for the compact detail back button.
  final String backTooltip;

  /// Bounded width of the master pane on `>= 720px` when [masterFlex] is null.
  final double masterWidth;

  /// Optional flex factor for the master pane instead of fixed [masterWidth].
  final int? masterFlex;

  /// Flex factor for the detail/inspector pane when [masterFlex] is used (or `1` otherwise).
  final int detailFlex;

  /// Optional collapsible hierarchy/folder tree pane (inline on `>= 1120px`, sheet on `< 1120px`).
  final Widget? leadingTreePane;

  /// Label for the hierarchy/folder tree header and compact sheet trigger.
  final String treeTitle;

  /// Icon for the hierarchy/folder tree trigger.
  final IconData treeIcon;

  /// Width of the inline hierarchy tree pane when expanded (`>= 1120px`).
  final double treeWidth;

  /// Whether the inline hierarchy tree starts expanded on `>= 1120px`.
  final bool initiallyTreeExpanded;

  /// Optional full-width bar rendered above the panes (for example, `AppBreadcrumbBar`).
  final Widget? topBar;

  /// Custom placeholder shown in the right pane on `>= 720px` when nothing is selected.
  final Widget? emptyDetail;

  /// Default empty-state title when nothing is selected on `>= 720px`.
  final String emptyDetailTitle;

  /// Default empty-state description when nothing is selected on `>= 720px`.
  final String emptyDetailMessage;

  /// Default empty-state icon when nothing is selected on `>= 720px`.
  final IconData emptyDetailIcon;

  @override
  State<AppMasterDetailScaffold> createState() =>
      _AppMasterDetailScaffoldState();
}

class _AppMasterDetailScaffoldState extends State<AppMasterDetailScaffold> {
  late bool _treeExpanded = widget.initiallyTreeExpanded;

  bool get _effectiveHasSelection =>
      (widget.hasSelection ?? (widget.detail != null)) && widget.detail != null;

  void _openTreeSheet(BuildContext context) {
    final tree = widget.leadingTreePane;
    if (tree == null) return;
    AppAdaptiveSheet.show<void>(
      context: context,
      title: widget.treeTitle,
      builder: (_) => SizedBox(height: 400, child: tree),
    );
  }

  @override
  Widget build(BuildContext context) => LayoutBuilder(
    builder: (context, constraints) {
      final width = constraints.maxWidth;
      final hasBoundedHeight = constraints.hasBoundedHeight;
      final isSplit = width >= AppMasterDetailScaffold.splitBreakpoint;
      final showInlineTree =
          widget.leadingTreePane != null &&
          width >= AppMasterDetailScaffold.treeInlineBreakpoint;

      final body =
          isSplit
              ? _buildSplitLayout(
                context,
                availableWidth: width,
                showInlineTree: showInlineTree,
                hasBoundedHeight: hasBoundedHeight,
              )
              : _buildCompactLayout(
                context,
                hasBoundedHeight: hasBoundedHeight,
              );

      if (widget.topBar == null) return body;

      return Column(
        mainAxisSize: hasBoundedHeight ? MainAxisSize.max : MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          widget.topBar!,
          if (hasBoundedHeight) Expanded(child: body) else body,
        ],
      );
    },
  );

  Widget _buildCompactLayout(
    BuildContext context, {
    required bool hasBoundedHeight,
  }) {
    final showDetail = _effectiveHasSelection;
    final activePane =
        showDetail
            ? KeyedSubtree(
              key: const ValueKey<String>('compact-detail'),
              child: _buildCompactDetail(
                context,
                hasBoundedHeight: hasBoundedHeight,
              ),
            )
            : KeyedSubtree(
              key: const ValueKey<String>('compact-master'),
              child: _buildMasterColumn(
                context,
                showSheetTreeTrigger: true,
                hasBoundedHeight: hasBoundedHeight,
              ),
            );

    return PopScope(
      canPop: !showDetail || widget.onClearSelection == null,
      onPopInvokedWithResult: (didPop, _) {
        if (!didPop && showDetail) {
          widget.onClearSelection?.call();
        }
      },
      child: AnimatedSwitcher(
        duration: AppMasterDetailScaffold._transitionDuration,
        switchInCurve: Curves.easeOut,
        switchOutCurve: Curves.easeOut,
        child: activePane,
      ),
    );
  }

  Widget _buildCompactDetail(
    BuildContext context, {
    required bool hasBoundedHeight,
  }) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return Column(
      mainAxisSize: hasBoundedHeight ? MainAxisSize.max : MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        DecoratedBox(
          decoration: BoxDecoration(
            color: scheme.surface,
            border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
          ),
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
            child: Row(
              children: [
                IconButton(
                  tooltip: widget.backTooltip,
                  onPressed: widget.onClearSelection,
                  icon: const Icon(Icons.arrow_back),
                ),
                const SizedBox(width: 4),
                Expanded(
                  child: Text(
                    widget.detailTitle ?? '',
                    style: theme.textTheme.titleMedium?.copyWith(
                      fontWeight: FontWeight.w600,
                      color: scheme.onSurface,
                    ),
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
                ),
                if (widget.detailActions.isNotEmpty)
                  Row(
                    mainAxisSize: MainAxisSize.min,
                    children: widget.detailActions,
                  ),
              ],
            ),
          ),
        ),
        if (hasBoundedHeight)
          Expanded(child: widget.detail!)
        else
          widget.detail!,
      ],
    );
  }

  Widget _buildSplitLayout(
    BuildContext context, {
    required double availableWidth,
    required bool showInlineTree,
    required bool hasBoundedHeight,
  }) {
    final showSheetTreeTrigger =
        widget.leadingTreePane != null && !showInlineTree;
    final masterColumn = _buildMasterColumn(
      context,
      showSheetTreeTrigger: showSheetTreeTrigger,
      hasBoundedHeight: hasBoundedHeight,
    );

    final treeAllowance =
        showInlineTree ? (_treeExpanded ? widget.treeWidth : 56.0) : 0.0;
    final maxMasterWidth = math.max(
      280.0,
      (availableWidth - treeAllowance) * 0.45,
    );
    final resolvedMasterWidth = math.min(widget.masterWidth, maxMasterWidth);

    final detailContent =
        _effectiveHasSelection
            ? widget.detail!
            : (widget.emptyDetail ??
                AppEmptyState(
                  title: widget.emptyDetailTitle,
                  message: widget.emptyDetailMessage,
                  icon: widget.emptyDetailIcon,
                ));

    final detailSwitcher = AnimatedSwitcher(
      duration: AppMasterDetailScaffold._transitionDuration,
      switchInCurve: Curves.easeOut,
      switchOutCurve: Curves.easeOut,
      layoutBuilder:
          (currentChild, previousChildren) => Stack(
            alignment: Alignment.topCenter,
            children: [
              ...previousChildren,
              if (currentChild != null) currentChild,
            ],
          ),
      child: detailContent,
    );

    return Row(
      crossAxisAlignment:
          hasBoundedHeight
              ? CrossAxisAlignment.stretch
              : CrossAxisAlignment.start,
      children: [
        if (showInlineTree) ...[
          _buildInlineTreeColumn(context, hasBoundedHeight: hasBoundedHeight),
          if (hasBoundedHeight) const VerticalDivider(width: 1, thickness: 1),
        ],
        if (widget.masterFlex != null)
          Expanded(flex: widget.masterFlex!, child: masterColumn)
        else
          SizedBox(width: resolvedMasterWidth, child: masterColumn),
        if (hasBoundedHeight) const VerticalDivider(width: 1, thickness: 1),
        Expanded(
          flex: widget.masterFlex != null ? widget.detailFlex : 1,
          child:
              hasBoundedHeight
                  ? detailSwitcher
                  : DecoratedBox(
                    decoration: BoxDecoration(
                      border: Border(
                        left: BorderSide(
                          color: Theme.of(context).colorScheme.outlineVariant,
                        ),
                      ),
                    ),
                    child: detailSwitcher,
                  ),
        ),
      ],
    );
  }

  Widget _buildMasterColumn(
    BuildContext context, {
    required bool showSheetTreeTrigger,
    required bool hasBoundedHeight,
  }) {
    if (!showSheetTreeTrigger || widget.leadingTreePane == null) {
      return widget.master;
    }

    final scheme = Theme.of(context).colorScheme;
    return Column(
      mainAxisSize: hasBoundedHeight ? MainAxisSize.max : MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        DecoratedBox(
          decoration: BoxDecoration(
            color: scheme.surfaceContainerLow,
            border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
          ),
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
            child: Align(
              alignment: Alignment.centerLeft,
              child: ActionChip(
                avatar: Icon(widget.treeIcon, size: 18),
                label: Text(widget.treeTitle),
                onPressed: () => _openTreeSheet(context),
              ),
            ),
          ),
        ),
        if (hasBoundedHeight) Expanded(child: widget.master) else widget.master,
      ],
    );
  }

  Widget _buildInlineTreeColumn(
    BuildContext context, {
    required bool hasBoundedHeight,
  }) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return AnimatedContainer(
      duration: AppMasterDetailScaffold._transitionDuration,
      curve: Curves.easeOut,
      width: _treeExpanded ? widget.treeWidth : 56,
      color: scheme.surfaceContainerLow,
      child:
          _treeExpanded
              ? Column(
                mainAxisSize:
                    hasBoundedHeight ? MainAxisSize.max : MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Padding(
                    padding: const EdgeInsets.fromLTRB(16, 8, 8, 8),
                    child: Row(
                      children: [
                        Icon(
                          widget.treeIcon,
                          size: 18,
                          color: scheme.onSurfaceVariant,
                        ),
                        const SizedBox(width: 8),
                        Expanded(
                          child: Text(
                            widget.treeTitle,
                            style: theme.textTheme.titleSmall?.copyWith(
                              fontWeight: FontWeight.w600,
                              color: scheme.onSurface,
                            ),
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                          ),
                        ),
                        IconButton(
                          tooltip: 'Collapse ${widget.treeTitle}',
                          onPressed:
                              () => setState(() => _treeExpanded = false),
                          icon: const Icon(Icons.chevron_left),
                        ),
                      ],
                    ),
                  ),
                  const Divider(height: 1),
                  if (hasBoundedHeight)
                    Expanded(child: widget.leadingTreePane!)
                  else
                    widget.leadingTreePane!,
                ],
              )
              : Column(
                mainAxisSize:
                    hasBoundedHeight ? MainAxisSize.max : MainAxisSize.min,
                children: [
                  const SizedBox(height: 8),
                  IconButton(
                    tooltip: 'Expand ${widget.treeTitle}',
                    onPressed: () => setState(() => _treeExpanded = true),
                    icon: Icon(widget.treeIcon),
                  ),
                ],
              ),
    );
  }
}
