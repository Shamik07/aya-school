import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:qr_flutter/qr_flutter.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/auth_failure.dart';
import '../../core/auth/session.dart';
import '../../core/config/app_config.dart';
import '../../core/config/server_url_store.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';

/// Shareable School Connect QR + One-Time Device Pairing QR sheet.
abstract final class ConnectQrSheet {
  static Future<void> show(
    BuildContext context, {
    required AuthApi authApi,
    required OpsApi opsApi,
    required String currentServerUrl,
    @visibleForTesting String? webAppOriginOverride,
    @visibleForTesting DateTime Function()? nowProvider,
  }) {
    return AppAdaptiveSheet.show<void>(
      context: context,
      title: 'School Connect QR & Link a Device',
      subtitle:
          'Share your school server link or create a one-time login QR for another device.',
      maxDialogWidth: 580,
      builder:
          (sheetCtx) => _ConnectQrSheetBody(
            authApi: authApi,
            opsApi: opsApi,
            currentServerUrl: currentServerUrl,
            webAppOriginOverride: webAppOriginOverride,
            nowProvider: nowProvider ?? DateTime.now,
          ),
    );
  }
}

class _ConnectQrSheetBody extends StatefulWidget {
  const _ConnectQrSheetBody({
    required this.authApi,
    required this.opsApi,
    required this.currentServerUrl,
    this.webAppOriginOverride,
    required this.nowProvider,
  });

  final AuthApi authApi;
  final OpsApi opsApi;
  final String currentServerUrl;
  final String? webAppOriginOverride;
  final DateTime Function() nowProvider;

  @override
  State<_ConnectQrSheetBody> createState() => _ConnectQrSheetBodyState();
}

class _ConnectQrSheetBodyState extends State<_ConnectQrSheetBody> {
  static const String _tabSchool = 'school';
  static const String _tabPairing = 'pair';

  String _selectedTab = _tabSchool;
  String _purpose = 'self_device';
  String _copiedNotice = '';

  PairingTokenResult? _activePairing;
  int _remainingSeconds = 0;
  int _totalSeconds = 300;
  Timer? _countdownTimer;

  bool _isGenerating = false;
  bool _isRevoking = false;
  String? _pairingError;

  bool _loadingUsers = false;
  bool _usersLoaded = false;
  String? _usersError;
  List<SchoolUserDirectoryItem> _schoolUsers =
      const <SchoolUserDirectoryItem>[];
  final TextEditingController _userSearchCtrl = TextEditingController();
  String _userFilter = '';
  int? _selectedPrimeId;

  @override
  void initState() {
    super.initState();
    _userSearchCtrl.addListener(_onUserSearchChanged);
  }

  void _onUserSearchChanged() {
    final next = _userSearchCtrl.text;
    if (next != _userFilter) {
      setState(() => _userFilter = next);
    }
  }

  Session? get _session => widget.authApi.currentSession;

  bool get _canOnboardUsers {
    final ctx = _session?.activeContext;
    if (ctx == null || ctx.schoolId == null || ctx.schoolId! <= 0) {
      return false;
    }
    return ctx.role == AyaRole.schoolAdmin ||
        ctx.role == AyaRole.principal ||
        ctx.role == AyaRole.mainAdmin;
  }

  String get _normalizedCurrentServerUrl =>
      AppConfig.normalizeBaseUrl(widget.currentServerUrl);

  String _resolveEffectiveServerUrl([String? serverFromResponse]) {
    final candidate = AppConfig.normalizeBaseUrl(serverFromResponse ?? '');
    if (candidate.isNotEmpty) return candidate;
    return _normalizedCurrentServerUrl;
  }

  @override
  void dispose() {
    _userSearchCtrl.removeListener(_onUserSearchChanged);
    _userSearchCtrl.dispose();
    _countdownTimer?.cancel();
    _countdownTimer = null;
    super.dispose();
  }

  void _startCountdown(String expiresAtRaw) {
    _countdownTimer?.cancel();
    _countdownTimer = null;

    final parsed = DateTime.tryParse(expiresAtRaw)?.toUtc();
    final now = widget.nowProvider().toUtc();
    final diffSeconds = parsed == null ? 300 : parsed.difference(now).inSeconds;
    final clamped = diffSeconds < 0 ? 0 : diffSeconds;

    setState(() {
      _remainingSeconds = clamped;
      _totalSeconds = clamped > 0 ? clamped : 300;
    });

    if (clamped <= 0) return;

    _countdownTimer = Timer.periodic(const Duration(seconds: 1), (timer) {
      if (!mounted) {
        timer.cancel();
        return;
      }
      setState(() {
        if (_remainingSeconds <= 1) {
          _remainingSeconds = 0;
          timer.cancel();
        } else {
          _remainingSeconds -= 1;
        }
      });
    });
  }

