import 'package:flutter/material.dart';

/// Accessible ring, placeholder fill, and ink tokens for one [AyaRoleRingGroup].
@immutable
class AyaRoleRingTokens {
  const AyaRoleRingTokens({
    required this.ring,
    required this.fill,
    required this.ink,
    required this.strokeWidth,
    required this.dashed,
  });

  final Color ring;
  final Color fill;
  final Color ink;
  final double strokeWidth;
  final bool dashed;

  static AyaRoleRingTokens lerp(
    AyaRoleRingTokens a,
    AyaRoleRingTokens b,
    double t,
  ) => AyaRoleRingTokens(
    ring: Color.lerp(a.ring, b.ring, t) ?? b.ring,
    fill: Color.lerp(a.fill, b.fill, t) ?? b.fill,
    ink: Color.lerp(a.ink, b.ink, t) ?? b.ink,
    strokeWidth: a.strokeWidth + (b.strokeWidth - a.strokeWidth) * t,
    dashed: t < 0.5 ? a.dashed : b.dashed,
  );
}

/// Six semantic avatar ring groups used to identify *who* a person is in
/// mixed-hierarchy school spaces.
enum AyaRoleRingGroup {
  leadership(
    label: 'Leadership',
    description: 'Principal, School Admin, Management',
    lightRing: Color(0xFF2F3E46),
    darkRing: Color(0xFFCBD5E1),
    lightFill: Color(0xFFE7ECEF),
    darkFill: Color(0xFF242E34),
    lightInk: Color(0xFF1E292E),
    darkInk: Color(0xFFF1F5F9),
    strokeWidth: 2.5,
  ),
  educator(
    label: 'Educator',
    description: 'Teachers & mentors',
    lightRing: Color(0xFF7E22CE),
    darkRing: Color(0xFFC084FC),
    lightFill: Color(0xFFF3E8FF),
    darkFill: Color(0xFF331B4B),
    lightInk: Color(0xFF581C87),
    darkInk: Color(0xFFE9D5FF),
  ),
  officeStaff(
    label: 'Office Staff',
    description: 'Operations, HR, Accounts & Exam Cell',
    lightRing: Color(0xFF0F766E),
    darkRing: Color(0xFF2DD4BF),
    lightFill: Color(0xFFCCFBF1),
    darkFill: Color(0xFF133A37),
    lightInk: Color(0xFF115E59),
    darkInk: Color(0xFF99F6E4),
  ),
  parent(
    label: 'Parent',
    description: 'Parents & guardians',
    lightRing: Color(0xFF36459B),
    darkRing: Color(0xFF818CF8),
    lightFill: Color(0xFFE0E7FF),
    darkFill: Color(0xFF1E1B4B),
    lightInk: Color(0xFF1E1B4B),
    darkInk: Color(0xFFE0E7FF),
  ),
  student(
    label: 'Student',
    description: 'Students & Young Kids',
    lightRing: Color(0xFF0369A1),
    darkRing: Color(0xFF38BDF8),
    lightFill: Color(0xFFE0F2FE),
    darkFill: Color(0xFF0E3046),
    lightInk: Color(0xFF075985),
    darkInk: Color(0xFFBAE6FD),
  ),
  alumniGuest(
    label: 'Alumni & Visitors',
    description: 'Past students & school guests',
    lightRing: Color(0xFF64748B),
    darkRing: Color(0xFF94A3B8),
    lightFill: Color(0xFFF1F5F9),
    darkFill: Color(0xFF1E293B),
    lightInk: Color(0xFF334155),
    darkInk: Color(0xFFE2E8F0),
    strokeWidth: 1.5,
    dashed: true,
  );

  const AyaRoleRingGroup({
    required this.label,
    required this.description,
    required this.lightRing,
    required this.darkRing,
    required this.lightFill,
    required this.darkFill,
    required this.lightInk,
    required this.darkInk,
    this.strokeWidth = 2.0,
    this.dashed = false,
  });

