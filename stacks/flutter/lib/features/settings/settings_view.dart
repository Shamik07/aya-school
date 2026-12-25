import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:qr_flutter/qr_flutter.dart';
import 'package:stacked/stacked.dart';
import 'package:url_launcher/url_launcher.dart';

import '../../app/routes.dart';
import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/config/app_config.dart';
import '../../core/config/server_probe.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/dms/mock_dms_api.dart';
import '../../core/finance/finance_payroll_api.dart';
import '../../core/finance/finance_payroll_models.dart';
import '../../core/finance/mock_finance_payroll_api.dart';
import '../../core/masters/masters_api.dart';
import '../../core/masters/mock_masters_api.dart';
import '../../core/ops/ops_api.dart';
import '../auth/server_connect_sheet.dart';
import '../dms/dms_inline_preview.dart';
import 'dms_storage_settings_sheet.dart';
import 'school_masters_sheet.dart';
import 'settings_view_model.dart';

class SettingsView extends StatefulWidget {
  const SettingsView({
    required this.authApi,
    required this.opsApi,
    this.financePayrollApi,
    this.mastersApi,
    this.dmsApi,
    this.filePicker,
    this.fileDownloader,
    this.themeModeNotifier,
    this.currentServerUrl = '',
    this.hasServerOverride = false,
    this.allowInsecureLan = false,
    this.serverProbe,
    this.onChangeServerUrl,
    this.onScanQr,
    this.onOpenConnectQr,
    this.diagnostics = const NoopDiagnostics(),
    this.embedded = false,
    super.key,
  });

  final AuthApi authApi;
  final OpsApi opsApi;
  final FinancePayrollApi? financePayrollApi;
  final MastersApi? mastersApi;
  final DmsApi? dmsApi;
  final FilePickerAdapter? filePicker;
  final FileDownloadAdapter? fileDownloader;
  final ValueNotifier<ThemeMode>? themeModeNotifier;
  final String currentServerUrl;
  final bool hasServerOverride;
  final bool allowInsecureLan;
  final ServerProbe? serverProbe;
  final Future<void> Function(
    String? nextServerUrl, {
    bool allowInsecureLan,
    String? pairingToken,
  })?
  onChangeServerUrl;
  final Future<String?> Function(BuildContext context)? onScanQr;
  final Future<void> Function(BuildContext context)? onOpenConnectQr;
  final Diagnostics diagnostics;
  final bool embedded;

  @override
  State<SettingsView> createState() => _SettingsViewState();
}

class _SettingsViewState extends State<SettingsView> {
  late final DmsApi _dmsApi =
      widget.dmsApi ?? MockDmsApi(authApi: widget.authApi);
  late final FinancePayrollApi _financeApi = _resolveFinanceApi();
  late final MastersApi _mastersApi = widget.mastersApi ?? MockMastersApi();
  late final FileDownloadAdapter _fileDownloader =
      widget.fileDownloader ?? MemoryFileDownloadAdapter();

  FinancePayrollApi _resolveFinanceApi() {
    final provided = widget.financePayrollApi;
    if (provided != null) {
      if (provided is MockFinancePayrollApi) {
        provided.bindDmsIfUnset(_dmsApi);
      }
      return provided;
    }
    return MockFinancePayrollApi(authApi: widget.authApi, dmsApi: _dmsApi);
  }

