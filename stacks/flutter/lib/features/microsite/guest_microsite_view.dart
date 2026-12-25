import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:latlong2/latlong.dart';
import 'package:stacked/stacked.dart';
import 'package:url_launcher/url_launcher.dart';

import '../../app/routes.dart';
import '../../core/auth/auth_api.dart';
import '../../core/auth/role_labels.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/dms/mock_dms_api.dart';
import '../../core/microsite_transit/microsite_transit_api.dart';
import '../../core/microsite_transit/microsite_transit_models.dart';
import '../../core/microsite_transit/mock_microsite_transit_api.dart';
import '../../core/ops/ops_api.dart';
import '../dms/entity_document_vault.dart';
import 'guest_microsite_view_model.dart';

/// Stage 4 (`S4.4`) 14-Tab Public Guest School Microsite, 10 Authenticated CMS
/// Section Editors, and `Main` Super-Admin `Google Schools` Lead Pipeline.
class GuestMicrositeView extends StatefulWidget {
  const GuestMicrositeView({
    required this.authApi,
    this.opsApi,
    this.micrositeTransitApi,
    this.dmsApi,
    this.filePicker,
    this.fileDownloader,
    this.initialGuestSchoolId,
    this.enableNetworkMapTiles,
    this.apiBaseUrl,
    this.diagnostics = const NoopDiagnostics(),
    this.embedded = false,
    super.key,
  });

  final AuthApi authApi;
  final OpsApi? opsApi;
  final MicrositeTransitApi? micrositeTransitApi;
  final DmsApi? dmsApi;
  final FilePickerAdapter? filePicker;
  final FileDownloadAdapter? fileDownloader;
  final int? initialGuestSchoolId;
  final bool? enableNetworkMapTiles;
  final String? apiBaseUrl;
  final Diagnostics diagnostics;
  final bool embedded;

  @override
  State<GuestMicrositeView> createState() => _GuestMicrositeViewState();
}

class _GuestMicrositeViewState extends State<GuestMicrositeView> {
  late final MicrositeTransitApi _micrositeApi =
      widget.micrositeTransitApi ??
      MockMicrositeTransitApi(authApi: widget.authApi);
  late final DmsApi _dmsApi =
      widget.dmsApi ?? MockDmsApi(authApi: widget.authApi);
  late final FilePickerAdapter _filePicker =
      widget.filePicker ?? MemoryFilePickerAdapter();
  late final FileDownloadAdapter _fileDownloader =
      widget.fileDownloader ?? MemoryFileDownloadAdapter();

  final TextEditingController _enqNameCtrl = TextEditingController();
  final TextEditingController _enqContactCtrl = TextEditingController();
  final TextEditingController _enqMessageCtrl = TextEditingController();
  final GlobalKey<FormState> _enquiryFormKey = GlobalKey<FormState>();
  String _selectedEnquiryGrade = 'Grade 5-8';

  String _resolveMediaUrl(String rawUrl) {
    final trimmed = rawUrl.trim();
    if (trimmed.isEmpty) return '';
    if (trimmed.startsWith('http://') || trimmed.startsWith('https://')) {
      return trimmed;
    }
    final configured = (widget.apiBaseUrl ?? '').trim();
    final origin =
        configured.isNotEmpty
            ? configured.replaceAll(RegExp(r'/+$'), '')
            : (kIsWeb ? Uri.base.origin : '');
    if (origin.isEmpty) return trimmed;
    return trimmed.startsWith('/') ? '$origin$trimmed' : '$origin/$trimmed';
  }