  final String label;
  final String description;
  final Color lightRing;
  final Color darkRing;
  final Color lightFill;
  final Color darkFill;
  final Color lightInk;
  final Color darkInk;
  final double strokeWidth;
  final bool dashed;

  /// Returns WCAG AA-verified ring, fill, and ink tokens for [brightness].
  AyaRoleRingTokens tokensFor(Brightness brightness) =>
      brightness == Brightness.light
          ? AyaRoleRingTokens(
            ring: lightRing,
            fill: lightFill,
            ink: lightInk,
            strokeWidth: strokeWidth,
            dashed: dashed,
          )
          : AyaRoleRingTokens(
            ring: darkRing,
            fill: darkFill,
            ink: darkInk,
            strokeWidth: strokeWidth,
            dashed: dashed,
          );
}

/// All 11 Aya role experiences mapped to semantic avatar ring groups.
enum AyaRoleThemeId {
  juniorKids(
    displayName: 'Young Kids',
    badgeLabel: 'Young Kids',
    chipLabel: 'Young Kids',
    ringGroup: AyaRoleRingGroup.student,
    roleIcon: Icons.toys_outlined,
    cardRadius: 24,
    controlRadius: 16,
    minTouchTargetHeight: 56,
  ),
  student(
    displayName: 'Student',
    badgeLabel: 'Student',
    chipLabel: 'Student',
    ringGroup: AyaRoleRingGroup.student,
    roleIcon: Icons.school_outlined,
  ),
  teacher(
    displayName: 'Educator',
    badgeLabel: 'Educator',
    chipLabel: 'Teacher',
    ringGroup: AyaRoleRingGroup.educator,
    roleIcon: Icons.co_present_outlined,
  ),
  guardian(
    displayName: 'Parent',
    badgeLabel: 'Parent',
    chipLabel: 'Parent',
    ringGroup: AyaRoleRingGroup.parent,
    roleIcon: Icons.family_restroom_outlined,
  ),
  staff(
    displayName: 'Office Staff',
    badgeLabel: 'Office Staff',
    chipLabel: 'Office Staff',
    ringGroup: AyaRoleRingGroup.officeStaff,
    roleIcon: Icons.badge_outlined,
  ),
  principal(
    displayName: 'Leadership',
    badgeLabel: 'Leadership',
    chipLabel: 'Principal',
    ringGroup: AyaRoleRingGroup.leadership,
    roleIcon: Icons.workspace_premium_outlined,
  ),
  schoolAdmin(
    displayName: 'School Admin',
    badgeLabel: 'School Admin',
    chipLabel: 'School Admin',
    ringGroup: AyaRoleRingGroup.leadership,
    roleIcon: Icons.domain_outlined,
  ),
  trustee(
    displayName: 'Governance',
    badgeLabel: 'Governance',
    chipLabel: 'Management',
    ringGroup: AyaRoleRingGroup.leadership,
    roleIcon: Icons.account_balance_outlined,
  ),
  exStudent(
    displayName: 'Alumni',
    badgeLabel: 'Alumni',
    chipLabel: 'Alumni',
    ringGroup: AyaRoleRingGroup.alumniGuest,
    roleIcon: Icons.diversity_3_outlined,
  ),
  guest(
    displayName: 'Explorer',
    badgeLabel: 'Explorer',
    chipLabel: 'Visitor',
    ringGroup: AyaRoleRingGroup.alumniGuest,
    roleIcon: Icons.explore_outlined,
  ),
  mainAdmin(
    displayName: 'Platform Admin',
    badgeLabel: 'Platform Admin',
    chipLabel: 'Platform Admin',
    ringGroup: AyaRoleRingGroup.leadership,
    roleIcon: Icons.admin_panel_settings_outlined,
  );

  const AyaRoleThemeId({
    required this.displayName,
    required this.badgeLabel,
    required this.chipLabel,
    required this.ringGroup,
    required this.roleIcon,
    this.cardRadius = 12,
    this.controlRadius = 8,
    this.minTouchTargetHeight = 52,
  });

  /// Human-readable role title.
  final String displayName;

