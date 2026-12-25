import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';
import 'package:url_launcher/url_launcher.dart';

import '../../app/routes.dart';
import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/dms/mock_dms_api.dart';
import '../../core/learning/learning_engine_api.dart';
import '../../core/learning/learning_engine_models.dart';
import '../../core/learning/mock_learning_engine_api.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';
import '../dms/entity_document_vault.dart';
import 'learning_hub_view_model.dart';
import 'lesson_planner_section.dart';
import 'live_classroom_stage_sheet.dart';
import 'timed_quiz_arena_sheet.dart';
import 'video_pop_quiz_player_sheet.dart';

class LearningHubView extends StatefulWidget {
  const LearningHubView({
    required this.authApi,
    required this.opsApi,
    this.learningEngineApi,
    this.dmsApi,
    this.filePicker,
    this.fileDownloader,
    this.diagnostics = const NoopDiagnostics(),
    this.embedded = false,
    super.key,
  });

  final AuthApi authApi;
  final OpsApi opsApi;
  final LearningEngineApi? learningEngineApi;
  final DmsApi? dmsApi;
  final FilePickerAdapter? filePicker;
  final FileDownloadAdapter? fileDownloader;
  final Diagnostics diagnostics;
  final bool embedded;

  @override
  State<LearningHubView> createState() => _LearningHubViewState();
}

class _LearningHubViewState extends State<LearningHubView> {
  final _libSearchCtrl = TextEditingController();
  final _convTurnCtrl = TextEditingController();

  late final LearningEngineApi _learningApi =
      widget.learningEngineApi ??
      MockLearningEngineApi(authApi: widget.authApi, opsApi: widget.opsApi);
  late final DmsApi _dmsApi =
      widget.dmsApi ?? MockDmsApi(authApi: widget.authApi);
  late final FilePickerAdapter _filePicker =
      widget.filePicker ?? MemoryFilePickerAdapter();
  late final FileDownloadAdapter _fileDownloader =
      widget.fileDownloader ?? MemoryFileDownloadAdapter();

  int? _selectedAssignmentVaultId;

