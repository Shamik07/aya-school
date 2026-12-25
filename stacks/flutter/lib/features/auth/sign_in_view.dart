import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../app/demo_account.dart';
import '../../app/routes.dart';
import '../../core/auth/auth_api.dart';
import '../../core/auth/mock_auth_api.dart';
import '../../core/config/app_config.dart';
import '../../core/config/server_probe.dart';
import '../../core/diagnostics/diagnostics.dart';
import 'server_connect_sheet.dart';
import 'sign_in_compact_view.dart';
import 'sign_in_view_model.dart';
import 'sign_in_wide_view.dart';

class SignInView extends StatelessWidget {
  const SignInView({
    super.key,
    required this.authApi,
    this.demoAccounts,
    this.isDemoShowcase = false,
    this.currentServerUrl = '',
    this.hasServerOverride = false,
    this.allowInsecureLan = false,
    this.serverProbe,
    this.onChangeServerUrl,
    this.onScanQr,
    this.initialError,
    this.diagnostics = const NoopDiagnostics(),
  });

  final AuthApi authApi;
  final List<DemoAccount>? demoAccounts;
  final bool isDemoShowcase;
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
  final String? initialError;
  final Diagnostics diagnostics;

  @override
  Widget build(BuildContext context) =>
      ViewModelBuilder<SignInViewModel>.reactive(
        viewModelBuilder: () => SignInViewModel(authApi, diagnostics),
        onViewModelReady: (model) {
          final err = initialError?.trim();
          if (err != null && err.isNotEmpty) {
            model.errorMessage = err;
          }
        },
        builder:
            (context, model, _) => _SignInContent(
              model: model,
              demoAccounts: demoAccounts,
              isDemoShowcase: isDemoShowcase,
              currentServerUrl: currentServerUrl,
              hasServerOverride: hasServerOverride,
              allowInsecureLan: allowInsecureLan,
              serverProbe: serverProbe,
              onChangeServerUrl: onChangeServerUrl,
              onScanQr: onScanQr,
              initialError: initialError,
            ),
      );
}

class _SignInContent extends StatefulWidget {
  const _SignInContent({
    required this.model,
    required this.demoAccounts,
    required this.isDemoShowcase,
    required this.currentServerUrl,
    required this.hasServerOverride,
    required this.allowInsecureLan,
    required this.serverProbe,
    required this.onChangeServerUrl,
    required this.onScanQr,
    required this.initialError,
  });

  final SignInViewModel model;
  final List<DemoAccount>? demoAccounts;
  final bool isDemoShowcase;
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
  final String? initialError;

  @override
  State<_SignInContent> createState() => _SignInContentState();
}

class _SignInContentState extends State<_SignInContent> {
  final _formKey = GlobalKey<FormState>();
  late final _identifier = TextEditingController(
    text:
        widget.isDemoShowcase
            ? ''
            : (widget.demoAccounts?.firstOrNull?.identifier ?? ''),
  );
  late final _password = TextEditingController(
    text:
        widget.isDemoShowcase
            ? ''
            : (widget.demoAccounts?.firstOrNull?.password ?? ''),
  );
  bool _obscurePassword = true;

  @override
  void didUpdateWidget(covariant _SignInContent oldWidget) {
    super.didUpdateWidget(oldWidget);
    final nextErr = widget.initialError?.trim();
    if (widget.initialError != oldWidget.initialError &&
        nextErr != null &&
        nextErr.isNotEmpty) {
      widget.model.errorMessage = nextErr;
    }
  }

  @override
  void dispose() {
    _identifier.dispose();
    _password.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    if (widget.model.isBusy) return;
    if (!_formKey.currentState!.validate()) return;
    final success = await widget.model.signIn(_identifier.text, _password.text);
    if (success && mounted) {
      unawaited(
        Navigator.of(
          context,
        ).pushNamedAndRemoveUntil(AppRoutes.home, (_) => false),
      );
    }
  }

  Future<void> _launchSamplePreset(DemoAccount preset) async {
    if (widget.model.isBusy) return;
    if (preset.identifier == MockAuthApi.guestIdentifier) {
      await _exploreAsGuest();
      return;
    }
    _identifier.text = preset.identifier;
    _password.text = preset.password;
    final success = await widget.model.signIn(
      preset.identifier,
      preset.password,
    );
    if (success && mounted) {
      unawaited(
        Navigator.of(
          context,
        ).pushNamedAndRemoveUntil(AppRoutes.home, (_) => false),
      );
    }
  }

