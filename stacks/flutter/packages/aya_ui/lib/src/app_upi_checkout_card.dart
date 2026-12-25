import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import 'app_button.dart';
import 'app_status_badge.dart';

/// Lifecycle states for Direct UPI / NPCI UTR fee and SaaS invoice settlement.
enum AppUpiPaymentStatus {
  unpaid,
  pendingVerification,
  paid,
  rejected;

  /// Human-readable status pill caption.
  String get label => switch (this) {
    AppUpiPaymentStatus.unpaid => 'Unpaid',
    AppUpiPaymentStatus.pendingVerification => 'UTR Pending Verification',
    AppUpiPaymentStatus.paid => 'Verified & Paid',
    AppUpiPaymentStatus.rejected => 'UTR Rejected',
  };

  /// Semantic Material 3 badge role.
  AppStatusTone get badgeTone => switch (this) {
    AppUpiPaymentStatus.unpaid => AppStatusTone.neutral,
    AppUpiPaymentStatus.pendingVerification => AppStatusTone.warning,
    AppUpiPaymentStatus.paid => AppStatusTone.positive,
    AppUpiPaymentStatus.rejected => AppStatusTone.error,
  };

  /// Leading status icon for [AppStatusBadge].
  IconData get badgeIcon => switch (this) {
    AppUpiPaymentStatus.unpaid => Icons.schedule_outlined,
    AppUpiPaymentStatus.pendingVerification => Icons.hourglass_top_rounded,
    AppUpiPaymentStatus.paid => Icons.verified_outlined,
    AppUpiPaymentStatus.rejected => Icons.error_outline_rounded,
  };
}

/// Single itemized row in [AppUpiCheckoutCard] (base fee, GST, scholarship discount, or late fee).
@immutable
class AppFeeLineItem {
  const AppFeeLineItem({
    required this.label,
    required this.amountLabel,
    this.isDiscount = false,
    this.isPenalty = false,
    this.isTax = false,
  });

  final String label;
  final String amountLabel;
  final bool isDiscount;
  final bool isPenalty;
  final bool isTax;
}

/// Zero-MDR Direct UPI QR, mobile deep-link, and 12-digit UTR checkout surface (`S3.1` & `S3.3`).
class AppUpiCheckoutCard extends StatefulWidget {
  const AppUpiCheckoutCard({
    required this.payeeName,
    required this.receiverUpiId,
    required this.totalPayableLabel,
    this.status = AppUpiPaymentStatus.unpaid,
    this.lineItems = const <AppFeeLineItem>[],
    this.title,
    this.subtitle,
    this.gstin,
    this.totalLabel = 'Total Payable',
    this.qrCodeWidget,
    this.onLaunchUpiApp,
    this.launchUpiLabel = 'Pay via UPI App',
    this.onCopyUpiId,
    this.utrController,
    this.submittedUtr,
    this.rejectionReason,
    this.receiptNumber,
    this.onSubmitUtr,
    this.isSubmittingUtr = false,
    this.showAdminReconcileActions = false,
    this.onAdminApprove,
    this.onAdminReject,
    this.isReconciling = false,
    this.onViewReceipt,
    super.key,
  });

  /// Exact 12-digit numeric NPCI UTR validation pattern.
  static final RegExp utrPattern = RegExp(r'^\d{12}$');

  /// Returns `true` when [value] (trimmed) is an exact 12-digit numeric NPCI UTR.
  static bool isValidUtr(String value) => utrPattern.hasMatch(value.trim());

  /// Formats an amount in Indian Rupee (`₹`) with Indian numbering grouping (`₹19,850`, `₹1,25,500`).
  static String formatInr(
    num amount, {
    bool showDecimalsWhenFractional = true,
  }) {
    final isNegative = amount < 0;
    final roundedPaise = (amount.abs().toDouble() * 100).round();
    final wholePart = roundedPaise ~/ 100;
    final paisePart = roundedPaise % 100;
    final digits = wholePart.toString();
    final String groupedWhole;
    if (digits.length <= 3) {
      groupedWhole = digits;
    } else {
      final last3 = digits.substring(digits.length - 3);
      final rest = digits.substring(0, digits.length - 3);
      final groups = <String>[];
      var end = rest.length;
      while (end > 0) {
        final start = end - 2 < 0 ? 0 : end - 2;
        groups.add(rest.substring(start, end));
        end = start;
      }
      groupedWhole = '${groups.reversed.join(',')},$last3';
    }
    final sign = isNegative ? '-' : '';
    if (showDecimalsWhenFractional && paisePart > 0) {
      return '$sign₹$groupedWhole.${paisePart.toString().padLeft(2, '0')}';
    }
    return '$sign₹$groupedWhole';
  }