  Future<void> _openDocumentPreview(int? documentId) async {
    if (documentId == null) return;
    try {
      final doc = await _dmsApi.getDocument(documentId);
      if (!mounted) return;
      await showDmsInlinePreviewModal(
        context: context,
        document: doc,
        dmsApi: _dmsApi,
        fileDownloader: _fileDownloader,
        diagnostics: widget.diagnostics,
      );
    } catch (error, stackTrace) {
      widget.diagnostics.recordError(
        DiagnosticEvent.dmsReadFailed,
        error,
        stackTrace,
      );
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('Could not open SaaS tax invoice receipt preview.'),
        ),
      );
    }
  }

  Future<void> _launchUpiDeepLink(String upiUri) async {
    final parsed = Uri.tryParse(upiUri);
    if (parsed == null) return;
    try {
      await launchUrl(parsed, mode: LaunchMode.externalApplication);
    } catch (error, stackTrace) {
      widget.diagnostics.recordError(
        DiagnosticEvent.appError,
        error,
        stackTrace,
      );
    }
  }

  Future<void> _openServerConnectSheet(SettingsViewModel model) async {
    final onChange = widget.onChangeServerUrl;
    if (onChange == null) return;
    final selection = await ServerConnectSheet.show(
      context: context,
      currentServerUrl: widget.currentServerUrl,
      hasServerOverride: widget.hasServerOverride,
      allowInsecureLan: widget.allowInsecureLan,
      isSignedIn: !model.isUnauthenticatedGuest,
      serverProbe: widget.serverProbe,
      onScanQr: widget.onScanQr,
    );
    if (selection == null || !mounted) return;
    await onChange(
      selection.serverUrl,
      allowInsecureLan: selection.allowInsecureLan,
      pairingToken: selection.pairingToken,
    );
  }

  Future<void> _resetToDefaultServer(SettingsViewModel model) async {
    final onChange = widget.onChangeServerUrl;
    if (onChange == null || !widget.hasServerOverride) return;
    if (!model.isUnauthenticatedGuest) {
      final confirmed = await showDialog<bool>(
        context: context,
        builder:
            (dialogCtx) => AppConfirmationDialog(
              title: 'Reset to default server?',
              message:
                  'Switching back to the default Aya server will sign you out of your current session.',
              cancelLabel: 'Cancel',
              confirmLabel: 'Reset & sign out',
              onCancel: () => Navigator.of(dialogCtx).pop(false),
              onConfirm: () => Navigator.of(dialogCtx).pop(true),
            ),
      );
      if (confirmed != true || !mounted) return;
    }
    await onChange(null, allowInsecureLan: false);
  }

  Future<void> _openSaasBillCheckoutSheet(
    SettingsViewModel model,
    Stage3SubscriptionBundle bundle,
    SaasSubscriptionBill bill,
  ) async {
    final intent = await model.createSaasBillUpiIntent(bill.subscriptionBillId);
    if (!mounted) return;

    var currentBill = bill;
    var submitting = false;
    final upiUri =
        intent?.upiUri ??
        'upi://pay?pa=${bundle.platformUpiId}'
            '&pn=${Uri.encodeComponent(bundle.platformMerchantName)}'
            '&am=${bill.totalBillPostTax.toStringAsFixed(2)}&cu=INR';

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Aya SaaS Subscription Checkout',
      subtitle: currentBill.billTitle,
      maxDialogWidth: 640,
      builder: (sheetCtx) {
        return StatefulBuilder(
          builder: (ctx, setSheetState) {
            return SingleChildScrollView(
              child: AppUpiCheckoutCard(
                payeeName:
                    intent?.platformMerchantName ?? bundle.platformMerchantName,
                receiverUpiId: intent?.platformUpiId ?? bundle.platformUpiId,
                gstin: intent?.platformGstin ?? bundle.platformGstin,
                title: currentBill.billTitle,
                subtitle:
                    '${currentBill.prePaidNumberOfStudents} Student Seats • ${currentBill.numberOfPlanDaysLeft} days',
                totalPayableLabel:
                    'INR ${(intent?.totalPayable ?? currentBill.totalBillPostTax).toStringAsFixed(2)}',
                status: currentBill.upiStatus,
                lineItems:
                    intent?.checkoutLineItems ?? currentBill.checkoutLineItems,
                qrCodeWidget: QrImageView(data: upiUri, size: 176),
                onLaunchUpiApp: () => unawaited(_launchUpiDeepLink(upiUri)),
                submittedUtr: currentBill.utrNumber,
                receiptNumber:
                    currentBill.receiptDocumentId != null
                        ? 'SAAS-${currentBill.receiptDocumentId}'
                        : null,
                isSubmittingUtr: submitting,
                onSubmitUtr: (utr) async {
                  setSheetState(() => submitting = true);
                  final res = await model.settleSaasBillWithUtr(
                    currentBill.subscriptionBillId,
                    utrNumber: utr,
                  );
                  if (!sheetCtx.mounted) return;
                  setSheetState(() {
                    submitting = false;
                    if (res != null) {
                      currentBill = res.bill;
                    }
                  });
                  ScaffoldMessenger.of(sheetCtx).showSnackBar(
                    SnackBar(
                      content: Text(
                        res != null
                            ? 'SaaS invoice settled & official PDF receipt generated.'
                            : (model.actionErrorMessage ??
                                'Could not verify SaaS UTR.'),
                      ),
                    ),
                  );
                },
                onViewReceipt:
                    currentBill.receiptDocumentId == null
                        ? null
                        : () {
                          Navigator.of(sheetCtx).pop();
                          unawaited(
                            _openDocumentPreview(currentBill.receiptDocumentId),
                          );
                        },
              ),
            );
          },
        );
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<SettingsViewModel>.reactive(
      viewModelBuilder:
          () => SettingsViewModel(
            widget.authApi,
            widget.opsApi,
            widget.diagnostics,
            financePayrollApi: _financeApi,
          ),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        final s3Sub = model.stage3Subscription;
        final activeRoleTheme = AppTheme.roleOf(context);
        final activeRole = model.activeContext?.role;
        final isAdminOrFounder =
            activeRole == AyaRole.schoolAdmin ||
            activeRole == AyaRole.mainAdmin;
        final pageTitle = isAdminOrFounder ? 'Settings & Billing' : 'Settings';
        final pageSubtitle =
            isAdminOrFounder
                ? 'Preferences, theme, billing, and workspace controls'
                : 'Account preferences, display theme, and alerts';

        return AppPageScaffold(
          maxWidth: 1080,
          appBar: widget.embedded ? null : AppBar(title: Text(pageTitle)),
          title: pageTitle,
          subtitle: pageSubtitle,
          onRefresh: model.load,
          body:
              model.errorMessage != null
                  ? AppErrorState(
                    title: 'Settings unavailable',
                    message: model.errorMessage!,
                    onRetry: model.load,
                  )
                  : model.isBusy && !model.hasLoaded
                  ? const AppSkeletonList(label: 'Loading settings')
                  : Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      if (!model.isUnauthenticatedGuest &&
                          model.currentUser != null) ...[
                        _SettingsProfileSummaryCard(
                          user: model.currentUser!,
                          role: activeRoleTheme,
                          roleLabel:
                              model.activeContext?.roleBadgeLabel ??
                              activeRoleTheme.badgeLabel,
                          onEditProfile:
                              () => unawaited(
                                Navigator.of(
                                  context,
                                ).pushNamed(AppRoutes.profile),
                              ),
                        ),
                        const SizedBox(height: 20),
                      ],
                      if (model.activeContext?.role.isAdminOrPrincipal ==
                          true) ...[
                        const AppSectionHeader(title: 'School Masters'),
                        const SizedBox(height: 8),
                        Card(
                          child: ListTile(
                            leading: Icon(
                              Icons.tune_outlined,
                              color: Theme.of(context).colorScheme.primary,
                            ),
                            title: const Text(
                              'Academic Years, Fee Heads & Dropdowns',
                            ),
                            subtitle: const Text(
                              'Customize school-specific lookup values without code changes.',
                            ),
                            trailing: FilledButton.tonal(
                              onPressed:
                                  () => unawaited(
                                    SchoolMastersSheet.show(
                                      context,
                                      _mastersApi,
                                    ),
                                  ),
                              child: const Text('Manage'),
                            ),
                          ),
                        ),
                        const SizedBox(height: 12),
                        Card(
                          child: ListTile(
                            leading: Icon(
                              Icons.cloud_sync_outlined,
                              color: Theme.of(context).colorScheme.primary,
                            ),
                            title: const Text('Document Storage & NGO Profile'),
                            subtitle: const Text(
                              'Connect Google Workspace Shared Drive (100 TB), custom S3, upload limits, and NGO mode.',
                            ),
                            trailing: FilledButton.tonal(
                              onPressed:
                                  () => unawaited(
                                    DmsStorageSettingsSheet.show(
                                      context,
                                      _dmsApi,
                                    ),
                                  ),
                              child: const Text('Configure'),
                            ),
                          ),
                        ),
                        const SizedBox(height: 20),
                      ],
                      const AppSectionHeader(title: 'Appearance & Theme'),
                      const SizedBox(height: 8),
                      Card(
                        child: Padding(
                          padding: const EdgeInsets.all(16),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              if (widget.themeModeNotifier != null) ...[
                                ValueListenableBuilder<ThemeMode>(
                                  valueListenable: widget.themeModeNotifier!,
                                  builder: (context, mode, _) {
                                    return Column(
                                      crossAxisAlignment:
                                          CrossAxisAlignment.start,
                                      children: [
                                        Text(
                                          'Display Theme',
                                          style:
                                              Theme.of(
                                                context,
                                              ).textTheme.titleSmall,
                                        ),
                                        const SizedBox(height: 8),
                                        SegmentedButton<ThemeMode>(
                                          segments: const [
                                            ButtonSegment(
                                              value: ThemeMode.system,
                                              icon: Icon(
                                                Icons.brightness_auto_outlined,
                                              ),
                                              label: Text('System'),
                                            ),
                                            ButtonSegment(
                                              value: ThemeMode.light,
                                              icon: Icon(
                                                Icons.light_mode_outlined,
                                              ),
                                              label: Text('Light'),
                                            ),
                                            ButtonSegment(
                                              value: ThemeMode.dark,
                                              icon: Icon(
                                                Icons.dark_mode_outlined,
                                              ),
                                              label: Text('Dark'),
                                            ),
                                          ],
                                          selected: <ThemeMode>{mode},
                                          onSelectionChanged:
                                              (sel) =>
                                                  widget
                                                      .themeModeNotifier!
                                                      .value = sel.first,
                                        ),
                                      ],
                                    );
                                  },
                                ),
                                const Divider(height: 24),
                              ],
                              _WhosWhoRoleRingsSection(
                                activeRole: activeRoleTheme,
                                activeUserName:
                                    model.currentUser?.name ?? 'Aya Member',
                              ),
                            ],
                          ),
                        ),
                      ),
                      const SizedBox(height: 20),
                      const AppSectionHeader(title: 'Preferences'),
                      const SizedBox(height: 8),
                      if (model.isUnauthenticatedGuest)
                        Card(
                          child: Padding(
                            padding: const EdgeInsets.all(20),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  'Sign in to sync your preferences',
                                  style:
                                      Theme.of(context).textTheme.titleMedium,
                                ),
                                const SizedBox(height: 6),
                                Text(
                                  'Appearance choices stay active on this device while browsing as a guest.',
                                  style: Theme.of(
                                    context,
                                  ).textTheme.bodyMedium?.copyWith(
                                    color:
                                        Theme.of(
                                          context,
                                        ).colorScheme.onSurfaceVariant,
                                  ),
                                ),
                                const SizedBox(height: 16),
                                FilledButton.icon(
                                  onPressed:
                                      () => unawaited(
                                        Navigator.of(
                                          context,
                                        ).pushNamedAndRemoveUntil(
                                          AppRoutes.signIn,
                                          (_) => false,
                                        ),
                                      ),
                                  icon: const Icon(Icons.login_outlined),
                                  label: const Text('Sign in'),
                                ),
                              ],
                            ),
                          ),
                        )
                      else if (model.settings.isEmpty)
                        const SizedBox.shrink()
                      else
                        for (final item in model.settings) ...[
                          Card(
                            child: SwitchListTile(
                              title: Text(item.title),
                              subtitle: Text(
                                item.type.isEmpty ||
                                        item.type.toLowerCase() == 'feedback'
                                    ? 'Notify when students ask a question on classwork'
                                    : item.type,
                              ),
                              value: item.isOn,
                              onChanged:
                                  model.isSaving
                                      ? null
                                      : (val) => unawaited(
                                        model.toggleSetting(item, val),
                                      ),
                            ),
                          ),
                          const SizedBox(height: 8),
                        ],
                      if (model.canViewSubscription && s3Sub != null) ...[
                        const SizedBox(height: 24),
                        _SaasSubscriptionSection(
                          model: model,
                          bundle: s3Sub,
                          onPayBill:
                              (bill) => _openSaasBillCheckoutSheet(
                                model,
                                s3Sub,
                                bill,
                              ),
                          onViewReceipt: _openDocumentPreview,
                        ),
                      ],
                      if (model.isMainSuperAdmin) ...[
                        const SizedBox(height: 28),
                        _FounderAdminCrmSection(model: model),
                      ],
                      if (widget.currentServerUrl.isNotEmpty ||
                          widget.hasServerOverride ||
                          widget.onChangeServerUrl != null ||
                          widget.onOpenConnectQr != null) ...[
                        const SizedBox(height: 24),
                        const AppSectionHeader(
                          title: 'Server & Connected Devices',
                        ),
                        const SizedBox(height: 8),
                        _ServerConnectedDevicesCard(
                          currentServerUrl: widget.currentServerUrl,
                          hasServerOverride: widget.hasServerOverride,
                          onSwitchServer:
                              widget.onChangeServerUrl == null
                                  ? null
                                  : () =>
                                      unawaited(_openServerConnectSheet(model)),
                          onResetToDefault:
                              (widget.onChangeServerUrl != null &&
                                      widget.hasServerOverride)
                                  ? () =>
                                      unawaited(_resetToDefaultServer(model))
                                  : null,
                          onOpenConnectQr:
                              (widget.onOpenConnectQr != null &&
                                      !model.isUnauthenticatedGuest)
                                  ? () => unawaited(
                                    widget.onOpenConnectQr!(context),
                                  )
                                  : null,
                        ),
                      ],
                      const SizedBox(height: 24),
                      const AppSectionHeader(title: 'Account & Security'),
                      const SizedBox(height: 8),
                      _WorkspaceShortcutsCard(
                        schoolName:
                            widget.authApi.currentSession?.activeSchoolName ??
                            'Aya Workspace',
                        roleLabel:
                            model.activeContext?.roleBadgeLabel ??
                            activeRoleTheme.badgeLabel,
                        onSignOut:
                            model.isUnauthenticatedGuest
                                ? null
                                : () => unawaited(
                                  Navigator.of(context).pushNamedAndRemoveUntil(
                                    AppRoutes.signIn,
                                    (_) => false,
                                  ),
                                ),
                      ),
                    ],
                  ),
        );
      },
    );
  }
}

