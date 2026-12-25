import 'dart:typed_data';

import 'profile_models.dart';

abstract interface class ProfileApi {
  Future<SelfProfile> getSelfProfile();

  Future<SelfProfile> updateSelfProfile({
    String? fullName,
    String? phone,
    String? bio,
    String? avatarUrl,
    String? bannerUrl,
  });

  Future<ProfileMediaUploadResult> uploadProfileMedia({
    required String kind,
    required String filename,
    required Uint8List bytes,
  });

  Future<UserProfileDetail> getUserProfile({
    required int schoolId,
    required int primeId,
  });
}