  @override
  void dispose() {
    _libSearchCtrl.dispose();
    _convTurnCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<LearningHubViewModel>.reactive(
      viewModelBuilder:
          () => LearningHubViewModel(
            widget.authApi,
            widget.opsApi,
            _learningApi,
            widget.diagnostics,
          ),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        return AppPageScaffold(
          appBar:
              widget.embedded
                  ? null
                  : AppBar(title: const Text('Learning Hub')),
          title: widget.embedded ? 'Learning Hub' : null,
          subtitle:
              'Assignments, live sessions, lesson plans, and study materials',
          onRefresh: model.load,
          actions: [
            OutlinedButton.icon(
              onPressed: () => Navigator.of(context).pushNamed(AppRoutes.exams),
              icon: const Icon(Icons.quiz_outlined, size: 18),
              label: const Text('Exams'),
            ),
            OutlinedButton.icon(
              onPressed:
                  () => Navigator.of(context).pushNamed(AppRoutes.feedback),
              icon: const Icon(Icons.thumbs_up_down_outlined, size: 18),
              label: const Text('Feedback'),
            ),
            ..._buildSectionHeaderActions(context, model),
          ],
          body: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              AyaUnderlineTabs(
                horizontalPadding: 0,
                selectedKey: model.section.name,
                onSelected: (key) {
                  if (model.isBusy) return;
                  final match =
                      LearningSection.values
                          .where((s) => s.name == key)
                          .firstOrNull;
                  if (match != null) {
                    unawaited(model.setSection(match));
                  }
                },
                tabs: const [
                  AyaUnderlineTab(key: 'assignments', label: 'Assignments'),
                  AyaUnderlineTab(key: 'sessions', label: 'Sessions'),
                  AyaUnderlineTab(key: 'library', label: 'Library'),
                  AyaUnderlineTab(key: 'quizzes', label: 'Quizzes'),
                  AyaUnderlineTab(key: 'videos', label: 'Videos & Pop-Quizzes'),
                  AyaUnderlineTab(key: 'conversations', label: 'Conversations'),
                  AyaUnderlineTab(key: 'flashcards', label: 'Flashcards'),
                  AyaUnderlineTab(
                    key: 'plansAndBadges',
                    label: 'Plans & Badges',
                  ),
                ],
              ),
              const SizedBox(height: 16),
              if (model.errorMessage != null)
                AppErrorState(
                  title: 'Learning hub unavailable',
                  message: model.errorMessage!,
                  onRetry: model.load,
                )
              else if (model.isBusy && !model.hasLoaded)
                const AppSkeletonList(label: 'Loading learning content')
              else
                _buildBody(context, model),
            ],
          ),
        );
      },
    );
  }

  List<Widget> _buildSectionHeaderActions(
    BuildContext context,
    LearningHubViewModel model,
  ) {
    return switch (model.section) {
      LearningSection.assignments when model.canWriteAcademic => [
        AppButton(
          label: 'New Assignment',
          icon: Icons.add,
          onPressed: () => unawaited(_openCreateAssignment(context, model)),
        ),
      ],
      LearningSection.sessions when model.canWriteAcademic => [
        AppButton(
          label: 'New Session',
          icon: Icons.add,
          onPressed: () => unawaited(_openCreateSession(context, model)),
        ),
      ],
      LearningSection.library when model.canWriteAcademic => [
        AppButton(
          label: 'Add Library Content',
          icon: Icons.add,
          onPressed: () => unawaited(_openLibraryCmsSheet(context, model)),
        ),
      ],
      LearningSection.quizzes => [
        OutlinedButton.icon(
          onPressed:
              () => unawaited(
                showQuizLeaderboardSheet(
                  context: context,
                  rows: model.quizLeaderboard,
                ),
              ),
          icon: const Icon(Icons.leaderboard_outlined, size: 18),
          label: const Text('Quiz Leaderboard'),
        ),
        if (model.canWriteAcademic)
          AppButton(
            label: 'Create Quiz',
            icon: Icons.add,
            onPressed:
                () => unawaited(
                  showQuizBuilderSheet(context: context, model: model),
                ),
          ),
      ],
      LearningSection.videos => [
        OutlinedButton.icon(
          onPressed:
              () => unawaited(
                showPopQuizLeaderboardSheet(
                  context: context,
                  rows: model.videoLeaderboard,
                ),
              ),
          icon: const Icon(Icons.leaderboard_outlined, size: 18),
          label: const Text('Pop-Quiz Leaderboard'),
        ),
        if (model.canWriteAcademic)
          AppButton(
            label: 'New Video Lecture',
            icon: Icons.video_call_outlined,
            onPressed:
                () => unawaited(
                  showVideoLectureBuilderSheet(context: context, model: model),
                ),
          ),
      ],
      LearningSection.conversations => [
        OutlinedButton.icon(
          onPressed:
              () =>
                  unawaited(_openConversationLeaderboardSheet(context, model)),
          icon: const Icon(Icons.leaderboard_outlined, size: 18),
          label: const Text('Game Leaderboard'),
        ),
        if (model.canWriteAcademic)
          OutlinedButton.icon(
            onPressed:
                () => unawaited(_openCreatePromptBankSheet(context, model)),
            icon: const Icon(Icons.spellcheck_outlined, size: 18),
            label: const Text('Add Word Prompt'),
          ),
        AppButton(
          label: 'New Game',
          icon: Icons.sports_esports_outlined,
          onPressed: () => unawaited(_openCreateGame(context, model)),
        ),
      ],
      LearningSection.flashcards when model.canWriteAcademic => [
        AppButton(
          label: 'New Flashcard',
          icon: Icons.add,
          onPressed: () => unawaited(_openCreateFlashcardSheet(context, model)),
        ),
      ],
      _ => const <Widget>[],
    };
  }

  Widget _buildBody(BuildContext context, LearningHubViewModel model) {
    return switch (model.section) {
      LearningSection.assignments => _buildAssignmentsSection(context, model),
      LearningSection.sessions => _buildSessionsSection(context, model),
      LearningSection.library => _buildLibrarySection(context, model),
      LearningSection.quizzes => _buildQuizzesSection(context, model),
      LearningSection.videos => _buildVideosSection(context, model),
      LearningSection.conversations => _buildConversationsSection(
        context,
        model,
      ),
      LearningSection.flashcards => _buildFlashcardsSection(context, model),
      LearningSection.plansAndBadges => LessonPlannerAndBadgesSection(
        model: model,
      ),
    };
  }

  // ===========================================================================
  // S2.9 4-Tab Assignments & Per-Student Grading
  // ===========================================================================

  Widget _buildAssignmentsSection(
    BuildContext context,
    LearningHubViewModel model,
  ) {
    if (model.assignments.isEmpty) {
      return const AppEmptyState(
        title: 'No assignments posted',
        message: 'Homework and submission status appear here.',
        icon: Icons.assignment_outlined,
      );
    }

    final activeAssignmentId =
        _selectedAssignmentVaultId ?? model.assignments.first.assignmentId;
    final visible = model.filteredAssignments;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            ChoiceChip(
              label: const Text('Active'),
              selected: model.assignmentTab == AssignmentLifecycleTab.active,
              onSelected:
                  (_) => unawaited(
                    model.setAssignmentTab(AssignmentLifecycleTab.active),
                  ),
            ),
            ChoiceChip(
              label: const Text('Submitted'),
              selected: model.assignmentTab == AssignmentLifecycleTab.submitted,
              onSelected:
                  (_) => unawaited(
                    model.setAssignmentTab(AssignmentLifecycleTab.submitted),
                  ),
            ),
            ChoiceChip(
              label: const Text('Graded'),
              selected: model.assignmentTab == AssignmentLifecycleTab.graded,
              onSelected:
                  (_) => unawaited(
                    model.setAssignmentTab(AssignmentLifecycleTab.graded),
                  ),
            ),
            if (model.canWriteAcademic)
              ChoiceChip(
                label: const Text('Manage / Grade Submissions'),
                selected:
                    model.assignmentTab == AssignmentLifecycleTab.manageGrading,
                onSelected:
                    (_) => unawaited(
                      model.setAssignmentTab(
                        AssignmentLifecycleTab.manageGrading,
                      ),
                    ),
              ),
          ],
        ),
        const SizedBox(height: 12),
        if (model.assignmentTab == AssignmentLifecycleTab.manageGrading)
          _buildAssignmentGradingPane(context, model)
        else if (visible.isEmpty)
          const AppEmptyState(
            title: 'No assignments in this tab',
            message: 'Switch tabs to view other homework stages.',
            icon: Icons.assignment_turned_in_outlined,
          )
        else
          for (final a in visible) ...[
            Card(
              child: Padding(
                padding: const EdgeInsets.all(12),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    ListTile(
                      contentPadding: EdgeInsets.zero,
                      title: Text(a.title),
                      subtitle: Text(
                        '${a.subjectTitle} • ${a.divName} • ${a.description}',
                      ),
                      onTap:
                          () => setState(
                            () => _selectedAssignmentVaultId = a.assignmentId,
                          ),
                      trailing: _buildAssignmentTrailing(context, model, a),
                    ),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        AppStatusBadge(label: 'Max ${a.maxGrade} pts'),
                        if (a.questionPaperId != null)
                          const AppStatusBadge(
                            label: 'Question Paper.pdf',
                            tone: AppStatusTone.primary,
                            icon: Icons.description_outlined,
                          ),
                        if (a.documentId != null)
                          const AppStatusBadge(
                            label: 'Attachment.pdf',
                            tone: AppStatusTone.primary,
                            icon: Icons.attach_file,
                          ),
                        if (a.submission?.teacherComment != null &&
                            a.submission!.teacherComment!.trim().isNotEmpty)
                          AppStatusBadge(
                            label: 'Feedback: ${a.submission!.teacherComment}',
                            tone: AppStatusTone.primary,
                          ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 8),
          ],
        const SizedBox(height: 12),
        EntityDocumentVault(
          authApi: widget.authApi,
          dmsApi: _dmsApi,
          filePicker: _filePicker,
          fileDownloader: _fileDownloader,
          entityType: 'assignment',
          entityId: activeAssignmentId,
          entityLabel: 'Assignment Attachments (#$activeAssignmentId)',
          defaultScope: DmsVisibilityScope.division,
          diagnostics: widget.diagnostics,
        ),
      ],
    );
  }

  Widget? _buildAssignmentTrailing(
    BuildContext context,
    LearningHubViewModel model,
    AssignmentRecord a,
  ) {
    final sub = a.submission;
    if (sub?.checked == true) {
      return AppStatusBadge(
        label:
            '${sub!.marksObtained ?? 0}/${sub.maxMarks} (${sub.gradeLabel ?? 'Graded'})',
        tone: AppStatusTone.primary,
      );
    }
    if (sub?.completed == true) {
      return const AppStatusBadge(
        label: 'Submitted',
        tone: AppStatusTone.primary,
      );
    }
    if (model.canSubmitAssignment) {
      return OutlinedButton(
        onPressed:
            () => unawaited(
              _openSubmitAssignment(context, model, a.assignmentId),
            ),
        child: const Text('Submit'),
      );
    }
    return null;
  }

  Widget _buildAssignmentGradingPane(
    BuildContext context,
    LearningHubViewModel model,
  ) {
    final bundle = model.gradingBundle;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            for (final a in model.assignments)
              ChoiceChip(
                label: Text(a.title),
                selected: model.selectedGradingAssignmentId == a.assignmentId,
                onSelected:
                    (_) => unawaited(
                      model.selectGradingAssignment(a.assignmentId),
                    ),
              ),
          ],
        ),
        const SizedBox(height: 12),
        if (model.isLoadingSubmissions)
          const AppSkeletonList(label: 'Loading student submissions')
        else if (bundle == null || bundle.submissions.isEmpty)
          const AppEmptyState(
            title: 'No student roster entries',
            message: 'Student submissions for this assignment appear here.',
            icon: Icons.grading_outlined,
          )
        else ...[
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              AppStatusBadge(
                label: 'Roster: ${bundle.summary.totalStudents}',
                tone: AppStatusTone.neutral,
              ),
              AppStatusBadge(
                label: 'Submitted: ${bundle.summary.submitted}',
                tone: AppStatusTone.primary,
              ),
              AppStatusBadge(
                label: 'Graded: ${bundle.summary.graded}',
                tone: AppStatusTone.primary,
              ),
              AppStatusBadge(
                label: 'Pending: ${bundle.summary.pendingSubmission}',
                tone: AppStatusTone.warning,
              ),
            ],
          ),
          const SizedBox(height: 12),
          if (model.canWriteAcademic &&
              bundle.submissions.any((s) => s.submissionId != null))
            Align(
              alignment: Alignment.centerLeft,
              child: FilledButton.icon(
                onPressed: () {
                  final firstGradable = bundle.submissions.indexWhere(
                    (s) => s.submissionId != null,
                  );
                  if (firstGradable >= 0) {
                    unawaited(
                      _openGradeSubmissionSheet(
                        context,
                        model,
                        bundle.assignmentId,
                        bundle.submissions[firstGradable],
                        allSubmissions: bundle.submissions,
                        initialIndex: firstGradable,
                      ),
                    );
                  }
                },
                icon: const Icon(Icons.speed_outlined, size: 18),
                label: const Text('Open SpeedGrader'),
              ),
            ),
          if (model.canWriteAcademic &&
              bundle.submissions.any((s) => s.submissionId != null))
            const SizedBox(height: 12),
          for (var i = 0; i < bundle.submissions.length; i++) ...[
            () {
              final sub = bundle.submissions[i];
              return Card(
                child: ListTile(
                  leading: AppStatusBadge(
                    label:
                        sub.rollNumber != null
                            ? 'Roll #${sub.rollNumber}'
                            : '#${sub.studentId}',
                  ),
                  title: Text(sub.studentName),
                  subtitle: Text(
                    [
                      'Status: ${sub.status}',
                      if (sub.marksObtained != null)
                        'Score: ${sub.marksObtained}/${sub.maxMarks} (${sub.gradeLabel ?? '-'})',
                      if (sub.teacherFeedback != null &&
                          sub.teacherFeedback!.isNotEmpty)
                        'Remarks: ${sub.teacherFeedback}',
                    ].join(' • '),
                  ),
                  trailing:
                      model.canWriteAcademic && sub.submissionId != null
                          ? OutlinedButton.icon(
                            onPressed:
                                () => unawaited(
                                  _openGradeSubmissionSheet(
                                    context,
                                    model,
                                    bundle.assignmentId,
                                    sub,
                                    allSubmissions: bundle.submissions,
                                    initialIndex: i,
                                  ),
                                ),
                            icon: const Icon(
                              Icons.rate_review_outlined,
                              size: 16,
                            ),
                            label: Text(sub.checked ? 'Update Grade' : 'Grade'),
                          )
                          : AppStatusBadge(
                            label: sub.checked ? 'Graded' : sub.status,
                            tone:
                                sub.checked
                                    ? AppStatusTone.primary
                                    : AppStatusTone.neutral,
                          ),
                ),
              );
            }(),
            const SizedBox(height: 8),
          ],
        ],
      ],
    );
  }

  // ===========================================================================
  // S2.6 Live Classrooms (`LiveKit` + External Links)
  // ===========================================================================

  static String _displaySessionProviderLabel(LiveClassroomSession session) =>
      session.meetingProvider == 'livekit'
          ? 'Live Video Classroom'
          : session.providerLabel;

  Widget _buildSessionsSection(
    BuildContext context,
    LearningHubViewModel model,
  ) {
    if (model.sessions.isEmpty) {
      return const AppEmptyState(
        title: 'No planned sessions',
        message:
            'Live Video Classroom sessions and external meeting links appear here.',
        icon: Icons.videocam_outlined,
      );
    }

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        for (final s in model.sessions) ...[
          Card(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Wrap(
                    alignment: WrapAlignment.spaceBetween,
                    crossAxisAlignment: WrapCrossAlignment.center,
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      Text(
                        s.title,
                        style: Theme.of(context).textTheme.titleMedium
                            ?.copyWith(fontWeight: FontWeight.w600),
                      ),
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        children: [
                          AppStatusBadge(
                            label: _displaySessionProviderLabel(s),
                            tone: AppStatusTone.primary,
                            icon: Icons.video_camera_front_outlined,
                          ),
                          AppStatusBadge(
                            label: s.chatActive ? 'Chat Open' : 'Chat Locked',
                            tone:
                                s.chatActive
                                    ? AppStatusTone.primary
                                    : AppStatusTone.warning,
                          ),
                        ],
                      ),
                    ],
                  ),
                  const SizedBox(height: 8),
                  Text(
                    '${s.subjectTitle} • ${s.divName} • ${s.sessionDate ?? ''} • ${s.description}',
                    style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                      color: Theme.of(context).colorScheme.onSurfaceVariant,
                    ),
                  ),
                  const SizedBox(height: 12),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      AppButton(
                        label: 'Join Live Classroom',
                        icon: Icons.videocam_outlined,
                        onPressed:
                            () => unawaited(
                              showLiveClassroomStageSheet(
                                context: context,
                                session: s,
                                model: model,
                              ),
                            ),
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
    );
  }

  // ===========================================================================
  // S2.5 4-Tab Digital Library & Content CMS
  // ===========================================================================

  Widget _buildLibrarySection(
    BuildContext context,
    LearningHubViewModel model,
  ) {
    const tabs = <(String, String, IconData)>[
      ('book', 'Books', Icons.menu_book_outlined),
      ('video', 'Videos', Icons.play_circle_outline),
      ('app', 'Apps', Icons.apps_outlined),
      ('game', 'Games', Icons.extension_outlined),
    ];

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        AppSearchFilterBar(
          controller: _libSearchCtrl,
          hintText: 'Search curated books, videos, apps, and games',
          onChanged: (q) => unawaited(model.setLibraryFilter(query: q)),
          filters: [
            for (final tab in tabs)
              ChoiceChip(
                label: Text(tab.$2),
                selected: model.libraryTypeTab == tab.$1,
                onSelected:
                    (_) => unawaited(model.setLibraryFilter(type: tab.$1)),
              ),
            FilterChip(
              label: const Text('Kid-Friendly'),
              selected: model.isJuniorKids || model.libraryKidFriendlyOnly,
              onSelected:
                  model.isJuniorKids
                      ? null
                      : (v) =>
                          unawaited(model.setLibraryFilter(kidFriendlyOnly: v)),
            ),
          ],
        ),
        const SizedBox(height: 12),
        if (model.libraryItems.isEmpty)
          const AppEmptyState(
            title: 'No library resources found',
            message: 'Try switching tabs or clearing your search query.',
            icon: Icons.local_library_outlined,
          )
        else
          for (final item in model.libraryItems) ...[
            Card(
              child: Padding(
                padding: const EdgeInsets.all(12),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    ListTile(
                      contentPadding: EdgeInsets.zero,
                      leading: Icon(switch (item.type) {
                        'video' => Icons.play_circle_outline,
                        'app' => Icons.apps_outlined,
                        'game' => Icons.sports_esports_outlined,
                        _ => Icons.book_outlined,
                      }),
                      title: Text(item.title),
                      subtitle: Text(
                        '${item.subjectTitle} • ${item.author}\n${item.description}',
                      ),
                      isThreeLine: true,
                      onTap:
                          () =>
                              unawaited(_openLibraryReaderSheet(context, item)),
                    ),
                    Wrap(
                      alignment: WrapAlignment.spaceBetween,
                      crossAxisAlignment: WrapCrossAlignment.center,
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        Wrap(
                          spacing: 8,
                          runSpacing: 8,
                          children: [
                            AppStatusBadge(label: item.type.toUpperCase()),
                            if (item.kidFriendly)
                              const AppStatusBadge(
                                label: 'Kid-Friendly',
                                tone: AppStatusTone.primary,
                                icon: Icons.verified_user_outlined,
                              ),
                            if (item.meta != null && item.meta!.isNotEmpty)
                              AppStatusBadge(label: item.meta!),
                          ],
                        ),
                        Wrap(
                          spacing: 8,
                          runSpacing: 8,
                          children: [
                            OutlinedButton.icon(
                              onPressed:
                                  () => unawaited(
                                    _openLibraryReaderSheet(context, item),
                                  ),
                              icon: const Icon(Icons.launch_outlined, size: 16),
                              label: Text(
                                item.type == 'book' ? 'Read' : 'Launch',
                              ),
                            ),
                            if (model.canWriteAcademic) ...[
                              IconButton(
                                tooltip: 'Edit Library Content',
                                onPressed:
                                    () => unawaited(
                                      _openLibraryCmsSheet(
                                        context,
                                        model,
                                        existing: item,
                                      ),
                                    ),
                                icon: const Icon(Icons.edit_outlined),
                              ),
                              IconButton(
                                constraints: const BoxConstraints(
                                  minWidth: 48,
                                  minHeight: 48,
                                ),
                                tooltip: 'Delete ${item.title}',
                                onPressed:
                                    () => unawaited(
                                      _confirmDeleteContent(
                                        context,
                                        title: 'Delete Library Item?',
                                        message:
                                            'This removes "${item.title}" from the school library.',
                                        onConfirm:
                                            () => model.deleteLibraryItem(item),
                                      ),
                                    ),
                                icon: Icon(
                                  Icons.delete_outline,
                                  color: Theme.of(context).colorScheme.error,
                                ),
                              ),
                            ],
                          ],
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
    );
  }

  // ===========================================================================
  // S2.1 Timed Quiz Gameplay Engine & Leaderboard
  // ===========================================================================

  Widget _buildQuizzesSection(
    BuildContext context,
    LearningHubViewModel model,
  ) {
    final quizzes = model.quizzesBundle?.quizzes ?? const <QuizDeckSummary>[];

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            FilterChip(
              label: const Text('All Subjects'),
              selected:
                  model.quizSubjectFilter == null &&
                  model.quizChapterFilter == null,
              onSelected:
                  (_) => unawaited(
                    model.setQuizFilters(
                      clearSubject: true,
                      clearChapter: true,
                    ),
                  ),
            ),
            for (final sub in model.availableSubjects)
              FilterChip(
                label: Text(sub.$2),
                selected: model.quizSubjectFilter == sub.$1,
                onSelected:
                    (sel) => unawaited(
                      model.setQuizFilters(
                        subjectId: sel ? sub.$1 : null,
                        clearSubject: !sel,
                        clearChapter: true,
                      ),
                    ),
              ),
            for (final ch in model.availableChapters)
              FilterChip(
                label: Text('Ch: ${ch.chapterTitle}'),
                selected: model.quizChapterFilter == ch.chapterId,
                onSelected:
                    (sel) => unawaited(
                      model.setQuizFilters(
                        chapterId: sel ? ch.chapterId : null,
                        clearChapter: !sel,
                      ),
                    ),
              ),
          ],
        ),
        const SizedBox(height: 12),
        if (quizzes.isEmpty)
          const AppEmptyState(
            title: 'No timed quizzes available',
            message: 'Select another subject filter or create a new quiz deck.',
            icon: Icons.timer_outlined,
          )
        else
          for (final qz in quizzes) ...[
            Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Wrap(
                      alignment: WrapAlignment.spaceBetween,
                      crossAxisAlignment: WrapCrossAlignment.center,
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        Text(
                          '${qz.subjectTitle} • ${qz.chapterTitle}',
                          style: Theme.of(context).textTheme.labelMedium,
                        ),
                        Wrap(
                          spacing: 8,
                          children: [
                            AppStatusBadge(
                              label:
                                  '${qz.questionCount} Qs • ${qz.totalPoints} pts',
                              tone: AppStatusTone.primary,
                            ),
                            AppStatusBadge(
                              label: AppCountdownTimerPill.formatMmSs(
                                qz.timeLimitSeconds,
                              ),
                              icon: Icons.timer_outlined,
                            ),
                          ],
                        ),
                      ],
                    ),
                    const SizedBox(height: 8),
                    Text(
                      qz.title,
                      style: Theme.of(context).textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    if (qz.description.isNotEmpty) ...[
                      const SizedBox(height: 4),
                      Text(
                        qz.description,
                        style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                          color: Theme.of(context).colorScheme.onSurfaceVariant,
                        ),
                      ),
                    ],
                    const SizedBox(height: 12),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        AppButton(
                          label: 'Play Timed Quiz',
                          icon: Icons.play_arrow_rounded,
                          onPressed: () async {
                            final detail = await model.fetchQuizDetail(
                              qz.quizId,
                            );
                            if (!context.mounted || detail == null) return;
                            await showTimedQuizArenaSheet(
                              context: context,
                              detail: detail,
                              model: model,
                              onOpenLeaderboard:
                                  () => unawaited(
                                    showQuizLeaderboardSheet(
                                      context: context,
                                      rows: model.quizLeaderboard,
                                    ),
                                  ),
                            );
                          },
                        ),
                        if (model.canManageOwnContent)
                          OutlinedButton.icon(
                            onPressed:
                                () => unawaited(
                                  _confirmDeleteContent(
                                    context,
                                    title: 'Delete Quiz?',
                                    message:
                                        'This removes "${qz.title}" and its questions from student quizzes.',
                                    onConfirm:
                                        () => model.deleteQuizDeck(qz.quizId),
                                  ),
                                ),
                            icon: const Icon(Icons.delete_outline, size: 16),
                            label: const Text('Delete'),
                          ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 8),
          ],
        if (model.quizLeaderboard.isNotEmpty) ...[
          const SizedBox(height: 16),
          const AppSectionHeader(title: 'Quiz Leaderboard'),
          const SizedBox(height: 8),
          for (final lb in model.quizLeaderboard) ...[
            Card(
              child: ListTile(
                leading: AppStatusBadge(
                  label: '#${lb.rank}',
                  tone: AppStatusTone.primary,
                ),
                title: Text(lb.studentName),
                trailing: Text('${lb.points} pts'),
              ),
            ),
            const SizedBox(height: 8),
          ],
        ],
      ],
    );
  }

  // ===========================================================================
  // S2.2 Video Lectures + Timestamped Pop-Quizzes
  // ===========================================================================

  Widget _buildVideosSection(BuildContext context, LearningHubViewModel model) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            FilterChip(
              label: const Text('All Videos'),
              selected:
                  model.videoSubjectFilter == null && !model.videoMineOnly,
              onSelected:
                  (_) => unawaited(
                    model.setVideoFilters(clearSubject: true, mineOnly: false),
                  ),
            ),
            if (model.canWriteAcademic)
              FilterChip(
                label: const Text('My Videos'),
                selected: model.videoMineOnly,
                onSelected:
                    (v) => unawaited(model.setVideoFilters(mineOnly: v)),
              ),
            for (final sub in model.availableSubjects)
              FilterChip(
                label: Text(sub.$2),
                selected: model.videoSubjectFilter == sub.$1,
                onSelected:
                    (sel) => unawaited(
                      model.setVideoFilters(
                        subjectId: sel ? sub.$1 : null,
                        clearSubject: !sel,
                      ),
                    ),
              ),
          ],
        ),
        const SizedBox(height: 12),
        if (model.videoLectures.isEmpty)
          const AppEmptyState(
            title: 'No video lectures found',
            message:
                'Interactive lectures with timestamped pop-quiz checkpoints appear here.',
            icon: Icons.ondemand_video_outlined,
          )
        else
          for (final video in model.videoLectures) ...[
            Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Wrap(
                      alignment: WrapAlignment.spaceBetween,
                      crossAxisAlignment: WrapCrossAlignment.center,
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        Text(
                          '${video.subjectTitle} • ${video.chapterTitle} • ${video.teacherName}',
                          style: Theme.of(context).textTheme.labelMedium,
                        ),
                        Wrap(
                          spacing: 8,
                          children: [
                            AppStatusBadge(
                              label:
                                  '${video.checkpoints.length} Pop-Quiz Checkpoint(s)',
                              tone: AppStatusTone.primary,
                              icon: Icons.bolt_outlined,
                            ),
                            AppStatusBadge(
                              label: AppCountdownTimerPill.formatMmSs(
                                video.durationSeconds,
                              ),
                            ),
                          ],
                        ),
                      ],
                    ),
                    const SizedBox(height: 8),
                    Text(
                      video.title,
                      style: Theme.of(context).textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    if (video.description.isNotEmpty) ...[
                      const SizedBox(height: 4),
                      Text(
                        video.description,
                        style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                          color: Theme.of(context).colorScheme.onSurfaceVariant,
                        ),
                      ),
                    ],
                    const SizedBox(height: 12),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        AppButton(
                          label: 'Watch & Answer Checkpoints',
                          icon: Icons.play_circle_outline,
                          onPressed:
                              () => unawaited(
                                showVideoPopQuizPlayerSheet(
                                  context: context,
                                  lecture: video,
                                  model: model,
                                ),
                              ),
                        ),
                        if (model.canManageOwnContent)
                          OutlinedButton.icon(
                            onPressed:
                                () => unawaited(
                                  _confirmDeleteContent(
                                    context,
                                    title: 'Delete Video Lecture?',
                                    message:
                                        'This removes "${video.title}" and its quiz stops.',
                                    onConfirm:
                                        () => model.deleteVideoLecture(
                                          video.videoLectureId,
                                        ),
                                  ),
                                ),
                            icon: const Icon(Icons.delete_outline, size: 16),
                            label: const Text('Delete'),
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
    );
  }

  // ===========================================================================
  // S2.4 Playable Turn-Based Conversation Games
  // ===========================================================================

  Widget _buildConversationsSection(
    BuildContext context,
    LearningHubViewModel model,
  ) {
    final conv = model.conversationsBundle;
    if (conv == null) {
      return const AppEmptyState(
        title: 'No conversation games',
        message: 'Start a word challenge game with your class.',
        icon: Icons.chat_bubble_outline,
      );
    }

    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final activeGame = model.activeConversationGame;
    final turn = activeGame?.activeTurn;
    final lastOutcome = model.lastTurnOutcome;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        const AppSectionHeader(title: 'Active Conversation Games'),
        const SizedBox(height: 8),
        if (conv.games.isEmpty)
          const Text('No games open yet. Tap "New Game" to start.')
        else
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              for (final g in conv.games)
                ChoiceChip(
                  label: Text('${g.title} (${g.players.length}p)'),
                  selected:
                      activeGame?.conversationGameId == g.conversationGameId,
                  onSelected:
                      (_) => unawaited(
                        model.selectConversationGame(g.conversationGameId),
                      ),
                ),
            ],
          ),
        if (activeGame != null) ...[
          const SizedBox(height: 16),
          Card(
            child: Padding(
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
                        'Word Prompt Arena • ${activeGame.title}',
                        style: theme.textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                      AppStatusBadge(
                        label: activeGame.isClosed ? 'Closed' : 'Open Match',
                        tone:
                            activeGame.isClosed
                                ? AppStatusTone.neutral
                                : AppStatusTone.primary,
                      ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  if (turn != null)
                    DecoratedBox(
                      decoration: BoxDecoration(
                        color: scheme.primaryContainer,
                        borderRadius: BorderRadius.circular(12),
                      ),
                      child: Padding(
                        padding: const EdgeInsets.all(16),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Wrap(
                              spacing: 8,
                              runSpacing: 8,
                              children: [
                                AppStatusBadge(
                                  label: 'Target Word: ${turn.word}',
                                  tone: AppStatusTone.primary,
                                  icon: Icons.auto_awesome_outlined,
                                ),
                                AppStatusBadge(label: turn.type),
                                if (turn.activePlayerName.isNotEmpty)
                                  AppStatusBadge(
                                    label: 'Up Next: ${turn.activePlayerName}',
                                  ),
                              ],
                            ),
                            if (turn.hint != null &&
                                turn.hint!.trim().isNotEmpty) ...[
                              const SizedBox(height: 8),
                              Text(
                                'Hint: ${turn.hint}',
                                style: theme.textTheme.bodyMedium?.copyWith(
                                  color: scheme.onPrimaryContainer,
                                ),
                              ),
                            ],
                          ],
                        ),
                      ),
                    ),
                  if (lastOutcome != null) ...[
                    const SizedBox(height: 12),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        AppStatusBadge(
                          label:
                              lastOutcome.usedTargetWord
                                  ? 'Word-Match Bonus! +${lastOutcome.pointsAwarded} pts'
                                  : 'Turn Recorded (+${lastOutcome.pointsAwarded} pts)',
                          tone: AppStatusTone.primary,
                          icon: Icons.stars_outlined,
                        ),
                      ],
                    ),
                  ],
                  if (!activeGame.isClosed) ...[
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Compose Sentence Using Target Word',
                      controller: _convTurnCtrl,
                      maxLines: 2,
                    ),
                    const SizedBox(height: 12),
                    Align(
                      alignment: Alignment.centerRight,
                      child: AppButton(
                        label: 'Play Turn',
                        icon: Icons.send_outlined,
                        isBusy: model.isSaving,
                        onPressed: () async {
                          final text = _convTurnCtrl.text.trim();
                          if (text.isEmpty) return;
                          final out = await model.submitConversationTurn(
                            activeGame.conversationGameId,
                            text,
                          );
                          if (out != null) {
                            _convTurnCtrl.clear();
                          }
                        },
                      ),
                    ),
                  ],
                  if (activeGame.turnHistory.isNotEmpty) ...[
                    const SizedBox(height: 16),
                    const AppSectionHeader(title: 'Turn History Feed'),
                    const SizedBox(height: 8),
                    for (final h in activeGame.turnHistory) ...[
                      DecoratedBox(
                        decoration: BoxDecoration(
                          color: scheme.surfaceContainerLow,
                          borderRadius: BorderRadius.circular(10),
                          border: Border.all(color: scheme.outlineVariant),
                        ),
                        child: Padding(
                          padding: const EdgeInsets.all(12),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Wrap(
                                alignment: WrapAlignment.spaceBetween,
                                spacing: 8,
                                runSpacing: 4,
                                children: [
                                  Text(
                                    '${h.playerName} • Prompt "${h.word}"',
                                    style: theme.textTheme.labelMedium
                                        ?.copyWith(fontWeight: FontWeight.w700),
                                  ),
                                  AppStatusBadge(
                                    label:
                                        h.earnedWordMatchBonus
                                            ? '+${h.pointsAwarded} pts (Word Match)'
                                            : '+${h.pointsAwarded} pts',
                                    tone:
                                        h.earnedWordMatchBonus
                                            ? AppStatusTone.primary
                                            : AppStatusTone.neutral,
                                  ),
                                ],
                              ),
                              const SizedBox(height: 6),
                              Text(
                                h.responseText,
                                style: theme.textTheme.bodyMedium,
                              ),
                            ],
                          ),
                        ),
                      ),
                      const SizedBox(height: 8),
                    ],
                  ],
                ],
              ),
            ),
          ),
        ],
        const SizedBox(height: 16),
        const AppSectionHeader(title: 'Word Prompt Bank'),
        const SizedBox(height: 8),
        Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            for (final w in conv.wordBank)
              Chip(label: Text('${w.word} (${w.type})')),
          ],
        ),
      ],
    );
  }

  // ===========================================================================
  // S2.3 3D Flip-Card Flashcard Study Deck
  // ===========================================================================

  Widget _buildFlashcardsSection(
    BuildContext context,
    LearningHubViewModel model,
  ) {
    final card = model.currentFlashcard;
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            FilterChip(
              avatar: const Icon(Icons.star_outline_rounded, size: 16),
              label: const Text('Favorites Only'),
              selected: model.flashcardFavoritesOnly,
              onSelected:
                  (v) => unawaited(model.setFlashcardFilters(favoritesOnly: v)),
            ),
            FilterChip(
              label: const Text('All Chapters'),
              selected: model.flashcardChapterFilter == null,
              onSelected:
                  (_) =>
                      unawaited(model.setFlashcardFilters(clearChapter: true)),
            ),
            for (final ch in model.availableChapters)
              FilterChip(
                label: Text(ch.chapterTitle),
                selected: model.flashcardChapterFilter == ch.chapterId,
                onSelected:
                    (sel) => unawaited(
                      model.setFlashcardFilters(
                        chapterId: sel ? ch.chapterId : null,
                        clearChapter: !sel,
                      ),
                    ),
              ),
          ],
        ),
        const SizedBox(height: 16),
        if (card == null)
          AppEmptyState(
            title:
                model.flashcardFavoritesOnly
                    ? 'No favorite flashcards starred yet'
                    : 'No flashcards in this chapter',
            message:
                model.flashcardFavoritesOnly
                    ? 'Tap the star icon on any 3D flashcard to save it to Favorites.'
                    : 'Revision flashcards appear here.',
            icon: Icons.style_outlined,
          )
        else ...[
          AppFlipCard3D(
            key: ValueKey<int>(card.reviewId),
            isFlipped: model.isCurrentFlashcardFlipped,
            onFlipChanged: model.setCurrentFlashcardFlipped,
            subjectLabel: card.subjectTitle,
            chapterLabel: card.chapterTitle,
            cardIndexLabel:
                '${model.flashcardIndex + 1} / ${model.flashcards.length}',
            frontSideLabel: 'Prompt',
            backSideLabel: 'Answer',
            isFavorite: card.isFavorite,
            onFavoriteChanged:
                (desired) => unawaited(
                  model.toggleFlashcardFavorite(
                    card.reviewId,
                    desiredFavorite: desired,
                  ),
                ),
            front: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(
                  card.frontText,
                  style: theme.textTheme.headlineSmall?.copyWith(
                    fontWeight: FontWeight.w700,
                    color: scheme.onSurface,
                  ),
                ),
                if (card.hint != null && card.hint!.trim().isNotEmpty) ...[
                  const SizedBox(height: 12),
                  Text(
                    'Hint: ${card.hint}',
                    style: theme.textTheme.bodyMedium?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                  ),
                ],
              ],
            ),
            back: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(
                  card.backText,
                  style: theme.textTheme.titleLarge?.copyWith(
                    fontWeight: FontWeight.w600,
                    color: scheme.onSurface,
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(height: 16),
          Wrap(
            alignment: WrapAlignment.spaceBetween,
            crossAxisAlignment: WrapCrossAlignment.center,
            spacing: 8,
            runSpacing: 8,
            children: [
              OutlinedButton.icon(
                onPressed:
                    model.flashcards.length > 1
                        ? model.previousFlashcard
                        : null,
                icon: const Icon(Icons.chevron_left),
                label: const Text('Previous Card'),
              ),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  FilledButton.tonalIcon(
                    onPressed:
                        () => model.setCurrentFlashcardFlipped(
                          !model.isCurrentFlashcardFlipped,
                        ),
                    icon: const Icon(Icons.flip_outlined, size: 18),
                    label: Text(
                      model.isCurrentFlashcardFlipped
                          ? 'Show Prompt'
                          : 'Flip Card',
                    ),
                  ),
                  if (model.canManageOwnContent)
                    OutlinedButton.icon(
                      onPressed:
                          () => unawaited(
                            _confirmDeleteContent(
                              context,
                              title: 'Delete Flashcard?',
                              message:
                                  'This removes this flashcard from the deck.',
                              onConfirm:
                                  () => model.deleteFlashcard(card.reviewId),
                            ),
                          ),
                      icon: const Icon(Icons.delete_outline, size: 18),
                      label: const Text('Delete Card'),
                    ),
                ],
              ),
              OutlinedButton.icon(
                onPressed:
                    model.flashcards.length > 1 ? model.nextFlashcard : null,
                icon: const Icon(Icons.chevron_right),
                label: const Text('Next Card'),
              ),
            ],
          ),
        ],
      ],
    );
  }

  // ===========================================================================
  // Modal Sheets & Builders
  // ===========================================================================

  Future<void> _openCreateAssignment(
    BuildContext context,
    LearningHubViewModel model,
  ) async {
    await model.ensureStructureLoaded();
    if (!context.mounted) return;
    final divisions = model.availableDivisions;

    final ok = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'New Assignment',
      builder:
          (sheetCtx) => _CreateAssignmentForm(
            divisions: divisions,
            subjectsForDivision: model.subjectsForDivision,
            dmsApi: _dmsApi,
            filePicker: _filePicker,
            onSubmit:
                (divId, subjectId, title, desc, qpId, docId) =>
                    model.createAssignment(
                      schoolDivId: divId,
                      subjectId: subjectId,
                      title: title,
                      description: desc,
                      questionPaperId: qpId,
                      documentId: docId,
                    ),
          ),
    );

    if (ok == true && context.mounted) {
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(const SnackBar(content: Text('Assignment published.')));
    }
  }

  Future<void> _openSubmitAssignment(
    BuildContext context,
    LearningHubViewModel model,
    int assignmentId,
  ) async {
    final linkCtrl = TextEditingController();
    int? uploadedDocId;
    String? uploadedFilename;

    final ok = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Submit Assignment',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [linkCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  AppTextField(
                    label: 'Submission Link',
                    controller: linkCtrl,
                    hintText: 'Paste link or attach a DMS worksheet scan below',
                  ),
                  const SizedBox(height: 12),
                  OutlinedButton.icon(
                    onPressed: () async {
                      final picked = await _filePicker.pickDocument();
                      if (picked == null) return;
                      final doc = await _dmsApi.uploadDocument(
                        title: picked.filename,
                        category: 'assignment',
                        visibilityScope: DmsVisibilityScope.student,
                        entityType: 'assignment',
                        entityId: assignmentId,
                        filename: picked.filename,
                        bytes: picked.bytes,
                      );
                      setSheetState(() {
                        uploadedDocId = doc.documentId;
                        uploadedFilename = picked.filename;
                      });
                    },
                    icon: const Icon(Icons.upload_file_outlined),
                    label: Text(
                      uploadedFilename == null
                          ? 'Attach DMS Worksheet File'
                          : 'Attached: $uploadedFilename (#$uploadedDocId)',
                    ),
                  ),
                  const SizedBox(height: 16),
                  AppButton(
                    label: 'Submit',
                    expand: true,
                    onPressed: () async {
                      if (linkCtrl.text.trim().isEmpty &&
                          uploadedDocId == null) {
                        return;
                      }
                      final done = await model.submitAssignment(
                        assignmentId,
                        submissionLink:
                            linkCtrl.text.trim().isEmpty
                                ? null
                                : linkCtrl.text.trim(),
                        documentId: uploadedDocId,
                      );
                      if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(done);
                    },
                  ),
                ],
              );
            },
          ),
        );
      },
    );

    if (ok == true && context.mounted) {
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(const SnackBar(content: Text('Assignment submitted.')));
    }
  }

  Future<void> _openGradeSubmissionSheet(
    BuildContext context,
    LearningHubViewModel model,
    int assignmentId,
    RosterAssignmentSubmission submission, {
    List<RosterAssignmentSubmission> allSubmissions = const [],
    int initialIndex = 0,
  }) async {
    final queue = allSubmissions.where((s) => s.submissionId != null).toList();
    if (queue.isEmpty && submission.submissionId != null) {
      queue.add(submission);
    }
    var currentIdx = queue.indexWhere(
      (s) => s.submissionId == submission.submissionId,
    );
    if (currentIdx < 0) currentIdx = initialIndex.clamp(0, queue.length - 1);

    final marksCtrl = TextEditingController(
      text: '${queue[currentIdx].marksObtained ?? ''}',
    );
    final maxCtrl = TextEditingController(
      text: '${queue[currentIdx].maxMarks}',
    );
    final labelCtrl = TextEditingController(
      text: queue[currentIdx].gradeLabel ?? '',
    );
    final feedbackCtrl = TextEditingController(
      text: queue[currentIdx].teacherFeedback ?? '',
    );
    var requestResub = false;
    var gradedCount = 0;

    void loadSubmission(int index) {
      currentIdx = index;
      final s = queue[currentIdx];
      marksCtrl.text = s.marksObtained?.toString() ?? '';
      maxCtrl.text = '${s.maxMarks}';
      labelCtrl.text = s.gradeLabel ?? '';
      feedbackCtrl.text = s.teacherFeedback ?? '';
      requestResub = false;
    }

    const quickChips = <String>[
      'Clear work',
      'Show steps',
      'Check units',
      'Great effort',
    ];

    final ok = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'SpeedGrader',
      subtitle: 'Keyboard-fast 1-screen grading workstation',
      maxDialogWidth: 960,
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [marksCtrl, maxCtrl, labelCtrl, feedbackCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              final active = queue[currentIdx];
              final hasPrev = currentIdx > 0;
              final hasNext = currentIdx < queue.length - 1;

              Future<void> saveAndAdvance({required bool advance}) async {
                final marks = int.tryParse(marksCtrl.text.trim());
                final maxM =
                    int.tryParse(maxCtrl.text.trim()) ?? active.maxMarks;
                if (marks == null ||
                    marks < 0 ||
                    maxM <= 0 ||
                    marks > maxM ||
                    active.submissionId == null) {
                  ScaffoldMessenger.of(ctx).showSnackBar(
                    const SnackBar(
                      content: Text(
                        'Enter valid marks between 0 and max marks.',
                      ),
                    ),
                  );
                  return;
                }
                final saved = await model.gradeSubmission(
                  assignmentId: assignmentId,
                  submissionId: active.submissionId!,
                  marksObtained: marks,
                  maxMarks: maxM,
                  gradeLabel: labelCtrl.text,
                  teacherFeedback: feedbackCtrl.text,
                  requestResubmission: requestResub,
                );
                if (!saved || !ctx.mounted) return;
                gradedCount += 1;
                final refreshed = model.gradingBundle?.submissions;
                if (refreshed != null && refreshed.isNotEmpty) {
                  final nextQueue =
                      refreshed.where((s) => s.submissionId != null).toList();
                  if (nextQueue.isNotEmpty) {
                    queue
                      ..clear()
                      ..addAll(nextQueue);
                  }
                }
                final nextIdx = currentIdx + 1;
                if (advance && nextIdx < queue.length) {
                  setSheetState(() => loadSubmission(nextIdx));
                } else if (sheetCtx.mounted) {
                  Navigator.of(sheetCtx).pop(true);
                }
              }

              final previewPane = Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Row(
                        children: [
                          AppRoleAvatar(
                            name: active.studentName,
                            role: AyaRoleThemeId.student,
                          ),
                          const SizedBox(width: 12),
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  active.studentName,
                                  style: Theme.of(ctx).textTheme.titleMedium
                                      ?.copyWith(fontWeight: FontWeight.w700),
                                ),
                                Text(
                                  'Status: ${active.status}',
                                  style: Theme.of(ctx).textTheme.bodySmall,
                                ),
                              ],
                            ),
                          ),
                          if (active.rollNumber != null)
                            AppStatusBadge(label: 'Roll #${active.rollNumber}'),
                        ],
                      ),
                      const SizedBox(height: 16),
                      DecoratedBox(
                        decoration: BoxDecoration(
                          color: Theme.of(ctx).colorScheme.surfaceContainerLow,
                          borderRadius: BorderRadius.circular(12),
                          border: Border.all(
                            color: Theme.of(ctx).colorScheme.outlineVariant,
                          ),
                        ),
                        child: Padding(
                          padding: const EdgeInsets.all(20),
                          child: Column(
                            children: [
                              Icon(
                                Icons.description_outlined,
                                size: 36,
                                color: Theme.of(ctx).colorScheme.primary,
                              ),
                              const SizedBox(height: 8),
                              Text(
                                (active.submissionLink ?? '').trim().isNotEmpty
                                    ? active.submissionLink!
                                    : 'No file link attached',
                                textAlign: TextAlign.center,
                                style: Theme.of(ctx).textTheme.bodyMedium,
                              ),
                            ],
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
              );

              final inspectorPane = Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Row(
                    children: [
                      Expanded(
                        child: AppTextField(
                          label: 'Marks',
                          controller: marksCtrl,
                          keyboardType: TextInputType.number,
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: AppTextField(
                          label: 'Max Marks',
                          controller: maxCtrl,
                          keyboardType: TextInputType.number,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Grade Label (e.g. A+, A, B+)',
                    controller: labelCtrl,
                  ),
                  const SizedBox(height: 12),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      for (final chip in quickChips)
                        ActionChip(
                          label: Text(chip),
                          onPressed: () {
                            final current = feedbackCtrl.text.trim();
                            feedbackCtrl.text =
                                current.isEmpty ? chip : '$current • $chip';
                          },
                        ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Teacher Feedback',
                    controller: feedbackCtrl,
                    maxLines: 3,
                  ),
                  const SizedBox(height: 8),
                  SwitchListTile.adaptive(
                    contentPadding: EdgeInsets.zero,
                    title: const Text('Request Resubmission'),
                    value: requestResub,
                    onChanged: (v) => setSheetState(() => requestResub = v),
                  ),
                  const SizedBox(height: 12),
                  AppButton(
                    label: hasNext ? 'Save & Next' : 'Save Grade',
                    icon: Icons.check_circle_outline,
                    expand: true,
                    isBusy: model.isSaving,
                    onPressed:
                        () => unawaited(saveAndAdvance(advance: hasNext)),
                  ),
                ],
              );

              return Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  if (queue.length > 1) ...[
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        TextButton.icon(
                          onPressed:
                              hasPrev && !model.isSaving
                                  ? () => setSheetState(
                                    () => loadSubmission(currentIdx - 1),
                                  )
                                  : null,
                          icon: const Icon(Icons.chevron_left),
                          label: const Text('Prev'),
                        ),
                        Text(
                          'Student ${currentIdx + 1} of ${queue.length}',
                          style: Theme.of(ctx).textTheme.labelLarge?.copyWith(
                            fontFeatures: const [FontFeature.tabularFigures()],
                          ),
                        ),
                        TextButton.icon(
                          onPressed:
                              hasNext && !model.isSaving
                                  ? () => setSheetState(
                                    () => loadSubmission(currentIdx + 1),
                                  )
                                  : null,
                          icon: const Icon(Icons.chevron_right),
                          label: const Text('Next'),
                        ),
                      ],
                    ),
                    const SizedBox(height: 8),
                  ],
                  LayoutBuilder(
                    builder: (layoutCtx, constraints) {
                      if (constraints.maxWidth >=
                          AyaBreakpoints.splitDetailMin) {
                        return Row(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Expanded(flex: 3, child: previewPane),
                            const SizedBox(width: 16),
                            Expanded(flex: 2, child: inspectorPane),
                          ],
                        );
                      }
                      return Column(
                        mainAxisSize: MainAxisSize.min,
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        children: [
                          previewPane,
                          const SizedBox(height: 12),
                          inspectorPane,
                        ],
                      );
                    },
                  ),
                ],
              );
            },
          ),
        );
      },
    );

    if ((ok == true || gradedCount > 0) && context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            gradedCount > 1
                ? 'Graded $gradedCount submissions.'
                : 'Submission graded.',
          ),
        ),
      );
    }
  }

  Future<void> _openCreateSession(
    BuildContext context,
    LearningHubViewModel model,
  ) async {
    await model.ensureStructureLoaded();
    if (!context.mounted) return;
    final divisions = model.availableDivisions;

    final ok = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Plan Session',
      builder:
          (sheetCtx) => _CreateSessionForm(
            divisions: divisions,
            subjectsForDivision: model.subjectsForDivision,
            onSubmit:
                (divId, subjectId, title, desc, provider, extUrl, chatActive) =>
                    model.createSession(
                      schoolDivId: divId,
                      subjectId: subjectId,
                      title: title,
                      description: desc,
                      meetingProvider: provider,
                      externalMeetingUrl: extUrl,
                      chatActive: chatActive,
                    ),
          ),
    );

    if (ok == true && context.mounted) {
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(const SnackBar(content: Text('Session created.')));
    }
  }

  Future<void> _openLibraryReaderSheet(
    BuildContext context,
    LibraryContentItem item,
  ) {
    return AppAdaptiveSheet.show<void>(
      context: context,
      title: item.title,
      subtitle: '${item.subjectTitle} • ${item.author}',
      builder: (ctx) {
        return Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                AppStatusBadge(label: item.type.toUpperCase()),
                if (item.kidFriendly)
                  const AppStatusBadge(
                    label: 'Kid-Friendly Verified',
                    tone: AppStatusTone.primary,
                  ),
                if (item.meta != null && item.meta!.isNotEmpty)
                  AppStatusBadge(label: item.meta!),
              ],
            ),
            const SizedBox(height: 12),
            Text(item.description, style: Theme.of(ctx).textTheme.bodyLarge),
            if (item.url != null && item.url!.trim().isNotEmpty) ...[
              const SizedBox(height: 16),
              AppButton(
                label: 'Open External Resource',
                icon: Icons.open_in_new,
                onPressed: () async {
                  final uri = Uri.tryParse(item.url!.trim());
                  final isAllowed =
                      uri != null &&
                      (uri.scheme.toLowerCase() == 'https' &&
                              uri.host.isNotEmpty ||
                          uri.scheme.toLowerCase() == 'http' &&
                              (uri.host.toLowerCase() == '127.0.0.1' ||
                                  uri.host.toLowerCase() == 'localhost'));
                  if (!isAllowed) {
                    if (!ctx.mounted) return;
                    ScaffoldMessenger.of(ctx).showSnackBar(
                      const SnackBar(
                        content: Text(
                          'External link blocked: insecure or unsupported URL.',
                        ),
                      ),
                    );
                    return;
                  }
                  await launchUrl(uri, mode: LaunchMode.externalApplication);
                },
              ),
            ],
          ],
        );
      },
    );
  }

  Future<void> _confirmDeleteContent(
    BuildContext context, {
    required String title,
    required String message,
    required Future<bool> Function() onConfirm,
  }) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder:
          (dialogCtx) => AppConfirmationDialog(
            title: title,
            message: message,
            cancelLabel: 'Cancel',
            confirmLabel: 'Delete',
            isDestructive: true,
            onCancel: () => Navigator.of(dialogCtx).pop(false),
            onConfirm: () => Navigator.of(dialogCtx).pop(true),
          ),
    );
    if (confirmed == true) {
      await onConfirm();
    }
  }

  Future<void> _openLibraryCmsSheet(
    BuildContext context,
    LearningHubViewModel model, {
    LibraryContentItem? existing,
  }) async {
    var selectedType = existing?.type ?? model.libraryTypeTab;
    var kidFriendly = existing?.kidFriendly ?? false;
    final titleCtrl = TextEditingController(text: existing?.title ?? '');
    final authorCtrl = TextEditingController(
      text: existing?.author ?? 'Aya Faculty',
    );
    final descCtrl = TextEditingController(text: existing?.description ?? '');
    final urlCtrl = TextEditingController(text: existing?.url ?? '');
    final metaCtrl = TextEditingController(text: existing?.meta ?? '');
    final formKey = GlobalKey<FormState>();

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: existing == null ? 'Add Library Content' : 'Edit Library Content',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [titleCtrl, authorCtrl, descCtrl, urlCtrl, metaCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    if (existing == null) ...[
                      Wrap(
                        spacing: 8,
                        children: [
                          for (final t in const <String>[
                            'book',
                            'video',
                            'app',
                            'game',
                          ])
                            ChoiceChip(
                              label: Text(t.toUpperCase()),
                              selected: selectedType == t,
                              onSelected:
                                  (_) => setSheetState(() => selectedType = t),
                            ),
                        ],
                      ),
                      const SizedBox(height: 12),
                    ],
                    AppTextField(
                      label: 'Resource Title',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Title is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Author / Studio',
                      controller: authorCtrl,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Summary / Description',
                      controller: descCtrl,
                      maxLines: 2,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'External / Resource URL',
                      controller: urlCtrl,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Metadata (Pages / Duration / Rating)',
                      controller: metaCtrl,
                    ),
                    SwitchListTile.adaptive(
                      contentPadding: EdgeInsets.zero,
                      title: const Text('Share with younger kids (under 10)'),
                      value: kidFriendly,
                      onChanged: (v) => setSheetState(() => kidFriendly = v),
                    ),
                    const SizedBox(height: 12),
                    AppButton(
                      label:
                          existing == null
                              ? 'Publish to Library'
                              : 'Save Changes',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final firstSubject =
                            model.availableSubjects.firstOrNull;
                        if (firstSubject == null) {
                          if (!sheetCtx.mounted) return;
                          ScaffoldMessenger.of(sheetCtx).showSnackBar(
                            const SnackBar(
                              content: Text(
                                'Add a subject in School Setup before publishing library items.',
                              ),
                            ),
                          );
                          return;
                        }
                        final ok = await model.saveLibraryItem(
                          existingItemId: existing?.itemId,
                          type: selectedType,
                          subjectId: firstSubject.$1,
                          title: titleCtrl.text,
                          description: descCtrl.text,
                          author: authorCtrl.text,
                          url: urlCtrl.text,
                          meta: metaCtrl.text,
                          kidFriendly: kidFriendly,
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

  Future<void> _openCreateGame(
    BuildContext context,
    LearningHubViewModel model,
  ) async {
    final titleCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();

    final ok = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'New Conversation Game',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [titleCtrl],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AppTextField(
                  label: 'Game Title',
                  controller: titleCtrl,
                  validator:
                      (v) =>
                          v == null || v.trim().isEmpty
                              ? 'Title is required'
                              : null,
                ),
                const SizedBox(height: 16),
                AppButton(
                  label: 'Start Game',
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final created = await model.createConversation(
                      titleCtrl.text,
                    );
                    if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(created);
                  },
                ),
              ],
            ),
          ),
        );
      },
    );

    if (ok == true && context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Conversation game started.')),
      );
    }
  }

  Future<void> _openCreatePromptBankSheet(
    BuildContext context,
    LearningHubViewModel model,
  ) async {
    final wordCtrl = TextEditingController();
    final typeCtrl = TextEditingController(text: 'Vocabulary');
    final hintCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Add Word Prompt to Bank',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [wordCtrl, typeCtrl, hintCtrl],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AppTextField(
                  label: 'Target Word',
                  controller: wordCtrl,
                  validator:
                      (v) =>
                          v == null || v.trim().isEmpty
                              ? 'Word is required'
                              : null,
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Category / Part of Speech',
                  controller: typeCtrl,
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Student Usage Hint',
                  controller: hintCtrl,
                  maxLines: 2,
                ),
                const SizedBox(height: 16),
                AppButton(
                  label: 'Save Prompt',
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final ok = await model.createConversationPrompt(
                      word: wordCtrl.text,
                      type: typeCtrl.text,
                      hint: hintCtrl.text,
                    );
                    if (ok && sheetCtx.mounted) Navigator.of(sheetCtx).pop();
                  },
                ),
              ],
            ),
          ),
        );
      },
    );
  }

  Future<void> _openConversationLeaderboardSheet(
    BuildContext context,
    LearningHubViewModel model,
  ) {
    return AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Conversation Game Leaderboard',
      subtitle: 'Top sentence builders and word-match bonus earners',
      builder: (ctx) {
        if (model.conversationLeaderboard.isEmpty) {
          return const AppEmptyState(
            title: 'No conversation scores yet',
            message: 'Play a word prompt turn to score points.',
            icon: Icons.chat_outlined,
          );
        }
        return Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            for (final r in model.conversationLeaderboard) ...[
              Card(
                child: ListTile(
                  leading: AppStatusBadge(
                    label: '#${r.rank}',
                    tone:
                        r.rank == 1
                            ? AppStatusTone.primary
                            : AppStatusTone.neutral,
                  ),
                  title: Text(r.fullName),
                  subtitle: Text('${r.gamesPlayed} game(s) • ${r.role}'),
                  trailing: Text(
                    '${r.totalPoints} pts',
                    style: Theme.of(ctx).textTheme.titleSmall?.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                ),
              ),
              const SizedBox(height: 8),
            ],
          ],
        );
      },
    );
  }

  Future<void> _openCreateFlashcardSheet(
    BuildContext context,
    LearningHubViewModel model,
  ) async {
    final chapters = model.availableChapters;
    var selectedChapter = chapters.first;
    final frontCtrl = TextEditingController();
    final backCtrl = TextEditingController();
    final hintCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'New 3D Study Flashcard',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [frontCtrl, backCtrl, hintCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    DropdownButtonFormField<int>(
                      initialValue: selectedChapter.chapterId,
                      decoration: const InputDecoration(
                        labelText: 'Subject & Chapter',
                      ),
                      items: [
                        for (final ch in chapters)
                          DropdownMenuItem<int>(
                            value: ch.chapterId,
                            child: Text(
                              '${ch.subjectTitle} • ${ch.chapterTitle}',
                            ),
                          ),
                      ],
                      onChanged: (nextId) {
                        if (nextId == null) return;
                        setSheetState(() {
                          selectedChapter = chapters.firstWhere(
                            (c) => c.chapterId == nextId,
                          );
                        });
                      },
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Front Prompt / Question',
                      controller: frontCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Front prompt is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Back Answer / Explanation',
                      controller: backCtrl,
                      maxLines: 3,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Back answer is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Optional Study Hint',
                      controller: hintCtrl,
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      label: 'Create Flashcard',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final ok = await model.createFlashcard(
                          subjectId: selectedChapter.subjectId,
                          chapterId: selectedChapter.chapterId,
                          frontText: frontCtrl.text,
                          backText: backCtrl.text,
                          hint: hintCtrl.text,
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
}

class _CreateAssignmentForm extends StatefulWidget {
  const _CreateAssignmentForm({
    required this.divisions,
    required this.subjectsForDivision,
    required this.dmsApi,
    required this.filePicker,
    required this.onSubmit,
  });

  final List<LearningDivisionOption> divisions;
  final List<StructureSubjectTeacher> Function(int? schoolDivId)
  subjectsForDivision;
  final DmsApi dmsApi;
  final FilePickerAdapter filePicker;
  final Future<bool> Function(
    int schoolDivId,
    int subjectId,
    String title,
    String description,
    int? questionPaperId,
    int? documentId,
  )
  onSubmit;

  @override
  State<_CreateAssignmentForm> createState() => _CreateAssignmentFormState();
}

class _CreateAssignmentFormState extends State<_CreateAssignmentForm> {
  final _formKey = GlobalKey<FormState>();
  final _titleCtrl = TextEditingController();
  final _descCtrl = TextEditingController();
  final _qpCtrl = TextEditingController();
  int? _selectedDivId;
  int? _selectedSubjectId;
  int? _attachedDocId;
  String? _attachedFilename;
  bool _submitting = false;

  @override
  void initState() {
    super.initState();
    _selectedDivId = widget.divisions.firstOrNull?.schoolDivId;
    _selectedSubjectId =
        widget.subjectsForDivision(_selectedDivId).firstOrNull?.subjectId;
  }

  @override
  void dispose() {
    _titleCtrl.dispose();
    _descCtrl.dispose();
    _qpCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final subjects = widget.subjectsForDivision(_selectedDivId);
    final divId = _selectedDivId;
    final subjectId = _selectedSubjectId;
    final hasTargets = divId != null && subjectId != null;

    return Form(
      key: _formKey,
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          if (widget.divisions.isNotEmpty) ...[
            DropdownButtonFormField<int>(
              isExpanded: true,
              initialValue: divId,
              decoration: const InputDecoration(labelText: 'Class & Division'),
              items: [
                for (final div in widget.divisions)
                  DropdownMenuItem<int>(
                    value: div.schoolDivId,
                    child: Text(div.label),
                  ),
              ],
              onChanged:
                  _submitting
                      ? null
                      : (nextDiv) {
                        if (nextDiv == null) return;
                        final nextSubjects = widget.subjectsForDivision(
                          nextDiv,
                        );
                        setState(() {
                          _selectedDivId = nextDiv;
                          _selectedSubjectId =
                              nextSubjects.firstOrNull?.subjectId;
                        });
                      },
            ),
            const SizedBox(height: 8),
          ],
          if (subjects.isNotEmpty) ...[
            DropdownButtonFormField<int>(
              key: ValueKey<int?>(divId),
              isExpanded: true,
              initialValue: subjectId,
              decoration: const InputDecoration(labelText: 'Subject'),
              items: [
                for (final sub in subjects)
                  DropdownMenuItem<int>(
                    value: sub.subjectId,
                    child: Text(sub.subjectTitle),
                  ),
              ],
              onChanged:
                  _submitting
                      ? null
                      : (nextSub) =>
                          setState(() => _selectedSubjectId = nextSub),
            ),
            const SizedBox(height: 8),
          ],
          AppTextField(
            label: 'Title',
            controller: _titleCtrl,
            enabled: !_submitting,
            validator:
                (v) =>
                    v == null || v.trim().isEmpty ? 'Title is required' : null,
          ),
          const SizedBox(height: 8),
          AppTextField(
            label: 'Description',
            controller: _descCtrl,
            maxLines: 2,
            enabled: !_submitting,
            validator:
                (v) =>
                    v == null || v.trim().isEmpty
                        ? 'Description is required'
                        : null,
          ),
          const SizedBox(height: 8),
          Row(
            children: [
              Expanded(
                child: AppTextField(
                  label: 'Question Paper ID (optional)',
                  controller: _qpCtrl,
                  keyboardType: TextInputType.number,
                  enabled: !_submitting,
                ),
              ),
              const SizedBox(width: 8),
              OutlinedButton.icon(
                onPressed:
                    _submitting
                        ? null
                        : () async {
                          final picked = await widget.filePicker.pickDocument();
                          if (picked == null) return;
                          final doc = await widget.dmsApi.uploadDocument(
                            title: picked.filename,
                            category: 'assignment',
                            visibilityScope: DmsVisibilityScope.division,
                            filename: picked.filename,
                            bytes: picked.bytes,
                          );
                          setState(() {
                            _attachedDocId = doc.documentId;
                            _attachedFilename = picked.filename;
                          });
                        },
                icon: const Icon(Icons.attach_file, size: 18),
                label: Text(
                  _attachedFilename == null
                      ? 'Attach DMS'
                      : 'DMS #$_attachedDocId',
                ),
              ),
            ],
          ),
          const SizedBox(height: 12),
          AppButton(
            label: 'Publish Assignment',
            expand: true,
            isBusy: _submitting,
            onPressed:
                !hasTargets
                    ? null
                    : () async {
                      if (!_formKey.currentState!.validate()) return;
                      setState(() => _submitting = true);
                      final qpId = int.tryParse(_qpCtrl.text.trim());
                      final ok = await widget.onSubmit(
                        divId,
                        subjectId,
                        _titleCtrl.text,
                        _descCtrl.text,
                        qpId,
                        _attachedDocId,
                      );
                      if (context.mounted) Navigator.of(context).pop(ok);
                    },
          ),
        ],
      ),
    );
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

class _CreateSessionForm extends StatefulWidget {
  const _CreateSessionForm({
    required this.divisions,
    required this.subjectsForDivision,
    required this.onSubmit,
  });

  final List<LearningDivisionOption> divisions;
  final List<StructureSubjectTeacher> Function(int? schoolDivId)
  subjectsForDivision;
  final Future<bool> Function(
    int schoolDivId,
    int subjectId,
    String title,
    String description,
    String meetingProvider,
    String? externalMeetingUrl,
    bool chatActive,
  )
  onSubmit;

  @override
  State<_CreateSessionForm> createState() => _CreateSessionFormState();
}

class _CreateSessionFormState extends State<_CreateSessionForm> {
  final _formKey = GlobalKey<FormState>();
  final _titleCtrl = TextEditingController();
  final _descCtrl = TextEditingController();
  final _extUrlCtrl = TextEditingController();
  int? _selectedDivId;
  int? _selectedSubjectId;
  String _provider = 'livekit';
  bool _chatActive = true;
  bool _submitting = false;

  @override
  void initState() {
    super.initState();
    _selectedDivId = widget.divisions.firstOrNull?.schoolDivId;
    _selectedSubjectId =
        widget.subjectsForDivision(_selectedDivId).firstOrNull?.subjectId;
  }

  @override
  void dispose() {
    _titleCtrl.dispose();
    _descCtrl.dispose();
    _extUrlCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final subjects = widget.subjectsForDivision(_selectedDivId);
    final divId = _selectedDivId;
    final subjectId = _selectedSubjectId;
    final hasTargets = divId != null && subjectId != null;

    return Form(
      key: _formKey,
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          if (widget.divisions.isNotEmpty) ...[
            DropdownButtonFormField<int>(
              isExpanded: true,
              initialValue: divId,
              decoration: const InputDecoration(labelText: 'Class & Division'),
              items: [
                for (final div in widget.divisions)
                  DropdownMenuItem<int>(
                    value: div.schoolDivId,
                    child: Text(div.label),
                  ),
              ],
              onChanged:
                  _submitting
                      ? null
                      : (nextDiv) {
                        if (nextDiv == null) return;
                        final nextSubjects = widget.subjectsForDivision(
                          nextDiv,
                        );
                        setState(() {
                          _selectedDivId = nextDiv;
                          _selectedSubjectId =
                              nextSubjects.firstOrNull?.subjectId;
                        });
                      },
            ),
            const SizedBox(height: 8),
          ],
          if (subjects.isNotEmpty) ...[
            DropdownButtonFormField<int>(
              key: ValueKey<int?>(divId),
              isExpanded: true,
              initialValue: subjectId,
              decoration: const InputDecoration(labelText: 'Subject'),
              items: [
                for (final sub in subjects)
                  DropdownMenuItem<int>(
                    value: sub.subjectId,
                    child: Text(sub.subjectTitle),
                  ),
              ],
              onChanged:
                  _submitting
                      ? null
                      : (nextSub) =>
                          setState(() => _selectedSubjectId = nextSub),
            ),
            const SizedBox(height: 8),
          ],
          AppTextField(
            label: 'Title',
            controller: _titleCtrl,
            enabled: !_submitting,
            validator:
                (v) =>
                    v == null || v.trim().isEmpty ? 'Title is required' : null,
          ),
          const SizedBox(height: 8),
          AppTextField(
            label: 'Description',
            controller: _descCtrl,
            enabled: !_submitting,
          ),
          const SizedBox(height: 8),
          Row(
            children: [
              Expanded(
                child: DropdownButtonFormField<String>(
                  isExpanded: true,
                  initialValue: _provider,
                  decoration: const InputDecoration(
                    labelText: 'Classroom Provider',
                  ),
                  items: const [
                    DropdownMenuItem(
                      value: 'livekit',
                      child: Text('Live Video Classroom'),
                    ),
                    DropdownMenuItem(
                      value: 'external_meet',
                      child: Text('Google Meet'),
                    ),
                    DropdownMenuItem(
                      value: 'external_zoom',
                      child: Text('Zoom'),
                    ),
                    DropdownMenuItem(
                      value: 'external_jitsi',
                      child: Text('Jitsi Meet'),
                    ),
                  ],
                  onChanged:
                      _submitting
                          ? null
                          : (v) {
                            if (v != null) setState(() => _provider = v);
                          },
                ),
              ),
              const SizedBox(width: 8),
              FilterChip(
                label: const Text('Live Chat'),
                selected: _chatActive,
                onSelected:
                    _submitting ? null : (v) => setState(() => _chatActive = v),
              ),
            ],
          ),
          if (_provider != 'livekit') ...[
            const SizedBox(height: 8),
            AppTextField(
              label: 'External Meeting URL',
              controller: _extUrlCtrl,
              enabled: !_submitting,
            ),
          ],
          const SizedBox(height: 12),
          AppButton(
            label: 'Create Session',
            expand: true,
            isBusy: _submitting,
            onPressed:
                !hasTargets
                    ? null
                    : () async {
                      if (!_formKey.currentState!.validate()) return;
                      setState(() => _submitting = true);
                      final ok = await widget.onSubmit(
                        divId,
                        subjectId,
                        _titleCtrl.text,
                        _descCtrl.text,
                        _provider,
                        _extUrlCtrl.text,
                        _chatActive,
                      );
                      if (context.mounted) Navigator.of(context).pop(ok);
                    },
          ),
        ],
      ),
    );
  }
}
