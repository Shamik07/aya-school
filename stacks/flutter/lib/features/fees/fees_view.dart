import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:qr_flutter/qr_flutter.dart';
import 'package:stacked/stacked.dart';
import 'package:url_launcher/url_launcher.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/role_labels.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/dms/mock_dms_api.dart';
import '../../core/finance/finance_payroll_api.dart';
import '../../core/finance/finance_payroll_models.dart';
import '../../core/finance/mock_finance_payroll_api.dart';
import '../../core/masters/masters_api.dart';
import '../../core/ops/ops_api.dart';
import '../dms/dms_inline_preview.dart';
import '../dms/entity_document_vault.dart';
import 'fees_sheets.dart';
import 'fees_view_model.dart';
import 'payment_gateway_widgets.dart';

String _formatShortDate(String? raw) {
  if (raw == null || raw.trim().isEmpty) return '';
  final trimmed = raw.trim();
  final datePart = trimmed.length >= 10 ? trimmed.substring(0, 10) : trimmed;
  final parsed = DateTime.tryParse(datePart);
  if (parsed == null) return datePart;
  const months = <String>[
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
  return '${parsed.day} ${months[parsed.month - 1]} ${parsed.year}';
}

String _formatMonthLabel(String ym) {
  if (ym.isEmpty) return 'All Months';
  final parts = ym.split('-');
  if (parts.length != 2) return ym;
  final year = int.tryParse(parts[0]);
  final month = int.tryParse(parts[1]);
  if (year == null || month == null || month < 1 || month > 12) return ym;
  const months = <String>[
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
  return '${months[month - 1]} $year';
}

Future<bool> _confirmFinanceAction({
  required BuildContext context,
  required String title,
  required String message,
  required String confirmLabel,
  bool destructive = false,
}) async {
  final scheme = Theme.of(context).colorScheme;
  final confirmed = await showDialog<bool>(
    context: context,
    builder:
        (dialogCtx) => AlertDialog(
          title: Text(title),
          content: Text(message),
          actions: [
            TextButton(
              autofocus: destructive,
              onPressed: () => Navigator.of(dialogCtx).pop(false),
              child: const Text('Cancel'),
            ),
            FilledButton(
              style:
                  destructive
                      ? FilledButton.styleFrom(
                        backgroundColor: scheme.error,
                        foregroundColor: scheme.onError,
                      )
                      : null,
              onPressed: () => Navigator.of(dialogCtx).pop(true),
              child: Text(confirmLabel),
            ),
          ],
        ),
  );
  return confirmed == true;
}

class FeesView extends StatefulWidget {
  const FeesView({
    required this.authApi,
    required this.opsApi,
    this.financePayrollApi,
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
  final FinancePayrollApi? financePayrollApi;
  final MastersApi? mastersApi;
  final DmsApi? dmsApi;
  final FilePickerAdapter? filePicker;
  final FileDownloadAdapter? fileDownloader;
  final Diagnostics diagnostics;
  final bool embedded;

  @override
  State<FeesView> createState() => _FeesViewState();
}

class _FeesViewState extends State<FeesView> {
  late final DmsApi _dmsApi =
      widget.dmsApi ?? MockDmsApi(authApi: widget.authApi);
  late final FinancePayrollApi _financeApi = _resolveFinanceApi();
  late final FilePickerAdapter _filePicker =
      widget.filePicker ?? MemoryFilePickerAdapter();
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
          content: Text('Could not open official PDF receipt preview.'),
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
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text(
            'Copy the School UPI ID or scan the QR code in your UPI app.',
          ),
        ),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<FeesViewModel>.reactive(
      viewModelBuilder:
          () => FeesViewModel(
            widget.authApi,
            widget.opsApi,
            widget.diagnostics,
            financePayrollApi: _financeApi,
            mastersApi: widget.mastersApi,
          ),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        return LayoutBuilder(
          builder: (context, outerConstraints) {
            final isCompact = outerConstraints.maxWidth < 600;
            return AppPageScaffold(
              maxWidth: null,
              padding:
                  isCompact
                      ? const EdgeInsets.symmetric(horizontal: 16, vertical: 16)
                      : const EdgeInsets.symmetric(
                        horizontal: 24,
                        vertical: 16,
                      ),
              appBar:
                  widget.embedded
                      ? null
                      : AppBar(title: const Text('Fees & Cash Flow')),
              title: widget.embedded ? 'Fees & Cash Flow' : null,
              subtitle:
                  'School UPI payments, verification, monthly cash flow, and staff payroll',
              onRefresh: model.load,
              body:
                  model.isAccessDenied
                      ? const AyaSystemGuardCard(
                        kind: AyaSystemGuardKind.forbidden,
                        title: 'Access restricted',
                        message:
                            'You do not have permission to view school fees or payroll. Contact your school office if you need access.',
                      )
                      : Column(
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        children: [
                          if (model.visibleDomains.length > 1) ...[
                            _buildDomainBar(model),
                            const SizedBox(height: 12),
                          ],
                          if (model.errorMessage != null)
                            Semantics(
                              container: true,
                              liveRegion: true,
                              child: AppErrorState(
                                title: 'Finances unavailable',
                                message: model.errorMessage!,
                                onRetry: model.load,
                              ),
                            )
                          else if (model.isBusy && !model.hasLoaded)
                            const AppSkeletonList(
                              label: 'Loading campus finance ledger',
                            )
                          else ...[
                            _buildKpiSummaryStrip(context, model),
                            if (model.actionErrorMessage != null) ...[
                              const SizedBox(height: 12),
                              _ActionErrorBanner(
                                message: model.actionErrorMessage!,
                              ),
                            ],
                            const SizedBox(height: 12),
                            if (model.domain == FinanceDomain.studentFees)
                              _StudentFeesDomainView(
                                model: model,
                                authApi: widget.authApi,
                                dmsApi: _dmsApi,
                                filePicker: _filePicker,
                                fileDownloader: _fileDownloader,
                                diagnostics: widget.diagnostics,
                                onOpenReceipt: _openDocumentPreview,
                                onLaunchUpi: _launchUpiDeepLink,
                              )
                            else if (model.domain == FinanceDomain.cashFlow)
                              _CashFlowDomainView(
                                model: model,
                                authApi: widget.authApi,
                                dmsApi: _dmsApi,
                                filePicker: _filePicker,
                                fileDownloader: _fileDownloader,
                                diagnostics: widget.diagnostics,
                                onOpenVoucher: _openDocumentPreview,
                              )
                            else
                              _StaffPayrollDomainView(
                                model: model,
                                onOpenPayslip: _openDocumentPreview,
                              ),
                          ],
                        ],
                      ),
            );
          },
        );
      },
    );
  }

  Widget _buildDomainBar(FeesViewModel model) {
    return LayoutBuilder(
      builder: (context, constraints) {
        final compact = constraints.maxWidth < 460;
        return SingleChildScrollView(
          scrollDirection: Axis.horizontal,
          child: SegmentedButton<FinanceDomain>(
            style: SegmentedButton.styleFrom(minimumSize: const Size(0, 48)),
            showSelectedIcon: !compact,
            segments: [
              if (model.canAccessStudentFees)
                ButtonSegment<FinanceDomain>(
                  value: FinanceDomain.studentFees,
                  label: const Text('Student Fees'),
                  icon: compact ? null : const Icon(Icons.qr_code_2_rounded),
                ),
              if (model.canViewCashflow)
                ButtonSegment<FinanceDomain>(
                  value: FinanceDomain.cashFlow,
                  label: const Text('Cash Flow'),
                  icon:
                      compact
                          ? null
                          : const Icon(Icons.account_balance_wallet_outlined),
                ),
              if (model.canViewPayroll)
                ButtonSegment<FinanceDomain>(
                  value: FinanceDomain.staffPayroll,
                  label: const Text('Staff Payroll'),
                  icon: compact ? null : const Icon(Icons.badge_outlined),
                ),
            ],
            selected: {model.domain},
            onSelectionChanged:
                model.isBusy
                    ? null
                    : (selection) =>
                        unawaited(model.setDomain(selection.first)),
          ),
        );
      },
    );
  }

  Widget _buildKpiSummaryStrip(BuildContext context, FeesViewModel model) {
    final openBillCount = model.studentFees.where((b) => !b.isPaid).length;
    final utrQueueCount = model.pendingVerificationQueue.length;
    final receiptCount = model.filteredPaidLedger.length;

    final metrics = switch (model.domain) {
      FinanceDomain.studentFees => <_FinanceKpiItem>[
        _FinanceKpiItem(
          label: 'Pending Dues',
          value: AppUpiCheckoutCard.formatInr(model.totalReceivableAmount),
          badgeLabel: openBillCount == 0 ? 'All clear' : '$openBillCount open',
          tone:
              openBillCount > 0
                  ? AppStatusTone.warning
                  : AppStatusTone.positive,
        ),
        if (model.canViewFinanceGovernance)
          _FinanceKpiItem(
            label: 'Payments to verify',
            value: '$utrQueueCount',
            badgeLabel: utrQueueCount > 0 ? 'Review' : 'Clear',
            tone:
                utrQueueCount > 0
                    ? AppStatusTone.warning
                    : AppStatusTone.positive,
          ),
        _FinanceKpiItem(
          label: 'Collected',
          value: AppUpiCheckoutCard.formatInr(model.totalCollectedAmount),
          badgeLabel:
              receiptCount == 1 ? '1 receipt' : '$receiptCount receipts',
          tone: AppStatusTone.positive,
        ),
        if (model.canViewFinanceGovernance && model.feeSettings.mdrSavedInr > 0)
          _FinanceKpiItem(
            label: 'Gateway Fees Saved',
            value: AppUpiCheckoutCard.formatInr(model.feeSettings.mdrSavedInr),
            badgeLabel: 'Direct UPI ₹0',
            tone: AppStatusTone.positive,
          ),
        if (model.canViewFinanceGovernance)
          _FinanceKpiItem(
            label: 'Fee Plans',
            value: '${model.feePlans.length}',
            badgeLabel: model.feePlans.isEmpty ? 'Setup' : 'Active',
            tone:
                model.feePlans.isEmpty
                    ? AppStatusTone.warning
                    : AppStatusTone.neutral,
          ),
      ],
      FinanceDomain.cashFlow => () {
        final summary = model.cashflow?.summary;
        final inc = summary?.totalIncome ?? 0;
        final exp = summary?.totalExpense ?? 0;
        final net = summary?.net ?? 0;
        final voucherCount = model.cashflow?.entries.length ?? 0;
        return <_FinanceKpiItem>[
          _FinanceKpiItem(
            label: 'Total Income',
            value: AppUpiCheckoutCard.formatInr(inc),
            badgeLabel: 'Inflow',
            tone: AppStatusTone.positive,
          ),
          _FinanceKpiItem(
            label: 'Total Expense',
            value: AppUpiCheckoutCard.formatInr(exp),
            badgeLabel: 'Outflow',
            tone: AppStatusTone.warning,
          ),
          _FinanceKpiItem(
            label: 'Net Balance',
            value: AppUpiCheckoutCard.formatInr(net),
            badgeLabel:
                model.cashFlowMonthFilter.isEmpty
                    ? 'All months'
                    : _formatMonthLabel(model.cashFlowMonthFilter),
            tone: net >= 0 ? AppStatusTone.positive : AppStatusTone.error,
          ),
          _FinanceKpiItem(
            label: 'Vouchers',
            value: '$voucherCount',
            badgeLabel: 'Archived',
            tone: AppStatusTone.neutral,
          ),
        ];
      }(),
      FinanceDomain.staffPayroll => <_FinanceKpiItem>[
        if (model.canViewPayrollOversight)
          _FinanceKpiItem(
            label: 'Pay Structures',
            value: '${model.salaryPackages.length}',
            badgeLabel: 'Configured',
            tone: AppStatusTone.neutral,
          ),
        if (model.canViewPayrollOversight)
          _FinanceKpiItem(
            label: 'Payroll Runs',
            value: '${model.payrollRuns.length}',
            badgeLabel:
                model.payrollMonthFilter.isEmpty
                    ? 'Active'
                    : _formatMonthLabel(model.payrollMonthFilter),
            tone: AppStatusTone.neutral,
          ),
        if (model.canViewPayrollOversight)
          _FinanceKpiItem(
            label: 'Paid Slips',
            value: '${model.employeeSalaries.where((s) => s.isPaid).length}',
            badgeLabel: '${model.employeeSalaries.length} staff',
            tone: AppStatusTone.positive,
          ),
        if (model.canAccessMyPayslips)
          _FinanceKpiItem(
            label: 'My Payslips',
            value: '${model.myPayslips.length}',
            badgeLabel: model.myPayslips.isEmpty ? 'None yet' : 'PDF Ready',
            tone:
                model.myPayslips.isEmpty
                    ? AppStatusTone.neutral
                    : AppStatusTone.positive,
          ),
      ],
    };

    if (metrics.isEmpty) return const SizedBox.shrink();

    final scheme = Theme.of(context).colorScheme;
    final theme = Theme.of(context);

    final isDark = Theme.of(context).brightness == Brightness.dark;
    Color dotColorFor(AppStatusTone tone) =>
        AppStatusBadge.dotColor(tone, isDark: isDark, scheme: scheme);

    Widget buildTile(_FinanceKpiItem item) => MergeSemantics(
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Container(
                  width: 6,
                  height: 6,
                  decoration: BoxDecoration(
                    color: dotColorFor(item.tone),
                    shape: BoxShape.circle,
                  ),
                ),
                const SizedBox(width: 6),
                Expanded(
                  child: Text(
                    item.label,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: theme.textTheme.labelMedium?.copyWith(
                      color: scheme.onSurfaceVariant,
                      fontWeight: FontWeight.w500,
                    ),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 6),
            Row(
              crossAxisAlignment: CrossAxisAlignment.baseline,
              textBaseline: TextBaseline.alphabetic,
              children: [
                Flexible(
                  child: Text(
                    item.value,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: AppTheme.tabular(
                      theme.textTheme.titleLarge?.copyWith(
                            fontWeight: FontWeight.w700,
                            color: scheme.onSurface,
                          ) ??
                          const TextStyle(fontSize: 20),
                    ),
                  ),
                ),
                const SizedBox(width: 8),
                AppStatusBadge(label: item.badgeLabel, tone: item.tone),
              ],
            ),
          ],
        ),
      ),
    );

    return LayoutBuilder(
      builder: (context, constraints) {
        final wide = constraints.maxWidth >= 720 && metrics.length >= 2;
        final container = DecoratedBox(
          decoration: BoxDecoration(
            color: scheme.surfaceContainerLowest,
            borderRadius: BorderRadius.circular(12),
            border: Border.all(color: scheme.outlineVariant),
          ),
          child:
              wide
                  ? IntrinsicHeight(
                    child: Row(
                      crossAxisAlignment: CrossAxisAlignment.stretch,
                      children: [
                        for (var i = 0; i < metrics.length; i++) ...[
                          Expanded(child: buildTile(metrics[i])),
                          if (i < metrics.length - 1)
                            VerticalDivider(
                              width: 1,
                              thickness: 1,
                              indent: 14,
                              endIndent: 14,
                              color: scheme.outlineVariant,
                            ),
                        ],
                      ],
                    ),
                  )
                  : Column(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      for (var r = 0; r < (metrics.length / 2).ceil(); r++) ...[
                        Row(
                          children: [
                            Expanded(child: buildTile(metrics[r * 2])),
                            if (r * 2 + 1 < metrics.length) ...[
                              VerticalDivider(
                                width: 1,
                                thickness: 1,
                                color: scheme.outlineVariant,
                              ),
                              Expanded(child: buildTile(metrics[r * 2 + 1])),
                            ] else
                              const Expanded(child: SizedBox.shrink()),
                          ],
                        ),
                        if (r < (metrics.length / 2).ceil() - 1)
                          Divider(
                            height: 1,
                            thickness: 1,
                            color: scheme.outlineVariant,
                          ),
                      ],
                    ],
                  ),
        );
        return container;
      },
    );
  }
}

