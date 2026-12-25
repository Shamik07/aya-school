import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/ops/ops_api.dart';
import '../../core/school/school_api.dart';
import '../../core/school/school_models.dart';
import 'timetable_view_model.dart';

class TimetableView extends StatefulWidget {
  const TimetableView({
    required this.authApi,
    required this.schoolApi,
    this.opsApi,
    this.diagnostics = const NoopDiagnostics(),
    super.key,
  });

  final AuthApi authApi;
  final SchoolApi schoolApi;
  final OpsApi? opsApi;
  final Diagnostics diagnostics;

  @override
  State<TimetableView> createState() => _TimetableViewState();
}

class _TimetableViewState extends State<TimetableView> {
  TimetableTemplateSlot? _inspectedSlot;

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<TimetableViewModel>.reactive(
      viewModelBuilder:
          () => TimetableViewModel(
            widget.authApi,
            widget.schoolApi,
            widget.diagnostics,
            opsApi: widget.opsApi,
          ),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        final schedule = model.schedule;
        final isDaily = model.boardMode == TimetableBoardMode.daily15Day;
        final isWeekly = model.boardMode == TimetableBoardMode.weeklyTemplates;
        final isHolidays = model.boardMode == TimetableBoardMode.holidays;
        final conflicts = model.conflictingSlotIds;

        return AppPageScaffold(
          title: 'Timetable',
          subtitle: 'Daily schedule, weekly matrix, and holidays',
          onRefresh: model.load,
          actions: [
            if (model.canEdit && isDaily && schedule != null)
              OutlinedButton.icon(
                onPressed:
                    model.isSaving
                        ? null
                        : () => _openSubstitutionSheet(context, model),
                icon: const Icon(Icons.person_search_outlined, size: 18),
                label: const Text('Find Substitute'),
              ),
            if (model.canEdit && isWeekly && model.templateSlots.isNotEmpty)
              OutlinedButton.icon(
                onPressed:
                    model.isSaving
                        ? null
                        : () => unawaited(model.copyMondayToWeekdays()),
                icon: const Icon(Icons.copy_all_outlined, size: 18),
                label: const Text('Copy Mon → Tue–Fri'),
              ),
            if (model.canEdit && !isHolidays)
              AppButton(
                label: isDaily ? 'Add Period' : 'Add Template Slot',
                icon: Icons.add,
                isBusy: model.isSaving,
                onPressed:
                    model.isSaving
                        ? null
                        : () =>
                            isDaily
                                ? _openDailyPeriodSheet(context, model)
                                : _openTemplateSlotSheet(context, model),
              ),
            if (model.canManageHolidays && isHolidays && model.hasHolidaysApi)
              AppButton(
                label: 'Add Holiday',
                icon: Icons.add,
                isBusy: model.isSaving,
                onPressed:
                    model.isSaving
                        ? null
                        : () => _openAddHolidaySheet(context, model),
              ),
          ],
          body: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              AyaUnderlineTabs(
                horizontalPadding: 0,
                selectedKey: model.boardMode.name,
                onSelected: (key) {
                  setState(() => _inspectedSlot = null);
                  final mode = TimetableBoardMode.values.firstWhere(
                    (m) => m.name == key,
                    orElse: () => TimetableBoardMode.daily15Day,
                  );
                  unawaited(model.setBoardMode(mode));
                },
                tabs: [
                  const AyaUnderlineTab(key: 'daily15Day', label: 'Daily'),
                  AyaUnderlineTab(
                    key: 'weeklyTemplates',
                    label: 'Weekly Matrix',
                    count: conflicts.isNotEmpty ? conflicts.length : null,
                  ),
                  AyaUnderlineTab(
                    key: 'holidays',
                    label: 'Holidays',
                    count:
                        model.holidays.isNotEmpty
                            ? model.holidays.length
                            : null,
                  ),
                ],
              ),
              const SizedBox(height: 12),
              if (!isHolidays)
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  crossAxisAlignment: WrapCrossAlignment.center,
                  children: [
                    if (isDaily)
                      OutlinedButton.icon(
                        onPressed:
                            model.isBusy
                                ? null
                                : () => _pickDate(context, model),
                        icon: const Icon(
                          Icons.calendar_today_outlined,
                          size: 16,
                        ),
                        label: Text(model.selectedDate),
                      ),
                    if (model.canSelectDivision && model.divisions.isNotEmpty)
                      DropdownMenu<int>(
                        initialSelection: model.selectedDivision?.schoolDivId,
                        label: const Text('Class & Division'),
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
                    if (isDaily &&
                        schedule != null &&
                        schedule.periods.isNotEmpty)
                      AppStatusBadge(
                        label:
                            schedule.periods.first.source == 'template'
                                ? 'Weekly Template'
                                : 'Daily Schedule',
                        tone: AppStatusTone.primary,
                      ),
                    if (isWeekly && conflicts.isNotEmpty)
                      AppStatusBadge(
                        label:
                            '${conflicts.length} conflict${conflicts.length == 1 ? '' : 's'}',
                        tone: AppStatusTone.error,
                        icon: Icons.warning_amber_rounded,
                      ),
                  ],
                ),
              if (!isHolidays) const SizedBox(height: 12),
              if (isDaily)
                _FifteenDayStrip(
                  dates: model.fifteenDayWindow,
                  selectedDate: model.selectedDate,
                  onSelectDate: (iso) => unawaited(model.setDate(iso)),
                )
              else if (isWeekly)
                _WeekdayFilterStrip(
                  selectedDayNumber: model.selectedDayFilter,
                  onSelectDay: (day) => unawaited(model.setDayFilter(day)),
                ),
              if (model.feedbackMessage != null) ...[
                const SizedBox(height: 10),
                Card(
                  child: Padding(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 14,
                      vertical: 10,
                    ),
                    child: Row(
                      children: [
                        Icon(
                          Icons.check_circle_outline,
                          size: 18,
                          color: Theme.of(context).colorScheme.primary,
                        ),
                        const SizedBox(width: 10),
                        Expanded(child: Text(model.feedbackMessage!)),
                      ],
                    ),
                  ),
                ),
              ],
              const SizedBox(height: 12),
              if (model.errorMessage != null)
                AppErrorState(
                  title: 'Timetable unavailable',
                  message: model.errorMessage!,
                  onRetry: model.load,
                )
              else if (model.isBusy && !model.hasLoaded)
                const AppSkeletonList(label: 'Loading timetable')
              else if (isDaily)
                _buildDailyBody(context, model, schedule)
              else if (isWeekly)
                _buildTemplateBody(context, model)
              else
                _buildHolidaysBody(context, model),
            ],
          ),
        );
      },
    );
  }

  Widget _buildDailyBody(
    BuildContext context,
    TimetableViewModel model,
    TimetableSchedule? schedule,
  ) {
    if (schedule == null || schedule.periods.isEmpty) {
      return AppEmptyState(
        title: 'No classes scheduled',
        message: 'No timetable periods were found for the selected date.',
        icon: Icons.schedule_outlined,
        action:
            model.canEdit
                ? FilledButton.icon(
                  onPressed: () => _openDailyPeriodSheet(context, model),
                  icon: const Icon(Icons.add, size: 18),
                  label: const Text('Add Period'),
                )
                : null,
      );
    }
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        for (var index = 0; index < schedule.periods.length; index++) ...[
          if (index > 0) const SizedBox(height: 8),
          () {
            final period = schedule.periods[index];
            final dailyId = period.timetableDailyId;
            return _PeriodCard(
              period: period,
              onEdit:
                  model.canEdit && dailyId != null
                      ? () => _openDailyPeriodSheet(
                        context,
                        model,
                        existing: period,
                      )
                      : null,
              onDelete:
                  model.canEdit && dailyId != null
                      ? () => _confirmDeleteDaily(context, model, period)
                      : null,
            );
          }(),
        ],
      ],
    );
  }

  Widget _buildTemplateBody(BuildContext context, TimetableViewModel model) {
    if (model.templateSlots.isEmpty) {
      return AppEmptyState(
        title: 'No master weekly slots',
        message:
            'Define recurring weekday slots so daily schedules auto-populate.',
        icon: Icons.view_week_outlined,
        action:
            model.canEdit
                ? FilledButton.icon(
                  onPressed: () => _openTemplateSlotSheet(context, model),
                  icon: const Icon(Icons.add, size: 18),
                  label: const Text('Add Template Slot'),
                )
                : null,
      );
    }

    return LayoutBuilder(
      builder: (context, constraints) {
        final showMatrix = constraints.maxWidth >= 900;
        if (showMatrix && model.selectedDayFilter == null) {
          return _buildWeeklyMatrix(context, model);
        }
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            for (
              var index = 0;
              index < model.templateSlots.length;
              index++
            ) ...[
              if (index > 0) const SizedBox(height: 8),
              () {
                final slot = model.templateSlots[index];
                return _TemplateSlotCard(
                  slot: slot,
                  onEdit:
                      model.canEdit
                          ? () => _openTemplateSlotSheet(
                            context,
                            model,
                            existing: slot,
                          )
                          : null,
                  onDelete:
                      model.canEdit
                          ? () => _confirmDeleteTemplate(context, model, slot)
                          : null,
                );
              }(),
            ],
          ],
        );
      },
    );
  }

  Widget _buildWeeklyMatrix(BuildContext context, TimetableViewModel model) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final conflicts = model.conflictingSlotIds;

    const weekdays = <(int, String)>[
      (1, 'Mon'),
      (2, 'Tue'),
      (3, 'Wed'),
      (4, 'Thu'),
      (5, 'Fri'),
      (6, 'Sat'),
    ];
    final periodNumbers =
        model.templateSlots.map((s) => s.periodNumber).toSet().toList()..sort();

    final matrixCard = DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: surfaces.cardBorder),
        boxShadow: surfaces.cardShadows,
      ),
      child: ClipRRect(
        borderRadius: BorderRadius.circular(12),
        child: SingleChildScrollView(
          scrollDirection: Axis.horizontal,
          child: Table(
            defaultColumnWidth: const FixedColumnWidth(148),
            columnWidths: const {0: FixedColumnWidth(124)},
            border: TableBorder.symmetric(
              inside: BorderSide(color: surfaces.cardBorder),
            ),
            children: [
              TableRow(
                decoration: BoxDecoration(color: scheme.surfaceContainerLow),
                children: [
                  Padding(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 12,
                      vertical: 10,
                    ),
                    child: Text(
                      'Period / Time',
                      style: theme.textTheme.labelMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                        color: surfaces.mutedInk,
                      ),
                    ),
                  ),
                  for (final (_, label) in weekdays)
                    Padding(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 12,
                        vertical: 10,
                      ),
                      child: Text(
                        label,
                        textAlign: TextAlign.center,
                        style: theme.textTheme.labelMedium?.copyWith(
                          fontWeight: FontWeight.w700,
                          color: scheme.onSurface,
                        ),
                      ),
                    ),
                ],
              ),
              for (final periodNum in periodNumbers)
                TableRow(
                  children: [
                    () {
                      final sample = model.templateSlots.firstWhere(
                        (s) => s.periodNumber == periodNum,
                      );
                      return Padding(
                        padding: const EdgeInsets.all(10),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            Text(
                              'Period $periodNum',
                              style: AppTheme.dataTextStyle(
                                theme.textTheme.labelMedium?.copyWith(
                                  fontWeight: FontWeight.w700,
                                ),
                              ),
                            ),
                            const SizedBox(height: 2),
                            Text(
                              '${_to12Hour(sample.startTime)}–${_to12Hour(sample.endTime)}',
                              style: AppTheme.dataTextStyle(
                                theme.textTheme.bodySmall?.copyWith(
                                  fontSize: 11,
                                  color: surfaces.mutedInk,
                                ),
                              ),
                            ),
                          ],
                        ),
                      );
                    }(),
                    for (final (dayNum, dayLabel) in weekdays)
                      () {
                        final cellSlot =
                            model.templateSlots
                                .where(
                                  (s) =>
                                      s.dayNumber == dayNum &&
                                      s.periodNumber == periodNum,
                                )
                                .firstOrNull;
                        if (cellSlot == null) {
                          return Semantics(
                            button: model.canEdit,
                            label:
                                model.canEdit
                                    ? 'Add slot for $dayLabel period $periodNum'
                                    : 'No class scheduled for $dayLabel period $periodNum',
                            onTap:
                                model.canEdit
                                    ? () =>
                                        _openTemplateSlotSheet(context, model)
                                    : null,
                            child: ExcludeSemantics(
                              child: InkWell(
                                onTap:
                                    model.canEdit
                                        ? () => _openTemplateSlotSheet(
                                          context,
                                          model,
                                        )
                                        : null,
                                child: ConstrainedBox(
                                  constraints: const BoxConstraints(
                                    minHeight: 48,
                                  ),
                                  child: Padding(
                                    padding: const EdgeInsets.all(10),
                                    child: Center(
                                      child: Text(
                                        '—',
                                        style: theme.textTheme.bodySmall
                                            ?.copyWith(
                                              color: surfaces.mutedInk,
                                            ),
                                      ),
                                    ),
                                  ),
                                ),
                              ),
                            ),
                          );
                        }
                        final isConflict = conflicts.contains(
                          cellSlot.timetableTemplateId,
                        );
                        final isSelected =
                            _inspectedSlot?.timetableTemplateId ==
                            cellSlot.timetableTemplateId;
                        final conflictReason =
                            isConflict
                                ? model.conflictReasonFor(cellSlot)
                                : null;
                        return Semantics(
                          button: true,
                          selected: isSelected,
                          label:
                              '$dayLabel period $periodNum, ${cellSlot.subjectTitle}${cellSlot.teacherName.isNotEmpty ? ', ${cellSlot.teacherName}' : ''}${conflictReason != null ? ', conflict: $conflictReason' : ''}',
                          onTap:
                              () => setState(() => _inspectedSlot = cellSlot),
                          child: InkWell(
                            onTap:
                                () => setState(() => _inspectedSlot = cellSlot),
                            child: Container(
                              constraints: const BoxConstraints(minHeight: 48),
                              padding: const EdgeInsets.all(10),
                              color:
                                  isSelected
                                      ? scheme.primaryContainer.withValues(
                                        alpha: 0.45,
                                      )
                                      : (isConflict
                                          ? scheme.errorContainer.withValues(
                                            alpha: 0.35,
                                          )
                                          : null),
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  Row(
                                    children: [
                                      if (isConflict) ...[
                                        Icon(
                                          Icons.warning_amber_rounded,
                                          size: 14,
                                          color: scheme.error,
                                        ),
                                        const SizedBox(width: 4),
                                      ],
                                      Expanded(
                                        child: Text(
                                          cellSlot.subjectTitle,
                                          style: theme.textTheme.labelMedium
                                              ?.copyWith(
                                                fontWeight: FontWeight.w700,
                                              ),
                                          maxLines: 1,
                                          overflow: TextOverflow.ellipsis,
                                        ),
                                      ),
                                    ],
                                  ),
                                  if (cellSlot.teacherName.isNotEmpty ||
                                      cellSlot.roomTitle.isNotEmpty) ...[
                                    const SizedBox(height: 2),
                                    Text(
                                      [
                                        if (cellSlot.teacherName.isNotEmpty)
                                          cellSlot.teacherName,
                                        if (cellSlot.roomTitle.isNotEmpty)
                                          cellSlot.roomTitle,
                                      ].join(' · '),
                                      style: theme.textTheme.bodySmall
                                          ?.copyWith(
                                            fontSize: 11,
                                            color: surfaces.mutedInk,
                                          ),
                                      maxLines: 1,
                                      overflow: TextOverflow.ellipsis,
                                    ),
                                  ],
                                ],
                              ),
                            ),
                          ),
                        );
                      }(),
                  ],
                ),
            ],
          ),
        ),
      ),
    );

    final inspected =
        _inspectedSlot == null
            ? null
            : model.templateSlots
                .where(
                  (s) =>
                      s.timetableTemplateId ==
                      _inspectedSlot!.timetableTemplateId,
                )
                .firstOrNull;
    if (inspected == null) return matrixCard;
    final slot = inspected;
    final conflictMsg = model.conflictReasonFor(slot);
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Expanded(child: matrixCard),
        const SizedBox(width: 16),
        SizedBox(
          width: 320,
          child: AnimatedSwitcher(
            duration: AyaMotion.durationOf(context, AyaMotion.state),
            child: DecoratedBox(
              key: ValueKey<int>(slot.timetableTemplateId),
              decoration: BoxDecoration(
                color: surfaces.card,
                borderRadius: BorderRadius.circular(12),
                border: Border.all(color: surfaces.cardBorder),
                boxShadow: surfaces.cardShadows,
              ),
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Row(
                      children: [
                        Expanded(
                          child: Text(
                            slot.subjectTitle,
                            style: theme.textTheme.titleMedium?.copyWith(
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                        ),
                        IconButton(
                          tooltip: 'Close inspector',
                          onPressed:
                              () => setState(() => _inspectedSlot = null),
                          icon: const Icon(Icons.close, size: 18),
                        ),
                      ],
                    ),
                    const SizedBox(height: 6),
                    Text(
                      'Period ${slot.periodNumber} · ${_to12Hour(slot.startTime)} – ${_to12Hour(slot.endTime)}',
                      style: AppTheme.dataTextStyle(
                        theme.textTheme.bodySmall?.copyWith(
                          color: surfaces.mutedInk,
                        ),
                      ),
                    ),
                    if (slot.teacherName.isNotEmpty) ...[
                      const SizedBox(height: 6),
                      Text('Educator: ${slot.teacherName}'),
                    ],
                    if (slot.roomTitle.isNotEmpty) ...[
                      const SizedBox(height: 4),
                      Text('Room: ${slot.roomTitle}'),
                    ],
                    if (conflictMsg != null) ...[
                      const SizedBox(height: 10),
                      AppStatusBadge(
                        label: conflictMsg,
                        tone: AppStatusTone.error,
                        icon: Icons.warning_amber_rounded,
                      ),
                    ],
                    if (model.canEdit) ...[
                      const SizedBox(height: 14),
                      Row(
                        children: [
                          Expanded(
                            child: OutlinedButton(
                              onPressed:
                                  () => _confirmDeleteTemplate(
                                    context,
                                    model,
                                    slot,
                                  ),
                              child: const Text('Delete'),
                            ),
                          ),
                          const SizedBox(width: 8),
                          Expanded(
                            child: FilledButton(
                              onPressed:
                                  () => _openTemplateSlotSheet(
                                    context,
                                    model,
                                    existing: slot,
                                  ),
                              child: const Text('Edit Slot'),
                            ),
                          ),
                        ],
                      ),
                    ],
                  ],
                ),
              ),
            ),
          ),
        ),
      ],
    );
  }

  Widget _buildHolidaysBody(BuildContext context, TimetableViewModel model) {
    final theme = Theme.of(context);
    final surfaces = AppTheme.surfaceOf(context);
    const scopes = <(String, String)>[
      ('all', 'All'),
      ('school', 'School'),
      ('class', 'My Class'),
      ('staff', 'Staff'),
      ('leave', 'Leaves'),
    ];
    final items = model.filteredHolidays;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            for (final (key, label) in scopes)
              ChoiceChip(
                label: Text(label),
                selected: model.holidayScopeFilter == key,
                onSelected: (_) => model.setHolidayScopeFilter(key),
              ),
          ],
        ),
        const SizedBox(height: 12),
        if (items.isEmpty)
          AppEmptyState(
            title: 'No holidays scheduled',
            message:
                'School breaks and closures for this filter will appear here.',
            icon: Icons.event_available_outlined,
            action:
                model.canManageHolidays && model.hasHolidaysApi
                    ? FilledButton.icon(
                      onPressed: () => _openAddHolidaySheet(context, model),
                      icon: const Icon(Icons.add, size: 18),
                      label: const Text('Add Holiday'),
                    )
                    : null,
          )
        else
          DecoratedBox(
            decoration: BoxDecoration(
              color: surfaces.card,
              borderRadius: BorderRadius.circular(12),
              border: Border.all(color: surfaces.cardBorder),
              boxShadow: surfaces.cardShadows,
            ),
            child: ClipRRect(
              borderRadius: BorderRadius.circular(12),
              child: Column(
                children: [
                  for (var i = 0; i < items.length; i++)
                    AyaScannableRow(
                      title: items[i].title,
                      subtitle:
                          '${_friendlyDate(items[i].fromDate)} – ${_friendlyDate(items[i].toDate)} · ${items[i].numberOfDays} ${items[i].numberOfDays == 1 ? 'day' : 'days'} off',
                      showDivider: i < items.length - 1,
                      leading: Container(
                        width: 40,
                        height: 40,
                        decoration: BoxDecoration(
                          color: theme.colorScheme.primaryContainer,
                          borderRadius: BorderRadius.circular(10),
                        ),
                        child: Icon(
                          Icons.beach_access_outlined,
                          size: 20,
                          color: theme.colorScheme.onPrimaryContainer,
                        ),
                      ),
                      trailing: AppStatusBadge(
                        label: items[i].holidayType.toUpperCase(),
                        tone: AppStatusTone.neutral,
                      ),
                    ),
                ],
              ),
            ),
          ),
      ],
    );
  }

  Future<void> _openAddHolidaySheet(
    BuildContext context,
    TimetableViewModel model,
  ) async {
    final titleCtrl = TextEditingController();
    final descCtrl = TextEditingController();
    String scope = 'school';
    DateTimeRange range = DateTimeRange(
      start: DateTime.now().add(const Duration(days: 2)),
      end: DateTime.now().add(const Duration(days: 3)),
    );
    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Add Holiday',
      subtitle: 'Pick dates and who it applies to',
      builder: (sheetCtx) {
        return StatefulBuilder(
          builder: (ctx, setSheetState) {
            final days = range.end.difference(range.start).inDays + 1;
            return Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                TextField(
                  controller: titleCtrl,
                  decoration: const InputDecoration(
                    labelText: 'Holiday title',
                    hintText: 'Winter Break',
                  ),
                ),
                const SizedBox(height: 12),
                TextField(
                  controller: descCtrl,
                  decoration: const InputDecoration(
                    labelText: 'Note (optional)',
                  ),
                ),
                const SizedBox(height: 12),
                OutlinedButton.icon(
                  onPressed: () async {
                    final picked = await showDateRangePicker(
                      context: ctx,
                      initialDateRange: range,
                      firstDate: DateTime(2024),
                      lastDate: DateTime(2032),
                    );
                    if (picked != null) {
                      setSheetState(() => range = picked);
                    }
                  },
                  icon: const Icon(Icons.date_range_outlined, size: 18),
                  label: Text(
                    '${_formatIsoDate(range.start)} – ${_formatIsoDate(range.end)} ($days ${days == 1 ? 'day' : 'days'})',
                  ),
                ),
                const SizedBox(height: 12),
                Wrap(
                  spacing: 8,
                  children: [
                    for (final s in ['school', 'class', 'staff'])
                      ChoiceChip(
                        label: Text(
                          s == 'school'
                              ? 'School'
                              : (s == 'class' ? 'My Class' : 'Staff'),
                        ),
                        selected: scope == s,
                        onSelected: (_) => setSheetState(() => scope = s),
                      ),
                  ],
                ),
                const SizedBox(height: 16),
                FilledButton(
                  onPressed: () async {
                    final t = titleCtrl.text.trim();
                    if (t.isEmpty) return;
                    Navigator.of(sheetCtx).pop();
                    await model.createHoliday(
                      title: t,
                      description: descCtrl.text.trim(),
                      fromDate: _formatIsoDate(range.start),
                      toDate: _formatIsoDate(range.end),
                      holidayType: scope,
                    );
                  },
                  child: const Text('Save Holiday'),
                ),
              ],
            );
          },
        );
      },
    );
    titleCtrl.dispose();
    descCtrl.dispose();
  }

  static String _formatIsoDate(DateTime d) {
    final m = d.month.toString().padLeft(2, '0');
    final day = d.day.toString().padLeft(2, '0');
    return '${d.year}-$m-$day';
  }

  static String _friendlyDate(String iso) {
    final parsed = DateTime.tryParse(iso);
    if (parsed == null) return iso;
    const months = [
      'Jan',
      'Feb',
      'Mar',
      'Apr',
      'May',
      'Jun',
      'Jul',
      'Aug',
      'Sep',
      'Oct',
      'Nov',
      'Dec',
    ];
    const days = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
    return '${days[parsed.weekday - 1]}, ${parsed.day} ${months[parsed.month - 1]} ${parsed.year}';
  }

  static String _to12Hour(String hhmm) {
    final parts = hhmm.trim().split(':');
    if (parts.length < 2) return hhmm;
    final h = int.tryParse(parts[0]) ?? 0;
    final m = parts[1].padLeft(2, '0');
    final suffix = h >= 12 ? 'PM' : 'AM';
    final h12 = h == 0 ? 12 : (h > 12 ? h - 12 : h);
    return '$h12:$m\u00A0$suffix';
  }

  Future<void> _openSubstitutionSheet(
    BuildContext context,
    TimetableViewModel model,
  ) async {
    final periods =
        (model.schedule?.periods ?? const <TimetablePeriod>[])
            .where((p) => !p.isBreak)
            .toList();
    if (periods.isEmpty) {
      await AppAdaptiveSheet.show<void>(
        context: context,
        title: 'Teacher Substitution Finder',
        subtitle: 'Schedule overview for ${model.selectedDate}',
        builder:
            (_) => const AppEmptyState(
              title: 'No periods scheduled',
              message: 'Select a date with classes to find free educators.',
              icon: Icons.event_busy_outlined,
            ),
      );
      return;
    }

    var selectedPeriod = periods.first;
    List<SubstituteCandidate>? candidates;
    var loading = true;
    String? error;

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: '1-Click Teacher Substitution Finder',
      subtitle: 'Ranked free educators for ${model.selectedDate}',
      builder: (sheetCtx) {
        return StatefulBuilder(
          builder: (ctx, setSheetState) {
            Future<void> loadCandidates(TimetablePeriod period) async {
              setSheetState(() {
                loading = true;
                error = null;
              });
              try {
                final found = await model.findSubstitutes(
                  periodNumber: period.periodNumber,
                  subjectId: period.subjectId,
                );
                if (!ctx.mounted) return;
                setSheetState(() {
                  candidates = found;
                  loading = false;
                });
              } catch (_) {
                if (!ctx.mounted) return;
                setSheetState(() {
                  loading = false;
                  error = 'Could not fetch free teachers for this period.';
                });
              }
            }

            if (loading && candidates == null && error == null) {
              unawaited(loadCandidates(selectedPeriod));
            }

            final theme = Theme.of(ctx);
            final scheme = theme.colorScheme;
            return Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                DropdownButtonFormField<int>(
                  initialValue: selectedPeriod.periodNumber,
                  decoration: const InputDecoration(
                    labelText: 'Period needing cover',
                    border: OutlineInputBorder(),
                  ),
                  items: [
                    for (final p in periods)
                      DropdownMenuItem(
                        value: p.periodNumber,
                        child: Text(
                          'Period ${p.periodNumber} • ${p.subjectTitle} (${p.teacherName.isEmpty ? "Unassigned" : p.teacherName})',
                          overflow: TextOverflow.ellipsis,
                        ),
                      ),
                  ],
                  onChanged: (val) {
                    if (val == null) return;
                    final next = periods.firstWhere(
                      (p) => p.periodNumber == val,
                    );
                    selectedPeriod = next;
                    unawaited(loadCandidates(next));
                  },
                ),
                const SizedBox(height: 12),
                if (loading)
                  const AppSkeletonList(
                    label: 'Finding free teachers',
                    itemCount: 3,
                  )
                else if (error != null)
                  AppErrorState(
                    title: 'Substitution search failed',
                    message: error!,
                    onRetry: () => unawaited(loadCandidates(selectedPeriod)),
                  )
                else if (candidates == null || candidates!.isEmpty)
                  const AppEmptyState(
                    title: 'No free teachers found',
                    message:
                        'Every teacher is booked or on approved leave during this period.',
                    icon: Icons.person_off_outlined,
                  )
                else
                  for (final candidate in candidates!) ...[
                    Material(
                      color: scheme.surfaceContainerLow,
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(12),
                        side: BorderSide(color: scheme.outlineVariant),
                      ),
                      child: ListTile(
                        leading: AppRoleAvatar(
                          name: candidate.teacherName,
                          role: AyaRoleThemeId.teacher,
                        ),
                        title: Text(candidate.teacherName),
                        subtitle: Text(
                          '${candidate.subjectMatch ? 'Subject match • ' : ''}${candidate.statusLabel} • ${candidate.periodsToday} periods today',
                        ),
                        trailing: FilledButton.tonal(
                          onPressed:
                              model.isSaving
                                  ? null
                                  : () async {
                                    final ok = await model.assignSubstitute(
                                      periodNumber: selectedPeriod.periodNumber,
                                      substituteTeacherId: candidate.teacherId,
                                      subjectId: selectedPeriod.subjectId,
                                      startTime: selectedPeriod.startTime,
                                      endTime: selectedPeriod.endTime,
                                    );
                                    if (ok && sheetCtx.mounted) {
                                      Navigator.of(sheetCtx).pop();
                                      if (context.mounted) {
                                        ScaffoldMessenger.of(
                                          context,
                                        ).showSnackBar(
                                          SnackBar(
                                            content: Text(
                                              model.feedbackMessage ??
                                                  'Assigned ${candidate.teacherName} and notified teacher.',
                                            ),
                                          ),
                                        );
                                      }
                                    }
                                  },
                          child: const Text('Assign'),
                        ),
                      ),
                    ),
                    const SizedBox(height: 8),
                  ],
              ],
            );
          },
        );
      },
    );
  }

  Future<void> _pickDate(BuildContext context, TimetableViewModel model) async {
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
    await model.setDate('${picked.year}-$month-$day', resetWindow: true);
  }

  Future<void> _openDailyPeriodSheet(
    BuildContext context,
    TimetableViewModel model, {
    TimetablePeriod? existing,
  }) async {
    final nextPeriodNumber =
        existing?.periodNumber ?? ((model.schedule?.periods.length ?? 0) + 1);
    await AppAdaptiveSheet.show<void>(
      context: context,
      title: existing == null ? 'Add Daily Period' : 'Edit Daily Period',
      subtitle: 'Date: ${model.selectedDate}',
      builder:
          (sheetContext) => _TimetableSlotEditorForm(
            initialPeriodNumber: nextPeriodNumber,
            initialStartTime:
                existing?.startTime.isNotEmpty == true
                    ? existing!.startTime
                    : '09:15',
            initialEndTime:
                existing?.endTime.isNotEmpty == true
                    ? existing!.endTime
                    : '10:00',
            initialSubjectTitle: existing?.subjectTitle ?? '',
            initialTeacherName: existing?.teacherName ?? '',
            initialRoomTitle: existing?.roomTitle ?? '',
            initialIsBreak: existing?.isBreak ?? false,
            includeWeekday: false,
            initialDayNumber: 1,
            submitLabel: existing == null ? 'Save Period' : 'Update Period',
            onSubmit: (draft) async {
              final ok = await model.saveDailyPeriod(
                timetableDailyId: existing?.timetableDailyId,
                periodNumber: draft.periodNumber,
                startTime: draft.startTime,
                endTime: draft.endTime,
                subjectTitle: draft.subjectTitle,
                teacherName: draft.teacherName,
                roomTitle: draft.roomTitle,
                isBreak: draft.isBreak,
              );
              if (ok && sheetContext.mounted) {
                Navigator.of(sheetContext).pop();
              }
            },
          ),
    );
  }

  Future<void> _openTemplateSlotSheet(
    BuildContext context,
    TimetableViewModel model, {
    TimetableTemplateSlot? existing,
  }) async {
    final nextPeriodNumber =
        existing?.periodNumber ?? (model.templateSlots.length + 1);
    await AppAdaptiveSheet.show<void>(
      context: context,
      title:
          existing == null
              ? 'Add Weekly Template Slot'
              : 'Edit Weekly Template Slot',
      subtitle: 'Master recurring timetable builder',
      builder:
          (sheetContext) => _TimetableSlotEditorForm(
            initialPeriodNumber: nextPeriodNumber,
            initialStartTime:
                existing?.startTime.isNotEmpty == true
                    ? existing!.startTime
                    : '08:30',
            initialEndTime:
                existing?.endTime.isNotEmpty == true
                    ? existing!.endTime
                    : '09:15',
            initialSubjectTitle: existing?.subjectTitle ?? '',
            initialTeacherName: existing?.teacherName ?? '',
            initialRoomTitle: existing?.roomTitle ?? '',
            initialIsBreak: existing?.isBreak ?? false,
            includeWeekday: true,
            initialDayNumber:
                existing?.dayNumber ?? model.selectedDayFilter ?? 1,
            submitLabel:
                existing == null ? 'Save Template Slot' : 'Update Slot',
            onSubmit: (draft) async {
              final ok = await model.saveTemplateSlot(
                templateId: existing?.timetableTemplateId,
                dayNumber: draft.dayNumber,
                periodNumber: draft.periodNumber,
                startTime: draft.startTime,
                endTime: draft.endTime,
                subjectTitle: draft.subjectTitle,
                teacherName: draft.teacherName,
                roomTitle: draft.roomTitle,
                isBreak: draft.isBreak,
              );
              if (ok && sheetContext.mounted) {
                Navigator.of(sheetContext).pop();
              }
            },
          ),
    );
  }

  Future<void> _confirmDeleteDaily(
    BuildContext context,
    TimetableViewModel model,
    TimetablePeriod period,
  ) async {
    final dailyId = period.timetableDailyId;
    if (dailyId == null) return;
    final confirmed =
        await showDialog<bool>(
          context: context,
          builder:
              (dialogCtx) => AppConfirmationDialog(
                title: 'Delete P${period.periodNumber}?',
                message:
                    'Remove ${period.subjectTitle} from ${model.selectedDate} schedule?',
                cancelLabel: 'Cancel',
                confirmLabel: 'Delete Period',
                isDestructive: true,
                onCancel: () => Navigator.of(dialogCtx).pop(false),
                onConfirm: () => Navigator.of(dialogCtx).pop(true),
              ),
        ) ??
        false;
    if (confirmed) {
      await model.removeDailyPeriod(dailyId);
    }
  }

  Future<void> _confirmDeleteTemplate(
    BuildContext context,
    TimetableViewModel model,
    TimetableTemplateSlot slot,
  ) async {
    final confirmed =
        await showDialog<bool>(
          context: context,
          builder:
              (dialogCtx) => AppConfirmationDialog(
                title: 'Delete ${slot.dayLabel} P${slot.periodNumber}?',
                message:
                    'Remove ${slot.subjectTitle} from the master weekly timetable template?',
                cancelLabel: 'Cancel',
                confirmLabel: 'Delete Slot',
                isDestructive: true,
                onCancel: () => Navigator.of(dialogCtx).pop(false),
                onConfirm: () => Navigator.of(dialogCtx).pop(true),
              ),
        ) ??
        false;
    if (confirmed) {
      await model.removeTemplateSlot(slot.timetableTemplateId);
    }
  }
}

