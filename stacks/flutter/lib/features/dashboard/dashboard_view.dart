import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:stacked/stacked.dart';
import 'package:url_launcher/url_launcher.dart';

import '../../app/routes.dart';
import '../../core/auth/auth_api.dart';
import '../../core/auth/role_labels.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';
import '../home/role_nav_config.dart';
import 'dashboard_view_model.dart';

class DashboardView extends StatelessWidget {
  const DashboardView({
    required this.authApi,
    required this.opsApi,
    this.diagnostics = const NoopDiagnostics(),
    this.embedded = false,
    this.onSelectShellTab,
    this.onOpenConnectQr,
    super.key,
  });

  final AuthApi authApi;
  final OpsApi opsApi;
  final Diagnostics diagnostics;
  final bool embedded;
  final ValueChanged<int>? onSelectShellTab;
  final Future<void> Function(BuildContext context)? onOpenConnectQr;

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<DashboardViewModel>.reactive(
      viewModelBuilder: () => DashboardViewModel(authApi, opsApi, diagnostics),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        final data = model.overview;
        final session = authApi.currentSession;
        final isExpanded =
            MediaQuery.sizeOf(context).width >= AyaBreakpoints.expandedMin;
        final greetingName = _greetingName(session?.user.name);
        final hour = DateTime.now().hour;
        final salutation =
            hour < 12
                ? 'Good morning'
                : (hour < 17 ? 'Good afternoon' : 'Good evening');
        final greeting =
            greetingName.isNotEmpty ? '$salutation, $greetingName' : 'Today';
        final humanDate = data == null ? '' : _formatHumanDate(data.date);
        final subtitleText =
            data == null
                ? 'Campus summary and active workflows'
                : (embedded
                    ? '$humanDate · ${data.schoolName}'
                    : '$humanDate · Daily Snapshot');
        return AppPageScaffold(
          maxWidth: isExpanded ? null : AyaBreakpoints.desktopReadingMax,
          appBar: embedded ? null : AppBar(title: const Text('Today')),
          title: embedded ? greeting : (data?.schoolName ?? 'Today'),
          subtitle: subtitleText,
          onRefresh: model.load,
          body:
              model.errorMessage != null
                  ? AppErrorState(
                    title: 'Overview unavailable',
                    message: model.errorMessage!,
                    onRetry: model.load,
                  )
                  : model.isBusy && !model.hasLoaded
                  ? const AppSkeletonList(label: 'Loading overview')
                  : data == null
                  ? const AppEmptyState(
                    title: 'No overview available',
                    message: 'Select a school to view campus KPIs.',
                    icon: Icons.dashboard_outlined,
                  )
                  : _DashboardBody(
                    data: data,
                    session: session,
                    onSelectShellTab: onSelectShellTab,
                    onOpenConnectQr:
                        onOpenConnectQr == null
                            ? null
                            : () => unawaited(onOpenConnectQr!(context)),
                    onOpenRoute:
                        (route) => Navigator.of(context).pushNamed(route),
                  ),
        );
      },
    );
  }
}

class _DashboardBody extends StatefulWidget {
  const _DashboardBody({
    required this.data,
    required this.session,
    required this.onOpenRoute,
    this.onSelectShellTab,
    this.onOpenConnectQr,
  });

  final DashboardOverview data;
  final Session? session;
  final ValueChanged<String> onOpenRoute;
  final ValueChanged<int>? onSelectShellTab;
  final VoidCallback? onOpenConnectQr;

  @override
  State<_DashboardBody> createState() => _DashboardBodyState();
}

class _DashboardBodyState extends State<_DashboardBody> {
  String _queueFilter = 'all';
  String _pulseFilter = 'all';
  int _selectedQueueIndex = 0;
  _ActionQueueItem? _inspectedItem;
  bool _showWhatsappPreview = false;
  bool _quickStartDismissed = false;
  bool? _quickStartExpandedOverride;

  DashboardOverview get data => widget.data;
  Session? get session => widget.session;
  ValueChanged<String> get onOpenRoute => widget.onOpenRoute;
  ValueChanged<int>? get onSelectShellTab => widget.onSelectShellTab;

