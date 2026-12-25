import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_models.dart';
import 'dms_inline_preview.dart';
import 'dms_view_model.dart';

/// Pillar 4 (`S1.9`) — Split-screen Checklists & Batch Verification Queue.
class DmsVerificationTab extends StatelessWidget {
  const DmsVerificationTab({required this.model, super.key});

  final DmsViewModel model;

  @override
  Widget build(BuildContext context) {
    final queue = model.verificationQueue;
    final pendingDocs = queue?.pendingDocuments ?? const <DmsDocument>[];
    final missingItems =
        queue?.missingRequirements ?? const <DmsMissingRequirementItem>[];
    final selected = model.selectedPendingDoc;

    return AppMasterDetailScaffold(
      masterWidth: 400,
      hasSelection: selected != null,
      detailTitle: selected?.title ?? 'Verify Dossier',
      onClearSelection: () => model.selectPendingDocument(null),
      emptyDetailTitle: 'Select a pending dossier to verify',
      emptyDetailMessage:
          'Choose a submitted scan from the queue to inspect inline and verify or reject with a reminder notice.',
      emptyDetailIcon: Icons.fact_check_outlined,
      master: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          AppSectionHeader(
            title: 'Pending Verification (${pendingDocs.length})',
            trailing:
                model.isBackOfficeOrAdminWriter
                    ? OutlinedButton.icon(
                      onPressed:
                          model.isSubmitting
                              ? null
                              : () =>
                                  unawaited(_openCreateRequirement(context)),
                      icon: const Icon(Icons.playlist_add_outlined, size: 18),
                      label: const Text('New Requirement'),
                    )
                    : null,
          ),
          const SizedBox(height: 8),
          if (pendingDocs.isEmpty)
            const Card(
              child: Padding(
                padding: EdgeInsets.all(16),
                child: Text('All submitted dossiers are verified.'),
              ),
            )
          else
            for (final doc in pendingDocs) ...[
              Card(
                color:
                    selected?.documentId == doc.documentId
                        ? Theme.of(context).colorScheme.secondaryContainer
                        : null,
                child: ListTile(
                  selected: selected?.documentId == doc.documentId,
                  leading: const Icon(Icons.pending_actions_outlined),
                  title: Text(doc.title),
                  subtitle: Text(
                    '${doc.ownerEntityType ?? 'entity'} #${doc.ownerEntityId ?? '-'} • ${doc.visibilityScope.label}',
                  ),
                  trailing: const AppStatusBadge(
                    label: 'Pending',
                    tone: AppStatusTone.warning,
                  ),
                  onTap: () => model.selectPendingDocument(doc),
                ),
              ),
              const SizedBox(height: 8),
            ],
          const SizedBox(height: 16),
          AppSectionHeader(
            title: 'Missing Mandatory Dossiers (${missingItems.length})',
          ),
          const SizedBox(height: 8),
          if (missingItems.isEmpty)
            const Card(
              child: Padding(
                padding: EdgeInsets.all(16),
                child: Text('No missing mandatory student checklists.'),
              ),
            )
          else
            for (final item in missingItems) ...[
              Card(
                child: ListTile(
                  leading: Icon(
                    Icons.assignment_late_outlined,
                    color: Theme.of(context).colorScheme.error,
                  ),
                  title: Text('${item.entityName} (#${item.entityId})'),
                  subtitle: Text(item.requirementTitle),
                  trailing:
                      item.departmentScope.staffDepartment != null
                          ? AppDepartmentPill(
                            department: item.departmentScope.staffDepartment!,
                            showIcon: false,
                          )
                          : AppStatusBadge(label: item.departmentScope.label),
                ),
              ),
              const SizedBox(height: 8),
            ],
          const SizedBox(height: 16),
          AppSectionHeader(
            title: 'Checklist Rules (${model.requirements.length})',
          ),
          const SizedBox(height: 8),
          for (final req in model.requirements) ...[
            Card(
              child: ListTile(
                title: Text(req.title),
                subtitle: Text(
                  'Role: ${req.targetRole} • '
                  '${req.isMandatory ? 'Mandatory' : 'Optional'}'
                  '${req.requiresPhysicalOriginal ? ' • Physical Original Required' : ''}'
                  '${req.requiresExpiry ? ' • Tracks Expiry' : ''}',
                ),
                trailing:
                    req.departmentScope.staffDepartment != null
                        ? AppDepartmentPill(
                          department: req.departmentScope.staffDepartment!,
                          showIcon: false,
                        )
                        : null,
              ),
            ),
            const SizedBox(height: 8),
          ],
        ],
      ),
      detail:
          selected == null
              ? null
              : _PendingVerificationDetailPane(
                key: ValueKey<int>(selected.documentId),
                document: selected,
                model: model,
              ),
    );
  }

  Future<void> _openCreateRequirement(BuildContext context) async {
    final titleCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();
    var targetRole = 'student';
    var scope =
        model.defaultUploadScope.isDepartmentScope
            ? model.defaultUploadScope
            : DmsVisibilityScope.admissionsOffice;
    final allowedDeptScopes = <DmsVisibilityScope>[
      for (final s in DmsVisibilityScope.departmentScopes)
        if (model.permittedVisibilityScopes.contains(s)) s,
    ];
    if (allowedDeptScopes.isNotEmpty && !allowedDeptScopes.contains(scope)) {
      scope = allowedDeptScopes.first;
    }
    var isMandatory = true;
    var requiresExpiry = false;
    var requiresOriginal = false;

    final created = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'New Checklist Requirement',
      builder: (sheetCtx) {
        return _SheetControllersOwner(
          controllers: [titleCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    AppTextField(
                      label: 'Requirement Title',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Enter requirement title'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        for (final r in const [
                          'student',
                          'staff',
                          'teacher',
                          'vendor',
                          'school_bus',
                        ])
                          ChoiceChip(
                            label: Text(r),
                            selected: targetRole == r,
                            onSelected:
                                (_) => setSheetState(() => targetRole = r),
                          ),
                      ],
                    ),
                    if (allowedDeptScopes.isNotEmpty) ...[
                      const SizedBox(height: 12),
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        children: [
                          for (final s in allowedDeptScopes)
                            ChoiceChip(
                              label: Text(s.label),
                              selected: scope == s,
                              onSelected: (_) => setSheetState(() => scope = s),
                            ),
                        ],
                      ),
                    ],
                    CheckboxListTile(
                      contentPadding: EdgeInsets.zero,
                      value: isMandatory,
                      onChanged:
                          (v) => setSheetState(() => isMandatory = v ?? true),
                      title: const Text('Mandatory checklist document'),
                    ),
                    CheckboxListTile(
                      contentPadding: EdgeInsets.zero,
                      value: requiresOriginal,
                      onChanged:
                          (v) => setSheetState(
                            () => requiresOriginal = v ?? false,
                          ),
                      title: const Text('Requires physical original in vault'),
                    ),
                    CheckboxListTile(
                      contentPadding: EdgeInsets.zero,
                      value: requiresExpiry,
                      onChanged:
                          (v) =>
                              setSheetState(() => requiresExpiry = v ?? false),
                      title: const Text('Track compliance expiry date'),
                    ),
                    const SizedBox(height: 12),
                    AppButton(
                      label: 'Save Requirement',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final ok = await model.createRequirement(
                          targetRole: targetRole,
                          title: titleCtrl.text,
                          category: 'compliance',
                          departmentScope: scope,
                          isMandatory: isMandatory,
                          requiresExpiry: requiresExpiry,
                          requiresPhysicalOriginal: requiresOriginal,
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

    if (created == true && context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Checklist requirement added.')),
      );
    }
  }
}