  static String _normalizeCurrencyLabel(String raw) {
    final trimmed = raw.trim();
    final match = RegExp(
      r'^([+-]?\s*)INR\s+([0-9]+(?:\.[0-9]+)?)$',
    ).firstMatch(trimmed);
    if (match != null) {
      final prefix = match.group(1) ?? '';
      final parsed = double.tryParse(match.group(2)!);
      if (parsed != null) {
        final isNeg = prefix.contains('-');
        final formatted = formatInr(isNeg ? -parsed : parsed);
        if (prefix.contains('+')) return '+$formatted';
        return formatted;
      }
    }
    return raw;
  }

  /// School or platform legal payee name.
  final String payeeName;

  /// Destination UPI Virtual Payment Address (VPA), e.g. `'fees@axisbank'`.
  final String receiverUpiId;

  /// Formatted total payable currency string (for example, `'₹14,750.00'`).
  final String totalPayableLabel;

  /// Current verification lifecycle state.
  final AppUpiPaymentStatus status;

  /// Itemized breakdown rows (`Base Amount`, `GST`, `Late Fee`, `Discount`).
  final List<AppFeeLineItem> lineItems;

  /// Optional invoice or fee schedule heading.
  final String? title;

  /// Optional secondary caption (invoice number, due date, student/tenant metadata).
  final String? subtitle;

  /// Optional 15-character Indian GSTIN displayed as a compliance badge.
  final String? gstin;

  /// Label for the total payable footer row.
  final String totalLabel;

  /// Optional rendered QR widget (such as `QrImageView` from `qr_flutter`), mounted on a high-contrast light scan mat.
  final Widget? qrCodeWidget;

  /// Optional 1-tap `upi://pay` deep-link launcher for mobile devices.
  final VoidCallback? onLaunchUpiApp;

  /// Button caption for [onLaunchUpiApp].
  final String launchUpiLabel;

  /// Optional listener notified after [receiverUpiId] is copied to clipboard.
  final VoidCallback? onCopyUpiId;

  /// Optional external controller for the 12-digit UTR input field.
  final TextEditingController? utrController;

  /// Previously submitted or verified 12-digit UTR reference number.
  final String? submittedUtr;

  /// Optional explanation shown when [status] is [AppUpiPaymentStatus.rejected].
  final String? rejectionReason;

  /// Optional receipt identifier displayed when [status] is [AppUpiPaymentStatus.paid].
  final String? receiptNumber;

  /// Invoked with the validated 12-digit numeric UTR when the payer submits.
  final ValueChanged<String>? onSubmitUtr;

  /// Shows a busy spinner on the UTR submission CTA when `true`.
  final bool isSubmittingUtr;

  /// Exposes 1-click Admin/Accounts `Approve & Issue Receipt` and `Reject UTR` actions during [AppUpiPaymentStatus.pendingVerification].
  final bool showAdminReconcileActions;

  /// Admin/Accounts callback to verify UTR and issue the official receipt.
  final VoidCallback? onAdminApprove;

  /// Admin/Accounts callback to reject an unmatched or invalid UTR.
  final VoidCallback? onAdminReject;

  /// Disables admin reconciliation buttons while an approval/rejection request is in flight.
  final bool isReconciling;

  /// Opens or downloads the official PDF receipt when [status] is [AppUpiPaymentStatus.paid].
  final VoidCallback? onViewReceipt;

  @override
  State<AppUpiCheckoutCard> createState() => _AppUpiCheckoutCardState();
}

class _AppUpiCheckoutCardState extends State<AppUpiCheckoutCard> {
  // Pure white scan mat & deep slate ink guarantee reliable phone-camera QR decoding in dark mode.
  static const Color _qrMatSurface = Color(0xFFFFFFFF);
  static const Color _qrMatInk = Color(0xFF101417);
  static const Color _qrMatBorder = Color(0xFFD0D7DE);

  TextEditingController? _internalController;
  String? _utrErrorText;
  String? _lastSubmittedUtr;
  bool _vpaCopied = false;

  TextEditingController get _effectiveController =>
      widget.utrController ?? (_internalController ??= TextEditingController());

