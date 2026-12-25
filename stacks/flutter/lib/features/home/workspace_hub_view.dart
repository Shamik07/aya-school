import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

import '../../app/routes.dart';
import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';

final class WorkspaceModuleSpec {
  const WorkspaceModuleSpec({
    required this.title,
    required this.subtitle,
    required this.icon,
    required this.route,
    this.group = 'Daily',
    this.shellTabIndex,
    this.internalOnly = false,
    this.familyHidden = false,
    this.financeOnly = false,
  });

  final String title;
  final String subtitle;
  final IconData icon;
  final String route;
  final String group;
  final int? shellTabIndex;
  final bool internalOnly;
  final bool familyHidden;
  final bool financeOnly;
}

class WorkspaceHubView extends StatefulWidget {
  const WorkspaceHubView({
    this.embedded = false,
    this.authApi,
    this.activeRole,
    this.onSelectShellTab,
    super.key,
  });

  final bool embedded;
  final AuthApi? authApi;
  final AyaRole? activeRole;
  final ValueChanged<int>? onSelectShellTab;

  static const WorkspaceModuleSpec _overviewModule = WorkspaceModuleSpec(
    title: 'Overview',
    subtitle: 'Daily campus snapshot, attendance & notices',
    icon: Icons.dashboard_outlined,
    route: AppRoutes.dashboard,
    group: 'Daily',
  );

  static const WorkspaceModuleSpec _documentVaultModule = WorkspaceModuleSpec(
    title: 'Document Vault',
    subtitle: 'Verified student, family & campus records',
    icon: Icons.folder_copy_outlined,
    route: AppRoutes.home,
    group: 'Daily',
    shellTabIndex: 4,
  );

  static const List<WorkspaceModuleSpec> _coreModules = <WorkspaceModuleSpec>[
    WorkspaceModuleSpec(
      title: 'Fees & Cash Flow',
      subtitle: 'Fee installments, UPI receipts & campus accounts',
      icon: Icons.payments_outlined,
      route: AppRoutes.fees,
      group: 'Admin & Setup',
      financeOnly: true,
    ),
    WorkspaceModuleSpec(
      title: 'Learning Hub',
      subtitle: 'Homework assignments, study library & practice quizzes',
      icon: Icons.menu_book_outlined,
      route: AppRoutes.learning,
      group: 'People & Learning',
      shellTabIndex: 6,
    ),
    WorkspaceModuleSpec(
      title: 'Exams & Coach',
      subtitle: 'Exam schedules, report cards & study goals',
      icon: Icons.quiz_outlined,
      route: AppRoutes.exams,
      group: 'People & Learning',
    ),
    WorkspaceModuleSpec(
      title: '360° Evaluations',
      subtitle: 'Holistic progress & growth reviews across 5 areas',
      icon: Icons.insights_outlined,
      route: AppRoutes.evaluations,
      group: 'People & Learning',
    ),
    WorkspaceModuleSpec(
      title: 'Feedback & Doubts',
      subtitle: 'Class feedback polls & subject doubt Q&A',
      icon: Icons.thumbs_up_down_outlined,
      route: AppRoutes.feedback,
      group: 'People & Learning',
    ),
    WorkspaceModuleSpec(
      title: 'Campus Messages',
      subtitle: 'Direct chats, class groups, doubts & support threads',
      icon: Icons.forum_outlined,
      route: AppRoutes.messages,
      group: 'Daily',
    ),
    WorkspaceModuleSpec(
      title: 'Campus Social & News',
      subtitle: 'Student clubs, campus events, polls & school magazine',
      icon: Icons.groups_outlined,
      route: AppRoutes.campusSocial,
      group: 'People & Learning',
    ),
    WorkspaceModuleSpec(
      title: 'Maps & School Transit',
      subtitle: 'Campus map, bus routes & opt-in child location',
      icon: Icons.directions_bus_outlined,
      route: AppRoutes.transitMap,
      group: 'Daily',
    ),
    WorkspaceModuleSpec(
      title: 'School Microsite',
      subtitle: 'Public campus profile, admissions showcase & gallery',
      icon: Icons.public_outlined,
      route: AppRoutes.guestMicrosite,
      group: 'Admin & Setup',
    ),
    WorkspaceModuleSpec(
      title: 'Leave & Requests',
      subtitle: 'Absence notes, approvals & Counselor well-being',
      icon: Icons.event_available_outlined,
      route: AppRoutes.leaveRequests,
      group: 'Daily',
    ),
    WorkspaceModuleSpec(
      title: 'Campus Ops',
      subtitle: 'Holidays, leave requests, health records & Aya Helpdesk',
      icon: Icons.support_agent_outlined,
      route: AppRoutes.campusOps,
      group: 'Daily',
    ),
    WorkspaceModuleSpec(
      title: 'School Ops',
      subtitle: 'Classes, curriculum structure, directory & approvals',
      icon: Icons.account_tree_outlined,
      route: AppRoutes.schoolOps,
      group: 'Admin & Setup',
      internalOnly: true,
    ),
    WorkspaceModuleSpec(
      title: 'Staff Workflows',
      subtitle: 'Team assignments, checklists & campus project plans',
      icon: Icons.assignment_turned_in_outlined,
      route: AppRoutes.workflows,
      group: 'Admin & Setup',
      internalOnly: true,
    ),
    WorkspaceModuleSpec(
      title: 'Hiring & Applications',
      subtitle: 'Open educator roles, applications & interview tracking',
      icon: Icons.work_outline,
      route: AppRoutes.vacancies,
      group: 'Admin & Setup',
      familyHidden: true,
    ),
    WorkspaceModuleSpec(
      title: 'Alumni Network',
      subtitle: 'Graduation batches, alumni directory & transcripts',
      icon: Icons.school_outlined,
      route: AppRoutes.alumni,
      group: 'People & Learning',
      familyHidden: true,
    ),
    WorkspaceModuleSpec(
      title: 'Settings',
      subtitle: 'Account preferences, role rings & display theme',
      icon: Icons.settings_outlined,
      route: AppRoutes.settings,
      group: 'Admin & Setup',
      shellTabIndex: 7,
    ),
  ];