class _FinanceKpiItem {
  const _FinanceKpiItem({
    required this.label,
    required this.value,
    required this.badgeLabel,
    required this.tone,
  });

  final String label;
  final String value;
  final String badgeLabel;
  final AppStatusTone tone;
}

class _ActionErrorBanner extends StatelessWidget {
  const _ActionErrorBanner({required this.message});

  final String message;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return Semantics(
      container: true,
      liveRegion: true,
      child: Card(
        color: scheme.errorContainer,
        child: Padding(
          padding: const EdgeInsets.all(12),
          child: Row(
            children: [
              Icon(Icons.error_outline_rounded, color: scheme.onErrorContainer),
              const SizedBox(width: 8),
              Expanded(
                child: Text(
                  message,
                  style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                    color: scheme.onErrorContainer,
                    fontWeight: FontWeight.w600,
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

// =============================================================================
// DOMAIN A — 6-Tab Student Fees & Direct UPI/QR Checkout (`S3.1`)
// =============================================================================

class _StudentFeesDomainView extends StatelessWidget {
  const _StudentFeesDomainView({
    required this.model,
    required this.authApi,
    required this.dmsApi,
    required this.filePicker,
    required this.fileDownloader,
    required this.diagnostics,
    required this.onOpenReceipt,
    required this.onLaunchUpi,
  });

  final FeesViewModel model;
  final AuthApi authApi;
  final DmsApi dmsApi;
  final FilePickerAdapter filePicker;
  final FileDownloadAdapter fileDownloader;
  final Diagnostics diagnostics;
  final Future<void> Function(int? documentId) onOpenReceipt;
  final Future<void> Function(String upiUri) onLaunchUpi;

  static String _tabLabel(StudentFeesTab tab, FeesViewModel model) =>
      switch (tab) {
        StudentFeesTab.duesAndUpi => 'Dues & UPI',
        StudentFeesTab.utrQueue =>
          'To Verify (${model.pendingVerificationQueue.length})',
        StudentFeesTab.paidLedger => 'Paid Receipts',
        StudentFeesTab.feePlans => 'Fee Plans',
        StudentFeesTab.yearlyFees => 'Class Fees',
        StudentFeesTab.upiSettings => 'Settings',
      };

  @override
  Widget build(BuildContext context) {
    final tabs = model.visibleFeesTabs;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        PaymentReturnStatusBanner(model: model, onOpenReceipt: onOpenReceipt),
        if (tabs.length > 1) ...[
          AyaUnderlineTabs(
            horizontalPadding: 0,
            selectedKey: model.feesTab.name,
            onSelected: (key) {
              final next = tabs.firstWhere((t) => t.name == key);
              unawaited(model.setFeesTab(next));
            },
            tabs: [
              for (final tab in tabs)
                AyaUnderlineTab(key: tab.name, label: _tabLabel(tab, model)),
            ],
          ),
          const SizedBox(height: 12),
        ],
        switch (model.feesTab) {
          StudentFeesTab.duesAndUpi => _DuesAndUpiMasterDetailTab(
            model: model,
            authApi: authApi,
            dmsApi: dmsApi,
            filePicker: filePicker,
            fileDownloader: fileDownloader,
            diagnostics: diagnostics,
            onOpenReceipt: onOpenReceipt,
            onLaunchUpi: onLaunchUpi,
          ),
          StudentFeesTab.utrQueue => _UtrVerificationQueueTab(
            model: model,
            filePicker: filePicker,
            fileDownloader: fileDownloader,
            onOpenReceipt: onOpenReceipt,
          ),
          StudentFeesTab.paidLedger => _PaidLedgerTab(
            model: model,
            onOpenReceipt: onOpenReceipt,
          ),
          StudentFeesTab.feePlans => _FeePlansCrudTab(model: model),
          StudentFeesTab.yearlyFees => _YearlyClassFeesCrudTab(model: model),
          StudentFeesTab.upiSettings => _UpiGstSettingsTab(
            model: model,
            fileDownloader: fileDownloader,
          ),
        },
      ],
    );
  }
}

class _DuesAndUpiMasterDetailTab extends StatelessWidget {
  const _DuesAndUpiMasterDetailTab({
    required this.model,
    required this.authApi,
    required this.dmsApi,
    required this.filePicker,
    required this.fileDownloader,
    required this.diagnostics,
    required this.onOpenReceipt,
    required this.onLaunchUpi,
  });

  final FeesViewModel model;
  final AuthApi authApi;
  final DmsApi dmsApi;
  final FilePickerAdapter filePicker;
  final FileDownloadAdapter fileDownloader;
  final Diagnostics diagnostics;
  final Future<void> Function(int? documentId) onOpenReceipt;
  final Future<void> Function(String upiUri) onLaunchUpi;

  @override
  Widget build(BuildContext context) {
    if (model.studentFees.isEmpty) {
      return const AppEmptyState(
        title: 'No student fee dues',
        message: 'Assigned student fee bills and UPI receipts appear here.',
        icon: Icons.payments_outlined,
      );
    }

    return LayoutBuilder(
      builder: (context, constraints) {
        final isSplit =
            constraints.maxWidth >= AppMasterDetailScaffold.splitBreakpoint;
        final activeBill =
            model.selectedStudentBill ??
            (isSplit ? model.studentFees.firstOrNull : null);

        final masterList = Padding(
          padding: EdgeInsets.only(right: isSplit ? 12 : 0),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              const AppSectionHeader(title: 'Student Fee Bills'),
              const SizedBox(height: 8),
              for (final bill in model.studentFees) ...[
                _StudentBillTile(
                  bill: bill,
                  selected: activeBill?.feeStudentId == bill.feeStudentId,
                  onTap:
                      () =>
                          unawaited(model.selectStudentBill(bill.feeStudentId)),
                ),
                const SizedBox(height: 8),
              ],
            ],
          ),
        );

        final detailPane =
            activeBill == null
                ? null
                : Padding(
                  padding:
                      isSplit
                          ? const EdgeInsets.only(left: 12)
                          : const EdgeInsets.only(top: 12),
                  child: AnimatedSwitcher(
                    duration: AyaMotion.durationOf(context, AyaMotion.fast),
                    child: KeyedSubtree(
                      key: ValueKey<int>(activeBill.feeStudentId),
                      child: _BillUpiCheckoutInspector(
                        bill: activeBill,
                        model: model,
                        authApi: authApi,
                        dmsApi: dmsApi,
                        filePicker: filePicker,
                        fileDownloader: fileDownloader,
                        diagnostics: diagnostics,
                        onOpenReceipt: onOpenReceipt,
                        onLaunchUpi: onLaunchUpi,
                      ),
                    ),
                  ),
                );

        return AppMasterDetailScaffold(
          masterWidth: 360,
          master: masterList,
          detail: detailPane,
          hasSelection: activeBill != null,
          detailTitle:
              activeBill != null
                  ? '${activeBill.feeTitle} • ${activeBill.studentName}'
                  : null,
          onClearSelection: () => unawaited(model.selectStudentBill(null)),
          emptyDetailTitle: 'Select a student fee bill',
          emptyDetailMessage:
              'Open any fee invoice to scan the school UPI QR code, enter your 12-digit UPI Transaction ID, or download PDF receipts.',
          emptyDetailIcon: Icons.qr_code_2_rounded,
        );
      },
    );
  }
}

class _StudentBillTile extends StatelessWidget {
  const _StudentBillTile({
    required this.bill,
    required this.selected,
    required this.onTap,
  });

  final Stage3StudentFeeBill bill;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    final status = bill.upiStatus;

    return Semantics(
      button: true,
      selected: selected,
      child: Card(
        clipBehavior: Clip.antiAlias,
        color:
            selected
                ? scheme.primaryContainer.withValues(alpha: 0.35)
                : scheme.surfaceContainerLowest,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(12),
          side: BorderSide(
            color: selected ? scheme.primary : scheme.outlineVariant,
            width: selected ? 1.5 : 1,
          ),
        ),
        child: InkWell(
          key: ValueKey<String>('student_fee_tile_${bill.feeStudentId}'),
          onTap: onTap,
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
            child: LayoutBuilder(
              builder: (context, constraints) {
                final badge = AppStatusBadge(
                  label: status.label,
                  tone: status.badgeTone,
                  icon: status.badgeIcon,
                );
                final textColumn = Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      '${bill.feeTitle} • ${bill.studentName}',
                      style: Theme.of(context).textTheme.titleSmall?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(
                      'Payable ${AppUpiCheckoutCard.formatInr(bill.totalPayable)}'
                      '${bill.utrNumber != null ? ' • Payment ID ${bill.utrNumber}' : ''}',
                      style: AppTheme.tabular(
                        Theme.of(context).textTheme.bodyMedium?.copyWith(
                              color: scheme.onSurfaceVariant,
                            ) ??
                            const TextStyle(fontSize: 14),
                      ),
                    ),
                  ],
                );
                if (constraints.maxWidth < 460) {
                  return Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [textColumn, const SizedBox(height: 8), badge],
                  );
                }
                return Row(
                  children: [
                    Expanded(child: textColumn),
                    const SizedBox(width: 12),
                    Flexible(child: badge),
                  ],
                );
              },
            ),
          ),
        ),
      ),
    );
  }
}

