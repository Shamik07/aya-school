import 'ops_models.dart';

abstract interface class OpsApi {
  Future<DashboardOverview> getDashboard();

  Future<List<AttendanceDefaulter>> getAttendanceDefaulters({
    int? schoolClassId,
    int? studentId,
  });

  Future<EmployeeAttendanceBundle> getEmployeeAttendance({
    String? date,
    String mode = 'daily',
  });

  Future<EmployeeAttendanceRecord> recordEmployeeAttendance({
    required String date,
    required int present,
    required int absent,
    String? title,
    String mode = 'daily',
    int? hour,
    String? quickFill,
  });

  Future<CurriculumTree> getCurriculumTree();

  Future<CurriculumNode> createCurriculumItem(
    CurriculumLevel level,
    Map<String, dynamic> body,
  );

  Future<CurriculumNode> updateCurriculumItem(
    CurriculumLevel level,
    int itemId,
    Map<String, dynamic> body,
  );

  Future<void> deleteCurriculumItem(CurriculumLevel level, int itemId);

  Future<SchoolStructure> getSchoolStructure(int schoolId);

  Future<StructureClass> createSchoolClass(
    int schoolId, {
    required String className,
    String? classAbb,
    int? courseYearId,
    String? description,
  });

  Future<StructureClass> updateSchoolClass(
    int schoolId,
    int classId, {
    String? className,
    String? classAbb,
    String? description,
  });

  Future<void> deleteSchoolClass(int schoolId, int classId);

  Future<StructureDivision> createSchoolDivision(
    int schoolId, {
    required int schoolClassId,
    required String divName,
    String? divAbb,
    String? description,
  });

  Future<StructureDivision> updateSchoolDivision(
    int schoolId,
    int divisionId, {
    String? divName,
    String? divAbb,
    String? description,
  });

  Future<void> deleteSchoolDivision(int schoolId, int divisionId);

  Future<List<DivisionMonitorItem>> listDivisionMonitors(
    int schoolId, {
    int? schoolDivId,
  });

  Future<DivisionMonitorItem> createDivisionMonitor(
    int schoolId, {
    required int schoolDivId,
    required int studentId,
  });

  Future<DivisionMonitorItem> updateDivisionMonitor(
    int schoolId,
    int monitorId, {
    required int studentId,
  });

  Future<void> deleteDivisionMonitor(int schoolId, int monitorId);

  Future<ClassroomLocation> createClassroom(
    int schoolId, {
    required String title,
    String floor = '1',
    String? abb,
    String? description,
    int? schoolDivId,
    bool isOccupied = false,
  });

  Future<ClassroomLocation> updateClassroom(
    int schoolId,
    int classroomId, {
    String? title,
    String? floor,
    String? abb,
    String? description,
    bool? isOccupied,
  });

  Future<void> deleteClassroom(int schoolId, int classroomId);

  Future<List<TeacherAllocationItem>> listTeacherAllocations(int schoolId);

  Future<TeacherAllocationItem> createTeacherAllocation(
    int schoolId, {
    required String allocationType,
    required int schoolDivId,
    required int teacherId,
    int? subjectId,
  });

  Future<TeacherAllocationItem> updateTeacherAllocation(
    int schoolId,
    int allocationId, {
    required String allocationType,
    required int teacherId,
    int? subjectId,
  });

  Future<void> deleteTeacherAllocation(
    int schoolId,
    int allocationId, {
    String allocationType = 'subject_teacher',
  });

  Future<List<SchoolUserDirectoryItem>> getSchoolUsers(
    int schoolId, {
    String? role,
  });

  Future<SchoolUserDirectoryItem> createSchoolUser(
    int schoolId, {
    required String name,
    required String role,
    String? subRole,
    String? email,
    String? phone,
    String? jobTitle,
    int? schoolDivId,
    int? studentId,
  });

  Future<SchoolUserDirectoryItem> updateSchoolUser(
    int schoolId,
    int primeId, {
    String? name,
    String? subRole,
    String? jobTitle,
    bool? userBlocked,
    String? userBlockedMessage,
  });

  Future<GuardianLinkResult> linkGuardianToStudent(
    int schoolId, {
    required int guardianPrimeId,
    int? guardianId,
    required int studentId,
    String subRole = 'guardian_type_a',
  });

  Future<UdiseImportResult> importUdiseRoster({
    required int schoolId,
    required String csvText,
    String filename = 'udise-roster.csv',
    bool dryRun = true,
  });