  static const WorkspaceModuleSpec _familyFeesModule = WorkspaceModuleSpec(
    title: 'School Fees & Receipts',
    subtitle: 'Tuition installments, direct UPI & official receipts',
    icon: Icons.payments_outlined,
    route: AppRoutes.fees,
    group: 'Daily',
  );

  static const WorkspaceModuleSpec _fleetAndRoutesModule = WorkspaceModuleSpec(
    title: 'Fleet & Routes',
    subtitle: 'Bus routes, stops, vehicle safety & live transit map',
    icon: Icons.directions_bus_outlined,
    route: AppRoutes.transitMap,
    group: 'Daily',
  );

  static const WorkspaceModuleSpec _complianceVaultModule = WorkspaceModuleSpec(
    title: 'Compliance & Vault',
    subtitle: 'RTO fitness certificates, permits & expiry alerts',
    icon: Icons.verified_user_outlined,
    route: AppRoutes.home,
    group: 'Daily',
    shellTabIndex: 4,
  );

  static const WorkspaceModuleSpec _admissionsApprovalsModule =
      WorkspaceModuleSpec(
        title: 'Admissions & Approvals',
        subtitle: 'Enrolments, role approvals, directory & class setup',
        icon: Icons.how_to_reg_outlined,
        route: AppRoutes.schoolOps,
        group: 'Admin & Setup',
        internalOnly: true,
      );