  @override
  void didUpdateWidget(covariant AppUpiCheckoutCard oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.receiverUpiId != widget.receiverUpiId) {
      _vpaCopied = false;
    }
    if (oldWidget.status != widget.status) {
      _utrErrorText = null;
    }
    if (oldWidget.utrController != widget.utrController &&
        widget.utrController != null) {
      _internalController?.dispose();
      _internalController = null;
    }
  }

  @override
  void dispose() {
    _internalController?.dispose();
    super.dispose();
  }

  Future<void> _handleCopyUpiId() async {
    await Clipboard.setData(ClipboardData(text: widget.receiverUpiId));
    if (!mounted) return;
    setState(() => _vpaCopied = true);
    widget.onCopyUpiId?.call();
  }

  void _handleUtrChanged(String value) {
    if (_utrErrorText == null) return;
    if (AppUpiCheckoutCard.isValidUtr(value)) {
      setState(() => _utrErrorText = null);
    }
  }

  void _handleSubmitUtr() {
    if (widget.isSubmittingUtr || widget.onSubmitUtr == null) return;
    final trimmed = _effectiveController.text.trim();
    if (!AppUpiCheckoutCard.isValidUtr(trimmed)) {
      setState(() {
        _utrErrorText =
            trimmed.isEmpty
                ? 'Enter the 12-digit numeric UTR from your UPI app.'
                : 'UTR must be exactly 12 numeric digits (0-9).';
      });
      return;
    }

    setState(() {
      _utrErrorText = null;
      _lastSubmittedUtr = trimmed;
    });
    widget.onSubmitUtr?.call(trimmed);
  }

  bool get _acceptsPaymentInput =>
      widget.status == AppUpiPaymentStatus.unpaid ||
      widget.status == AppUpiPaymentStatus.rejected;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return Card(
      clipBehavior: Clip.antiAlias,
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          mainAxisSize: MainAxisSize.min,
          children: [
            _buildHeader(theme, scheme),
            const SizedBox(height: 10),
            _buildLineItemsSection(theme, scheme),
            const SizedBox(height: 10),
            if (_acceptsPaymentInput)
              _buildActiveCheckoutZone(theme, scheme)
            else
              _buildVerificationZone(theme, scheme),
          ],
        ),
      ),
    );
  }

  Widget _buildHeader(ThemeData theme, ColorScheme scheme) {
    final hasTitle = widget.title != null && widget.title!.trim().isNotEmpty;
    final hasSubtitle =
        widget.subtitle != null && widget.subtitle!.trim().isNotEmpty;
    final hasGstin = widget.gstin != null && widget.gstin!.trim().isNotEmpty;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Wrap(
          spacing: 8,
          runSpacing: 8,
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          children: [
            Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                DecoratedBox(
                  decoration: BoxDecoration(
                    color: scheme.primaryContainer,
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Padding(
                    padding: const EdgeInsets.all(6),
                    child: Icon(
                      Icons.account_balance_outlined,
                      size: 20,
                      color: scheme.onPrimaryContainer,
                    ),
                  ),
                ),
                const SizedBox(width: 12),
                Flexible(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        widget.payeeName,
                        style: theme.textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.w700,
                          color: scheme.onSurface,
                        ),
                      ),
                      if (hasTitle)
                        Text(
                          widget.title!.trim(),
                          style: theme.textTheme.bodyMedium?.copyWith(
                            color: scheme.onSurfaceVariant,
                          ),
                        ),
                    ],
                  ),
                ),
              ],
            ),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              crossAxisAlignment: WrapCrossAlignment.center,
              children: [
                if (hasGstin)
                  AppStatusBadge(
                    label: 'GSTIN: ${widget.gstin!.trim()}',
                    tone: AppStatusTone.neutral,
                    icon: Icons.receipt_long_outlined,
                  ),
                AppStatusBadge(
                  label: widget.status.label,
                  tone: widget.status.badgeTone,
                  icon: widget.status.badgeIcon,
                ),
              ],
            ),
          ],
        ),
        if (hasSubtitle) ...[
          const SizedBox(height: 4),
          Text(
            widget.subtitle!.trim(),
            style: theme.textTheme.bodySmall?.copyWith(
              color: scheme.onSurfaceVariant,
            ),
          ),
        ],
        if (!_acceptsPaymentInput) ...[
          const SizedBox(height: 8),
          _buildUpiIdBox(theme, scheme),
        ],
      ],
    );
  }

  Widget _buildUpiIdBox(ThemeData theme, ColorScheme scheme) {
    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: scheme.outlineVariant),
      ),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 4),
        child: Row(
          children: [
            Icon(
              Icons.qr_code_2_rounded,
              size: 18,
              color: scheme.onSurfaceVariant,
            ),
            const SizedBox(width: 8),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    'School UPI ID',
                    style: theme.textTheme.labelSmall?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                  ),
                  SelectableText(
                    widget.receiverUpiId,
                    style: theme.textTheme.labelLarge?.copyWith(
                      color: scheme.onSurface,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                ],
              ),
            ),
            TextButton.icon(
              key: const ValueKey<String>('aya_upi_copy_vpa_button'),
              style: TextButton.styleFrom(minimumSize: const Size(48, 48)),
              onPressed: () => unawaited(_handleCopyUpiId()),
              icon: Icon(
                _vpaCopied ? Icons.check_rounded : Icons.copy_rounded,
                size: 16,
              ),
              label: Text(_vpaCopied ? 'Copied' : 'Copy UPI ID'),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildLineItemsSection(ThemeData theme, ColorScheme scheme) =>
      DecoratedBox(
        decoration: BoxDecoration(
          color: scheme.surfaceContainerLow,
          borderRadius: BorderRadius.circular(12),
          border: Border.all(color: scheme.outlineVariant),
        ),
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 8),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              for (var i = 0; i < widget.lineItems.length; i++) ...[
                _FeeLineRow(item: widget.lineItems[i]),
                const SizedBox(height: 4),
              ],
              if (widget.lineItems.isNotEmpty) ...[const Divider(height: 8)],
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Expanded(
                    child: Text(
                      widget.totalLabel,
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                        color: scheme.onSurface,
                      ),
                    ),
                  ),
                  const SizedBox(width: 12),
                  Text(
                    AppUpiCheckoutCard._normalizeCurrencyLabel(
                      widget.totalPayableLabel,
                    ),
                    style: theme.textTheme.titleLarge?.copyWith(
                      fontWeight: FontWeight.w700,
                      color: scheme.onSurface,
                      fontFeatures: const <FontFeature>[
                        FontFeature.tabularFigures(),
                      ],
                    ),
                  ),
                ],
              ),
            ],
          ),
        ),
      );

  Widget _buildActiveCheckoutZone(
    ThemeData theme,
    ColorScheme scheme,
  ) => LayoutBuilder(
    builder: (context, constraints) {
      final isWide = constraints.maxWidth >= 520 && widget.qrCodeWidget != null;

      final qrMat =
          widget.qrCodeWidget == null
              ? null
              : Semantics(
                container: true,
                label: 'UPI payment QR code for ${widget.payeeName}',
                child: Center(
                  child: DecoratedBox(
                    key: const ValueKey<String>('aya_upi_qr_scan_mat'),
                    decoration: BoxDecoration(
                      color: _qrMatSurface,
                      borderRadius: BorderRadius.circular(16),
                      border: Border.all(color: _qrMatBorder),
                    ),
                    child: Padding(
                      padding: const EdgeInsets.all(10),
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          widget.qrCodeWidget!,
                          const SizedBox(height: 4),
                          Text(
                            'Scan with any UPI app',
                            style: theme.textTheme.labelMedium?.copyWith(
                              color: _qrMatInk,
                              fontWeight: FontWeight.w600,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
              );

      final step1AndStep2Column = Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        mainAxisSize: MainAxisSize.min,
        children: [
          Text(
            'Step 1: Pay Directly to School UPI',
            style: theme.textTheme.titleSmall?.copyWith(
              color: scheme.onSurface,
              fontWeight: FontWeight.w700,
            ),
          ),
          const SizedBox(height: 4),
          Text(
            'Scan the QR code or pay via GPay, PhonePe, Paytm, or BHIM.',
            style: theme.textTheme.bodySmall?.copyWith(
              color: scheme.onSurfaceVariant,
            ),
          ),
          const SizedBox(height: 6),
          _buildUpiIdBox(theme, scheme),
          if (!isWide && qrMat != null) ...[const SizedBox(height: 10), qrMat],
          if (widget.onLaunchUpiApp != null) ...[
            const SizedBox(height: 6),
            AppButton(
              key: const ValueKey<String>('aya_upi_launch_app_cta'),
              label: widget.launchUpiLabel,
              icon: Icons.open_in_new_rounded,
              variant:
                  isWide ? AppButtonVariant.outlined : AppButtonVariant.filled,
              expand: true,
              onPressed: widget.onLaunchUpiApp,
            ),
          ],
          const SizedBox(height: 8),
          _buildUtrInputForm(theme, scheme),
        ],
      );

      if (isWide) {
        return Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            qrMat!,
            const SizedBox(width: 16),
            Expanded(child: step1AndStep2Column),
          ],
        );
      }

      return step1AndStep2Column;
    },
  );

  Widget _buildVerificationZone(ThemeData theme, ColorScheme scheme) =>
      switch (widget.status) {
        AppUpiPaymentStatus.unpaid ||
        AppUpiPaymentStatus.rejected => _buildUtrInputForm(theme, scheme),
        AppUpiPaymentStatus.pendingVerification => _buildPendingVerification(
          theme,
          scheme,
        ),
        AppUpiPaymentStatus.paid => _buildPaidReceiptBanner(theme, scheme),
      };

  Widget _buildUtrInputForm(ThemeData theme, ColorScheme scheme) {
    final showRejectionBanner =
        widget.status == AppUpiPaymentStatus.rejected &&
        (widget.rejectionReason != null &&
            widget.rejectionReason!.trim().isNotEmpty);

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Text(
          'Step 2: Enter 12-Digit Payment Reference (UTR)',
          style: theme.textTheme.titleSmall?.copyWith(
            color: scheme.onSurface,
            fontWeight: FontWeight.w700,
          ),
        ),
        const SizedBox(height: 6),
        if (showRejectionBanner) ...[
          DecoratedBox(
            decoration: BoxDecoration(
              color: scheme.errorContainer,
              borderRadius: BorderRadius.circular(12),
            ),
            child: Padding(
              padding: const EdgeInsets.all(10),
              child: Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Icon(
                    Icons.error_outline_rounded,
                    size: 20,
                    color: scheme.onErrorContainer,
                  ),
                  const SizedBox(width: 8),
                  Expanded(
                    child: Text(
                      widget.rejectionReason!.trim(),
                      style: theme.textTheme.bodyMedium?.copyWith(
                        color: scheme.onErrorContainer,
                        fontWeight: FontWeight.w500,
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 8),
        ],
        TextField(
          key: const ValueKey<String>('aya_upi_utr_input'),
          controller: _effectiveController,
          keyboardType: TextInputType.number,
          textInputAction: TextInputAction.done,
          enabled: !widget.isSubmittingUtr,
          onChanged: _handleUtrChanged,
          onSubmitted: (_) => _handleSubmitUtr(),
          decoration: InputDecoration(
            isDense: true,
            contentPadding: const EdgeInsets.symmetric(
              horizontal: 12,
              vertical: 10,
            ),
            labelText: '12-Digit UPI Transaction ID / UTR',
            hintText: 'e.g. 412345678901',
            helperText:
                '12-digit UPI Transaction ID or UTR from GPay, PhonePe, or Paytm',
            errorText: _utrErrorText,
            prefixIcon: const Icon(Icons.pin_outlined),
          ),
        ),
        const SizedBox(height: 8),
        AppButton(
          key: const ValueKey<String>('aya_upi_submit_utr_cta'),
          label: 'Submit 12-Digit UTR',
          icon: Icons.verified_user_outlined,
          isBusy: widget.isSubmittingUtr,
          expand: true,
          onPressed: widget.onSubmitUtr == null ? null : _handleSubmitUtr,
        ),
      ],
    );
  }

  Widget _buildPendingVerification(ThemeData theme, ColorScheme scheme) {
    final displayUtr =
        (widget.submittedUtr != null && widget.submittedUtr!.trim().isNotEmpty)
            ? widget.submittedUtr!.trim()
            : _lastSubmittedUtr;

    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.tertiaryContainer,
        borderRadius: BorderRadius.circular(12),
      ),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              children: [
                Icon(
                  Icons.hourglass_top_rounded,
                  size: 20,
                  color: scheme.onTertiaryContainer,
                ),
                const SizedBox(width: 8),
                Expanded(
                  child: Text(
                    displayUtr != null
                        ? 'Submitted UTR: $displayUtr'
                        : 'UTR Submitted for Accounts Verification',
                    style: theme.textTheme.titleSmall?.copyWith(
                      color: scheme.onTertiaryContainer,
                      fontWeight: FontWeight.w700,
                      fontFeatures: const <FontFeature>[
                        FontFeature.tabularFigures(),
                      ],
                    ),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 4),
            Text(
              'Accounts will reconcile this UTR against the bank statement and issue your official PDF receipt.',
              style: theme.textTheme.bodySmall?.copyWith(
                color: scheme.onTertiaryContainer,
              ),
            ),
            if (widget.showAdminReconcileActions) ...[
              const SizedBox(height: 16),
              Wrap(
                spacing: 12,
                runSpacing: 8,
                children: [
                  AppButton(
                    key: const ValueKey<String>('aya_upi_admin_approve_cta'),
                    label: 'Approve & Issue Receipt',
                    icon: Icons.check_circle_outline_rounded,
                    isBusy: widget.isReconciling,
                    onPressed:
                        widget.isReconciling ? null : widget.onAdminApprove,
                  ),
                  AppButton(
                    key: const ValueKey<String>('aya_upi_admin_reject_cta'),
                    label: 'Reject UTR',
                    icon: Icons.cancel_outlined,
                    variant: AppButtonVariant.outlined,
                    onPressed:
                        widget.isReconciling ? null : widget.onAdminReject,
                  ),
                ],
              ),
            ],
          ],
        ),
      ),
    );
  }

  Widget _buildPaidReceiptBanner(ThemeData theme, ColorScheme scheme) {
    final displayUtr =
        (widget.submittedUtr != null && widget.submittedUtr!.trim().isNotEmpty)
            ? widget.submittedUtr!.trim()
            : _lastSubmittedUtr;
    final hasReceipt =
        widget.receiptNumber != null && widget.receiptNumber!.trim().isNotEmpty;

    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.primaryContainer,
        borderRadius: BorderRadius.circular(12),
      ),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              children: [
                Icon(
                  Icons.verified_rounded,
                  size: 20,
                  color: scheme.onPrimaryContainer,
                ),
                const SizedBox(width: 8),
                Expanded(
                  child: Text(
                    hasReceipt
                        ? 'Payment Verified · Receipt ${widget.receiptNumber!.trim()}'
                        : 'Payment Verified & Settled',
                    style: theme.textTheme.titleSmall?.copyWith(
                      color: scheme.onPrimaryContainer,
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                ),
              ],
            ),
            if (displayUtr != null) ...[
              const SizedBox(height: 4),
              Text(
                'UTR Reference: $displayUtr',
                style: theme.textTheme.bodySmall?.copyWith(
                  color: scheme.onPrimaryContainer,
                  fontFeatures: const <FontFeature>[
                    FontFeature.tabularFigures(),
                  ],
                ),
              ),
            ],
            if (widget.onViewReceipt != null) ...[
              const SizedBox(height: 12),
              AppButton(
                key: const ValueKey<String>('aya_upi_view_receipt_cta'),
                label: 'View Official PDF Receipt',
                icon: Icons.picture_as_pdf_outlined,
                variant: AppButtonVariant.outlined,
                expand: true,
                onPressed: widget.onViewReceipt,
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class _FeeLineRow extends StatelessWidget {
  const _FeeLineRow({required this.item});

  final AppFeeLineItem item;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    final AppStatusBadge? tag =
        item.isDiscount
            ? const AppStatusBadge(
              label: 'Discount',
              tone: AppStatusTone.primary,
            )
            : item.isPenalty
            ? const AppStatusBadge(label: 'Late Fee', tone: AppStatusTone.error)
            : item.isTax
            ? const AppStatusBadge(label: 'GST', tone: AppStatusTone.neutral)
            : null;

    return Row(
      children: [
        Expanded(
          child: Wrap(
            spacing: 8,
            runSpacing: 4,
            crossAxisAlignment: WrapCrossAlignment.center,
            children: [
              Text(
                item.label,
                style: theme.textTheme.bodyMedium?.copyWith(
                  color:
                      item.isTax ? scheme.onSurfaceVariant : scheme.onSurface,
                ),
              ),
              if (tag != null) tag,
            ],
          ),
        ),
        const SizedBox(width: 12),
        Text(
          AppUpiCheckoutCard._normalizeCurrencyLabel(item.amountLabel),
          style: theme.textTheme.bodyMedium?.copyWith(
            fontWeight: FontWeight.w600,
            color: scheme.onSurface,
            fontFeatures: const <FontFeature>[FontFeature.tabularFigures()],
          ),
        ),
      ],
    );
  }
}