  @override
  void didUpdateWidget(covariant _DashboardBody oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.session?.activeContext.role !=
            widget.session?.activeContext.role ||
        oldWidget.session?.activeContext.staffDepartment !=
            widget.session?.activeContext.staffDepartment) {
      _queueFilter = 'all';
      _pulseFilter = 'all';
      _selectedQueueIndex = 0;
    }
  }

  static String _plural(int n, String one, String many) =>
      '$n ${n == 1 ? one : many}';

  static String _formatNoticeAudience(String rawTarget) {
    final normalized = rawTarget.trim().toLowerCase();
    return switch (normalized) {
      'division' => 'Grade 5-A',
      'school' => 'All School',
      'class' => 'Class Notice',
      'teacher' || 'teachers' => 'Educators',
      'staff' => 'Office Staff',
      'guardian' || 'parent' || 'parents' => 'Parents',
      '' => 'Campus Notice',
      _ => '${normalized[0].toUpperCase()}${normalized.substring(1)}',
    };
  }

  /// Strict RBAC gate: Executive visual pulse strip is shown only for
  /// Principal, School Admin, Trustee, and Accounts staff.
  bool get _showExecutivePulse {
    final active = session?.activeContext;
    if (active == null) return false;
    return switch (active.role) {
      AyaRole.principal ||
      AyaRole.schoolAdmin ||
      AyaRole.trustee ||
      AyaRole.mainAdmin => true,
      AyaRole.staff =>
        active.staffDepartment == AyaStaffDepartment.accountsFinance,
      _ => false,
    };
  }

  /// Strict RBAC gate: Teacher, Student, non-Accounts Staff, ExStudent, and
  /// JuniorKids never see school finance/overdue fees metrics.
  bool get _canSeeFinance {
    final active = session?.activeContext;
    if (active == null) return false;
    return switch (active.role) {
      AyaRole.schoolAdmin ||
      AyaRole.principal ||
      AyaRole.trustee ||
      AyaRole.guardian ||
      AyaRole.mainAdmin => true,
      AyaRole.staff =>
        active.staffDepartment == AyaStaffDepartment.accountsFinance,
      _ => false,
    };
  }

  String _attendanceSubtitle(DashboardKpis kpis) {
    final active = session?.activeContext;
    if (active != null &&
        (active.role == AyaRole.guardian || active.role == AyaRole.student)) {
      final child = session?.activeChild;
      if (child != null) {
        return child.subtitle.isNotEmpty
            ? '${child.fullName} • ${child.subtitle}'
            : child.fullName;
      }
      final studentName = session?.activeStudentName;
      if (studentName != null && studentName.isNotEmpty) {
        return '$studentName • Personal attendance';
      }
      return 'Personal attendance record';
    }
    return _plural(kpis.studentsTotal, 'enrolled student', 'enrolled students');
  }

  static String _formatInr(num amount) {
    final rounded = amount.round();
    final negative = rounded < 0;
    final digits = rounded.abs().toString();
    if (digits.length <= 3) {
      return '${negative ? '-₹' : '₹'}$digits';
    }
    final lastThree = digits.substring(digits.length - 3);
    var rest = digits.substring(0, digits.length - 3);
    final groups = <String>[];
    while (rest.length > 2) {
      groups.insert(0, rest.substring(rest.length - 2));
      rest = rest.substring(0, rest.length - 2);
    }
    if (rest.isNotEmpty) {
      groups.insert(0, rest);
    }
    return '${negative ? '-₹' : '₹'}${groups.join(',')},$lastThree';
  }

  void _openAttendanceOrRoute() {
    if (onSelectShellTab != null) {
      onSelectShellTab!(ShellTab.attendance);
    } else {
      onOpenRoute(AppRoutes.home);
    }
  }

  void _openTimetableOrRoute() {
    if (onSelectShellTab != null) {
      onSelectShellTab!(ShellTab.timetable);
    } else {
      onOpenRoute(AppRoutes.home);
    }
  }

  void _openNoticesOrRoute() {
    if (onSelectShellTab != null) {
      onSelectShellTab!(ShellTab.notices);
    } else {
      onOpenRoute(AppRoutes.home);
    }
  }

  void _openLearningOrRoute() {
    if (onSelectShellTab != null) {
      onSelectShellTab!(ShellTab.learning);
    } else {
      onOpenRoute(AppRoutes.learning);
    }
  }

  _MorningFocusSpec _resolveMorningFocus(DashboardKpis kpis) {
    final active = session?.activeContext;
    final role = active?.role;

    if (role == AyaRole.guardian) {
      final childName = session?.activeStudentName ?? 'Student';
      if (kpis.pendingFeesCount > 0) {
        return _MorningFocusSpec(
          icon: Icons.family_restroom_outlined,
          title: '$childName • Today\'s updates',
          subtitle:
              '${_plural(kpis.pendingFeesCount, 'fee item', 'fee items')} awaiting payment (${AyaLabels.formatIndianCurrency(kpis.pendingFeesAmount)}).',
          actionLabel: 'Pay Fees',
          onAction: () => onOpenRoute(AppRoutes.fees),
        );
      }
      return _MorningFocusSpec(
        icon: Icons.family_restroom_outlined,
        title: '$childName • All caught up',
        subtitle:
            '${_plural(kpis.pendingAssignments, 'open homework task', 'open homework tasks')} • ${_plural(kpis.activeNotices, 'active notice', 'active notices')}.',
        actionLabel: 'Open Daily Pulse',
        onAction: _openLearningOrRoute,
      );
    }

    if (role == AyaRole.student) {
      final studentName =
          session?.activeStudentName ?? session?.user.name ?? 'Student';
      return _MorningFocusSpec(
        icon: Icons.menu_book_outlined,
        title: '$studentName • Today\'s study focus',
        subtitle:
            '${_plural(kpis.pendingAssignments, 'open homework task', 'open homework tasks')} • ${_plural(kpis.activeNotices, 'notice', 'notices')}.',
        actionLabel: 'Open Homework',
        onAction: _openLearningOrRoute,
      );
    }

    if (role == AyaRole.teacher) {
      if (kpis.attendanceTodayTotal == 0) {
        return _MorningFocusSpec(
          icon: Icons.fact_check_outlined,
          title: 'Roll call not marked yet',
          subtitle:
              'Mark today\'s class attendance before lessons get underway.',
          actionLabel: 'Mark Roll Call',
          onAction: _openAttendanceOrRoute,
        );
      }
      return _MorningFocusSpec(
        icon: Icons.co_present_outlined,
        title:
            'Roll call recorded (${kpis.attendanceTodayPresent}/${kpis.attendanceTodayTotal} present)',
        subtitle:
            '${_plural(kpis.timetablePeriodsToday, 'class', 'classes')} today • ${_plural(kpis.pendingAssignments, 'open homework task', 'open homework tasks')}.',
        actionLabel: 'Mark Roll Call',
        onAction: _openAttendanceOrRoute,
      );
    }

    if (role == AyaRole.staff) {
      final dept = active?.staffDepartment;
      if (dept == AyaStaffDepartment.accountsFinance) {
        return _MorningFocusSpec(
          icon: Icons.payments_outlined,
          title:
              '${_plural(kpis.pendingFeesCount, 'fee item', 'fee items')} awaiting reconciliation',
          subtitle:
              'Pending receivables ${AyaLabels.formatIndianCurrency(kpis.pendingFeesAmount)} across active student ledgers.',
          actionLabel: 'Review Pending Dues',
          onAction: () => onOpenRoute(AppRoutes.fees),
        );
      }
      if (dept == AyaStaffDepartment.hrConfidential) {
        return _MorningFocusSpec(
          icon: Icons.badge_outlined,
          title: 'HR Office • Hiring & Leave',
          subtitle:
              '${_plural(kpis.pendingRequests, 'leave request', 'leave requests')} open • ${_plural(kpis.activeNotices, 'active notice', 'active notices')}.',
          actionLabel: 'Open Hiring & Leave',
          onAction: () => onOpenRoute(AppRoutes.workflows),
        );
      }
      if (dept == AyaStaffDepartment.transportCompliance) {
        return _MorningFocusSpec(
          icon: Icons.directions_bus_outlined,
          title: 'Transport • Fleet & Compliance',
          subtitle:
              '${_plural(kpis.pendingRequests, 'active alert', 'active alerts')} • check upcoming fitness & permit renewals.',
          actionLabel: 'Check Expiring Docs',
          onAction: () => onOpenRoute(AppRoutes.schoolOps),
        );
      }
      return _MorningFocusSpec(
        icon: Icons.assignment_turned_in_outlined,
        title: 'Registrar • Pending Approvals',
        subtitle:
            '${_plural(kpis.pendingRequests, 'approval request', 'approval requests')} open • ${_plural(kpis.activeNotices, 'active notice', 'active notices')}.',
        actionLabel: 'Review Approvals',
        onAction: () => onOpenRoute(AppRoutes.campusOps),
      );
    }

    if (role == AyaRole.exStudent) {
      return _MorningFocusSpec(
        icon: Icons.workspace_premium_outlined,
        title: 'Welcome back to ${data.schoolName}',
        subtitle:
            'Download verified transcripts, certificates, and view alumni updates.',
        actionLabel: 'Download Certificates',
        onAction: () => onOpenRoute(AppRoutes.alumni),
      );
    }

    if (role == AyaRole.trustee) {
      return _MorningFocusSpec(
        icon: Icons.account_balance_outlined,
        title: 'Trustee Governance Snapshot',
        subtitle:
            '${kpis.attendanceTodayPresent}/${kpis.attendanceTodayTotal} present • ${AyaLabels.formatIndianCurrency(kpis.pendingFeesAmount)} pending receivables.',
        actionLabel: 'Review Approvals',
        onAction: () => onOpenRoute(AppRoutes.campusOps),
      );
    }

    if (kpis.attendanceTodayTotal == 0) {
      return _MorningFocusSpec(
        icon: Icons.fact_check_outlined,
        title: 'Roll call not marked yet',
        subtitle:
            'Check today\'s division attendance and ${_plural(kpis.pendingRequests, 'campus request', 'campus requests')}.',
        actionLabel: 'Review Approvals',
        onAction: () => onOpenRoute(AppRoutes.campusOps),
      );
    }
    if (kpis.pendingRequests > 0) {
      return _MorningFocusSpec(
        icon: Icons.approval_outlined,
        title:
            '${_plural(kpis.pendingRequests, 'campus request', 'campus requests')} awaiting review',
        subtitle:
            '${kpis.attendanceTodayPresent}/${kpis.attendanceTodayTotal} students marked present across ${data.schoolName} today.',
        actionLabel: 'Review Approvals',
        onAction: () => onOpenRoute(AppRoutes.campusOps),
      );
    }
    return _MorningFocusSpec(
      icon: Icons.verified_outlined,
      title: 'Campus operations are on track today',
      subtitle:
          '${kpis.attendanceTodayPresent}/${kpis.attendanceTodayTotal} students present • ${_plural(kpis.activeNotices, 'active notice', 'active notices')}.',
      actionLabel: 'Review Approvals',
      onAction: () => onOpenRoute(AppRoutes.campusOps),
    );
  }

  List<(String, String)> _queueFiltersForRole(bool showFinance) {
    final active = session?.activeContext;
    final role = active?.role;
    return switch (role) {
      AyaRole.teacher => const <(String, String)>[
        ('all', 'All'),
        ('roll', 'Roll Call'),
        ('grading', 'Grading'),
        ('requests', 'Requests'),
      ],
      AyaRole.guardian => <(String, String)>[
        ('all', 'All'),
        ('homework', 'Homework'),
        ('notices', 'Notices'),
        if (showFinance) ('overdue', 'Fees'),
      ],
      AyaRole.student => const <(String, String)>[
        ('all', 'All'),
        ('homework', 'Homework'),
        ('exams', 'Exams'),
        ('notices', 'Notices'),
      ],
      AyaRole.staff
          when active?.staffDepartment != AyaStaffDepartment.accountsFinance =>
        const <(String, String)>[
          ('all', 'All'),
          ('queue', 'Queue'),
          ('notices', 'Notices'),
          ('compliance', 'Compliance'),
        ],
      AyaRole.exStudent => const <(String, String)>[
        ('all', 'All'),
        ('notices', 'Notices'),
        ('events', 'Events'),
      ],
      _ => <(String, String)>[
        ('all', 'All'),
        ('approvals', 'Approvals'),
        ('absentees', 'Absentees'),
        if (showFinance) ('overdue', 'Overdue'),
      ],
    };
  }

  List<_ActionQueueItem> _buildActionQueue(
    DashboardKpis kpis,
    bool showFinance, {
    bool ignoreFilter = false,
  }) {
    final active = session?.activeContext;
    final role = active?.role;
    final isTeacher = role == AyaRole.teacher;
    final isGuardian = role == AyaRole.guardian;
    final isStudent = role == AyaRole.student;
    final isLeadership =
        role == AyaRole.principal ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.trustee ||
        role == AyaRole.mainAdmin;
    final isNonFinanceStaff =
        role == AyaRole.staff &&
        active?.staffDepartment != AyaStaffDepartment.accountsFinance;
    final isAlumni = role == AyaRole.exStudent;
    final showRollCallItem = isTeacher || isLeadership;
    final showHomeworkItems = isTeacher || isStudent || isGuardian;

    final items = <_ActionQueueItem>[
      if (showRollCallItem)
        _ActionQueueItem(
          id: 'roll',
          category: isTeacher ? 'roll' : 'absentees',
          icon: Icons.fact_check_outlined,
          title:
              kpis.attendanceTodayTotal == 0
                  ? 'Roll call not marked yet'
                  : (kpis.studentsTotal > kpis.attendanceTodayTotal
                      ? 'Roll call (${kpis.attendanceTodayTotal} of ${kpis.studentsTotal} marked)'
                      : 'Roll call (${kpis.attendanceTodayPresent} of ${kpis.attendanceTodayTotal} present)'),
          subtitle:
              kpis.attendanceTodayTotal == 0
                  ? 'Quick attendance: mark only who is absent'
                  : (kpis.studentsTotal > kpis.attendanceTodayTotal
                      ? '${kpis.studentsTotal - kpis.attendanceTodayTotal} remaining today'
                      : _attendanceSubtitle(kpis)),
          status:
              kpis.attendanceTodayTotal == 0
                  ? 'Not marked'
                  : (kpis.studentsTotal > kpis.attendanceTodayTotal
                      ? 'In progress'
                      : ((kpis.attendanceTodayTotal -
                                  kpis.attendanceTodayPresent) >
                              0
                          ? '${kpis.attendanceTodayTotal - kpis.attendanceTodayPresent} absent'
                          : 'All present')),
          ctaLabel: 'Open',
          isUrgent:
              kpis.attendanceTodayTotal == 0 ||
              kpis.studentsTotal > kpis.attendanceTodayTotal,
          onTap: _openAttendanceOrRoute,
        ),
      if (kpis.pendingRequests > 0 && !isStudent && !isGuardian && !isAlumni)
        _ActionQueueItem(
          id: 'requests',
          category:
              isTeacher
                  ? 'requests'
                  : (isNonFinanceStaff ? 'queue' : 'approvals'),
          icon: Icons.approval_outlined,
          title: _plural(
            kpis.pendingRequests,
            'leave request',
            'leave requests',
          ),
          subtitle: 'Awaiting your review',
          status: 'Pending',
          ctaLabel: 'Review',
          isUrgent: true,
          onTap: () => onOpenRoute(AppRoutes.campusOps),
        ),
      if (showHomeworkItems)
        for (final assign in data.recentAssignments)
          _ActionQueueItem(
            id: 'assign-${assign.assignmentId}',
            category: isTeacher ? 'grading' : 'homework',
            icon: Icons.assignment_outlined,
            title: assign.title,
            subtitle:
                assign.expiryDate.isNotEmpty
                    ? 'Due ${AyaLabels.formatIndianDate(assign.expiryDate, fallback: _formatShortDate(assign.expiryDate))}'
                    : 'Open homework assignment',
            status: 'Open',
            ctaLabel: isTeacher ? 'Grade' : 'View',
            isUrgent: false,
            onTap: _openLearningOrRoute,
          ),
      if (isStudent)
        _ActionQueueItem(
          id: 'exams-study',
          category: 'exams',
          icon: Icons.quiz_outlined,
          title: 'Upcoming exams & study goals',
          subtitle: 'Review exam dates and practice topics',
          status: 'Ready',
          ctaLabel: 'Open',
          isUrgent: false,
          onTap: () => onOpenRoute(AppRoutes.exams),
        ),
      if (isGuardian || isStudent || isNonFinanceStaff || isAlumni)
        for (final notice in data.recentNotices.take(2))
          _ActionQueueItem(
            id: 'notice-${notice.notifyId}',
            category: 'notices',
            icon: Icons.campaign_outlined,
            title: notice.title,
            subtitle: 'Notice • ${_formatNoticeAudience(notice.targetType)}',
            status: 'Notice',
            ctaLabel: 'Read',
            isUrgent: false,
            onTap: () => onOpenRoute(AppRoutes.home),
          ),
      if (isAlumni && kpis.upcomingHolidays > 0)
        _ActionQueueItem(
          id: 'alumni-events',
          category: 'events',
          icon: Icons.event_outlined,
          title: 'Alumni directory & campus events',
          subtitle: '${kpis.upcomingHolidays} upcoming calendar items',
          status: 'Live',
          ctaLabel: 'Explore',
          isUrgent: false,
          onTap: () => onOpenRoute(AppRoutes.alumni),
        ),
      if (showFinance && kpis.pendingFeesCount > 0)
        _ActionQueueItem(
          id: 'fees',
          category: 'overdue',
          icon: Icons.payments_outlined,
          title:
              '${_plural(kpis.pendingFeesCount, 'fee reminder', 'fee reminders')} (${_formatInr(kpis.pendingFeesAmount)})',
          subtitle: 'Pending fee receivables',
          status: 'Due',
          ctaLabel: isGuardian ? 'Pay' : 'Remind',
          isUrgent: true,
          onTap: () => onOpenRoute(AppRoutes.fees),
        ),
    ];

    if (role == AyaRole.trustee) {
      final readOnlyItems = [
        for (final item in items)
          _ActionQueueItem(
            id: item.id,
            category: item.category,
            icon: item.icon,
            title: item.title,
            subtitle: item.subtitle,
            status: item.status,
            ctaLabel: 'View',
            isUrgent: false,
            onTap: item.onTap,
          ),
      ];
      if (ignoreFilter || _queueFilter == 'all') return readOnlyItems;
      return readOnlyItems
          .where((item) => item.category == _queueFilter)
          .toList();
    }

    if (ignoreFilter || _queueFilter == 'all') return items;
    return items.where((item) => item.category == _queueFilter).toList();
  }

  List<_CompactKpiSpec> _buildKpiSpecs(DashboardKpis kpis, bool showFinance) {
    final role = session?.activeContext.role;
    if (role == AyaRole.exStudent) {
      return <_CompactKpiSpec>[
        _CompactKpiSpec(
          label: 'Active Notices',
          value: '${kpis.activeNotices}',
          deltaLabel: 'Live',
          deltaTone: AppStatusTone.primary,
          icon: Icons.campaign_outlined,
          onTap: _openNoticesOrRoute,
        ),
        _CompactKpiSpec(
          label: 'Upcoming Events',
          value: '${kpis.upcomingHolidays}',
          deltaLabel: 'Calendar',
          deltaTone: AppStatusTone.neutral,
          icon: Icons.event_outlined,
          onTap: () => onOpenRoute(AppRoutes.alumni),
        ),
        _CompactKpiSpec(
          label: 'Alumni Vault',
          value: 'Ready',
          deltaLabel: 'Verified',
          deltaTone: AppStatusTone.positive,
          icon: Icons.workspace_premium_outlined,
          onTap: () => onOpenRoute(AppRoutes.alumni),
        ),
      ];
    }
    if (role == AyaRole.staff) {
      final dept = session?.activeContext.staffDepartment;
      final isAccounts = dept == AyaStaffDepartment.accountsFinance;
      return <_CompactKpiSpec>[
        if (isAccounts)
          _CompactKpiSpec(
            label: 'Pending Fees',
            value: _formatInr(kpis.pendingFeesAmount),
            deltaLabel:
                kpis.pendingFeesCount > 0
                    ? '${kpis.pendingFeesCount} due'
                    : 'Clear',
            deltaTone:
                kpis.pendingFeesCount > 0
                    ? AppStatusTone.warning
                    : AppStatusTone.primary,
            icon: Icons.payments_outlined,
            urgent: kpis.pendingFeesCount > 0,
            onTap: () => onOpenRoute(AppRoutes.fees),
          ),
        _CompactKpiSpec(
          label: 'Requests',
          value: '${kpis.pendingRequests}',
          deltaLabel: kpis.pendingRequests > 0 ? 'Pending' : 'Clear',
          deltaTone:
              kpis.pendingRequests > 0
                  ? AppStatusTone.warning
                  : AppStatusTone.neutral,
          icon: Icons.approval_outlined,
          urgent: kpis.pendingRequests > 0,
          onTap: () => onOpenRoute(AppRoutes.campusOps),
        ),
        _CompactKpiSpec(
          label: 'Active Notices',
          value: '${kpis.activeNotices}',
          deltaLabel: 'Live',
          deltaTone: AppStatusTone.neutral,
          icon: Icons.campaign_outlined,
          onTap: _openNoticesOrRoute,
        ),
        _CompactKpiSpec(
          label: 'Holidays',
          value: '${kpis.upcomingHolidays}',
          deltaLabel: 'Upcoming',
          deltaTone: AppStatusTone.positive,
          icon: Icons.event_outlined,
          onTap: () => onOpenRoute(AppRoutes.campusOps),
        ),
      ];
    }
    final showRequests =
        role != AyaRole.student &&
        role != AyaRole.guardian &&
        role != AyaRole.exStudent;
    return <_CompactKpiSpec>[
      _CompactKpiSpec(
        label: 'Attendance',
        value: '${kpis.attendanceTodayPresent}/${kpis.attendanceTodayTotal}',
        deltaLabel:
            kpis.attendanceTodayTotal == 0
                ? 'Not marked'
                : ((kpis.attendanceTodayTotal - kpis.attendanceTodayPresent) > 0
                    ? '${kpis.attendanceTodayTotal - kpis.attendanceTodayPresent} absent'
                    : 'All present'),
        deltaTone:
            kpis.attendanceTodayTotal == 0
                ? AppStatusTone.error
                : AppStatusTone.primary,
        icon: Icons.fact_check_outlined,
        urgent: kpis.attendanceTodayTotal == 0,
        onTap: _openAttendanceOrRoute,
      ),
      if (showFinance)
        _CompactKpiSpec(
          label: 'Pending Fees',
          value: _formatInr(kpis.pendingFeesAmount),
          deltaLabel:
              kpis.pendingFeesCount > 0
                  ? '${kpis.pendingFeesCount} due'
                  : 'Clear',
          deltaTone:
              kpis.pendingFeesCount > 0
                  ? AppStatusTone.error
                  : AppStatusTone.primary,
          icon: Icons.payments_outlined,
          urgent: kpis.pendingFeesCount > 0,
          onTap: () => onOpenRoute(AppRoutes.fees),
        )
      else
        _CompactKpiSpec(
          label: 'Classes Today',
          value: '${kpis.timetablePeriodsToday}',
          deltaLabel: 'Today',
          deltaTone: AppStatusTone.neutral,
          icon: Icons.schedule_outlined,
          onTap: _openTimetableOrRoute,
        ),
      _CompactKpiSpec(
        label:
            role == AyaRole.guardian || role == AyaRole.student
                ? 'Homework'
                : 'Assignments',
        value: '${kpis.pendingAssignments}',
        deltaLabel: kpis.pendingAssignments > 0 ? 'Open' : 'Done',
        deltaTone:
            kpis.pendingAssignments > 0
                ? AppStatusTone.warning
                : AppStatusTone.neutral,
        icon: Icons.assignment_outlined,
        onTap: _openLearningOrRoute,
      ),
      if (showRequests)
        _CompactKpiSpec(
          label: 'Requests',
          value: '${kpis.pendingRequests}',
          deltaLabel: kpis.pendingRequests > 0 ? 'Pending' : 'Clear',
          deltaTone:
              kpis.pendingRequests > 0
                  ? AppStatusTone.warning
                  : AppStatusTone.neutral,
          icon: Icons.approval_outlined,
          urgent: kpis.pendingRequests > 0,
          onTap: () => onOpenRoute(AppRoutes.campusOps),
        )
      else
        _CompactKpiSpec(
          label: 'Active Notices',
          value: '${kpis.activeNotices}',
          deltaLabel: 'Live',
          deltaTone: AppStatusTone.neutral,
          icon: Icons.campaign_outlined,
          onTap: _openNoticesOrRoute,
        ),
    ];
  }

  List<AyaHighlightItem> _buildHighlightItems(
    DashboardKpis kpis,
    bool showFinance,
  ) {
    final role = session?.activeContext.role;
    final showRequests =
        role != AyaRole.student &&
        role != AyaRole.guardian &&
        role != AyaRole.exStudent;
    return <AyaHighlightItem>[
      AyaHighlightItem(
        id: 'roll',
        label:
            kpis.attendanceTodayTotal == 0
                ? 'Roll Call Due'
                : 'Check-in ${kpis.attendanceTodayPresent}/${kpis.attendanceTodayTotal}',
        icon: Icons.fact_check_outlined,
        tone:
            kpis.attendanceTodayTotal == 0
                ? AyaHighlightTone.urgent
                : AyaHighlightTone.positive,
        isLive: true,
        onTap: _openAttendanceOrRoute,
      ),
      if (kpis.timetablePeriodsToday > 0)
        AyaHighlightItem(
          id: 'classes',
          label: '${kpis.timetablePeriodsToday} Classes',
          icon: Icons.schedule_outlined,
          tone: AyaHighlightTone.primary,
          onTap: _openTimetableOrRoute,
        ),
      if (kpis.pendingAssignments > 0)
        AyaHighlightItem(
          id: 'homework',
          label: '${kpis.pendingAssignments} Homework',
          icon: Icons.assignment_outlined,
          tone: AyaHighlightTone.warning,
          onTap: _openLearningOrRoute,
        ),
      if (showRequests && kpis.pendingRequests > 0)
        AyaHighlightItem(
          id: 'requests',
          label: '${kpis.pendingRequests} Requests',
          icon: Icons.approval_outlined,
          tone: AyaHighlightTone.urgent,
          onTap: () => onOpenRoute(AppRoutes.campusOps),
        ),
      if (showFinance && kpis.pendingFeesCount > 0)
        AyaHighlightItem(
          id: 'fees',
          label: '${kpis.pendingFeesCount} Fees Due',
          icon: Icons.payments_outlined,
          tone: AyaHighlightTone.urgent,
          onTap: () => onOpenRoute(AppRoutes.fees),
        ),
      if (kpis.upcomingHolidays > 0)
        AyaHighlightItem(
          id: 'holidays',
          label: _plural(kpis.upcomingHolidays, 'Holiday', 'Holidays'),
          icon: Icons.event_outlined,
          tone: AyaHighlightTone.positive,
          onTap: () => onOpenRoute(AppRoutes.campusOps),
        ),
    ];
  }

  _DailyPulseSpec _buildDailyPulse(DashboardKpis kpis, bool showFinance) {
    final active = session?.activeContext;
    final role = active?.role;
    final schoolName = data.schoolName;
    if (role == AyaRole.guardian) {
      final childName = session?.activeStudentName ?? 'Student';
      final feeBit =
          showFinance
              ? (kpis.pendingFeesCount > 0
                  ? '${_formatInr(kpis.pendingFeesAmount)} fees due'
                  : 'Fees clear')
              : null;
      final summary = [
        '$childName • ${kpis.attendanceTodayPresent}/${kpis.attendanceTodayTotal} present',
        '${kpis.pendingAssignments} homework due',
        if (feeBit != null) feeBit,
      ].join(' • ');
      return _DailyPulseSpec(
        headline: 'Parent Digest',
        summary: summary,
        whatsappText: 'Aya Daily Pulse ($schoolName - ${data.date}): $summary.',
        canCopyWhatsapp: true,
      );
    }
    if (role == AyaRole.teacher) {
      final summary =
          'Roll call ${kpis.attendanceTodayPresent}/${kpis.attendanceTodayTotal} present • ${kpis.timetablePeriodsToday} classes today • ${kpis.pendingAssignments} homework open';
      return _DailyPulseSpec(
        headline: 'Educator Brief',
        summary: summary,
        whatsappText: 'Aya Daily Pulse ($schoolName - ${data.date}): $summary.',
        canCopyWhatsapp: true,
      );
    }
    if (role == AyaRole.student) {
      final summary =
          '${kpis.timetablePeriodsToday} classes today • ${kpis.pendingAssignments} homework due • ${kpis.activeNotices} active notices';
      return _DailyPulseSpec(
        headline: 'Study Brief',
        summary: summary,
        whatsappText: summary,
        canCopyWhatsapp: false,
      );
    }
    if (role == AyaRole.staff) {
      final summary =
          '${active?.roleBadgeLabel ?? 'Office'} • ${kpis.pendingRequests} requests • ${kpis.activeNotices} notices';
      return _DailyPulseSpec(
        headline: 'Office Brief',
        summary: summary,
        whatsappText: summary,
        canCopyWhatsapp: false,
      );
    }
    final summary =
        '${kpis.attendanceTodayPresent}/${kpis.attendanceTodayTotal} present • ${kpis.pendingRequests} pending requests • ${kpis.activeNotices} active notices';
    return _DailyPulseSpec(
      headline: 'Campus Health',
      summary: summary,
      whatsappText: 'Aya Daily Pulse ($schoolName - ${data.date}): $summary.',
      canCopyWhatsapp: false,
    );
  }

  Future<bool> _copyWhatsappSummary(BuildContext context, String text) async {
    try {
      await Clipboard.setData(ClipboardData(text: text));
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('WhatsApp summary copied to clipboard')),
        );
      }
      return true;
    } catch (_) {
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(
            content: Text('Could not copy summary. Please try again.'),
          ),
        );
      }
      return false;
    }
  }

  bool _isTyping() {
    final ctx = FocusManager.instance.primaryFocus?.context;
    if (ctx == null) return false;
    return ctx.widget is EditableText ||
        ctx.findAncestorWidgetOfExactType<EditableText>() != null;
  }

  List<_Day1Step> _day1StepsForRole(DashboardKpis kpis) {
    final role = session?.activeContext.role;
    if (role == null) return const <_Day1Step>[];
    final openQr =
        widget.onOpenConnectQr ?? () => onOpenRoute(AppRoutes.settings);
    return switch (role) {
      AyaRole.schoolAdmin || AyaRole.principal => <_Day1Step>[
        _Day1Step(
          title: 'Import 1 pilot class (UDISE+ / CSV)',
          subtitle:
              'Start small with one class before importing the full school.',
          ctaLabel: 'Open Import',
          done: kpis.studentsTotal > 0,
          onTap: () => onOpenRoute(AppRoutes.schoolOps),
        ),
        _Day1Step(
          title: 'Print or share School Connect QR',
          subtitle: 'Staff & parents scan once to connect — zero app rebuild.',
          ctaLabel: 'Open QR',
          done: false,
          onTap: openQr,
        ),
        _Day1Step(
          title: 'Verify today’s first attendance',
          subtitle: 'Confirm morning roll call appears under today’s date.',
          ctaLabel: 'Attendance',
          done: kpis.attendanceTodayTotal > 0,
          onTap: _openAttendanceOrRoute,
        ),
      ],
      AyaRole.teacher => <_Day1Step>[
        _Day1Step(
          title: 'Take today’s 10-second roll call',
          subtitle: 'Tap only absent students and save.',
          ctaLabel: 'Roll Call',
          done: kpis.attendanceTodayTotal > 0,
          onTap: _openAttendanceOrRoute,
        ),
        _Day1Step(
          title: 'Share a class notice or homework',
          subtitle: 'Keep families in sync without group-chat clutter.',
          ctaLabel: 'Notices',
          done: kpis.activeNotices > 0,
          onTap: () {
            if (onSelectShellTab != null) {
              onSelectShellTab!(ShellTab.notices);
            } else {
              onOpenRoute(AppRoutes.home);
            }
          },
        ),
        _Day1Step(
          title: 'Check today’s timetable',
          subtitle: 'See your periods and class room schedule.',
          ctaLabel: 'Timetable',
          done: kpis.timetablePeriodsToday > 0,
          onTap: () {
            if (onSelectShellTab != null) {
              onSelectShellTab!(ShellTab.timetable);
            } else {
              onOpenRoute(AppRoutes.home);
            }
          },
        ),
      ],
      AyaRole.guardian => <_Day1Step>[
        _Day1Step(
          title: 'Read today’s school notices',
          subtitle: 'Stay updated on homework, circulars, and school days.',
          ctaLabel: 'Notices',
          done: kpis.activeNotices > 0,
          onTap: () {
            if (onSelectShellTab != null) {
              onSelectShellTab!(ShellTab.notices);
            } else {
              onOpenRoute(AppRoutes.home);
            }
          },
        ),
        _Day1Step(
          title: 'Check direct UPI fee ledger (₹0 fee)',
          subtitle:
              'Pay school fees directly with instant tamper-evident receipts.',
          ctaLabel: 'Fees',
          done: kpis.pendingFeesCount == 0,
          onTap: () => onOpenRoute(AppRoutes.fees),
        ),
        _Day1Step(
          title: 'Link another family device via QR',
          subtitle: 'Sign in on a second parent phone in 10 seconds.',
          ctaLabel: 'Device QR',
          done: false,
          onTap: openQr,
        ),
      ],
      _ => const <_Day1Step>[],
    };
  }

  Widget _buildDay1QuickStartBanner(BuildContext context, DashboardKpis kpis) {
    if (_quickStartDismissed) return const SizedBox.shrink();
    final steps = _day1StepsForRole(kpis);
    if (steps.isEmpty) return const SizedBox.shrink();
    final completed = steps.where((s) => s.done).length;
    final role = session?.activeContext.role;
    final isFreshAdminSchool =
        (role == AyaRole.schoolAdmin || role == AyaRole.principal) &&
        kpis.studentsTotal == 0;
    final expanded = _quickStartExpandedOverride ?? isFreshAdminSchool;
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);

    return Padding(
      padding: const EdgeInsets.only(bottom: 14),
      child: Container(
        decoration: BoxDecoration(
          color: surfaces.card,
          borderRadius: BorderRadius.circular(14),
          border: Border.all(color: surfaces.cardBorder),
        ),
        padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 10),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              children: [
                Icon(
                  Icons.rocket_launch_outlined,
                  size: 17,
                  color: scheme.primary,
                ),
                const SizedBox(width: 8),
                Expanded(
                  child: Text(
                    isFreshAdminSchool
                        ? 'School Quick Start — 3 steps to go live'
                        : 'Day-1 Quick Start ($completed/${steps.length})',
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: theme.textTheme.labelLarge?.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                ),
                TextButton(
                  style: TextButton.styleFrom(
                    minimumSize: const Size(0, 32),
                    padding: const EdgeInsets.symmetric(horizontal: 8),
                  ),
                  onPressed:
                      () => setState(
                        () => _quickStartExpandedOverride = !expanded,
                      ),
                  child: Text(expanded ? 'Collapse' : 'Open'),
                ),
                IconButton(
                  tooltip: 'Dismiss quick start',
                  visualDensity: VisualDensity.compact,
                  iconSize: 18,
                  onPressed: () => setState(() => _quickStartDismissed = true),
                  icon: Icon(Icons.close, color: scheme.onSurfaceVariant),
                ),
              ],
            ),
            if (expanded) ...[
              const Divider(height: 12),
              for (var i = 0; i < steps.length; i++) ...[
                Padding(
                  padding: const EdgeInsets.symmetric(vertical: 4),
                  child: Row(
                    children: [
                      Icon(
                        steps[i].done
                            ? Icons.check_circle
                            : Icons.radio_button_unchecked,
                        size: 18,
                        color: steps[i].done ? scheme.primary : scheme.outline,
                      ),
                      const SizedBox(width: 10),
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              steps[i].title,
                              style: theme.textTheme.bodyMedium?.copyWith(
                                fontWeight: FontWeight.w600,
                                decoration:
                                    steps[i].done
                                        ? TextDecoration.lineThrough
                                        : null,
                              ),
                            ),
                            Text(
                              steps[i].subtitle,
                              style: theme.textTheme.bodySmall?.copyWith(
                                color: scheme.onSurfaceVariant,
                              ),
                            ),
                          ],
                        ),
                      ),
                      const SizedBox(width: 8),
                      OutlinedButton(
                        style: OutlinedButton.styleFrom(
                          minimumSize: const Size(0, 34),
                          padding: const EdgeInsets.symmetric(horizontal: 10),
                        ),
                        onPressed: steps[i].onTap,
                        child: Text(steps[i].ctaLabel),
                      ),
                    ],
                  ),
                ),
              ],
            ],
          ],
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final kpis = data.kpis;
    final showFinance = _canSeeFinance;
    final focus = _resolveMorningFocus(kpis);

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      mainAxisSize: MainAxisSize.min,
      children: [
        _buildDay1QuickStartBanner(context, kpis),
        LayoutBuilder(
          builder: (context, constraints) {
            final isExpanded =
                MediaQuery.sizeOf(context).width >= AyaBreakpoints.expandedMin;
            if (isExpanded) {
              return _buildDesktopWorkstation(context, kpis, showFinance);
            }
            return _buildCompactOrMediumDashboard(
              context,
              kpis,
              showFinance,
              focus,
            );
          },
        ),
      ],
    );
  }

  Widget _buildDesktopWorkstation(
    BuildContext context,
    DashboardKpis kpis,
    bool showFinance,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final kpiTiles = _buildKpiSpecs(kpis, showFinance);
    final queueFilters = _queueFiltersForRole(showFinance);
    final allQueueCount =
        _buildActionQueue(kpis, showFinance, ignoreFilter: true).length;
    final queueItems = _buildActionQueue(kpis, showFinance);
    final safeQueueIdx =
        queueItems.isEmpty
            ? 0
            : _selectedQueueIndex.clamp(0, queueItems.length - 1);
    final dailyPulse = _buildDailyPulse(kpis, showFinance);

    final pulseItems =
        data.recentNotices.where((n) {
          if (_pulseFilter == 'unread') return true;
          if (_pulseFilter == 'urgent') {
            return n.title.toLowerCase().contains('urgent') ||
                n.targetType.toLowerCase().contains('school');
          }
          return true;
        }).toList();

    return CallbackShortcuts(
      bindings: {
        const SingleActivator(LogicalKeyboardKey.keyJ): () {
          if (!_isTyping() && queueItems.isNotEmpty) {
            setState(
              () =>
                  _selectedQueueIndex = (safeQueueIdx + 1) % queueItems.length,
            );
          }
        },
        const SingleActivator(LogicalKeyboardKey.arrowDown): () {
          if (!_isTyping() && queueItems.isNotEmpty) {
            setState(
              () =>
                  _selectedQueueIndex = (safeQueueIdx + 1) % queueItems.length,
            );
          }
        },
        const SingleActivator(LogicalKeyboardKey.keyK): () {
          if (!_isTyping() && queueItems.isNotEmpty) {
            setState(
              () =>
                  _selectedQueueIndex =
                      (safeQueueIdx - 1 + queueItems.length) %
                      queueItems.length,
            );
          }
        },
        const SingleActivator(LogicalKeyboardKey.arrowUp): () {
          if (!_isTyping() && queueItems.isNotEmpty) {
            setState(
              () =>
                  _selectedQueueIndex =
                      (safeQueueIdx - 1 + queueItems.length) %
                      queueItems.length,
            );
          }
        },
        const SingleActivator(LogicalKeyboardKey.escape): () {
          if (_inspectedItem != null || _showWhatsappPreview) {
            setState(() {
              _inspectedItem = null;
              _showWhatsappPreview = false;
            });
          }
        },
        const SingleActivator(LogicalKeyboardKey.enter): () {
          if (!_isTyping() && queueItems.isNotEmpty) {
            queueItems[safeQueueIdx].onTap();
          }
        },
      },
      child: Focus(
        autofocus: false,
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            // Zone 1: De-bordered unified KPI metric bar (<= 84px, vertical hairlines)
            DecoratedBox(
              decoration: BoxDecoration(
                color: surfaces.card,
                borderRadius: BorderRadius.circular(12),
                border: Border.all(color: surfaces.cardBorder),
                boxShadow: surfaces.cardShadows,
              ),
              child: ConstrainedBox(
                constraints: const BoxConstraints(
                  minHeight: 68,
                  maxHeight: AyaBreakpoints.desktopKpiStripMaxHeight,
                ),
                child: Row(
                  crossAxisAlignment: CrossAxisAlignment.center,
                  children: [
                    for (var i = 0; i < kpiTiles.length; i++) ...[
                      Expanded(child: _UnifiedKpiCell(spec: kpiTiles[i])),
                      if (i < kpiTiles.length - 1)
                        Container(
                          width: 1,
                          height: 40,
                          color: surfaces.cardBorder,
                        ),
                    ],
                  ],
                ),
              ),
            ),
            const SizedBox(height: 16),
            if (_showExecutivePulse) ...[
              _ExecutivePulseStrip(
                kpis: kpis,
                executivePulse: data.executivePulse,
              ),
              const SizedBox(height: 16),
            ] else if (session?.activeContext.role == AyaRole.student) ...[
              _QuickStudyStrip(
                quickStudy: data.quickStudy,
                onOpenLearning: _openLearningOrRoute,
                onOpenExams: () => onOpenRoute(AppRoutes.exams),
              ),
              const SizedBox(height: 16),
            ],
            // Zone 2 (65% Live Action Queue + Living Schedule) + Zone 3 (35% Daily Pulse / Recent Notices / Peek Inspector)
            Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Expanded(
                  flex: 65,
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      DecoratedBox(
                        decoration: BoxDecoration(
                          color: surfaces.card,
                          borderRadius: BorderRadius.circular(12),
                          border: Border.all(color: surfaces.cardBorder),
                          boxShadow: surfaces.cardShadows,
                        ),
                        child: ClipRRect(
                          borderRadius: BorderRadius.circular(12),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.stretch,
                            children: [
                              Padding(
                                padding: const EdgeInsets.fromLTRB(
                                  16,
                                  14,
                                  16,
                                  8,
                                ),
                                child: Text(
                                  'Live Action Queue',
                                  style: theme.textTheme.titleMedium?.copyWith(
                                    fontWeight: FontWeight.w700,
                                  ),
                                ),
                              ),
                              AyaUnderlineTabs(
                                selectedKey: _queueFilter,
                                onSelected:
                                    (key) => setState(() {
                                      _queueFilter = key;
                                      _selectedQueueIndex = 0;
                                    }),
                                tabs: [
                                  for (final (key, label) in queueFilters)
                                    AyaUnderlineTab(
                                      key: key,
                                      label: label,
                                      count:
                                          key == 'all' ? allQueueCount : null,
                                    ),
                                ],
                              ),
                              if (queueItems.isEmpty)
                                const Padding(
                                  padding: EdgeInsets.all(16),
                                  child: AppEmptyState(
                                    title: 'Queue clear',
                                    message:
                                        'No pending items match this filter right now.',
                                    icon: Icons.task_alt_outlined,
                                  ),
                                )
                              else
                                for (var i = 0; i < queueItems.length; i++)
                                  AyaScannableRow(
                                    title: queueItems[i].title,
                                    subtitle: queueItems[i].subtitle,
                                    selected: i == safeQueueIdx,
                                    showDivider: i < queueItems.length - 1,
                                    leading: _TintedWell(
                                      icon: queueItems[i].icon,
                                      urgent: queueItems[i].isUrgent,
                                    ),
                                    trailing: _QueueRowAction(
                                      status: queueItems[i].status,
                                      ctaLabel: queueItems[i].ctaLabel,
                                      isUrgent: queueItems[i].isUrgent,
                                      isDone:
                                          queueItems[i].status.toLowerCase() ==
                                          'done',
                                      onTap: queueItems[i].onTap,
                                    ),
                                    onTap:
                                        () => setState(() {
                                          _selectedQueueIndex = i;
                                          _showWhatsappPreview = false;
                                          _inspectedItem = queueItems[i];
                                        }),
                                  ),
                            ],
                          ),
                        ),
                      ),
                      if (session?.activeContext.role != AyaRole.guardian &&
                          session?.activeContext.role != AyaRole.student &&
                          session?.activeContext.role != AyaRole.exStudent &&
                          session?.activeContext.role != AyaRole.staff) ...[
                        const SizedBox(height: 16),
                        _TodayScheduleCard(
                          periodsCount: kpis.timetablePeriodsToday,
                          todayPeriods: data.todayPeriods,
                          onOpenTimetable: _openTimetableOrRoute,
                        ),
                      ],
                    ],
                  ),
                ),
                const SizedBox(width: 16),
                Expanded(
                  flex: 35,
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      _DailyPulseDigestCard(
                        pulse: dailyPulse,
                        onCopyWhatsapp:
                            dailyPulse.canCopyWhatsapp
                                ? () => _copyWhatsappSummary(
                                  context,
                                  dailyPulse.whatsappText,
                                )
                                : null,
                        onPreviewWhatsapp:
                            dailyPulse.canCopyWhatsapp
                                ? () => setState(() {
                                  _showWhatsappPreview = !_showWhatsappPreview;
                                  _inspectedItem = null;
                                })
                                : null,
                      ),
                      const SizedBox(height: 16),
                      AnimatedSwitcher(
                        duration: AyaMotion.durationOf(
                          context,
                          const Duration(milliseconds: 200),
                        ),
                        reverseDuration: AyaMotion.durationOf(
                          context,
                          const Duration(milliseconds: 140),
                        ),
                        switchInCurve: AyaMotion.decelerate,
                        switchOutCurve: Curves.easeIn,
                        layoutBuilder:
                            (currentChild, previousChildren) => Stack(
                              alignment: Alignment.topCenter,
                              children: <Widget>[
                                ...previousChildren,
                                if (currentChild != null) currentChild,
                              ],
                            ),
                        transitionBuilder: (child, animation) {
                          if (AyaMotion.isReduced(context)) return child;
                          return FadeTransition(
                            opacity: animation,
                            child: SlideTransition(
                              position: Tween<Offset>(
                                begin: const Offset(0, 0.015),
                                end: Offset.zero,
                              ).animate(animation),
                              child: child,
                            ),
                          );
                        },
                        child:
                            _showWhatsappPreview
                                ? _WhatsappPreviewCard(
                                  key: const ValueKey('right-rail-whatsapp'),
                                  messageText: dailyPulse.whatsappText,
                                  schoolName: data.schoolName,
                                  onCopy:
                                      () => _copyWhatsappSummary(
                                        context,
                                        dailyPulse.whatsappText,
                                      ),
                                  onClose:
                                      () => setState(
                                        () => _showWhatsappPreview = false,
                                      ),
                                )
                                : _inspectedItem != null
                                ? _PeekInspectorCard(
                                  key: ValueKey(
                                    'right-rail-peek-${_inspectedItem!.title}',
                                  ),
                                  item: _inspectedItem!,
                                  onClose:
                                      () =>
                                          setState(() => _inspectedItem = null),
                                )
                                : DecoratedBox(
                                  key: const ValueKey('right-rail-notices'),
                                  decoration: BoxDecoration(
                                    color: surfaces.card,
                                    borderRadius: BorderRadius.circular(12),
                                    border: Border.all(
                                      color: surfaces.cardBorder,
                                    ),
                                    boxShadow: surfaces.cardShadows,
                                  ),
                                  child: ClipRRect(
                                    borderRadius: BorderRadius.circular(12),
                                    child: Column(
                                      crossAxisAlignment:
                                          CrossAxisAlignment.stretch,
                                      children: [
                                        Padding(
                                          padding: const EdgeInsets.fromLTRB(
                                            16,
                                            14,
                                            16,
                                            8,
                                          ),
                                          child: Text(
                                            'Recent Notices',
                                            style: theme.textTheme.titleMedium
                                                ?.copyWith(
                                                  fontWeight: FontWeight.w700,
                                                ),
                                          ),
                                        ),
                                        AyaUnderlineTabs(
                                          selectedKey: _pulseFilter,
                                          onSelected:
                                              (key) => setState(
                                                () => _pulseFilter = key,
                                              ),
                                          tabs: const [
                                            AyaUnderlineTab(
                                              key: 'all',
                                              label: 'All',
                                            ),
                                            AyaUnderlineTab(
                                              key: 'unread',
                                              label: 'Unread',
                                            ),
                                            AyaUnderlineTab(
                                              key: 'urgent',
                                              label: 'Urgent',
                                            ),
                                          ],
                                        ),
                                        if (pulseItems.isEmpty)
                                          Padding(
                                            padding: const EdgeInsets.all(20),
                                            child: Text(
                                              'No updates match this filter.',
                                              style: theme.textTheme.bodyMedium
                                                  ?.copyWith(
                                                    color:
                                                        scheme.onSurfaceVariant,
                                                  ),
                                            ),
                                          )
                                        else
                                          for (
                                            var i = 0;
                                            i < pulseItems.length;
                                            i++
                                          )
                                            AyaScannableRow(
                                              title: pulseItems[i].title,
                                              subtitle: _formatNoticeAudience(
                                                pulseItems[i].targetType,
                                              ),
                                              unread:
                                                  _pulseFilter != 'all' ||
                                                  i == 0,
                                              showDivider:
                                                  i < pulseItems.length - 1,
                                              leading: const _TintedWell(
                                                icon: Icons.campaign_outlined,
                                              ),
                                              onTap:
                                                  () => Navigator.of(
                                                    context,
                                                  ).pushNamed(
                                                    AppRoutes.noticeDetail,
                                                    arguments:
                                                        pulseItems[i].notifyId,
                                                  ),
                                            ),
                                      ],
                                    ),
                                  ),
                                ),
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildCompactOrMediumDashboard(
    BuildContext context,
    DashboardKpis kpis,
    bool showFinance,
    _MorningFocusSpec focus,
  ) {
    final theme = Theme.of(context);
    final surfaces = AppTheme.surfaceOf(context);
    final highlights = _buildHighlightItems(kpis, showFinance);
    final kpiTiles = _buildKpiSpecs(kpis, showFinance);
    final queueItems = _buildActionQueue(kpis, showFinance);
    final dailyPulse = _buildDailyPulse(kpis, showFinance);

    final isMedium =
        MediaQuery.sizeOf(context).width >= AyaBreakpoints.compactMax;

    // Web Medium (600..1199px): Clean 4-card KPI strip + 2-column split (no 4x duplicated metrics)
    if (isMedium) {
      return Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          LayoutBuilder(
            builder: (context, constraints) {
              const spacing = 12.0;
              final tileWidth = (constraints.maxWidth - spacing) / 2;
              return Wrap(
                spacing: spacing,
                runSpacing: spacing,
                children: [
                  for (final tile in kpiTiles)
                    SizedBox(
                      width: tileWidth,
                      child: AyaCompactKpiTile(
                        label: tile.label,
                        value: tile.value,
                        icon: tile.icon,
                        deltaLabel: tile.deltaLabel,
                        deltaTone: tile.deltaTone,
                        urgent: tile.urgent,
                        onTap: tile.onTap,
                      ),
                    ),
                ],
              );
            },
          ),
          const SizedBox(height: 16),
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Expanded(
                flex: 60,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    DecoratedBox(
                      decoration: BoxDecoration(
                        color: surfaces.card,
                        borderRadius: BorderRadius.circular(12),
                        border: Border.all(color: surfaces.cardBorder),
                        boxShadow: surfaces.cardShadows,
                      ),
                      child: ClipRRect(
                        borderRadius: BorderRadius.circular(12),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.stretch,
                          children: [
                            Padding(
                              padding: const EdgeInsets.fromLTRB(
                                16,
                                14,
                                16,
                                10,
                              ),
                              child: Text(
                                'Action Queue',
                                style: theme.textTheme.titleMedium?.copyWith(
                                  fontWeight: FontWeight.w700,
                                ),
                              ),
                            ),
                            Divider(height: 1, color: surfaces.cardBorder),
                            for (var i = 0; i < queueItems.length; i++)
                              AyaScannableRow(
                                title: queueItems[i].title,
                                subtitle: queueItems[i].subtitle,
                                showDivider: i < queueItems.length - 1,
                                leading: _TintedWell(
                                  icon: queueItems[i].icon,
                                  urgent: queueItems[i].isUrgent,
                                ),
                                trailing: _QueueRowAction(
                                  status: queueItems[i].status,
                                  ctaLabel: queueItems[i].ctaLabel,
                                  isUrgent: queueItems[i].isUrgent,
                                  isDone:
                                      queueItems[i].status.toLowerCase() ==
                                      'done',
                                  onTap: queueItems[i].onTap,
                                ),
                                onTap: queueItems[i].onTap,
                              ),
                          ],
                        ),
                      ),
                    ),
                    const SizedBox(height: 16),
                    _TodayScheduleCard(
                      periodsCount: kpis.timetablePeriodsToday,
                      todayPeriods: data.todayPeriods,
                      onOpenTimetable: _openTimetableOrRoute,
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 16),
              Expanded(
                flex: 40,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    _DailyPulseDigestCard(
                      pulse: dailyPulse,
                      onCopyWhatsapp:
                          dailyPulse.canCopyWhatsapp
                              ? () => _copyWhatsappSummary(
                                context,
                                dailyPulse.whatsappText,
                              )
                              : null,
                    ),
                    const SizedBox(height: 16),
                    DecoratedBox(
                      decoration: BoxDecoration(
                        color: surfaces.card,
                        borderRadius: BorderRadius.circular(12),
                        border: Border.all(color: surfaces.cardBorder),
                        boxShadow: surfaces.cardShadows,
                      ),
                      child: ClipRRect(
                        borderRadius: BorderRadius.circular(12),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.stretch,
                          children: [
                            Padding(
                              padding: const EdgeInsets.fromLTRB(
                                16,
                                14,
                                16,
                                10,
                              ),
                              child: Text(
                                'Recent Notices',
                                style: theme.textTheme.titleMedium?.copyWith(
                                  fontWeight: FontWeight.w700,
                                ),
                              ),
                            ),
                            Divider(height: 1, color: surfaces.cardBorder),
                            for (var i = 0; i < data.recentNotices.length; i++)
                              AyaScannableRow(
                                title: data.recentNotices[i].title,
                                subtitle: _formatNoticeAudience(
                                  data.recentNotices[i].targetType,
                                ),
                                unread: i == 0,
                                showDivider: i < data.recentNotices.length - 1,
                                leading: const _TintedWell(
                                  icon: Icons.campaign_outlined,
                                ),
                                onTap:
                                    () => Navigator.of(context).pushNamed(
                                      AppRoutes.noticeDetail,
                                      arguments: data.recentNotices[i].notifyId,
                                    ),
                              ),
                          ],
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ],
      );
    }

    // Mobile (<600px): WhatsApp/Linear scannable feed immediately above the fold
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        if (highlights.isNotEmpty) ...[
          AyaHighlightTray(items: highlights),
          const SizedBox(height: 12),
        ],
        if (kpis.attendanceTodayTotal == 0 || kpis.pendingRequests == 0) ...[
          _MorningFocusBanner(spec: focus),
          const SizedBox(height: 16),
        ],
        const AppSectionHeader(title: 'Action Queue'),
        const SizedBox(height: 6),
        DecoratedBox(
          decoration: BoxDecoration(
            color: surfaces.card,
            borderRadius: BorderRadius.circular(12),
            border: Border.all(color: surfaces.cardBorder),
          ),
          child: ClipRRect(
            borderRadius: BorderRadius.circular(12),
            child: Column(
              children: [
                if (queueItems.isEmpty)
                  const Padding(
                    padding: EdgeInsets.all(16),
                    child: AppEmptyState(
                      title: 'All caught up',
                      message: 'No pending items right now.',
                      icon: Icons.task_alt_outlined,
                    ),
                  )
                else
                  for (var i = 0; i < queueItems.length; i++)
                    AyaScannableRow(
                      title: queueItems[i].title,
                      subtitle: queueItems[i].subtitle,
                      showDivider: i < queueItems.length - 1,
                      leading: _TintedWell(
                        icon: queueItems[i].icon,
                        urgent: queueItems[i].isUrgent,
                      ),
                      trailing: _QueueRowAction(
                        status: queueItems[i].status,
                        ctaLabel: queueItems[i].ctaLabel,
                        isUrgent: queueItems[i].isUrgent,
                        isDone: queueItems[i].status.toLowerCase() == 'done',
                        compact: true,
                        onTap: queueItems[i].onTap,
                      ),
                      onTap: queueItems[i].onTap,
                    ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 16),
        const AppSectionHeader(title: 'Recent Notices'),
        const SizedBox(height: 6),
        if (data.recentNotices.isEmpty)
          const AppEmptyState(
            title: 'No recent notices',
            message: 'School announcements and circulars will appear here.',
            icon: Icons.campaign_outlined,
          )
        else
          DecoratedBox(
            decoration: BoxDecoration(
              color: surfaces.card,
              borderRadius: BorderRadius.circular(12),
              border: Border.all(color: surfaces.cardBorder),
            ),
            child: ClipRRect(
              borderRadius: BorderRadius.circular(12),
              child: Column(
                children: [
                  for (var i = 0; i < data.recentNotices.length; i++)
                    AyaScannableRow(
                      title: data.recentNotices[i].title,
                      subtitle: _formatNoticeAudience(
                        data.recentNotices[i].targetType,
                      ),
                      unread: i == 0,
                      showDivider: i < data.recentNotices.length - 1,
                      leading: const _TintedWell(icon: Icons.campaign_outlined),
                      onTap:
                          () => Navigator.of(context).pushNamed(
                            AppRoutes.noticeDetail,
                            arguments: data.recentNotices[i].notifyId,
                          ),
                    ),
                ],
              ),
            ),
          ),
        const SizedBox(height: 16),
        _DailyPulseDigestCard(
          pulse: dailyPulse,
          onCopyWhatsapp:
              dailyPulse.canCopyWhatsapp
                  ? () => _copyWhatsappSummary(context, dailyPulse.whatsappText)
                  : null,
        ),
        const SizedBox(height: 24),
      ],
    );
  }
}

String _formatShortDate(String isoDate) {
  final clean = isoDate.split('T').first.trim();
  final dt = DateTime.tryParse(clean);
  if (dt == null) return clean;
  const months = [
    'Jan',
    'Feb',
    'Mar',
    'Apr',
    'May',
    'Jun',
    'Jul',
    'Aug',
    'Sep',
    'Oct',
    'Nov',
    'Dec',
  ];
  return '${months[dt.month - 1]} ${dt.day}';
}

String _greetingName(String? fullName) {
  final trimmed = (fullName ?? '').trim();
  if (trimmed.isEmpty) return '';
  final parts = trimmed.split(RegExp(r'\s+'));
  if (parts.length == 1) return parts.first;
  const honorifics = {
    'dr.',
    'dr',
    'mr.',
    'mr',
    'mrs.',
    'mrs',
    'ms.',
    'ms',
    'prof.',
    'prof',
    'shri',
    'smt.',
  };
  if (honorifics.contains(parts.first.toLowerCase())) {
    return '${parts.first} ${parts.last}';
  }
  return parts.first;
}

String _formatHumanDate(String isoDate) {
  final clean = isoDate.split('T').first.trim();
  final dt = DateTime.tryParse(clean);
  if (dt == null) return clean;
  const weekdays = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
  const months = [
    'Jan',
    'Feb',
    'Mar',
    'Apr',
    'May',
    'Jun',
    'Jul',
    'Aug',
    'Sep',
    'Oct',
    'Nov',
    'Dec',
  ];
  return '${weekdays[dt.weekday - 1]}, ${months[dt.month - 1]} ${dt.day}';
}

class _QueueRowAction extends StatelessWidget {
  const _QueueRowAction({
    required this.status,
    required this.ctaLabel,
    required this.isUrgent,
    required this.isDone,
    required this.onTap,
    this.compact = false,
  });

  final String status;
  final String ctaLabel;
  final bool isUrgent;
  final bool isDone;
  final bool compact;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final btnStyle =
        isUrgent
            ? FilledButton.styleFrom(
              minimumSize: Size(compact ? 64 : 74, 32),
              padding: const EdgeInsets.symmetric(horizontal: 12),
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(8),
              ),
              textStyle: const TextStyle(
                fontSize: 12.5,
                fontWeight: FontWeight.w600,
              ),
            )
            : OutlinedButton.styleFrom(
              minimumSize: Size(compact ? 58 : 68, 32),
              padding: const EdgeInsets.symmetric(horizontal: 10),
              side: BorderSide(color: surfaces.cardBorder),
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(8),
              ),
              foregroundColor: scheme.onSurface,
              textStyle: const TextStyle(
                fontSize: 12.5,
                fontWeight: FontWeight.w500,
              ),
            );

    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        if (!compact) ...[
          AppStatusBadge(
            label: status,
            tone:
                isUrgent
                    ? AppStatusTone.warning
                    : (isDone ? AppStatusTone.neutral : AppStatusTone.primary),
          ),
          const SizedBox(width: 8),
        ],
        if (isUrgent)
          FilledButton(style: btnStyle, onPressed: onTap, child: Text(ctaLabel))
        else
          OutlinedButton(
            style: btnStyle,
            onPressed: onTap,
            child: Text(ctaLabel),
          ),
      ],
    );
  }
}

