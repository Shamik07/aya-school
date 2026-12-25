import 'package:flutter/widgets.dart';
import 'package:flutter_map/flutter_map.dart';

const String _envMapTileUrl = String.fromEnvironment('AYA_MAP_TILE_URL');

/// Centralized $0 OpenStreetMap / custom tile configuration & zero-network
/// widget-test fallback (`S4.5`, `ADR-P07`).
abstract final class MapTileConfig {
  static const String defaultOsmTileUrl =
      'https://tile.openstreetmap.org/{z}/{x}/{y}.png';
  static const String offlineMemoryTileUrl =
      'https://tiles.aya.example.test/{z}/{x}/{y}.png';
  static const String defaultAttribution = '© OpenStreetMap contributors';
  static const String userAgentPackageName = 'app.shamik.aya';

  static String resolveUrlTemplate([String? apiProvidedTemplate]) {
    final fromEnv = _envMapTileUrl.trim();
    if (fromEnv.isNotEmpty) return fromEnv;
    final fromApi = (apiProvidedTemplate ?? '').trim();
    if (fromApi.isNotEmpty) return fromApi;
    return defaultOsmTileUrl;
  }

  static String effectiveTileLayerUrl({
    String? apiProvidedTemplate,
    bool? enableNetworkMapTiles,
  }) {
    if (!shouldUseNetworkTiles(enableNetworkMapTiles)) {
      return offlineMemoryTileUrl;
    }
    return resolveUrlTemplate(apiProvidedTemplate);
  }

  /// Automatically disables network tile HTTP fetches under `flutter test`
  /// unless explicitly overridden with `enableNetworkMapTiles: true`.
  static bool shouldUseNetworkTiles(bool? enableNetworkMapTiles) {
    if (enableNetworkMapTiles != null) return enableNetworkMapTiles;
    if (const bool.fromEnvironment('FLUTTER_TEST')) return false;
    final bindingType = WidgetsBinding.instance.runtimeType.toString();
    if (bindingType.contains('TestWidgetsFlutterBinding') ||
        bindingType.contains('AutomatedTestWidgetsFlutterBinding') ||
        bindingType.contains('LiveTestWidgetsFlutterBinding')) {
      return false;
    }
    return true;
  }

  static TileProvider createTileProvider({bool? enableNetworkMapTiles}) {
    if (!shouldUseNetworkTiles(enableNetworkMapTiles)) {
      return SilentMemoryTileProvider();
    }
    return NetworkTileProvider();
  }
}

/// Zero-network [TileProvider] rendering 1x1 transparent PNG tiles in memory
/// so `FlutterMap` + `MarkerLayer` + `PolylineLayer` work with zero HTTP traffic
/// during widget tests or offline campus kiosks.
class SilentMemoryTileProvider extends TileProvider {
  SilentMemoryTileProvider({super.headers});

  @override
  ImageProvider getImage(TileCoordinates coordinates, TileLayer options) {
    return MemoryImage(TileProvider.transparentImage);
  }
}

int _asInt(Object? raw, [int fallback = 0]) {
  if (raw is int) return raw;
  if (raw is num) return raw.toInt();
  if (raw is String) return int.tryParse(raw.trim()) ?? fallback;
  return fallback;
}

int? _asNullableInt(Object? raw) {
  if (raw == null) return null;
  if (raw is int) return raw;
  if (raw is num) return raw.toInt();
  if (raw is String) return int.tryParse(raw.trim());
  return null;
}

double _asDouble(Object? raw, [double fallback = 0.0]) {
  if (raw is double) return raw;
  if (raw is num) return raw.toDouble();
  if (raw is String) return double.tryParse(raw.trim()) ?? fallback;
  return fallback;
}

double? _asNullableDouble(Object? raw) {
  if (raw == null) return null;
  if (raw is double) return raw;
  if (raw is num) return raw.toDouble();
  if (raw is String) return double.tryParse(raw.trim());
  return null;
}

bool _asBool(Object? raw, [bool fallback = false]) {
  if (raw is bool) return raw;
  if (raw is num) return raw != 0;
  if (raw is String) {
    final lower = raw.trim().toLowerCase();
    if (lower == 'true' || lower == '1') return true;
    if (lower == 'false' || lower == '0') return false;
  }
  return fallback;
}

// =============================================================================
// S4.4 — 14-Tab Guest School Microsite, 10 CMS Editors & Google Schools Leads
// =============================================================================

/// All 14 public tabs on the Guest School Microsite (`S4.4`).
enum GuestMicrositeTab {
  home('Home', MicrositeCmsSection.home),
  founders('Founders', MicrositeCmsSection.founders),
  principal('Principal', MicrositeCmsSection.principal),
  teachers('Teachers', MicrositeCmsSection.teachers),
  staff('Staff', MicrositeCmsSection.staff),
  alumni('Alumni', MicrositeCmsSection.alumni),
  coursesFees('Courses & Fees', MicrositeCmsSection.coursesFees),
  results('Results', MicrositeCmsSection.results),
  gallery('Gallery', MicrositeCmsSection.gallery),
  reviews('Reviews', null),
  vacancies('Vacancies', null),
  locationMap('Location Map', MicrositeCmsSection.contactLocation),
  contact('Contact', MicrositeCmsSection.contactLocation),
  enquireNow('Enquire Now', null);

  const GuestMicrositeTab(this.label, this.cmsSection);

  final String label;
  final MicrositeCmsSection? cmsSection;
}

/// All 10 authenticated CMS editable microsite sections (`PUT /api/v1/schools/{id}/microsite/{section}`).
enum MicrositeCmsSection {
  home('home', 'Home & Highlights'),
  founders('founders', 'Founders & Trustees'),
  principal('principal', 'Principal Desk'),
  teachers('teachers', 'Faculty Showcase'),
  staff('staff', 'Campus Staff Showcase'),
  alumni('alumni', 'Notable Alumni'),
  coursesFees('courses_fees', 'Courses & Fee Structure'),
  results('results', 'Academic Results'),
  gallery('gallery', 'Campus Gallery'),
  contactLocation('contact_location', 'Contact & Campus Location');

  const MicrositeCmsSection(this.wireValue, this.label);

  final String wireValue;
  final String label;

  static MicrositeCmsSection fromWire(String? raw) {
    final clean = (raw ?? '').trim().toLowerCase();
    if (clean == 'courses_and_fees') return MicrositeCmsSection.coursesFees;
    for (final s in MicrositeCmsSection.values) {
      if (s.wireValue == clean) return s;
    }
    return MicrositeCmsSection.home;
  }
}

final class MicrositeHighlightItem {
  const MicrositeHighlightItem({
    required this.itemId,
    required this.title,
    required this.description,
    this.documentId,
    this.imageUrl,
  });

  final int itemId;
  final String title;
  final String description;
  final int? documentId;
  final String? imageUrl;

  factory MicrositeHighlightItem.fromJson(Map<String, dynamic> json) =>
      MicrositeHighlightItem(
        itemId: _asInt(json['item_id']),
        title: (json['title'] as String?) ?? '',
        description: (json['description'] as String?) ?? '',
        documentId: _asNullableInt(json['document_id']),
        imageUrl: json['image_url'] as String?,
      );
}

final class MicrositeHomeTab {
  const MicrositeHomeTab({
    required this.title,
    required this.abb,
    required this.description,
    this.city,
    this.board,
    this.feeBand,
    this.isPrime = true,
    this.highlights = const <MicrositeHighlightItem>[],
  });

  final String title;
  final String abb;
  final String description;
  final String? city;
  final String? board;
  final String? feeBand;
  final bool isPrime;
  final List<MicrositeHighlightItem> highlights;