  /// Compact pill label for headers and context switchers.
  final String badgeLabel;

  /// Specific plain-English sub-role label shown inside `AppRoleChip` and tooltips.
  final String chipLabel;

  /// Semantic avatar ring group identifying this role visually.
  final AyaRoleRingGroup ringGroup;

  /// Canonical Material icon representing this role.
  final IconData roleIcon;

  /// Card corner radius (`24px` softer tactile cards for Junior Kids, `12px` standard).
  final double cardRadius;

  /// Control corner radius (`16px` for Junior Kids, `8px` standard).
  final double controlRadius;

  /// Minimum interactive button height (`56px` high-contrast target for Junior Kids).
  final double minTouchTargetHeight;

  /// Returns the avatar ring outline color for this role in [brightness].
  Color ringColorFor(Brightness brightness) =>
      ringGroup.tokensFor(brightness).ring;

  /// Exhaustive fail-closed resolver covering all 27 legacy `USER_SUB_ACCOUNT_TYPE`
  /// strings plus canonical snake_case wire values. Returns `null` for unknown,
  /// empty, or null role strings (never defaults to `teacher` or `schoolAdmin`).
  static AyaRoleThemeId? tryFromRoleKey(String? rawRole) {
    final normalized =
        rawRole?.trim().toLowerCase().replaceAll(RegExp(r'[\s_-]+'), '') ?? '';
    return switch (normalized) {
      'malestudentjr' ||
      'femalestudentjr' ||
      'juniorkids' ||
      'mainkids' ||
      'kids' => AyaRoleThemeId.juniorKids,
      'student' ||
      'malestudent' ||
      'femalestudent' ||
      'malestudentsr' ||
      'femalestudentsr' ||
      'seniorstudent' => AyaRoleThemeId.student,
      'teacher' || 'teachertypea' || 'teachertypeb' => AyaRoleThemeId.teacher,
      'guardian' ||
      'parent' ||
      'guardiantypea' ||
      'guardiantypeb' ||
      'guardiantypec' => AyaRoleThemeId.guardian,
      'staff' ||
      'stafftypea' ||
      'stafftypeb' ||
      'stafftypec' ||
      'stafftyped' => AyaRoleThemeId.staff,
      'principal' => AyaRoleThemeId.principal,
      'schooladmin' || 'admin' => AyaRoleThemeId.schoolAdmin,
      'trustee' => AyaRoleThemeId.trustee,
      'exstudent' ||
      'exstudentmale' ||
      'exstudentfemale' ||
      'alumni' => AyaRoleThemeId.exStudent,
      'guest' => AyaRoleThemeId.guest,
      'main' || 'mainadmin' || 'superadmin' => AyaRoleThemeId.mainAdmin,
      _ => null,
    };
  }

  /// Resolves an API or legacy Android role identifier into an [AyaRoleThemeId].
  ///
  /// Prefer [tryFromRoleKey] in RBAC and routing code so unknown roles fail closed.
  static AyaRoleThemeId fromRoleKey(String? rawRole) =>
      tryFromRoleKey(rawRole) ?? AyaRoleThemeId.guest;
}

/// Accessible color tokens for a Back-Office Staff department pill.
@immutable
class AyaDepartmentPillTokens {
  const AyaDepartmentPillTokens({
    required this.background,
    required this.foreground,
    required this.border,
  });

  final Color background;
  final Color foreground;
  final Color border;

  static AyaDepartmentPillTokens lerp(
    AyaDepartmentPillTokens a,
    AyaDepartmentPillTokens b,
    double t,
  ) => AyaDepartmentPillTokens(
    background: Color.lerp(a.background, b.background, t) ?? b.background,
    foreground: Color.lerp(a.foreground, b.foreground, t) ?? b.foreground,
    border: Color.lerp(a.border, b.border, t) ?? b.border,
  );
}

