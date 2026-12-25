/// Single source of truth for display-layer humanization, Indian date
/// formatting, and Indian currency formatting across the Aya Flutter client.
abstract final class AyaLabels {
  static const Map<String, String> _knownCodes = <String, String>{
    // Registration & onboarding stages
    'school_role_selected': 'Awaiting Verification',
    'account_created': 'Account Created',
    'otp_verified': 'OTP Verified',
    'otp_resent': 'OTP Resent',
    'pending_approval': 'Pending Approval',
    'pending_review': 'Pending Review',

    // Roles & sub-roles
    'junior_kids': 'Young Kids',
    'student': 'Student',
    'guardian': 'Parent',
    'guardian_type_a': 'Primary Guardian',
    'guardian_type_b': 'Secondary Guardian',
    'guardian_type_c': 'Authorized Guardian',
    'teacher': 'Educator',
    'teacher_type_a': 'Class Teacher',
    'teacher_type_b': 'Subject Teacher',
    'staff': 'Office Staff',
    'staff_type_a': 'Registrar',
    'staff_type_b': 'HR Office',
    'staff_type_c': 'Accounts',
    'staff_type_d': 'Transport',
    'principal': 'Principal',
    'school_admin': 'School Admin',
    'trustee': 'Trustee',
    'ex_student': 'Alumni',
    'guest': 'Explorer',
    'main_admin': 'Platform Admin',

    // Employment & hiring
    'full_time': 'Full-time',
    'part_time': 'Part-time',
    'contract': 'Contract',
    'visiting': 'Visiting',

    // Finance & documents
    'cash_flow': 'Transaction',
    'fee_payment': 'Fee Payment',
    'fee_receipt': 'Fee Receipt',
    'dms_2_0': 'Document Vault',
    'dms 2.0': 'Document Vault',
    'certificate_issued': 'Certificate Issued',
    'board_circular': 'Board Circular',
    'education_dept': 'Education Dept.',
    'leaving_certificate': 'Leaving Certificate',
    'bonafide_certificate': 'Bonafide Certificate',
    'character_certificate': 'Character Certificate',
    'transfer_certificate': 'Transfer Certificate',
    'transcript': 'Transcript',

    // Attendance states
    'not_marked': 'Not marked',
    'all_present': 'All present',
    'marked': 'Marked',
  };

  static const Map<int, String> defaultDivisions = <int, String>{
    1: 'Grade 5-A',
    2: 'Grade 5-B',
    3: 'Grade 6-A',
    4: 'Grade 10-A',
    5: 'KG-A',
  };

  static const List<String> _weekdaysShort = <String>[
    'Mon',
    'Tue',
    'Wed',
    'Thu',
    'Fri',
    'Sat',
    'Sun',
  ];

