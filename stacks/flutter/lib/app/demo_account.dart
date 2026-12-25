import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

import '../core/auth/mock_auth_api.dart';

class DemoAccount {
  const DemoAccount({
    required this.label,
    required this.roleSummary,
    required this.identifier,
    required this.password,
    this.roleLabel = '',
    this.roleThemeId = AyaRoleThemeId.teacher,
  });

  static const List<DemoAccount> presets = <DemoAccount>[
    DemoAccount(
      label: 'Teacher (Kabir)',
      roleLabel: 'Educator',
      roleThemeId: AyaRoleThemeId.teacher,
      roleSummary: 'Class Teacher • Mark attendance & publish notices',
      identifier: MockAuthApi.teacherIdentifier,
      password: MockAuthApi.demoPassword,
    ),
    DemoAccount(
      label: 'Subject Teacher (Priya)',
      roleLabel: 'Educator',
      roleThemeId: AyaRoleThemeId.teacher,
      roleSummary: 'Subject Teacher • Lecture attendance & learning',
      identifier: MockAuthApi.subjectTeacherIdentifier,
      password: MockAuthApi.demoPassword,
    ),
    DemoAccount(
      label: 'Junior Kids (Aarav)',
      roleLabel: 'Young Kids',
      roleThemeId: AyaRoleThemeId.juniorKids,
      roleSummary: '12-Tile Visual OS • Kindergarten & primary view',
      identifier: MockAuthApi.juniorIdentifier,
      password: MockAuthApi.demoPassword,
    ),
    DemoAccount(
      label: 'Student (Asha)',
      roleLabel: 'Student',
      roleThemeId: AyaRoleThemeId.student,
      roleSummary: 'Aya Demo Academy • Grade 5-A student workspace',
      identifier: MockAuthApi.studentIdentifier,
      password: MockAuthApi.demoPassword,
    ),
    DemoAccount(
      label: 'Guardian (Meera)',
      roleLabel: 'Parent',
      roleThemeId: AyaRoleThemeId.guardian,
      roleSummary: 'Family Workspace • Switch between Asha & Rohan',
      identifier: MockAuthApi.guardianIdentifier,
      password: MockAuthApi.demoPassword,
    ),
    DemoAccount(
      label: 'Staff Registrar (Neha)',
      roleLabel: 'Office Staff',
      roleThemeId: AyaRoleThemeId.staff,
      roleSummary: 'Admissions & Registrar • Enrolments & approvals',
      identifier: MockAuthApi.staffRegistrarIdentifier,
      password: MockAuthApi.demoPassword,
    ),
    DemoAccount(
      label: 'Staff HR (Ritu)',
      roleLabel: 'Office Staff',
      roleThemeId: AyaRoleThemeId.staff,
      roleSummary: 'HR Confidential • Staff records & rolls',
      identifier: MockAuthApi.staffHrIdentifier,
      password: MockAuthApi.demoPassword,
    ),
    DemoAccount(
      label: 'Staff Accounts (Suresh)',
      roleLabel: 'Office Staff',
      roleThemeId: AyaRoleThemeId.staff,
      roleSummary: 'Accounts & Finance • Fees, receipts & cashflow',
      identifier: MockAuthApi.staffAccountsIdentifier,
      password: MockAuthApi.demoPassword,
    ),
    DemoAccount(
      label: 'Staff Transport (Rajesh)',
      roleLabel: 'Office Staff',
      roleThemeId: AyaRoleThemeId.staff,
      roleSummary: 'Operations & Compliance • Fleet & safety docs',
      identifier: MockAuthApi.staffTransportIdentifier,
      password: MockAuthApi.demoPassword,
    ),
    DemoAccount(
      label: 'Principal (Dr. Nair)',
      roleLabel: 'Leadership',
      roleThemeId: AyaRoleThemeId.principal,
      roleSummary: 'Leadership • Campus overview, approvals & governance',
      identifier: MockAuthApi.principalIdentifier,
      password: MockAuthApi.demoPassword,
    ),
    DemoAccount(
      label: 'School Admin (Dev)',
      roleLabel: 'School Admin',
      roleThemeId: AyaRoleThemeId.schoolAdmin,
      roleSummary: 'Campus ERP • Multi-school & multi-role switcher',
      identifier: MockAuthApi.adminIdentifier,
      password: MockAuthApi.demoPassword,
    ),
    DemoAccount(
      label: 'Trustee (Kulkarni)',
      roleLabel: 'Governance',
      roleThemeId: AyaRoleThemeId.trustee,
      roleSummary: 'Governance • Read-audit KPIs & finance oversight',
      identifier: MockAuthApi.trusteeIdentifier,
      password: MockAuthApi.demoPassword,
    ),
    DemoAccount(
      label: 'Alumni (Sana)',
      roleLabel: 'Alumni',
      roleThemeId: AyaRoleThemeId.exStudent,
      roleSummary: 'Alumni Portal • Transcripts, certificates & notices',
      identifier: MockAuthApi.alumniIdentifier,
      password: MockAuthApi.demoPassword,
    ),
    DemoAccount(
      label: 'Guest (Visitor)',
      roleLabel: 'Explorer',
      roleThemeId: AyaRoleThemeId.guest,
      roleSummary: 'School Explorer • Public profiles & board results',
      identifier: MockAuthApi.guestIdentifier,
      password: MockAuthApi.demoPassword,
    ),
    DemoAccount(
      label: 'Founder (Super-Admin)',
      roleLabel: 'Platform Admin',
      roleThemeId: AyaRoleThemeId.mainAdmin,
      roleSummary: 'Founder Console • Cross-school multi-tenant control',
      identifier: MockAuthApi.founderIdentifier,
      password: MockAuthApi.demoPassword,
    ),
  ];

