import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

import '../../core/learning/learning_engine_models.dart';
import 'learning_hub_view_model.dart';

/// Opens the playable Timed Quiz Gameplay Arena (`S2.1`).
Future<void> showTimedQuizArenaSheet({
  required BuildContext context,
  required QuizDeckDetail detail,
  required LearningHubViewModel model,
  required VoidCallback onOpenLeaderboard,
}) {
  return AppAdaptiveSheet.show<void>(
    context: context,
    title: detail.title,
    subtitle:
        '${detail.summary.subjectTitle} • ${detail.summary.chapterTitle} • ${detail.questions.length} question(s)',
    maxDialogWidth: 720,
    builder:
        (_) => _TimedQuizArenaContent(
          detail: detail,
          model: model,
          onOpenLeaderboard: onOpenLeaderboard,
        ),
  );
}

class _TimedQuizArenaContent extends StatefulWidget {
  const _TimedQuizArenaContent({
    required this.detail,
    required this.model,
    required this.onOpenLeaderboard,
  });

  final QuizDeckDetail detail;
  final LearningHubViewModel model;
  final VoidCallback onOpenLeaderboard;

  @override
  State<_TimedQuizArenaContent> createState() => _TimedQuizArenaContentState();
}

class _TimedQuizArenaContentState extends State<_TimedQuizArenaContent> {
  final Map<int, String> _selectedAnswers = <int, String>{};
  int _questionIndex = 0;
  late int _remainingSeconds;
  int _elapsedSeconds = 0;
  bool _submitting = false;
  QuizAttemptOutcome? _outcome;
  Timer? _countdownTimer;

  @override
  void initState() {
    super.initState();
    _remainingSeconds =
        widget.detail.timeLimitSeconds > 0
            ? widget.detail.timeLimitSeconds
            : 90;
    _startTimer();
  }

  void _startTimer() {
    _countdownTimer?.cancel();
    _countdownTimer = Timer.periodic(const Duration(seconds: 1), (timer) {
      if (!mounted || _outcome != null || _submitting) {
        timer.cancel();
        return;
      }
      if (_remainingSeconds <= 1) {
        setState(() {
          _remainingSeconds = 0;
          _elapsedSeconds += 1;
        });
        timer.cancel();
        unawaited(_submitQuiz());
      } else {
        setState(() {
          _remainingSeconds -= 1;
          _elapsedSeconds += 1;
        });
      }
    });
  }

  @override
  void dispose() {
    _countdownTimer?.cancel();
    super.dispose();
  }

  Future<void> _submitQuiz() async {
    if (_submitting || _outcome != null) return;
    _countdownTimer?.cancel();
    setState(() => _submitting = true);

    final answers = <QuizAnswerSubmission>[
      for (final q in widget.detail.questions)
        if (_selectedAnswers[q.questionId] != null)
          QuizAnswerSubmission(
            questionId: q.questionId,
            selectedChoice: _selectedAnswers[q.questionId]!,
          ),
    ];
    final result = await widget.model.submitQuizDeckAttempt(
      widget.detail.quizId,
      answers: answers,
      durationSeconds: _elapsedSeconds,
    );
    if (!mounted) return;
    setState(() {
      _submitting = false;
      _outcome = result;
    });
  }

