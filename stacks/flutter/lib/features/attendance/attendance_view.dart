import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/ops/ops_api.dart';
import '../../core/school/school_api.dart';
import '../../core/school/school_models.dart';
import 'attendance_view_model.dart';

class AttendanceView extends StatelessWidget {
  const AttendanceView({
    required this.authApi,
    required this.schoolApi,
    required this.opsApi,
    this.diagnostics = const NoopDiagnostics(),
    super.key,
  });

  final AuthApi authApi;
  final SchoolApi schoolApi;
  final OpsApi opsApi;
  final Diagnostics diagnostics;

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<AttendanceViewModel>.reactive(
      viewModelBuilder:
          () => AttendanceViewModel(authApi, schoolApi, opsApi, diagnostics),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        final isRollMode =
            model.section == AttendanceSection.daily ||
            model.section == AttendanceSection.period;
        final canSaveRoll =
            isRollMode && model.canEdit && model.records.isNotEmpty;

        return AppPageScaffold(
          title: 'Attendance',
          subtitle: 'Daily and period roll call for your classes',
          onRefresh: model.load,
          actions: [
            if (canSaveRoll)
              model.hasUnsavedChanges
                  ? AppButton(
                    label: 'Save Attendance',
                    icon: Icons.check,
                    isBusy: model.isSaving,
                    onPressed:
                        model.isSaving ? null : () => _save(context, model),
                  )
                  : OutlinedButton.icon(
                    onPressed: null,
                    icon: const Icon(Icons.check, size: 18),
                    label: const Text('All Changes Saved'),
                  ),
            if (model.isEmployeeSection && model.canWriteEmployeeRoll)
              AppButton(
                label:
                    model.section == AttendanceSection.employeeHourly
                        ? 'Record Hourly Roll'
                        : 'Record Staff Roll',
                icon: Icons.badge_outlined,
                isBusy: model.isSaving,
                onPressed:
                    model.isSaving
                        ? null
                        : () => _openStaffRollSheet(context, model),
              ),
          ],
          body: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              _ControlsBar(model: model),
              if (model.isEmployeeSection && model.canWriteEmployeeRoll) ...[
                const SizedBox(height: 10),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    OutlinedButton.icon(
                      onPressed:
                          model.isSaving ||
                                  (model.employeeAttendance?.employees ??
                                          const [])
                                      .isEmpty
                              ? null
                              : () => unawaited(
                                model.saveEmployeeRoll(
                                  present:
                                      model
                                          .employeeAttendance!
                                          .employees
                                          .length,
                                  absent: 0,
                                  quickFill: 'all_present',
                                ),
                              ),
                      icon: const Icon(Icons.auto_fix_high_outlined, size: 18),
                      label: const Text('Quick-Fill Staff Present'),
                    ),
                  ],
                ),
              ],
              const SizedBox(height: 6),
              if (model.errorMessage != null)
                AppErrorState(
                  title: 'Attendance unavailable',
                  message: model.errorMessage!,
                  onRetry: model.load,
                )
              else if (model.isBusy && !model.hasLoaded)
                const AppSkeletonList(label: 'Loading attendance')
              else if (model.section == AttendanceSection.defaulters)
                _DefaultersBody(model: model)
              else if (model.isEmployeeSection)
                _StaffAttendanceBody(model: model)
              else if (model.records.isEmpty)
                AppEmptyState(
                  title:
                      model.section == AttendanceSection.absentees
                          ? 'Zero absentees today'
                          : 'No attendance records yet',
                  message:
                      model.section == AttendanceSection.absentees
                          ? 'Every student in this division is marked present.'
                          : 'No student attendance entries were found for this date.',
                  icon: Icons.fact_check_outlined,
                  action:
                      isRollMode &&
                              model.canEdit &&
                              model.selectedDivision != null
                          ? AppButton(
                            label: 'Start Roll Call (Mark All Present)',
                            icon: Icons.fact_check_outlined,
                            isBusy: model.isSaving,
                            onPressed:
                                model.isSaving
                                    ? null
                                    : () => _quickFill(
                                      context,
                                      model,
                                      allPresent: true,
                                    ),
                          )
                          : null,
                )
              else ...[
                Wrap(
                  spacing: 8,
                  runSpacing: 6,
                  crossAxisAlignment: WrapCrossAlignment.center,
                  children: [
                    _SummaryRow(model: model),
                    if (canSaveRoll) ...[
                      TextButton.icon(
                        style: TextButton.styleFrom(
                          visualDensity: VisualDensity.compact,
                          tapTargetSize: MaterialTapTargetSize.shrinkWrap,
                          padding: const EdgeInsets.symmetric(
                            horizontal: 8,
                            vertical: 4,
                          ),
                        ),
                        onPressed:
                            model.isSaving
                                ? null
                                : () => _quickFill(
                                  context,
                                  model,
                                  allPresent: true,
                                ),
                        icon: const Icon(
                          Icons.auto_fix_high_outlined,
                          size: 16,
                        ),
                        label: const Text('Mark All Present'),
                      ),
                      TextButton.icon(
                        style: TextButton.styleFrom(
                          visualDensity: VisualDensity.compact,
                          tapTargetSize: MaterialTapTargetSize.shrinkWrap,
                          padding: const EdgeInsets.symmetric(
                            horizontal: 8,
                            vertical: 4,
                          ),
                        ),
                        onPressed:
                            model.isSaving
                                ? null
                                : () => _quickFill(
                                  context,
                                  model,
                                  allPresent: false,
                                ),
                        icon: const Icon(Icons.remove_done_outlined, size: 16),
                        label: const Text('Mark All Absent'),
                      ),
                      TextButton.icon(
                        style: TextButton.styleFrom(
                          visualDensity: VisualDensity.compact,
                          tapTargetSize: MaterialTapTargetSize.shrinkWrap,
                          padding: const EdgeInsets.symmetric(
                            horizontal: 8,
                            vertical: 4,
                          ),
                        ),
                        onPressed:
                            model.isSaving
                                ? null
                                : () => _openQuickFillWandSheet(context, model),
                        icon: const Icon(Icons.tune_outlined, size: 16),
                        label: const Text('Quick-Fill Wand'),
                      ),
                    ],
                  ],
                ),
                const SizedBox(height: 8),
                for (var index = 0; index < model.records.length; index++) ...[
                  if (index > 0) const SizedBox(height: 6),
                  _AttendanceRecordCard(
                    record: model.records[index],
                    canEdit:
                        model.canEdit &&
                        model.section != AttendanceSection.absentees,
                    isSaving: model.isSaving,
                    onStatusChanged:
                        (status) => model.setStudentStatus(
                          model.records[index].studentId,
                          status,
                        ),
                  ),
                ],
              ],
            ],
          ),
        );
      },
    );
  }

  Future<void> _quickFill(
    BuildContext context,
    AttendanceViewModel model, {
    required bool allPresent,
  }) async {
    if (!allPresent) {
      final confirmed = await showDialog<bool>(
        context: context,
        builder:
            (dialogCtx) => AlertDialog(
              title: const Text('Mark all students absent?'),
              content: Text(
                'This will mark every student in this class absent for ${model.selectedDate}. You can undo right after.',
              ),
              actions: [
                TextButton(
                  onPressed: () => Navigator.of(dialogCtx).pop(false),
                  child: const Text('Cancel'),
                ),
                FilledButton(
                  onPressed: () => Navigator.of(dialogCtx).pop(true),
                  child: const Text('Mark All Absent'),
                ),
              ],
            ),
      );
      if (confirmed != true || !context.mounted) return;
    }

    final snapshot = <int, AttendanceStatus>{
      for (final r in model.records) r.studentId: r.status,
    };
    final snapshotDate = model.selectedDate;
    final snapshotDivId = model.selectedDivision?.schoolDivId;
    final snapshotSection = model.section;
    final ok = await model.quickFillRollCall(allPresent: allPresent);
    if (!context.mounted) return;
    ScaffoldMessenger.of(context)
      ..clearSnackBars()
      ..showSnackBar(
        SnackBar(
          content: Text(
            ok
                ? (allPresent
                    ? 'Marked all students present for $snapshotDate'
                    : 'Marked all students absent for $snapshotDate')
                : (model.actionErrorMessage ?? 'Quick-fill failed.'),
          ),
          action:
              ok
                  ? SnackBarAction(
                    label: 'Undo',
                    onPressed: () {
                      if (model.section != snapshotSection ||
                          model.selectedDate != snapshotDate ||
                          model.selectedDivision?.schoolDivId !=
                              snapshotDivId) {
                        return;
                      }
                      for (final entry in snapshot.entries) {
                        model.setStudentStatus(entry.key, entry.value);
                      }
                      unawaited(model.saveAttendance());
                    },
                  )
                  : null,
        ),
      );
  }

  Future<void> _openQuickFillWandSheet(
    BuildContext context,
    AttendanceViewModel model,
  ) async {
    var baseAllPresent = true;
    final exceptions = <int>{...model.quickFillExceptions};

    final applied = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Quick-Fill Roll-Call Wand',
      subtitle: 'Pick a default status and tap any student exceptions',
      builder: (sheetCtx) {
        return StatefulBuilder(
          builder: (sheetCtx, setModalState) {
            return Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                SegmentedButton<bool>(
                  segments: const [
                    ButtonSegment(value: true, label: Text('Default Present')),
                    ButtonSegment(value: false, label: Text('Default Absent')),
                  ],
                  selected: {baseAllPresent},
                  onSelectionChanged:
                      (s) => setModalState(() => baseAllPresent = s.first),
                ),
                const SizedBox(height: 12),
                for (final st in model.records)
                  CheckboxListTile(
                    contentPadding: EdgeInsets.zero,
                    value: exceptions.contains(st.studentId),
                    title: Text(st.studentName),
                    subtitle: Text(
                      exceptions.contains(st.studentId)
                          ? (baseAllPresent
                              ? 'Exception: Mark Absent'
                              : 'Exception: Mark Present')
                          : (baseAllPresent
                              ? 'Default: Present'
                              : 'Default: Absent'),
                    ),
                    onChanged: (checked) {
                      setModalState(() {
                        if (checked == true) {
                          exceptions.add(st.studentId);
                        } else {
                          exceptions.remove(st.studentId);
                        }
                      });
                    },
                  ),
                const SizedBox(height: 16),
                AppButton(
                  label: 'Apply Quick-Fill Roll Call',
                  icon: Icons.auto_fix_high_outlined,
                  expand: true,
                  onPressed: () async {
                    final ok = await model.quickFillRollCall(
                      allPresent: baseAllPresent,
                      exceptionIds: exceptions.toList(),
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

    if (applied == true && context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Quick-Fill roll call saved.')),
      );
    }
  }

  Future<void> _save(BuildContext context, AttendanceViewModel model) async {
    final ok = await model.saveAttendance();
    if (!context.mounted) return;
    ScaffoldMessenger.of(context)
      ..clearSnackBars()
      ..showSnackBar(
        SnackBar(
          content: Text(
            ok
                ? 'Attendance saved for ${model.selectedDate}'
                : (model.actionErrorMessage ?? 'Could not save attendance.'),
          ),
        ),
      );
  }

  Future<void> _openStaffRollSheet(
    BuildContext context,
    AttendanceViewModel model,
  ) async {
    final isHourly = model.section == AttendanceSection.employeeHourly;
    final employeesCount = model.employeeAttendance?.employees.length ?? 0;
    final presentCtrl = TextEditingController(text: '$employeesCount');
    final absentCtrl = TextEditingController(text: '0');
    final hourCtrl = TextEditingController(text: '1');
    final titleCtrl = TextEditingController(
      text:
          isHourly
              ? 'Staff Hourly Roll ${model.selectedDate} H1'
              : 'Staff Daily Roll ${model.selectedDate}',
    );
    final formKey = GlobalKey<FormState>();

    final saved = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: isHourly ? 'Record Staff Hourly Roll' : 'Record Staff Daily Roll',
      subtitle: 'Date: ${model.selectedDate}',
      builder: (sheetCtx) {
        return _SheetControllerScope(
          controllers: [presentCtrl, absentCtrl, hourCtrl, titleCtrl],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AppTextField(label: 'Title', controller: titleCtrl),
                if (isHourly) ...[
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Shift Hour (1-8)',
                    controller: hourCtrl,
                    keyboardType: TextInputType.number,
                  ),
                ],
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Present Count',
                  controller: presentCtrl,
                  keyboardType: TextInputType.number,
                  validator:
                      (v) =>
                          (int.tryParse(v?.trim() ?? '') ?? -1) < 0
                              ? 'Enter a valid non-negative count'
                              : null,
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Absent Count',
                  controller: absentCtrl,
                  keyboardType: TextInputType.number,
                  validator:
                      (v) =>
                          (int.tryParse(v?.trim() ?? '') ?? -1) < 0
                              ? 'Enter a valid non-negative count'
                              : null,
                ),
                const SizedBox(height: 16),
                AppButton(
                  label: 'Save Staff Roll',
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final ok = await model.saveEmployeeRoll(
                      present: int.parse(presentCtrl.text.trim()),
                      absent: int.parse(absentCtrl.text.trim()),
                      hour:
                          isHourly ? int.tryParse(hourCtrl.text.trim()) : null,
                      title: titleCtrl.text.trim(),
                    );
                    if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(ok);
                  },
                ),
              ],
            ),
          ),
        );
      },
    );

    if (saved == true && context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Staff attendance roll saved.')),
      );
    }
  }
}

