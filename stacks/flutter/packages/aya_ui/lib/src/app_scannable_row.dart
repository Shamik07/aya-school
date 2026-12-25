import 'package:flutter/material.dart';

import 'app_breakpoints.dart';
import 'app_theme.dart';

/// WhatsApp-style flat 3-slot scannable row (`DESIGN.md` §2.2).
///
/// Strictly limits density to:
/// 1. Leading visual (40px avatar/tinted icon well)
/// 2. Title + 1 combined meta/status line
/// 3. Trailing timestamp *or* status tag
class AyaScannableRow extends StatefulWidget {
  const AyaScannableRow({
    required this.title,
    this.subtitle,
    this.trailing,
    this.leading,
    this.unread = false,
    this.selected = false,
    this.showDivider = false,
    this.minHeight = AyaBreakpoints.mobileRowMinHeight,
    this.padding,
    this.hoverActions = const <Widget>[],
    this.onTap,
    this.onLongPress,
    super.key,
  });

  final String title;
  final String? subtitle;
  final Widget? trailing;
  final Widget? leading;
  final bool unread;
  final bool selected;
  final bool showDivider;
  final double minHeight;
  final EdgeInsetsGeometry? padding;
  final List<Widget> hoverActions;
  final VoidCallback? onTap;
  final VoidCallback? onLongPress;

  @override
  State<AyaScannableRow> createState() => _AyaScannableRowState();
}

class _AyaScannableRowState extends State<AyaScannableRow> {
  bool _hovered = false;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final bgColor =
        widget.selected
            ? scheme.primaryContainer.withValues(alpha: 0.48)
            : (_hovered ? surfaces.hoverFill : Colors.transparent);

    final rowContent = MouseRegion(
      onEnter: (_) => setState(() => _hovered = true),
      onExit: (_) => setState(() => _hovered = false),
      child: Material(
        color: bgColor,
        child: InkWell(
          onTap: widget.onTap,
          onLongPress: widget.onLongPress,
          child: ConstrainedBox(
            constraints: BoxConstraints(minHeight: widget.minHeight),
            child: Padding(
              padding:
                  widget.padding ??
                  const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
              child: Row(
                children: [
                  if (widget.leading != null) ...[
                    Stack(
                      clipBehavior: Clip.none,
                      children: [
                        ConstrainedBox(
                          constraints: const BoxConstraints(
                            minWidth: AyaBreakpoints.mobileLeadingWellSize,
                            minHeight: AyaBreakpoints.mobileLeadingWellSize,
                          ),
                          child: Center(child: widget.leading!),
                        ),
                        if (widget.unread)
                          Positioned(
                            right: -2,
                            top: -2,
                            child: Container(
                              width: 10,
                              height: 10,
                              decoration: BoxDecoration(
                                color: scheme.primary,
                                shape: BoxShape.circle,
                                border: Border.all(
                                  color: scheme.surface,
                                  width: 1.5,
                                ),
                              ),
                            ),
                          ),
                      ],
                    ),
                    const SizedBox(width: 12),
                  ] else if (widget.unread) ...[
                    Container(
                      width: 8,
                      height: 8,
                      decoration: BoxDecoration(
                        color: scheme.primary,
                        shape: BoxShape.circle,
                      ),
                    ),
                    const SizedBox(width: 10),
                  ],
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Text(
                          widget.title,
                          style: theme.textTheme.titleSmall?.copyWith(
                            color: scheme.onSurface,
                            fontWeight:
                                widget.unread
                                    ? FontWeight.w700
                                    : FontWeight.w600,
                          ),
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                        ),
                        if (widget.subtitle != null &&
                            widget.subtitle!.isNotEmpty) ...[
                          const SizedBox(height: 2),
                          Text(
                            widget.subtitle!,
                            style: AppTheme.dataTextStyle(
                              theme.textTheme.bodySmall?.copyWith(
                                color: scheme.onSurfaceVariant,
                              ),
                            ),
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                          ),
                        ],
                      ],
                    ),
                  ),
                  const SizedBox(width: 12),
                  if (_hovered && widget.hoverActions.isNotEmpty)
                    Row(
                      mainAxisSize: MainAxisSize.min,
                      children: widget.hoverActions,
                    )
                  else if (widget.trailing != null)
                    widget.trailing!,
                ],
              ),
            ),
          ),
        ),
      ),
    );

    if (!widget.showDivider) return rowContent;

    return DecoratedBox(
      decoration: BoxDecoration(
        border: Border(bottom: BorderSide(color: surfaces.cardBorder)),
      ),
      child: rowContent,
    );
  }
}
