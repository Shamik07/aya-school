import 'package:flutter/material.dart';

import 'app_role_avatar.dart';
import 'app_status_badge.dart';

/// Immutable multi-option poll row inside [AppPollCard] (`S4.3` `Discuss` &
/// `ReviewDiscuss` parity).
@immutable
class AppPollOptionItem {
  const AppPollOptionItem({
    required this.id,
    required this.label,
    required this.voteCount,
    required this.percentage,
  });

  final String id;
  final String label;
  final int voteCount;

  /// Vote share percentage in `0..100`.
  final double percentage;
}

/// Material 3 multi-option forum discussion and poll card with `ReviewDiscuss`
/// moderation actions (`S4.3`).
class AppPollCard extends StatelessWidget {
  const AppPollCard({
    required this.questionTitle,
    required this.options,
    this.categoryLabel,
    this.authorLabel,
    this.authorRoleKey,
    this.dateLabel,
    this.body,
    this.selectedOptionId,
    this.onVote,
    this.totalVotes,
    this.totalVotesLabel,
    this.isFavorite = false,
    this.onToggleFavorite,
    this.commentCount = 0,
    this.onOpenComments,
    this.isFlagged = false,
    this.flagReasonLabel,
    this.onFlag,
    this.showModerationActions = false,
    this.onApproveModeration,
    this.onHideModeration,
    super.key,
  });

  /// Primary discussion poll question heading.
  final String questionTitle;

  /// Selectable poll choices with vote counts and percentages.
  final List<AppPollOptionItem> options;

  /// Optional topic/category badge (for example, `'Academics'` or `'Campus Life'`).
  final String? categoryLabel;

  /// Optional author display name and role.
  final String? authorLabel;

  /// Optional role key rendered as an [AppRoleChip] beside [authorLabel].
  final String? authorRoleKey;

  /// Optional relative or formatted date label.
  final String? dateLabel;

  /// Optional supporting body context below [questionTitle].
  final String? body;

  /// Currently selected option ID for the signed-in user, if voted.
  final String? selectedOptionId;

  /// Fired with `option.id` when the user taps an option row to vote.
  final ValueChanged<String>? onVote;

  /// Explicit total vote count override (defaults to sum of `options.voteCount`).
  final int? totalVotes;

  /// Optional formatted total votes caption override.
  final String? totalVotesLabel;

  /// Whether this discussion poll is saved/bookmarked by the user.
  final bool isFavorite;

  /// Callback fired when the favorite/bookmark toggle is pressed.
  final ValueChanged<bool>? onToggleFavorite;

  /// Count of replies in the contextual discussion thread.
  final int commentCount;

  /// Callback fired to open the `discuss` [AppContextThreadPanel].
  final VoidCallback? onOpenComments;

  /// Whether this post has been reported/flagged.
  final bool isFlagged;

  /// Optional moderation report summary shown when [showModerationActions] is `true`.
  final String? flagReasonLabel;

  /// Callback fired when a member reports/flags this discussion post.
  final VoidCallback? onFlag;

  /// Exposes Moderator `Approve & Keep` and `Hide Flagged Post` controls
  /// (`ReviewDiscuss` queue parity).
  final bool showModerationActions;

  /// Moderator callback to clear flags and retain the post.
  final VoidCallback? onApproveModeration;

  /// Moderator callback to hide/remove a flagged post.
  final VoidCallback? onHideModeration;

  int get resolvedTotalVotes =>
      totalVotes ??
      options.fold<int>(0, (sum, option) => sum + option.voteCount);