class _ControlsBar extends StatelessWidget {
  const _ControlsBar({required this.model});

  final AttendanceViewModel model;

  @override
  Widget build(BuildContext context) {
    final modes = <(AttendanceSection, String)>[
      (AttendanceSection.daily, 'Student Daily'),
      (AttendanceSection.period, 'Student Period'),
      (AttendanceSection.absentees, 'Absentees'),
      (AttendanceSection.defaulters, 'Low Attendance'),
      if (model.canViewEmployeeAttendance) ...[
        (AttendanceSection.employeeDaily, 'Employee Daily'),
        (AttendanceSection.employeeHourly, 'Employee Hourly'),
      ],
    ];

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      mainAxisSize: MainAxisSize.min,
      children: [
        AyaUnderlineTabs(
          horizontalPadding: 0,
          selectedKey: model.section.name,
          onSelected: (key) {
            if (model.isBusy) return;
            final match = modes.where((m) => m.$1.name == key).firstOrNull?.$1;
            if (match != null) {
              unawaited(model.setSection(match));
            }
          },
          tabs: [
            for (final (section, label) in modes)
              AyaUnderlineTab(
                key: section.name,
                label: label,
                count:
                    section == AttendanceSection.absentees &&
                            model.absentCount > 0
                        ? model.absentCount
                        : null,
              ),
          ],
        ),
        const SizedBox(height: 10),
        Wrap(
          spacing: 10,
          runSpacing: 6,
          crossAxisAlignment: WrapCrossAlignment.center,
          children: [
            if (model.section != AttendanceSection.defaulters)
              OutlinedButton.icon(
                style: OutlinedButton.styleFrom(
                  visualDensity: VisualDensity.compact,
                  tapTargetSize: MaterialTapTargetSize.shrinkWrap,
                ),
                onPressed: model.isBusy ? null : () => _pickDate(context),
                icon: const Icon(Icons.calendar_today_outlined, size: 18),
                label: Text(model.selectedDate),
              ),
            if (model.canEdit &&
                model.divisions.isNotEmpty &&
                (model.section == AttendanceSection.daily ||
                    model.section == AttendanceSection.period ||
                    model.section == AttendanceSection.absentees))
              DropdownMenu<int>(
                initialSelection: model.selectedDivision?.schoolDivId,
                label: const Text('Class & Division'),
                inputDecorationTheme: const InputDecorationTheme(
                  isDense: true,
                  constraints: BoxConstraints(minHeight: 48),
                  contentPadding: EdgeInsets.symmetric(
                    horizontal: 12,
                    vertical: 10,
                  ),
                ),
                dropdownMenuEntries: [
                  for (final div in model.divisions)
                    DropdownMenuEntry(
                      value: div.schoolDivId,
                      label: div.displayLabel,
                    ),
                ],
                onSelected: (divId) {
                  if (divId == null) return;
                  final match =
                      model.divisions
                          .where((d) => d.schoolDivId == divId)
                          .firstOrNull;
                  if (match != null) {
                    unawaited(model.setDivision(match));
                  }
                },
              ),
          ],
        ),
      ],
    );
  }

  Future<void> _pickDate(BuildContext context) async {
    final parsed = DateTime.tryParse(model.selectedDate) ?? DateTime.now();
    final picked = await showDatePicker(
      context: context,
      initialDate: parsed,
      firstDate: DateTime(2020),
      lastDate: DateTime(2030),
    );
    if (picked == null) return;
    final month = picked.month.toString().padLeft(2, '0');
    final day = picked.day.toString().padLeft(2, '0');
    await model.setDate('${picked.year}-$month-$day');
  }
}

