import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:url_launcher/url_launcher.dart';

import '../../core/learning/learning_engine_models.dart';
import 'learning_hub_view_model.dart';

/// Opens the Interactive Video Lecture & Timestamped Pop-Quiz Player (`S2.2`).
Future<void> showVideoPopQuizPlayerSheet({
  required BuildContext context,
  required VideoLectureModel lecture,
  required LearningHubViewModel model,
}) {
  return AppAdaptiveSheet.show<void>(
    context: context,
    title: lecture.title,
    subtitle:
        '${lecture.subjectTitle} • ${lecture.chapterTitle} • ${lecture.teacherName}',
    maxDialogWidth: 740,
    builder:
        (_) =>
            _VideoPopQuizPlayerContent(initialLecture: lecture, model: model),
  );
}

class _VideoPopQuizPlayerContent extends StatefulWidget {
  const _VideoPopQuizPlayerContent({
    required this.initialLecture,
    required this.model,
  });

  final VideoLectureModel initialLecture;
  final LearningHubViewModel model;

  @override
  State<_VideoPopQuizPlayerContent> createState() =>
      _VideoPopQuizPlayerContentState();
}

class _VideoPopQuizPlayerContentState
    extends State<_VideoPopQuizPlayerContent> {
  late VideoLectureModel _lecture;
  int _positionSeconds = 0;
  bool _isPlaying = false;
  VideoPopQuizCheckpoint? _activeCheckpoint;
  String? _selectedChoice;
  PopQuizAttemptOutcome? _lastCheckpointOutcome;
  bool _submittingAnswer = false;
  int _popQuizCountdown = 30;
  Timer? _playbackTimer;
  Timer? _popQuizTimer;

  @override
  void initState() {
    super.initState();
    _lecture = widget.initialLecture;
  }

  @override
  void dispose() {
    _playbackTimer?.cancel();
    _popQuizTimer?.cancel();
    super.dispose();
  }

  int get _duration =>
      _lecture.durationSeconds > 0 ? _lecture.durationSeconds : 300;

  VideoPopQuizCheckpoint? _firstUnansweredCheckpointBetween(
    int fromExclusive,
    int toInclusive,
  ) {
    for (final cp in _lecture.checkpoints) {
      if (!cp.answered &&
          cp.checkpointSeconds > fromExclusive &&
          cp.checkpointSeconds <= toInclusive) {
        return cp;
      }
    }
    return null;
  }

  void _triggerCheckpointPause(VideoPopQuizCheckpoint cp) {
    _playbackTimer?.cancel();
    _popQuizTimer?.cancel();
    setState(() {
      _isPlaying = false;
      _positionSeconds = cp.checkpointSeconds;
      _activeCheckpoint = cp;
      _selectedChoice = cp.selectedOption;
      _lastCheckpointOutcome = null;
      _popQuizCountdown = 30;
    });
    _popQuizTimer = Timer.periodic(const Duration(seconds: 1), (timer) {
      if (!mounted ||
          _activeCheckpoint == null ||
          _lastCheckpointOutcome != null) {
        timer.cancel();
        return;
      }
      if (_popQuizCountdown <= 1) {
        setState(() => _popQuizCountdown = 0);
        timer.cancel();
      } else {
        setState(() => _popQuizCountdown -= 1);
      }
    });
  }

  void _togglePlayback() {
    if (_activeCheckpoint != null && _lastCheckpointOutcome == null) {
      return;
    }
    if (_isPlaying) {
      _playbackTimer?.cancel();
      setState(() => _isPlaying = false);
      return;
    }
    if (_positionSeconds >= _duration) {
      setState(() => _positionSeconds = 0);
    }
    setState(() => _isPlaying = true);
    _playbackTimer?.cancel();
    _playbackTimer = Timer.periodic(const Duration(seconds: 1), (timer) {
      if (!mounted || !_isPlaying) {
        timer.cancel();
        return;
      }
      final nextSec = (_positionSeconds + 1).clamp(0, _duration);
      final hitCp = _firstUnansweredCheckpointBetween(
        _positionSeconds,
        nextSec,
      );
      if (hitCp != null) {
        _triggerCheckpointPause(hitCp);
        return;
      }
      if (nextSec >= _duration) {
        timer.cancel();
        setState(() {
          _positionSeconds = _duration;
          _isPlaying = false;
        });
      } else {
        setState(() => _positionSeconds = nextSec);
      }
    });
  }

  void _seekTo(int targetSeconds) {
    final clamped = targetSeconds.clamp(0, _duration);
    if (clamped > _positionSeconds) {
      final hitCp = _firstUnansweredCheckpointBetween(
        _positionSeconds,
        clamped,
      );
      if (hitCp != null) {
        _triggerCheckpointPause(hitCp);
        return;
      }
    }
    setState(() => _positionSeconds = clamped);
  }

  void _jumpToNextCheckpoint() {
    for (final cp in _lecture.checkpoints) {
      if (!cp.answered) {
        _triggerCheckpointPause(cp);
        return;
      }
    }
    if (_lecture.checkpoints.isNotEmpty) {
      final first = _lecture.checkpoints.first;
      setState(() {
        _isPlaying = false;
        _positionSeconds = first.checkpointSeconds;
        _activeCheckpoint = first;
        _selectedChoice = first.selectedOption;
      });
    }
  }

  Future<void> _submitCheckpointAnswer() async {
    final cp = _activeCheckpoint;
    final choice = _selectedChoice;
    if (cp == null || choice == null || _submittingAnswer) return;

    _popQuizTimer?.cancel();
    setState(() => _submittingAnswer = true);
    final outcome = await widget.model.submitPopQuizAttempt(
      _lecture.videoLectureId,
      popQuizId: cp.popQuizId,
      selectedOption: choice,
    );
    if (!mounted) return;
    final updatedCps = <VideoPopQuizCheckpoint>[
      for (final item in _lecture.checkpoints)
        if (item.popQuizId == cp.popQuizId && outcome != null)
          item.copyWith(
            answered: true,
            selectedOption: outcome.selectedOption,
            isCorrect: outcome.isCorrect,
            pointsAwarded: outcome.pointsAwarded,
            correctOption: outcome.correctOption,
            explanation: outcome.explanation,
          )
        else
          item,
    ];
    setState(() {
      _submittingAnswer = false;
      _lastCheckpointOutcome = outcome;
      _lecture = _lecture.copyWith(checkpoints: updatedCps);
    });
  }

  void _continuePlaybackAfterCheckpoint() {
    _popQuizTimer?.cancel();
    setState(() {
      _activeCheckpoint = null;
      _lastCheckpointOutcome = null;
      _selectedChoice = null;
    });
    _togglePlayback();
  }

  Future<void> _launchExternalVideo() async {
    final rawUrl = _lecture.externalLaunchUrl;
    if (rawUrl == null) return;
    final uri = Uri.tryParse(rawUrl);
    final isAllowed =
        uri != null &&
        (uri.scheme.toLowerCase() == 'https' && uri.host.isNotEmpty ||
            uri.scheme.toLowerCase() == 'http' &&
                (uri.host.toLowerCase() == '127.0.0.1' ||
                    uri.host.toLowerCase() == 'localhost'));
    if (!isAllowed) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('External video blocked: insecure or unsupported URL.'),
        ),
      );
      return;
    }
    await launchUrl(uri, mode: LaunchMode.externalApplication);
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final lockedByPopQuiz =
        _activeCheckpoint != null && _lastCheckpointOutcome == null;

    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        // Video Stage Surface
        DecoratedBox(
          decoration: BoxDecoration(
            color: scheme.inverseSurface,
            borderRadius: BorderRadius.circular(16),
          ),
          child: Padding(
            padding: const EdgeInsets.all(20),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Wrap(
                  alignment: WrapAlignment.spaceBetween,
                  crossAxisAlignment: WrapCrossAlignment.center,
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    FittedBox(
                      fit: BoxFit.scaleDown,
                      alignment: Alignment.centerLeft,
                      child: AppStatusBadge(
                        label:
                            lockedByPopQuiz
                                ? 'Paused at Pop-Quiz Checkpoint'
                                : (_isPlaying
                                    ? 'Playing Lecture'
                                    : 'Ready / Paused'),
                        tone:
                            lockedByPopQuiz
                                ? AppStatusTone.warning
                                : AppStatusTone.primary,
                        icon:
                            lockedByPopQuiz
                                ? Icons.quiz_outlined
                                : (_isPlaying
                                    ? Icons.play_arrow_rounded
                                    : Icons.pause_circle_outline),
                      ),
                    ),
                    Text(
                      '${AppCountdownTimerPill.formatMmSs(_positionSeconds)} / ${AppCountdownTimerPill.formatMmSs(_duration)}',
                      style: theme.textTheme.labelLarge?.copyWith(
                        color: scheme.onInverseSurface,
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 16),
                Text(
                  _lecture.description.isEmpty
                      ? _lecture.title
                      : _lecture.description,
                  style: theme.textTheme.bodyMedium?.copyWith(
                    color: scheme.onInverseSurface,
                  ),
                ),
                const SizedBox(height: 16),
                SliderTheme(
                  data: SliderTheme.of(context).copyWith(
                    activeTrackColor: scheme.onInverseSurface,
                    inactiveTrackColor: scheme.onInverseSurface.withValues(
                      alpha: 0.32,
                    ),
                    thumbColor: scheme.onInverseSurface,
                    disabledActiveTrackColor: scheme.onInverseSurface
                        .withValues(alpha: 0.48),
                    disabledInactiveTrackColor: scheme.onInverseSurface
                        .withValues(alpha: 0.2),
                    disabledThumbColor: scheme.onInverseSurface.withValues(
                      alpha: 0.54,
                    ),
                  ),
                  child: Slider(
                    value: _positionSeconds.toDouble().clamp(
                      0,
                      _duration.toDouble(),
                    ),
                    max: _duration.toDouble(),
                    onChanged:
                        lockedByPopQuiz ? null : (val) => _seekTo(val.round()),
                  ),
                ),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  crossAxisAlignment: WrapCrossAlignment.center,
                  children: [
                    FilledButton.tonalIcon(
                      onPressed: lockedByPopQuiz ? null : _togglePlayback,
                      icon: Icon(
                        _isPlaying ? Icons.pause : Icons.play_arrow,
                        size: 18,
                      ),
                      label: Text(_isPlaying ? 'Pause' : 'Play'),
                    ),
                    OutlinedButton.icon(
                      onPressed:
                          lockedByPopQuiz
                              ? null
                              : () => _seekTo(_positionSeconds + 15),
                      style: OutlinedButton.styleFrom(
                        foregroundColor: scheme.onInverseSurface,
                        disabledForegroundColor: scheme.onInverseSurface
                            .withValues(alpha: 0.55),
                        side: BorderSide(
                          color: scheme.onInverseSurface.withValues(
                            alpha: 0.65,
                          ),
                        ),
                      ),
                      icon: const Icon(Icons.forward_10_outlined, size: 18),
                      label: const Text('+15s'),
                    ),
                    if (_lecture.checkpoints.isNotEmpty)
                      FilledButton.tonalIcon(
                        onPressed:
                            lockedByPopQuiz ? null : _jumpToNextCheckpoint,
                        icon: const Icon(Icons.bolt_outlined, size: 18),
                        label: const Text('Next Checkpoint'),
                      ),
                    if (_lecture.externalLaunchUrl != null)
                      OutlinedButton.icon(
                        onPressed: () => unawaited(_launchExternalVideo()),
                        style: OutlinedButton.styleFrom(
                          foregroundColor: scheme.onInverseSurface,
                          side: BorderSide(
                            color: scheme.onInverseSurface.withValues(
                              alpha: 0.65,
                            ),
                          ),
                        ),
                        icon: const Icon(Icons.open_in_new, size: 16),
                        label: Text(
                          _lecture.sourceType == 'dms'
                              ? 'Open DMS Video'
                              : 'Open YouTube',
                        ),
                      ),
                  ],
                ),
              ],
            ),
          ),
        ),
        if (_lecture.checkpoints.isNotEmpty) ...[
          const SizedBox(height: 12),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              for (final cp in _lecture.checkpoints)
                ActionChip(
                  avatar: Icon(
                    cp.answered
                        ? Icons.check_circle
                        : Icons.radio_button_unchecked,
                    size: 16,
                    color:
                        cp.answered ? scheme.primary : scheme.onSurfaceVariant,
                  ),
                  label: Text(
                    'Checkpoint @ ${AppCountdownTimerPill.formatMmSs(cp.checkpointSeconds)} (${cp.points} pts)',
                  ),
                  onPressed:
                      lockedByPopQuiz
                          ? null
                          : () => _triggerCheckpointPause(cp),
                ),
            ],
          ),
        ],
        if (_activeCheckpoint != null) ...[
          const SizedBox(height: 16),
          _buildPopQuizCard(context, _activeCheckpoint!),
        ],
      ],
    );
  }

  Widget _buildPopQuizCard(
    BuildContext context,
    VideoPopQuizCheckpoint checkpoint,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final outcome = _lastCheckpointOutcome;

    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: scheme.primary, width: 1.5),
      ),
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
                FittedBox(
                  fit: BoxFit.scaleDown,
                  alignment: Alignment.centerLeft,
                  child: AppStatusBadge(
                    label:
                        'Pop-Quiz @ ${AppCountdownTimerPill.formatMmSs(checkpoint.checkpointSeconds)} • ${checkpoint.points} pts',
                    tone: AppStatusTone.primary,
                    icon: Icons.bolt_outlined,
                  ),
                ),
                AppCountdownTimerPill(
                  remainingSeconds: _popQuizCountdown,
                  totalSeconds: 30,
                  urgentThresholdSeconds: 8,
                  isPaused: outcome != null,
                ),
              ],
            ),
            const SizedBox(height: 12),
            Text(
              checkpoint.question,
              style: theme.textTheme.titleMedium?.copyWith(
                fontWeight: FontWeight.w600,
              ),
            ),
            const SizedBox(height: 12),
            for (final optKey in const <String>['a', 'b', 'c', 'd'])
              if ((checkpoint.options[optKey] ?? '').isNotEmpty) ...[
                Padding(
                  padding: const EdgeInsets.only(bottom: 8),
                  child: OutlinedButton(
                    key: ValueKey<String>('pop_quiz_option_$optKey'),
                    style: OutlinedButton.styleFrom(
                      alignment: Alignment.centerLeft,
                      padding: const EdgeInsets.symmetric(
                        horizontal: 14,
                        vertical: 12,
                      ),
                      backgroundColor:
                          _selectedChoice == optKey
                              ? scheme.primaryContainer
                              : null,
                      side: BorderSide(
                        color:
                            _selectedChoice == optKey
                                ? scheme.primary
                                : scheme.outlineVariant,
                        width: _selectedChoice == optKey ? 2 : 1,
                      ),
                    ),
                    onPressed:
                        outcome != null || _submittingAnswer
                            ? null
                            : () => setState(() => _selectedChoice = optKey),
                    child: Text(
                      '${optKey.toUpperCase()}: ${checkpoint.options[optKey]}',
                      style: theme.textTheme.bodyMedium?.copyWith(
                        color:
                            _selectedChoice == optKey
                                ? scheme.onPrimaryContainer
                                : scheme.onSurface,
                        fontWeight:
                            _selectedChoice == optKey
                                ? FontWeight.w600
                                : FontWeight.w400,
                      ),
                    ),
                  ),
                ),
              ],
            if (outcome == null) ...[
              const SizedBox(height: 8),
              AppButton(
                label: 'Submit Checkpoint Answer',
                icon: Icons.check_circle_outline,
                isBusy: _submittingAnswer,
                onPressed:
                    _selectedChoice == null
                        ? null
                        : () => unawaited(_submitCheckpointAnswer()),
              ),
            ] else ...[
              const SizedBox(height: 8),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  FittedBox(
                    fit: BoxFit.scaleDown,
                    alignment: Alignment.centerLeft,
                    child: AppStatusBadge(
                      label:
                          outcome.isCorrect
                              ? 'Correct! +${outcome.pointsAwarded} pts'
                              : 'Correct Option: ${outcome.correctOption.toUpperCase()}',
                      tone:
                          outcome.isCorrect
                              ? AppStatusTone.primary
                              : AppStatusTone.warning,
                    ),
                  ),
                  FittedBox(
                    fit: BoxFit.scaleDown,
                    alignment: Alignment.centerLeft,
                    child: AppStatusBadge(
                      label:
                          'Lecture Points: ${outcome.lecturePointsEarned} pts',
                      tone: AppStatusTone.primary,
                    ),
                  ),
                ],
              ),
              if (outcome.explanation != null &&
                  outcome.explanation!.trim().isNotEmpty) ...[
                const SizedBox(height: 8),
                DecoratedBox(
                  decoration: BoxDecoration(
                    color: scheme.secondaryContainer,
                    borderRadius: BorderRadius.circular(10),
                  ),
                  child: Padding(
                    padding: const EdgeInsets.all(12),
                    child: Text(
                      outcome.explanation!,
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: scheme.onSecondaryContainer,
                      ),
                    ),
                  ),
                ),
              ],
              const SizedBox(height: 12),
              AppButton(
                label: 'Continue Video',
                icon: Icons.play_arrow_rounded,
                onPressed: _continuePlaybackAfterCheckpoint,
              ),
            ],
          ],
        ),
      ),
    );
  }
}

