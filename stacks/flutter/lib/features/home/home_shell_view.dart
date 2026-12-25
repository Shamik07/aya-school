import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:stacked/stacked.dart';

import '../../app/demo_account.dart';
import '../../app/routes.dart';
import '../../core/auth/auth_api.dart';
import '../../core/auth/http_auth_api.dart';
import '../../core/auth/mock_auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/config/server_probe.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/finance/finance_payroll_api.dart';
import '../../core/learning/learning_engine_api.dart';
import '../../core/masters/masters_api.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';
import '../../core/school/school_api.dart';
import '../attendance/attendance_view.dart';
import '../context/context_switcher_sheet.dart';
import '../dashboard/dashboard_view.dart';
import '../dms/dms_view.dart';
import '../kids/junior_kids_home_view.dart';
import '../learning/learning_hub_view.dart';
import '../notices/notices_view.dart';
import '../school_ops/school_ops_view.dart';
import '../settings/settings_view.dart';
import '../timetable/timetable_view.dart';
import 'guest_explorer_view.dart';
import 'home_shell_view_model.dart';
import 'role_nav_config.dart';
import 'workspace_hub_view.dart';

class HomeShellView extends StatelessWidget {
  const HomeShellView({
    required this.authApi,
    required this.schoolApi,
    required this.opsApi,
    required this.dmsApi,
    this.learningEngineApi,
    this.financePayrollApi,
    this.mastersApi,
    required this.filePicker,
    required this.fileDownloader,
    this.themeModeNotifier,
    this.currentServerUrl = '',
    this.hasServerOverride = false,
    this.allowInsecureLan = false,
    this.serverProbe,
    this.onChangeServerUrl,
    this.onScanQr,
    this.onOpenConnectQr,
    this.isDemoShowcase = false,
    this.diagnostics = const NoopDiagnostics(),
    super.key,
  });