  @override
  Widget build(BuildContext context) {
    final outcome = _outcome;
    if (outcome != null) {
      return _buildResultScreen(context, outcome);
    }

    final questions = widget.detail.questions;
    if (questions.isEmpty) {
      return const AppEmptyState(
        title: 'No questions in this quiz',
        message: 'Ask your teacher to add questions before starting.',
        icon: Icons.quiz_outlined,
      );
    }

    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final current = questions[_questionIndex];
    final selectedChoice = _selectedAnswers[current.questionId];

    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: 12,
          runSpacing: 8,
          children: [
            FittedBox(
              fit: BoxFit.scaleDown,
              alignment: Alignment.centerLeft,
              child: AppStatusBadge(
                label:
                    'Question ${_questionIndex + 1} of ${questions.length} • ${current.points} pts',
                tone: AppStatusTone.primary,
              ),
            ),
            AppCountdownTimerPill(
              remainingSeconds: _remainingSeconds,
              totalSeconds: widget.detail.timeLimitSeconds,
              urgentThresholdSeconds: 15,
              label: 'Time left',
            ),
          ],
        ),
        const SizedBox(height: 16),
        ClipRRect(
          borderRadius: BorderRadius.circular(999),
          child: LinearProgressIndicator(
            value: (_questionIndex + 1) / questions.length,
            minHeight: 6,
            backgroundColor: scheme.surfaceContainerHighest,
            semanticsLabel:
                'Quiz progress: question ${_questionIndex + 1} of ${questions.length}',
          ),
        ),
        const SizedBox(height: 16),
        DecoratedBox(
          decoration: BoxDecoration(
            color: scheme.surfaceContainerLow,
            borderRadius: BorderRadius.circular(16),
            border: Border.all(color: scheme.outlineVariant),
          ),
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Text(
              current.question,
              style: theme.textTheme.titleMedium?.copyWith(
                fontWeight: FontWeight.w600,
              ),
            ),
          ),
        ),
        const SizedBox(height: 16),
        for (final optKey in const <String>['a', 'b', 'c', 'd'])
          if ((current.options[optKey] ?? '').isNotEmpty) ...[
            _QuizOptionTile(
              optionKey: optKey,
              optionText: current.options[optKey]!,
              selected: selectedChoice == optKey,
              onTap:
                  _submitting
                      ? null
                      : () => setState(
                        () => _selectedAnswers[current.questionId] = optKey,
                      ),
            ),
            const SizedBox(height: 8),
          ],
        const SizedBox(height: 16),
        Wrap(
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: 8,
          runSpacing: 8,
          children: [
            OutlinedButton.icon(
              onPressed:
                  _questionIndex > 0 && !_submitting
                      ? () => setState(() => _questionIndex -= 1)
                      : null,
              icon: const Icon(Icons.chevron_left),
              label: const Text('Previous'),
            ),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              crossAxisAlignment: WrapCrossAlignment.center,
              children: [
                if (_questionIndex < questions.length - 1)
                  OutlinedButton.icon(
                    onPressed:
                        !_submitting
                            ? () => setState(() => _questionIndex += 1)
                            : null,
                    icon: const Icon(Icons.chevron_right),
                    label: const Text('Next Question'),
                  ),
                AppButton(
                  label: 'Submit Quiz',
                  icon: Icons.check_circle_outline,
                  isBusy: _submitting,
                  onPressed:
                      _selectedAnswers.isEmpty
                          ? null
                          : () => unawaited(_submitQuiz()),
                ),
              ],
            ),
          ],
        ),
      ],
    );
  }

  Widget _buildResultScreen(BuildContext context, QuizAttemptOutcome outcome) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Center(
          child: AppRadialScoreGauge(
            percentage: outcome.percentage.toDouble(),
            subtitle: '${outcome.scorePoints} / ${outcome.maxPoints} pts',
            tone:
                outcome.percentage >= 70
                    ? AppGaugeTone.primary
                    : (outcome.percentage >= 40
                        ? AppGaugeTone.secondary
                        : AppGaugeTone.error),
            semanticLabel: 'Quiz score',
          ),
        ),
        const SizedBox(height: 12),
        Center(
          child: Wrap(
            spacing: 8,
            runSpacing: 8,
            alignment: WrapAlignment.center,
            children: [
              AppStatusBadge(
                label:
                    '${outcome.correctCount} / ${outcome.totalQuestions} Correct',
                tone: AppStatusTone.primary,
              ),
              if (outcome.leaderboardPoints != null)
                FittedBox(
                  fit: BoxFit.scaleDown,
                  child: AppStatusBadge(
                    label:
                        'Leaderboard Total: ${outcome.leaderboardPoints} pts',
                    tone: AppStatusTone.primary,
                    icon: Icons.leaderboard_outlined,
                  ),
                ),
            ],
          ),
        ),
        const SizedBox(height: 16),
        const AppSectionHeader(title: 'Answer Breakdown & Explanations'),
        const SizedBox(height: 8),
        for (var i = 0; i < outcome.breakdown.length; i++) ...[
          () {
            final item = outcome.breakdown[i];
            return DecoratedBox(
              decoration: BoxDecoration(
                color: scheme.surfaceContainerLow,
                borderRadius: BorderRadius.circular(12),
                border: Border.all(
                  color:
                      item.isCorrect ? scheme.primary : scheme.outlineVariant,
                ),
              ),
              child: Padding(
                padding: const EdgeInsets.all(12),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Expanded(
                          child: Text(
                            'Q${i + 1}. ${item.question}',
                            style: theme.textTheme.titleSmall?.copyWith(
                              fontWeight: FontWeight.w600,
                            ),
                          ),
                        ),
                        const SizedBox(width: 8),
                        AppStatusBadge(
                          label:
                              item.isCorrect
                                  ? '+${item.pointsAwarded} pts'
                                  : 'Correct: ${item.correctChoice.toUpperCase()}',
                          tone:
                              item.isCorrect
                                  ? AppStatusTone.primary
                                  : AppStatusTone.warning,
                        ),
                      ],
                    ),
                    const SizedBox(height: 6),
                    Text(
                      'Your answer: ${(item.selectedChoice ?? '-').toUpperCase()} • Correct answer: ${item.correctChoice.toUpperCase()}',
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                    if (item.explanation != null &&
                        item.explanation!.trim().isNotEmpty) ...[
                      const SizedBox(height: 8),
                      DecoratedBox(
                        decoration: BoxDecoration(
                          color: scheme.secondaryContainer,
                          borderRadius: BorderRadius.circular(8),
                        ),
                        child: Padding(
                          padding: const EdgeInsets.all(10),
                          child: Row(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Icon(
                                Icons.lightbulb_outline,
                                size: 16,
                                color: scheme.onSecondaryContainer,
                              ),
                              const SizedBox(width: 8),
                              Expanded(
                                child: Text(
                                  item.explanation!,
                                  style: theme.textTheme.bodySmall?.copyWith(
                                    color: scheme.onSecondaryContainer,
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ],
                  ],
                ),
              ),
            );
          }(),
          const SizedBox(height: 8),
        ],
        const SizedBox(height: 12),
        Wrap(
          alignment: WrapAlignment.end,
          spacing: 8,
          runSpacing: 8,
          children: [
            OutlinedButton.icon(
              onPressed: () {
                Navigator.of(context).pop();
                widget.onOpenLeaderboard();
              },
              icon: const Icon(Icons.emoji_events_outlined, size: 18),
              label: const Text('View Quiz Leaderboard'),
            ),
            AppButton(
              label: 'Done',
              onPressed: () => Navigator.of(context).pop(),
            ),
          ],
        ),
      ],
    );
  }
}

