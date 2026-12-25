import 'masters_models.dart';

abstract interface class MastersApi {
  Future<Map<String, List<MasterValueItem>>> listMasters({
    List<String> categories = const <String>[],
    bool includeInactive = false,
  });

  Future<MasterValueItem> upsertMasterValue({
    required String category,
    required String code,
    required String label,
    int sortOrder = 0,
    bool isActive = true,
  });

  Future<String> deleteMasterValue({required String category, required int id});

  Future<List<AcademicYearItem>> listAcademicYears();

  Future<AcademicYearItem> createAcademicYear({
    required String code,
    required String label,
    required String startDate,
    required String endDate,
  });

  Future<AcademicYearItem> activateAcademicYear(int id);

  Future<List<FeeHeadItem>> listFeeHeads({bool includeInactive = false});

  Future<FeeHeadItem> createFeeHead({
    required String code,
    required String name,
    required double defaultAmount,
    double taxRate = 0,
    String frequency = 'term',
    bool isOptional = false,
  });

  Future<FeeHeadItem> updateFeeHead({
    required int id,
    String? name,
    double? defaultAmount,
    bool? isActive,
  });
}