  final AuthApi authApi;
  final SchoolApi schoolApi;
  final OpsApi opsApi;
  final DmsApi dmsApi;
  final LearningEngineApi? learningEngineApi;
  final FinancePayrollApi? financePayrollApi;
  final MastersApi? mastersApi;
  final FilePickerAdapter filePicker;
  final FileDownloadAdapter fileDownloader;
  final ValueNotifier<ThemeMode>? themeModeNotifier;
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
  final Future<void> Function(BuildContext context)? onOpenConnectQr;
  final bool isDemoShowcase;
  final Diagnostics diagnostics;

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<HomeShellViewModel>.reactive(
      key: ValueKey<AuthApi>(authApi),
      viewModelBuilder: () => HomeShellViewModel(authApi, diagnostics),
      builder: (context, model, _) {
        final session = model.session;
        final active = session?.activeContext;

        if (session?.isUserBlocked == true) {
          if (active != null && active.isJuniorKids) {
            return JuniorKidsHomeView(
              authApi: authApi,
              opsApi: opsApi,
              diagnostics: diagnostics,
              onContextChanged: model.markContextUpdated,
              isBlocked: true,
            );
          }
          final reason = session?.resolvedBlockedMessage?.trim();
          final contact = session?.resolvedSchoolContact?.trim();
          final blockedMessage = [
            if (reason != null && reason.isNotEmpty)
              reason
            else
              'Your access to this school account is currently paused. Contact your school admin or switch to another account.',
            if (contact != null && contact.isNotEmpty)
              'School contact: $contact',
          ].join('\n\n');
          return Scaffold(
            body: AyaSystemGuardCard(
              kind: AyaSystemGuardKind.blocked,
              title: 'Account Temporarily Blocked',
              message: blockedMessage,
              primaryLabel: 'Switch Account',
              onPrimary: () => unawaited(_openContextSwitcher(context, model)),
              secondaryLabel: 'Sign Out',
              onSecondary: () => unawaited(_signOut(context, model)),
            ),
          );
        }

        // Fail-closed guard for unknown / unrecognized roles.
        if (active != null && !active.role.isKnown) {
          return Scaffold(
            body: AyaSystemGuardCard(
              kind: AyaSystemGuardKind.unrecognizedRole,
              title: 'Unrecognized Account Role',
              message:
                  'This account role is not supported yet. Switch to another school workspace or sign out safely.',
              primaryLabel: 'Switch Account',
              onPrimary: () => unawaited(_openContextSwitcher(context, model)),
              secondaryLabel: 'Sign Out',
              onSecondary: () => unawaited(_signOut(context, model)),
            ),
          );
        }

        // S1.1 / S1.2: Automatically render Visual OS for Junior Kids.
        if (active != null && active.isJuniorKids) {
          final isDemoUser =
              isDemoShowcase ||
              (session?.user.email.toLowerCase().endsWith(
                    '@aya.example.test',
                  ) ??
                  false);
          return JuniorKidsHomeView(
            authApi: authApi,
            opsApi: opsApi,
            diagnostics: diagnostics,
            onContextChanged: model.markContextUpdated,
            onOpenDemoPicker:
                isDemoUser
                    ? () => unawaited(_openInAppSamplePicker(context, model))
                    : null,
          );
        }

        // S1.1 / S1.3: Automatically render Guest School Explorer for Guest role.
        if (active != null && active.role == AyaRole.guest) {
          return GuestExplorerView(
            authApi: authApi,
            opsApi: opsApi,
            diagnostics: diagnostics,
          );
        }

        final hasSchool =
            active != null && active.schoolId != null && active.schoolId! > 0;
        final contextKey =
            '${active?.schoolId}_${active?.role.wireValue}_${active?.subRole}_${active?.studentId}_${model.contextRevision}';

        return LayoutBuilder(
          builder: (context, constraints) {
            final tier = AyaBreakpoints.tierFor(constraints.maxWidth);
            final isCompact = tier == AyaViewportTier.compact;
            final isExpanded = tier == AyaViewportTier.expanded;
            final navItems =
                active != null
                    ? RoleNavConfig.sidebarItemsFor(active)
                    : const <RoleNavItem>[];
            final compactItems =
                active != null
                    ? RoleNavConfig.compactBarItemsFor(active)
                    : const <RoleNavItem>[];
            final allowedTabIndices = navItems.map((e) => e.tabIndex).toSet();
            final effectiveTab =
                allowedTabIndices.contains(model.selectedTabIndex)
                    ? model.selectedTabIndex
                    : ShellTab.overview;
            final selectedCompactIdx = compactItems.indexWhere(
              (item) => item.tabIndex == effectiveTab,
            );
            final safeCompactIdx =
                selectedCompactIdx >= 0
                    ? selectedCompactIdx
                    : (compactItems.length - 1).clamp(0, 4);
            final selectedRailIdx = navItems.indexWhere(
              (item) => item.tabIndex == effectiveTab,
            );
            final safeRailIdx = selectedRailIdx >= 0 ? selectedRailIdx : 0;

            final Widget tabContent =
                !hasSchool
                    ? _SelectSchoolPrompt(
                      schoolCount: session?.memberships.length ?? 0,
                      memberships:
                          session?.memberships ?? const <SchoolMembership>[],
                      isFounder: active?.role == AyaRole.mainAdmin,
                      isBusy: model.isBusy,
                      onQuickSelectSchool:
                          (membership) => unawaited(
                            _quickSelectMembership(context, model, membership),
                          ),
                      onSelectSchool:
                          () =>
                              active?.role == AyaRole.mainAdmin
                                  ? _openFounderConsole(context, model)
                                  : _openContextSwitcher(context, model),
                    )
                    : KeyedSubtree(
                      key: ValueKey(contextKey),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        children: [
                          if (active.role == AyaRole.exStudent)
                            _AlumniBanner(
                              onOpenVault:
                                  () => model.selectTab(ShellTab.documents),
                              onOpenNotices:
                                  () => model.selectTab(ShellTab.notices),
                            ),
                          Expanded(
                            child: _buildTabContent(
                              effectiveTab,
                              model,
                              active,
                            ),
                          ),
                        ],
                      ),
                    );

            final activeItemLabel =
                navItems
                    .where((e) => e.tabIndex == effectiveTab)
                    .map((e) => e.label)
                    .firstOrNull ??
                'Overview';

            final scaffold = Scaffold(
              appBar:
                  isExpanded && hasSchool
                      ? null
                      : _buildTopBar(
                        context,
                        model: model,
                        session: session,
                        active: active,
                        hasSchool: hasSchool,
                        isCompact: isCompact,
                        isExpanded: isExpanded,
                        activeItemLabel: activeItemLabel,
                      ),
              body:
                  !isCompact && hasSchool
                      ? Row(
                        children: [
                          if (isExpanded)
                            AyaDesktopSidebar(
                              items: RoleNavConfig.toAyaSidebarItems(navItems),
                              selectedId: navItems[safeRailIdx].id,
                              collapsed: model.sidebarCollapsed,
                              onToggleCollapse: model.toggleSidebarCollapsed,
                              onSelect: (id) {
                                final match = navItems.firstWhere(
                                  (item) => item.id == id,
                                  orElse: () => navItems.first,
                                );
                                model.selectTab(match.tabIndex);
                              },
                              header: _SidebarContextHeader(
                                schoolName: session?.activeSchoolName ?? 'Aya',
                                roleLabel: active.roleBadgeLabel,
                                childPillLabel:
                                    (active.role == AyaRole.guardian &&
                                            session != null &&
                                            session.linkedChildren.isNotEmpty)
                                        ? (session.activeStudentName ??
                                            session
                                                .linkedChildren
                                                .first
                                                .fullName)
                                        : null,
                                staffDepartment:
                                    active.role == AyaRole.staff
                                        ? active.staffDepartment
                                        : null,
                                onTap:
                                    () => _openContextSwitcher(context, model),
                              ),
                              collapsedHeader: Tooltip(
                                message: 'Switch school or role',
                                child: InkWell(
                                  borderRadius: BorderRadius.circular(8),
                                  onTap:
                                      () =>
                                          _openContextSwitcher(context, model),
                                  child: const Padding(
                                    padding: EdgeInsets.all(6),
                                    child: AyaBrandMark(size: 28),
                                  ),
                                ),
                              ),
                              searchLauncher: _SidebarSearchLauncher(
                                onTap:
                                    () => _openCommandPalette(
                                      context,
                                      model,
                                      navItems,
                                    ),
                              ),
                              collapsedSearchLauncher: IconButton(
                                tooltip: 'Search or jump (⌘K)',
                                onPressed:
                                    () => _openCommandPalette(
                                      context,
                                      model,
                                      navItems,
                                    ),
                                icon: const Icon(Icons.search, size: 18),
                              ),
                              footer: _SidebarUserFooter(
                                userName: session?.user.name ?? 'Aya User',
                                role: active.roleThemeId,
                                roleLabel: active.roleBadgeLabel,
                                onOpenAccount:
                                    () => _openAccountSheet(
                                      context,
                                      model,
                                      session,
                                      active,
                                    ),
                                onSwitch:
                                    () => _openContextSwitcher(context, model),
                                onSignOut: () => _signOut(context, model),
                              ),
                              collapsedFooter: Tooltip(
                                message: 'Account & sign out',
                                child: InkWell(
                                  borderRadius: BorderRadius.circular(999),
                                  onTap:
                                      () => _openAccountSheet(
                                        context,
                                        model,
                                        session,
                                        active,
                                      ),
                                  child: AppRoleAvatar(
                                    name: session?.user.name ?? 'Aya User',
                                    role: active.roleThemeId,
                                    radius: 15,
                                  ),
                                ),
                              ),
                            )
                          else
                            _buildCompactWebRail(
                              context,
                              model: model,
                              navItems: navItems,
                              selectedIndex: safeRailIdx,
                            ),
                          Expanded(child: RepaintBoundary(child: tabContent)),
                        ],
                      )
                      : Column(
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        children: [
                          if (isCompact && hasSchool)
                            _CompactRoleBanner(active: active),
                          Expanded(child: RepaintBoundary(child: tabContent)),
                        ],
                      ),
              bottomNavigationBar:
                  !isCompact || !hasSchool || compactItems.isEmpty
                      ? null
                      : DecoratedBox(
                        decoration: BoxDecoration(
                          border: Border(
                            top: BorderSide(
                              color: AppTheme.surfaceOf(context).cardBorder,
                            ),
                          ),
                        ),
                        child: NavigationBarTheme(
                          data: Theme.of(context).navigationBarTheme.copyWith(
                            labelPadding: const EdgeInsets.symmetric(
                              horizontal: 2,
                            ),
                            labelTextStyle: WidgetStateProperty.resolveWith((
                              states,
                            ) {
                              final base = Theme.of(context)
                                  .navigationBarTheme
                                  .labelTextStyle
                                  ?.resolve(states);
                              return (base ??
                                      Theme.of(context).textTheme.labelSmall)
                                  ?.copyWith(fontSize: 11, height: 14 / 11);
                            }),
                          ),
                          child: DefaultTextStyle.merge(
                            maxLines: 1,
                            softWrap: false,
                            overflow: TextOverflow.clip,
                            child: NavigationBar(
                              selectedIndex: safeCompactIdx,
                              onDestinationSelected:
                                  (i) =>
                                      model.selectTab(compactItems[i].tabIndex),
                              labelBehavior:
                                  NavigationDestinationLabelBehavior.alwaysShow,
                              destinations: [
                                for (final item in compactItems)
                                  NavigationDestination(
                                    icon: Icon(item.icon),
                                    selectedIcon: Icon(item.selectedIcon),
                                    label: item.label,
                                  ),
                              ],
                            ),
                          ),
                        ),
                      ),
            );

            final showStoryPill =
                isDemoShowcase && (session?.isSamplePersona ?? false);
            return CallbackShortcuts(
              bindings: _buildShortcuts(context, model, navItems),
              child: Focus(
                autofocus: true,
                child:
                    showStoryPill
                        ? Stack(
                          children: [
                            scaffold,
                            Positioned(
                              right: 20,
                              bottom: isCompact ? 80 : 20,
                              child: _DemoStoryPill(
                                authApi: authApi,
                                currentEmail: session?.user.email ?? '',
                                onSwitched: () {
                                  model.markContextUpdated();
                                  unawaited(
                                    Navigator.of(
                                      context,
                                    ).pushNamedAndRemoveUntil(
                                      AppRoutes.home,
                                      (_) => false,
                                    ),
                                  );
                                },
                              ),
                            ),
                          ],
                        )
                        : scaffold,
              ),
            );
          },
        );
      },
    );
  }

  Map<ShortcutActivator, VoidCallback> _buildShortcuts(
    BuildContext context,
    HomeShellViewModel model,
    List<RoleNavItem> navItems,
  ) {
    bool isTyping() {
      final primary = FocusManager.instance.primaryFocus;
      final ctx = primary?.context;
      if (ctx == null) return false;
      return ctx.widget is EditableText ||
          ctx.findAncestorWidgetOfExactType<EditableText>() != null;
    }

    final map = <ShortcutActivator, VoidCallback>{
      const SingleActivator(LogicalKeyboardKey.keyB, meta: true):
          model.toggleSidebarCollapsed,
      const SingleActivator(LogicalKeyboardKey.keyB, control: true):
          model.toggleSidebarCollapsed,
      const SingleActivator(LogicalKeyboardKey.keyK, meta: true):
          () => _openCommandPalette(context, model, navItems),
      const SingleActivator(LogicalKeyboardKey.keyK, control: true):
          () => _openCommandPalette(context, model, navItems),
    };

    const digitKeys = <LogicalKeyboardKey>[
      LogicalKeyboardKey.digit1,
      LogicalKeyboardKey.digit2,
      LogicalKeyboardKey.digit3,
      LogicalKeyboardKey.digit4,
      LogicalKeyboardKey.digit5,
    ];
    for (var i = 0; i < digitKeys.length && i < navItems.length; i++) {
      final targetTab = navItems[i].tabIndex;
      map[SingleActivator(digitKeys[i])] = () {
        if (!isTyping()) model.selectTab(targetTab);
      };
    }
    return map;
  }

  PreferredSizeWidget _buildTopBar(
    BuildContext context, {
    required HomeShellViewModel model,
    required Session? session,
    required ActiveContext? active,
    required bool hasSchool,
    required bool isCompact,
    required bool isExpanded,
    required String activeItemLabel,
  }) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final isGuardianWithChild =
        active?.role == AyaRole.guardian &&
        session != null &&
        session.linkedChildren.isNotEmpty;
    final childPillLabel =
        isGuardianWithChild
            ? (session.activeStudentName ??
                session.linkedChildren.first.fullName)
            : null;
    final contextPillLabel =
        childPillLabel ?? (session?.activeSchoolName ?? 'Aya');

    final contextPill = InkWell(
      borderRadius: BorderRadius.circular(999),
      onTap:
          session == null || model.isBusy
              ? null
              : () => _openContextSwitcher(context, model),
      child: ConstrainedBox(
        constraints: const BoxConstraints(minHeight: 40),
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
          child: Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              const AyaBrandMark(size: 24),
              const SizedBox(width: 8),
              Flexible(
                child: Text(
                  isCompact || !isExpanded ? contextPillLabel : activeItemLabel,
                  style: theme.textTheme.titleMedium?.copyWith(
                    fontWeight: FontWeight.w700,
                    color: scheme.onSurface,
                  ),
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                ),
              ),
              if (isCompact &&
                  active != null &&
                  active.role != AyaRole.guest) ...[
                const SizedBox(width: 6),
                AppRoleChip(role: active.roleThemeId, compact: true),
              ],
              if (isCompact || !isExpanded) ...[
                const SizedBox(width: 4),
                Icon(
                  Icons.keyboard_arrow_down,
                  size: 18,
                  color: scheme.onSurfaceVariant,
                ),
              ],
            ],
          ),
        ),
      ),
    );

    return AppBar(
      backgroundColor: scheme.surfaceContainerLow,
      surfaceTintColor: Colors.transparent,
      shape: Border(bottom: BorderSide(color: surfaces.cardBorder)),
      titleSpacing: 8,
      title:
          isExpanded && hasSchool
              ? Row(
                children: [
                  Flexible(
                    child: Text(
                      activeItemLabel,
                      style: theme.textTheme.titleLarge?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                    ),
                  ),
                  if (childPillLabel != null) ...[
                    const SizedBox(width: 12),
                    _ChildPillButton(
                      label: childPillLabel,
                      onTap: () => _openContextSwitcher(context, model),
                    ),
                  ],
                  if (active?.role == AyaRole.staff &&
                      active?.staffDepartment != null) ...[
                    const SizedBox(width: 12),
                    AppDepartmentPill(department: active!.staffDepartment!),
                  ],
                  if (active?.role == AyaRole.trustee) ...[
                    const SizedBox(width: 12),
                    const AppStatusBadge(
                      label: 'Governance View',
                      tone: AppStatusTone.warning,
                      icon: Icons.account_balance_outlined,
                    ),
                  ],
                ],
              )
              : isCompact
              ? contextPill
              : Row(
                children: [
                  Flexible(child: contextPill),
                  if (childPillLabel != null &&
                      hasSchool &&
                      (session?.activeSchoolName ?? '').isNotEmpty) ...[
                    const SizedBox(width: 8),
                    Flexible(
                      child: AppStatusBadge(
                        label: session!.activeSchoolName,
                        tone: AppStatusTone.neutral,
                        icon: Icons.domain_outlined,
                      ),
                    ),
                  ],
                ],
              ),
      actions: [
        if (!isCompact && hasSchool)
          Padding(
            padding: const EdgeInsets.only(right: 4),
            child: OutlinedButton.icon(
              style: OutlinedButton.styleFrom(
                minimumSize: const Size(48, 36),
                padding: const EdgeInsets.symmetric(horizontal: 12),
              ),
              onPressed:
                  () => _openCommandPalette(
                    context,
                    model,
                    active != null
                        ? RoleNavConfig.sidebarItemsFor(active)
                        : const [],
                  ),
              icon: const Icon(Icons.search, size: 16),
              label: const Text('All tools (⌘K)'),
            ),
          ),
        if (hasSchool && active?.role == AyaRole.mainAdmin)
          IconButton(
            tooltip: 'Platform Console',
            onPressed:
                model.isBusy ? null : () => _openFounderConsole(context, model),
            icon: const Icon(Icons.admin_panel_settings_outlined),
          ),
        if (hasSchool)
          IconButton(
            tooltip: 'Notices & Alerts',
            onPressed: () => model.selectTab(ShellTab.notices),
            icon: const Icon(Icons.notifications_outlined),
          ),
        Padding(
          padding: const EdgeInsets.only(right: 12, left: 4),
          child: Semantics(
            button: true,
            enabled: !model.isBusy,
            label: 'Account and context menu',
            onTap:
                model.isBusy
                    ? null
                    : () => _openAccountSheet(context, model, session, active),
            child: ExcludeSemantics(
              child: InkWell(
                borderRadius: BorderRadius.circular(999),
                onTap:
                    model.isBusy
                        ? null
                        : () =>
                            _openAccountSheet(context, model, session, active),
                child: AppRoleAvatar(
                  name: session?.user.name ?? 'Aya User',
                  role: active?.roleThemeId,
                  radius: 15,
                ),
              ),
            ),
          ),
        ),
      ],
    );
  }

  Widget _buildCompactWebRail(
    BuildContext context, {
    required HomeShellViewModel model,
    required List<RoleNavItem> navItems,
    required int selectedIndex,
  }) {
    final scheme = Theme.of(context).colorScheme;
    final railItems = navItems.take(7).toList(growable: false);
    final safeIdx = selectedIndex.clamp(0, railItems.length - 1);

    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        border: Border(right: BorderSide(color: scheme.outlineVariant)),
      ),
      child: SizedBox(
        width: AyaBreakpoints.webRailWidth,
        child: LayoutBuilder(
          builder: (context, constraints) {
            return SingleChildScrollView(
              child: ConstrainedBox(
                constraints: BoxConstraints(minHeight: constraints.maxHeight),
                child: IntrinsicHeight(
                  child: NavigationRail(
                    minWidth: AyaBreakpoints.webRailWidth,
                    extended: false,
                    labelType: NavigationRailLabelType.all,
                    selectedIndex: safeIdx,
                    onDestinationSelected:
                        (i) => model.selectTab(railItems[i].tabIndex),
                    destinations: [
                      for (final item in railItems)
                        NavigationRailDestination(
                          icon: Icon(item.icon),
                          selectedIcon: Icon(item.selectedIcon),
                          label: Text(
                            RoleNavConfig.railLabelFor(item),
                            maxLines: 1,
                            softWrap: false,
                            overflow: TextOverflow.clip,
                          ),
                        ),
                    ],
                    trailing: Expanded(
                      child: Align(
                        alignment: Alignment.bottomCenter,
                        child: Padding(
                          padding: const EdgeInsets.only(bottom: 12),
                          child: Column(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              IconButton(
                                tooltip: 'Settings',
                                onPressed:
                                    () => model.selectTab(ShellTab.settings),
                                icon: const Icon(Icons.settings_outlined),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ),
                  ),
                ),
              ),
            );
          },
        ),
      ),
    );
  }

  Widget _buildTabContent(
    int index,
    HomeShellViewModel model,
    ActiveContext active,
  ) {
    final canSeeOps =
        active.role == AyaRole.staff || active.role.isAdminOrPrincipal;

    return switch (index) {
      ShellTab.overview => DashboardView(
        authApi: authApi,
        opsApi: opsApi,
        diagnostics: diagnostics,
        embedded: true,
        onSelectShellTab: model.selectTab,
        onOpenConnectQr: onOpenConnectQr,
      ),
      ShellTab.attendance => AttendanceView(
        authApi: authApi,
        schoolApi: schoolApi,
        opsApi: opsApi,
        diagnostics: diagnostics,
      ),
      ShellTab.notices => NoticesView(
        authApi: authApi,
        schoolApi: schoolApi,
        diagnostics: diagnostics,
      ),
      ShellTab.timetable => TimetableView(
        authApi: authApi,
        schoolApi: schoolApi,
        opsApi: opsApi,
        diagnostics: diagnostics,
      ),
      ShellTab.documents => DmsView(
        authApi: authApi,
        dmsApi: dmsApi,
        filePicker: filePicker,
        fileDownloader: fileDownloader,
        mastersApi: mastersApi,
        diagnostics: diagnostics,
      ),
      ShellTab.schoolOps =>
        canSeeOps
            ? SchoolOpsView(
              authApi: authApi,
              opsApi: opsApi,
              dmsApi: dmsApi,
              filePicker: filePicker,
              fileDownloader: fileDownloader,
              diagnostics: diagnostics,
              embedded: true,
            )
            : AyaSystemGuardCard(
              kind: AyaSystemGuardKind.forbidden,
              title: 'Access restricted',
              message:
                  'School setup tools are available only to office staff and school administrators.',
              primaryLabel: 'Back to Today',
              onPrimary: () => model.selectTab(ShellTab.overview),
            ),
      ShellTab.learning => LearningHubView(
        authApi: authApi,
        opsApi: opsApi,
        learningEngineApi: learningEngineApi,
        dmsApi: dmsApi,
        filePicker: filePicker,
        fileDownloader: fileDownloader,
        diagnostics: diagnostics,
        embedded: true,
      ),
      ShellTab.settings => SettingsView(
        authApi: authApi,
        opsApi: opsApi,
        financePayrollApi: financePayrollApi,
        mastersApi: mastersApi,
        dmsApi: dmsApi,
        filePicker: filePicker,
        fileDownloader: fileDownloader,
        themeModeNotifier: themeModeNotifier,
        currentServerUrl: currentServerUrl,
        hasServerOverride: hasServerOverride,
        allowInsecureLan: allowInsecureLan,
        serverProbe: serverProbe,
        onChangeServerUrl: onChangeServerUrl,
        onScanQr: onScanQr,
        onOpenConnectQr: onOpenConnectQr,
        diagnostics: diagnostics,
        embedded: true,
      ),
      _ => WorkspaceHubView(
        embedded: true,
        authApi: authApi,
        onSelectShellTab: model.selectTab,
      ),
    };
  }

  Future<void> _openAccountSheet(
    BuildContext context,
    HomeShellViewModel model,
    Session? session,
    ActiveContext? active,
  ) async {
    await AppAdaptiveSheet.show<void>(
      context: context,
      title: session?.user.name ?? 'Account',
      subtitle:
          active != null
              ? '${session?.activeSchoolName ?? 'Aya'} • ${active.roleBadgeLabel}'
              : 'No workspace selected',
      builder: (sheetCtx) {
        return Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            ListTile(
              leading: const Icon(Icons.person_outline),
              title: const Text('My Profile'),
              onTap: () {
                Navigator.of(sheetCtx).pop();
                unawaited(Navigator.of(context).pushNamed(AppRoutes.profile));
              },
            ),
            ListTile(
              leading: const Icon(Icons.swap_horiz),
              title: const Text('Switch school, role, or child'),
              onTap: () {
                Navigator.of(sheetCtx).pop();
                unawaited(_openContextSwitcher(context, model));
              },
            ),
            ListTile(
              leading: const Icon(Icons.settings_outlined),
              title: const Text('Settings'),
              onTap: () {
                Navigator.of(sheetCtx).pop();
                model.selectTab(ShellTab.settings);
              },
            ),
            if (active?.role == AyaRole.mainAdmin)
              ListTile(
                leading: const Icon(Icons.admin_panel_settings_outlined),
                title: const Text('Platform Console'),
                onTap: () {
                  Navigator.of(sheetCtx).pop();
                  unawaited(_openFounderConsole(context, model));
                },
              ),
            const Divider(height: 1),
            ListTile(
              leading: const Icon(Icons.logout),
              title: const Text('Sign out'),
              onTap: () {
                Navigator.of(sheetCtx).pop();
                unawaited(_signOut(context, model));
              },
            ),
          ],
        );
      },
    );
  }

  Future<void> _openCommandPalette(
    BuildContext context,
    HomeShellViewModel model,
    List<RoleNavItem> navItems,
  ) async {
    final active = model.session?.activeContext;
    final modules =
        active != null
            ? WorkspaceHubView.modulesForRole(
              active.role,
              staffDepartment: active.staffDepartment,
              includeOverview: false,
            )
            : const <WorkspaceModuleSpec>[];
    final paletteBody = _CommandPaletteBody(
      items: navItems,
      modules: modules,
      onSelectTab: (tabIndex) {
        Navigator.of(context).pop();
        model.selectTab(tabIndex);
      },
      onSelectRoute: (route) {
        Navigator.of(context).pop();
        unawaited(Navigator.of(context).pushNamed(route));
      },
    );
    final isCompact = AyaBreakpoints.isCompact(
      MediaQuery.sizeOf(context).width,
    );
    if (isCompact) {
      await AppAdaptiveSheet.show<void>(
        context: context,
        title: 'All tools',
        subtitle: 'Jump anywhere quickly',
        builder: (sheetCtx) {
          return _CommandPaletteBody(
            items: navItems,
            modules: modules,
            onSelectTab: (tabIndex) {
              Navigator.of(sheetCtx).pop();
              model.selectTab(tabIndex);
            },
            onSelectRoute: (route) {
              Navigator.of(sheetCtx).pop();
              unawaited(Navigator.of(context).pushNamed(route));
            },
          );
        },
      );
      return;
    }

    // Raycast-instant 0ms Command Palette on Web/Desktop (`DESIGN.md` §4.5).
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    await showGeneralDialog<void>(
      context: context,
      barrierDismissible: true,
      barrierLabel: 'Close All tools',
      barrierColor: scheme.scrim.withValues(alpha: 0.45),
      transitionDuration: AyaMotion.instant,
      pageBuilder: (dialogCtx, _, _) {
        return Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 560, maxHeight: 620),
            child: Padding(
              padding: const EdgeInsets.all(24),
              child: Material(
                color: surfaces.card,
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(16),
                  side: BorderSide(color: surfaces.cardBorder),
                ),
                clipBehavior: Clip.antiAlias,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Padding(
                      padding: const EdgeInsets.fromLTRB(20, 14, 10, 12),
                      child: Row(
                        children: [
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                Text(
                                  'All tools',
                                  style: theme.textTheme.titleMedium?.copyWith(
                                    fontWeight: FontWeight.w700,
                                  ),
                                ),
                                const SizedBox(height: 2),
                                Text(
                                  'Jump anywhere quickly',
                                  style: theme.textTheme.bodySmall?.copyWith(
                                    color: scheme.onSurfaceVariant,
                                  ),
                                ),
                              ],
                            ),
                          ),
                          IconButton(
                            tooltip: 'Close',
                            onPressed: () => Navigator.of(dialogCtx).pop(),
                            icon: const Icon(Icons.close, size: 20),
                          ),
                        ],
                      ),
                    ),
                    Divider(height: 1, color: surfaces.cardBorder),
                    Flexible(
                      child: SingleChildScrollView(
                        padding: const EdgeInsets.all(16),
                        child: paletteBody,
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ),
        );
      },
    );
  }

  Future<void> _quickSelectMembership(
    BuildContext context,
    HomeShellViewModel model,
    SchoolMembership membership,
  ) async {
    final role =
        membership.defaultRole ??
        (membership.roles.isNotEmpty ? membership.roles.first : null);
    if (role == null || !role.isKnown) {
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(
            content: Text(
              'No valid role is assigned for that school. Contact your school admin.',
            ),
          ),
        );
      }
      return;
    }
    try {
      await authApi.switchContext(
        schoolId: membership.schoolId,
        role: role,
        subRole: membership.defaultSubRole,
      );
      diagnostics.record(DiagnosticEvent.contextSwitchSucceeded);
      model.markContextUpdated();
    } catch (error, stack) {
      diagnostics.recordError(
        DiagnosticEvent.contextSwitchFailed,
        error,
        stack,
      );
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(
            content: Text('Could not switch to that school. Please try again.'),
          ),
        );
      }
    }
  }

  Future<void> _openContextSwitcher(
    BuildContext context,
    HomeShellViewModel model,
  ) async {
    final allowSamplePicker =
        isDemoShowcase && (model.session?.isSamplePersona ?? false);
    final changed = await ContextSwitcherDialog.show(
      context,
      authApi: authApi,
      opsApi: opsApi,
      diagnostics: diagnostics,
      onSwitched: model.markContextUpdated,
      onOpenSamplePicker:
          allowSamplePicker
              ? () => unawaited(_openInAppSamplePicker(context, model))
              : null,
    );
    if (changed == true) {
      model.markContextUpdated();
    }
  }

  Future<void> _openInAppSamplePicker(
    BuildContext context,
    HomeShellViewModel model,
  ) async {
    final selected = await AppAdaptiveSheet.show<DemoAccount>(
      context: context,
      title: 'Switch sample account',
      subtitle: 'Jump to another role immediately without signing out.',
      maxDialogWidth: 720,
      showScrollbar: true,
      builder: (sheetCtx) {
        final theme = Theme.of(sheetCtx);
        final scheme = theme.colorScheme;
        final currentEmail = (model.session?.user.email ?? '').toLowerCase();
        return Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            for (final preset in DemoAccount.presets)
              SizedBox(
                width: 320,
                child: Card(
                  margin: EdgeInsets.zero,
                  child: ListTile(
                    dense: true,
                    selected: preset.identifier.toLowerCase() == currentEmail,
                    leading: Icon(
                      preset.roleThemeId.roleIcon,
                      size: 20,
                      color: scheme.primary,
                    ),
                    title: Text(
                      preset.label,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                    ),
                    subtitle: Text(
                      preset.roleSummary,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                    ),
                    onTap: () => Navigator.of(sheetCtx).pop(preset),
                  ),
                ),
              ),
          ],
        );
      },
    );
    if (selected == null || !context.mounted) return;
    try {
      if (selected.roleThemeId == AyaRoleThemeId.guest) {
        await authApi.enterGuestExplorer();
      } else {
        await authApi.signIn(
          identifier: selected.identifier,
          password: selected.password,
        );
        final api = authApi;
        if (api is HttpAuthApi) {
          api.setSamplePersona(true);
        } else if (api is MockAuthApi) {
          api.setSamplePersona(true);
        }
      }
      model.markContextUpdated();
      if (context.mounted) {
        unawaited(
          Navigator.of(
            context,
          ).pushNamedAndRemoveUntil(AppRoutes.home, (_) => false),
        );
      }
    } catch (_) {
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(
            content: Text('Could not switch sample account. Please try again.'),
          ),
        );
      }
    }
  }

  Future<void> _openFounderConsole(
    BuildContext context,
    HomeShellViewModel model,
  ) async {
    AdminSchoolsOverview? overview;
    String? loadError;
    try {
      overview = await opsApi.listAdminSchools();
    } catch (error, stack) {
      diagnostics.recordError(DiagnosticEvent.opsReadFailed, error, stack);
      loadError = 'Could not load campuses. Please try again.';
    }
    if (!context.mounted) return;
    final switched = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Platform Console',
      subtitle: 'Cross-school tenant switcher',
      builder: (sheetCtx) {
        if (loadError != null) {
          return AppErrorState(
            title: 'Campuses unavailable',
            message: loadError,
            onRetry: () {
              Navigator.of(sheetCtx).pop(false);
              unawaited(_openFounderConsole(context, model));
            },
          );
        }
        if (overview == null || overview.schools.isEmpty) {
          return const AppEmptyState(
            title: 'No campuses yet',
            message: 'Active school workspaces will appear here.',
            icon: Icons.domain_outlined,
          );
        }
        return Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                AppStatusBadge(
                  label: '${overview.totalSchools} Campuses',
                  tone: AppStatusTone.primary,
                ),
                AppStatusBadge(label: '${overview.totalStudents} Students'),
                AppStatusBadge(label: '${overview.totalTeachers} Teachers'),
              ],
            ),
            const SizedBox(height: 12),
            for (final school in overview.schools) ...[
              Card(
                child: ListTile(
                  leading: const Icon(Icons.domain_outlined),
                  title: Text(school.title),
                  subtitle: Text(
                    '${school.studentCount} students • ${school.pendingRegistrations} pending approvals',
                  ),
                  trailing: AppStatusBadge(
                    label:
                        school.schoolId ==
                                authApi.currentSession?.activeContext.schoolId
                            ? 'Active'
                            : 'Select',
                    tone: AppStatusTone.primary,
                  ),
                  onTap: () async {
                    await authApi.switchContext(
                      schoolId: school.schoolId,
                      role: AyaRole.mainAdmin,
                    );
                    if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(true);
                  },
                ),
              ),
              const SizedBox(height: 8),
            ],
          ],
        );
      },
    );
    if (switched == true) {
      model.markContextUpdated();
    }
  }

  Future<void> _signOut(BuildContext context, HomeShellViewModel model) async {
    final ok = await model.signOut();
    if (!context.mounted) return;
    if (ok || authApi.currentSession == null) {
      await Navigator.of(
        context,
      ).pushNamedAndRemoveUntil(AppRoutes.signIn, (_) => false);
      return;
    }
    if (model.actionErrorMessage != null) {
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(SnackBar(content: Text(model.actionErrorMessage!)));
    }
  }
}

