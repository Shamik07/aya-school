import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

import '../../app/routes.dart';
import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';
import 'dms_inline_preview.dart';
import 'dms_scan_crop_dialog.dart';

/// Reusable contextual Document Management Vault (`S1.6`, `S1.11`).
///
/// Keep this constructor signature stable so academic, HR, finance, and ERP
/// views can embed `<EntityDocumentVault />` across modules.
class EntityDocumentVault extends StatefulWidget {
  const EntityDocumentVault({
    required this.authApi,
    required this.dmsApi,
    required this.filePicker,
    required this.fileDownloader,
    required this.entityType,
    required this.entityId,
    required this.entityLabel,
    this.defaultScope,
    this.diagnostics = const NoopDiagnostics(),
    this.compact = false,
    super.key,
  });

  final AuthApi authApi;
  final DmsApi dmsApi;
  final FilePickerAdapter filePicker;
  final FileDownloadAdapter fileDownloader;
  final String entityType;
  final int entityId;
  final String entityLabel;
  final DmsVisibilityScope? defaultScope;
  final Diagnostics diagnostics;
  final bool compact;

  @override
  State<EntityDocumentVault> createState() => _EntityDocumentVaultState();
}

class _EntityDocumentVaultState extends State<EntityDocumentVault> {
  List<DmsDocument> _documents = const <DmsDocument>[];
  List<DmsRequirement> _requirements = const <DmsRequirement>[];
  bool _loading = true;
  bool _submitting = false;
  String? _error;

  ActiveContext? get _activeContext =>
      widget.authApi.currentSession?.activeContext;

  bool get _canWrite => DmsRbacPolicy.canWriteDms(_activeContext);

  bool get _canSelfSubmit =>
      (_activeContext?.role.isStudentOrGuardian ?? false) &&
      _requirements.isNotEmpty;

  DmsVisibilityScope get _effectiveUploadScope {
    final ctx = _activeContext;
    if (widget.defaultScope != null &&
        DmsRbacPolicy.canAccessScope(ctx, widget.defaultScope!)) {
      return widget.defaultScope!;
    }
    return DmsRbacPolicy.defaultUploadScope(ctx);
  }

  List<DmsOfficialTemplate> get _contextualTemplates {
    final permitted = DmsRbacPolicy.permittedTemplates(_activeContext);
    if (permitted.isEmpty) return const <DmsOfficialTemplate>[];
    final normalizedType = widget.entityType.trim().toLowerCase();
    return permitted.where((tpl) {
      if (normalizedType == 'cash_flow') {
        return tpl == DmsOfficialTemplate.cashflowVoucher;
      }
      if (normalizedType == 'fee') {
        return tpl == DmsOfficialTemplate.feeReceipt ||
            tpl == DmsOfficialTemplate.tuitionTax80c ||
            tpl == DmsOfficialTemplate.noDuesCertificate;
      }
      if (normalizedType == 'staff') {
        return tpl.defaultEntityType == DmsEntityType.staff;
      }
      if (normalizedType == 'exam') {
        return tpl == DmsOfficialTemplate.hallTicket ||
            tpl == DmsOfficialTemplate.reportCard;
      }
      if (normalizedType == 'student' || normalizedType == 'enquiry') {
        return tpl.defaultEntityType == DmsEntityType.student;
      }
      return false;
    }).toList();
  }

  @override
  void initState() {
    super.initState();
    unawaited(_load());
  }