  Future<void> _loadSchoolUsersIfNeeded() async {
    if (_loadingUsers || _usersLoaded) return;
    final schoolId = _session?.activeContext.schoolId;
    if (schoolId == null || schoolId <= 0) return;

    setState(() {
      _loadingUsers = true;
      _usersError = null;
    });
    try {
      final rawUsers = await widget.opsApi.getSchoolUsers(schoolId);
      if (!mounted) return;
      final role = _session?.activeContext.role;
      final filtered =
          rawUsers.where((u) {
            if (u.userBlocked) return false;
            if (u.role == 'main_admin') return false;
            if (role == AyaRole.principal &&
                (u.role == 'school_admin' || u.role == 'trustee')) {
              return false;
            }
            if (role == AyaRole.schoolAdmin &&
                (u.role == 'school_admin' || u.role == 'trustee')) {
              return false;
            }
            return true;
          }).toList();
      setState(() {
        _schoolUsers = filtered;
        _usersLoaded = true;
        _loadingUsers = false;
        if (_selectedPrimeId != null &&
            !filtered.any((u) => u.primeId == _selectedPrimeId)) {
          _selectedPrimeId = null;
        }
      });
    } catch (error) {
      if (!mounted) return;
      setState(() {
        _loadingUsers = false;
        _usersError = 'Could not load school member directory.';
      });
    }
  }

  Future<void> _createPairingToken() async {
    if (_isGenerating || _isRevoking) return;
    if (_purpose == 'onboarding' && _selectedPrimeId == null) {
      setState(() {
        _pairingError = 'Select a school member to generate an onboarding QR.';
      });
      return;
    }

    setState(() {
      _isGenerating = true;
      _pairingError = null;
      _copiedNotice = '';
    });

    try {
      final result = await widget.authApi.createPairingToken(
        purpose: _purpose,
        targetPrimeId: _purpose == 'onboarding' ? _selectedPrimeId : null,
      );
      if (!mounted) return;
      setState(() {
        _isGenerating = false;
        _activePairing = result;
      });
      _startCountdown(result.expiresAt);
    } catch (error) {
      if (!mounted) return;
      setState(() {
        _isGenerating = false;
        _pairingError = _describePairingError(error);
      });
    }
  }

  Future<void> _revokeActiveToken() async {
    final active = _activePairing;
    if (active == null || _isRevoking || _isGenerating) return;
    setState(() {
      _isRevoking = true;
      _pairingError = null;
    });
    try {
      await widget.authApi.revokePairingToken(pairingId: active.pairingId);
      if (!mounted) return;
      _countdownTimer?.cancel();
      _countdownTimer = null;
      setState(() {
        _isRevoking = false;
        _activePairing = null;
        _remainingSeconds = 0;
        _copiedNotice = 'One-time pairing link revoked.';
      });
    } catch (error) {
      if (!mounted) return;
      setState(() {
        _isRevoking = false;
        _pairingError = _describePairingError(error);
      });
    }
  }

  String _describePairingError(Object error) {
    if (error is AuthFailure) {
      final msg = error.message?.trim();
      if (msg != null && msg.isNotEmpty) return msg;
    }
    return 'Could not complete pairing request. Please try again.';
  }

