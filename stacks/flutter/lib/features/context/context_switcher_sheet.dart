import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/role_labels.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/ops/ops_api.dart';
import 'context_switcher_view_model.dart';

class ContextSwitcherDialog extends StatelessWidget {
  const ContextSwitcherDialog({
    required this.authApi,
    this.opsApi,
    this.diagnostics = const NoopDiagnostics(),
    this.onSwitched,
    this.onOpenSamplePicker,
    super.key,
  });

  final AuthApi authApi;
  final OpsApi? opsApi;
  final Diagnostics diagnostics;
  final VoidCallback? onSwitched;
  final VoidCallback? onOpenSamplePicker;

  static Future<bool?> show(
    BuildContext context, {
    required AuthApi authApi,
    OpsApi? opsApi,
    Diagnostics diagnostics = const NoopDiagnostics(),
    VoidCallback? onSwitched,
    VoidCallback? onOpenSamplePicker,
  }) {
    final width = MediaQuery.sizeOf(context).width;
    if (width < AppAdaptiveSheet.compactBreakpoint) {
      return showModalBottomSheet<bool>(
        context: context,
        isScrollControlled: true,
        useSafeArea: true,
        builder: (sheetContext) {
          final bottomInset = MediaQuery.viewInsetsOf(sheetContext).bottom;
          return Padding(
            padding: EdgeInsets.only(bottom: bottomInset),
            child: ContextSwitcherDialog(
              authApi: authApi,
              opsApi: opsApi,
              diagnostics: diagnostics,
              onSwitched: onSwitched,
              onOpenSamplePicker: onOpenSamplePicker,
            ),
          );
        },
      );
    }

    return showDialog<bool>(
      context: context,
      builder:
          (dialogContext) => Dialog(
            child: ConstrainedBox(
              constraints: BoxConstraints(
                maxWidth: 540,
                maxHeight: MediaQuery.sizeOf(dialogContext).height * 0.92,
              ),
              child: Padding(
                padding: const EdgeInsets.only(top: 16),
                child: ContextSwitcherDialog(
                  authApi: authApi,
                  opsApi: opsApi,
                  diagnostics: diagnostics,
                  onSwitched: onSwitched,
                  onOpenSamplePicker: onOpenSamplePicker,
                ),
              ),
            ),
          ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<ContextSwitcherViewModel>.reactive(
      viewModelBuilder:
          () => ContextSwitcherViewModel(authApi, diagnostics, opsApi),
      onViewModelReady: (model) => unawaited(model.init()),
      builder: (context, model, _) {
        final theme = Theme.of(context);
        final scheme = theme.colorScheme;
        final surfaces = AppTheme.surfaceOf(context);
        final session = model.session;
        final membership = model.activeMembership;
        if (session == null) {
          return AppAdaptiveSheet(
            title: 'Switch Workspace',
            onClose: () => Navigator.of(context).pop(false),
            actions: [
              AppButton(
                label: 'Close',
                onPressed: () => Navigator.of(context).pop(false),
              ),
            ],
            child: const Text('Your session is no longer active.'),
          );
        }

        final schoolEntries = <({int id, String name})>[
          for (final item in session.memberships)
            (id: item.schoolId, name: item.schoolName),
          for (final fs in model.founderSchools)
            if (!session.memberships.any((m) => m.schoolId == fs.schoolId))
              (id: fs.schoolId, name: fs.title),
        ];

        final subRoles = model.availableSubRoles;

        Future<void> handleSwitch(Future<void> Function() action) async {
          await action();
          if (model.didChange) {
            onSwitched?.call();
          }
        }

        final showSchoolPicker =
            schoolEntries.length > 1 || !session.activeContext.hasSchool;
        final showChildPicker =
            session.linkedChildren.length > 1 &&
            session.activeContext.role == AyaRole.guardian;
        final showRolePicker =
            membership != null && membership.roles.length > 1;
        final showSubRolePicker =
            subRoles.length > 1 &&
            (session.activeContext.role == AyaRole.staff ||
                session.activeContext.role == AyaRole.teacher);

        final dimensions = <String>[
          if (showSchoolPicker) 'School',
          if (showRolePicker || showSubRolePicker) 'Role',
          if (showChildPicker) 'Child',
        ];
        final dynamicTitle = switch (dimensions.length) {
          0 => 'Workspace Context',
          1 => 'Switch ${dimensions.first}',
          2 => 'Switch ${dimensions[0]} & ${dimensions[1]}',
          _ => 'Switch School, Role & Child',
        };

        return AppAdaptiveSheet(
          title: dynamicTitle,
          subtitle: session.activeContext.roleBadgeLabel,
          onClose: () => Navigator.of(context).pop(model.didChange),
          actions: [
            AppButton(
              label: 'Done',
              isBusy: model.isBusy,
              onPressed: () => Navigator.of(context).pop(model.didChange),
            ),
          ],
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              if (!session.activeContext.hasSchool) ...[
                DecoratedBox(
                  decoration: BoxDecoration(
                    color: surfaces.card,
                    borderRadius: BorderRadius.circular(12),
                    border: Border.all(color: surfaces.cardBorder),
                  ),
                  child: Padding(
                    padding: const EdgeInsets.all(12),
                    child: Text(
                      'Choose a school below to activate your workspace.',
                      style: theme.textTheme.bodyMedium?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                  ),
                ),
                const SizedBox(height: 12),
              ],
              if (!showSchoolPicker &&
                  !showChildPicker &&
                  !showRolePicker &&
                  !showSubRolePicker) ...[
                DecoratedBox(
                  decoration: BoxDecoration(
                    color: surfaces.card,
                    borderRadius: BorderRadius.circular(12),
                    border: Border.all(color: surfaces.cardBorder),
                  ),
                  child: Padding(
                    padding: const EdgeInsets.all(14),
                    child: Text(
                      'You are currently signed in to ${membership?.schoolName ?? 'your school'} as ${session.activeContext.roleBadgeLabel}.',
                      style: theme.textTheme.bodyMedium?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                  ),
                ),
              ],
              if (showSchoolPicker && schoolEntries.isNotEmpty) ...[
                Text(
                  model.isFounderAdmin
                      ? 'Founder Cross-School Switcher'
                      : 'School',
                  style: theme.textTheme.labelLarge,
                ),
                const SizedBox(height: 8),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    for (final item in schoolEntries)
                      ChoiceChip(
                        label: Text(item.name),
                        selected: item.id == session.activeContext.schoolId,
                        onSelected:
                            model.isBusy
                                ? null
                                : (_) => unawaited(
                                  handleSwitch(
                                    () => model.selectSchool(item.id),
                                  ),
                                ),
                      ),
                  ],
                ),
              ],
              if (showChildPicker) ...[
                const SizedBox(height: 12),
                Text('Child', style: theme.textTheme.labelLarge),
                const SizedBox(height: 6),
                DecoratedBox(
                  decoration: BoxDecoration(
                    color: surfaces.card,
                    borderRadius: BorderRadius.circular(16),
                    border: Border.all(color: surfaces.cardBorder),
                  ),
                  child: ClipRRect(
                    borderRadius: BorderRadius.circular(16),
                    child: Column(
                      children: [
                        for (var i = 0; i < session.linkedChildren.length; i++)
                          AyaScannableRow(
                            title: session.linkedChildren[i].fullName,
                            subtitle:
                                session.linkedChildren[i].subtitle.isEmpty
                                    ? null
                                    : session.linkedChildren[i].subtitle,
                            selected:
                                session.linkedChildren[i].studentId ==
                                session.activeContext.studentId,
                            unread:
                                session.linkedChildren[i].studentId ==
                                session.activeContext.studentId,
                            showDivider: i < session.linkedChildren.length - 1,
                            leading: AppRoleAvatar(
                              name: session.linkedChildren[i].fullName,
                              role: AyaRoleThemeId.student,
                              radius: 20,
                            ),
                            trailing: Icon(
                              session.linkedChildren[i].studentId ==
                                      session.activeContext.studentId
                                  ? Icons.radio_button_checked
                                  : Icons.radio_button_off,
                              color: scheme.primary,
                            ),
                            onTap:
                                model.isBusy
                                    ? null
                                    : () => unawaited(
                                      handleSwitch(
                                        () => model.selectChild(
                                          session.linkedChildren[i].studentId,
                                        ),
                                      ),
                                    ),
                          ),
                      ],
                    ),
                  ),
                ),
              ],
              if (showRolePicker) ...[
                const SizedBox(height: 12),
                Text('Role', style: theme.textTheme.labelLarge),
                const SizedBox(height: 8),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    for (final role in membership.roles)
                      ChoiceChip(
                        avatar: _RoleRingBadge(
                          role: role.themeId,
                          brightness: theme.brightness,
                        ),
                        label: Text(role.displayLabel),
                        selected: role == session.activeContext.role,
                        onSelected:
                            model.isBusy
                                ? null
                                : (_) => unawaited(
                                  handleSwitch(() => model.selectRole(role)),
                                ),
                      ),
                  ],
                ),
              ],
              if (showSubRolePicker) ...[
                const SizedBox(height: 12),
                Text(
                  session.activeContext.role == AyaRole.staff
                      ? 'Department Scope'
                      : 'Educator Tier',
                  style: theme.textTheme.labelLarge,
                ),
                const SizedBox(height: 8),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    for (final sub in subRoles)
                      ChoiceChip(
                        label: Text(AyaLabels.roleLabel(sub)),
                        selected:
                            sub ==
                            (session.activeContext.subRole ?? '').toLowerCase(),
                        onSelected:
                            model.isBusy
                                ? null
                                : (_) => unawaited(
                                  handleSwitch(() => model.selectSubRole(sub)),
                                ),
                      ),
                  ],
                ),
              ],
              if (onOpenSamplePicker != null) ...[
                const SizedBox(height: 16),
                Divider(height: 1, color: surfaces.cardBorder),
                const SizedBox(height: 12),
                Text('Switch Sample Role', style: theme.textTheme.labelLarge),
                const SizedBox(height: 4),
                Text(
                  'Jump directly to another sample account without signing out.',
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: scheme.onSurfaceVariant,
                  ),
                ),
                const SizedBox(height: 8),
                OutlinedButton.icon(
                  onPressed: () {
                    Navigator.of(context).pop(model.didChange);
                    onOpenSamplePicker!.call();
                  },
                  icon: const Icon(Icons.switch_account_outlined, size: 18),
                  label: const Text('Browse All Sample Accounts'),
                ),
              ],
              if (model.errorMessage != null) ...[
                const SizedBox(height: 8),
                Text(
                  model.errorMessage!,
                  style: theme.textTheme.bodyMedium?.copyWith(
                    color: scheme.error,
                  ),
                ),
              ],
            ],
          ),
        );
      },
    );
  }
}

class _RoleRingBadge extends StatelessWidget {
  const _RoleRingBadge({required this.role, required this.brightness});

  final AyaRoleThemeId role;
  final Brightness brightness;

  @override
  Widget build(BuildContext context) {
    final tokens = role.ringGroup.tokensFor(brightness);
    return Container(
      width: 20,
      height: 20,
      decoration: BoxDecoration(
        shape: BoxShape.circle,
        color: tokens.fill,
        border: Border.all(
          color: tokens.ring,
          width: tokens.strokeWidth > 2.0 ? 2.0 : tokens.strokeWidth,
        ),
      ),
      child: Center(child: Icon(role.roleIcon, size: 12, color: tokens.ink)),
    );
  }
}
