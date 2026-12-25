import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

import '../../core/dms/dms_models.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/masters/masters_api.dart';
import '../../core/masters/masters_lookup.dart';
import '../../core/masters/masters_models.dart';
import 'dms_scan_crop_dialog.dart';
import 'dms_view_model.dart';

final List<MasterValueItem> _fallbackDmsCategories =
    MastersLookup.fallbackItems('dms_category', const [
      ('general', 'General'),
      ('identity', 'Identity & Admission'),
      ('academic', 'Academic Records'),
      ('certificate', 'Certificates & TCs'),
      ('finance', 'Fees & Accounts'),
      ('hr', 'Staff & HR'),
      ('compliance', 'Compliance & Fleet'),
      ('circular', 'Circulars'),
      ('syllabus', 'Syllabus'),
    ]);

Future<bool?> showDmsUploadSheet({
  required BuildContext context,
  required DmsViewModel model,
  required FilePickerAdapter filePicker,
  MastersApi? mastersApi,
  bool initialBatchMode = false,
  int? initialRequirementId,
}) {
  return AppAdaptiveSheet.show<bool>(
    context: context,
    title: initialBatchMode ? 'Batch Scan & Upload' : 'Upload Document',
    subtitle:
        'PDF, images, CSV, TXT, DOCX, or XLSX (up to ${model.maxUploadMiB} MiB per file)',
    maxDialogWidth: 620,
    builder:
        (sheetCtx) => _DmsUploadBody(
          model: model,
          filePicker: filePicker,
          mastersApi: mastersApi,
          initialBatchMode: initialBatchMode,
          initialRequirementId: initialRequirementId,
          onDone: (ok) => Navigator.of(sheetCtx).pop(ok),
        ),
  );
}

class _DmsUploadBody extends StatefulWidget {
  const _DmsUploadBody({
    required this.model,
    required this.filePicker,
    this.mastersApi,
    required this.initialBatchMode,
    this.initialRequirementId,
    required this.onDone,
  });

  final DmsViewModel model;
  final FilePickerAdapter filePicker;
  final MastersApi? mastersApi;
  final bool initialBatchMode;
  final int? initialRequirementId;
  final ValueChanged<bool> onDone;

  @override
  State<_DmsUploadBody> createState() => _DmsUploadBodyState();
}

class _DmsUploadBodyState extends State<_DmsUploadBody> {
  final _formKey = GlobalKey<FormState>();
  final _titleCtrl = TextEditingController();
  final _descCtrl = TextEditingController();
  final _entityIdCtrl = TextEditingController();
  final _expiresCtrl = TextEditingController();

  late bool _batchMode = widget.initialBatchMode;
  String _category = 'general';
  List<MasterValueItem> _categoryOptions = _fallbackDmsCategories;
  late DmsVisibilityScope _visibility = widget.model.defaultUploadScope;
  int? _folderId;
  int? _requirementId;
  DmsEntityType? _entityType;
  List<PickedFileData> _pickedFiles = <PickedFileData>[];
  String? _fileError;
  bool _submitting = false;

  @override
  void initState() {
    super.initState();
    _folderId = widget.model.selectedFolderId;
    _requirementId = widget.initialRequirementId;
    final allowed = widget.model.permittedVisibilityScopes;
    if (allowed.isNotEmpty && !allowed.contains(_visibility)) {
      _visibility = allowed.first;
    }
    unawaited(_loadMasterCategories());
  }

  Future<void> _loadMasterCategories() async {
    final api = widget.mastersApi;
    if (api == null) return;
    final loaded = await MastersLookup(
      api,
    ).getCategory('dms_category', fallback: _fallbackDmsCategories);
    if (!mounted) return;
    setState(() {
      _categoryOptions = loaded;
      if (loaded.isNotEmpty && !loaded.any((item) => item.code == _category)) {
        _category = loaded.first.code;
      }
    });
  }

  @override
  void dispose() {
    _titleCtrl.dispose();
    _descCtrl.dispose();
    _entityIdCtrl.dispose();
    _expiresCtrl.dispose();
    super.dispose();
  }

  Future<void> _pickSingleFile() async {
    final picked = await widget.filePicker.pickDocument();
    if (!mounted || picked == null) return;
    setState(() {
      _batchMode = false;
      _pickedFiles = <PickedFileData>[picked];
      _fileError = null;
      if (_titleCtrl.text.trim().isEmpty) {
        final base = picked.filename.replaceFirst(RegExp(r'\.[^.]+$'), '');
        _titleCtrl.text = base;
      }
    });
  }

  Future<void> _pickBatchFiles() async {
    final pickedList = await widget.filePicker.pickMultipleDocuments();
    if (!mounted || pickedList.isEmpty) return;
    setState(() {
      _batchMode = pickedList.length > 1 || _batchMode;
      _pickedFiles = List<PickedFileData>.of(pickedList);
      _fileError = null;
      if (_titleCtrl.text.trim().isEmpty && pickedList.length == 1) {
        _titleCtrl.text = pickedList.first.filename.replaceFirst(
          RegExp(r'\.[^.]+$'),
          '',
        );
      }
    });
  }

