import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../app/routes.dart';
import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/ops/ops_api.dart';
import 'registration_flow_view_model.dart';

/// 4-Stage Self-Registration Screen (`S1.3`, `OtpUserApprovalActivity` parity).
class RegistrationFlowView extends StatefulWidget {
  const RegistrationFlowView({
    required this.authApi,
    required this.opsApi,
    this.initialSchoolId,
    this.diagnostics = const NoopDiagnostics(),
    super.key,
  });

  final AuthApi authApi;
  final OpsApi opsApi;
  final int? initialSchoolId;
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
  bool _obscurePassword = true;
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
    super.dispose();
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
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Form(
          key: _stage1FormKey,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Text(
                'Stage 1 of 4 • Account Details',
                style: Theme.of(context).textTheme.titleLarge,
              ),
              const SizedBox(height: 6),
              Text(
                'Create your Aya identity. We will send a 6-digit verification code to confirm ownership.',
                style: Theme.of(context).textTheme.bodyMedium,
              ),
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
                      () =>
                          setState(() => _obscurePassword = !_obscurePassword),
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
      ),
    );
  }

  Widget _buildStage2OtpVerify(
    BuildContext context,
    RegistrationFlowViewModel model,
  ) {
    final s1 = model.stage1Result;
    final hint = s1?.syntheticOtpHint;

    return Card(
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Form(
          key: _stage2FormKey,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Text(
                'Stage 2 of 4 • Verify 6-Digit OTP',
                style: Theme.of(context).textTheme.titleLarge,
              ),
              const SizedBox(height: 6),
              Text(
                'Verify your phone or email — enter the 6-digit code sent to ${s1?.maskedDestination ?? "your contact"}.',
                style: Theme.of(context).textTheme.bodyMedium,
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
      ),
    );
  }

  Widget _buildStage3SchoolAndRole(
    BuildContext context,
    RegistrationFlowViewModel model,
  ) {
    final theme = Theme.of(context);
    final schools = model.availableSchools;

    return Card(
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Text(
              'Stage 3 of 4 • Select School & Role',
              style: theme.textTheme.titleLarge,
            ),
            const SizedBox(height: 6),
            Text(
              'Choose your campus and role. The school office will verify and activate your membership.',
              style: theme.textTheme.bodyMedium,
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
            else
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  for (final school in schools)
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
            const SizedBox(height: 20),
            Text('Choose your role', style: theme.textTheme.labelLarge),
            const SizedBox(height: 8),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                for (final role
                    in RegistrationFlowViewModel.selfRegistrableRoles)
                  ChoiceChip(
                    avatar: Icon(role.themeId.roleIcon, size: 16),
                    label: Text(role.displayLabel),
                    selected: model.selectedRole == role,
                    onSelected: (_) => model.setSelectedRole(role),
                  ),
              ],
            ),
            if (model.selectedRole == AyaRole.staff) ...[
              const SizedBox(height: 16),
              Text('Staff Department', style: theme.textTheme.labelLarge),
              const SizedBox(height: 8),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  for (final entry in const [
                    ('staff_type_a', 'Registrar'),
                    ('staff_type_b', 'HR'),
                    ('staff_type_c', 'Accounts'),
                    ('staff_type_d', 'Transport'),
                  ])
                    ChoiceChip(
                      label: Text(entry.$2),
                      selected: model.selectedSubRole == entry.$1,
                      onSelected: (_) => model.setSelectedSubRole(entry.$1),
                    ),
                ],
              ),
            ],
            if (model.selectedRole == AyaRole.teacher) ...[
              const SizedBox(height: 16),
              Text('Teacher Tier', style: theme.textTheme.labelLarge),
              const SizedBox(height: 8),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  for (final entry in const [
                    ('teacher_type_a', 'Class Teacher'),
                    ('teacher_type_b', 'Subject Teacher'),
                  ])
                    ChoiceChip(
                      label: Text(entry.$2),
                      selected: model.selectedSubRole == entry.$1,
                      onSelected: (_) => model.setSelectedSubRole(entry.$1),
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
      ),
    );
  }

  Widget _buildStage4PendingApproval(
    BuildContext context,
    RegistrationFlowViewModel model,
  ) {
    final theme = Theme.of(context);
    final res = model.completeResult;
    final schoolLabel = model.selectedSchoolTitle;

    return Card(
      child: Padding(
        padding: const EdgeInsets.all(24),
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
              style: theme.textTheme.headlineSmall,
            ),
            const SizedBox(height: 8),
            Text(
              res?.message ??
                  'Your registration is now in the school approval queue. Once approved by the Registrar, Principal, or School Admin, you can sign in immediately.',
              style: theme.textTheme.bodyMedium,
            ),
            const SizedBox(height: 16),
            Card(
              child: ListTile(
                leading: const Icon(Icons.assignment_turned_in_outlined),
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
