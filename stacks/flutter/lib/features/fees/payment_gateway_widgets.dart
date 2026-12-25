import 'dart:async';
import 'dart:convert';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:url_launcher/url_launcher.dart';

import '../../core/dms/file_download_adapter.dart';
import '../../core/finance/finance_payroll_models.dart';
import 'fees_view_model.dart';

/// Zero-jargon BYO Bharatiya Payment Gateway settings card for School Admins.
class PaymentGatewaySettingsCard extends StatefulWidget {
  const PaymentGatewaySettingsCard({
    required this.model,
    this.fileDownloader,
    super.key,
  });

  final FeesViewModel model;
  final FileDownloadAdapter? fileDownloader;

  @override
  State<PaymentGatewaySettingsCard> createState() =>
      _PaymentGatewaySettingsCardState();
}

class _PaymentGatewaySettingsCardState
    extends State<PaymentGatewaySettingsCard> {
  String _selectedProvider = 'none';
  String _environment = 'sandbox';
  bool _isActive = false;
  final Map<String, TextEditingController> _fieldCtrls =
      <String, TextEditingController>{};
  String? _lastTestBanner;
  bool _lastTestOk = false;

  @override
  void initState() {
    super.initState();
    _syncFromModel();
  }

  @override
  void didUpdateWidget(covariant PaymentGatewaySettingsCard oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.model.gatewayConfig.provider !=
            widget.model.gatewayConfig.provider ||
        oldWidget.model.gatewayConfig.environment !=
            widget.model.gatewayConfig.environment ||
        oldWidget.model.gatewayConfig.isActive !=
            widget.model.gatewayConfig.isActive) {
      _syncFromModel();
    }
  }

  void _syncFromModel() {
    final cfg = widget.model.gatewayConfig;
    _selectedProvider = cfg.configured ? cfg.provider : 'none';
    _environment = cfg.environment;
    _isActive = cfg.isActive;
    _rebuildControllers();
  }

  void _rebuildControllers() {
    final spec = _currentSpec();
    final cfg = widget.model.gatewayConfig;
    final desiredKeys =
        spec?.fields.map((f) => f.key).toSet() ?? const <String>{};
    final toRemove =
        _fieldCtrls.keys.where((k) => !desiredKeys.contains(k)).toList();
    for (final k in toRemove) {
      _fieldCtrls.remove(k)?.dispose();
    }
    if (spec != null) {
      for (final f in spec.fields) {
        final existingCtrl = _fieldCtrls[f.key];
        final masked =
            cfg.provider == spec.provider
                ? (cfg.maskedCredentials[f.key] ?? '')
                : '';
        // Populate non-secret fields; keep secret fields blank so blank preserves saved secret.
        final initialVal = f.secret ? '' : masked;
        if (existingCtrl == null) {
          _fieldCtrls[f.key] = TextEditingController(text: initialVal);
        } else if (!f.secret &&
            existingCtrl.text.isEmpty &&
            initialVal.isNotEmpty) {
          existingCtrl.text = initialVal;
        }
      }
    }
  }

  PaymentGatewayProviderSpec? _currentSpec() {
    for (final p in widget.model.gatewayProviders) {
      if (p.provider == _selectedProvider) return p;
    }
    return null;
  }

  @override
  void dispose() {
    for (final c in _fieldCtrls.values) {
      c.dispose();
    }
    super.dispose();
  }

  Future<void> _copyLink(String label, String url) async {
    await Clipboard.setData(ClipboardData(text: url));
    if (!mounted) return;
    ScaffoldMessenger.of(
      context,
    ).showSnackBar(SnackBar(content: Text('$label copied to clipboard.')));
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final cfg = widget.model.gatewayConfig;
    final readOnly = !widget.model.canReconcileFees;
    final spec = _currentSpec();

    return Card(
      child: Padding(
        padding: const EdgeInsets.all(20),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              children: [
                const Expanded(
                  child: AppSectionHeader(
                    title:
                        'Online Fee Payments (Cards, NetBanking & Instant UPI)',
                  ),
                ),
                AppStatusBadge(
                  label:
                      cfg.isActive
                          ? (cfg.environment == 'production'
                              ? 'Live'
                              : 'Test Mode')
                          : 'Direct UPI Only',
                  tone:
                      cfg.isActive
                          ? (cfg.environment == 'production'
                              ? AppStatusTone.positive
                              : AppStatusTone.warning)
                          : AppStatusTone.neutral,
                ),
              ],
            ),
            const SizedBox(height: 8),
            Text(
              'Optional: Connect your school\'s own Indian payment gateway for Cards, NetBanking, and auto-verified receipts. Direct School UPI QR (₹0 extra fee) always remains available.',
              style: theme.textTheme.bodySmall?.copyWith(
                color: theme.colorScheme.onSurfaceVariant,
              ),
            ),
            if (readOnly) ...[
              const SizedBox(height: 12),
              Container(
                padding: const EdgeInsets.all(10),
                decoration: BoxDecoration(
                  color: theme.colorScheme.surfaceContainerHighest.withValues(
                    alpha: 0.55,
                  ),
                  borderRadius: BorderRadius.circular(10),
                ),
                child: Row(
                  children: [
                    Icon(
                      Icons.lock_outline,
                      size: 16,
                      color: theme.colorScheme.onSurfaceVariant,
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: Text(
                        'Read-only mode · Demo and Trustee accounts can inspect settings without saving changes.',
                        style: theme.textTheme.bodySmall?.copyWith(
                          color: theme.colorScheme.onSurfaceVariant,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ],
            if (!cfg.publicUrlReady && cfg.publicUrlWarning != null) ...[
              const SizedBox(height: 12),
              Container(
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color: theme.colorScheme.tertiaryContainer.withValues(
                    alpha: 0.4,
                  ),
                  borderRadius: BorderRadius.circular(12),
                ),
                child: Text(
                  cfg.publicUrlWarning!,
                  style: theme.textTheme.bodySmall,
                ),
              ),
            ],
            const SizedBox(height: 16),
            DropdownButtonFormField<String>(
              key: const ValueKey<String>('pg_provider_dropdown'),
              initialValue: _selectedProvider,
              decoration: const InputDecoration(
                labelText: 'Payment Gateway Provider',
                border: OutlineInputBorder(),
              ),
              items: <DropdownMenuItem<String>>[
                const DropdownMenuItem<String>(
                  value: 'none',
                  child: Text('Direct School UPI Only (Disabled)'),
                ),
                for (final p in widget.model.gatewayProviders)
                  DropdownMenuItem<String>(
                    value: p.provider,
                    child: Text(p.label),
                  ),
              ],
              onChanged:
                  readOnly
                      ? null
                      : (v) {
                        if (v == null) return;
                        setState(() {
                          _selectedProvider = v;
                          _isActive = v != 'none';
                          _lastTestBanner = null;
                          _rebuildControllers();
                        });
                      },
            ),
            if (spec != null) ...[
              const SizedBox(height: 12),
              if (spec.setupSteps.isNotEmpty)
                Container(
                  padding: const EdgeInsets.all(12),
                  decoration: BoxDecoration(
                    color: theme.colorScheme.surfaceContainerHighest.withValues(
                      alpha: 0.45,
                    ),
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        'How to set up ${spec.label}:',
                        style: theme.textTheme.labelMedium?.copyWith(
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                      const SizedBox(height: 6),
                      for (var i = 0; i < spec.setupSteps.length; i++)
                        Padding(
                          padding: const EdgeInsets.only(bottom: 4),
                          child: Text(
                            '${i + 1}. ${spec.setupSteps[i]}',
                            style: theme.textTheme.bodySmall,
                          ),
                        ),
                    ],
                  ),
                ),
              const SizedBox(height: 12),
              SegmentedButton<String>(
                segments: const <ButtonSegment<String>>[
                  ButtonSegment<String>(
                    value: 'sandbox',
                    label: Text('Test Mode (Fake test payments)'),
                  ),
                  ButtonSegment<String>(
                    value: 'production',
                    label: Text('Live Mode (Real money from parents)'),
                  ),
                ],
                selected: <String>{_environment},
                onSelectionChanged:
                    readOnly
                        ? null
                        : (vals) {
                          setState(() => _environment = vals.first);
                        },
              ),
              if (_environment == 'sandbox') ...[
                const SizedBox(height: 8),
                Text(
                  'Test Mode is active: only school admins can see the Pay Online button until you switch to Live Mode.',
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: theme.colorScheme.tertiary,
                  ),
                ),
              ],
              const SizedBox(height: 12),
              for (final field in spec.fields) ...[
                AppTextField(
                  label: field.label,
                  hintText:
                      field.secret &&
                              cfg.provider == spec.provider &&
                              (cfg.maskedCredentials[field.key]?.isNotEmpty ??
                                  false)
                          ? 'Saved (${cfg.maskedCredentials[field.key]}) — leave blank to keep'
                          : field.placeholder,
                  controller: _fieldCtrls[field.key],
                  obscureText: field.secret,
                  enabled: !readOnly,
                ),
                const SizedBox(height: 10),
              ],
              if (cfg.configured && cfg.provider == spec.provider) ...[
                if (spec.requiresDashboardWebhookUrl && cfg.webhookUrl != null)
                  _CopyableLinkTile(
                    label:
                        'Auto-Receipt Notification Link (Paste in ${spec.label} dashboard)',
                    url: cfg.webhookUrl!,
                    onCopy:
                        () => _copyLink(
                          'Auto-Receipt Notification Link',
                          cfg.webhookUrl!,
                        ),
                  ),
                if (spec.requiresDashboardReturnUrl && cfg.returnUrl != null)
                  _CopyableLinkTile(
                    label:
                        'After-Payment Return Link (Whitelist in ${spec.label})',
                    url: cfg.returnUrl!,
                    onCopy:
                        () => _copyLink(
                          'After-Payment Return Link',
                          cfg.returnUrl!,
                        ),
                  ),
              ],
              SwitchListTile(
                contentPadding: EdgeInsets.zero,
                title: const Text('Enable Online Checkout'),
                value: _isActive,
                onChanged:
                    readOnly ? null : (v) => setState(() => _isActive = v),
              ),
            ],
            if (_lastTestBanner != null) ...[
              const SizedBox(height: 8),
              Container(
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color:
                      _lastTestOk
                          ? theme.colorScheme.primaryContainer.withValues(
                            alpha: 0.45,
                          )
                          : theme.colorScheme.errorContainer.withValues(
                            alpha: 0.45,
                          ),
                  borderRadius: BorderRadius.circular(12),
                ),
                child: Text(_lastTestBanner!, style: theme.textTheme.bodySmall),
              ),
            ],
            if (!readOnly) ...[
              const SizedBox(height: 14),
              Wrap(
                spacing: 12,
                runSpacing: 10,
                children: [
                  AppButton(
                    key: const ValueKey<String>('save_pg_config_btn'),
                    label: 'Save Gateway Settings',
                    icon: Icons.save_outlined,
                    isBusy: widget.model.isSaving,
                    onPressed: () async {
                      final creds = <String, String>{};
                      _fieldCtrls.forEach((k, c) {
                        final v = c.text.trim();
                        if (v.isNotEmpty) creds[k] = v;
                      });
                      final ok = await widget.model.savePaymentGatewayConfig(
                        provider: _selectedProvider,
                        environment: _environment,
                        isActive: _selectedProvider != 'none' && _isActive,
                        credentials: creds,
                      );
                      if (!context.mounted) return;
                      ScaffoldMessenger.of(context).showSnackBar(
                        SnackBar(
                          content: Text(
                            ok
                                ? 'Online payment gateway settings saved.'
                                : (widget.model.actionErrorMessage ??
                                    'Could not save gateway settings.'),
                          ),
                        ),
                      );
                    },
                  ),
                  if (cfg.configured && _selectedProvider != 'none')
                    OutlinedButton.icon(
                      key: const ValueKey<String>('test_pg_config_btn'),
                      onPressed:
                          widget.model.isSaving
                              ? null
                              : () async {
                                final res =
                                    await widget.model
                                        .testPaymentGatewayConnection();
                                if (!mounted || res == null) return;
                                setState(() {
                                  _lastTestOk = res.ok;
                                  _lastTestBanner = res.message;
                                });
                              },
                      icon: const Icon(Icons.verified_user_outlined, size: 18),
                      label: const Text('Test Connection'),
                    ),
                  OutlinedButton.icon(
                    onPressed: () async {
                      final csv =
                          await widget.model.exportSettlementsTallyCsv();
                      if (csv == null || !context.mounted) return;
                      final saved =
                          await widget.fileDownloader?.saveBytes(
                            filename: 'aya-gateway-settlements-tally.csv',
                            bytes: Uint8List.fromList(utf8.encode(csv)),
                            mimeType: 'text/csv',
                          ) ??
                          false;
                      if (!saved) {
                        await Clipboard.setData(ClipboardData(text: csv));
                      }
                      if (!context.mounted) return;
                      ScaffoldMessenger.of(context).showSnackBar(
                        SnackBar(
                          content: Text(
                            saved
                                ? 'Downloaded aya-gateway-settlements-tally.csv.'
                                : 'Tally/CA Gateway Settlements CSV copied to clipboard.',
                          ),
                        ),
                      );
                    },
                    icon: const Icon(Icons.download_outlined, size: 18),
                    label: const Text('Tally/CA Settlements CSV'),
                  ),
                ],
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class _CopyableLinkTile extends StatelessWidget {
  const _CopyableLinkTile({
    required this.label,
    required this.url,
    required this.onCopy,
  });

  final String label;
  final String url;
  final VoidCallback onCopy;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Padding(
      padding: const EdgeInsets.only(bottom: 10),
      child: Container(
        padding: const EdgeInsets.all(12),
        decoration: BoxDecoration(
          border: Border.all(color: theme.colorScheme.outlineVariant),
          borderRadius: BorderRadius.circular(12),
        ),
        child: Row(
          children: [
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    label,
                    style: theme.textTheme.labelMedium?.copyWith(
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                  const SizedBox(height: 4),
                  SelectableText(
                    url,
                    style: theme.textTheme.bodySmall?.copyWith(
                      fontFamily: 'monospace',
                    ),
                  ),
                ],
              ),
            ),
            IconButton(
              tooltip: 'Copy link',
              onPressed: onCopy,
              icon: const Icon(Icons.copy_rounded, size: 18),
            ),
          ],
        ),
      ),
    );
  }
}

/// KISS 2-option Parent Checkout Selector (Direct School UPI ₹0 Fee vs Online Gateway).
class OnlineGatewayCheckoutPanel extends StatefulWidget {
  const OnlineGatewayCheckoutPanel({
    required this.model,
    required this.bill,
    required this.directUpiChild,
    super.key,
  });

  final FeesViewModel model;
  final Stage3StudentFeeBill bill;
  final Widget directUpiChild;

  @override
  State<OnlineGatewayCheckoutPanel> createState() =>
      _OnlineGatewayCheckoutPanelState();
}

class _OnlineGatewayCheckoutPanelState extends State<OnlineGatewayCheckoutPanel>
    with WidgetsBindingObserver {
  int _selectedMode = 0; // 0 = Direct School UPI, 1 = Online Gateway
  Timer? _pollTimer;
  int _pollTicks = 0;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    _pollTimer?.cancel();
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) {
      final activeRef = widget.model.activeGatewayOrderRef;
      if (activeRef != null) {
        unawaited(widget.model.syncActiveGatewayOrder(forceSync: false));
      }
    }
  }

  void _startAutoPolling() {
    _pollTimer?.cancel();
    _pollTicks = 0;
    _pollTimer = Timer.periodic(const Duration(seconds: 3), (timer) async {
      _pollTicks++;
      if (_pollTicks > 15 || widget.model.activeGatewayOrderRef == null) {
        timer.cancel();
        return;
      }
      final st = await widget.model.syncActiveGatewayOrder(forceSync: false);
      if (st != null &&
          (st.status == 'paid' ||
              st.status == 'failed' ||
              st.status == 'expired')) {
        timer.cancel();
      }
    });
  }

  @override
  Widget build(BuildContext context) {
    final model = widget.model;
    final bill = widget.bill;
    final cfg = model.gatewayConfig;
    final showOnlineOption =
        !bill.isPaid &&
        bill.paymentStatus != 'pending_verification' &&
        (cfg.canParentPayOnline ||
            (cfg.canAdminTestOnline && model.canReconcileFees));

    if (!showOnlineOption) {
      return widget.directUpiChild;
    }

    final theme = Theme.of(context);
    final activeOrder = model.activeGatewayOrderStatus;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        SegmentedButton<int>(
          key: const ValueKey<String>('checkout_mode_toggle'),
          segments: const <ButtonSegment<int>>[
            ButtonSegment<int>(
              value: 0,
              icon: Icon(Icons.qr_code_2_rounded, size: 18),
              label: Text('Direct UPI · ₹0 Extra Fee'),
            ),
            ButtonSegment<int>(
              value: 1,
              icon: Icon(Icons.credit_card_rounded, size: 18),
              label: Text('Card / NetBanking / Instant UPI'),
            ),
          ],
          selected: <int>{_selectedMode},
          onSelectionChanged:
              (vals) => setState(() => _selectedMode = vals.first),
        ),
        const SizedBox(height: 12),
        if (_selectedMode == 0)
          widget.directUpiChild
        else
          Card(
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Text(
                    'Pay Online via ${cfg.providerLabel}',
                    style: theme.textTheme.titleMedium?.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  const SizedBox(height: 4),
                  Text(
                    'Cards, NetBanking & Instant UPI · Auto-verified · No 12-digit Ref No. needed.',
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: theme.colorScheme.onSurfaceVariant,
                    ),
                  ),
                  if (cfg.environment == 'sandbox') ...[
                    const SizedBox(height: 8),
                    const AppStatusBadge(
                      label: 'Test Mode (Admin Only — No real receipt issued)',
                      tone: AppStatusTone.warning,
                    ),
                  ],
                  const SizedBox(height: 16),
                  if (activeOrder != null &&
                      (activeOrder.status == 'created' ||
                          activeOrder.status == 'pending')) ...[
                    Container(
                      padding: const EdgeInsets.all(14),
                      decoration: BoxDecoration(
                        color: theme.colorScheme.tertiaryContainer.withValues(
                          alpha: 0.45,
                        ),
                        borderRadius: BorderRadius.circular(12),
                      ),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            'Checking your payment with ${cfg.providerLabel}…',
                            style: theme.textTheme.titleSmall?.copyWith(
                              fontWeight: FontWeight.w600,
                            ),
                          ),
                          const SizedBox(height: 4),
                          Text(
                            'If money was deducted from your bank, please do not pay again. Your receipt will appear automatically (Ref: ${activeOrder.orderRef}).',
                            style: theme.textTheme.bodySmall,
                          ),
                          const SizedBox(height: 10),
                          Wrap(
                            spacing: 10,
                            children: [
                              FilledButton.tonalIcon(
                                onPressed:
                                    () => unawaited(
                                      model.syncActiveGatewayOrder(
                                        forceSync: true,
                                      ),
                                    ),
                                icon: const Icon(Icons.refresh, size: 18),
                                label: const Text('Check Again'),
                              ),
                              TextButton(
                                onPressed: model.clearActiveGatewayOrder,
                                child: const Text('Cancel & try again'),
                              ),
                            ],
                          ),
                        ],
                      ),
                    ),
                  ] else ...[
                    AppButton(
                      key: const ValueKey<String>('pay_online_pg_btn'),
                      label:
                          'Pay ${AppUpiCheckoutCard.formatInr(bill.totalPayable)} Online',
                      icon: Icons.open_in_new_rounded,
                      isBusy: model.isSaving,
                      onPressed: () async {
                        final session = await model.startOnlineGatewayCheckout(
                          bill.feeStudentId,
                        );
                        if (session == null || !context.mounted) return;
                        final uri = Uri.tryParse(session.checkoutUrl);
                        if (uri != null) {
                          await launchUrl(
                            uri,
                            mode: LaunchMode.externalApplication,
                          );
                          _startAutoPolling();
                        }
                      },
                    ),
                  ],
                ],
              ),
            ),
          ),
      ],
    );
  }
}

