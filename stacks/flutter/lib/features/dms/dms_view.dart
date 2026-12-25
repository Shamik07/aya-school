import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../app/routes.dart';
import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/masters/masters_api.dart';
import '../settings/dms_storage_settings_sheet.dart';
import 'dms_backoffice_tabs.dart';
import 'dms_inline_preview.dart';
import 'dms_upload_sheet.dart';
import 'dms_view_model.dart';

class DmsView extends StatefulWidget {
  const DmsView({
    required this.authApi,
    required this.dmsApi,
    required this.filePicker,
    required this.fileDownloader,
    this.mastersApi,
    this.diagnostics = const NoopDiagnostics(),
    super.key,
  });

  final AuthApi authApi;
  final DmsApi dmsApi;
  final FilePickerAdapter filePicker;
  final FileDownloadAdapter fileDownloader;
  final MastersApi? mastersApi;
  final Diagnostics diagnostics;

  @override
  State<DmsView> createState() => _DmsViewState();
}

class _DmsViewState extends State<DmsView> {
  final _searchCtrl = TextEditingController();
  final Set<int> _collapsedTreeIds = <int>{};

  @override
  void dispose() {
    _searchCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<DmsViewModel>.reactive(
      viewModelBuilder:
          () => DmsViewModel(
            widget.authApi,
            widget.dmsApi,
            widget.fileDownloader,
            widget.diagnostics,
          ),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        return LayoutBuilder(
          builder: (context, constraints) {
            final isWide = constraints.maxWidth >= 720;
            final content = Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                _buildTopHeader(context, model, isWide: isWide),
                if (model.availableTabs.length > 1)
                  _buildWorkspaceTabBar(context, model, isWide: isWide),
                Expanded(child: _buildActiveWorkspace(context, model)),
              ],
            );

            if (!constraints.maxHeight.isFinite) {
              return SizedBox(
                height: (MediaQuery.sizeOf(context).height - 88).clamp(
                  600.0,
                  1040.0,
                ),
                child: content,
              );
            }
            return content;
          },
        );
      },
    );
  }

  Widget _buildTopHeader(
    BuildContext context,
    DmsViewModel model, {
    required bool isWide,
  }) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    final actionButtons = <Widget>[
      if (model.isReadAuditTrustee)
        const AppStatusBadge(
          label: 'Read-Audit Governance',
          tone: AppStatusTone.warning,
        ),
      if (model.canWrite) ...[
        OutlinedButton.icon(
          onPressed:
              model.isBusy
                  ? null
                  : () => unawaited(_openCreateFolder(context, model)),
          icon: const Icon(Icons.create_new_folder_outlined, size: 18),
          label: const Text('New Folder'),
        ),
        OutlinedButton.icon(
          onPressed:
              model.isBusy
                  ? null
                  : () =>
                      unawaited(_openUpload(context, model, batchMode: true)),
          icon: const Icon(Icons.library_add_outlined, size: 18),
          label: const Text('Batch Upload'),
        ),
        AppButton(
          label: 'Upload Document',
          icon: Icons.upload_file_outlined,
          onPressed:
              model.isBusy
                  ? null
                  : () => unawaited(_openUpload(context, model)),
        ),
      ] else if (model.canSelfSubmitChecklist)
        AppButton(
          label: 'Submit Checklist Scan',
          icon: Icons.fact_check_outlined,
          onPressed:
              model.isBusy
                  ? null
                  : () => unawaited(
                    _openUpload(
                      context,
                      model,
                      initialRequirementId:
                          model.requirements.first.requirementId,
                    ),
                  ),
        ),
    ];

    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.surface,
        border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
      ),
      child: Padding(
        padding: EdgeInsets.fromLTRB(
          isWide ? 24 : 16,
          isWide ? 20 : 12,
          isWide ? 24 : 16,
          12,
        ),
        child:
            isWide
                ? Row(
                  children: [
                    Expanded(child: _buildTitleBlock(context, model)),
                    if (actionButtons.isNotEmpty) ...[
                      const SizedBox(width: 16),
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        crossAxisAlignment: WrapCrossAlignment.center,
                        children: actionButtons,
                      ),
                    ],
                  ],
                )
                : Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    _buildTitleBlock(context, model),
                    if (actionButtons.isNotEmpty) ...[
                      const SizedBox(height: 12),
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        crossAxisAlignment: WrapCrossAlignment.center,
                        children: actionButtons,
                      ),
                    ],
                  ],
                ),
      ),
    );
  }

  Widget _buildTitleBlock(BuildContext context, DmsViewModel model) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final vocab = model.vocabulary;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      mainAxisSize: MainAxisSize.min,
      children: [
        Wrap(
          spacing: 10,
          runSpacing: 6,
          crossAxisAlignment: WrapCrossAlignment.center,
          children: [
            Semantics(
              header: true,
              child: Text(
                vocab.isNgoGeneral ? vocab.vaultTitle : 'Documents',
                style: theme.textTheme.headlineSmall?.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
            ),
            if (model.storageConfig != null)
              InkWell(
                borderRadius: BorderRadius.circular(20),
                onTap:
                    model.storageConfig!.canManage
                        ? () => unawaited(_openStorageSettings(context, model))
                        : null,
                child: Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 10,
                    vertical: 4,
                  ),
                  decoration: BoxDecoration(
                    color: scheme.surfaceContainerHighest,
                    borderRadius: BorderRadius.circular(20),
                    border: Border.all(color: scheme.outlineVariant),
                  ),
                  child: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Icon(
                        model.isByoStorage
                            ? Icons.cloud_done_outlined
                            : Icons.cloud_outlined,
                        size: 14,
                        color: scheme.primary,
                      ),
                      const SizedBox(width: 6),
                      Text(
                        model.storageBadgeLabel,
                        style: theme.textTheme.labelSmall?.copyWith(
                          color: scheme.onSurface,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ],
                  ),
                ),
              ),
          ],
        ),
        const SizedBox(height: 4),
        Text(
          vocab.isNgoGeneral
              ? 'Statutory 12A/80G/FCRA vaults, grant & beneficiary records, dispatch register, receipts, and renewal alerts'
              : 'School folders, student & staff records, office dispatch, certificates, and renewal alerts',
          style: theme.textTheme.bodyMedium?.copyWith(
            color: scheme.onSurfaceVariant,
          ),
        ),
      ],
    );
  }

  Future<void> _openStorageSettings(
    BuildContext context,
    DmsViewModel model,
  ) async {
    await DmsStorageSettingsSheet.show(context, widget.dmsApi);
    if (mounted) {
      await model.load();
    }
  }

  Widget _buildWorkspaceTabBar(
    BuildContext context,
    DmsViewModel model, {
    required bool isWide,
  }) {
    final scheme = Theme.of(context).colorScheme;
    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
      ),
      child: AyaUnderlineTabs(
        horizontalPadding: isWide ? 24 : 16,
        tabs: [
          for (final tab in model.availableTabs)
            AyaUnderlineTab(
              key: tab.name,
              label: _tabLabelWithCount(tab, model),
            ),
        ],
        selectedKey: model.activeTab.name,
        onSelected: (key) {
          final target =
              model.availableTabs.where((t) => t.name == key).firstOrNull;
          if (target != null) {
            unawaited(model.setWorkspaceTab(target));
          }
        },
      ),
    );
  }

  String _tabLabelWithCount(DmsWorkspaceTab tab, DmsViewModel model) {
    return switch (tab) {
      DmsWorkspaceTab.vault => tab.label,
      DmsWorkspaceTab.verification =>
        model.verificationQueue != null &&
                model.verificationQueue!.pendingCount > 0
            ? '${tab.label} (${model.verificationQueue!.pendingCount})'
            : tab.label,
      DmsWorkspaceTab.custody => tab.label,
      DmsWorkspaceTab.dispatch =>
        model.vocabulary.isNgoGeneral
            ? model.vocabulary.dispatchTabLabel
            : tab.label,
      DmsWorkspaceTab.studio =>
        model.vocabulary.isNgoGeneral
            ? model.vocabulary.generatorTabLabel
            : tab.label,
      DmsWorkspaceTab.radar =>
        model.expiringRadar != null && model.expiringRadar!.totalCount > 0
            ? '${tab.label} (${model.expiringRadar!.totalCount})'
            : tab.label,
    };
  }

  Widget _buildActiveWorkspace(BuildContext context, DmsViewModel model) {
    if (model.errorMessage != null) {
      return Padding(
        padding: const EdgeInsets.all(24),
        child: AppErrorState(
          title: 'Documents unavailable',
          message: model.errorMessage!,
          onRetry: model.load,
        ),
      );
    }
    if (model.isBusy && !model.hasLoaded) {
      return const Padding(
        padding: EdgeInsets.all(24),
        child: AppSkeletonList(label: 'Loading documents'),
      );
    }

    return switch (model.activeTab) {
      DmsWorkspaceTab.vault => _buildVaultExplorer(context, model),
      DmsWorkspaceTab.verification => DmsVerificationTab(model: model),
      DmsWorkspaceTab.custody => DmsCustodyTab(model: model),
      DmsWorkspaceTab.dispatch => DmsDispatchTab(model: model),
      DmsWorkspaceTab.studio => DmsGeneratorStudioTab(model: model),
      DmsWorkspaceTab.radar => DmsComplianceRadarTab(model: model),
    };
  }

  Widget _buildVaultExplorer(BuildContext context, DmsViewModel model) {
    final inspected = model.inspectedDocument;
    return AppMasterDetailScaffold(
      treeTitle: 'Folder Tree',
      treeIcon: Icons.account_tree_outlined,
      masterWidth: 460,
      masterFlex: 3,
      detailFlex: 2,
      hasSelection: inspected != null,
      detailTitle: inspected?.title ?? 'Inspector',
      onClearSelection: () => unawaited(model.inspectDocument(null)),
      topBar: AppBreadcrumbBar(
        nodes: model.currentBreadcrumbs,
        onNodeTap: (node) {
          if (node.id == 'root') {
            unawaited(model.selectFolder(null));
          } else {
            final parsed = int.tryParse(node.id);
            if (parsed != null) unawaited(model.selectFolder(parsed));
          }
        },
        trailing:
            model.selectedDocIds.isNotEmpty && model.canWrite
                ? OutlinedButton.icon(
                  onPressed:
                      () => unawaited(_openBatchMoveSheet(context, model)),
                  icon: const Icon(Icons.drive_file_move_outlined, size: 18),
                  label: Text('Move (${model.selectedDocIds.length})'),
                )
                : null,
      ),
      leadingTreePane: _buildFolderTreePane(context, model),
      master: _buildVaultMasterList(context, model),
      detail:
          inspected == null
              ? null
              : _buildInspectorPane(context, model, inspected),
      emptyDetail: _buildEmptyVaultOverview(context, model),
    );
  }

  Widget _buildFolderTreePane(BuildContext context, DmsViewModel model) {
    final scheme = Theme.of(context).colorScheme;
    return Material(
      type: MaterialType.transparency,
      child: ListView(
        padding: const EdgeInsets.symmetric(vertical: 8),
        children: [
          ListTile(
            dense: true,
            visualDensity: VisualDensity.compact,
            horizontalTitleGap: 8,
            contentPadding: const EdgeInsets.symmetric(horizontal: 10),
            selected: model.selectedFolderId == null,
            selectedTileColor: scheme.secondaryContainer,
            leading: const Icon(Icons.folder_special_outlined, size: 20),
            title: const Text('All Documents'),
            onTap: () => unawaited(model.selectFolder(null)),
          ),
          for (final root in model.folderTree)
            ..._buildFolderTreeNodes(context, model, root, 0),
        ],
      ),
    );
  }

  List<Widget> _buildFolderTreeNodes(
    BuildContext context,
    DmsViewModel model,
    DmsFolder node,
    int indentLevel,
  ) {
    final scheme = Theme.of(context).colorScheme;
    final hasChildren = node.children.isNotEmpty;
    final isCollapsed = _collapsedTreeIds.contains(node.folderId);
    final isSelected = model.selectedFolderId == node.folderId;
    final dept = node.visibilityScope.staffDepartment;

    final widgets = <Widget>[
      Padding(
        padding: EdgeInsets.only(left: indentLevel * 12.0),
        child: ListTile(
          dense: true,
          visualDensity: VisualDensity.compact,
          horizontalTitleGap: 8,
          contentPadding: const EdgeInsets.symmetric(horizontal: 10),
          selected: isSelected,
          selectedTileColor: scheme.secondaryContainer,
          leading:
              hasChildren
                  ? IconButton(
                    padding: EdgeInsets.zero,
                    constraints: const BoxConstraints(
                      minWidth: 48,
                      minHeight: 48,
                    ),
                    tooltip:
                        isCollapsed
                            ? 'Expand ${node.name}'
                            : 'Collapse ${node.name}',
                    icon: Icon(
                      isCollapsed ? Icons.chevron_right : Icons.expand_more,
                      size: 18,
                    ),
                    onPressed: () {
                      setState(() {
                        if (isCollapsed) {
                          _collapsedTreeIds.remove(node.folderId);
                        } else {
                          _collapsedTreeIds.add(node.folderId);
                        }
                      });
                    },
                  )
                  : Icon(dept?.icon ?? Icons.folder_outlined, size: 18),
          title: Text(node.name, maxLines: 1, overflow: TextOverflow.ellipsis),
          trailing:
              model.canWrite
                  ? IconButton(
                    constraints: const BoxConstraints(
                      minWidth: 48,
                      minHeight: 48,
                    ),
                    tooltip: 'Add subfolder inside ${node.name}',
                    icon: const Icon(Icons.add, size: 16),
                    onPressed:
                        () => unawaited(
                          _openCreateFolder(
                            context,
                            model,
                            initialParentId: node.folderId,
                          ),
                        ),
                  )
                  : null,
          onTap: () => unawaited(model.selectFolder(node.folderId)),
        ),
      ),
    ];

    if (hasChildren && !isCollapsed) {
      for (final child in node.children) {
        widgets.addAll(
          _buildFolderTreeNodes(context, model, child, indentLevel + 1),
        );
      }
    }
    return widgets;
  }

  Widget _buildVaultMasterList(BuildContext context, DmsViewModel model) {
    final visibleDocs = model.filteredDocuments;
    final permittedDepts = model.permittedDepartmentPills;

    return RefreshIndicator(
      onRefresh: model.load,
      child: SingleChildScrollView(
        physics: const AlwaysScrollableScrollPhysics(),
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            if (permittedDepts.isNotEmpty) ...[
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  for (final dept in permittedDepts)
                    () {
                      final scope = DmsVisibilityScope.fromWire(dept.rbacScope);
                      final isActive = model.selectedScopeFilter == scope;
                      return Semantics(
                        button: true,
                        selected: isActive,
                        label: 'Filter by ${dept.label}',
                        child: InkWell(
                          borderRadius: BorderRadius.circular(999),
                          onTap: () => model.selectScopeFilter(scope),
                          child: ConstrainedBox(
                            constraints: const BoxConstraints(
                              minHeight: 48,
                              minWidth: 48,
                            ),
                            child: Center(
                              widthFactor: 1,
                              child: DecoratedBox(
                                decoration: BoxDecoration(
                                  borderRadius: BorderRadius.circular(999),
                                  border:
                                      isActive
                                          ? Border.all(
                                            color:
                                                Theme.of(
                                                  context,
                                                ).colorScheme.primary,
                                            width: 2,
                                          )
                                          : null,
                                ),
                                child: AppDepartmentPill(department: dept),
                              ),
                            ),
                          ),
                        ),
                      );
                    }(),
                ],
              ),
              const SizedBox(height: 12),
            ],
            AppSearchFilterBar(
              controller: _searchCtrl,
              hintText: 'Search documents by title or filename',
              onChanged: (q) => unawaited(model.setSearchQuery(q)),
              filters: [
                FilterChip(
                  label: const Text('All folders'),
                  selected: model.selectedFolderId == null,
                  onSelected: (_) => unawaited(model.selectFolder(null)),
                ),
                for (final (catWire, catLabel) in const [
                  ('circular', 'Circulars'),
                  ('syllabus', 'Syllabus'),
                  ('policy', 'Policies'),
                  ('worksheet', 'Worksheets'),
                ])
                  FilterChip(
                    label: Text(catLabel),
                    selected: model.selectedCategory == catWire,
                    onSelected:
                        (_) => unawaited(
                          model.selectCategory(
                            model.selectedCategory == catWire ? null : catWire,
                          ),
                        ),
                  ),
                FilterChip(
                  label: const Text('Include archived'),
                  selected: model.includeLegacy,
                  onSelected: (v) => unawaited(model.toggleIncludeLegacy(v)),
                ),
              ],
            ),
            const SizedBox(height: 16),
            if (visibleDocs.isEmpty)
              AppEmptyState(
                title: 'No documents found',
                message:
                    'Documents matching your folder, department, and filter selection appear here.',
                icon: Icons.description_outlined,
                action:
                    model.canWrite
                        ? AppButton(
                          label: 'Upload Document',
                          icon: Icons.upload_file_outlined,
                          onPressed:
                              () => unawaited(_openUpload(context, model)),
                        )
                        : null,
              )
            else
              for (final doc in visibleDocs) ...[
                _buildDocumentRow(context, model, doc),
                const SizedBox(height: 8),
              ],
          ],
        ),
      ),
    );
  }

  Widget _buildDocumentRow(
    BuildContext context,
    DmsViewModel model,
    DmsDocument doc,
  ) {
    final staffDept = doc.visibilityScope.staffDepartment;
    final expDate = doc.parsedExpiresAt;
    final isChecked = model.selectedDocIds.contains(doc.documentId);

    final rawBadge =
        doc.isLegacy
            ? const AppStatusBadge(
              label: 'Read-only legacy',
              tone: AppStatusTone.warning,
            )
            : expDate != null
            ? AppExpiryBadge.fromExpiryDate(expiryDate: expDate)
            : staffDept != null
            ? AppDepartmentPill(department: staffDept, showIcon: false)
            : AppStatusBadge(
              label: _formatCategoryLabel(doc.category),
              tone: AppStatusTone.primary,
            );
    final badge = FittedBox(
      fit: BoxFit.scaleDown,
      alignment: Alignment.centerLeft,
      child: rawBadge,
    );

    const actionBtnConstraints = BoxConstraints(minWidth: 48, minHeight: 48);
    const actionBtnPadding = EdgeInsets.all(8);

    return AppFileTile(
      title: doc.title,
      subtitle: doc.description,
      mimeType: doc.currentVersion?.mimeType,
      versionLabel: doc.isLegacy ? 'Legacy' : 'v${doc.versionCount}',
      sizeLabel: doc.currentVersion?.formattedSize,
      dateLabel:
          doc.updatedAt.isNotEmpty ? doc.updatedAt.split('T').first : null,
      badge: badge,
      actions: [
        if (model.canWrite && !doc.isLegacy)
          IconButton(
            constraints: actionBtnConstraints,
            padding: actionBtnPadding,
            iconSize: 20,
            tooltip:
                isChecked
                    ? 'Deselect ${doc.title} for batch move'
                    : 'Select ${doc.title} for batch move',
            onPressed: () => model.toggleDocSelection(doc.documentId),
            icon: Icon(
              isChecked
                  ? Icons.check_box_outlined
                  : Icons.check_box_outline_blank,
            ),
          ),
        if (!doc.isLegacy)
          IconButton(
            constraints: actionBtnConstraints,
            padding: actionBtnPadding,
            iconSize: 20,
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
        if (!doc.isLegacy)
          IconButton(
            constraints: actionBtnConstraints,
            padding: actionBtnPadding,
            iconSize: 20,
            tooltip: 'Inspect ${doc.title}',
            onPressed: () => unawaited(model.inspectDocument(doc)),
            icon: const Icon(Icons.info_outline),
          ),
        IconButton(
          constraints: actionBtnConstraints,
          padding: actionBtnPadding,
          iconSize: 20,
          tooltip: 'Download ${doc.title}',
          onPressed: () => unawaited(_download(context, model, doc)),
          icon: const Icon(Icons.download_outlined),
        ),
      ],
      onTap:
          doc.isLegacy
              ? () => unawaited(_download(context, model, doc))
              : () => _openDetail(context, model, doc.documentId),
    );
  }

  Widget _buildInspectorPane(
    BuildContext context,
    DmsViewModel model,
    DmsDocument doc,
  ) {
    final theme = Theme.of(context);
    final staffDept = doc.visibilityScope.staffDepartment;
    return ListView(
      padding: const EdgeInsets.all(16),
      children: [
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
                        'Document Details',
                        style: theme.textTheme.labelLarge?.copyWith(
                          color: theme.colorScheme.primary,
                        ),
                      ),
                    ),
                    TextButton.icon(
                      onPressed:
                          () => _openDetail(context, model, doc.documentId),
                      icon: const Icon(Icons.open_in_new, size: 16),
                      label: const Text('Full Detail'),
                    ),
                    IconButton(
                      tooltip: 'Close inspector',
                      onPressed: () => unawaited(model.inspectDocument(null)),
                      icon: const Icon(Icons.close),
                    ),
                  ],
                ),
                const SizedBox(height: 8),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    AppStatusBadge(
                      label: _formatCategoryLabel(doc.category),
                      tone: AppStatusTone.primary,
                    ),
                    if (staffDept != null)
                      AppDepartmentPill(department: staffDept)
                    else
                      AppStatusBadge(label: doc.visibilityScope.label),
                    if (doc.verificationStatus !=
                        DmsVerificationStatus.notRequired)
                      AppStatusBadge(label: doc.verificationStatus.label),
                  ],
                ),
                if (doc.description != null && doc.description!.isNotEmpty) ...[
                  const SizedBox(height: 8),
                  Text(doc.description!),
                ],
              ],
            ),
          ),
        ),
        const SizedBox(height: 12),
        DmsInlinePreview(
          document: doc,
          dmsApi: model.dmsApi,
          fileDownloader: model.fileDownloader,
          diagnostics: model.diagnostics,
          height: 300,
        ),
        const SizedBox(height: 16),
        AppSectionHeader(title: 'Versions (${doc.versions.length})'),
        const SizedBox(height: 8),
        for (final ver in doc.versions)
          Card(
            child: ListTile(
              dense: true,
              title: Text('v${ver.versionNumber} • ${ver.originalFilename}'),
              subtitle: Text('${ver.formattedSize} • ${ver.mimeType}'),
            ),
          ),
        const SizedBox(height: 12),
        AppSectionHeader(title: 'Audit Trail (${doc.auditLogs.length})'),
        const SizedBox(height: 8),
        for (final log in doc.auditLogs)
          Card(
            child: ListTile(
              dense: true,
              leading: const Icon(Icons.history, size: 18),
              title: Text('${log.action} • ${log.actorRole}'),
              subtitle: Text(log.createdAt),
            ),
          ),
      ],
    );
  }

  Widget _buildEmptyVaultOverview(BuildContext context, DmsViewModel model) {
    final activeFolder = model.selectedFolder;
    return ListView(
      padding: const EdgeInsets.all(20),
      children: [
        Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Expanded(
              child: AppMetricCard(
                label: 'Visible Files',
                value: '${model.filteredDocuments.length}',
                icon: Icons.folder_copy_outlined,
              ),
            ),
            const SizedBox(width: 8),
            Expanded(
              child: AppMetricCard(
                label: 'Folders',
                value: '${model.folders.length}',
                icon: Icons.folder_outlined,
              ),
            ),
          ],
        ),
        const SizedBox(height: 8),
        Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Expanded(
              child: AppMetricCard(
                label: 'Versions',
                value: '${model.totalVersions}',
                icon: Icons.history_outlined,
              ),
            ),
            const SizedBox(width: 8),
            Expanded(
              child: AppMetricCard(
                label: 'Checklists',
                value: '${model.requirements.length}',
                icon: Icons.fact_check_outlined,
              ),
            ),
          ],
        ),
        const SizedBox(height: 16),
        Card(
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  activeFolder != null
                      ? 'Active Folder: ${activeFolder.path.isNotEmpty ? activeFolder.path : activeFolder.name}'
                      : 'Document Details',
                  style: Theme.of(context).textTheme.titleMedium,
                ),
                const SizedBox(height: 6),
                Text(
                  'Select any file to preview, download, or inspect version history.',
                  style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                    color: Theme.of(context).colorScheme.onSurfaceVariant,
                  ),
                ),
              ],
            ),
          ),
        ),
      ],
    );
  }

  Future<void> _openUpload(
    BuildContext context,
    DmsViewModel model, {
    bool batchMode = false,
    int? initialRequirementId,
  }) async {
    final uploaded = await showDmsUploadSheet(
      context: context,
      model: model,
      filePicker: widget.filePicker,
      mastersApi: widget.mastersApi,
      initialBatchMode: batchMode,
      initialRequirementId: initialRequirementId,
    );
    if (uploaded == true && context.mounted) {
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(const SnackBar(content: Text('Document uploaded.')));
    }
  }

  Future<void> _openBatchMoveSheet(
    BuildContext context,
    DmsViewModel model,
  ) async {
    int? targetFolderId = model.selectedFolderId;
    final moved = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Move ${model.selectedDocIds.length} Selected Document(s)',
      builder: (sheetCtx) {
        return StatefulBuilder(
          builder: (ctx, setSheetState) {
            return Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                DropdownMenu<int?>(
                  initialSelection: targetFolderId,
                  label: const Text('Destination Folder'),
                  dropdownMenuEntries: [
                    const DropdownMenuEntry<int?>(
                      value: null,
                      label: '/ (Root — No Folder)',
                    ),
                    for (final f in model.folders)
                      DropdownMenuEntry<int?>(
                        value: f.folderId,
                        label: f.path.isNotEmpty ? f.path : f.name,
                      ),
                  ],
                  onSelected: (v) => setSheetState(() => targetFolderId = v),
                ),
                const SizedBox(height: 16),
                AppButton(
                  label: 'Confirm Move',
                  expand: true,
                  onPressed: () async {
                    final ok = await model.batchMoveSelected(targetFolderId);
                    if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(ok);
                  },
                ),
              ],
            );
          },
        );
      },
    );

    if (moved == true && context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Documents moved to destination folder.')),
      );
    }
  }

  Future<void> _openCreateFolder(
    BuildContext context,
    DmsViewModel model, {
    int? initialParentId,
  }) async {
    final nameCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();
    var category = 'general';
    var scope = model.defaultUploadScope;
    final allowedScopes =
        model.permittedVisibilityScopes.isNotEmpty
            ? model.permittedVisibilityScopes
            : const <DmsVisibilityScope>[
              DmsVisibilityScope.school,
              DmsVisibilityScope.staff,
              DmsVisibilityScope.division,
            ];
    if (!allowedScopes.contains(scope)) {
      scope = allowedScopes.first;
    }
    var parentFolderId = initialParentId ?? model.selectedFolderId;

    final created = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'New Folder',
      builder: (sheetCtx) {
        return _DmsControllerScope(
          controllers: [nameCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    AppTextField(
                      label: 'Folder Name',
                      controller: nameCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Enter folder name.'
                                  : null,
                    ),
                    if (model.folders.isNotEmpty) ...[
                      const SizedBox(height: 12),
                      DropdownMenu<int?>(
                        initialSelection: parentFolderId,
                        label: const Text('Parent Folder (optional)'),
                        dropdownMenuEntries: [
                          const DropdownMenuEntry<int?>(
                            value: null,
                            label: '/ (Top-level folder)',
                          ),
                          for (final f in model.folders)
                            DropdownMenuEntry<int?>(
                              value: f.folderId,
                              label: f.path.isNotEmpty ? f.path : f.name,
                            ),
                        ],
                        onSelected:
                            (val) => setSheetState(() => parentFolderId = val),
                      ),
                    ],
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
                            label: Text(_formatCategoryLabel(c)),
                            selected: category == c,
                            onSelected:
                                (_) => setSheetState(() => category = c),
                          ),
                      ],
                    ),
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
                    const SizedBox(height: 16),
                    AppButton(
                      label: 'Create Folder',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final ok = await model.createFolder(
                          name: nameCtrl.text,
                          category: category,
                          visibilityScope: scope,
                          parentFolderId: parentFolderId,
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
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(const SnackBar(content: Text('Folder created.')));
    }
  }

  Future<void> _download(
    BuildContext context,
    DmsViewModel model,
    DmsDocument doc,
  ) async {
    final msg = await model.downloadDocument(doc);
    if (!context.mounted) return;
    ScaffoldMessenger.of(context)
      ..clearSnackBars()
      ..showSnackBar(
        SnackBar(content: Text(msg ?? 'Could not download document.')),
      );
  }

  static String _formatCategoryLabel(String raw) => switch (raw.toLowerCase()) {
    'circular' => 'Circulars',
    'syllabus' => 'Syllabus',
    'policy' => 'Policies',
    'worksheet' => 'Worksheets',
    'general' => 'General',
    'admission' => 'Admissions',
    'hr' => 'HR',
    'finance' => 'Finance',
    'compliance' => 'Compliance',
    _ =>
      raw.isEmpty
          ? 'General'
          : '${raw[0].toUpperCase()}${raw.substring(1).replaceAll('_', ' ')}',
  };

  void _openDetail(BuildContext context, DmsViewModel model, int documentId) {
    unawaited(
      Navigator.of(
        context,
      ).pushNamed(AppRoutes.dmsDetail, arguments: documentId).then((changed) {
        if (changed == true && context.mounted) {
          unawaited(model.load());
        }
      }),
    );
  }
}

class _DmsControllerScope extends StatefulWidget {
  const _DmsControllerScope({required this.controllers, required this.child});

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_DmsControllerScope> createState() => _DmsControllerScopeState();
}

class _DmsControllerScopeState extends State<_DmsControllerScope> {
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