  Future<ApaarExportResult> exportApaarCsv({required int schoolId});

  Future<List<RegistrationQueueItem>> listRegistrations({
    String? stage,
    int? schoolId,
  });

  Future<RegistrationQueueItem> decideRegistration(
    int registrationId, {
    required bool approve,
    String? reviewerNotes,
    int? schoolClassId,
    int? schoolDivId,
    int? linkedStudentId,
  });

  Future<AdminSchoolsOverview> listAdminSchools();

  Future<List<GuestSchool>> listGuestSchools();

  Future<GuestSchoolResultsBundle> getGuestSchoolResults(int guestSchoolId);

  Future<List<FeeItem>> listFees();

  Future<List<StudentFeeRecord>> listStudentFees({int? studentId});

  Future<StudentFeeRecord> collectFee({
    required int feeStudentId,
    required String collectedMethod,
    required double amountPaid,
    String? details,
  });

  Future<CashflowReport> getCashflow({String? month});

  Future<List<SalaryRecord>> listSalaries();

  Future<ExamsBundle> listExams();

  Future<ExamResultsBundle> getExamResults(int examId);

  Future<List<ExamCoachGoal>> listExamCoachGoals({int? studentId});

  Future<ExamCoachGoal> upsertExamCoachGoal({
    int? studentId,
    required int subjectId,
    required int target,
    String? dateGoal,
  });

  Future<List<FeedbackItem>> listFeedback();

  Future<FeedbackItem> submitFeedback({
    required int feedbackId,
    required bool understood,
    int? studentId,
  });

  Future<List<FeedbackDoubtThread>> listFeedbackDoubts(int feedbackId);

  Future<FeedbackDoubtThread> createFeedbackDoubt(
    int feedbackId, {
    int? feedbackDoubtChatId,
    String? title,
    String? description,
    String? message,
  });

  Future<List<AssignmentItem>> listAssignments();

  Future<AssignmentItem> createAssignment({
    required int schoolDivId,
    required int subjectId,
    required String title,
    required String description,
    String? expiryDate,
    int maxGrade = 100,
    int passingGrade = 40,
  });

  Future<AssignmentSubmission> submitAssignment(
    int assignmentId, {
    required String submissionLink,
    int? studentId,
  });

  Future<List<LearningSessionItem>> listSessions();

  Future<LearningSessionItem> createSession({
    required int schoolDivId,
    required int subjectId,
    int? chapterId,
    required String title,
    required String description,
    String? sessionDate,
  });

  Future<List<LibraryItem>> listLibrary({String? type, String? query});

  Future<QuizzesBundle> listQuizzes();

  Future<QuizAttemptResult> attemptQuiz(
    int quizId, {
    required String selectedOption,
  });

  Future<ConversationsBundle> listConversations();

  Future<ConversationGame> createConversation({required String title});

  Future<List<FlashcardItem>> listFlashcards();

  Future<List<LessonPlanItem>> listLessonPlans();

  Future<List<AchievementItem>> listAchievements();

  Future<List<HolidayItem>> listHolidays();

  Future<HolidayItem> createHoliday({
    required String title,
    String description = '',
    required String fromDate,
    required String toDate,
    String holidayType = 'school',
    int? schoolClassId,
  });

  Future<List<PrincipalRequestItem>> listRequests();

  Future<PrincipalRequestItem> createRequest({
    required String title,
    required String description,
  });

  Future<PrincipalRequestItem> decideRequest(
    int requestId, {
    required bool approved,
    String? replyTitle,
    String? replyDescription,
  });

  Future<List<LeaveRequestItem>> listLeaves();

  Future<LeaveRequestItem> createLeave({
    required String title,
    required String description,
    required String startDate,
    required String endDate,
  });

  Future<List<EnquiryItem>> listEnquiries();

  Future<EnquiryItem> createEnquiry({
    required String title,
    required String description,
  });

  Future<MedicalEmergenciesBundle> listMedicalEmergencies({int? studentId});

  Future<List<SupportTicketItem>> listSupportTickets();

  Future<SupportTicketItem> createSupportTicket({
    required String title,
    required String description,
    int urgencyLevel = 2,
  });

  Future<List<UserSettingItem>> getSettings();

  Future<List<UserSettingItem>> updateSetting({
    int? settingId,
    String? typeId,
    required bool isOn,
  });

  Future<SubscriptionBundle> getSubscription();
}