  factory MicrositeHomeTab.fromJson(Map<String, dynamic> json) {
    final raw = json['highlights'] as List<dynamic>? ?? const [];
    return MicrositeHomeTab(
      title: (json['title'] as String?) ?? '',
      abb: (json['abb'] as String?) ?? '',
      description: (json['description'] as String?) ?? '',
      city: json['city'] as String?,
      board: json['board'] as String?,
      feeBand: json['fee_band'] as String?,
      isPrime: _asBool(json['is_prime'], true),
      highlights: [
        for (final item in raw)
          if (item is Map<String, dynamic>)
            MicrositeHighlightItem.fromJson(item),
      ],
    );
  }
}

final class MicrositeLeaderEntry {
  const MicrositeLeaderEntry({
    required this.id,
    required this.name,
    required this.title,
    required this.description,
    required this.message,
    this.documentId,
  });

  final int id;
  final String name;
  final String title;
  final String description;
  final String message;
  final int? documentId;

  factory MicrositeLeaderEntry.fromJson(Map<String, dynamic> json) =>
      MicrositeLeaderEntry(
        id: _asInt(
          json['founder_id'] ?? json['principal_entry_id'] ?? json['id'],
        ),
        name: (json['name'] as String?) ?? '',
        title: (json['title'] as String?) ?? '',
        description: (json['description'] as String?) ?? '',
        message:
            (json['founder_message'] as String?) ??
            (json['principal_message'] as String?) ??
            (json['message'] as String?) ??
            '',
        documentId: _asNullableInt(json['document_id']),
      );
}

final class MicrositePersonEntry {
  const MicrositePersonEntry({
    required this.id,
    required this.name,
    required this.title,
    required this.description,
    this.documentId,
  });

  final int id;
  final String name;
  final String title;
  final String description;
  final int? documentId;

  factory MicrositePersonEntry.fromJson(Map<String, dynamic> json) =>
      MicrositePersonEntry(
        id: _asInt(
          json['guest_teacher_id'] ?? json['guest_staff_id'] ?? json['id'],
        ),
        name: (json['name'] as String?) ?? '',
        title: (json['title'] as String?) ?? '',
        description: (json['description'] as String?) ?? '',
        documentId: _asNullableInt(json['document_id']),
      );
}

final class MicrositeAlumniEntry {
  const MicrositeAlumniEntry({
    required this.alumniId,
    required this.name,
    required this.occupation,
    this.batch,
    required this.description,
    this.documentId,
  });

  final int alumniId;
  final String name;
  final String occupation;
  final int? batch;
  final String description;
  final int? documentId;

  factory MicrositeAlumniEntry.fromJson(Map<String, dynamic> json) =>
      MicrositeAlumniEntry(
        alumniId: _asInt(json['guest_alumni_id'] ?? json['id']),
        name: (json['name'] as String?) ?? '',
        occupation: (json['occupation'] as String?) ?? '',
        batch: _asNullableInt(json['batch']),
        description: (json['description'] as String?) ?? '',
        documentId: _asNullableInt(json['document_id']),
      );
}

final class MicrositePublicFeePlan {
  const MicrositePublicFeePlan({
    required this.feePlanId,
    required this.title,
    required this.description,
    required this.installments,
    required this.annualTotalInr,
  });

  final int feePlanId;
  final String title;
  final String description;
  final int installments;
  final double annualTotalInr;

  factory MicrositePublicFeePlan.fromJson(Map<String, dynamic> json) =>
      MicrositePublicFeePlan(
        feePlanId: _asInt(json['fee_plan_id']),
        title: (json['title'] as String?) ?? '',
        description: (json['description'] as String?) ?? '',
        installments: _asInt(json['installments'], 1),
        annualTotalInr: _asDouble(json['annual_total_inr']),
      );
}

final class MicrositeCoursesFeesTab {
  const MicrositeCoursesFeesTab({
    this.board,
    this.feeBand,
    this.publicFeePlans = const <MicrositePublicFeePlan>[],
    this.cmsDetails = const <String, dynamic>{},
  });

  final String? board;
  final String? feeBand;
  final List<MicrositePublicFeePlan> publicFeePlans;
  final Map<String, dynamic> cmsDetails;

  String? get overviewNote =>
      cmsDetails['overview'] as String? ?? cmsDetails['summary'] as String?;

  List<String> get offeredStreams {
    final raw = cmsDetails['streams'] ?? cmsDetails['programs'];
    if (raw is List) {
      final result = <String>[];
      for (final item in raw) {
        if (item == null) continue;
        if (item is Map) {
          final name =
              (item['name'] ?? item['title'] ?? item['label'] ?? '')
                  .toString()
                  .trim();
          final seats = item['seats'] ?? item['capacity'];
          final seatsText = seats == null ? '' : seats.toString().trim();
          if (name.isNotEmpty && seatsText.isNotEmpty) {
            result.add('$name · $seatsText seats');
          } else if (name.isNotEmpty) {
            result.add(name);
          } else if (seatsText.isNotEmpty) {
            result.add('$seatsText seats');
          }
          continue;
        }
        final text = item.toString().trim();
        if (text.isNotEmpty) result.add(text);
      }
      return result;
    }
    return const <String>[];
  }

  factory MicrositeCoursesFeesTab.fromJson(Map<String, dynamic> json) {
    final rawPlans = json['public_fee_plans'] as List<dynamic>? ?? const [];
    final rawCms = json['cms_details'];
    return MicrositeCoursesFeesTab(
      board: json['board'] as String?,
      feeBand: json['fee_band'] as String?,
      publicFeePlans: [
        for (final p in rawPlans)
          if (p is Map<String, dynamic>) MicrositePublicFeePlan.fromJson(p),
      ],
      cmsDetails:
          rawCms is Map<String, dynamic> ? rawCms : const <String, dynamic>{},
    );
  }
}

final class MicrositeResultEntry {
  const MicrositeResultEntry({
    required this.resultId,
    required this.title,
    this.dateConducted,
    this.overallAverage,
    this.overallFirst,
    this.overallSecond,
    this.overallThird,
  });

  final int resultId;
  final String title;
  final String? dateConducted;
  final int? overallAverage;
  final int? overallFirst;
  final int? overallSecond;
  final int? overallThird;

  factory MicrositeResultEntry.fromJson(Map<String, dynamic> json) =>
      MicrositeResultEntry(
        resultId: _asInt(json['guest_result_id']),
        title: (json['title'] as String?) ?? '',
        dateConducted: json['date_conducted'] as String?,
        overallAverage: _asNullableInt(json['overall_percentage_average']),
        overallFirst: _asNullableInt(json['overall_percentage_first']),
        overallSecond: _asNullableInt(json['overall_percentage_second']),
        overallThird: _asNullableInt(json['overall_percentage_third']),
      );
}

final class MicrositeGalleryItem {
  const MicrositeGalleryItem({
    required this.galleryId,
    required this.title,
    required this.description,
    this.documentId,
    this.previewUrl,
  });

  final int galleryId;
  final String title;
  final String description;
  final int? documentId;
  final String? previewUrl;

  factory MicrositeGalleryItem.fromJson(Map<String, dynamic> json) =>
      MicrositeGalleryItem(
        galleryId: _asInt(json['gallery_id']),
        title: (json['title'] as String?) ?? '',
        description: (json['description'] as String?) ?? '',
        documentId: _asNullableInt(json['document_id']),
        previewUrl: json['preview_url'] as String?,
      );
}

final class MicrositeReviewEntry {
  const MicrositeReviewEntry({
    required this.reviewId,
    required this.reviewerDisplayName,
    required this.title,
    required this.description,
    required this.stars,
    this.createdAt,
  });

