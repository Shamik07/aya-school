import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

import '../../core/auth/session.dart';

/// Descriptor for a single shell destination across Mobile, Web, and Desktop.
@immutable
class RoleNavItem {
  const RoleNavItem({
    required this.tabIndex,
    required this.id,
    required this.label,
    required this.icon,
    required this.selectedIcon,
    required this.group,
    this.badgeCount = 0,
  });

  final int tabIndex;
  final String id;
  final String label;
  final IconData icon;
  final IconData selectedIcon;
  final String group;
  final int badgeCount;
}

/// Canonical tab indices mapped in `HomeShellView._buildTabContent`.
abstract final class ShellTab {
  static const int overview =
      0; // Today / Overview (ALWAYS Tab 0 per DESIGN.md)
  static const int attendance = 1;
  static const int notices = 2;
  static const int timetable = 3;
  static const int documents = 4;
  static const int schoolOps = 5;
  static const int learning = 6;
  static const int settings = 7;
  static const int more = 8; // WorkspaceHubView ("More" / "All tools")
}

/// Role-adaptive navigation configs implementing `bucket-00-shells-auth-kids.md` §2 (`B0-1`).
abstract final class RoleNavConfig {
  static List<RoleNavItem> sidebarItemsFor(ActiveContext active) {
    final base = <RoleNavItem>[
      RoleNavItem(
        tabIndex: ShellTab.overview,
        id: 'overview',
        label: _overviewLabelFor(active.role),
        icon: Icons.today_outlined,
        selectedIcon: Icons.today,
        group: _primaryGroupFor(active.role),
      ),
    ];

    switch (active.role) {
      case AyaRole.student:
        base.addAll(const [
          RoleNavItem(
            tabIndex: ShellTab.timetable,
            id: 'timetable',
            label: 'Timetable',
            icon: Icons.schedule_outlined,
            selectedIcon: Icons.schedule,
            group: 'Daily',
          ),
          RoleNavItem(
            tabIndex: ShellTab.attendance,
            id: 'attendance',
            label: 'Attendance',
            icon: Icons.fact_check_outlined,
            selectedIcon: Icons.fact_check,
            group: 'Daily',
          ),
          RoleNavItem(
            tabIndex: ShellTab.learning,
            id: 'tasks',
            label: 'Tasks & Learn',
            icon: Icons.menu_book_outlined,
            selectedIcon: Icons.menu_book,
            group: 'Study',
          ),
          RoleNavItem(
            tabIndex: ShellTab.documents,
            id: 'docs',
            label: 'Docs',
            icon: Icons.folder_copy_outlined,
            selectedIcon: Icons.folder_copy,
            group: 'Study',
          ),
          RoleNavItem(
            tabIndex: ShellTab.notices,
            id: 'notices',
            label: 'Notices',
            icon: Icons.campaign_outlined,
            selectedIcon: Icons.campaign,
            group: 'Campus',
          ),
        ]);
      case AyaRole.teacher:
        base.addAll(const [
          RoleNavItem(
            tabIndex: ShellTab.attendance,
            id: 'attendance',
            label: 'Attendance',
            icon: Icons.fact_check_outlined,
            selectedIcon: Icons.fact_check,
            group: 'Today',
          ),
          RoleNavItem(
            tabIndex: ShellTab.timetable,
            id: 'timetable',
            label: 'Timetable',
            icon: Icons.schedule_outlined,
            selectedIcon: Icons.schedule,
            group: 'Today',
          ),
          RoleNavItem(
            tabIndex: ShellTab.learning,
            id: 'learning',
            label: 'Classes & Tasks',
            icon: Icons.menu_book_outlined,
            selectedIcon: Icons.menu_book,
            group: 'Teaching',
          ),
          RoleNavItem(
            tabIndex: ShellTab.notices,
            id: 'notices',
            label: 'Notices',
            icon: Icons.campaign_outlined,
            selectedIcon: Icons.campaign,
            group: 'Campus',
          ),
          RoleNavItem(
            tabIndex: ShellTab.documents,
            id: 'docs',
            label: 'Docs',
            icon: Icons.folder_copy_outlined,
            selectedIcon: Icons.folder_copy,
            group: 'Campus',
          ),
        ]);
      case AyaRole.guardian:
        base.addAll(const [
          RoleNavItem(
            tabIndex: ShellTab.attendance,
            id: 'progress',
            label: 'Attendance',
            icon: Icons.fact_check_outlined,
            selectedIcon: Icons.fact_check,
            group: 'My Child',
          ),
          RoleNavItem(
            tabIndex: ShellTab.timetable,
            id: 'timetable',
            label: 'Timetable',
            icon: Icons.schedule_outlined,
            selectedIcon: Icons.schedule,
            group: 'My Child',
          ),
          RoleNavItem(
            tabIndex: ShellTab.learning,
            id: 'learning',
            label: 'Learning',
            icon: Icons.menu_book_outlined,
            selectedIcon: Icons.menu_book,
            group: 'My Child',
          ),
          RoleNavItem(
            tabIndex: ShellTab.notices,
            id: 'notices',
            label: 'Notices',
            icon: Icons.campaign_outlined,
            selectedIcon: Icons.campaign,
            group: 'School',
          ),
          RoleNavItem(
            tabIndex: ShellTab.documents,
            id: 'docs',
            label: 'Docs',
            icon: Icons.folder_copy_outlined,
            selectedIcon: Icons.folder_copy,
            group: 'School',
          ),
        ]);
      case AyaRole.staff:
        final dept = active.staffDepartment;
        final deptGroup = switch (dept) {
          AyaStaffDepartment.registrar => 'Registrar',
          AyaStaffDepartment.hrConfidential => 'HR Office',
          AyaStaffDepartment.accountsFinance => 'Accounts',
          AyaStaffDepartment.transportCompliance => 'Transport',
          AyaStaffDepartment.examCell => 'Exam Cell',
          null => 'Department',
        };
        base.addAll([
          const RoleNavItem(
            tabIndex: ShellTab.attendance,
            id: 'attendance',
            label: 'Attendance',
            icon: Icons.fact_check_outlined,
            selectedIcon: Icons.fact_check,
            group: 'Daily',
          ),
          const RoleNavItem(
            tabIndex: ShellTab.timetable,
            id: 'timetable',
            label: 'Timetable',
            icon: Icons.schedule_outlined,
            selectedIcon: Icons.schedule,
            group: 'Daily',
          ),
          const RoleNavItem(
            tabIndex: ShellTab.notices,
            id: 'notices',
            label: 'Notices',
            icon: Icons.campaign_outlined,
            selectedIcon: Icons.campaign,
            group: 'Daily',
          ),
          RoleNavItem(
            tabIndex: ShellTab.documents,
            id: 'docs',
            label: 'Docs Vault',
            icon: Icons.folder_copy_outlined,
            selectedIcon: Icons.folder_copy,
            group: deptGroup,
          ),
          RoleNavItem(
            tabIndex: ShellTab.schoolOps,
            id: 'ops',
            label: 'Operations',
            icon: Icons.account_tree_outlined,
            selectedIcon: Icons.account_tree,
            group: deptGroup,
          ),
        ]);
      case AyaRole.principal:
      case AyaRole.schoolAdmin:
      case AyaRole.mainAdmin:
        base.addAll(const [
          RoleNavItem(
            tabIndex: ShellTab.attendance,
            id: 'attendance',
            label: 'Attendance',
            icon: Icons.fact_check_outlined,
            selectedIcon: Icons.fact_check,
            group: 'Daily',
          ),
          RoleNavItem(
            tabIndex: ShellTab.timetable,
            id: 'timetable',
            label: 'Timetable',
            icon: Icons.schedule_outlined,
            selectedIcon: Icons.schedule,
            group: 'Daily',
          ),
          RoleNavItem(
            tabIndex: ShellTab.notices,
            id: 'notices',
            label: 'Notices',
            icon: Icons.campaign_outlined,
            selectedIcon: Icons.campaign,
            group: 'Daily',
          ),
          RoleNavItem(
            tabIndex: ShellTab.learning,
            id: 'learning',
            label: 'Academics',
            icon: Icons.menu_book_outlined,
            selectedIcon: Icons.menu_book,
            group: 'Academics',
          ),
          RoleNavItem(
            tabIndex: ShellTab.schoolOps,
            id: 'ops',
            label: 'Admin Setup',
            icon: Icons.account_tree_outlined,
            selectedIcon: Icons.account_tree,
            group: 'System',
          ),
          RoleNavItem(
            tabIndex: ShellTab.documents,
            id: 'docs',
            label: 'Docs Vault',
            icon: Icons.folder_copy_outlined,
            selectedIcon: Icons.folder_copy,
            group: 'System',
          ),
        ]);
      case AyaRole.trustee:
        base.addAll(const [
          RoleNavItem(
            tabIndex: ShellTab.attendance,
            id: 'absentees',
            label: 'Attendance',
            icon: Icons.fact_check_outlined,
            selectedIcon: Icons.fact_check,
            group: 'Oversight',
          ),
          RoleNavItem(
            tabIndex: ShellTab.learning,
            id: 'academics',
            label: 'Academics',
            icon: Icons.menu_book_outlined,
            selectedIcon: Icons.menu_book,
            group: 'Oversight',
          ),
          RoleNavItem(
            tabIndex: ShellTab.notices,
            id: 'notices',
            label: 'Notices',
            icon: Icons.campaign_outlined,
            selectedIcon: Icons.campaign,
            group: 'Comms',
          ),
          RoleNavItem(
            tabIndex: ShellTab.documents,
            id: 'docs',
            label: 'Docs',
            icon: Icons.folder_copy_outlined,
            selectedIcon: Icons.folder_copy,
            group: 'Comms',
          ),
        ]);
      case AyaRole.exStudent:
        base.addAll(const [
          RoleNavItem(
            tabIndex: ShellTab.notices,
            id: 'notices',
            label: 'Notices',
            icon: Icons.campaign_outlined,
            selectedIcon: Icons.campaign,
            group: 'Community',
          ),
          RoleNavItem(
            tabIndex: ShellTab.documents,
            id: 'vault',
            label: 'Vault',
            icon: Icons.folder_copy_outlined,
            selectedIcon: Icons.folder_copy,
            group: 'Records',
          ),
        ]);
      case AyaRole.juniorKids:
      case AyaRole.guest:
      case AyaRole.unknown:
        break;
    }

    base.add(
      const RoleNavItem(
        tabIndex: ShellTab.more,
        id: 'more',
        label: 'All Tools',
        icon: Icons.grid_view_outlined,
        selectedIcon: Icons.grid_view,
        group: 'System',
      ),
    );
    base.add(
      const RoleNavItem(
        tabIndex: ShellTab.settings,
        id: 'settings',
        label: 'Settings',
        icon: Icons.settings_outlined,
        selectedIcon: Icons.settings,
        group: 'System',
      ),
    );
    return base;
  }