class _TodayScheduleCard extends StatelessWidget {
  const _TodayScheduleCard({
    required this.periodsCount,
    required this.onOpenTimetable,
    this.todayPeriods = const <Map<String, dynamic>>[],
  });

  final int periodsCount;
  final List<Map<String, dynamic>> todayPeriods;
  final VoidCallback onOpenTimetable;

  static int? _parseMinutes(String raw) {
    final parts = raw.trim().split(':');
    if (parts.length < 2) return null;
    final h = int.tryParse(parts[0]);
    final m = int.tryParse(parts[1]);
    if (h == null || m == null) return null;
    return h * 60 + m;
  }

  static String _shortTime(String raw) {
    final parts = raw.trim().split(':');
    if (parts.length < 2) return raw.trim();
    return '${parts[0].padLeft(2, '0')}:${parts[1].padLeft(2, '0')}';
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final parsedSlots = <(String, String, String, int?, int?)>[];
    for (var i = 0; i < todayPeriods.length; i++) {
      final p = todayPeriods[i];
      final startRaw = (p['start_time'] ?? '').toString();
      final endRaw = (p['end_time'] ?? '').toString();
      final title =
          (p['subject_name'] ?? p['subject'] ?? p['title'] ?? 'Period ${i + 1}')
              .toString()
              .trim();
      final divLabel =
          (p['div_name'] ?? p['division_name'] ?? p['class_name'] ?? '')
              .toString()
              .trim();
      final label = divLabel.isNotEmpty ? '$title · $divLabel' : title;
      parsedSlots.add((
        _shortTime(startRaw),
        'Period ${i + 1}',
        label,
        _parseMinutes(startRaw),
        _parseMinutes(endRaw),
      ));
    }

    final fallbackSlots = const <(String, String, String, int?, int?)>[
      ('08:30', 'Period 1', 'Mathematics · Grade 5-A', 510, 555),
      ('09:15', 'Period 2', 'Science · Grade 5-A', 555, 600),
      ('10:00', 'Period 3', 'Short Break · Grade 5-A', 600, 615),
      ('10:15', 'Period 4', 'English Literature · Grade 5-A', 615, 675),
      ('11:15', 'Period 5', 'Science Lab · Grade 5-A', 675, 765),
    ];
    final count = periodsCount.clamp(0, 6);
    final shownSlots =
        parsedSlots.isNotEmpty
            ? parsedSlots
            : (count == 0
                ? const <(String, String, String, int?, int?)>[]
                : fallbackSlots.take(count).toList());

    final istNow = DateTime.now().toUtc().add(
      const Duration(hours: 5, minutes: 30),
    );
    final nowMins = istNow.hour * 60 + istNow.minute;
    int? activeIdx;
    var allCompleted = false;
    if (shownSlots.isNotEmpty) {
      final lastEnd = shownSlots.last.$5;
      if (lastEnd != null && nowMins >= lastEnd) {
        allCompleted = true;
      } else {
        for (var i = 0; i < shownSlots.length; i++) {
          final start = shownSlots[i].$4;
          final end = shownSlots[i].$5;
          if (start != null &&
              end != null &&
              nowMins >= start &&
              nowMins < end) {
            activeIdx = i;
            break;
          }
        }
      }
    }
    final progressValue =
        allCompleted
            ? 1.0
            : (activeIdx != null
                ? ((activeIdx + 1) / shownSlots.length).clamp(0.1, 1.0)
                : 0.0);
    final progressLabel =
        allCompleted
            ? 'Completed'
            : (activeIdx != null
                ? '${shownSlots[activeIdx].$2} active'
                : (shownSlots.isNotEmpty
                    ? 'Starts ${shownSlots.first.$1}'
                    : 'No classes'));

    return DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: surfaces.cardBorder),
        boxShadow: surfaces.cardShadows,
      ),
      child: ClipRRect(
        borderRadius: BorderRadius.circular(12),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 12, 12, 8),
              child: Row(
                children: [
                  Expanded(
                    child: Text(
                      'Today\'s Schedule',
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                  ),
                  TextButton(
                    style: TextButton.styleFrom(
                      minimumSize: const Size(0, 32),
                      padding: const EdgeInsets.symmetric(horizontal: 10),
                    ),
                    onPressed: onOpenTimetable,
                    child: const Text('Full Timetable'),
                  ),
                ],
              ),
            ),
            // Living School-Day Progress Hairline ("Campus Heartbeat")
            if (shownSlots.isNotEmpty)
              Padding(
                padding: const EdgeInsets.fromLTRB(16, 0, 16, 10),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Row(
                      children: [
                        Flexible(
                          child: Text(
                            'Day progress',
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                            style: theme.textTheme.labelSmall?.copyWith(
                              color: surfaces.mutedInk,
                            ),
                          ),
                        ),
                        const SizedBox(width: 8),
                        Expanded(
                          child: Text(
                            progressLabel,
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                            textAlign: TextAlign.right,
                            style: AppTheme.dataTextStyle(
                              theme.textTheme.labelSmall?.copyWith(
                                color:
                                    allCompleted
                                        ? surfaces.mutedInk
                                        : scheme.primary,
                                fontWeight: FontWeight.w600,
                              ),
                            ),
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 6),
                    ClipRRect(
                      borderRadius: BorderRadius.circular(999),
                      child: LinearProgressIndicator(
                        value: progressValue,
                        minHeight: 4,
                        backgroundColor: scheme.surfaceContainer,
                        valueColor: AlwaysStoppedAnimation<Color>(
                          scheme.primary,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            Divider(height: 1, color: surfaces.cardBorder),
            if (shownSlots.isEmpty)
              Padding(
                padding: const EdgeInsets.all(16),
                child: Text(
                  'No classes scheduled for today.',
                  style: theme.textTheme.bodyMedium?.copyWith(
                    color: scheme.onSurfaceVariant,
                  ),
                ),
              )
            else
              for (var i = 0; i < shownSlots.length; i++) ...[
                Builder(
                  builder: (context) {
                    final isCurrent = activeIdx != null && i == activeIdx;
                    final isPast =
                        allCompleted || (activeIdx != null && i < activeIdx);
                    return Container(
                      color:
                          isCurrent
                              ? scheme.primaryContainer.withValues(alpha: 0.42)
                              : null,
                      padding: const EdgeInsets.symmetric(
                        horizontal: 16,
                        vertical: 11,
                      ),
                      child: Row(
                        children: [
                          SizedBox(
                            width: 52,
                            child: Text(
                              shownSlots[i].$1,
                              style: AppTheme.dataTextStyle(
                                theme.textTheme.labelMedium?.copyWith(
                                  color:
                                      isCurrent
                                          ? scheme.primary
                                          : surfaces.mutedInk,
                                  fontWeight:
                                      isCurrent
                                          ? FontWeight.w700
                                          : FontWeight.w500,
                                ),
                              ),
                            ),
                          ),
                          Container(
                            width: 8,
                            height: 8,
                            decoration: BoxDecoration(
                              color:
                                  isCurrent
                                      ? scheme.primary
                                      : (isPast
                                          ? scheme.outline
                                          : surfaces.cardBorder),
                              shape: BoxShape.circle,
                            ),
                          ),
                          const SizedBox(width: 12),
                          Expanded(
                            child: Text(
                              shownSlots[i].$3,
                              style: theme.textTheme.bodyMedium?.copyWith(
                                fontWeight:
                                    isCurrent
                                        ? FontWeight.w600
                                        : FontWeight.w400,
                                color:
                                    isPast
                                        ? scheme.onSurfaceVariant
                                        : scheme.onSurface,
                              ),
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                            ),
                          ),
                          if (isCurrent) ...[
                            const AppStatusBadge(
                              label: 'Now',
                              tone: AppStatusTone.primary,
                            ),
                            const SizedBox(width: 8),
                          ],
                          Text(
                            shownSlots[i].$2,
                            style: theme.textTheme.labelSmall?.copyWith(
                              color:
                                  isCurrent
                                      ? scheme.primary
                                      : surfaces.mutedInk,
                              fontWeight:
                                  isCurrent ? FontWeight.w600 : FontWeight.w500,
                            ),
                          ),
                        ],
                      ),
                    );
                  },
                ),
                if (i < shownSlots.length - 1)
                  Divider(height: 1, color: surfaces.cardBorder),
              ],
          ],
        ),
      ),
    );
  }
}

class _TintedWell extends StatelessWidget {
  const _TintedWell({required this.icon, this.urgent = false});

  final IconData icon;
  final bool urgent;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return DecoratedBox(
      decoration: BoxDecoration(
        color: urgent ? scheme.errorContainer : scheme.primaryContainer,
        borderRadius: BorderRadius.circular(12),
      ),
      child: SizedBox.square(
        dimension: AyaBreakpoints.mobileLeadingWellSize,
        child: Icon(
          icon,
          size: 20,
          color: urgent ? scheme.onErrorContainer : scheme.onPrimaryContainer,
        ),
      ),
    );
  }
}