  Future<void> _exploreAsGuest() async {
    if (widget.model.isBusy) return;
    final ok = await widget.model.exploreAsGuest();
    if (ok && mounted) {
      unawaited(
        Navigator.of(
          context,
        ).pushNamedAndRemoveUntil(AppRoutes.home, (_) => false),
      );
    }
  }

  Future<void> _openLiveDemoPickerSheet(List<DemoAccount> presets) async {
    if (widget.model.isBusy) return;
    final chosen = await AppAdaptiveSheet.show<DemoAccount>(
      context: context,
      title: 'Try a sample account',
      subtitle: 'Pick a school role to explore Aya right away',
      maxDialogWidth: 560,
      builder: (sheetCtx) {
        final theme = Theme.of(sheetCtx);
        final scheme = theme.colorScheme;
        return Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            for (final preset in presets) ...[
              AyaScannableRow(
                leading: Container(
                  width: AyaBreakpoints.mobileLeadingWellSize,
                  height: AyaBreakpoints.mobileLeadingWellSize,
                  decoration: BoxDecoration(
                    color: scheme.primaryContainer,
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Icon(
                    preset.roleIcon,
                    size: 20,
                    color: scheme.onPrimaryContainer,
                  ),
                ),
                title: preset.label,
                subtitle: preset.roleSummary,
                trailing: AppStatusBadge(
                  label: preset.displayRoleLabel,
                  tone: AppStatusTone.primary,
                ),
                onTap: () => Navigator.of(sheetCtx).pop(preset),
              ),
              const Divider(height: 1),
            ],
          ],
        );
      },
    );
    if (chosen != null && mounted) {
      await _launchSamplePreset(chosen);
    }
  }

  Future<void> _openGoogleOidcSheet() async {
    if (widget.model.isBusy) return;
    if (kReleaseMode || widget.isDemoShowcase) return;

    final tokenCtrl = TextEditingController(
      text:
          widget.demoAccounts != null
              ? 'demo-google:${widget.demoAccounts!.first.identifier}'
              : '',
    );
    final submittedToken = await AppAdaptiveSheet.show<String>(
      context: context,
      title: 'Sign in with Google',
      subtitle: 'Verify your school Google Workspace or OIDC identity',
      builder: (sheetCtx) {
        return _SheetControllerScope(
          controllers: [tokenCtrl],
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              AppTextField(
                label: 'Google OIDC ID Token',
                controller: tokenCtrl,
                hintText: 'Paste Google ID token',
                prefixIcon: const Icon(Icons.verified_user_outlined),
              ),
              if (widget.demoAccounts != null &&
                  widget.demoAccounts!.isNotEmpty) ...[
                const SizedBox(height: 12),
                Text(
                  'Quick synthetic Google identity:',
                  style: Theme.of(sheetCtx).textTheme.labelMedium,
                ),
                const SizedBox(height: 8),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    for (final preset in widget.demoAccounts!.take(4))
                      ActionChip(
                        label: Text(preset.label),
                        onPressed: () {
                          tokenCtrl.text = 'demo-google:${preset.identifier}';
                        },
                      ),
                  ],
                ),
              ],
              const SizedBox(height: 16),
              AppButton(
                label: 'Continue with Google',
                icon: Icons.login,
                expand: true,
                onPressed: () {
                  Navigator.of(sheetCtx).pop(tokenCtrl.text.trim());
                },
              ),
            ],
          ),
        );
      },
    );
    if (submittedToken == null || submittedToken.isEmpty || !mounted) return;
    final ok = await widget.model.signInWithOidc(submittedToken);
    if (ok && mounted) {
      unawaited(
        Navigator.of(
          context,
        ).pushNamedAndRemoveUntil(AppRoutes.home, (_) => false),
      );
    }
  }

  Future<void> _openServerUrlSheet() async {
    final onChange = widget.onChangeServerUrl;
    if (onChange == null || widget.model.isBusy) return;
    final selection = await ServerConnectSheet.show(
      context: context,
      currentServerUrl: widget.currentServerUrl,
      hasServerOverride: widget.hasServerOverride,
      allowInsecureLan: widget.allowInsecureLan,
      isSignedIn: false,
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

  @override
  Widget build(BuildContext context) {
    final model = widget.model;
    if (model.isBlockedFailure) {
      final contact = model.blockedSchoolContact;
      final baseMsg =
          model.blockedMessage ??
          'Your school account is currently paused. Contact your school administrator.';
      final fullMsg =
          (contact != null && contact.isNotEmpty)
              ? '$baseMsg\nSchool office: $contact'
              : baseMsg;
      return Scaffold(
        body: SafeArea(
          child: AyaSystemGuardCard(
            kind: AyaSystemGuardKind.blocked,
            title: 'Account Access Paused',
            message: fullMsg,
            primaryLabel: 'Try Another Account',
            onPrimary: model.clearError,
            secondaryLabel: 'Browse as Guest',
            onSecondary: _exploreAsGuest,
          ),
        ),
      );
    }

    final theme = Theme.of(context);
    final surfaces = AppTheme.surfaceOf(context);
    return Scaffold(
      backgroundColor:
          theme.brightness == Brightness.light
              ? AyaEditorialTokens.warmCanvas
              : surfaces.canvas,
      body: SafeArea(
        child: LayoutBuilder(
          builder: (context, constraints) {
            final isWide = constraints.maxWidth >= AyaBreakpoints.authSplitMin;
            final form = _form(context, model, isWide: isWide);
            return Center(
              child: SingleChildScrollView(
                padding:
                    isWide
                        ? const EdgeInsets.symmetric(
                          horizontal: 32,
                          vertical: 20,
                        )
                        : const EdgeInsets.all(16),
                child: ConstrainedBox(
                  constraints: const BoxConstraints(maxWidth: 940),
                  child:
                      isWide
                          ? SignInWideView(form: form)
                          : SignInCompactView(form: form),
                ),
              ),
            );
          },
        ),
      ),
    );
  }

  Widget _form(
    BuildContext context,
    SignInViewModel model, {
    required bool isWide,
  }) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final presets = widget.demoAccounts;

    return Container(
      decoration:
          isWide
              ? BoxDecoration(color: surfaces.card)
              : BoxDecoration(
                color: surfaces.card,
                borderRadius: BorderRadius.circular(14),
                border: Border.all(color: surfaces.cardBorder),
                boxShadow: surfaces.cardShadows,
              ),
      padding: EdgeInsets.symmetric(
        horizontal: isWide ? 40 : 24,
        vertical: isWide ? 40 : 28,
      ),
      child: Form(
        key: _formKey,
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          mainAxisSize: MainAxisSize.min,
          children: [
            if (!isWide) ...[
              const Align(
                alignment: Alignment.centerLeft,
                child: AyaBrandMark(size: 30, showWordmark: false),
              ),
              const SizedBox(height: 16),
            ],
            Text(
              'Sign in to Aya',
              style: theme.textTheme.headlineSmall?.copyWith(
                fontSize: 22,
                fontWeight: FontWeight.w700,
                letterSpacing: -0.4,
              ),
            ),
            const SizedBox(height: 6),
            Text(
              'Use your school email or phone number and password.',
              style: theme.textTheme.bodyMedium?.copyWith(
                color: scheme.onSurfaceVariant,
              ),
            ),
            if (widget.hasServerOverride &&
                widget.currentServerUrl.trim().isNotEmpty) ...[
              const SizedBox(height: 12),
              _ConnectedServerPill(
                serverUrl: widget.currentServerUrl,
                onTap:
                    widget.onChangeServerUrl == null || model.isBusy
                        ? null
                        : () => unawaited(_openServerUrlSheet()),
              ),
            ],
            const SizedBox(height: 16),
            AppTextField(
              label: 'Email or phone',
              controller: _identifier,
              keyboardType: TextInputType.emailAddress,
              textInputAction: TextInputAction.next,
              prefixIcon: const Icon(Icons.person_outline),
              validator:
                  (value) =>
                      value == null || value.trim().isEmpty
                          ? 'Enter your email or phone number.'
                          : null,
            ),
            const SizedBox(height: 12),
            AppTextField(
              label: 'Password',
              controller: _password,
              obscureText: _obscurePassword,
              textInputAction: TextInputAction.done,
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
              onSubmitted: (_) => _submit(),
              validator:
                  (value) =>
                      value == null || value.isEmpty
                          ? 'Enter your password.'
                          : null,
            ),
            const SizedBox(height: 6),
            Align(
              alignment: Alignment.centerRight,
              child: TextButton(
                style: TextButton.styleFrom(
                  minimumSize: const Size(0, 28),
                  padding: const EdgeInsets.symmetric(horizontal: 4),
                  foregroundColor: scheme.primary,
                  textStyle: const TextStyle(
                    fontSize: 12.5,
                    fontWeight: FontWeight.w600,
                  ),
                ),
                onPressed:
                    () => showDialog<void>(
                      context: context,
                      builder:
                          (ctx) => AlertDialog(
                            title: const Text('Reset password'),
                            content: const Text(
                              'Ask your school administrator to send a password reset link or OTP to your registered email or phone number.',
                            ),
                            actions: [
                              TextButton(
                                onPressed: () => Navigator.of(ctx).pop(),
                                child: const Text('Got it'),
                              ),
                            ],
                          ),
                    ),
                child: const Text('Forgot password?'),
              ),
            ),
            if (model.errorMessage != null)
              Padding(
                padding: const EdgeInsets.only(top: 12),
                child: DecoratedBox(
                  decoration: BoxDecoration(
                    color: scheme.errorContainer,
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Padding(
                    padding: const EdgeInsets.all(12),
                    child: Semantics(
                      liveRegion: true,
                      child: Text(
                        model.errorMessage!,
                        style: theme.textTheme.bodyMedium?.copyWith(
                          color: scheme.onErrorContainer,
                        ),
                      ),
                    ),
                  ),
                ),
              ),
            const SizedBox(height: 16),
            AppButton(
              label: 'Sign in',
              isBusy: model.isBusy,
              onPressed: model.isBusy ? null : _submit,
              expand: true,
            ),
            const SizedBox(height: 10),
            if (!kReleaseMode && !widget.isDemoShowcase) ...[
              AppButton(
                label: 'Continue with Google',
                icon: Icons.verified_user_outlined,
                variant: AppButtonVariant.outlined,
                onPressed: model.isBusy ? null : _openGoogleOidcSheet,
                expand: true,
              ),
              const SizedBox(height: 10),
            ],
            Padding(
              padding: const EdgeInsets.symmetric(vertical: 14),
              child: Row(
                children: [
                  Expanded(
                    child: Divider(height: 1, color: surfaces.cardBorder),
                  ),
                  Padding(
                    padding: const EdgeInsets.symmetric(horizontal: 12),
                    child: Text(
                      'or',
                      style: theme.textTheme.labelSmall?.copyWith(
                        color: surfaces.mutedInk,
                      ),
                    ),
                  ),
                  Expanded(
                    child: Divider(height: 1, color: surfaces.cardBorder),
                  ),
                ],
              ),
            ),
            LayoutBuilder(
              builder: (context, btnConstraints) {
                final guestBtn = OutlinedButton.icon(
                  style: OutlinedButton.styleFrom(
                    minimumSize: const Size(0, 42),
                    padding: const EdgeInsets.symmetric(horizontal: 12),
                    side: BorderSide(color: surfaces.cardBorder),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(8),
                    ),
                    foregroundColor: scheme.onSurface,
                  ),
                  onPressed: model.isBusy ? null : _exploreAsGuest,
                  icon: const Icon(Icons.explore_outlined, size: 17),
                  label: const Text(
                    'Browse as Guest',
                    maxLines: 1,
                    softWrap: false,
                    overflow: TextOverflow.ellipsis,
                  ),
                );
                final registerBtn = OutlinedButton.icon(
                  style: OutlinedButton.styleFrom(
                    minimumSize: const Size(0, 42),
                    padding: const EdgeInsets.symmetric(horizontal: 12),
                    side: BorderSide(color: surfaces.cardBorder),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(8),
                    ),
                    foregroundColor: scheme.onSurface,
                  ),
                  onPressed:
                      model.isBusy
                          ? null
                          : () => Navigator.of(
                            context,
                          ).pushNamed(AppRoutes.register),
                  icon: const Icon(Icons.person_add_alt_1_outlined, size: 17),
                  label: const Text(
                    'Register',
                    maxLines: 1,
                    softWrap: false,
                    overflow: TextOverflow.ellipsis,
                  ),
                );
                if (btnConstraints.maxWidth < 340) {
                  return Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      guestBtn,
                      const SizedBox(height: 8),
                      registerBtn,
                    ],
                  );
                }
                return Row(
                  children: [
                    Expanded(flex: 3, child: guestBtn),
                    const SizedBox(width: 10),
                    Expanded(flex: 2, child: registerBtn),
                  ],
                );
              },
            ),
            const SizedBox(height: 18),
            Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                Wrap(
                  alignment: WrapAlignment.center,
                  crossAxisAlignment: WrapCrossAlignment.center,
                  spacing: 8,
                  children: [
                    if (presets != null && presets.isNotEmpty) ...[
                      TextButton(
                        style: TextButton.styleFrom(
                          minimumSize: const Size(0, 32),
                          padding: const EdgeInsets.symmetric(horizontal: 6),
                        ),
                        onPressed:
                            model.isBusy
                                ? null
                                : () => unawaited(
                                  _openLiveDemoPickerSheet(presets),
                                ),
                        child: const Text('Try a sample account'),
                      ),
                      Text('·', style: TextStyle(color: surfaces.mutedInk)),
                    ],
                    TextButton(
                      style: TextButton.styleFrom(
                        minimumSize: const Size(0, 32),
                        padding: const EdgeInsets.symmetric(horizontal: 6),
                        foregroundColor: scheme.onSurfaceVariant,
                      ),
                      onPressed:
                          model.isBusy
                              ? null
                              : () => Navigator.of(
                                context,
                              ).pushNamed(AppRoutes.onboarding),
                      child: const Text('See how Aya works'),
                    ),
                  ],
                ),
                if (widget.onChangeServerUrl != null)
                  TextButton(
                    style: TextButton.styleFrom(
                      minimumSize: const Size(0, 30),
                      padding: const EdgeInsets.symmetric(horizontal: 8),
                      foregroundColor: scheme.onSurfaceVariant,
                    ),
                    onPressed:
                        model.isBusy
                            ? null
                            : () => unawaited(_openServerUrlSheet()),
                    child: const Text('School server'),
                  ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

class _SheetControllerScope extends StatefulWidget {
  const _SheetControllerScope({required this.controllers, required this.child});

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_SheetControllerScope> createState() => _SheetControllerScopeState();
}

class _SheetControllerScopeState extends State<_SheetControllerScope> {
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

class _ConnectedServerPill extends StatelessWidget {
  const _ConnectedServerPill({required this.serverUrl, this.onTap});

  final String serverUrl;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final normalized = AppConfig.normalizeBaseUrl(serverUrl);
    final uri = Uri.tryParse(normalized);
    final isHttps = uri?.scheme == 'https';
    final hasNonDefaultPort =
        uri != null &&
        uri.hasPort &&
        !((uri.scheme == 'https' && uri.port == 443) ||
            (uri.scheme == 'http' && uri.port == 80));
    final hostLabel =
        (uri != null && uri.host.isNotEmpty)
            ? (hasNonDefaultPort ? '${uri.host}:${uri.port}' : uri.host)
            : normalized;

    return Align(
      alignment: Alignment.centerLeft,
      child: Material(
        color: surfaces.canvas,
        borderRadius: BorderRadius.circular(999),
        child: InkWell(
          borderRadius: BorderRadius.circular(999),
          onTap: onTap,
          child: Container(
            padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(999),
              border: Border.all(color: surfaces.cardBorder),
            ),
            child: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                Icon(
                  isHttps ? Icons.lock_outline : Icons.lan_outlined,
                  size: 14,
                  color: scheme.primary,
                ),
                const SizedBox(width: 6),
                Flexible(
                  child: Text(
                    hostLabel,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: TextStyle(
                      fontFamily: 'monospace',
                      fontSize: theme.textTheme.labelSmall?.fontSize ?? 11,
                      height: theme.textTheme.labelSmall?.height,
                      color: scheme.onSurface,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                ),
                if (onTap != null) ...[
                  const SizedBox(width: 6),
                  Icon(
                    Icons.swap_horiz,
                    size: 14,
                    color: scheme.onSurfaceVariant,
                  ),
                ],
              ],
            ),
          ),
        ),
      ),
    );
  }
}
