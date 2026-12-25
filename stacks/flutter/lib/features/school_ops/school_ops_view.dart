import 'dart:async';
import 'dart:convert';
import 'dart:typed_data';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../app/routes.dart';
import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/dms/mock_dms_api.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';
import '../dms/entity_document_vault.dart';
import 'school_ops_view_model.dart';

class SchoolOpsView extends StatefulWidget {
  const SchoolOpsView({
    required this.authApi,
    required this.opsApi,
    this.dmsApi,
    this.filePicker,
    this.fileDownloader,
    this.diagnostics = const NoopDiagnostics(),
    this.embedded = false,
    super.key,
  });

  final AuthApi authApi;
  final OpsApi opsApi;
  final DmsApi? dmsApi;
  final FilePickerAdapter? filePicker;
  final FileDownloadAdapter? fileDownloader;
  final Diagnostics diagnostics;
  final bool embedded;

  @override
  State<SchoolOpsView> createState() => _SchoolOpsViewState();
}

class _SchoolOpsViewState extends State<SchoolOpsView> {
  final _searchCtrl = TextEditingController();
  late final DmsApi _resolvedDmsApi =
      widget.dmsApi ?? MockDmsApi(authApi: widget.authApi);
  late final FilePickerAdapter _resolvedFilePicker =
      widget.filePicker ?? MemoryFilePickerAdapter();
  late final FileDownloadAdapter _resolvedFileDownloader =
      widget.fileDownloader ?? MemoryFileDownloadAdapter();

  @override
  void dispose() {
    _searchCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<SchoolOpsViewModel>.reactive(
      viewModelBuilder:
          () => SchoolOpsViewModel(
            widget.authApi,
            widget.opsApi,
            widget.diagnostics,
          ),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        return AppPageScaffold(
          appBar:
              widget.embedded
                  ? null
                  : AppBar(title: const Text('School Operations')),
          title: widget.embedded ? 'School Operations' : null,
          subtitle: 'Curriculum, campus structure, directory & approvals',
          scrollable: false,
          maxWidth: null,
          onRefresh: model.load,
          actions: [
            if (model.canEditSchoolStructure || model.canManageUsers)
              OutlinedButton.icon(
                key: const ValueKey<String>('udise_apaar_open_btn'),
                onPressed:
                    () => unawaited(_openUdiseApaarSheet(context, model)),
                icon: const Icon(Icons.file_upload_outlined, size: 18),
                label: const Text('UDISE+ & APAAR'),
              ),
            OutlinedButton.icon(
              onPressed: () => Navigator.of(context).pushNamed(AppRoutes.fees),
              icon: const Icon(Icons.payments_outlined, size: 18),
              label: const Text('Fees'),
            ),
            OutlinedButton.icon(
              onPressed:
                  () => Navigator.of(context).pushNamed(AppRoutes.campusOps),
              icon: const Icon(Icons.support_agent_outlined, size: 18),
              label: const Text('Campus Ops'),
            ),
          ],
          body: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              AyaUnderlineTabs(
                horizontalPadding: 0,
                tabs: [
                  for (final tab in <(SchoolOpsSection, String)>[
                    (SchoolOpsSection.appStructure, 'App Structure'),
                    (SchoolOpsSection.structure, 'School Structure'),
                    if (model.canViewDirectory)
                      (SchoolOpsSection.directory, 'School Users'),
                    (
                      SchoolOpsSection.approvalsAndSchools,
                      'Approvals & Schools',
                    ),
                  ])
                    AyaUnderlineTab(key: tab.$1.name, label: tab.$2),
                ],
                selectedKey: model.section.name,
                onSelected: (key) {
                  if (model.isBusy) return;
                  final target =
                      SchoolOpsSection.values
                          .where((s) => s.name == key)
                          .firstOrNull;
                  if (target != null) {
                    unawaited(model.setSection(target));
                  }
                },
              ),
              const SizedBox(height: 16),
              Expanded(
                child:
                    model.errorMessage != null
                        ? AppErrorState(
                          title: 'School operations unavailable',
                          message: model.errorMessage!,
                          onRetry: model.load,
                        )
                        : model.isBusy && !model.hasLoaded
                        ? const AppSkeletonList(
                          label: 'Loading school operations',
                        )
                        : switch (model.section) {
                          SchoolOpsSection.appStructure => _CurriculumBody(
                            model: model,
                          ),
                          SchoolOpsSection.structure => _SchoolStructureBody(
                            model: model,
                          ),
                          SchoolOpsSection.directory => _SchoolUsersBody(
                            model: model,
                            searchCtrl: _searchCtrl,
                            authApi: widget.authApi,
                            dmsApi: _resolvedDmsApi,
                            filePicker: _resolvedFilePicker,
                            fileDownloader: _resolvedFileDownloader,
                            diagnostics: widget.diagnostics,
                          ),
                          SchoolOpsSection.approvalsAndSchools =>
                            _ApprovalsAndSchoolsBody(model: model),
                        },
              ),
            ],
          ),
        );
      },
    );
  }

  static const String _sampleUdiseCsv =
      'student_name,class_name,division,guardian_name,phone,apaar_id,udise_pen\n'
      'Ananya Kulkarni,Grade 6,6-A,Rajeev Kulkarni,+919800001001,914500112233,27250001001\n'
      'Kabir Verma,Grade 6,6-A,Sunita Verma,+919800001002,914500112234,27250001002\n'
      'Diya Nair,Grade 7,7-A,Mohan Nair,+919800001003,914500112235,27250001003\n'
      'Vivaan Joshi,Grade 7,7-A,Priya Joshi,+919800001004,914500112236,27250001004\n'
      'Meera Deshmukh,Grade 7,7-B,Amit Deshmukh,+919800001005,914500112237,27250001005';

  Future<void> _openUdiseApaarSheet(
    BuildContext context,
    SchoolOpsViewModel model,
  ) async {
    final csvCtrl = TextEditingController();
    var filename = 'udise-roster.csv';
    UdiseImportResult? preview;
    UdiseImportResult? imported;
    String? exportStatus;
    String? localError;
    var working = false;

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'UDISE+ & APAAR Onboarding',
      subtitle: 'Switch-in-a-Weekend roster import and statutory APAAR export',
      builder: (sheetCtx) {
        return _SheetControllerScope(
          controllers: [csvCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              final theme = Theme.of(ctx);
              final scheme = theme.colorScheme;
              final active = imported ?? preview;

              Future<void> pickCsv() async {
                final picked = await _resolvedFilePicker.pickDocument(
                  allowedExtensions: const <String>['csv', 'txt'],
                );
                if (picked == null) return;
                setSheetState(() {
                  filename = picked.filename;
                  csvCtrl.text = utf8.decode(
                    picked.bytes,
                    allowMalformed: true,
                  );
                  preview = null;
                  imported = null;
                  localError = null;
                });
              }

              Future<void> runImport({required bool dryRun}) async {
                final text = csvCtrl.text.trim();
                if (text.isEmpty) {
                  setSheetState(
                    () =>
                        localError =
                            'Pick a .csv file, paste rows, or load the sample sheet.',
                  );
                  return;
                }
                setSheetState(() {
                  working = true;
                  localError = null;
                });
                final res = await model.importUdiseRoster(
                  csvText: text,
                  filename: filename,
                  dryRun: dryRun,
                );
                if (!ctx.mounted) return;
                setSheetState(() {
                  working = false;
                  if (res == null) {
                    localError =
                        model.actionMessage ?? 'Could not process UDISE+ CSV.';
                  } else if (dryRun) {
                    preview = res;
                    imported = null;
                  } else {
                    imported = res;
                  }
                });
              }

              Future<void> runExport() async {
                setSheetState(() {
                  working = true;
                  exportStatus = null;
                  localError = null;
                });
                final res = await model.exportApaarCsv();
                if (!ctx.mounted) return;
                if (res == null) {
                  setSheetState(() {
                    working = false;
                    localError = model.actionMessage ?? 'APAAR export failed.';
                  });
                  return;
                }
                final saved = await _resolvedFileDownloader.saveBytes(
                  filename: res.filename,
                  bytes: Uint8List.fromList(utf8.encode(res.csv)),
                  mimeType: 'text/csv',
                );
                if (!ctx.mounted) return;
                setSheetState(() {
                  working = false;
                  exportStatus =
                      saved
                          ? 'Exported ${res.filename} (${res.studentCount} students, ${res.apaarPopulatedCount} APAAR IDs).'
                          : 'Generated ${res.filename} (${res.studentCount} students).';
                });
              }

              return Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      OutlinedButton.icon(
                        key: const ValueKey<String>('udise_pick_file_btn'),
                        onPressed: working ? null : pickCsv,
                        icon: const Icon(Icons.upload_file_outlined, size: 18),
                        label: const Text('Pick .csv File'),
                      ),
                      OutlinedButton.icon(
                        key: const ValueKey<String>('udise_load_sample_btn'),
                        onPressed:
                            working
                                ? null
                                : () => setSheetState(() {
                                  filename = 'udise-sample-5-students.csv';
                                  csvCtrl.text = _sampleUdiseCsv;
                                  preview = null;
                                  imported = null;
                                  localError = null;
                                }),
                        icon: const Icon(
                          Icons.auto_fix_high_outlined,
                          size: 18,
                        ),
                        label: const Text(
                          'Load Sample UDISE+ Sheet (5 Students)',
                        ),
                      ),
                      OutlinedButton.icon(
                        key: const ValueKey<String>('apaar_export_btn'),
                        onPressed: working ? null : runExport,
                        icon: const Icon(Icons.download_outlined, size: 18),
                        label: const Text('Export APAAR / UDISE+ CSV'),
                      ),
                    ],
                  ),
                  const SizedBox(height: 8),
                  AppTextField(
                    key: const ValueKey<String>('udise_csv_text_input'),
                    label: 'UDISE+ Roster CSV',
                    controller: csvCtrl,
                    maxLines: MediaQuery.sizeOf(ctx).width < 480 ? 3 : 5,
                  ),
                  const SizedBox(height: 4),
                  Text(
                    'File: $filename',
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                  ),
                  if (localError != null) ...[
                    const SizedBox(height: 8),
                    Semantics(
                      container: true,
                      liveRegion: true,
                      child: Text(
                        localError!,
                        style: theme.textTheme.bodySmall?.copyWith(
                          color: scheme.error,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                  ],
                  if (exportStatus != null) ...[
                    const SizedBox(height: 8),
                    Semantics(
                      container: true,
                      liveRegion: true,
                      child: Card(
                        color: scheme.secondaryContainer,
                        child: Padding(
                          padding: const EdgeInsets.all(10),
                          child: Text(
                            exportStatus!,
                            style: theme.textTheme.bodySmall?.copyWith(
                              color: scheme.onSecondaryContainer,
                              fontWeight: FontWeight.w600,
                            ),
                          ),
                        ),
                      ),
                    ),
                  ],
                  const SizedBox(height: 12),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      AppButton(
                        key: const ValueKey<String>('udise_preview_btn'),
                        label: 'Preview Import',
                        icon: Icons.preview_outlined,
                        isBusy: working && imported == null,
                        onPressed:
                            working ? null : () => runImport(dryRun: true),
                      ),
                      AppButton(
                        key: const ValueKey<String>('udise_import_btn'),
                        label: 'Import Campus Roster',
                        icon: Icons.cloud_upload_outlined,
                        variant: AppButtonVariant.outlined,
                        isBusy: working && preview != null,
                        onPressed:
                            (!working &&
                                    preview != null &&
                                    preview!.validRows > 0 &&
                                    imported == null)
                                ? () => runImport(dryRun: false)
                                : null,
                      ),
                    ],
                  ),
                  if (active != null) ...[
                    const SizedBox(height: 12),
                    Card(
                      color:
                          imported != null
                              ? scheme.primaryContainer
                              : scheme.surfaceContainerHighest,
                      child: Padding(
                        padding: const EdgeInsets.all(12),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              imported != null
                                  ? 'Campus Roster Imported'
                                  : 'Dry-Run Import Preview',
                              style: theme.textTheme.titleSmall?.copyWith(
                                fontWeight: FontWeight.w700,
                                color:
                                    imported != null
                                        ? scheme.onPrimaryContainer
                                        : scheme.onSurface,
                              ),
                            ),
                            const SizedBox(height: 8),
                            Wrap(
                              spacing: 8,
                              runSpacing: 8,
                              children: [
                                AppStatusBadge(
                                  label:
                                      imported != null
                                          ? '${active.classesCreated} Classes Created'
                                          : '${active.classesToCreate} Classes',
                                  tone: AppStatusTone.primary,
                                ),
                                AppStatusBadge(
                                  label:
                                      imported != null
                                          ? '${active.divisionsCreated} Divisions Created'
                                          : '${active.divisionsToCreate} Divisions',
                                  tone: AppStatusTone.primary,
                                ),
                                AppStatusBadge(
                                  label:
                                      imported != null
                                          ? '${active.studentsUpserted} Students Upserted'
                                          : '${active.studentsToUpsert} Students',
                                  tone: AppStatusTone.primary,
                                ),
                                AppStatusBadge(
                                  label:
                                      imported != null
                                          ? '${active.guardiansUpserted} Guardians Upserted'
                                          : '${active.guardiansToUpsert} Guardians',
                                  tone: AppStatusTone.primary,
                                ),
                                AppStatusBadge(
                                  label:
                                      imported != null
                                          ? '${active.checklistsCreated} Checklists Seeded'
                                          : '${active.checklistsToSeed} Checklists',
                                  tone: AppStatusTone.warning,
                                ),
                              ],
                            ),
                            if (active.errors.isNotEmpty) ...[
                              const SizedBox(height: 8),
                              Semantics(
                                container: true,
                                liveRegion: true,
                                child: Text(
                                  active.errors.join(' • '),
                                  style: theme.textTheme.bodySmall?.copyWith(
                                    color: scheme.error,
                                  ),
                                ),
                              ),
                            ],
                          ],
                        ),
                      ),
                    ),
                  ],
                ],
              );
            },
          ),
        );
      },
    );
  }
}