class _BillUpiCheckoutInspector extends StatelessWidget {
  const _BillUpiCheckoutInspector({
    required this.bill,
    required this.model,
    required this.authApi,
    required this.dmsApi,
    required this.filePicker,
    required this.fileDownloader,
    required this.diagnostics,
    required this.onOpenReceipt,
    required this.onLaunchUpi,
  });

  final Stage3StudentFeeBill bill;
  final FeesViewModel model;
  final AuthApi authApi;
  final DmsApi dmsApi;
  final FilePickerAdapter filePicker;
  final FileDownloadAdapter fileDownloader;
  final Diagnostics diagnostics;
  final Future<void> Function(int? documentId) onOpenReceipt;
  final Future<void> Function(String upiUri) onLaunchUpi;

  @override
  Widget build(BuildContext context) {
    final intent = model.upiIntentsByBill[bill.feeStudentId];
    final intentFailed = model.failedUpiIntentIds.contains(bill.feeStudentId);
    final intentLoading = model.loadingUpiIntentIds.contains(bill.feeStudentId);
    final payee = intent?.merchantName ?? model.feeSettings.merchantName;
    final vpa = intent?.receiverUpiId ?? model.feeSettings.receiverUpiId;
    final gstin = intent?.gstin ?? model.feeSettings.gstin;
    final payable = intent?.totalPayable ?? bill.totalPayable;
    final upiUri = intent?.upiUri;
    final formattedExpiry = _formatShortDate(bill.dateExpiry);

    Widget? qrWidget;
    VoidCallback? launchCallback;
    if (upiUri != null && upiUri.isNotEmpty) {
      qrWidget = QrImageView(data: upiUri, size: 136);
      launchCallback = () => unawaited(onLaunchUpi(upiUri));
    }

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        if (!bill.isPaid &&
            model.canCreateUpiIntent &&
            intent == null &&
            (intentFailed || intentLoading))
          Card(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Row(
                children: [
                  Icon(
                    intentFailed
                        ? Icons.error_outline_rounded
                        : Icons.qr_code_2_rounded,
                    color:
                        intentFailed
                            ? Theme.of(context).colorScheme.error
                            : Theme.of(context).colorScheme.onSurfaceVariant,
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Text(
                      intentFailed
                          ? 'Could not load verified school UPI QR code.'
                          : 'Preparing verified school UPI QR code...',
                    ),
                  ),
                  if (intentFailed)
                    TextButton(
                      onPressed:
                          () => unawaited(
                            model.retryUpiIntent(bill.feeStudentId),
                          ),
                      child: const Text('Retry'),
                    ),
                ],
              ),
            ),
          ),
        if (!bill.isPaid &&
            model.canCreateUpiIntent &&
            intent == null &&
            (intentFailed || intentLoading))
          const SizedBox(height: 8),
        OnlineGatewayCheckoutPanel(
          model: model,
          bill: bill,
          directUpiChild: AppUpiCheckoutCard(
            payeeName: payee,
            receiverUpiId: vpa,
            gstin: gstin,
            title: bill.feeTitle,
            subtitle:
                '${bill.studentName}'
                '${formattedExpiry.isNotEmpty ? ' • Due $formattedExpiry' : ''}',
            totalPayableLabel: AppUpiCheckoutCard.formatInr(payable),
            status: bill.upiStatus,
            lineItems: intent?.checkoutLineItems ?? bill.checkoutLineItems,
            qrCodeWidget: qrWidget,
            onLaunchUpiApp: launchCallback,
            submittedUtr: bill.utrNumber,
            rejectionReason: bill.reconciliationNote,
            receiptNumber:
                bill.receiptDocumentId != null
                    ? '#${bill.receiptDocumentId}'
                    : null,
            isSubmittingUtr: model.isSaving,
            onSubmitUtr:
                (model.isExStudent || model.isPrincipal || model.isTrustee)
                    ? null
                    : (utr) async {
                      final ok = await model.submitStudentUtr(
                        bill.feeStudentId,
                        utr,
                      );
                      if (!context.mounted) return;
                      ScaffoldMessenger.of(context).showSnackBar(
                        SnackBar(
                          content: Text(
                            ok
                                ? 'Payment ID $utr submitted for Accounts verification.'
                                : (model.actionErrorMessage ??
                                    'Could not submit payment ID.'),
                          ),
                        ),
                      );
                    },
            showAdminReconcileActions: model.canReconcileFees,
            isReconciling: model.isSaving,
            onAdminApprove: () async {
              final confirmed = await _confirmFinanceAction(
                context: context,
                title: 'Approve payment?',
                message:
                    'Verify payment ID ${bill.utrNumber ?? 'N/A'} from ${bill.studentName} for ${AppUpiCheckoutCard.formatInr(payable)} and issue an official PDF receipt?',
                confirmLabel: 'Approve & Issue Receipt',
              );
              if (!confirmed || !context.mounted) return;
              final settled = await model.reconcileStudentUtr(
                bill.feeStudentId,
                approve: true,
              );
              if (!context.mounted || settled == null) return;
              ScaffoldMessenger.of(context).showSnackBar(
                const SnackBar(
                  content: Text(
                    'Payment verified & official PDF receipt archived.',
                  ),
                ),
              );
            },
            onAdminReject:
                () => unawaited(
                  showRejectUtrSheet(
                    context: context,
                    model: model,
                    bill: bill,
                  ),
                ),
            onViewReceipt:
                bill.receiptDocumentId == null
                    ? null
                    : () => unawaited(onOpenReceipt(bill.receiptDocumentId)),
          ),
        ),
        if (!bill.isPaid && (model.isPrincipal || model.canReconcileFees)) ...[
          const SizedBox(height: 12),
          Align(
            alignment: Alignment.centerRight,
            child: OutlinedButton.icon(
              key: ValueKey<String>('remind_parent_btn_${bill.feeStudentId}'),
              onPressed: () async {
                final signed = await model.createSignedPaymentLink(
                  bill.feeStudentId,
                );
                final text =
                    signed?.whatsappText ??
                    'Gentle reminder from Aya: ${bill.feeTitle} '
                        '(${AyaLabels.formatIndianCurrency(payable)}) is awaiting payment'
                        '${formattedExpiry.isNotEmpty ? ' (due $formattedExpiry)' : ''}. '
                        'Please view details in the Aya app.';
                final uri = Uri.https('wa.me', '/', {'text': text});
                unawaited(
                  launchUrl(
                    uri,
                    mode: LaunchMode.externalApplication,
                    webOnlyWindowName: '_blank',
                  ),
                );
              },
              icon: const Icon(Icons.chat_outlined, size: 18),
              label: const Text('Remind Parent'),
            ),
          ),
        ],
        if (!bill.isPaid && model.canReconcileFees) ...[
          const SizedBox(height: 12),
          Align(
            alignment: Alignment.centerRight,
            child: OutlinedButton.icon(
              key: ValueKey<String>('counter_collect_btn_${bill.feeStudentId}'),
              onPressed:
                  model.isSaving
                      ? null
                      : () async {
                        final ok = await showCounterCollectionSheet(
                          context: context,
                          model: model,
                          bill: bill,
                          mastersApi: model.mastersApi,
                        );
                        if (ok && context.mounted) {
                          ScaffoldMessenger.of(context).showSnackBar(
                            const SnackBar(
                              content: Text(
                                'Counter payment recorded & PDF receipt generated.',
                              ),
                            ),
                          );
                        }
                      },
              icon: const Icon(Icons.point_of_sale_outlined, size: 18),
              label: const Text('Manual Counter Collection'),
            ),
          ),
        ],
        if (bill.receiptDocumentId != null) ...[
          const SizedBox(height: 16),
          EntityDocumentVault(
            authApi: authApi,
            dmsApi: dmsApi,
            filePicker: filePicker,
            fileDownloader: fileDownloader,
            entityType: 'student',
            entityId: bill.studentId,
            entityLabel: 'Documents for ${bill.studentName}',
            defaultScope: DmsVisibilityScope.accountsFinance,
            diagnostics: diagnostics,
          ),
        ],
      ],
    );
  }
}

