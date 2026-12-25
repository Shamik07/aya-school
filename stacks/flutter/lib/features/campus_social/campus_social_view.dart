import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/dms/mock_dms_api.dart';
import '../../core/social_messaging/mock_social_messaging_api.dart';
import '../../core/social_messaging/social_messaging_api.dart';
import '../../core/social_messaging/social_messaging_models.dart';
import '../dms/dms_inline_preview.dart';
import '../dms/entity_document_vault.dart';
import 'campus_social_view_model.dart';

/// Stage 4 (`S4.2` & `S4.3`) 4-Domain Campus Life & Editorial Hub:
/// 1. `Clubs (5-Tab)`: About, Members, Events, Photo Gallery (`EntityDocumentVault`), Club Chat
/// 2. `Events (5-Tab + Itineraries)`: About, Attendees & RSVP, Itineraries, Photo Gallery, Event Chat
/// 3. `Discuss & Polls` + `ReviewDiscuss` Flagged Moderation (`AppPollCard`)
/// 4. `Campus Buzz & School News`: 3D `AppFlipNewspaperReader`, Student/Faculty Multi-Page Composer & Editorial Moderation
class CampusSocialView extends StatefulWidget {
  const CampusSocialView({
    required this.authApi,
    this.socialMessagingApi,
    this.dmsApi,
    this.filePicker,
    this.fileDownloader,
    this.initialDomain = CampusSocialDomain.clubs,
    this.diagnostics = const NoopDiagnostics(),
    this.embedded = false,
    super.key,
  });

  final AuthApi authApi;
  final SocialMessagingApi? socialMessagingApi;
  final DmsApi? dmsApi;
  final FilePickerAdapter? filePicker;
  final FileDownloadAdapter? fileDownloader;
  final CampusSocialDomain initialDomain;
  final Diagnostics diagnostics;
  final bool embedded;

  @override
  State<CampusSocialView> createState() => _CampusSocialViewState();
}

class _CampusSocialViewState extends State<CampusSocialView> {
  late final SocialMessagingApi _socialApi =
      widget.socialMessagingApi ??
      MockSocialMessagingApi(authApi: widget.authApi);
  late final DmsApi _dmsApi =
      widget.dmsApi ?? MockDmsApi(authApi: widget.authApi);
  late final FilePickerAdapter _filePicker =
      widget.filePicker ?? MemoryFilePickerAdapter();
  late final FileDownloadAdapter _fileDownloader =
      widget.fileDownloader ?? MemoryFileDownloadAdapter();

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<CampusSocialViewModel>.reactive(
      viewModelBuilder:
          () => CampusSocialViewModel(
            authApi: widget.authApi,
            socialMessagingApi: _socialApi,
            dmsApi: _dmsApi,
            filePicker: _filePicker,
            diagnostics: widget.diagnostics,
            initialDomain: widget.initialDomain,
          ),
      onViewModelReady: (model) {
        final width =
            WidgetsBinding
                .instance
                .platformDispatcher
                .views
                .firstOrNull
                ?.physicalSize
                .width ??
            1280;
        final dpr =
            WidgetsBinding
                .instance
                .platformDispatcher
                .views
                .firstOrNull
                ?.devicePixelRatio ??
            1.0;
        final logicalWidth = width / (dpr <= 0 ? 1.0 : dpr);
        unawaited(
          model.load(
            autoSelectOnWide:
                logicalWidth >= AppMasterDetailScaffold.splitBreakpoint,
          ),
        );
      },
      builder: (context, model, _) {
        final body = LayoutBuilder(
          builder: (context, constraints) {
            final isWide = constraints.maxWidth >= 720;
            final autoSelectOnWide =
                constraints.maxWidth >= AppMasterDetailScaffold.splitBreakpoint;
            final content = Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                _buildTopHeader(context, model, isWide: isWide),
                _buildDomainSwitcher(
                  context,
                  model,
                  autoSelectOnWide: autoSelectOnWide,
                ),
                if (model.errorMessage != null)
                  Padding(
                    padding: const EdgeInsets.fromLTRB(16, 8, 16, 0),
                    child: _buildErrorStrip(context, model.errorMessage!),
                  ),
                Expanded(child: _buildActiveDomainBody(context, model)),
              ],
            );

            if (!constraints.maxHeight.isFinite) {
              return SizedBox(height: 860, child: content);
            }
            return content;
          },
        );

        if (widget.embedded) return body;