  static const List<String> _monthsShort = <String>[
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

  static final RegExp _dmsRefPattern = RegExp(
    r'\bDMS\s*(?:2\.0|#\s*\d+)\b',
    caseSensitive: false,
  );
  static final RegExp _seedCodePattern = RegExp(
    r'\s*[•·\-–—]?\s*\bAYA-[A-Z0-9-]+\b',
    caseSensitive: false,
  );
  static final RegExp _primeRefPattern = RegExp(
    r'\s*\(?\bPrime\s*#\s*\d+\)?',
    caseSensitive: false,
  );
  static final RegExp _leaveRefPattern = RegExp(
    r'\s*\(?\bleave\s*#\s*\d+\)?',
    caseSensitive: false,
  );
  static final RegExp _parenIdPattern = RegExp(r'\s*\(#\s*\d+\)');
  static final RegExp _divRefPattern = RegExp(
    r'\bDiv\s*#\s*(\d+)\b',
    caseSensitive: false,
  );

  /// Humanizes a backend wire code (role, sub-role, stage, document type, etc.).
  static String humanizeCode(String? raw, {String fallback = ''}) {
    final trimmed = (raw ?? '').trim();
    if (trimmed.isEmpty) return fallback;
    final lower = trimmed.toLowerCase();
    final direct = _knownCodes[lower];
    if (direct != null) return direct;
    final normalized = lower
        .replaceAll('-', '_')
        .replaceAll(RegExp(r'\s+'), '_');
    final mapped = _knownCodes[normalized];
    if (mapped != null) return mapped;
    return _titleCaseWords(trimmed.replaceAll(RegExp(r'[_-]+'), ' '));
  }

  /// Humanizes a role or sub-role wire value (e.g. `staff_type_c` -> `Accounts`).
  static String roleLabel(String? roleOrSubRole, {String fallback = 'Member'}) {
    return humanizeCode(roleOrSubRole, fallback: fallback);
  }

  /// Humanizes a registration/approval stage code.
  static String stageLabel(String? stage, {String fallback = 'Pending'}) {
    return humanizeCode(stage, fallback: fallback);
  }

  /// Humanizes a document/DMS label (e.g. `DMS 2.0` -> `Document Vault`, `DMS #20` -> `Attached Scan`).
  static String dmsLabel(String? raw, {String fallback = 'Document Vault'}) {
    final trimmed = (raw ?? '').trim();
    if (trimmed.isEmpty) return fallback;
    if (RegExp(r'^DMS\s*2\.0$', caseSensitive: false).hasMatch(trimmed)) {
      return 'Document Vault';
    }
    if (RegExp(r'^DMS\s*#\s*\d+$', caseSensitive: false).hasMatch(trimmed)) {
      return 'Attached Scan';
    }
    return stripInternalIds(
      trimmed
          .replaceAll(
            RegExp(r'\bDMS\s*2\.0\b', caseSensitive: false),
            'Document Vault',
          )
          .replaceAll(
            RegExp(r'\bDMS\s*#\s*\d+\b', caseSensitive: false),
            'Attached Scan',
          ),
    );
  }

  /// Replaces `Div #1` style references using [lookup] or [defaultDivisions].
  static String divisionLabel(int? divId, {Map<int, String>? lookup}) {
    if (divId == null || divId <= 0) return '';
    return lookup?[divId] ?? defaultDivisions[divId] ?? 'Section $divId';
  }

  /// Strips internal seed codes and numeric reference suffixes from UI copy.
  static String stripInternalIds(String raw) {
    if (raw.isEmpty) return raw;
    var cleaned = raw
        .replaceAll(_seedCodePattern, '')
        .replaceAll(_primeRefPattern, '')
        .replaceAll(_leaveRefPattern, '')
        .replaceAll(_parenIdPattern, '')
        .replaceAllMapped(_dmsRefPattern, (m) {
          final text = m.group(0) ?? '';
          return text.contains('#') ? 'Attached Scan' : 'Document Vault';
        })
        .replaceAllMapped(_divRefPattern, (m) {
          final id = int.tryParse(m.group(1) ?? '');
          return divisionLabel(id);
        });
    cleaned = cleaned.replaceAll(RegExp(r'\s{2,}'), ' ').trim();
    // Trim dangling separators left behind after stripping suffixes.
    cleaned = cleaned.replaceAll(RegExp(r'[\s•·\-–—,:;]+$'), '').trim();
    return cleaned;
  }

  /// Formats a [DateTime] or ISO-8601 date string as `Fri, 25 Dec`.
  static String formatIndianDate(Object? value, {String fallback = ''}) {
    final dt = _parseDateTime(value);
    if (dt == null) return fallback;
    final weekday = _weekdaysShort[dt.weekday - 1];
    final month = _monthsShort[dt.month - 1];
    return '$weekday, ${dt.day} $month';
  }

  /// Formats an amount using Indian digit grouping with no space after minus
  /// (for example, `formatIndianCurrency(-60750)` -> `-₹60,750`).
  static String formatIndianCurrency(
    num amount, {
    bool showDecimals = false,
    String? suffix,
  }) {
    final isNegative = amount < 0;
    final absAmount = amount.abs();
    final fixed =
        showDecimals
            ? absAmount.toStringAsFixed(2)
            : absAmount.round().toString();
    final parts = fixed.split('.');
    final grouped = _groupIndianDigits(parts[0]);
    final formatted = parts.length > 1 ? '$grouped.${parts[1]}' : grouped;
    final sign = isNegative ? '-' : '';
    final tail = (suffix == null || suffix.isEmpty) ? '' : suffix;
    return '$sign₹$formatted$tail';
  }

  static String _groupIndianDigits(String digits) {
    if (digits.length <= 3) return digits;
    final lastThree = digits.substring(digits.length - 3);
    var rest = digits.substring(0, digits.length - 3);
    final groups = <String>[];
    while (rest.length > 2) {
      groups.insert(0, rest.substring(rest.length - 2));
      rest = rest.substring(0, rest.length - 2);
    }
    if (rest.isNotEmpty) groups.insert(0, rest);
    return '${groups.join(',')},$lastThree';
  }

  static DateTime? _parseDateTime(Object? value) {
    if (value is DateTime) return value;
    if (value is! String) return null;
    final trimmed = value.trim();
    if (trimmed.isEmpty) return null;
    return DateTime.tryParse(trimmed);
  }

  static String _titleCaseWords(String text) {
    final words = text.trim().split(RegExp(r'\s+'));
    return words
        .where((w) => w.isNotEmpty)
        .map((w) => '${w[0].toUpperCase()}${w.substring(1).toLowerCase()}')
        .join(' ');
  }
}