/// Top-of-screen banner rendered when returning from hosted gateway checkout
/// (`/app/#/fees?payment_status=success|pending|failed&order_ref=...`).
class PaymentReturnStatusBanner extends StatelessWidget {
  const PaymentReturnStatusBanner({
    required this.model,
    required this.onOpenReceipt,
    super.key,
  });

  final FeesViewModel model;
  final Future<void> Function(int? documentId) onOpenReceipt;

  @override
  Widget build(BuildContext context) {
    final status = model.returnPaymentStatus;
    if (status == null) return const SizedBox.shrink();

    final theme = Theme.of(context);
    final ref = model.returnOrderRef;
    final matchedOrder =
        ref == null
            ? null
            : model.gatewayOrders.where((o) => o.orderRef == ref).firstOrNull;
    final receiptDocId =
        matchedOrder?.receiptDocumentId ??
        model.activeGatewayOrderStatus?.receiptDocumentId;

    final (
      Color bg,
      IconData icon,
      String title,
      String subtitle,
    ) = switch (status) {
      'success' => (
        theme.colorScheme.primaryContainer.withValues(alpha: 0.55),
        Icons.verified_outlined,
        'Payment received! Your official receipt is ready.',
        ref != null ? 'Reference: $ref' : 'Your fee ledger has been updated.',
      ),
      'pending' => (
        theme.colorScheme.tertiaryContainer.withValues(alpha: 0.55),
        Icons.hourglass_top_rounded,
        'Waiting for bank confirmation. Please do not pay again.',
        ref != null
            ? 'Reference: $ref. Your receipt will appear automatically.'
            : 'Your receipt will appear automatically once confirmed.',
      ),
      _ => (
        theme.colorScheme.surfaceContainerHighest.withValues(alpha: 0.65),
        Icons.info_outline_rounded,
        'Payment was not completed. No fee was recorded.',
        'You can try again anytime via Direct UPI or Online Payment.',
      ),
    };

    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: Container(
        key: const ValueKey<String>('payment_return_status_banner'),
        padding: const EdgeInsets.all(14),
        decoration: BoxDecoration(
          color: bg,
          borderRadius: BorderRadius.circular(14),
        ),
        child: Row(
          children: [
            Icon(icon, size: 22),
            const SizedBox(width: 12),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    title,
                    style: theme.textTheme.titleSmall?.copyWith(
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                  const SizedBox(height: 2),
                  Text(subtitle, style: theme.textTheme.bodySmall),
                ],
              ),
            ),
            if (status == 'success' && receiptDocId != null)
              FilledButton.tonal(
                onPressed: () => unawaited(onOpenReceipt(receiptDocId)),
                child: const Text('Download Receipt'),
              ),
            IconButton(
              tooltip: 'Dismiss',
              onPressed: model.dismissReturnPaymentBanner,
              icon: const Icon(Icons.close, size: 18),
            ),
          ],
        ),
      ),
    );
  }
}