  @override
  void dispose() {
    _enqNameCtrl.dispose();
    _enqContactCtrl.dispose();
    _enqMessageCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final routeSchoolArg = ModalRoute.of(context)?.settings.arguments;
    final resolvedInitialId =
        widget.initialGuestSchoolId ??
        (routeSchoolArg is int ? routeSchoolArg : null);

    return ViewModelBuilder<GuestMicrositeViewModel>.reactive(
      viewModelBuilder:
          () => GuestMicrositeViewModel(
            authApi: widget.authApi,
            micrositeTransitApi: _micrositeApi,
            diagnostics: widget.diagnostics,
            initialGuestSchoolId: resolvedInitialId,
          ),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        final ms = model.microsite;
        final title =
            model.showGoogleLeadsPipeline
                ? 'Google Schools Lead Pipeline'
                : (ms?.home.title.isNotEmpty == true
                    ? ms!.home.title
                    : 'School Microsite');

        return AppPageScaffold(
          appBar: widget.embedded ? null : AppBar(title: Text(title)),
          title: widget.embedded ? title : null,
          subtitle:
              model.showGoogleLeadsPipeline
                  ? 'Super-Admin prospect pipeline: Discovered -> Contacted -> Demo Scheduled -> Onboarded'
                  : 'Public campus profile, admissions desk, parent reviews, and academic results',
          onRefresh: model.load,
          actions: [
            if (model.isMainAdmin)
              AppButton(
                label:
                    model.showGoogleLeadsPipeline
                        ? 'Back to School Page'
                        : 'Google Schools Leads',
                icon:
                    model.showGoogleLeadsPipeline
                        ? Icons.school_outlined
                        : Icons.travel_explore_outlined,
                variant: AppButtonVariant.outlined,
                onPressed:
                    () => unawaited(
                      model.toggleGoogleLeadsPipeline(
                        !model.showGoogleLeadsPipeline,
                      ),
                    ),
              ),
            if (model.showGoogleLeadsPipeline && model.isMainAdmin)
              AppButton(
                label: 'Add Prospect School',
                icon: Icons.add_business_outlined,
                onPressed: () => unawaited(_openAddGoogleLeadSheet(model)),
              ),
            if (!model.showGoogleLeadsPipeline && model.canEditCms)
              AppButton(
                label: 'Edit School Page',
                icon: Icons.edit_note_outlined,
                onPressed:
                    () => unawaited(
                      _openCmsEditorSheet(model, model.defaultCmsSection),
                    ),
              ),
          ],
          body: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              if (model.errorMessage != null)
                AppErrorState(
                  title: 'Microsite unavailable',
                  message: model.errorMessage!,
                  onRetry: model.load,
                )
              else if (model.isBusy && !model.hasLoaded)
                const AppSkeletonList(label: 'Loading school profile')
              else if (model.showGoogleLeadsPipeline && model.isMainAdmin)
                _buildGoogleLeadsPipeline(context, model)
              else if (ms != null) ...[
                _buildSchoolSelectorStrip(context, model),
                const SizedBox(height: 12),
                _build14TabSelector(context, model),
                const SizedBox(height: 16),
                _buildActiveMicrositeTab(context, model, ms),
              ],
            ],
          ),
        );
      },
    );
  }

  Widget _buildSchoolSelectorStrip(
    BuildContext context,
    GuestMicrositeViewModel model,
  ) {
    if (model.availableSchools.isEmpty) return const SizedBox.shrink();
    final scheme = Theme.of(context).colorScheme;
    return Card(
      color: scheme.surfaceContainerLow,
      child: Padding(
        padding: const EdgeInsets.all(12),
        child: Wrap(
          spacing: 8,
          runSpacing: 8,
          crossAxisAlignment: WrapCrossAlignment.center,
          children: [
            Icon(Icons.domain_outlined, size: 18, color: scheme.primary),
            Text(
              'Campus:',
              style: Theme.of(
                context,
              ).textTheme.labelLarge?.copyWith(fontWeight: FontWeight.w700),
            ),
            for (final pin in model.availableSchools)
              ChoiceChip(
                key: ValueKey<String>(
                  'microsite_school_chip_${pin.guestSchoolId}',
                ),
                label: Text(
                  pin.city != null && pin.city!.isNotEmpty
                      ? '${pin.title} (${pin.city})'
                      : pin.title,
                ),
                selected: model.selectedGuestSchoolId == pin.guestSchoolId,
                onSelected:
                    model.isBusy
                        ? null
                        : (_) =>
                            unawaited(model.selectSchool(pin.guestSchoolId)),
              ),
          ],
        ),
      ),
    );
  }

  static const List<GuestMicrositeTab> _primaryTabs = <GuestMicrositeTab>[
    GuestMicrositeTab.home,
    GuestMicrositeTab.coursesFees,
    GuestMicrositeTab.results,
    GuestMicrositeTab.gallery,
    GuestMicrositeTab.reviews,
    GuestMicrositeTab.locationMap,
    GuestMicrositeTab.contact,
  ];

  static final List<GuestMicrositeTab> _overflowTabs = <GuestMicrositeTab>[
    for (final tab in GuestMicrositeTab.values)
      if (!_primaryTabs.contains(tab) && tab != GuestMicrositeTab.enquireNow)
        tab,
  ];

  Widget _build14TabSelector(
    BuildContext context,
    GuestMicrositeViewModel model,
  ) {
    final overflowSelected = _overflowTabs.contains(model.activeTab);
    final tabChips = <Widget>[
      for (final tab in _primaryTabs)
        ChoiceChip(
          key: ValueKey<String>('microsite_tab_${tab.name}'),
          label: Text(tab.label),
          selected: model.activeTab == tab,
          onSelected: (_) => model.setTab(tab),
        ),
      PopupMenuButton<GuestMicrositeTab>(
        tooltip: 'More school sections',
        onSelected: model.setTab,
        itemBuilder:
            (ctx) => [
              for (final tab in _overflowTabs)
                PopupMenuItem<GuestMicrositeTab>(
                  value: tab,
                  child: Text(tab.label),
                ),
            ],
        child: IgnorePointer(
          child: ChoiceChip(
            label: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(overflowSelected ? model.activeTab.label : 'More'),
                const SizedBox(width: 2),
                const Icon(Icons.arrow_drop_down, size: 16),
              ],
            ),
            selected: overflowSelected,
            onSelected: (_) {},
          ),
        ),
      ),
    ];
    final enquireButton = FilledButton.icon(
      key: const ValueKey<String>('microsite_tab_enquireNow'),
      style: FilledButton.styleFrom(
        visualDensity: VisualDensity.compact,
        padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 8),
      ),
      onPressed: () => model.setTab(GuestMicrositeTab.enquireNow),
      icon: const Icon(Icons.send_outlined, size: 16),
      label: const Text('Enquire Now'),
    );

    return LayoutBuilder(
      builder: (context, constraints) {
        if (constraints.maxWidth >= 900) {
          return Row(
            children: [
              Expanded(
                child: SingleChildScrollView(
                  scrollDirection: Axis.horizontal,
                  child: Row(
                    children: [
                      for (var i = 0; i < tabChips.length; i++) ...[
                        tabChips[i],
                        if (i < tabChips.length - 1) const SizedBox(width: 8),
                      ],
                    ],
                  ),
                ),
              ),
              const SizedBox(width: 12),
              enquireButton,
            ],
          );
        }
        return Wrap(
          spacing: 8,
          runSpacing: 8,
          crossAxisAlignment: WrapCrossAlignment.center,
          children: [...tabChips, enquireButton],
        );
      },
    );
  }

  Widget _buildActiveMicrositeTab(
    BuildContext context,
    GuestMicrositeViewModel model,
    GuestSchoolMicrosite ms,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    switch (model.activeTab) {
      case GuestMicrositeTab.home:
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Card(
              color: scheme.primaryContainer,
              child: Padding(
                padding: const EdgeInsets.all(20),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        if (ms.home.isPrime)
                          const AppStatusBadge(
                            label: 'Verified School',
                            tone: AppStatusTone.primary,
                            icon: Icons.verified_outlined,
                          ),
                        if (ms.home.board != null && ms.home.board!.isNotEmpty)
                          AppStatusBadge(
                            label: ms.home.board!,
                            tone: AppStatusTone.neutral,
                          ),
                        if (ms.home.city != null && ms.home.city!.isNotEmpty)
                          AppStatusBadge(
                            label: ms.home.city!,
                            tone: AppStatusTone.neutral,
                            icon: Icons.place_outlined,
                          ),
                        if (ms.home.feeBand != null &&
                            ms.home.feeBand!.isNotEmpty)
                          AppStatusBadge(
                            label: ms.home.feeBand!,
                            tone: AppStatusTone.neutral,
                          ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    Text(
                      '${ms.home.title} (${ms.home.abb})',
                      style: theme.textTheme.headlineSmall?.copyWith(
                        color: scheme.onPrimaryContainer,
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 8),
                    Text(
                      ms.home.description,
                      style: theme.textTheme.bodyLarge?.copyWith(
                        color: scheme.onPrimaryContainer,
                      ),
                    ),
                    const SizedBox(height: 16),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        AppButton(
                          label: 'Admissions Enquiry',
                          icon: Icons.send_outlined,
                          onPressed:
                              () => model.setTab(GuestMicrositeTab.enquireNow),
                        ),
                        AppButton(
                          label: 'View Campus Map',
                          icon: Icons.map_outlined,
                          variant: AppButtonVariant.outlined,
                          onPressed:
                              () => model.setTab(GuestMicrositeTab.locationMap),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 16),
            const AppSectionHeader(
              title: 'Campus Highlights',
              subtitle: 'Facilities, labs, and signature student programs',
            ),
            const SizedBox(height: 8),
            if (ms.home.highlights.isEmpty)
              const AppEmptyState(
                title: 'No highlights published yet',
                message: 'School administrators can add highlights via CMS.',
                icon: Icons.auto_awesome_outlined,
              )
            else
              for (final h in ms.home.highlights) ...[
                Card(
                  child: ListTile(
                    leading: Icon(
                      Icons.auto_awesome_outlined,
                      color: scheme.primary,
                    ),
                    title: Text(h.title),
                    subtitle: Text(h.description),
                  ),
                ),
                const SizedBox(height: 8),
              ],
          ],
        );

      case GuestMicrositeTab.founders:
        if (ms.founders.isEmpty) {
          return const AppEmptyState(
            title: 'Founders profile coming soon',
            message: 'Founding trustee profiles appear here once published.',
            icon: Icons.account_balance_outlined,
          );
        }
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            for (final f in ms.founders) ...[
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        f.name,
                        style: theme.textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                      Text(
                        f.title,
                        style: theme.textTheme.labelLarge?.copyWith(
                          color: scheme.primary,
                        ),
                      ),
                      if (f.description.isNotEmpty) ...[
                        const SizedBox(height: 8),
                        Text(f.description),
                      ],
                      if (f.message.isNotEmpty) ...[
                        const SizedBox(height: 12),
                        DecoratedBox(
                          decoration: BoxDecoration(
                            color: scheme.surfaceContainerLow,
                            borderRadius: BorderRadius.circular(12),
                            border: Border.all(color: scheme.outlineVariant),
                          ),
                          child: Padding(
                            padding: const EdgeInsets.all(12),
                            child: Text(
                              '"${f.message}"',
                              style: theme.textTheme.bodyMedium?.copyWith(
                                fontStyle: FontStyle.italic,
                              ),
                            ),
                          ),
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

      case GuestMicrositeTab.principal:
        if (ms.principals.isEmpty) {
          return const AppEmptyState(
            title: 'Principal desk coming soon',
            message: 'The principal welcome letter appears here.',
            icon: Icons.school_outlined,
          );
        }
        return Column(
          children: [
            for (final p in ms.principals) ...[
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Row(
                        children: [
                          AppRoleAvatar(
                            name: p.name,
                            role: AyaRoleThemeId.principal,
                          ),
                          const SizedBox(width: 12),
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  p.name,
                                  style: theme.textTheme.titleMedium?.copyWith(
                                    fontWeight: FontWeight.w700,
                                  ),
                                ),
                                Text(
                                  p.title,
                                  style: theme.textTheme.bodySmall?.copyWith(
                                    color: scheme.onSurfaceVariant,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ],
                      ),
                      if (p.description.isNotEmpty) ...[
                        const SizedBox(height: 12),
                        Text(p.description),
                      ],
                      if (p.message.isNotEmpty) ...[
                        const SizedBox(height: 12),
                        Text(
                          '"${p.message}"',
                          style: theme.textTheme.bodyLarge?.copyWith(
                            fontWeight: FontWeight.w500,
                          ),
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

      case GuestMicrositeTab.teachers:
        if (ms.teachers.isEmpty) {
          return const AppEmptyState(
            title: 'No faculty showcase entries yet',
            message: 'Public educator profiles appear here.',
            icon: Icons.co_present_outlined,
          );
        }
        return Column(
          children: [
            for (final t in ms.teachers) ...[
              Card(
                child: ListTile(
                  leading: AppRoleAvatar(
                    name: t.name,
                    role: AyaRoleThemeId.teacher,
                  ),
                  title: Text(t.name),
                  subtitle: Text(
                    '${t.title}${t.description.isNotEmpty ? ' • ${t.description}' : ''}',
                  ),
                ),
              ),
              const SizedBox(height: 8),
            ],
          ],
        );

      case GuestMicrositeTab.staff:
        if (ms.staff.isEmpty) {
          return const AppEmptyState(
            title: 'No campus coordinators published yet',
            message:
                'Admissions, library, and safety coordinators appear here.',
            icon: Icons.badge_outlined,
          );
        }
        return Column(
          children: [
            for (final s in ms.staff) ...[
              Card(
                child: ListTile(
                  leading: AppRoleAvatar(
                    name: s.name,
                    role: AyaRoleThemeId.staff,
                  ),
                  title: Text(s.name),
                  subtitle: Text(
                    '${s.title}${s.description.isNotEmpty ? ' • ${s.description}' : ''}',
                  ),
                ),
              ),
              const SizedBox(height: 8),
            ],
          ],
        );

      case GuestMicrositeTab.alumni:
        if (ms.alumni.isEmpty) {
          return const AppEmptyState(
            title: 'No alumni stories published yet',
            message: 'Featured graduate milestones appear here.',
            icon: Icons.workspace_premium_outlined,
          );
        }
        return Column(
          children: [
            for (final a in ms.alumni) ...[
              Card(
                child: ListTile(
                  leading: Icon(
                    Icons.workspace_premium_outlined,
                    color: scheme.primary,
                  ),
                  title: Text(a.name),
                  subtitle: Text(
                    '${a.occupation}${a.description.isNotEmpty ? '\n${a.description}' : ''}',
                  ),
                  isThreeLine: a.description.isNotEmpty,
                  trailing:
                      a.batch != null
                          ? AppStatusBadge(
                            label: 'Class of ${a.batch}',
                            tone: AppStatusTone.primary,
                          )
                          : null,
                ),
              ),
              const SizedBox(height: 8),
            ],
          ],
        );

      case GuestMicrositeTab.coursesFees:
        final cf = ms.coursesAndFees;
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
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
                        if (cf.board != null)
                          AppStatusBadge(
                            label: 'Board: ${cf.board}',
                            tone: AppStatusTone.primary,
                          ),
                        if (cf.feeBand != null)
                          AppStatusBadge(
                            label: cf.feeBand!,
                            tone: AppStatusTone.neutral,
                          ),
                      ],
                    ),
                    if (cf.overviewNote != null &&
                        cf.overviewNote!.isNotEmpty) ...[
                      const SizedBox(height: 12),
                      Text(cf.overviewNote!),
                    ],
                    if (cf.offeredStreams.isNotEmpty) ...[
                      const SizedBox(height: 12),
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        children: [
                          for (final stream in cf.offeredStreams)
                            Chip(label: Text(stream)),
                        ],
                      ),
                    ],
                  ],
                ),
              ),
            ),
            const SizedBox(height: 12),
            if (cf.publicFeePlans.isEmpty)
              const AppEmptyState(
                title: 'Contact admissions for detailed fee plans',
                message:
                    'Submit an enquiry in Contact & Admissions for grade-wise fee schedules.',
                icon: Icons.payments_outlined,
              )
            else
              for (final plan in cf.publicFeePlans) ...[
                Card(
                  child: ListTile(
                    leading: Icon(
                      Icons.account_balance_wallet_outlined,
                      color: scheme.primary,
                    ),
                    title: Text(plan.title),
                    subtitle: Text(
                      '${plan.description} • ${plan.installments} installments',
                    ),
                    trailing: AppStatusBadge(
                      label: AyaLabels.formatIndianCurrency(
                        plan.annualTotalInr,
                        suffix: '/yr',
                      ),
                      tone: AppStatusTone.primary,
                    ),
                  ),
                ),
                const SizedBox(height: 8),
              ],
          ],
        );

      case GuestMicrositeTab.results:
        if (ms.results.isEmpty) {
          return const AppEmptyState(
            title: 'No aggregate results published yet',
            message: 'Board examination summaries appear here.',
            icon: Icons.emoji_events_outlined,
          );
        }
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            for (final r in ms.results) ...[
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        r.title,
                        style: theme.textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                      const SizedBox(height: 12),
                      Wrap(
                        spacing: 12,
                        runSpacing: 8,
                        children: [
                          if (r.overallAverage != null)
                            AppStatusBadge(
                              label: 'School Avg: ${r.overallAverage}%',
                              tone: AppStatusTone.primary,
                            ),
                          if (r.overallFirst != null)
                            AppStatusBadge(
                              label: '1st Topper: ${r.overallFirst}%',
                              tone: AppStatusTone.neutral,
                            ),
                          if (r.overallSecond != null)
                            AppStatusBadge(
                              label: '2nd Topper: ${r.overallSecond}%',
                              tone: AppStatusTone.neutral,
                            ),
                          if (r.overallThird != null)
                            AppStatusBadge(
                              label: '3rd Topper: ${r.overallThird}%',
                              tone: AppStatusTone.neutral,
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
        );

      case GuestMicrositeTab.gallery:
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            if (ms.gallery.isEmpty)
              const AppEmptyState(
                title: 'No campus gallery items yet',
                message: 'Photos of labs, events, and sports appear here.',
                icon: Icons.photo_library_outlined,
              )
            else
              for (final g in ms.gallery) ...[
                Card(
                  child: ListTile(
                    leading:
                        g.previewUrl != null && g.previewUrl!.trim().isNotEmpty
                            ? ClipRRect(
                              borderRadius: BorderRadius.circular(8),
                              child: Image.network(
                                _resolveMediaUrl(g.previewUrl!),
                                width: 48,
                                height: 48,
                                fit: BoxFit.cover,
                                errorBuilder:
                                    (_, __, ___) => Icon(
                                      Icons.photo_camera_back_outlined,
                                      color: scheme.primary,
                                    ),
                              ),
                            )
                            : Icon(
                              Icons.photo_camera_back_outlined,
                              color: scheme.primary,
                            ),
                    title: Text(g.title),
                    subtitle: Text(g.description),
                  ),
                ),
                const SizedBox(height: 8),
              ],
            if (model.isSignedIn &&
                widget
                        .authApi
                        .currentSession
                        ?.activeContext
                        .role
                        .isAdminOrPrincipal ==
                    true &&
                ms.schoolId != null) ...[
              const SizedBox(height: 12),
              EntityDocumentVault(
                authApi: widget.authApi,
                dmsApi: _dmsApi,
                filePicker: _filePicker,
                fileDownloader: _fileDownloader,
                entityType: 'gallery',
                entityId: ms.schoolId!,
                entityLabel: 'Campus Brochure & Gallery Vault',
                defaultScope: DmsVisibilityScope.school,
                diagnostics: widget.diagnostics,
              ),
            ],
          ],
        );

      case GuestMicrositeTab.reviews:
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Expanded(
                  child: Text(
                    'Community Sentiment (${ms.reviews.reviewCount} verified reviews)',
                    style: theme.textTheme.titleMedium?.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                ),
                if (model.isSignedIn)
                  AppButton(
                    label: 'Write Review',
                    icon: Icons.rate_review_outlined,
                    onPressed: () => unawaited(_openWriteReviewSheet(model)),
                  ),
              ],
            ),
            const SizedBox(height: 12),
            AppSmileRatingBar.distribution(
              counts: ms.reviews.distributionCounts,
              semanticLabel: 'School review rating distribution',
            ),
            const SizedBox(height: 12),
            if (ms.reviews.items.isEmpty)
              const AppEmptyState(
                title: 'No parent reviews yet',
                message: 'Verified community members can share feedback.',
                icon: Icons.reviews_outlined,
              )
            else
              for (final rev in ms.reviews.items) ...[
                Card(
                  child: ListTile(
                    leading: CircleAvatar(
                      backgroundColor: scheme.primaryContainer,
                      foregroundColor: scheme.onPrimaryContainer,
                      child: Semantics(
                        label: '${rev.stars} out of 5 stars',
                        excludeSemantics: true,
                        child: Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            Text('${rev.stars}'),
                            const SizedBox(width: 2),
                            const Icon(Icons.star_rounded, size: 14),
                          ],
                        ),
                      ),
                    ),
                    title: Text(rev.title),
                    subtitle: Text(
                      '${rev.description}\n— ${rev.reviewerDisplayName}',
                    ),
                    isThreeLine: true,
                  ),
                ),
                const SizedBox(height: 8),
              ],
          ],
        );

      case GuestMicrositeTab.vacancies:
        if (ms.vacancies.isEmpty) {
          return const AppEmptyState(
            title: 'No open vacancies right now',
            message: 'Teaching and campus career openings appear here.',
            icon: Icons.work_outline_rounded,
          );
        }
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            for (final v in ms.vacancies) ...[
              Card(
                child: ListTile(
                  leading: Icon(
                    Icons.work_outline_rounded,
                    color: scheme.primary,
                  ),
                  title: Text(v.title),
                  subtitle: Text(
                    '${v.employmentType} • ${v.experienceYears}+ yrs exp${v.salaryRange != null ? ' • ${v.salaryRange}' : ''}\n${v.description}',
                  ),
                  isThreeLine: true,
                  trailing:
                      model.isSignedIn
                          ? OutlinedButton(
                            onPressed:
                                () => unawaited(
                                  Navigator.of(
                                    context,
                                  ).pushNamed(AppRoutes.vacancies),
                                ),
                            child: const Text('Apply'),
                          )
                          : null,
                ),
              ),
              const SizedBox(height: 8),
            ],
          ],
        );

      case GuestMicrositeTab.locationMap:
        final loc = ms.locationMap;
        final center = LatLng(loc.lat ?? 18.5204, loc.lng ?? 73.8567);
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Card(
              clipBehavior: Clip.antiAlias,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  SizedBox(
                    height: 300,
                    child: FlutterMap(
                      key: ValueKey<String>(
                        'microsite_location_map_${ms.guestSchoolId}',
                      ),
                      options: MapOptions(
                        initialCenter: center,
                        initialZoom: 14.0,
                        backgroundColor: scheme.surfaceContainerLowest,
                      ),
                      children: [
                        TileLayer(
                          urlTemplate: MapTileConfig.effectiveTileLayerUrl(
                            apiProvidedTemplate: loc.tileUrlTemplate,
                            enableNetworkMapTiles: widget.enableNetworkMapTiles,
                          ),
                          userAgentPackageName:
                              MapTileConfig.userAgentPackageName,
                          tileProvider: MapTileConfig.createTileProvider(
                            enableNetworkMapTiles: widget.enableNetworkMapTiles,
                          ),
                        ),
                        MarkerLayer(
                          markers: [
                            Marker(
                              point: center,
                              width: 52,
                              height: 52,
                              child: DecoratedBox(
                                decoration: BoxDecoration(
                                  color: scheme.primary,
                                  shape: BoxShape.circle,
                                  border: Border.all(
                                    color: scheme.onPrimary,
                                    width: 2,
                                  ),
                                ),
                                child: Icon(
                                  Icons.school_rounded,
                                  color: scheme.onPrimary,
                                  size: 24,
                                ),
                              ),
                            ),
                          ],
                        ),
                      ],
                    ),
                  ),
                  Padding(
                    padding: const EdgeInsets.all(16),
                    child: Wrap(
                      alignment: WrapAlignment.spaceBetween,
                      crossAxisAlignment: WrapCrossAlignment.center,
                      spacing: 12,
                      runSpacing: 8,
                      children: [
                        Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              loc.address ?? ms.home.title,
                              style: theme.textTheme.titleSmall?.copyWith(
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                            Text(
                              'Coordinates: ${center.latitude.toStringAsFixed(4)}, ${center.longitude.toStringAsFixed(4)} • ${loc.tileAttribution}',
                              style: theme.textTheme.bodySmall?.copyWith(
                                color: scheme.onSurfaceVariant,
                              ),
                            ),
                          ],
                        ),
                        OutlinedButton.icon(
                          onPressed:
                              () => unawaited(
                                Navigator.of(
                                  context,
                                ).pushNamed(AppRoutes.transitMap),
                              ),
                          icon: const Icon(Icons.explore_outlined, size: 18),
                          label: const Text('Explore All Schools Map'),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ],
        );

      case GuestMicrositeTab.contact:
        final c = ms.contact;
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      'Campus Office & Admissions Desk',
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 12),
                    if (c.address != null)
                      ListTile(
                        contentPadding: EdgeInsets.zero,
                        leading: const Icon(Icons.place_outlined),
                        title: const Text('Address'),
                        subtitle: Text(c.address!),
                      ),
                    if (c.phone != null)
                      ListTile(
                        contentPadding: EdgeInsets.zero,
                        leading: const Icon(Icons.call_outlined),
                        title: const Text('Phone'),
                        subtitle: Text(c.phone!),
                      ),
                    if (c.email != null)
                      ListTile(
                        contentPadding: EdgeInsets.zero,
                        leading: const Icon(Icons.mail_outline),
                        title: const Text('Public Email'),
                        subtitle: Text(c.email!),
                      ),
                    if (c.officeHours != null)
                      ListTile(
                        contentPadding: EdgeInsets.zero,
                        leading: const Icon(Icons.schedule_outlined),
                        title: const Text('Office Hours'),
                        subtitle: Text(c.officeHours!),
                      ),
                    const SizedBox(height: 12),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        if (c.phone != null && c.phone!.trim().isNotEmpty)
                          OutlinedButton.icon(
                            onPressed: () {
                              final cleanPhone = c.phone!.replaceAll(
                                RegExp(r'[^+\d]'),
                                '',
                              );
                              unawaited(
                                launchUrl(
                                  Uri(scheme: 'tel', path: cleanPhone),
                                  mode: LaunchMode.externalApplication,
                                ),
                              );
                            },
                            icon: const Icon(Icons.call_outlined, size: 18),
                            label: const Text('Call'),
                          ),
                        OutlinedButton.icon(
                          onPressed: () {
                            final msg =
                                'Hello, I would like to enquire about admissions at ${ms.home.title}.';
                            final uri = Uri.https('wa.me', '/', {'text': msg});
                            unawaited(
                              launchUrl(
                                uri,
                                mode: LaunchMode.externalApplication,
                                webOnlyWindowName: '_blank',
                              ),
                            );
                          },
                          icon: const Icon(Icons.chat_outlined, size: 18),
                          label: const Text('WhatsApp'),
                        ),
                        OutlinedButton.icon(
                          onPressed: () {
                            final lat = ms.locationMap.lat ?? 19.1197;
                            final lng = ms.locationMap.lng ?? 72.9051;
                            final uri = Uri.https(
                              'www.google.com',
                              '/maps/search/',
                              {'api': '1', 'query': '$lat,$lng'},
                            );
                            unawaited(
                              launchUrl(
                                uri,
                                mode: LaunchMode.externalApplication,
                                webOnlyWindowName: '_blank',
                              ),
                            );
                          },
                          icon: const Icon(Icons.directions_outlined, size: 18),
                          label: const Text('Directions'),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
            if (c.contacts.isNotEmpty) ...[
              const SizedBox(height: 12),
              for (final entry in c.contacts) ...[
                Card(
                  child: ListTile(
                    leading: const Icon(Icons.support_agent_outlined),
                    title: Text(entry.name),
                    subtitle: Text(entry.description),
                    trailing: AppStatusBadge(
                      label: entry.type,
                      tone: AppStatusTone.neutral,
                    ),
                  ),
                ),
                const SizedBox(height: 8),
              ],
            ],
          ],
        );

      case GuestMicrositeTab.enquireNow:
        final cfg = ms.enquireConfig;
        final grades = cfg.supportedGrades;
        if (grades.isNotEmpty && !grades.contains(_selectedEnquiryGrade)) {
          _selectedEnquiryGrade = grades.first;
        }
        return Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            if (model.latestEnquiryReceipt != null) ...[
              AppComplianceBanner(
                title:
                    'Enquiry #${model.latestEnquiryReceipt!.enquiryId} Received',
                message:
                    'Thank you, ${model.latestEnquiryReceipt!.inquirerName}. Our admissions team responds within ${cfg.responseSlaHours} hours.',
                urgency: AppExpiryUrgency.valid,
              ),
              const SizedBox(height: 16),
            ],
            Card(
              child: Padding(
                padding: const EdgeInsets.all(20),
                child: Form(
                  key: _enquiryFormKey,
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      Text(
                        'Admissions & Campus Visit Enquiry',
                        style: theme.textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                      const SizedBox(height: 4),
                      Text(
                        'Direct inquiry to ${ms.home.title} • Typical response within ${cfg.responseSlaHours} hours.',
                        style: theme.textTheme.bodySmall?.copyWith(
                          color: scheme.onSurfaceVariant,
                        ),
                      ),
                      const SizedBox(height: 16),
                      AppTextField(
                        label: 'Parent / Visitor Full Name',
                        controller: _enqNameCtrl,
                        validator:
                            (v) =>
                                v == null || v.trim().isEmpty
                                    ? 'Enter your name'
                                    : null,
                      ),
                      const SizedBox(height: 12),
                      AppTextField(
                        label: 'Email or Mobile Phone',
                        controller: _enqContactCtrl,
                        validator:
                            (v) =>
                                v == null || v.trim().isEmpty
                                    ? 'Enter email or phone so admissions can reply'
                                    : null,
                      ),
                      const SizedBox(height: 12),
                      Text(
                        'Target Grade Group',
                        style: theme.textTheme.labelLarge,
                      ),
                      const SizedBox(height: 8),
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        children: [
                          for (final g in grades)
                            ChoiceChip(
                              label: Text(g),
                              selected: _selectedEnquiryGrade == g,
                              onSelected:
                                  (_) =>
                                      setState(() => _selectedEnquiryGrade = g),
                            ),
                        ],
                      ),
                      const SizedBox(height: 12),
                      AppTextField(
                        label: 'Questions or Preferred Visit Day',
                        controller: _enqMessageCtrl,
                        maxLines: 3,
                        validator:
                            (v) =>
                                v == null || v.trim().isEmpty
                                    ? 'Enter a brief enquiry message'
                                    : null,
                      ),
                      const SizedBox(height: 16),
                      AppButton(
                        label: 'Submit Admission Enquiry',
                        icon: Icons.send_rounded,
                        isBusy: model.isSaving,
                        expand: true,
                        onPressed: () async {
                          if (!_enquiryFormKey.currentState!.validate()) return;
                          final contact = _enqContactCtrl.text.trim();
                          final isEmail = contact.contains('@');
                          final receipt = await model.submitPublicEnquiry(
                            inquirerName: _enqNameCtrl.text.trim(),
                            inquirerEmail: isEmail ? contact : null,
                            inquirerPhone: isEmail ? null : contact,
                            targetGrade: _selectedEnquiryGrade,
                            description: _enqMessageCtrl.text.trim(),
                          );
                          if (receipt != null && context.mounted) {
                            _enqMessageCtrl.clear();
                            ScaffoldMessenger.of(context).showSnackBar(
                              SnackBar(
                                content: Text(
                                  'Admission enquiry #${receipt.enquiryId} submitted.',
                                ),
                              ),
                            );
                          }
                        },
                      ),
                    ],
                  ),
                ),
              ),
            ),
          ],
        );
    }
  }

  Widget _buildGoogleLeadsPipeline(
    BuildContext context,
    GuestMicrositeViewModel model,
  ) {
    final theme = Theme.of(context);
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            ChoiceChip(
              label: const Text('All Stages'),
              selected: model.leadStatusFilter == null,
              onSelected:
                  (_) => unawaited(model.setLeadFilter(clearStatus: true)),
            ),
            for (final stage in GoogleSchoolLeadStatus.values)
              ChoiceChip(
                label: Text(stage.label),
                selected: model.leadStatusFilter == stage,
                onSelected:
                    (_) => unawaited(model.setLeadFilter(status: stage)),
              ),
          ],
        ),
        const SizedBox(height: 16),
        if (model.googleLeads.isEmpty)
          const AppEmptyState(
            title: 'No prospect schools in this stage',
            message: 'Add a prospect school to track outreach and onboarding.',
            icon: Icons.travel_explore_outlined,
          )
        else
          for (final lead in model.googleLeads) ...[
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
                            '${lead.schoolName} (${lead.city})',
                            style: theme.textTheme.titleMedium?.copyWith(
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                        ),
                        AppStatusBadge(
                          label: lead.leadStatus.label,
                          tone:
                              lead.leadStatus ==
                                      GoogleSchoolLeadStatus.onboarded
                                  ? AppStatusTone.primary
                                  : AppStatusTone.warning,
                        ),
                      ],
                    ),
                    if (lead.address != null || lead.phone != null) ...[
                      const SizedBox(height: 4),
                      Text(
                        [
                          if (lead.address != null) lead.address!,
                          if (lead.phone != null) lead.phone!,
                        ].join(' • '),
                      ),
                    ],
                    if (lead.notes != null && lead.notes!.isNotEmpty) ...[
                      const SizedBox(height: 6),
                      Text(lead.notes!, style: theme.textTheme.bodySmall),
                    ],
                    if (lead.leadStatus.nextStage != null) ...[
                      const SizedBox(height: 12),
                      OutlinedButton.icon(
                        onPressed:
                            model.isSaving
                                ? null
                                : () => unawaited(
                                  model.advanceGoogleLeadStatus(
                                    lead.leadId,
                                    lead.leadStatus.nextStage!,
                                  ),
                                ),
                        icon: const Icon(Icons.arrow_forward_rounded, size: 16),
                        label: Text(
                          'Advance to ${lead.leadStatus.nextStage!.label}',
                        ),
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

  Future<void> _openWriteReviewSheet(GuestMicrositeViewModel model) async {
    final titleCtrl = TextEditingController();
    final descCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();
    var selectedStars = 5;

    final saved = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Write School Review',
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
                    AppSmileRatingBar(
                      selectedRating: selectedStars,
                      semanticLabel: 'Select your rating from 1 to 5',
                      onRatingChanged:
                          (val) => setSheetState(() => selectedStars = val),
                    ),
                    const SizedBox(height: 16),
                    AppTextField(
                      label: 'Review Headline',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Headline is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Your Experience',
                      controller: descCtrl,
                      maxLines: 3,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Review details are required'
                                  : null,
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      label: 'Publish Verified Review',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final ok = await model.submitReview(
                          stars: selectedStars,
                          title: titleCtrl.text.trim(),
                          description: descCtrl.text.trim(),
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

    if (saved == true && mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Review published to microsite.')),
      );
    }
  }

  Future<void> _openCmsEditorSheet(
    GuestMicrositeViewModel model,
    MicrositeCmsSection initialSection,
  ) async {
    final ms = model.microsite;
    if (ms == null) return;

    var activeSection = initialSection;
    final primaryCtrl = TextEditingController();
    final secondaryCtrl = TextEditingController();
    final detailCtrl = TextEditingController();
    final extraCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();

    void populateForSection(MicrositeCmsSection sec) {
      switch (sec) {
        case MicrositeCmsSection.home:
          primaryCtrl.text =
              ms.home.highlights.firstOrNull?.title ?? 'Campus Highlight';
          secondaryCtrl.text = ms.home.description;
          detailCtrl.text =
              ms.home.highlights.firstOrNull?.description ??
              'Hands-on STEM & arts learning';
          extraCtrl.text = '';
        case MicrositeCmsSection.founders:
          final f = ms.founders.firstOrNull;
          primaryCtrl.text = f?.name ?? 'Founding Trustee';
          secondaryCtrl.text = f?.title ?? 'Chair';
          detailCtrl.text = f?.description ?? '';
          extraCtrl.text = f?.message ?? '';
        case MicrositeCmsSection.principal:
          final p = ms.principals.firstOrNull;
          primaryCtrl.text = p?.name ?? 'Campus Principal';
          secondaryCtrl.text = p?.title ?? 'Principal';
          detailCtrl.text = p?.description ?? '';
          extraCtrl.text = p?.message ?? '';
        case MicrositeCmsSection.teachers:
          final t = ms.teachers.firstOrNull;
          primaryCtrl.text = t?.name ?? 'Senior Educator';
          secondaryCtrl.text = t?.title ?? 'Faculty Lead';
          detailCtrl.text = t?.description ?? '';
          extraCtrl.text = '';
        case MicrositeCmsSection.staff:
          final s = ms.staff.firstOrNull;
          primaryCtrl.text = s?.name ?? 'Campus Coordinator';
          secondaryCtrl.text = s?.title ?? 'Admissions Office';
          detailCtrl.text = s?.description ?? '';
          extraCtrl.text = '';
        case MicrositeCmsSection.alumni:
          final a = ms.alumni.firstOrNull;
          primaryCtrl.text = a?.name ?? 'Distinguished Alumnus';
          secondaryCtrl.text = a?.occupation ?? 'Researcher';
          detailCtrl.text = a?.description ?? '';
          extraCtrl.text = '${a?.batch ?? 2020}';
        case MicrositeCmsSection.coursesFees:
          primaryCtrl.text = ms.coursesAndFees.board ?? 'CBSE';
          secondaryCtrl.text =
              ms.coursesAndFees.feeBand ?? 'INR 48,000 - 68,000 / year';
          detailCtrl.text =
              ms.coursesAndFees.overviewNote ??
              'Transparent annual fee schedule';
          extraCtrl.text = ms.coursesAndFees.offeredStreams.join(', ');
        case MicrositeCmsSection.results:
          primaryCtrl.text = 'Annual Board Examination 2026';
          secondaryCtrl.text = '93';
          detailCtrl.text = '99';
          extraCtrl.text = '98';
        case MicrositeCmsSection.gallery:
          final g = ms.gallery.firstOrNull;
          primaryCtrl.text = g?.title ?? 'Campus Showcase';
          secondaryCtrl.text = g?.description ?? 'Student exhibition';
          detailCtrl.text = '';
          extraCtrl.text = '';
        case MicrositeCmsSection.contactLocation:
          primaryCtrl.text = ms.contact.address ?? '';
          secondaryCtrl.text = ms.contact.city ?? 'Pune';
          detailCtrl.text = ms.contact.phone ?? '';
          extraCtrl.text = ms.contact.email ?? '';
      }
    }

    populateForSection(activeSection);

    final saved = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Edit School Page',
      subtitle: 'Update public campus details, staff, fees, and photos.',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [primaryCtrl, secondaryCtrl, detailCtrl, extraCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              final labels = _cmsFieldLabels(activeSection);
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Wrap(
                      spacing: 6,
                      runSpacing: 6,
                      children: [
                        for (final sec in MicrositeCmsSection.values)
                          ChoiceChip(
                            key: ValueKey<String>(
                              'cms_section_chip_${sec.wireValue}',
                            ),
                            label: Text(sec.label),
                            selected: activeSection == sec,
                            onSelected: (_) {
                              setSheetState(() {
                                activeSection = sec;
                                populateForSection(sec);
                              });
                            },
                          ),
                      ],
                    ),
                    const SizedBox(height: 16),
                    AppTextField(
                      label: labels.$1,
                      controller: primaryCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? '${labels.$1} is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(label: labels.$2, controller: secondaryCtrl),
                    if (labels.$3 != null) ...[
                      const SizedBox(height: 12),
                      AppTextField(
                        label: labels.$3!,
                        controller: detailCtrl,
                        maxLines: 2,
                      ),
                    ],
                    if (labels.$4 != null) ...[
                      const SizedBox(height: 12),
                      AppTextField(label: labels.$4!, controller: extraCtrl),
                    ],
                    const SizedBox(height: 16),
                    AppButton(
                      label: 'Publish CMS Section',
                      icon: Icons.publish_outlined,
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final payload = _buildCmsPayload(
                          activeSection,
                          primaryCtrl.text.trim(),
                          secondaryCtrl.text.trim(),
                          detailCtrl.text.trim(),
                          extraCtrl.text.trim(),
                        );
                        final ok = await model.saveCmsSection(
                          activeSection,
                          payload,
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

    if (saved == true && mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Microsite CMS section updated.')),
      );
    }
  }

  (String, String, String?, String?) _cmsFieldLabels(
    MicrositeCmsSection section,
  ) => switch (section) {
    MicrositeCmsSection.home => (
      'Featured Highlight Title',
      'Campus Overview Description',
      'Highlight Description',
      null,
    ),
    MicrositeCmsSection.founders => (
      'Founder Name',
      'Role / Title',
      'Bio Summary',
      'Founder Message',
    ),
    MicrositeCmsSection.principal => (
      'Principal Name',
      'Credentials / Title',
      'Bio Summary',
      'Principal Welcome Message',
    ),
    MicrositeCmsSection.teachers => (
      'Educator Name',
      'Subject / Role Title',
      'Qualifications & Summary',
      null,
    ),
    MicrositeCmsSection.staff => (
      'Coordinator Name',
      'Office / Department Title',
      'Responsibilities',
      null,
    ),
    MicrositeCmsSection.alumni => (
      'Alumnus Name',
      'Current Occupation',
      'Achievement Highlight',
      'Graduation Batch Year',
    ),
    MicrositeCmsSection.coursesFees => (
      'Board (e.g. CBSE, ICSE)',
      'Annual Fee Band',
      'Fee Structure Overview',
      'Streams (comma-separated)',
    ),
    MicrositeCmsSection.results => (
      'Exam Result Title',
      'School Average %',
      'First Topper %',
      'Second Topper %',
    ),
    MicrositeCmsSection.gallery => (
      'Gallery Caption Title',
      'Photo Description',
      null,
      null,
    ),
    MicrositeCmsSection.contactLocation => (
      'Campus Street Address',
      'City',
      'Public Phone',
      'Admissions Email',
    ),
  };

  Map<String, dynamic> _buildCmsPayload(
    MicrositeCmsSection section,
    String primary,
    String secondary,
    String detail,
    String extra,
  ) {
    return switch (section) {
      MicrositeCmsSection.home => <String, dynamic>{
        'description': secondary,
        'items': [
          <String, dynamic>{'title': primary, 'description': detail},
        ],
      },
      MicrositeCmsSection.founders => <String, dynamic>{
        'items': [
          <String, dynamic>{
            'name': primary,
            'title': secondary,
            'description': detail,
            'founder_message': extra,
          },
        ],
      },
      MicrositeCmsSection.principal => <String, dynamic>{
        'items': [
          <String, dynamic>{
            'name': primary,
            'title': secondary,
            'description': detail,
            'principal_message': extra,
          },
        ],
      },
      MicrositeCmsSection.teachers ||
      MicrositeCmsSection.staff => <String, dynamic>{
        'items': [
          <String, dynamic>{
            'name': primary,
            'title': secondary,
            'description': detail,
          },
        ],
      },
      MicrositeCmsSection.alumni => <String, dynamic>{
        'items': [
          <String, dynamic>{
            'name': primary,
            'occupation': secondary,
            'description': detail,
            'batch': int.tryParse(extra) ?? 2020,
          },
        ],
      },
      MicrositeCmsSection.coursesFees => <String, dynamic>{
        'board': primary,
        'fee_band': secondary,
        'overview': detail,
        'streams':
            extra
                .split(',')
                .map((e) => e.trim())
                .where((e) => e.isNotEmpty)
                .toList(),
      },
      MicrositeCmsSection.results => <String, dynamic>{
        'items': [
          <String, dynamic>{
            'title': primary,
            'overall_percentage_average': int.tryParse(secondary) ?? 92,
            'overall_percentage_first': int.tryParse(detail) ?? 99,
            'overall_percentage_second': int.tryParse(extra) ?? 97,
            'overall_percentage_third': 95,
          },
        ],
      },
      MicrositeCmsSection.gallery => <String, dynamic>{
        'items': [
          <String, dynamic>{'title': primary, 'description': secondary},
        ],
      },
      MicrositeCmsSection.contactLocation => <String, dynamic>{
        'address': primary,
        'city': secondary,
        'phone': detail,
        'email': extra,
      },
    };
  }

  Future<void> _openAddGoogleLeadSheet(GuestMicrositeViewModel model) async {
    final nameCtrl = TextEditingController();
    final cityCtrl = TextEditingController(text: 'Pune');
    final phoneCtrl = TextEditingController();
    final notesCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();

    final saved = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Add Prospect School (Google Schools)',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [nameCtrl, cityCtrl, phoneCtrl, notesCtrl],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AppTextField(
                  label: 'School Name',
                  controller: nameCtrl,
                  validator:
                      (v) =>
                          v == null || v.trim().isEmpty
                              ? 'School name is required'
                              : null,
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'City',
                  controller: cityCtrl,
                  validator:
                      (v) =>
                          v == null || v.trim().isEmpty
                              ? 'City is required'
                              : null,
                ),
                const SizedBox(height: 12),
                AppTextField(label: 'Contact Phone', controller: phoneCtrl),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Discovery / Outreach Notes',
                  controller: notesCtrl,
                  maxLines: 2,
                ),
                const SizedBox(height: 16),
                AppButton(
                  label: 'Save Prospect Lead',
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final ok = await model.createGoogleLead(
                      schoolName: nameCtrl.text.trim(),
                      city: cityCtrl.text.trim(),
                      phone: phoneCtrl.text.trim(),
                      notes: notesCtrl.text.trim(),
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

    if (saved == true && mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Prospect school added to pipeline.')),
      );
    }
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