  @override
  void didUpdateWidget(covariant EntityDocumentVault oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.entityType != widget.entityType ||
        oldWidget.entityId != widget.entityId) {
      unawaited(_load());
    }
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final docs = await widget.dmsApi.listDocuments(
        entityType: widget.entityType,
        entityId: widget.entityId,
      );
      List<DmsRequirement> reqs = const <DmsRequirement>[];
      final targetRole = _requirementRoleForEntity(widget.entityType);
      if (targetRole != null) {
        try {
          reqs = await widget.dmsApi.listRequirements(targetRole: targetRole);
        } catch (error, stackTrace) {
          widget.diagnostics.recordError(
            DiagnosticEvent.dmsReadFailed,
            error,
            stackTrace,
          );
          if (!mounted) return;
          ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(content: Text('Could not download document.')),
          );
        }
      }
      if (!mounted) return;
      widget.diagnostics.record(DiagnosticEvent.dmsReadSucceeded);
      setState(() {
        _documents = docs;
        _requirements = reqs;
        _loading = false;
      });
    } catch (error, stackTrace) {
      widget.diagnostics.recordError(
        DiagnosticEvent.dmsReadFailed,
        error,
        stackTrace,
      );
      if (!mounted) return;
      setState(() {
        _error = 'Could not load attached vault documents.';
        _loading = false;
      });
    }
  }

  String? _requirementRoleForEntity(String rawType) {
    return switch (rawType.trim().toLowerCase()) {
      'student' => 'student',
      'staff' => 'staff',
      'school_bus' => 'school_bus',
      'cash_flow' => 'vendor',
      _ => null,
    };
  }

  Future<void> _openQuickUpload({int? requirementId}) async {
    final titleCtrl = TextEditingController();
    final expiresCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();
    PickedFileData? picked;
    var selectedReqId = requirementId;
    var scope = _effectiveUploadScope;
    final allowedScopes = DmsRbacPolicy.permittedVisibilityScopes(
      _activeContext,
    );
    if (allowedScopes.isNotEmpty && !allowedScopes.contains(scope)) {
      scope = allowedScopes.first;
    }
    String? fileError;

    final uploaded = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Attach Document • ${widget.entityLabel}',
      subtitle: '${widget.entityType} #${widget.entityId}',
      builder: (sheetCtx) {
        return _VaultControllersScope(
          controllers: [titleCtrl, expiresCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        OutlinedButton.icon(
                          onPressed: () async {
                            final file = await widget.filePicker.pickDocument();
                            if (file == null) return;
                            setSheetState(() {
                              picked = file;
                              fileError = null;
                              if (titleCtrl.text.trim().isEmpty) {
                                titleCtrl.text = file.filename.replaceFirst(
                                  RegExp(r'\.[^.]+$'),
                                  '',
                                );
                              }
                            });
                          },
                          icon: const Icon(Icons.attach_file),
                          label: Text(
                            picked == null
                                ? 'Select Scan / File'
                                : '${picked!.filename} (${picked!.bytes.length} B)',
                          ),
                        ),
                        if (picked != null &&
                            isCroppableScanFilename(picked!.filename))
                          OutlinedButton.icon(
                            onPressed: () async {
                              final cropped = await showDmsScanCropDialog(
                                context: ctx,
                                imageBytes: picked!.bytes,
                                filename: picked!.filename,
                              );
                              if (cropped == null) return;
                              setSheetState(() {
                                picked = PickedFileData(
                                  filename: picked!.filename,
                                  bytes: cropped,
                                );
                              });
                            },
                            icon: const Icon(Icons.crop, size: 18),
                            label: const Text('Crop Scan'),
                          ),
                      ],
                    ),
                    if (fileError != null) ...[
                      const SizedBox(height: 8),
                      Semantics(
                        container: true,
                        liveRegion: true,
                        child: Text(
                          fileError!,
                          style: Theme.of(ctx).textTheme.bodySmall?.copyWith(
                            color: Theme.of(ctx).colorScheme.error,
                          ),
                        ),
                      ),
                    ],
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Document Title',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Title is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Expiry Date (YYYY-MM-DD, optional)',
                      controller: expiresCtrl,
                    ),
                    if (_requirements.isNotEmpty) ...[
                      const SizedBox(height: 12),
                      DropdownMenu<int?>(
                        initialSelection: selectedReqId,
                        label: const Text('Checklist Requirement (optional)'),
                        dropdownMenuEntries: [
                          const DropdownMenuEntry<int?>(
                            value: null,
                            label: 'General attachment',
                          ),
                          for (final req in _requirements)
                            DropdownMenuEntry<int?>(
                              value: req.requirementId,
                              label: req.title,
                            ),
                        ],
                        onSelected:
                            (v) => setSheetState(() => selectedReqId = v),
                      ),
                    ],
                    if (_canWrite && allowedScopes.isNotEmpty) ...[
                      const SizedBox(height: 12),
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        children: [
                          for (final s in allowedScopes)
                            ChoiceChip(
                              label: Text(s.label),
                              selected: scope == s,
                              onSelected: (_) => setSheetState(() => scope = s),
                            ),
                        ],
                      ),
                    ],
                    const SizedBox(height: 16),
                    AppButton(
                      label: 'Attach to Vault',
                      icon: Icons.cloud_upload_outlined,
                      expand: true,
                      onPressed: () async {
                        if (picked == null) {
                          setSheetState(
                            () => fileError = 'Select a file to attach.',
                          );
                          return;
                        }
                        if (!formKey.currentState!.validate()) return;
                        try {
                          await widget.dmsApi.uploadDocument(
                            title: titleCtrl.text,
                            category: widget.entityType,
                            visibilityScope: scope,
                            entityType: widget.entityType,
                            entityId: widget.entityId,
                            requirementId: selectedReqId,
                            expiresAt:
                                expiresCtrl.text.trim().isEmpty
                                    ? null
                                    : expiresCtrl.text.trim(),
                            filename: picked!.filename,
                            bytes: picked!.bytes,
                          );
                          widget.diagnostics.record(
                            DiagnosticEvent.dmsWriteSucceeded,
                          );
                          if (sheetCtx.mounted) {
                            Navigator.of(sheetCtx).pop(true);
                          }
                        } catch (error, stackTrace) {
                          widget.diagnostics.recordError(
                            DiagnosticEvent.dmsWriteFailed,
                            error,
                            stackTrace,
                          );
                          setSheetState(
                            () =>
                                fileError = 'Upload failed. Check permissions.',
                          );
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

    if (uploaded == true && mounted) {
      await _load();
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Document attached to entity vault.')),
      );
    }
  }

  Future<void> _generateQuickTemplate(DmsOfficialTemplate tpl) async {
    if (_submitting) return;
    setState(() => _submitting = true);
    try {
      final targetEntityType =
          widget.entityType == 'cash_flow'
              ? 'cash_flow'
              : (widget.entityType == 'staff' ? 'staff' : 'student');
      final resolvedFallbackStudentId = _activeContext?.studentId;
      if (targetEntityType != widget.entityType &&
          resolvedFallbackStudentId == null) {
        if (!mounted) return;
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(
            content: Text(
              'Select a student record before generating this certificate.',
            ),
          ),
        );
        return;
      }
      final targetEntityId =
          targetEntityType == widget.entityType
              ? widget.entityId
              : resolvedFallbackStudentId!;

      final generated = await widget.dmsApi.generateOfficialRecord(
        templateType: tpl,
        targetEntityType: targetEntityType,
        targetEntityId: targetEntityId,
      );
      if (targetEntityType != widget.entityType) {
        await widget.dmsApi.addLink(
          generated.document.documentId,
          entityType: DmsEntityType.fromWire(widget.entityType),
          entityId: widget.entityId,
        );
      }
      widget.diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      await _load();
      if (!mounted) return;
      await showDmsInlinePreviewModal(
        context: context,
        document: generated.document,
        dmsApi: widget.dmsApi,
        fileDownloader: widget.fileDownloader,
        diagnostics: widget.diagnostics,
      );
    } catch (error, stackTrace) {
      widget.diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Could not generate official record.')),
      );
    } finally {
      if (mounted) setState(() => _submitting = false);
    }
  }

  Future<void> _download(DmsDocument doc) async {
    try {
      final result = await widget.dmsApi.downloadDocument(doc.documentId);
      await widget.fileDownloader.saveBytes(
        filename: result.filename,
        bytes: result.bytes,
        mimeType: result.mimeType,
      );
      if (!mounted) return;
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(SnackBar(content: Text('Downloaded ${result.filename}')));
    } catch (error, stackTrace) {
      widget.diagnostics.recordError(
        DiagnosticEvent.dmsReadFailed,
        error,
        stackTrace,
      );
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Could not download document.')),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final templates = _contextualTemplates;

    return Card(
      child: Padding(
        padding: EdgeInsets.all(widget.compact ? 12 : 16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          mainAxisSize: MainAxisSize.min,
          children: [
            Wrap(
              alignment: WrapAlignment.spaceBetween,
              crossAxisAlignment: WrapCrossAlignment.center,
              spacing: 8,
              runSpacing: 8,
              children: [
                Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Icon(
                      Icons.folder_shared_outlined,
                      size: 20,
                      color: scheme.primary,
                    ),
                    const SizedBox(width: 8),
                    Flexible(
                      child: Text(
                        'Document Vault • ${widget.entityLabel}',
                        style: theme.textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                    ),
                    const SizedBox(width: 8),
                    AppStatusBadge(label: '${_documents.length}'),
                  ],
                ),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    if (templates.isNotEmpty)
                      PopupMenuButton<DmsOfficialTemplate>(
                        tooltip: 'Generate official certificate or voucher',
                        enabled: !_submitting,
                        onSelected:
                            (tpl) => unawaited(_generateQuickTemplate(tpl)),
                        itemBuilder:
                            (_) => [
                              for (final tpl in templates)
                                PopupMenuItem<DmsOfficialTemplate>(
                                  value: tpl,
                                  child: Text('Generate ${tpl.shortLabel}'),
                                ),
                            ],
                        child: ExcludeFocus(
                          child: ExcludeSemantics(
                            child: IgnorePointer(
                              child: OutlinedButton.icon(
                                onPressed: () {},
                                icon: const Icon(
                                  Icons.picture_as_pdf_outlined,
                                  size: 16,
                                ),
                                label: const Text('Generate PDF'),
                              ),
                            ),
                          ),
                        ),
                      ),
                    if (_canWrite || _canSelfSubmit)
                      OutlinedButton.icon(
                        onPressed:
                            _submitting
                                ? null
                                : () => unawaited(_openQuickUpload()),
                        icon: const Icon(Icons.upload_file_outlined, size: 16),
                        label: const Text('Attach Scan'),
                      ),
                  ],
                ),
              ],
            ),
            if (_requirements.isNotEmpty) ...[
              const SizedBox(height: 12),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  for (final req in _requirements)
                    () {
                      final fulfilled = _documents.any(
                        (d) =>
                            d.requirementId == req.requirementId &&
                            d.verificationStatus !=
                                DmsVerificationStatus.rejected,
                      );
                      return ActionChip(
                        avatar: Icon(
                          fulfilled
                              ? Icons.check_circle_outline
                              : Icons.radio_button_unchecked,
                          size: 16,
                          color: fulfilled ? scheme.primary : scheme.error,
                        ),
                        label: Text(req.title),
                        onPressed:
                            (!fulfilled && (_canWrite || _canSelfSubmit))
                                ? () => unawaited(
                                  _openQuickUpload(
                                    requirementId: req.requirementId,
                                  ),
                                )
                                : null,
                      );
                    }(),
                ],
              ),
            ],
            const SizedBox(height: 12),
            if (_loading)
              const Padding(
                padding: EdgeInsets.symmetric(vertical: 8),
                child: AppSkeletonList(itemCount: 3),
              )
            else if (_error != null)
              Row(
                children: [
                  Expanded(
                    child: Semantics(
                      liveRegion: true,
                      child: Text(
                        _error!,
                        style: theme.textTheme.bodySmall?.copyWith(
                          color: scheme.error,
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(width: 8),
                  TextButton(
                    onPressed: () => unawaited(_load()),
                    child: const Text('Retry'),
                  ),
                ],
              )
            else if (_documents.isEmpty)
              Text(
                'No documents attached to ${widget.entityType} #${widget.entityId} yet.',
                style: theme.textTheme.bodySmall?.copyWith(
                  color: scheme.onSurfaceVariant,
                ),
              )
            else
              for (final doc in _documents) ...[
                AppFileTile(
                  title: doc.title,
                  subtitle: doc.description,
                  mimeType: doc.currentVersion?.mimeType,
                  versionLabel: 'v${doc.versionCount}',
                  sizeLabel: doc.currentVersion?.formattedSize,
                  badge:
                      doc.parsedExpiresAt != null
                          ? FittedBox(
                            fit: BoxFit.scaleDown,
                            alignment: Alignment.centerLeft,
                            child: AppExpiryBadge.fromExpiryDate(
                              expiryDate: doc.parsedExpiresAt!,
                            ),
                          )
                          : doc.verificationStatus !=
                              DmsVerificationStatus.notRequired
                          ? FittedBox(
                            fit: BoxFit.scaleDown,
                            alignment: Alignment.centerLeft,
                            child: AppStatusBadge(
                              label: doc.verificationStatus.label,
                              tone:
                                  doc.verificationStatus ==
                                          DmsVerificationStatus.verified
                                      ? AppStatusTone.primary
                                      : AppStatusTone.warning,
                            ),
                          )
                          : null,
                  actions: [
                    IconButton(
                      constraints: const BoxConstraints(
                        minWidth: 48,
                        minHeight: 48,
                      ),
                      iconSize: 20,
                      tooltip: 'Preview ${doc.title}',
                      onPressed:
                          () => unawaited(
                            showDmsInlinePreviewModal(
                              context: context,
                              document: doc,
                              dmsApi: widget.dmsApi,
                              fileDownloader: widget.fileDownloader,
                              diagnostics: widget.diagnostics,
                            ),
                          ),
                      icon: const Icon(Icons.visibility_outlined),
                    ),
                    IconButton(
                      constraints: const BoxConstraints(
                        minWidth: 48,
                        minHeight: 48,
                      ),
                      iconSize: 20,
                      tooltip: 'Download ${doc.title}',
                      onPressed: () => unawaited(_download(doc)),
                      icon: const Icon(Icons.download_outlined),
                    ),
                  ],
                  onTap:
                      () => unawaited(
                        Navigator.of(context).pushNamed(
                          AppRoutes.dmsDetail,
                          arguments: doc.documentId,
                        ),
                      ),
                ),
                const SizedBox(height: 8),
              ],
          ],
        ),
      ),
    );
  }
}

class _VaultControllersScope extends StatefulWidget {
  const _VaultControllersScope({
    required this.controllers,
    required this.child,
  });

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_VaultControllersScope> createState() => _VaultControllersScopeState();
}

class _VaultControllersScopeState extends State<_VaultControllersScope> {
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
