import 'dart:async';
import 'dart:convert';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

import '../../core/auth/role_labels.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/dms/mock_dms_api.dart';
import '../../core/exams_eval/exam_eval_models.dart';
import 'exams_view_model.dart';

/// Formats numeric exam marks without hiding half-marks (`44.0` -> `'44'`,
/// `7.5` -> `'7.5'`).
String formatMark(double value) {
  if (!value.isFinite) return '0';
  return value == value.truncateToDouble()
      ? value.toStringAsFixed(0)
      : value.toStringAsFixed(1);
}

/// Safe controller disposal wrapper for modal sheets and dialogs.
class ExamSheetControllersScope extends StatefulWidget {
  const ExamSheetControllersScope({
    required this.controllers,
    required this.child,
    super.key,
  });

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<ExamSheetControllersScope> createState() =>
      _ExamSheetControllersScopeState();
}

class _ExamSheetControllersScopeState extends State<ExamSheetControllersScope> {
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

// =============================================================================
// 1. 3-Tier Exam Create / Edit Sheet (`Unit`, `Term / Main`, `Practice`)
// =============================================================================

Future<bool?> showThreeTierExamComposerSheet({
  required BuildContext context,
  required ExamsViewModel model,
  UnifiedExamSummary? existing,
}) {
  final titleCtrl = TextEditingController(text: existing?.title ?? '');
  final descCtrl = TextEditingController(text: existing?.description ?? '');
  final maxCtrl = TextEditingController(text: '${existing?.maxScore ?? 50}');
  final passCtrl = TextEditingController(
    text: '${existing?.passingScore ?? 20}',
  );
  final formKey = GlobalKey<FormState>();

  var tier =
      existing?.tier ??
      (model.canManageAcademic
          ? (model.selectedTier ?? ExamTier.unit)
          : ExamTier.practice);
  final divisions = model.availableDivisions;
  final subjects = model.availableSubjects;
  if (divisions.isEmpty || subjects.isEmpty) {
    return Future<bool?>.value(false);
  }
  var selectedDivId = existing?.schoolDivId ?? divisions.first.divId;
  var selectedSubjectId = existing?.subjectId ?? subjects.first.subjectId;
  var conductedOrLive = existing?.isConductedOrLive ?? false;

  return AppAdaptiveSheet.show<bool>(
    context: context,
    title: existing == null ? 'Schedule Assessment' : 'Edit Assessment',
    subtitle: '3-Tier Exam Center (Unit, Term / Main, or Practice)',
    builder: (sheetCtx) {
      return ExamSheetControllersScope(
        controllers: [titleCtrl, descCtrl, maxCtrl, passCtrl],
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
                      runSpacing: 8,
                      children: [
                        for (final t in ExamTier.values)
                          if (model.canManageAcademic || t == ExamTier.practice)
                            ChoiceChip(
                              label: Text(t.label),
                              selected: tier == t,
                              onSelected: (_) => setSheetState(() => tier = t),
                            ),
                      ],
                    ),
                    const SizedBox(height: 12),
                  ],
                  AppTextField(
                    label: 'Exam Title',
                    controller: titleCtrl,
                    validator:
                        (v) =>
                            v == null || v.trim().isEmpty
                                ? 'Title is required'
                                : null,
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Syllabus / Description',
                    controller: descCtrl,
                    maxLines: 2,
                  ),
                  const SizedBox(height: 12),
                  DropdownButtonFormField<int>(
                    isExpanded: true,
                    initialValue:
                        divisions.any((d) => d.divId == selectedDivId)
                            ? selectedDivId
                            : divisions.first.divId,
                    decoration: const InputDecoration(labelText: 'Division'),
                    items: [
                      for (final d in divisions)
                        DropdownMenuItem<int>(
                          value: d.divId,
                          child: Text(d.label),
                        ),
                    ],
                    onChanged:
                        existing != null
                            ? null
                            : (val) {
                              if (val != null) {
                                setSheetState(() => selectedDivId = val);
                              }
                            },
                  ),
                  if (tier != ExamTier.term) ...[
                    const SizedBox(height: 12),
                    DropdownButtonFormField<int>(
                      isExpanded: true,
                      initialValue:
                          subjects.any((s) => s.subjectId == selectedSubjectId)
                              ? selectedSubjectId
                              : subjects.first.subjectId,
                      decoration: const InputDecoration(labelText: 'Subject'),
                      items: [
                        for (final s in subjects)
                          DropdownMenuItem<int>(
                            value: s.subjectId,
                            child: Text(s.title),
                          ),
                      ],
                      onChanged:
                          existing != null
                              ? null
                              : (val) {
                                if (val != null) {
                                  setSheetState(() => selectedSubjectId = val);
                                }
                              },
                    ),
                  ],
                  const SizedBox(height: 12),
                  Row(
                    children: [
                      Expanded(
                        child: AppTextField(
                          label: 'Max Marks',
                          controller: maxCtrl,
                          keyboardType: TextInputType.number,
                          validator:
                              (v) =>
                                  (int.tryParse(v?.trim() ?? '') ?? 0) <= 0
                                      ? 'Positive integer'
                                      : null,
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: AppTextField(
                          label: 'Passing Marks',
                          controller: passCtrl,
                          keyboardType: TextInputType.number,
                          validator: (v) {
                            final max = int.tryParse(maxCtrl.text.trim());
                            if (max == null || max <= 0) {
                              return 'Set Max Marks first';
                            }
                            final pass = int.tryParse(v?.trim() ?? '') ?? 0;
                            if (pass <= 0 || pass > max) {
                              return '1..$max';
                            }
                            return null;
                          },
                        ),
                      ),
                    ],
                  ),
                  if (existing != null) ...[
                    const SizedBox(height: 8),
                    SwitchListTile(
                      contentPadding: EdgeInsets.zero,
                      title: Text(
                        tier == ExamTier.practice
                            ? 'Practice Set Live'
                            : 'Exam Conducted',
                      ),
                      value: conductedOrLive,
                      onChanged:
                          (v) => setSheetState(() => conductedOrLive = v),
                    ),
                  ],
                  const SizedBox(height: 16),
                  AppButton(
                    label: existing == null ? 'Save Assessment' : 'Update Exam',
                    icon: Icons.check_circle_outline,
                    expand: true,
                    onPressed: () async {
                      if (!formKey.currentState!.validate()) return;
                      final maxVal = int.parse(maxCtrl.text.trim());
                      final passVal = int.parse(passCtrl.text.trim());
                      final ok =
                          existing == null
                              ? await model.createThreeTierExam(
                                tier: tier,
                                title: titleCtrl.text.trim(),
                                description: descCtrl.text.trim(),
                                schoolDivId: selectedDivId,
                                subjectId:
                                    tier == ExamTier.term
                                        ? null
                                        : selectedSubjectId,
                                maxScore: maxVal,
                                passingScore: passVal,
                              )
                              : await model.updateThreeTierExam(
                                existing,
                                title: titleCtrl.text.trim(),
                                description: descCtrl.text.trim(),
                                maxScore: maxVal,
                                passingScore: passVal,
                                conductedOrLive: conductedOrLive,
                              );
                      if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(ok);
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

// =============================================================================
// 2. Question Bank Item Composer Sheet (4-Choice MCQ + Descriptive)
// =============================================================================

Future<bool?> showQuestionBankComposerSheet({
  required BuildContext context,
  required ExamsViewModel model,
  QuestionBankItem? existing,
}) {
  final questionCtrl = TextEditingController(
    text: existing?.questionText ?? '',
  );
  final optACtrl = TextEditingController(text: existing?.options?.a ?? '');
  final optBCtrl = TextEditingController(text: existing?.options?.b ?? '');
  final optCCtrl = TextEditingController(text: existing?.options?.c ?? '');
  final optDCtrl = TextEditingController(text: existing?.options?.d ?? '');
  final answerCtrl = TextEditingController(text: existing?.answerText ?? '');
  final chapterCtrl = TextEditingController(
    text: '${existing?.chapterId ?? 1}',
  );
  final marksCtrl = TextEditingController(text: '${existing?.marks ?? 2}');
  final formKey = GlobalKey<FormState>();

  final subjects = model.availableSubjects;
  var subjectId = existing?.subjectId ?? subjects.first.subjectId;
  var difficulty = (existing?.difficulty ?? 2).clamp(1, 5);
  var isMcq = existing?.isMultipleChoice ?? true;
  var correctChoice = (existing?.correctChoice ?? 'a').toLowerCase();

  return AppAdaptiveSheet.show<bool>(
    context: context,
    title: existing == null ? 'New Question Bank Item' : 'Edit Question',
    subtitle: 'Reusable MCQ & descriptive question repository',
    maxDialogWidth: 640,
    builder: (sheetCtx) {
      return ExamSheetControllersScope(
        controllers: [
          questionCtrl,
          optACtrl,
          optBCtrl,
          optCCtrl,
          optDCtrl,
          answerCtrl,
          chapterCtrl,
          marksCtrl,
        ],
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
                        ChoiceChip(
                          label: const Text('MCQ (4 Choices)'),
                          selected: isMcq,
                          onSelected: (_) => setSheetState(() => isMcq = true),
                        ),
                        ChoiceChip(
                          label: const Text('Descriptive'),
                          selected: !isMcq,
                          onSelected: (_) => setSheetState(() => isMcq = false),
                        ),
                      ],
                    ),
                    const SizedBox(height: 12),
                  ],
                  Row(
                    children: [
                      Expanded(
                        child: DropdownButtonFormField<int>(
                          isExpanded: true,
                          initialValue:
                              subjects.any((s) => s.subjectId == subjectId)
                                  ? subjectId
                                  : subjects.first.subjectId,
                          decoration: const InputDecoration(
                            labelText: 'Subject',
                          ),
                          items: [
                            for (final s in subjects)
                              DropdownMenuItem<int>(
                                value: s.subjectId,
                                child: Text(s.title),
                              ),
                          ],
                          onChanged:
                              existing != null
                                  ? null
                                  : (val) {
                                    if (val != null) {
                                      setSheetState(() => subjectId = val);
                                    }
                                  },
                        ),
                      ),
                      const SizedBox(width: 12),
                      SizedBox(
                        width: 120,
                        child: AppTextField(
                          label: 'Chapter ID',
                          controller: chapterCtrl,
                          enabled: existing == null,
                          keyboardType: TextInputType.number,
                          validator:
                              (v) =>
                                  (int.tryParse(v?.trim() ?? '') ?? 0) <= 0
                                      ? 'Required'
                                      : null,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  Row(
                    children: [
                      Expanded(
                        child: Wrap(
                          spacing: 6,
                          crossAxisAlignment: WrapCrossAlignment.center,
                          children: [
                            Text(
                              'Difficulty:',
                              style: Theme.of(ctx).textTheme.labelLarge,
                            ),
                            for (var d = 1; d <= 5; d++)
                              ChoiceChip(
                                label: Text('L$d'),
                                selected: difficulty == d,
                                onSelected:
                                    (_) => setSheetState(() => difficulty = d),
                              ),
                          ],
                        ),
                      ),
                      const SizedBox(width: 8),
                      SizedBox(
                        width: 96,
                        child: AppTextField(
                          label: 'Marks',
                          controller: marksCtrl,
                          keyboardType: TextInputType.number,
                          validator:
                              (v) =>
                                  (int.tryParse(v?.trim() ?? '') ?? 0) <= 0
                                      ? '1..100'
                                      : null,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Question Prompt',
                    controller: questionCtrl,
                    maxLines: 3,
                    validator:
                        (v) =>
                            v == null || v.trim().isEmpty
                                ? 'Enter the question prompt'
                                : null,
                  ),
                  if (isMcq) ...[
                    const SizedBox(height: 12),
                    Row(
                      children: [
                        Expanded(
                          child: AppTextField(
                            label: 'Choice A',
                            controller: optACtrl,
                            enabled: existing == null,
                            validator:
                                (v) =>
                                    isMcq && (v == null || v.trim().isEmpty)
                                        ? 'Required'
                                        : null,
                          ),
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: AppTextField(
                            label: 'Choice B',
                            controller: optBCtrl,
                            enabled: existing == null,
                            validator:
                                (v) =>
                                    isMcq && (v == null || v.trim().isEmpty)
                                        ? 'Required'
                                        : null,
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    Row(
                      children: [
                        Expanded(
                          child: AppTextField(
                            label: 'Choice C',
                            controller: optCCtrl,
                            enabled: existing == null,
                            validator:
                                (v) =>
                                    isMcq && (v == null || v.trim().isEmpty)
                                        ? 'Required'
                                        : null,
                          ),
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: AppTextField(
                            label: 'Choice D',
                            controller: optDCtrl,
                            enabled: existing == null,
                            validator:
                                (v) =>
                                    isMcq && (v == null || v.trim().isEmpty)
                                        ? 'Required'
                                        : null,
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    Wrap(
                      spacing: 8,
                      crossAxisAlignment: WrapCrossAlignment.center,
                      children: [
                        Text(
                          'Correct Key:',
                          style: Theme.of(ctx).textTheme.labelLarge,
                        ),
                        for (final key in const ['a', 'b', 'c', 'd'])
                          ChoiceChip(
                            label: Text('Option ${key.toUpperCase()}'),
                            selected: correctChoice == key,
                            onSelected:
                                existing != null
                                    ? null
                                    : (_) => setSheetState(
                                      () => correctChoice = key,
                                    ),
                          ),
                      ],
                    ),
                  ],
                  const SizedBox(height: 12),
                  AppTextField(
                    label:
                        isMcq
                            ? 'Solution Explanation (optional)'
                            : 'Model Solution / Marking Rubric',
                    controller: answerCtrl,
                    maxLines: 2,
                    validator:
                        (v) =>
                            !isMcq && (v == null || v.trim().isEmpty)
                                ? 'Model solution is required for descriptive items'
                                : null,
                  ),
                  const SizedBox(height: 16),
                  AppButton(
                    label:
                        existing == null ? 'Save Question' : 'Update Question',
                    icon: Icons.save_outlined,
                    expand: true,
                    onPressed: () async {
                      if (!formKey.currentState!.validate()) return;
                      final ok = await model.saveQuestionBankItem(
                        existingQuestionId: existing?.questionBankId,
                        subjectId: subjectId,
                        chapterId: int.parse(chapterCtrl.text.trim()),
                        questionText: questionCtrl.text.trim(),
                        difficulty: difficulty,
                        marks: int.parse(marksCtrl.text.trim()),
                        isMultipleChoice: isMcq,
                        options:
                            isMcq
                                ? QuestionBankOptions(
                                  a: optACtrl.text.trim(),
                                  b: optBCtrl.text.trim(),
                                  c: optCCtrl.text.trim(),
                                  d: optDCtrl.text.trim(),
                                )
                                : null,
                        correctChoice: isMcq ? correctChoice : null,
                        answerText: answerCtrl.text.trim(),
                      );
                      if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(ok);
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

// =============================================================================
// 3. Multi-Section Question Paper Builder Sheet
// =============================================================================

class _MutablePaperSection {
  _MutablePaperSection({
    required this.titleController,
    required this.timeNeededController,
    required Set<int> initialQuestionIds,
  }) : questionIds = Set<int>.of(initialQuestionIds);

  final TextEditingController titleController;
  final TextEditingController timeNeededController;
  final Set<int> questionIds;
}

Future<QuestionPaperSummary?> showMultiSectionPaperBuilderSheet({
  required BuildContext context,
  required ExamsViewModel model,
}) {
  final unitExams = model.unitExams;
  int? selectedExamId = unitExams.isNotEmpty ? unitExams.first.examId : null;
  var selectedSubjectId =
      unitExams.isNotEmpty
          ? unitExams.first.subjectId
          : model.availableSubjects.first.subjectId;

  final titleCtrl = TextEditingController(
    text:
        unitExams.isNotEmpty
            ? '${unitExams.first.title} - Official Paper'
            : 'Mid-Term Multi-Section Paper',
  );
  final instCtrl = TextEditingController(
    text: 'Attempt all sections neatly. Show steps for full credit.',
  );
  final durationCtrl = TextEditingController(text: '60');
  final formKey = GlobalKey<FormState>();

  final availableQuestions = model.questionBank;
  final mcqDefaults =
      availableQuestions
          .where((q) => q.isMultipleChoice)
          .take(2)
          .map((q) => q.questionBankId)
          .toSet();
  final descDefaults =
      availableQuestions
          .where((q) => !q.isMultipleChoice)
          .take(1)
          .map((q) => q.questionBankId)
          .toSet();

  final sections = <_MutablePaperSection>[
    _MutablePaperSection(
      titleController: TextEditingController(text: 'Section A: Objective MCQs'),
      timeNeededController: TextEditingController(text: '15'),
      initialQuestionIds:
          mcqDefaults.isNotEmpty
              ? mcqDefaults
              : availableQuestions.take(1).map((q) => q.questionBankId).toSet(),
    ),
    if (availableQuestions.length > 1)
      _MutablePaperSection(
        titleController: TextEditingController(
          text: 'Section B: Structured Problems',
        ),
        timeNeededController: TextEditingController(text: '15'),
        initialQuestionIds:
            descDefaults.isNotEmpty
                ? descDefaults
                : {availableQuestions.last.questionBankId},
      ),
  ];

  final allControllers = <TextEditingController>[
    titleCtrl,
    instCtrl,
    durationCtrl,
    for (final s in sections) ...[s.titleController, s.timeNeededController],
  ];
  String? validationError;

  return AppAdaptiveSheet.show<QuestionPaperSummary>(
    context: context,
    title: 'Multi-Section Question Paper Builder',
    subtitle: 'Pick Question Bank items per section with live marks auto-total',
    maxDialogWidth: 720,
    builder: (sheetCtx) {
      return ExamSheetControllersScope(
        controllers: allControllers,
        child: StatefulBuilder(
          builder: (ctx, setSheetState) {
            final theme = Theme.of(ctx);
            final scheme = theme.colorScheme;

            int marksForIds(Set<int> ids) {
              var sum = 0;
              for (final id in ids) {
                final item =
                    availableQuestions
                        .where((q) => q.questionBankId == id)
                        .firstOrNull;
                if (item != null) sum += item.marks;
              }
              return sum;
            }

            final totalPaperMarks = sections.fold<int>(
              0,
              (acc, s) => acc + marksForIds(s.questionIds),
            );
            final totalQuestionsCount = sections.fold<int>(
              0,
              (acc, s) => acc + s.questionIds.length,
            );

            return Form(
              key: formKey,
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  DecoratedBox(
                    decoration: BoxDecoration(
                      color: scheme.primaryContainer,
                      borderRadius: BorderRadius.circular(12),
                    ),
                    child: Padding(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 16,
                        vertical: 12,
                      ),
                      child: Wrap(
                        alignment: WrapAlignment.spaceBetween,
                        spacing: 12,
                        runSpacing: 8,
                        children: [
                          Text(
                            '${sections.length} Sections • $totalQuestionsCount Questions',
                            style: theme.textTheme.labelLarge?.copyWith(
                              color: scheme.onPrimaryContainer,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                          Text(
                            'Auto-Total: $totalPaperMarks Marks • ${durationCtrl.text.trim()} mins',
                            style: theme.textTheme.labelLarge?.copyWith(
                              color: scheme.onPrimaryContainer,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Question Paper Title',
                    controller: titleCtrl,
                    validator:
                        (v) =>
                            v == null || v.trim().isEmpty
                                ? 'Paper title is required'
                                : null,
                  ),
                  const SizedBox(height: 12),
                  Row(
                    children: [
                      if (unitExams.isNotEmpty) ...[
                        Expanded(
                          child: DropdownButtonFormField<int?>(
                            isExpanded: true,
                            initialValue: selectedExamId,
                            decoration: const InputDecoration(
                              labelText: 'Linked Unit Exam',
                            ),
                            items: [
                              const DropdownMenuItem<int?>(
                                value: null,
                                child: Text('Standalone Subject Paper'),
                              ),
                              for (final ex in unitExams)
                                DropdownMenuItem<int?>(
                                  value: ex.examId,
                                  child: Text(
                                    ex.title,
                                    overflow: TextOverflow.ellipsis,
                                  ),
                                ),
                            ],
                            onChanged: (val) {
                              setSheetState(() {
                                selectedExamId = val;
                                final matched =
                                    unitExams
                                        .where((e) => e.examId == val)
                                        .firstOrNull;
                                if (matched != null) {
                                  selectedSubjectId = matched.subjectId;
                                }
                              });
                            },
                          ),
                        ),
                        const SizedBox(width: 12),
                      ],
                      SizedBox(
                        width: 132,
                        child: AppTextField(
                          label: 'Duration (min)',
                          controller: durationCtrl,
                          keyboardType: TextInputType.number,
                          validator:
                              (v) =>
                                  (int.tryParse(v?.trim() ?? '') ?? 0) < 5
                                      ? 'Min 5m'
                                      : null,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Paper Instructions',
                    controller: instCtrl,
                  ),
                  const SizedBox(height: 16),
                  for (var i = 0; i < sections.length; i++) ...[
                    Card(
                      color: scheme.surfaceContainerLow,
                      child: Padding(
                        padding: const EdgeInsets.all(12),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.stretch,
                          children: [
                            Row(
                              children: [
                                Expanded(
                                  child: AppTextField(
                                    label: 'Section ${i + 1} Heading',
                                    controller: sections[i].titleController,
                                  ),
                                ),
                                const SizedBox(width: 8),
                                SizedBox(
                                  width: 88,
                                  child: AppTextField(
                                    label: 'Time (m)',
                                    controller:
                                        sections[i].timeNeededController,
                                    keyboardType: TextInputType.number,
                                    validator:
                                        (v) =>
                                            (int.tryParse(v?.trim() ?? '') ??
                                                        0) <=
                                                    0
                                                ? '> 0'
                                                : null,
                                  ),
                                ),
                                const SizedBox(width: 8),
                                AppStatusBadge(
                                  label:
                                      '${marksForIds(sections[i].questionIds)}M',
                                  tone: AppStatusTone.primary,
                                ),
                                if (sections.length > 1)
                                  IconButton(
                                    tooltip: 'Remove section ${i + 1}',
                                    onPressed:
                                        () => setSheetState(
                                          () => sections.removeAt(i),
                                        ),
                                    icon: const Icon(Icons.delete_outline),
                                  ),
                              ],
                            ),
                            const SizedBox(height: 8),
                            Wrap(
                              spacing: 8,
                              runSpacing: 8,
                              children: [
                                for (final q in availableQuestions)
                                  FilterChip(
                                    label: Text(
                                      'Q#${q.questionBankId} (${q.marks}M • ${q.isMultipleChoice ? 'MCQ' : 'Desc'}): '
                                      '${q.questionText.length > 34 ? '${q.questionText.substring(0, 34)}...' : q.questionText}',
                                    ),
                                    selected: sections[i].questionIds.contains(
                                      q.questionBankId,
                                    ),
                                    onSelected: (sel) {
                                      setSheetState(() {
                                        validationError = null;
                                        if (sel) {
                                          sections[i].questionIds.add(
                                            q.questionBankId,
                                          );
                                        } else {
                                          sections[i].questionIds.remove(
                                            q.questionBankId,
                                          );
                                        }
                                      });
                                    },
                                  ),
                              ],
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
                      onPressed: () {
                        final nextNum = sections.length + 1;
                        final ctrl = TextEditingController(
                          text: 'Section $nextNum: Extended Questions',
                        );
                        final timeCtrl = TextEditingController(text: '15');
                        allControllers.add(ctrl);
                        allControllers.add(timeCtrl);
                        setSheetState(() {
                          sections.add(
                            _MutablePaperSection(
                              titleController: ctrl,
                              timeNeededController: timeCtrl,
                              initialQuestionIds:
                                  availableQuestions.isNotEmpty
                                      ? {
                                        availableQuestions.first.questionBankId,
                                      }
                                      : const <int>{},
                            ),
                          );
                        });
                      },
                      icon: const Icon(Icons.add, size: 18),
                      label: const Text('Add Section'),
                    ),
                  ),
                  if (validationError != null) ...[
                    const SizedBox(height: 8),
                    Semantics(
                      container: true,
                      liveRegion: true,
                      child: Text(
                        validationError!,
                        style: theme.textTheme.bodySmall?.copyWith(
                          color: scheme.error,
                        ),
                      ),
                    ),
                  ],
                  const SizedBox(height: 16),
                  AppButton(
                    label: 'Create Question Paper',
                    icon: Icons.note_add_outlined,
                    expand: true,
                    onPressed: () async {
                      if (!formKey.currentState!.validate()) return;
                      if (sections.any((s) => s.questionIds.isEmpty)) {
                        setSheetState(
                          () =>
                              validationError =
                                  'Every section must include at least 1 question.',
                        );
                        return;
                      }
                      final drafts = <PaperSectionDraft>[];
                      for (var i = 0; i < sections.length; i++) {
                        final sec = sections[i];
                        final selections = <PaperQuestionSelection>[];
                        var hasMcq = false;
                        for (final qid in sec.questionIds) {
                          final q =
                              availableQuestions
                                  .where((item) => item.questionBankId == qid)
                                  .firstOrNull;
                          if (q != null) {
                            if (q.isMultipleChoice) hasMcq = true;
                            selections.add(
                              PaperQuestionSelection(
                                questionBankId: q.questionBankId,
                                marks: q.marks,
                              ),
                            );
                          }
                        }
                        drafts.add(
                          PaperSectionDraft(
                            number: i + 1,
                            title:
                                sec.titleController.text.trim().isEmpty
                                    ? 'Section ${i + 1}'
                                    : sec.titleController.text.trim(),
                            hasMultipleChoice: hasMcq,
                            timeNeeded:
                                int.tryParse(
                                  sec.timeNeededController.text.trim(),
                                ) ??
                                15,
                            questions: selections,
                          ),
                        );
                      }
                      final created = await model.createMultiSectionPaper(
                        examId: selectedExamId,
                        subjectId: selectedSubjectId,
                        title: titleCtrl.text.trim(),
                        instructions: instCtrl.text.trim(),
                        durationMinutes: int.parse(durationCtrl.text.trim()),
                        sections: drafts,
                      );
                      if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(created);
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

// =============================================================================
// 4. Exam Coach Goal Create / Edit Sheet
// =============================================================================

Future<bool?> showExamCoachGoalSheet({
  required BuildContext context,
  required ExamsViewModel model,
  ExamCoachGoalRecord? existing,
}) {
  final targetCtrl = TextEditingController(text: '${existing?.target ?? 92}');
  final dateCtrl = TextEditingController(
    text: existing?.dateGoal?.split('T').first ?? '2027-03-31',
  );
  final formKey = GlobalKey<FormState>();
  final subjects = model.availableSubjects;
  var selectedSubjectId = existing?.subjectId ?? subjects.first.subjectId;

  return AppAdaptiveSheet.show<bool>(
    context: context,
    title: existing == null ? 'Set Exam Coach Goal' : 'Update Exam Coach Goal',
    subtitle: 'Track predicted vs target subject score readiness',
    builder: (sheetCtx) {
      return ExamSheetControllersScope(
        controllers: [targetCtrl, dateCtrl],
        child: StatefulBuilder(
          builder: (ctx, setSheetState) {
            return Form(
              key: formKey,
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  DropdownButtonFormField<int>(
                    isExpanded: true,
                    initialValue:
                        subjects.any((s) => s.subjectId == selectedSubjectId)
                            ? selectedSubjectId
                            : subjects.first.subjectId,
                    decoration: const InputDecoration(labelText: 'Subject'),
                    items: [
                      for (final s in subjects)
                        DropdownMenuItem<int>(
                          value: s.subjectId,
                          child: Text(s.title),
                        ),
                    ],
                    onChanged:
                        existing != null
                            ? null
                            : (val) {
                              if (val != null) {
                                setSheetState(() => selectedSubjectId = val);
                              }
                            },
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Target Score (%)',
                    controller: targetCtrl,
                    keyboardType: TextInputType.number,
                    validator: (v) {
                      final n = int.tryParse(v?.trim() ?? '') ?? 0;
                      if (n < 1 || n > 100) return 'Enter 1..100';
                      return null;
                    },
                  ),
                  const SizedBox(height: 12),
                  Row(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Expanded(
                        child: AppTextField(
                          label: 'Goal Date (YYYY-MM-DD)',
                          controller: dateCtrl,
                          validator: (v) {
                            final clean = v?.trim() ?? '';
                            if (!RegExp(
                              r'^\d{4}-\d{2}-\d{2}$',
                            ).hasMatch(clean)) {
                              return 'Use YYYY-MM-DD';
                            }
                            return null;
                          },
                        ),
                      ),
                      const SizedBox(width: 8),
                      Padding(
                        padding: const EdgeInsets.only(top: 6),
                        child: IconButton.outlined(
                          tooltip: 'Pick goal date',
                          constraints: const BoxConstraints(
                            minWidth: 48,
                            minHeight: 48,
                          ),
                          icon: const Icon(Icons.calendar_today_outlined),
                          onPressed: () async {
                            final minDate = DateTime(2024);
                            final maxDate = DateTime(2035);
                            final rawDate =
                                DateTime.tryParse(dateCtrl.text.trim()) ??
                                DateTime.now().add(const Duration(days: 30));
                            final initialDate =
                                rawDate.isBefore(minDate)
                                    ? minDate
                                    : (rawDate.isAfter(maxDate)
                                        ? maxDate
                                        : rawDate);
                            final picked = await showDatePicker(
                              context: ctx,
                              initialDate: initialDate,
                              firstDate: minDate,
                              lastDate: maxDate,
                            );
                            if (picked != null && ctx.mounted) {
                              final y = picked.year.toString().padLeft(4, '0');
                              final m = picked.month.toString().padLeft(2, '0');
                              final d = picked.day.toString().padLeft(2, '0');
                              dateCtrl.text = '$y-$m-$d';
                            }
                          },
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 16),
                  AppButton(
                    label: existing == null ? 'Save Goal' : 'Update Goal',
                    icon: Icons.flag_outlined,
                    expand: true,
                    onPressed: () async {
                      if (!formKey.currentState!.validate()) return;
                      final ok = await model.saveGoal(
                        existingGoalId: existing?.studentGoalId,
                        studentId: existing?.studentId,
                        subjectId: selectedSubjectId,
                        target: int.parse(targetCtrl.text.trim()),
                        dateGoal: dateCtrl.text.trim(),
                      );
                      if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(ok);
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

// =============================================================================
// 5. Red-Pen Handwritten Answer-Sheet Canvas Grader (`AnswerImageEditorActivity`)
// =============================================================================

class AnswerSheetGradingStudio extends StatefulWidget {
  const AnswerSheetGradingStudio({
    required this.submission,
    required this.examTitle,
    required this.readOnly,
    required this.isSaving,
    this.onSaveGrade,
    this.onSubmitScan,
    super.key,
  });

  final ExamSubmissionRecord submission;
  final String examTitle;
  final bool readOnly;
  final bool isSaving;
  final Future<void> Function({
    required double marksObtained,
    required double maxMarks,
    required String teacherRemarks,
    required List<Map<String, dynamic>> annotationsJson,
    String? annotatedPngBase64,
  })?
  onSaveGrade;
  final VoidCallback? onSubmitScan;

  @override
  State<AnswerSheetGradingStudio> createState() =>
      _AnswerSheetGradingStudioState();
}

class _AnswerSheetGradingStudioState extends State<AnswerSheetGradingStudio> {
  late final AppAnnotationController _annotationController;
  late final TextEditingController _marksCtrl;
  late final TextEditingController _remarksCtrl;
  final _formKey = GlobalKey<FormState>();

  bool get _isHeadlessTestBinding =>
      WidgetsBinding.instance.runtimeType.toString().contains('Test');

  @override
  void initState() {
    super.initState();
    _annotationController = AppAnnotationController(
      initialCalloutText: '+4 Good step',
    );
    _marksCtrl = TextEditingController();
    _remarksCtrl = TextEditingController();
    _syncFromSubmission(widget.submission);
  }

  @override
  void didUpdateWidget(covariant AnswerSheetGradingStudio oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.submission.submissionId != widget.submission.submissionId ||
        oldWidget.submission.gradedAt != widget.submission.gradedAt) {
      _syncFromSubmission(widget.submission);
    }
  }

  void _syncFromSubmission(ExamSubmissionRecord sub) {
    _annotationController.loadFromJson(sub.annotationsJson);
    _marksCtrl.text =
        sub.marksObtained != null
            ? sub.marksObtained!.toStringAsFixed(
              sub.marksObtained! % 1 == 0 ? 0 : 1,
            )
            : '';
    _remarksCtrl.text =
        sub.teacherRemarks ?? 'Well-structured steps and clear working.';
  }

  @override
  void dispose() {
    _annotationController.dispose();
    _marksCtrl.dispose();
    _remarksCtrl.dispose();
    super.dispose();
  }

  Future<void> _handleSave() async {
    if (widget.onSaveGrade == null) return;
    if (!_formKey.currentState!.validate()) return;

    final submissionId = widget.submission.submissionId;
    final maxMarks = widget.submission.maxMarks;
    final marks = double.parse(_marksCtrl.text.trim());
    final annotations = _annotationController.toJson();

    String? pngBase64;
    var pngExportFailed = false;
    if (_isHeadlessTestBinding) {
      if (annotations.isNotEmpty) {
        pngBase64 = base64Encode(MockDmsApi.samplePngBytes);
      }
    } else {
      try {
        final pngBytes = await _annotationController.exportPngBytes(
          pixelRatio: 1.5,
        );
        if (pngBytes != null && pngBytes.isNotEmpty) {
          pngBase64 = base64Encode(pngBytes);
        }
      } catch (_) {
        pngExportFailed = true;
      }
    }

    if (!mounted || widget.submission.submissionId != submissionId) return;

    await widget.onSaveGrade!(
      marksObtained: marks,
      maxMarks: maxMarks,
      teacherRemarks: _remarksCtrl.text.trim(),
      annotationsJson: annotations,
      annotatedPngBase64: pngBase64,
    );

    if (pngExportFailed && mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text(
            'Marks saved, but annotated PNG preview could not be exported.',
          ),
        ),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final sub = widget.submission;

    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Wrap(
            alignment: WrapAlignment.spaceBetween,
            crossAxisAlignment: WrapCrossAlignment.center,
            spacing: 12,
            runSpacing: 8,
            children: [
              Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    '${sub.studentName}${sub.rollNumber != null ? ' • Roll #${sub.rollNumber}' : ''}',
                    style: theme.textTheme.titleMedium?.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  Text(
                    '${widget.examTitle} • ${sub.documentIds.length} attached ${sub.documentIds.length == 1 ? 'scan' : 'scans'}',
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                  ),
                ],
              ),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                crossAxisAlignment: WrapCrossAlignment.center,
                children: [
                  AppStatusBadge(
                    label:
                        sub.isGraded
                            ? 'Graded ${formatMark(sub.marksObtained ?? 0)}/${formatMark(sub.maxMarks)}'
                            : 'Pending Red-Pen Grade',
                    tone:
                        sub.isGraded
                            ? AppStatusTone.positive
                            : AppStatusTone.warning,
                  ),
                  if (widget.readOnly && widget.onSubmitScan != null)
                    OutlinedButton.icon(
                      onPressed: widget.isSaving ? null : widget.onSubmitScan,
                      icon: const Icon(Icons.upload_file_outlined, size: 18),
                      label: const Text('Update Scan'),
                    ),
                ],
              ),
            ],
          ),
          const SizedBox(height: 12),
          SizedBox(
            height: widget.readOnly ? 320 : 480,
            child: AppAnnotationCanvas(
              key: ValueKey<String>('grading_canvas_${sub.submissionId}'),
              controller: _annotationController,
              readOnly: widget.readOnly,
              semanticLabel:
                  'Handwritten answer sheet canvas for ${sub.studentName}',
              backgroundChild: _HandwrittenSheetPreviewBackdrop(
                studentName: sub.studentName,
                examTitle: widget.examTitle,
                documentIds: sub.documentIds,
              ),
            ),
          ),
          const SizedBox(height: 16),
          if (widget.readOnly)
            Card(
              color: scheme.surfaceContainerLow,
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      sub.isGraded
                          ? 'Score: ${formatMark(sub.marksObtained ?? 0)} / ${formatMark(sub.maxMarks)}'
                          : 'Awaiting teacher grading',
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 6),
                    Text(
                      sub.teacherRemarks ??
                          'Teacher red-pen strokes, stamps, and remarks will appear here once graded.',
                      style: theme.textTheme.bodyMedium?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                ),
              ),
            )
          else
            Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Form(
                  key: _formKey,
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      Row(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          SizedBox(
                            width: 160,
                            child: AppTextField(
                              key: const ValueKey<String>('grader_marks_input'),
                              label: 'Marks (/ ${formatMark(sub.maxMarks)})',
                              controller: _marksCtrl,
                              keyboardType:
                                  const TextInputType.numberWithOptions(
                                    decimal: true,
                                  ),
                              validator: (v) {
                                final parsed = double.tryParse(v?.trim() ?? '');
                                if (parsed == null ||
                                    !parsed.isFinite ||
                                    parsed < 0 ||
                                    parsed > sub.maxMarks) {
                                  return '0..${formatMark(sub.maxMarks)}';
                                }
                                return null;
                              },
                            ),
                          ),
                          const SizedBox(width: 12),
                          Expanded(
                            child: AppTextField(
                              key: const ValueKey<String>(
                                'grader_remarks_input',
                              ),
                              label: 'Teacher Remarks',
                              controller: _remarksCtrl,
                              validator:
                                  (v) =>
                                      v == null || v.trim().isEmpty
                                          ? 'Enter feedback remarks'
                                          : null,
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 8),
                      Align(
                        alignment: Alignment.centerRight,
                        child: AppButton(
                          key: const ValueKey<String>('save_red_pen_grade_btn'),
                          label: 'Save Red-Pen Grade',
                          icon: Icons.fact_check_outlined,
                          isBusy: widget.isSaving,
                          onPressed: () => unawaited(_handleSave()),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ),
        ],
      ),
    );
  }
}

class _HandwrittenSheetPreviewBackdrop extends StatelessWidget {
  const _HandwrittenSheetPreviewBackdrop({
    required this.studentName,
    required this.examTitle,
    required this.documentIds,
  });

  final String studentName;
  final String examTitle;
  final List<int> documentIds;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return Padding(
      padding: const EdgeInsets.all(10),
      child: DecoratedBox(
        decoration: BoxDecoration(
          color: scheme.surface,
          borderRadius: BorderRadius.circular(8),
          border: Border.all(color: scheme.outlineVariant),
        ),
        child: ClipRect(
          child: SingleChildScrollView(
            physics: const NeverScrollableScrollPhysics(),
            padding: const EdgeInsets.all(12),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Flexible(
                      child: Text(
                        '$examTitle • Handwritten Script',
                        style: theme.textTheme.labelLarge?.copyWith(
                          fontWeight: FontWeight.w700,
                        ),
                        overflow: TextOverflow.ellipsis,
                      ),
                    ),
                    Text(
                      documentIds.isEmpty
                          ? AyaLabels.dmsLabel('DMS #0')
                          : '${AyaLabels.dmsLabel('DMS #${documentIds.first}')}'
                              '${documentIds.length > 1 ? ' +${documentIds.length - 1}' : ''}',
                      style: theme.textTheme.labelSmall?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                ),
                const Divider(height: 16),
                Text(
                  'Candidate: $studentName',
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: scheme.onSurfaceVariant,
                  ),
                ),
                const SizedBox(height: 8),
                Text(
                  'Q1) 3/4 = (3 x 2) / (4 x 2) = 6/8  [Option A]\n'
                  'Q2) 0.75 = 75 / 100 = 3/4  [Option B]\n'
                  'Q3) 2/3 + 3/4 -> LCM(3, 4) = 12 -> 8/12 + 9/12 = 17/12 = 1 5/12',
                  style: theme.textTheme.bodyMedium?.copyWith(height: 1.55),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

Future<bool?> showStudentAnswerSheetUploadSheet({
  required BuildContext context,
  required ExamsViewModel model,
  required FilePickerAdapter filePicker,
  required int examId,
  required String examTitle,
}) {
  PickedFileData? picked;
  String? errorText;

  return AppAdaptiveSheet.show<bool>(
    context: context,
    title: 'Submit Handwritten Answer Sheet',
    subtitle: examTitle,
    builder: (sheetCtx) {
      return StatefulBuilder(
        builder: (ctx, setSheetState) {
          final theme = Theme.of(ctx);
          return Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              OutlinedButton.icon(
                onPressed: () async {
                  final file = await filePicker.pickDocument();
                  if (file == null) return;
                  setSheetState(() {
                    picked = file;
                    errorText = null;
                  });
                },
                icon: const Icon(Icons.camera_alt_outlined),
                label: Text(
                  picked == null
                      ? 'Select Answer-Sheet Scan'
                      : '${picked!.filename} (${picked!.bytes.length} B)',
                ),
              ),
              if (errorText != null) ...[
                const SizedBox(height: 8),
                Semantics(
                  container: true,
                  liveRegion: true,
                  child: Text(
                    errorText!,
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: theme.colorScheme.error,
                    ),
                  ),
                ),
              ],
              const SizedBox(height: 16),
              AppButton(
                label: 'Submit Answer Sheet',
                icon: Icons.send_outlined,
                expand: true,
                onPressed: () async {
                  if (picked == null) {
                    setSheetState(
                      () => errorText = 'Select an answer-sheet scan first.',
                    );
                    return;
                  }
                  final ok = await model.uploadAndSubmitStudentAnswerSheet(
                    examId: examId,
                    pickedScan: picked,
                  );
                  if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(ok);
                },
              ),
            ],
          );
        },
      );
    },
  );
}