  Future<void> _copyToClipboard(String value, String confirmationLabel) async {
    await Clipboard.setData(ClipboardData(text: value));
    if (!mounted) return;
    setState(() {
      _copiedNotice = confirmationLabel;
    });
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);

    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        AyaUnderlineTabs(
          horizontalPadding: 0,
          selectedKey: _selectedTab,
          onSelected: (next) {
            setState(() {
              _selectedTab = next;
              _copiedNotice = '';
            });
            if (next == _tabPairing && _purpose == 'onboarding') {
              unawaited(_loadSchoolUsersIfNeeded());
            }
          },
          tabs: const <AyaUnderlineTab>[
            AyaUnderlineTab(key: _tabSchool, label: 'School Connect QR'),
            AyaUnderlineTab(key: _tabPairing, label: 'Link Another Device'),
          ],
        ),
        const SizedBox(height: 16),
        if (_copiedNotice.isNotEmpty) ...[
          DecoratedBox(
            decoration: BoxDecoration(
              color: scheme.secondaryContainer,
              borderRadius: BorderRadius.circular(10),
            ),
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
              child: Row(
                children: [
                  Icon(
                    Icons.check_circle_outline,
                    size: 16,
                    color: scheme.onSecondaryContainer,
                  ),
                  const SizedBox(width: 8),
                  Expanded(
                    child: Text(
                      _copiedNotice,
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: scheme.onSecondaryContainer,
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 12),
        ],
        if (_selectedTab == _tabSchool)
          _buildSchoolConnectTab(
            context,
            theme: theme,
            scheme: scheme,
            surfaces: surfaces,
          )
        else
          _buildPairingTab(
            context,
            theme: theme,
            scheme: scheme,
            surfaces: surfaces,
          ),
      ],
    );
  }

  Widget _buildSchoolConnectTab(
    BuildContext context, {
    required ThemeData theme,
    required ColorScheme scheme,
    required AyaSurfaceTokens surfaces,
  }) {
    final effectiveServer = _resolveEffectiveServerUrl();
    if (effectiveServer.isEmpty) {
      return const AppEmptyState(
        title: 'No server URL configured',
        message:
            'Connect to a school server before generating a School Connect QR.',
        icon: Icons.dns_outlined,
      );
    }

    final connectUrl = buildConnectUrl(
      serverUrl: effectiveServer,
      webAppOrigin: widget.webAppOriginOverride,
    );

    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Center(
          child: DecoratedBox(
            decoration: BoxDecoration(
              color: scheme.surface,
              borderRadius: BorderRadius.circular(16),
              border: Border.all(color: surfaces.cardBorder),
            ),
            child: Padding(
              padding: const EdgeInsets.all(12),
              child: QrImageView(
                data: connectUrl,
                size: 204,
                backgroundColor: scheme.surface,
                eyeStyle: QrEyeStyle(
                  eyeShape: QrEyeShape.square,
                  color: scheme.onSurface,
                ),
                dataModuleStyle: QrDataModuleStyle(
                  dataModuleShape: QrDataModuleShape.square,
                  color: scheme.onSurface,
                ),
                semanticsLabel: 'School Connect QR code for $effectiveServer',
              ),
            ),
          ),
        ),
        const SizedBox(height: 14),
        DecoratedBox(
          decoration: BoxDecoration(
            color: surfaces.canvas,
            borderRadius: BorderRadius.circular(10),
            border: Border.all(color: surfaces.cardBorder),
          ),
          child: Padding(
            padding: const EdgeInsets.all(12),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const AppStatusBadge(
                  label: 'Reusable server link',
                  tone: AppStatusTone.positive,
                  icon: Icons.verified_outlined,
                ),
                const SizedBox(height: 8),
                SelectableText(
                  connectUrl,
                  style: TextStyle(
                    fontFamily: 'monospace',
                    fontSize: theme.textTheme.bodySmall?.fontSize ?? 12,
                    color: scheme.onSurface,
                  ),
                ),
                const SizedBox(height: 8),
                Text(
                  'Safe to print and share. Users still sign in with their own account.',
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: scheme.onSurfaceVariant,
                  ),
                ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 14),
        AppButton(
          label: 'Copy School Connect link',
          icon: Icons.copy_outlined,
          expand: true,
          onPressed:
              () => unawaited(
                _copyToClipboard(connectUrl, 'School Connect link copied.'),
              ),
        ),
      ],
    );
  }