  String get resolvedTotalVotesLabel {
    if (totalVotesLabel != null && totalVotesLabel!.trim().isNotEmpty) {
      return totalVotesLabel!.trim();
    }
    final count = resolvedTotalVotes;
    return '$count ${count == 1 ? 'vote' : 'votes'}';
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final hasCategory =
        categoryLabel != null && categoryLabel!.trim().isNotEmpty;
    final hasAuthor = authorLabel != null && authorLabel!.trim().isNotEmpty;
    final hasAuthorRole =
        authorRoleKey != null && authorRoleKey!.trim().isNotEmpty;
    final hasDate = dateLabel != null && dateLabel!.trim().isNotEmpty;
    final hasBody = body != null && body!.trim().isNotEmpty;

    final metaParts = <String>[
      if (hasAuthor) authorLabel!.trim(),
      if (hasDate) dateLabel!.trim(),
    ];

    return Card(
      clipBehavior: Clip.antiAlias,
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          mainAxisSize: MainAxisSize.min,
          children: [
            if (hasCategory ||
                isFlagged ||
                metaParts.isNotEmpty ||
                hasAuthorRole) ...[
              Wrap(
                spacing: 8,
                runSpacing: 8,
                crossAxisAlignment: WrapCrossAlignment.center,
                children: [
                  if (hasCategory)
                    AppStatusBadge(
                      label: categoryLabel!.trim(),
                      tone: AppStatusTone.primary,
                      icon: Icons.poll_outlined,
                    ),
                  if (isFlagged)
                    const AppStatusBadge(
                      label: 'Flagged',
                      tone: AppStatusTone.error,
                      icon: Icons.flag_outlined,
                    ),
                  if (hasAuthor)
                    Text(
                      authorLabel!.trim(),
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: theme.textTheme.labelMedium?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                  if (hasAuthorRole) AppRoleChip(roleKey: authorRoleKey),
                  if (hasDate)
                    Text(
                      hasAuthor ? '· ${dateLabel!.trim()}' : dateLabel!.trim(),
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: theme.textTheme.labelMedium?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                ],
              ),
              const SizedBox(height: 12),
            ],
            Text(
              questionTitle,
              style: theme.textTheme.titleMedium?.copyWith(
                fontWeight: FontWeight.w700,
                color: scheme.onSurface,
              ),
            ),
            if (hasBody) ...[
              const SizedBox(height: 8),
              Text(
                body!.trim(),
                style: theme.textTheme.bodyMedium?.copyWith(
                  color: scheme.onSurfaceVariant,
                  height: 1.4,
                ),
              ),
            ],
            if (options.isNotEmpty) ...[
              const SizedBox(height: 16),
              for (var i = 0; i < options.length; i++) ...[
                if (i > 0) const SizedBox(height: 8),
                _PollOptionRow(
                  option: options[i],
                  isSelected: selectedOptionId == options[i].id,
                  onTap: onVote == null ? null : () => onVote!(options[i].id),
                ),
              ],
            ],
            const SizedBox(height: 16),
            const Divider(height: 1),
            const SizedBox(height: 8),
            _buildFooterStrip(theme, scheme),
            if (showModerationActions) ...[
              const SizedBox(height: 12),
              _buildModerationBar(theme, scheme),
            ],
          ],
        ),
      ),
    );
  }

  Widget _buildFooterStrip(ThemeData theme, ColorScheme scheme) => Wrap(
    alignment: WrapAlignment.spaceBetween,
    crossAxisAlignment: WrapCrossAlignment.center,
    spacing: 8,
    runSpacing: 8,
    children: [
      Text(
        resolvedTotalVotesLabel,
        style: theme.textTheme.labelLarge?.copyWith(
          color: scheme.onSurfaceVariant,
          fontWeight: FontWeight.w600,
          fontFeatures: const <FontFeature>[FontFeature.tabularFigures()],
        ),
      ),
      Wrap(
        spacing: 4,
        runSpacing: 4,
        crossAxisAlignment: WrapCrossAlignment.center,
        children: [
          TextButton.icon(
            key: const ValueKey<String>('aya_poll_comments_button'),
            onPressed: onOpenComments,
            icon: const Icon(Icons.chat_bubble_outline_rounded, size: 18),
            label: Text('$commentCount'),
          ),
          IconButton(
            key: const ValueKey<String>('aya_poll_favorite_button'),
            tooltip: isFavorite ? 'Remove favorite' : 'Save poll',
            onPressed:
                onToggleFavorite == null
                    ? null
                    : () => onToggleFavorite!(!isFavorite),
            icon: Icon(
              isFavorite
                  ? Icons.bookmark_rounded
                  : Icons.bookmark_border_rounded,
              color: isFavorite ? scheme.primary : scheme.onSurfaceVariant,
            ),
          ),
          IconButton(
            key: const ValueKey<String>('aya_poll_flag_button'),
            tooltip: 'Report post',
            onPressed: onFlag,
            icon: Icon(
              isFlagged ? Icons.flag_rounded : Icons.outlined_flag_rounded,
              color: isFlagged ? scheme.error : scheme.onSurfaceVariant,
            ),
          ),
        ],
      ),
    ],
  );

