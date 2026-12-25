import 'dart:async' show unawaited;
import 'dart:math' as math;

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import 'app_states.dart';
import 'app_status_badge.dart';

/// Immutable editorial page model for [AppFlipNewspaperReader] (`S4.3`).
@immutable
class AppNewspaperPageData {
  const AppNewspaperPageData({
    required this.pageNumber,
    required this.headline,
    required this.body,
    this.kicker,
    this.authorByline,
    this.mediaPreview,
  });

  final int pageNumber;
  final String headline;
  final String body;
  final String? kicker;
  final String? authorByline;
  final Widget? mediaPreview;
}

/// Editorial Material 3 3D perspective flip-newspaper and magazine reader
/// replacing legacy `FlipViewPager` for `Campus Buzz` / `School News` (`S4.3`).
class AppFlipNewspaperReader extends StatefulWidget {
  const AppFlipNewspaperReader({
    required this.editionTitle,
    required this.pages,
    this.issueSubtitle,
    this.initialPageIndex = 0,
    this.currentPageIndex,
    this.onPageChanged,
    this.isLiked = false,
    this.likeCount = 0,
    this.onToggleLike,
    this.isFavorite = false,
    this.onToggleFavorite,
    this.statusLabel = 'Published',
    this.statusTone = AppStatusTone.primary,
    this.flipDuration = const Duration(milliseconds: 240),
    this.focusNode,
    this.autofocus = false,
    super.key,
  }) : assert(initialPageIndex >= 0);

  /// Masthead nameplate (for example, `'CAMPUS BUZZ'` or `'SCHOOL CHRONICLE'`).
  final String editionTitle;

  /// Ordered editorial pages in this issue.
  final List<AppNewspaperPageData> pages;

  /// Optional issue number or publication date subtitle.
  final String? issueSubtitle;

  /// Zero-based starting page index when uncontrolled.
  final int initialPageIndex;

  /// Optional controlled zero-based page index.
  final int? currentPageIndex;

  /// Fired with the new zero-based page index whenever the reader flips pages.
  final ValueChanged<int>? onPageChanged;

  /// Whether the reader has liked/applauded this edition.
  final bool isLiked;

  /// Total heart/like counter shown in the masthead action bar.
  final int likeCount;

  /// Callback fired when the masthead heart counter button is tapped.
  final ValueChanged<bool>? onToggleLike;

  /// Whether this edition is bookmarked/saved in favorites.
  final bool isFavorite;

  /// Callback fired when the masthead bookmark button is tapped.
  final ValueChanged<bool>? onToggleFavorite;

  /// Editorial moderation status badge label (for example, `'Published'` or
  /// `'Pending Moderation'`).
  final String? statusLabel;

  /// Semantic tone for [statusLabel].
  final AppStatusTone statusTone;

  /// Duration of the 3D Y-axis perspective page turn (`240ms` default).
  final Duration flipDuration;

  /// Optional keyboard focus node for Left/Right arrow page navigation.
  final FocusNode? focusNode;

  /// Whether the reader claims initial keyboard focus.
  final bool autofocus;

  @override
  State<AppFlipNewspaperReader> createState() => _AppFlipNewspaperReaderState();
}