  Widget _buildPairingTab(
    BuildContext context, {
    required ThemeData theme,
    required ColorScheme scheme,
    required AyaSurfaceTokens surfaces,
  }) {
    final active = _activePairing;
    final hasServer = _normalizedCurrentServerUrl.isNotEmpty;
    if (!hasServer && active == null) {
      return const AppEmptyState(
        title: 'No server URL configured',
        message:
            'Connect to an Aya server before creating a one-time login link.',
        icon: Icons.dns_outlined,
      );
    }

    final effectiveServer = _resolveEffectiveServerUrl(active?.serverUrl);
    final pairingUrl =
        active != null
            ? buildConnectUrl(
              serverUrl: effectiveServer,
              pairingToken: active.pairingToken,
              webAppOrigin: widget.webAppOriginOverride,
            )
            : '';

    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        if (_canOnboardUsers) ...[
          SegmentedButton<String>(
            segments: const <ButtonSegment<String>>[
              ButtonSegment<String>(
                value: 'self_device',
                icon: Icon(Icons.devices_outlined),
                label: Text('My own device'),
              ),
              ButtonSegment<String>(
                value: 'onboarding',
                icon: Icon(Icons.person_add_alt_1_outlined),
                label: Text('Onboard member'),
              ),
            ],
            selected: <String>{_purpose},
            onSelectionChanged:
                (_isGenerating || _isRevoking)
                    ? null
                    : (sel) {
                      final nextPurpose = sel.first;
                      setState(() {
                        _purpose = nextPurpose;
                        _pairingError = null;
                        _copiedNotice = '';
                      });
                      if (nextPurpose == 'onboarding') {
                        unawaited(_loadSchoolUsersIfNeeded());
                      }
                    },
          ),
          const SizedBox(height: 12),
        ],
        if (_purpose == 'onboarding' && _canOnboardUsers)
          _buildOnboardingUserPicker(
            context,
            theme: theme,
            scheme: scheme,
            surfaces: surfaces,
          ),
        DecoratedBox(
          decoration: BoxDecoration(
            color: surfaces.canvas,
            borderRadius: BorderRadius.circular(10),
            border: Border.all(color: surfaces.cardBorder),
          ),
          child: Padding(
            padding: const EdgeInsets.all(12),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const AppStatusBadge(
                  label: 'Single-use secret link',
                  tone: AppStatusTone.warning,
                  icon: Icons.warning_amber_rounded,
                ),
                const SizedBox(height: 6),
                Text(
                  'Acts like a temporary password for one sign-in. Never print it or post it in group chats.',
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: scheme.onSurface,
                    fontWeight: FontWeight.w500,
                  ),
                ),
              ],
            ),
          ),
        ),
        if (_pairingError != null) ...[
          const SizedBox(height: 12),
          DecoratedBox(
            decoration: BoxDecoration(
              color: scheme.errorContainer,
              borderRadius: BorderRadius.circular(10),
            ),
            child: Padding(
              padding: const EdgeInsets.all(12),
              child: Text(
                _pairingError!,
                style: theme.textTheme.bodySmall?.copyWith(
                  color: scheme.onErrorContainer,
                  fontWeight: FontWeight.w600,
                ),
              ),
            ),
          ),
        ],
        const SizedBox(height: 14),
        if (active == null)
          AppButton(
            label:
                _isGenerating
                    ? 'Generating one-time QR...'
                    : 'Generate one-time login QR',
            icon: Icons.qr_code_2,
            isBusy: _isGenerating,
            expand: true,
            onPressed: _isGenerating ? null : _createPairingToken,
          )
        else ...[
          Center(
            child: DecoratedBox(
              decoration: BoxDecoration(
                color: scheme.surface,
                borderRadius: BorderRadius.circular(16),
                border: Border.all(color: surfaces.cardBorder),
              ),
              child: Padding(
                padding: const EdgeInsets.all(12),
                child: QrImageView(
                  data: pairingUrl,
                  size: 204,
                  backgroundColor: scheme.surface,
                  eyeStyle: QrEyeStyle(
                    eyeShape: QrEyeShape.square,
                    color: scheme.onSurface,
                  ),
                  dataModuleStyle: QrDataModuleStyle(
                    dataModuleShape: QrDataModuleShape.square,
                    color: scheme.onSurface,
                  ),
                  semanticsLabel: 'One-time login QR code',
                ),
              ),
            ),
          ),
          const SizedBox(height: 12),
          Wrap(
            alignment: WrapAlignment.spaceBetween,
            crossAxisAlignment: WrapCrossAlignment.center,
            spacing: 8,
            runSpacing: 8,
            children: [
              AppCountdownTimerPill(
                remainingSeconds: _remainingSeconds,
                totalSeconds: _totalSeconds,
                urgentThresholdSeconds: 30,
                label: _remainingSeconds > 0 ? 'Expires in' : 'Expired',
                semanticLabel: 'One-time pairing expiry',
              ),
              AppStatusBadge(
                label:
                    active.purpose == 'onboarding'
                        ? 'Member onboarding'
                        : 'My device',
                tone: AppStatusTone.primary,
              ),
            ],
          ),
          const SizedBox(height: 10),
          DecoratedBox(
            decoration: BoxDecoration(
              color: surfaces.canvas,
              borderRadius: BorderRadius.circular(10),
              border: Border.all(color: surfaces.cardBorder),
            ),
            child: Padding(
              padding: const EdgeInsets.all(10),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    'Manual pairing code',
                    style: theme.textTheme.labelSmall?.copyWith(
                      color: scheme.onSurfaceVariant,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                  const SizedBox(height: 4),
                  SelectableText(
                    active.pairingToken,
                    style: TextStyle(
                      fontFamily: 'monospace',
                      fontSize: theme.textTheme.bodySmall?.fontSize ?? 12,
                      color: scheme.onSurface,
                    ),
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 12),
          Row(
            children: [
              Expanded(
                child: AppButton(
                  label: 'Copy link',
                  icon: Icons.copy_outlined,
                  expand: true,
                  onPressed:
                      _remainingSeconds <= 0
                          ? null
                          : () => unawaited(
                            _copyToClipboard(
                              pairingUrl,
                              'One-time pairing link copied. Do not post in group chats.',
                            ),
                          ),
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: AppButton(
                  label: _isRevoking ? 'Revoking...' : 'Revoke',
                  icon: Icons.block_outlined,
                  variant: AppButtonVariant.outlined,
                  isBusy: _isRevoking,
                  expand: true,
                  onPressed: _isRevoking ? null : _revokeActiveToken,
                ),
              ),
            ],
          ),
          const SizedBox(height: 8),
          TextButton.icon(
            onPressed: _isGenerating ? null : _createPairingToken,
            icon: const Icon(Icons.refresh, size: 17),
            label: const Text('Generate new code'),
          ),
        ],
      ],
    );
  }

  Widget _buildOnboardingUserPicker(
    BuildContext context, {
    required ThemeData theme,
    required ColorScheme scheme,
    required AyaSurfaceTokens surfaces,
  }) {
    final query = _userFilter.trim().toLowerCase();
    final visibleUsers =
        _schoolUsers.where((u) {
          if (query.isEmpty) return true;
          return u.fullName.toLowerCase().contains(query) ||
              u.role.toLowerCase().contains(query) ||
              (u.email?.toLowerCase().contains(query) ?? false) ||
              (u.phone?.toLowerCase().contains(query) ?? false);
        }).toList();

    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        AppTextField(
          label: 'Find school member',
          controller: _userSearchCtrl,
          hintText: 'Search by name, role, or email',
          prefixIcon: const Icon(Icons.search_outlined),
        ),
        const SizedBox(height: 10),
        if (_loadingUsers)
          const Padding(
            padding: EdgeInsets.symmetric(vertical: 12),
            child: AppSkeletonList(
              itemCount: 2,
              label: 'Loading school members',
            ),
          )
        else if (_usersError != null)
          Padding(
            padding: const EdgeInsets.only(bottom: 10),
            child: Text(
              _usersError!,
              style: theme.textTheme.bodySmall?.copyWith(color: scheme.error),
            ),
          )
        else if (visibleUsers.isEmpty)
          Padding(
            padding: const EdgeInsets.only(bottom: 10),
            child: Text(
              'No eligible school members matched your search.',
              style: theme.textTheme.bodySmall?.copyWith(
                color: scheme.onSurfaceVariant,
              ),
            ),
          )
        else
          ConstrainedBox(
            constraints: const BoxConstraints(maxHeight: 168),
            child: Material(
              color: surfaces.canvas,
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(10),
                side: BorderSide(color: surfaces.cardBorder),
              ),
              clipBehavior: Clip.antiAlias,
              child: ListView.separated(
                shrinkWrap: true,
                itemCount: visibleUsers.length,
                separatorBuilder:
                    (_, _) => Divider(height: 1, color: surfaces.cardBorder),
                itemBuilder: (context, index) {
                  final item = visibleUsers[index];
                  final selected = item.primeId == _selectedPrimeId;
                  return ListTile(
                    dense: true,
                    selected: selected,
                    leading: AppRoleAvatar(
                      name: item.fullName,
                      roleKey: item.role,
                      subRole: item.subRole,
                      radius: 16,
                    ),
                    title: Text(
                      item.fullName,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                    ),
                    subtitle: Text(
                      '${item.role}${item.email != null && item.email!.isNotEmpty ? ' · ${item.email}' : ''}',
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                    ),
                    trailing:
                        selected
                            ? Icon(
                              Icons.check_circle,
                              size: 18,
                              color: scheme.primary,
                            )
                            : null,
                    onTap:
                        (_isGenerating || _isRevoking)
                            ? null
                            : () => setState(() {
                              _selectedPrimeId = item.primeId;
                              _pairingError = null;
                            }),
                  );
                },
              ),
            ),
          ),
        const SizedBox(height: 12),
      ],
    );
  }
}