/// Opens the Teacher Create Video Lecture & Pop-Quiz Checkpoints builder (`S2.2`).
Future<bool?> showVideoLectureBuilderSheet({
  required BuildContext context,
  required LearningHubViewModel model,
}) {
  return AppAdaptiveSheet.show<bool>(
    context: context,
    title: 'Create Video Lecture & Pop-Quiz Checkpoints',
    subtitle: 'Attach YouTube/DMS video and timestamped comprehension pauses',
    maxDialogWidth: 680,
    builder:
        (sheetCtx) =>
            _VideoLectureBuilderForm(model: model, sheetCtx: sheetCtx),
  );
}

class _VideoLectureBuilderForm extends StatefulWidget {
  const _VideoLectureBuilderForm({required this.model, required this.sheetCtx});

  final LearningHubViewModel model;
  final BuildContext sheetCtx;

  @override
  State<_VideoLectureBuilderForm> createState() =>
      _VideoLectureBuilderFormState();
}

class _VideoLectureBuilderFormState extends State<_VideoLectureBuilderForm> {
  final _formKey = GlobalKey<FormState>();
  final _titleCtrl = TextEditingController();
  final _descCtrl = TextEditingController();
  final _ytCtrl = TextEditingController();
  final _durCtrl = TextEditingController(text: '300');