class _WhosWhoRoleRingsSection extends StatefulWidget {
  const _WhosWhoRoleRingsSection({
    required this.activeRole,
    required this.activeUserName,
  });

  final AyaRoleThemeId activeRole;
  final String activeUserName;

  @override
  State<_WhosWhoRoleRingsSection> createState() =>
      _WhosWhoRoleRingsSectionState();
}

class _WhosWhoRoleRingsSectionState extends State<_WhosWhoRoleRingsSection> {
  bool _expanded = false;

  static const _previewPeople =
      <({String name, AyaRoleThemeId role, AyaRoleRingGroup group})>[
        (
          name: 'Dr. Nair',
          role: AyaRoleThemeId.principal,
          group: AyaRoleRingGroup.leadership,
        ),
        (
          name: 'Mrs. Aarti',
          role: AyaRoleThemeId.teacher,
          group: AyaRoleRingGroup.educator,
        ),
        (
          name: 'Sunita',
          role: AyaRoleThemeId.staff,
          group: AyaRoleRingGroup.officeStaff,
        ),
        (
          name: 'Mr. Verma',
          role: AyaRoleThemeId.guardian,
          group: AyaRoleRingGroup.parent,
        ),
        (
          name: 'Rohan',
          role: AyaRoleThemeId.student,
          group: AyaRoleRingGroup.student,
        ),
        (
          name: 'Aarav',
          role: AyaRoleThemeId.exStudent,
          group: AyaRoleRingGroup.alumniGuest,
        ),
      ];

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final group = widget.activeRole.ringGroup;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          crossAxisAlignment: CrossAxisAlignment.center,
          children: [
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    "Who's Who",
                    style: theme.textTheme.titleSmall,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
                  Text(
                    'Avatar ring colors',
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
                ],
              ),
            ),
            const SizedBox(width: 8),
            TextButton.icon(
              style: TextButton.styleFrom(
                visualDensity: VisualDensity.compact,
                padding: const EdgeInsets.symmetric(horizontal: 8),
              ),
              onPressed: () => setState(() => _expanded = !_expanded),
              icon: Icon(
                _expanded ? Icons.expand_less : Icons.expand_more,
                size: 18,
              ),
              label: Text(
                _expanded ? 'Hide roles' : 'See all 6 roles',
                maxLines: 1,
                softWrap: false,
              ),
            ),
          ],
        ),
        const SizedBox(height: 8),
        Row(
          children: [
            AppRoleAvatar(
              name: widget.activeUserName,
              role: widget.activeRole,
              radius: 20,
            ),
            const SizedBox(width: 12),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    'Acting as: ${group.label} (${widget.activeRole.chipLabel})',
                    style: theme.textTheme.bodyMedium?.copyWith(
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                  const SizedBox(height: 2),
                  Text(
                    "Aya uses one calm green look across the app. Each person's photo ring shows their role so you always know who you're messaging.",
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
        if (_expanded) ...[
          const SizedBox(height: 16),
          LayoutBuilder(
            builder: (context, constraints) {
              final twoColumns = constraints.maxWidth >= 520;
              final itemWidth =
                  twoColumns
                      ? (constraints.maxWidth - 12) / 2
                      : constraints.maxWidth;
              return Wrap(
                spacing: 12,
                runSpacing: 12,
                children: [
                  for (final person in _previewPeople)
                    SizedBox(
                      width: itemWidth,
                      child: DecoratedBox(
                        decoration: BoxDecoration(
                          color: surfaces.canvas,
                          borderRadius: BorderRadius.circular(12),
                          border: Border.all(color: surfaces.cardBorder),
                        ),
                        child: Padding(
                          padding: const EdgeInsets.all(12),
                          child: Row(
                            children: [
                              AppRoleAvatar(
                                name: person.name,
                                role: person.role,
                                radius: 18,
                              ),
                              const SizedBox(width: 12),
                              Expanded(
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Text(
                                      '${person.name} · ${person.group.label}',
                                      style: theme.textTheme.bodyMedium
                                          ?.copyWith(
                                            fontWeight: FontWeight.w600,
                                          ),
                                      maxLines: 1,
                                      overflow: TextOverflow.ellipsis,
                                    ),
                                    const SizedBox(height: 2),
                                    Text(
                                      person.group.description,
                                      style: theme.textTheme.bodySmall
                                          ?.copyWith(
                                            color: scheme.onSurfaceVariant,
                                          ),
                                      maxLines: 2,
                                      overflow: TextOverflow.ellipsis,
                                    ),
                                  ],
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ),
                ],
              );
            },
          ),
        ],
      ],
    );
  }
}

class _WorkspaceShortcutsCard extends StatelessWidget {
  const _WorkspaceShortcutsCard({
    required this.schoolName,
    required this.roleLabel,
    this.onSignOut,
  });

  final String schoolName;
  final String roleLabel;
  final VoidCallback? onSignOut;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    return DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: surfaces.cardBorder),
        boxShadow: surfaces.cardShadows,
      ),
      child: Column(
        children: [
          _ShortcutRow(
            icon: Icons.domain_outlined,
            title: 'Active workspace',
            subtitle: '$schoolName  ·  $roleLabel',
            trailing: null,
          ),
          Divider(height: 1, color: surfaces.cardBorder),
          _ShortcutRow(
            icon: Icons.lock_outline,
            title: 'Password & access',
            subtitle: 'Managed by your school administrator',
            trailing: null,
          ),
          Divider(height: 1, color: surfaces.cardBorder),
          _ShortcutRow(
            icon: Icons.keyboard_outlined,
            title: 'Keyboard shortcuts',
            subtitle: 'Quick jump and sidebar toggle',
            trailing: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                _KeyCap(label: '⌘K', surfaces: surfaces, scheme: scheme),
                const SizedBox(width: 6),
                _KeyCap(label: '⌘B', surfaces: surfaces, scheme: scheme),
              ],
            ),
          ),
          if (onSignOut != null) ...[
            Divider(height: 1, color: surfaces.cardBorder),
            _ShortcutRow(
              icon: Icons.logout,
              title: 'Sign out',
              subtitle: 'Sign out of this device safely',
              trailing: OutlinedButton(
                style: OutlinedButton.styleFrom(
                  minimumSize: const Size(0, 32),
                  padding: const EdgeInsets.symmetric(horizontal: 12),
                  side: BorderSide(color: surfaces.cardBorder),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(8),
                  ),
                ),
                onPressed: onSignOut,
                child: const Text('Sign out'),
              ),
            ),
            const SizedBox(height: 8),
          ],
        ],
      ),
    );
  }
}