  final String label;
  final String roleLabel;
  final AyaRoleThemeId roleThemeId;
  final String roleSummary;
  final String identifier;
  final String password;

  String get displayRoleLabel =>
      roleLabel.isNotEmpty ? roleLabel : roleThemeId.displayName;

  IconData get roleIcon => roleThemeId.roleIcon;

  /// Resolves a `?demo=<role>` query parameter (`student`, `teacher`/`educator`,
  /// `parent`/`guardian`, `principal`/`leadership`, `staff`/`office_staff`, `kids`, etc.)
  /// to the matching [DemoAccount] preset.
  static DemoAccount? matchQueryRole(
    String? rawRole,
    List<DemoAccount> accounts,
  ) {
    final normalized = (rawRole ?? '')
        .trim()
        .toLowerCase()
        .replaceAll('-', '_')
        .replaceAll(' ', '_');
    if (normalized.isEmpty) return null;

    final targetIdentifier = switch (normalized) {
      'student' => MockAuthApi.studentIdentifier,
      'teacher' ||
      'class_teacher' ||
      'educator' => MockAuthApi.teacherIdentifier,
      'subject_teacher' || 'subject' => MockAuthApi.subjectTeacherIdentifier,
      'parent' || 'guardian' => MockAuthApi.guardianIdentifier,
      'principal' || 'leadership' => MockAuthApi.principalIdentifier,
      'admin' || 'school_admin' => MockAuthApi.adminIdentifier,
      'staff' ||
      'office_staff' ||
      'registrar' ||
      'staff_registrar' => MockAuthApi.staffRegistrarIdentifier,
      'hr' || 'staff_hr' => MockAuthApi.staffHrIdentifier,
      'accounts' ||
      'finance' ||
      'staff_accounts' => MockAuthApi.staffAccountsIdentifier,
      'transport' || 'staff_transport' => MockAuthApi.staffTransportIdentifier,
      'kids' ||
      'junior' ||
      'junior_kids' ||
      'young_kids' => MockAuthApi.juniorIdentifier,
      'trustee' || 'governance' => MockAuthApi.trusteeIdentifier,
      'alumni' || 'ex_student' => MockAuthApi.alumniIdentifier,
      'guest' || 'explorer' => MockAuthApi.guestIdentifier,
      'founder' ||
      'super_admin' ||
      'main_admin' ||
      'platform_admin' => MockAuthApi.founderIdentifier,
      _ => null,
    };
    if (targetIdentifier == null) return null;

    for (final account in accounts) {
      if (account.identifier.toLowerCase() == targetIdentifier.toLowerCase()) {
        return account;
      }
    }
    return null;
  }
}