class _UtrVerificationQueueTab extends StatelessWidget {
  const _UtrVerificationQueueTab({
    required this.model,
    required this.filePicker,
    required this.fileDownloader,
    required this.onOpenReceipt,
  });

  final FeesViewModel model;
  final FilePickerAdapter filePicker;
  final FileDownloadAdapter fileDownloader;
  final Future<void> Function(int? documentId) onOpenReceipt;

  @override
  Widget build(BuildContext context) {
    final queue = model.pendingVerificationQueue;
    final unpaidBills = model.studentFees.where((b) => !b.isPaid).toList();

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: 12,
          runSpacing: 8,
          children: [
            const AppSectionHeader(title: 'Payments awaiting verification'),
            if (model.canReconcileFees)
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  OutlinedButton.icon(
                    key: const ValueKey<String>('auto_match_bank_csv_btn'),
                    onPressed:
                        () => unawaited(
                          showBankStatementAutoMatchSheet(
                            context: context,
                            model: model,
                            filePicker: filePicker,
                          ),
                        ),
                    icon: const Icon(Icons.upload_file_outlined, size: 18),
                    label: const Text('Auto-Match Bank CSV'),
                  ),
                  if (unpaidBills.isNotEmpty)
                    OutlinedButton.icon(
                      onPressed: () async {
                        final selected = model.selectedStudentBill;
                        Stage3StudentFeeBill? targetBill =
                            (selected != null && !selected.isPaid)
                                ? selected
                                : (unpaidBills.length == 1
                                    ? unpaidBills.first
                                    : null);
                        targetBill ??= await showDialog<Stage3StudentFeeBill>(
                          context: context,
                          builder:
                              (dialogCtx) => SimpleDialog(
                                title: const Text('Select student fee bill'),
                                children: [
                                  for (final b in unpaidBills)
                                    SimpleDialogOption(
                                      onPressed:
                                          () => Navigator.of(dialogCtx).pop(b),
                                      child: Text(
                                        '${b.studentName} • ${b.feeTitle} (${AppUpiCheckoutCard.formatInr(b.totalPayable)})',
                                      ),
                                    ),
                                ],
                              ),
                        );
                        if (targetBill == null || !context.mounted) return;
                        await showCounterCollectionSheet(
                          context: context,
                          model: model,
                          bill: targetBill,
                          mastersApi: model.mastersApi,
                        );
                      },
                      icon: const Icon(Icons.point_of_sale_outlined, size: 18),
                      label: const Text('Counter Collection'),
                    ),
                ],
              ),
          ],
        ),
        const SizedBox(height: 12),
        GatewayAccountsAlertAndSettlementCard(
          model: model,
          fileDownloader: fileDownloader,
        ),
        if (queue.isEmpty)
          const AppEmptyState(
            title: 'All payments reviewed',
            message: 'All submitted UPI payment references have been verified.',
            icon: Icons.task_alt_outlined,
          )
        else
          for (final bill in queue) ...[
            Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      alignment: WrapAlignment.spaceBetween,
                      children: [
                        Text(
                          '${bill.studentName} • ${bill.feeTitle}',
                          style: Theme.of(context).textTheme.titleMedium
                              ?.copyWith(fontWeight: FontWeight.w700),
                        ),
                        AppStatusBadge(
                          label: AppUpiCheckoutCard.formatInr(
                            bill.totalPayable,
                          ),
                          tone: AppStatusTone.warning,
                        ),
                      ],
                    ),
                    const SizedBox(height: 6),
                    Text(
                      'Submitted NPCI UTR: ${bill.utrNumber ?? 'N/A'}'
                      '${bill.upiTxnRef != null ? ' • Ref ${bill.upiTxnRef}' : ''}',
                      style: Theme.of(context).textTheme.bodyMedium,
                    ),
                    if (model.canReconcileFees) ...[
                      const SizedBox(height: 12),
                      Wrap(
                        spacing: 12,
                        runSpacing: 8,
                        children: [
                          AppButton(
                            key: ValueKey<String>(
                              'utr_queue_approve_${bill.feeStudentId}',
                            ),
                            label: 'Approve & Issue Receipt',
                            icon: Icons.check_circle_outline_rounded,
                            isBusy: model.isSaving,
                            onPressed: () async {
                              final confirmed = await _confirmFinanceAction(
                                context: context,
                                title: 'Approve payment?',
                                message:
                                    'Verify payment ID ${bill.utrNumber ?? 'N/A'} from ${bill.studentName} for ${AppUpiCheckoutCard.formatInr(bill.totalPayable)} and issue an official PDF receipt?',
                                confirmLabel: 'Approve & Issue Receipt',
                              );
                              if (!confirmed || !context.mounted) return;
                              final res = await model.reconcileStudentUtr(
                                bill.feeStudentId,
                                approve: true,
                              );
                              if (!context.mounted || res == null) return;
                              ScaffoldMessenger.of(context).showSnackBar(
                                SnackBar(
                                  content: const Text(
                                    'Payment approved & official PDF receipt archived.',
                                  ),
                                  action:
                                      res.receiptDocumentId != null
                                          ? SnackBarAction(
                                            label: 'Preview PDF',
                                            onPressed:
                                                () => unawaited(
                                                  onOpenReceipt(
                                                    res.receiptDocumentId,
                                                  ),
                                                ),
                                          )
                                          : null,
                                ),
                              );
                            },
                          ),
                          AppButton(
                            key: ValueKey<String>(
                              'utr_queue_reject_${bill.feeStudentId}',
                            ),
                            label: 'Reject UTR',
                            icon: Icons.cancel_outlined,
                            variant: AppButtonVariant.outlined,
                            onPressed:
                                model.isSaving
                                    ? null
                                    : () => unawaited(
                                      showRejectUtrSheet(
                                        context: context,
                                        model: model,
                                        bill: bill,
                                      ),
                                    ),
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
}

class _PaidLedgerTab extends StatelessWidget {
  const _PaidLedgerTab({required this.model, required this.onOpenReceipt});

  final FeesViewModel model;
  final Future<void> Function(int? documentId) onOpenReceipt;

  @override
  Widget build(BuildContext context) {
    final rows = model.filteredPaidLedger;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        TextField(
          key: const ValueKey<String>('paid_ledger_search_input'),
          onChanged: model.setPaidLedgerQuery,
          decoration: const InputDecoration(
            labelText:
                'Search paid receipts by student, fee head, or 12-digit UTR',
            prefixIcon: Icon(Icons.search),
          ),
        ),
        const SizedBox(height: 16),
        if (rows.isEmpty)
          const AppEmptyState(
            title: 'No settled receipts match',
            message: 'Verified UPI and counter fee receipts appear here.',
            icon: Icons.receipt_long_outlined,
          )
        else
          for (final rec in rows) ...[
            Card(
              child: ListTile(
                title: Text('${rec.studentName} • ${rec.feeTitle}'),
                subtitle: Text(
                  'Paid ${AppUpiCheckoutCard.formatInr(rec.amountPaid)}'
                  ' • ${(rec.collectedMethod ?? 'upi').toUpperCase()}'
                  '${rec.utrNumber != null ? ' • UTR ${rec.utrNumber}' : ''}',
                ),
                trailing:
                    rec.receiptDocumentId != null
                        ? OutlinedButton.icon(
                          key: ValueKey<String>(
                            'paid_ledger_preview_${rec.feeStudentId}',
                          ),
                          onPressed:
                              () => unawaited(
                                onOpenReceipt(rec.receiptDocumentId),
                              ),
                          icon: const Icon(
                            Icons.picture_as_pdf_outlined,
                            size: 16,
                          ),
                          label: const Text('Receipt PDF'),
                        )
                        : const AppStatusBadge(
                          label: 'Paid',
                          tone: AppStatusTone.positive,
                        ),
              ),
            ),
            const SizedBox(height: 8),
          ],
      ],
    );
  }
}

class _FeePlansCrudTab extends StatelessWidget {
  const _FeePlansCrudTab({required this.model});

  final FeesViewModel model;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: 12,
          runSpacing: 8,
          children: [
            const AppSectionHeader(title: 'Installment & Annual Fee Plans'),
            if (model.canReconcileFees)
              AppButton(
                key: const ValueKey<String>('new_fee_plan_btn'),
                label: 'New Fee Plan',
                icon: Icons.add,
                onPressed:
                    () => unawaited(
                      showFeePlanUpsertSheet(context: context, model: model),
                    ),
              ),
          ],
        ),
        const SizedBox(height: 12),
        if (model.feePlans.isEmpty)
          const AppEmptyState(
            title: 'No fee plans configured',
            message: 'Create annual or multi-installment campus fee plans.',
            icon: Icons.event_repeat_outlined,
          )
        else
          for (final plan in model.feePlans) ...[
            Card(
              child: ListTile(
                title: Text(plan.planTitle),
                subtitle: Text(
                  '${plan.hasInstallments ? '${plan.numberOfInstallments} installments' : 'Single annual payment'}'
                  ' • Base ${AppUpiCheckoutCard.formatInr(plan.totalPreTaxCost)}'
                  ' • ${plan.taxTitle} ${plan.taxRate.toStringAsFixed(0)}%'
                  ' • Total ${AppUpiCheckoutCard.formatInr(plan.totalPostTax)}',
                ),
                trailing:
                    model.canReconcileFees
                        ? Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            IconButton(
                              tooltip: 'Edit fee plan',
                              onPressed:
                                  () => unawaited(
                                    showFeePlanUpsertSheet(
                                      context: context,
                                      model: model,
                                      existing: plan,
                                    ),
                                  ),
                              icon: const Icon(Icons.edit_outlined),
                            ),
                            IconButton(
                              tooltip: 'Delete fee plan',
                              onPressed: () async {
                                final confirmed = await _confirmFinanceAction(
                                  context: context,
                                  title: 'Delete fee plan?',
                                  message:
                                      'Delete "${plan.planTitle}"? Existing student bills will not be removed.',
                                  confirmLabel: 'Delete',
                                  destructive: true,
                                );
                                if (!confirmed) return;
                                await model.removeFeePlan(plan.feePlanId);
                              },
                              icon: const Icon(Icons.delete_outline),
                            ),
                          ],
                        )
                        : AppStatusBadge(
                          label: AppUpiCheckoutCard.formatInr(
                            plan.totalPostTax,
                          ),
                          tone: AppStatusTone.primary,
                        ),
              ),
            ),
            const SizedBox(height: 8),
          ],
      ],
    );
  }
}