class _DailyPulseSpec {
  const _DailyPulseSpec({
    required this.headline,
    required this.summary,
    required this.whatsappText,
    required this.canCopyWhatsapp,
  });

  final String headline;
  final String summary;
  final String whatsappText;
  final bool canCopyWhatsapp;
}

class _DailyPulseDigestCard extends StatelessWidget {
  const _DailyPulseDigestCard({
    required this.pulse,
    this.onCopyWhatsapp,
    this.onPreviewWhatsapp,
  });

  final _DailyPulseSpec pulse;
  final Future<bool> Function()? onCopyWhatsapp;
  final VoidCallback? onPreviewWhatsapp;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);

    return DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: surfaces.cardBorder),
        boxShadow: surfaces.cardShadows,
      ),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Icon(
                  Icons.auto_awesome_outlined,
                  size: 18,
                  color: scheme.primary,
                ),
                const SizedBox(width: 8),
                Expanded(
                  child: Text(
                    'Aya Daily Pulse',
                    style: theme.textTheme.titleSmall?.copyWith(
                      fontWeight: FontWeight.w700,
                      color: scheme.onSurface,
                    ),
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
                ),
                const SizedBox(width: 8),
                Flexible(
                  child: AppStatusBadge(
                    label: pulse.headline,
                    tone: AppStatusTone.primary,
                  ),
                ),
              ],
            ),
            const SizedBox(height: 8),
            Text(
              pulse.summary,
              style: AppTheme.dataTextStyle(
                theme.textTheme.bodyMedium?.copyWith(
                  color: scheme.onSurfaceVariant,
                ),
              ),
            ),
            if (onCopyWhatsapp != null) ...[
              const SizedBox(height: 12),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  _CopyActionButton(
                    label: 'Copy Summary',
                    onCopy: onCopyWhatsapp!,
                    filled: false,
                  ),
                  if (onPreviewWhatsapp != null)
                    TextButton.icon(
                      style: TextButton.styleFrom(
                        minimumSize: const Size(0, 34),
                        padding: const EdgeInsets.symmetric(horizontal: 10),
                      ),
                      onPressed: onPreviewWhatsapp,
                      icon: const Icon(Icons.preview_outlined, size: 15),
                      label: const Text('Preview WhatsApp'),
                    ),
                ],
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class _UnifiedKpiCell extends StatelessWidget {
  const _UnifiedKpiCell({required this.spec});

  final _CompactKpiSpec spec;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final isUrgent = spec.urgent;
    final dotColor =
        spec.deltaTone == AppStatusTone.warning
            ? scheme.tertiary
            : (isUrgent ? scheme.error : scheme.primary);

    return InkWell(
      onTap: spec.onTap,
      borderRadius: BorderRadius.circular(10),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
        child: Row(
          children: [
            DecoratedBox(
              decoration: BoxDecoration(
                color:
                    isUrgent ? scheme.errorContainer : scheme.primaryContainer,
                borderRadius: BorderRadius.circular(8),
              ),
              child: SizedBox.square(
                dimension: 34,
                child: Icon(
                  spec.icon,
                  size: 17,
                  color:
                      isUrgent
                          ? scheme.onErrorContainer
                          : scheme.onPrimaryContainer,
                ),
              ),
            ),
            const SizedBox(width: 12),
            Expanded(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Row(
                    children: [
                      if (isUrgent) ...[
                        Container(
                          width: 6,
                          height: 6,
                          decoration: BoxDecoration(
                            color: dotColor,
                            shape: BoxShape.circle,
                          ),
                        ),
                        const SizedBox(width: 5),
                      ],
                      Expanded(
                        child: Text(
                          spec.label,
                          style: theme.textTheme.labelMedium?.copyWith(
                            color: scheme.onSurfaceVariant,
                            fontWeight: FontWeight.w500,
                          ),
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 2),
                  Row(
                    crossAxisAlignment: CrossAxisAlignment.baseline,
                    textBaseline: TextBaseline.alphabetic,
                    children: [
                      Text(
                        spec.value,
                        style: AppTheme.dataTextStyle(
                          theme.textTheme.titleLarge?.copyWith(
                            color: scheme.onSurface,
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                      ),
                      if (isUrgent && spec.deltaLabel != null) ...[
                        const SizedBox(width: 8),
                        Flexible(
                          child: AppStatusBadge(
                            label: spec.deltaLabel!,
                            tone: spec.deltaTone ?? AppStatusTone.warning,
                          ),
                        ),
                      ] else if (spec.deltaLabel != null) ...[
                        const SizedBox(width: 8),
                        Flexible(
                          child: Text(
                            spec.deltaLabel!,
                            style: theme.textTheme.labelSmall?.copyWith(
                              color: surfaces.mutedInk,
                              fontWeight: FontWeight.w500,
                            ),
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                          ),
                        ),
                      ],
                    ],
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _PeekInspectorCard extends StatelessWidget {
  const _PeekInspectorCard({
    required this.item,
    required this.onClose,
    super.key,
  });

  final _ActionQueueItem item;
  final VoidCallback onClose;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    return DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: scheme.primary.withValues(alpha: 0.35)),
        boxShadow: surfaces.cardShadows,
      ),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              children: [
                AppStatusBadge(
                  label: item.status,
                  tone:
                      item.isUrgent
                          ? AppStatusTone.warning
                          : AppStatusTone.neutral,
                ),
                const Spacer(),
                IconButton(
                  tooltip: 'Close inspector (Esc)',
                  visualDensity: VisualDensity.compact,
                  onPressed: onClose,
                  icon: const Icon(Icons.close, size: 18),
                ),
              ],
            ),
            const SizedBox(height: 10),
            Text(
              item.title,
              style: theme.textTheme.titleMedium?.copyWith(
                fontWeight: FontWeight.w700,
              ),
            ),
            const SizedBox(height: 4),
            Text(
              item.subtitle,
              style: theme.textTheme.bodyMedium?.copyWith(
                color: scheme.onSurfaceVariant,
              ),
            ),
            const SizedBox(height: 16),
            Divider(height: 1, color: surfaces.cardBorder),
            const SizedBox(height: 14),
            Text(
              'Quick Preview',
              style: theme.textTheme.labelMedium?.copyWith(
                color: surfaces.mutedInk,
                fontWeight: FontWeight.w600,
              ),
            ),
            const SizedBox(height: 6),
            Text(
              'Open this item to take action or review full campus details right away.',
              style: theme.textTheme.bodySmall?.copyWith(
                color: scheme.onSurfaceVariant,
              ),
            ),
            const SizedBox(height: 16),
            Row(
              children: [
                Expanded(
                  child: FilledButton(
                    style: FilledButton.styleFrom(
                      minimumSize: const Size(0, 38),
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(8),
                      ),
                    ),
                    onPressed: item.onTap,
                    child: Text(item.ctaLabel),
                  ),
                ),
                const SizedBox(width: 8),
                OutlinedButton(
                  style: OutlinedButton.styleFrom(
                    minimumSize: const Size(0, 38),
                    side: BorderSide(color: surfaces.cardBorder),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(8),
                    ),
                  ),
                  onPressed: onClose,
                  child: const Text('Dismiss'),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

class _WhatsappPreviewCard extends StatelessWidget {
  const _WhatsappPreviewCard({
    required this.messageText,
    required this.schoolName,
    required this.onCopy,
    required this.onClose,
    super.key,
  });

  final String messageText;
  final String schoolName;
  final Future<bool> Function() onCopy;
  final VoidCallback onClose;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    return DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: scheme.primary.withValues(alpha: 0.35)),
        boxShadow: surfaces.cardShadows,
      ),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              children: [
                const AppStatusBadge(
                  label: 'WhatsApp Preview',
                  tone: AppStatusTone.positive,
                  icon: Icons.chat_bubble_outline,
                ),
                const Spacer(),
                IconButton(
                  tooltip: 'Close preview (Esc)',
                  visualDensity: VisualDensity.compact,
                  onPressed: onClose,
                  icon: const Icon(Icons.close, size: 18),
                ),
              ],
            ),
            const SizedBox(height: 12),
            Container(
              padding: const EdgeInsets.all(14),
              decoration: BoxDecoration(
                color: scheme.primaryContainer.withValues(alpha: 0.45),
                borderRadius: const BorderRadius.only(
                  topLeft: Radius.circular(4),
                  topRight: Radius.circular(12),
                  bottomLeft: Radius.circular(12),
                  bottomRight: Radius.circular(12),
                ),
                border: Border.all(color: surfaces.cardBorder),
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    schoolName,
                    style: theme.textTheme.labelMedium?.copyWith(
                      color: scheme.primary,
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  const SizedBox(height: 6),
                  Text(
                    messageText,
                    style: theme.textTheme.bodyMedium?.copyWith(
                      color: scheme.onSurface,
                      height: 1.45,
                    ),
                  ),
                  const SizedBox(height: 6),
                  Align(
                    alignment: Alignment.centerRight,
                    child: Builder(
                      builder: (context) {
                        final now = TimeOfDay.now();
                        final h12 =
                            now.hourOfPeriod == 0 ? 12 : now.hourOfPeriod;
                        final mm = now.minute.toString().padLeft(2, '0');
                        final meridiem =
                            now.period == DayPeriod.am ? 'AM' : 'PM';
                        return Text(
                          '$h12:$mm $meridiem ✓✓',
                          style: AppTheme.dataTextStyle(
                            theme.textTheme.labelSmall?.copyWith(
                              color: surfaces.mutedInk,
                              fontSize: 10.5,
                            ),
                          ),
                        );
                      },
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 14),
            OutlinedButton.icon(
              onPressed: () {
                final uri = Uri.https('wa.me', '/', {'text': messageText});
                unawaited(
                  launchUrl(
                    uri,
                    mode: LaunchMode.externalApplication,
                    webOnlyWindowName: '_blank',
                  ),
                );
              },
              icon: const Icon(Icons.chat_outlined, size: 18),
              label: const Text('Send via WhatsApp'),
            ),
            const SizedBox(height: 8),
            _CopyActionButton(
              label: 'Copy for WhatsApp',
              onCopy: onCopy,
              filled: true,
            ),
          ],
        ),
      ),
    );
  }
}

class _CopyActionButton extends StatefulWidget {
  const _CopyActionButton({
    required this.label,
    required this.onCopy,
    required this.filled,
  });

  final String label;
  final Future<bool> Function() onCopy;
  final bool filled;

  @override
  State<_CopyActionButton> createState() => _CopyActionButtonState();
}

class _CopyActionButtonState extends State<_CopyActionButton> {
  Timer? _resetTimer;
  bool _copied = false;

  @override
  void dispose() {
    _resetTimer?.cancel();
    super.dispose();
  }

  Future<void> _handleTap() async {
    final ok = await widget.onCopy();
    if (!ok || !mounted) return;
    _resetTimer?.cancel();
    setState(() => _copied = true);
    _resetTimer = Timer(const Duration(milliseconds: 1600), () {
      if (!mounted) return;
      setState(() => _copied = false);
    });
  }

  @override
  Widget build(BuildContext context) {
    final surfaces = AppTheme.surfaceOf(context);
    final duration = AyaMotion.durationOf(
      context,
      const Duration(milliseconds: 160),
    );
    final iconSize = widget.filled ? 16.0 : 15.0;
    final icon = AnimatedSwitcher(
      duration: duration,
      transitionBuilder: (child, anim) {
        if (AyaMotion.isReduced(context)) return child;
        return FadeTransition(
          opacity: anim,
          child: ScaleTransition(scale: anim, child: child),
        );
      },
      child: Icon(
        _copied ? Icons.check_rounded : Icons.copy_outlined,
        key: ValueKey<bool>(_copied),
        size: iconSize,
      ),
    );
    final text = AnimatedSwitcher(
      duration: duration,
      transitionBuilder: (child, anim) {
        if (AyaMotion.isReduced(context)) return child;
        return FadeTransition(opacity: anim, child: child);
      },
      child: Text(
        _copied ? 'Copied' : widget.label,
        key: ValueKey<bool>(_copied),
      ),
    );

    if (widget.filled) {
      return FilledButton.icon(
        style: FilledButton.styleFrom(
          minimumSize: const Size(0, 38),
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
        ),
        onPressed: _handleTap,
        icon: icon,
        label: text,
      );
    }
    return OutlinedButton.icon(
      style: OutlinedButton.styleFrom(
        minimumSize: const Size(0, 34),
        padding: const EdgeInsets.symmetric(horizontal: 12),
        side: BorderSide(color: surfaces.cardBorder),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
      ),
      onPressed: _handleTap,
      icon: icon,
      label: text,
    );
  }
}

class _CompactKpiSpec {
  const _CompactKpiSpec({
    required this.label,
    required this.value,
    required this.icon,
    this.deltaLabel,
    this.deltaTone,
    this.urgent = false,
    this.onTap,
  });

  final String label;
  final String value;
  final IconData icon;
  final String? deltaLabel;
  final AppStatusTone? deltaTone;
  final bool urgent;
  final VoidCallback? onTap;
}

class _ActionQueueItem {
  const _ActionQueueItem({
    required this.id,
    required this.category,
    required this.icon,
    required this.title,
    required this.subtitle,
    required this.status,
    required this.ctaLabel,
    required this.isUrgent,
    required this.onTap,
  });

  final String id;
  final String category;
  final IconData icon;
  final String title;
  final String subtitle;
  final String status;
  final String ctaLabel;
  final bool isUrgent;
  final VoidCallback onTap;
}

class _MorningFocusSpec {
  const _MorningFocusSpec({
    required this.icon,
    required this.title,
    required this.subtitle,
    required this.actionLabel,
    required this.onAction,
  });

  final IconData icon;
  final String title;
  final String subtitle;
  final String actionLabel;
  final VoidCallback onAction;
}

class _MorningFocusBanner extends StatelessWidget {
  const _MorningFocusBanner({required this.spec});

  final _MorningFocusSpec spec;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);

    return DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: surfaces.cardBorder),
        boxShadow: surfaces.cardShadows,
      ),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: LayoutBuilder(
          builder: (context, constraints) {
            final isCompact = constraints.maxWidth < 600;
            final details = Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                DecoratedBox(
                  decoration: BoxDecoration(
                    color: scheme.primaryContainer,
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Padding(
                    padding: const EdgeInsets.all(10),
                    child: Icon(spec.icon, color: scheme.onPrimaryContainer),
                  ),
                ),
                const SizedBox(width: 16),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        spec.title,
                        style: theme.textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                      const SizedBox(height: 4),
                      Text(
                        spec.subtitle,
                        style: theme.textTheme.bodyMedium?.copyWith(
                          color: scheme.onSurfaceVariant,
                        ),
                      ),
                    ],
                  ),
                ),
              ],
            );

            if (isCompact) {
              return Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  details,
                  const SizedBox(height: 12),
                  AppButton(
                    label: spec.actionLabel,
                    icon: Icons.arrow_forward,
                    onPressed: spec.onAction,
                    expand: true,
                  ),
                ],
              );
            }

            return Row(
              children: [
                Expanded(child: details),
                const SizedBox(width: 16),
                AppButton(
                  label: spec.actionLabel,
                  icon: Icons.arrow_forward,
                  onPressed: spec.onAction,
                ),
              ],
            );
          },
        ),
      ),
    );
  }
}