class _ShortcutRow extends StatelessWidget {
  const _ShortcutRow({
    required this.icon,
    required this.title,
    required this.subtitle,
    required this.trailing,
  });

  final IconData icon;
  final String title;
  final String subtitle;
  final Widget? trailing;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
      child: Row(
        children: [
          Icon(icon, size: 18, color: scheme.onSurfaceVariant),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  title,
                  style: theme.textTheme.bodyMedium?.copyWith(
                    fontWeight: FontWeight.w600,
                    color: scheme.onSurface,
                  ),
                ),
                Text(
                  subtitle,
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: scheme.onSurfaceVariant,
                  ),
                ),
              ],
            ),
          ),
          if (trailing != null) trailing!,
        ],
      ),
    );
  }
}

class _KeyCap extends StatelessWidget {
  const _KeyCap({
    required this.label,
    required this.surfaces,
    required this.scheme,
  });

  final String label;
  final AyaSurfaceTokens surfaces;
  final ColorScheme scheme;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
      decoration: BoxDecoration(
        color: surfaces.canvas,
        borderRadius: BorderRadius.circular(5),
        border: Border.all(color: surfaces.cardBorder),
      ),
      child: Text(
        label,
        style: AppTheme.dataTextStyle(
          Theme.of(context).textTheme.labelSmall?.copyWith(
            color: scheme.onSurfaceVariant,
            fontWeight: FontWeight.w600,
          ),
        ),
      ),
    );
  }
}