class _YearlyClassFeesCrudTab extends StatelessWidget {
  const _YearlyClassFeesCrudTab({required this.model});

  final FeesViewModel model;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: 12,
          runSpacing: 8,
          children: [
            const AppSectionHeader(title: 'Yearly & Class Fee Structures'),
            if (model.canReconcileFees)
              AppButton(
                key: const ValueKey<String>('new_fee_structure_btn'),
                label: 'New Fee Structure',
                icon: Icons.add,
                onPressed:
                    () => unawaited(
                      showFeeStructureUpsertSheet(
                        context: context,
                        model: model,
                      ),
                    ),
              ),
          ],
        ),
        const SizedBox(height: 12),
        if (model.feesCatalog.isEmpty)
          const AppEmptyState(
            title: 'No fee structures published',
            message: 'Publish itemized school and class fee structures.',
            icon: Icons.list_alt_outlined,
          )
        else
          for (final fee in model.feesCatalog) ...[
            Card(
              child: ListTile(
                title: Text(fee.title),
                subtitle: Text(
                  '${fee.feeType.toUpperCase()} • ${fee.lineItems.length} item(s)'
                  ' • Total ${AppUpiCheckoutCard.formatInr(fee.totalPostTax)}'
                  '${fee.hasLateFee ? ' • Late Fee ${AppUpiCheckoutCard.formatInr(fee.lateFee)}' : ''}',
                ),
                trailing:
                    model.canReconcileFees
                        ? Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            IconButton(
                              tooltip: 'Edit fee structure',
                              onPressed:
                                  () => unawaited(
                                    showFeeStructureUpsertSheet(
                                      context: context,
                                      model: model,
                                      existing: fee,
                                    ),
                                  ),
                              icon: const Icon(Icons.edit_outlined),
                            ),
                            IconButton(
                              tooltip: 'Delete fee structure',
                              onPressed: () async {
                                final confirmed = await _confirmFinanceAction(
                                  context: context,
                                  title: 'Delete fee structure?',
                                  message:
                                      'Delete "${fee.title}" from the school fee catalog?',
                                  confirmLabel: 'Delete',
                                  destructive: true,
                                );
                                if (!confirmed) return;
                                await model.removeFeeStructure(fee.feeId);
                              },
                              icon: const Icon(Icons.delete_outline),
                            ),
                          ],
                        )
                        : AppStatusBadge(
                          label: AppUpiCheckoutCard.formatInr(fee.totalPostTax),
                          tone: AppStatusTone.primary,
                        ),
              ),
            ),
            const SizedBox(height: 8),
          ],
      ],
    );
  }
}