class _PendingVerificationDetailPane extends StatefulWidget {
  const _PendingVerificationDetailPane({
    super.key,
    required this.document,
    required this.model,
  });

  final DmsDocument document;
  final DmsViewModel model;

  @override
  State<_PendingVerificationDetailPane> createState() =>
      _PendingVerificationDetailPaneState();
}

class _PendingVerificationDetailPaneState
    extends State<_PendingVerificationDetailPane> {
  final _reasonCtrl = TextEditingController();
  bool _sendReminder = true;
  bool _previewReady = false;
  bool _downloadedForReview = false;
  String? _reasonError;

  @override
  void dispose() {
    _reasonCtrl.dispose();
    super.dispose();
  }

  Future<void> _verify() async {
    final outcome = await widget.model.verifyPendingDocument(
      widget.document.documentId,
      status: DmsVerificationStatus.verified,
      sendReminderNotice: _sendReminder,
    );
    if (!mounted || outcome == null) return;
    ScaffoldMessenger.of(
      context,
    ).showSnackBar(const SnackBar(content: Text('Dossier verified.')));
  }

  Future<void> _reject() async {
    final reason = _reasonCtrl.text.trim();
    if (reason.isEmpty) {
      setState(() => _reasonError = 'Enter rejection reason for follow-up.');
      return;
    }
    setState(() => _reasonError = null);
    final outcome = await widget.model.verifyPendingDocument(
      widget.document.documentId,
      status: DmsVerificationStatus.rejected,
      rejectionReason: reason,
      sendReminderNotice: _sendReminder,
    );
    if (!mounted || outcome == null) return;
    _reasonCtrl.clear();
    final msg =
        outcome.reminderNoticeId != null
            ? 'Rejected & reminder notice #${outcome.reminderNoticeId} dispatched.'
            : 'Dossier rejected with note.';
    ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(msg)));
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final doc = widget.document;
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Card(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(doc.title, style: theme.textTheme.titleLarge),
                  if (doc.description != null &&
                      doc.description!.isNotEmpty) ...[
                    const SizedBox(height: 4),
                    Text(doc.description!),
                  ],
                  const SizedBox(height: 12),
                  if (widget.model.isBackOfficeOrAdminWriter) ...[
                    AppTextField(
                      label: 'Rejection / Follow-Up Note (required to reject)',
                      controller: _reasonCtrl,
                    ),
                    if (_reasonError != null) ...[
                      const SizedBox(height: 6),
                      Semantics(
                        container: true,
                        liveRegion: true,
                        child: Text(
                          _reasonError!,
                          style: theme.textTheme.bodySmall?.copyWith(
                            color: theme.colorScheme.error,
                          ),
                        ),
                      ),
                    ],
                    const SizedBox(height: 8),
                    CheckboxListTile(
                      contentPadding: EdgeInsets.zero,
                      value: _sendReminder,
                      onChanged:
                          (v) => setState(() => _sendReminder = v ?? false),
                      title: const Text(
                        'Send Missing-Document Reminder Notice',
                      ),
                    ),
                    const SizedBox(height: 8),
                    Wrap(
                      spacing: 12,
                      runSpacing: 8,
                      children: [
                        AppButton(
                          label: 'Verify Dossier',
                          icon: Icons.verified_outlined,
                          isBusy: widget.model.isSubmitting,
                          onPressed:
                              (!_previewReady && !_downloadedForReview) ||
                                      widget.model.isSubmitting
                                  ? null
                                  : () => unawaited(_verify()),
                        ),
                        if (!_previewReady && !_downloadedForReview)
                          OutlinedButton.icon(
                            onPressed:
                                widget.model.isSubmitting
                                    ? null
                                    : () async {
                                      final msg = await widget.model
                                          .downloadDocument(doc);
                                      if (!mounted) return;
                                      if (msg != null) {
                                        setState(
                                          () => _downloadedForReview = true,
                                        );
                                      }
                                      if (!context.mounted) return;
                                      ScaffoldMessenger.of(
                                        context,
                                      ).showSnackBar(
                                        SnackBar(
                                          content: Text(
                                            msg ??
                                                'Could not download document for inspection.',
                                          ),
                                        ),
                                      );
                                    },
                            icon: const Icon(Icons.download_outlined, size: 18),
                            label: const Text('Download to Inspect'),
                          ),
                        OutlinedButton.icon(
                          onPressed:
                              widget.model.isSubmitting
                                  ? null
                                  : () => unawaited(_reject()),
                          icon: const Icon(Icons.cancel_outlined, size: 18),
                          label: const Text('Reject Dossier'),
                        ),
                      ],
                    ),
                    if (!_previewReady && !_downloadedForReview) ...[
                      const SizedBox(height: 8),
                      Semantics(
                        container: true,
                        liveRegion: true,
                        child: Text(
                          'Preview or download the document before verifying.',
                          style: theme.textTheme.bodySmall?.copyWith(
                            color: theme.colorScheme.onSurfaceVariant,
                          ),
                        ),
                      ),
                    ],
                  ],
                ],
              ),
            ),
          ),
          const SizedBox(height: 16),
          DmsInlinePreview(
            document: doc,
            dmsApi: widget.model.dmsApi,
            fileDownloader: widget.model.fileDownloader,
            diagnostics: widget.model.diagnostics,
            height: 360,
            onPreviewStateChanged: (ready) {
              if (!mounted || _previewReady == ready) return;
              WidgetsBinding.instance.addPostFrameCallback((_) {
                if (mounted && _previewReady != ready) {
                  setState(() => _previewReady = ready);
                }
              });
            },
          ),
        ],
      ),
    );
  }
}