  Future<void> _cropFileAt(int index) async {
    if (index < 0 || index >= _pickedFiles.length) return;
    final target = _pickedFiles[index];
    final cropped = await showDmsScanCropDialog(
      context: context,
      imageBytes: target.bytes,
      filename: target.filename,
    );
    if (!mounted || cropped == null) return;
    setState(() {
      _pickedFiles[index] = PickedFileData(
        filename: target.filename,
        bytes: cropped,
      );
    });
  }

  String? _validatePickedFiles(List<PickedFileData> files) {
    final maxBytes = widget.model.maxUploadBytes;
    final maxMiB = widget.model.maxUploadMiB;
    for (final file in files) {
      if (file.bytes.isEmpty) {
        return '${file.filename} is empty. Choose a valid file.';
      }
      if (file.bytes.length > maxBytes) {
        return '${file.filename} exceeds the $maxMiB MiB limit.';
      }
    }
    return null;
  }

  List<DmsRequirement> get _visibleRequirements {
    final role = widget.model.activeContext?.role;
    final isStudentOrGuardian = role?.isStudentOrGuardian ?? false;
    if (!isStudentOrGuardian) return widget.model.requirements;
    return widget.model.requirements.where((req) {
      final target = req.targetRole.trim().toLowerCase();
      return target != 'staff' && target != 'vendor' && target != 'school_bus';
    }).toList();
  }