class _ExecutivePulseStrip extends StatelessWidget {
  const _ExecutivePulseStrip({required this.kpis, this.executivePulse});

  final DashboardKpis kpis;
  final Map<String, dynamic>? executivePulse;

  @override
  Widget build(BuildContext context) {
    final todayPct =
        kpis.attendanceTodayTotal > 0
            ? (kpis.attendanceTodayPresent / kpis.attendanceTodayTotal) * 100.0
            : 0.0;
    final rawTrend = executivePulse?['attendance_trend_7d'];
    final attendancePoints = <AppAttendancePoint>[];
    if (rawTrend is List) {
      for (final item in rawTrend) {
        if (item is Map) {
          final pct = (item['pct'] as num?)?.toDouble();
          if (pct != null) {
            attendancePoints.add(
              AppAttendancePoint(
                label: (item['date'] ?? '').toString(),
                pct: pct,
              ),
            );
          }
        }
      }
    }
    if (attendancePoints.isEmpty) {
      final base = todayPct > 0 ? todayPct : 92.0;
      attendancePoints.addAll([
        AppAttendancePoint(label: 'D-6', pct: (base - 2).clamp(65, 100)),
        AppAttendancePoint(label: 'D-5', pct: (base - 1).clamp(65, 100)),
        AppAttendancePoint(label: 'D-4', pct: (base + 1).clamp(65, 100)),
        AppAttendancePoint(label: 'D-3', pct: base.clamp(65, 100)),
        AppAttendancePoint(label: 'D-2', pct: (base - 0.5).clamp(65, 100)),
        AppAttendancePoint(label: 'D-1', pct: (base + 0.5).clamp(65, 100)),
        AppAttendancePoint(label: 'Today', pct: base.clamp(65, 100)),
      ]);
    }
    final latestPct = attendancePoints.last.pct;

    final rawFee = executivePulse?['fee_collection'] as Map<String, dynamic>?;
    final collectedInr = (rawFee?['collected_inr'] as num?)?.toDouble() ?? 0.0;
    final pendingInr =
        (rawFee?['pending_inr'] as num?)?.toDouble() ?? kpis.pendingFeesAmount;
    final targetInr =
        (rawFee?['target_inr'] as num?)?.toDouble() ??
        (collectedInr + pendingInr);
    final collectionRatio = targetInr > 0 ? collectedInr / targetInr : 0.0;
    final collectionPct = (collectionRatio * 100).round();

    final rawCash = executivePulse?['cash_flow_3m'];
    final cashPoints = <AppCashFlowPoint>[];
    if (rawCash is List) {
      for (final item in rawCash) {
        if (item is Map) {
          cashPoints.add(
            AppCashFlowPoint(
              month: (item['month'] ?? '').toString(),
              income: (item['income_inr'] as num?)?.toDouble() ?? 0,
              expense: (item['expense_inr'] as num?)?.toDouble() ?? 0,
            ),
          );
        }
      }
    }
    if (cashPoints.isEmpty) {
      cashPoints.addAll(const [
        AppCashFlowPoint(month: 'Oct', income: 185000, expense: 142000),
        AppCashFlowPoint(month: 'Nov', income: 196000, expense: 151000),
        AppCashFlowPoint(month: 'Dec', income: 214000, expense: 134750),
      ]);
    }
    final latestNet = cashPoints.last.income - cashPoints.last.expense;

    return Row(
      children: [
        Expanded(
          child: AppSparklineCard(
            title: '7-Day Attendance',
            headlineValue: '${latestPct.toStringAsFixed(0)}%',
            subtitle: '90% target',
            points: attendancePoints,
          ),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: AppCollectionProgressCard(
            title: 'Fee Collection',
            headlineValue: '$collectionPct%',
            subtitle:
                '${AyaLabels.formatIndianCurrency(collectedInr)} collected',
            progress: collectionRatio,
            pendingLabel:
                'Pending Receivables: ${AyaLabels.formatIndianCurrency(pendingInr)}',
          ),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: AppMiniBarCard(
            title: 'Cash Flow (3M)',
            headlineValue: AyaLabels.formatIndianCurrency(latestNet),
            subtitle: 'Net latest mo.',
            months: cashPoints,
          ),
        ),
      ],
    );
  }
}