  final int reviewId;
  final String reviewerDisplayName;
  final String title;
  final String description;
  final int stars;
  final String? createdAt;

  factory MicrositeReviewEntry.fromJson(Map<String, dynamic> json) =>
      MicrositeReviewEntry(
        reviewId: _asInt(json['review_id']),
        reviewerDisplayName:
            (json['reviewer_display_name'] as String?) ?? 'Verified Parent',
        title: (json['title'] as String?) ?? '',
        description: (json['description'] as String?) ?? '',
        stars: _asInt(json['stars'], 5).clamp(1, 5),
        createdAt: json['created_at'] as String?,
      );
}

final class MicrositeReviewsTab {
  const MicrositeReviewsTab({
    this.ratingAvg,
    this.reviewCount = 0,
    this.items = const <MicrositeReviewEntry>[],
  });

  final double? ratingAvg;
  final int reviewCount;
  final List<MicrositeReviewEntry> items;

  Map<int, int> get distributionCounts {
    final map = <int, int>{1: 0, 2: 0, 3: 0, 4: 0, 5: 0};
    for (final item in items) {
      final tier = item.stars.clamp(1, 5);
      map[tier] = (map[tier] ?? 0) + 1;
    }
    return map;
  }

  factory MicrositeReviewsTab.fromJson(Map<String, dynamic> json) {
    final raw = json['items'] as List<dynamic>? ?? const [];
    return MicrositeReviewsTab(
      ratingAvg: _asNullableDouble(json['rating_avg']),
      reviewCount: _asInt(json['review_count'], raw.length),
      items: [
        for (final r in raw)
          if (r is Map<String, dynamic>) MicrositeReviewEntry.fromJson(r),
      ],
    );
  }
}

final class MicrositeVacancyEntry {
  const MicrositeVacancyEntry({
    required this.vacancyId,
    required this.title,
    required this.roleType,
    required this.employmentType,
    required this.experienceYears,
    this.salaryRange,
    required this.description,
  });

  final int vacancyId;
  final String title;
  final String roleType;
  final String employmentType;
  final int experienceYears;
  final String? salaryRange;
  final String description;

  factory MicrositeVacancyEntry.fromJson(Map<String, dynamic> json) =>
      MicrositeVacancyEntry(
        vacancyId: _asInt(json['vacancy_id']),
        title: (json['title'] as String?) ?? '',
        roleType: (json['role_type'] as String?) ?? 'teacher',
        employmentType: (json['employment_type'] as String?) ?? 'full_time',
        experienceYears: _asInt(json['experience_years']),
        salaryRange: json['salary_range'] as String?,
        description: (json['description'] as String?) ?? '',
      );
}

final class MicrositeLocationMapTab {
  const MicrositeLocationMapTab({
    this.lat,
    this.lng,
    this.address,
    this.city,
    this.tileUrlTemplate = MapTileConfig.defaultOsmTileUrl,
    this.tileAttribution = MapTileConfig.defaultAttribution,
  });

  final double? lat;
  final double? lng;
  final String? address;
  final String? city;
  final String tileUrlTemplate;
  final String tileAttribution;

  bool get hasCoordinates => lat != null && lng != null;

  factory MicrositeLocationMapTab.fromJson(Map<String, dynamic> json) =>
      MicrositeLocationMapTab(
        lat: _asNullableDouble(json['lat']),
        lng: _asNullableDouble(json['lng']),
        address: json['address'] as String?,
        city: json['city'] as String?,
        tileUrlTemplate: MapTileConfig.resolveUrlTemplate(
          json['tile_url_template'] as String?,
        ),
        tileAttribution:
            (json['tile_attribution'] as String?) ??
            MapTileConfig.defaultAttribution,
      );
}

final class MicrositeContactEntry {
  const MicrositeContactEntry({
    required this.contactId,
    required this.type,
    required this.name,
    required this.description,
  });

  final int contactId;
  final String type;
  final String name;
  final String description;

  factory MicrositeContactEntry.fromJson(Map<String, dynamic> json) =>
      MicrositeContactEntry(
        contactId: _asInt(json['contact_id']),
        type: (json['type'] as String?) ?? 'general',
        name: (json['name'] as String?) ?? '',
        description: (json['description'] as String?) ?? '',
      );
}

final class MicrositeContactTab {
  const MicrositeContactTab({
    this.address,
    this.city,
    this.phone,
    this.email,
    this.website,
    this.officeHours,
    this.contacts = const <MicrositeContactEntry>[],
  });

  final String? address;
  final String? city;
  final String? phone;
  final String? email;
  final String? website;
  final String? officeHours;
  final List<MicrositeContactEntry> contacts;

  factory MicrositeContactTab.fromJson(Map<String, dynamic> json) {
    final raw = json['contacts'] as List<dynamic>? ?? const [];
    return MicrositeContactTab(
      address: json['address'] as String?,
      city: json['city'] as String?,
      phone: json['phone'] as String?,
      email: json['email'] as String?,
      website: json['website'] as String?,
      officeHours: json['office_hours'] as String?,
      contacts: [
        for (final c in raw)
          if (c is Map<String, dynamic>) MicrositeContactEntry.fromJson(c),
      ],
    );
  }
}

final class MicrositeEnquireConfig {
  const MicrositeEnquireConfig({
    this.acceptsEnquiries = true,
    this.submissionEndpoint = '',
    this.supportedGrades = const <String>[
      'Kindergarten',
      'Grade 1-4',
      'Grade 5-8',
      'Grade 9-10',
    ],
    this.responseSlaHours = 24,
  });

  final bool acceptsEnquiries;
  final String submissionEndpoint;
  final List<String> supportedGrades;
  final int responseSlaHours;

  factory MicrositeEnquireConfig.fromJson(Map<String, dynamic> json) {
    final rawGrades = json['supported_grades'] as List<dynamic>?;
    return MicrositeEnquireConfig(
      acceptsEnquiries: _asBool(json['accepts_enquiries'], true),
      submissionEndpoint: (json['submission_endpoint'] as String?) ?? '',
      supportedGrades:
          rawGrades == null || rawGrades.isEmpty
              ? const <String>[
                'Kindergarten',
                'Grade 1-4',
                'Grade 5-8',
                'Grade 9-10',
              ]
              : [
                for (final g in rawGrades)
                  if (g != null && g.toString().trim().isNotEmpty)
                    g.toString().trim(),
              ],
      responseSlaHours: _asInt(json['response_sla_hours'], 24),
    );
  }
}

/// Complete 14-Tab Guest School Microsite payload (`GET /api/v1/guest-schools/{id}/microsite`).
final class GuestSchoolMicrosite {
  const GuestSchoolMicrosite({
    required this.guestSchoolId,
    this.schoolId,
    required this.home,
    this.founders = const <MicrositeLeaderEntry>[],
    this.principals = const <MicrositeLeaderEntry>[],
    this.teachers = const <MicrositePersonEntry>[],
    this.staff = const <MicrositePersonEntry>[],
    this.alumni = const <MicrositeAlumniEntry>[],
    this.coursesAndFees = const MicrositeCoursesFeesTab(),
    this.results = const <MicrositeResultEntry>[],
    this.gallery = const <MicrositeGalleryItem>[],
    this.reviews = const MicrositeReviewsTab(),
    this.vacancies = const <MicrositeVacancyEntry>[],
    this.locationMap = const MicrositeLocationMapTab(),
    this.contact = const MicrositeContactTab(),
    this.enquireConfig = const MicrositeEnquireConfig(),
  });