  /// Role-adaptive mobile bottom bar (`<600px`, strictly max 5 tabs, Tab 0 = Today/Overview).
  static List<RoleNavItem> compactBarItemsFor(ActiveContext active) {
    final all = sidebarItemsFor(active);
    final preferred = <RoleNavItem>[];
    for (final item in all) {
      if (item.tabIndex == ShellTab.more ||
          item.tabIndex == ShellTab.settings) {
        continue;
      }
      preferred.add(
        RoleNavItem(
          tabIndex: item.tabIndex,
          id: item.id,
          label: _compactLabelFor(item.label),
          icon: item.icon,
          selectedIcon: item.selectedIcon,
          group: item.group,
          badgeCount: item.badgeCount,
        ),
      );
      if (preferred.length == 4) break;
    }
    preferred.add(
      const RoleNavItem(
        tabIndex: ShellTab.more,
        id: 'more',
        label: 'More',
        icon: Icons.grid_view_outlined,
        selectedIcon: Icons.grid_view,
        group: 'System',
      ),
    );
    return preferred;
  }

  static String _compactLabelFor(String label) => switch (label) {
    'Attendance' => 'Roll',
    'Classes & Tasks' => 'Classes',
    'Tasks & Learn' => 'Tasks',
    'School Setup' => 'Setup',
    'Admin Setup' => 'Admin',
    'Docs Vault' => 'Docs',
    'Academics' => 'Learn',
    _ => label,
  };