class _UpiGstSettingsTab extends StatefulWidget {
  const _UpiGstSettingsTab({required this.model, required this.fileDownloader});

  final FeesViewModel model;
  final FileDownloadAdapter fileDownloader;

  @override
  State<_UpiGstSettingsTab> createState() => _UpiGstSettingsTabState();
}

class _UpiGstSettingsTabState extends State<_UpiGstSettingsTab> {
  late final TextEditingController _vpaCtrl;
  late final TextEditingController _merchantCtrl;
  late final TextEditingController _gstinCtrl;
  late final TextEditingController _taxRateCtrl;
  late final TextEditingController _taxTitleCtrl;
  late final TextEditingController _graceCtrl;
  late final TextEditingController _lateFeeCtrl;
  final GlobalKey<FormState> _formKey = GlobalKey<FormState>();

  @override
  void initState() {
    super.initState();
    final s = widget.model.feeSettings;
    _vpaCtrl = TextEditingController(text: s.receiverUpiId);
    _merchantCtrl = TextEditingController(text: s.merchantName);
    _gstinCtrl = TextEditingController(text: s.gstin ?? '');
    _taxRateCtrl = TextEditingController(
      text: FeesViewModel.formatEditableAmount(s.defaultTaxRate),
    );
    _taxTitleCtrl = TextEditingController(text: s.defaultTaxTitle);
    _graceCtrl = TextEditingController(text: '${s.lateFeeGraceDays}');
    _lateFeeCtrl = TextEditingController(
      text: FeesViewModel.formatEditableAmount(s.lateFeeFlatAmount),
    );
  }

  @override
  void didUpdateWidget(covariant _UpiGstSettingsTab oldWidget) {
    super.didUpdateWidget(oldWidget);
    final oldS = oldWidget.model.feeSettings;
    final newS = widget.model.feeSettings;
    if (oldS.receiverUpiId != newS.receiverUpiId ||
        oldS.merchantName != newS.merchantName ||
        oldS.gstin != newS.gstin ||
        oldS.defaultTaxRate != newS.defaultTaxRate ||
        oldS.defaultTaxTitle != newS.defaultTaxTitle ||
        oldS.lateFeeGraceDays != newS.lateFeeGraceDays ||
        oldS.lateFeeFlatAmount != newS.lateFeeFlatAmount) {
      _vpaCtrl.text = newS.receiverUpiId;
      _merchantCtrl.text = newS.merchantName;
      _gstinCtrl.text = newS.gstin ?? '';
      _taxRateCtrl.text = FeesViewModel.formatEditableAmount(
        newS.defaultTaxRate,
      );
      _taxTitleCtrl.text = newS.defaultTaxTitle;
      _graceCtrl.text = '${newS.lateFeeGraceDays}';
      _lateFeeCtrl.text = FeesViewModel.formatEditableAmount(
        newS.lateFeeFlatAmount,
      );
    }
  }

