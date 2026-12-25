import 'package:aya_ui/aya_ui.dart';

import '../api/api_exception.dart';
import '../auth/auth_api.dart';
import '../auth/session.dart';
import 'microsite_transit_api.dart';
import 'microsite_transit_models.dart';

class _TimedPing {
  const _TimedPing({required this.record, required this.createdAt});

  final LocationPingRecord record;
  final DateTime createdAt;
}

/// Deterministic zero-PII mock implementation for Stage 4 Phase 2B (`S4.4`–`S4.6`).
final class MockMicrositeTransitApi implements MicrositeTransitApi {
  MockMicrositeTransitApi({
    required AuthApi authApi,
    DateTime Function()? clock,
  }) : _authApi = authApi,
       _clock = clock ?? DateTime.now {
    _seedDefaults();
  }

  final AuthApi _authApi;
  final DateTime Function() _clock;

  final Map<int, GuestSchoolMicrosite> _microsites =
      <int, GuestSchoolMicrosite>{};
  final List<GoogleSchoolLead> _googleLeads = <GoogleSchoolLead>[];
  final List<SchoolBusDetail> _buses = <SchoolBusDetail>[];

  /// Default privacy posture (`ADR-P07`): ALL students start with `optIn == false`!
  final Map<int, StudentLocationConsent> _consents =
      <int, StudentLocationConsent>{};
  final List<_TimedPing> _locationLogs = <_TimedPing>[];

  final Map<int, DetailedMedicalProfile> _studentMedical =
      <int, DetailedMedicalProfile>{};
  final Map<int, DetailedMedicalProfile> _employeeMedical =
      <int, DetailedMedicalProfile>{};
  final List<MultiTierApprovalItem> _approvals = <MultiTierApprovalItem>[];
  final List<SupportDeskTicket> _supportTickets = <SupportDeskTicket>[];
  final Map<int, List<SupportThreadMessage>> _supportMessages =
      <int, List<SupportThreadMessage>>{};
  final Map<int, bool> _supportThreadActive = <int, bool>{};

  int _nextId = 500;

