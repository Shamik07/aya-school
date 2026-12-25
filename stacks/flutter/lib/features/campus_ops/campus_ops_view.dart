import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/role_labels.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/dms/mock_dms_api.dart';
import '../../core/masters/masters_api.dart';
import '../../core/masters/masters_lookup.dart';
import '../../core/microsite_transit/microsite_transit_api.dart';
import '../../core/microsite_transit/microsite_transit_models.dart';
import '../../core/microsite_transit/mock_microsite_transit_api.dart';
import '../../core/ops/ops_api.dart';
import '../dms/entity_document_vault.dart';
import 'campus_ops_view_model.dart';

class CampusOpsView extends StatefulWidget {
  const CampusOpsView({
    required this.authApi,
    required this.opsApi,
    this.micrositeTransitApi,
    this.mastersApi,
    this.dmsApi,
    this.filePicker,
    this.fileDownloader,
    this.diagnostics = const NoopDiagnostics(),
    this.embedded = false,
    super.key,
  });

  final AuthApi authApi;
  final OpsApi opsApi;
  final MicrositeTransitApi? micrositeTransitApi;
  final MastersApi? mastersApi;
  final DmsApi? dmsApi;
  final FilePickerAdapter? filePicker;
  final FileDownloadAdapter? fileDownloader;
  final Diagnostics diagnostics;
  final bool embedded;

  @override
  State<CampusOpsView> createState() => _CampusOpsViewState();
}