  Widget _buildModerationBar(ThemeData theme, ColorScheme scheme) {
    final hasReason =
        flagReasonLabel != null && flagReasonLabel!.trim().isNotEmpty;

    return DecoratedBox(
      key: const ValueKey<String>('aya_poll_moderation_bar'),
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: scheme.outlineVariant),
      ),
      child: Padding(
        padding: const EdgeInsets.all(12),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          mainAxisSize: MainAxisSize.min,
          children: [
            Row(
              children: [
                Icon(
                  Icons.admin_panel_settings_outlined,
                  size: 18,
                  color: scheme.onSurfaceVariant,
                ),
                const SizedBox(width: 8),
                Expanded(
                  child: Text(
                    hasReason
                        ? 'Moderation Queue · ${flagReasonLabel!.trim()}'
                        : 'Moderation Queue · Review flagged discussion',
                    maxLines: 2,
                    overflow: TextOverflow.ellipsis,
                    style: theme.textTheme.labelMedium?.copyWith(
                      color: scheme.onSurface,
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 12),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                FilledButton.tonalIcon(
                  key: const ValueKey<String>('aya_poll_approve_button'),
                  onPressed: onApproveModeration,
                  icon: const Icon(
                    Icons.check_circle_outline_rounded,
                    size: 18,
                  ),
                  label: const Text('Approve & Keep'),
                ),
                OutlinedButton.icon(
                  key: const ValueKey<String>('aya_poll_hide_button'),
                  onPressed: onHideModeration,
                  style: OutlinedButton.styleFrom(
                    foregroundColor: scheme.error,
                    side: BorderSide(color: scheme.error),
                  ),
                  icon: const Icon(Icons.visibility_off_outlined, size: 18),
                  label: const Text('Hide Flagged Post'),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

class _PollOptionRow extends StatelessWidget {
  const _PollOptionRow({
    required this.option,
    required this.isSelected,
    required this.onTap,
  });

  final AppPollOptionItem option;
  final bool isSelected;
  final VoidCallback? onTap;

  String get _formattedPercentage {
    final clamped = option.percentage.clamp(0.0, 100.0);
    final rounded = clamped.roundToDouble();
    if ((clamped - rounded).abs() < 0.05) {
      return '${clamped.round()}%';
    }
    return '${clamped.toStringAsFixed(1)}%';
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final fraction = (option.percentage / 100.0).clamp(0.0, 1.0);
    final borderRadius = BorderRadius.circular(12);

    final trackBg =
        theme.brightness == Brightness.light
            ? scheme.surfaceContainerLowest
            : scheme.surfaceContainerLow;
    final fillBarColor =
        isSelected ? scheme.primaryContainer : scheme.surfaceContainerHighest;
    final borderColor = isSelected ? scheme.primary : scheme.outlineVariant;

    return Semantics(
      button: onTap != null,
      selected: isSelected,
      label:
          '${option.label}, $_formattedPercentage, ${option.voteCount} votes',
      child: Material(
        color: trackBg,
        shape: RoundedRectangleBorder(
          borderRadius: borderRadius,
          side: BorderSide(color: borderColor, width: isSelected ? 1.5 : 1.0),
        ),
        clipBehavior: Clip.antiAlias,
        child: InkWell(
          key: ValueKey<String>('aya_poll_option_${option.id}'),
          borderRadius: borderRadius,
          onTap: onTap,
          child: ConstrainedBox(
            constraints: const BoxConstraints(minHeight: 48),
            child: Stack(
              alignment: Alignment.centerLeft,
              children: [
                Positioned.fill(
                  child: LayoutBuilder(
                    builder:
                        (context, _) => TweenAnimationBuilder<double>(
                          tween: Tween<double>(begin: fraction, end: fraction),
                          duration: const Duration(milliseconds: 180),
                          curve: Curves.easeOutCubic,
                          builder:
                              (context, animatedFraction, _) => Align(
                                alignment: Alignment.centerLeft,
                                child: FractionallySizedBox(
                                  key: ValueKey<String>(
                                    'aya_poll_fill_${option.id}',
                                  ),
                                  widthFactor: animatedFraction,
                                  heightFactor: 1.0,
                                  child: ColoredBox(color: fillBarColor),
                                ),
                              ),
                        ),
                  ),
                ),
                Padding(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 12,
                    vertical: 12,
                  ),
                  child: Row(
                    children: [
                      Icon(
                        isSelected
                            ? Icons.check_circle_rounded
                            : Icons.radio_button_unchecked_rounded,
                        key:
                            isSelected
                                ? ValueKey<String>(
                                  'aya_poll_selected_${option.id}',
                                )
                                : null,
                        size: 20,
                        color:
                            isSelected
                                ? scheme.primary
                                : scheme.onSurfaceVariant,
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: Text(
                          option.label,
                          style: theme.textTheme.bodyMedium?.copyWith(
                            color: scheme.onSurface,
                            fontWeight:
                                isSelected ? FontWeight.w700 : FontWeight.w500,
                          ),
                        ),
                      ),
                      const SizedBox(width: 12),
                      Text(
                        '${option.voteCount} · $_formattedPercentage',
                        style: theme.textTheme.labelMedium?.copyWith(
                          color: scheme.onSurface,
                          fontWeight: FontWeight.w700,
                          fontFeatures: const <FontFeature>[
                            FontFeature.tabularFigures(),
                          ],
                        ),
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