  /// Returns role-appropriate campus modules. When [role] is `null`, returns all
  /// modules so standalone unit tests render the complete catalog.
  static List<WorkspaceModuleSpec> modulesForRole(
    AyaRole? role, {
    AyaStaffDepartment? staffDepartment,
    bool includeOverview = true,
    bool includeDocumentVault = false,
  }) {
    final base = <WorkspaceModuleSpec>[
      if (includeOverview) _overviewModule,
      if (includeDocumentVault) _documentVaultModule,
      ..._coreModules,
    ];
    if (role == null) return base;

    if (role == AyaRole.unknown) return const <WorkspaceModuleSpec>[];
    if (role == AyaRole.guest) {
      return base
          .where((m) => m.route == AppRoutes.guestMicrosite)
          .toList(growable: false);
    }
    if (role == AyaRole.teacher) {
      return base
          .where(
            (m) =>
                !m.financeOnly &&
                m.route != AppRoutes.schoolOps &&
                m.route != AppRoutes.workflows &&
                m.route != AppRoutes.vacancies &&
                m.route != AppRoutes.guestMicrosite,
          )
          .toList(growable: false);
    }
    if (role == AyaRole.staff) {
      return switch (staffDepartment) {
        AyaStaffDepartment.accountsFinance => base
            .where(
              (m) =>
                  m.route != AppRoutes.learning &&
                  m.route != AppRoutes.exams &&
                  m.route != AppRoutes.evaluations &&
                  m.route != AppRoutes.feedback &&
                  m.route != AppRoutes.vacancies &&
                  m.route != AppRoutes.alumni,
            )
            .toList(growable: false),
        AyaStaffDepartment.transportCompliance => base
            .where(
              (m) =>
                  !m.financeOnly &&
                  m.route != AppRoutes.learning &&
                  m.route != AppRoutes.exams &&
                  m.route != AppRoutes.evaluations &&
                  m.route != AppRoutes.feedback &&
                  m.route != AppRoutes.vacancies &&
                  m.route != AppRoutes.alumni,
            )
            .map((m) {
              if (m.route == AppRoutes.transitMap) return _fleetAndRoutesModule;
              if (m.shellTabIndex == 4) return _complianceVaultModule;
              return m;
            })
            .toList(growable: false),
        AyaStaffDepartment.hrConfidential => base
            .where(
              (m) =>
                  !m.financeOnly &&
                  m.route != AppRoutes.learning &&
                  m.route != AppRoutes.exams &&
                  m.route != AppRoutes.evaluations &&
                  m.route != AppRoutes.feedback &&
                  m.route != AppRoutes.transitMap,
            )
            .toList(growable: false),
        AyaStaffDepartment.registrar => base
            .where((m) => !m.financeOnly)
            .map(
              (m) =>
                  m.route == AppRoutes.schoolOps
                      ? _admissionsApprovalsModule
                      : m,
            )
            .toList(growable: false),
        _ => base.where((m) => !m.financeOnly).toList(growable: false),
      };
    }
    if (role == AyaRole.trustee) {
      return base
          .where(
            (m) =>
                m.route != AppRoutes.workflows &&
                m.route != AppRoutes.feedback &&
                m.route != AppRoutes.campusSocial &&
                m.route != AppRoutes.transitMap,
          )
          .toList(growable: false);
    }
    if (role == AyaRole.guardian) {
      return base
          .where((m) => !m.internalOnly && !m.familyHidden)
          .map((m) => m.route == AppRoutes.fees ? _familyFeesModule : m)
          .toList(growable: false);
    }
    if (role == AyaRole.student || role == AyaRole.juniorKids) {
      return base
          .where(
            (m) =>
                !m.internalOnly &&
                !m.familyHidden &&
                !m.financeOnly &&
                m.route != AppRoutes.guestMicrosite,
          )
          .toList(growable: false);
    }
    if (role == AyaRole.exStudent) {
      return base
          .where(
            (m) =>
                !m.internalOnly &&
                !m.financeOnly &&
                m.route != AppRoutes.learning &&
                m.route != AppRoutes.exams &&
                m.route != AppRoutes.evaluations &&
                m.route != AppRoutes.feedback &&
                m.route != AppRoutes.leaveRequests &&
                m.route != AppRoutes.transitMap &&
                m.route != AppRoutes.campusOps,
          )
          .toList(growable: false);
    }
    return base;
  }

  @override
  State<WorkspaceHubView> createState() => _WorkspaceHubViewState();
}

class _WorkspaceHubViewState extends State<WorkspaceHubView> {
  final TextEditingController _searchCtrl = TextEditingController();
  String _query = '';