// =============================================================================
// Tab 1 — S1.4: 7-Level Master Curriculum (`App Structure`)
// =============================================================================

class _CurriculumBody extends StatelessWidget {
  const _CurriculumBody({required this.model});

  final SchoolOpsViewModel model;

  @override
  Widget build(BuildContext context) {
    final level = model.currentCurriculumLevel;
    final items = model.currentCurriculumItems;
    final selected = model.selectedCurriculumNode;
    final crumbs = <AppBreadcrumbNode>[
      const AppBreadcrumbNode(
        id: 'root',
        label: 'Streams',
        icon: Icons.account_tree_outlined,
      ),
      for (var i = 0; i < model.curriculumPath.length; i++)
        AppBreadcrumbNode(id: 'step_$i', label: model.curriculumPath[i].title),
    ];

    return AppMasterDetailScaffold(
      topBar: AppBreadcrumbBar(
        nodes: crumbs,
        onNodeTap: (node) {
          if (node.id == 'root') {
            model.popCurriculumToIndex(-1);
          } else if (node.id.startsWith('step_')) {
            final idx = int.tryParse(node.id.substring(5)) ?? -1;
            model.popCurriculumToIndex(idx);
          }
        },
        trailing:
            model.canEditCurriculum
                ? AppButton(
                  label: 'New ${level.singularLabel}',
                  icon: Icons.add,
                  isBusy: model.isMutating,
                  onPressed: () => _openCurriculumForm(context, level: level),
                )
                : null,
      ),
      hasSelection: selected != null,
      onClearSelection: () => model.selectCurriculumItem(null),
      detailTitle: selected?.title ?? level.singularLabel,
      emptyDetailTitle: 'Select a ${level.singularLabel}',
      emptyDetailMessage:
          'Inspect details, edit metadata, or drill down through the 7-level curriculum hierarchy.',
      master:
          items.isEmpty
              ? AppEmptyState(
                title: 'No ${level.pluralLabel.toLowerCase()} yet',
                message:
                    'Add a ${level.singularLabel.toLowerCase()} under this level.',
                icon: Icons.auto_stories_outlined,
                action:
                    model.canEditCurriculum
                        ? AppButton(
                          label: 'New ${level.singularLabel}',
                          icon: Icons.add,
                          onPressed:
                              () => _openCurriculumForm(context, level: level),
                        )
                        : null,
              )
              : ListView.separated(
                padding: const EdgeInsets.all(12),
                itemCount: items.length,
                separatorBuilder: (_, _) => const SizedBox(height: 8),
                itemBuilder: (context, index) {
                  final item = items[index];
                  final isSelected = selected?.id == item.id;
                  return Card(
                    child: ListTile(
                      selected: isSelected,
                      title: Text(item.title),
                      subtitle: Text(
                        [
                          item.level.singularLabel,
                          if (item.abbreviation.isNotEmpty) item.abbreviation,
                          if (item.level.childLevel != null)
                            '${item.children.length} ${item.level.childLevel!.pluralLabel.toLowerCase()}',
                        ].join(' • '),
                      ),
                      trailing:
                          item.level.childLevel != null
                              ? IconButton(
                                tooltip:
                                    'Open ${item.level.childLevel!.pluralLabel}',
                                icon: const Icon(Icons.chevron_right),
                                onPressed:
                                    () => model.drillIntoCurriculumNode(item),
                              )
                              : null,
                      onTap: () => model.selectCurriculumItem(item),
                    ),
                  );
                },
              ),
      detail:
          selected == null
              ? null
              : SingleChildScrollView(
                padding: const EdgeInsets.all(20),
                child: Card(
                  child: Padding(
                    padding: const EdgeInsets.all(20),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Wrap(
                          spacing: 8,
                          runSpacing: 8,
                          children: [
                            AppStatusBadge(
                              label: selected.level.singularLabel,
                              tone: AppStatusTone.primary,
                            ),
                            if (selected.abbreviation.isNotEmpty)
                              AppStatusBadge(label: selected.abbreviation),
                            if (selected.isOptional)
                              const AppStatusBadge(
                                label: 'Elective',
                                tone: AppStatusTone.warning,
                              ),
                          ],
                        ),
                        const SizedBox(height: 12),
                        Text(
                          selected.title,
                          style: Theme.of(context).textTheme.headlineSmall,
                        ),
                        if (selected.description != null &&
                            selected.description!.isNotEmpty) ...[
                          const SizedBox(height: 8),
                          Text(selected.description!),
                        ],
                        const SizedBox(height: 20),
                        Wrap(
                          spacing: 8,
                          runSpacing: 8,
                          children: [
                            if (selected.level.childLevel != null)
                              AppButton(
                                label:
                                    'Open ${selected.level.childLevel!.pluralLabel} (${selected.children.length})',
                                icon: Icons.subdirectory_arrow_right,
                                onPressed:
                                    () =>
                                        model.drillIntoCurriculumNode(selected),
                              ),
                            if (model.canEditCurriculum) ...[
                              OutlinedButton.icon(
                                onPressed:
                                    () => _openCurriculumForm(
                                      context,
                                      level: selected.level,
                                      existing: selected,
                                    ),
                                icon: const Icon(Icons.edit_outlined, size: 18),
                                label: const Text('Edit'),
                              ),
                              OutlinedButton.icon(
                                onPressed:
                                    () => _confirmDeleteCurriculum(
                                      context,
                                      selected,
                                    ),
                                icon: const Icon(
                                  Icons.delete_outline,
                                  size: 18,
                                ),
                                label: const Text('Delete'),
                              ),
                            ],
                          ],
                        ),
                      ],
                    ),
                  ),
                ),
              ),
    );
  }

  Future<void> _openCurriculumForm(
    BuildContext context, {
    required CurriculumLevel level,
    CurriculumNode? existing,
  }) async {
    final titleCtrl = TextEditingController(text: existing?.title ?? '');
    final abbCtrl = TextEditingController(text: existing?.abbreviation ?? '');
    final descCtrl = TextEditingController(text: existing?.description ?? '');
    final posCtrl = TextEditingController(text: '${existing?.position ?? 1}');
    final formKey = GlobalKey<FormState>();

    await AppAdaptiveSheet.show<void>(
      context: context,
      title:
          existing == null
              ? 'New ${level.singularLabel}'
              : 'Edit ${level.singularLabel}',
      builder: (sheetCtx) {
        return _SheetControllerScope(
          controllers: [titleCtrl, abbCtrl, descCtrl, posCtrl],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AppTextField(
                  label: 'Title',
                  controller: titleCtrl,
                  validator:
                      (v) =>
                          (v == null || v.trim().isEmpty)
                              ? 'Enter a title.'
                              : null,
                ),
                if (level != CurriculumLevel.chapters) ...[
                  const SizedBox(height: 12),
                  AppTextField(label: 'Abbreviation', controller: abbCtrl),
                ],
                if (level == CurriculumLevel.chapters) ...[
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Chapter Position',
                    controller: posCtrl,
                    keyboardType: TextInputType.number,
                  ),
                ],
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Description',
                  controller: descCtrl,
                  maxLines: 2,
                ),
                const SizedBox(height: 16),
                AppButton(
                  label:
                      existing == null
                          ? 'Create ${level.singularLabel}'
                          : 'Save Changes',
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final pos = int.tryParse(posCtrl.text.trim());
                    final ok =
                        existing == null
                            ? await model.createCurriculum(
                              level: level,
                              title: titleCtrl.text,
                              abbreviation: abbCtrl.text,
                              description: descCtrl.text,
                              position: pos,
                            )
                            : await model.updateCurriculum(
                              node: existing,
                              title: titleCtrl.text,
                              abbreviation: abbCtrl.text,
                              description: descCtrl.text,
                              position: pos,
                            );
                    if (sheetCtx.mounted && ok) Navigator.of(sheetCtx).pop();
                  },
                ),
              ],
            ),
          ),
        );
      },
    );
  }

  Future<void> _confirmDeleteCurriculum(
    BuildContext context,
    CurriculumNode node,
  ) async {
    await showDialog<void>(
      context: context,
      builder:
          (dialogCtx) => AppConfirmationDialog(
            title: 'Delete ${node.level.singularLabel}?',
            message: 'Remove "${node.title}" from the curriculum tree?',
            cancelLabel: 'Cancel',
            confirmLabel: 'Delete',
            isDestructive: true,
            onCancel: () => Navigator.of(dialogCtx).pop(),
            onConfirm: () async {
              Navigator.of(dialogCtx).pop();
              await model.deleteCurriculum(node);
            },
          ),
    );
  }
}