  @override
  void dispose() {
    _vpaCtrl.dispose();
    _merchantCtrl.dispose();
    _gstinCtrl.dispose();
    _taxRateCtrl.dispose();
    _taxTitleCtrl.dispose();
    _graceCtrl.dispose();
    _lateFeeCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final readOnly = !widget.model.canReconcileFees;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Card(
          child: Padding(
            padding: const EdgeInsets.all(20),
            child: Form(
              key: _formKey,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  const AppSectionHeader(
                    title: 'Direct School UPI & GST Settings',
                  ),
                  const SizedBox(height: 16),
                  AppTextField(
                    label: 'School UPI ID',
                    controller: _vpaCtrl,
                    enabled: !readOnly,
                    validator:
                        (v) =>
                            (v == null || !v.contains('@'))
                                ? 'Enter valid UPI ID (e.g. ayacampus@sbi)'
                                : null,
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Legal Merchant / Trust Payee Name',
                    controller: _merchantCtrl,
                    enabled: !readOnly,
                    validator:
                        (v) =>
                            (v == null || v.trim().isEmpty)
                                ? 'Merchant name is required'
                                : null,
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'School / Trust GSTIN (optional)',
                    controller: _gstinCtrl,
                    enabled: !readOnly,
                  ),
                  const SizedBox(height: 12),
                  Row(
                    children: [
                      Expanded(
                        child: AppTextField(
                          label: 'Default Tax Title',
                          controller: _taxTitleCtrl,
                          enabled: !readOnly,
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: AppTextField(
                          label: 'Default Tax Rate (%)',
                          controller: _taxRateCtrl,
                          keyboardType: const TextInputType.numberWithOptions(
                            decimal: true,
                          ),
                          enabled: !readOnly,
                          validator: (v) {
                            final parsed = double.tryParse(v?.trim() ?? '');
                            if (parsed == null ||
                                !parsed.isFinite ||
                                parsed < 0 ||
                                parsed > 100) {
                              return 'Enter 0 to 100';
                            }
                            return null;
                          },
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  Row(
                    children: [
                      Expanded(
                        child: AppTextField(
                          label: 'Late-Fee Grace Days',
                          controller: _graceCtrl,
                          keyboardType: TextInputType.number,
                          enabled: !readOnly,
                          validator: (v) {
                            final parsed = int.tryParse(v?.trim() ?? '');
                            if (parsed == null || parsed < 0 || parsed > 365) {
                              return 'Enter 0 to 365';
                            }
                            return null;
                          },
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: AppTextField(
                          label: 'Flat Late Fee (INR)',
                          controller: _lateFeeCtrl,
                          keyboardType: const TextInputType.numberWithOptions(
                            decimal: true,
                          ),
                          enabled: !readOnly,
                          validator: (v) {
                            final parsed = double.tryParse(v?.trim() ?? '');
                            if (parsed == null ||
                                !parsed.isFinite ||
                                parsed < 0) {
                              return 'Enter 0 or more';
                            }
                            return null;
                          },
                        ),
                      ),
                    ],
                  ),
                  if (!readOnly) ...[
                    const SizedBox(height: 16),
                    AppButton(
                      key: const ValueKey<String>('save_upi_settings_btn'),
                      label: 'Save UPI & GST Settings',
                      icon: Icons.save_outlined,
                      isBusy: widget.model.isSaving,
                      onPressed: () async {
                        if (!_formKey.currentState!.validate()) return;
                        final ok = await widget.model.saveUpiAndGstSettings(
                          receiverUpiId: _vpaCtrl.text,
                          merchantName: _merchantCtrl.text,
                          gstin: _gstinCtrl.text,
                          defaultTaxRate:
                              double.tryParse(_taxRateCtrl.text.trim()) ?? 0,
                          defaultTaxTitle: _taxTitleCtrl.text,
                          lateFeeGraceDays:
                              int.tryParse(_graceCtrl.text.trim()) ?? 7,
                          lateFeeFlatAmount:
                              double.tryParse(_lateFeeCtrl.text.trim()) ?? 0,
                        );
                        if (!context.mounted) return;
                        ScaffoldMessenger.of(context).showSnackBar(
                          SnackBar(
                            content: Text(
                              ok
                                  ? 'School UPI & GST settings updated.'
                                  : 'Could not save settings.',
                            ),
                          ),
                        );
                      },
                    ),
                  ],
                ],
              ),
            ),
          ),
        ),
        const SizedBox(height: 16),
        PaymentGatewaySettingsCard(
          model: widget.model,
          fileDownloader: widget.fileDownloader,
        ),
      ],
    );
  }
}

// =============================================================================
// DOMAIN B — Monthly CashFlow CRUD (`S3.2`)
// =============================================================================

class _CashFlowDomainView extends StatelessWidget {
  const _CashFlowDomainView({
    required this.model,
    required this.authApi,
    required this.dmsApi,
    required this.filePicker,
    required this.fileDownloader,
    required this.diagnostics,
    required this.onOpenVoucher,
  });

  final FeesViewModel model;
  final AuthApi authApi;
  final DmsApi dmsApi;
  final FilePickerAdapter filePicker;
  final FileDownloadAdapter fileDownloader;
  final Diagnostics diagnostics;
  final Future<void> Function(int? documentId) onOpenVoucher;

  @override
  Widget build(BuildContext context) {
    final report = model.cashflow;
    final entries = report?.entries ?? const <Stage3CashFlowEntry>[];
    final activeCashFlowId =
        model.selectedCashflowVaultId ?? entries.firstOrNull?.cashFlowId;

    final monthChoices = model.dynamicCashflowMonthChoices;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: 12,
          runSpacing: 8,
          children: [
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                for (final m in monthChoices)
                  ChoiceChip(
                    key: ValueKey<String>(
                      'cashflow_month_${m.isEmpty ? 'all' : m}',
                    ),
                    label: Text(_formatMonthLabel(m)),
                    selected: model.cashFlowMonthFilter == m,
                    onSelected: (_) => unawaited(model.setCashFlowMonth(m)),
                  ),
              ],
            ),
            if (model.canManageCashflow)
              AppButton(
                key: const ValueKey<String>('add_cashflow_entry_btn'),
                label: 'Add Entry',
                icon: Icons.add,
                onPressed:
                    () => unawaited(
                      showCashFlowUpsertSheet(
                        context: context,
                        model: model,
                        mastersApi: model.mastersApi,
                      ),
                    ),
              ),
          ],
        ),
        const SizedBox(height: 16),
        const AppSectionHeader(title: 'Income & Expenses Ledger'),
        const SizedBox(height: 8),
        if (entries.isEmpty)
          const AppEmptyState(
            title: 'No entries for selected month',
            message: 'Record vendor invoices, utilities, or fee collections.',
            icon: Icons.account_balance_wallet_outlined,
          )
        else
          for (final entry in entries) ...[
            Builder(
              builder: (ctx) {
                final entryScheme = Theme.of(ctx).colorScheme;
                final isSelected = entry.cashFlowId == activeCashFlowId;
                return Semantics(
                  selected: isSelected,
                  child: Card(
                    color:
                        isSelected
                            ? entryScheme.primaryContainer.withValues(
                              alpha: 0.35,
                            )
                            : entryScheme.surfaceContainerLowest,
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(12),
                      side: BorderSide(
                        color:
                            isSelected
                                ? entryScheme.primary
                                : entryScheme.outlineVariant,
                        width: isSelected ? 1.5 : 1,
                      ),
                    ),
                    child: InkWell(
                      borderRadius: BorderRadius.circular(12),
                      onTap: () => model.selectCashflowVault(entry.cashFlowId),
                      child: Padding(
                        padding: const EdgeInsets.symmetric(
                          horizontal: 16,
                          vertical: 12,
                        ),
                        child: Wrap(
                          alignment: WrapAlignment.spaceBetween,
                          crossAxisAlignment: WrapCrossAlignment.center,
                          spacing: 12,
                          runSpacing: 8,
                          children: [
                            ConstrainedBox(
                              constraints: const BoxConstraints(maxWidth: 520),
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text(
                                    entry.title,
                                    style: Theme.of(ctx).textTheme.titleSmall
                                        ?.copyWith(fontWeight: FontWeight.w600),
                                  ),
                                  const SizedBox(height: 2),
                                  Text(
                                    '${_formatMonthLabel(entry.month)} • ${entry.type.replaceAll('_', ' ').toUpperCase()}'
                                    '${entry.vendorName != null ? ' • ${entry.vendorName}' : ''}',
                                    style: Theme.of(
                                      ctx,
                                    ).textTheme.bodySmall?.copyWith(
                                      color: entryScheme.onSurfaceVariant,
                                    ),
                                  ),
                                ],
                              ),
                            ),
                            Wrap(
                              spacing: 6,
                              crossAxisAlignment: WrapCrossAlignment.center,
                              children: [
                                AppStatusBadge(
                                  label:
                                      '${entry.isIncome ? '+' : '-'} ${AppUpiCheckoutCard.formatInr(entry.amount)}',
                                  tone:
                                      entry.isIncome
                                          ? AppStatusTone.positive
                                          : AppStatusTone.warning,
                                ),
                                if (entry.documentId != null)
                                  IconButton(
                                    tooltip:
                                        'Preview voucher PDF for ${entry.title}',
                                    onPressed:
                                        () => unawaited(
                                          onOpenVoucher(entry.documentId),
                                        ),
                                    icon: const Icon(
                                      Icons.picture_as_pdf_outlined,
                                    ),
                                  ),
                                if (model.canManageCashflow &&
                                    entry.type.toLowerCase() != 'student_fee' &&
                                    entry.type.toLowerCase() != 'salary') ...[
                                  IconButton(
                                    tooltip: 'Edit entry ${entry.title}',
                                    onPressed:
                                        () => unawaited(
                                          showCashFlowUpsertSheet(
                                            context: ctx,
                                            model: model,
                                            existing: entry,
                                            mastersApi: model.mastersApi,
                                          ),
                                        ),
                                    icon: const Icon(Icons.edit_outlined),
                                  ),
                                  IconButton(
                                    tooltip: 'Delete entry ${entry.title}',
                                    onPressed: () async {
                                      final confirmed = await _confirmFinanceAction(
                                        context: ctx,
                                        title: 'Delete ledger entry?',
                                        message:
                                            'Delete "${entry.title}" (${AppUpiCheckoutCard.formatInr(entry.amount)})?',
                                        confirmLabel: 'Delete',
                                        destructive: true,
                                      );
                                      if (!confirmed) return;
                                      await model.removeCashFlowEntry(
                                        entry.cashFlowId,
                                      );
                                    },
                                    icon: const Icon(Icons.delete_outline),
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
              },
            ),
            const SizedBox(height: 8),
          ],
        if (activeCashFlowId != null) ...[
          const SizedBox(height: 12),
          EntityDocumentVault(
            authApi: authApi,
            dmsApi: dmsApi,
            filePicker: filePicker,
            fileDownloader: fileDownloader,
            entityType: 'cash_flow',
            entityId: activeCashFlowId,
            entityLabel: 'Invoices & Vouchers (#$activeCashFlowId)',
            defaultScope: DmsVisibilityScope.accountsFinance,
            diagnostics: diagnostics,
          ),
        ],
      ],
    );
  }
}

// =============================================================================
// DOMAIN C — 4-Tab Staff Payroll (`S3.2`)
// =============================================================================

class _StaffPayrollDomainView extends StatelessWidget {
  const _StaffPayrollDomainView({
    required this.model,
    required this.onOpenPayslip,
  });

  final FeesViewModel model;
  final Future<void> Function(int? documentId) onOpenPayslip;

  static String _tabLabel(PayrollTab tab) => switch (tab) {
    PayrollTab.packages => 'Pay Structures',
    PayrollTab.runs => 'Payroll Runs',
    PayrollTab.employeeSalaries => 'Staff Pay',
    PayrollTab.myPayslips => 'My Payslips',
  };

  @override
  Widget build(BuildContext context) {
    final tabs = model.visiblePayrollTabs;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        if (tabs.length > 1) ...[
          AyaUnderlineTabs(
            horizontalPadding: 0,
            selectedKey: model.payrollTab.name,
            onSelected: (key) {
              final next = tabs.firstWhere((t) => t.name == key);
              unawaited(model.setPayrollTab(next));
            },
            tabs: [
              for (final tab in tabs)
                AyaUnderlineTab(key: tab.name, label: _tabLabel(tab)),
            ],
          ),
          const SizedBox(height: 12),
        ],
        switch (model.payrollTab) {
          PayrollTab.packages => _SalaryPackagesTab(model: model),
          PayrollTab.runs => _PayrollRunsTab(model: model),
          PayrollTab.employeeSalaries => _EmployeeSalariesTab(
            model: model,
            onOpenPayslip: onOpenPayslip,
          ),
          PayrollTab.myPayslips => _MyPayslipsTab(
            model: model,
            onOpenPayslip: onOpenPayslip,
          ),
        },
      ],
    );
  }
}

class _SalaryPackagesTab extends StatelessWidget {
  const _SalaryPackagesTab({required this.model});

  final FeesViewModel model;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: 12,
          runSpacing: 8,
          children: [
            const AppSectionHeader(title: 'Employee Compensation Packages'),
            if (model.canManagePayrollOrHr)
              AppButton(
                key: const ValueKey<String>('new_salary_package_btn'),
                label: 'New Salary Package',
                icon: Icons.add,
                onPressed:
                    () => unawaited(
                      showSalaryPackageUpsertSheet(
                        context: context,
                        model: model,
                      ),
                    ),
              ),
          ],
        ),
        const SizedBox(height: 12),
        if (model.salaryPackages.isEmpty)
          const AppEmptyState(
            title: 'No compensation packages',
            message: 'Configure Base + HRA/DA/Transport - PF/TDS structures.',
            icon: Icons.work_outline,
          )
        else
          for (final pkg in model.salaryPackages) ...[
            Card(
              child: ListTile(
                title: Text(
                  '${pkg.title}'
                  '${pkg.employeeName != null ? ' • ${pkg.employeeName}' : ''}',
                ),
                subtitle: Text(
                  'Base ${AppUpiCheckoutCard.formatInr(pkg.baseSalary)}'
                  ' • Gross ${AppUpiCheckoutCard.formatInr(pkg.grossEarnings)}'
                  ' • Ded ${AppUpiCheckoutCard.formatInr(pkg.totalDeductions)}'
                  ' • Net ${AppUpiCheckoutCard.formatInr(pkg.netSalary)}',
                ),
                trailing:
                    model.canManagePayrollOrHr
                        ? Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            IconButton(
                              tooltip: 'Edit salary package',
                              onPressed:
                                  () => unawaited(
                                    showSalaryPackageUpsertSheet(
                                      context: context,
                                      model: model,
                                      existing: pkg,
                                    ),
                                  ),
                              icon: const Icon(Icons.edit_outlined),
                            ),
                            IconButton(
                              tooltip: 'Delete salary package',
                              onPressed: () async {
                                final confirmed = await _confirmFinanceAction(
                                  context: context,
                                  title: 'Delete pay structure?',
                                  message:
                                      'Delete "${pkg.title}" from available compensation packages?',
                                  confirmLabel: 'Delete',
                                  destructive: true,
                                );
                                if (!confirmed) return;
                                await model.removeSalaryPackage(pkg.packageId);
                              },
                              icon: const Icon(Icons.delete_outline),
                            ),
                          ],
                        )
                        : AppStatusBadge(
                          label:
                              'Net ${AppUpiCheckoutCard.formatInr(pkg.netSalary)}',
                          tone: AppStatusTone.primary,
                        ),
              ),
            ),
            const SizedBox(height: 8),
          ],
      ],
    );
  }
}