  final _cpSecCtrl = TextEditingController(text: '60');
  final _cpQuestionCtrl = TextEditingController();
  final _cpACtrl = TextEditingController();
  final _cpBCtrl = TextEditingController();
  final _cpCCtrl = TextEditingController();
  final _cpDCtrl = TextEditingController();
  final _cpExpCtrl = TextEditingController();
  String _cpCorrect = 'a';

  late int _chapterId;
  late int _subjectId;
  final List<VideoPopQuizDraft> _checkpoints = <VideoPopQuizDraft>[];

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
    _ytCtrl.dispose();
    _durCtrl.dispose();
    _cpSecCtrl.dispose();
    _cpQuestionCtrl.dispose();
    _cpACtrl.dispose();
    _cpBCtrl.dispose();
    _cpCCtrl.dispose();
    _cpDCtrl.dispose();
    _cpExpCtrl.dispose();
    super.dispose();
  }

  void _stageCheckpoint() {
    if (_cpQuestionCtrl.text.trim().isEmpty ||
        _cpACtrl.text.trim().isEmpty ||
        _cpBCtrl.text.trim().isEmpty ||
        _cpCCtrl.text.trim().isEmpty ||
        _cpDCtrl.text.trim().isEmpty) {
      return;
    }
    final sec = int.tryParse(_cpSecCtrl.text.trim()) ?? 60;
    setState(() {
      _checkpoints.add(
        VideoPopQuizDraft(
          checkpointSeconds: sec > 0 ? sec : 60,
          question: _cpQuestionCtrl.text,
          options: <String, String>{
            'a': _cpACtrl.text,
            'b': _cpBCtrl.text,
            'c': _cpCCtrl.text,
            'd': _cpDCtrl.text,
          },
          correctOption: _cpCorrect,
          points: 10,
          explanation: _cpExpCtrl.text,
        ),
      );
      _cpQuestionCtrl.clear();
      _cpACtrl.clear();
      _cpBCtrl.clear();
      _cpCCtrl.clear();
      _cpDCtrl.clear();
      _cpExpCtrl.clear();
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
            label: 'Lecture Title',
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
                  label: 'YouTube Video ID',
                  controller: _ytCtrl,
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: AppTextField(
                  label: 'Duration (sec)',
                  controller: _durCtrl,
                  keyboardType: TextInputType.number,
                ),
              ),
            ],
          ),
          const SizedBox(height: 12),
          AppTextField(label: 'Description', controller: _descCtrl),
          const SizedBox(height: 16),
          AppSectionHeader(
            title: 'Timestamped Pop-Quiz Checkpoints (${_checkpoints.length})',
          ),
          const SizedBox(height: 8),
          Row(
            children: [
              SizedBox(
                width: 140,
                child: AppTextField(
                  label: 'Pause @ sec',
                  controller: _cpSecCtrl,
                  keyboardType: TextInputType.number,
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: AppTextField(
                  label: 'Checkpoint Question',
                  controller: _cpQuestionCtrl,
                ),
              ),
            ],
          ),
          const SizedBox(height: 8),
          Row(
            children: [
              Expanded(
                child: AppTextField(label: 'Option A', controller: _cpACtrl),
              ),
              const SizedBox(width: 8),
              Expanded(
                child: AppTextField(label: 'Option B', controller: _cpBCtrl),
              ),
            ],
          ),
          const SizedBox(height: 8),
          Row(
            children: [
              Expanded(
                child: AppTextField(label: 'Option C', controller: _cpCCtrl),
              ),
              const SizedBox(width: 8),
              Expanded(
                child: AppTextField(label: 'Option D', controller: _cpDCtrl),
              ),
            ],
          ),
          const SizedBox(height: 8),
          Wrap(
            spacing: 8,
            crossAxisAlignment: WrapCrossAlignment.center,
            children: [
              const Text('Correct:'),
              for (final k in const <String>['a', 'b', 'c', 'd'])
                ChoiceChip(
                  label: Text(k.toUpperCase()),
                  selected: _cpCorrect == k,
                  onSelected: (_) => setState(() => _cpCorrect = k),
                ),
            ],
          ),
          const SizedBox(height: 8),
          AppTextField(label: 'Explanation', controller: _cpExpCtrl),
          const SizedBox(height: 8),
          Align(
            alignment: Alignment.centerLeft,
            child: OutlinedButton.icon(
              onPressed: _stageCheckpoint,
              icon: const Icon(Icons.add_alarm_outlined, size: 18),
              label: const Text('Add Checkpoint'),
            ),
          ),
          const SizedBox(height: 16),
          AppButton(
            label: 'Publish Video Lecture',
            icon: Icons.video_call_outlined,
            expand: true,
            isBusy: widget.model.isSaving,
            onPressed: () async {
              if (!_formKey.currentState!.validate()) return;
              _stageCheckpoint();
              final dur = int.tryParse(_durCtrl.text.trim()) ?? 300;
              final ok = await widget.model.createVideoLecture(
                subjectId: _subjectId,
                chapterId: _chapterId,
                title: _titleCtrl.text,
                description: _descCtrl.text,
                youtubeVideoId: _ytCtrl.text,
                durationSeconds: dur > 0 ? dur : 300,
                checkpoints: _checkpoints,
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

/// Opens the Pop-Quiz Leaderboard modal sheet (`S2.2`).
Future<void> showPopQuizLeaderboardSheet({
  required BuildContext context,
  required List<VideoLeaderboardRow> rows,
}) {
  return AppAdaptiveSheet.show<void>(
    context: context,
    title: 'Pop-Quiz Leaderboard',
    subtitle: 'Top checkpoint scores across interactive video lectures',
    builder: (ctx) {
      if (rows.isEmpty) {
        return const AppEmptyState(
          title: 'No pop-quiz attempts yet',
          message: 'Watch a video lecture and answer checkpoints to rank.',
          icon: Icons.ondemand_video_outlined,
        );
      }
      return Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          for (final r in rows) ...[
            Card(
              child: ListTile(
                leading: AppStatusBadge(
                  label: '#${r.rank}',
                  tone:
                      r.rank == 1
                          ? AppStatusTone.primary
                          : AppStatusTone.neutral,
                ),
                title: Text(r.studentName),
                subtitle: Text(
                  '${r.correctCount} / ${r.checkpointsAnswered} checkpoints correct',
                ),
                trailing: Text(
                  '${r.points} pts',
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