  void _seedDefaults() {
    _microsites[1] = const GuestSchoolMicrosite(
      guestSchoolId: 1,
      schoolId: 1,
      home: MicrositeHomeTab(
        title: 'Aya Demo Academy',
        abb: 'ADA',
        description:
            'Co-educational CBSE & STEM Academy in Pune with maker labs, arts studios, and joyful learning.',
        city: 'Pune',
        board: 'CBSE',
        feeBand: 'INR 48,000 - 68,000 / year',
        isPrime: true,
        highlights: [
          MicrositeHighlightItem(
            itemId: 1,
            title: 'Atal Robotics & Maker Studio',
            description:
                'Hands-on electronics, 3D fabrication, and ecology projects from Grade 4 upward.',
            documentId: 1,
          ),
          MicrositeHighlightItem(
            itemId: 2,
            title: '100% Zero-Paper Campus Workflows',
            description:
                'Instant parent notices, direct UPI fee receipts, and verified digital certificates.',
          ),
        ],
      ),
      founders: [
        MicrositeLeaderEntry(
          id: 1,
          name: 'Dr. Raghavendra Kulkarni',
          title: 'Founding Trustee & Chair',
          description:
              '35 years in K-12 science education and teacher mentoring.',
          message:
              'Every child thrives when curiosity, kindness, and rigor walk together.',
        ),
      ],
      principals: [
        MicrositeLeaderEntry(
          id: 1,
          name: 'Dr. Asha Nair',
          title: 'Principal (M.Sc., Ph.D. Education)',
          description:
              'Leading academic excellence and inclusive student care.',
          message:
              'We partner closely with every family so learning remains joyful and transparent.',
        ),
      ],
      teachers: [
        MicrositePersonEntry(
          id: 1,
          name: 'Kabir Sharma',
          title: 'Senior Mathematics & Olympiad Lead',
          description:
              'M.Sc. Mathematics, B.Ed. • 9 years teaching Grade 5-10.',
        ),
        MicrositePersonEntry(
          id: 2,
          name: 'Riya Deshmukh',
          title: 'Environmental & General Science Educator',
          description: 'M.Sc. Botany • Inquiry-led lab & field learning.',
        ),
      ],
      staff: [
        MicrositePersonEntry(
          id: 1,
          name: 'Nikhil Joshi',
          title: 'Admissions Registrar',
          description:
              'Parent onboarding, TC custody, and academic records desk.',
        ),
        MicrositePersonEntry(
          id: 2,
          name: 'Harish Shetty',
          title: 'Transport & Safety Compliance Officer',
          description:
              'RTO fitness, speed-governor audits, and safe bus routing.',
        ),
      ],
      alumni: [
        MicrositeAlumniEntry(
          alumniId: 1,
          name: 'Sana Qureshi',
          occupation: 'Space Systems Engineer, ISRO Partner Lab',
          batch: 2019,
          description: 'National Science Fair Gold Medalist & student mentor.',
        ),
      ],
      coursesAndFees: MicrositeCoursesFeesTab(
        board: 'CBSE',
        feeBand: 'INR 48,000 - 68,000 / year',
        publicFeePlans: [
          MicrositePublicFeePlan(
            feePlanId: 1,
            title: 'Primary Wing Annual Plan (Grades 1-5)',
            description: 'Includes tuition, maker lab, library, and sports.',
            installments: 3,
            annualTotalInr: 54000,
          ),
          MicrositePublicFeePlan(
            feePlanId: 2,
            title: 'Middle & High School Plan (Grades 6-10)',
            description: 'Includes science labs, olympiad coaching, and clubs.',
            installments: 4,
            annualTotalInr: 66000,
          ),
        ],
        cmsDetails: {
          'overview':
              'Transparent zero-hidden-fee annual structure with 0% MDR direct school UPI.',
          'streams': [
            'Foundational & Primary (K-5)',
            'Middle School STEM & Arts (6-8)',
            'Secondary CBSE Board Prep (9-10)',
          ],
        },
      ),
      results: [
        MicrositeResultEntry(
          resultId: 1,
          title: 'CBSE Class X Board Examination 2026',
          dateConducted: '2026-05-15T00:00:00Z',
          overallAverage: 91,
          overallFirst: 99,
          overallSecond: 97,
          overallThird: 96,
        ),
      ],
      gallery: [
        MicrositeGalleryItem(
          galleryId: 1,
          title: 'Annual Science & Robotics Exhibition',
          description: 'Student prototypes presented to visiting parents.',
          documentId: 1,
        ),
        MicrositeGalleryItem(
          galleryId: 2,
          title: 'Solar-Lit Campus Reading Courtyard',
          description: 'Open-air library and storytelling amphitheater.',
        ),
      ],
      reviews: MicrositeReviewsTab(
        ratingAvg: 4.8,
        reviewCount: 2,
        items: [
          MicrositeReviewEntry(
            reviewId: 1,
            reviewerDisplayName: 'Meera P.',
            title: 'Warm teachers and crystal-clear communication',
            description:
                'Homework, fee receipts, and teacher feedback are always easy to follow.',
            stars: 5,
            createdAt: '2026-12-10T09:00:00Z',
          ),
          MicrositeReviewEntry(
            reviewId: 2,
            reviewerDisplayName: 'Vikram S.',
            title: 'Strong STEM labs and safe campus',
            description: 'Great balance of academics, sports, and clubs.',
            stars: 5,
            createdAt: '2026-12-05T11:30:00Z',
          ),
        ],
      ),
      vacancies: [
        MicrositeVacancyEntry(
          vacancyId: 1,
          title: 'Mathematics Teacher (Middle School)',
          roleType: 'teacher',
          employmentType: 'full_time',
          experienceYears: 3,
          salaryRange: 'INR 42,000 - 52,000 / month',
          description: 'Lead inquiry-based Grade 5-8 mathematics and clubs.',
        ),
      ],
      locationMap: MicrositeLocationMapTab(
        lat: 18.5204,
        lng: 73.8567,
        address: '14 Knowledge Park Road, Kothrud, Pune 411038',
        city: 'Pune',
      ),
      contact: MicrositeContactTab(
        address: '14 Knowledge Park Road, Kothrud, Pune 411038',
        city: 'Pune',
        phone: '+91-20-2543-0100',
        email: 'admissions@ayademo.aya.example.test',
        website: 'https://aya.shamik.app',
        officeHours: 'Mon-Sat • 8:00 AM to 4:00 PM IST',
        contacts: [
          MicrositeContactEntry(
            contactId: 1,
            type: 'admissions',
            name: 'Admissions & Campus Tour Desk',
            description:
                'Ext. 101 • Guided parent visits every Saturday 10 AM.',
          ),
          MicrositeContactEntry(
            contactId: 2,
            type: 'transport',
            name: 'Fleet & Bus Safety Helpdesk',
            description: 'Ext. 108 • Morning & afternoon route coordination.',
          ),
        ],
      ),
      enquireConfig: MicrositeEnquireConfig(
        acceptsEnquiries: true,
        submissionEndpoint: '/api/v1/guest-schools/1/enquiries',
        supportedGrades: [
          'Kindergarten',
          'Grade 1-4',
          'Grade 5-8',
          'Grade 9-10',
        ],
        responseSlaHours: 24,
      ),
    );

    _microsites[2] = const GuestSchoolMicrosite(
      guestSchoolId: 2,
      schoolId: 2,
      home: MicrositeHomeTab(
        title: 'Riverbend Test School',
        abb: 'RTS',
        description:
            'ICSE & Ecological Learning Campus in Bengaluru focused on riverfront conservation and arts.',
        city: 'Bengaluru',
        board: 'ICSE',
        feeBand: 'INR 58,000 - 78,000 / year',
        isPrime: true,
        highlights: [
          MicrositeHighlightItem(
            itemId: 3,
            title: 'Urban Wetland & Ecology Lab',
            description: 'Weekly water-quality & biodiversity fieldwork.',
          ),
        ],
      ),
      principals: [
        MicrositeLeaderEntry(
          id: 2,
          name: 'Prof. Arvind Rao',
          title: 'Principal',
          description: 'Curriculum designer and environmental educator.',
          message: 'Learning comes alive when connected to our living world.',
        ),
      ],
      locationMap: MicrositeLocationMapTab(
        lat: 12.9716,
        lng: 77.5946,
        address: '88 Riverfront Avenue, Indiranagar, Bengaluru 560038',
        city: 'Bengaluru',
      ),
      contact: MicrositeContactTab(
        address: '88 Riverfront Avenue, Indiranagar, Bengaluru 560038',
        city: 'Bengaluru',
        phone: '+91-80-4112-0200',
        email: 'hello@riverbend.aya.example.test',
        officeHours: 'Mon-Fri • 8:30 AM to 4:00 PM IST',
      ),
    );

    _googleLeads.addAll([
      const GoogleSchoolLead(
        leadId: 1,
        schoolName: 'Sahyadri Heritage Vidyalaya',
        city: 'Pune',
        address: 'Baner Pashan Link Road, Pune',
        lat: 18.5590,
        lng: 73.7868,
        phone: '+91-20-2729-1100',
        website: 'https://sahyadri.aya.example.test',
        leadStatus: GoogleSchoolLeadStatus.discovered,
        notes: '1,200 students; seeking zero-commission UPI & DMS vault.',
        createdAt: '2026-12-18T10:00:00Z',
      ),
      const GoogleSchoolLead(
        leadId: 2,
        schoolName: 'Deccan Scholars Public School',
        city: 'Bengaluru',
        address: 'Jayanagar 4th Block, Bengaluru',
        lat: 12.9250,
        lng: 77.5938,
        phone: '+91-80-2654-3300',
        leadStatus: GoogleSchoolLeadStatus.demoScheduled,
        notes: 'Principal demo scheduled for Friday 11:00 AM.',
        createdAt: '2026-12-19T14:00:00Z',
      ),
    ]);

    _buses.addAll([
      const SchoolBusDetail(
        busId: 1,
        schoolId: 1,
        busName: 'North Campus Express',
        busAbb: 'B01',
        registrationNumber: 'MH-02-AB-1024',
        routeTitle: 'Route 1 • Kothrud - Law College Rd - Campus',
        capacity: 40,
        isOperational: true,
        manufactureName: 'Tata',
        modelName: 'Starbus Skool',
        lat: 18.5195,
        lng: 73.8553,
        routeStatus: 'on_route',
        speedKmh: 28.5,
        heading: 92.0,
        lastPingAt: '2026-12-21T08:15:00Z',
        drivers: [
          BusDriverRecord(
            driverId: 1,
            busId: 1,
            driverName: 'Suresh Jadhav',
            driverPhone: '+91-98220-11024',
            licenseNumber: 'MH12-2016-0084921',
            licenseDocumentId: 4,
          ),
        ],
        stops: [
          BusStopRecord(
            stopId: 1,
            busId: 1,
            stopOrder: 1,
            stopName: 'Kothrud Depot Circle',
            lat: 18.5074,
            lng: 73.8077,
            pickupTime: '07:20 AM',
            dropTime: '03:40 PM',
          ),
          BusStopRecord(
            stopId: 2,
            busId: 1,
            stopOrder: 2,
            stopName: 'Law College Road Junction',
            lat: 18.5158,
            lng: 73.8298,
            pickupTime: '07:35 AM',
            dropTime: '03:25 PM',
          ),
          BusStopRecord(
            stopId: 3,
            busId: 1,
            stopOrder: 3,
            stopName: 'Aya Demo Academy Gate',
            lat: 18.5204,
            lng: 73.8567,
            pickupTime: '07:50 AM',
            dropTime: '03:10 PM',
          ),
        ],
        assignedStudentCount: 2,
        students: [
          BusStudentAssignment(
            assignmentId: 1,
            studentId: 1001,
            studentName: 'Asha Patel',
            rollNumber: 1,
            stopId: 1,
            locationTrackingOptIn: false,
          ),
          BusStudentAssignment(
            assignmentId: 2,
            studentId: 1002,
            studentName: 'Rohan Patel',
            rollNumber: 2,
            stopId: 2,
            locationTrackingOptIn: false,
          ),
        ],
      ),
      const SchoolBusDetail(
        busId: 2,
        schoolId: 1,
        busName: 'Riverfront Corridor',
        busAbb: 'B02',
        registrationNumber: 'MH-02-AB-2048',
        routeTitle: 'Route 2 • Aundh - University Circle - Campus',
        capacity: 36,
        isOperational: true,
        manufactureName: 'Ashok Leyland',
        modelName: 'Sunshine',
        lat: 18.5362,
        lng: 73.8300,
        routeStatus: 'idle',
        drivers: [
          BusDriverRecord(
            driverId: 2,
            busId: 2,
            driverName: 'Mahesh Kulkarni',
            driverPhone: '+91-98220-22048',
            licenseNumber: 'MH14-2018-0041920',
          ),
        ],
        stops: [
          BusStopRecord(
            stopId: 4,
            busId: 2,
            stopOrder: 1,
            stopName: 'Aundh Bremen Chowk',
            lat: 18.5580,
            lng: 73.8075,
            pickupTime: '07:15 AM',
            dropTime: '03:45 PM',
          ),
          BusStopRecord(
            stopId: 5,
            busId: 2,
            stopOrder: 2,
            stopName: 'Aya Demo Academy Gate',
            lat: 18.5204,
            lng: 73.8567,
            pickupTime: '07:50 AM',
            dropTime: '03:10 PM',
          ),
        ],
        assignedStudentCount: 0,
        students: [],
      ),
    ]);

    // Strict privacy default: OFF for every student until verified Guardian opts in!
    for (final studentId in [1001, 1002, 1003]) {
      _consents[studentId] = StudentLocationConsent(
        studentId: studentId,
        schoolId: 1,
        optIn: false,
      );
    }

    _studentMedical[1001] = const DetailedMedicalProfile(
      profileType: 'student',
      recordId: 1,
      targetId: 1001,
      fullName: 'Asha Patel',
      bloodGroup: 'O+',
      allergies: 'Peanuts, Dust Mites',
      specialNeeds: 'Carry prescribed inhaler during outdoor sports',
      chronicConditions: 'Mild Exercise-Induced Asthma',
      medications: 'Salbutamol Inhaler (2 puffs PRN)',
      emergencyInstructions:
          'Administer spacer inhaler immediately if wheezing; notify mother Meera Patel.',
      primaryContactName: 'Meera Patel (Mother)',
      primaryContactPhone: '+91-98201-00003',
      secondaryContactName: 'amit Patel (Father)',
      secondaryContactPhone: '+91-98201-00009',
      familyDoctorName: 'Dr. Kavita Gokhale',
      familyDoctorPhoneNumber: '+91-20-2544-8899',
      actionPlanDocumentId: 2,
    );

    _studentMedical[1002] = const DetailedMedicalProfile(
      profileType: 'student',
      recordId: 2,
      targetId: 1002,
      fullName: 'Rohan Patel',
      bloodGroup: 'B+',
      allergies: 'None known',
      chronicConditions: 'None',
      medications: 'None',
      emergencyInstructions: 'Standard first-aid care and guardian call.',
      primaryContactName: 'Meera Patel (Mother)',
      primaryContactPhone: '+91-98201-00003',
      familyDoctorName: 'Dr. Kavita Gokhale',
      familyDoctorPhoneNumber: '+91-20-2544-8899',
    );

    _employeeMedical[1] = const DetailedMedicalProfile(
      profileType: 'employee',
      recordId: 1,
      targetId: 1,
      fullName: 'Kabir Sharma',
      bloodGroup: 'A+',
      allergies: 'Penicillin',
      chronicConditions: 'None',
      medications: 'None',
      emergencyInstructions: 'Avoid beta-lactam antibiotics; call spouse.',
      primaryContactName: 'Ananya Sharma (Spouse)',
      primaryContactPhone: '+91-98201-44110',
      secondaryContactName: 'Rajesh Sharma',
      secondaryContactPhone: '+91-98201-44112',
      familyDoctorName: 'Dr. S. Deshpande',
      familyDoctorPhoneNumber: '+91-20-2567-1122',
    );

    _approvals.addAll([
      const MultiTierApprovalItem(
        tier: MultiTierApprovalTier.principal,
        itemId: 1,
        schoolId: 1,
        title: 'Geometry Kit Replenishment',
        description: 'Requesting 15 magnetic compass sets for Grade 5-A lab.',
        status: 'pending',
        requesterPrimeId: 104,
        requesterName: 'Kabir Sharma',
        requesterRole: 'teacher',
        createdAt: '2026-12-20T09:00:00Z',
      ),
      const MultiTierApprovalItem(
        tier: MultiTierApprovalTier.classTeacher,
        itemId: 2,
        schoolId: 1,
        title: 'Science Museum Field Trip Permission',
        description: 'Parent consent & bus allocation for Grade 5-A.',
        status: 'pending',
        requesterPrimeId: 103,
        requesterName: 'Meera Patel',
        requesterRole: 'guardian',
        createdAt: '2026-12-20T10:30:00Z',
      ),
      const MultiTierApprovalItem(
        tier: MultiTierApprovalTier.hr,
        itemId: 3,
        schoolId: 1,
        title: 'STEM Workshop Reimbursement',
        description: 'Faculty training kit receipt INR 2,400.',
        status: 'pending',
        requesterPrimeId: 114,
        requesterName: 'Riya Deshmukh',
        requesterRole: 'teacher',
        createdAt: '2026-12-20T11:15:00Z',
      ),
      const MultiTierApprovalItem(
        tier: MultiTierApprovalTier.supervisor,
        itemId: 4,
        schoolId: 1,
        title: 'Bus #1 Speed Governor Calibration Sign-Off',
        description: 'Annual RTO safety inspection sign-off before Term 2.',
        status: 'pending',
        requesterPrimeId: 124,
        requesterName: 'Harish Shetty',
        requesterRole: 'staff',
        createdAt: '2026-12-20T12:00:00Z',
      ),
      const MultiTierApprovalItem(
        tier: MultiTierApprovalTier.leave,
        itemId: 5,
        schoolId: 1,
        title: 'Medical Recovery Leave',
        description: 'Post-procedure rest for 3 days with medical certificate.',
        status: 'pending',
        requesterPrimeId: 104,
        requesterName: 'Kabir Sharma',
        requesterRole: 'teacher',
        leaveKind: 'staff',
        startDate: '2026-12-22',
        endDate: '2026-12-24',
        createdAt: '2026-12-20T13:00:00Z',
      ),
      const MultiTierApprovalItem(
        tier: MultiTierApprovalTier.registration,
        itemId: 901,
        schoolId: 1,
        title: 'Onboarding Request: Neha Verma (guardian)',
        description: 'Requested sub-role: guardian_type_a',
        status: 'pending',
        requesterName: 'Neha Verma',
        requesterRole: 'guardian',
        createdAt: '2026-12-20T08:00:00Z',
      ),
    ]);

    _supportTickets.add(
      const SupportDeskTicket(
        ticketId: 1,
        schoolId: 1,
        category: 'founder_desk',
        title: 'Custom CBSE Report Card Header Logo Alignment',
        description:
            'Need founder engineering help aligning our twin-crest emblem on Term 2 PDF report cards.',
        urgencyLevel: 3,
        status: 'open',
        isClosed: false,
        lastMessage:
            'Shamik (Founder Desk): Uploaded crest vector guideline; please confirm preview.',
        totalMessageCount: 2,
        threadSummary: SupportThreadSummary(
          threadId: 701,
          contextType: 'support_founder',
          contextId: 1,
          title: 'Custom CBSE Report Card Header Logo Alignment',
          chatActive: true,
          messageCount: 2,
          lastMessagePreview:
              'Shamik (Founder Desk): Uploaded crest vector guideline; please confirm preview.',
        ),
        createdAt: '2026-12-20T09:30:00Z',
        updatedAt: '2026-12-20T10:15:00Z',
      ),
    );

    _supportThreadActive[1] = true;
    _supportMessages[1] = <SupportThreadMessage>[
      const SupportThreadMessage(
        messageId: 1,
        threadId: 701,
        senderPrimeId: 106,
        senderName: 'Devika Kulkarni',
        senderRole: 'school_admin',
        body:
            'Need founder engineering help aligning our twin-crest emblem on Term 2 PDF report cards.',
        createdAt: '2026-12-20T09:30:00Z',
      ),
      const SupportThreadMessage(
        messageId: 2,
        threadId: 701,
        senderPrimeId: 199,
        senderName: 'Shamik (Founder Desk)',
        senderRole: 'main_admin',
        body:
            'Uploaded crest vector guideline; please confirm preview on Grade 5-A sample.',
        createdAt: '2026-12-20T10:15:00Z',
      ),
    ];
  }