class _QuickStudyStrip extends StatelessWidget {
  const _QuickStudyStrip({
    required this.onOpenLearning,
    required this.onOpenExams,
    this.quickStudy,
  });

  final Map<String, dynamic>? quickStudy;
  final VoidCallback onOpenLearning;
  final VoidCallback onOpenExams;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final surfaces = AppTheme.surfaceOf(context);
    final nextQuizTitle =
        (quickStudy?['next_quiz_title'] as String?)?.trim().isNotEmpty == true
            ? (quickStudy!['next_quiz_title'] as String).trim()
            : 'Fractions Quick Check';
    final videoTitle =
        (quickStudy?['continue_video_title'] as String?)?.trim().isNotEmpty ==
                true
            ? (quickStudy!['continue_video_title'] as String).trim()
            : 'Solar System Recap';
    final wordDuelLabel =
        (quickStudy?['word_duel_label'] as String?)?.trim().isNotEmpty == true
            ? (quickStudy!['word_duel_label'] as String).trim()
            : 'Play Word Duel';

    final tiles =
        <({IconData icon, String eyebrow, String title, VoidCallback onTap})>[
          (
            icon: Icons.quiz_outlined,
            eyebrow: 'Next Quiz',
            title: nextQuizTitle,
            onTap: onOpenExams,
          ),
          (
            icon: Icons.play_circle_outline,
            eyebrow: 'Continue Video',
            title: videoTitle,
            onTap: onOpenLearning,
          ),
          (
            icon: Icons.extension_outlined,
            eyebrow: 'Word Duel',
            title: wordDuelLabel,
            onTap: onOpenLearning,
          ),
        ];

