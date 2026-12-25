/// Lightweight per-organization vocabulary helper so a single Aya codebase
/// serves both School / Education NGOs (`school`) and General NGOs / Trusts (`ngo_general`)
/// without maintaining separate product forks.
enum AyaOrgProfile {
  school('school', 'School / Education Center'),
  ngoGeneral('ngo_general', 'General NGO / Trust');

  const AyaOrgProfile(this.wireValue, this.label);

  final String wireValue;
  final String label;

  bool get isNgoGeneral => this == AyaOrgProfile.ngoGeneral;

  static AyaOrgProfile fromWire(String? raw) {
    final normalized = (raw ?? '').trim().toLowerCase();
    for (final profile in AyaOrgProfile.values) {
      if (profile.wireValue == normalized) return profile;
    }
    return AyaOrgProfile.school;
  }
}

final class OrgVocabulary {
  const OrgVocabulary(this.profile);

  final AyaOrgProfile profile;

  bool get isNgoGeneral => profile.isNgoGeneral;

  String get organizationNoun => isNgoGeneral ? 'Organization' : 'School';
  String get vaultTitle =>
      isNgoGeneral ? 'NGO Document Vault' : 'Document Management';
  String get generatorTabLabel =>
      isNgoGeneral ? 'Receipts & Certs' : 'Certificates';
  String get dispatchTabLabel => isNgoGeneral ? 'Dak / Dispatch' : 'Dak Book';

  String departmentLabel(String wireScope, String defaultLabel) {
    if (!isNgoGeneral) return defaultLabel;
    return switch (wireScope) {
      'school' => 'Whole Organization',
      'admissions_office' => 'Programs & Beneficiaries',
      'hr_confidential' => 'Staff & Volunteers HR',
      'accounts_finance' => 'Grants, Donors & Finance',
      'operations_compliance' => 'Statutory & FCRA Compliance',
      'exam_confidential' => 'Restricted Audits',
      _ => defaultLabel,
    };
  }
}
