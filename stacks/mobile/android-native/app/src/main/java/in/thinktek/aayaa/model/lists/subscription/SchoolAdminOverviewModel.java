package in.thinktek.aayaa.model.lists.subscription;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class SchoolAdminOverviewModel {
    @SerializedName("1")
    private final String numberOfExamToday;
    @SerializedName("2")
    private final String numberOfLiveMainExams;

    @SerializedName("3")
    private final String numberOfPendingAttendanceDaily;
    @SerializedName("4")
    private final String numberOfPendingAttendanceLecture;
    @SerializedName("5")
    private final String numberOfPendingAttendanceDailyEmployees;
    @SerializedName("6")
    private final String numberOfPendingAttendanceHourlyEmployees;

    @SerializedName("7")
    private final String numberOfExamResultsPending;
    @SerializedName("8")
    private final String numberOfFeesOverdue;

    @SerializedName("9")
    private final String numberOfAbsenteeStudents;
    @SerializedName("a")
    private final String numberOfAbsenteeEmployees;
    @SerializedName("b")
    private final String numberOfNotificationsSentToday;
    @SerializedName("c")
    private final String numberOfSmsSentToday;
    @SerializedName("d")
    private final String numberOfArticlesPublishedToday;
    @SerializedName("e")
    private final String numberOfArticlesPublishedAllTime;

    @SerializedName("f")
    private final String numberOfTasksActive;
    @SerializedName("g")
    private final String numberOfTasksCompletedToday;
    @SerializedName("h")
    private final String numberOfTasksCompleted;

    @SerializedName("i")
    private final String numberOfPlansActive;
    @SerializedName("j")
    private final String numberOfPlansCompletedToday;
    @SerializedName("k")
    private final String numberOfPlansCompleted;

    @SerializedName("l")
    private final String numberOfEventsActive;
    @SerializedName("m")
    private final String numberOfEventsTotal;

    @SerializedName("n")
    private final String numberOfNoticesSentToday;
    @SerializedName("o")
    private final String numberOfNoticesSentTotal;

    @SerializedName("p")
    private final String numberOfActiveEnquiries;
    @SerializedName("q")
    private final String numberOfTotalEnquiries;

    @SerializedName("r")
    private final String numberOfFeesDue;
    @SerializedName("s")
    private final int notificationHandBreak;
    @SerializedName("t")
    private final int isActive;
    @SerializedName("u")
    private final String dateActivated;
    @SerializedName("v")
    private final String usingAyaSince;
    @SerializedName("w")
    private final String reasonForDeactivation;
    @SerializedName("x")
    private final int hasEmployeePerformanceReviews;
    @SerializedName("y")
    private final int trackEmployeeLocationDuringWorkingHours;
    @SerializedName("z")
    private final int employeeReviewShow;

    @SerializedName("a1")
    private final int employeeReviewShowScores;
    @SerializedName("a2")
    private final int employeeReviewInterval;
    @SerializedName("a3")
    private final int hasSchoolBusService;
    @SerializedName("a4")
    private final int autoConfirmEmployeeLocationAttendance;
    @SerializedName("a5")
    private final int autoConfirmStudentLocationAttendance;
    @SerializedName("a6")
    private final int hasPrivateServer;

    @SerializedName("a7")
    private final String handlerName;
    @SerializedName("a8")
    private final int handlerHasImage;
    @SerializedName("a9")
    private final String handlerImageLink;
    @SerializedName("b1")
    private final String handlerAbb;
    @SerializedName("b2")
    private final String handlerPhoneNumber;
    @SerializedName("b3")
    private final String handlerEmail;

    @SerializedName("b4")
    private final String workingHoursStartTime;
    @SerializedName("b5")
    private final String workingHoursEndTime;
    @SerializedName("b6")
    private final int numberOfWorkingHours;
    @SerializedName("b7")
    private final String schoolDoctorName;
    @SerializedName("b8")
    private final String schoolDoctorPhoneNumber;

    @SerializedName("b9")
    private final int hasEmployeeChatRoom;
    @SerializedName("c1")
    private final int hasExStudentChatRoom;
    @SerializedName("c2")
    private final int hasStaffChatRoom;
    @SerializedName("c3")
    private final int hasTeacherChatRoom;

    @SerializedName("c4")
    private final String numberOfActiveLeaves;
    @SerializedName("c5")
    private final String numberOfPendingLeaves;
    @SerializedName("c6")
    private final String numberOfTotalLecturesToday;
    @SerializedName("c7")
    private final String numberOfLiveLecturesToday;
    @SerializedName("c8")
    private final String numberOfPendingLecturesToday;

    @SerializedName("c9")
    private final String numberOfChatsMessagesSentToday;
    @SerializedName("d1")
    private final String numberOfDiscussionStartedToday;
    @SerializedName("d2")
    private final String numberOfQuizzesPlayedToday;
    @SerializedName("d3")
    private final String numberOfActiveRequests;
    @SerializedName("d4")
    private final String numberOfTotalRequests;

    @SerializedName("d5")
    private final String numberOfStudentsWithFeesOverdue;
    @SerializedName("d6")
    private final String numberOfStudentsWithFeesDue;
    @SerializedName("d7")
    private final String dateActivatedTag;
    @SerializedName("d8")
    private final String usingAyaSinceTag;
    @SerializedName("d9")
    private final String numberOfExamStudentResultsPending;

    public SchoolAdminOverviewModel(String numberOfExamToday, String numberOfLiveMainExams, String numberOfPendingAttendanceDaily,
                                    String numberOfPendingAttendanceLecture, String numberOfPendingAttendanceDailyEmployees,
                                    String numberOfPendingAttendanceHourlyEmployees, String numberOfExamResultsPending, String numberOfFeesOverdue,
                                    String numberOfAbsenteeStudents, String numberOfAbsenteeEmployees, String numberOfNotificationsSentToday,
                                    String numberOfSmsSentToday, String numberOfArticlesPublishedToday, String numberOfArticlesPublishedAllTime,
                                    String numberOfTasksActive, String numberOfTasksCompletedToday, String numberOfTasksCompleted,
                                    String numberOfPlansActive, String numberOfPlansCompletedToday, String numberOfPlansCompleted,
                                    String numberOfEventsActive, String numberOfEventsTotal, String numberOfNoticesSentToday,
                                    String numberOfNoticesSentTotal, String numberOfActiveEnquiries, String numberOfTotalEnquiries,
                                    String numberOfFeesDue, int notificationHandBreak, int isActive, String dateActivated,
                                    String usingAyaSince, String reasonForDeactivation, int hasEmployeePerformanceReviews,
                                    int trackEmployeeLocationDuringWorkingHours, int employeeReviewShow, int employeeReviewShowScores,
                                    int employeeReviewInterval, int hasSchoolBusService, int autoConfirmEmployeeLocationAttendance,
                                    int autoConfirmStudentLocationAttendance, int hasPrivateServer, String handlerName,
                                    int handlerHasImage, String handlerImageLink, String handlerAbb, String handlerPhoneNumber,
                                    String handlerEmail, String workingHoursStartTime, String workingHoursEndTime,
                                    int numberOfWorkingHours, String schoolDoctorName, String schoolDoctorPhoneNumber,
                                    int hasEmployeeChatRoom, int hasExStudentChatRoom, int hasStaffChatRoom,
                                    int hasTeacherChatRoom, String numberOfActiveLeaves, String numberOfPendingLeaves,
                                    String numberOfTotalLecturesToday, String numberOfLiveLecturesToday, String numberOfPendingLecturesToday,
                                    String numberOfChatsMessagesSentToday, String numberOfDiscussionStartedToday, String numberOfQuizzesPlayedToday,
                                    String numberOfActiveRequests, String numberOfTotalRequests, String numberOfStudentsWithFeesOverdue,
                                    String numberOfStudentsWithFeesDue, String dateActivatedTag, String usingAyaSinceTag,
                                    String numberOfExamStudentResultsPending) {
        this.numberOfExamToday = numberOfExamToday;
        this.numberOfLiveMainExams = numberOfLiveMainExams;
        this.numberOfPendingAttendanceDaily = numberOfPendingAttendanceDaily;
        this.numberOfPendingAttendanceLecture = numberOfPendingAttendanceLecture;
        this.numberOfPendingAttendanceDailyEmployees = numberOfPendingAttendanceDailyEmployees;
        this.numberOfPendingAttendanceHourlyEmployees = numberOfPendingAttendanceHourlyEmployees;
        this.numberOfExamResultsPending = numberOfExamResultsPending;
        this.numberOfFeesOverdue = numberOfFeesOverdue;
        this.numberOfAbsenteeStudents = numberOfAbsenteeStudents;
        this.numberOfAbsenteeEmployees = numberOfAbsenteeEmployees;
        this.numberOfNotificationsSentToday = numberOfNotificationsSentToday;
        this.numberOfSmsSentToday = numberOfSmsSentToday;
        this.numberOfArticlesPublishedToday = numberOfArticlesPublishedToday;
        this.numberOfArticlesPublishedAllTime = numberOfArticlesPublishedAllTime;
        this.numberOfTasksActive = numberOfTasksActive;
        this.numberOfTasksCompletedToday = numberOfTasksCompletedToday;
        this.numberOfTasksCompleted = numberOfTasksCompleted;
        this.numberOfPlansActive = numberOfPlansActive;
        this.numberOfPlansCompletedToday = numberOfPlansCompletedToday;
        this.numberOfPlansCompleted = numberOfPlansCompleted;
        this.numberOfEventsActive = numberOfEventsActive;
        this.numberOfEventsTotal = numberOfEventsTotal;
        this.numberOfNoticesSentToday = numberOfNoticesSentToday;
        this.numberOfNoticesSentTotal = numberOfNoticesSentTotal;
        this.numberOfActiveEnquiries = numberOfActiveEnquiries;
        this.numberOfTotalEnquiries = numberOfTotalEnquiries;
        this.numberOfFeesDue = numberOfFeesDue;
        this.notificationHandBreak = notificationHandBreak;
        this.isActive = isActive;
        this.dateActivated = dateActivated;
        this.usingAyaSince = usingAyaSince;
        this.reasonForDeactivation = reasonForDeactivation;
        this.hasEmployeePerformanceReviews = hasEmployeePerformanceReviews;
        this.trackEmployeeLocationDuringWorkingHours = trackEmployeeLocationDuringWorkingHours;
        this.employeeReviewShow = employeeReviewShow;
        this.employeeReviewShowScores = employeeReviewShowScores;
        this.employeeReviewInterval = employeeReviewInterval;
        this.hasSchoolBusService = hasSchoolBusService;
        this.autoConfirmEmployeeLocationAttendance = autoConfirmEmployeeLocationAttendance;
        this.autoConfirmStudentLocationAttendance = autoConfirmStudentLocationAttendance;
        this.hasPrivateServer = hasPrivateServer;
        this.handlerName = handlerName;
        this.handlerHasImage = handlerHasImage;
        this.handlerImageLink = handlerImageLink;
        this.handlerAbb = handlerAbb;
        this.handlerPhoneNumber = handlerPhoneNumber;
        this.handlerEmail = handlerEmail;
        this.workingHoursStartTime = workingHoursStartTime;
        this.workingHoursEndTime = workingHoursEndTime;
        this.numberOfWorkingHours = numberOfWorkingHours;
        this.schoolDoctorName = schoolDoctorName;
        this.schoolDoctorPhoneNumber = schoolDoctorPhoneNumber;
        this.hasEmployeeChatRoom = hasEmployeeChatRoom;
        this.hasExStudentChatRoom = hasExStudentChatRoom;
        this.hasStaffChatRoom = hasStaffChatRoom;
        this.hasTeacherChatRoom = hasTeacherChatRoom;
        this.numberOfActiveLeaves = numberOfActiveLeaves;
        this.numberOfPendingLeaves = numberOfPendingLeaves;
        this.numberOfTotalLecturesToday = numberOfTotalLecturesToday;
        this.numberOfLiveLecturesToday = numberOfLiveLecturesToday;
        this.numberOfPendingLecturesToday = numberOfPendingLecturesToday;
        this.numberOfChatsMessagesSentToday = numberOfChatsMessagesSentToday;
        this.numberOfDiscussionStartedToday = numberOfDiscussionStartedToday;
        this.numberOfQuizzesPlayedToday = numberOfQuizzesPlayedToday;
        this.numberOfActiveRequests = numberOfActiveRequests;
        this.numberOfTotalRequests = numberOfTotalRequests;
        this.numberOfStudentsWithFeesOverdue = numberOfStudentsWithFeesOverdue;
        this.numberOfStudentsWithFeesDue = numberOfStudentsWithFeesDue;
        this.dateActivatedTag = dateActivatedTag;
        this.usingAyaSinceTag = usingAyaSinceTag;
        this.numberOfExamStudentResultsPending = numberOfExamStudentResultsPending;
    }

    public String getNumberOfExamToday() {
        return numberOfExamToday;
    }

    public String getNumberOfLiveMainExams() {
        return numberOfLiveMainExams;
    }

    public String getNumberOfPendingAttendanceDaily() {
        return numberOfPendingAttendanceDaily;
    }

    public String getNumberOfPendingAttendanceLecture() {
        return numberOfPendingAttendanceLecture;
    }

    public String getNumberOfPendingAttendanceDailyEmployees() {
        return numberOfPendingAttendanceDailyEmployees;
    }

    public String getNumberOfPendingAttendanceHourlyEmployees() {
        return numberOfPendingAttendanceHourlyEmployees;
    }

    public String getNumberOfExamResultsPending() {
        return numberOfExamResultsPending;
    }

    public String getNumberOfFeesOverdue() {
        return numberOfFeesOverdue;
    }

    public String getNumberOfAbsenteeStudents() {
        return numberOfAbsenteeStudents;
    }

    public String getNumberOfAbsenteeEmployees() {
        return numberOfAbsenteeEmployees;
    }

    public String getNumberOfNotificationsSentToday() {
        return numberOfNotificationsSentToday;
    }

    public String getNumberOfSmsSentToday() {
        return numberOfSmsSentToday;
    }

    public String getNumberOfArticlesPublishedToday() {
        return numberOfArticlesPublishedToday;
    }

    public String getNumberOfArticlesPublishedAllTime() {
        return numberOfArticlesPublishedAllTime;
    }

    public String getNumberOfTasksActive() {
        return numberOfTasksActive;
    }

    public String getNumberOfTasksCompletedToday() {
        return numberOfTasksCompletedToday;
    }

    public String getNumberOfTasksCompleted() {
        return numberOfTasksCompleted;
    }

    public String getNumberOfPlansActive() {
        return numberOfPlansActive;
    }

    public String getNumberOfPlansCompletedToday() {
        return numberOfPlansCompletedToday;
    }

    public String getNumberOfPlansCompleted() {
        return numberOfPlansCompleted;
    }

    public String getNumberOfEventsActive() {
        return numberOfEventsActive;
    }

    public String getNumberOfEventsTotal() {
        return numberOfEventsTotal;
    }

    public String getNumberOfNoticesSentToday() {
        return numberOfNoticesSentToday;
    }

    public String getNumberOfNoticesSentTotal() {
        return numberOfNoticesSentTotal;
    }

    public String getNumberOfActiveEnquiries() {
        return numberOfActiveEnquiries;
    }

    public String getNumberOfTotalEnquiries() {
        return numberOfTotalEnquiries;
    }

    public String getNumberOfFeesDue() {
        return numberOfFeesDue;
    }

    public int getNotificationHandBreak() {
        return notificationHandBreak;
    }

    public int getIsActive() {
        return isActive;
    }

    public String getDateActivated() {
        return dateActivated;
    }

    public String getUsingAyaSince() {
        return usingAyaSince;
    }

    public String getReasonForDeactivation() {
        return reasonForDeactivation;
    }

    public int getHasEmployeePerformanceReviews() {
        return hasEmployeePerformanceReviews;
    }

    public int getTrackEmployeeLocationDuringWorkingHours() {
        return trackEmployeeLocationDuringWorkingHours;
    }

    public int getEmployeeReviewShow() {
        return employeeReviewShow;
    }

    public int getEmployeeReviewShowScores() {
        return employeeReviewShowScores;
    }

    public int getEmployeeReviewInterval() {
        return employeeReviewInterval;
    }

    public int getHasSchoolBusService() {
        return hasSchoolBusService;
    }

    public int getAutoConfirmEmployeeLocationAttendance() {
        return autoConfirmEmployeeLocationAttendance;
    }

    public int getAutoConfirmStudentLocationAttendance() {
        return autoConfirmStudentLocationAttendance;
    }

    public int getHasPrivateServer() {
        return hasPrivateServer;
    }

    public String getHandlerName() {
        return handlerName;
    }

    public int getHandlerHasImage() {
        return handlerHasImage;
    }

    public String getHandlerImageLink() {
        return handlerImageLink;
    }

    public String getHandlerAbb() {
        return handlerAbb;
    }

    public String getHandlerPhoneNumber() {
        return handlerPhoneNumber;
    }

    public String getHandlerEmail() {
        return handlerEmail;
    }

    public String getWorkingHoursStartTime() {
        return workingHoursStartTime;
    }

    public String getWorkingHoursEndTime() {
        return workingHoursEndTime;
    }

    public int getNumberOfWorkingHours() {
        return numberOfWorkingHours;
    }

    public String getSchoolDoctorName() {
        return schoolDoctorName;
    }

    public String getSchoolDoctorPhoneNumber() {
        return schoolDoctorPhoneNumber;
    }

    public int getHasEmployeeChatRoom() {
        return hasEmployeeChatRoom;
    }

    public int getHasExStudentChatRoom() {
        return hasExStudentChatRoom;
    }

    public int getHasStaffChatRoom() {
        return hasStaffChatRoom;
    }

    public int getHasTeacherChatRoom() {
        return hasTeacherChatRoom;
    }

    public String getNumberOfActiveLeaves() {
        return numberOfActiveLeaves;
    }

    public String getNumberOfPendingLeaves() {
        return numberOfPendingLeaves;
    }

    public String getNumberOfTotalLecturesToday() {
        return numberOfTotalLecturesToday;
    }

    public String getNumberOfLiveLecturesToday() {
        return numberOfLiveLecturesToday;
    }

    public String getNumberOfPendingLecturesToday() {
        return numberOfPendingLecturesToday;
    }

    public String getNumberOfChatsMessagesSentToday() {
        return numberOfChatsMessagesSentToday;
    }

    public String getNumberOfDiscussionStartedToday() {
        return numberOfDiscussionStartedToday;
    }

    public String getNumberOfQuizzesPlayedToday() {
        return numberOfQuizzesPlayedToday;
    }

    public String getNumberOfActiveRequests() {
        return numberOfActiveRequests;
    }

    public String getNumberOfTotalRequests() {
        return numberOfTotalRequests;
    }

    public String getNumberOfStudentsWithFeesOverdue() {
        return numberOfStudentsWithFeesOverdue;
    }

    public String getNumberOfStudentsWithFeesDue() {
        return numberOfStudentsWithFeesDue;
    }

    public String getDateActivatedTag() {
        return dateActivatedTag;
    }

    public String getUsingAyaSinceTag() {
        return usingAyaSinceTag;
    }

    public String getNumberOfExamStudentResultsPending() {
        return numberOfExamStudentResultsPending;
    }
}