  @override
  void dispose() {
    _searchCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final activeCtx = widget.authApi?.currentSession?.activeContext;
    final effectiveRole = widget.activeRole ?? activeCtx?.role;
    final includeVault =
        effectiveRole != null &&
        effectiveRole != AyaRole.guest &&
        effectiveRole != AyaRole.juniorKids &&
        effectiveRole != AyaRole.unknown;
    final allModules = WorkspaceHubView.modulesForRole(
      effectiveRole,
      staffDepartment: activeCtx?.staffDepartment,
      includeDocumentVault: includeVault,
    );
    final q = _query.trim().toLowerCase();
    final filtered =
        q.isEmpty
            ? allModules
            : allModules
                .where(
                  (m) =>
                      m.title.toLowerCase().contains(q) ||
                      m.subtitle.toLowerCase().contains(q) ||
                      m.group.toLowerCase().contains(q),
                )
                .toList(growable: false);

    const groupOrder = <String>['Daily', 'People & Learning', 'Admin & Setup'];

    void openModule(WorkspaceModuleSpec mod) {
      if (mod.shellTabIndex != null && widget.onSelectShellTab != null) {
        widget.onSelectShellTab!(mod.shellTabIndex!);
        return;
      }
      Navigator.of(context).pushNamed(mod.route);
    }

    return AppPageScaffold(
      appBar: widget.embedded ? null : AppBar(title: const Text('All Tools')),
      title: 'All Tools',
      subtitle: 'Search and open every workspace tool for your role',
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          AppSearchFilterBar(
            controller: _searchCtrl,
            hintText: 'Search tools, classes, notices…',
            onChanged: (val) => setState(() => _query = val),
          ),
          const SizedBox(height: 16),
          if (filtered.isEmpty)
            const AppEmptyState(
              title: 'No matching tools',
              message: 'Try clearing the search query to see all tools.',
              icon: Icons.search_off_outlined,
            )
          else
            for (final group in groupOrder) ...[
              Builder(
                builder: (context) {
                  final items =
                      filtered.where((m) => m.group == group).toList();
                  if (items.isEmpty) return const SizedBox.shrink();
                  return Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      AppSectionHeader(title: group),
                      const SizedBox(height: 8),
                      WorkspaceModuleGrid(
                        modules: items,
                        onOpenModule: openModule,
                      ),
                      const SizedBox(height: 20),
                    ],
                  );
                },
              ),
            ],
        ],
      ),
    );
  }
}

class WorkspaceModuleGrid extends StatelessWidget {
  const WorkspaceModuleGrid({
    required this.modules,
    required this.onOpenModule,
    super.key,
  });

  final List<WorkspaceModuleSpec> modules;
  final ValueChanged<WorkspaceModuleSpec> onOpenModule;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final radius = BorderRadius.circular(16);

    return LayoutBuilder(
      builder: (context, constraints) {
        final cols =
            constraints.maxWidth >= 960
                ? 3
                : constraints.maxWidth >= 600
                ? 2
                : 1;
        final itemWidth = (constraints.maxWidth - (cols - 1) * 10) / cols;
        return Wrap(
          spacing: 10,
          runSpacing: 10,
          children: [
            for (final mod in modules)
              SizedBox(
                width: itemWidth,
                child: DecoratedBox(
                  decoration: BoxDecoration(
                    color: surfaces.card,
                    borderRadius: radius,
                    border: Border.all(color: surfaces.cardBorder),
                    boxShadow: surfaces.cardShadows,
                  ),
                  child: Material(
                    color: Colors.transparent,
                    borderRadius: radius,
                    clipBehavior: Clip.antiAlias,
                    child: InkWell(
                      onTap: () => onOpenModule(mod),
                      child: Padding(
                        padding: const EdgeInsets.all(14),
                        child: Row(
                          children: [
                            DecoratedBox(
                              decoration: BoxDecoration(
                                color: scheme.primaryContainer,
                                borderRadius: BorderRadius.circular(12),
                              ),
                              child: Padding(
                                padding: const EdgeInsets.all(10),
                                child: Icon(
                                  mod.icon,
                                  color: scheme.onPrimaryContainer,
                                ),
                              ),
                            ),
                            const SizedBox(width: 14),
                            Expanded(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  Text(
                                    mod.title,
                                    style: theme.textTheme.titleSmall,
                                    maxLines: 1,
                                    overflow: TextOverflow.ellipsis,
                                  ),
                                  const SizedBox(height: 2),
                                  Text(
                                    mod.subtitle,
                                    style: theme.textTheme.bodySmall?.copyWith(
                                      color: scheme.onSurfaceVariant,
                                    ),
                                    maxLines: 2,
                                    overflow: TextOverflow.ellipsis,
                                  ),
                                ],
                              ),
                            ),
                            Icon(
                              Icons.chevron_right,
                              color: scheme.onSurfaceVariant,
                            ),
                          ],
                        ),
                      ),
                    ),
                  ),
                ),
              ),
          ],
        );
      },
    );
  }
}