/// Pillar 4 (`S1.9`) — Physical Original Custody Register (`dms_physical_custody`).
class DmsCustodyTab extends StatelessWidget {
  const DmsCustodyTab({required this.model, super.key});

  final DmsViewModel model;

  @override
  Widget build(BuildContext context) {
    final heldCount =
        model.custodyRecords
            .where((r) => r.custodyStatus == DmsCustodyStatus.heldInVault)
            .length;

    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          AppComplianceBanner(
            title: 'Physical Original Custody Vault',
            message:
                '$heldCount physical original document(s) currently stored in fireproof school office racks.',
            urgency: AppExpiryUrgency.valid,
            custodyLabel: '$heldCount Held in Vault',
            trailingAction:
                model.isBackOfficeOrAdminWriter
                    ? AppButton(
                      label: 'Log Original Intake',
                      icon: Icons.inventory_2_outlined,
                      onPressed: () => unawaited(_openIntakeSheet(context)),
                    )
                    : null,
          ),
          const SizedBox(height: 12),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              ChoiceChip(
                label: const Text('All Custody Records'),
                selected: model.custodyFilter == null,
                onSelected: (_) => unawaited(model.setCustodyFilter(null)),
              ),
              ChoiceChip(
                label: const Text('Held in Vault'),
                selected: model.custodyFilter == DmsCustodyStatus.heldInVault,
                onSelected:
                    (_) => unawaited(
                      model.setCustodyFilter(DmsCustodyStatus.heldInVault),
                    ),
              ),
              ChoiceChip(
                label: const Text('Returned'),
                selected: model.custodyFilter == DmsCustodyStatus.returned,
                onSelected:
                    (_) => unawaited(
                      model.setCustodyFilter(DmsCustodyStatus.returned),
                    ),
              ),
            ],
          ),
          const SizedBox(height: 16),
          if (model.custodyRecords.isEmpty)
            const AppEmptyState(
              title: 'No physical custody records',
              message:
                  'Track original Transfer Certificates, marksheets, and deeds stored in school racks.',
              icon: Icons.inventory_2_outlined,
            )
          else
            for (final rec in model.custodyRecords) ...[
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        crossAxisAlignment: WrapCrossAlignment.center,
                        children: [
                          AppStatusBadge(
                            label: rec.vaultRackCode,
                            tone: AppStatusTone.primary,
                          ),
                          AppStatusBadge(
                            label: rec.custodyStatus.label,
                            tone:
                                rec.custodyStatus ==
                                        DmsCustodyStatus.heldInVault
                                    ? AppStatusTone.warning
                                    : AppStatusTone.neutral,
                          ),
                          Text(
                            '${rec.ownerEntityType} #${rec.ownerEntityId}',
                            style: Theme.of(context).textTheme.labelMedium,
                          ),
                        ],
                      ),
                      const SizedBox(height: 8),
                      Text(
                        rec.itemTitle,
                        style: Theme.of(context).textTheme.titleMedium,
                      ),
                      if (rec.notes != null && rec.notes!.isNotEmpty) ...[
                        const SizedBox(height: 4),
                        Text(rec.notes!),
                      ],
                      if (rec.returnedToName != null &&
                          rec.returnedToName!.isNotEmpty) ...[
                        const SizedBox(height: 6),
                        Text(
                          'Returned to: ${rec.returnedToName}',
                          style: Theme.of(context).textTheme.bodySmall,
                        ),
                      ],
                      if (model.isBackOfficeOrAdminWriter &&
                          rec.custodyStatus ==
                              DmsCustodyStatus.heldInVault) ...[
                        const SizedBox(height: 12),
                        OutlinedButton.icon(
                          onPressed:
                              () => unawaited(_openReturnSheet(context, rec)),
                          icon: const Icon(
                            Icons.assignment_return_outlined,
                            size: 18,
                          ),
                          label: const Text('Mark Returned'),
                        ),
                      ],
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 8),
            ],
        ],
      ),
    );
  }

  Future<void> _openIntakeSheet(BuildContext context) async {
    final titleCtrl = TextEditingController();
    final rackCtrl = TextEditingController(text: 'ADM-R2-B4');
    final entityIdCtrl = TextEditingController();
    final notesCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();
    var entityType = 'student';

    final ok = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Log Physical Original Intake',
      builder: (sheetCtx) {
        return _SheetControllersOwner(
          controllers: [titleCtrl, rackCtrl, entityIdCtrl, notesCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    AppTextField(
                      label: 'Physical Original Title',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Enter item title'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Vault / Rack Code',
                      controller: rackCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Enter rack code (e.g. ADM-R2-B4)'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    Wrap(
                      spacing: 8,
                      children: [
                        for (final t in const [
                          'student',
                          'staff',
                          'school_bus',
                        ])
                          ChoiceChip(
                            label: Text(t),
                            selected: entityType == t,
                            onSelected:
                                (_) => setSheetState(() => entityType = t),
                          ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Owner Entity ID',
                      controller: entityIdCtrl,
                      keyboardType: TextInputType.number,
                      validator:
                          (v) =>
                              (int.tryParse(v?.trim() ?? '') ?? 0) <= 0
                                  ? 'Positive ID required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Notes (optional)',
                      controller: notesCtrl,
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      label: 'Save Custody Intake',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final saved = await model.createCustodyRecord(
                          ownerEntityType: entityType,
                          ownerEntityId: int.parse(entityIdCtrl.text.trim()),
                          itemTitle: titleCtrl.text,
                          vaultRackCode: rackCtrl.text,
                          notes: notesCtrl.text,
                        );
                        if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(saved);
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

    if (ok == true && context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Physical original logged into vault.')),
      );
    }
  }

  Future<void> _openReturnSheet(
    BuildContext context,
    DmsCustodyRecord record,
  ) async {
    final recipientCtrl = TextEditingController();
    final notesCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();

    final ok = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Return Physical Original',
      subtitle: '${record.itemTitle} (${record.vaultRackCode})',
      builder: (sheetCtx) {
        return _SheetControllersOwner(
          controllers: [recipientCtrl, notesCtrl],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AppTextField(
                  label: 'Returned To (Guardian / Staff Full Name)',
                  controller: recipientCtrl,
                  validator:
                      (v) =>
                          v == null || v.trim().isEmpty
                              ? 'Recipient name is required'
                              : null,
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Handover Notes (optional)',
                  controller: notesCtrl,
                ),
                const SizedBox(height: 16),
                AppButton(
                  label: 'Confirm Return Handover',
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final saved = await model.markCustodyReturned(
                      custodyId: record.custodyId,
                      returnedToName: recipientCtrl.text,
                      notes: notesCtrl.text,
                    );
                    if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(saved);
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
        const SnackBar(
          content: Text('Physical original marked returned to recipient.'),
        ),
      );
    }
  }
}

/// Pillar 5 (`S1.9`) — Statutory Inward / Outward "Dak" Dispatch Register.
class DmsDispatchTab extends StatelessWidget {
  const DmsDispatchTab({required this.model, super.key});

  final DmsViewModel model;

  @override
  Widget build(BuildContext context) {
    final entries = model.filteredDispatches;

    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          AppSectionHeader(
            title: 'School Office Dak Dispatch Book (${entries.length})',
            trailing:
                model.isBackOfficeOrAdminWriter
                    ? AppButton(
                      label: 'Log Dak Entry',
                      icon: Icons.mark_email_read_outlined,
                      onPressed: () => unawaited(_openCreateDispatch(context)),
                    )
                    : null,
          ),
          const SizedBox(height: 12),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              ChoiceChip(
                label: const Text('All Directions'),
                selected: model.dispatchDirectionFilter == null,
                onSelected: (_) => unawaited(model.setDispatchDirection(null)),
              ),
              ChoiceChip(
                label: const Text('Inward (IN)'),
                selected:
                    model.dispatchDirectionFilter ==
                    DmsDispatchDirection.inward,
                onSelected:
                    (_) => unawaited(
                      model.setDispatchDirection(DmsDispatchDirection.inward),
                    ),
              ),
              ChoiceChip(
                label: const Text('Outward (OUT)'),
                selected:
                    model.dispatchDirectionFilter ==
                    DmsDispatchDirection.outward,
                onSelected:
                    (_) => unawaited(
                      model.setDispatchDirection(DmsDispatchDirection.outward),
                    ),
              ),
              for (final cat in const [
                ('board_circular', 'Board Circular'),
                ('education_dept', 'Education Dept'),
                ('certificate_issued', 'Certificate Issued'),
                ('vendor', 'Vendor'),
              ])
                FilterChip(
                  label: Text(cat.$2),
                  selected: model.dispatchCategoryFilter == cat.$1,
                  onSelected:
                      (_) => model.setDispatchCategory(
                        model.dispatchCategoryFilter == cat.$1 ? null : cat.$1,
                      ),
                ),
            ],
          ),
          const SizedBox(height: 16),
          if (entries.isEmpty)
            const AppEmptyState(
              title: 'No Dak dispatch entries',
              message:
                  'Sequential AYA/2026-27/IN/xxxx and OUT/xxxx register records appear here.',
              icon: Icons.mail_outline,
            )
          else
            for (final entry in entries) ...[
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        crossAxisAlignment: WrapCrossAlignment.center,
                        children: [
                          AppStatusBadge(
                            label: entry.serialCode,
                            tone: AppStatusTone.primary,
                          ),
                          AppStatusBadge(
                            label: entry.direction.label,
                            tone:
                                entry.direction == DmsDispatchDirection.inward
                                    ? AppStatusTone.warning
                                    : AppStatusTone.neutral,
                          ),
                          AppStatusBadge(label: entry.status.label),
                          AppStatusBadge(label: entry.category),
                        ],
                      ),
                      const SizedBox(height: 8),
                      Text(
                        entry.subject,
                        style: Theme.of(context).textTheme.titleMedium,
                      ),
                      const SizedBox(height: 4),
                      Text(
                        '${entry.direction == DmsDispatchDirection.inward ? 'From' : 'To'}: ${entry.counterpartyName}'
                        '${entry.counterpartyRef != null ? ' • Ref: ${entry.counterpartyRef}' : ''}'
                        '${entry.dueDate != null ? ' • Due: ${entry.dueDate}' : ''}',
                      ),
                      const SizedBox(height: 12),
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        children: [
                          if (entry.documentId != null)
                            OutlinedButton.icon(
                              onPressed:
                                  () => unawaited(
                                    _previewLinkedDoc(
                                      context,
                                      entry.documentId!,
                                    ),
                                  ),
                              icon: const Icon(
                                Icons.visibility_outlined,
                                size: 18,
                              ),
                              label: const Text('Preview Linked Scan'),
                            ),
                          if (model.isBackOfficeOrAdminWriter)
                            for (final next in DmsDispatchStatus.values)
                              if (next != entry.status)
                                ActionChip(
                                  label: Text('Mark ${next.label}'),
                                  onPressed:
                                      () => unawaited(
                                        model.updateDispatchStatus(
                                          entry.dispatchId,
                                          next,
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
      ),
    );
  }

  Future<void> _previewLinkedDoc(BuildContext context, int documentId) async {
    try {
      final doc = await model.dmsApi.getDocument(documentId);
      if (!context.mounted) return;
      await showDmsInlinePreviewModal(
        context: context,
        document: doc,
        dmsApi: model.dmsApi,
        fileDownloader: model.fileDownloader,
        diagnostics: model.diagnostics,
      );
    } catch (error, stackTrace) {
      model.diagnostics.recordError(
        DiagnosticEvent.dmsReadFailed,
        error,
        stackTrace,
      );
      if (!context.mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Could not open linked document.')),
      );
    }
  }

  Future<void> _openCreateDispatch(BuildContext context) async {
    final subjectCtrl = TextEditingController();
    final partyCtrl = TextEditingController();
    final refCtrl = TextEditingController();
    final dueCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();
    var direction = DmsDispatchDirection.inward;
    var category = 'board_circular';
    int? linkedDocId;

    final created = await AppAdaptiveSheet.show<DmsDispatchEntry?>(
      context: context,
      title: 'Log Inward / Outward Dak Entry',
      builder: (sheetCtx) {
        return _SheetControllersOwner(
          controllers: [subjectCtrl, partyCtrl, refCtrl, dueCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    SegmentedButton<DmsDispatchDirection>(
                      segments: const [
                        ButtonSegment(
                          value: DmsDispatchDirection.inward,
                          label: Text('Inward (IN)'),
                        ),
                        ButtonSegment(
                          value: DmsDispatchDirection.outward,
                          label: Text('Outward (OUT)'),
                        ),
                      ],
                      selected: {direction},
                      onSelectionChanged:
                          (s) => setSheetState(() => direction = s.first),
                    ),
                    const SizedBox(height: 12),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        for (final c in const [
                          'board_circular',
                          'education_dept',
                          'certificate_issued',
                          'vendor',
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
                    AppTextField(
                      label: 'Subject / Circular Heading',
                      controller: subjectCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Subject is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label:
                          direction == DmsDispatchDirection.inward
                              ? 'Sender / Authority Name'
                              : 'Recipient Name',
                      controller: partyCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Counterparty name is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'External Ref / Letter No. (optional)',
                      controller: refCtrl,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Action Due Date (YYYY-MM-DD, optional)',
                      controller: dueCtrl,
                    ),
                    if (model.documents.isNotEmpty) ...[
                      const SizedBox(height: 12),
                      DropdownMenu<int?>(
                        initialSelection: linkedDocId,
                        label: const Text('Attach DMS Scan (optional)'),
                        dropdownMenuEntries: [
                          const DropdownMenuEntry<int?>(
                            value: null,
                            label: 'No linked scan',
                          ),
                          for (final doc in model.documents.where(
                            (d) => !d.isLegacy,
                          ))
                            DropdownMenuEntry<int?>(
                              value: doc.documentId,
                              label: doc.title,
                            ),
                        ],
                        onSelected: (v) => setSheetState(() => linkedDocId = v),
                      ),
                    ],
                    const SizedBox(height: 16),
                    AppButton(
                      label: 'Assign Serial & Log Entry',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final entry = await model.createDispatchEntry(
                          direction: direction,
                          category: category,
                          subject: subjectCtrl.text,
                          counterpartyName: partyCtrl.text,
                          counterpartyRef: refCtrl.text,
                          documentId: linkedDocId,
                          dueDate: dueCtrl.text,
                        );
                        if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(entry);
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

    if (created != null && context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Logged Dak serial ${created.serialCode}.')),
      );
    }
  }
}

/// Pillar 6 (`S1.10`) — 1-Click Official School Certificate, HR Letter & Finance Voucher Studio.
class DmsGeneratorStudioTab extends StatefulWidget {
  const DmsGeneratorStudioTab({required this.model, super.key});

  final DmsViewModel model;

  @override
  State<DmsGeneratorStudioTab> createState() => _DmsGeneratorStudioTabState();
}

class _DmsGeneratorStudioTabState extends State<DmsGeneratorStudioTab> {
  final _entityIdCtrl = TextEditingController();
  final _yearCtrl = TextEditingController(text: '2026-27');
  final _notesCtrl = TextEditingController();
  final _tokenVerifyCtrl = TextEditingController();

  DmsOfficialTemplate? _selectedTemplate;

  @override
  void dispose() {
    _entityIdCtrl.dispose();
    _yearCtrl.dispose();
    _notesCtrl.dispose();
    _tokenVerifyCtrl.dispose();
    super.dispose();
  }

  void _selectTemplate(DmsOfficialTemplate tpl) {
    setState(() {
      _selectedTemplate = tpl;
      if (tpl.defaultEntityType == DmsEntityType.student) {
        _entityIdCtrl.text = '1001';
      } else if (tpl.defaultEntityType == DmsEntityType.staff) {
        _entityIdCtrl.text = '104';
      } else if (tpl.defaultEntityType == DmsEntityType.cashFlow) {
        _entityIdCtrl.text = '1';
      }
    });
  }

  Future<void> _generate() async {
    final templates = widget.model.permittedTemplates;
    final tpl = _selectedTemplate ?? templates.firstOrNull;
    if (tpl == null) return;
    final targetId = int.tryParse(_entityIdCtrl.text.trim()) ?? 0;
    if (targetId <= 0) return;

    final result = await widget.model.generateOfficialRecord(
      templateType: tpl,
      targetEntityId: targetId,
      academicYear: _yearCtrl.text.trim().isEmpty ? '2026-27' : _yearCtrl.text,
      notes: _notesCtrl.text,
    );
    if (!mounted || result == null) return;
    _tokenVerifyCtrl.text = result.generatedRecord.verificationToken;
    ScaffoldMessenger.of(context)
      ..clearSnackBars()
      ..showSnackBar(
        SnackBar(
          content: Text(
            'Generated ${result.generatedRecord.copyLabel} (${result.generatedRecord.serialCode})',
          ),
        ),
      );
  }

  Future<void> _verifyToken() async {
    final tok = _tokenVerifyCtrl.text.trim();
    if (tok.isEmpty) return;
    await widget.model.verifyQrToken(tok);
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final templates = widget.model.permittedTemplates;
    final activeTpl = _selectedTemplate ?? templates.firstOrNull;
    final generated = widget.model.lastGeneratedResult;
    final verified = widget.model.lastVerifiedTokenResult;

    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          if (widget.model.isBackOfficeOrAdminWriter &&
              templates.isNotEmpty) ...[
            const AppSectionHeader(
              title: '1-Click Official Certificate, HR Letter & Voucher Studio',
            ),
            const SizedBox(height: 8),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                for (final tpl in templates)
                  ChoiceChip(
                    label: Text(tpl.shortLabel),
                    selected: activeTpl == tpl,
                    onSelected: (_) => _selectTemplate(tpl),
                  ),
              ],
            ),
            if (activeTpl != null) ...[
              const SizedBox(height: 16),
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        crossAxisAlignment: WrapCrossAlignment.center,
                        children: [
                          Text(
                            activeTpl.title,
                            style: theme.textTheme.titleMedium?.copyWith(
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                          if (activeTpl.departmentScope.staffDepartment != null)
                            AppDepartmentPill(
                              department:
                                  activeTpl.departmentScope.staffDepartment!,
                            ),
                        ],
                      ),
                      if (activeTpl ==
                          DmsOfficialTemplate.transferCertificate) ...[
                        const SizedBox(height: 8),
                        Text(
                          'Transfer Certificates track statutory issuance count automatically: 1st issue stamps ORIGINAL; subsequent issues stamp DUPLICATE COPY #N.',
                          style: theme.textTheme.bodySmall?.copyWith(
                            color: theme.colorScheme.onSurfaceVariant,
                          ),
                        ),
                      ] else if (activeTpl ==
                          DmsOfficialTemplate.nepHolisticProgressCard) ...[
                        const SizedBox(height: 8),
                        Text(
                          'Combines APAAR ID, attendance, exam scores, 360° evaluations, and club participation into one CBSE/State Board Holistic Progress Card PDF.',
                          style: theme.textTheme.bodySmall?.copyWith(
                            color: theme.colorScheme.onSurfaceVariant,
                          ),
                        ),
                      ],
                      const SizedBox(height: 12),
                      Row(
                        children: [
                          Expanded(
                            child: _TargetEntityPickerField(
                              entityType: activeTpl.defaultEntityType,
                              controller: _entityIdCtrl,
                            ),
                          ),
                          const SizedBox(width: 12),
                          Expanded(
                            child: AppTextField(
                              label: 'Academic Year',
                              controller: _yearCtrl,
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 12),
                      AppTextField(
                        label: 'Remarks / Citation Notes (optional)',
                        controller: _notesCtrl,
                      ),
                      const SizedBox(height: 16),
                      AppButton(
                        label: 'Generate Official PDF',
                        icon: Icons.picture_as_pdf_outlined,
                        isBusy: widget.model.isSubmitting,
                        onPressed:
                            widget.model.isSubmitting
                                ? null
                                : () => unawaited(_generate()),
                      ),
                    ],
                  ),
                ),
              ),
            ],
          ],
          if (generated != null) ...[
            const SizedBox(height: 20),
            Card(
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
                          label: generated.generatedRecord.copyLabel,
                          tone:
                              generated.generatedRecord.isDuplicateCopy
                                  ? AppStatusTone.warning
                                  : AppStatusTone.primary,
                        ),
                        AppStatusBadge(
                          label: generated.generatedRecord.serialCode,
                        ),
                        AppStatusBadge(
                          label: 'Dak ${generated.dispatch.serialCode}',
                        ),
                      ],
                    ),
                    const SizedBox(height: 8),
                    Text(
                      generated.document.title,
                      style: theme.textTheme.titleMedium,
                    ),
                    const SizedBox(height: 4),
                    SelectableText(
                      'QR Verification Token: ${generated.generatedRecord.verificationToken}',
                      style: theme.textTheme.bodySmall,
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 12),
            DmsInlinePreview(
              document: generated.document,
              dmsApi: widget.model.dmsApi,
              fileDownloader: widget.model.fileDownloader,
              diagnostics: widget.model.diagnostics,
              height: 340,
            ),
          ],
          const SizedBox(height: 20),
          const AppSectionHeader(title: 'Public QR Certificate Verifier'),
          const SizedBox(height: 8),
          Card(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Row(
                    children: [
                      Expanded(
                        child: AppTextField(
                          label: '32-char QR Verification Token',
                          controller: _tokenVerifyCtrl,
                        ),
                      ),
                      const SizedBox(width: 12),
                      AppButton(
                        label: 'Verify Token',
                        icon: Icons.qr_code_scanner_outlined,
                        onPressed:
                            widget.model.isSubmitting
                                ? null
                                : () => unawaited(_verifyToken()),
                      ),
                    ],
                  ),
                  if (verified != null) ...[
                    const SizedBox(height: 12),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        AppStatusBadge(
                          label:
                              verified.valid ? 'Authentic Record' : 'Revoked',
                          tone:
                              verified.valid
                                  ? AppStatusTone.primary
                                  : AppStatusTone.error,
                        ),
                        AppStatusBadge(
                          label: verified.copyLabel,
                          tone:
                              verified.isDuplicateCopy
                                  ? AppStatusTone.warning
                                  : AppStatusTone.primary,
                        ),
                        Text(
                          '${verified.schoolName} • ${verified.templateTitle} • ${verified.serialCode}',
                          style: theme.textTheme.bodyMedium,
                        ),
                      ],
                    ),
                  ],
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}

/// Pillar 7 (`S1.11`) — Back-Office Compliance & Expiry Radar.
class DmsComplianceRadarTab extends StatelessWidget {
  const DmsComplianceRadarTab({required this.model, super.key});

  final DmsViewModel model;

  @override
  Widget build(BuildContext context) {
    final radar = model.expiringRadar;
    final docs = model.filteredRadarDocuments;
    final bannerUrgency =
        (radar?.expiredCount ?? 0) > 0
            ? AppExpiryUrgency.expired
            : (radar?.critical7dCount ?? 0) > 0
            ? AppExpiryUrgency.critical
            : (radar?.warning14dCount ?? 0) > 0
            ? AppExpiryUrgency.warning
            : (radar?.upcoming30dCount ?? 0) > 0
            ? AppExpiryUrgency.upcoming
            : AppExpiryUrgency.valid;

    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          AppComplianceBanner(
            title: 'Campus, Fleet & HR Compliance Expiry Radar (30-Day Window)',
            message:
                radar == null
                    ? 'Scanning compliance expiry schedules...'
                    : '${radar.expiredCount} Expired • ${radar.critical7dCount} Critical (within 7 days) • '
                        '${radar.warning14dCount} Warning (within 14 days) • ${radar.upcoming30dCount} Upcoming (within 30 days)',
            urgency: bannerUrgency,
          ),
          const SizedBox(height: 12),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              for (final days in const <int>[7, 14, 30, 60])
                ChoiceChip(
                  label: Text('${days}d window'),
                  selected: model.radarWindowDays == days,
                  onSelected: (_) => unawaited(model.setRadarWindowDays(days)),
                ),
            ],
          ),
          const SizedBox(height: 8),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              for (final bucket in [
                ('all', 'All (${radar?.totalCount ?? 0})'),
                ('expired', 'Expired (${radar?.expiredCount ?? 0})'),
                (
                  'critical_7d',
                  'Within 7 Days (${radar?.critical7dCount ?? 0})',
                ),
                (
                  'warning_14d',
                  'Within 14 Days (${radar?.warning14dCount ?? 0})',
                ),
                (
                  'upcoming_30d',
                  'Within 30 Days (${radar?.upcoming30dCount ?? 0})',
                ),
              ])
                ChoiceChip(
                  label: Text(bucket.$2),
                  selected: model.radarBucketFilter == bucket.$1,
                  onSelected: (_) => model.setRadarBucketFilter(bucket.$1),
                ),
            ],
          ),
          const SizedBox(height: 16),
          if (docs.isEmpty)
            const AppEmptyState(
              title: 'No compliance renewals due in this bucket',
              message:
                  'Bus RTO fitness, PUC, Fire Safety NOCs, POCSO checks, and vendor AMCs appear here.',
              icon: Icons.verified_user_outlined,
            )
          else
            for (final doc in docs) ...[
              Card(
                child: ListTile(
                  leading: const Icon(Icons.shield_outlined),
                  title: Text(doc.title),
                  subtitle: Text(
                    'Expires: ${doc.expiresAt ?? '-'} • ${doc.visibilityScope.label}',
                  ),
                  trailing: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      if (doc.resolveDaysRemaining() != null)
                        AppExpiryBadge(
                          daysRemaining: doc.resolveDaysRemaining(),
                        ),
                      const SizedBox(width: 4),
                      IconButton(
                        tooltip: 'Preview ${doc.title}',
                        onPressed:
                            () => unawaited(
                              showDmsInlinePreviewModal(
                                context: context,
                                document: doc,
                                dmsApi: model.dmsApi,
                                fileDownloader: model.fileDownloader,
                                diagnostics: model.diagnostics,
                              ),
                            ),
                        icon: const Icon(Icons.visibility_outlined),
                      ),
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 8),
            ],
        ],
      ),
    );
  }
}

class _SheetControllersOwner extends StatefulWidget {
  const _SheetControllersOwner({
    required this.controllers,
    required this.child,
  });

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_SheetControllersOwner> createState() => _SheetControllersOwnerState();
}

class _SheetControllersOwnerState extends State<_SheetControllersOwner> {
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

class _EntityOption {
  const _EntityOption({
    required this.id,
    required this.name,
    required this.subtitle,
  });

  final int id;
  final String name;
  final String subtitle;

  String get display => '$name · $subtitle';
}

class _TargetEntityPickerField extends StatelessWidget {
  const _TargetEntityPickerField({
    required this.entityType,
    required this.controller,
  });

  final DmsEntityType entityType;
  final TextEditingController controller;

  static const List<_EntityOption> _studentOptions = <_EntityOption>[
    _EntityOption(id: 1001, name: 'Asha Patel', subtitle: 'Grade 5-A'),
    _EntityOption(id: 1002, name: 'Rohan Patel', subtitle: 'Grade 5-A'),
    _EntityOption(id: 1003, name: 'Aarav Patel', subtitle: 'KG-A'),
    _EntityOption(id: 117, name: 'Sana Shaikh', subtitle: 'Alumni'),
  ];

  static const List<_EntityOption> _staffOptions = <_EntityOption>[
    _EntityOption(id: 104, name: 'Priya Sharma', subtitle: 'Subject Teacher'),
    _EntityOption(id: 105, name: 'Kabir Verma', subtitle: 'Class Teacher'),
    _EntityOption(id: 106, name: 'Neha Kulkarni', subtitle: 'Registrar'),
    _EntityOption(id: 107, name: 'Ritu Desai', subtitle: 'HR Office'),
    _EntityOption(id: 108, name: 'Suresh Iyer', subtitle: 'Accounts'),
    _EntityOption(id: 109, name: 'Rajesh Pawar', subtitle: 'Transport'),
    _EntityOption(id: 101, name: 'Dr. Nair', subtitle: 'Principal'),
    _EntityOption(id: 102, name: 'Dev Mehta', subtitle: 'School Admin'),
  ];

  static const List<_EntityOption> _cashFlowOptions = <_EntityOption>[
    _EntityOption(id: 1, name: 'Term 1 Tuition Receipt', subtitle: 'Accounts'),
    _EntityOption(id: 2, name: 'Transport Fee Receipt', subtitle: 'Accounts'),
  ];

  List<_EntityOption> get _options => switch (entityType) {
    DmsEntityType.student => _studentOptions,
    DmsEntityType.staff => _staffOptions,
    DmsEntityType.cashFlow => _cashFlowOptions,
    _ => const <_EntityOption>[],
  };

  @override
  Widget build(BuildContext context) {
    final options = _options;
    if (options.isEmpty) {
      return AppTextField(
        label: 'Target ${entityType.label}',
        controller: controller,
        keyboardType: TextInputType.number,
      );
    }
    final currentId = int.tryParse(controller.text.trim());
    final initialMatch =
        currentId == null
            ? null
            : options.where((o) => o.id == currentId).firstOrNull;
    return Autocomplete<_EntityOption>(
      key: ValueKey<String>('${entityType.name}_${controller.text}'),
      initialValue: TextEditingValue(
        text: initialMatch?.display ?? controller.text,
      ),
      displayStringForOption: (opt) => opt.display,
      optionsBuilder: (textValue) {
        final query = textValue.text.trim().toLowerCase();
        if (query.isEmpty) return options;
        return options.where(
          (opt) =>
              opt.name.toLowerCase().contains(query) ||
              opt.subtitle.toLowerCase().contains(query) ||
              '${opt.id}'.contains(query),
        );
      },
      onSelected: (opt) {
        controller.text = '${opt.id}';
      },
      fieldViewBuilder: (context, fieldCtrl, focusNode, onFieldSubmitted) {
        return TextField(
          controller: fieldCtrl,
          focusNode: focusNode,
          onSubmitted: (_) => onFieldSubmitted(),
          onChanged: (val) {
            final numeric = int.tryParse(val.trim());
            if (numeric != null && numeric > 0) {
              controller.text = '$numeric';
            }
          },
          decoration: InputDecoration(
            labelText: 'Select ${entityType.label}',
            hintText: 'Search by name, grade, or role',
            prefixIcon: const Icon(Icons.search, size: 18),
            border: const OutlineInputBorder(),
            isDense: true,
          ),
        );
      },
    );
  }
}