// =============================================================================
// Tab 2 — S1.5: School Structure CRUD
// =============================================================================

class _SchoolStructureBody extends StatelessWidget {
  const _SchoolStructureBody({required this.model});

  final SchoolOpsViewModel model;

  @override
  Widget build(BuildContext context) {
    final structure = model.structure;
    final selected = model.selectedStructureItem;

    return AppMasterDetailScaffold(
      topBar: Padding(
        padding: const EdgeInsets.fromLTRB(12, 0, 12, 12),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Wrap(
              spacing: 8,
              runSpacing: 8,
              crossAxisAlignment: WrapCrossAlignment.center,
              children: [
                for (final filter in const [
                  ('all', 'All'),
                  ('classes', 'Classes'),
                  ('monitors', 'Monitors'),
                  ('classrooms', 'Classrooms'),
                  ('allocations', 'Allocations'),
                ])
                  ChoiceChip(
                    label: Text(filter.$2),
                    selected: model.structureFilter == filter.$1,
                    onSelected: (_) => model.setStructureFilter(filter.$1),
                  ),
              ],
            ),
            if (model.canEditSchoolStructure || model.canManageMonitors) ...[
              const SizedBox(height: 8),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                crossAxisAlignment: WrapCrossAlignment.center,
                children: [
                  if (model.canEditSchoolStructure) ...[
                    OutlinedButton.icon(
                      onPressed: () => _openClassForm(context),
                      icon: const Icon(Icons.add, size: 18),
                      label: const Text('New Class'),
                    ),
                    OutlinedButton.icon(
                      onPressed: () => _openDivisionForm(context),
                      icon: const Icon(Icons.add, size: 18),
                      label: const Text('New Division'),
                    ),
                    OutlinedButton.icon(
                      onPressed: () => _openClassroomForm(context),
                      icon: const Icon(Icons.meeting_room_outlined, size: 18),
                      label: const Text('New Classroom'),
                    ),
                    OutlinedButton.icon(
                      onPressed: () => _openAllocationForm(context),
                      icon: const Icon(Icons.assignment_ind_outlined, size: 18),
                      label: const Text('Allocate Teacher'),
                    ),
                  ],
                  if (model.canManageMonitors)
                    OutlinedButton.icon(
                      onPressed: () => _openMonitorForm(context),
                      icon: const Icon(Icons.star_outline, size: 18),
                      label: const Text('Assign Monitor'),
                    ),
                ],
              ),
            ],
          ],
        ),
      ),
      hasSelection: selected != null,
      onClearSelection: () => model.selectStructureItem(null),
      detailTitle: 'Structure Inspector',
      emptyDetailTitle: 'Select a class, division, room, or allocation',
      emptyDetailMessage:
          'Inspect and edit campus classes, divisions, student monitors, physical rooms, and teacher allocations.',
      master:
          structure == null
              ? const AppEmptyState(
                title: 'No school structure configured',
                message: 'Classes, divisions, and classrooms appear here.',
                icon: Icons.account_tree_outlined,
              )
              : ListView(
                padding: const EdgeInsets.all(12),
                children: [
                  if (model.structureFilter == 'all' ||
                      model.structureFilter == 'classes') ...[
                    const AppSectionHeader(title: 'Classes & Divisions'),
                    const SizedBox(height: 8),
                    for (final cls in structure.classes) ...[
                      Card(
                        child: Padding(
                          padding: const EdgeInsets.all(12),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              ListTile(
                                contentPadding: EdgeInsets.zero,
                                title: Text(
                                  cls.className,
                                  style:
                                      Theme.of(context).textTheme.titleMedium,
                                ),
                                trailing: Row(
                                  mainAxisSize: MainAxisSize.min,
                                  children: [
                                    if (cls.classAbb != null &&
                                        cls.classAbb!.isNotEmpty)
                                      AppStatusBadge(label: cls.classAbb!),
                                    const SizedBox(width: 4),
                                    const Icon(Icons.chevron_right),
                                  ],
                                ),
                                onTap:
                                    () => model.selectStructureItem(
                                      SelectedStructureItem(
                                        kind: StructureEntityKind.schoolClass,
                                        id: cls.schoolClassId,
                                      ),
                                    ),
                              ),
                              for (final div in cls.divisions)
                                ListTile(
                                  contentPadding: const EdgeInsets.only(
                                    left: 12,
                                  ),
                                  title: Text('Division ${div.divName}'),
                                  subtitle: Text(
                                    div.classTeacherName != null
                                        ? 'Class Teacher: ${div.classTeacherName}'
                                        : 'No class teacher assigned',
                                  ),
                                  trailing: AppStatusBadge(
                                    label:
                                        '${div.subjectTeachers.length} subjects',
                                    tone: AppStatusTone.primary,
                                  ),
                                  onTap:
                                      () => model.selectStructureItem(
                                        SelectedStructureItem(
                                          kind: StructureEntityKind.division,
                                          id: div.schoolDivId,
                                          parentClassId: cls.schoolClassId,
                                        ),
                                      ),
                                ),
                            ],
                          ),
                        ),
                      ),
                      const SizedBox(height: 8),
                    ],
                  ],
                  if (model.structureFilter == 'all' ||
                      model.structureFilter == 'monitors') ...[
                    const SizedBox(height: 12),
                    const AppSectionHeader(title: 'Division Monitors'),
                    const SizedBox(height: 8),
                    for (final mon in model.monitors) ...[
                      Card(
                        child: ListTile(
                          leading: const Icon(Icons.stars_outlined),
                          title: Text(mon.studentName),
                          subtitle: Text(
                            'Division ${mon.divName ?? mon.schoolDivId}',
                          ),
                          onTap:
                              () => model.selectStructureItem(
                                SelectedStructureItem(
                                  kind: StructureEntityKind.monitor,
                                  id: mon.divisionMonitorId,
                                ),
                              ),
                        ),
                      ),
                      const SizedBox(height: 8),
                    ],
                  ],
                  if (model.structureFilter == 'all' ||
                      model.structureFilter == 'classrooms') ...[
                    const SizedBox(height: 12),
                    const AppSectionHeader(title: 'Classrooms'),
                    const SizedBox(height: 8),
                    for (final room in structure.classrooms) ...[
                      Card(
                        child: ListTile(
                          leading: const Icon(Icons.meeting_room_outlined),
                          title: Text(room.title),
                          subtitle: Text('Floor ${room.floor}'),
                          trailing: AppStatusBadge(
                            label: room.isOccupied ? 'Occupied' : 'Available',
                            tone:
                                room.isOccupied
                                    ? AppStatusTone.warning
                                    : AppStatusTone.primary,
                          ),
                          onTap:
                              () => model.selectStructureItem(
                                SelectedStructureItem(
                                  kind: StructureEntityKind.classroom,
                                  id: room.classRoomLocationId,
                                ),
                              ),
                        ),
                      ),
                      const SizedBox(height: 8),
                    ],
                  ],
                  if (model.structureFilter == 'all' ||
                      model.structureFilter == 'allocations') ...[
                    const SizedBox(height: 12),
                    const AppSectionHeader(title: 'Teacher Allocations'),
                    const SizedBox(height: 8),
                    for (final alloc in model.allocations) ...[
                      Card(
                        child: ListTile(
                          leading: const Icon(Icons.co_present_outlined),
                          title: Text(alloc.teacherName),
                          subtitle: Text(
                            alloc.isClassTeacher
                                ? 'Class Teacher • Division ${alloc.divName}'
                                : '${alloc.subjectTitle ?? "Subject"} • Division ${alloc.divName}',
                          ),
                          trailing: AppStatusBadge(
                            label:
                                alloc.isClassTeacher ? 'Homeroom' : 'Subject',
                            tone: AppStatusTone.primary,
                          ),
                          onTap:
                              () => model.selectStructureItem(
                                SelectedStructureItem(
                                  kind: StructureEntityKind.allocation,
                                  id: alloc.allocationId,
                                  allocationType: alloc.allocationType,
                                ),
                              ),
                        ),
                      ),
                      const SizedBox(height: 8),
                    ],
                  ],
                ],
              ),
      detail: switch (selected) {
        null => null,
        final item => switch (_buildStructureDetail(context, item)) {
          null => null,
          final content => SingleChildScrollView(child: content),
        },
      },
    );
  }

  Widget? _buildStructureDetail(
    BuildContext context,
    SelectedStructureItem selected,
  ) {
    final structure = model.structure;
    if (structure == null) return null;

    switch (selected.kind) {
      case StructureEntityKind.schoolClass:
        final cls =
            structure.classes
                .where((c) => c.schoolClassId == selected.id)
                .firstOrNull;
        if (cls == null) return null;
        return Padding(
          padding: const EdgeInsets.all(20),
          child: Card(
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisSize: MainAxisSize.min,
                children: [
                  const AppStatusBadge(
                    label: 'School Class',
                    tone: AppStatusTone.primary,
                  ),
                  const SizedBox(height: 12),
                  Text(
                    'Class: ${cls.className}',
                    style: Theme.of(context).textTheme.headlineSmall,
                  ),
                  const SizedBox(height: 8),
                  Text('${cls.divisions.length} active divisions'),
                  if (model.canEditSchoolStructure) ...[
                    const SizedBox(height: 20),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        AppButton(
                          label: 'Edit Class',
                          icon: Icons.edit_outlined,
                          onPressed:
                              () => _openClassForm(context, existing: cls),
                        ),
                        OutlinedButton.icon(
                          onPressed:
                              () => _openDivisionForm(
                                context,
                                defaultClassId: cls.schoolClassId,
                              ),
                          icon: const Icon(Icons.add, size: 18),
                          label: const Text('Add Division'),
                        ),
                        OutlinedButton.icon(
                          onPressed:
                              () => unawaited(
                                _confirmStructureDelete(
                                  context,
                                  title: 'Delete Class?',
                                  message:
                                      'This removes ${cls.className} from the school structure.',
                                  onConfirm:
                                      () => model.removeSchoolClass(
                                        cls.schoolClassId,
                                      ),
                                ),
                              ),
                          icon: const Icon(Icons.delete_outline, size: 18),
                          label: const Text('Delete Class'),
                        ),
                      ],
                    ),
                  ],
                ],
              ),
            ),
          ),
        );

      case StructureEntityKind.division:
        StructureDivision? div;
        for (final cls in structure.classes) {
          for (final d in cls.divisions) {
            if (d.schoolDivId == selected.id) div = d;
          }
        }
        if (div == null) return null;
        return Padding(
          padding: const EdgeInsets.all(20),
          child: Card(
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisSize: MainAxisSize.min,
                children: [
                  const AppStatusBadge(
                    label: 'Class Division',
                    tone: AppStatusTone.primary,
                  ),
                  const SizedBox(height: 12),
                  Text(
                    'Division ${div.divName}',
                    style: Theme.of(context).textTheme.headlineSmall,
                  ),
                  const SizedBox(height: 8),
                  Text(
                    div.classTeacherName != null
                        ? 'Class Teacher: ${div.classTeacherName}'
                        : 'No homeroom class teacher allocated yet',
                  ),
                  if (model.canEditSchoolStructure) ...[
                    const SizedBox(height: 20),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        AppButton(
                          label: 'Edit Division',
                          icon: Icons.edit_outlined,
                          onPressed:
                              () => _openDivisionForm(
                                context,
                                existing: div,
                                defaultClassId: selected.parentClassId,
                              ),
                        ),
                        OutlinedButton.icon(
                          onPressed:
                              () => unawaited(
                                _confirmStructureDelete(
                                  context,
                                  title: 'Delete Division?',
                                  message:
                                      'This removes Division ${div!.divName} from the class.',
                                  onConfirm:
                                      () => model.removeSchoolDivision(
                                        div!.schoolDivId,
                                      ),
                                ),
                              ),
                          icon: const Icon(Icons.delete_outline, size: 18),
                          label: const Text('Delete Division'),
                        ),
                      ],
                    ),
                  ],
                ],
              ),
            ),
          ),
        );

      case StructureEntityKind.monitor:
        final mon =
            model.monitors
                .where((m) => m.divisionMonitorId == selected.id)
                .firstOrNull;
        if (mon == null) return null;
        return Padding(
          padding: const EdgeInsets.all(20),
          child: Card(
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisSize: MainAxisSize.min,
                children: [
                  const AppStatusBadge(
                    label: 'Division Monitor',
                    tone: AppStatusTone.primary,
                  ),
                  const SizedBox(height: 12),
                  Text(
                    mon.studentName,
                    style: Theme.of(context).textTheme.headlineSmall,
                  ),
                  const SizedBox(height: 8),
                  Text('Division ${mon.divName ?? mon.schoolDivId}'),
                  if (model.canManageMonitors) ...[
                    const SizedBox(height: 20),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        AppButton(
                          label: 'Reassign Monitor',
                          icon: Icons.edit_outlined,
                          onPressed:
                              () => _openMonitorForm(context, existing: mon),
                        ),
                        OutlinedButton.icon(
                          onPressed:
                              () => unawaited(
                                _confirmStructureDelete(
                                  context,
                                  title: 'Remove Monitor?',
                                  message:
                                      'This removes ${mon.studentName} as monitor for this division.',
                                  onConfirm:
                                      () => model.removeMonitor(
                                        mon.divisionMonitorId,
                                      ),
                                ),
                              ),
                          icon: const Icon(Icons.delete_outline, size: 18),
                          label: const Text('Remove Monitor'),
                        ),
                      ],
                    ),
                  ],
                ],
              ),
            ),
          ),
        );

      case StructureEntityKind.classroom:
        final room =
            structure.classrooms
                .where((r) => r.classRoomLocationId == selected.id)
                .firstOrNull;
        if (room == null) return null;
        return Padding(
          padding: const EdgeInsets.all(20),
          child: Card(
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisSize: MainAxisSize.min,
                children: [
                  AppStatusBadge(
                    label: room.isOccupied ? 'Occupied Room' : 'Available Room',
                    tone:
                        room.isOccupied
                            ? AppStatusTone.warning
                            : AppStatusTone.primary,
                  ),
                  const SizedBox(height: 12),
                  Text(
                    room.title,
                    style: Theme.of(context).textTheme.headlineSmall,
                  ),
                  const SizedBox(height: 8),
                  Text(
                    'Floor ${room.floor} • ${room.description ?? "Campus room"}',
                  ),
                  if (model.canEditSchoolStructure) ...[
                    const SizedBox(height: 20),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        AppButton(
                          label: 'Edit Classroom',
                          icon: Icons.edit_outlined,
                          onPressed:
                              () => _openClassroomForm(context, existing: room),
                        ),
                        OutlinedButton.icon(
                          onPressed:
                              () => unawaited(
                                _confirmStructureDelete(
                                  context,
                                  title: 'Delete Classroom?',
                                  message:
                                      'This removes ${room.title} from campus rooms.',
                                  onConfirm:
                                      () => model.removeClassroom(
                                        room.classRoomLocationId,
                                      ),
                                ),
                              ),
                          icon: const Icon(Icons.delete_outline, size: 18),
                          label: const Text('Delete Classroom'),
                        ),
                      ],
                    ),
                  ],
                ],
              ),
            ),
          ),
        );

      case StructureEntityKind.allocation:
        final alloc =
            model.allocations
                .where(
                  (a) =>
                      a.allocationId == selected.id &&
                      (selected.allocationType == null ||
                          a.allocationType == selected.allocationType),
                )
                .firstOrNull;
        if (alloc == null) return null;
        return Padding(
          padding: const EdgeInsets.all(20),
          child: Card(
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisSize: MainAxisSize.min,
                children: [
                  AppStatusBadge(
                    label:
                        alloc.isClassTeacher
                            ? 'Class Teacher Allocation'
                            : 'Subject Teacher Allocation',
                    tone: AppStatusTone.primary,
                  ),
                  const SizedBox(height: 12),
                  Text(
                    alloc.teacherName,
                    style: Theme.of(context).textTheme.headlineSmall,
                  ),
                  const SizedBox(height: 8),
                  Text(
                    alloc.isClassTeacher
                        ? 'Homeroom Division ${alloc.divName}'
                        : '${alloc.subjectTitle ?? "Subject"} • Division ${alloc.divName}',
                  ),
                  if (model.canEditSchoolStructure) ...[
                    const SizedBox(height: 20),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        AppButton(
                          label: 'Edit Allocation',
                          icon: Icons.edit_outlined,
                          onPressed:
                              () =>
                                  _openAllocationForm(context, existing: alloc),
                        ),
                        OutlinedButton.icon(
                          onPressed:
                              () => unawaited(
                                _confirmStructureDelete(
                                  context,
                                  title: 'Delete Allocation?',
                                  message:
                                      'This unassigns ${alloc.teacherName} from Division ${alloc.divName}.',
                                  onConfirm:
                                      () => model.removeAllocation(
                                        alloc.allocationId,
                                        alloc.allocationType,
                                      ),
                                ),
                              ),
                          icon: const Icon(Icons.delete_outline, size: 18),
                          label: const Text('Delete Allocation'),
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
  }

  Future<void> _confirmStructureDelete(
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

  Future<void> _openClassForm(
    BuildContext context, {
    StructureClass? existing,
  }) async {
    final nameCtrl = TextEditingController(text: existing?.className ?? '');
    final abbCtrl = TextEditingController(text: existing?.classAbb ?? '');
    final years = model.curriculumTree?.allYears ?? const [];
    int? yearId = years.firstOrNull?.id ?? 1;
    final formKey = GlobalKey<FormState>();

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: existing == null ? 'New School Class' : 'Edit School Class',
      builder: (sheetCtx) {
        return _SheetControllerScope(
          controllers: [nameCtrl, abbCtrl],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AppTextField(
                  label: 'Class Name',
                  controller: nameCtrl,
                  validator:
                      (v) =>
                          (v == null || v.trim().isEmpty)
                              ? 'Enter class name.'
                              : null,
                ),
                const SizedBox(height: 12),
                AppTextField(label: 'Class Code', controller: abbCtrl),
                if (existing == null && years.isNotEmpty) ...[
                  const SizedBox(height: 12),
                  DropdownMenu<int>(
                    initialSelection: yearId,
                    label: const Text('Curriculum Year'),
                    dropdownMenuEntries: [
                      for (final y in years)
                        DropdownMenuEntry(value: y.id, label: y.title),
                    ],
                    onSelected: (v) => yearId = v,
                  ),
                ],
                const SizedBox(height: 16),
                AppButton(
                  label: existing == null ? 'Create Class' : 'Save Class',
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final ok = await model.saveSchoolClass(
                      classId: existing?.schoolClassId,
                      className: nameCtrl.text,
                      classAbb: abbCtrl.text,
                      courseYearId: yearId,
                    );
                    if (sheetCtx.mounted && ok) Navigator.of(sheetCtx).pop();
                  },
                ),
              ],
            ),
          ),
        );
      },
    );
  }

  Future<void> _openDivisionForm(
    BuildContext context, {
    StructureDivision? existing,
    int? defaultClassId,
  }) async {
    final classes = model.structure?.classes ?? const [];
    var classId = defaultClassId ?? classes.firstOrNull?.schoolClassId ?? 1;
    final nameCtrl = TextEditingController(text: existing?.divName ?? '');
    final abbCtrl = TextEditingController(text: existing?.divAbb ?? '');
    final formKey = GlobalKey<FormState>();

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: existing == null ? 'New Division' : 'Edit Division',
      builder: (sheetCtx) {
        return _SheetControllerScope(
          controllers: [nameCtrl, abbCtrl],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                if (existing == null && classes.isNotEmpty) ...[
                  DropdownMenu<int>(
                    initialSelection: classId,
                    label: const Text('Parent Class'),
                    dropdownMenuEntries: [
                      for (final c in classes)
                        DropdownMenuEntry(
                          value: c.schoolClassId,
                          label: c.className,
                        ),
                    ],
                    onSelected: (v) {
                      if (v != null) classId = v;
                    },
                  ),
                  const SizedBox(height: 12),
                ],
                AppTextField(
                  label: 'Division Name',
                  controller: nameCtrl,
                  validator:
                      (v) =>
                          (v == null || v.trim().isEmpty)
                              ? 'Enter division name.'
                              : null,
                ),
                const SizedBox(height: 12),
                AppTextField(label: 'Division Code', controller: abbCtrl),
                const SizedBox(height: 16),
                AppButton(
                  label: existing == null ? 'Create Division' : 'Save Division',
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final ok = await model.saveSchoolDivision(
                      divisionId: existing?.schoolDivId,
                      schoolClassId: classId,
                      divName: nameCtrl.text,
                      divAbb: abbCtrl.text,
                    );
                    if (sheetCtx.mounted && ok) Navigator.of(sheetCtx).pop();
                  },
                ),
              ],
            ),
          ),
        );
      },
    );
  }

  Future<void> _openMonitorForm(
    BuildContext context, {
    DivisionMonitorItem? existing,
  }) async {
    final divs = model.allDivisions;
    final students = model.studentOptions;
    var divId = existing?.schoolDivId ?? divs.firstOrNull?.schoolDivId ?? 1;
    var studentId =
        existing?.studentId ?? students.firstOrNull?.accountId ?? 1001;

    await AppAdaptiveSheet.show<void>(
      context: context,
      title:
          existing == null
              ? 'Assign Division Monitor'
              : 'Reassign Division Monitor',
      builder: (sheetCtx) {
        return Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            if (existing == null && divs.isNotEmpty) ...[
              DropdownMenu<int>(
                initialSelection: divId,
                label: const Text('Division'),
                dropdownMenuEntries: [
                  for (final d in divs)
                    DropdownMenuEntry(value: d.schoolDivId, label: d.divName),
                ],
                onSelected: (v) {
                  if (v != null) divId = v;
                },
              ),
              const SizedBox(height: 12),
            ],
            if (students.isNotEmpty)
              DropdownMenu<int>(
                initialSelection: studentId,
                label: const Text('Student Monitor'),
                dropdownMenuEntries: [
                  for (final s in students)
                    DropdownMenuEntry(value: s.accountId, label: s.fullName),
                ],
                onSelected: (v) {
                  if (v != null) studentId = v;
                },
              ),
            const SizedBox(height: 16),
            AppButton(
              label: 'Save Monitor',
              expand: true,
              onPressed: () async {
                final ok = await model.saveMonitor(
                  monitorId: existing?.divisionMonitorId,
                  schoolDivId: divId,
                  studentId: studentId,
                );
                if (sheetCtx.mounted && ok) Navigator.of(sheetCtx).pop();
              },
            ),
          ],
        );
      },
    );
  }

  Future<void> _openClassroomForm(
    BuildContext context, {
    ClassroomLocation? existing,
  }) async {
    final titleCtrl = TextEditingController(text: existing?.title ?? '');
    final floorCtrl = TextEditingController(text: existing?.floor ?? '1');
    final abbCtrl = TextEditingController(text: existing?.abb ?? '');
    var occupied = existing?.isOccupied ?? false;
    final formKey = GlobalKey<FormState>();

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: existing == null ? 'New Classroom' : 'Edit Classroom',
      builder: (sheetCtx) {
        return _SheetControllerScope(
          controllers: [titleCtrl, floorCtrl, abbCtrl],
          child: StatefulBuilder(
            builder: (sheetCtx, setModalState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    AppTextField(
                      label: 'Room Title',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              (v == null || v.trim().isEmpty)
                                  ? 'Enter room title.'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(label: 'Floor', controller: floorCtrl),
                    const SizedBox(height: 12),
                    AppTextField(label: 'Room Code', controller: abbCtrl),
                    const SizedBox(height: 8),
                    SwitchListTile(
                      contentPadding: EdgeInsets.zero,
                      title: const Text('Occupied'),
                      value: occupied,
                      onChanged: (v) => setModalState(() => occupied = v),
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      label:
                          existing == null
                              ? 'Create Classroom'
                              : 'Save Classroom',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final ok = await model.saveClassroom(
                          classroomId: existing?.classRoomLocationId,
                          title: titleCtrl.text,
                          floor: floorCtrl.text,
                          abb: abbCtrl.text,
                          isOccupied: occupied,
                        );
                        if (sheetCtx.mounted && ok) {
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

  Future<void> _openAllocationForm(
    BuildContext context, {
    TeacherAllocationItem? existing,
  }) async {
    final divs = model.allDivisions;
    final teachers = model.teacherOptions;
    final subjects = model.curriculumTree?.allSubjects ?? const [];
    var allocType = existing?.allocationType ?? 'subject_teacher';
    var divId = existing?.schoolDivId ?? divs.firstOrNull?.schoolDivId ?? 1;
    var teacherId =
        existing?.teacherId ?? teachers.firstOrNull?.accountId ?? 3001;
    var subjectId = existing?.subjectId ?? subjects.firstOrNull?.id ?? 1;

    await AppAdaptiveSheet.show<void>(
      context: context,
      title:
          existing == null
              ? 'Teacher Allocation Wizard'
              : 'Edit Teacher Allocation',
      builder: (sheetCtx) {
        return StatefulBuilder(
          builder: (sheetCtx, setModalState) {
            return Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                SegmentedButton<String>(
                  segments: const [
                    ButtonSegment(
                      value: 'class_teacher',
                      label: Text('Class Teacher'),
                    ),
                    ButtonSegment(
                      value: 'subject_teacher',
                      label: Text('Subject Teacher'),
                    ),
                  ],
                  selected: {allocType},
                  onSelectionChanged:
                      existing != null
                          ? null
                          : (s) => setModalState(() => allocType = s.first),
                ),
                const SizedBox(height: 12),
                if (existing == null && divs.isNotEmpty) ...[
                  DropdownMenu<int>(
                    initialSelection: divId,
                    label: const Text('Division'),
                    dropdownMenuEntries: [
                      for (final d in divs)
                        DropdownMenuEntry(
                          value: d.schoolDivId,
                          label: d.divName,
                        ),
                    ],
                    onSelected: (v) {
                      if (v != null) divId = v;
                    },
                  ),
                  const SizedBox(height: 12),
                ],
                if (teachers.isNotEmpty) ...[
                  DropdownMenu<int>(
                    initialSelection: teacherId,
                    label: const Text('Teacher'),
                    dropdownMenuEntries: [
                      for (final t in teachers)
                        DropdownMenuEntry(
                          value: t.accountId,
                          label: t.fullName,
                        ),
                    ],
                    onSelected: (v) {
                      if (v != null) teacherId = v;
                    },
                  ),
                  const SizedBox(height: 12),
                ],
                if (allocType == 'subject_teacher' && subjects.isNotEmpty) ...[
                  DropdownMenu<int>(
                    initialSelection: subjectId,
                    label: const Text('Subject'),
                    dropdownMenuEntries: [
                      for (final s in subjects)
                        DropdownMenuEntry(value: s.id, label: s.title),
                    ],
                    onSelected: (v) {
                      if (v != null) subjectId = v;
                    },
                  ),
                  const SizedBox(height: 12),
                ],
                const SizedBox(height: 8),
                AppButton(
                  label:
                      existing == null ? 'Assign Teacher' : 'Update Allocation',
                  expand: true,
                  onPressed: () async {
                    final ok = await model.saveAllocation(
                      allocationId: existing?.allocationId,
                      allocationType: allocType,
                      schoolDivId: divId,
                      teacherId: teacherId,
                      subjectId:
                          allocType == 'subject_teacher' ? subjectId : null,
                    );
                    if (sheetCtx.mounted && ok) Navigator.of(sheetCtx).pop();
                  },
                ),
              ],
            );
          },
        );
      },
    );
  }
}

// =============================================================================
// Tab 3 — S1.6: 11-Role School Users + Guardian Linking + Embedded DMS Vault
// =============================================================================

class _SchoolUsersBody extends StatelessWidget {
  const _SchoolUsersBody({
    required this.model,
    required this.searchCtrl,
    required this.authApi,
    required this.dmsApi,
    required this.filePicker,
    required this.fileDownloader,
    required this.diagnostics,
  });

  final SchoolOpsViewModel model;
  final TextEditingController searchCtrl;
  final AuthApi authApi;
  final DmsApi dmsApi;
  final FilePickerAdapter filePicker;
  final FileDownloadAdapter fileDownloader;
  final Diagnostics diagnostics;

  static const _roleFilters = <(String?, String)>[
    (null, 'All'),
    ('junior_kids', 'Junior Kids'),
    ('student', 'Students'),
    ('guardian', 'Guardians'),
    ('teacher', 'Teachers'),
    ('staff_type_a', 'Registrar (A)'),
    ('staff_type_b', 'HR (B)'),
    ('staff_type_c', 'Accounts (C)'),
    ('staff_type_d', 'Transport (D)'),
    ('principal', 'Principals'),
    ('school_admin', 'Admins'),
    ('trustee', 'Trustees'),
    ('ex_student', 'Alumni'),
  ];

  @override
  Widget build(BuildContext context) {
    final selected = model.selectedUser;

    return AppMasterDetailScaffold(
      topBar:
          model.canManageUsers
              ? Padding(
                padding: const EdgeInsets.fromLTRB(12, 0, 12, 12),
                child: Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    AppButton(
                      label: 'New User',
                      icon: Icons.person_add_alt_1_outlined,
                      onPressed: () => _openUserForm(context),
                    ),
                    OutlinedButton.icon(
                      onPressed: () => _openLinkGuardianSheet(context),
                      icon: const Icon(Icons.link, size: 18),
                      label: const Text('Link Guardian'),
                    ),
                  ],
                ),
              )
              : null,
      hasSelection: selected != null,
      onClearSelection: () => model.selectUser(null),
      detailTitle: selected?.fullName ?? 'User Profile',
      emptyDetailTitle: 'Select a campus user',
      emptyDetailMessage:
          'Inspect profile records, manage roles or guardian links, and access the contextual Document Vault.',
      master: Padding(
        padding: const EdgeInsets.all(12),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            AppSearchFilterBar(
              controller: searchCtrl,
              hintText: 'Filter school directory',
              onChanged: model.setSearchQuery,
            ),
            const SizedBox(height: 8),
            ConstrainedBox(
              constraints: const BoxConstraints(maxHeight: 220),
              child: SingleChildScrollView(
                child: Wrap(
                  spacing: 6,
                  runSpacing: 6,
                  children: [
                    for (var i = 0; i < _roleFilters.length; i++)
                      FilterChip(
                        visualDensity: VisualDensity.compact,
                        materialTapTargetSize: MaterialTapTargetSize.shrinkWrap,
                        label: Text(_roleFilters[i].$2),
                        selected: model.roleFilter == _roleFilters[i].$1,
                        onSelected:
                            (_) => unawaited(
                              model.setRoleFilter(_roleFilters[i].$1),
                            ),
                      ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 12),
            Expanded(
              child:
                  model.users.isEmpty
                      ? const AppEmptyState(
                        title: 'No matching users',
                        message:
                            'Try clearing the role filter or search query.',
                        icon: Icons.people_outline,
                      )
                      : ListView.separated(
                        itemCount: model.users.length,
                        separatorBuilder: (_, _) => const SizedBox(height: 8),
                        itemBuilder: (context, index) {
                          final user = model.users[index];
                          final dept = _staffDeptFor(user);
                          return Card(
                            child: ListTile(
                              selected: selected?.primeId == user.primeId,
                              leading: AppRoleAvatar(
                                name: user.fullName,
                                roleKey: user.role,
                                subRole: user.subRole,
                              ),
                              title: Text(user.fullName),
                              subtitle: Text(
                                user.jobTitle ??
                                    (user.rollNumber != null
                                        ? 'Roll ${user.rollNumber}'
                                        : 'Prime #${user.primeId}'),
                              ),
                              trailing: Wrap(
                                spacing: 6,
                                crossAxisAlignment: WrapCrossAlignment.center,
                                children: [
                                  if (user.userBlocked)
                                    const AppStatusBadge(
                                      label: 'Blocked',
                                      tone: AppStatusTone.error,
                                    ),
                                  if (dept != null)
                                    AppDepartmentPill(
                                      department: dept,
                                      showIcon: false,
                                    )
                                  else
                                    AppStatusBadge(
                                      label: _formatRoleLabel(user.role),
                                      tone: AppStatusTone.primary,
                                    ),
                                ],
                              ),
                              onTap: () => model.selectUser(user),
                            ),
                          );
                        },
                      ),
            ),
          ],
        ),
      ),
      detail:
          selected == null
              ? null
              : SingleChildScrollView(
                padding: const EdgeInsets.all(20),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Card(
                      child: Padding(
                        padding: const EdgeInsets.all(20),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Wrap(
                              spacing: 8,
                              runSpacing: 8,
                              children: [
                                AppStatusBadge(
                                  label: selected.role,
                                  tone: AppStatusTone.primary,
                                ),
                                if (selected.subRole != null &&
                                    selected.subRole!.isNotEmpty)
                                  AppStatusBadge(label: selected.subRole!),
                                if (_staffDeptFor(selected) != null)
                                  AppDepartmentPill(
                                    department: _staffDeptFor(selected)!,
                                  ),
                                if (selected.userBlocked)
                                  const AppStatusBadge(
                                    label: 'Blocked',
                                    tone: AppStatusTone.error,
                                  ),
                              ],
                            ),
                            const SizedBox(height: 12),
                            Row(
                              children: [
                                AppRoleAvatar(
                                  name: selected.fullName,
                                  roleKey: selected.role,
                                  subRole: selected.subRole,
                                  radius: 28,
                                ),
                                const SizedBox(width: 14),
                                Expanded(
                                  child: Column(
                                    crossAxisAlignment:
                                        CrossAxisAlignment.start,
                                    children: [
                                      Text(
                                        selected.fullName,
                                        style:
                                            Theme.of(
                                              context,
                                            ).textTheme.headlineSmall,
                                      ),
                                      const SizedBox(height: 4),
                                      AppRoleChip(
                                        roleKey: selected.role,
                                        subRole: selected.subRole,
                                      ),
                                    ],
                                  ),
                                ),
                              ],
                            ),
                            const SizedBox(height: 6),
                            Text(
                              [
                                'Prime #${selected.primeId}',
                                'Account #${selected.accountId}',
                                if (selected.email != null &&
                                    selected.email!.isNotEmpty)
                                  selected.email!,
                                if (selected.jobTitle != null &&
                                    selected.jobTitle!.isNotEmpty)
                                  selected.jobTitle!,
                              ].join(' • '),
                            ),
                            if (model.canManageUsers) ...[
                              const SizedBox(height: 16),
                              Wrap(
                                spacing: 8,
                                runSpacing: 8,
                                children: [
                                  if (model.canProvisionRole(selected.role))
                                    AppButton(
                                      label: 'Edit User',
                                      icon: Icons.edit_outlined,
                                      onPressed:
                                          () => _openUserForm(
                                            context,
                                            existing: selected,
                                          ),
                                    ),
                                  if (model.canToggleUserStatus(selected))
                                    OutlinedButton.icon(
                                      onPressed: () async {
                                        if (!selected.userBlocked) {
                                          final confirmed = await showDialog<
                                            bool
                                          >(
                                            context: context,
                                            builder:
                                                (
                                                  dialogCtx,
                                                ) => AppConfirmationDialog(
                                                  title: 'Block User?',
                                                  message:
                                                      '${selected.fullName} will be signed out and unable to access Aya until unblocked.',
                                                  cancelLabel: 'Cancel',
                                                  confirmLabel: 'Block User',
                                                  isDestructive: true,
                                                  onCancel:
                                                      () => Navigator.of(
                                                        dialogCtx,
                                                      ).pop(false),
                                                  onConfirm:
                                                      () => Navigator.of(
                                                        dialogCtx,
                                                      ).pop(true),
                                                ),
                                          );
                                          if (confirmed != true) return;
                                        }
                                        await model.editUser(
                                          primeId: selected.primeId,
                                          userBlocked: !selected.userBlocked,
                                        );
                                      },
                                      icon: Icon(
                                        selected.userBlocked
                                            ? Icons.lock_open_outlined
                                            : Icons.block_outlined,
                                        size: 18,
                                      ),
                                      label: Text(
                                        selected.userBlocked
                                            ? 'Unblock User'
                                            : 'Block User',
                                      ),
                                    ),
                                  if (model.canManageRegistrations &&
                                      (selected.role == 'guardian' ||
                                          selected.isStudentProfile))
                                    OutlinedButton.icon(
                                      onPressed:
                                          () => _openLinkGuardianSheet(
                                            context,
                                            initialGuardianPrimeId:
                                                selected.role == 'guardian'
                                                    ? selected.primeId
                                                    : null,
                                            initialStudentId:
                                                selected.isStudentProfile
                                                    ? selected.accountId
                                                    : null,
                                          ),
                                      icon: const Icon(Icons.link, size: 18),
                                      label: const Text(
                                        'Link Guardian & Student',
                                      ),
                                    ),
                                ],
                              ),
                            ],
                          ],
                        ),
                      ),
                    ),
                    if (selected.isStudentProfile ||
                        selected.isStaffOrEducatorProfile) ...[
                      const SizedBox(height: 20),
                      const AppSectionHeader(title: 'Entity Document Vault'),
                      const SizedBox(height: 8),
                      EntityDocumentVault(
                        key: ValueKey<String>(
                          'vault_${selected.primeId}_${selected.accountId}',
                        ),
                        authApi: authApi,
                        dmsApi: dmsApi,
                        filePicker: filePicker,
                        fileDownloader: fileDownloader,
                        entityType:
                            selected.isStudentProfile ? 'student' : 'staff',
                        entityId: selected.accountId,
                        entityLabel: selected.fullName,
                        diagnostics: diagnostics,
                      ),
                    ],
                  ],
                ),
              ),
    );
  }

  static String _formatRoleLabel(String rawRole) {
    return switch (rawRole.trim().toLowerCase()) {
      'junior_kids' => 'Junior Kids',
      'student' => 'Student',
      'guardian' => 'Guardian',
      'teacher' => 'Teacher',
      'staff' => 'Staff',
      'principal' => 'Principal',
      'school_admin' => 'School Admin',
      'main_admin' => 'Main Admin',
      'trustee' => 'Trustee',
      'ex_student' => 'Alumni',
      'guest' => 'Guest',
      _ => rawRole,
    };
  }

  static AyaStaffDepartment? _staffDeptFor(SchoolUserDirectoryItem user) {
    if (user.role != 'staff') return null;
    return AyaStaffDepartment.fromRbacScope(user.departmentScope) ??
        switch ((user.subRole ?? '').toLowerCase()) {
          'staff_type_a' => AyaStaffDepartment.registrar,
          'staff_type_b' => AyaStaffDepartment.hrConfidential,
          'staff_type_c' => AyaStaffDepartment.accountsFinance,
          'staff_type_d' => AyaStaffDepartment.transportCompliance,
          _ => null,
        };
  }

  Future<void> _openUserForm(
    BuildContext context, {
    SchoolUserDirectoryItem? existing,
  }) async {
    final nameCtrl = TextEditingController(text: existing?.fullName ?? '');
    final emailCtrl = TextEditingController(text: existing?.email ?? '');
    final jobCtrl = TextEditingController(text: existing?.jobTitle ?? '');
    final allowedRoles =
        const <DropdownMenuEntry<String>>[
          DropdownMenuEntry(value: 'student', label: 'Student'),
          DropdownMenuEntry(value: 'junior_kids', label: 'Junior Kids'),
          DropdownMenuEntry(value: 'guardian', label: 'Guardian'),
          DropdownMenuEntry(value: 'teacher', label: 'Teacher'),
          DropdownMenuEntry(value: 'staff', label: 'Back-Office Staff'),
          DropdownMenuEntry(value: 'principal', label: 'Principal'),
          DropdownMenuEntry(value: 'school_admin', label: 'School Admin'),
          DropdownMenuEntry(value: 'trustee', label: 'Trustee'),
          DropdownMenuEntry(value: 'ex_student', label: 'Alumni'),
        ].where((e) => model.canProvisionRole(e.value)).toList();
    var role =
        existing?.role ??
        (allowedRoles.isNotEmpty ? allowedRoles.first.value : 'student');
    var subRole = existing?.subRole ?? role;
    final formKey = GlobalKey<FormState>();

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: existing == null ? 'Create Campus User' : 'Edit Campus User',
      builder: (sheetCtx) {
        return _SheetControllerScope(
          controllers: [nameCtrl, emailCtrl, jobCtrl],
          child: StatefulBuilder(
            builder: (sheetCtx, setModalState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    AppTextField(
                      label: 'Full Name',
                      controller: nameCtrl,
                      validator:
                          (v) =>
                              (v == null || v.trim().isEmpty)
                                  ? 'Enter full name.'
                                  : null,
                    ),
                    if (existing == null) ...[
                      const SizedBox(height: 12),
                      AppTextField(
                        label: 'Email',
                        controller: emailCtrl,
                        validator:
                            (v) =>
                                (v == null || v.trim().isEmpty)
                                    ? 'Enter email address.'
                                    : null,
                      ),
                      const SizedBox(height: 12),
                      DropdownMenu<String>(
                        initialSelection: role,
                        label: const Text('Role'),
                        dropdownMenuEntries: allowedRoles,
                        onSelected: (v) {
                          if (v == null) return;
                          setModalState(() {
                            role = v;
                            subRole =
                                v == 'staff'
                                    ? 'staff_type_a'
                                    : v == 'teacher'
                                    ? 'teacher_type_b'
                                    : v;
                          });
                        },
                      ),
                    ],
                    if (role == 'staff') ...[
                      const SizedBox(height: 12),
                      DropdownMenu<String>(
                        initialSelection:
                            subRole.startsWith('staff_type_')
                                ? subRole
                                : 'staff_type_a',
                        label: const Text('Staff Department'),
                        dropdownMenuEntries: const [
                          DropdownMenuEntry(
                            value: 'staff_type_a',
                            label: 'Registrar (Staff Type A)',
                          ),
                          DropdownMenuEntry(
                            value: 'staff_type_b',
                            label: 'HR Confidential (Staff Type B)',
                          ),
                          DropdownMenuEntry(
                            value: 'staff_type_c',
                            label: 'Accounts & Finance (Staff Type C)',
                          ),
                          DropdownMenuEntry(
                            value: 'staff_type_d',
                            label: 'Transport & Compliance (Staff Type D)',
                          ),
                        ],
                        onSelected: (v) {
                          if (v != null) subRole = v;
                        },
                      ),
                    ],
                    const SizedBox(height: 12),
                    AppTextField(label: 'Job Title', controller: jobCtrl),
                    const SizedBox(height: 16),
                    AppButton(
                      label: existing == null ? 'Provision User' : 'Save User',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final ok =
                            existing == null
                                ? await model.createUser(
                                  name: nameCtrl.text,
                                  role: role,
                                  subRole: subRole,
                                  email: emailCtrl.text,
                                  jobTitle: jobCtrl.text,
                                )
                                : await model.editUser(
                                  primeId: existing.primeId,
                                  name: nameCtrl.text,
                                  subRole: subRole,
                                  jobTitle: jobCtrl.text,
                                );
                        if (sheetCtx.mounted && ok) {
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

  Future<void> _openLinkGuardianSheet(
    BuildContext context, {
    int? initialGuardianPrimeId,
    int? initialStudentId,
  }) async {
    final guardians = model.guardianOptions;
    final students = model.studentOptions;
    var guardianPrimeId =
        initialGuardianPrimeId ?? guardians.firstOrNull?.primeId ?? 103;
    var studentId = initialStudentId ?? students.firstOrNull?.accountId ?? 1001;

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Link Guardian to Student',
      subtitle: 'Connect family accounts for attendance, notices & fees',
      builder: (sheetCtx) {
        return Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            if (guardians.isNotEmpty) ...[
              DropdownMenu<int>(
                initialSelection: guardianPrimeId,
                label: const Text('Guardian'),
                dropdownMenuEntries: [
                  for (final g in guardians)
                    DropdownMenuEntry(value: g.primeId, label: g.fullName),
                ],
                onSelected: (v) {
                  if (v != null) guardianPrimeId = v;
                },
              ),
              const SizedBox(height: 12),
            ],
            if (students.isNotEmpty) ...[
              DropdownMenu<int>(
                initialSelection: studentId,
                label: const Text('Student'),
                dropdownMenuEntries: [
                  for (final s in students)
                    DropdownMenuEntry(value: s.accountId, label: s.fullName),
                ],
                onSelected: (v) {
                  if (v != null) studentId = v;
                },
              ),
              const SizedBox(height: 12),
            ],
            AppButton(
              label: 'Save Guardian Link',
              icon: Icons.link,
              expand: true,
              onPressed: () async {
                final ok = await model.linkGuardian(
                  guardianPrimeId: guardianPrimeId,
                  studentId: studentId,
                );
                if (sheetCtx.mounted && ok) Navigator.of(sheetCtx).pop();
              },
            ),
          ],
        );
      },
    );
  }
}

// =============================================================================
// Tab 4 — S1.3 & S1.1: Registration Approval Queue, Founder Console & Guests
// =============================================================================

class _ApprovalsAndSchoolsBody extends StatelessWidget {
  const _ApprovalsAndSchoolsBody({required this.model});

  final SchoolOpsViewModel model;

  @override
  Widget build(BuildContext context) {
    final overview = model.adminSchoolsOverview;

    return ListView(
      children: [
        if (model.canManageRegistrations) ...[
          const AppSectionHeader(title: 'Registration Approval Queue'),
          const SizedBox(height: 8),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              for (final filter in const [
                (null, 'All'),
                ('school_role_selected', 'Pending Approval'),
                ('approved', 'Approved'),
                ('rejected', 'Rejected'),
              ])
                FilterChip(
                  label: Text(filter.$2),
                  selected: model.registrationStageFilter == filter.$1,
                  onSelected:
                      (_) => unawaited(
                        model.setRegistrationStageFilter(filter.$1),
                      ),
                ),
            ],
          ),
          const SizedBox(height: 12),
          if (model.registrations.isEmpty)
            const Card(
              child: ListTile(
                title: Text('No self-registration requests in this queue.'),
              ),
            )
          else
            for (final reg in model.registrations) ...[
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Row(
                        children: [
                          Expanded(
                            child: Text(
                              reg.userName,
                              style: Theme.of(context).textTheme.titleMedium,
                            ),
                          ),
                          AppStatusBadge(
                            label: reg.stage,
                            tone:
                                reg.stage == 'approved'
                                    ? AppStatusTone.primary
                                    : reg.stage == 'rejected'
                                    ? AppStatusTone.error
                                    : AppStatusTone.warning,
                          ),
                        ],
                      ),
                      const SizedBox(height: 4),
                      Text(
                        [
                          if (reg.userEmail != null) reg.userEmail!,
                          if (reg.requestedRole != null)
                            'Role: ${reg.requestedRole}',
                          if (reg.requestedSubRole != null)
                            'Tier: ${reg.requestedSubRole}',
                        ].join(' • '),
                      ),
                      if (reg.reviewerNotes != null &&
                          reg.reviewerNotes!.isNotEmpty) ...[
                        const SizedBox(height: 4),
                        Text('Note: ${reg.reviewerNotes}'),
                      ],
                      if (reg.isPendingApproval) ...[
                        const SizedBox(height: 12),
                        Wrap(
                          spacing: 8,
                          runSpacing: 8,
                          children: [
                            AppButton(
                              label: 'Approve',
                              icon: Icons.check,
                              isBusy: model.isMutating,
                              onPressed:
                                  () => unawaited(
                                    model.decideRegistration(
                                      reg.registrationId,
                                      approve: true,
                                    ),
                                  ),
                            ),
                            OutlinedButton.icon(
                              onPressed:
                                  model.isMutating
                                      ? null
                                      : () => _openRejectSheet(context, reg),
                              icon: const Icon(Icons.close, size: 18),
                              label: const Text('Reject with Note'),
                            ),
                          ],
                        ),
                      ],
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 8),
            ],
          const SizedBox(height: 20),
        ],
        if (model.isFounderAdmin && overview != null) ...[
          const AppSectionHeader(title: 'Founder Multi-School Console'),
          const SizedBox(height: 8),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              AppStatusBadge(
                label: 'Campuses: ${overview.totalSchools}',
                tone: AppStatusTone.primary,
              ),
              AppStatusBadge(label: 'Students: ${overview.totalStudents}'),
              AppStatusBadge(label: 'Teachers: ${overview.totalTeachers}'),
              AppStatusBadge(label: 'Staff: ${overview.totalStaff}'),
              AppStatusBadge(label: 'Documents: ${overview.totalDocuments}'),
            ],
          ),
          const SizedBox(height: 12),
          for (final school in overview.schools) ...[
            Card(
              child: ListTile(
                leading: const Icon(Icons.admin_panel_settings_outlined),
                title: Text(school.title),
                subtitle: Text(
                  '${school.studentCount} students • ${school.teacherCount} teachers • ${school.staffCount} staff',
                ),
                trailing: OutlinedButton(
                  onPressed:
                      school.schoolId == model.activeSchoolId
                          ? null
                          : () => unawaited(
                            model.switchFounderSchool(school.schoolId),
                          ),
                  child: Text(
                    school.schoolId == model.activeSchoolId
                        ? 'Active'
                        : 'Switch',
                  ),
                ),
              ),
            ),
            const SizedBox(height: 8),
          ],
          const SizedBox(height: 20),
        ],
        const AppSectionHeader(title: 'Public Partner & Guest Schools'),
        const SizedBox(height: 8),
        if (model.guestSchools.isEmpty)
          const AppEmptyState(
            title: 'No guest schools listed',
            message: 'Public partner schools appear here.',
            icon: Icons.apartment_outlined,
          )
        else
          for (final school in model.guestSchools) ...[
            Card(
              child: ListTile(
                leading: const Icon(Icons.school_outlined),
                title: Text(school.title),
                subtitle: Text(school.description),
                trailing: AppStatusBadge(
                  label: school.abb.isEmpty ? 'Partner' : school.abb,
                  tone: AppStatusTone.primary,
                ),
                onTap:
                    () =>
                        unawaited(_openResults(context, school.guestSchoolId)),
              ),
            ),
            const SizedBox(height: 8),
          ],
      ],
    );
  }

  Future<void> _openRejectSheet(
    BuildContext context,
    RegistrationQueueItem reg,
  ) async {
    final noteCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Reject Registration #${reg.registrationId}',
      subtitle: reg.userName,
      builder: (sheetCtx) {
        return _SheetControllerScope(
          controllers: [noteCtrl],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AppTextField(
                  label: 'Rejection Reason',
                  controller: noteCtrl,
                  maxLines: 2,
                  validator:
                      (v) =>
                          (v == null || v.trim().isEmpty)
                              ? 'Provide a short note for the applicant.'
                              : null,
                ),
                const SizedBox(height: 16),
                AppButton(
                  label: 'Confirm Rejection',
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final ok = await model.decideRegistration(
                      reg.registrationId,
                      approve: false,
                      reviewerNotes: noteCtrl.text,
                    );
                    if (sheetCtx.mounted && ok) Navigator.of(sheetCtx).pop();
                  },
                ),
              ],
            ),
          ),
        );
      },
    );
  }

  Future<void> _openResults(BuildContext context, int guestSchoolId) async {
    final bundle = await model.loadGuestResults(guestSchoolId);
    if (!context.mounted) return;
    if (bundle == null) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Could not load guest school results.')),
      );
      return;
    }
    await AppAdaptiveSheet.show<void>(
      context: context,
      title: bundle.guestSchool.title,
      subtitle: 'Aggregate Published Results',
      builder: (_) {
        if (bundle.results.isEmpty) {
          return const Text('No aggregate results published yet.');
        }
        return Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            for (final r in bundle.results)
              ListTile(
                contentPadding: EdgeInsets.zero,
                title: Text(r.title),
                subtitle: Text(
                  'Avg: ${r.overallAverage ?? '-'}% • Top: ${r.overallFirst ?? '-'}%',
                ),
              ),
          ],
        );
      },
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