class _SummaryRow extends StatelessWidget {
  const _SummaryRow({required this.model});

  final AttendanceViewModel model;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final metrics = <(String, String, Color)>[
      ('Total', '${model.totalCount}', surfaces.mutedInk),
      ('Present', '${model.presentCount}', scheme.primary),
      (
        'Absent',
        '${model.absentCount}',
        model.absentCount > 0 ? scheme.error : surfaces.mutedInk,
      ),
      (
        'Late',
        '${model.lateCount}',
        model.lateCount > 0 ? scheme.tertiary : surfaces.mutedInk,
      ),
    ];

    return DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: surfaces.cardBorder),
        boxShadow: surfaces.cardShadows,
      ),
      child: Row(
        children: [
          for (var i = 0; i < metrics.length; i++) ...[
            if (i > 0)
              Container(width: 1, height: 34, color: surfaces.cardBorder),
            Expanded(
              child: MergeSemantics(
                key: ValueKey<String>(
                  'attendance-kpi-${metrics[i].$1.toLowerCase()}',
                ),
                child: Padding(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 10,
                    vertical: 10,
                  ),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          if (i > 0) ...[
                            Container(
                              width: 6,
                              height: 6,
                              decoration: BoxDecoration(
                                color: metrics[i].$3,
                                shape: BoxShape.circle,
                              ),
                            ),
                            const SizedBox(width: 5),
                          ],
                          Flexible(
                            child: Text(
                              metrics[i].$1,
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                              style: theme.textTheme.labelSmall?.copyWith(
                                color: surfaces.mutedInk,
                                fontWeight: FontWeight.w600,
                              ),
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 2),
                      Text(
                        metrics[i].$2,
                        style: AppTheme.dataTextStyle(
                          theme.textTheme.titleMedium?.copyWith(
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ),
          ],
        ],
      ),
    );
  }
}

class _DefaultersBody extends StatefulWidget {
  const _DefaultersBody({required this.model});

  final AttendanceViewModel model;

  @override
  State<_DefaultersBody> createState() => _DefaultersBodyState();
}

class _DefaultersBodyState extends State<_DefaultersBody> {
  double _threshold = 75;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final filtered =
        widget.model.defaulters
            .where((item) => item.attendancePercentage < _threshold)
            .toList();

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Material(
          color: scheme.surfaceContainerLow,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(14),
            side: BorderSide(color: scheme.outlineVariant),
          ),
          child: Padding(
            padding: const EdgeInsets.all(14),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Row(
                  children: [
                    Expanded(
                      child: Text(
                        'Low Attendance Threshold: < ${_threshold.round()}%',
                        style: AppTheme.tabular(
                          theme.textTheme.titleSmall?.copyWith(
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                      ),
                    ),
                    FilledButton.tonalIcon(
                      onPressed:
                          filtered.isEmpty
                              ? null
                              : () {
                                ScaffoldMessenger.of(context).showSnackBar(
                                  SnackBar(
                                    content: Text(
                                      'Prepared parent attendance alerts for ${filtered.length} ${filtered.length == 1 ? "student" : "students"}.',
                                    ),
                                  ),
                                );
                              },
                      icon: const Icon(Icons.campaign_outlined, size: 16),
                      label: Text('Notify Parents (${filtered.length})'),
                    ),
                  ],
                ),
                Semantics(
                  label: 'Low attendance threshold percentage',
                  child: Slider(
                    value: _threshold,
                    min: 50,
                    max: 95,
                    divisions: 9,
                    label: '< ${_threshold.round()}%',
                    semanticFormatterCallback:
                        (v) => 'Below ${v.round()} percent',
                    onChanged: (val) => setState(() => _threshold = val),
                  ),
                ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 12),
        if (filtered.isEmpty)
          AppEmptyState(
            title: 'No students below ${_threshold.round()}%',
            message:
                'All students meet this attendance threshold. Adjust the slider to inspect higher bands.',
            icon: Icons.verified_user_outlined,
          )
        else
          for (var index = 0; index < filtered.length; index++) ...[
            if (index > 0) const SizedBox(height: 8),
            () {
              final item = filtered[index];
              return Card(
                child: ListTile(
                  leading: AppRoleAvatar(
                    name: item.studentName,
                    role: AyaRoleThemeId.student,
                  ),
                  title: Text(
                    item.studentName,
                    style: theme.textTheme.titleMedium,
                  ),
                  subtitle: Text(
                    [
                      if (item.className.isNotEmpty) item.className,
                      if (item.subjectTitle != null &&
                          item.subjectTitle!.isNotEmpty)
                        item.subjectTitle!,
                      '${item.lecturesAttended}/${item.totalLectures} lectures',
                    ].join(' • '),
                  ),
                  trailing: AppStatusBadge(
                    label: '${item.attendancePercentage.toStringAsFixed(1)}%',
                    tone:
                        item.attendancePercentage < 65
                            ? AppStatusTone.error
                            : AppStatusTone.warning,
                  ),
                ),
              );
            }(),
          ],
      ],
    );
  }
}

class _StaffAttendanceBody extends StatelessWidget {
  const _StaffAttendanceBody({required this.model});

  final AttendanceViewModel model;

  @override
  Widget build(BuildContext context) {
    final bundle = model.employeeAttendance;
    final isHourly = model.section == AttendanceSection.employeeHourly;
    if (bundle == null ||
        (bundle.records.isEmpty &&
            bundle.hourlyRecords.isEmpty &&
            bundle.employees.isEmpty)) {
      return const AppEmptyState(
        title: 'No staff attendance records',
        message: 'Staff roll calls will appear here once recorded.',
        icon: Icons.badge_outlined,
      );
    }
    final theme = Theme.of(context);
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        if (isHourly && bundle.hourlyRecords.isNotEmpty) ...[
          const AppSectionHeader(title: 'Hourly Shift Logs'),
          const SizedBox(height: 8),
          for (final hr in bundle.hourlyRecords) ...[
            Card(
              child: ListTile(
                leading: const Icon(Icons.access_time_outlined),
                title: Text(
                  hr.title.isEmpty ? 'Hourly Staff Roll' : hr.title,
                  style: theme.textTheme.titleMedium,
                ),
                subtitle: Text(
                  [
                    hr.date,
                    if (hr.timeStart != null)
                      '${hr.timeStart} – ${hr.timeEnd ?? ""}',
                    'Total ${hr.total}',
                  ].join(' • '),
                ),
                trailing: Wrap(
                  spacing: 6,
                  children: [
                    AppStatusBadge(
                      label: 'Present ${hr.present}',
                      tone: AppStatusTone.primary,
                    ),
                    AppStatusBadge(
                      label: 'Absent ${hr.absent}',
                      tone:
                          hr.absent > 0
                              ? AppStatusTone.error
                              : AppStatusTone.neutral,
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 8),
          ],
          const SizedBox(height: 16),
        ],
        if (!isHourly && bundle.records.isNotEmpty) ...[
          const AppSectionHeader(title: 'Daily Staff Roll'),
          const SizedBox(height: 8),
          for (final rec in bundle.records) ...[
            Card(
              child: ListTile(
                title: Text(
                  rec.title.isEmpty ? 'Staff Roll' : rec.title,
                  style: theme.textTheme.titleMedium,
                ),
                subtitle: Text('${rec.date} • Total ${rec.total}'),
                trailing: Wrap(
                  spacing: 6,
                  children: [
                    AppStatusBadge(
                      label: 'Present ${rec.present}',
                      tone: AppStatusTone.primary,
                    ),
                    AppStatusBadge(
                      label: 'Absent ${rec.absent}',
                      tone:
                          rec.absent > 0
                              ? AppStatusTone.error
                              : AppStatusTone.neutral,
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 8),
          ],
          const SizedBox(height: 16),
        ],
        if (bundle.employees.isNotEmpty) ...[
          const AppSectionHeader(title: 'Staff Timesheet'),
          const SizedBox(height: 8),
          DecoratedBox(
            decoration: BoxDecoration(
              color:
                  theme.extension<AyaSurfaceTokens>()?.card ??
                  theme.colorScheme.surfaceContainerLowest,
              borderRadius: BorderRadius.circular(12),
              border: Border.all(color: AppTheme.surfaceOf(context).cardBorder),
            ),
            child: ClipRRect(
              borderRadius: BorderRadius.circular(12),
              child: Column(
                children: [
                  for (var i = 0; i < bundle.employees.length; i++)
                    () {
                      final emp = bundle.employees[i];
                      return AyaScannableRow(
                        title: emp.fullName,
                        subtitle:
                            '${emp.employeeRegId} • ${emp.role}${emp.shiftStartTime != null ? ' • ${emp.shiftStartTime} – ${emp.shiftEndTime ?? ''}' : ''}',
                        showDivider: i < bundle.employees.length - 1,
                        leading: AppRoleAvatar(
                          name: emp.fullName,
                          roleKey: emp.role,
                          radius: 18,
                        ),
                        trailing: const AppStatusBadge(
                          label: 'Shift Active',
                          tone: AppStatusTone.positive,
                        ),
                      );
                    }(),
                ],
              ),
            ),
          ),
        ],
      ],
    );
  }
}

class _AttendanceRecordCard extends StatelessWidget {
  const _AttendanceRecordCard({
    required this.record,
    required this.canEdit,
    required this.isSaving,
    required this.onStatusChanged,
  });

  final AttendanceRecord record;
  final bool canEdit;
  final bool isSaving;
  final ValueChanged<AttendanceStatus> onStatusChanged;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final badgeTone = switch (record.status) {
      AttendanceStatus.present => AppStatusTone.primary,
      AttendanceStatus.late => AppStatusTone.warning,
      AttendanceStatus.absent => AppStatusTone.error,
    };

    return Card(
      margin: EdgeInsets.zero,
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 6),
        child: LayoutBuilder(
          builder: (context, constraints) {
            final info = Wrap(
              spacing: 8,
              runSpacing: 2,
              crossAxisAlignment: WrapCrossAlignment.center,
              children: [
                Text(record.studentName, style: theme.textTheme.titleMedium),
                if (record.rollNumber != null)
                  Text(
                    'Roll ${record.rollNumber}',
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: theme.colorScheme.onSurfaceVariant,
                    ),
                  ),
              ],
            );

            final control =
                canEdit
                    ? Semantics(
                      label: 'Attendance status for ${record.studentName}',
                      child: SegmentedButton<AttendanceStatus>(
                        showSelectedIcon: constraints.maxWidth >= 520,
                        style: SegmentedButton.styleFrom(
                          minimumSize: const Size(0, 44),
                          padding: const EdgeInsets.symmetric(horizontal: 10),
                        ),
                        segments: const [
                          ButtonSegment(
                            value: AttendanceStatus.present,
                            label: Text('Present'),
                          ),
                          ButtonSegment(
                            value: AttendanceStatus.absent,
                            label: Text('Absent'),
                          ),
                          ButtonSegment(
                            value: AttendanceStatus.late,
                            label: Text('Late'),
                          ),
                        ],
                        selected: {record.status},
                        onSelectionChanged:
                            isSaving
                                ? null
                                : (selection) =>
                                    onStatusChanged(selection.first),
                      ),
                    )
                    : AppStatusBadge(
                      label: record.status.label,
                      tone: badgeTone,
                    );

            if (constraints.maxWidth < 460) {
              return Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  info,
                  const SizedBox(height: 12),
                  Align(alignment: Alignment.centerLeft, child: control),
                ],
              );
            }

            return Row(
              children: [
                Expanded(child: info),
                const SizedBox(width: 16),
                control,
              ],
            );
          },
        ),
      ),
    );
  }
}

class _SheetControllerScope extends StatefulWidget {
  const _SheetControllerScope({required this.controllers, required this.child});

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_SheetControllerScope> createState() => _SheetControllerScopeState();
}

class _SheetControllerScopeState extends State<_SheetControllerScope> {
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