    return Row(
      children: [
        for (var i = 0; i < tiles.length; i++) ...[
          Expanded(
            child: Material(
              color: surfaces.card,
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(12),
                side: BorderSide(color: surfaces.cardBorder),
              ),
              child: InkWell(
                borderRadius: BorderRadius.circular(12),
                onTap: tiles[i].onTap,
                child: Padding(
                  padding: const EdgeInsets.all(14),
                  child: Row(
                    children: [
                      Icon(tiles[i].icon, size: 22, color: scheme.primary),
                      const SizedBox(width: 12),
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            Text(
                              tiles[i].eyebrow,
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                              style: theme.textTheme.labelSmall?.copyWith(
                                color: surfaces.mutedInk,
                                fontWeight: FontWeight.w600,
                              ),
                            ),
                            const SizedBox(height: 2),
                            Text(
                              tiles[i].title,
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                              style: theme.textTheme.bodyMedium?.copyWith(
                                fontWeight: FontWeight.w700,
                              ),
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
          if (i < tiles.length - 1) const SizedBox(width: 12),
        ],
      ],
    );
  }
}

final class _Day1Step {
  const _Day1Step({
    required this.title,
    required this.subtitle,
    required this.ctaLabel,
    required this.done,
    required this.onTap,
  });

  final String title;
  final String subtitle;
  final String ctaLabel;
  final bool done;
  final VoidCallback onTap;
}
