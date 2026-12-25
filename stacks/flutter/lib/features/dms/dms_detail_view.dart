import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';
import 'dms_detail_view_model.dart';
import 'dms_inline_preview.dart';

class DmsDetailView extends StatelessWidget {
  const DmsDetailView({
    required this.authApi,
    required this.dmsApi,
    required this.filePicker,
    required this.fileDownloader,
    required this.documentId,
    this.diagnostics = const NoopDiagnostics(),
    super.key,
  });

  final AuthApi authApi;
  final DmsApi dmsApi;
  final FilePickerAdapter filePicker;
  final FileDownloadAdapter fileDownloader;
  final int documentId;
  final Diagnostics diagnostics;

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<DmsDetailViewModel>.reactive(
      viewModelBuilder:
          () => DmsDetailViewModel(
            authApi,
            dmsApi,
            fileDownloader,
            diagnostics,
            documentId: documentId,
          ),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        final doc = model.document;
        return PopScope(
          canPop: false,
          onPopInvokedWithResult: (didPop, _) {
            if (!didPop) {
              Navigator.of(context).pop(model.didChange);
            }
          },
          child: AppPageScaffold(
            appBar: AppBar(
              title: Text(doc?.title ?? 'Document'),
              leading: BackButton(
                onPressed: () => Navigator.of(context).pop(model.didChange),
              ),
              actions: [
                if (doc != null)
                  IconButton(
                    tooltip: 'Download latest',
                    onPressed: () => unawaited(_download(context, model)),
                    icon: const Icon(Icons.download_outlined),
                  ),
                if (model.canWrite) ...[
                  IconButton(
                    tooltip: 'Edit metadata',
                    onPressed:
                        model.isMutating
                            ? null
                            : () => unawaited(_editMeta(context, model)),
                    icon: const Icon(Icons.edit_outlined),
                  ),
                  IconButton(
                    tooltip: 'Delete document',
                    onPressed:
                        model.isMutating
                            ? null
                            : () => unawaited(_deleteDoc(context, model)),
                    icon: const Icon(Icons.delete_outline),
                  ),
                ],
              ],
            ),
            onRefresh: model.load,
            body:
                model.isBusy && doc == null
                    ? const AppSkeletonList(label: 'Loading document details')
                    : model.errorMessage != null || doc == null
                    ? AppErrorState(
                      title: 'Document unavailable',
                      message:
                          model.errorMessage ?? 'Could not find this document.',
                      onRetry: model.load,
                    )
                    : _DetailContent(
                      doc: doc,
                      model: model,
                      onUploadVersion:
                          () => unawaited(_uploadVersion(context, model)),
                      onAddLink: () => unawaited(_addLink(context, model)),
                      onDownloadVersion:
                          (vId) => unawaited(
                            _download(context, model, versionId: vId),
                          ),
                      onRemoveLink:
                          (lId) => unawaited(_removeLink(context, model, lId)),
                      onVerify: () => unawaited(_verifyNow(context, model)),
                      onReject: () => unawaited(_rejectDialog(context, model)),
                    ),
          ),
        );
      },
    );
  }

  Future<void> _download(
    BuildContext context,
    DmsDetailViewModel model, {
    int? versionId,
  }) async {
    final msg = await model.download(versionId: versionId);
    if (!context.mounted) return;
    ScaffoldMessenger.of(context)
      ..clearSnackBars()
      ..showSnackBar(SnackBar(content: Text(msg ?? 'Download failed.')));
  }

  Future<void> _verifyNow(
    BuildContext context,
    DmsDetailViewModel model,
  ) async {
    final ok = await model.verify(status: DmsVerificationStatus.verified);
    if (!context.mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(ok ? 'Document verified.' : 'Could not verify document.'),
      ),
    );
  }

  Future<void> _rejectDialog(
    BuildContext context,
    DmsDetailViewModel model,
  ) async {
    final reasonCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();
    var sendReminder = true;

    final rejected = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Reject Document',
      builder: (sheetCtx) {
        return _DetailControllersScope(
          controllers: [reasonCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    AppTextField(
                      label: 'Rejection Reason',
                      controller: reasonCtrl,
                      maxLines: 3,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Rejection reason is required.'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    CheckboxListTile(
                      contentPadding: EdgeInsets.zero,
                      value: sendReminder,
                      onChanged:
                          (v) => setSheetState(() => sendReminder = v ?? false),
                      title: const Text(
                        'Send Missing-Document Reminder Notice',
                      ),
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      label: 'Confirm Rejection',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final ok = await model.verify(
                          status: DmsVerificationStatus.rejected,
                          rejectionReason: reasonCtrl.text,
                          sendReminderNotice: sendReminder,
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

    if (rejected == true && context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Document rejected with note.')),
      );
    }
  }

  Future<void> _uploadVersion(
    BuildContext context,
    DmsDetailViewModel model,
  ) async {
    final picked = await filePicker.pickDocument();
    if (picked == null || !context.mounted) return;
    final ok = await model.uploadNewVersion(
      filename: picked.filename,
      bytes: picked.bytes,
    );
    if (!context.mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(
          ok
              ? 'Uploaded ${picked.filename} as new version.'
              : (model.actionMessage ?? 'Could not upload new version.'),
        ),
      ),
    );
  }

  Future<void> _editMeta(BuildContext context, DmsDetailViewModel model) async {
    final doc = model.document;
    if (doc == null) return;
    final titleCtrl = TextEditingController(text: doc.title);
    final descCtrl = TextEditingController(text: doc.description ?? '');
    final expCtrl = TextEditingController(text: doc.expiresAt ?? '');
    final formKey = GlobalKey<FormState>();
    var category = doc.category;
    var scope = doc.visibilityScope;
    final allowedScopes = model.permittedVisibilityScopes;

    final saved = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Edit Document Metadata',
      builder: (sheetCtx) {
        return _DetailControllersScope(
          controllers: [titleCtrl, descCtrl, expCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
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
                              v == null || v.trim().isEmpty
                                  ? 'Title is required.'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Description',
                      controller: descCtrl,
                      maxLines: 3,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Compliance Expiry Date (YYYY-MM-DD, optional)',
                      controller: expCtrl,
                    ),
                    const SizedBox(height: 12),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        for (final c in const [
                          'general',
                          'circular',
                          'syllabus',
                          'policy',
                          'worksheet',
                          'admission',
                          'hr',
                          'finance',
                          'compliance',
                        ])
                          ChoiceChip(
                            label: Text(c),
                            selected: category == c,
                            onSelected:
                                (_) => setSheetState(() => category = c),
                          ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    if (allowedScopes.isEmpty)
                      Text(
                        'Visibility cannot be changed for your current role.',
                        style: Theme.of(ctx).textTheme.bodySmall?.copyWith(
                          color: Theme.of(ctx).colorScheme.onSurfaceVariant,
                        ),
                      )
                    else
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
                    const SizedBox(height: 16),
                    AppButton(
                      label: 'Save Changes',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final rawExp = expCtrl.text.trim();
                        final ok = await model.updateMeta(
                          title: titleCtrl.text,
                          description: descCtrl.text,
                          category: category,
                          visibilityScope: scope,
                          expiresAt: rawExp.isEmpty ? null : rawExp,
                          clearExpiresAt: rawExp.isEmpty,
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

    if (saved == true && context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Document metadata updated.')),
      );
    }
  }

  Future<void> _addLink(BuildContext context, DmsDetailViewModel model) async {
    final idCtrl = TextEditingController(text: '1');
    final formKey = GlobalKey<FormState>();
    var entityType = DmsEntityType.school;

    final added = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Link Document to Entity',
      builder: (sheetCtx) {
        return _DetailControllersScope(
          controllers: [idCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    DropdownMenu<DmsEntityType>(
                      initialSelection: entityType,
                      label: const Text('Entity Type'),
                      dropdownMenuEntries: [
                        for (final et in DmsEntityType.values)
                          DropdownMenuEntry(value: et, label: et.label),
                      ],
                      onSelected: (v) {
                        if (v != null) setSheetState(() => entityType = v);
                      },
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Entity ID',
                      controller: idCtrl,
                      keyboardType: TextInputType.number,
                      validator: (v) {
                        final parsed = int.tryParse(v?.trim() ?? '');
                        if (parsed == null || parsed <= 0) {
                          return 'Enter a positive ID.';
                        }
                        return null;
                      },
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      label: 'Attach Link',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final ok = await model.addLink(
                          entityType: entityType,
                          entityId: int.parse(idCtrl.text.trim()),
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

    if (added == true && context.mounted) {
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(const SnackBar(content: Text('Entity link attached.')));
    }
  }

  Future<void> _removeLink(
    BuildContext context,
    DmsDetailViewModel model,
    int linkId,
  ) async {
    final ok = await model.removeLink(linkId);
    if (!context.mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(ok ? 'Link removed.' : 'Could not remove link.')),
    );
  }

  Future<void> _deleteDoc(
    BuildContext context,
    DmsDetailViewModel model,
  ) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder:
          (dialogCtx) => AppConfirmationDialog(
            title: 'Delete Document',
            message:
                'This soft-deletes the document and removes it from lists.',
            cancelLabel: 'Cancel',
            confirmLabel: 'Delete',
            isDestructive: true,
            onCancel: () => Navigator.of(dialogCtx).pop(false),
            onConfirm: () => Navigator.of(dialogCtx).pop(true),
          ),
    );
    if (confirmed != true || !context.mounted) return;
    final ok = await model.deleteDocument();
    if (!context.mounted) return;
    if (ok) {
      Navigator.of(context).pop(true);
    } else {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(model.actionMessage ?? 'Could not delete document.'),
        ),
      );
    }
  }
}

class _DetailContent extends StatelessWidget {
  const _DetailContent({
    required this.doc,
    required this.model,
    required this.onUploadVersion,
    required this.onAddLink,
    required this.onDownloadVersion,
    required this.onRemoveLink,
    required this.onVerify,
    required this.onReject,
  });

  final DmsDocument doc;
  final DmsDetailViewModel model;
  final VoidCallback onUploadVersion;
  final VoidCallback onAddLink;
  final ValueChanged<int> onDownloadVersion;
  final ValueChanged<int> onRemoveLink;
  final VoidCallback onVerify;
  final VoidCallback onReject;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final staffDept = doc.visibilityScope.staffDepartment;
    final expDate = doc.parsedExpiresAt;

    return Column(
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
                  crossAxisAlignment: WrapCrossAlignment.center,
                  children: [
                    AppStatusBadge(
                      label: doc.category,
                      tone: AppStatusTone.primary,
                    ),
                    if (staffDept != null)
                      AppDepartmentPill(department: staffDept)
                    else
                      AppStatusBadge(label: doc.visibilityScope.label),
                    AppStatusBadge(label: 'v${doc.versionCount}'),
                    if (doc.verificationStatus !=
                        DmsVerificationStatus.notRequired)
                      AppStatusBadge(
                        label: doc.verificationStatus.label,
                        tone: switch (doc.verificationStatus) {
                          DmsVerificationStatus.verified =>
                            AppStatusTone.primary,
                          DmsVerificationStatus.pendingReview =>
                            AppStatusTone.warning,
                          DmsVerificationStatus.rejected => AppStatusTone.error,
                          DmsVerificationStatus.notRequired =>
                            AppStatusTone.neutral,
                        },
                      ),
                    if (expDate != null)
                      AppExpiryBadge.fromExpiryDate(expiryDate: expDate),
                  ],
                ),
                const SizedBox(height: 12),
                Text(doc.title, style: theme.textTheme.headlineSmall),
                if (doc.description != null && doc.description!.isNotEmpty) ...[
                  const SizedBox(height: 8),
                  Text(doc.description!, style: theme.textTheme.bodyMedium),
                ],
                if (doc.rejectionReason != null &&
                    doc.rejectionReason!.isNotEmpty) ...[
                  const SizedBox(height: 8),
                  Text(
                    'Rejection Note: ${doc.rejectionReason}',
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: scheme.error,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                ],
                if (doc.currentVersion != null) ...[
                  const SizedBox(height: 12),
                  Text(
                    'Current: ${doc.currentVersion!.originalFilename} • '
                    '${doc.currentVersion!.formattedSize} • '
                    'SHA-256 ${doc.currentVersion!.sha256Checksum.substring(0, doc.currentVersion!.sha256Checksum.length >= 12 ? 12 : doc.currentVersion!.sha256Checksum.length)}',
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                  ),
                ],
                if (model.canVerify &&
                    doc.verificationStatus !=
                        DmsVerificationStatus.verified) ...[
                  const SizedBox(height: 16),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      FilledButton.icon(
                        onPressed: model.isMutating ? null : onVerify,
                        icon: const Icon(Icons.verified_outlined, size: 18),
                        label: const Text('Verify Document'),
                      ),
                      OutlinedButton.icon(
                        onPressed: model.isMutating ? null : onReject,
                        icon: const Icon(Icons.cancel_outlined, size: 18),
                        label: const Text('Reject with Reason'),
                      ),
                    ],
                  ),
                ],
              ],
            ),
          ),
        ),
        const SizedBox(height: 20),
        const AppSectionHeader(title: 'Inline Preview'),
        const SizedBox(height: 8),
        DmsInlinePreview(
          document: doc,
          dmsApi: model.dmsApi,
          fileDownloader: model.fileDownloader,
          diagnostics: model.diagnostics,
          height: 360,
        ),
        const SizedBox(height: 20),
        AppSectionHeader(
          title: 'Version History (${doc.versions.length})',
          trailing:
              model.canWrite
                  ? OutlinedButton.icon(
                    onPressed: model.isMutating ? null : onUploadVersion,
                    icon: const Icon(Icons.upload_outlined, size: 18),
                    label: const Text('New Version'),
                  )
                  : null,
        ),
        const SizedBox(height: 8),
        for (final ver in doc.versions) ...[
          AppFileTile(
            title: ver.originalFilename,
            mimeType: ver.mimeType,
            versionLabel: 'v${ver.versionNumber}',
            sizeLabel: ver.formattedSize,
            dateLabel: ver.createdAt.split('T').first,
            badge: AppStatusBadge(
              label: ver.storageDriver.toUpperCase(),
              tone:
                  ver.versionId == doc.currentVersion?.versionId
                      ? AppStatusTone.primary
                      : AppStatusTone.neutral,
            ),
            actions: [
              IconButton(
                tooltip: 'Download v${ver.versionNumber}',
                onPressed: () => onDownloadVersion(ver.versionId),
                icon: const Icon(Icons.download_outlined),
              ),
            ],
          ),
          const SizedBox(height: 8),
        ],
        const SizedBox(height: 16),
        AppSectionHeader(
          title: 'Entity Links (${doc.entityLinks.length})',
          trailing:
              model.canWrite
                  ? OutlinedButton.icon(
                    onPressed: model.isMutating ? null : onAddLink,
                    icon: const Icon(Icons.link, size: 18),
                    label: const Text('Attach Link'),
                  )
                  : null,
        ),
        const SizedBox(height: 8),
        if (doc.entityLinks.isEmpty)
          Card(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Text(
                'No entity links attached.',
                style: theme.textTheme.bodyMedium?.copyWith(
                  color: scheme.onSurfaceVariant,
                ),
              ),
            ),
          )
        else
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              for (final link in doc.entityLinks)
                InputChip(
                  label: Text('${link.entityType.label} #${link.entityId}'),
                  onDeleted:
                      model.canWrite && !model.isMutating
                          ? () => onRemoveLink(link.linkId)
                          : null,
                ),
            ],
          ),
        const SizedBox(height: 20),
        AppSectionHeader(title: 'Audit Trail (${doc.auditLogs.length})'),
        const SizedBox(height: 8),
        for (final log in doc.auditLogs) ...[
          Card(
            child: ListTile(
              leading: const Icon(Icons.history),
              title: Text('${log.action} • ${log.actorRole}'),
              subtitle: Text(
                log.createdAt.isNotEmpty ? log.createdAt : 'Recorded',
              ),
            ),
          ),
          const SizedBox(height: 8),
        ],
      ],
    );
  }
}

class _DetailControllersScope extends StatefulWidget {
  const _DetailControllersScope({
    required this.controllers,
    required this.child,
  });

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_DetailControllersScope> createState() =>
      _DetailControllersScopeState();
}

class _DetailControllersScopeState extends State<_DetailControllersScope> {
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