/// Accounts Reconciliation card surfacing duplicate/review gateway alerts and
/// T+1/T+2 lump-sum Settlement UTR matching + Tally CSV download.
class GatewayAccountsAlertAndSettlementCard extends StatelessWidget {
  const GatewayAccountsAlertAndSettlementCard({
    required this.model,
    required this.fileDownloader,
    super.key,
  });

  final FeesViewModel model;
  final FileDownloadAdapter fileDownloader;

  Future<void> _showSettlementDialog(BuildContext context) async {
    final utrCtrl = TextEditingController();
    final refCtrl = TextEditingController();
    final feeCtrl = TextEditingController(text: '0');
    final taxCtrl = TextEditingController(text: '0');

    final ok = await showDialog<bool>(
      context: context,
      builder: (dialogCtx) {
        return AlertDialog(
          title: const Text('Match T+1 Gateway Settlement UTR'),
          content: SingleChildScrollView(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                AppTextField(
                  label: 'Bank Payout Settlement UTR',
                  controller: utrCtrl,
                  hintText: 'e.g. AXISN26359123456',
                ),
                const SizedBox(height: 10),
                AppTextField(
                  label: 'Order Ref or Gateway Payment ID',
                  controller: refCtrl,
                  hintText: 'e.g. AYA... or pay_...',
                ),
                const SizedBox(height: 10),
                Row(
                  children: [
                    Expanded(
                      child: AppTextField(
                        label: 'Gateway Fee (INR)',
                        controller: feeCtrl,
                        keyboardType: const TextInputType.numberWithOptions(
                          decimal: true,
                        ),
                      ),
                    ),
                    const SizedBox(width: 10),
                    Expanded(
                      child: AppTextField(
                        label: 'GST on Fee (INR)',
                        controller: taxCtrl,
                        keyboardType: const TextInputType.numberWithOptions(
                          decimal: true,
                        ),
                      ),
                    ),
                  ],
                ),
              ],
            ),
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.of(dialogCtx).pop(false),
              child: const Text('Cancel'),
            ),
            FilledButton(
              onPressed: () => Navigator.of(dialogCtx).pop(true),
              child: const Text('Match Settlement'),
            ),
          ],
        );
      },
    );

    final utr = utrCtrl.text.trim();
    final ref = refCtrl.text.trim();
    final pgFee = double.tryParse(feeCtrl.text.trim()) ?? 0.0;
    final pgTax = double.tryParse(taxCtrl.text.trim()) ?? 0.0;
    utrCtrl.dispose();
    refCtrl.dispose();
    feeCtrl.dispose();
    taxCtrl.dispose();

    if (ok != true || utr.isEmpty || ref.isEmpty || !context.mounted) return;
    final res = await model.reconcileGatewaySettlementBatch(
      settlementUtr: utr,
      items: <Map<String, dynamic>>[
        <String, dynamic>{
          'order_ref': ref,
          'provider_payment_id': ref,
          'provider_fee_inr': pgFee,
          'provider_tax_inr': pgTax,
        },
      ],
    );
    if (!context.mounted) return;
    final matched = (res?['matched_count'] as num?)?.toInt() ?? 0;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(
          matched > 0
              ? 'Matched $matched gateway order(s) to Settlement UTR $utr.'
              : 'No paid gateway order matched "$ref".',
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final alerts = model.gatewayAlertOrders;
    final hasGateway =
        model.gatewayConfig.configured || model.gatewayOrders.isNotEmpty;
    if (!hasGateway && alerts.isEmpty) {
      return const SizedBox.shrink();
    }

    final theme = Theme.of(context);
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: Card(
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Row(
                children: [
                  const Expanded(
                    child: AppSectionHeader(
                      title: 'Online Gateway Alerts & T+1 Settlements',
                    ),
                  ),
                  if (alerts.isNotEmpty)
                    AppStatusBadge(
                      label: '${alerts.length} needs action',
                      tone: AppStatusTone.error,
                    ),
                ],
              ),
              if (alerts.isNotEmpty) ...[
                const SizedBox(height: 10),
                for (final a in alerts)
                  Container(
                    margin: const EdgeInsets.only(bottom: 8),
                    padding: const EdgeInsets.all(10),
                    decoration: BoxDecoration(
                      color: theme.colorScheme.errorContainer.withValues(
                        alpha: 0.4,
                      ),
                      borderRadius: BorderRadius.circular(10),
                    ),
                    child: Text(
                      a.status == 'duplicate_paid_needs_refund'
                          ? 'Duplicate payment detected (${a.orderRef} • ${a.providerPaymentId ?? 'N/A'} • ${AppUpiCheckoutCard.formatInr(a.amountInr)}): Fee was already settled. Issue refund in ${a.provider.toUpperCase()} dashboard.'
                          : 'Manual review needed (${a.orderRef} • ${AppUpiCheckoutCard.formatInr(a.amountInr)}): Amount/currency mismatch.',
                      style: theme.textTheme.bodySmall,
                    ),
                  ),
              ],
              const SizedBox(height: 8),
              Wrap(
                spacing: 10,
                runSpacing: 8,
                children: [
                  OutlinedButton.icon(
                    key: const ValueKey<String>('match_settlement_utr_btn'),
                    onPressed: () => unawaited(_showSettlementDialog(context)),
                    icon: const Icon(Icons.account_balance_outlined, size: 18),
                    label: const Text('Match T+1 Settlement UTR'),
                  ),
                  OutlinedButton.icon(
                    onPressed: () async {
                      final csv = await model.exportSettlementsTallyCsv();
                      if (csv == null || !context.mounted) return;
                      final saved = await fileDownloader.saveBytes(
                        filename: 'aya-gateway-settlements-tally.csv',
                        bytes: Uint8List.fromList(utf8.encode(csv)),
                        mimeType: 'text/csv',
                      );
                      if (!saved) {
                        await Clipboard.setData(ClipboardData(text: csv));
                      }
                      if (!context.mounted) return;
                      ScaffoldMessenger.of(context).showSnackBar(
                        SnackBar(
                          content: Text(
                            saved
                                ? 'Downloaded aya-gateway-settlements-tally.csv.'
                                : 'Tally/CA Settlements CSV copied to clipboard.',
                          ),
                        ),
                      );
                    },
                    icon: const Icon(Icons.download_outlined, size: 18),
                    label: const Text('Download Tally/CA CSV'),
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}
