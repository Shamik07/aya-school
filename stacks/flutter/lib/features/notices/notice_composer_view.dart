import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/school/school_api.dart';
import '../../core/school/school_models.dart';
import 'notice_composer_view_model.dart';

class NoticeComposerView extends StatelessWidget {
  const NoticeComposerView({
    required this.authApi,
    required this.schoolApi,
    this.diagnostics = const NoopDiagnostics(),
    super.key,
  });

  final AuthApi authApi;
  final SchoolApi schoolApi;
  final Diagnostics diagnostics;

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<NoticeComposerViewModel>.reactive(
      viewModelBuilder:
          () => NoticeComposerViewModel(authApi, schoolApi, diagnostics),
      onViewModelReady: (model) => unawaited(model.loadTargets()),
      builder: (context, model, _) => _NoticeComposerForm(model: model),
    );
  }
}

class _NoticeComposerForm extends StatefulWidget {
  const _NoticeComposerForm({required this.model});

  final NoticeComposerViewModel model;

  @override
  State<_NoticeComposerForm> createState() => _NoticeComposerFormState();
}

class _NoticeComposerFormState extends State<_NoticeComposerForm> {
  final _formKey = GlobalKey<FormState>();
  final _title = TextEditingController();
  final _description = TextEditingController();

  @override
  void initState() {
    super.initState();
    _title.addListener(_onTextChanged);
    _description.addListener(_onTextChanged);
  }

  void _onTextChanged() {
    if (mounted) setState(() {});
  }

  @override
  void dispose() {
    _title.removeListener(_onTextChanged);
    _description.removeListener(_onTextChanged);
    _title.dispose();
    _description.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    if (widget.model.isBusy) return;
    if (!_formKey.currentState!.validate()) return;
    final ok = await widget.model.publish(
      title: _title.text,
      description: _description.text,
    );
    if (ok && mounted) {
      Navigator.of(context).pop(true);
    }
  }

  Future<void> _pickExpiry() async {
    final parsed =
        DateTime.tryParse(widget.model.expiresDate) ??
        DateTime.now().add(const Duration(days: 7));
    final picked = await showDatePicker(
      context: context,
      initialDate: parsed,
      firstDate: DateTime(2020),
      lastDate: DateTime(2030),
    );
    if (picked == null) return;
    final month = picked.month.toString().padLeft(2, '0');
    final day = picked.day.toString().padLeft(2, '0');
    widget.model.setExpiresDate('${picked.year}-$month-$day');
  }