  final int guestSchoolId;
  final int? schoolId;
  final MicrositeHomeTab home;
  final List<MicrositeLeaderEntry> founders;
  final List<MicrositeLeaderEntry> principals;
  final List<MicrositePersonEntry> teachers;
  final List<MicrositePersonEntry> staff;
  final List<MicrositeAlumniEntry> alumni;
  final MicrositeCoursesFeesTab coursesAndFees;
  final List<MicrositeResultEntry> results;
  final List<MicrositeGalleryItem> gallery;
  final MicrositeReviewsTab reviews;
  final List<MicrositeVacancyEntry> vacancies;
  final MicrositeLocationMapTab locationMap;
  final MicrositeContactTab contact;
  final MicrositeEnquireConfig enquireConfig;

  factory GuestSchoolMicrosite.fromJson(Map<String, dynamic> json) {
    final tabs =
        json['tabs'] is Map<String, dynamic>
            ? json['tabs'] as Map<String, dynamic>
            : json;

    List<T> parseList<T>(String key, T Function(Map<String, dynamic>) parser) {
      final raw = (tabs[key] ?? json[key]) as List<dynamic>? ?? const [];
      return [
        for (final item in raw)
          if (item is Map<String, dynamic>) parser(item),
      ];
    }

    Map<String, dynamic> parseMap(String key) {
      final raw = tabs[key] ?? json[key];
      return raw is Map<String, dynamic> ? raw : const <String, dynamic>{};
    }

    return GuestSchoolMicrosite(
      guestSchoolId: _asInt(json['guest_school_id']),
      schoolId: _asNullableInt(json['school_id']),
      home: MicrositeHomeTab.fromJson(parseMap('home')),
      founders: parseList('founders', MicrositeLeaderEntry.fromJson),
      principals: parseList('principal', MicrositeLeaderEntry.fromJson),
      teachers: parseList('teachers', MicrositePersonEntry.fromJson),
      staff: parseList('staff', MicrositePersonEntry.fromJson),
      alumni: parseList('alumni', MicrositeAlumniEntry.fromJson),
      coursesAndFees: MicrositeCoursesFeesTab.fromJson(
        parseMap('courses_and_fees'),
      ),
      results: parseList('results', MicrositeResultEntry.fromJson),
      gallery: parseList('gallery', MicrositeGalleryItem.fromJson),
      reviews: MicrositeReviewsTab.fromJson(parseMap('reviews')),
      vacancies: parseList('vacancies', MicrositeVacancyEntry.fromJson),
      locationMap: MicrositeLocationMapTab.fromJson(parseMap('location_map')),
      contact: MicrositeContactTab.fromJson(parseMap('contact')),
      enquireConfig: MicrositeEnquireConfig.fromJson(
        parseMap('enquire_config'),
      ),
    );
  }
}

final class PublicEnquiryReceipt {
  const PublicEnquiryReceipt({
    required this.enquiryId,
    required this.guestSchoolId,
    this.schoolId,
    required this.inquirerName,
    this.targetGrade,
    required this.title,
    required this.description,
    this.status = 'open',
  });

  final int enquiryId;
  final int guestSchoolId;
  final int? schoolId;
  final String inquirerName;
  final String? targetGrade;
  final String title;
  final String description;
  final String status;

  factory PublicEnquiryReceipt.fromJson(Map<String, dynamic> json) {
    final inner =
        json['enquiry'] is Map<String, dynamic>
            ? json['enquiry'] as Map<String, dynamic>
            : json;
    return PublicEnquiryReceipt(
      enquiryId: _asInt(inner['enquiry_id']),
      guestSchoolId: _asInt(inner['guest_school_id']),
      schoolId: _asNullableInt(inner['school_id']),
      inquirerName: (inner['inquirer_name'] as String?) ?? '',
      targetGrade: inner['target_grade'] as String?,
      title: (inner['title'] as String?) ?? '',
      description: (inner['description'] as String?) ?? '',
      status: (inner['status'] as String?) ?? 'open',
    );
  }
}

final class MicrositeReviewSubmitResult {
  const MicrositeReviewSubmitResult({
    required this.reviewId,
    required this.guestSchoolId,
    required this.stars,
    required this.title,
    required this.description,
    required this.ratingAvg,
    required this.reviewCount,
  });

  final int reviewId;
  final int guestSchoolId;
  final int stars;
  final String title;
  final String description;
  final double ratingAvg;
  final int reviewCount;

  factory MicrositeReviewSubmitResult.fromJson(Map<String, dynamic> json) {
    final rev =
        json['review'] is Map<String, dynamic>
            ? json['review'] as Map<String, dynamic>
            : json;
    return MicrositeReviewSubmitResult(
      reviewId: _asInt(rev['review_id']),
      guestSchoolId: _asInt(rev['guest_school_id']),
      stars: _asInt(rev['stars'], 5).clamp(1, 5),
      title: (rev['title'] as String?) ?? '',
      description: (rev['description'] as String?) ?? '',
      ratingAvg: _asDouble(json['rating_avg'], _asDouble(rev['stars'], 5)),
      reviewCount: _asInt(json['review_count'], 1),
    );
  }
}

enum GoogleSchoolLeadStatus {
  discovered('discovered', 'Discovered'),
  contacted('contacted', 'Contacted'),
  demoScheduled('demo_scheduled', 'Demo Scheduled'),
  onboarded('onboarded', 'Onboarded');

  const GoogleSchoolLeadStatus(this.wireValue, this.label);

  final String wireValue;
  final String label;

  GoogleSchoolLeadStatus? get nextStage => switch (this) {
    GoogleSchoolLeadStatus.discovered => GoogleSchoolLeadStatus.contacted,
    GoogleSchoolLeadStatus.contacted => GoogleSchoolLeadStatus.demoScheduled,
    GoogleSchoolLeadStatus.demoScheduled => GoogleSchoolLeadStatus.onboarded,
    GoogleSchoolLeadStatus.onboarded => null,
  };

  static GoogleSchoolLeadStatus fromWire(String? raw) {
    final clean = (raw ?? '').trim().toLowerCase();
    for (final s in GoogleSchoolLeadStatus.values) {
      if (s.wireValue == clean) return s;
    }
    return GoogleSchoolLeadStatus.discovered;
  }
}

final class GoogleSchoolLead {
  const GoogleSchoolLead({
    required this.leadId,
    required this.schoolName,
    required this.city,
    this.address,
    this.lat,
    this.lng,
    this.phone,
    this.website,
    this.leadStatus = GoogleSchoolLeadStatus.discovered,
    this.notes,
    this.convertedGuestSchoolId,
    this.createdAt,
    this.updatedAt,
  });

  final int leadId;
  final String schoolName;
  final String city;
  final String? address;
  final double? lat;
  final double? lng;
  final String? phone;
  final String? website;
  final GoogleSchoolLeadStatus leadStatus;
  final String? notes;
  final int? convertedGuestSchoolId;
  final String? createdAt;
  final String? updatedAt;

  factory GoogleSchoolLead.fromJson(Map<String, dynamic> json) {
    final inner =
        json['lead'] is Map<String, dynamic>
            ? json['lead'] as Map<String, dynamic>
            : json;
    return GoogleSchoolLead(
      leadId: _asInt(inner['lead_id']),
      schoolName: (inner['school_name'] as String?) ?? '',
      city: (inner['city'] as String?) ?? '',
      address: inner['address'] as String?,
      lat: _asNullableDouble(inner['lat']),
      lng: _asNullableDouble(inner['lng']),
      phone: inner['phone'] as String?,
      website: inner['website'] as String?,
      leadStatus: GoogleSchoolLeadStatus.fromWire(
        inner['lead_status'] as String?,
      ),
      notes: inner['notes'] as String?,
      convertedGuestSchoolId: _asNullableInt(
        inner['converted_guest_school_id'],
      ),
      createdAt: inner['created_at'] as String?,
      updatedAt: inner['updated_at'] as String?,
    );
  }
}