class _AppFlipNewspaperReaderState extends State<AppFlipNewspaperReader>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;
  late final CurvedAnimation _curvedAnimation;
  late int _activeIndex;
  late int _outgoingIndex;
  int _turnDirection = 1;

  int _clampIndex(int rawIndex) {
    if (widget.pages.isEmpty) return 0;
    return rawIndex.clamp(0, widget.pages.length - 1);
  }

  int get _effectiveIndex =>
      _clampIndex(widget.currentPageIndex ?? _activeIndex);

  bool get _canGoPrevious => widget.pages.isNotEmpty && _effectiveIndex > 0;

  bool get _canGoNext =>
      widget.pages.isNotEmpty && _effectiveIndex < widget.pages.length - 1;

  @override
  void initState() {
    super.initState();
    _activeIndex = _clampIndex(
      widget.currentPageIndex ?? widget.initialPageIndex,
    );
    _outgoingIndex = _activeIndex;
    _controller = AnimationController(
      vsync: this,
      duration: widget.flipDuration,
      value: 1.0,
    );
    _curvedAnimation = CurvedAnimation(
      parent: _controller,
      curve: Curves.easeInOutCubic,
    );
  }

  @override
  void didUpdateWidget(covariant AppFlipNewspaperReader oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.flipDuration != widget.flipDuration) {
      _controller.duration = widget.flipDuration;
    }
    if (widget.pages.length != oldWidget.pages.length) {
      _activeIndex = _clampIndex(_activeIndex);
      _outgoingIndex = _clampIndex(_outgoingIndex);
    }
    if (widget.currentPageIndex != null) {
      final target = _clampIndex(widget.currentPageIndex!);
      if (target != _activeIndex) {
        _startFlipTo(target, notifyCallback: false);
      }
    }
  }

  @override
  void dispose() {
    _curvedAnimation.dispose();
    _controller.dispose();
    super.dispose();
  }

  int get _currentlyVisibleIndex {
    if (!_controller.isAnimating) return _activeIndex;
    return _curvedAnimation.value <= 0.5 ? _outgoingIndex : _activeIndex;
  }

  void _startFlipTo(int targetIndex, {required bool notifyCallback}) {
    final clamped = _clampIndex(targetIndex);
    final current = _effectiveIndex;
    if (clamped == current && !_controller.isAnimating) return;

    setState(() {
      _outgoingIndex = _clampIndex(_currentlyVisibleIndex);
      _turnDirection = clamped >= current ? 1 : -1;
      _activeIndex = clamped;
    });
    unawaited(_controller.forward(from: 0.0));
    if (notifyCallback) {
      widget.onPageChanged?.call(clamped);
    }
  }

  void _goToPreviousPage() {
    if (!_canGoPrevious) return;
    _startFlipTo(
      _effectiveIndex - 1,
      notifyCallback: widget.currentPageIndex == null,
    );
    if (widget.currentPageIndex != null) {
      widget.onPageChanged?.call(_effectiveIndex - 1);
    }
  }

  void _goToNextPage() {
    if (!_canGoNext) return;
    _startFlipTo(
      _effectiveIndex + 1,
      notifyCallback: widget.currentPageIndex == null,
    );
    if (widget.currentPageIndex != null) {
      widget.onPageChanged?.call(_effectiveIndex + 1);
    }
  }

  KeyEventResult _handleKeyEvent(FocusNode node, KeyEvent event) {
    if (event is! KeyDownEvent) return KeyEventResult.ignored;
    if (event.logicalKey == LogicalKeyboardKey.arrowLeft) {
      if (_canGoPrevious) {
        _goToPreviousPage();
        return KeyEventResult.handled;
      }
    } else if (event.logicalKey == LogicalKeyboardKey.arrowRight) {
      if (_canGoNext) {
        _goToNextPage();
        return KeyEventResult.handled;
      }
    }
    return KeyEventResult.ignored;
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final totalPages = widget.pages.length;
    final pageIndicatorLabel =
        totalPages == 0
            ? 'Page 0 of 0'
            : 'Page ${_effectiveIndex + 1} of $totalPages';

    return Focus(
      focusNode: widget.focusNode,
      autofocus: widget.autofocus,
      onKeyEvent: _handleKeyEvent,
      child: Card(
        clipBehavior: Clip.antiAlias,
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            mainAxisSize: MainAxisSize.min,
            children: [
              _buildMasthead(theme, scheme, pageIndicatorLabel),
              const SizedBox(height: 12),
              Divider(height: 1, thickness: 1.5, color: scheme.onSurface),
              const SizedBox(height: 16),
              if (widget.pages.isEmpty)
                const AppEmptyState(
                  icon: Icons.newspaper_outlined,
                  title: 'No pages in this edition',
                  message:
                      'Published Campus Buzz articles will appear in this issue.',
                )
              else
                _buildAnimatedPageSheet(theme, scheme),
              const SizedBox(height: 16),
              const Divider(height: 1),
              const SizedBox(height: 12),
              _buildNavigationFooter(theme, scheme, pageIndicatorLabel),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildMasthead(
    ThemeData theme,
    ColorScheme scheme,
    String pageIndicatorLabel,
  ) {
    final hasSubtitle =
        widget.issueSubtitle != null && widget.issueSubtitle!.trim().isNotEmpty;
    final hasStatus =
        widget.statusLabel != null && widget.statusLabel!.trim().isNotEmpty;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      mainAxisSize: MainAxisSize.min,
      children: [
        Wrap(
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: 8,
          runSpacing: 8,
          children: [
            Wrap(
              spacing: 8,
              runSpacing: 8,
              crossAxisAlignment: WrapCrossAlignment.center,
              children: [
                if (hasStatus)
                  AppStatusBadge(
                    label: widget.statusLabel!.trim(),
                    tone: widget.statusTone,
                    icon: Icons.newspaper_outlined,
                  ),
                AppStatusBadge(
                  label: pageIndicatorLabel,
                  tone: AppStatusTone.neutral,
                  icon: Icons.menu_book_outlined,
                ),
              ],
            ),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              crossAxisAlignment: WrapCrossAlignment.center,
              children: [
                _LikeCounterButton(
                  isLiked: widget.isLiked,
                  likeCount: widget.likeCount,
                  onPressed:
                      widget.onToggleLike == null
                          ? null
                          : () => widget.onToggleLike!(!widget.isLiked),
                ),
                IconButton(
                  key: const ValueKey<String>('aya_newspaper_favorite_button'),
                  tooltip:
                      widget.isFavorite
                          ? 'Remove bookmark'
                          : 'Bookmark edition',
                  onPressed:
                      widget.onToggleFavorite == null
                          ? null
                          : () => widget.onToggleFavorite!(!widget.isFavorite),
                  icon: Icon(
                    widget.isFavorite
                        ? Icons.bookmark_rounded
                        : Icons.bookmark_border_rounded,
                    color:
                        widget.isFavorite
                            ? scheme.primary
                            : scheme.onSurfaceVariant,
                  ),
                ),
              ],
            ),
          ],
        ),
        const SizedBox(height: 12),
        Text(
          widget.editionTitle,
          maxLines: 2,
          overflow: TextOverflow.ellipsis,
          style: theme.textTheme.headlineSmall?.copyWith(
            fontWeight: FontWeight.w800,
            letterSpacing: 1.1,
            color: scheme.onSurface,
          ),
        ),
        if (hasSubtitle) ...[
          const SizedBox(height: 4),
          Text(
            widget.issueSubtitle!.trim(),
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: theme.textTheme.labelLarge?.copyWith(
              color: scheme.onSurfaceVariant,
            ),
          ),
        ],
      ],
    );
  }

  Widget _buildAnimatedPageSheet(ThemeData theme, ColorScheme scheme) =>
      AnimatedBuilder(
        animation: _curvedAnimation,
        builder: (context, _) {
          final progress = _curvedAnimation.value;
          final showingOutgoing = _controller.isAnimating && progress <= 0.5;
          final displayIdx = _clampIndex(
            showingOutgoing ? _outgoingIndex : _activeIndex,
          );
          final page = widget.pages[displayIdx];

          final rawAngle =
              !_controller.isAnimating
                  ? 0.0
                  : showingOutgoing
                  ? (_turnDirection * progress * math.pi)
                  : (_turnDirection * (progress - 1.0) * math.pi);

          final matrix =
              Matrix4.identity()
                ..setEntry(3, 2, 0.001)
                ..rotateY(rawAngle);

          return Transform(
            alignment: Alignment.center,
            transform: matrix,
            child: DecoratedBox(
              key: ValueKey<String>('aya_newspaper_page_${page.pageNumber}'),
              decoration: BoxDecoration(
                color:
                    theme.brightness == Brightness.light
                        ? scheme.surfaceContainerLowest
                        : scheme.surfaceContainerLow,
                borderRadius: BorderRadius.circular(16),
                border: Border.all(color: scheme.outlineVariant),
              ),
              child: Padding(
                padding: const EdgeInsets.all(20),
                child: _NewspaperArticleSheet(page: page),
              ),
            ),
          );
        },
      );

  Widget _buildNavigationFooter(
    ThemeData theme,
    ColorScheme scheme,
    String pageIndicatorLabel,
  ) => Wrap(
    alignment: WrapAlignment.spaceBetween,
    crossAxisAlignment: WrapCrossAlignment.center,
    spacing: 8,
    runSpacing: 8,
    children: [
      OutlinedButton.icon(
        key: const ValueKey<String>('aya_newspaper_prev_button'),
        onPressed: _canGoPrevious ? _goToPreviousPage : null,
        icon: const Icon(Icons.chevron_left_rounded, size: 20),
        label: const Text('Previous Page'),
      ),
      Text(
        pageIndicatorLabel,
        style: theme.textTheme.labelMedium?.copyWith(
          color: scheme.onSurfaceVariant,
          fontWeight: FontWeight.w600,
          fontFeatures: const <FontFeature>[FontFeature.tabularFigures()],
        ),
      ),
      FilledButton.tonalIcon(
        key: const ValueKey<String>('aya_newspaper_next_button'),
        onPressed: _canGoNext ? _goToNextPage : null,
        iconAlignment: IconAlignment.end,
        icon: const Icon(Icons.chevron_right_rounded, size: 20),
        label: const Text('Next Page'),
      ),
    ],
  );
}

class _LikeCounterButton extends StatelessWidget {
  const _LikeCounterButton({
    required this.isLiked,
    required this.likeCount,
    required this.onPressed,
  });

  final bool isLiked;
  final int likeCount;
  final VoidCallback? onPressed;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final bg = isLiked ? scheme.primaryContainer : scheme.surfaceContainerHigh;
    final fg = isLiked ? scheme.onPrimaryContainer : scheme.onSurfaceVariant;

    return Semantics(
      button: true,
      enabled: onPressed != null,
      label:
          isLiked ? 'Unlike edition ($likeCount)' : 'Like edition ($likeCount)',
      child: Material(
        color: bg,
        borderRadius: BorderRadius.circular(999),
        clipBehavior: Clip.antiAlias,
        child: InkWell(
          key: const ValueKey<String>('aya_newspaper_like_button'),
          borderRadius: BorderRadius.circular(999),
          onTap: onPressed,
          child: ConstrainedBox(
            constraints: const BoxConstraints(minHeight: 40, minWidth: 48),
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
              child: Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  Icon(
                    isLiked
                        ? Icons.favorite_rounded
                        : Icons.favorite_border_rounded,
                    size: 18,
                    color: fg,
                  ),
                  const SizedBox(width: 6),
                  Text(
                    '$likeCount',
                    style: theme.textTheme.labelLarge?.copyWith(
                      color: fg,
                      fontWeight: FontWeight.w700,
                      fontFeatures: const <FontFeature>[
                        FontFeature.tabularFigures(),
                      ],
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

class _NewspaperArticleSheet extends StatelessWidget {
  const _NewspaperArticleSheet({required this.page});

  final AppNewspaperPageData page;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final hasKicker = page.kicker != null && page.kicker!.trim().isNotEmpty;
    final hasByline =
        page.authorByline != null && page.authorByline!.trim().isNotEmpty;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      mainAxisSize: MainAxisSize.min,
      children: [
        Wrap(
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: 8,
          runSpacing: 4,
          children: [
            if (hasKicker)
              Text(
                page.kicker!.trim().toUpperCase(),
                style: theme.textTheme.labelMedium?.copyWith(
                  color: scheme.primary,
                  fontWeight: FontWeight.w800,
                  letterSpacing: 0.8,
                ),
              ),
            Text(
              'Folio #${page.pageNumber}',
              style: theme.textTheme.labelSmall?.copyWith(
                color: scheme.onSurfaceVariant,
                fontWeight: FontWeight.w600,
              ),
            ),
          ],
        ),
        const SizedBox(height: 8),
        Text(
          page.headline,
          style: theme.textTheme.titleLarge?.copyWith(
            fontWeight: FontWeight.w800,
            color: scheme.onSurface,
            height: 1.25,
          ),
        ),
        if (hasByline) ...[
          const SizedBox(height: 8),
          Text(
            page.authorByline!.trim(),
            style: theme.textTheme.labelMedium?.copyWith(
              color: scheme.onSurfaceVariant,
              fontWeight: FontWeight.w600,
            ),
          ),
        ],
        if (page.mediaPreview != null) ...[
          const SizedBox(height: 16),
          ClipRRect(
            borderRadius: BorderRadius.circular(12),
            child: page.mediaPreview!,
          ),
        ],
        const SizedBox(height: 16),
        Text(
          page.body,
          style: theme.textTheme.bodyLarge?.copyWith(
            color: scheme.onSurface,
            height: 1.55,
          ),
        ),
      ],
    );
  }
}
