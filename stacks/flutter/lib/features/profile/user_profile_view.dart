import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/profile/profile_api.dart';
import '../../core/profile/profile_models.dart';
import 'profile_view_model.dart';

/// Arguments passed to `AppRoutes.userProfile` (`/users/profile`).
final class UserProfileRouteArgs {
  const UserProfileRouteArgs({required this.schoolId, required this.primeId});

  final int schoolId;
  final int primeId;
}

/// School member profile screen (`DESIGN.md` §3.5, `/users/profile`).
///
/// Uses solid `surfaceContainerLow` cards (`1px` border), explicit text CTAs
/// (`Message`, `Connect`, `Block` — zero floating FABs), and enforces the
/// minor-student privacy guard hiding email, phone, `Connect`, and `Message`.
class UserProfileView extends StatelessWidget {
  const UserProfileView({
    required this.authApi,
    required this.profileApi,
    this.schoolId,
    this.primeId,
    this.apiBaseUrl = '',
    this.diagnostics = const NoopDiagnostics(),
    super.key,
  });

  final AuthApi authApi;
  final ProfileApi profileApi;
  final int? schoolId;
  final int? primeId;
  final String apiBaseUrl;
  final Diagnostics diagnostics;

  @override
  Widget build(BuildContext context) {
    final resolvedSchoolId =
        schoolId ?? authApi.currentSession?.activeContext.schoolId ?? 0;
    final resolvedPrimeId =
        primeId ?? authApi.currentSession?.activeContext.primeId ?? 0;

    if (resolvedSchoolId <= 0 || resolvedPrimeId <= 0) {
      return AppPageScaffold(
        maxWidth: 720,
        appBar: AppBar(title: const Text('Member Profile')),
        title: 'Member Profile',
        body: const AppEmptyState(
          title: 'No member selected',
          message:
              'Choose a member from your school directory to view details.',
          icon: Icons.person_search_outlined,
        ),
      );
    }

    return ViewModelBuilder<UserProfileViewModel>.reactive(
      viewModelBuilder:
          () => UserProfileViewModel(
            profileApi,
            diagnostics,
            schoolId: resolvedSchoolId,
            primeId: resolvedPrimeId,
          ),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        final detail = model.detail;
        return AppPageScaffold(
          maxWidth: 720,
          appBar: AppBar(title: Text(detail?.fullName ?? 'Member Profile')),
          title: detail?.fullName ?? 'Member Profile',
          subtitle: detail?.schoolName,
          onRefresh: model.load,
          body:
              model.errorMessage != null && detail == null
                  ? AppErrorState(
                    title: 'Profile unavailable',
                    message: model.errorMessage!,
                    onRetry: model.load,
                  )
                  : model.isBusy && !model.hasLoaded
                  ? const AppSkeletonList(label: 'Loading member profile')
                  : detail == null
                  ? const AppEmptyState(
                    title: 'Profile not found',
                    message: 'This member profile could not be found.',
                    icon: Icons.person_off_outlined,
                  )
                  : _UserProfileCard(
                    detail: detail,
                    model: model,
                    apiBaseUrl: apiBaseUrl,
                  ),
        );
      },
    );
  }
}

class _UserProfileCard extends StatelessWidget {
  const _UserProfileCard({
    required this.detail,
    required this.model,
    required this.apiBaseUrl,
  });

  final UserProfileDetail detail;
  final UserProfileViewModel model;
  final String apiBaseUrl;