// =============================================================================
// S4.5 — $0 Maps Discovery, Bus Fleet CRUD & Opt-In `Locate My Child`
// =============================================================================

final class PublicSchoolMapPin {
  const PublicSchoolMapPin({
    required this.guestSchoolId,
    this.schoolId,
    required this.title,
    required this.abb,
    this.city,
    this.address,
    required this.lat,
    required this.lng,
    this.board,
    this.feeBand,
    this.ratingAvg,
    this.reviewCount = 0,
    this.isPrime = false,
  });

  final int guestSchoolId;
  final int? schoolId;
  final String title;
  final String abb;
  final String? city;
  final String? address;
  final double lat;
  final double lng;
  final String? board;
  final String? feeBand;
  final double? ratingAvg;
  final int reviewCount;
  final bool isPrime;

  factory PublicSchoolMapPin.fromJson(Map<String, dynamic> json) =>
      PublicSchoolMapPin(
        guestSchoolId: _asInt(json['guest_school_id']),
        schoolId: _asNullableInt(json['school_id']),
        title: (json['title'] as String?) ?? '',
        abb: (json['abb'] as String?) ?? '',
        city: json['city'] as String?,
        address: json['address'] as String?,
        lat: _asDouble(json['lat']),
        lng: _asDouble(json['lng']),
        board: json['board'] as String?,
        feeBand: json['fee_band'] as String?,
        ratingAvg: _asNullableDouble(json['rating_avg']),
        reviewCount: _asInt(json['review_count']),
        isPrime: _asBool(json['is_prime']),
      );
}

final class PublicSchoolsMapBundle {
  const PublicSchoolsMapBundle({
    required this.pins,
    this.tileUrlTemplate = MapTileConfig.defaultOsmTileUrl,
    this.tileAttribution = MapTileConfig.defaultAttribution,
  });

  final List<PublicSchoolMapPin> pins;
  final String tileUrlTemplate;
  final String tileAttribution;

  factory PublicSchoolsMapBundle.fromJson(Map<String, dynamic> json) {
    final rawPins = json['pins'] as List<dynamic>? ?? const [];
    final tp = json['tile_provider'] as Map<String, dynamic>? ?? const {};
    return PublicSchoolsMapBundle(
      pins: [
        for (final p in rawPins)
          if (p is Map<String, dynamic>) PublicSchoolMapPin.fromJson(p),
      ],
      tileUrlTemplate: MapTileConfig.resolveUrlTemplate(
        tp['url_template'] as String?,
      ),
      tileAttribution:
          (tp['attribution'] as String?) ?? MapTileConfig.defaultAttribution,
    );
  }
}

final class BusDriverRecord {
  const BusDriverRecord({
    required this.driverId,
    this.busId,
    this.staffId,
    required this.driverName,
    this.driverPhone,
    this.licenseNumber,
    this.licenseDocumentId,
  });

  final int driverId;
  final int? busId;
  final int? staffId;
  final String driverName;
  final String? driverPhone;
  final String? licenseNumber;
  final int? licenseDocumentId;

  factory BusDriverRecord.fromJson(Map<String, dynamic> json) {
    final inner =
        json['driver'] is Map<String, dynamic>
            ? json['driver'] as Map<String, dynamic>
            : json;
    return BusDriverRecord(
      driverId: _asInt(inner['driver_id']),
      busId: _asNullableInt(inner['bus_id']),
      staffId: _asNullableInt(inner['staff_id']),
      driverName: (inner['driver_name'] as String?) ?? '',
      driverPhone: inner['driver_phone'] as String?,
      licenseNumber: inner['license_number'] as String?,
      licenseDocumentId: _asNullableInt(inner['license_document_id']),
    );
  }
}

final class BusStopRecord {
  const BusStopRecord({
    required this.stopId,
    this.busId,
    required this.stopOrder,
    required this.stopName,
    required this.lat,
    required this.lng,
    this.pickupTime,
    this.dropTime,
  });

  final int stopId;
  final int? busId;
  final int stopOrder;
  final String stopName;
  final double lat;
  final double lng;
  final String? pickupTime;
  final String? dropTime;

  factory BusStopRecord.fromJson(Map<String, dynamic> json) {
    final inner =
        json['stop'] is Map<String, dynamic>
            ? json['stop'] as Map<String, dynamic>
            : json;
    return BusStopRecord(
      stopId: _asInt(inner['stop_id']),
      busId: _asNullableInt(inner['bus_id']),
      stopOrder: _asInt(inner['stop_order'], 1),
      stopName: (inner['stop_name'] as String?) ?? '',
      lat: _asDouble(inner['lat']),
      lng: _asDouble(inner['lng']),
      pickupTime: inner['pickup_time'] as String?,
      dropTime: inner['drop_time'] as String?,
    );
  }
}

final class BusStudentAssignment {
  const BusStudentAssignment({
    this.assignmentId = 0,
    required this.studentId,
    required this.studentName,
    this.rollNumber,
    this.stopId,
    this.locationTrackingOptIn = false,
  });

  final int assignmentId;
  final int studentId;
  final String studentName;
  final int? rollNumber;
  final int? stopId;
  final bool locationTrackingOptIn;

  factory BusStudentAssignment.fromJson(Map<String, dynamic> json) {
    final inner =
        json['assignment'] is Map<String, dynamic>
            ? json['assignment'] as Map<String, dynamic>
            : json;
    return BusStudentAssignment(
      assignmentId: _asInt(inner['assignment_id']),
      studentId: _asInt(inner['student_id']),
      studentName:
          (inner['student_name'] as String?) ??
          'Student #${_asInt(inner['student_id'])}',
      rollNumber: _asNullableInt(inner['roll_number']),
      stopId: _asNullableInt(inner['stop_id']),
      locationTrackingOptIn: _asBool(inner['location_tracking_opt_in']),
    );
  }
}

final class SchoolBusDetail {
  const SchoolBusDetail({
    required this.busId,
    required this.schoolId,
    required this.busName,
    this.busAbb = '',
    this.registrationNumber,
    this.routeTitle,
    this.capacity = 40,
    this.isOperational = true,
    this.manufactureName,
    this.modelName,
    this.lat,
    this.lng,
    this.routeStatus = 'idle',
    this.speedKmh,
    this.heading,
    this.lastPingAt,
    this.assignedStopId,
    this.drivers = const <BusDriverRecord>[],
    this.stops = const <BusStopRecord>[],
    this.assignedStudentCount = 0,
    this.students = const <BusStudentAssignment>[],
  });

  final int busId;
  final int schoolId;
  final String busName;
  final String busAbb;
  final String? registrationNumber;
  final String? routeTitle;
  final int capacity;
  final bool isOperational;
  final String? manufactureName;
  final String? modelName;
  final double? lat;
  final double? lng;
  final String routeStatus;
  final double? speedKmh;
  final double? heading;
  final String? lastPingAt;
  final int? assignedStopId;
  final List<BusDriverRecord> drivers;
  final List<BusStopRecord> stops;
  final int assignedStudentCount;
  final List<BusStudentAssignment> students;

