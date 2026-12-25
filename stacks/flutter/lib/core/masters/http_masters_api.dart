import '../api/aya_api_client.dart';
import 'masters_api.dart';
import 'masters_models.dart';

final class HttpMastersApi implements MastersApi {
  HttpMastersApi(this._client);

  final AyaApiClient _client;

  @override
  Future<Map<String, List<MasterValueItem>>> listMasters({
    List<String> categories = const <String>[],
    bool includeInactive = false,
  }) async {
    final query = <String, String>{
      if (categories.isNotEmpty) 'categories': categories.join(','),
      if (includeInactive) 'include_inactive': 'true',
    };
    final data = await _client.getJson(
      '/api/v1/masters',
      query: query.isEmpty ? null : query,
    );
    final rawCats =
        data['categories'] as Map<String, dynamic>? ?? <String, dynamic>{};
    final out = <String, List<MasterValueItem>>{};
    rawCats.forEach((key, value) {
      if (value is List) {
        out[key] = value
            .whereType<Map<String, dynamic>>()
            .map(MasterValueItem.fromJson)
            .toList(growable: false);
      }
    });
    return out;
  }

  @override
  Future<MasterValueItem> upsertMasterValue({
    required String category,
    required String code,
    required String label,
    int sortOrder = 0,
    bool isActive = true,
  }) async {
    final data = await _client.postJson(
      '/api/v1/masters/$category',
      <String, dynamic>{
        'code': code,
        'label': label,
        'sort_order': sortOrder,
        'is_active': isActive,
      },
    );
    return MasterValueItem.fromJson(
      data['master_value'] as Map<String, dynamic>? ?? <String, dynamic>{},
    );
  }

  @override
  Future<String> deleteMasterValue({
    required String category,
    required int id,
  }) async {
    final data = await _client.deleteJson('/api/v1/masters/$category/$id');
    return data['action']?.toString() ?? 'deactivated';
  }

  @override
  Future<List<AcademicYearItem>> listAcademicYears() async {
    final data = await _client.getJson('/api/v1/academic-years');
    final raw = data['academic_years'] as List<dynamic>? ?? const <dynamic>[];
    return raw
        .whereType<Map<String, dynamic>>()
        .map(AcademicYearItem.fromJson)
        .toList(growable: false);
  }

  @override
  Future<AcademicYearItem> createAcademicYear({
    required String code,
    required String label,
    required String startDate,
    required String endDate,
  }) async {
    final data = await _client.postJson(
      '/api/v1/academic-years',
      <String, dynamic>{
        'code': code,
        'label': label,
        'start_date': startDate,
        'end_date': endDate,
      },
    );
    return AcademicYearItem.fromJson(
      data['academic_year'] as Map<String, dynamic>? ?? <String, dynamic>{},
    );
  }

  @override
  Future<AcademicYearItem> activateAcademicYear(int id) async {
    final data = await _client.postJson(
      '/api/v1/academic-years/$id/activate',
      const <String, dynamic>{},
    );
    return AcademicYearItem.fromJson(
      data['academic_year'] as Map<String, dynamic>? ?? <String, dynamic>{},
    );
  }

  @override
  Future<List<FeeHeadItem>> listFeeHeads({bool includeInactive = false}) async {
    final data = await _client.getJson(
      '/api/v1/fee-heads',
      query: includeInactive ? const {'include_inactive': 'true'} : null,
    );
    final raw = data['fee_heads'] as List<dynamic>? ?? const <dynamic>[];
    return raw
        .whereType<Map<String, dynamic>>()
        .map(FeeHeadItem.fromJson)
        .toList(growable: false);
  }

  @override
  Future<FeeHeadItem> createFeeHead({
    required String code,
    required String name,
    required double defaultAmount,
    double taxRate = 0,
    String frequency = 'term',
    bool isOptional = false,
  }) async {
    final data = await _client.postJson('/api/v1/fee-heads', <String, dynamic>{
      'code': code,
      'name': name,
      'default_amount': defaultAmount,
      'tax_rate': taxRate,
      'frequency': frequency,
      'is_optional': isOptional,
    });
    return FeeHeadItem.fromJson(
      data['fee_head'] as Map<String, dynamic>? ?? <String, dynamic>{},
    );
  }

  @override
  Future<FeeHeadItem> updateFeeHead({
    required int id,
    String? name,
    double? defaultAmount,
    bool? isActive,
  }) async {
    final data = await _client
        .patchJson('/api/v1/fee-heads/$id', <String, dynamic>{
          if (name != null) 'name': name,
          if (defaultAmount != null) 'default_amount': defaultAmount,
          if (isActive != null) 'is_active': isActive,
        });
    return FeeHeadItem.fromJson(
      data['fee_head'] as Map<String, dynamic>? ?? <String, dynamic>{},
    );
  }
}