class _ChildPillButton extends StatelessWidget {
  const _ChildPillButton({required this.label, required this.onTap});

  final String label;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return ActionChip(
      avatar: const Icon(Icons.child_care_outlined, size: 16),
      label: Text('$label ▾'),
      onPressed: onTap,
    );
  }
}

class _SidebarContextHeader extends StatelessWidget {
  const _SidebarContextHeader({
    required this.schoolName,
    required this.roleLabel,
    this.childPillLabel,
    this.staffDepartment,
    required this.onTap,
  });

  final String schoolName;
  final String roleLabel;
  final String? childPillLabel;
  final AyaStaffDepartment? staffDepartment;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      mainAxisSize: MainAxisSize.min,
      children: [
        InkWell(
          borderRadius: BorderRadius.circular(8),
          onTap: onTap,
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 6),
            child: Row(
              children: [
                const AyaBrandMark(size: 28),
                const SizedBox(width: 10),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Text(
                        schoolName,
                        style: theme.textTheme.titleSmall?.copyWith(
                          fontSize: 13.5,
                          fontWeight: FontWeight.w700,
                          letterSpacing: -0.15,
                        ),
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                      ),
                      Text(
                        roleLabel,
                        style: theme.textTheme.labelSmall?.copyWith(
                          fontSize: 11,
                          color: scheme.onSurfaceVariant,
                          fontWeight: FontWeight.w500,
                        ),
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                      ),
                    ],
                  ),
                ),
                Icon(
                  Icons.unfold_more,
                  size: 16,
                  color: scheme.onSurfaceVariant,
                ),
              ],
            ),
          ),
        ),
        if (childPillLabel != null && childPillLabel!.isNotEmpty) ...[
          const SizedBox(height: 6),
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 2),
            child: _ChildPillButton(label: childPillLabel!, onTap: onTap),
          ),
        ],
        if (staffDepartment != null) ...[
          const SizedBox(height: 6),
          Align(
            alignment: Alignment.centerLeft,
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 4),
              child: AppDepartmentPill(department: staffDepartment!),
            ),
          ),
        ],
      ],
    );
  }
}