/// Back-office staff departments mapped to DMS 2.0 RBAC scopes and semantic pills.
enum AyaStaffDepartment {
  registrar(
    label: 'Registrar',
    rbacScope: 'admissions_office',
    icon: Icons.how_to_reg_outlined,
    lightTokens: AyaDepartmentPillTokens(
      background: Color(0xFFE0ECF8),
      foreground: Color(0xFF123962),
      border: Color(0xFFB3CCE6),
    ),
    darkTokens: AyaDepartmentPillTokens(
      background: Color(0xFF16324F),
      foreground: Color(0xFFD6E8FA),
      border: Color(0xFF2B527A),
    ),
  ),
  hrConfidential(
    label: 'HR Confidential',
    rbacScope: 'hr_confidential',
    icon: Icons.lock_person_outlined,
    lightTokens: AyaDepartmentPillTokens(
      background: Color(0xFFF3E3F5),
      foreground: Color(0xFF521B5B),
      border: Color(0xFFD9B6DF),
    ),
    darkTokens: AyaDepartmentPillTokens(
      background: Color(0xFF42194A),
      foreground: Color(0xFFF5DCF8),
      border: Color(0xFF6C3377),
    ),
  ),
  accountsFinance(
    label: 'Accounts & Finance',
    rbacScope: 'accounts_finance',
    icon: Icons.account_balance_wallet_outlined,
    lightTokens: AyaDepartmentPillTokens(
      background: Color(0xFFDDF0E6),
      foreground: Color(0xFF10462E),
      border: Color(0xFFAED7C1),
    ),
    darkTokens: AyaDepartmentPillTokens(
      background: Color(0xFF123B29),
      foreground: Color(0xFFD2F0E0),
      border: Color(0xFF256147),
    ),
  ),
  transportCompliance(
    label: 'Transport & Compliance',
    rbacScope: 'operations_compliance',
    icon: Icons.directions_bus_outlined,
    lightTokens: AyaDepartmentPillTokens(
      background: Color(0xFFF9E9D2),
      foreground: Color(0xFF5E3706),
      border: Color(0xFFE5C597),
    ),
    darkTokens: AyaDepartmentPillTokens(
      background: Color(0xFF4A2C07),
      foreground: Color(0xFFFCE7C8),
      border: Color(0xFF784B14),
    ),
  ),
  examCell(
    label: 'Exam Cell',
    rbacScope: 'exam_confidential',
    icon: Icons.verified_user_outlined,
    lightTokens: AyaDepartmentPillTokens(
      background: Color(0xFFFBE2E0),
      foreground: Color(0xFF691914),
      border: Color(0xFFE8B4B0),
    ),
    darkTokens: AyaDepartmentPillTokens(
      background: Color(0xFF521612),
      foreground: Color(0xFFFCDCD9),
      border: Color(0xFF822B25),
    ),
  );

  const AyaStaffDepartment({
    required this.label,
    required this.rbacScope,
    required this.icon,
    required this.lightTokens,
    required this.darkTokens,
  });

  final String label;
  final String rbacScope;
  final IconData icon;
  final AyaDepartmentPillTokens lightTokens;
  final AyaDepartmentPillTokens darkTokens;

  /// Returns WCAG AA contrast-verified pill tokens for [brightness].
  AyaDepartmentPillTokens tokensFor(Brightness brightness) =>
      brightness == Brightness.light ? lightTokens : darkTokens;

  /// Resolves a backend DMS 2.0 RBAC scope into an [AyaStaffDepartment], if matched.
  static AyaStaffDepartment? fromRbacScope(String? scope) {
    final normalized = scope?.trim().toLowerCase() ?? '';
    for (final department in AyaStaffDepartment.values) {
      if (department.rbacScope == normalized) return department;
    }
    return null;
  }
}

/// Theme extension carrying active Aya role metadata, 6 role-ring groups,
/// and staff department pill tokens.
@immutable
class AyaRoleThemeExtension extends ThemeExtension<AyaRoleThemeExtension> {
  const AyaRoleThemeExtension({
    required this.role,
    required this.effectiveSeed,
    required this.roleRings,
    required this.departmentPills,
  });