class _QuizOptionTile extends StatelessWidget {
  const _QuizOptionTile({
    required this.optionKey,
    required this.optionText,
    required this.selected,
    required this.onTap,
  });

  final String optionKey;
  final String optionText;
  final bool selected;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final radius = BorderRadius.circular(12);

    return Semantics(
      inMutuallyExclusiveGroup: true,
      selected: selected,
      button: true,
      label: 'Option ${optionKey.toUpperCase()}: $optionText',
      excludeSemantics: true,
      onTap: onTap,
      child: Material(
        color: selected ? scheme.primaryContainer : scheme.surface,
        shape: RoundedRectangleBorder(
          borderRadius: radius,
          side: BorderSide(
            color: selected ? scheme.primary : scheme.outlineVariant,
            width: selected ? 2 : 1,
          ),
        ),
        child: InkWell(
          key: ValueKey<String>('quiz_option_$optionKey'),
          borderRadius: radius,
          onTap: onTap,
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 14),
            child: Row(
              children: [
                DecoratedBox(
                  decoration: BoxDecoration(
                    color:
                        selected ? scheme.primary : scheme.secondaryContainer,
                    shape: BoxShape.circle,
                  ),
                  child: SizedBox.square(
                    dimension: 28,
                    child: Center(
                      child: Text(
                        optionKey.toUpperCase(),
                        style: theme.textTheme.labelLarge?.copyWith(
                          color:
                              selected
                                  ? scheme.onPrimary
                                  : scheme.onSecondaryContainer,
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                    ),
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: Text(
                    optionText,
                    style: theme.textTheme.bodyLarge?.copyWith(
                      color:
                          selected
                              ? scheme.onPrimaryContainer
                              : scheme.onSurface,
                      fontWeight: selected ? FontWeight.w600 : FontWeight.w400,
                    ),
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

/// Opens the Teacher Quiz & Questions Builder sheet (`S2.1`).
Future<bool?> showQuizBuilderSheet({
  required BuildContext context,
  required LearningHubViewModel model,
}) {
  return AppAdaptiveSheet.show<bool>(
    context: context,
    title: 'Create Timed Quiz & Questions',
    subtitle: 'Configure time limit, multiple-choice options, and explanations',
    maxDialogWidth: 680,
    builder: (sheetCtx) => _QuizBuilderForm(model: model, sheetCtx: sheetCtx),
  );
}

class _QuizBuilderForm extends StatefulWidget {
  const _QuizBuilderForm({required this.model, required this.sheetCtx});

  final LearningHubViewModel model;
  final BuildContext sheetCtx;

  @override
  State<_QuizBuilderForm> createState() => _QuizBuilderFormState();
}

class _QuizBuilderFormState extends State<_QuizBuilderForm> {
  final _formKey = GlobalKey<FormState>();
  final _titleCtrl = TextEditingController();
  final _descCtrl = TextEditingController();
  final _timeLimitCtrl = TextEditingController(text: '90');
  final _qTextCtrl = TextEditingController();
  final _optACtrl = TextEditingController();
  final _optBCtrl = TextEditingController();
  final _optCCtrl = TextEditingController();
  final _optDCtrl = TextEditingController();
  final _expCtrl = TextEditingController();

  late int _chapterId;
  late int _subjectId;
  String _correctChoice = 'a';
  final List<QuizQuestionDraft> _queuedQuestions = <QuizQuestionDraft>[];

  @override
  void initState() {
    super.initState();
    final firstCh = widget.model.availableChapters.firstOrNull;
    _chapterId = firstCh?.chapterId ?? 0;
    _subjectId = firstCh?.subjectId ?? 0;
  }

  @override
  void dispose() {
    _titleCtrl.dispose();
    _descCtrl.dispose();
    _timeLimitCtrl.dispose();
    _qTextCtrl.dispose();
    _optACtrl.dispose();
    _optBCtrl.dispose();
    _optCCtrl.dispose();
    _optDCtrl.dispose();
    _expCtrl.dispose();
    super.dispose();
  }

  void _stageCurrentQuestion() {
    if (_qTextCtrl.text.trim().isEmpty ||
        _optACtrl.text.trim().isEmpty ||
        _optBCtrl.text.trim().isEmpty ||
        _optCCtrl.text.trim().isEmpty ||
        _optDCtrl.text.trim().isEmpty) {
      return;
    }
    setState(() {
      _queuedQuestions.add(
        QuizQuestionDraft(
          question: _qTextCtrl.text,
          options: <String, String>{
            'a': _optACtrl.text,
            'b': _optBCtrl.text,
            'c': _optCCtrl.text,
            'd': _optDCtrl.text,
          },
          correctChoice: _correctChoice,
          points: 10,
          explanation: _expCtrl.text,
        ),
      );
      _qTextCtrl.clear();
      _optACtrl.clear();
      _optBCtrl.clear();
      _optCCtrl.clear();
      _optDCtrl.clear();
      _expCtrl.clear();
      _correctChoice = 'a';
    });
  }

  @override
  Widget build(BuildContext context) {
    final chapters = widget.model.availableChapters;
    return Form(
      key: _formKey,
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          DropdownButtonFormField<int>(
            initialValue: _chapterId,
            decoration: const InputDecoration(labelText: 'Subject & Chapter'),
            items: [
              for (final ch in chapters)
                DropdownMenuItem<int>(
                  value: ch.chapterId,
                  child: Text('${ch.subjectTitle} • ${ch.chapterTitle}'),
                ),
            ],
            onChanged: (nextId) {
              if (nextId == null) return;
              final found = chapters.firstWhere((c) => c.chapterId == nextId);
              setState(() {
                _chapterId = found.chapterId;
                _subjectId = found.subjectId;
              });
            },
          ),
          const SizedBox(height: 12),
          AppTextField(
            label: 'Quiz Title',
            controller: _titleCtrl,
            validator:
                (v) =>
                    v == null || v.trim().isEmpty ? 'Title is required' : null,
          ),
          const SizedBox(height: 12),
          Row(
            children: [
              Expanded(
                flex: 2,
                child: AppTextField(
                  label: 'Description',
                  controller: _descCtrl,
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: AppTextField(
                  label: 'Timer (sec)',
                  controller: _timeLimitCtrl,
                  keyboardType: TextInputType.number,
                ),
              ),
            ],
          ),
          const SizedBox(height: 16),
          AppSectionHeader(
            title: 'Question Builder (${_queuedQuestions.length} added)',
          ),
          const SizedBox(height: 8),
          AppTextField(label: 'Question Prompt', controller: _qTextCtrl),
          const SizedBox(height: 8),
          Row(
            children: [
              Expanded(
                child: AppTextField(label: 'Option A', controller: _optACtrl),
              ),
              const SizedBox(width: 8),
              Expanded(
                child: AppTextField(label: 'Option B', controller: _optBCtrl),
              ),
            ],
          ),
          const SizedBox(height: 8),
          Row(
            children: [
              Expanded(
                child: AppTextField(label: 'Option C', controller: _optCCtrl),
              ),
              const SizedBox(width: 8),
              Expanded(
                child: AppTextField(label: 'Option D', controller: _optDCtrl),
              ),
            ],
          ),
          const SizedBox(height: 8),
          Wrap(
            spacing: 8,
            crossAxisAlignment: WrapCrossAlignment.center,
            children: [
              const Text('Correct Choice:'),
              for (final k in const <String>['a', 'b', 'c', 'd'])
                ChoiceChip(
                  label: Text(k.toUpperCase()),
                  selected: _correctChoice == k,
                  onSelected: (_) => setState(() => _correctChoice = k),
                ),
            ],
          ),
          const SizedBox(height: 8),
          AppTextField(
            label: 'Teacher Explanation (shown after attempt)',
            controller: _expCtrl,
          ),
          const SizedBox(height: 8),
          Align(
            alignment: Alignment.centerLeft,
            child: OutlinedButton.icon(
              onPressed: _stageCurrentQuestion,
              icon: const Icon(Icons.add_circle_outline, size: 18),
              label: const Text('Add Another Question'),
            ),
          ),
          const SizedBox(height: 16),
          AppButton(
            label: 'Publish Timed Quiz',
            icon: Icons.publish_outlined,
            expand: true,
            isBusy: widget.model.isSaving,
            onPressed: () async {
              if (!_formKey.currentState!.validate()) return;
              _stageCurrentQuestion();
              if (_queuedQuestions.isEmpty) return;
              final limit = int.tryParse(_timeLimitCtrl.text.trim()) ?? 90;
              final ok = await widget.model.createQuizDeck(
                subjectId: _subjectId,
                chapterId: _chapterId,
                title: _titleCtrl.text,
                description: _descCtrl.text,
                timeLimitSeconds: limit > 0 ? limit : 90,
                questions: _queuedQuestions,
              );
              if (widget.sheetCtx.mounted) {
                Navigator.of(widget.sheetCtx).pop(ok);
              }
            },
          ),
        ],
      ),
    );
  }
}

/// Opens the ranked Quiz Leaderboard modal sheet (`S2.1`).
Future<void> showQuizLeaderboardSheet({
  required BuildContext context,
  required List<QuizLeaderboardRow> rows,
}) {
  return AppAdaptiveSheet.show<void>(
    context: context,
    title: 'Quiz Leaderboard',
    subtitle: 'Top scorers across timed quiz challenges',
    builder: (ctx) {
      if (rows.isEmpty) {
        return const AppEmptyState(
          title: 'No quiz scores recorded yet',
          message: 'Complete a timed quiz to appear on the leaderboard.',
          icon: Icons.leaderboard_outlined,
        );
      }
      return Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          for (final row in rows) ...[
            Card(
              child: ListTile(
                leading: AppStatusBadge(
                  label: '#${row.rank}',
                  tone:
                      row.rank == 1
                          ? AppStatusTone.primary
                          : AppStatusTone.neutral,
                ),
                title: Text(row.studentName),
                subtitle: row.divName.isEmpty ? null : Text(row.divName),
                trailing: Text(
                  '${row.points} pts',
                  style: Theme.of(
                    ctx,
                  ).textTheme.titleSmall?.copyWith(fontWeight: FontWeight.w700),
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