  @override
  Widget build(BuildContext context) {
    final model = widget.model;
    final theme = Theme.of(context);

    final surfaces = AppTheme.surfaceOf(context);
    final scheme = theme.colorScheme;
    final bodyLen = _description.text.length;

    final formCard = DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: surfaces.cardBorder),
        boxShadow: surfaces.cardShadows,
      ),
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Form(
          key: _formKey,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            mainAxisSize: MainAxisSize.min,
            children: [
              Text('Audience', style: theme.textTheme.labelLarge),
              const SizedBox(height: 8),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  for (final target in const [
                    NoticeTargetType.school,
                    NoticeTargetType.classLevel,
                    NoticeTargetType.division,
                    NoticeTargetType.guardians,
                    NoticeTargetType.teachers,
                  ])
                    ChoiceChip(
                      label: Text(target.label),
                      selected: model.targetType == target,
                      onSelected:
                          model.isBusy
                              ? null
                              : (_) => model.setTargetType(target),
                    ),
                ],
              ),
              if (model.targetType == NoticeTargetType.classLevel &&
                  model.classes.isNotEmpty) ...[
                const SizedBox(height: 16),
                DropdownMenu<int>(
                  initialSelection: model.selectedTargetId,
                  label: const Text('Select Class'),
                  dropdownMenuEntries: [
                    for (final c in model.classes)
                      DropdownMenuEntry(
                        value: c.schoolClassId,
                        label: c.className,
                      ),
                  ],
                  onSelected: model.setTargetId,
                ),
              ],
              if (model.targetType == NoticeTargetType.division &&
                  model.divisions.isNotEmpty) ...[
                const SizedBox(height: 16),
                DropdownMenu<int>(
                  initialSelection: model.selectedTargetId,
                  label: const Text('Select Division'),
                  dropdownMenuEntries: [
                    for (final d in model.divisions)
                      DropdownMenuEntry(
                        value: d.schoolDivId,
                        label: d.displayLabel,
                      ),
                  ],
                  onSelected: model.setTargetId,
                ),
              ],
              const SizedBox(height: 16),
              AppTextField(
                label: 'Title',
                controller: _title,
                textInputAction: TextInputAction.next,
                validator: (value) {
                  final trimmed = value?.trim() ?? '';
                  if (trimmed.isEmpty) return 'Enter a notice title.';
                  if (trimmed.length > 255) {
                    return 'Title must be 255 characters or fewer.';
                  }
                  return null;
                },
              ),
              const SizedBox(height: 16),
              AppTextField(
                label: 'Description',
                controller: _description,
                maxLines: 5,
                validator: (value) {
                  final trimmed = value?.trim() ?? '';
                  if (trimmed.isEmpty) return 'Enter notice details.';
                  if (trimmed.length > 500) {
                    return 'Description must be 500 characters or fewer.';
                  }
                  return null;
                },
              ),
              const SizedBox(height: 6),
              Align(
                alignment: Alignment.centerRight,
                child: Text(
                  '$bodyLen / 500',
                  style: AppTheme.dataTextStyle(
                    theme.textTheme.labelSmall?.copyWith(
                      color: bodyLen > 500 ? scheme.error : surfaces.mutedInk,
                    ),
                  ),
                ),
              ),
              const SizedBox(height: 12),
              Row(
                children: [
                  Text(
                    'Expires: ${model.expiresDate}',
                    style: AppTheme.dataTextStyle(theme.textTheme.bodyMedium),
                  ),
                  const Spacer(),
                  OutlinedButton.icon(
                    onPressed: model.isBusy ? null : _pickExpiry,
                    icon: const Icon(Icons.calendar_today_outlined, size: 18),
                    label: const Text('Change date'),
                  ),
                ],
              ),
              if (model.errorMessage != null) ...[
                const SizedBox(height: 12),
                Text(
                  model.errorMessage!,
                  style: theme.textTheme.bodyMedium?.copyWith(
                    color: scheme.error,
                  ),
                ),
              ],
              const SizedBox(height: 20),
              AppButton(
                label: 'Publish Notice',
                icon: Icons.send_outlined,
                isBusy: model.isBusy,
                onPressed: model.isBusy ? null : _submit,
                expand: true,
              ),
            ],
          ),
        ),
      ),
    );

    final previewPanel = DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: surfaces.cardBorder),
        boxShadow: surfaces.cardShadows,
      ),
      child: Padding(
        padding: const EdgeInsets.all(20),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          mainAxisSize: MainAxisSize.min,
          children: [
            Row(
              children: [
                Text(
                  'Live Reach & Preview',
                  style: theme.textTheme.titleMedium?.copyWith(
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const Spacer(),
                AppStatusBadge(
                  label: model.targetType.label,
                  tone: AppStatusTone.primary,
                ),
              ],
            ),
            const SizedBox(height: 14),
            DecoratedBox(
              decoration: BoxDecoration(
                color: scheme.surfaceContainerLow,
                borderRadius: BorderRadius.circular(10),
                border: Border.all(color: surfaces.cardBorder),
              ),
              child: Padding(
                padding: const EdgeInsets.all(14),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      children: [
                        const AyaBrandMark(size: 18),
                        const SizedBox(width: 6),
                        Text(
                          'Aya • Just now',
                          style: theme.textTheme.labelSmall?.copyWith(
                            color: surfaces.mutedInk,
                            fontWeight: FontWeight.w600,
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 8),
                    Text(
                      _title.text.trim().isEmpty
                          ? 'Notice title preview'
                          : _title.text.trim(),
                      style: theme.textTheme.titleSmall?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(
                      _description.text.trim().isEmpty
                          ? 'Your message will appear here as a clean push notification and WhatsApp-ready card.'
                          : _description.text.trim(),
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );

    return Scaffold(
      appBar: AppBar(title: const Text('New Notice')),
      body: LayoutBuilder(
        builder: (context, constraints) {
          final isWide = AyaBreakpoints.isExpanded(constraints.maxWidth);
          return SingleChildScrollView(
            padding: const EdgeInsets.all(24),
            child: Center(
              child: ConstrainedBox(
                constraints: BoxConstraints(maxWidth: isWide ? 1120 : 640),
                child:
                    isWide
                        ? Row(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Expanded(flex: 58, child: formCard),
                            const SizedBox(width: 20),
                            Expanded(flex: 42, child: previewPanel),
                          ],
                        )
                        : formCard,
              ),
            ),
          );
        },
      ),
    );
  }
}