class _PayrollRunsTab extends StatelessWidget {
  const _PayrollRunsTab({required this.model});

  final FeesViewModel model;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: 12,
          runSpacing: 8,
          children: [
            const AppSectionHeader(title: 'Monthly Payroll Runs'),
            if (model.canManagePayrollOrHr)
              AppButton(
                key: const ValueKey<String>('generate_payroll_run_btn'),
                label: 'Generate Payroll Run',
                icon: Icons.play_arrow_outlined,
                onPressed: () async {
                  final res = await showCreatePayrollRunSheet(
                    context: context,
                    model: model,
                  );
                  if (res != null && context.mounted) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(
                        content: Text(
                          'Payroll run ${res.run?.month ?? ''} ready (${res.generatedCount} generated).',
                        ),
                      ),
                    );
                  }
                },
              ),
          ],
        ),
        const SizedBox(height: 12),
        if (model.payrollRuns.isEmpty)
          const AppEmptyState(
            title: 'No monthly payroll runs yet',
            message: 'Generate an idempotent monthly payroll run for YYYY-MM.',
            icon: Icons.calendar_today_outlined,
          )
        else
          for (final run in model.payrollRuns) ...[
            Card(
              child: ListTile(
                onTap: () async {
                  await model.setPayrollMonth(run.month);
                  await model.setPayrollTab(PayrollTab.employeeSalaries);
                },
                title: Text(
                  'Payroll Period ${run.month} (${run.employeeCount} staff)',
                ),
                subtitle: Text(
                  'Gross ${AppUpiCheckoutCard.formatInr(run.totalGross)}'
                  ' • Deductions ${AppUpiCheckoutCard.formatInr(run.totalDeductions)}'
                  ' • Net ${AppUpiCheckoutCard.formatInr(run.totalNet)}'
                  ' • ${run.paidCount} paid / ${run.pendingCount} pending',
                ),
                trailing: AppStatusBadge(
                  label: run.isReleased ? 'All Disbursed' : 'In Progress',
                  tone:
                      run.isReleased
                          ? AppStatusTone.positive
                          : AppStatusTone.warning,
                ),
              ),
            ),
            const SizedBox(height: 8),
          ],
      ],
    );
  }
}

class _EmployeeSalariesTab extends StatelessWidget {
  const _EmployeeSalariesTab({
    required this.model,
    required this.onOpenPayslip,
  });

  final FeesViewModel model;
  final Future<void> Function(int? documentId) onOpenPayslip;

  @override
  Widget build(BuildContext context) {
    final months = model.dynamicMonthChoices;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            for (final m in months)
              ChoiceChip(
                key: ValueKey<String>('payroll_roster_month_$m'),
                label: Text(_formatMonthLabel(m)),
                selected: model.payrollMonthFilter == m,
                onSelected: (_) => unawaited(model.setPayrollMonth(m)),
              ),
          ],
        ),
        const SizedBox(height: 12),
        if (model.employeeSalaries.isEmpty)
          const AppEmptyState(
            title: 'No employee salary rows for selected month',
            message: 'Generate a Monthly Payroll Run first to populate slips.',
            icon: Icons.people_outline,
          )
        else
          for (final sal in model.employeeSalaries) ...[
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
                          '${sal.employeeName} (${sal.employeeRegId}) • ${sal.month}',
                          style: Theme.of(context).textTheme.titleSmall
                              ?.copyWith(fontWeight: FontWeight.w700),
                        ),
                        const SizedBox(height: 4),
                        Text(
                          'Gross ${AppUpiCheckoutCard.formatInr(sal.earnings)}'
                          ' • Ded ${AppUpiCheckoutCard.formatInr(sal.deductions)}'
                          ' • Net ${AppUpiCheckoutCard.formatInr(sal.totalSalary)}',
                          style: Theme.of(context).textTheme.bodySmall,
                        ),
                      ],
                    ),
                    if (sal.isPaid)
                      Wrap(
                        spacing: 8,
                        crossAxisAlignment: WrapCrossAlignment.center,
                        children: [
                          const AppStatusBadge(
                            label: 'Paid',
                            tone: AppStatusTone.positive,
                          ),
                          if (sal.receiptDocumentId != null)
                            OutlinedButton.icon(
                              key: ValueKey<String>(
                                'preview_payslip_${sal.employeeSalaryId}',
                              ),
                              onPressed:
                                  () => unawaited(
                                    onOpenPayslip(sal.receiptDocumentId),
                                  ),
                              icon: const Icon(
                                Icons.picture_as_pdf_outlined,
                                size: 16,
                              ),
                              label: const Text('Payslip PDF'),
                            ),
                        ],
                      )
                    else if (model.canDisbursePayroll)
                      AppButton(
                        key: ValueKey<String>(
                          'pay_salary_${sal.employeeSalaryId}',
                        ),
                        label: 'Disburse & Generate PDF Payslip',
                        icon: Icons.send_outlined,
                        isBusy: model.isSaving,
                        onPressed: () async {
                          final confirmed = await _confirmFinanceAction(
                            context: context,
                            title: 'Disburse salary?',
                            message:
                                'Disburse ${AppUpiCheckoutCard.formatInr(sal.totalSalary)} to ${sal.employeeName} for ${_formatMonthLabel(sal.month)} and generate their official PDF payslip?',
                            confirmLabel: 'Confirm & Disburse',
                          );
                          if (!confirmed || !context.mounted) return;
                          final res = await model.disburseEmployeeSalary(
                            sal.employeeSalaryId,
                          );
                          if (!context.mounted || res == null) return;
                          ScaffoldMessenger.of(context).showSnackBar(
                            SnackBar(
                              content: Text(
                                'Salary disbursed to ${sal.employeeName} & PDF payslip archived.',
                              ),
                            ),
                          );
                        },
                      )
                    else
                      const AppStatusBadge(
                        label: 'Pending',
                        tone: AppStatusTone.warning,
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

class _MyPayslipsTab extends StatelessWidget {
  const _MyPayslipsTab({required this.model, required this.onOpenPayslip});

  final FeesViewModel model;
  final Future<void> Function(int? documentId) onOpenPayslip;

  @override
  Widget build(BuildContext context) {
    if (model.myPayslips.isEmpty) {
      return const AppEmptyState(
        title: 'No personal payslips yet',
        message: 'Your monthly salary slips and PDF downloads appear here.',
        icon: Icons.receipt_outlined,
      );
    }

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        const AppSectionHeader(title: 'My payslips'),
        const SizedBox(height: 12),
        for (final slip in model.myPayslips) ...[
          Card(
            child: ListTile(
              title: Text('${slip.month} • ${slip.employeeName}'),
              subtitle: Text(
                'Net ${AppUpiCheckoutCard.formatInr(slip.totalSalary)}'
                ' (Gross ${AppUpiCheckoutCard.formatInr(slip.earnings)} - Ded ${AppUpiCheckoutCard.formatInr(slip.deductions)})',
              ),
              trailing:
                  slip.isPaid && slip.receiptDocumentId != null
                      ? OutlinedButton.icon(
                        key: ValueKey<String>(
                          'my_payslip_preview_${slip.employeeSalaryId}',
                        ),
                        onPressed:
                            () => unawaited(
                              onOpenPayslip(slip.receiptDocumentId),
                            ),
                        icon: const Icon(
                          Icons.picture_as_pdf_outlined,
                          size: 16,
                        ),
                        label: const Text('Preview Payslip PDF'),
                      )
                      : AppStatusBadge(
                        label: slip.isPaid ? 'Paid' : 'Processing',
                        tone:
                            slip.isPaid
                                ? AppStatusTone.positive
                                : AppStatusTone.warning,
                      ),
            ),
          ),
          const SizedBox(height: 8),
        ],
      ],
    );
  }
}