  Future<void> _submit() async {
    if (_submitting) return;
    if (_pickedFiles.isEmpty) {
      setState(() => _fileError = 'Choose a file to upload.');
      return;
    }
    final sizeError = _validatePickedFiles(_pickedFiles);
    if (sizeError != null) {
      setState(() => _fileError = sizeError);
      return;
    }
    if (!_formKey.currentState!.validate()) return;
    setState(() => _submitting = true);

    final entityId =
        _entityType != null ? int.tryParse(_entityIdCtrl.text.trim()) : null;
    final rawExpires = _expiresCtrl.text.trim();
    final expiresAt = rawExpires.isEmpty ? null : rawExpires;

    bool ok;
    if (_batchMode || _pickedFiles.length > 1) {
      ok = await widget.model.batchUploadDocuments(
        files: _pickedFiles,
        titlePrefix: _titleCtrl.text,
        description: _descCtrl.text,
        category: _category,
        visibilityScope: _visibility,
        folderId: _folderId,
        entityType:
            (_entityType != null && entityId != null)
                ? _entityType!.wireValue
                : null,
        entityId: entityId,
        requirementId: _requirementId,
        expiresAt: expiresAt,
      );
    } else {
      final single = _pickedFiles.first;
      ok = await widget.model.uploadDocument(
        title: _titleCtrl.text,
        description: _descCtrl.text,
        category: _category,
        visibilityScope: _visibility,
        folderId: _folderId,
        entityType:
            (_entityType != null && entityId != null)
                ? _entityType!.wireValue
                : null,
        entityId: entityId,
        requirementId: _requirementId,
        expiresAt: expiresAt,
        filename: single.filename,
        bytes: single.bytes,
      );
    }

    if (!mounted) return;
    setState(() => _submitting = false);
    if (ok) {
      widget.onDone(true);
    } else {
      setState(() {
        _fileError = widget.model.actionMessage ?? 'Upload failed.';
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final allowedScopes =
        widget.model.permittedVisibilityScopes.isNotEmpty
            ? widget.model.permittedVisibilityScopes
            : const <DmsVisibilityScope>[
              DmsVisibilityScope.school,
              DmsVisibilityScope.student,
            ];

    return Form(
      key: _formKey,
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              OutlinedButton.icon(
                onPressed:
                    _submitting ? null : () => unawaited(_pickSingleFile()),
                icon: const Icon(Icons.attach_file),
                label: Text(
                  _pickedFiles.length == 1 ? 'Change File' : 'Select File',
                ),
              ),
              if (widget.model.canWrite)
                OutlinedButton.icon(
                  onPressed:
                      _submitting ? null : () => unawaited(_pickBatchFiles()),
                  icon: const Icon(Icons.library_add_outlined),
                  label: Text(
                    _pickedFiles.length > 1
                        ? '${_pickedFiles.length} Scans Selected'
                        : 'Batch Select Files',
                  ),
                ),
            ],
          ),
          if (_pickedFiles.isNotEmpty) ...[
            const SizedBox(height: 8),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                for (var i = 0; i < _pickedFiles.length; i++)
                  InputChip(
                    label: Text(
                      '${_pickedFiles[i].filename} (${_pickedFiles[i].bytes.length} B)',
                    ),
                    avatar:
                        isCroppableScanFilename(_pickedFiles[i].filename)
                            ? const Icon(Icons.crop, size: 16)
                            : const Icon(
                              Icons.insert_drive_file_outlined,
                              size: 16,
                            ),
                    onPressed:
                        isCroppableScanFilename(_pickedFiles[i].filename)
                            ? () => unawaited(_cropFileAt(i))
                            : null,
                    onDeleted:
                        _submitting
                            ? null
                            : () => setState(() => _pickedFiles.removeAt(i)),
                  ),
              ],
            ),
          ],
          if (_fileError != null) ...[
            const SizedBox(height: 8),
            Semantics(
              liveRegion: true,
              child: Text(
                _fileError!,
                style: theme.textTheme.bodySmall?.copyWith(color: scheme.error),
              ),
            ),
          ],
          const SizedBox(height: 16),
          AppTextField(
            label:
                _pickedFiles.length > 1
                    ? 'Batch Title Prefix (optional)'
                    : 'Document Title',
            controller: _titleCtrl,
            validator: (v) {
              if (_pickedFiles.length > 1) return null;
              if (v == null || v.trim().isEmpty) {
                return 'Enter a document title.';
              }
              return null;
            },
          ),
          const SizedBox(height: 12),
          AppTextField(
            label: 'Description (optional)',
            controller: _descCtrl,
            maxLines: 2,
          ),
          const SizedBox(height: 12),
          AppTextField(
            label: 'Compliance Expiry Date (YYYY-MM-DD, optional)',
            controller: _expiresCtrl,
            validator: (v) {
              final trimmed = v?.trim() ?? '';
              if (trimmed.isEmpty) return null;
              if (!RegExp(r'^\d{4}-\d{2}-\d{2}$').hasMatch(trimmed)) {
                return 'Use YYYY-MM-DD';
              }
              return null;
            },
          ),
          const SizedBox(height: 16),
          Text('Category', style: theme.textTheme.labelLarge),
          const SizedBox(height: 8),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              for (final cat in _categoryOptions)
                ChoiceChip(
                  label: Text(cat.label),
                  selected: _category == cat.code,
                  onSelected:
                      _submitting
                          ? null
                          : (_) => setState(() => _category = cat.code),
                ),
            ],
          ),
          if (widget.model.canWrite) ...[
            const SizedBox(height: 16),
            Text(
              'Visibility & Department Vault',
              style: theme.textTheme.labelLarge,
            ),
            const SizedBox(height: 8),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                for (final scope in allowedScopes)
                  ChoiceChip(
                    label: Text(scope.label),
                    selected: _visibility == scope,
                    onSelected:
                        _submitting
                            ? null
                            : (_) => setState(() => _visibility = scope),
                  ),
              ],
            ),
          ],
          if (widget.model.folders.isNotEmpty && widget.model.canWrite) ...[
            const SizedBox(height: 16),
            DropdownMenu<int?>(
              initialSelection: _folderId,
              label: const Text('Folder (optional)'),
              dropdownMenuEntries: [
                const DropdownMenuEntry<int?>(value: null, label: 'No folder'),
                for (final f in widget.model.folders)
                  DropdownMenuEntry<int?>(
                    value: f.folderId,
                    label: f.path.isNotEmpty ? f.path : f.name,
                  ),
              ],
              onSelected: (val) => setState(() => _folderId = val),
            ),
          ],
          if (_visibleRequirements.isNotEmpty) ...[
            const SizedBox(height: 16),
            DropdownMenu<int?>(
              initialSelection: _requirementId,
              label: const Text('Checklist Requirement (optional)'),
              dropdownMenuEntries: [
                const DropdownMenuEntry<int?>(
                  value: null,
                  label: 'Not linked to checklist',
                ),
                for (final req in _visibleRequirements)
                  DropdownMenuEntry<int?>(
                    value: req.requirementId,
                    label: '${req.title} (${req.targetRole})',
                  ),
              ],
              onSelected: (val) => setState(() => _requirementId = val),
            ),
          ],
          if (widget.model.canWrite) ...[
            const SizedBox(height: 16),
            Row(
              children: [
                Expanded(
                  child: DropdownMenu<DmsEntityType?>(
                    initialSelection: _entityType,
                    label: const Text('Link Entity (optional)'),
                    dropdownMenuEntries: [
                      const DropdownMenuEntry<DmsEntityType?>(
                        value: null,
                        label: 'None',
                      ),
                      for (final et in DmsEntityType.values)
                        DropdownMenuEntry<DmsEntityType?>(
                          value: et,
                          label: et.label,
                        ),
                    ],
                    onSelected: (val) => setState(() => _entityType = val),
                  ),
                ),
                if (_entityType != null) ...[
                  const SizedBox(width: 12),
                  Expanded(
                    child: AppTextField(
                      label: 'Entity ID',
                      controller: _entityIdCtrl,
                      keyboardType: TextInputType.number,
                      validator: (v) {
                        if (_entityType == null) return null;
                        final parsed = int.tryParse(v?.trim() ?? '');
                        if (parsed == null || parsed <= 0) {
                          return 'Positive ID';
                        }
                        return null;
                      },
                    ),
                  ),
                ],
              ],
            ),
          ],
          const SizedBox(height: 20),
          AppButton(
            label:
                _pickedFiles.length > 1
                    ? 'Upload ${_pickedFiles.length} Documents'
                    : 'Upload',
            icon: Icons.cloud_upload_outlined,
            isBusy: _submitting,
            expand: true,
            onPressed: _submitting ? null : () => unawaited(_submit()),
          ),
        ],
      ),
    );
  }
}