class _FifteenDayStrip extends StatelessWidget {
  const _FifteenDayStrip({
    required this.dates,
    required this.selectedDate,
    required this.onSelectDate,
  });

  final List<String> dates;
  final String selectedDate;
  final ValueChanged<String> onSelectDate;

  static const List<String> _shortWeekdays = <String>[
    'Mon',
    'Tue',
    'Wed',
    'Thu',
    'Fri',
    'Sat',
    'Sun',
  ];

  @override
  Widget build(BuildContext context) {
    final surface = Theme.of(context).colorScheme.surface;
    return ConstrainedBox(
      constraints: const BoxConstraints(minHeight: 48),
      child: Stack(
        alignment: Alignment.centerRight,
        children: [
          SingleChildScrollView(
            scrollDirection: Axis.horizontal,
            padding: const EdgeInsets.only(right: 28),
            child: Row(
              children: [
                for (var index = 0; index < dates.length; index++) ...[
                  if (index > 0) const SizedBox(width: 8),
                  () {
                    final iso = dates[index];
                    final parsed = DateTime.tryParse(iso);
                    final label =
                        parsed == null
                            ? iso
                            : '${_shortWeekdays[parsed.weekday - 1]} ${parsed.month}/${parsed.day}';
                    return ChoiceChip(
                      label: Text(label),
                      selected: iso == selectedDate,
                      onSelected: (_) => onSelectDate(iso),
                    );
                  }(),
                ],
              ],
            ),
          ),
          IgnorePointer(
            child: Container(
              width: 32,
              height: 40,
              decoration: BoxDecoration(
                gradient: LinearGradient(
                  begin: Alignment.centerLeft,
                  end: Alignment.centerRight,
                  colors: [surface.withValues(alpha: 0), surface],
                ),
              ),
              alignment: Alignment.centerRight,
              child: Icon(
                Icons.chevron_right,
                size: 16,
                color: Theme.of(context).colorScheme.onSurfaceVariant,
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _WeekdayFilterStrip extends StatelessWidget {
  const _WeekdayFilterStrip({
    required this.selectedDayNumber,
    required this.onSelectDay,
  });

  final int? selectedDayNumber;
  final ValueChanged<int?> onSelectDay;

  @override
  Widget build(BuildContext context) {
    return ConstrainedBox(
      constraints: const BoxConstraints(minHeight: 48),
      child: SingleChildScrollView(
        scrollDirection: Axis.horizontal,
        child: Row(
          children: [
            ChoiceChip(
              label: const Text('All Days'),
              selected: selectedDayNumber == null,
              onSelected: (_) => onSelectDay(null),
            ),
            for (var day = 1; day <= 7; day++) ...[
              const SizedBox(width: 8),
              ChoiceChip(
                label: Text(TimetableTemplateSlot.weekdayLabels[day - 1]),
                selected: selectedDayNumber == day,
                onSelected: (_) => onSelectDay(day),
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class _PeriodCard extends StatelessWidget {
  const _PeriodCard({required this.period, this.onEdit, this.onDelete});

  final TimetablePeriod period;
  final VoidCallback? onEdit;
  final VoidCallback? onDelete;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final isCompact = MediaQuery.sizeOf(context).width < 520;
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Row(
          children: [
            AppStatusBadge(
              label: 'P${period.periodNumber}',
              tone:
                  period.isBreak
                      ? AppStatusTone.neutral
                      : AppStatusTone.primary,
            ),
            const SizedBox(width: 12),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(period.subjectTitle, style: theme.textTheme.titleMedium),
                  const SizedBox(height: 4),
                  Text(
                    [
                      if (period.teacherName.isNotEmpty) period.teacherName,
                      if (period.roomTitle.isNotEmpty) period.roomTitle,
                      if (period.isBreak) 'Break',
                    ].join(' • '),
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: theme.colorScheme.onSurfaceVariant,
                    ),
                  ),
                  if (isCompact && period.timeRange.isNotEmpty) ...[
                    const SizedBox(height: 2),
                    Text(
                      period.timeRange,
                      style: theme.textTheme.labelSmall?.copyWith(
                        color: theme.colorScheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                ],
              ),
            ),
            if (!isCompact && period.timeRange.isNotEmpty) ...[
              const SizedBox(width: 12),
              Text(
                period.timeRange,
                style: theme.textTheme.labelMedium?.copyWith(
                  color: theme.colorScheme.onSurfaceVariant,
                ),
              ),
            ],
            if (onEdit != null)
              IconButton(
                visualDensity: VisualDensity.compact,
                tooltip: 'Edit period',
                icon: const Icon(Icons.edit_outlined, size: 18),
                onPressed: onEdit,
              ),
            if (onDelete != null)
              IconButton(
                visualDensity: VisualDensity.compact,
                tooltip: 'Delete period',
                icon: Icon(
                  Icons.delete_outline,
                  size: 18,
                  color: theme.colorScheme.error,
                ),
                onPressed: onDelete,
              ),
          ],
        ),
      ),
    );
  }
}

class _TemplateSlotCard extends StatelessWidget {
  const _TemplateSlotCard({required this.slot, this.onEdit, this.onDelete});

  final TimetableTemplateSlot slot;
  final VoidCallback? onEdit;
  final VoidCallback? onDelete;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final isCompact = MediaQuery.sizeOf(context).width < 520;
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Row(
          children: [
            AppStatusBadge(
              label: '${slot.dayLabel.substring(0, 3)} • P${slot.periodNumber}',
              tone:
                  slot.isBreak ? AppStatusTone.neutral : AppStatusTone.primary,
            ),
            const SizedBox(width: 12),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(slot.subjectTitle, style: theme.textTheme.titleMedium),
                  const SizedBox(height: 4),
                  Text(
                    [
                      slot.dayLabel,
                      if (slot.teacherName.isNotEmpty) slot.teacherName,
                      if (slot.roomTitle.isNotEmpty) slot.roomTitle,
                      if (slot.isBreak) 'Break',
                    ].join(' • '),
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: theme.colorScheme.onSurfaceVariant,
                    ),
                  ),
                  if (isCompact && slot.timeRange.isNotEmpty) ...[
                    const SizedBox(height: 2),
                    Text(
                      slot.timeRange,
                      style: theme.textTheme.labelSmall?.copyWith(
                        color: theme.colorScheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                ],
              ),
            ),
            if (!isCompact && slot.timeRange.isNotEmpty) ...[
              const SizedBox(width: 12),
              Text(
                slot.timeRange,
                style: theme.textTheme.labelMedium?.copyWith(
                  color: theme.colorScheme.onSurfaceVariant,
                ),
              ),
            ],
            if (onEdit != null)
              IconButton(
                visualDensity: VisualDensity.compact,
                tooltip: 'Edit template slot',
                icon: const Icon(Icons.edit_outlined, size: 18),
                onPressed: onEdit,
              ),
            if (onDelete != null)
              IconButton(
                visualDensity: VisualDensity.compact,
                tooltip: 'Delete template slot',
                icon: Icon(
                  Icons.delete_outline,
                  size: 18,
                  color: theme.colorScheme.error,
                ),
                onPressed: onDelete,
              ),
          ],
        ),
      ),
    );
  }
}

final class _TimetableSlotDraft {
  const _TimetableSlotDraft({
    required this.dayNumber,
    required this.periodNumber,
    required this.startTime,
    required this.endTime,
    required this.subjectTitle,
    required this.teacherName,
    required this.roomTitle,
    required this.isBreak,
  });

  final int dayNumber;
  final int periodNumber;
  final String startTime;
  final String endTime;
  final String subjectTitle;
  final String teacherName;
  final String roomTitle;
  final bool isBreak;
}

class _TimetableSlotEditorForm extends StatefulWidget {
  const _TimetableSlotEditorForm({
    required this.initialPeriodNumber,
    required this.initialStartTime,
    required this.initialEndTime,
    required this.initialSubjectTitle,
    required this.initialTeacherName,
    required this.initialRoomTitle,
    required this.initialIsBreak,
    required this.includeWeekday,
    required this.initialDayNumber,
    required this.submitLabel,
    required this.onSubmit,
  });

  final int initialPeriodNumber;
  final String initialStartTime;
  final String initialEndTime;
  final String initialSubjectTitle;
  final String initialTeacherName;
  final String initialRoomTitle;
  final bool initialIsBreak;
  final bool includeWeekday;
  final int initialDayNumber;
  final String submitLabel;
  final Future<void> Function(_TimetableSlotDraft draft) onSubmit;

  @override
  State<_TimetableSlotEditorForm> createState() =>
      _TimetableSlotEditorFormState();
}

class _TimetableSlotEditorFormState extends State<_TimetableSlotEditorForm> {
  late final TextEditingController _periodCtrl;
  late final TextEditingController _startCtrl;
  late final TextEditingController _endCtrl;
  late final TextEditingController _subjectCtrl;
  late final TextEditingController _teacherCtrl;
  late final TextEditingController _roomCtrl;
  late int _dayNumber;
  late bool _isBreak;
  bool _submitting = false;

  @override
  void initState() {
    super.initState();
    _periodCtrl = TextEditingController(
      text: widget.initialPeriodNumber.toString(),
    );
    _startCtrl = TextEditingController(text: widget.initialStartTime);
    _endCtrl = TextEditingController(text: widget.initialEndTime);
    _subjectCtrl = TextEditingController(text: widget.initialSubjectTitle);
    _teacherCtrl = TextEditingController(text: widget.initialTeacherName);
    _roomCtrl = TextEditingController(text: widget.initialRoomTitle);
    _dayNumber = widget.initialDayNumber.clamp(1, 7);
    _isBreak = widget.initialIsBreak;
  }

  @override
  void dispose() {
    _periodCtrl.dispose();
    _startCtrl.dispose();
    _endCtrl.dispose();
    _subjectCtrl.dispose();
    _teacherCtrl.dispose();
    _roomCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        if (widget.includeWeekday) ...[
          DropdownButtonFormField<int>(
            initialValue: _dayNumber,
            decoration: const InputDecoration(labelText: 'Weekday'),
            items: [
              for (var day = 1; day <= 7; day++)
                DropdownMenuItem<int>(
                  value: day,
                  child: Text(TimetableTemplateSlot.weekdayLabels[day - 1]),
                ),
            ],
            onChanged: (value) {
              if (value != null) setState(() => _dayNumber = value);
            },
          ),
          const SizedBox(height: 12),
        ],
        AppTextField(
          controller: _periodCtrl,
          label: 'Period Number',
          keyboardType: TextInputType.number,
        ),
        const SizedBox(height: 12),
        Row(
          children: [
            Expanded(
              child: AppTextField(
                controller: _startCtrl,
                label: 'Start Time',
                hintText: '08:30',
              ),
            ),
            const SizedBox(width: 12),
            Expanded(
              child: AppTextField(
                controller: _endCtrl,
                label: 'End Time',
                hintText: '09:15',
              ),
            ),
          ],
        ),
        const SizedBox(height: 12),
        SwitchListTile(
          contentPadding: EdgeInsets.zero,
          title: const Text('Recess / Break Slot'),
          value: _isBreak,
          onChanged: (val) => setState(() => _isBreak = val),
        ),
        if (!_isBreak) ...[
          const SizedBox(height: 8),
          AppTextField(
            controller: _subjectCtrl,
            label: 'Subject Title',
            hintText: 'Physics / Mathematics',
          ),
          const SizedBox(height: 12),
          AppTextField(
            controller: _teacherCtrl,
            label: 'Teacher Name',
            hintText: 'Kabir Sharma',
          ),
        ],
        const SizedBox(height: 12),
        AppTextField(
          controller: _roomCtrl,
          label: 'Classroom / Lab',
          hintText: 'Room 101',
        ),
        const SizedBox(height: 16),
        AppButton(
          label: widget.submitLabel,
          isBusy: _submitting,
          onPressed:
              _submitting
                  ? null
                  : () async {
                    final subjectText = _subjectCtrl.text.trim();
                    if (!_isBreak && subjectText.isEmpty) {
                      ScaffoldMessenger.of(context).showSnackBar(
                        const SnackBar(
                          content: Text('Please enter a subject name.'),
                        ),
                      );
                      return;
                    }
                    final periodNum = int.tryParse(_periodCtrl.text.trim());
                    if (periodNum == null || periodNum <= 0) {
                      ScaffoldMessenger.of(context).showSnackBar(
                        const SnackBar(
                          content: Text('Period number must be 1 or higher.'),
                        ),
                      );
                      return;
                    }
                    setState(() => _submitting = true);
                    await widget.onSubmit(
                      _TimetableSlotDraft(
                        dayNumber: _dayNumber,
                        periodNumber: periodNum,
                        startTime: _startCtrl.text.trim(),
                        endTime: _endCtrl.text.trim(),
                        subjectTitle: _isBreak ? 'Break' : subjectText,
                        teacherName: _teacherCtrl.text.trim(),
                        roomTitle: _roomCtrl.text.trim(),
                        isBreak: _isBreak,
                      ),
                    );
                    if (mounted) setState(() => _submitting = false);
                  },
        ),
      ],
    );
  }
}
