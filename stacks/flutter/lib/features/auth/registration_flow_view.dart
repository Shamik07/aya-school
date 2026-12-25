import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../app/routes.dart';
import '../../core/auth/auth_api.dart';
import '../../core/auth/role_labels.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/ops/ops_api.dart';
import 'registration_flow_view_model.dart';

/// 4-Stage Self-Registration Screen (`S1.3`, `OtpUserApprovalActivity` parity).
///
/// Strictly 18+ adult roles per India's DPDP Act Section 9; student and Young
/// Kids accounts are provisioned by a verified School Admin or 18+ Parent.
class RegistrationFlowView extends StatefulWidget {
  const RegistrationFlowView({
    required this.authApi,
    required this.opsApi,
    this.initialSchoolId,
    this.onScanQr,
    this.onExploreDemo,
    this.diagnostics = const NoopDiagnostics(),
    super.key,
  });

  final AuthApi authApi;
  final OpsApi opsApi;
  final int? initialSchoolId;
  final Future<void> Function(BuildContext context)? onScanQr;
  final Future<void> Function()? onExploreDemo;
  final Diagnostics diagnostics;

  @override
  State<RegistrationFlowView> createState() => _RegistrationFlowViewState();
}

class _RegistrationFlowViewState extends State<RegistrationFlowView> {
  final _stage1FormKey = GlobalKey<FormState>();
  final _stage2FormKey = GlobalKey<FormState>();
  final _nameCtrl = TextEditingController();
  final _contactCtrl = TextEditingController();
  final _passwordCtrl = TextEditingController();
  final _otpCtrl = TextEditingController();
  final _schoolSearchCtrl = TextEditingController();
  bool _obscurePassword = true;
  bool _launchingDemo = false;
  int _resendCooldown = 0;
  Timer? _resendTimer;

  void _startResendCooldown() {
    _resendTimer?.cancel();
    if (!mounted) return;
    setState(() => _resendCooldown = 30);
    _resendTimer = Timer.periodic(const Duration(seconds: 1), (timer) {
      if (!mounted) {
        timer.cancel();
        return;
      }
      if (_resendCooldown <= 1) {
        timer.cancel();
        setState(() => _resendCooldown = 0);
      } else {
        setState(() => _resendCooldown -= 1);
      }
    });
  }

  @override
  void dispose() {
    _resendTimer?.cancel();
    _nameCtrl.dispose();
    _contactCtrl.dispose();
    _passwordCtrl.dispose();
    _otpCtrl.dispose();
    _schoolSearchCtrl.dispose();
    super.dispose();
  }

  String _roleHelperText(AyaRole role) => switch (role) {
    AyaRole.guardian =>
      'Follow attendance, homework, class notices, and direct UPI fee receipts for all your children in one place.',
    AyaRole.teacher =>
      'Mark 10-second daily roll, post class homework and notices, and manage your timetable.',
    AyaRole.staff =>
      'Access your department workspace — admissions, accounts, HR, or transport & safety.',
    AyaRole.trustee =>
      'Review school health, fee collection summaries, and leadership updates across campuses.',
    AyaRole.exStudent =>
      'Stay connected with school announcements, alumni updates, and verified academic records.',
    _ => 'Your school office will verify and activate your membership.',
  };

