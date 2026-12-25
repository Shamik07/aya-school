import 'package:flutter/material.dart';

/// Adaptive sheet/dialog surface with consistent header and close affordance.
class AppAdaptiveSheet extends StatelessWidget {
  const AppAdaptiveSheet({
    required this.title,
    required this.child,
    this.subtitle,
    this.actions = const <Widget>[],
    this.onClose,
    this.closeTooltip = 'Close',
    this.padding = const EdgeInsets.fromLTRB(24, 8, 24, 24),
    this.showScrollbar = false,
    this.showBottomFade = false,
    super.key,
  });

  /// Breakpoint below which [show] uses a modal bottom sheet instead of a dialog.
  static const double compactBreakpoint = 720;

  final String title;
  final String? subtitle;
  final Widget child;
  final List<Widget> actions;
  final VoidCallback? onClose;
  final String closeTooltip;
  final EdgeInsetsGeometry padding;
  final bool showScrollbar;
  final bool showBottomFade;

  /// Presents [builder] inside a modal bottom sheet (`width < 720`) or dialog (`width >= 720`).
  static Future<T?> show<T>({
    required BuildContext context,
    required String title,
    required WidgetBuilder builder,
    String? subtitle,
    List<Widget> actions = const <Widget>[],
    double maxDialogWidth = 560,
    double? maxDialogHeight,
    bool isDismissible = true,
    bool showScrollbar = false,
    bool showBottomFade = false,
    String closeTooltip = 'Close',
  }) {
    final width = MediaQuery.sizeOf(context).width;
    if (width < compactBreakpoint) {
      return showModalBottomSheet<T>(
        context: context,
        isScrollControlled: true,
        useSafeArea: true,
        isDismissible: isDismissible,
        enableDrag: isDismissible,
        builder: (sheetContext) {
          final bottomInset = MediaQuery.viewInsetsOf(sheetContext).bottom;
          return Padding(
            padding: EdgeInsets.only(bottom: bottomInset),
            child: AppAdaptiveSheet(
              title: title,
              subtitle: subtitle,
              actions: actions,
              closeTooltip: closeTooltip,
              showScrollbar: showScrollbar,
              showBottomFade: showBottomFade,
              child: builder(sheetContext),
            ),
          );
        },
      );
    }

    return showDialog<T>(
      context: context,
      barrierDismissible: isDismissible,
      builder:
          (dialogContext) => Dialog(
            clipBehavior: Clip.antiAlias,
            child: ConstrainedBox(
              constraints: BoxConstraints(
                maxWidth: maxDialogWidth,
                maxHeight:
                    maxDialogHeight ??
                    MediaQuery.sizeOf(dialogContext).height * 0.85,
              ),
              child: Padding(
                padding: const EdgeInsets.only(top: 16),
                child: AppAdaptiveSheet(
                  title: title,
                  subtitle: subtitle,
                  actions: actions,
                  closeTooltip: closeTooltip,
                  showScrollbar: showScrollbar,
                  showBottomFade: showBottomFade,
                  child: builder(dialogContext),
                ),
              ),
            ),
          ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final handleClose = onClose ?? () => Navigator.of(context).maybePop();

    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(24, 0, 16, 12),
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Semantics(
                      header: true,
                      child: Text(
                        title,
                        style: theme.textTheme.titleLarge?.copyWith(
                          fontWeight: FontWeight.w600,
                          color: theme.colorScheme.onSurface,
                        ),
                      ),
                    ),
                    if (subtitle != null && subtitle!.isNotEmpty) ...[
                      const SizedBox(height: 4),
                      Text(
                        subtitle!,
                        style: theme.textTheme.bodySmall?.copyWith(
                          color: theme.colorScheme.onSurfaceVariant,
                        ),
                      ),
                    ],
                  ],
                ),
              ),
              IconButton(
                tooltip: closeTooltip,
                onPressed: handleClose,
                icon: const Icon(Icons.close),
              ),
            ],
          ),
        ),
        const Divider(),
        Flexible(child: _buildScrollableBody(theme)),
        if (actions.isNotEmpty) ...[
          const Divider(),
          Padding(
            padding: const EdgeInsets.fromLTRB(24, 12, 24, 16),
            child: Wrap(
              alignment: WrapAlignment.end,
              spacing: 8,
              runSpacing: 8,
              children: actions,
            ),
          ),
        ],
      ],
    );
  }

  Widget _buildScrollableBody(ThemeData theme) {
    final surface =
        theme.dialogTheme.backgroundColor ?? theme.colorScheme.surface;
    final scrollable =
        showScrollbar
            ? _SheetScrollbar(padding: padding, child: child)
            : SingleChildScrollView(padding: padding, child: child);
    if (!showBottomFade) return scrollable;
    return Stack(
      children: [
        scrollable,
        Positioned(
          left: 0,
          right: 0,
          bottom: 0,
          height: 20,
          child: IgnorePointer(
            child: DecoratedBox(
              decoration: BoxDecoration(
                gradient: LinearGradient(
                  begin: Alignment.topCenter,
                  end: Alignment.bottomCenter,
                  colors: [surface.withValues(alpha: 0), surface],
                ),
              ),
            ),
          ),
        ),
      ],
    );
  }
}

class _SheetScrollbar extends StatefulWidget {
  const _SheetScrollbar({required this.padding, required this.child});

  final EdgeInsetsGeometry padding;
  final Widget child;

  @override
  State<_SheetScrollbar> createState() => _SheetScrollbarState();
}

class _SheetScrollbarState extends State<_SheetScrollbar> {
  final ScrollController _controller = ScrollController();

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scrollbar(
      controller: _controller,
      thumbVisibility: true,
      child: SingleChildScrollView(
        controller: _controller,
        padding: widget.padding,
        child: widget.child,
      ),
    );
  }
}