class _CampusOpsViewState extends State<CampusOpsView> {
  late final MicrositeTransitApi _micrositeTransitApi =
      widget.micrositeTransitApi ??
      MockMicrositeTransitApi(authApi: widget.authApi);
  late final DmsApi _dmsApi =
      widget.dmsApi ?? MockDmsApi(authApi: widget.authApi);
  late final FilePickerAdapter _filePicker =
      widget.filePicker ?? MemoryFilePickerAdapter();
  late final FileDownloadAdapter _fileDownloader =
      widget.fileDownloader ?? MemoryFileDownloadAdapter();

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<CampusOpsViewModel>.reactive(
      viewModelBuilder:
          () => CampusOpsViewModel(
            widget.authApi,
            widget.opsApi,
            _micrositeTransitApi,
            widget.diagnostics,
          ),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        return AppPageScaffold(
          appBar:
              widget.embedded ? null : AppBar(title: const Text('Campus Ops')),
          title: widget.embedded ? 'Campus Ops' : null,
          subtitle:
              'Holidays, requests, leaves, admissions enquiries, bus compliance, medical records & approvals',
          onRefresh: model.load,
          actions: [
            if (model.section == CampusOpsSection.holidays &&
                model.canWriteAcademic)
              AppButton(
                label: 'Add Holiday',
                icon: Icons.event_outlined,
                onPressed: () => unawaited(_openHolidaySheet(context, model)),
              ),
            if (model.section == CampusOpsSection.requests)
              AppButton(
                label: 'New Request',
                icon: Icons.approval_outlined,
                onPressed: () => unawaited(_openRequestSheet(context, model)),
              ),
            if (model.section == CampusOpsSection.leaves)
              AppButton(
                label: 'Apply Leave',
                icon: Icons.beach_access_outlined,
                onPressed: () => unawaited(_openLeaveSheet(context, model)),
              ),
            if (model.section == CampusOpsSection.enquiries)
              AppButton(
                label: 'New Enquiry',
                icon: Icons.question_answer_outlined,
                onPressed: () => unawaited(_openEnquirySheet(context, model)),
              ),
            if (model.section == CampusOpsSection.medicalProfiles &&
                model.canEditMedicalProfiles &&
                model.selectedMedicalProfile != null)
              AppButton(
                label: 'Edit Medical Emergency Profile',
                icon: Icons.medical_information_outlined,
                onPressed:
                    () => unawaited(
                      _openMedicalProfileSheet(
                        context,
                        model,
                        model.selectedMedicalProfile!,
                      ),
                    ),
              ),
            if (model.section == CampusOpsSection.multiTierApprovals &&
                model.canViewApprovalsAndSupport)
              AppButton(
                label: 'New Approval Request',
                icon: Icons.add_task_outlined,
                onPressed:
                    () =>
                        unawaited(_openMultiTierApprovalSheet(context, model)),
              ),
            if (model.section == CampusOpsSection.founderSupport &&
                model.canViewApprovalsAndSupport)
              AppButton(
                label: 'New Support Ticket',
                icon: Icons.support_agent_outlined,
                onPressed: () => unawaited(_openSupportSheet(context, model)),
              ),
          ],
          body: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  for (final sec in [
                    (CampusOpsSection.holidays, 'Holidays'),
                    (CampusOpsSection.requests, 'Requests'),
                    (CampusOpsSection.leaves, 'Leaves'),
                    (CampusOpsSection.enquiries, 'Enquiries'),
                    (CampusOpsSection.transport, 'Fleet & Buses'),
                    (CampusOpsSection.medicalProfiles, 'Medical Profiles'),
                    if (model.canViewApprovalsAndSupport)
                      (CampusOpsSection.multiTierApprovals, 'Approvals'),
                    if (model.canViewApprovalsAndSupport)
                      (CampusOpsSection.founderSupport, 'Aya Support'),
                    if (model.canViewDiagnostics)
                      (CampusOpsSection.apiDiagnostics, 'API Diagnostics'),
                  ])
                    ChoiceChip(
                      key: ValueKey<String>('campus_ops_chip_${sec.$1.name}'),
                      label: Text(sec.$2),
                      selected: model.section == sec.$1,
                      onSelected:
                          model.isBusy
                              ? null
                              : (_) => unawaited(model.setSection(sec.$1)),
                    ),
                ],
              ),
              const SizedBox(height: 16),
              if (model.errorMessage != null)
                AppErrorState(
                  title: 'Campus ops unavailable',
                  message: model.errorMessage!,
                  onRetry: model.load,
                )
              else if (model.isBusy && !model.hasLoaded)
                const AppSkeletonList(label: 'Loading campus operations')
              else
                _buildBody(context, model),
            ],
          ),
        );
      },
    );
  }

  Widget _buildBody(BuildContext context, CampusOpsViewModel model) {
    switch (model.section) {
      case CampusOpsSection.holidays:
        if (model.holidays.isEmpty) {
          return const AppEmptyState(
            title: 'No upcoming holidays',
            message: 'School and class holiday schedules appear here.',
            icon: Icons.event_outlined,
          );
        }
        return Column(
          children: [
            for (final h in model.holidays) ...[
              Card(
                child: ListTile(
                  leading: const Icon(Icons.event_outlined),
                  title: Text(h.title),
                  subtitle: Text(
                    '${h.fromDate} to ${h.toDate} • ${h.description}',
                  ),
                  trailing: AppStatusBadge(
                    label: '${h.numberOfDays}d',
                    tone: AppStatusTone.primary,
                  ),
                ),
              ),
              const SizedBox(height: 8),
            ],
          ],
        );

      case CampusOpsSection.requests:
        if (model.requests.isEmpty) {
          return const AppEmptyState(
            title: 'No principal requests',
            message: 'Submitted approvals and replies appear here.',
            icon: Icons.approval_outlined,
          );
        }
        return Column(
          children: [
            for (final r in model.requests) ...[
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
                              r.title,
                              style: Theme.of(context).textTheme.titleMedium,
                            ),
                          ),
                          AppStatusBadge(
                            label: r.status,
                            tone:
                                r.status == 'approved'
                                    ? AppStatusTone.primary
                                    : r.status == 'rejected'
                                    ? AppStatusTone.error
                                    : AppStatusTone.warning,
                          ),
                        ],
                      ),
                      const SizedBox(height: 4),
                      Text(
                        '${r.requesterName} (${r.requesterRole}) • ${r.description}',
                      ),
                      if (model.canDecideRequests && !r.isReplied) ...[
                        const SizedBox(height: 10),
                        Wrap(
                          spacing: 8,
                          children: [
                            FilledButton(
                              onPressed:
                                  model.isSaving
                                      ? null
                                      : () => unawaited(
                                        model.decideRequest(
                                          r.requestPrincipalId,
                                          approved: true,
                                        ),
                                      ),
                              child: const Text('Approve'),
                            ),
                            OutlinedButton(
                              onPressed:
                                  model.isSaving
                                      ? null
                                      : () => unawaited(
                                        model.decideRequest(
                                          r.requestPrincipalId,
                                          approved: false,
                                        ),
                                      ),
                              child: const Text('Decline'),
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
          ],
        );

      case CampusOpsSection.leaves:
        final activeLeaveId =
            model.selectedLeaveVaultId ??
            (model.leaves.isNotEmpty ? model.leaves.first.leaveId : 1);
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            if (model.leaves.isEmpty)
              const AppEmptyState(
                title: 'No leave applications',
                message: 'Student and staff leave applications appear here.',
                icon: Icons.beach_access_outlined,
              )
            else
              for (final l in model.leaves) ...[
                Card(
                  child: ListTile(
                    selected: l.leaveId == activeLeaveId,
                    title: Text('${l.title} (${l.leaveKind})'),
                    subtitle: Text(
                      '${l.startDate} to ${l.endDate} • ${l.description}',
                    ),
                    onTap: () => model.selectLeaveVault(l.leaveId),
                    trailing: AppStatusBadge(
                      label: l.status,
                      tone:
                          l.status == 'approved'
                              ? AppStatusTone.primary
                              : AppStatusTone.warning,
                    ),
                  ),
                ),
                const SizedBox(height: 8),
              ],
            const SizedBox(height: 12),
            EntityDocumentVault(
              authApi: widget.authApi,
              dmsApi: _dmsApi,
              filePicker: _filePicker,
              fileDownloader: _fileDownloader,
              entityType: 'leave',
              entityId: activeLeaveId,
              entityLabel:
                  'Leave Medical & Supporting Proofs (#$activeLeaveId)',
              defaultScope: DmsVisibilityScope.staff,
              diagnostics: widget.diagnostics,
            ),
          ],
        );

      case CampusOpsSection.enquiries:
        final activeEnquiryId =
            model.selectedEnquiryVaultId ??
            (model.enquiries.isNotEmpty ? model.enquiries.first.enquiryId : 1);
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            if (model.enquiries.isEmpty)
              const AppEmptyState(
                title: 'No enquiries',
                message: 'Admission and campus enquiries appear here.',
                icon: Icons.question_answer_outlined,
              )
            else
              for (final e in model.enquiries) ...[
                Card(
                  child: ListTile(
                    selected: e.enquiryId == activeEnquiryId,
                    title: Text(e.title),
                    subtitle: Text(e.lastMessage ?? e.description),
                    onTap: () => model.selectEnquiryVault(e.enquiryId),
                    trailing: AppStatusBadge(
                      label: e.isClosed ? 'Closed' : 'Open',
                      tone:
                          e.isClosed
                              ? AppStatusTone.neutral
                              : AppStatusTone.primary,
                    ),
                  ),
                ),
                const SizedBox(height: 8),
              ],
            const SizedBox(height: 12),
            EntityDocumentVault(
              authApi: widget.authApi,
              dmsApi: _dmsApi,
              filePicker: _filePicker,
              fileDownloader: _fileDownloader,
              entityType: 'enquiry',
              entityId: activeEnquiryId,
              entityLabel: 'Admissions Enquiry Dossier (#$activeEnquiryId)',
              defaultScope: DmsVisibilityScope.admissionsOffice,
              diagnostics: widget.diagnostics,
            ),
          ],
        );

      case CampusOpsSection.transport:
        final selectedBus = CampusOpsViewModel.fleetBuses.firstWhere(
          (b) => b.schoolBusId == model.selectedBusVaultId,
          orElse: () => CampusOpsViewModel.fleetBuses.first,
        );
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            for (final bus in CampusOpsViewModel.fleetBuses) ...[
              Card(
                color:
                    bus.schoolBusId == selectedBus.schoolBusId
                        ? Theme.of(context).colorScheme.secondaryContainer
                        : null,
                child: ListTile(
                  selected: bus.schoolBusId == selectedBus.schoolBusId,
                  leading: const Icon(Icons.directions_bus_outlined),
                  title: Text('Bus ${bus.registrationPlate}'),
                  subtitle: Text(
                    '${bus.routeName} • Driver: ${bus.driverName}',
                  ),
                  trailing: const AppDepartmentPill(
                    department: AyaStaffDepartment.transportCompliance,
                    showIcon: false,
                  ),
                  onTap: () => model.selectBusVault(bus.schoolBusId),
                ),
              ),
              const SizedBox(height: 8),
            ],
            const SizedBox(height: 12),
            EntityDocumentVault(
              authApi: widget.authApi,
              dmsApi: _dmsApi,
              filePicker: _filePicker,
              fileDownloader: _fileDownloader,
              entityType: 'school_bus',
              entityId: selectedBus.schoolBusId,
              entityLabel:
                  'Transport Compliance • Bus ${selectedBus.registrationPlate}',
              defaultScope: DmsVisibilityScope.operationsCompliance,
              diagnostics: widget.diagnostics,
            ),
          ],
        );

      case CampusOpsSection.medicalProfiles:
        return _buildMedicalProfilesSection(context, model);

      case CampusOpsSection.multiTierApprovals:
        return _buildMultiTierApprovalsSection(context, model);

      case CampusOpsSection.founderSupport:
        return _buildFounderSupportSection(context, model);

      case CampusOpsSection.apiDiagnostics:
        return _buildApiDiagnosticsSection(context, model);
    }
  }

  // ---------------------------------------------------------------------------
  // S4.6 Tab A: Detailed Medical Emergency Profiles + DMS Action Plan Vault
  // ---------------------------------------------------------------------------

  Widget _buildMedicalProfilesSection(
    BuildContext context,
    CampusOpsViewModel model,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final records =
        model.detailedMedical?.allRecords ?? const <DetailedMedicalProfile>[];
    if (records.isEmpty) {
      return const AppEmptyState(
        title: 'No medical emergency profiles',
        message:
            'Blood groups, allergies, chronic conditions, and emergency contacts appear here.',
        icon: Icons.medical_information_outlined,
      );
    }

    final activeProfile = model.selectedMedicalProfile ?? records.first;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        for (final rec in records) ...[
          Card(
            color:
                '${rec.profileType}:${rec.targetId}' ==
                        '${activeProfile.profileType}:${activeProfile.targetId}'
                    ? scheme.secondaryContainer
                    : null,
            child: InkWell(
              borderRadius: BorderRadius.circular(12),
              onTap: () => model.selectMedicalProfile(rec),
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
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
                              rec.isStudent
                                  ? Icons.medical_services_outlined
                                  : Icons.health_and_safety_outlined,
                              color: scheme.primary,
                            ),
                            const SizedBox(width: 8),
                            Text(
                              rec.isStudent
                                  ? rec.fullName
                                  : '${rec.fullName} (Staff)',
                              style: theme.textTheme.titleMedium?.copyWith(
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                          ],
                        ),
                        Wrap(
                          spacing: 8,
                          children: [
                            AppStatusBadge(
                              label: 'Blood: ${rec.bloodGroup ?? 'Not Set'}',
                              tone: AppStatusTone.error,
                              icon: Icons.bloodtype_outlined,
                            ),
                            if (model.canEditMedicalProfiles)
                              OutlinedButton.icon(
                                key: ValueKey<String>(
                                  'edit_medical_${rec.profileType}_${rec.targetId}',
                                ),
                                onPressed:
                                    () => unawaited(
                                      _openMedicalProfileSheet(
                                        context,
                                        model,
                                        rec,
                                      ),
                                    ),
                                icon: const Icon(Icons.edit_outlined, size: 16),
                                label: const Text('Edit Profile'),
                              ),
                          ],
                        ),
                      ],
                    ),
                    const SizedBox(height: 10),
                    Text(
                      'Allergies: ${rec.allergies ?? 'None'} • Chronic Conditions: ${rec.chronicConditions ?? 'None'}',
                      style: theme.textTheme.bodyMedium,
                    ),
                    const SizedBox(height: 4),
                    Text(
                      'Medications: ${rec.medications ?? 'None'}',
                      style: theme.textTheme.bodyMedium,
                    ),
                    if (rec.emergencyInstructions != null &&
                        rec.emergencyInstructions!.isNotEmpty) ...[
                      const SizedBox(height: 4),
                      Text(
                        'Action Protocol: ${rec.emergencyInstructions!}',
                        style: theme.textTheme.bodySmall?.copyWith(
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ],
                    const Divider(height: 20),
                    Text(
                      'Primary Contact: ${rec.primaryContactName ?? '-'} (${rec.primaryContactPhone ?? '-'})'
                      '${rec.secondaryContactName != null ? ' • Secondary: ${rec.secondaryContactName} (${rec.secondaryContactPhone ?? '-'})' : ''}',
                      style: theme.textTheme.bodySmall,
                    ),
                    const SizedBox(height: 2),
                    Text(
                      'Family Doctor: ${rec.familyDoctorName ?? '-'} (${rec.familyDoctorPhoneNumber ?? '-'})',
                      style: theme.textTheme.bodySmall,
                    ),
                  ],
                ),
              ),
            ),
          ),
          const SizedBox(height: 8),
        ],
        const SizedBox(height: 12),
        EntityDocumentVault(
          authApi: widget.authApi,
          dmsApi: _dmsApi,
          filePicker: _filePicker,
          fileDownloader: _fileDownloader,
          entityType: activeProfile.vaultEntityType,
          entityId: activeProfile.targetId,
          entityLabel:
              'Medical Action Plans & Prescriptions • ${activeProfile.fullName}',
          defaultScope:
              activeProfile.isStudent
                  ? DmsVisibilityScope.student
                  : DmsVisibilityScope.hrConfidential,
          diagnostics: widget.diagnostics,
        ),
      ],
    );
  }

  // ---------------------------------------------------------------------------
  // S4.6 Tab B: Unified Multi-Tier Approval Center
  // ---------------------------------------------------------------------------

  Widget _buildMultiTierApprovalsSection(
    BuildContext context,
    CampusOpsViewModel model,
  ) {
    final theme = Theme.of(context);
    final bundle = model.approvalsBundle;
    final items = bundle?.items ?? const <MultiTierApprovalItem>[];

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            for (final tier in MultiTierApprovalTier.values)
              ChoiceChip(
                key: ValueKey<String>('approval_tier_chip_${tier.wireValue}'),
                label: Text(
                  bundle == null
                      ? tier.label
                      : '${tier.label} (${bundle.pendingFor(tier)})',
                ),
                selected: model.selectedApprovalTier == tier,
                onSelected: (_) => unawaited(model.setApprovalTierFilter(tier)),
              ),
          ],
        ),
        const SizedBox(height: 16),
        if (items.isEmpty)
          const AppEmptyState(
            title: 'No approval items in this tier',
            message: 'All requests for the selected approval tier are clear.',
            icon: Icons.fact_check_outlined,
          )
        else
          for (final item in items) ...[
            Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Wrap(
                      alignment: WrapAlignment.spaceBetween,
                      crossAxisAlignment: WrapCrossAlignment.center,
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        AppStatusBadge(
                          label: item.tier.label,
                          tone: AppStatusTone.neutral,
                        ),
                        AppStatusBadge(
                          label: item.status,
                          tone:
                              item.status == 'approved'
                                  ? AppStatusTone.primary
                                  : item.status == 'rejected'
                                  ? AppStatusTone.error
                                  : AppStatusTone.warning,
                        ),
                      ],
                    ),
                    const SizedBox(height: 8),
                    Text(
                      item.title,
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(
                      '${item.requesterName.isNotEmpty ? item.requesterName : 'Applicant'}'
                      '${item.requesterRole.isNotEmpty ? ' (${item.requesterRole})' : ''} • ${item.description}',
                    ),
                    if (item.replyDescription != null &&
                        item.replyDescription!.isNotEmpty) ...[
                      const SizedBox(height: 6),
                      Text(
                        'Decision Note: ${item.replyDescription!}',
                        style: theme.textTheme.bodySmall?.copyWith(
                          fontStyle: FontStyle.italic,
                        ),
                      ),
                    ],
                    if (item.isPending &&
                        model.canDecideMultiTierApprovals) ...[
                      const SizedBox(height: 12),
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        children: [
                          FilledButton.icon(
                            key: ValueKey<String>(
                              'approve_item_${item.tier.wireValue}_${item.itemId}',
                            ),
                            onPressed:
                                model.isSaving
                                    ? null
                                    : () => unawaited(
                                      model.decideMultiTierApproval(
                                        item,
                                        approved: true,
                                      ),
                                    ),
                            icon: const Icon(Icons.check, size: 16),
                            label: const Text('Approve'),
                          ),
                          OutlinedButton.icon(
                            key: ValueKey<String>(
                              'reject_item_${item.tier.wireValue}_${item.itemId}',
                            ),
                            onPressed:
                                model.isSaving
                                    ? null
                                    : () => unawaited(
                                      _openRejectWithNoteSheet(
                                        context,
                                        model,
                                        item,
                                      ),
                                    ),
                            icon: const Icon(Icons.close, size: 16),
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
      ],
    );
  }

  // ---------------------------------------------------------------------------
  // S4.6 Tab C: `ClientShamik` Founder Support Desk + `support_founder` Thread
  // ---------------------------------------------------------------------------

  Widget _buildFounderSupportSection(
    BuildContext context,
    CampusOpsViewModel model,
  ) {
    final scheme = Theme.of(context).colorScheme;
    if (model.supportDeskTickets.isEmpty) {
      return const AppEmptyState(
        title: 'No founder support tickets',
        message:
            'Open a ticket to chat directly with the Aya Founder & Engineering Desk.',
        icon: Icons.support_agent_outlined,
      );
    }

    final activeTicket = model.selectedSupportTicket!;
    final activePrimeId = widget.authApi.currentSession?.activeContext.primeId;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        for (final t in model.supportDeskTickets) ...[
          Card(
            color:
                t.ticketId == activeTicket.ticketId
                    ? scheme.secondaryContainer
                    : null,
            child: ListTile(
              key: ValueKey<String>('founder_support_ticket_${t.ticketId}'),
              leading: const Icon(Icons.verified_user_outlined),
              title: Text(t.title),
              subtitle: Text(
                '${t.category} • ${t.lastMessage ?? t.description}',
                maxLines: 2,
                overflow: TextOverflow.ellipsis,
              ),
              onTap: () => unawaited(model.selectSupportTicket(t.ticketId)),
              trailing: Wrap(
                spacing: 6,
                crossAxisAlignment: WrapCrossAlignment.center,
                children: [
                  AppStatusBadge(
                    label: 'P${t.urgencyLevel}',
                    tone:
                        t.urgencyLevel >= 4
                            ? AppStatusTone.error
                            : AppStatusTone.primary,
                  ),
                  AppStatusBadge(
                    label: t.status,
                    tone:
                        t.isClosed
                            ? AppStatusTone.neutral
                            : AppStatusTone.primary,
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 8),
        ],
        const SizedBox(height: 12),
        Row(
          mainAxisAlignment: MainAxisAlignment.end,
          children: [
            OutlinedButton.icon(
              onPressed:
                  model.isSaving
                      ? null
                      : () => unawaited(
                        model.toggleSupportTicketResolved(activeTicket),
                      ),
              icon: Icon(
                activeTicket.isClosed
                    ? Icons.replay_outlined
                    : Icons.check_circle_outline,
                size: 16,
              ),
              label: Text(
                activeTicket.isClosed
                    ? 'Reopen Ticket'
                    : 'Mark Ticket Resolved',
              ),
            ),
          ],
        ),
        const SizedBox(height: 8),
        AppContextThreadPanel(
          contextType: AppThreadContextType.supportFounder,
          title: activeTicket.title,
          subtitle:
              'Founder Support Ticket #${activeTicket.ticketId} • Priority P${activeTicket.urgencyLevel}',
          chatActive: model.supportThreadChatActive,
          canModerate: model.canDecideRequests,
          onToggleChatActive:
              (val) => unawaited(model.toggleSupportThreadModeration(val)),
          onRefresh: () => unawaited(model.refreshSupportMessages()),
          isSending: model.isSendingSupportMessage,
          onSendMessage:
              (text) => unawaited(model.sendSupportThreadMessage(text)),
          composerHintText: 'Reply to Founder & Engineering Support Desk...',
          activeComposerRole: AppTheme.roleOf(context),
          maxTimelineHeight: 320,
          messages: [
            for (final m in model.supportMessages)
              AppThreadMessageItem(
                messageId: m.messageId,
                senderName: m.senderName,
                senderRole: AyaRoleThemeId.tryFromRoleKey(m.senderRole),
                senderRoleLabel: _formatSupportRoleLabel(m.senderRole),
                body: m.body,
                timestampLabel: m.createdAt ?? 'Just now',
                isMe: activePrimeId != null && m.senderPrimeId == activePrimeId,
              ),
          ],
        ),
      ],
    );
  }

  // ---------------------------------------------------------------------------
  // S4.6 Tab D: API & System Diagnostics Dashboard (`GET /api/v1/diagnostics`)
  // ---------------------------------------------------------------------------

  Widget _buildApiDiagnosticsSection(
    BuildContext context,
    CampusOpsViewModel model,
  ) {
    final theme = Theme.of(context);
    final report = model.diagnosticsReport;
    if (report == null) {
      return const AppEmptyState(
        title: 'Diagnostics report not loaded',
        message: 'Pull to refresh live database and storage health.',
        icon: Icons.monitor_heart_outlined,
      );
    }

    final isHealthy = report.status == 'ok';
    final maxUploadMb = (report.dmsStorage.maxUploadBytes / (1024 * 1024))
        .toStringAsFixed(0);

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        LayoutBuilder(
          builder: (context, constraints) {
            final serverCard = AppMetricCard(
              label: 'All attendance, fee ledgers, and school records are live',
              value:
                  isHealthy
                      ? 'Campus Server & Database: Healthy'
                      : 'Campus Server & Database: Check Required',
              icon: Icons.dns_outlined,
              badge: AppStatusBadge(
                label: isHealthy ? 'Online' : report.status.toUpperCase(),
                tone: isHealthy ? AppStatusTone.primary : AppStatusTone.error,
                icon: Icons.check_circle_outline,
              ),
              subtitle: 'Version ${report.version} (${report.environment})',
            );
            final storageCard = AppMetricCard(
              label: 'School documents, scans, and PDF receipts are backed up',
              value: 'Document Cloud Storage: Connected',
              icon: Icons.cloud_done_outlined,
              badge: const AppStatusBadge(
                label: 'Connected',
                tone: AppStatusTone.primary,
                icon: Icons.verified_outlined,
              ),
              subtitle: 'Up to $maxUploadMb MB per file upload',
            );

            if (constraints.maxWidth < 680) {
              return Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [serverCard, const SizedBox(height: 12), storageCard],
              );
            }
            return Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Expanded(child: serverCard),
                const SizedBox(width: 12),
                Expanded(child: storageCard),
              ],
            );
          },
        ),
        const SizedBox(height: 12),
        Card(
          clipBehavior: Clip.antiAlias,
          child: ExpansionTile(
            leading: const Icon(Icons.terminal_outlined),
            title: const Text('Technical Details (IT & Engineering)'),
            subtitle: const Text(
              'Database engine, character encoding, applied migrations, and API routes',
            ),
            initiallyExpanded: false,
            childrenPadding: const EdgeInsets.fromLTRB(16, 4, 16, 16),
            expandedCrossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  AppStatusBadge(
                    label: 'API Status: ${report.status.toUpperCase()}',
                    tone:
                        isHealthy ? AppStatusTone.primary : AppStatusTone.error,
                    icon: Icons.check_circle_outline,
                  ),
                  AppStatusBadge(
                    label: 'MySQL ${report.db.mysqlVersion}',
                    tone: AppStatusTone.primary,
                    icon: Icons.storage_outlined,
                  ),
                  AppStatusBadge(
                    label: report.db.collation,
                    tone:
                        report.db.utf8mb4Healthy
                            ? AppStatusTone.primary
                            : AppStatusTone.warning,
                  ),
                  AppStatusBadge(
                    label: '${report.db.tableCount} Tables',
                    tone: AppStatusTone.neutral,
                  ),
                  AppStatusBadge(
                    label: 'DMS: ${report.dmsStorage.displayLabel}',
                    tone: AppStatusTone.primary,
                    icon: Icons.cloud_done_outlined,
                  ),
                ],
              ),
              const SizedBox(height: 12),
              Text(
                'Service: ${report.service} v${report.version} (${report.environment})',
                style: theme.textTheme.titleSmall?.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              Text(
                'Charset: ${report.db.characterSet} • Collation: ${report.db.collation} • Max Upload: $maxUploadMb MB',
                style: theme.textTheme.bodySmall,
              ),
              const Divider(height: 24),
              Text(
                'Applied Schema Migrations (${report.schemaMigrations.length})',
                style: theme.textTheme.titleSmall?.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 8),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  for (final mig in report.schemaMigrations)
                    Chip(
                      avatar: const Icon(Icons.verified_outlined, size: 16),
                      label: Text(mig),
                    ),
                ],
              ),
              const Divider(height: 24),
              Text(
                'Mounted OpenAPI v1 Route Domains (${report.routeDomains.length})',
                style: theme.textTheme.titleSmall?.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 8),
              for (final dom in report.routeDomains)
                ListTile(
                  contentPadding: EdgeInsets.zero,
                  dense: true,
                  leading: const Icon(Icons.hub_outlined),
                  title: Text(dom.domain),
                  subtitle: Text(dom.prefix),
                ),
            ],
          ),
        ),
      ],
    );
  }

  // ---------------------------------------------------------------------------
  // Modal Sheets (controllers disposed safely on sheet widget unmount)
  // ---------------------------------------------------------------------------

  Future<void> _openMedicalProfileSheet(
    BuildContext context,
    CampusOpsViewModel model,
    DetailedMedicalProfile existing,
  ) async {
    final bloodCtrl = TextEditingController(text: existing.bloodGroup ?? 'O+');
    final allergyCtrl = TextEditingController(text: existing.allergies ?? '');
    final chronicCtrl = TextEditingController(
      text: existing.chronicConditions ?? '',
    );
    final medsCtrl = TextEditingController(text: existing.medications ?? '');
    final instructionsCtrl = TextEditingController(
      text: existing.emergencyInstructions ?? '',
    );
    final pNameCtrl = TextEditingController(
      text: existing.primaryContactName ?? '',
    );
    final pPhoneCtrl = TextEditingController(
      text: existing.primaryContactPhone ?? '',
    );
    final sNameCtrl = TextEditingController(
      text: existing.secondaryContactName ?? '',
    );
    final sPhoneCtrl = TextEditingController(
      text: existing.secondaryContactPhone ?? '',
    );
    final docNameCtrl = TextEditingController(
      text: existing.familyDoctorName ?? '',
    );
    final docPhoneCtrl = TextEditingController(
      text: existing.familyDoctorPhoneNumber ?? '',
    );
    final formKey = GlobalKey<FormState>();

    final ok = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Edit Medical Emergency Profile • ${existing.fullName}',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [
            bloodCtrl,
            allergyCtrl,
            chronicCtrl,
            medsCtrl,
            instructionsCtrl,
            pNameCtrl,
            pPhoneCtrl,
            sNameCtrl,
            sPhoneCtrl,
            docNameCtrl,
            docPhoneCtrl,
          ],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Row(
                  children: [
                    Expanded(
                      child: AppTextField(
                        label: 'Blood Group',
                        controller: bloodCtrl,
                        validator:
                            (v) =>
                                v == null || v.trim().isEmpty
                                    ? 'Required'
                                    : null,
                      ),
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: AppTextField(
                        label: 'Allergies',
                        controller: allergyCtrl,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Chronic Conditions',
                  controller: chronicCtrl,
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Prescribed Medications',
                  controller: medsCtrl,
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Emergency Action Instructions',
                  controller: instructionsCtrl,
                  maxLines: 2,
                ),
                const SizedBox(height: 12),
                Row(
                  children: [
                    Expanded(
                      child: AppTextField(
                        label: 'Primary Contact Name',
                        controller: pNameCtrl,
                      ),
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: AppTextField(
                        label: 'Primary Contact Phone',
                        controller: pPhoneCtrl,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 12),
                Row(
                  children: [
                    Expanded(
                      child: AppTextField(
                        label: 'Secondary Contact Name',
                        controller: sNameCtrl,
                      ),
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: AppTextField(
                        label: 'Secondary Contact Phone',
                        controller: sPhoneCtrl,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 12),
                Row(
                  children: [
                    Expanded(
                      child: AppTextField(
                        label: 'Family Doctor Name',
                        controller: docNameCtrl,
                      ),
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: AppTextField(
                        label: 'Family Doctor Phone',
                        controller: docPhoneCtrl,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 16),
                AppButton(
                  label: 'Save Medical Profile',
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final saved = await model.saveMedicalProfile(
                      profileType: existing.profileType,
                      targetId: existing.targetId,
                      bloodGroup: bloodCtrl.text.trim(),
                      allergies: allergyCtrl.text.trim(),
                      chronicConditions: chronicCtrl.text.trim(),
                      medications: medsCtrl.text.trim(),
                      emergencyInstructions: instructionsCtrl.text.trim(),
                      primaryContactName: pNameCtrl.text.trim(),
                      primaryContactPhone: pPhoneCtrl.text.trim(),
                      secondaryContactName: sNameCtrl.text.trim(),
                      secondaryContactPhone: sPhoneCtrl.text.trim(),
                      familyDoctorName: docNameCtrl.text.trim(),
                      familyDoctorPhoneNumber: docPhoneCtrl.text.trim(),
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
        const SnackBar(content: Text('Medical emergency profile updated.')),
      );
    }
  }

  Future<void> _openMultiTierApprovalSheet(
    BuildContext context,
    CampusOpsViewModel model,
  ) async {
    final titleCtrl = TextEditingController();
    final descCtrl = TextEditingController();
    var tier = MultiTierApprovalTier.principal;
    final formKey = GlobalKey<FormState>();

    final ok = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'New Multi-Tier Approval Request',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [titleCtrl, descCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Text(
                      'Approval Tier',
                      style: Theme.of(ctx).textTheme.labelMedium,
                    ),
                    const SizedBox(height: 6),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        for (final t in const [
                          MultiTierApprovalTier.principal,
                          MultiTierApprovalTier.classTeacher,
                          MultiTierApprovalTier.hr,
                          MultiTierApprovalTier.supervisor,
                        ])
                          ChoiceChip(
                            label: Text(t.label),
                            selected: tier == t,
                            onSelected: (_) => setSheetState(() => tier = t),
                          ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Request Title',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Title is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Details & Justification',
                      controller: descCtrl,
                      maxLines: 3,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Details are required'
                                  : null,
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      label: 'Submit Approval Request',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final saved = await model.createMultiTierApproval(
                          tier: tier,
                          title: titleCtrl.text.trim(),
                          description: descCtrl.text.trim(),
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
        const SnackBar(content: Text('Approval request submitted.')),
      );
    }
  }

  Future<void> _openRejectWithNoteSheet(
    BuildContext context,
    CampusOpsViewModel model,
    MultiTierApprovalItem item,
  ) async {
    final noteCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();

    final ok = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Reject Request • ${item.title}',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [noteCtrl],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AppTextField(
                  label: 'Decision / Follow-Up Note',
                  controller: noteCtrl,
                  maxLines: 2,
                  validator:
                      (v) =>
                          v == null || v.trim().isEmpty
                              ? 'Please provide a brief rejection reason'
                              : null,
                ),
                const SizedBox(height: 16),
                AppButton(
                  label: 'Confirm Rejection',
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final saved = await model.decideMultiTierApproval(
                      item,
                      approved: false,
                      note: noteCtrl.text.trim(),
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
        const SnackBar(content: Text('Request rejected with note.')),
      );
    }
  }

  Future<void> _openHolidaySheet(
    BuildContext context,
    CampusOpsViewModel model,
  ) async {
    final titleCtrl = TextEditingController();
    final descCtrl = TextEditingController();
    final fromCtrl = TextEditingController(text: '2027-02-28');
    final toCtrl = TextEditingController(text: '2027-02-28');
    final formKey = GlobalKey<FormState>();

    final ok = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Add Holiday',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [titleCtrl, descCtrl, fromCtrl, toCtrl],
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
                          v == null || v.trim().isEmpty
                              ? 'Title is required'
                              : null,
                ),
                const SizedBox(height: 12),
                AppTextField(label: 'Description', controller: descCtrl),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'From Date (YYYY-MM-DD)',
                  controller: fromCtrl,
                ),
                const SizedBox(height: 12),
                AppTextField(label: 'To Date (YYYY-MM-DD)', controller: toCtrl),
                const SizedBox(height: 16),
                AppButton(
                  label: 'Save Holiday',
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final saved = await model.createHoliday(
                      title: titleCtrl.text,
                      description: descCtrl.text,
                      fromDate: fromCtrl.text.trim(),
                      toDate: toCtrl.text.trim(),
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
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(const SnackBar(content: Text('Holiday added.')));
    }
  }

  Future<void> _openRequestSheet(
    BuildContext context,
    CampusOpsViewModel model,
  ) async {
    final titleCtrl = TextEditingController();
    final descCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();

    final ok = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'New Principal Request',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [titleCtrl, descCtrl],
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
                          v == null || v.trim().isEmpty
                              ? 'Title is required'
                              : null,
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Description',
                  controller: descCtrl,
                  maxLines: 3,
                  validator:
                      (v) =>
                          v == null || v.trim().isEmpty
                              ? 'Description is required'
                              : null,
                ),
                const SizedBox(height: 16),
                AppButton(
                  label: 'Submit Request',
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final saved = await model.createRequest(
                      title: titleCtrl.text,
                      description: descCtrl.text,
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
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(const SnackBar(content: Text('Request submitted.')));
    }
  }

  Future<void> _openLeaveSheet(
    BuildContext context,
    CampusOpsViewModel model,
  ) async {
    final fallbackTypes = MastersLookup.fallbackItems('leave_type', const [
      ('sick', 'Sick Leave'),
      ('casual', 'Casual Leave'),
      ('earned', 'Earned Leave'),
      ('family', 'Family Emergency'),
      ('official', 'Official Duty'),
    ]);
    final leaveTypes =
        widget.mastersApi != null
            ? await MastersLookup(
              widget.mastersApi!,
            ).getCategory('leave_type', fallback: fallbackTypes)
            : fallbackTypes;
    if (!context.mounted) return;

    var selectedType = leaveTypes.first;
    final titleCtrl = TextEditingController();
    final descCtrl = TextEditingController();
    final startCtrl = TextEditingController(text: '2027-01-12');
    final endCtrl = TextEditingController(text: '2027-01-12');
    final formKey = GlobalKey<FormState>();

    final ok = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Apply for Leave',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [titleCtrl, descCtrl, startCtrl, endCtrl],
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
                        for (final item in leaveTypes)
                          ChoiceChip(
                            label: Text(item.label),
                            selected: selectedType.code == item.code,
                            onSelected:
                                (_) => setSheetState(() => selectedType = item),
                          ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Reason Title',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Title is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Details',
                      controller: descCtrl,
                      maxLines: 2,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Details are required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Start Date (YYYY-MM-DD)',
                      controller: startCtrl,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'End Date (YYYY-MM-DD)',
                      controller: endCtrl,
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      label: 'Submit Leave',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final rawTitle = titleCtrl.text.trim();
                        final titled =
                            rawTitle.toLowerCase().contains(
                                  selectedType.label.toLowerCase(),
                                )
                                ? rawTitle
                                : '[${selectedType.label}] $rawTitle';
                        final saved = await model.createLeave(
                          title: titled,
                          description: descCtrl.text,
                          startDate: startCtrl.text.trim(),
                          endDate: endCtrl.text.trim(),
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
        const SnackBar(content: Text('Leave application submitted.')),
      );
    }
  }

  Future<void> _openEnquirySheet(
    BuildContext context,
    CampusOpsViewModel model,
  ) async {
    final fallbackSources =
        MastersLookup.fallbackItems('enquiry_source', const [
          ('walk_in', 'Walk-in'),
          ('website', 'Website'),
          ('referral', 'Parent Referral'),
          ('phone', 'Phone Call'),
          ('social', 'Social Media'),
        ]);
    final sources =
        widget.mastersApi != null
            ? await MastersLookup(
              widget.mastersApi!,
            ).getCategory('enquiry_source', fallback: fallbackSources)
            : fallbackSources;
    if (!context.mounted) return;

    var selectedSource = sources.first;
    final titleCtrl = TextEditingController();
    final descCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();

    final ok = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'New Enquiry',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [titleCtrl, descCtrl],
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
                        for (final item in sources)
                          ChoiceChip(
                            label: Text(item.label),
                            selected: selectedSource.code == item.code,
                            onSelected:
                                (_) =>
                                    setSheetState(() => selectedSource = item),
                          ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Subject',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Subject is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Message',
                      controller: descCtrl,
                      maxLines: 3,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Message is required'
                                  : null,
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      label: 'Send Enquiry',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final rawDesc = descCtrl.text.trim();
                        final enriched =
                            rawDesc.toLowerCase().contains('source:')
                                ? rawDesc
                                : '$rawDesc\n(Source: ${selectedSource.label})';
                        final saved = await model.createEnquiry(
                          title: titleCtrl.text,
                          description: enriched,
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
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(const SnackBar(content: Text('Enquiry created.')));
    }
  }

  Future<void> _openSupportSheet(
    BuildContext context,
    CampusOpsViewModel model,
  ) async {
    final titleCtrl = TextEditingController();
    final descCtrl = TextEditingController();
    var category = 'founder_desk';
    var urgency = 3;
    final formKey = GlobalKey<FormState>();

    final ok = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'New Founder Support Ticket',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [titleCtrl, descCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Text(
                      'Support Category',
                      style: Theme.of(ctx).textTheme.labelMedium,
                    ),
                    const SizedBox(height: 6),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        for (final cat in const [
                          ('founder_desk', 'Campus Priority Support'),
                          ('technical', 'Technical Help'),
                          ('billing', 'Billing & UPI'),
                        ])
                          ChoiceChip(
                            label: Text(cat.$2),
                            selected: category == cat.$1,
                            onSelected:
                                (_) => setSheetState(() => category = cat.$1),
                          ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    Text(
                      'Priority Level',
                      style: Theme.of(ctx).textTheme.labelMedium,
                    ),
                    const SizedBox(height: 6),
                    Wrap(
                      spacing: 8,
                      children: [
                        for (final p in [1, 2, 3, 4, 5])
                          ChoiceChip(
                            label: Text('P$p'),
                            selected: urgency == p,
                            onSelected: (_) => setSheetState(() => urgency = p),
                          ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Ticket Subject',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Subject is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Issue / Feature Request Details',
                      controller: descCtrl,
                      maxLines: 3,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Description is required'
                                  : null,
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      label: 'Submit Ticket',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final saved = await model.createFounderSupportTicket(
                          title: titleCtrl.text.trim(),
                          description: descCtrl.text.trim(),
                          category: category,
                          urgency: urgency,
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
        const SnackBar(content: Text('Founder support ticket created.')),
      );
    }
  }

  static String _formatSupportRoleLabel(String rawRole) {
    final normalized = rawRole
        .trim()
        .toLowerCase()
        .replaceAll('-', '_')
        .replaceAll(' ', '_');
    if (normalized.isEmpty) return 'Member';
    return switch (normalized) {
      'main_admin' || 'main' || 'super_admin' || 'superadmin' => 'Aya Support',
      'ex_student' || 'exstudent' || 'alumni' => 'Alumni',
      'staff_type_a' ||
      'stafftypea' ||
      'admissions_office' => AyaLabels.roleLabel('staff_type_a'),
      'staff_type_b' ||
      'stafftypeb' ||
      'hr_confidential' => AyaLabels.roleLabel('staff_type_b'),
      'staff_type_c' ||
      'stafftypec' ||
      'accounts_finance' => AyaLabels.roleLabel('staff_type_c'),
      'staff_type_d' ||
      'stafftyped' ||
      'operations_compliance' => AyaLabels.roleLabel('staff_type_d'),
      _ => () {
        for (final role in AyaRole.values) {
          if (role.wireValue == normalized) return role.displayLabel;
        }
        return rawRole;
      }(),
    };
  }
}

class _SheetControllersScope extends StatefulWidget {
  const _SheetControllersScope({
    required this.controllers,
    required this.child,
  });

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_SheetControllersScope> createState() => _SheetControllersScopeState();
}

class _SheetControllersScopeState extends State<_SheetControllersScope> {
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