  factory SchoolBusDetail.fromJson(Map<String, dynamic> json) {
    final inner =
        json['bus'] is Map<String, dynamic>
            ? json['bus'] as Map<String, dynamic>
            : json;
    final rawDrivers = inner['drivers'] as List<dynamic>? ?? const [];
    final rawStops = inner['stops'] as List<dynamic>? ?? const [];
    final rawStudents = inner['students'] as List<dynamic>? ?? const [];
    return SchoolBusDetail(
      busId: _asInt(inner['bus_id'] ?? inner['school_bus_id']),
      schoolId: _asInt(inner['school_id']),
      busName: (inner['bus_name'] as String?) ?? '',
      busAbb: (inner['bus_abb'] as String?) ?? '',
      registrationNumber: inner['registration_number'] as String?,
      routeTitle: inner['route_title'] as String?,
      capacity: _asInt(inner['capacity'], 40),
      isOperational: _asBool(inner['is_operational'], true),
      manufactureName: inner['manufacture_name'] as String?,
      modelName: inner['model_name'] as String?,
      lat: _asNullableDouble(inner['lat']),
      lng: _asNullableDouble(inner['lng']),
      routeStatus: (inner['route_status'] as String?) ?? 'idle',
      speedKmh: _asNullableDouble(inner['speed_kmh']),
      heading: _asNullableDouble(inner['heading']),
      lastPingAt: inner['last_ping_at'] as String?,
      assignedStopId: _asNullableInt(inner['assigned_stop_id']),
      drivers: [
        for (final d in rawDrivers)
          if (d is Map<String, dynamic>) BusDriverRecord.fromJson(d),
      ],
      stops: [
        for (final s in rawStops)
          if (s is Map<String, dynamic>) BusStopRecord.fromJson(s),
      ],
      assignedStudentCount: _asInt(
        inner['assigned_student_count'],
        rawStudents.length,
      ),
      students: [
        for (final st in rawStudents)
          if (st is Map<String, dynamic>) BusStudentAssignment.fromJson(st),
      ],
    );
  }
}

final class StudentLocationConsent {
  const StudentLocationConsent({
    required this.studentId,
    required this.schoolId,
    required this.optIn,
    this.consentedByPrimeId,
    this.updatedAt,
  });

  final int studentId;
  final int schoolId;
  final bool optIn;
  final int? consentedByPrimeId;
  final String? updatedAt;

  factory StudentLocationConsent.fromJson(Map<String, dynamic> json) =>
      StudentLocationConsent(
        studentId: _asInt(json['student_id']),
        schoolId: _asInt(json['school_id']),
        optIn: _asBool(json['opt_in'] ?? json['location_tracking']),
        consentedByPrimeId: _asNullableInt(json['consented_by_prime_id']),
        updatedAt: json['updated_at'] as String?,
      );
}

final class LocationPingRecord {
  const LocationPingRecord({
    required this.locationLogId,
    this.targetType = 'student',
    this.studentId,
    this.busId,
    required this.lat,
    required this.lng,
    this.speedKmh,
    this.heading,
    this.routeStatus = 'in_transit',
    this.recordedAt,
  });

  final int locationLogId;
  final String targetType;
  final int? studentId;
  final int? busId;
  final double lat;
  final double lng;
  final double? speedKmh;
  final double? heading;
  final String routeStatus;
  final String? recordedAt;

  factory LocationPingRecord.fromJson(Map<String, dynamic> json) {
    final inner =
        json['ping'] is Map<String, dynamic>
            ? json['ping'] as Map<String, dynamic>
            : json;
    return LocationPingRecord(
      locationLogId: _asInt(inner['location_log_id']),
      targetType: (inner['target_type'] as String?) ?? 'student',
      studentId: _asNullableInt(inner['student_id']),
      busId: _asNullableInt(inner['bus_id']),
      lat: _asDouble(inner['lat']),
      lng: _asDouble(inner['lng']),
      speedKmh: _asNullableDouble(inner['speed_kmh']),
      heading: _asNullableDouble(inner['heading']),
      routeStatus: (inner['route_status'] as String?) ?? 'in_transit',
      recordedAt: inner['recorded_at'] as String?,
    );
  }
}

final class LocateStudentBundle {
  const LocateStudentBundle({
    required this.studentId,
    required this.studentName,
    required this.schoolId,
    required this.optIn,
    this.retentionHours = 24,
    this.purgedExpiredPings = 0,
    this.recentPingsCount = 0,
    this.studentLocation,
    this.assignedBus,
  });

  final int studentId;
  final String studentName;
  final int schoolId;
  final bool optIn;
  final int retentionHours;
  final int purgedExpiredPings;
  final int recentPingsCount;
  final LocationPingRecord? studentLocation;
  final SchoolBusDetail? assignedBus;

  factory LocateStudentBundle.fromJson(Map<String, dynamic> json) {
    final rawLoc = json['student_location'];
    final rawBus = json['assigned_bus'];
    return LocateStudentBundle(
      studentId: _asInt(json['student_id']),
      studentName: (json['student_name'] as String?) ?? 'Student',
      schoolId: _asInt(json['school_id']),
      optIn: _asBool(json['opt_in'], true),
      retentionHours: _asInt(json['retention_hours'], 24),
      purgedExpiredPings: _asInt(json['purged_expired_pings']),
      recentPingsCount: _asInt(json['recent_pings_count']),
      studentLocation:
          rawLoc is Map<String, dynamic>
              ? LocationPingRecord.fromJson(rawLoc)
              : null,
      assignedBus:
          rawBus is Map<String, dynamic>
              ? SchoolBusDetail.fromJson(rawBus)
              : null,
    );
  }
}

// =============================================================================
// S4.6 — Detailed Medical Profiles, Multi-Tier Approvals, Support & Diagnostics
// =============================================================================

final class DetailedMedicalProfile {
  const DetailedMedicalProfile({
    required this.profileType,
    required this.recordId,
    required this.targetId,
    required this.fullName,
    this.bloodGroup,
    this.allergies,
    this.specialNeeds,
    this.chronicConditions,
    this.medications,
    this.emergencyInstructions,
    this.primaryContactName,
    this.primaryContactPhone,
    this.secondaryContactName,
    this.secondaryContactPhone,
    this.familyDoctorName,
    this.familyDoctorPhoneNumber,
    this.actionPlanDocumentId,
  });

  /// `'student'` or `'employee'`.
  final String profileType;
  final int recordId;
  final int targetId;
  final String fullName;
  final String? bloodGroup;
  final String? allergies;
  final String? specialNeeds;
  final String? chronicConditions;
  final String? medications;
  final String? emergencyInstructions;
  final String? primaryContactName;
  final String? primaryContactPhone;
  final String? secondaryContactName;
  final String? secondaryContactPhone;
  final String? familyDoctorName;
  final String? familyDoctorPhoneNumber;
  final int? actionPlanDocumentId;

  bool get isStudent => profileType == 'student';

  String get vaultEntityType => isStudent ? 'student' : 'staff';

