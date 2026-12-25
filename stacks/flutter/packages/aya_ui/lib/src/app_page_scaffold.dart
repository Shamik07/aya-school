import 'package:flutter/material.dart';

import 'app_breakpoints.dart';

/// Responsive page container with centered max-width, optional header, and pull-to-refresh.
class AppPageScaffold extends StatelessWidget {
  const AppPageScaffold({
    required this.body,
    this.title,
    this.subtitle,
    this.actions = const <Widget>[],
    this.headerLeading,
    this.onRefresh,
    this.maxWidth = 1040,
    this.scrollable = true,
    this.padding,
    this.appBar,
    this.floatingActionButton,
    super.key,
  }) : assert(maxWidth == null || maxWidth >= 320);

  final Widget body;
  final String? title;
  final String? subtitle;
  final List<Widget> actions;
  final Widget? headerLeading;
  final Future<void> Function()? onRefresh;
  final double? maxWidth;
  final bool scrollable;
  final EdgeInsetsGeometry? padding;
  final PreferredSizeWidget? appBar;
  final Widget? floatingActionButton;

  @override
  Widget build(BuildContext context) {
    final content = LayoutBuilder(
      builder: (context, constraints) {
        final isWide = constraints.maxWidth >= AyaBreakpoints.splitDetailMin;
        final resolvedPadding = padding ?? EdgeInsets.all(isWide ? 24.0 : 16.0);
        final header = _buildHeader(context, isWide);

        if (!scrollable) {
          final inner = Padding(
            padding: resolvedPadding,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                if (header != null) ...[header, const SizedBox(height: 16)],
                Expanded(child: body),
              ],
            ),
          );
          final nonScrollBody =
              maxWidth == null
                  ? inner
                  : Align(
                    alignment: Alignment.topCenter,
                    child: ConstrainedBox(
                      constraints: BoxConstraints(maxWidth: maxWidth!),
                      child: inner,
                    ),
                  );
          if (onRefresh == null) return nonScrollBody;
          return RefreshIndicator(onRefresh: onRefresh!, child: nonScrollBody);
        }

        final scrollInner = Padding(
          padding: resolvedPadding,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              if (header != null) ...[header, const SizedBox(height: 16)],
              body,
            ],
          ),
        );
        final scrollView = SingleChildScrollView(
          physics:
              onRefresh != null ? const AlwaysScrollableScrollPhysics() : null,
          child:
              maxWidth == null
                  ? scrollInner
                  : Align(
                    alignment: Alignment.topCenter,
                    child: ConstrainedBox(
                      constraints: BoxConstraints(maxWidth: maxWidth!),
                      child: scrollInner,
                    ),
                  ),
        );

        if (onRefresh == null) return scrollView;
        return RefreshIndicator(onRefresh: onRefresh!, child: scrollView);
      },
    );

    if (appBar != null || floatingActionButton != null) {
      return Scaffold(
        appBar: appBar,
        floatingActionButton: floatingActionButton,
        body: content,
      );
    }

    return content;
  }

  Widget? _buildHeader(BuildContext context, bool isWide) {
    final hasTitle = title != null && title!.isNotEmpty;
    final hasSubtitle = subtitle != null && subtitle!.isNotEmpty;
    if (!hasTitle && !hasSubtitle && actions.isEmpty && headerLeading == null) {
      return null;
    }

    final theme = Theme.of(context);
    final titleBlock = Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      mainAxisSize: MainAxisSize.min,
      children: [
        if (hasTitle)
          Semantics(
            header: true,
            child: Text(
              title!,
              style: (isWide
                      ? theme.textTheme.headlineSmall
                      : theme.textTheme.titleLarge)
                  ?.copyWith(
                    fontWeight: FontWeight.w700,
                    color: theme.colorScheme.onSurface,
                  ),
            ),
          ),
        if (hasSubtitle) ...[
          const SizedBox(height: 4),
          Text(
            subtitle!,
            style: theme.textTheme.bodyMedium?.copyWith(
              color: theme.colorScheme.onSurfaceVariant,
            ),
          ),
        ],
      ],
    );

    final leadingAndTitle = Row(
      crossAxisAlignment: CrossAxisAlignment.center,
      mainAxisSize: MainAxisSize.min,
      children: [
        if (headerLeading != null) ...[
          headerLeading!,
          const SizedBox(width: 12),
        ],
        Expanded(child: titleBlock),
      ],
    );

    if (actions.isEmpty) return leadingAndTitle;

    if (!isWide) {
      return Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          leadingAndTitle,
          const SizedBox(height: 12),
          Wrap(spacing: 8, runSpacing: 8, children: actions),
        ],
      );
    }

    return Row(
      crossAxisAlignment: CrossAxisAlignment.center,
      children: [
        Expanded(child: leadingAndTitle),
        const SizedBox(width: 16),
        Wrap(spacing: 8, runSpacing: 8, children: actions),
      ],
    );
  }
}