class _SidebarSearchLauncher extends StatelessWidget {
  const _SidebarSearchLauncher({required this.onTap});

  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    return Material(
      color: surfaces.canvas,
      borderRadius: BorderRadius.circular(8),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(8),
        child: Container(
          height: 34,
          padding: const EdgeInsets.symmetric(horizontal: 10),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(8),
            border: Border.all(color: surfaces.cardBorder),
          ),
          child: Row(
            children: [
              Icon(Icons.search, size: 15, color: surfaces.mutedInk),
              const SizedBox(width: 8),
              Expanded(
                child: Text(
                  'Search...',
                  style: theme.textTheme.labelMedium?.copyWith(
                    color: surfaces.mutedInk,
                    fontWeight: FontWeight.w500,
                  ),
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                ),
              ),
              Container(
                padding: const EdgeInsets.symmetric(horizontal: 5, vertical: 2),
                decoration: BoxDecoration(
                  color: surfaces.card,
                  borderRadius: BorderRadius.circular(4),
                  border: Border.all(color: surfaces.cardBorder),
                ),
                child: Text(
                  '⌘K',
                  style: AppTheme.dataTextStyle(
                    theme.textTheme.labelSmall?.copyWith(
                      fontSize: 10,
                      height: 1,
                      color: scheme.onSurfaceVariant,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _SidebarUserFooter extends StatelessWidget {
  const _SidebarUserFooter({
    required this.userName,
    required this.role,
    required this.roleLabel,
    required this.onOpenAccount,
    required this.onSwitch,
    required this.onSignOut,
  });

  final String userName;
  final AyaRoleThemeId role;
  final String roleLabel;
  final VoidCallback onOpenAccount;
  final VoidCallback onSwitch;
  final VoidCallback onSignOut;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    return Row(
      children: [
        Expanded(
          child: Semantics(
            button: true,
            label: 'Account and context menu',
            child: InkWell(
              borderRadius: BorderRadius.circular(8),
              onTap: onOpenAccount,
              child: Padding(
                padding: const EdgeInsets.symmetric(vertical: 4, horizontal: 2),
                child: Row(
                  children: [
                    AppRoleAvatar(name: userName, role: role, radius: 14),
                    const SizedBox(width: 9),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Text(
                            userName,
                            style: theme.textTheme.labelMedium?.copyWith(
                              color: scheme.onSurface,
                              fontWeight: FontWeight.w600,
                            ),
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                          ),
                          Text(
                            roleLabel,
                            style: theme.textTheme.labelSmall?.copyWith(
                              fontSize: 10.5,
                              color: surfaces.mutedInk,
                              fontWeight: FontWeight.w500,
                            ),
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ),
        ),
        SizedBox(
          width: 36,
          height: 36,
          child: IconButton(
            padding: EdgeInsets.zero,
            tooltip: 'Switch account',
            onPressed: onSwitch,
            icon: Icon(
              Icons.swap_horiz,
              size: 16,
              color: scheme.onSurfaceVariant,
            ),
          ),
        ),
        SizedBox(
          width: 36,
          height: 36,
          child: IconButton(
            padding: EdgeInsets.zero,
            tooltip: 'Sign out',
            onPressed: onSignOut,
            icon: Icon(Icons.logout, size: 16, color: scheme.onSurfaceVariant),
          ),
        ),
      ],
    );
  }
}

class _PaletteEntry {
  const _PaletteEntry({
    required this.label,
    required this.subtitle,
    required this.icon,
    this.tabIndex,
    this.route,
  });

  final String label;
  final String subtitle;
  final IconData icon;
  final int? tabIndex;
  final String? route;
}

class _CommandPaletteBody extends StatefulWidget {
  const _CommandPaletteBody({
    required this.items,
    required this.modules,
    required this.onSelectTab,
    required this.onSelectRoute,
  });

  final List<RoleNavItem> items;
  final List<WorkspaceModuleSpec> modules;
  final ValueChanged<int> onSelectTab;
  final ValueChanged<String> onSelectRoute;

  @override
  State<_CommandPaletteBody> createState() => _CommandPaletteBodyState();
}

class _CommandPaletteBodyState extends State<_CommandPaletteBody> {
  String _query = '';
  int _selectedIndex = 0;

  List<_PaletteEntry> _buildEntries() {
    final entries = <_PaletteEntry>[];
    final coveredTabs = <int>{};
    for (final item in widget.items) {
      coveredTabs.add(item.tabIndex);
      entries.add(
        _PaletteEntry(
          label: item.label,
          subtitle: item.group,
          icon: item.icon,
          tabIndex: item.tabIndex,
        ),
      );
    }
    for (final mod in widget.modules) {
      if (mod.shellTabIndex != null &&
          coveredTabs.contains(mod.shellTabIndex)) {
        continue;
      }
      entries.add(
        _PaletteEntry(
          label: mod.title,
          subtitle: '${mod.group} • ${mod.subtitle}',
          icon: mod.icon,
          tabIndex: mod.shellTabIndex,
          route: mod.route,
        ),
      );
    }
    return entries;
  }

  void _activate(_PaletteEntry entry) {
    if (entry.tabIndex != null) {
      widget.onSelectTab(entry.tabIndex!);
    } else if (entry.route != null) {
      widget.onSelectRoute(entry.route!);
    }
  }

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    final normalized = _query.trim().toLowerCase();
    final allEntries = _buildEntries();
    final filtered =
        normalized.isEmpty
            ? allEntries
            : allEntries
                .where(
                  (entry) =>
                      entry.label.toLowerCase().contains(normalized) ||
                      entry.subtitle.toLowerCase().contains(normalized),
                )
                .toList(growable: false);
    final safeIdx =
        filtered.isEmpty ? 0 : _selectedIndex.clamp(0, filtered.length - 1);

    return CallbackShortcuts(
      bindings: {
        const SingleActivator(LogicalKeyboardKey.arrowDown): () {
          if (filtered.isNotEmpty) {
            setState(() => _selectedIndex = (safeIdx + 1) % filtered.length);
          }
        },
        const SingleActivator(LogicalKeyboardKey.arrowUp): () {
          if (filtered.isNotEmpty) {
            setState(
              () =>
                  _selectedIndex =
                      (safeIdx - 1 + filtered.length) % filtered.length,
            );
          }
        },
        const SingleActivator(LogicalKeyboardKey.enter): () {
          if (filtered.isNotEmpty) _activate(filtered[safeIdx]);
        },
      },
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          TextField(
            autofocus: true,
            decoration: const InputDecoration(
              prefixIcon: Icon(Icons.search),
              hintText: 'Search modules, classes, tools...',
            ),
            onChanged:
                (value) => setState(() {
                  _query = value;
                  _selectedIndex = 0;
                }),
            onSubmitted: (_) {
              if (filtered.isNotEmpty) _activate(filtered[safeIdx]);
            },
          ),
          const SizedBox(height: 12),
          for (var i = 0; i < filtered.length; i++)
            ListTile(
              selected: i == safeIdx,
              selectedTileColor: scheme.primaryContainer.withValues(
                alpha: 0.35,
              ),
              leading: Icon(filtered[i].icon),
              title: Text(filtered[i].label),
              subtitle: Text(
                filtered[i].subtitle,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
              ),
              onTap: () => _activate(filtered[i]),
            ),
          if (filtered.isEmpty)
            const Padding(
              padding: EdgeInsets.all(16),
              child: Text(
                'No matching tools found.',
                textAlign: TextAlign.center,
              ),
            ),
        ],
      ),
    );
  }
}

class _CompactRoleBanner extends StatelessWidget {
  const _CompactRoleBanner({required this.active});

  final ActiveContext active;

  @override
  Widget build(BuildContext context) {
    final dept = active.staffDepartment;
    if (active.role == AyaRole.staff && dept != null) {
      return Padding(
        padding: const EdgeInsets.fromLTRB(16, 8, 16, 0),
        child: Align(
          alignment: Alignment.centerLeft,
          child: AppDepartmentPill(department: dept),
        ),
      );
    }
    if (active.role == AyaRole.trustee) {
      return const Padding(
        padding: EdgeInsets.fromLTRB(16, 8, 16, 0),
        child: Align(
          alignment: Alignment.centerLeft,
          child: AppStatusBadge(
            label: 'Governance View',
            tone: AppStatusTone.warning,
            icon: Icons.account_balance_outlined,
          ),
        ),
      );
    }
    return const SizedBox.shrink();
  }
}

class _AlumniBanner extends StatelessWidget {
  const _AlumniBanner({required this.onOpenVault, required this.onOpenNotices});

  final VoidCallback onOpenVault;
  final VoidCallback onOpenNotices;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
      ),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
        child: Wrap(
          spacing: 8,
          runSpacing: 8,
          crossAxisAlignment: WrapCrossAlignment.center,
          children: [
            const AppStatusBadge(
              label: 'Alumni',
              tone: AppStatusTone.primary,
              icon: Icons.diversity_3_outlined,
            ),
            ActionChip(
              label: const Text('Transcripts & Certificates'),
              onPressed: onOpenVault,
            ),
            ActionChip(
              label: const Text('Alumni Notices'),
              onPressed: onOpenNotices,
            ),
          ],
        ),
      ),
    );
  }
}

class _SelectSchoolPrompt extends StatelessWidget {
  const _SelectSchoolPrompt({
    required this.schoolCount,
    required this.onSelectSchool,
    this.memberships = const <SchoolMembership>[],
    this.onQuickSelectSchool,
    this.isFounder = false,
    this.isBusy = false,
  });

  final int schoolCount;
  final VoidCallback onSelectSchool;
  final List<SchoolMembership> memberships;
  final ValueChanged<SchoolMembership>? onQuickSelectSchool;
  final bool isFounder;
  final bool isBusy;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    return Center(
      child: SingleChildScrollView(
        padding: const EdgeInsets.all(24),
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 500),
          child: Card(
            child: Padding(
              padding: const EdgeInsets.all(24),
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Align(
                    alignment: Alignment.centerLeft,
                    child: DecoratedBox(
                      decoration: BoxDecoration(
                        color: scheme.primaryContainer,
                        borderRadius: BorderRadius.circular(12),
                      ),
                      child: Padding(
                        padding: const EdgeInsets.all(12),
                        child: Icon(
                          isFounder
                              ? Icons.admin_panel_settings_outlined
                              : Icons.domain_outlined,
                          color: scheme.onPrimaryContainer,
                          size: 28,
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(height: 16),
                  Text(
                    isFounder
                        ? 'Platform Console'
                        : 'Select a School to Continue',
                    style: theme.textTheme.headlineSmall?.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  const SizedBox(height: 8),
                  Text(
                    isFounder
                        ? 'Inspect active campuses and select a school workspace.'
                        : 'Your account has access to $schoolCount school workspaces. Enter a campus in one tap below, or switch roles.',
                    style: theme.textTheme.bodyMedium?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                  ),
                  if (!isFounder &&
                      memberships.isNotEmpty &&
                      onQuickSelectSchool != null) ...[
                    const SizedBox(height: 16),
                    for (final membership in memberships) ...[
                      Card(
                        margin: EdgeInsets.zero,
                        color: scheme.surfaceContainerLow,
                        clipBehavior: Clip.antiAlias,
                        child: ListTile(
                          enabled: !isBusy,
                          leading: Icon(
                            Icons.apartment_outlined,
                            color: scheme.primary,
                          ),
                          title: Text(
                            'Enter ${membership.schoolName}',
                            style: theme.textTheme.titleSmall?.copyWith(
                              fontWeight: FontWeight.w600,
                            ),
                          ),
                          subtitle:
                              membership.roles.isEmpty
                                  ? null
                                  : Text(
                                    membership.roles
                                        .map((r) => r.displayLabel)
                                        .join(' • '),
                                  ),
                          trailing: const Icon(Icons.arrow_forward),
                          onTap: () => onQuickSelectSchool!(membership),
                        ),
                      ),
                      const SizedBox(height: 8),
                    ],
                  ],
                  const SizedBox(height: 12),
                  AppButton(
                    label:
                        isFounder ? 'Open Platform Console' : 'Select School',
                    icon: Icons.swap_horiz,
                    variant:
                        (!isFounder && memberships.isNotEmpty)
                            ? AppButtonVariant.outlined
                            : AppButtonVariant.filled,
                    expand: true,
                    onPressed: isBusy ? null : onSelectSchool,
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}

class _DemoStoryPill extends StatefulWidget {
  const _DemoStoryPill({
    required this.authApi,
    required this.currentEmail,
    required this.onSwitched,
  });

  final AuthApi authApi;
  final String currentEmail;
  final VoidCallback onSwitched;

  @override
  State<_DemoStoryPill> createState() => _DemoStoryPillState();
}

class _DemoStoryPillState extends State<_DemoStoryPill> {
  static bool _dismissedForSession = false;
  bool _switching = false;

  static const _stops = <({String label, String email, String hint})>[
    (
      label: 'Kabir',
      email: 'teacher.kabir@aya.example.test',
      hint: 'Morning roll call & notices',
    ),
    (
      label: 'Meera',
      email: 'guardian.meera@aya.example.test',
      hint: 'Parent view: Asha & Rohan',
    ),
    (
      label: 'Suresh',
      email: 'staff.accounts@aya.example.test',
      hint: 'Accounts: pending dues & receipts',
    ),
    (
      label: 'Rajesh',
      email: 'trustee.kulkarni@aya.example.test',
      hint: 'Trustee read-only audit',
    ),
    (
      label: 'Dr. Nair',
      email: 'principal.nair@aya.example.test',
      hint: 'Principal: campus overview',
    ),
  ];

  Future<void> _jumpTo(String email) async {
    if (_switching ||
        email.toLowerCase() == widget.currentEmail.toLowerCase()) {
      return;
    }
    final preset =
        DemoAccount.presets
            .where((p) => p.identifier.toLowerCase() == email.toLowerCase())
            .firstOrNull;
    if (preset == null) return;
    setState(() => _switching = true);
    try {
      await widget.authApi.signIn(
        identifier: preset.identifier,
        password: preset.password,
      );
      final api = widget.authApi;
      if (api is HttpAuthApi) {
        api.setSamplePersona(true);
      } else if (api is MockAuthApi) {
        api.setSamplePersona(true);
      }
      if (mounted) widget.onSwitched();
    } catch (_) {
      // Keep the current session unchanged on network errors.
    } finally {
      if (mounted) setState(() => _switching = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    if (_dismissedForSession) return const SizedBox.shrink();
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    return Material(
      color: surfaces.card.withValues(alpha: 0.96),
      elevation: 3,
      shape: StadiumBorder(side: BorderSide(color: surfaces.cardBorder)),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text(
              'One School Day',
              style: theme.textTheme.labelSmall?.copyWith(
                color: surfaces.mutedInk,
                fontWeight: FontWeight.w700,
              ),
            ),
            const SizedBox(width: 8),
            for (final stop in _stops) ...[
              Tooltip(
                message: stop.hint,
                child: InkWell(
                  borderRadius: BorderRadius.circular(999),
                  onTap:
                      _switching ? null : () => unawaited(_jumpTo(stop.email)),
                  child: Container(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 8,
                      vertical: 4,
                    ),
                    decoration: BoxDecoration(
                      color:
                          stop.email.toLowerCase() ==
                                  widget.currentEmail.toLowerCase()
                              ? scheme.primaryContainer
                              : Colors.transparent,
                      borderRadius: BorderRadius.circular(999),
                    ),
                    child: Text(
                      stop.label,
                      style: theme.textTheme.labelSmall?.copyWith(
                        color:
                            stop.email.toLowerCase() ==
                                    widget.currentEmail.toLowerCase()
                                ? scheme.onPrimaryContainer
                                : scheme.onSurfaceVariant,
                        fontWeight:
                            stop.email.toLowerCase() ==
                                    widget.currentEmail.toLowerCase()
                                ? FontWeight.w700
                                : FontWeight.w500,
                      ),
                    ),
                  ),
                ),
              ),
            ],
            const SizedBox(width: 4),
            IconButton(
              tooltip: 'Dismiss tour pill',
              visualDensity: VisualDensity.compact,
              constraints: const BoxConstraints.tightFor(width: 24, height: 24),
              padding: EdgeInsets.zero,
              iconSize: 14,
              onPressed: () => setState(() => _dismissedForSession = true),
              icon: Icon(Icons.close, color: surfaces.mutedInk),
            ),
          ],
        ),
      ),
    );
  }
}