  factory DetailedMedicalProfile.fromJson(
    Map<String, dynamic> json, {
    String? explicitType,
  }) {
    final inner =
        json['profile'] is Map<String, dynamic>
            ? json['profile'] as Map<String, dynamic>
            : json;
    final resolvedType =
        explicitType ??
        (json['profile_type'] as String?) ??
        (inner.containsKey('employee_id') ? 'employee' : 'student');
    final isEmp = resolvedType == 'employee';
    return DetailedMedicalProfile(
      profileType: isEmp ? 'employee' : 'student',
      recordId: _asInt(
        isEmp
            ? inner['medical_emergency_employee_id']
            : inner['medical_emergency_student_id'],
      ),
      targetId: _asInt(isEmp ? inner['employee_id'] : inner['student_id']),
      fullName:
          (isEmp
              ? (inner['employee_name'] as String?)
              : (inner['student_name'] as String?)) ??
          (isEmp ? 'Staff Member' : 'Student'),
      bloodGroup: inner['blood_group'] as String?,
      allergies: inner['allergies'] as String?,
      specialNeeds: inner['special_needs'] as String?,
      chronicConditions: inner['chronic_conditions'] as String?,
      medications: inner['medications'] as String?,
      emergencyInstructions: inner['emergency_instructions'] as String?,
      primaryContactName:
          (inner['primary_contact_name'] as String?) ??
          (inner['emergency_contact_name'] as String?),
      primaryContactPhone:
          (inner['primary_contact_phone'] as String?) ??
          (inner['emergency_contact_phone_number'] as String?),
      secondaryContactName: inner['secondary_contact_name'] as String?,
      secondaryContactPhone: inner['secondary_contact_phone'] as String?,
      familyDoctorName: inner['family_doctor_name'] as String?,
      familyDoctorPhoneNumber: inner['family_doctor_phone_number'] as String?,
      actionPlanDocumentId: _asNullableInt(inner['action_plan_document_id']),
    );
  }
}

final class DetailedMedicalProfilesBundle {
  const DetailedMedicalProfilesBundle({
    required this.schoolId,
    this.studentRecords = const <DetailedMedicalProfile>[],
    this.employeeRecords = const <DetailedMedicalProfile>[],
  });

  final int schoolId;
  final List<DetailedMedicalProfile> studentRecords;
  final List<DetailedMedicalProfile> employeeRecords;

  List<DetailedMedicalProfile> get allRecords => <DetailedMedicalProfile>[
    ...studentRecords,
    ...employeeRecords,
  ];

  factory DetailedMedicalProfilesBundle.fromJson(Map<String, dynamic> json) {
    final sRaw = json['student_records'] as List<dynamic>? ?? const [];
    final eRaw = json['employee_records'] as List<dynamic>? ?? const [];
    return DetailedMedicalProfilesBundle(
      schoolId: _asInt(json['school_id']),
      studentRecords: [
        for (final s in sRaw)
          if (s is Map<String, dynamic>)
            DetailedMedicalProfile.fromJson(s, explicitType: 'student'),
      ],
      employeeRecords: [
        for (final e in eRaw)
          if (e is Map<String, dynamic>)
            DetailedMedicalProfile.fromJson(e, explicitType: 'employee'),
      ],
    );
  }
}

enum MultiTierApprovalTier {
  all('all', 'All'),
  principal('principal', 'Principal'),
  classTeacher('class_teacher', 'Class Teacher'),
  hr('hr', 'HR'),
  supervisor('supervisor', 'Supervisor'),
  leave('leave', 'Leave'),
  registration('registration', 'Registration');

  const MultiTierApprovalTier(this.wireValue, this.label);

  final String wireValue;
  final String label;

  static MultiTierApprovalTier fromWire(String? raw) {
    final clean = (raw ?? '').trim().toLowerCase();
    for (final t in MultiTierApprovalTier.values) {
      if (t.wireValue == clean) return t;
    }
    return MultiTierApprovalTier.principal;
  }
}

final class MultiTierApprovalItem {
  const MultiTierApprovalItem({
    required this.tier,
    required this.itemId,
    required this.schoolId,
    required this.title,
    required this.description,
    required this.status,
    this.requesterPrimeId,
    this.requesterName = '',
    this.requesterRole = '',
    this.leaveKind,
    this.startDate,
    this.endDate,
    this.replyTitle,
    this.replyDescription,
    this.createdAt,
  });

  final MultiTierApprovalTier tier;
  final int itemId;
  final int schoolId;
  final String title;
  final String description;
  final String status;
  final int? requesterPrimeId;
  final String requesterName;
  final String requesterRole;
  final String? leaveKind;
  final String? startDate;
  final String? endDate;
  final String? replyTitle;
  final String? replyDescription;
  final String? createdAt;

  bool get isPending => status == 'pending';

  factory MultiTierApprovalItem.fromJson(Map<String, dynamic> json) {
    final inner =
        json['item'] is Map<String, dynamic>
            ? json['item'] as Map<String, dynamic>
            : json;
    return MultiTierApprovalItem(
      tier: MultiTierApprovalTier.fromWire(inner['tier'] as String?),
      itemId: _asInt(inner['item_id']),
      schoolId: _asInt(inner['school_id']),
      title: (inner['title'] as String?) ?? '',
      description: (inner['description'] as String?) ?? '',
      status: (inner['status'] as String?) ?? 'pending',
      requesterPrimeId: _asNullableInt(inner['requester_prime_id']),
      requesterName: (inner['requester_name'] as String?) ?? '',
      requesterRole: (inner['requester_role'] as String?) ?? '',
      leaveKind: inner['leave_kind'] as String?,
      startDate: inner['start_date'] as String?,
      endDate: inner['end_date'] as String?,
      replyTitle: inner['reply_title'] as String?,
      replyDescription: inner['reply_description'] as String?,
      createdAt: inner['created_at'] as String?,
    );
  }
}

final class MultiTierApprovalsBundle {
  const MultiTierApprovalsBundle({
    required this.schoolId,
    required this.tier,
    this.countsByTier = const <String, int>{},
    this.items = const <MultiTierApprovalItem>[],
  });

  final int schoolId;
  final MultiTierApprovalTier tier;
  final Map<String, int> countsByTier;
  final List<MultiTierApprovalItem> items;

  int get totalPending => countsByTier['total_pending'] ?? 0;

  int pendingFor(MultiTierApprovalTier t) =>
      t == MultiTierApprovalTier.all
          ? totalPending
          : (countsByTier[t.wireValue] ?? 0);

  factory MultiTierApprovalsBundle.fromJson(Map<String, dynamic> json) {
    final rawCounts = json['counts_by_tier'];
    final counts = <String, int>{};
    if (rawCounts is Map) {
      for (final entry in rawCounts.entries) {
        counts[entry.key.toString()] = _asInt(entry.value);
      }
    }
    final rawItems = json['items'] as List<dynamic>? ?? const [];
    return MultiTierApprovalsBundle(
      schoolId: _asInt(json['school_id']),
      tier: MultiTierApprovalTier.fromWire(json['tier'] as String? ?? 'all'),
      countsByTier: counts,
      items: [
        for (final it in rawItems)
          if (it is Map<String, dynamic>) MultiTierApprovalItem.fromJson(it),
      ],
    );
  }
}

final class SupportThreadSummary {
  const SupportThreadSummary({
    required this.threadId,
    required this.contextType,
    required this.contextId,
    required this.title,
    this.chatActive = true,
    this.messageCount = 0,
    this.lastMessagePreview,
  });

  final int threadId;
  final String contextType;
  final int contextId;
  final String title;
  final bool chatActive;
  final int messageCount;
  final String? lastMessagePreview;

  factory SupportThreadSummary.fromJson(Map<String, dynamic> json) =>
      SupportThreadSummary(
        threadId: _asInt(json['thread_id']),
        contextType: (json['context_type'] as String?) ?? 'support_founder',
        contextId: _asInt(json['context_id']),
        title: (json['title'] as String?) ?? '',
        chatActive: _asBool(json['chat_active'], true),
        messageCount: _asInt(json['message_count']),
        lastMessagePreview: json['last_message_preview'] as String?,
      );
}

final class SupportDeskTicket {
  const SupportDeskTicket({
    required this.ticketId,
    required this.schoolId,
    this.category = 'founder_desk',
    required this.title,
    required this.description,
    this.urgencyLevel = 2,
    this.status = 'open',
    this.isClosed = false,
    this.lastMessage,
    this.totalMessageCount = 0,
    this.threadSummary,
    this.createdAt,
    this.updatedAt,
  });

