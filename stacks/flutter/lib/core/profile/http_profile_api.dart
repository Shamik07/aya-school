import 'dart:typed_data';

import '../api/aya_api_client.dart';
import 'profile_api.dart';
import 'profile_models.dart';

final class HttpProfileApi implements ProfileApi {
  const HttpProfileApi(this._client);

  final AyaApiClient _client;

  @override
  Future<SelfProfile> getSelfProfile() async {
    final res = await _client.getJson('/api/v1/profile');
    final raw =
        res['profile'] as Map<String, dynamic>? ?? const <String, dynamic>{};
    return SelfProfile.fromJson(raw);
  }

  @override
  Future<SelfProfile> updateSelfProfile({
    String? fullName,
    String? phone,
    String? bio,
    String? avatarUrl,
    String? bannerUrl,
  }) async {
    final res = await _client.patchJson('/api/v1/profile', {
      if (fullName != null) 'full_name': fullName.trim(),
      if (phone != null) 'phone': phone.trim(),
      if (bio != null) 'bio': bio.trim(),
      if (avatarUrl != null) 'avatar_url': avatarUrl.trim(),
      if (bannerUrl != null) 'banner_url': bannerUrl.trim(),
    });
    final raw =
        res['profile'] as Map<String, dynamic>? ?? const <String, dynamic>{};
    return SelfProfile.fromJson(raw);
  }

  @override
  Future<ProfileMediaUploadResult> uploadProfileMedia({
    required String kind,
    required String filename,
    required Uint8List bytes,
  }) async {
    final res = await _client.postMultipart(
      '/api/v1/profile/media',
      fileField: kind == 'banner' ? 'banner' : 'avatar',
      filename: filename,
      bytes: bytes,
      fields: <String, String>{'kind': kind},
    );
    return ProfileMediaUploadResult.fromJson(res);
  }

  @override
  Future<UserProfileDetail> getUserProfile({
    required int schoolId,
    required int primeId,
  }) async {
    final res = await _client.getJson(
      '/api/v1/schools/$schoolId/users/$primeId/profile',
    );
    final raw =
        res['profile'] as Map<String, dynamic>? ?? const <String, dynamic>{};
    return UserProfileDetail.fromJson(raw);
  }
}