  Widget _editorialCard(BuildContext context, {required Widget child}) {
    final surfaces = AppTheme.surfaceOf(context);
    return Container(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(18),
        border: Border.all(color: surfaces.cardBorder),
        boxShadow: surfaces.cardShadows,
      ),
      padding: const EdgeInsets.all(24),
      child: child,
    );
  }

  Widget _adultProvisioningNotice(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    return Container(
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: surfaces.cardBorder),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(Icons.shield_outlined, size: 18, color: scheme.primary),
          const SizedBox(width: 10),
          Expanded(
            child: Text(
              'Self-registration is for adults (18+ parents, educators, staff, and alumni). Student and Young Kids accounts are created by your school office or a verified parent.',
              style: theme.textTheme.bodySmall?.copyWith(
                color: scheme.onSurfaceVariant,
              ),
            ),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<RegistrationFlowViewModel>.reactive(
      viewModelBuilder:
          () => RegistrationFlowViewModel(
            widget.authApi,
            widget.opsApi,
            widget.diagnostics,
            initialSchoolId: widget.initialSchoolId,
          ),
      onViewModelReady: (model) => unawaited(model.loadSchools()),
      builder: (context, model, _) {
        final theme = Theme.of(context);
        final scheme = theme.colorScheme;

        return Scaffold(
          appBar: AppBar(title: const Text('Register for Aya')),
          body: SafeArea(
            child: Center(
              child: SingleChildScrollView(
                padding: const EdgeInsets.all(24),
                child: ConstrainedBox(
                  constraints: const BoxConstraints(maxWidth: 640),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      _StageProgressRow(currentStep: model.currentStep),
                      const SizedBox(height: 16),
                      if (model.errorMessage != null) ...[
                        DecoratedBox(
                          decoration: BoxDecoration(
                            color: scheme.errorContainer,
                            borderRadius: BorderRadius.circular(12),
                          ),
                          child: Padding(
                            padding: const EdgeInsets.all(12),
                            child: Text(
                              model.errorMessage!,
                              style: theme.textTheme.bodyMedium?.copyWith(
                                color: scheme.onErrorContainer,
                              ),
                            ),
                          ),
                        ),
                        const SizedBox(height: 16),
                      ],
                      switch (model.currentStep) {
                        0 => _buildStage1AccountDetails(context, model),
                        1 => _buildStage2OtpVerify(context, model),
                        2 => _buildStage3SchoolAndRole(context, model),
                        _ => _buildStage4PendingApproval(context, model),
                      },
                    ],
                  ),
                ),
              ),
            ),
          ),
        );
      },
    );
  }

  Widget _buildStage1AccountDetails(
    BuildContext context,
    RegistrationFlowViewModel model,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    return _editorialCard(
      context,
      child: Form(
        key: _stage1FormKey,
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Text(
              'Stage 1 of 4 • Account Details',
              style: AppTheme.displayTextStyle(theme.textTheme.titleLarge),
            ),
            const SizedBox(height: 6),
            Text(
              'Create your Aya identity. We will send a 6-digit verification code to confirm ownership.',
              style: theme.textTheme.bodyMedium?.copyWith(
                color: scheme.onSurfaceVariant,
              ),
            ),
            if (widget.onScanQr != null) ...[
              const SizedBox(height: 14),
              OutlinedButton.icon(
                onPressed:
                    model.isBusy
                        ? null
                        : () => unawaited(widget.onScanQr!(context)),
                icon: const Icon(Icons.qr_code_scanner_outlined, size: 18),
                label: const Text('Have a school QR code? Scan to join faster'),
              ),
            ],
            const SizedBox(height: 16),
            _adultProvisioningNotice(context),
            const SizedBox(height: 20),
            AppTextField(
              label: 'Full Name',
              controller: _nameCtrl,
              prefixIcon: const Icon(Icons.badge_outlined),
              validator:
                  (v) =>
                      (v == null || v.trim().isEmpty)
                          ? 'Enter your full name.'
                          : null,
            ),
            const SizedBox(height: 16),
            AppTextField(
              label: 'Email or Phone',
              controller: _contactCtrl,
              keyboardType: TextInputType.emailAddress,
              prefixIcon: const Icon(Icons.alternate_email),
              validator:
                  (v) =>
                      (v == null || v.trim().isEmpty)
                          ? 'Enter a valid email or phone number.'
                          : null,
            ),
            const SizedBox(height: 16),
            AppTextField(
              label: 'Create Password',
              controller: _passwordCtrl,
              obscureText: _obscurePassword,
              prefixIcon: const Icon(Icons.lock_outline),
              suffixIcon: IconButton(
                tooltip: _obscurePassword ? 'Show password' : 'Hide password',
                onPressed:
                    () => setState(() => _obscurePassword = !_obscurePassword),
                icon: Icon(
                  _obscurePassword
                      ? Icons.visibility_outlined
                      : Icons.visibility_off_outlined,
                ),
              ),
              validator:
                  (v) =>
                      (v == null || v.length < 8)
                          ? 'Password must be at least 8 characters.'
                          : null,
            ),
            const SizedBox(height: 20),
            AppButton(
              label: 'Send 6-Digit OTP',
              icon: Icons.arrow_forward,
              isBusy: model.isBusy,
              expand: true,
              onPressed: () async {
                if (!_stage1FormKey.currentState!.validate()) return;
                final ok = await model.submitStage1(
                  name: _nameCtrl.text,
                  contact: _contactCtrl.text,
                  password: _passwordCtrl.text,
                );
                if (ok && mounted) {
                  _startResendCooldown();
                }
              },
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildStage2OtpVerify(
    BuildContext context,
    RegistrationFlowViewModel model,
  ) {
    final s1 = model.stage1Result;
    final hint = s1?.syntheticOtpHint;
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return _editorialCard(
      context,
      child: Form(
        key: _stage2FormKey,
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Text(
              'Stage 2 of 4 • Verify 6-Digit OTP',
              style: AppTheme.displayTextStyle(theme.textTheme.titleLarge),
            ),
            const SizedBox(height: 6),
            Text(
              'Verify your phone or email — enter the 6-digit code sent to ${s1?.maskedDestination ?? "your contact"}.',
              style: theme.textTheme.bodyMedium?.copyWith(
                color: scheme.onSurfaceVariant,
              ),
            ),
            if (!kReleaseMode && hint != null && hint.isNotEmpty) ...[
              const SizedBox(height: 12),
              Align(
                alignment: Alignment.centerLeft,
                child: ActionChip(
                  avatar: const Icon(Icons.developer_mode, size: 16),
                  label: Text('Dev OTP Hint: $hint'),
                  onPressed: () => _otpCtrl.text = hint,
                ),
              ),
            ],
            const SizedBox(height: 20),
            AppTextField(
              label: '6-Digit OTP',
              controller: _otpCtrl,
              keyboardType: TextInputType.number,
              prefixIcon: const Icon(Icons.pin_outlined),
              validator:
                  (v) =>
                      (v == null || v.trim().length != 6)
                          ? 'Enter the 6-digit code.'
                          : null,
            ),
            const SizedBox(height: 20),
            AppButton(
              label: 'Verify OTP',
              icon: Icons.verified_outlined,
              isBusy: model.isBusy,
              expand: true,
              onPressed: () {
                if (!_stage2FormKey.currentState!.validate()) return;
                unawaited(model.submitOtp(_otpCtrl.text));
              },
            ),
            const SizedBox(height: 12),
            Wrap(
              alignment: WrapAlignment.spaceBetween,
              crossAxisAlignment: WrapCrossAlignment.center,
              spacing: 8,
              runSpacing: 8,
              children: [
                TextButton.icon(
                  onPressed: model.isBusy ? null : model.backToStage1,
                  icon: const Icon(Icons.arrow_back, size: 16),
                  label: const Text('Edit email or phone'),
                ),
                TextButton.icon(
                  onPressed:
                      model.isBusy || _resendCooldown > 0
                          ? null
                          : () async {
                            final ok = await model.resendOtp();
                            if (ok && mounted) {
                              _startResendCooldown();
                            }
                          },
                  icon: const Icon(Icons.refresh, size: 16),
                  label: Text(
                    _resendCooldown > 0
                        ? 'Resend code (${_resendCooldown}s)'
                        : 'Resend code',
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildStage3SchoolAndRole(
    BuildContext context,
    RegistrationFlowViewModel model,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final schools = model.availableSchools;
    final filteredSchools = model.filteredSchools;

    return _editorialCard(
      context,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Text(
            'Stage 3 of 4 • Select School & Role',
            style: AppTheme.displayTextStyle(theme.textTheme.titleLarge),
          ),
          const SizedBox(height: 6),
          Text(
            'Choose your school and adult role. The school office will verify and activate your membership.',
            style: theme.textTheme.bodyMedium?.copyWith(
              color: scheme.onSurfaceVariant,
            ),
          ),
          const SizedBox(height: 20),
          Text('Choose your school', style: theme.textTheme.labelLarge),
          const SizedBox(height: 8),
          if (model.isLoadingSchools && schools.isEmpty)
            const AppSkeletonList(label: 'Loading schools', itemCount: 2)
          else if (model.schoolsLoadError != null && schools.isEmpty)
            AppErrorState(
              title: 'Schools unavailable',
              message: model.schoolsLoadError!,
              onRetry: model.loadSchools,
            )
          else if (schools.isEmpty)
            AppEmptyState(
              title: 'No schools listed yet',
              message: 'Retry in a moment or contact your school office.',
              icon: Icons.domain_disabled_outlined,
              action: OutlinedButton(
                onPressed: model.loadSchools,
                child: const Text('Retry'),
              ),
            )
          else ...[
            if (schools.length > 3) ...[
              TextField(
                controller: _schoolSearchCtrl,
                onChanged: model.setSchoolSearchQuery,
                decoration: InputDecoration(
                  hintText: 'Search by school name or city',
                  prefixIcon: const Icon(Icons.search, size: 18),
                  suffixIcon:
                      model.schoolSearchQuery.isNotEmpty
                          ? IconButton(
                            tooltip: 'Clear search',
                            icon: const Icon(Icons.close, size: 18),
                            onPressed: () {
                              _schoolSearchCtrl.clear();
                              model.setSchoolSearchQuery('');
                            },
                          )
                          : null,
                  isDense: true,
                ),
              ),
              const SizedBox(height: 10),
            ],
            if (filteredSchools.isEmpty)
              Padding(
                padding: const EdgeInsets.symmetric(vertical: 8),
                child: Text(
                  'No schools match "${model.schoolSearchQuery}". Try another spelling or contact your school office.',
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: scheme.onSurfaceVariant,
                  ),
                ),
              )
            else
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  for (final school in filteredSchools)
                    ChoiceChip(
                      label: Text(
                        school.abb.isNotEmpty
                            ? '${school.title} (${school.abb})'
                            : school.title,
                      ),
                      selected:
                          model.selectedSchoolId ==
                          (school.schoolId ?? school.guestSchoolId),
                      onSelected:
                          (_) => model.setSelectedSchool(
                            school.schoolId ?? school.guestSchoolId,
                          ),
                    ),
                ],
              ),
          ],
          const SizedBox(height: 20),
          Text('Choose your role', style: theme.textTheme.labelLarge),
          const SizedBox(height: 8),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              for (final role in RegistrationFlowViewModel.selfRegistrableRoles)
                ChoiceChip(
                  avatar: AppRoleAvatar(
                    name: role.displayLabel,
                    role: role.themeId,
                    radius: 10,
                    showRoleLabelTooltip: false,
                  ),
                  label: Text(role.displayLabel),
                  selected: model.selectedRole == role,
                  onSelected: (_) => model.setSelectedRole(role),
                ),
            ],
          ),
          const SizedBox(height: 10),
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
            decoration: BoxDecoration(
              color: scheme.surfaceContainerLow,
              borderRadius: BorderRadius.circular(10),
              border: Border.all(color: surfaces.cardBorder),
            ),
            child: Text(
              _roleHelperText(model.selectedRole),
              style: theme.textTheme.bodySmall?.copyWith(
                color: scheme.onSurfaceVariant,
              ),
            ),
          ),
          if (model.selectedRole == AyaRole.staff) ...[
            const SizedBox(height: 16),
            Text('Office Department', style: theme.textTheme.labelLarge),
            const SizedBox(height: 8),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                for (final code in const [
                  'staff_type_a',
                  'staff_type_b',
                  'staff_type_c',
                  'staff_type_d',
                ])
                  ChoiceChip(
                    label: Text(AyaLabels.roleLabel(code)),
                    selected: model.selectedSubRole == code,
                    onSelected: (_) => model.setSelectedSubRole(code),
                  ),
              ],
            ),
          ],
          if (model.selectedRole == AyaRole.teacher) ...[
            const SizedBox(height: 16),
            Text('Teaching Role', style: theme.textTheme.labelLarge),
            const SizedBox(height: 8),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                for (final code in const ['teacher_type_a', 'teacher_type_b'])
                  ChoiceChip(
                    label: Text(AyaLabels.roleLabel(code)),
                    selected: model.selectedSubRole == code,
                    onSelected: (_) => model.setSelectedSubRole(code),
                  ),
              ],
            ),
          ],
          const SizedBox(height: 24),
          AppButton(
            label: 'Submit for School Approval',
            icon: Icons.how_to_reg_outlined,
            isBusy: model.isBusy,
            expand: true,
            onPressed:
                schools.isEmpty
                    ? null
                    : () => unawaited(model.submitSchoolAndRole()),
          ),
        ],
      ),
    );
  }

  Widget _buildStage4PendingApproval(
    BuildContext context,
    RegistrationFlowViewModel model,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final res = model.completeResult;
    final schoolLabel = model.selectedSchoolTitle;

    return _editorialCard(
      context,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          const Align(
            alignment: Alignment.centerLeft,
            child: AppStatusBadge(
              label: 'Pending School Admin Approval',
              tone: AppStatusTone.warning,
              icon: Icons.hourglass_top_outlined,
            ),
          ),
          const SizedBox(height: 16),
          Text(
            'Stage 4 of 4 • Request Submitted',
            style: AppTheme.displayTextStyle(theme.textTheme.headlineSmall),
          ),
          const SizedBox(height: 8),
          Text(
            res?.message ??
                'Your registration is now in the school approval queue. Once approved by the Registrar, Principal, or School Admin, you can sign in immediately.',
            style: theme.textTheme.bodyMedium?.copyWith(
              color: scheme.onSurfaceVariant,
            ),
          ),
          const SizedBox(height: 16),
          Container(
            decoration: BoxDecoration(
              color: scheme.surfaceContainerLow,
              borderRadius: BorderRadius.circular(12),
              border: Border.all(color: surfaces.cardBorder),
            ),
            child: ListTile(
              leading: AppRoleAvatar(
                name:
                    res?.requestedRole.displayLabel ??
                    model.selectedRole.displayLabel,
                role: (res?.requestedRole ?? model.selectedRole).themeId,
                radius: 18,
              ),
              title: Text(
                'Request #${res?.registrationId ?? model.stage1Result?.registrationId ?? ""}',
              ),
              subtitle: Text(
                'Role: ${res?.requestedRole.displayLabel ?? model.selectedRole.displayLabel}'
                '${schoolLabel != null ? ' • $schoolLabel' : ''}',
              ),
            ),
          ),
          const SizedBox(height: 20),
          if (widget.onExploreDemo != null) ...[
            AppButton(
              label: 'Explore Sample School while you wait',
              icon: Icons.play_arrow_rounded,
              variant: AppButtonVariant.outlined,
              isBusy: _launchingDemo,
              expand: true,
              onPressed: () async {
                if (_launchingDemo) return;
                setState(() => _launchingDemo = true);
                try {
                  await widget.onExploreDemo!();
                } finally {
                  if (mounted) {
                    setState(() => _launchingDemo = false);
                  }
                }
              },
            ),
            const SizedBox(height: 10),
          ],
          AppButton(
            label: 'Back to Sign In',
            icon: Icons.login,
            expand: true,
            onPressed:
                () => Navigator.of(
                  context,
                ).pushNamedAndRemoveUntil(AppRoutes.signIn, (_) => false),
          ),
        ],
      ),
    );
  }
}

class _StageProgressRow extends StatelessWidget {
  const _StageProgressRow({required this.currentStep});

  final int currentStep;

  static const _labels = <String>[
    '1. Account',
    '2. OTP',
    '3. School & Role',
    '4. Approval',
  ];

  @override
  Widget build(BuildContext context) {
    return Wrap(
      spacing: 8,
      runSpacing: 8,
      children: [
        for (var i = 0; i < _labels.length; i++)
          AppStatusBadge(
            label: _labels[i],
            tone:
                i == currentStep
                    ? AppStatusTone.primary
                    : AppStatusTone.neutral,
            icon: i < currentStep ? Icons.check_circle_outline : null,
          ),
      ],
    );
  }
}
