import 'dart:convert';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

import '../../core/dms/file_picker_adapter.dart';
import '../../core/finance/finance_payroll_models.dart';
import '../../core/masters/masters_api.dart';
import '../../core/masters/masters_lookup.dart';
import 'fees_view_model.dart';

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

Future<bool> showCounterCollectionSheet({
  required BuildContext context,
  required FeesViewModel model,
  required Stage3StudentFeeBill bill,
  MastersApi? mastersApi,
}) async {
  final fallbackModes = MastersLookup.fallbackItems('payment_mode', const [
    ('cash', 'Cash'),
    ('cheque', 'Cheque / DD'),
    ('card', 'Card'),
    ('upi', 'UPI / QR'),
    ('bank_transfer', 'Bank Transfer (NEFT/RTGS)'),
  ]);
  final paymentModes =
      mastersApi != null
          ? await MastersLookup(
            mastersApi,
          ).getCategory('payment_mode', fallback: fallbackModes)
          : fallbackModes;
  if (!context.mounted) return false;

  final amountCtrl = TextEditingController(
    text: FeesViewModel.formatEditableAmount(bill.totalPayable),
  );
  final detailsCtrl = TextEditingController();
  final utrCtrl = TextEditingController();
  final formKey = GlobalKey<FormState>();
  var method =
      paymentModes.any((m) => m.code == 'cash')
          ? 'cash'
          : paymentModes.first.code;
  var isSubmitting = false;
  String? localError;

  final ok = await AppAdaptiveSheet.show<bool>(
    context: context,
    title: 'Manual Counter Collection',
    subtitle: '${bill.feeTitle} • ${bill.studentName}',
    builder: (sheetCtx) {
      return _SheetControllersScope(
        controllers: [amountCtrl, detailsCtrl, utrCtrl],
        child: StatefulBuilder(
          builder: (ctx, setSheetState) {
            return Form(
              key: formKey,
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Text(
                    'Payment method',
                    style: Theme.of(ctx).textTheme.labelMedium?.copyWith(
                      color: Theme.of(ctx).colorScheme.onSurfaceVariant,
                    ),
                  ),
                  const SizedBox(height: 6),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      for (final m in paymentModes)
                        ChoiceChip(
                          label: Text(m.label),
                          selected: method == m.code,
                          onSelected:
                              (_) => setSheetState(() => method = m.code),
                        ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Amount Collected (INR)',
                    controller: amountCtrl,
                    keyboardType: const TextInputType.numberWithOptions(
                      decimal: true,
                    ),
                    validator: (v) {
                      final parsed = double.tryParse(v?.trim() ?? '');
                      if (parsed == null || !parsed.isFinite || parsed <= 0) {
                        return 'Enter a valid positive amount';
                      }
                      final suppliedPaise = (parsed * 100).round();
                      final expectedPaise = (bill.totalPayable * 100).round();
                      if (suppliedPaise != expectedPaise) {
                        return 'Enter the exact due amount of ${AppUpiCheckoutCard.formatInr(bill.totalPayable)}';
                      }
                      return null;
                    },
                  ),
                  if (method == 'upi') ...[
                    const SizedBox(height: 12),
                    AppTextField(
                      label: '12-Digit UPI Payment ID (optional)',
                      controller: utrCtrl,
                      keyboardType: TextInputType.number,
                      validator: (v) {
                        final clean = v?.trim() ?? '';
                        if (clean.isEmpty) return null;
                        return AppUpiCheckoutCard.isValidUtr(clean)
                            ? null
                            : 'Payment ID must be 12 numeric digits';
                      },
                    ),
                  ],
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Receipt Note / Cheque No. (optional)',
                    controller: detailsCtrl,
                  ),
                  if (localError != null) ...[
                    const SizedBox(height: 8),
                    Semantics(
                      liveRegion: true,
                      child: Text(
                        localError!,
                        style: Theme.of(ctx).textTheme.bodySmall?.copyWith(
                          color: Theme.of(ctx).colorScheme.error,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                  ],
                  const SizedBox(height: 16),
                  AppButton(
                    label: 'Collect & Issue PDF Receipt',
                    icon: Icons.receipt_long_outlined,
                    expand: true,
                    isBusy: isSubmitting,
                    onPressed:
                        isSubmitting
                            ? null
                            : () async {
                              if (!formKey.currentState!.validate()) return;
                              setSheetState(() {
                                isSubmitting = true;
                                localError = null;
                              });
                              final res = await model.collectCounterPayment(
                                feeStudentId: bill.feeStudentId,
                                method: method,
                                amountPaid: double.parse(
                                  amountCtrl.text.trim(),
                                ),
                                details: detailsCtrl.text,
                                utrNumber:
                                    method == 'upi' ? utrCtrl.text : null,
                              );
                              if (!sheetCtx.mounted) return;
                              if (res != null) {
                                Navigator.of(sheetCtx).pop(true);
                              } else {
                                setSheetState(() {
                                  isSubmitting = false;
                                  localError =
                                      model.actionErrorMessage ??
                                      'Could not record counter payment.';
                                });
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
  return ok == true;
}

Future<bool> showRejectUtrSheet({
  required BuildContext context,
  required FeesViewModel model,
  required Stage3StudentFeeBill bill,
}) async {
  final reasonCtrl = TextEditingController(
    text: 'Payment ID unmatched in bank statement',
  );
  var isSubmitting = false;
  String? localError;
  final ok = await AppAdaptiveSheet.show<bool>(
    context: context,
    title: 'Reject Submitted Payment ID',
    subtitle:
        '${bill.studentName} • ${bill.utrNumber ?? 'N/A'} (${AppUpiCheckoutCard.formatInr(bill.totalPayable)})',
    builder: (sheetCtx) {
      return _SheetControllersScope(
        controllers: [reasonCtrl],
        child: StatefulBuilder(
          builder: (ctx, setSheetState) {
            return Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AppTextField(
                  label: 'Rejection Reason (visible to payer)',
                  controller: reasonCtrl,
                ),
                if (localError != null) ...[
                  const SizedBox(height: 8),
                  Semantics(
                    container: true,
                    liveRegion: true,
                    child: Text(
                      localError!,
                      style: Theme.of(ctx).textTheme.bodySmall?.copyWith(
                        color: Theme.of(ctx).colorScheme.error,
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                  ),
                ],
                const SizedBox(height: 16),
                AppButton(
                  label: 'Confirm Rejection',
                  icon: Icons.cancel_outlined,
                  variant: AppButtonVariant.outlined,
                  expand: true,
                  isBusy: isSubmitting,
                  onPressed:
                      isSubmitting
                          ? null
                          : () async {
                            setSheetState(() {
                              isSubmitting = true;
                              localError = null;
                            });
                            final res = await model.reconcileStudentUtr(
                              bill.feeStudentId,
                              approve: false,
                              note: reasonCtrl.text,
                            );
                            if (!sheetCtx.mounted) return;
                            if (res != null) {
                              Navigator.of(sheetCtx).pop(true);
                            } else {
                              setSheetState(() {
                                isSubmitting = false;
                                localError =
                                    model.actionErrorMessage ??
                                    'Could not reject payment ID.';
                              });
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
  return ok == true;
}

Future<bool> showFeePlanUpsertSheet({
  required BuildContext context,
  required FeesViewModel model,
  SchoolFeePlan? existing,
}) async {
  final titleCtrl = TextEditingController(text: existing?.planTitle ?? '');
  final descCtrl = TextEditingController(text: existing?.planDescription ?? '');
  final costCtrl = TextEditingController(
    text:
        existing != null
            ? FeesViewModel.formatEditableAmount(existing.totalPreTaxCost)
            : '',
  );
  final taxCtrl = TextEditingController(
    text: FeesViewModel.formatEditableAmount(existing?.taxRate ?? 0),
  );
  final instCountCtrl = TextEditingController(
    text: '${existing?.numberOfInstallments ?? 4}',
  );
  final lateCtrl = TextEditingController(
    text: FeesViewModel.formatEditableAmount(existing?.lateFeeAmount ?? 250),
  );
  var hasInstallments = existing?.hasInstallments ?? true;
  final formKey = GlobalKey<FormState>();
  var isSubmitting = false;
  String? localError;

  final ok = await AppAdaptiveSheet.show<bool>(
    context: context,
    title: existing == null ? 'New Fee Plan' : 'Edit Fee Plan',
    subtitle: 'Configure annual or installment fee plan schedule',
    builder: (sheetCtx) {
      return _SheetControllersScope(
        controllers: [
          titleCtrl,
          descCtrl,
          costCtrl,
          taxCtrl,
          instCountCtrl,
          lateCtrl,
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
                    label: 'Plan Title',
                    controller: titleCtrl,
                    validator:
                        (v) =>
                            (v == null || v.trim().isEmpty)
                                ? 'Plan title is required'
                                : null,
                  ),
                  const SizedBox(height: 12),
                  AppTextField(label: 'Description', controller: descCtrl),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Total Pre-Tax Cost (INR)',
                    controller: costCtrl,
                    keyboardType: const TextInputType.numberWithOptions(
                      decimal: true,
                    ),
                    validator: (v) {
                      final parsed = double.tryParse(v?.trim() ?? '');
                      return (parsed == null || !parsed.isFinite || parsed <= 0)
                          ? 'Enter positive base cost'
                          : null;
                    },
                  ),
                  const SizedBox(height: 12),
                  Row(
                    children: [
                      Expanded(
                        child: AppTextField(
                          label: 'GST Tax Rate (%)',
                          controller: taxCtrl,
                          keyboardType: const TextInputType.numberWithOptions(
                            decimal: true,
                          ),
                          validator: (v) {
                            final parsed = double.tryParse(v?.trim() ?? '');
                            if (parsed == null ||
                                !parsed.isFinite ||
                                parsed < 0 ||
                                parsed > 100) {
                              return '0 to 100';
                            }
                            return null;
                          },
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: AppTextField(
                          label: 'Late Fee (INR)',
                          controller: lateCtrl,
                          keyboardType: const TextInputType.numberWithOptions(
                            decimal: true,
                          ),
                          validator: (v) {
                            final parsed = double.tryParse(v?.trim() ?? '');
                            if (parsed == null ||
                                !parsed.isFinite ||
                                parsed < 0) {
                              return '0 or more';
                            }
                            return null;
                          },
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 8),
                  SwitchListTile(
                    contentPadding: EdgeInsets.zero,
                    title: const Text('Allow Installment Schedule'),
                    value: hasInstallments,
                    onChanged:
                        (val) => setSheetState(() => hasInstallments = val),
                  ),
                  if (hasInstallments) ...[
                    AppTextField(
                      label: 'Number of Installments',
                      controller: instCountCtrl,
                      keyboardType: TextInputType.number,
                      validator: (v) {
                        final parsed = int.tryParse(v?.trim() ?? '');
                        if (parsed == null || parsed < 1 || parsed > 24) {
                          return 'Enter 1 to 24';
                        }
                        return null;
                      },
                    ),
                    const SizedBox(height: 12),
                  ],
                  if (localError != null) ...[
                    Semantics(
                      liveRegion: true,
                      child: Text(
                        localError!,
                        style: Theme.of(ctx).textTheme.bodySmall?.copyWith(
                          color: Theme.of(ctx).colorScheme.error,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                    const SizedBox(height: 8),
                  ],
                  const SizedBox(height: 8),
                  AppButton(
                    label: existing == null ? 'Create Fee Plan' : 'Update Plan',
                    expand: true,
                    isBusy: isSubmitting,
                    onPressed:
                        isSubmitting
                            ? null
                            : () async {
                              if (!formKey.currentState!.validate()) return;
                              setSheetState(() {
                                isSubmitting = true;
                                localError = null;
                              });
                              final saved = await model.saveFeePlan(
                                existingPlanId: existing?.feePlanId,
                                planTitle: titleCtrl.text,
                                planDescription: descCtrl.text,
                                totalPreTaxCost: double.parse(
                                  costCtrl.text.trim(),
                                ),
                                taxRate: double.parse(taxCtrl.text.trim()),
                                hasInstallments: hasInstallments,
                                numberOfInstallments:
                                    hasInstallments
                                        ? int.parse(instCountCtrl.text.trim())
                                        : 1,
                                lateFeeAmount: double.parse(
                                  lateCtrl.text.trim(),
                                ),
                              );
                              if (!sheetCtx.mounted) return;
                              if (saved) {
                                Navigator.of(sheetCtx).pop(true);
                              } else {
                                setSheetState(() {
                                  isSubmitting = false;
                                  localError =
                                      model.actionErrorMessage ??
                                      'Could not save fee plan.';
                                });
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
  return ok == true;
}

Future<bool> showFeeStructureUpsertSheet({
  required BuildContext context,
  required FeesViewModel model,
  Stage3FeeStructure? existing,
}) async {
  final titleCtrl = TextEditingController(text: existing?.title ?? '');
  final descCtrl = TextEditingController(text: existing?.description ?? '');
  final item1LabelCtrl = TextEditingController(
    text:
        existing != null && existing.lineItems.isNotEmpty
            ? existing.lineItems.first.title
            : 'Academic Tuition',
  );
  final item1AmtCtrl = TextEditingController(
    text:
        existing != null
            ? FeesViewModel.formatEditableAmount(
              existing.lineItems.isNotEmpty
                  ? existing.lineItems.first.amount
                  : existing.totalPreTax,
            )
            : '',
  );
  final item2LabelCtrl = TextEditingController(
    text:
        existing != null && existing.lineItems.length > 1
            ? existing.lineItems[1].title
            : '',
  );
  final item2AmtCtrl = TextEditingController(
    text:
        existing != null && existing.lineItems.length > 1
            ? FeesViewModel.formatEditableAmount(existing.lineItems[1].amount)
            : '',
  );
  final taxCtrl = TextEditingController(
    text: FeesViewModel.formatEditableAmount(
      existing?.taxRate ?? model.feeSettings.defaultTaxRate,
    ),
  );
  final lateCtrl = TextEditingController(
    text: FeesViewModel.formatEditableAmount(
      existing?.lateFee ?? model.feeSettings.lateFeeFlatAmount,
    ),
  );
  var feeType = existing?.feeType ?? 'class';
  var hasLateFee = existing?.hasLateFee ?? true;
  var assignToStudents = existing == null;
  final formKey = GlobalKey<FormState>();

  final ok = await AppAdaptiveSheet.show<bool>(
    context: context,
    title:
        existing == null
            ? 'New Yearly / Class Fee Structure'
            : 'Edit Fee Structure',
    subtitle: 'Define itemized components and student due assignment',
    builder: (sheetCtx) {
      return _SheetControllersScope(
        controllers: [
          titleCtrl,
          descCtrl,
          item1LabelCtrl,
          item1AmtCtrl,
          item2LabelCtrl,
          item2AmtCtrl,
          taxCtrl,
          lateCtrl,
        ],
        child: StatefulBuilder(
          builder: (ctx, setSheetState) {
            return Form(
              key: formKey,
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Text(
                    'Fee scope',
                    style: Theme.of(ctx).textTheme.labelMedium?.copyWith(
                      color: Theme.of(ctx).colorScheme.onSurfaceVariant,
                    ),
                  ),
                  const SizedBox(height: 6),
                  Wrap(
                    spacing: 8,
                    children: [
                      for (final t in const [
                        'school',
                        'class',
                        'division',
                        'plan',
                      ])
                        ChoiceChip(
                          label: Text(t.toUpperCase()),
                          selected: feeType == t,
                          onSelected: (_) => setSheetState(() => feeType = t),
                        ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Fee Structure Title',
                    controller: titleCtrl,
                    validator:
                        (v) =>
                            (v == null || v.trim().isEmpty)
                                ? 'Title is required'
                                : null,
                  ),
                  const SizedBox(height: 12),
                  AppTextField(label: 'Description', controller: descCtrl),
                  const SizedBox(height: 12),
                  Row(
                    children: [
                      Expanded(
                        flex: 3,
                        child: AppTextField(
                          label: 'Line Item 1 Label',
                          controller: item1LabelCtrl,
                        ),
                      ),
                      const SizedBox(width: 8),
                      Expanded(
                        flex: 2,
                        child: AppTextField(
                          label: 'Amount (INR)',
                          controller: item1AmtCtrl,
                          keyboardType: TextInputType.number,
                          validator:
                              (v) =>
                                  (double.tryParse(v?.trim() ?? '') ?? 0) <= 0
                                      ? 'Required'
                                      : null,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 8),
                  Row(
                    children: [
                      Expanded(
                        flex: 3,
                        child: AppTextField(
                          label: 'Line Item 2 Label (optional)',
                          controller: item2LabelCtrl,
                        ),
                      ),
                      const SizedBox(width: 8),
                      Expanded(
                        flex: 2,
                        child: AppTextField(
                          label: 'Amount (INR)',
                          controller: item2AmtCtrl,
                          keyboardType: TextInputType.number,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  Row(
                    children: [
                      Expanded(
                        child: AppTextField(
                          label: 'GST Rate (%)',
                          controller: taxCtrl,
                          keyboardType: TextInputType.number,
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: AppTextField(
                          label: 'Late Fee (INR)',
                          controller: lateCtrl,
                          keyboardType: TextInputType.number,
                        ),
                      ),
                    ],
                  ),
                  SwitchListTile(
                    contentPadding: EdgeInsets.zero,
                    title: const Text('Apply Late Fee After Expiry'),
                    value: hasLateFee,
                    onChanged: (v) => setSheetState(() => hasLateFee = v),
                  ),
                  if (existing == null)
                    SwitchListTile(
                      contentPadding: EdgeInsets.zero,
                      title: const Text('Assign to Class Students'),
                      subtitle: const Text(
                        'Immediately generate student fee dues for enrolled students',
                      ),
                      value: assignToStudents,
                      onChanged:
                          (v) => setSheetState(() => assignToStudents = v),
                    ),
                  const SizedBox(height: 12),
                  AppButton(
                    label:
                        existing == null
                            ? 'Publish Fee Structure'
                            : 'Save Changes',
                    expand: true,
                    onPressed: () async {
                      if (!formKey.currentState!.validate()) return;
                      final items = <Stage3FeeLineItem>[
                        Stage3FeeLineItem(
                          title:
                              item1LabelCtrl.text.trim().isEmpty
                                  ? titleCtrl.text.trim()
                                  : item1LabelCtrl.text.trim(),
                          amount: double.parse(item1AmtCtrl.text.trim()),
                        ),
                      ];
                      final amt2 =
                          double.tryParse(item2AmtCtrl.text.trim()) ?? 0;
                      if (amt2 > 0 && item2LabelCtrl.text.trim().isNotEmpty) {
                        items.add(
                          Stage3FeeLineItem(
                            title: item2LabelCtrl.text.trim(),
                            amount: amt2,
                          ),
                        );
                      }
                      final totalPre = items.fold<double>(
                        0.0,
                        (a, b) => a + b.amount,
                      );
                      final saved = await model.saveFeeStructure(
                        existingFeeId: existing?.feeId,
                        title: titleCtrl.text,
                        description: descCtrl.text,
                        feeType: feeType,
                        lineItems: items,
                        totalPreTax: totalPre,
                        taxRate: double.tryParse(taxCtrl.text.trim()) ?? 0,
                        hasLateFee: hasLateFee,
                        lateFee: double.tryParse(lateCtrl.text.trim()) ?? 0,
                        assignToStudents: assignToStudents,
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
  return ok == true;
}

Future<bool> showCashFlowUpsertSheet({
  required BuildContext context,
  required FeesViewModel model,
  Stage3CashFlowEntry? existing,
  MastersApi? mastersApi,
}) async {
  final fallbackCategories =
      MastersLookup.fallbackItems('cashflow_category', const [
        ('vendor_invoice', 'Vendor Invoice'),
        ('tuition_fee', 'Tuition Fee'),
        ('payroll', 'Payroll'),
        ('utilities', 'Utilities'),
        ('petty_cash', 'Petty Cash'),
      ]);
  final categoryOptions =
      mastersApi != null
          ? await MastersLookup(
            mastersApi,
          ).getCategory('cashflow_category', fallback: fallbackCategories)
          : fallbackCategories;
  if (!context.mounted) return false;

  final monthCtrl = TextEditingController(
    text:
        existing?.month ??
        (model.cashFlowMonthFilter.isNotEmpty
            ? model.cashFlowMonthFilter
            : '2026-12'),
  );
  final titleCtrl = TextEditingController(text: existing?.title ?? '');
  final vendorCtrl = TextEditingController(text: existing?.vendorName ?? '');
  final amountCtrl = TextEditingController(
    text:
        existing != null
            ? FeesViewModel.formatEditableAmount(existing.amount)
            : '',
  );
  final notesCtrl = TextEditingController(text: existing?.notes ?? '');
  var isIncome = existing?.isIncome ?? false;
  var category = existing?.type ?? 'vendor_invoice';
  final formKey = GlobalKey<FormState>();

  final ok = await AppAdaptiveSheet.show<bool>(
    context: context,
    title: existing == null ? 'Add CashFlow Entry' : 'Edit CashFlow Entry',
    subtitle: 'Record monthly campus income or vendor expense',
    builder: (sheetCtx) {
      return _SheetControllersScope(
        controllers: [monthCtrl, titleCtrl, vendorCtrl, amountCtrl, notesCtrl],
        child: StatefulBuilder(
          builder: (ctx, setSheetState) {
            return Form(
              key: formKey,
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  SegmentedButton<bool>(
                    segments: const [
                      ButtonSegment(
                        value: false,
                        label: Text('Expense'),
                        icon: Icon(Icons.arrow_upward),
                      ),
                      ButtonSegment(
                        value: true,
                        label: Text('Income'),
                        icon: Icon(Icons.arrow_downward),
                      ),
                    ],
                    selected: {isIncome},
                    onSelectionChanged:
                        (s) => setSheetState(() => isIncome = s.first),
                  ),
                  const SizedBox(height: 12),
                  Text(
                    'Category',
                    style: Theme.of(ctx).textTheme.labelMedium?.copyWith(
                      color: Theme.of(ctx).colorScheme.onSurfaceVariant,
                    ),
                  ),
                  const SizedBox(height: 6),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      for (final cat in categoryOptions)
                        ChoiceChip(
                          label: Text(cat.label),
                          selected: category == cat.code,
                          onSelected:
                              (_) => setSheetState(() => category = cat.code),
                        ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Month (YYYY-MM)',
                    controller: monthCtrl,
                    validator:
                        (v) =>
                            RegExp(r'^\d{4}-\d{2}$').hasMatch(v?.trim() ?? '')
                                ? null
                                : 'Use YYYY-MM format',
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Entry Title',
                    controller: titleCtrl,
                    validator:
                        (v) =>
                            (v == null || v.trim().isEmpty)
                                ? 'Title is required'
                                : null,
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Vendor / Counterparty Name',
                    controller: vendorCtrl,
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Amount (INR)',
                    controller: amountCtrl,
                    keyboardType: TextInputType.number,
                    validator:
                        (v) =>
                            (double.tryParse(v?.trim() ?? '') ?? 0) <= 0
                                ? 'Enter positive amount'
                                : null,
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Audit Notes (optional)',
                    controller: notesCtrl,
                  ),
                  const SizedBox(height: 16),
                  AppButton(
                    label:
                        existing == null
                            ? 'Save CashFlow Entry'
                            : 'Update CashFlow Entry',
                    expand: true,
                    onPressed: () async {
                      if (!formKey.currentState!.validate()) return;
                      final saved = await model.saveCashFlowEntry(
                        existingCashFlowId: existing?.cashFlowId,
                        month: monthCtrl.text,
                        isIncome: isIncome,
                        title: titleCtrl.text,
                        type: category,
                        amount: double.parse(amountCtrl.text.trim()),
                        vendorName: vendorCtrl.text,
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
  return ok == true;
}

Future<bool> showSalaryPackageUpsertSheet({
  required BuildContext context,
  required FeesViewModel model,
  SalaryPackageRecord? existing,
}) async {
  final titleCtrl = TextEditingController(text: existing?.title ?? '');
  final baseCtrl = TextEditingController(
    text:
        existing != null
            ? FeesViewModel.formatEditableAmount(existing.baseSalary)
            : '40000',
  );
  final hraAmt =
      existing?.earnings
          .where((e) => e.code.toUpperCase() == 'HRA')
          .firstOrNull
          ?.amount ??
      10000;
  final daAmt =
      existing?.earnings
          .where((e) => e.code.toUpperCase() != 'HRA')
          .fold<double>(0.0, (a, b) => a + b.amount) ??
      5000;
  final pfAmt =
      existing?.deductions
          .where((d) => d.code.toUpperCase() == 'PF')
          .firstOrNull
          ?.amount ??
      3200;
  final tdsAmt =
      existing?.deductions
          .where((d) => d.code.toUpperCase() != 'PF')
          .fold<double>(0.0, (a, b) => a + b.amount) ??
      1800;

  final hraCtrl = TextEditingController(
    text: FeesViewModel.formatEditableAmount(hraAmt),
  );
  final daCtrl = TextEditingController(
    text: FeesViewModel.formatEditableAmount(daAmt),
  );
  final pfCtrl = TextEditingController(
    text: FeesViewModel.formatEditableAmount(pfAmt),
  );
  final tdsCtrl = TextEditingController(
    text: FeesViewModel.formatEditableAmount(tdsAmt),
  );
  var roleBand = existing?.roleBand ?? 'teacher';
  final formKey = GlobalKey<FormState>();
  String? localError;
  var isSubmitting = false;

  final ok = await AppAdaptiveSheet.show<bool>(
    context: context,
    title:
        existing == null ? 'New Salary Package' : 'Edit Compensation Package',
    subtitle: 'Base + HRA/DA/Transport - PF/TDS',
    builder: (sheetCtx) {
      return _SheetControllersScope(
        controllers: [titleCtrl, baseCtrl, hraCtrl, daCtrl, pfCtrl, tdsCtrl],
        child: StatefulBuilder(
          builder: (ctx, setSheetState) {
            return Form(
              key: formKey,
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Text(
                    'Role band',
                    style: Theme.of(ctx).textTheme.labelMedium?.copyWith(
                      color: Theme.of(ctx).colorScheme.onSurfaceVariant,
                    ),
                  ),
                  const SizedBox(height: 6),
                  Wrap(
                    spacing: 8,
                    children: [
                      for (final b in const ['teacher', 'staff', 'principal'])
                        ChoiceChip(
                          label: Text(b.toUpperCase()),
                          selected: roleBand == b,
                          onSelected: (_) => setSheetState(() => roleBand = b),
                        ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Package Title',
                    controller: titleCtrl,
                    validator:
                        (v) =>
                            (v == null || v.trim().isEmpty)
                                ? 'Package title is required'
                                : null,
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Base Monthly Salary (INR)',
                    controller: baseCtrl,
                    keyboardType: TextInputType.number,
                    validator:
                        (v) =>
                            (double.tryParse(v?.trim() ?? '') ?? 0) <= 0
                                ? 'Enter positive base salary'
                                : null,
                  ),
                  const SizedBox(height: 12),
                  Row(
                    children: [
                      Expanded(
                        child: AppTextField(
                          label: 'HRA Allowance (INR)',
                          controller: hraCtrl,
                          keyboardType: TextInputType.number,
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: AppTextField(
                          label: 'DA & Transport (INR)',
                          controller: daCtrl,
                          keyboardType: TextInputType.number,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  Row(
                    children: [
                      Expanded(
                        child: AppTextField(
                          label: 'PF Deduction (INR)',
                          controller: pfCtrl,
                          keyboardType: TextInputType.number,
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: AppTextField(
                          label: 'TDS Deduction (INR)',
                          controller: tdsCtrl,
                          keyboardType: TextInputType.number,
                        ),
                      ),
                    ],
                  ),
                  if (localError != null) ...[
                    Semantics(
                      liveRegion: true,
                      child: Text(
                        localError!,
                        style: Theme.of(ctx).textTheme.bodySmall?.copyWith(
                          color: Theme.of(ctx).colorScheme.error,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                    const SizedBox(height: 8),
                  ],
                  const SizedBox(height: 16),
                  AppButton(
                    label:
                        existing == null
                            ? 'Create Salary Package'
                            : 'Update Salary Package',
                    expand: true,
                    isBusy: isSubmitting,
                    onPressed:
                        isSubmitting
                            ? null
                            : () async {
                              if (!formKey.currentState!.validate()) return;
                              final base =
                                  double.tryParse(baseCtrl.text.trim()) ?? 0;
                              final hra =
                                  double.tryParse(hraCtrl.text.trim()) ?? 0;
                              final da =
                                  double.tryParse(daCtrl.text.trim()) ?? 0;
                              final pf =
                                  double.tryParse(pfCtrl.text.trim()) ?? 0;
                              final tds =
                                  double.tryParse(tdsCtrl.text.trim()) ?? 0;
                              if (!base.isFinite ||
                                  !hra.isFinite ||
                                  !da.isFinite ||
                                  !pf.isFinite ||
                                  !tds.isFinite ||
                                  hra < 0 ||
                                  da < 0 ||
                                  pf < 0 ||
                                  tds < 0) {
                                setSheetState(
                                  () =>
                                      localError =
                                          'All earnings and deductions must be non-negative numbers.',
                                );
                                return;
                              }
                              final gross = base + hra + da;
                              final totalDed = pf + tds;
                              if (totalDed > gross) {
                                setSheetState(
                                  () =>
                                      localError =
                                          'Total deductions cannot exceed gross earnings (${AppUpiCheckoutCard.formatInr(gross)}).',
                                );
                                return;
                              }
                              setSheetState(() {
                                isSubmitting = true;
                                localError = null;
                              });
                              final saved = await model.saveSalaryPackage(
                                existingPackageId: existing?.packageId,
                                title: titleCtrl.text,
                                roleBand: roleBand,
                                baseSalary: base,
                                earnings: <PayrollComponent>[
                                  if (hra > 0)
                                    PayrollComponent(
                                      code: 'HRA',
                                      label: 'House Rent Allowance',
                                      amount: hra,
                                    ),
                                  if (da > 0)
                                    PayrollComponent(
                                      code: 'DA_TA',
                                      label: 'DA & Transport Allowance',
                                      amount: da,
                                    ),
                                ],
                                deductions: <PayrollComponent>[
                                  if (pf > 0)
                                    PayrollComponent(
                                      code: 'PF',
                                      label: 'Provident Fund',
                                      amount: pf,
                                    ),
                                  if (tds > 0)
                                    PayrollComponent(
                                      code: 'TDS',
                                      label: 'Income Tax TDS',
                                      amount: tds,
                                    ),
                                ],
                              );
                              if (!sheetCtx.mounted) return;
                              if (saved) {
                                Navigator.of(sheetCtx).pop(true);
                              } else {
                                setSheetState(() {
                                  isSubmitting = false;
                                  localError =
                                      model.actionErrorMessage ??
                                      'Could not save salary package.';
                                });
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
  return ok == true;
}

Future<PayrollRunCreateResult?> showCreatePayrollRunSheet({
  required BuildContext context,
  required FeesViewModel model,
}) async {
  final monthCtrl = TextEditingController(text: '2027-01');
  final formKey = GlobalKey<FormState>();

  return AppAdaptiveSheet.show<PayrollRunCreateResult>(
    context: context,
    title: 'Generate Monthly Payroll Run',
    subtitle: 'Idempotently computes gross, deductions, and net salaries',
    builder: (sheetCtx) {
      return _SheetControllersScope(
        controllers: [monthCtrl],
        child: Form(
          key: formKey,
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              AppTextField(
                label: 'Payroll Month (YYYY-MM)',
                controller: monthCtrl,
                validator:
                    (v) =>
                        RegExp(r'^\d{4}-\d{2}$').hasMatch(v?.trim() ?? '')
                            ? null
                            : 'Enter YYYY-MM (e.g. 2027-01)',
              ),
              const SizedBox(height: 16),
              AppButton(
                label: 'Run Payroll Batch',
                icon: Icons.play_circle_outline,
                expand: true,
                onPressed: () async {
                  if (!formKey.currentState!.validate()) return;
                  final res = await model.generateMonthlyPayrollRun(
                    monthCtrl.text,
                  );
                  if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(res);
                },
              ),
            ],
          ),
        ),
      );
    },
  );
}

const String sampleSbiHdfcBankCsv =
    'Txn Date,Description,Ref No./Cheque No.,Credit\n'
    '2026-12-20,UPI/CR/612345678901/AYA-B301/ASHA PATEL,612345678901,12500.00\n'
    '2026-12-20,UPI/CR/412345678901/AYA-B302/ROHAN PATEL,412345678901,5000.00\n'
    '2026-12-20,NEFT/CR/998877665544/UNMATCHED BANK TRANSFER,998877665544,2400.00';

Future<void> showBankStatementAutoMatchSheet({
  required BuildContext context,
  required FeesViewModel model,
  required FilePickerAdapter filePicker,
}) async {
  final csvCtrl = TextEditingController();
  var filename = 'bank-statement.csv';
  BankCsvReconcileResult? preview;
  BankCsvReconcileResult? reconciled;
  String? localError;
  var working = false;

  await AppAdaptiveSheet.show<void>(
    context: context,
    title: 'Auto-Match Bank Statement CSV',
    subtitle: 'Match SBI/HDFC credits by UTR or AYA-B# bill reference',
    builder: (sheetCtx) {
      return _SheetControllersScope(
        controllers: [csvCtrl],
        child: StatefulBuilder(
          builder: (ctx, setSheetState) {
            final theme = Theme.of(ctx);
            final scheme = theme.colorScheme;
            final activeResult = reconciled ?? preview;

            Future<void> pickCsv() async {
              final picked = await filePicker.pickDocument(
                allowedExtensions: const <String>['csv', 'txt'],
              );
              if (picked == null) return;
              setSheetState(() {
                filename = picked.filename;
                csvCtrl.text = utf8.decode(picked.bytes, allowMalformed: true);
                preview = null;
                reconciled = null;
                localError = null;
              });
            }

            Future<void> runReconcile({required bool dryRun}) async {
              final text = csvCtrl.text.trim();
              if (text.isEmpty) {
                setSheetState(
                  () =>
                      localError =
                          'Upload a CSV file, paste rows, or load the sample sheet.',
                );
                return;
              }
              setSheetState(() {
                working = true;
                localError = null;
              });
              final res = await model.reconcileBankCsv(
                csvText: text,
                filename: filename,
                dryRun: dryRun,
              );
              if (!sheetCtx.mounted) return;
              working = false;
              if (res == null) {
                localError =
                    model.actionErrorMessage ??
                    'Could not parse bank statement CSV.';
              } else if (dryRun) {
                preview = res;
                reconciled = null;
              } else {
                reconciled = res;
              }
              setSheetState(() {});
            }

            return Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    OutlinedButton.icon(
                      key: const ValueKey<String>('bank_csv_pick_file_btn'),
                      onPressed: working ? null : pickCsv,
                      icon: const Icon(Icons.upload_file_outlined, size: 18),
                      label: const Text('Pick .csv File'),
                    ),
                    OutlinedButton.icon(
                      key: const ValueKey<String>('bank_csv_load_sample_btn'),
                      onPressed:
                          working
                              ? null
                              : () => setSheetState(() {
                                filename = 'sbi-sample-statement.csv';
                                csvCtrl.text = sampleSbiHdfcBankCsv;
                                preview = null;
                                reconciled = null;
                                localError = null;
                              }),
                      icon: const Icon(Icons.auto_fix_high_outlined, size: 18),
                      label: const Text('Load Sample SBI/HDFC CSV'),
                    ),
                  ],
                ),
                const SizedBox(height: 12),
                AppTextField(
                  key: const ValueKey<String>('bank_csv_text_input'),
                  label: 'Bank Statement CSV',
                  controller: csvCtrl,
                  maxLines: MediaQuery.sizeOf(ctx).width < 480 ? 3 : 5,
                ),
                const SizedBox(height: 4),
                Text(
                  'File: $filename',
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: scheme.onSurfaceVariant,
                  ),
                ),
                if (localError != null) ...[
                  const SizedBox(height: 8),
                  Semantics(
                    container: true,
                    liveRegion: true,
                    child: Text(
                      localError!,
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: scheme.error,
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                  ),
                ],
                const SizedBox(height: 12),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    AppButton(
                      key: const ValueKey<String>('bank_csv_preview_btn'),
                      label: 'Preview Matches',
                      icon: Icons.preview_outlined,
                      isBusy: working && reconciled == null,
                      onPressed:
                          working ? null : () => runReconcile(dryRun: true),
                    ),
                    AppButton(
                      key: const ValueKey<String>('bank_csv_reconcile_btn'),
                      label: 'Reconcile Matched Payments',
                      icon: Icons.verified_outlined,
                      variant: AppButtonVariant.outlined,
                      isBusy: working && preview != null,
                      onPressed:
                          (!working &&
                                  preview != null &&
                                  preview!.matchedCount > 0 &&
                                  reconciled == null)
                              ? () async {
                                final confirmed = await showDialog<bool>(
                                  context: sheetCtx,
                                  builder:
                                      (dialogCtx) => AlertDialog(
                                        title: const Text(
                                          'Reconcile matched payments?',
                                        ),
                                        content: Text(
                                          'Settle ${preview!.matchedCount} matched payment(s) and issue official PDF receipts?',
                                        ),
                                        actions: [
                                          TextButton(
                                            onPressed:
                                                () => Navigator.of(
                                                  dialogCtx,
                                                ).pop(false),
                                            child: const Text('Cancel'),
                                          ),
                                          FilledButton(
                                            onPressed:
                                                () => Navigator.of(
                                                  dialogCtx,
                                                ).pop(true),
                                            child: const Text(
                                              'Confirm Reconcile',
                                            ),
                                          ),
                                        ],
                                      ),
                                );
                                if (confirmed != true) return;
                                await runReconcile(dryRun: false);
                              }
                              : null,
                    ),
                  ],
                ),
                if (reconciled != null) ...[
                  const SizedBox(height: 12),
                  Semantics(
                    container: true,
                    liveRegion: true,
                    child: Card(
                      color: scheme.primaryContainer,
                      child: Padding(
                        padding: const EdgeInsets.all(12),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              'Reconciled ${reconciled!.reconciledCount} payment(s) and archived official receipts.',
                              style: theme.textTheme.titleSmall?.copyWith(
                                color: scheme.onPrimaryContainer,
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                            if (reconciled!.tax80cGeneratedCount > 0) ...[
                              const SizedBox(height: 4),
                              Text(
                                'Annual Section 80C Tuition Tax Certificate automatically filed in the family\'s Document Vault (${reconciled!.tax80cGeneratedCount} filed).',
                                style: theme.textTheme.bodySmall?.copyWith(
                                  color: scheme.onPrimaryContainer,
                                ),
                              ),
                            ],
                          ],
                        ),
                      ),
                    ),
                  ),
                ],
                if (activeResult != null) ...[
                  const SizedBox(height: 12),
                  Semantics(
                    container: true,
                    liveRegion: true,
                    child: Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        AppStatusBadge(
                          label: '${activeResult.matchedCount} Matched',
                          tone: AppStatusTone.positive,
                        ),
                        AppStatusBadge(
                          label:
                              '${activeResult.mismatchCount} Amount Mismatch',
                          tone: AppStatusTone.warning,
                        ),
                        AppStatusBadge(
                          label: '${activeResult.unmatchedCount} Unmatched',
                          tone: AppStatusTone.error,
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(height: 8),
                  for (final row in activeResult.rows) ...[
                    Card(
                      child: Padding(
                        padding: const EdgeInsets.all(12),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Wrap(
                              spacing: 8,
                              runSpacing: 4,
                              crossAxisAlignment: WrapCrossAlignment.center,
                              children: [
                                AppStatusBadge(
                                  label: switch (row.status) {
                                    'matched' => 'Matched',
                                    'amount_mismatch' => 'Amount Mismatch',
                                    'already_paid' => 'Already Paid',
                                    _ => 'Unmatched',
                                  },
                                  tone: switch (row.status) {
                                    'matched' => AppStatusTone.primary,
                                    'amount_mismatch' => AppStatusTone.warning,
                                    'already_paid' => AppStatusTone.neutral,
                                    _ => AppStatusTone.error,
                                  },
                                ),
                                Text(
                                  'Row ${row.rowNumber} • ${AppUpiCheckoutCard.formatInr(row.creditAmount)}',
                                  style: theme.textTheme.titleSmall?.copyWith(
                                    fontWeight: FontWeight.w600,
                                  ),
                                ),
                              ],
                            ),
                            const SizedBox(height: 4),
                            Text(
                              row.description.isNotEmpty
                                  ? row.description
                                  : (row.utrNumber ?? 'Bank Credit'),
                              style: theme.textTheme.bodySmall,
                            ),
                            if (row.studentName != null) ...[
                              const SizedBox(height: 2),
                              Text(
                                '${row.studentName} • ${row.feeTitle ?? 'Fee Bill'}'
                                '${row.expectedAmount != null ? ' • Expected ${AppUpiCheckoutCard.formatInr(row.expectedAmount!)}' : ''}',
                                style: theme.textTheme.bodySmall?.copyWith(
                                  color: scheme.onSurfaceVariant,
                                ),
                              ),
                            ],
                          ],
                        ),
                      ),
                    ),
                    const SizedBox(height: 6),
                  ],
                ],
              ],
            );
          },
        ),
      );
    },
  );
}