  final int ticketId;
  final int schoolId;
  final String category;
  final String title;
  final String description;
  final int urgencyLevel;
  final String status;
  final bool isClosed;
  final String? lastMessage;
  final int totalMessageCount;
  final SupportThreadSummary? threadSummary;
  final String? createdAt;
  final String? updatedAt;

  factory SupportDeskTicket.fromJson(Map<String, dynamic> json) {
    final inner =
        json['ticket'] is Map<String, dynamic>
            ? json['ticket'] as Map<String, dynamic>
            : json;
    final rawThread = inner['thread_summary'];
    return SupportDeskTicket(
      ticketId: _asInt(inner['ticket_id'] ?? inner['client_support_id']),
      schoolId: _asInt(inner['school_id'], 1),
      category: (inner['category'] as String?) ?? 'founder_desk',
      title: (inner['title'] as String?) ?? '',
      description: (inner['description'] as String?) ?? '',
      urgencyLevel: _asInt(inner['urgency_level'], 2),
      status: (inner['status'] as String?) ?? 'open',
      isClosed: _asBool(inner['is_closed']),
      lastMessage: inner['last_message'] as String?,
      totalMessageCount: _asInt(inner['total_message_count']),
      threadSummary:
          rawThread is Map<String, dynamic>
              ? SupportThreadSummary.fromJson(rawThread)
              : null,
      createdAt: inner['created_at'] as String?,
      updatedAt: inner['updated_at'] as String?,
    );
  }
}

final class SupportThreadMessage {
  const SupportThreadMessage({
    required this.messageId,
    required this.threadId,
    this.senderUserId,
    this.senderPrimeId,
    required this.senderName,
    required this.senderRole,
    required this.body,
    this.attachmentDocumentId,
    this.createdAt,
  });

  final int messageId;
  final int threadId;
  final int? senderUserId;
  final int? senderPrimeId;
  final String senderName;
  final String senderRole;
  final String body;
  final int? attachmentDocumentId;
  final String? createdAt;

  factory SupportThreadMessage.fromJson(Map<String, dynamic> json) {
    final inner =
        json['message'] is Map<String, dynamic>
            ? json['message'] as Map<String, dynamic>
            : json;
    return SupportThreadMessage(
      messageId: _asInt(inner['message_id']),
      threadId: _asInt(inner['thread_id']),
      senderUserId: _asNullableInt(inner['sender_user_id']),
      senderPrimeId: _asNullableInt(inner['sender_prime_id']),
      senderName: (inner['sender_name'] as String?) ?? 'Aya Support',
      senderRole: (inner['sender_role'] as String?) ?? 'school_admin',
      body: (inner['body'] as String?) ?? '',
      attachmentDocumentId: _asNullableInt(inner['attachment_document_id']),
      createdAt: inner['created_at'] as String?,
    );
  }
}

final class SupportThreadMessagesBundle {
  const SupportThreadMessagesBundle({
    this.thread,
    this.messages = const <SupportThreadMessage>[],
    this.latestId = 0,
  });

  final SupportThreadSummary? thread;
  final List<SupportThreadMessage> messages;
  final int latestId;

  factory SupportThreadMessagesBundle.fromJson(Map<String, dynamic> json) {
    final rawThread = json['thread'];
    final rawMsgs = json['messages'] as List<dynamic>? ?? const [];
    return SupportThreadMessagesBundle(
      thread:
          rawThread is Map<String, dynamic>
              ? SupportThreadSummary.fromJson(rawThread)
              : null,
      messages: [
        for (final m in rawMsgs)
          if (m is Map<String, dynamic>) SupportThreadMessage.fromJson(m),
      ],
      latestId: _asInt(json['latest_id']),
    );
  }
}

final class DiagnosticsDbStatus {
  const DiagnosticsDbStatus({
    required this.connected,
    required this.mysqlVersion,
    required this.characterSet,
    required this.collation,
    required this.utf8mb4Healthy,
    required this.tableCount,
  });

  final bool connected;
  final String mysqlVersion;
  final String characterSet;
  final String collation;
  final bool utf8mb4Healthy;
  final int tableCount;

  factory DiagnosticsDbStatus.fromJson(Map<String, dynamic> json) =>
      DiagnosticsDbStatus(
        connected: _asBool(json['connected'], true),
        mysqlVersion: (json['mysql_version'] as String?) ?? '8.4.0',
        characterSet: (json['character_set'] as String?) ?? 'utf8mb4',
        collation: (json['collation'] as String?) ?? 'utf8mb4_0900_ai_ci',
        utf8mb4Healthy: _asBool(json['utf8mb4_healthy'], true),
        tableCount: _asInt(json['table_count']),
      );
}

final class DiagnosticsDmsStorage {
  const DiagnosticsDmsStorage({
    required this.driver,
    required this.maxUploadBytes,
  });

  final String driver;
  final int maxUploadBytes;

  bool get isCloudflareR2OrS3 => driver.toLowerCase() == 's3';

  String get displayLabel =>
      isCloudflareR2OrS3 ? 'Cloudflare R2 / S3 (s3)' : 'Local Disk (local)';

  factory DiagnosticsDmsStorage.fromJson(Map<String, dynamic> json) =>
      DiagnosticsDmsStorage(
        driver: (json['driver'] as String?) ?? 'local',
        maxUploadBytes: _asInt(json['max_upload_bytes'], 10485760),
      );
}

final class DiagnosticsRouteDomain {
  const DiagnosticsRouteDomain({required this.domain, required this.prefix});

  final String domain;
  final String prefix;

  factory DiagnosticsRouteDomain.fromJson(Map<String, dynamic> json) =>
      DiagnosticsRouteDomain(
        domain: (json['domain'] as String?) ?? '',
        prefix: (json['prefix'] as String?) ?? '',
      );
}

final class SystemDiagnosticsReport {
  const SystemDiagnosticsReport({
    required this.status,
    required this.service,
    required this.version,
    required this.environment,
    required this.db,
    this.schemaMigrations = const <String>[],
    required this.dmsStorage,
    this.routeDomains = const <DiagnosticsRouteDomain>[],
    this.serverTimeUtc,
  });

  final String status;
  final String service;
  final String version;
  final String environment;
  final DiagnosticsDbStatus db;
  final List<String> schemaMigrations;
  final DiagnosticsDmsStorage dmsStorage;
  final List<DiagnosticsRouteDomain> routeDomains;
  final String? serverTimeUtc;

  factory SystemDiagnosticsReport.fromJson(Map<String, dynamic> json) {
    final rawMigs = json['schema_migrations'] as List<dynamic>? ?? const [];
    final rawDomains = json['route_domains'] as List<dynamic>? ?? const [];
    return SystemDiagnosticsReport(
      status: (json['status'] as String?) ?? 'ok',
      service: (json['service'] as String?) ?? 'aya-php',
      version: (json['version'] as String?) ?? '1.0.0',
      environment: (json['environment'] as String?) ?? 'production',
      db: DiagnosticsDbStatus.fromJson(
        json['db'] as Map<String, dynamic>? ?? const {},
      ),
      schemaMigrations: [
        for (final m in rawMigs)
          if (m != null && m.toString().trim().isNotEmpty) m.toString().trim(),
      ],
      dmsStorage: DiagnosticsDmsStorage.fromJson(
        json['dms_storage'] as Map<String, dynamic>? ?? const {},
      ),
      routeDomains: [
        for (final d in rawDomains)
          if (d is Map<String, dynamic>) DiagnosticsRouteDomain.fromJson(d),
      ],
      serverTimeUtc: json['server_time_utc'] as String?,
    );
  }
}