class _SaasSubscriptionSection extends StatelessWidget {
  const _SaasSubscriptionSection({
    required this.model,
    required this.bundle,
    required this.onPayBill,
    required this.onViewReceipt,
  });

  final SettingsViewModel model;
  final Stage3SubscriptionBundle bundle;
  final Future<void> Function(SaasSubscriptionBill bill) onPayBill;
  final Future<void> Function(int? documentId) onViewReceipt;

  @override
  Widget build(BuildContext context) {
    final plan = bundle.currentPlan;
    final usage = bundle.usageCounters;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        const AppSectionHeader(title: 'Subscription & SaaS Billing'),
        const SizedBox(height: 8),
        Card(
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Wrap(
              alignment: WrapAlignment.spaceBetween,
              crossAxisAlignment: WrapCrossAlignment.center,
              spacing: 12,
              runSpacing: 12,
              children: [
                Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Icon(
                      Icons.workspace_premium_outlined,
                      color: Theme.of(context).colorScheme.primary,
                    ),
                    const SizedBox(width: 12),
                    Flexible(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            plan.planTitle,
                            style: Theme.of(context).textTheme.titleMedium
                                ?.copyWith(fontWeight: FontWeight.w700),
                          ),
                          const SizedBox(height: 4),
                          Text(
                            'INR ${plan.chargePerStudent.toStringAsFixed(0)}/student'
                            ' • ${plan.numberOfDays} days'
                            ' • ${plan.taxTitle} ${plan.taxRate.toStringAsFixed(0)}%'
                            ' • Platform UPI: ${bundle.platformUpiId}',
                            style: Theme.of(context).textTheme.bodySmall,
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
                Wrap(
                  spacing: 8,
                  children: [
                    AppStatusBadge(label: 'GSTIN: ${bundle.platformGstin}'),
                    AppStatusBadge(
                      label: bundle.isActive ? 'Active' : 'Inactive',
                      tone:
                          bundle.isActive
                              ? AppStatusTone.primary
                              : AppStatusTone.error,
                    ),
                  ],
                ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 12),
        AppFinancialSummaryStrip(
          semanticLabel: 'Campus SaaS usage counters',
          items: <AppFinancialKpiItem>[
            AppFinancialKpiItem(
              label: 'Active Students',
              value: '${usage.activeStudents}',
              icon: Icons.school_outlined,
              tone: AppGaugeTone.primary,
            ),
            AppFinancialKpiItem(
              label: 'Teachers',
              value: '${usage.activeTeachers}',
              icon: Icons.co_present_outlined,
              tone: AppGaugeTone.secondary,
            ),
            AppFinancialKpiItem(
              label: 'Back-Office Staff',
              value: '${usage.activeStaff}',
              icon: Icons.badge_outlined,
              tone: AppGaugeTone.secondary,
            ),
            AppFinancialKpiItem(
              label: 'DMS Vault Files',
              value: '${usage.dmsDocumentsCount}',
              deltaLabel: '${usage.smsQuota} SMS quota',
              icon: Icons.folder_outlined,
              tone: AppGaugeTone.tertiary,
            ),
          ],
        ),
        const SizedBox(height: 16),
        const AppSectionHeader(title: 'School SaaS Invoices'),
        const SizedBox(height: 8),
        for (final bill in bundle.bills) ...[
          Card(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Wrap(
                alignment: WrapAlignment.spaceBetween,
                crossAxisAlignment: WrapCrossAlignment.center,
                spacing: 12,
                runSpacing: 12,
                children: [
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        bill.billTitle,
                        style: Theme.of(context).textTheme.titleSmall?.copyWith(
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                      const SizedBox(height: 4),
                      Text(
                        '${bill.prePaidNumberOfStudents} seats'
                        ' • Subtotal INR ${bill.totalBillPreTax.toStringAsFixed(0)}'
                        ' + GST INR ${bill.taxedAmount.toStringAsFixed(0)}'
                        ' = INR ${bill.totalBillPostTax.toStringAsFixed(0)}'
                        ' • ${bill.numberOfPlanDaysLeft} days left',
                        style: Theme.of(context).textTheme.bodySmall,
                      ),
                    ],
                  ),
                  Wrap(
                    spacing: 8,
                    crossAxisAlignment: WrapCrossAlignment.center,
                    children: [
                      AppStatusBadge(
                        label: bill.isPaid ? 'Paid' : 'Due',
                        tone:
                            bill.isPaid
                                ? AppStatusTone.primary
                                : AppStatusTone.warning,
                      ),
                      if (bill.isPaid && bill.receiptDocumentId != null)
                        OutlinedButton.icon(
                          key: ValueKey<String>(
                            'saas_receipt_pdf_${bill.subscriptionBillId}',
                          ),
                          onPressed:
                              () => unawaited(
                                onViewReceipt(bill.receiptDocumentId),
                              ),
                          icon: const Icon(
                            Icons.picture_as_pdf_outlined,
                            size: 16,
                          ),
                          label: const Text('SaaS Receipt PDF'),
                        )
                      else if (!bill.isPaid && model.canPaySaasBill)
                        AppButton(
                          key: ValueKey<String>(
                            'pay_saas_bill_${bill.subscriptionBillId}',
                          ),
                          label: 'Pay via UPI / QR',
                          icon: Icons.qr_code_2_rounded,
                          onPressed: () => unawaited(onPayBill(bill)),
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
  }
}

class _FounderAdminCrmSection extends StatelessWidget {
  const _FounderAdminCrmSection({required this.model});

  final SettingsViewModel model;

  @override
  Widget build(BuildContext context) {
    final plans =
        model.adminPlansBundle?.plans ?? const <SaasSubscriptionPlan>[];
    final notes = model.clientNotes;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: 12,
          runSpacing: 8,
          children: [
            const AppSectionHeader(
              title: 'Main Founder SaaS Plans & School Billing',
            ),
            AppButton(
              key: const ValueKey<String>('new_saas_plan_btn'),
              label: 'New SaaS Plan',
              icon: Icons.add,
              onPressed:
                  () => unawaited(
                    _showSaasPlanSheet(context: context, model: model),
                  ),
            ),
          ],
        ),
        const SizedBox(height: 12),
        if (plans.isEmpty)
          const Card(
            child: ListTile(title: Text('No platform SaaS plans configured.')),
          )
        else
          for (final plan in plans) ...[
            Card(
              child: ListTile(
                title: Text('${plan.planTitle} (${plan.planAbb})'),
                subtitle: Text(
                  'INR ${plan.chargePerStudent.toStringAsFixed(0)}/student'
                  ' • ${plan.numberOfDays} days'
                  ' • ${plan.taxTitle} ${plan.taxRate.toStringAsFixed(0)}%',
                ),
                trailing: Wrap(
                  spacing: 8,
                  children: [
                    OutlinedButton.icon(
                      key: ValueKey<String>(
                        'generate_school_bill_${plan.subscriptionPlanId}',
                      ),
                      onPressed:
                          () => unawaited(
                            _showGenerateSchoolBillSheet(
                              context: context,
                              model: model,
                              plan: plan,
                            ),
                          ),
                      icon: const Icon(Icons.receipt_outlined, size: 16),
                      label: const Text('Generate School Bill'),
                    ),
                    IconButton(
                      tooltip: 'Edit SaaS plan',
                      onPressed:
                          () => unawaited(
                            _showSaasPlanSheet(
                              context: context,
                              model: model,
                              existing: plan,
                            ),
                          ),
                      icon: const Icon(Icons.edit_outlined),
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 8),
          ],
        const SizedBox(height: 20),
        Wrap(
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: 12,
          runSpacing: 8,
          children: [
            const AppSectionHeader(title: 'Client Reminder Notes CRM'),
            AppButton(
              key: const ValueKey<String>('new_client_note_btn'),
              label: 'New Client Note',
              icon: Icons.note_add_outlined,
              onPressed:
                  () => unawaited(
                    _showClientNoteSheet(context: context, model: model),
                  ),
            ),
          ],
        ),
        const SizedBox(height: 12),
        if (notes.isEmpty)
          const Card(
            child: ListTile(title: Text('No client reminder notes yet.')),
          )
        else
          for (final note in notes) ...[
            Card(
              child: ListTile(
                title: Text(
                  '${note.title}'
                  '${note.schoolTitle.isNotEmpty ? ' • ${note.schoolTitle}' : ''}',
                ),
                subtitle: Text(
                  '${note.description}'
                  '${note.reminderDate != null ? ' (Reminder: ${note.reminderDate!.substring(0, 10)})' : ''}',
                ),
                trailing: Wrap(
                  spacing: 4,
                  crossAxisAlignment: WrapCrossAlignment.center,
                  children: [
                    AppStatusBadge(
                      label: note.followUpStatus.toUpperCase(),
                      tone:
                          note.isCompleted
                              ? AppStatusTone.primary
                              : AppStatusTone.warning,
                    ),
                    if (!note.isCompleted)
                      IconButton(
                        key: ValueKey<String>(
                          'complete_client_note_${note.clientNoteId}',
                        ),
                        tooltip: 'Mark client reminder completed',
                        onPressed:
                            () =>
                                unawaited(model.markClientNoteCompleted(note)),
                        icon: const Icon(Icons.check_circle_outline),
                      ),
                    IconButton(
                      tooltip: 'Edit client note',
                      onPressed:
                          () => unawaited(
                            _showClientNoteSheet(
                              context: context,
                              model: model,
                              existing: note,
                            ),
                          ),
                      icon: const Icon(Icons.edit_outlined),
                    ),
                    IconButton(
                      tooltip: 'Delete client note',
                      onPressed:
                          () => unawaited(
                            model.deleteClientNote(note.clientNoteId),
                          ),
                      icon: const Icon(Icons.delete_outline),
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 8),
          ],
      ],
    );
  }

  Future<void> _showSaasPlanSheet({
    required BuildContext context,
    required SettingsViewModel model,
    SaasSubscriptionPlan? existing,
  }) async {
    final titleCtrl = TextEditingController(text: existing?.planTitle ?? '');
    final abbCtrl = TextEditingController(text: existing?.planAbb ?? '');
    final cpsCtrl = TextEditingController(
      text:
          existing != null
              ? existing.chargePerStudent.toStringAsFixed(0)
              : '199',
    );
    final daysCtrl = TextEditingController(
      text: '${existing?.numberOfDays ?? 365}',
    );
    final taxCtrl = TextEditingController(
      text: (existing?.taxRate ?? 18).toStringAsFixed(0),
    );
    final seatsCtrl = TextEditingController(text: '200');
    var generateBillNow = false;
    final activeSchoolId = model.activeContext?.schoolId;
    int? targetSchoolId =
        (activeSchoolId != null && activeSchoolId > 0) ? activeSchoolId : null;
    final formKey = GlobalKey<FormState>();

    await AppAdaptiveSheet.show<bool>(
      context: context,
      title:
          existing == null
              ? 'Create SaaS Subscription Plan'
              : 'Edit SaaS Subscription Plan',
      subtitle: 'Configure platform per-student pricing and GST',
      builder: (sheetCtx) {
        return _SettingsControllersScope(
          controllers: [
            titleCtrl,
            abbCtrl,
            cpsCtrl,
            daysCtrl,
            taxCtrl,
            seatsCtrl,
          ],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    AppTextField(
                      label: 'SaaS Plan Title',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              (v == null || v.trim().isEmpty)
                                  ? 'Plan title is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    Row(
                      children: [
                        Expanded(
                          child: AppTextField(
                            label: 'Plan Code (optional)',
                            controller: abbCtrl,
                          ),
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: AppTextField(
                            label: 'Charge / Student (INR)',
                            controller: cpsCtrl,
                            keyboardType: TextInputType.number,
                            validator:
                                (v) =>
                                    (double.tryParse(v?.trim() ?? '') ?? 0) <= 0
                                        ? 'Enter positive rate'
                                        : null,
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    Row(
                      children: [
                        Expanded(
                          child: AppTextField(
                            label: 'Validity Days',
                            controller: daysCtrl,
                            keyboardType: TextInputType.number,
                          ),
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: AppTextField(
                            label: 'GST Rate (%)',
                            controller: taxCtrl,
                            keyboardType: TextInputType.number,
                          ),
                        ),
                      ],
                    ),
                    SwitchListTile(
                      contentPadding: EdgeInsets.zero,
                      title: const Text('Generate School Invoice Immediately'),
                      value: generateBillNow,
                      onChanged:
                          (v) => setSheetState(() => generateBillNow = v),
                    ),
                    if (generateBillNow) ...[
                      Wrap(
                        spacing: 8,
                        children: [
                          ChoiceChip(
                            label: const Text('School #1 (Aya Demo)'),
                            selected: targetSchoolId == 1,
                            onSelected:
                                (_) => setSheetState(() => targetSchoolId = 1),
                          ),
                          ChoiceChip(
                            label: const Text('School #2 (Riverbend)'),
                            selected: targetSchoolId == 2,
                            onSelected:
                                (_) => setSheetState(() => targetSchoolId = 2),
                          ),
                        ],
                      ),
                      const SizedBox(height: 8),
                      AppTextField(
                        label: 'Student Seat Count',
                        controller: seatsCtrl,
                        keyboardType: TextInputType.number,
                      ),
                    ],
                    const SizedBox(height: 16),
                    AppButton(
                      label:
                          existing == null
                              ? 'Save SaaS Plan'
                              : 'Update SaaS Plan',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        if (generateBillNow &&
                            (targetSchoolId == null || targetSchoolId! <= 0)) {
                          model.actionErrorMessage =
                              'Select a target school before issuing an invoice.';
                          return;
                        }
                        final ok = await model.saveAdminSaasPlan(
                          existingPlanId: existing?.subscriptionPlanId,
                          planTitle: titleCtrl.text,
                          planAbb: abbCtrl.text,
                          chargePerStudent: double.parse(cpsCtrl.text.trim()),
                          numberOfDays:
                              int.tryParse(daysCtrl.text.trim()) ?? 365,
                          taxRate: double.tryParse(taxCtrl.text.trim()) ?? 18,
                          generateForSchoolId:
                              generateBillNow ? targetSchoolId : null,
                          studentCount:
                              int.tryParse(seatsCtrl.text.trim()) ?? 200,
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
  }

  Future<void> _showGenerateSchoolBillSheet({
    required BuildContext context,
    required SettingsViewModel model,
    required SaasSubscriptionPlan plan,
  }) async {
    final seatsCtrl = TextEditingController(text: '200');
    final titleCtrl = TextEditingController(
      text: '${plan.planTitle} - Campus Renewal',
    );
    final activeSchoolId = model.activeContext?.schoolId;
    int? targetSchoolId =
        (activeSchoolId != null && activeSchoolId > 0) ? activeSchoolId : null;

    await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Generate School SaaS Bill',
      subtitle: plan.planTitle,
      builder: (sheetCtx) {
        return _SettingsControllersScope(
          controllers: [seatsCtrl, titleCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Wrap(
                    spacing: 8,
                    children: [
                      ChoiceChip(
                        label: const Text('School #1 (Aya Demo)'),
                        selected: targetSchoolId == 1,
                        onSelected:
                            (_) => setSheetState(() => targetSchoolId = 1),
                      ),
                      ChoiceChip(
                        label: const Text('School #2 (Riverbend)'),
                        selected: targetSchoolId == 2,
                        onSelected:
                            (_) => setSheetState(() => targetSchoolId = 2),
                      ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  AppTextField(label: 'Invoice Title', controller: titleCtrl),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Billed Student Seats',
                    controller: seatsCtrl,
                    keyboardType: TextInputType.number,
                  ),
                  const SizedBox(height: 16),
                  AppButton(
                    label: 'Issue SaaS Invoice',
                    expand: true,
                    onPressed:
                        targetSchoolId == null || targetSchoolId! <= 0
                            ? null
                            : () async {
                              final selectedSchoolId = targetSchoolId!;
                              final ok = await model
                                  .generateSchoolInvoiceFromPlan(
                                    subscriptionPlanId: plan.subscriptionPlanId,
                                    schoolId: selectedSchoolId,
                                    studentCount:
                                        int.tryParse(seatsCtrl.text.trim()) ??
                                        200,
                                    billTitle: titleCtrl.text,
                                  );
                              if (sheetCtx.mounted) {
                                Navigator.of(sheetCtx).pop(ok);
                              }
                            },
                  ),
                ],
              );
            },
          ),
        );
      },
    );
  }

  Future<void> _showClientNoteSheet({
    required BuildContext context,
    required SettingsViewModel model,
    AdminClientNote? existing,
  }) async {
    final titleCtrl = TextEditingController(text: existing?.title ?? '');
    final descCtrl = TextEditingController(text: existing?.description ?? '');
    final reminderCtrl = TextEditingController(
      text:
          existing?.reminderDate != null
              ? existing!.reminderDate!.substring(0, 10)
              : '2027-01-15',
    );
    final activeSchoolId = model.activeContext?.schoolId;
    int? schoolId =
        existing?.schoolId ??
        ((activeSchoolId != null && activeSchoolId > 0)
            ? activeSchoolId
            : null);
    var isReminder = existing?.isReminder ?? true;
    var status = existing?.followUpStatus ?? 'open';
    final formKey = GlobalKey<FormState>();

    await AppAdaptiveSheet.show<bool>(
      context: context,
      title:
          existing == null
              ? 'New Client Reminder Note'
              : 'Edit Client Reminder Note',
      subtitle: 'Founder CRM follow-up & renewal tracking',
      builder: (sheetCtx) {
        return _SettingsControllersScope(
          controllers: [titleCtrl, descCtrl, reminderCtrl],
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
                      children: [
                        ChoiceChip(
                          label: const Text('Aya Demo Academy (#1)'),
                          selected: schoolId == 1,
                          onSelected: (_) => setSheetState(() => schoolId = 1),
                        ),
                        ChoiceChip(
                          label: const Text('Riverbend School (#2)'),
                          selected: schoolId == 2,
                          onSelected: (_) => setSheetState(() => schoolId = 2),
                        ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Reminder / Note Title',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              (v == null || v.trim().isEmpty)
                                  ? 'Note title is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Follow-Up Notes',
                      controller: descCtrl,
                    ),
                    SwitchListTile(
                      contentPadding: EdgeInsets.zero,
                      title: const Text('Schedule Reminder Date'),
                      value: isReminder,
                      onChanged: (v) => setSheetState(() => isReminder = v),
                    ),
                    if (isReminder) ...[
                      AppTextField(
                        label: 'Reminder Date (YYYY-MM-DD)',
                        controller: reminderCtrl,
                      ),
                      const SizedBox(height: 12),
                    ],
                    Wrap(
                      spacing: 8,
                      children: [
                        for (final s in const [
                          'open',
                          'in_progress',
                          'completed',
                        ])
                          ChoiceChip(
                            label: Text(s.replaceAll('_', ' ').toUpperCase()),
                            selected: status == s,
                            onSelected: (_) => setSheetState(() => status = s),
                          ),
                      ],
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      label:
                          existing == null
                              ? 'Save Client Note'
                              : 'Update Client Note',
                      expand: true,
                      onPressed:
                          schoolId == null || schoolId! <= 0
                              ? null
                              : () async {
                                if (!formKey.currentState!.validate()) return;
                                final selectedSchoolId = schoolId!;
                                final ok = await model.saveClientNote(
                                  existingNoteId: existing?.clientNoteId,
                                  schoolId: selectedSchoolId,
                                  title: titleCtrl.text,
                                  description: descCtrl.text,
                                  isReminder: isReminder,
                                  reminderDate:
                                      isReminder ? reminderCtrl.text : null,
                                  followUpStatus: status,
                                );
                                if (sheetCtx.mounted) {
                                  Navigator.of(sheetCtx).pop(ok);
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
}

class _SettingsControllersScope extends StatefulWidget {
  const _SettingsControllersScope({
    required this.controllers,
    required this.child,
  });

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_SettingsControllersScope> createState() =>
      _SettingsControllersScopeState();
}

class _SettingsControllersScopeState extends State<_SettingsControllersScope> {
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

class _SettingsProfileSummaryCard extends StatelessWidget {
  const _SettingsProfileSummaryCard({
    required this.user,
    required this.role,
    required this.roleLabel,
    required this.onEditProfile,
  });

  final UserSummary user;
  final AyaRoleThemeId role;
  final String roleLabel;
  final VoidCallback onEditProfile;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.colorScheme;
    final contact =
        user.email.isNotEmpty
            ? user.email
            : (user.phone.isNotEmpty ? user.phone : 'Account profile');
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: LayoutBuilder(
          builder: (context, constraints) {
            final compact = constraints.maxWidth < 420;
            final summaryRow = Row(
              children: [
                AppRoleAvatar(name: user.name, role: role, radius: 22),
                const SizedBox(width: 16),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        user.name,
                        style: theme.textTheme.titleMedium,
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                      ),
                      const SizedBox(height: 2),
                      if (compact) ...[
                        Text(
                          roleLabel,
                          style: theme.textTheme.bodySmall?.copyWith(
                            color: colors.onSurfaceVariant,
                            fontWeight: FontWeight.w600,
                          ),
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                        ),
                        Text(
                          contact,
                          style: theme.textTheme.bodyMedium?.copyWith(
                            color: colors.onSurfaceVariant,
                          ),
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                        ),
                      ] else
                        Text(
                          '$roleLabel · $contact',
                          style: theme.textTheme.bodyMedium?.copyWith(
                            color: colors.onSurfaceVariant,
                          ),
                          maxLines: 2,
                          overflow: TextOverflow.ellipsis,
                        ),
                    ],
                  ),
                ),
                if (!compact) ...[
                  const SizedBox(width: 12),
                  FilledButton.tonalIcon(
                    onPressed: onEditProfile,
                    icon: const Icon(Icons.person_outline_rounded, size: 18),
                    label: const Text('Edit profile'),
                  ),
                ],
              ],
            );
            if (!compact) return summaryRow;
            return Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                summaryRow,
                const SizedBox(height: 12),
                Align(
                  alignment: Alignment.centerLeft,
                  child: FilledButton.tonalIcon(
                    onPressed: onEditProfile,
                    icon: const Icon(Icons.person_outline_rounded, size: 18),
                    label: const Text('Edit profile'),
                  ),
                ),
              ],
            );
          },
        ),
      ),
    );
  }
}

class _ServerConnectedDevicesCard extends StatelessWidget {
  const _ServerConnectedDevicesCard({
    required this.currentServerUrl,
    required this.hasServerOverride,
    this.onSwitchServer,
    this.onResetToDefault,
    this.onOpenConnectQr,
  });

  final String currentServerUrl;
  final bool hasServerOverride;
  final VoidCallback? onSwitchServer;
  final VoidCallback? onResetToDefault;
  final VoidCallback? onOpenConnectQr;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final normalized = AppConfig.normalizeBaseUrl(currentServerUrl);
    final uri = Uri.tryParse(normalized);
    final isHttps = uri?.scheme == 'https';
    final hasUrl = normalized.isNotEmpty;
    final hasNonDefaultPort =
        uri != null &&
        uri.hasPort &&
        !((uri.scheme == 'https' && uri.port == 443) ||
            (uri.scheme == 'http' && uri.port == 80));
    final displayServer =
        hasUrl
            ? ((uri != null && uri.host.isNotEmpty)
                ? (hasNonDefaultPort ? '${uri.host}:${uri.port}' : uri.host)
                : normalized)
            : 'Default Aya Cloud';

    return DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: surfaces.cardBorder),
        boxShadow: surfaces.cardShadows,
      ),
      child: Column(
        children: [
          Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Icon(
                      isHttps ? Icons.lock_outline : Icons.dns_outlined,
                      size: 20,
                      color: isHttps ? scheme.primary : scheme.onSurfaceVariant,
                    ),
                    const SizedBox(width: 12),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            'School server',
                            style: theme.textTheme.bodyMedium?.copyWith(
                              fontWeight: FontWeight.w600,
                              color: scheme.onSurface,
                            ),
                          ),
                          const SizedBox(height: 2),
                          Text(
                            displayServer,
                            style:
                                hasUrl
                                    ? TextStyle(
                                      fontFamily: 'monospace',
                                      fontSize:
                                          theme.textTheme.bodySmall?.fontSize ??
                                          12,
                                      height: theme.textTheme.bodySmall?.height,
                                      color: scheme.onSurfaceVariant,
                                    )
                                    : AppTheme.dataTextStyle(
                                      theme.textTheme.bodySmall?.copyWith(
                                        color: scheme.onSurfaceVariant,
                                      ),
                                      tabular: false,
                                    ),
                          ),
                        ],
                      ),
                    ),
                    const SizedBox(width: 8),
                    Wrap(
                      spacing: 6,
                      runSpacing: 6,
                      children: [
                        if (hasUrl)
                          AppStatusBadge(
                            label: isHttps ? 'HTTPS' : 'Local HTTP',
                            tone:
                                isHttps
                                    ? AppStatusTone.positive
                                    : AppStatusTone.warning,
                          ),
                        if (hasServerOverride)
                          const AppStatusBadge(
                            label: 'Custom server',
                            tone: AppStatusTone.primary,
                          ),
                      ],
                    ),
                  ],
                ),
                if (onSwitchServer != null || onResetToDefault != null) ...[
                  const SizedBox(height: 12),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      if (onSwitchServer != null)
                        OutlinedButton.icon(
                          onPressed: onSwitchServer,
                          icon: const Icon(Icons.swap_horiz, size: 17),
                          label: const Text('Switch server'),
                        ),
                      if (onResetToDefault != null)
                        TextButton(
                          onPressed: onResetToDefault,
                          child: const Text('Reset to default'),
                        ),
                    ],
                  ),
                ],
              ],
            ),
          ),
          if (onOpenConnectQr != null) ...[
            Divider(height: 1, color: surfaces.cardBorder),
            _ShortcutRow(
              icon: Icons.qr_code_2,
              title: 'School Connect QR & Link a Device',
              subtitle:
                  'Share your server link or create a one-time login QR code',
              trailing: FilledButton.tonalIcon(
                onPressed: onOpenConnectQr,
                icon: const Icon(Icons.qr_code_2, size: 18),
                label: const Text('Open QR'),
              ),
            ),
          ],
        ],
      ),
    );
  }
}