  ActiveContext _requireContext() {
    final session = _authApi.currentSession;
    if (session == null) {
      throw const ApiException(
        statusCode: 401,
        code: 'unauthenticated',
        message: 'Authentication required.',
      );
    }
    return session.activeContext;
  }

  String _studentName(int studentId) => switch (studentId) {
    1001 => 'Asha Patel',
    1002 => 'Rohan Patel',
    1003 => 'Aarav Patel',
    _ => 'Student #$studentId',
  };

  int _purgeExpiredPings() {
    final cutoff = _clock().subtract(const Duration(hours: 24));
    final before = _locationLogs.length;
    _locationLogs.removeWhere((p) => p.createdAt.isBefore(cutoff));
    return before - _locationLogs.length;
  }

  // ---------------------------------------------------------------------------
  // S4.4 — 14-Tab Guest School Microsite, 10 CMS Editors & `Google Schools` Leads
  // ---------------------------------------------------------------------------

  @override
  Future<GuestSchoolMicrosite> getGuestSchoolMicrosite(
    int guestSchoolId,
  ) async {
    final found = _microsites[guestSchoolId];
    if (found == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Guest school microsite not found.',
      );
    }
    return found;
  }

  @override
  Future<PublicEnquiryReceipt> submitPublicSchoolEnquiry(
    int guestSchoolId, {
    required String inquirerName,
    String? inquirerEmail,
    String? inquirerPhone,
    String? targetGrade,
    String? title,
    required String description,
  }) async {
    final ms = await getGuestSchoolMicrosite(guestSchoolId);
    if (inquirerName.trim().isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_failed',
        message: 'Your name is required.',
      );
    }
    if ((inquirerEmail == null || inquirerEmail.trim().isEmpty) &&
        (inquirerPhone == null || inquirerPhone.trim().isEmpty)) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_failed',
        message: 'Provide an email address or phone number.',
      );
    }
    if (description.trim().isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_failed',
        message: 'Enquiry message is required.',
      );
    }
    final id = _nextId++;
    final resolvedTitle =
        (title != null && title.trim().isNotEmpty)
            ? title.trim()
            : 'Microsite Admission Enquiry${targetGrade != null ? ' ($targetGrade)' : ''}';
    return PublicEnquiryReceipt(
      enquiryId: id,
      guestSchoolId: guestSchoolId,
      schoolId: ms.schoolId,
      inquirerName: inquirerName.trim(),
      targetGrade: targetGrade,
      title: resolvedTitle,
      description: description.trim(),
      status: 'open',
    );
  }

  @override
  Future<MicrositeReviewSubmitResult> submitGuestSchoolReview(
    int guestSchoolId, {
    required int stars,
    required String title,
    required String description,
  }) async {
    final session = _authApi.currentSession;
    if (session == null) {
      throw const ApiException(
        statusCode: 401,
        code: 'unauthenticated',
        message: 'Sign in to post a verified school review.',
      );
    }
    final current = await getGuestSchoolMicrosite(guestSchoolId);
    final clamped = stars.clamp(1, 5);
    final id = _nextId++;
    final parts = session.user.name.trim().split(RegExp(r'\s+'));
    final anonymized =
        parts.length > 1
            ? '${parts.first} ${parts.last[0].toUpperCase()}.'
            : parts.first;
    final entry = MicrositeReviewEntry(
      reviewId: id,
      reviewerDisplayName: anonymized,
      title: title.trim(),
      description: description.trim(),
      stars: clamped,
      createdAt: _clock().toUtc().toIso8601String(),
    );
    final updatedItems = <MicrositeReviewEntry>[
      entry,
      ...current.reviews.items,
    ];
    final avg =
        updatedItems.fold<int>(0, (acc, e) => acc + e.stars) /
        updatedItems.length;
    final nextReviews = MicrositeReviewsTab(
      ratingAvg: double.parse(avg.toStringAsFixed(2)),
      reviewCount: updatedItems.length,
      items: updatedItems,
    );
    _microsites[guestSchoolId] = _copyMicrosite(current, reviews: nextReviews);
    return MicrositeReviewSubmitResult(
      reviewId: id,
      guestSchoolId: guestSchoolId,
      stars: clamped,
      title: entry.title,
      description: entry.description,
      ratingAvg: nextReviews.ratingAvg ?? clamped.toDouble(),
      reviewCount: nextReviews.reviewCount,
    );
  }

  @override
  Future<GuestSchoolMicrosite> updateMicrositeSection(
    int schoolId,
    String section,
    Map<String, dynamic> payload,
  ) async {
    final ctx = _requireContext();
    if (!ctx.role.isAdminOrPrincipal) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message:
            'Microsite CMS requires school_admin, principal, or main_admin role.',
      );
    }
    if (ctx.role != AyaRole.mainAdmin && ctx.schoolId != schoolId) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_school_access',
        message: 'Cannot edit microsite for another school.',
      );
    }

    final currentEntry = _microsites.entries.firstWhere(
      (e) => e.value.schoolId == schoolId || e.key == schoolId,
      orElse:
          () =>
              throw const ApiException(
                statusCode: 404,
                code: 'not_found',
                message: 'School microsite not found.',
              ),
    );
    final guestSchoolId = currentEntry.key;
    final current = currentEntry.value;
    final cmsSection = MicrositeCmsSection.fromWire(section);
    final rawItems = _extractItems(payload);

    GuestSchoolMicrosite updated = current;
    switch (cmsSection) {
      case MicrositeCmsSection.home:
        final newDesc =
            (payload['description'] as String?)?.trim().isNotEmpty == true
                ? (payload['description'] as String).trim()
                : current.home.description;
        final newHighlights =
            rawItems.isEmpty
                ? current.home.highlights
                : [
                  for (final it in rawItems)
                    MicrositeHighlightItem(
                      itemId: _nextId++,
                      title: (it['title'] as String?)?.trim() ?? 'Highlight',
                      description: (it['description'] as String?)?.trim() ?? '',
                      documentId: it['document_id'] as int?,
                    ),
                ];
        updated = _copyMicrosite(
          current,
          home: MicrositeHomeTab(
            title: current.home.title,
            abb: current.home.abb,
            description: newDesc,
            city: current.home.city,
            board: current.home.board,
            feeBand: current.home.feeBand,
            isPrime: current.home.isPrime,
            highlights: newHighlights,
          ),
        );
      case MicrositeCmsSection.founders:
        updated = _copyMicrosite(
          current,
          founders: [
            for (final it in rawItems)
              MicrositeLeaderEntry(
                id: _nextId++,
                name: (it['name'] as String?)?.trim() ?? 'Founder',
                title: (it['title'] as String?)?.trim() ?? 'Trustee',
                description: (it['description'] as String?)?.trim() ?? '',
                message:
                    (it['founder_message'] as String? ??
                            it['message'] as String?)
                        ?.trim() ??
                    '',
                documentId: it['document_id'] as int?,
              ),
          ],
        );
      case MicrositeCmsSection.principal:
        updated = _copyMicrosite(
          current,
          principals: [
            for (final it in rawItems)
              MicrositeLeaderEntry(
                id: _nextId++,
                name: (it['name'] as String?)?.trim() ?? 'Principal',
                title: (it['title'] as String?)?.trim() ?? 'Principal',
                description: (it['description'] as String?)?.trim() ?? '',
                message:
                    (it['principal_message'] as String? ??
                            it['message'] as String?)
                        ?.trim() ??
                    '',
                documentId: it['document_id'] as int?,
              ),
          ],
        );
      case MicrositeCmsSection.teachers:
        updated = _copyMicrosite(
          current,
          teachers: [
            for (final it in rawItems)
              MicrositePersonEntry(
                id: _nextId++,
                name: (it['name'] as String?)?.trim() ?? 'Educator',
                title: (it['title'] as String?)?.trim() ?? 'Faculty',
                description: (it['description'] as String?)?.trim() ?? '',
                documentId: it['document_id'] as int?,
              ),
          ],
        );
      case MicrositeCmsSection.staff:
        updated = _copyMicrosite(
          current,
          staff: [
            for (final it in rawItems)
              MicrositePersonEntry(
                id: _nextId++,
                name: (it['name'] as String?)?.trim() ?? 'Staff',
                title: (it['title'] as String?)?.trim() ?? 'Coordinator',
                description: (it['description'] as String?)?.trim() ?? '',
                documentId: it['document_id'] as int?,
              ),
          ],
        );
      case MicrositeCmsSection.alumni:
        updated = _copyMicrosite(
          current,
          alumni: [
            for (final it in rawItems)
              MicrositeAlumniEntry(
                alumniId: _nextId++,
                name: (it['name'] as String?)?.trim() ?? 'Alumnus',
                occupation: (it['occupation'] as String?)?.trim() ?? '',
                batch:
                    it['batch'] is int
                        ? it['batch'] as int
                        : int.tryParse('${it['batch'] ?? ''}'),
                description: (it['description'] as String?)?.trim() ?? '',
                documentId: it['document_id'] as int?,
              ),
          ],
        );
      case MicrositeCmsSection.coursesFees:
        final board =
            (payload['board'] as String?)?.trim().isNotEmpty == true
                ? (payload['board'] as String).trim()
                : current.coursesAndFees.board;
        final feeBand =
            (payload['fee_band'] as String?)?.trim().isNotEmpty == true
                ? (payload['fee_band'] as String).trim()
                : current.coursesAndFees.feeBand;
        updated = _copyMicrosite(
          current,
          home: MicrositeHomeTab(
            title: current.home.title,
            abb: current.home.abb,
            description: current.home.description,
            city: current.home.city,
            board: board,
            feeBand: feeBand,
            isPrime: current.home.isPrime,
            highlights: current.home.highlights,
          ),
          coursesAndFees: MicrositeCoursesFeesTab(
            board: board,
            feeBand: feeBand,
            publicFeePlans: current.coursesAndFees.publicFeePlans,
            cmsDetails: Map<String, dynamic>.of(payload),
          ),
        );
      case MicrositeCmsSection.results:
        final added = [
          for (final it in rawItems)
            MicrositeResultEntry(
              resultId: _nextId++,
              title: (it['title'] as String?)?.trim() ?? 'Annual Board Results',
              dateConducted: _clock().toUtc().toIso8601String(),
              overallAverage:
                  (it['overall_percentage_average'] as num?)?.toInt() ?? 90,
              overallFirst:
                  (it['overall_percentage_first'] as num?)?.toInt() ?? 98,
              overallSecond:
                  (it['overall_percentage_second'] as num?)?.toInt() ?? 96,
              overallThird:
                  (it['overall_percentage_third'] as num?)?.toInt() ?? 95,
            ),
        ];
        updated = _copyMicrosite(
          current,
          results: [...added, ...current.results],
        );
      case MicrositeCmsSection.gallery:
        updated = _copyMicrosite(
          current,
          gallery: [
            for (final it in rawItems)
              MicrositeGalleryItem(
                galleryId: _nextId++,
                title: (it['title'] as String?)?.trim() ?? 'Campus Gallery',
                description: (it['description'] as String?)?.trim() ?? '',
                documentId: it['document_id'] as int?,
              ),
          ],
        );
      case MicrositeCmsSection.contactLocation:
        final address =
            (payload['address'] as String?)?.trim().isNotEmpty == true
                ? (payload['address'] as String).trim()
                : current.contact.address;
        final city =
            (payload['city'] as String?)?.trim().isNotEmpty == true
                ? (payload['city'] as String).trim()
                : current.contact.city;
        final lat =
            (payload['lat'] as num?)?.toDouble() ?? current.locationMap.lat;
        final lng =
            (payload['lng'] as num?)?.toDouble() ?? current.locationMap.lng;
        updated = _copyMicrosite(
          current,
          locationMap: MicrositeLocationMapTab(
            lat: lat,
            lng: lng,
            address: address,
            city: city,
          ),
          contact: MicrositeContactTab(
            address: address,
            city: city,
            phone:
                (payload['phone'] as String?)?.trim().isNotEmpty == true
                    ? (payload['phone'] as String).trim()
                    : current.contact.phone,
            email:
                (payload['email'] as String?)?.trim().isNotEmpty == true
                    ? (payload['email'] as String).trim()
                    : current.contact.email,
            website:
                (payload['website'] as String?)?.trim().isNotEmpty == true
                    ? (payload['website'] as String).trim()
                    : current.contact.website,
            officeHours:
                (payload['office_hours'] as String?)?.trim().isNotEmpty == true
                    ? (payload['office_hours'] as String).trim()
                    : current.contact.officeHours,
            contacts: current.contact.contacts,
          ),
        );
    }

    _microsites[guestSchoolId] = updated;
    return updated;
  }

  @override
  Future<List<GoogleSchoolLead>> listGoogleSchoolLeads({
    String? city,
    GoogleSchoolLeadStatus? leadStatus,
    String? query,
  }) async {
    _requireMainAdmin();
    return _googleLeads.where((lead) {
      if (city != null &&
          city.trim().isNotEmpty &&
          lead.city.toLowerCase() != city.trim().toLowerCase()) {
        return false;
      }
      if (leadStatus != null && lead.leadStatus != leadStatus) {
        return false;
      }
      if (query != null && query.trim().isNotEmpty) {
        final q = query.trim().toLowerCase();
        final hay =
            '${lead.schoolName} ${lead.city} ${lead.address ?? ''}'
                .toLowerCase();
        if (!hay.contains(q)) return false;
      }
      return true;
    }).toList();
  }

  @override
  Future<GoogleSchoolLead> createGoogleSchoolLead({
    required String schoolName,
    required String city,
    String? address,
    double? lat,
    double? lng,
    String? phone,
    String? website,
    GoogleSchoolLeadStatus leadStatus = GoogleSchoolLeadStatus.discovered,
    String? notes,
  }) async {
    _requireMainAdmin();
    final created = GoogleSchoolLead(
      leadId: _nextId++,
      schoolName: schoolName.trim(),
      city: city.trim(),
      address: address?.trim(),
      lat: lat,
      lng: lng,
      phone: phone?.trim(),
      website: website?.trim(),
      leadStatus: leadStatus,
      notes: notes?.trim(),
      createdAt: _clock().toUtc().toIso8601String(),
    );
    _googleLeads.insert(0, created);
    return created;
  }

  @override
  Future<GoogleSchoolLead> updateGoogleSchoolLead(
    int leadId, {
    String? schoolName,
    String? city,
    String? address,
    double? lat,
    double? lng,
    String? phone,
    String? website,
    GoogleSchoolLeadStatus? leadStatus,
    String? notes,
    int? convertedGuestSchoolId,
  }) async {
    _requireMainAdmin();
    final idx = _googleLeads.indexWhere((l) => l.leadId == leadId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Google school lead not found.',
      );
    }
    final existing = _googleLeads[idx];
    final updated = GoogleSchoolLead(
      leadId: existing.leadId,
      schoolName: schoolName?.trim() ?? existing.schoolName,
      city: city?.trim() ?? existing.city,
      address: address?.trim() ?? existing.address,
      lat: lat ?? existing.lat,
      lng: lng ?? existing.lng,
      phone: phone?.trim() ?? existing.phone,
      website: website?.trim() ?? existing.website,
      leadStatus: leadStatus ?? existing.leadStatus,
      notes: notes?.trim() ?? existing.notes,
      convertedGuestSchoolId:
          convertedGuestSchoolId ?? existing.convertedGuestSchoolId,
      createdAt: existing.createdAt,
      updatedAt: _clock().toUtc().toIso8601String(),
    );
    _googleLeads[idx] = updated;
    return updated;
  }

  // ---------------------------------------------------------------------------
  // S4.5 — $0 Map Discovery, Bus Fleet CRUD & Guardian-Opt-In `Locate My Child`
  // ---------------------------------------------------------------------------

  @override
  Future<PublicSchoolsMapBundle> getPublicSchoolsMap({
    String? city,
    String? query,
  }) async {
    final pins = <PublicSchoolMapPin>[];
    for (final ms in _microsites.values) {
      if (!ms.locationMap.hasCoordinates) continue;
      final pinCity = ms.locationMap.city ?? ms.home.city ?? '';
      if (city != null &&
          city.trim().isNotEmpty &&
          pinCity.toLowerCase() != city.trim().toLowerCase()) {
        continue;
      }
      if (query != null && query.trim().isNotEmpty) {
        final q = query.trim().toLowerCase();
        final hay =
            '${ms.home.title} ${ms.home.abb} $pinCity ${ms.home.board ?? ''}'
                .toLowerCase();
        if (!hay.contains(q)) continue;
      }
      pins.add(
        PublicSchoolMapPin(
          guestSchoolId: ms.guestSchoolId,
          schoolId: ms.schoolId,
          title: ms.home.title,
          abb: ms.home.abb,
          city: pinCity,
          address: ms.locationMap.address,
          lat: ms.locationMap.lat!,
          lng: ms.locationMap.lng!,
          board: ms.home.board,
          feeBand: ms.home.feeBand,
          ratingAvg: ms.reviews.ratingAvg,
          reviewCount: ms.reviews.reviewCount,
          isPrime: ms.home.isPrime,
        ),
      );
    }
    return PublicSchoolsMapBundle(pins: pins);
  }

  @override
  Future<List<SchoolBusDetail>> listBuses() async {
    final ctx = _requireContext();
    final schoolId = ctx.schoolId ?? 1;
    return [
      for (final b in _buses)
        if (b.schoolId == schoolId) _hydrateBusConsentFlags(b),
    ];
  }

  @override
  Future<SchoolBusDetail> getBus(int busId) async {
    final ctx = _requireContext();
    final schoolId = ctx.schoolId ?? 1;
    final found = _buses.firstWhere(
      (b) => b.busId == busId && b.schoolId == schoolId,
      orElse:
          () =>
              throw const ApiException(
                statusCode: 404,
                code: 'not_found',
                message: 'School bus not found.',
              ),
    );
    return _hydrateBusConsentFlags(found);
  }

  @override
  Future<SchoolBusDetail> createBus({
    required String busName,
    String? busAbb,
    String? registrationNumber,
    String? routeTitle,
    int capacity = 40,
    String? manufactureName,
    String? modelName,
    double? lat,
    double? lng,
  }) async {
    final ctx = _requireTransitAdmin();
    final schoolId = ctx.schoolId ?? 1;
    final bus = SchoolBusDetail(
      busId: _nextId++,
      schoolId: schoolId,
      busName: busName.trim(),
      busAbb:
          (busAbb != null && busAbb.trim().isNotEmpty)
              ? busAbb.trim().toUpperCase()
              : 'BUS',
      registrationNumber: registrationNumber?.trim().toUpperCase(),
      routeTitle: routeTitle?.trim(),
      capacity: capacity,
      manufactureName: manufactureName ?? 'Tata',
      modelName: modelName ?? 'Starbus Skool',
      lat: lat ?? 18.5204,
      lng: lng ?? 73.8567,
      routeStatus: 'idle',
    );
    _buses.add(bus);
    return bus;
  }

  @override
  Future<SchoolBusDetail> updateBus(
    int busId, {
    String? busName,
    String? registrationNumber,
    String? routeTitle,
    int? capacity,
    bool? isOperational,
  }) async {
    _requireTransitAdmin();
    final idx = _buses.indexWhere((b) => b.busId == busId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'School bus not found.',
      );
    }
    final old = _buses[idx];
    final next = _copyBus(
      old,
      busName: busName?.trim() ?? old.busName,
      registrationNumber:
          registrationNumber?.trim().toUpperCase() ?? old.registrationNumber,
      routeTitle: routeTitle?.trim() ?? old.routeTitle,
      capacity: capacity ?? old.capacity,
      isOperational: isOperational ?? old.isOperational,
    );
    _buses[idx] = next;
    return _hydrateBusConsentFlags(next);
  }

  @override
  Future<void> deleteBus(int busId) async {
    _requireTransitAdmin();
    _buses.removeWhere((b) => b.busId == busId);
  }

  @override
  Future<BusDriverRecord> addBusDriver(
    int busId, {
    int? staffId,
    required String driverName,
    String? driverPhone,
    String? licenseNumber,
    int? licenseDocumentId,
  }) async {
    _requireTransitAdmin();
    final idx = _buses.indexWhere((b) => b.busId == busId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'School bus not found.',
      );
    }
    final driver = BusDriverRecord(
      driverId: _nextId++,
      busId: busId,
      staffId: staffId,
      driverName: driverName.trim(),
      driverPhone: driverPhone?.trim(),
      licenseNumber: licenseNumber?.trim(),
      licenseDocumentId: licenseDocumentId,
    );
    final old = _buses[idx];
    _buses[idx] = _copyBus(old, drivers: [...old.drivers, driver]);
    return driver;
  }

  @override
  Future<void> removeBusDriver(int busId, int driverId) async {
    _requireTransitAdmin();
    final idx = _buses.indexWhere((b) => b.busId == busId);
    if (idx < 0) return;
    final old = _buses[idx];
    _buses[idx] = _copyBus(
      old,
      drivers: old.drivers.where((d) => d.driverId != driverId).toList(),
    );
  }

  @override
  Future<BusStopRecord> addBusStop(
    int busId, {
    required String stopName,
    int stopOrder = 1,
    required double lat,
    required double lng,
    String? pickupTime,
    String? dropTime,
  }) async {
    _requireTransitAdmin();
    final idx = _buses.indexWhere((b) => b.busId == busId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'School bus not found.',
      );
    }
    final stop = BusStopRecord(
      stopId: _nextId++,
      busId: busId,
      stopOrder: stopOrder,
      stopName: stopName.trim(),
      lat: lat,
      lng: lng,
      pickupTime: pickupTime?.trim(),
      dropTime: dropTime?.trim(),
    );
    final old = _buses[idx];
    final nextStops = [...old.stops, stop]
      ..sort((a, b) => a.stopOrder.compareTo(b.stopOrder));
    _buses[idx] = _copyBus(old, stops: nextStops);
    return stop;
  }

  @override
  Future<void> removeBusStop(int busId, int stopId) async {
    _requireTransitAdmin();
    final idx = _buses.indexWhere((b) => b.busId == busId);
    if (idx < 0) return;
    final old = _buses[idx];
    _buses[idx] = _copyBus(
      old,
      stops: old.stops.where((s) => s.stopId != stopId).toList(),
    );
  }

  @override
  Future<BusStudentAssignment> assignStudentToBus(
    int busId, {
    required int studentId,
    int? stopId,
  }) async {
    _requireTransitAdmin();
    final idx = _buses.indexWhere((b) => b.busId == busId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'School bus not found.',
      );
    }
    final assignment = BusStudentAssignment(
      assignmentId: _nextId++,
      studentId: studentId,
      studentName: _studentName(studentId),
      stopId: stopId,
      locationTrackingOptIn: _consents[studentId]?.optIn ?? false,
    );
    final old = _buses[idx];
    final filtered =
        old.students.where((s) => s.studentId != studentId).toList()
          ..add(assignment);
    _buses[idx] = _copyBus(
      old,
      students: filtered,
      assignedStudentCount: filtered.length,
    );
    return assignment;
  }

  @override
  Future<void> removeStudentFromBus(int busId, int studentId) async {
    _requireTransitAdmin();
    final idx = _buses.indexWhere((b) => b.busId == busId);
    if (idx < 0) return;
    final old = _buses[idx];
    final nextStudents =
        old.students.where((s) => s.studentId != studentId).toList();
    _buses[idx] = _copyBus(
      old,
      students: nextStudents,
      assignedStudentCount: nextStudents.length,
    );
  }

  @override
  Future<StudentLocationConsent> getStudentLocationConsent(
    int studentId,
  ) async {
    final ctx = _requireContext();
    _assertLocateOrConsentReadAccess(ctx, studentId);
    return _consents[studentId] ??
        StudentLocationConsent(
          studentId: studentId,
          schoolId: ctx.schoolId ?? 1,
          optIn: false,
        );
  }

  @override
  Future<StudentLocationConsent> setStudentLocationConsent(
    int studentId, {
    required bool optIn,
  }) async {
    final session = _authApi.currentSession;
    final ctx = _requireContext();
    if (ctx.role == AyaRole.guardian) {
      _assertGuardianLinkedToStudent(session!, studentId);
    } else if (ctx.role == AyaRole.schoolAdmin ||
        ctx.role == AyaRole.mainAdmin) {
      if (optIn) {
        throw const ApiException(
          statusCode: 403,
          code: 'forbidden_role',
          message:
              'Only a verified linked guardian may opt in to student location tracking.',
        );
      }
    } else {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message:
            'Only a verified linked guardian may enable or modify student location tracking consent.',
      );
    }

    _purgeExpiredPings();
    if (!optIn) {
      // Disabling consent immediately wipes all stored GPS pings for this child!
      _locationLogs.removeWhere((p) => p.record.studentId == studentId);
    } else {
      // Seed an immediate fresh transit ping on opt-in so live map displays current bus/child pin!
      final hasRecent = _locationLogs.any(
        (p) => p.record.studentId == studentId,
      );
      if (!hasRecent) {
        final now = _clock().toUtc();
        _locationLogs.add(
          _TimedPing(
            createdAt: now,
            record: LocationPingRecord(
              locationLogId: _nextId++,
              targetType: 'student',
              studentId: studentId,
              lat: 18.5158,
              lng: 73.8298,
              speedKmh: 26.0,
              heading: 88.0,
              routeStatus: 'on_route',
              recordedAt: now.toIso8601String(),
            ),
          ),
        );
      }
    }

    final updated = StudentLocationConsent(
      studentId: studentId,
      schoolId: ctx.schoolId ?? 1,
      optIn: optIn,
      consentedByPrimeId: ctx.primeId,
      updatedAt: _clock().toUtc().toIso8601String(),
    );
    _consents[studentId] = updated;
    return updated;
  }

  @override
  Future<LocationPingRecord> pingBusLocation(
    int busId, {
    required double lat,
    required double lng,
    double? speedKmh,
    double? heading,
    String? routeStatus,
  }) async {
    _requireTransitAdmin();
    _purgeExpiredPings();
    final idx = _buses.indexWhere((b) => b.busId == busId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'School bus not found.',
      );
    }
    final now = _clock().toUtc();
    final ping = LocationPingRecord(
      locationLogId: _nextId++,
      targetType: 'bus',
      busId: busId,
      lat: lat,
      lng: lng,
      speedKmh: speedKmh,
      heading: heading,
      routeStatus: routeStatus ?? 'on_route',
      recordedAt: now.toIso8601String(),
    );
    _locationLogs.add(_TimedPing(record: ping, createdAt: now));
    final old = _buses[idx];
    _buses[idx] = _copyBus(
      old,
      lat: lat,
      lng: lng,
      speedKmh: speedKmh,
      heading: heading,
      routeStatus: routeStatus ?? 'on_route',
      lastPingAt: now.toIso8601String(),
    );
    return ping;
  }

  @override
  Future<LocationPingRecord> pingStudentLocation(
    int studentId, {
    required double lat,
    required double lng,
    double? speedKmh,
    double? heading,
    String? routeStatus,
  }) async {
    final ctx = _requireContext();
    final isAuthorized =
        ctx.role.isAdminOrPrincipal ||
        (ctx.role == AyaRole.staff &&
            ctx.staffDepartment == AyaStaffDepartment.transportCompliance);
    if (!isAuthorized) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message:
            'Location pings are restricted to authorized transit staff or administrators.',
      );
    }
    _assertLocateOrConsentReadAccess(ctx, studentId);
    _purgeExpiredPings();

    final consent = _consents[studentId];
    if (consent == null || !consent.optIn) {
      throw const ApiException(
        statusCode: 403,
        code: 'location_tracking_not_opted_in',
        message:
            'Student location tracking is disabled unless opted in by a verified linked guardian.',
      );
    }

    final now = _clock().toUtc();
    final ping = LocationPingRecord(
      locationLogId: _nextId++,
      targetType: 'student',
      studentId: studentId,
      lat: lat,
      lng: lng,
      speedKmh: speedKmh,
      heading: heading,
      routeStatus: routeStatus ?? 'in_transit',
      recordedAt: now.toIso8601String(),
    );
    _locationLogs.add(_TimedPing(record: ping, createdAt: now));
    return ping;
  }

  @override
  Future<LocateStudentBundle> locateStudent(int studentId) async {
    final session = _authApi.currentSession;
    final ctx = _requireContext();
    final purged = _purgeExpiredPings();

    if (ctx.role == AyaRole.guardian) {
      _assertGuardianLinkedToStudent(session!, studentId);
    } else if (!_isLocateAuthorizedStaffOrAdmin(ctx)) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message:
            'Locate My Child is restricted to the linked guardian, principal, school_admin, or transport officer (staff_type_d).',
      );
    }

    final consent = _consents[studentId];
    if (consent == null || !consent.optIn) {
      throw const ApiException(
        statusCode: 403,
        code: 'location_tracking_not_opted_in',
        message:
            'Guardian location tracking opt-in is currently disabled for this student.',
      );
    }

    final studentPings =
        _locationLogs.where((p) => p.record.studentId == studentId).toList()
          ..sort((a, b) => b.createdAt.compareTo(a.createdAt));

    SchoolBusDetail? assignedBus;
    for (final bus in _buses) {
      final match =
          bus.students.where((s) => s.studentId == studentId).firstOrNull;
      if (match != null) {
        assignedBus = _copyBus(
          _hydrateBusConsentFlags(bus),
          assignedStopId: match.stopId,
        );
        break;
      }
    }

    return LocateStudentBundle(
      studentId: studentId,
      studentName: _studentName(studentId),
      schoolId: ctx.schoolId ?? 1,
      optIn: true,
      retentionHours: 24,
      purgedExpiredPings: purged,
      recentPingsCount: studentPings.length,
      studentLocation: studentPings.firstOrNull?.record,
      assignedBus: assignedBus,
    );
  }

  // ---------------------------------------------------------------------------
  // S4.6 — Detailed Medical Profiles, Multi-Tier Approvals, Support & Diagnostics
  // ---------------------------------------------------------------------------

  @override
  Future<DetailedMedicalProfilesBundle> listMedicalProfiles({
    int? studentId,
    int? employeeId,
  }) async {
    final ctx = _requireContext();
    final isMedicalStaff =
        ctx.role == AyaRole.staff &&
        (ctx.staffDepartment == AyaStaffDepartment.registrar ||
            ctx.staffDepartment == AyaStaffDepartment.hrConfidential);
    final isAllowed =
        isMedicalStaff ||
        ctx.role == AyaRole.student ||
        ctx.role == AyaRole.guardian ||
        ctx.role == AyaRole.teacher ||
        ctx.role == AyaRole.principal ||
        ctx.role == AyaRole.schoolAdmin;
    if (!isAllowed || ctx.subRole == 'junior_kids') {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message:
            'Medical emergency records are restricted to authorized medical, academic, and family roles.',
      );
    }
    final schoolId = ctx.schoolId ?? 1;

    var studentList = _studentMedical.values.toList();
    if (ctx.role == AyaRole.student) {
      final ownId = ctx.studentId ?? 1001;
      studentList = studentList.where((s) => s.targetId == ownId).toList();
    } else if (ctx.role == AyaRole.guardian) {
      final target = studentId ?? ctx.studentId ?? 1001;
      studentList = studentList.where((s) => s.targetId == target).toList();
    } else if (studentId != null) {
      studentList = studentList.where((s) => s.targetId == studentId).toList();
    }

    final includeEmployees =
        isMedicalStaff ||
        ctx.role == AyaRole.teacher ||
        ctx.role == AyaRole.principal ||
        ctx.role == AyaRole.schoolAdmin;
    var empList =
        includeEmployees
            ? _employeeMedical.values.toList()
            : const <DetailedMedicalProfile>[];
    if (employeeId != null) {
      empList = empList.where((e) => e.targetId == employeeId).toList();
    }

    return DetailedMedicalProfilesBundle(
      schoolId: schoolId,
      studentRecords: studentList,
      employeeRecords: empList,
    );
  }

  @override
  Future<DetailedMedicalProfile> getMedicalProfile(
    String profileType,
    int targetId,
  ) async {
    final session = _authApi.currentSession;
    final ctx = _requireContext();
    final normType = profileType.trim().toLowerCase();
    if (normType != 'student' && normType != 'employee') {
      throw const ApiException(
        statusCode: 400,
        code: 'validation_error',
        message: 'profileType must be student or employee.',
      );
    }
    final isEmp = normType == 'employee';
    final isHrOrAdmin =
        ctx.role == AyaRole.principal ||
        ctx.role == AyaRole.schoolAdmin ||
        (ctx.role == AyaRole.staff &&
            ctx.staffDepartment == AyaStaffDepartment.hrConfidential);
    final isMedicalStaff =
        ctx.role == AyaRole.staff &&
        (ctx.staffDepartment == AyaStaffDepartment.registrar ||
            ctx.staffDepartment == AyaStaffDepartment.hrConfidential);
    final allowed =
        isEmp
            ? isHrOrAdmin
            : (isMedicalStaff ||
                ctx.role == AyaRole.student ||
                ctx.role == AyaRole.guardian ||
                ctx.role == AyaRole.teacher ||
                ctx.role == AyaRole.principal ||
                ctx.role == AyaRole.schoolAdmin);
    if (!allowed || ctx.subRole == 'junior_kids') {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Medical emergency profile access denied.',
      );
    }
    if (!isEmp && ctx.role == AyaRole.guardian) {
      _assertGuardianLinkedToStudent(session!, targetId);
    }
    if (!isEmp &&
        ctx.role == AyaRole.student &&
        ctx.studentId != null &&
        ctx.studentId != targetId) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_child_link',
        message: 'Students may only view their own medical profile.',
      );
    }
    final map = isEmp ? _employeeMedical : _studentMedical;
    final found = map[targetId];
    if (found == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Medical emergency profile not found.',
      );
    }
    return found;
  }

  @override
  Future<DetailedMedicalProfile> upsertMedicalProfile({
    required String profileType,
    required int targetId,
    String? bloodGroup,
    String? allergies,
    String? specialNeeds,
    String? chronicConditions,
    String? medications,
    String? emergencyInstructions,
    String? primaryContactName,
    String? primaryContactPhone,
    String? secondaryContactName,
    String? secondaryContactPhone,
    String? familyDoctorName,
    String? familyDoctorPhoneNumber,
    int? actionPlanDocumentId,
  }) async {
    final session = _authApi.currentSession;
    final ctx = _requireContext();
    final normType = profileType.trim().toLowerCase();
    if (normType != 'student' && normType != 'employee') {
      throw const ApiException(
        statusCode: 400,
        code: 'validation_error',
        message: 'profileType must be student or employee.',
      );
    }
    final isEmp = normType == 'employee';
    final isHrOrAdmin =
        ctx.role == AyaRole.principal ||
        ctx.role == AyaRole.schoolAdmin ||
        (ctx.role == AyaRole.staff &&
            ctx.staffDepartment == AyaStaffDepartment.hrConfidential);
    final isMedicalStaff =
        ctx.role == AyaRole.staff &&
        (ctx.staffDepartment == AyaStaffDepartment.registrar ||
            ctx.staffDepartment == AyaStaffDepartment.hrConfidential);
    final allowed =
        isEmp
            ? isHrOrAdmin
            : (isHrOrAdmin || isMedicalStaff || ctx.role == AyaRole.guardian);
    if (!allowed || ctx.subRole == 'junior_kids') {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Updating medical emergency profiles is not permitted.',
      );
    }
    if (!isEmp && ctx.role == AyaRole.guardian) {
      _assertGuardianLinkedToStudent(session!, targetId);
    }
    final map = isEmp ? _employeeMedical : _studentMedical;
    final existing = map[targetId];
    final updated = DetailedMedicalProfile(
      profileType: isEmp ? 'employee' : 'student',
      recordId: existing?.recordId ?? _nextId++,
      targetId: targetId,
      fullName:
          existing?.fullName ??
          (isEmp ? 'Employee #$targetId' : _studentName(targetId)),
      bloodGroup: bloodGroup ?? existing?.bloodGroup,
      allergies: allergies ?? existing?.allergies,
      specialNeeds: specialNeeds ?? existing?.specialNeeds,
      chronicConditions: chronicConditions ?? existing?.chronicConditions,
      medications: medications ?? existing?.medications,
      emergencyInstructions:
          emergencyInstructions ?? existing?.emergencyInstructions,
      primaryContactName: primaryContactName ?? existing?.primaryContactName,
      primaryContactPhone: primaryContactPhone ?? existing?.primaryContactPhone,
      secondaryContactName:
          secondaryContactName ?? existing?.secondaryContactName,
      secondaryContactPhone:
          secondaryContactPhone ?? existing?.secondaryContactPhone,
      familyDoctorName: familyDoctorName ?? existing?.familyDoctorName,
      familyDoctorPhoneNumber:
          familyDoctorPhoneNumber ?? existing?.familyDoctorPhoneNumber,
      actionPlanDocumentId:
          actionPlanDocumentId ?? existing?.actionPlanDocumentId,
    );
    map[targetId] = updated;
    return updated;
  }

  @override
  Future<MultiTierApprovalsBundle> listMultiTierApprovals({
    MultiTierApprovalTier tier = MultiTierApprovalTier.all,
    String? status,
  }) async {
    final ctx = _requireContext();
    final counts = <String, int>{
      'principal': 0,
      'class_teacher': 0,
      'hr': 0,
      'leave': 0,
      'supervisor': 0,
      'registration': 0,
      'total_pending': 0,
    };
    for (final item in _approvals) {
      if (item.isPending) {
        counts[item.tier.wireValue] = (counts[item.tier.wireValue] ?? 0) + 1;
        counts['total_pending'] = (counts['total_pending'] ?? 0) + 1;
      }
    }
    final filtered =
        _approvals.where((item) {
          if (tier != MultiTierApprovalTier.all && item.tier != tier) {
            return false;
          }
          if (status != null &&
              status.trim().isNotEmpty &&
              item.status != status.trim().toLowerCase()) {
            return false;
          }
          return true;
        }).toList();
    return MultiTierApprovalsBundle(
      schoolId: ctx.schoolId ?? 1,
      tier: tier,
      countsByTier: counts,
      items: filtered,
    );
  }

  @override
  Future<MultiTierApprovalItem> createMultiTierApproval({
    required MultiTierApprovalTier tier,
    required String title,
    required String description,
    int? classTeacherId,
    int? supervisorEmployeeId,
  }) async {
    final session = _authApi.currentSession;
    final ctx = _requireContext();
    final created = MultiTierApprovalItem(
      tier:
          tier == MultiTierApprovalTier.all
              ? MultiTierApprovalTier.principal
              : tier,
      itemId: _nextId++,
      schoolId: ctx.schoolId ?? 1,
      title: title.trim(),
      description: description.trim(),
      status: 'pending',
      requesterPrimeId: ctx.primeId,
      requesterName: session?.user.name ?? 'Campus Member',
      requesterRole: ctx.role.wireValue,
      createdAt: _clock().toUtc().toIso8601String(),
    );
    _approvals.insert(0, created);
    return created;
  }

  @override
  Future<MultiTierApprovalItem> decideMultiTierApproval(
    String tier,
    int itemId, {
    required bool approved,
    String? note,
    String? replyTitle,
    String? leaveKind,
  }) async {
    final ctx = _requireContext();
    if (!ctx.role.isAdminOrPrincipal &&
        ctx.role != AyaRole.teacher &&
        ctx.role != AyaRole.staff) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Not authorized to decide approval requests.',
      );
    }
    final targetTier = MultiTierApprovalTier.fromWire(tier);
    final idx = _approvals.indexWhere(
      (i) => i.itemId == itemId && i.tier == targetTier,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Approval item not found.',
      );
    }
    final existing = _approvals[idx];
    final decided = MultiTierApprovalItem(
      tier: existing.tier,
      itemId: existing.itemId,
      schoolId: existing.schoolId,
      title: existing.title,
      description: existing.description,
      status: approved ? 'approved' : 'rejected',
      requesterPrimeId: existing.requesterPrimeId,
      requesterName: existing.requesterName,
      requesterRole: existing.requesterRole,
      leaveKind: existing.leaveKind,
      startDate: existing.startDate,
      endDate: existing.endDate,
      replyTitle: replyTitle ?? (approved ? 'Approved' : 'Rejected'),
      replyDescription: note?.trim(),
      createdAt: existing.createdAt,
    );
    _approvals[idx] = decided;
    return decided;
  }

  @override
  Future<List<SupportDeskTicket>> listSupportDeskTickets({
    int? schoolId,
  }) async {
    final ctx = _requireContext();
    final filterSchool =
        ctx.role == AyaRole.mainAdmin ? schoolId : (ctx.schoolId ?? 1);
    return [
      for (final t in _supportTickets)
        if (filterSchool == null || t.schoolId == filterSchool) t,
    ];
  }

  @override
  Future<SupportDeskTicket> createSupportDeskTicket({
    required String title,
    required String description,
    String category = 'founder_desk',
    int urgencyLevel = 2,
  }) async {
    final session = _authApi.currentSession;
    final ctx = _requireContext();
    final ticketId = _nextId++;
    final threadId = 700 + ticketId;
    final nowIso = _clock().toUtc().toIso8601String();
    final firstMsg = SupportThreadMessage(
      messageId: _nextId++,
      threadId: threadId,
      senderPrimeId: ctx.primeId,
      senderName: session?.user.name ?? 'Campus Staff',
      senderRole: ctx.role.wireValue,
      body: description.trim(),
      createdAt: nowIso,
    );
    _supportThreadActive[ticketId] = true;
    _supportMessages[ticketId] = <SupportThreadMessage>[firstMsg];

    final ticket = SupportDeskTicket(
      ticketId: ticketId,
      schoolId: ctx.schoolId ?? 1,
      category: category.trim(),
      title: title.trim(),
      description: description.trim(),
      urgencyLevel: urgencyLevel.clamp(1, 5),
      status: 'open',
      isClosed: false,
      lastMessage: description.trim(),
      totalMessageCount: 1,
      threadSummary: SupportThreadSummary(
        threadId: threadId,
        contextType: 'support_founder',
        contextId: ticketId,
        title: title.trim(),
        chatActive: true,
        messageCount: 1,
        lastMessagePreview: description.trim(),
      ),
      createdAt: nowIso,
      updatedAt: nowIso,
    );
    _supportTickets.insert(0, ticket);
    return ticket;
  }

  @override
  Future<SupportDeskTicket> updateSupportDeskTicket(
    int ticketId, {
    String? status,
    int? urgencyLevel,
    bool? isClosed,
    String? replyMessage,
  }) async {
    _requireContext();
    final idx = _supportTickets.indexWhere((t) => t.ticketId == ticketId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Support ticket not found.',
      );
    }
    if (replyMessage != null && replyMessage.trim().isNotEmpty) {
      await postSupportTicketMessage(ticketId, body: replyMessage.trim());
    }
    final old = _supportTickets[idx];
    final nextStatus = status ?? (isClosed == true ? 'closed' : old.status);
    final closed =
        isClosed ?? (nextStatus == 'closed' || nextStatus == 'resolved');
    final msgs = _supportMessages[ticketId] ?? const <SupportThreadMessage>[];
    final updated = SupportDeskTicket(
      ticketId: old.ticketId,
      schoolId: old.schoolId,
      category: old.category,
      title: old.title,
      description: old.description,
      urgencyLevel: urgencyLevel ?? old.urgencyLevel,
      status: nextStatus,
      isClosed: closed,
      lastMessage: msgs.isNotEmpty ? msgs.last.body : old.lastMessage,
      totalMessageCount: msgs.length,
      threadSummary: SupportThreadSummary(
        threadId: old.threadSummary?.threadId ?? (700 + ticketId),
        contextType: 'support_founder',
        contextId: ticketId,
        title: old.title,
        chatActive: _supportThreadActive[ticketId] ?? true,
        messageCount: msgs.length,
        lastMessagePreview: msgs.isNotEmpty ? msgs.last.body : old.lastMessage,
      ),
      createdAt: old.createdAt,
      updatedAt: _clock().toUtc().toIso8601String(),
    );
    _supportTickets[idx] = updated;
    return updated;
  }

  @override
  Future<SupportThreadMessagesBundle> listSupportTicketMessages(
    int ticketId, {
    int afterId = 0,
  }) async {
    _requireContext();
    final ticket = _supportTickets.firstWhere(
      (t) => t.ticketId == ticketId,
      orElse:
          () =>
              throw const ApiException(
                statusCode: 404,
                code: 'not_found',
                message: 'Support ticket not found.',
              ),
    );
    final all = _supportMessages[ticketId] ?? const <SupportThreadMessage>[];
    final delta = all.where((m) => m.messageId > afterId).toList();
    final latestId = all.isEmpty ? 0 : all.last.messageId;
    return SupportThreadMessagesBundle(
      thread: SupportThreadSummary(
        threadId: ticket.threadSummary?.threadId ?? (700 + ticketId),
        contextType: 'support_founder',
        contextId: ticketId,
        title: ticket.title,
        chatActive: _supportThreadActive[ticketId] ?? true,
        messageCount: all.length,
        lastMessagePreview: all.isNotEmpty ? all.last.body : ticket.lastMessage,
      ),
      messages: delta,
      latestId: latestId,
    );
  }

  @override
  Future<SupportThreadMessage> postSupportTicketMessage(
    int ticketId, {
    required String body,
    int? attachmentDocumentId,
  }) async {
    final session = _authApi.currentSession;
    final ctx = _requireContext();
    if (!(_supportThreadActive[ticketId] ?? true)) {
      throw const ApiException(
        statusCode: 403,
        code: 'thread_chat_disabled',
        message: 'Messaging is currently paused on this support thread.',
      );
    }
    final list = _supportMessages.putIfAbsent(
      ticketId,
      () => <SupportThreadMessage>[],
    );
    final msg = SupportThreadMessage(
      messageId: _nextId++,
      threadId: 700 + ticketId,
      senderPrimeId: ctx.primeId,
      senderName: session?.user.name ?? 'Campus Member',
      senderRole: ctx.role.wireValue,
      body: body.trim(),
      attachmentDocumentId: attachmentDocumentId,
      createdAt: _clock().toUtc().toIso8601String(),
    );
    list.add(msg);
    final idx = _supportTickets.indexWhere((t) => t.ticketId == ticketId);
    if (idx >= 0) {
      final old = _supportTickets[idx];
      _supportTickets[idx] = SupportDeskTicket(
        ticketId: old.ticketId,
        schoolId: old.schoolId,
        category: old.category,
        title: old.title,
        description: old.description,
        urgencyLevel: old.urgencyLevel,
        status: old.status,
        isClosed: old.isClosed,
        lastMessage: msg.body,
        totalMessageCount: list.length,
        threadSummary: SupportThreadSummary(
          threadId: 700 + ticketId,
          contextType: 'support_founder',
          contextId: ticketId,
          title: old.title,
          chatActive: _supportThreadActive[ticketId] ?? true,
          messageCount: list.length,
          lastMessagePreview: msg.body,
        ),
        createdAt: old.createdAt,
        updatedAt: msg.createdAt,
      );
    }
    return msg;
  }

  @override
  Future<SupportThreadSummary> moderateSupportTicketThread(
    int ticketId, {
    required bool chatActive,
  }) async {
    final ctx = _requireContext();
    if (!ctx.role.isAdminOrPrincipal) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Thread moderation requires principal or admin role.',
      );
    }
    _supportThreadActive[ticketId] = chatActive;
    final msgs = _supportMessages[ticketId] ?? const <SupportThreadMessage>[];
    return SupportThreadSummary(
      threadId: 700 + ticketId,
      contextType: 'support_founder',
      contextId: ticketId,
      title: 'Founder Support #$ticketId',
      chatActive: chatActive,
      messageCount: msgs.length,
      lastMessagePreview: msgs.lastOrNull?.body,
    );
  }

  @override
  Future<SystemDiagnosticsReport> getSystemDiagnostics() async {
    final ctx = _requireContext();
    if (ctx.role != AyaRole.mainAdmin) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Diagnostics dashboard requires main_admin role.',
      );
    }
    return SystemDiagnosticsReport(
      status: 'ok',
      service: 'aya-php',
      version: '1.4.0',
      environment: 'production',
      db: const DiagnosticsDbStatus(
        connected: true,
        mysqlVersion: '8.4.3-LTS',
        characterSet: 'utf8mb4',
        collation: 'utf8mb4_0900_ai_ci',
        utf8mb4Healthy: true,
        tableCount: 334,
      ),
      schemaMigrations: const [
        '001_aya_v1_reconcile.sql',
        '002_dms_v2_8_pillars.sql',
        '003_stage2_interactive_learning_exams.sql',
        '004_stage3_upi_payroll_workflows_alumni.sql',
        '005_stage4_threads_social_microsite_transit.sql',
      ],
      dmsStorage: const DiagnosticsDmsStorage(
        driver: 's3',
        maxUploadBytes: 20971520,
      ),
      routeDomains: const [
        DiagnosticsRouteDomain(
          domain: 'auth_onboarding',
          prefix: '/api/v1/auth/*',
        ),
        DiagnosticsRouteDomain(
          domain: 'campus_erp',
          prefix: '/api/v1/schools/*, /curriculum/*, /attendance*, /timetable*',
        ),
        DiagnosticsRouteDomain(domain: 'dms_v2', prefix: '/api/v1/dms/*'),
        DiagnosticsRouteDomain(
          domain: 'interactive_learning_exams',
          prefix: '/api/v1/quizzes*, /video-lectures*, /sessions*, /exams*',
        ),
        DiagnosticsRouteDomain(
          domain: 'finance_payroll_workflows',
          prefix:
              '/api/v1/fees*, /salaries*, /workflows/*, /vacancies*, /alumni/*',
        ),
        DiagnosticsRouteDomain(
          domain: 'messaging_social_microsites_transit',
          prefix:
              '/api/v1/threads*, /clubs*, /events*, /discuss*, /news*, /guest-schools*, /transit/*, /approvals*, /support-desk*',
        ),
      ],
      serverTimeUtc: _clock().toUtc().toIso8601String(),
    );
  }

  // ---------------------------------------------------------------------------
  // Internal RBAC & Copy Helpers
  // ---------------------------------------------------------------------------

  void _requireMainAdmin() {
    final ctx = _requireContext();
    if (ctx.role != AyaRole.mainAdmin) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Google Schools Lead pipeline requires main_admin role.',
      );
    }
  }

  ActiveContext _requireTransitAdmin() {
    final ctx = _requireContext();
    if (_isLocateAuthorizedStaffOrAdmin(ctx)) return ctx;
    throw const ApiException(
      statusCode: 403,
      code: 'forbidden_role',
      message:
          'School Bus Fleet management requires principal, school_admin, main_admin, or transport staff_type_d.',
    );
  }

  bool _isLocateAuthorizedStaffOrAdmin(ActiveContext ctx) {
    if (ctx.role.isAdminOrPrincipal) return true;
    return ctx.role == AyaRole.staff &&
        (ctx.subRole ?? '').toLowerCase() == 'staff_type_d';
  }

  void _assertGuardianLinkedToStudent(Session session, int studentId) {
    final linked = session.linkedChildren;
    final matchesChild =
        linked.any((c) => c.studentId == studentId) ||
        session.activeContext.studentId == studentId;
    if (!matchesChild) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_child_link',
        message: 'This student is not linked to your guardian account.',
      );
    }
  }

  void _assertLocateOrConsentReadAccess(ActiveContext ctx, int studentId) {
    final session = _authApi.currentSession!;
    if (ctx.role == AyaRole.guardian) {
      _assertGuardianLinkedToStudent(session, studentId);
      return;
    }
    if (ctx.role == AyaRole.student || ctx.role == AyaRole.juniorKids) {
      if (ctx.studentId != studentId) {
        throw const ApiException(
          statusCode: 403,
          code: 'forbidden_child_link',
          message: 'Students may only access their own location consent.',
        );
      }
      return;
    }
    if (!_isLocateAuthorizedStaffOrAdmin(ctx)) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Not authorized to access student transit location.',
      );
    }
  }

  SchoolBusDetail _hydrateBusConsentFlags(SchoolBusDetail bus) {
    return _copyBus(
      bus,
      students: [
        for (final st in bus.students)
          BusStudentAssignment(
            assignmentId: st.assignmentId,
            studentId: st.studentId,
            studentName: st.studentName,
            rollNumber: st.rollNumber,
            stopId: st.stopId,
            locationTrackingOptIn: _consents[st.studentId]?.optIn ?? false,
          ),
      ],
    );
  }

  static List<Map<String, dynamic>> _extractItems(Map<String, dynamic> body) {
    final raw = body['items'];
    if (raw is List) {
      return [
        for (final it in raw)
          if (it is Map<String, dynamic>) it,
      ];
    }
    if (body.containsKey('name') || body.containsKey('title')) {
      return [body];
    }
    return const <Map<String, dynamic>>[];
  }

  static GuestSchoolMicrosite _copyMicrosite(
    GuestSchoolMicrosite src, {
    MicrositeHomeTab? home,
    List<MicrositeLeaderEntry>? founders,
    List<MicrositeLeaderEntry>? principals,
    List<MicrositePersonEntry>? teachers,
    List<MicrositePersonEntry>? staff,
    List<MicrositeAlumniEntry>? alumni,
    MicrositeCoursesFeesTab? coursesAndFees,
    List<MicrositeResultEntry>? results,
    List<MicrositeGalleryItem>? gallery,
    MicrositeReviewsTab? reviews,
    List<MicrositeVacancyEntry>? vacancies,
    MicrositeLocationMapTab? locationMap,
    MicrositeContactTab? contact,
    MicrositeEnquireConfig? enquireConfig,
  }) => GuestSchoolMicrosite(
    guestSchoolId: src.guestSchoolId,
    schoolId: src.schoolId,
    home: home ?? src.home,
    founders: founders ?? src.founders,
    principals: principals ?? src.principals,
    teachers: teachers ?? src.teachers,
    staff: staff ?? src.staff,
    alumni: alumni ?? src.alumni,
    coursesAndFees: coursesAndFees ?? src.coursesAndFees,
    results: results ?? src.results,
    gallery: gallery ?? src.gallery,
    reviews: reviews ?? src.reviews,
    vacancies: vacancies ?? src.vacancies,
    locationMap: locationMap ?? src.locationMap,
    contact: contact ?? src.contact,
    enquireConfig: enquireConfig ?? src.enquireConfig,
  );

  static SchoolBusDetail _copyBus(
    SchoolBusDetail src, {
    String? busName,
    String? registrationNumber,
    String? routeTitle,
    int? capacity,
    bool? isOperational,
    double? lat,
    double? lng,
    double? speedKmh,
    double? heading,
    String? routeStatus,
    String? lastPingAt,
    int? assignedStopId,
    List<BusDriverRecord>? drivers,
    List<BusStopRecord>? stops,
    int? assignedStudentCount,
    List<BusStudentAssignment>? students,
  }) => SchoolBusDetail(
    busId: src.busId,
    schoolId: src.schoolId,
    busName: busName ?? src.busName,
    busAbb: src.busAbb,
    registrationNumber: registrationNumber ?? src.registrationNumber,
    routeTitle: routeTitle ?? src.routeTitle,
    capacity: capacity ?? src.capacity,
    isOperational: isOperational ?? src.isOperational,
    manufactureName: src.manufactureName,
    modelName: src.modelName,
    lat: lat ?? src.lat,
    lng: lng ?? src.lng,
    routeStatus: routeStatus ?? src.routeStatus,
    speedKmh: speedKmh ?? src.speedKmh,
    heading: heading ?? src.heading,
    lastPingAt: lastPingAt ?? src.lastPingAt,
    assignedStopId: assignedStopId ?? src.assignedStopId,
    drivers: drivers ?? src.drivers,
    stops: stops ?? src.stops,
    assignedStudentCount: assignedStudentCount ?? src.assignedStudentCount,
    students: students ?? src.students,
  );
}