  /// Concise `<= 8` char label for the `72px` Web Medium NavigationRail.
  static String railLabelFor(RoleNavItem item) => switch (item.tabIndex) {
    ShellTab.attendance => 'Roll',
    ShellTab.timetable => 'Plan',
    ShellTab.learning =>
      item.id == 'tasks'
          ? 'Tasks'
          : (item.id == 'academics' ? 'Learn' : 'Classes'),
    ShellTab.schoolOps => item.id == 'ops' ? 'Admin' : 'Ops',
    ShellTab.documents => 'Docs',
    ShellTab.more => 'Tools',
    _ => item.label.split(' ').first,
  };

  /// URL query `?tab=` slug for [tabIndex].
  static String urlKeyForTab(int tabIndex) => switch (tabIndex) {
    ShellTab.overview => 'today',
    ShellTab.attendance => 'roll',
    ShellTab.notices => 'notices',
    ShellTab.timetable => 'timetable',
    ShellTab.documents => 'docs',
    ShellTab.schoolOps => 'ops',
    ShellTab.learning => 'learning',
    ShellTab.settings => 'settings',
    ShellTab.more => 'tools',
    _ => 'today',
  };

  /// Resolves a `?tab=` URL slug or item ID into a [ShellTab] index if valid.
  static int? tabIndexFromUrlKey(String? rawKey, List<RoleNavItem> allowed) {
    final key = rawKey?.trim().toLowerCase() ?? '';
    if (key.isEmpty) return null;
    for (final item in allowed) {
      if (item.id.toLowerCase() == key ||
          urlKeyForTab(item.tabIndex) == key ||
          '${item.tabIndex}' == key) {
        return item.tabIndex;
      }
    }
    return switch (key) {
      'overview' || 'today' || 'feed' => ShellTab.overview,
      'attendance' || 'roll' || 'progress' || 'absentees' =>
        allowed.any((i) => i.tabIndex == ShellTab.attendance)
            ? ShellTab.attendance
            : null,
      'notices' || 'alerts' =>
        allowed.any((i) => i.tabIndex == ShellTab.notices)
            ? ShellTab.notices
            : null,
      'timetable' || 'plan' =>
        allowed.any((i) => i.tabIndex == ShellTab.timetable)
            ? ShellTab.timetable
            : null,
      'docs' || 'documents' || 'vault' =>
        allowed.any((i) => i.tabIndex == ShellTab.documents)
            ? ShellTab.documents
            : null,
      'ops' || 'school_ops' || 'admin' =>
        allowed.any((i) => i.tabIndex == ShellTab.schoolOps)
            ? ShellTab.schoolOps
            : null,
      'learning' || 'classes' || 'tasks' || 'academics' =>
        allowed.any((i) => i.tabIndex == ShellTab.learning)
            ? ShellTab.learning
            : null,
      'settings' =>
        allowed.any((i) => i.tabIndex == ShellTab.settings)
            ? ShellTab.settings
            : null,
      'more' || 'tools' =>
        allowed.any((i) => i.tabIndex == ShellTab.more) ? ShellTab.more : null,
      _ => null,
    };
  }

  /// Converts [items] into [AyaSidebarItem] descriptors with `1–5` shortcut hints.
  static List<AyaSidebarItem> toAyaSidebarItems(List<RoleNavItem> items) {
    return [
      for (var i = 0; i < items.length; i++)
        AyaSidebarItem(
          id: items[i].id,
          label: items[i].label,
          icon: items[i].icon,
          selectedIcon: items[i].selectedIcon,
          badgeCount: items[i].badgeCount,
          group: items[i].group,
          shortcutHint: i < 5 ? '${i + 1}' : null,
        ),
    ];
  }

  static String _overviewLabelFor(AyaRole role) {
    return switch (role) {
      AyaRole.principal ||
      AyaRole.schoolAdmin ||
      AyaRole.trustee ||
      AyaRole.mainAdmin => 'Overview',
      AyaRole.exStudent => 'Feed',
      _ => 'Today',
    };
  }

  static String _primaryGroupFor(AyaRole role) {
    return switch (role) {
      AyaRole.principal || AyaRole.schoolAdmin => 'Command',
      AyaRole.trustee => 'Governance',
      AyaRole.guardian => 'My Child',
      AyaRole.exStudent => 'Community',
      AyaRole.teacher => 'Today',
      _ => 'Daily',
    };
  }
}