        return Scaffold(
          appBar: AppBar(
            title: const Text('Campus Social & News Hub'),
            actions: [
              IconButton(
                tooltip: 'Refresh campus hub',
                onPressed: model.isBusy ? null : () => unawaited(model.load()),
                icon: const Icon(Icons.refresh),
              ),
            ],
          ),
          body: SafeArea(child: body),
        );
      },
    );
  }

  Widget _buildTopHeader(
    BuildContext context,
    CampusSocialViewModel model, {
    required bool isWide,
  }) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    final primaryAction = switch (model.activeDomain) {
      CampusSocialDomain.clubs =>
        model.canModerateSocial
            ? AppButton(
              key: const ValueKey<String>('new_club_btn'),
              label: 'New Club',
              icon: Icons.group_add_outlined,
              onPressed:
                  model.submitting
                      ? null
                      : () => unawaited(_openClubComposerSheet(context, model)),
            )
            : null,
      CampusSocialDomain.events =>
        model.canModerateSocial
            ? AppButton(
              key: const ValueKey<String>('new_event_btn'),
              label: 'New Event',
              icon: Icons.add_box_outlined,
              onPressed:
                  model.submitting
                      ? null
                      : () =>
                          unawaited(_openEventComposerSheet(context, model)),
            )
            : null,
      CampusSocialDomain.discuss =>
        !model.isGuest
            ? AppButton(
              key: const ValueKey<String>('new_discussion_poll_btn'),
              label: 'New Discussion / Poll',
              icon: Icons.poll_outlined,
              onPressed:
                  model.submitting
                      ? null
                      : () => unawaited(
                        _openDiscussionComposerSheet(context, model),
                      ),
            )
            : null,
      CampusSocialDomain.news =>
        !model.isGuest
            ? AppButton(
              key: const ValueKey<String>('write_news_article_btn'),
              label: 'Write Article',
              icon: Icons.edit_note_outlined,
              onPressed:
                  model.submitting
                      ? null
                      : () => unawaited(_openNewsComposerSheet(context, model)),
            )
            : null,
    };

    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.surface,
        border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
      ),
      child: Padding(
        padding: EdgeInsets.symmetric(
          horizontal: isWide ? 24 : 16,
          vertical: 12,
        ),
        child: Wrap(
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: 12,
          runSpacing: 12,
          children: [
            Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                Semantics(
                  header: true,
                  child: Text(
                    'Campus Life, Polls & Newspaper',
                    style: theme.textTheme.titleLarge?.copyWith(
                      fontWeight: FontWeight.w700,
                      color: scheme.onSurface,
                    ),
                  ),
                ),
                if (isWide) ...[
                  const SizedBox(height: 4),
                  Text(
                    'Explore student clubs, campus events, community polls, and the school magazine.',
                    style: theme.textTheme.bodyMedium?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                  ),
                ],
              ],
            ),
            if (primaryAction != null) primaryAction,
          ],
        ),
      ),
    );
  }

  Widget _buildDomainSwitcher(
    BuildContext context,
    CampusSocialViewModel model, {
    required bool autoSelectOnWide,
  }) {
    final scheme = Theme.of(context).colorScheme;
    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
      ),
      child: SingleChildScrollView(
        scrollDirection: Axis.horizontal,
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
        child: Row(
          children: [
            for (var i = 0; i < CampusSocialDomain.values.length; i++) ...[
              if (i > 0) const SizedBox(width: 8),
              ChoiceChip(
                key: ValueKey<String>(
                  'campus_social_domain_${CampusSocialDomain.values[i].name}',
                ),
                avatar: Icon(CampusSocialDomain.values[i].icon, size: 18),
                label: Text(CampusSocialDomain.values[i].label),
                selected: model.activeDomain == CampusSocialDomain.values[i],
                onSelected:
                    (_) => unawaited(
                      model.setDomain(
                        CampusSocialDomain.values[i],
                        autoSelectOnWide: autoSelectOnWide,
                      ),
                    ),
              ),
            ],
          ],
        ),
      ),
    );
  }

  Widget _buildActiveDomainBody(
    BuildContext context,
    CampusSocialViewModel model,
  ) {
    if (model.isBusy) {
      return const Padding(
        padding: EdgeInsets.all(24),
        child: AppSkeletonList(label: 'Loading campus life workspace'),
      );
    }

    return switch (model.activeDomain) {
      CampusSocialDomain.clubs => _buildClubsWorkspace(context, model),
      CampusSocialDomain.events => _buildEventsWorkspace(context, model),
      CampusSocialDomain.discuss => _buildDiscussWorkspace(context, model),
      CampusSocialDomain.news => _buildNewsWorkspace(context, model),
    };
  }

  // ===========================================================================
  // 1. Clubs (5-Tab) (`S4.2`)
  // ===========================================================================

  Widget _buildClubsWorkspace(
    BuildContext context,
    CampusSocialViewModel model,
  ) {
    final selected = model.selectedClub;
    return AppMasterDetailScaffold(
      masterWidth: 344,
      hasSelection: selected != null,
      onClearSelection: model.clearClubSelection,
      detailTitle: selected?.title,
      emptyDetailIcon: Icons.groups_2_outlined,
      emptyDetailTitle: 'Select a campus club',
      emptyDetailMessage:
          'Inspect club mission, members, linked events, DMS photo gallery, and lounge chat.',
      master: _buildClubsMasterList(context, model),
      detail:
          selected == null ? null : _buildClubDetail(context, model, selected),
    );
  }

  Widget _buildClubsMasterList(
    BuildContext context,
    CampusSocialViewModel model,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    if (model.clubs.isEmpty) {
      return const AppEmptyState(
        icon: Icons.groups_2_outlined,
        title: 'No clubs registered yet',
        message: 'Faculty advisors can launch the first student club above.',
      );
    }

    return ListView.separated(
      padding: const EdgeInsets.all(12),
      itemCount: model.clubs.length,
      separatorBuilder: (_, _) => const SizedBox(height: 8),
      itemBuilder: (context, idx) {
        final club = model.clubs[idx];
        final isSelected = model.selectedClub?.clubId == club.clubId;
        return Card(
          key: ValueKey<String>('club_tile_${club.clubId}'),
          color:
              isSelected
                  ? scheme.secondaryContainer
                  : scheme.surfaceContainerLow,
          clipBehavior: Clip.antiAlias,
          child: InkWell(
            onTap: () => unawaited(model.selectClub(club.clubId)),
            child: Padding(
              padding: const EdgeInsets.all(12),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Wrap(
                    spacing: 8,
                    runSpacing: 4,
                    children: [
                      AppStatusBadge(
                        label: club.category.toUpperCase(),
                        tone: AppStatusTone.primary,
                      ),
                      AppStatusBadge(
                        label: '${club.numberOfMembers} members',
                        icon: Icons.people_outline,
                      ),
                      if (club.isMember)
                        const AppStatusBadge(
                          label: 'Joined',
                          tone: AppStatusTone.primary,
                          icon: Icons.check_circle_outline,
                        ),
                    ],
                  ),
                  const SizedBox(height: 8),
                  Text(
                    club.title,
                    style: theme.textTheme.titleSmall?.copyWith(
                      fontWeight: FontWeight.w700,
                      color:
                          isSelected
                              ? scheme.onSecondaryContainer
                              : scheme.onSurface,
                    ),
                  ),
                  if (club.meetingSchedule != null) ...[
                    const SizedBox(height: 4),
                    Text(
                      club.meetingSchedule!,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: theme.textTheme.bodySmall?.copyWith(
                        color:
                            isSelected
                                ? scheme.onSecondaryContainer
                                : scheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                ],
              ),
            ),
          ),
        );
      },
    );
  }

  Widget _buildClubDetail(
    BuildContext context,
    CampusSocialViewModel model,
    CampusClubDetail club,
  ) {
    final scheme = Theme.of(context).colorScheme;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        DecoratedBox(
          decoration: BoxDecoration(
            color: scheme.surface,
            border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
          ),
          child: LayoutBuilder(
            builder: (context, tabConstraints) {
              final chips = [
                for (var i = 0; i < ClubDetailTab.values.length; i++)
                  ChoiceChip(
                    key: ValueKey<String>(
                      'club_subtab_${ClubDetailTab.values[i].name}',
                    ),
                    avatar: Icon(ClubDetailTab.values[i].icon, size: 16),
                    label: Text(ClubDetailTab.values[i].label),
                    selected: model.clubTab == ClubDetailTab.values[i],
                    onSelected:
                        (_) => unawaited(
                          model.setClubTab(ClubDetailTab.values[i]),
                        ),
                  ),
              ];
              if (tabConstraints.maxWidth < 640) {
                return SingleChildScrollView(
                  scrollDirection: Axis.horizontal,
                  padding: const EdgeInsets.symmetric(
                    horizontal: 16,
                    vertical: 8,
                  ),
                  child: Row(
                    children: [
                      for (var i = 0; i < chips.length; i++) ...[
                        if (i > 0) const SizedBox(width: 8),
                        chips[i],
                      ],
                    ],
                  ),
                );
              }
              return Padding(
                padding: const EdgeInsets.symmetric(
                  horizontal: 16,
                  vertical: 8,
                ),
                child: Wrap(spacing: 8, runSpacing: 8, children: chips),
              );
            },
          ),
        ),
        Expanded(
          child: switch (model.clubTab) {
            ClubDetailTab.about => _buildClubAboutTab(context, model, club),
            ClubDetailTab.members => _buildClubMembersTab(context, model, club),
            ClubDetailTab.events => _buildClubEventsTab(context, model, club),
            ClubDetailTab.gallery => _buildGalleryVaultTab(
              context,
              entityId: club.clubId,
              entityLabel: '${club.title} Photos',
              galleryItems: club.galleryDocuments,
              model: model,
            ),
            ClubDetailTab.chat => Padding(
              padding: const EdgeInsets.all(16),
              child: _buildEmbeddedContextThread(
                context,
                model: model,
                contextType: AppThreadContextType.club,
                contextId: club.clubId,
                fallbackTitle: '${club.title} Lounge',
                fallbackSummary: club.threadSummary,
              ),
            ),
          },
        ),
      ],
    );
  }

  Widget _buildClubAboutTab(
    BuildContext context,
    CampusSocialViewModel model,
    CampusClubDetail club,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final myPrimeId = model.activePrimeId;

    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Card(
        child: Padding(
          padding: const EdgeInsets.all(20),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Wrap(
                alignment: WrapAlignment.spaceBetween,
                crossAxisAlignment: WrapCrossAlignment.center,
                spacing: 12,
                runSpacing: 12,
                children: [
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      if (club.clubAbb.isNotEmpty)
                        AppStatusBadge(
                          label: club.clubAbb,
                          tone: AppStatusTone.primary,
                        ),
                      AppStatusBadge(
                        label: club.category.toUpperCase(),
                        icon: Icons.category_outlined,
                      ),
                      AppStatusBadge(
                        label: '${club.numberOfMembers} members',
                        icon: Icons.people_outline,
                      ),
                    ],
                  ),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      if (!model.isGuest && !club.isMember)
                        AppButton(
                          key: ValueKey<String>('join_club_btn_${club.clubId}'),
                          label: 'Join Club',
                          icon: Icons.person_add_alt_1_outlined,
                          onPressed:
                              model.submitting
                                  ? null
                                  : () =>
                                      unawaited(model.joinClub(club.clubId)),
                        )
                      else if (!model.isGuest &&
                          club.isMember &&
                          myPrimeId != null)
                        OutlinedButton.icon(
                          key: ValueKey<String>(
                            'leave_club_btn_${club.clubId}',
                          ),
                          onPressed:
                              model.submitting
                                  ? null
                                  : () async {
                                    final confirmed = await showDialog<bool>(
                                      context: context,
                                      builder:
                                          (dlgCtx) => AppConfirmationDialog(
                                            title: 'Leave ${club.title}?',
                                            message:
                                                'You can rejoin this club later if it remains open.',
                                            confirmLabel: 'Leave Club',
                                            cancelLabel: 'Cancel',
                                            isDestructive: true,
                                            onCancel:
                                                () => Navigator.of(
                                                  dlgCtx,
                                                ).pop(false),
                                            onConfirm:
                                                () => Navigator.of(
                                                  dlgCtx,
                                                ).pop(true),
                                          ),
                                    );
                                    if (confirmed == true) {
                                      await model.removeClubMember(
                                        club.clubId,
                                        myPrimeId,
                                      );
                                    }
                                  },
                          icon: const Icon(Icons.logout_outlined, size: 18),
                          label: const Text('Leave Club'),
                        ),
                      if (model.canModerateSocial)
                        OutlinedButton.icon(
                          key: ValueKey<String>('edit_club_btn_${club.clubId}'),
                          onPressed:
                              () => unawaited(
                                _openClubComposerSheet(
                                  context,
                                  model,
                                  existing: club,
                                ),
                              ),
                          icon: const Icon(Icons.edit_outlined, size: 18),
                          label: const Text('Edit Club'),
                        ),
                    ],
                  ),
                ],
              ),
              const SizedBox(height: 16),
              Text(
                club.title,
                style: theme.textTheme.headlineSmall?.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 8),
              Text(
                club.description,
                style: theme.textTheme.bodyLarge?.copyWith(
                  color: scheme.onSurfaceVariant,
                  height: 1.5,
                ),
              ),
              if (club.meetingSchedule != null) ...[
                const SizedBox(height: 16),
                const Divider(height: 1),
                const SizedBox(height: 16),
                Row(
                  children: [
                    Icon(Icons.schedule_outlined, color: scheme.primary),
                    const SizedBox(width: 8),
                    Expanded(
                      child: Text(
                        club.meetingSchedule!,
                        style: theme.textTheme.titleSmall?.copyWith(
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                  ],
                ),
              ],
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildClubMembersTab(
    BuildContext context,
    CampusSocialViewModel model,
    CampusClubDetail club,
  ) {
    final theme = Theme.of(context);
    final myPrimeId = model.activePrimeId;

    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Wrap(
            alignment: WrapAlignment.spaceBetween,
            crossAxisAlignment: WrapCrossAlignment.center,
            spacing: 8,
            runSpacing: 8,
            children: [
              Text(
                'Active Club Roster (${club.members.length})',
                style: theme.textTheme.titleMedium?.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  if (!model.isGuest && !club.isMember)
                    AppButton(
                      key: ValueKey<String>(
                        'members_tab_join_club_btn_${club.clubId}',
                      ),
                      label: 'Join Club',
                      icon: Icons.person_add_alt_1_outlined,
                      onPressed:
                          model.submitting
                              ? null
                              : () => unawaited(model.joinClub(club.clubId)),
                    ),
                  if (model.canModerateSocial)
                    OutlinedButton.icon(
                      key: const ValueKey<String>('add_club_member_btn'),
                      onPressed:
                          () => unawaited(
                            _openAddClubMemberSheet(context, model, club),
                          ),
                      icon: const Icon(Icons.group_add_outlined, size: 18),
                      label: const Text('Add Member'),
                    ),
                ],
              ),
            ],
          ),
          const SizedBox(height: 12),
          for (final member in club.members) ...[
            Card(
              child: ListTile(
                leading: AppRoleAvatar(
                  name: member.fullName,
                  roleKey: member.role,
                  radius: 18,
                ),
                title: Text(
                  member.fullName,
                  style: theme.textTheme.titleSmall?.copyWith(
                    fontWeight: FontWeight.w600,
                  ),
                ),
                subtitle: Text(member.role.replaceAll('_', ' ').toUpperCase()),
                trailing: Wrap(
                  spacing: 8,
                  crossAxisAlignment: WrapCrossAlignment.center,
                  children: [
                    if (member.isAdmin)
                      const AppStatusBadge(
                        label: 'Advisor / Admin',
                        tone: AppStatusTone.primary,
                      ),
                    if (model.canModerateSocial || member.primeId == myPrimeId)
                      IconButton(
                        key: ValueKey<String>(
                          'remove_club_member_btn_${member.primeId}',
                        ),
                        tooltip: 'Remove ${member.fullName} from club',
                        onPressed:
                            model.submitting
                                ? null
                                : () async {
                                  final confirmed = await showDialog<bool>(
                                    context: context,
                                    builder:
                                        (dlgCtx) => AppConfirmationDialog(
                                          title: 'Remove ${member.fullName}?',
                                          message:
                                              'They will be removed from ${club.title}.',
                                          confirmLabel: 'Remove',
                                          cancelLabel: 'Cancel',
                                          isDestructive: true,
                                          onCancel:
                                              () => Navigator.of(
                                                dlgCtx,
                                              ).pop(false),
                                          onConfirm:
                                              () => Navigator.of(
                                                dlgCtx,
                                              ).pop(true),
                                        ),
                                  );
                                  if (confirmed == true) {
                                    await model.removeClubMember(
                                      club.clubId,
                                      member.primeId,
                                    );
                                  }
                                },
                        icon: const Icon(Icons.person_remove_outlined),
                      ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 8),
          ],
        ],
      ),
    );
  }

  Widget _buildClubEventsTab(
    BuildContext context,
    CampusSocialViewModel model,
    CampusClubDetail club,
  ) {
    if (club.linkedEvents.isEmpty) {
      return const AppEmptyState(
        icon: Icons.event_available_outlined,
        title: 'No linked club events yet',
        message: 'Events hosted by this club will appear here.',
      );
    }

    return ListView.separated(
      padding: const EdgeInsets.all(16),
      itemCount: club.linkedEvents.length,
      separatorBuilder: (_, _) => const SizedBox(height: 8),
      itemBuilder: (context, idx) {
        final ev = club.linkedEvents[idx];
        return Card(
          child: ListTile(
            leading: const Icon(Icons.event_outlined),
            title: Text(ev.title),
            subtitle: Text(
              [
                if (ev.location != null) ev.location!,
                '${ev.attendeesCount} going',
              ].join(' • '),
            ),
            trailing: FilledButton.tonal(
              key: ValueKey<String>('open_linked_event_btn_${ev.eventId}'),
              onPressed: () => unawaited(model.jumpToLinkedEvent(ev.eventId)),
              child: const Text('Open Event'),
            ),
          ),
        );
      },
    );
  }

  // ===========================================================================
  // 2. Events (5-Tab + Itineraries) (`S4.2`)
  // ===========================================================================

  Widget _buildEventsWorkspace(
    BuildContext context,
    CampusSocialViewModel model,
  ) {
    final selected = model.selectedEvent;
    return AppMasterDetailScaffold(
      masterWidth: 352,
      hasSelection: selected != null,
      onClearSelection: model.clearEventSelection,
      detailTitle: selected?.title,
      emptyDetailIcon: Icons.event_outlined,
      emptyDetailTitle: 'Select a campus event',
      emptyDetailMessage:
          'Inspect event schedule, 1-tap RSVP, ordered itineraries, DMS gallery, and live event chat.',
      master: _buildEventsMasterList(context, model),
      detail:
          selected == null ? null : _buildEventDetail(context, model, selected),
    );
  }

  Widget _buildEventsMasterList(
    BuildContext context,
    CampusSocialViewModel model,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    if (model.events.isEmpty) {
      return const AppEmptyState(
        icon: Icons.event_outlined,
        title: 'No upcoming campus events',
        message: 'Scheduled school events and showcases appear here.',
      );
    }

    return ListView.separated(
      padding: const EdgeInsets.all(12),
      itemCount: model.events.length,
      separatorBuilder: (_, _) => const SizedBox(height: 8),
      itemBuilder: (context, idx) {
        final ev = model.events[idx];
        final isSelected = model.selectedEvent?.eventId == ev.eventId;
        return Card(
          key: ValueKey<String>('event_tile_${ev.eventId}'),
          color:
              isSelected
                  ? scheme.secondaryContainer
                  : scheme.surfaceContainerLow,
          clipBehavior: Clip.antiAlias,
          child: InkWell(
            onTap: () => unawaited(model.selectEvent(ev.eventId)),
            child: Padding(
              padding: const EdgeInsets.all(12),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Wrap(
                    spacing: 8,
                    runSpacing: 4,
                    children: [
                      AppStatusBadge(
                        label: '${ev.attendeesCount} going',
                        tone: AppStatusTone.primary,
                        icon: Icons.how_to_reg_outlined,
                      ),
                      if (ev.myRsvpStatus != null)
                        AppStatusBadge(
                          label: 'RSVP: ${ev.myRsvpStatus!.label}',
                          tone: AppStatusTone.primary,
                        ),
                    ],
                  ),
                  const SizedBox(height: 8),
                  Text(
                    ev.title,
                    style: theme.textTheme.titleSmall?.copyWith(
                      fontWeight: FontWeight.w700,
                      color:
                          isSelected
                              ? scheme.onSecondaryContainer
                              : scheme.onSurface,
                    ),
                  ),
                  if (ev.location != null) ...[
                    const SizedBox(height: 4),
                    Text(
                      ev.location!,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: theme.textTheme.bodySmall?.copyWith(
                        color:
                            isSelected
                                ? scheme.onSecondaryContainer
                                : scheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                ],
              ),
            ),
          ),
        );
      },
    );
  }

  Widget _buildEventDetail(
    BuildContext context,
    CampusSocialViewModel model,
    CampusEventDetail event,
  ) {
    final scheme = Theme.of(context).colorScheme;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        DecoratedBox(
          decoration: BoxDecoration(
            color: scheme.surface,
            border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
          ),
          child: LayoutBuilder(
            builder: (context, tabConstraints) {
              final chips = [
                for (var i = 0; i < EventDetailTab.values.length; i++)
                  ChoiceChip(
                    key: ValueKey<String>(
                      'event_subtab_${EventDetailTab.values[i].name}',
                    ),
                    avatar: Icon(EventDetailTab.values[i].icon, size: 16),
                    label: Text(EventDetailTab.values[i].label),
                    selected: model.eventTab == EventDetailTab.values[i],
                    onSelected:
                        (_) => unawaited(
                          model.setEventTab(EventDetailTab.values[i]),
                        ),
                  ),
              ];
              if (tabConstraints.maxWidth < 640) {
                return SingleChildScrollView(
                  scrollDirection: Axis.horizontal,
                  padding: const EdgeInsets.symmetric(
                    horizontal: 16,
                    vertical: 8,
                  ),
                  child: Row(
                    children: [
                      for (var i = 0; i < chips.length; i++) ...[
                        if (i > 0) const SizedBox(width: 8),
                        chips[i],
                      ],
                    ],
                  ),
                );
              }
              return Padding(
                padding: const EdgeInsets.symmetric(
                  horizontal: 16,
                  vertical: 8,
                ),
                child: Wrap(spacing: 8, runSpacing: 8, children: chips),
              );
            },
          ),
        ),
        Expanded(
          child: switch (model.eventTab) {
            EventDetailTab.about => _buildEventAboutTab(context, model, event),
            EventDetailTab.attendees => _buildEventAttendeesTab(
              context,
              model,
              event,
            ),
            EventDetailTab.itineraries => _buildEventItinerariesTab(
              context,
              model,
              event,
            ),
            EventDetailTab.gallery => _buildGalleryVaultTab(
              context,
              entityId: event.eventId,
              entityLabel: '${event.title} Photos',
              galleryItems: event.galleryDocuments,
              model: model,
            ),
            EventDetailTab.chat => Padding(
              padding: const EdgeInsets.all(16),
              child: _buildEmbeddedContextThread(
                context,
                model: model,
                contextType: AppThreadContextType.event,
                contextId: event.eventId,
                fallbackTitle: '${event.title} Chat',
                fallbackSummary: event.threadSummary,
              ),
            ),
          },
        ),
      ],
    );
  }

  Widget _buildRsvpActionStrip(
    BuildContext context,
    CampusSocialViewModel model,
    CampusEventDetail event,
  ) {
    if (model.isGuest) return const SizedBox.shrink();
    return Wrap(
      spacing: 8,
      runSpacing: 8,
      children: [
        for (final status in EventRsvpStatus.values)
          ChoiceChip(
            key: ValueKey<String>('rsvp_chip_${status.wireValue}'),
            avatar: Icon(switch (status) {
              EventRsvpStatus.going => Icons.check_circle_outline,
              EventRsvpStatus.interested => Icons.star_outline,
              EventRsvpStatus.declined => Icons.cancel_outlined,
            }, size: 18),
            label: Text(status.label),
            selected: event.myRsvpStatus == status,
            onSelected:
                model.submitting
                    ? null
                    : (_) =>
                        unawaited(model.rsvpToEvent(event.eventId, status)),
          ),
      ],
    );
  }

  Widget _buildEventAboutTab(
    BuildContext context,
    CampusSocialViewModel model,
    CampusEventDetail event,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Card(
        child: Padding(
          padding: const EdgeInsets.all(20),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Wrap(
                alignment: WrapAlignment.spaceBetween,
                crossAxisAlignment: WrapCrossAlignment.center,
                spacing: 12,
                runSpacing: 12,
                children: [
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      AppStatusBadge(
                        label:
                            event.eventType.replaceAll('_', ' ').toUpperCase(),
                        tone: AppStatusTone.primary,
                      ),
                      AppStatusBadge(
                        label: '${event.attendeesCount} going',
                        icon: Icons.how_to_reg_outlined,
                      ),
                      if (event.isPublic)
                        const AppStatusBadge(
                          label: 'Open House / Public',
                          tone: AppStatusTone.primary,
                        ),
                    ],
                  ),
                  if (model.canModerateSocial)
                    OutlinedButton.icon(
                      key: ValueKey<String>('edit_event_btn_${event.eventId}'),
                      onPressed:
                          () => unawaited(
                            _openEventComposerSheet(
                              context,
                              model,
                              existing: event,
                            ),
                          ),
                      icon: const Icon(Icons.edit_outlined, size: 18),
                      label: const Text('Edit Event'),
                    ),
                ],
              ),
              const SizedBox(height: 16),
              Text(
                event.title,
                style: theme.textTheme.headlineSmall?.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 8),
              Text(
                event.description,
                style: theme.textTheme.bodyLarge?.copyWith(
                  color: scheme.onSurfaceVariant,
                  height: 1.5,
                ),
              ),
              const SizedBox(height: 16),
              if (event.location != null) ...[
                Row(
                  children: [
                    Icon(Icons.place_outlined, color: scheme.primary, size: 20),
                    const SizedBox(width: 8),
                    Expanded(
                      child: Text(
                        event.location!,
                        style: theme.textTheme.bodyMedium?.copyWith(
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 8),
              ],
              if (event.startDate != null)
                Row(
                  children: [
                    Icon(
                      Icons.calendar_today_outlined,
                      color: scheme.primary,
                      size: 18,
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: Text(
                        _formatIsoLabel(event.startDate),
                        style: theme.textTheme.bodyMedium,
                      ),
                    ),
                  ],
                ),
              const SizedBox(height: 16),
              const Divider(height: 1),
              const SizedBox(height: 16),
              Text(
                'Your RSVP',
                style: theme.textTheme.labelLarge?.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 8),
              _buildRsvpActionStrip(context, model, event),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildEventAttendeesTab(
    BuildContext context,
    CampusSocialViewModel model,
    CampusEventDetail event,
  ) {
    final theme = Theme.of(context);
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Card(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    '1-Tap RSVP (${event.attendeesCount} Confirmed Going)',
                    style: theme.textTheme.titleSmall?.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  const SizedBox(height: 10),
                  _buildRsvpActionStrip(context, model, event),
                ],
              ),
            ),
          ),
          const SizedBox(height: 12),
          for (final att in event.attendees) ...[
            Card(
              child: ListTile(
                leading: AppRoleAvatar(
                  name: att.fullName,
                  roleKey: att.role,
                  radius: 18,
                ),
                title: Text(att.fullName),
                subtitle: Text(att.role.replaceAll('_', ' ').toUpperCase()),
                trailing: Wrap(
                  spacing: 8,
                  children: [
                    if (att.isCoordinator)
                      const AppStatusBadge(
                        label: 'Coordinator',
                        tone: AppStatusTone.primary,
                      ),
                    AppStatusBadge(
                      label: att.rsvpStatus.label,
                      tone: switch (att.rsvpStatus) {
                        EventRsvpStatus.going => AppStatusTone.primary,
                        EventRsvpStatus.interested => AppStatusTone.warning,
                        EventRsvpStatus.declined => AppStatusTone.neutral,
                      },
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 8),
          ],
        ],
      ),
    );
  }

  Widget _buildEventItinerariesTab(
    BuildContext context,
    CampusSocialViewModel model,
    CampusEventDetail event,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Wrap(
            alignment: WrapAlignment.spaceBetween,
            crossAxisAlignment: WrapCrossAlignment.center,
            spacing: 8,
            runSpacing: 8,
            children: [
              Text(
                'Event Schedule & Itineraries (${event.itineraries.length})',
                style: theme.textTheme.titleMedium?.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              if (model.canModerateSocial)
                AppButton(
                  key: const ValueKey<String>('add_itinerary_slot_btn'),
                  label: 'Add Itinerary Slot',
                  icon: Icons.add_alarm_outlined,
                  onPressed:
                      model.submitting
                          ? null
                          : () => unawaited(
                            _openItinerarySlotSheet(context, model, event),
                          ),
                ),
            ],
          ),
          const SizedBox(height: 12),
          if (event.itineraries.isEmpty)
            const AppEmptyState(
              icon: Icons.schedule_outlined,
              title: 'No itinerary slots added yet',
              message: 'Coordinators can publish time-boxed sessions above.',
            )
          else
            for (final slot in event.itineraries) ...[
              Card(
                key: ValueKey<String>('itinerary_card_${slot.itineraryId}'),
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Row(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      CircleAvatar(
                        backgroundColor: scheme.primaryContainer,
                        foregroundColor: scheme.onPrimaryContainer,
                        child: Text('${slot.sortOrder}'),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              slot.title,
                              style: theme.textTheme.titleSmall?.copyWith(
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                            if (slot.location != null) ...[
                              const SizedBox(height: 4),
                              Text(
                                slot.location!,
                                style: theme.textTheme.labelMedium?.copyWith(
                                  color: scheme.primary,
                                  fontWeight: FontWeight.w600,
                                ),
                              ),
                            ],
                            if (slot.description.isNotEmpty) ...[
                              const SizedBox(height: 6),
                              Text(
                                slot.description,
                                style: theme.textTheme.bodyMedium?.copyWith(
                                  color: scheme.onSurfaceVariant,
                                ),
                              ),
                            ],
                          ],
                        ),
                      ),
                      if (model.canModerateSocial)
                        Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            IconButton(
                              key: ValueKey<String>(
                                'edit_itinerary_btn_${slot.itineraryId}',
                              ),
                              tooltip: 'Edit ${slot.title}',
                              onPressed:
                                  () => unawaited(
                                    _openItinerarySlotSheet(
                                      context,
                                      model,
                                      event,
                                      existing: slot,
                                    ),
                                  ),
                              icon: const Icon(Icons.edit_outlined, size: 20),
                            ),
                            IconButton(
                              key: ValueKey<String>(
                                'delete_itinerary_btn_${slot.itineraryId}',
                              ),
                              tooltip: 'Delete ${slot.title}',
                              onPressed:
                                  model.submitting
                                      ? null
                                      : () async {
                                        final confirmed = await showDialog<
                                          bool
                                        >(
                                          context: context,
                                          builder:
                                              (dlgCtx) => AppConfirmationDialog(
                                                title: 'Delete Schedule Slot?',
                                                message:
                                                    'Remove "${slot.title}" from this event schedule?',
                                                confirmLabel: 'Delete',
                                                cancelLabel: 'Cancel',
                                                isDestructive: true,
                                                onCancel:
                                                    () => Navigator.of(
                                                      dlgCtx,
                                                    ).pop(false),
                                                onConfirm:
                                                    () => Navigator.of(
                                                      dlgCtx,
                                                    ).pop(true),
                                              ),
                                        );
                                        if (confirmed == true) {
                                          await model.deleteItinerarySlot(
                                            event.eventId,
                                            slot.itineraryId,
                                          );
                                        }
                                      },
                              icon: const Icon(Icons.delete_outline, size: 20),
                            ),
                          ],
                        ),
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 8),
            ],
        ],
      ),
    );
  }

  Widget _buildGalleryVaultTab(
    BuildContext context, {
    required int entityId,
    required String entityLabel,
    required List<CampusGalleryDocItem> galleryItems,
    required CampusSocialViewModel model,
  }) {
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          EntityDocumentVault(
            authApi: widget.authApi,
            dmsApi: _dmsApi,
            filePicker: _filePicker,
            fileDownloader: _fileDownloader,
            entityType: 'gallery',
            entityId: entityId,
            entityLabel: entityLabel,
            diagnostics: widget.diagnostics,
          ),
          if (galleryItems.isNotEmpty) ...[
            const SizedBox(height: 16),
            for (final item in galleryItems) ...[
              Card(
                child: ListTile(
                  leading: const Icon(Icons.photo_outlined),
                  title: Text(item.title),
                  subtitle: Text(
                    item.documentId != null
                        ? 'DMS Document #${item.documentId}'
                        : 'Campus Media Archive',
                  ),
                  trailing:
                      item.documentId != null
                          ? IconButton(
                            tooltip: 'Preview photo',
                            onPressed:
                                () => unawaited(
                                  _openDmsDocById(
                                    context,
                                    model,
                                    item.documentId!,
                                  ),
                                ),
                            icon: const Icon(Icons.visibility_outlined),
                          )
                          : null,
                ),
              ),
              const SizedBox(height: 8),
            ],
          ],
        ],
      ),
    );
  }

  // ===========================================================================
  // 3. Discuss & Polls + `ReviewDiscuss` Flagged Moderation (`S4.3`)
  // ===========================================================================

  Widget _buildDiscussWorkspace(
    BuildContext context,
    CampusSocialViewModel model,
  ) {
    const categories = <(String?, String)>[
      (null, 'All Topics'),
      ('general', 'General'),
      ('academics', 'Academics'),
      ('campus_life', 'Campus Life'),
      ('clubs_sports', 'Clubs & Sports'),
    ];

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 12, 16, 8),
          child: Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              for (var i = 0; i < categories.length; i++)
                ChoiceChip(
                  key: ValueKey<String>(
                    'discuss_cat_${categories[i].$1 ?? 'all'}',
                  ),
                  label: Text(categories[i].$2),
                  selected: model.discussCategory == categories[i].$1,
                  onSelected:
                      (_) =>
                          unawaited(model.setDiscussCategory(categories[i].$1)),
                ),
              FilterChip(
                key: const ValueKey<String>('discuss_favorites_only_chip'),
                avatar: const Icon(Icons.bookmark_outline, size: 16),
                label: const Text('Favorites Only'),
                selected: model.discussFavoritesOnly,
                onSelected:
                    (val) => unawaited(model.toggleDiscussFavoritesOnly(val)),
              ),
              if (model.canModerateSocial)
                FilterChip(
                  key: const ValueKey<String>(
                    'discuss_flagged_moderation_chip',
                  ),
                  avatar: const Icon(
                    Icons.admin_panel_settings_outlined,
                    size: 16,
                  ),
                  label: const Text('Reported Posts'),
                  selected: model.discussFlaggedOnly,
                  onSelected:
                      (val) =>
                          unawaited(model.toggleDiscussFlaggedModeration(val)),
                ),
            ],
          ),
        ),
        const Divider(height: 1),
        Expanded(
          child:
              model.discussions.isEmpty
                  ? AppEmptyState(
                    icon: Icons.poll_outlined,
                    title:
                        model.discussFlaggedOnly
                            ? 'Reported Posts queue is clear'
                            : 'No discussions match this filter',
                    message:
                        model.discussFlaggedOnly
                            ? 'No flagged posts require educator review right now.'
                            : 'Launch a community discussion or multi-option poll above.',
                  )
                  : ListView.separated(
                    padding: const EdgeInsets.all(16),
                    itemCount: model.discussions.length,
                    separatorBuilder: (_, _) => const SizedBox(height: 12),
                    itemBuilder: (context, idx) {
                      final topic = model.discussions[idx];
                      return Center(
                        child: ConstrainedBox(
                          constraints: const BoxConstraints(maxWidth: 840),
                          child: AppPollCard(
                            key: ValueKey<String>(
                              'discuss_poll_card_${topic.discussId}',
                            ),
                            questionTitle: topic.title,
                            body:
                                topic.message.trim().isNotEmpty &&
                                        topic.message.trim() !=
                                            topic.title.trim()
                                    ? topic.message
                                    : null,
                            categoryLabel:
                                topic.category
                                    .replaceAll('_', ' ')
                                    .toUpperCase(),
                            authorLabel: topic.authorName,
                            authorRoleKey: topic.authorRole,
                            dateLabel: _formatIsoLabel(topic.createdAt),
                            options: [
                              for (final opt in topic.options) opt.toUiItem(),
                            ],
                            selectedOptionId: topic.myVoteOptionId?.toString(),
                            totalVotes: topic.totalVoteCount,
                            totalVotesLabel:
                                topic.hasPoll ? null : 'Discussion Topic',
                            onVote:
                                (!topic.hasPoll || model.isGuest)
                                    ? null
                                    : (rawOptionId) {
                                      final parsed = int.tryParse(rawOptionId);
                                      if (parsed != null) {
                                        unawaited(
                                          model.voteOnPoll(
                                            topic.discussId,
                                            parsed,
                                          ),
                                        );
                                      }
                                    },
                            isFavorite: topic.isFavorite,
                            onToggleFavorite:
                                model.isGuest
                                    ? null
                                    : (_) => unawaited(
                                      model.toggleDiscussionFavorite(
                                        topic.discussId,
                                      ),
                                    ),
                            commentCount:
                                topic.threadSummary?.messageCount ?? 0,
                            onOpenComments:
                                () => unawaited(
                                  _openContextualCommentsSheet(
                                    context,
                                    model: model,
                                    contextType: AppThreadContextType.discuss,
                                    contextId: topic.discussId,
                                    title: topic.title,
                                  ),
                                ),
                            isFlagged: topic.isFlagged,
                            flagReasonLabel: topic.flagReason,
                            onFlag:
                                model.isGuest
                                    ? null
                                    : () => unawaited(
                                      _openFlagDiscussionSheet(
                                        context,
                                        model,
                                        topic,
                                      ),
                                    ),
                            showModerationActions:
                                model.canModerateSocial &&
                                (model.discussFlaggedOnly || topic.isFlagged),
                            onApproveModeration:
                                () => unawaited(
                                  model.moderateDiscussion(
                                    topic.discussId,
                                    DiscussionModerationAction.approveKeep,
                                  ),
                                ),
                            onHideModeration:
                                () => unawaited(
                                  model.moderateDiscussion(
                                    topic.discussId,
                                    DiscussionModerationAction.hideRemove,
                                  ),
                                ),
                          ),
                        ),
                      );
                    },
                  ),
        ),
      ],
    );
  }

  // ===========================================================================
  // 4. Campus Buzz & School News (`AppFlipNewspaperReader`, `S4.3`)
  // ===========================================================================

  Widget _buildNewsWorkspace(
    BuildContext context,
    CampusSocialViewModel model,
  ) {
    final selected = model.selectedArticle;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 12, 16, 8),
          child: Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              ChoiceChip(
                key: const ValueKey<String>('news_edition_campus_buzz'),
                avatar: const Icon(Icons.auto_stories_outlined, size: 16),
                label: const Text('Campus Buzz'),
                selected: model.activeEdition == NewsEdition.campusBuzz,
                onSelected:
                    (_) =>
                        unawaited(model.setNewsEdition(NewsEdition.campusBuzz)),
              ),
              ChoiceChip(
                key: const ValueKey<String>('news_edition_school_news'),
                avatar: const Icon(Icons.newspaper_outlined, size: 16),
                label: const Text('School News'),
                selected: model.activeEdition == NewsEdition.schoolNews,
                onSelected:
                    (_) =>
                        unawaited(model.setNewsEdition(NewsEdition.schoolNews)),
              ),
              if (model.canModerateSocial)
                FilterChip(
                  key: const ValueKey<String>('news_pending_moderation_chip'),
                  avatar: const Icon(Icons.fact_check_outlined, size: 16),
                  label: const Text('Pending Moderation'),
                  selected: model.newsPendingModerationOnly,
                  onSelected:
                      (val) =>
                          unawaited(model.toggleNewsPendingModeration(val)),
                ),
            ],
          ),
        ),
        const Divider(height: 1),
        Expanded(
          child: AppMasterDetailScaffold(
            masterWidth: 344,
            hasSelection: selected != null,
            onClearSelection: model.clearArticleSelection,
            detailTitle: selected?.headline,
            emptyDetailIcon: Icons.newspaper_outlined,
            emptyDetailTitle: 'Select an edition story to flip & read',
            emptyDetailMessage:
                'Choose any Campus Buzz or School News issue on the left to open the 3D Flip-News reader.',
            master: _buildNewsMasterList(context, model),
            detail:
                selected == null
                    ? null
                    : _buildNewsReaderDetail(context, model, selected),
          ),
        ),
      ],
    );
  }

  Widget _buildNewsMasterList(
    BuildContext context,
    CampusSocialViewModel model,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    if (model.newsArticles.isEmpty) {
      return AppEmptyState(
        icon: Icons.newspaper_outlined,
        title:
            model.newsPendingModerationOnly
                ? 'No articles awaiting editorial review'
                : 'No articles in this edition yet',
        message:
            model.newsPendingModerationOnly
                ? 'Student submissions awaiting approval will appear here.'
                : 'Author a multi-page Campus Buzz or School News story above.',
      );
    }

    return ListView.separated(
      padding: const EdgeInsets.all(12),
      itemCount: model.newsArticles.length,
      separatorBuilder: (_, _) => const SizedBox(height: 8),
      itemBuilder: (context, idx) {
        final article = model.newsArticles[idx];
        final isSelected = model.selectedArticle?.newsId == article.newsId;
        return Card(
          key: ValueKey<String>('news_article_tile_${article.newsId}'),
          color:
              isSelected
                  ? scheme.secondaryContainer
                  : scheme.surfaceContainerLow,
          clipBehavior: Clip.antiAlias,
          child: InkWell(
            onTap: () => model.selectArticle(article),
            child: Padding(
              padding: const EdgeInsets.all(12),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Wrap(
                    spacing: 8,
                    runSpacing: 4,
                    children: [
                      AppStatusBadge(
                        label: article.status.label,
                        tone: article.status.tone,
                      ),
                      AppStatusBadge(
                        label: '${article.pageCount} pages',
                        icon: Icons.menu_book_outlined,
                      ),
                    ],
                  ),
                  const SizedBox(height: 8),
                  Text(
                    article.headline,
                    style: theme.textTheme.titleSmall?.copyWith(
                      fontWeight: FontWeight.w700,
                      color:
                          isSelected
                              ? scheme.onSecondaryContainer
                              : scheme.onSurface,
                    ),
                  ),
                  const SizedBox(height: 4),
                  Wrap(
                    spacing: 6,
                    runSpacing: 4,
                    crossAxisAlignment: WrapCrossAlignment.center,
                    children: [
                      Text(
                        'By ${article.authorName}',
                        style: theme.textTheme.labelSmall?.copyWith(
                          color:
                              isSelected
                                  ? scheme.onSecondaryContainer
                                  : scheme.onSurfaceVariant,
                        ),
                      ),
                      AppRoleChip(roleKey: article.authorRole),
                    ],
                  ),
                ],
              ),
            ),
          ),
        );
      },
    );
  }

  Widget _buildNewsReaderDetail(
    BuildContext context,
    CampusSocialViewModel model,
    CampusNewsArticle article,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final uiPages = <AppNewspaperPageData>[
      for (final p in article.pages)
        AppNewspaperPageData(
          pageNumber: p.pageNumber,
          headline: p.headline,
          body: p.body,
          kicker: article.edition.label,
          authorByline: 'By ${article.authorName} • ${article.headline}',
        ),
    ];

    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 840),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              if (model.canModerateSocial &&
                  article.status != NewsArticleStatus.published) ...[
                Card(
                  key: ValueKey<String>(
                    'news_moderation_bar_${article.newsId}',
                  ),
                  color: scheme.secondaryContainer,
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Wrap(
                      alignment: WrapAlignment.spaceBetween,
                      crossAxisAlignment: WrapCrossAlignment.center,
                      spacing: 12,
                      runSpacing: 12,
                      children: [
                        Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            Icon(
                              Icons.fact_check_outlined,
                              color: scheme.onSecondaryContainer,
                            ),
                            const SizedBox(width: 8),
                            Flexible(
                              child: Text(
                                'Editorial Review Queue • Submitted by ${article.authorName}',
                                style: theme.textTheme.titleSmall?.copyWith(
                                  color: scheme.onSecondaryContainer,
                                  fontWeight: FontWeight.w700,
                                ),
                              ),
                            ),
                          ],
                        ),
                        Wrap(
                          spacing: 8,
                          runSpacing: 8,
                          children: [
                            AppButton(
                              key: ValueKey<String>(
                                'publish_news_article_btn_${article.newsId}',
                              ),
                              label: 'Publish Article',
                              icon: Icons.publish_outlined,
                              onPressed:
                                  model.submitting
                                      ? null
                                      : () => unawaited(
                                        model.moderateNewsArticle(
                                          article.newsId,
                                          NewsModerationDecision.publish,
                                        ),
                                      ),
                            ),
                            OutlinedButton.icon(
                              key: ValueKey<String>(
                                'reject_news_article_btn_${article.newsId}',
                              ),
                              onPressed:
                                  model.submitting
                                      ? null
                                      : () async {
                                        final note =
                                            await _openRevisionNoteDialog(
                                              context,
                                            );
                                        if (note == null) return;
                                        await model.moderateNewsArticle(
                                          article.newsId,
                                          NewsModerationDecision.reject,
                                          editorNote: note,
                                        );
                                      },
                              icon: const Icon(
                                Icons.assignment_return_outlined,
                                size: 18,
                              ),
                              label: const Text('Return for Revision'),
                            ),
                          ],
                        ),
                      ],
                    ),
                  ),
                ),
                const SizedBox(height: 12),
              ],
              AppFlipNewspaperReader(
                key: ValueKey<String>('flip_reader_article_${article.newsId}'),
                editionTitle: article.edition.mastheadTitle,
                issueSubtitle: '${article.headline} • By ${article.authorName}',
                statusLabel: article.status.label,
                statusTone: article.status.tone,
                pages: uiPages,
                isLiked: article.isLiked,
                likeCount: article.likesCount,
                onToggleLike:
                    (!model.isGuest &&
                            article.status == NewsArticleStatus.published)
                        ? (_) => unawaited(model.toggleNewsLike(article.newsId))
                        : null,
                isFavorite: article.isFavorite,
                onToggleFavorite:
                    (!model.isGuest &&
                            article.status == NewsArticleStatus.published)
                        ? (_) =>
                            unawaited(model.toggleNewsFavorite(article.newsId))
                        : null,
              ),
              const SizedBox(height: 12),
              Align(
                alignment: Alignment.centerRight,
                child: OutlinedButton.icon(
                  key: ValueKey<String>(
                    'open_news_comments_btn_${article.newsId}',
                  ),
                  onPressed:
                      () => unawaited(
                        _openContextualCommentsSheet(
                          context,
                          model: model,
                          contextType: AppThreadContextType.news,
                          contextId: article.newsId,
                          title: article.headline,
                        ),
                      ),
                  icon: const Icon(Icons.forum_outlined, size: 18),
                  label: Text(
                    'Reader Comments (${article.threadSummary?.messageCount ?? 0})',
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  // ===========================================================================
  // Shared Embedded Thread Panel & Modal Sheets
  // ===========================================================================

  Widget _buildEmbeddedContextThread(
    BuildContext context, {
    required CampusSocialViewModel model,
    required AppThreadContextType contextType,
    required int contextId,
    required String fallbackTitle,
    ContextThreadSummary? fallbackSummary,
    double? maxTimelineHeight,
  }) {
    final summary = model.summaryForThread(
      contextType,
      contextId,
      fallback: fallbackSummary,
    );
    final chatActive = summary?.chatActive ?? true;
    final myPrimeId = model.activePrimeId;
    final rawMessages = model.messagesForThread(contextType, contextId);
    final pendingDocId = model.pendingAttachmentDocIdFor(
      contextType,
      contextId,
    );

    final uiMessages = <AppThreadMessageItem>[
      for (final msg in rawMessages)
        AppThreadMessageItem(
          messageId: msg.messageId,
          senderName: msg.senderName,
          senderRole: AyaRoleThemeId.tryFromRoleKey(msg.senderRole),
          senderRoleLabel:
              AyaRoleThemeId.tryFromRoleKey(msg.senderRole)?.chipLabel ??
              msg.senderRole.replaceAll('_', ' '),
          body: msg.body,
          timestampLabel: _formatIsoLabel(msg.createdAt),
          isMe: myPrimeId != null && msg.senderPrimeId == myPrimeId,
          attachmentLabel:
              msg.attachmentDocumentId == null
                  ? null
                  : model.attachmentLabelFor(msg.attachmentDocumentId!),
          onOpenAttachment:
              msg.attachmentDocumentId == null
                  ? null
                  : () => unawaited(
                    _openDmsDocById(context, model, msg.attachmentDocumentId!),
                  ),
        ),
    ];

    final panel = AppContextThreadPanel(
      key: ValueKey<String>(
        'social_thread_panel_${contextType.wireValue}_$contextId',
      ),
      contextType: contextType,
      title: summary?.title ?? fallbackTitle,
      subtitle: contextType.label,
      messages: uiMessages,
      activeComposerRole: AppTheme.roleOf(context),
      chatActive: chatActive,
      canModerate: model.canModerateSocial,
      onToggleChatActive:
          (active) => unawaited(
            model.toggleContextualModeration(contextType, contextId, active),
          ),
      onRefresh:
          () => unawaited(
            model.ensureThreadLoaded(contextType, contextId, deltaOnly: true),
          ),
      isRefreshing: model.isThreadRefreshing(contextType, contextId),
      onSendMessage:
          model.isGuest
              ? null
              : (body) => unawaited(
                model.sendContextualMessage(contextType, contextId, body),
              ),
      isSending: model.isThreadSending(contextType, contextId),
      onAttachFile:
          model.isGuest
              ? null
              : () => unawaited(
                model.stageAttachmentForThread(contextType, contextId),
              ),
      pendingAttachmentLabel: model.pendingAttachmentLabelFor(
        contextType,
        contextId,
      ),
      onClearPendingAttachment:
          () => model.clearPendingAttachmentForThread(contextType, contextId),
      maxTimelineHeight: maxTimelineHeight,
    );

    if (maxTimelineHeight != null) {
      return Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          if (pendingDocId != null && chatActive)
            Padding(
              padding: const EdgeInsets.only(bottom: 8),
              child: Align(
                alignment: Alignment.centerRight,
                child: FilledButton.tonalIcon(
                  onPressed:
                      () => unawaited(
                        model.sendContextualMessage(contextType, contextId, ''),
                      ),
                  icon: const Icon(Icons.cloud_upload_outlined, size: 18),
                  label: const Text('Send Attachment'),
                ),
              ),
            ),
          panel,
        ],
      );
    }

    return LayoutBuilder(
      builder: (context, threadConstraints) {
        if (threadConstraints.maxWidth < 600 ||
            (threadConstraints.maxHeight.isFinite &&
                threadConstraints.maxHeight < 480)) {
          final compactPanel = AppContextThreadPanel(
            key: ValueKey<String>(
              'social_thread_panel_${contextType.wireValue}_$contextId',
            ),
            contextType: contextType,
            title: summary?.title ?? fallbackTitle,
            subtitle: contextType.label,
            messages: uiMessages,
            activeComposerRole: AppTheme.roleOf(context),
            chatActive: chatActive,
            canModerate: model.canModerateSocial,
            onToggleChatActive:
                (active) => unawaited(
                  model.toggleContextualModeration(
                    contextType,
                    contextId,
                    active,
                  ),
                ),
            onRefresh:
                () => unawaited(
                  model.ensureThreadLoaded(
                    contextType,
                    contextId,
                    deltaOnly: true,
                  ),
                ),
            isRefreshing: model.isThreadRefreshing(contextType, contextId),
            onSendMessage:
                model.isGuest
                    ? null
                    : (body) => unawaited(
                      model.sendContextualMessage(contextType, contextId, body),
                    ),
            isSending: model.isThreadSending(contextType, contextId),
            onAttachFile:
                model.isGuest
                    ? null
                    : () => unawaited(
                      model.stageAttachmentForThread(contextType, contextId),
                    ),
            pendingAttachmentLabel: model.pendingAttachmentLabelFor(
              contextType,
              contextId,
            ),
            onClearPendingAttachment:
                () => model.clearPendingAttachmentForThread(
                  contextType,
                  contextId,
                ),
            maxTimelineHeight: null,
          );
          return SingleChildScrollView(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                if (pendingDocId != null && chatActive)
                  Padding(
                    padding: const EdgeInsets.only(bottom: 8),
                    child: Align(
                      alignment: Alignment.centerRight,
                      child: FilledButton.tonalIcon(
                        onPressed:
                            () => unawaited(
                              model.sendContextualMessage(
                                contextType,
                                contextId,
                                '',
                              ),
                            ),
                        icon: const Icon(Icons.cloud_upload_outlined, size: 18),
                        label: const Text('Send Attachment'),
                      ),
                    ),
                  ),
                compactPanel,
              ],
            ),
          );
        }

        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            if (pendingDocId != null && chatActive)
              Padding(
                padding: const EdgeInsets.only(bottom: 8),
                child: Align(
                  alignment: Alignment.centerRight,
                  child: FilledButton.tonalIcon(
                    onPressed:
                        () => unawaited(
                          model.sendContextualMessage(
                            contextType,
                            contextId,
                            '',
                          ),
                        ),
                    icon: const Icon(Icons.cloud_upload_outlined, size: 18),
                    label: const Text('Send Attachment'),
                  ),
                ),
              ),
            Expanded(child: panel),
          ],
        );
      },
    );
  }

  Future<void> _openContextualCommentsSheet(
    BuildContext context, {
    required CampusSocialViewModel model,
    required AppThreadContextType contextType,
    required int contextId,
    required String title,
  }) async {
    await model.ensureThreadLoaded(contextType, contextId);
    if (!context.mounted) return;
    await AppAdaptiveSheet.show<void>(
      context: context,
      title: title,
      subtitle: contextType.label,
      maxDialogWidth: 760,
      builder: (_) {
        return ListenableBuilder(
          listenable: model,
          builder: (sheetCtx, _) {
            return _buildEmbeddedContextThread(
              sheetCtx,
              model: model,
              contextType: contextType,
              contextId: contextId,
              fallbackTitle: title,
              maxTimelineHeight: 320,
            );
          },
        );
      },
    );
  }

  Future<void> _openDmsDocById(
    BuildContext context,
    CampusSocialViewModel model,
    int documentId,
  ) async {
    final doc = await model.resolveAttachmentDocument(documentId);
    if (!context.mounted || doc == null) return;
    await showDmsInlinePreviewModal(
      context: context,
      document: doc,
      dmsApi: _dmsApi,
      fileDownloader: _fileDownloader,
      diagnostics: widget.diagnostics,
    );
  }

  Future<void> _openClubComposerSheet(
    BuildContext context,
    CampusSocialViewModel model, {
    CampusClubDetail? existing,
  }) async {
    final titleCtrl = TextEditingController(text: existing?.title ?? '');
    final abbCtrl = TextEditingController(text: existing?.clubAbb ?? '');
    final categoryCtrl = TextEditingController(
      text: existing?.category ?? 'stem',
    );
    final scheduleCtrl = TextEditingController(
      text: existing?.meetingSchedule ?? '',
    );
    final descCtrl = TextEditingController(text: existing?.description ?? '');
    final formKey = GlobalKey<FormState>();

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: existing == null ? 'Launch Campus Club' : 'Edit Campus Club',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [
            titleCtrl,
            abbCtrl,
            categoryCtrl,
            scheduleCtrl,
            descCtrl,
          ],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AppTextField(
                  label: 'Club Title',
                  controller: titleCtrl,
                  validator:
                      (v) =>
                          v == null || v.trim().isEmpty
                              ? 'Club title is required'
                              : null,
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Category (e.g. stem, arts, sports)',
                  controller: categoryCtrl,
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Short Code (optional)',
                  controller: abbCtrl,
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Meeting Schedule',
                  controller: scheduleCtrl,
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Club Description',
                  controller: descCtrl,
                  maxLines: 3,
                  validator:
                      (v) =>
                          v == null || v.trim().isEmpty
                              ? 'Description is required'
                              : null,
                ),
                const SizedBox(height: 16),
                AppButton(
                  key: const ValueKey<String>('submit_club_form_btn'),
                  label: existing == null ? 'Create Club' : 'Save Changes',
                  icon: Icons.check_circle_outline,
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final saved = await model.saveClub(
                      clubId: existing?.clubId,
                      title: titleCtrl.text,
                      category: categoryCtrl.text,
                      description: descCtrl.text,
                      meetingSchedule: scheduleCtrl.text,
                      clubAbb: abbCtrl.text,
                    );
                    if (saved != null && sheetCtx.mounted) {
                      Navigator.of(sheetCtx).pop();
                    }
                  },
                ),
              ],
            ),
          ),
        );
      },
    );
  }

  Future<void> _openAddClubMemberSheet(
    BuildContext context,
    CampusSocialViewModel model,
    CampusClubDetail club,
  ) async {
    final primeCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();
    var makeAdmin = false;

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Add Member • ${club.title}',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [primeCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    AppTextField(
                      label: 'Member Prime ID',
                      controller: primeCtrl,
                      keyboardType: TextInputType.number,
                      validator: (v) {
                        final parsed = int.tryParse((v ?? '').trim());
                        if (parsed == null || parsed <= 0) {
                          return 'Enter a valid positive Prime ID';
                        }
                        return null;
                      },
                    ),
                    const SizedBox(height: 8),
                    SwitchListTile(
                      contentPadding: EdgeInsets.zero,
                      title: const Text('Grant Club Advisor / Admin role'),
                      value: makeAdmin,
                      onChanged: (v) => setSheetState(() => makeAdmin = v),
                    ),
                    const SizedBox(height: 12),
                    AppButton(
                      key: const ValueKey<String>('submit_add_club_member_btn'),
                      label: 'Add to Roster',
                      icon: Icons.person_add_outlined,
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final ok = await model.joinClub(
                          club.clubId,
                          primeId: int.parse(primeCtrl.text.trim()),
                          isAdmin: makeAdmin,
                        );
                        if (ok && sheetCtx.mounted) {
                          Navigator.of(sheetCtx).pop();
                        }
                      },
                    ),
                  ],
                ),
              );
            },
          ),
        );
      },
    );
  }

  Future<void> _openEventComposerSheet(
    BuildContext context,
    CampusSocialViewModel model, {
    CampusEventDetail? existing,
  }) async {
    final titleCtrl = TextEditingController(text: existing?.title ?? '');
    final locCtrl = TextEditingController(
      text: existing?.location ?? 'Main Auditorium',
    );
    final descCtrl = TextEditingController(text: existing?.description ?? '');
    final formKey = GlobalKey<FormState>();
    var isPublic = existing?.isPublic ?? true;

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: existing == null ? 'Schedule Campus Event' : 'Edit Campus Event',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [titleCtrl, locCtrl, descCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    AppTextField(
                      label: 'Event Title',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Event title is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Venue / Location',
                      controller: locCtrl,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Event Description',
                      controller: descCtrl,
                      maxLines: 3,
                    ),
                    if (existing == null)
                      SwitchListTile(
                        contentPadding: EdgeInsets.zero,
                        title: const Text('Public / Open-House Event'),
                        value: isPublic,
                        onChanged: (v) => setSheetState(() => isPublic = v),
                      ),
                    const SizedBox(height: 16),
                    AppButton(
                      key: const ValueKey<String>('submit_event_form_btn'),
                      label: existing == null ? 'Create Event' : 'Save Changes',
                      icon: Icons.event_available_outlined,
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final saved = await model.saveEvent(
                          eventId: existing?.eventId,
                          title: titleCtrl.text,
                          location: locCtrl.text,
                          description: descCtrl.text,
                          isPublic: isPublic,
                        );
                        if (saved != null && sheetCtx.mounted) {
                          Navigator.of(sheetCtx).pop();
                        }
                      },
                    ),
                  ],
                ),
              );
            },
          ),
        );
      },
    );
  }

  Future<void> _openItinerarySlotSheet(
    BuildContext context,
    CampusSocialViewModel model,
    CampusEventDetail event, {
    EventItinerarySlot? existing,
  }) async {
    final titleCtrl = TextEditingController(text: existing?.title ?? '');
    final locCtrl = TextEditingController(
      text: existing?.location ?? event.location ?? '',
    );
    final orderCtrl = TextEditingController(
      text: '${existing?.sortOrder ?? (event.itineraries.length + 1)}',
    );
    final descCtrl = TextEditingController(text: existing?.description ?? '');
    final formKey = GlobalKey<FormState>();

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: existing == null ? 'Add Itinerary Slot' : 'Edit Itinerary Slot',
      subtitle: event.title,
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [titleCtrl, locCtrl, orderCtrl, descCtrl],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AppTextField(
                  label: 'Slot Title',
                  controller: titleCtrl,
                  validator:
                      (v) =>
                          v == null || v.trim().isEmpty
                              ? 'Slot title is required'
                              : null,
                ),
                const SizedBox(height: 12),
                AppTextField(label: 'Room / Venue', controller: locCtrl),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Sequence Order',
                  controller: orderCtrl,
                  keyboardType: TextInputType.number,
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Session Notes',
                  controller: descCtrl,
                  maxLines: 2,
                ),
                const SizedBox(height: 16),
                AppButton(
                  key: const ValueKey<String>('submit_itinerary_slot_btn'),
                  label: existing == null ? 'Add Slot' : 'Save Slot',
                  icon: Icons.schedule_send_outlined,
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final ok = await model.saveItinerarySlot(
                      eventId: event.eventId,
                      itineraryId: existing?.itineraryId,
                      title: titleCtrl.text,
                      location: locCtrl.text,
                      sortOrder:
                          int.tryParse(orderCtrl.text.trim()) ??
                          (event.itineraries.length + 1),
                      description: descCtrl.text,
                    );
                    if (ok && sheetCtx.mounted) {
                      Navigator.of(sheetCtx).pop();
                    }
                  },
                ),
              ],
            ),
          ),
        );
      },
    );
  }

  Future<void> _openDiscussionComposerSheet(
    BuildContext context,
    CampusSocialViewModel model,
  ) async {
    final titleCtrl = TextEditingController();
    final msgCtrl = TextEditingController();
    final optCtrls = <TextEditingController>[
      TextEditingController(),
      TextEditingController(),
    ];
    final allCtrls = <TextEditingController>[titleCtrl, msgCtrl, ...optCtrls];
    final formKey = GlobalKey<FormState>();
    var category = model.discussCategory ?? 'academics';
    var includePoll = true;

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'New Discussion or Multi-Option Poll',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: allCtrls,
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    AppTextField(
                      label: 'Question or Topic Headline',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Headline is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    DropdownMenu<String>(
                      initialSelection: category,
                      label: const Text('Category'),
                      dropdownMenuEntries: const [
                        DropdownMenuEntry(value: 'general', label: 'General'),
                        DropdownMenuEntry(
                          value: 'academics',
                          label: 'Academics',
                        ),
                        DropdownMenuEntry(
                          value: 'campus_life',
                          label: 'Campus Life',
                        ),
                        DropdownMenuEntry(
                          value: 'clubs_sports',
                          label: 'Clubs & Sports',
                        ),
                      ],
                      onSelected: (v) {
                        if (v != null) setSheetState(() => category = v);
                      },
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Supporting Context (optional)',
                      controller: msgCtrl,
                      maxLines: 2,
                    ),
                    SwitchListTile(
                      contentPadding: EdgeInsets.zero,
                      title: const Text('Include Multi-Option Poll'),
                      value: includePoll,
                      onChanged: (v) => setSheetState(() => includePoll = v),
                    ),
                    if (includePoll) ...[
                      for (var i = 0; i < optCtrls.length; i++) ...[
                        Padding(
                          padding: const EdgeInsets.only(bottom: 8),
                          child: AppTextField(
                            label: 'Poll Option ${i + 1}',
                            controller: optCtrls[i],
                            validator:
                                i < 2
                                    ? (v) =>
                                        v == null || v.trim().isEmpty
                                            ? 'At least 2 options are required'
                                            : null
                                    : null,
                          ),
                        ),
                      ],
                      if (optCtrls.length < 6)
                        Align(
                          alignment: Alignment.centerLeft,
                          child: TextButton.icon(
                            key: const ValueKey<String>(
                              'add_poll_option_input_btn',
                            ),
                            onPressed: () {
                              setSheetState(() {
                                final nextCtrl = TextEditingController();
                                optCtrls.add(nextCtrl);
                                allCtrls.add(nextCtrl);
                              });
                            },
                            icon: const Icon(Icons.add, size: 18),
                            label: const Text('Add Option'),
                          ),
                        ),
                    ],
                    const SizedBox(height: 12),
                    AppButton(
                      key: const ValueKey<String>('submit_discussion_poll_btn'),
                      label: 'Publish to Campus Forum',
                      icon: Icons.send_outlined,
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final created = await model.createDiscussionOrPoll(
                          title: titleCtrl.text,
                          message: msgCtrl.text,
                          category: category,
                          options:
                              includePoll
                                  ? [for (final c in optCtrls) c.text]
                                  : const <String>[],
                        );
                        if (created != null && sheetCtx.mounted) {
                          Navigator.of(sheetCtx).pop();
                        }
                      },
                    ),
                  ],
                ),
              );
            },
          ),
        );
      },
    );
  }

  Future<void> _openFlagDiscussionSheet(
    BuildContext context,
    CampusSocialViewModel model,
    CampusDiscussionTopic topic,
  ) async {
    final reasonCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();
    const presets = <String>[
      'Off-topic or spam',
      'Inappropriate campus language',
      'Unverified exam rumor',
    ];

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Flag Discussion for Educator Review',
      subtitle: topic.title,
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [reasonCtrl],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    for (final preset in presets)
                      ActionChip(
                        label: Text(preset),
                        onPressed: () => reasonCtrl.text = preset,
                      ),
                  ],
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Flag Reason',
                  controller: reasonCtrl,
                  maxLines: 2,
                  validator:
                      (v) =>
                          v == null || v.trim().isEmpty
                              ? 'Provide a short moderation reason'
                              : null,
                ),
                const SizedBox(height: 16),
                AppButton(
                  key: const ValueKey<String>('submit_flag_discussion_btn'),
                  label: 'Submit to Reported Posts',
                  icon: Icons.flag_outlined,
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final ok = await model.flagDiscussion(
                      topic.discussId,
                      reasonCtrl.text,
                    );
                    if (ok && sheetCtx.mounted) {
                      Navigator.of(sheetCtx).pop();
                    }
                  },
                ),
              ],
            ),
          ),
        );
      },
    );
  }

  Future<void> _openNewsComposerSheet(
    BuildContext context,
    CampusSocialViewModel model,
  ) async {
    final headlineCtrl = TextEditingController();
    final summaryCtrl = TextEditingController();
    final pageHeadCtrls = <TextEditingController>[TextEditingController()];
    final pageBodyCtrls = <TextEditingController>[TextEditingController()];
    final allCtrls = <TextEditingController>[
      headlineCtrl,
      summaryCtrl,
      ...pageHeadCtrls,
      ...pageBodyCtrls,
    ];
    final formKey = GlobalKey<FormState>();
    var edition = model.activeEdition;

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Write Multi-Page Newspaper Article',
      subtitle:
          model.canModerateSocial
              ? 'Faculty Editor Mode • Publishes directly'
              : 'Student Reporter Mode • Submits as Pending Review for educator approval',
      maxDialogWidth: 720,
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: allCtrls,
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    if (!model.canModerateSocial) ...[
                      const Align(
                        alignment: Alignment.centerLeft,
                        child: AppStatusBadge(
                          label: 'Submits as Pending Review',
                          tone: AppStatusTone.warning,
                          icon: Icons.fact_check_outlined,
                        ),
                      ),
                      const SizedBox(height: 12),
                    ],
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        for (final ed in NewsEdition.values)
                          ChoiceChip(
                            key: ValueKey<String>(
                              'composer_edition_${ed.wireValue}',
                            ),
                            label: Text(ed.label),
                            selected: edition == ed,
                            onSelected:
                                (_) => setSheetState(() => edition = ed),
                          ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Main Article Headline',
                      controller: headlineCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Article headline is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Deck / Summary (optional)',
                      controller: summaryCtrl,
                    ),
                    const SizedBox(height: 16),
                    for (var i = 0; i < pageBodyCtrls.length; i++) ...[
                      Card(
                        child: Padding(
                          padding: const EdgeInsets.all(12),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.stretch,
                            children: [
                              Text(
                                'Flip-Reader Page ${i + 1}',
                                style: Theme.of(ctx).textTheme.labelLarge
                                    ?.copyWith(fontWeight: FontWeight.w700),
                              ),
                              const SizedBox(height: 8),
                              AppTextField(
                                label: 'Page ${i + 1} Sub-Headline',
                                controller: pageHeadCtrls[i],
                              ),
                              const SizedBox(height: 8),
                              AppTextField(
                                label: 'Page ${i + 1} Story Body',
                                controller: pageBodyCtrls[i],
                                maxLines: 3,
                                validator:
                                    (v) =>
                                        v == null || v.trim().isEmpty
                                            ? 'Page ${i + 1} body is required'
                                            : null,
                              ),
                            ],
                          ),
                        ),
                      ),
                      const SizedBox(height: 8),
                    ],
                    Align(
                      alignment: Alignment.centerLeft,
                      child: OutlinedButton.icon(
                        key: const ValueKey<String>(
                          'news_composer_add_page_btn',
                        ),
                        onPressed: () {
                          setSheetState(() {
                            final hCtrl = TextEditingController();
                            final bCtrl = TextEditingController();
                            pageHeadCtrls.add(hCtrl);
                            pageBodyCtrls.add(bCtrl);
                            allCtrls
                              ..add(hCtrl)
                              ..add(bCtrl);
                          });
                        },
                        icon: const Icon(Icons.note_add_outlined, size: 18),
                        label: const Text('Add Page'),
                      ),
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      key: const ValueKey<String>('submit_news_article_btn'),
                      label:
                          model.canModerateSocial
                              ? 'Publish Edition'
                              : 'Submit for Faculty Review',
                      icon: Icons.send_outlined,
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final drafts = <NewsPageDraft>[
                          for (var i = 0; i < pageBodyCtrls.length; i++)
                            NewsPageDraft(
                              pageNumber: i + 1,
                              headline:
                                  pageHeadCtrls[i].text.trim().isEmpty
                                      ? 'Page ${i + 1}'
                                      : pageHeadCtrls[i].text.trim(),
                              body: pageBodyCtrls[i].text.trim(),
                            ),
                        ];
                        final created = await model.submitNewsArticle(
                          headline: headlineCtrl.text,
                          summary: summaryCtrl.text,
                          edition: edition,
                          pages: drafts,
                        );
                        if (created != null && sheetCtx.mounted) {
                          Navigator.of(sheetCtx).pop();
                        }
                      },
                    ),
                  ],
                ),
              );
            },
          ),
        );
      },
    );
  }

  Widget _buildErrorStrip(BuildContext context, String message) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    return Semantics(
      container: true,
      liveRegion: true,
      child: DecoratedBox(
        decoration: BoxDecoration(
          color: scheme.errorContainer,
          borderRadius: BorderRadius.circular(12),
        ),
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
          child: Text(
            message,
            style: theme.textTheme.bodySmall?.copyWith(
              color: scheme.onErrorContainer,
              fontWeight: FontWeight.w600,
            ),
          ),
        ),
      ),
    );
  }

  static Future<String?> _openRevisionNoteDialog(BuildContext context) async {
    final ctrl = TextEditingController();
    final formKey = GlobalKey<FormState>();
    final result = await showDialog<String>(
      context: context,
      builder:
          (dlgCtx) => AlertDialog(
            title: const Text('Return Article for Revision'),
            content: Form(
              key: formKey,
              child: TextFormField(
                controller: ctrl,
                autofocus: true,
                maxLines: 3,
                validator:
                    (v) =>
                        (v == null || v.trim().isEmpty)
                            ? 'Enter a brief note for the author.'
                            : null,
                decoration: const InputDecoration(
                  labelText: 'Revision note for author',
                  hintText: 'Explain what should be updated before publishing.',
                  border: OutlineInputBorder(),
                ),
              ),
            ),
            actions: [
              TextButton(
                style: TextButton.styleFrom(minimumSize: const Size(48, 48)),
                onPressed: () => Navigator.of(dlgCtx).pop(null),
                child: const Text('Cancel'),
              ),
              FilledButton(
                style: FilledButton.styleFrom(minimumSize: const Size(48, 48)),
                onPressed: () {
                  if (!(formKey.currentState?.validate() ?? false)) return;
                  Navigator.of(dlgCtx).pop(ctrl.text.trim());
                },
                child: const Text('Send Note'),
              ),
            ],
          ),
    );
    ctrl.dispose();
    return result;
  }

  static String _formatIsoLabel(String? iso) {
    if (iso == null || iso.isEmpty) return 'Recent';
    final parsed = DateTime.tryParse(iso);
    if (parsed == null) return iso;
    return '${parsed.year}-${parsed.month.toString().padLeft(2, '0')}-${parsed.day.toString().padLeft(2, '0')}';
  }
}

class _SheetControllersScope extends StatefulWidget {
  const _SheetControllersScope({
    required this.controllers,
    required this.child,
  });

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_SheetControllersScope> createState() => _SheetControllersScopeState();
}

class _SheetControllersScopeState extends State<_SheetControllersScope> {
  @override
  void dispose() {
    for (final c in widget.controllers) {
      c.dispose();
    }
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => widget.child;
}