  factory AyaRoleThemeExtension.forRole({
    required AyaRoleThemeId role,
    required Color effectiveSeed,
    required Brightness brightness,
  }) => AyaRoleThemeExtension(
    role: role,
    effectiveSeed: effectiveSeed,
    roleRings: {
      for (final group in AyaRoleRingGroup.values)
        group: group.tokensFor(brightness),
    },
    departmentPills: {
      for (final dept in AyaStaffDepartment.values)
        dept: dept.tokensFor(brightness),
    },
  );

  final AyaRoleThemeId role;
  final Color effectiveSeed;
  final Map<AyaRoleRingGroup, AyaRoleRingTokens> roleRings;
  final Map<AyaStaffDepartment, AyaDepartmentPillTokens> departmentPills;

  /// Resolves avatar ring tokens for [group].
  AyaRoleRingTokens tokensForGroup(
    AyaRoleRingGroup group, {
    Brightness brightness = Brightness.light,
  }) => roleRings[group] ?? group.tokensFor(brightness);

  /// Resolves pill tokens for [department].
  AyaDepartmentPillTokens tokensForDepartment(
    AyaStaffDepartment department, {
    Brightness brightness = Brightness.light,
  }) => departmentPills[department] ?? department.tokensFor(brightness);

  @override
  AyaRoleThemeExtension copyWith({
    AyaRoleThemeId? role,
    Color? effectiveSeed,
    Map<AyaRoleRingGroup, AyaRoleRingTokens>? roleRings,
    Map<AyaStaffDepartment, AyaDepartmentPillTokens>? departmentPills,
  }) => AyaRoleThemeExtension(
    role: role ?? this.role,
    effectiveSeed: effectiveSeed ?? this.effectiveSeed,
    roleRings: roleRings ?? this.roleRings,
    departmentPills: departmentPills ?? this.departmentPills,
  );

  @override
  AyaRoleThemeExtension lerp(
    covariant ThemeExtension<AyaRoleThemeExtension>? other,
    double t,
  ) {
    if (other is! AyaRoleThemeExtension) return this;
    return AyaRoleThemeExtension(
      role: t < 0.5 ? role : other.role,
      effectiveSeed:
          Color.lerp(effectiveSeed, other.effectiveSeed, t) ??
          other.effectiveSeed,
      roleRings: {
        for (final group in AyaRoleRingGroup.values)
          group: AyaRoleRingTokens.lerp(
            roleRings[group] ?? group.tokensFor(Brightness.light),
            other.roleRings[group] ?? group.tokensFor(Brightness.light),
            t,
          ),
      },
      departmentPills: {
        for (final dept in AyaStaffDepartment.values)
          dept: AyaDepartmentPillTokens.lerp(
            departmentPills[dept] ?? dept.tokensFor(Brightness.light),
            other.departmentPills[dept] ?? dept.tokensFor(Brightness.light),
            t,
          ),
      },
    );
  }
}

/// Semantic pill displaying a Back-Office Staff department scope.
class AppDepartmentPill extends StatelessWidget {
  const AppDepartmentPill({
    required this.department,
    this.showIcon = true,
    super.key,
  });

  final AyaStaffDepartment department;
  final bool showIcon;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final ext = theme.extension<AyaRoleThemeExtension>();
    final tokens =
        ext?.tokensForDepartment(department, brightness: theme.brightness) ??
        department.tokensFor(theme.brightness);

    return Semantics(
      label: '${department.label} department',
      child: DecoratedBox(
        decoration: BoxDecoration(
          color: tokens.background,
          borderRadius: BorderRadius.circular(999),
          border: Border.all(color: tokens.border),
        ),
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
          child: Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              if (showIcon) ...[
                Icon(department.icon, size: 14, color: tokens.foreground),
                const SizedBox(width: 6),
              ],
              Flexible(
                child: Text(
                  department.label,
                  style: theme.textTheme.labelMedium?.copyWith(
                    color: tokens.foreground,
                    fontWeight: FontWeight.w600,
                  ),
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