  String? _resolveImageUrl(String? rawUrl) {
    if (rawUrl == null || rawUrl.trim().isEmpty) return null;
    final clean = rawUrl.trim();
    if (clean.startsWith('http://') || clean.startsWith('https://')) {
      return clean;
    }
    if (apiBaseUrl.isNotEmpty && clean.startsWith('/')) {
      return '$apiBaseUrl$clean';
    }
    return null;
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final avatarUrl = _resolveImageUrl(detail.avatarUrl);
    final roleTheme = detail.roleThemeId;

    return Container(
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: surfaces.cardBorder),
        boxShadow: surfaces.cardShadows,
      ),
      padding: const EdgeInsets.all(24),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Row(
            children: [
              AppRoleAvatar(
                name: detail.fullName,
                role: roleTheme,
                imageUrl: avatarUrl,
                radius: 32,
              ),
              const SizedBox(width: 16),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(detail.fullName, style: theme.textTheme.headlineSmall),
                    const SizedBox(height: 6),
                    Wrap(
                      spacing: 8,
                      runSpacing: 6,
                      children: [
                        AppRoleChip(role: roleTheme),
                        if (detail.userBlocked || model.isBlockedLocally)
                          const AppStatusBadge(
                            label: 'Blocked',
                            tone: AppStatusTone.error,
                          ),
                      ],
                    ),
                  ],
                ),
              ),
            ],
          ),
          if (detail.bio != null && detail.bio!.isNotEmpty) ...[
            const SizedBox(height: 16),
            Text(
              detail.bio!,
              style: theme.textTheme.bodyMedium?.copyWith(
                color: scheme.onSurfaceVariant,
              ),
            ),
          ],
          const Divider(height: 32),
          if (detail.isMinorProtected) ...[
            Container(
              padding: const EdgeInsets.all(12),
              decoration: BoxDecoration(
                color: scheme.surfaceContainer,
                borderRadius: BorderRadius.circular(12),
                border: Border.all(color: surfaces.cardBorder),
              ),
              child: Row(
                children: [
                  Icon(
                    Icons.verified_user_outlined,
                    size: 18,
                    color: scheme.onSurfaceVariant,
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: Text(
                      'Student contact details and direct chat are protected.',
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ] else ...[
            if (detail.email != null) ...[
              Row(
                children: [
                  Icon(
                    Icons.email_outlined,
                    size: 18,
                    color: scheme.onSurfaceVariant,
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: Text(
                      detail.email!,
                      style: theme.textTheme.bodyMedium,
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 10),
            ],
            if (detail.phone != null) ...[
              Row(
                children: [
                  Icon(
                    Icons.phone_outlined,
                    size: 18,
                    color: scheme.onSurfaceVariant,
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: Text(
                      detail.phone!,
                      style: theme.textTheme.bodyMedium,
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 10),
            ],
          ],
          if (!detail.isMinorProtected &&
              (detail.canMessage || detail.canConnect || detail.canBlock)) ...[
            const SizedBox(height: 16),
            Wrap(
              spacing: 10,
              runSpacing: 8,
              children: [
                if (detail.canMessage)
                  AppButton(
                    label: 'Message',
                    icon: Icons.chat_bubble_outline,
                    onPressed: () {
                      ScaffoldMessenger.of(context).showSnackBar(
                        SnackBar(
                          content: Text(
                            'Direct chat ready for ${detail.fullName}.',
                          ),
                        ),
                      );
                    },
                  ),
                if (detail.canConnect)
                  OutlinedButton.icon(
                    onPressed: model.toggleConnect,
                    icon: Icon(
                      model.isConnected
                          ? Icons.check_circle_outline
                          : Icons.person_add_alt_1_outlined,
                      size: 18,
                    ),
                    label: Text(model.isConnected ? 'Connected' : 'Connect'),
                  ),
                if (detail.canBlock)
                  TextButton.icon(
                    onPressed: model.toggleBlock,
                    icon: const Icon(Icons.block_outlined, size: 18),
                    label: Text(model.isBlockedLocally ? 'Unblock' : 'Block'),
                  ),
              ],
            ),
          ] else if (detail.canBlock && !detail.isMinorProtected) ...[
            const SizedBox(height: 16),
            Align(
              alignment: Alignment.centerLeft,
              child: TextButton.icon(
                onPressed: model.toggleBlock,
                icon: const Icon(Icons.block_outlined, size: 18),
                label: Text(model.isBlockedLocally ? 'Unblock' : 'Block'),
              ),
            ),
          ],
        ],
      ),
    );
  }
}
