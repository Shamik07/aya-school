import 'package:aya_ui/aya_ui.dart';

/// Self profile model (`GET /api/v1/profile`, `PATCH /api/v1/profile`, `DESIGN.md` §3.5).
final class SelfProfile {
  const SelfProfile({
    required this.userId,
    this.primeId,
    this.schoolId,
    this.schoolName,
    required this.role,
    this.subRole,
    required this.fullName,
    this.email,
    this.phone,
    this.bio,
    this.avatarUrl,
    this.bannerUrl,
  });

  final int userId;
  final int? primeId;
  final int? schoolId;
  final String? schoolName;
  final String role;
  final String? subRole;
  final String fullName;
  final String? email;
  final String? phone;
  final String? bio;
  final String? avatarUrl;
  final String? bannerUrl;

  SelfProfile copyWith({
    String? fullName,
    String? phone,
    String? bio,
    String? avatarUrl,
    String? bannerUrl,
    bool clearBio = false,
  }) => SelfProfile(
    userId: userId,
    primeId: primeId,
    schoolId: schoolId,
    schoolName: schoolName,
    role: role,
    subRole: subRole,
    fullName: fullName ?? this.fullName,
    email: email,
    phone: phone ?? this.phone,
    bio: clearBio ? null : (bio ?? this.bio),
    avatarUrl: avatarUrl ?? this.avatarUrl,
    bannerUrl: bannerUrl ?? this.bannerUrl,
  );

  factory SelfProfile.fromJson(Map<String, dynamic> json) => SelfProfile(
    userId: _readInt(json['user_id']),
    primeId: _readNullableInt(json['prime_id']),
    schoolId: _readNullableInt(json['school_id']),
    schoolName: _readNullableString(json['school_name']),
    role: (json['role'] as String?) ?? 'guest',
    subRole: _readNullableString(json['sub_role']),
    fullName: (json['full_name'] as String?) ?? 'Aya Member',
    email: _readNullableString(json['email']),
    phone: _readNullableString(json['phone']),
    bio: _readNullableString(json['bio']),
    avatarUrl: _readNullableString(json['avatar_url']),
    bannerUrl: _readNullableString(json['banner_url']),
  );
}

/// Public/school member profile model (`GET /api/v1/schools/{school_id}/users/{prime_id}/profile`).
final class UserProfileDetail {
  const UserProfileDetail({
    required this.primeId,
    required this.userId,
    required this.schoolId,
    this.schoolName,
    required this.role,
    this.subRole,
    required this.fullName,
    this.email,
    this.phone,
    this.bio,
    this.avatarUrl,
    this.bannerUrl,
    this.userBlocked = false,
    this.isMinorProtected = false,
    this.canMessage = false,
    this.canConnect = false,
    this.canBlock = false,
  });

  final int primeId;
  final int userId;
  final int schoolId;
  final String? schoolName;
  final String role;
  final String? subRole;
  final String fullName;
  final String? email;
  final String? phone;
  final String? bio;
  final String? avatarUrl;
  final String? bannerUrl;
  final bool userBlocked;
  final bool isMinorProtected;
  final bool canMessage;
  final bool canConnect;
  final bool canBlock;

  AyaRoleThemeId? get roleThemeId =>
      AyaRoleThemeId.tryFromRoleKey(subRole) ??
      AyaRoleThemeId.tryFromRoleKey(role);

  factory UserProfileDetail.fromJson(Map<String, dynamic> json) =>
      UserProfileDetail(
        primeId: _readInt(json['prime_id']),
        userId: _readInt(json['user_id']),
        schoolId: _readInt(json['school_id']),
        schoolName: _readNullableString(json['school_name']),
        role: (json['role'] as String?) ?? 'student',
        subRole: _readNullableString(json['sub_role']),
        fullName: (json['full_name'] as String?) ?? 'Aya Member',
        email: _readNullableString(json['email']),
        phone: _readNullableString(json['phone']),
        bio: _readNullableString(json['bio']),
        avatarUrl: _readNullableString(json['avatar_url']),
        bannerUrl: _readNullableString(json['banner_url']),
        userBlocked: json['user_blocked'] == true || json['user_blocked'] == 1,
        isMinorProtected:
            json['is_minor_protected'] == true ||
            json['is_minor_protected'] == 1,
        canMessage: json['can_message'] == true || json['can_message'] == 1,
        canConnect: json['can_connect'] == true || json['can_connect'] == 1,
        canBlock: json['can_block'] == true || json['can_block'] == 1,
      );
}

final class ProfileMediaUploadResult {
  const ProfileMediaUploadResult({
    required this.key,
    required this.kind,
    required this.url,
    required this.mimeType,
    required this.byteSize,
  });

  final String key;
  final String kind;
  final String url;
  final String mimeType;
  final int byteSize;

  factory ProfileMediaUploadResult.fromJson(Map<String, dynamic> json) =>
      ProfileMediaUploadResult(
        key: (json['key'] as String?) ?? '',
        kind: (json['kind'] as String?) ?? 'avatar',
        url: (json['url'] as String?) ?? '',
        mimeType: (json['mime_type'] as String?) ?? 'image/png',
        byteSize: _readInt(json['byte_size']),
      );
}

int _readInt(Object? raw) {
  if (raw is int) return raw;
  if (raw is num) return raw.toInt();
  if (raw is String) return int.tryParse(raw.trim()) ?? 0;
  return 0;
}

int? _readNullableInt(Object? raw) {
  if (raw == null) return null;
  final parsed = _readInt(raw);
  return parsed > 0 ? parsed : null;
}

String? _readNullableString(Object? raw) {
  if (raw is! String) return null;
  final trimmed = raw.trim();
  return trimmed.isEmpty ? null : trimmed;
}
