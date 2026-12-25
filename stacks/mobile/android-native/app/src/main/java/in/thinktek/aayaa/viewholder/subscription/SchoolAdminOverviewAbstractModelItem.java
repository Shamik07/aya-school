package in.thinktek.aayaa.viewholder.subscription;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SchoolAdminOverviewAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {


    private String id;
    private int rootLayout;
    private int adapterPosition;


    private int isActive;
    private String reasonForDeactivation;
    private int notificationHandBreak;
    private String dateActivated;
    private String usingAyaSince;
    private String dateActivatedTag;
    private String usingAyaSinceTag;


    private String numberOfExamToday;
    private String numberOfLiveMainExams;
    private String numberOfExamResultsPending;
    private String numberOfExamStudentResultsPending;


    private String numberOfTotalLecturesToday;
    private String numberOfLiveLecturesToday;
    private String numberOfPendingLecturesToday;


    private String numberOfPendingAttendanceDaily;
    private String numberOfPendingAttendanceLecture;
    private String numberOfPendingAttendanceDailyEmployees;
    private String numberOfPendingAttendanceHourlyEmployees;
    private String numberOfAbsenteeStudents;
    private String numberOfAbsenteeEmployees;


    private String numberOfFeesOverdue;
    private String numberOfFeesDue;
    private String numberOfStudentsWithFeesOverdue;
    private String numberOfStudentsWithFeesDue;


    private String numberOfNotificationsSentToday;
    private String numberOfSmsSentToday;

    private String numberOfActiveLeaves;
    private String numberOfPendingLeaves;

    private String numberOfActiveRequests;
    private String numberOfTotalRequests;

    private String numberOfNoticesSentToday;
    private String numberOfNoticesSentTotal;

    private String numberOfActiveEnquiries;
    private String numberOfTotalEnquiries;


    private String numberOfTasksActive;
    private String numberOfTasksCompletedToday;
    private String numberOfTasksCompleted;

    private String numberOfPlansActive;
    private String numberOfPlansCompletedToday;
    private String numberOfPlansCompleted;


    private String numberOfArticlesPublishedToday;
    private String numberOfArticlesPublishedAllTime;
    private String numberOfChatsMessagesSentToday;
    private String numberOfDiscussionStartedToday;
    private String numberOfQuizzesPlayedToday;
    private String numberOfEventsActive;
    private String numberOfEventsTotal;



    private int hasEmployeePerformanceReviews;
    private int trackEmployeeLocationDuringWorkingHours;
    private int employeeReviewShow;
    private int employeeReviewShowScores;
    private int employeeReviewInterval;
    private int hasSchoolBusService;
    private int autoConfirmEmployeeLocationAttendance;
    private int autoConfirmStudentLocationAttendance;
    private int hasPrivateServer;
    private int hasEmployeeChatRoom;
    private int hasExStudentChatRoom;
    private int hasStaffChatRoom;
    private int hasTeacherChatRoom;


    private String handlerName;
    private int handlerHasImage;
    private String handlerImageLink;
    private String handlerAbb;
    private String handlerPhoneNumber;
    private String handlerEmail;


    private String workingHoursStartTime;
    private String workingHoursEndTime;
    private int numberOfWorkingHours;

    private String schoolDoctorName;
    private String schoolDoctorPhoneNumber;


    SchoolAdminOverviewAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SchoolAdminOverviewAbstractModelItem) {
            SchoolAdminOverviewAbstractModelItem inItem = (SchoolAdminOverviewAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public int getIsActive() {
        return isActive;
    }

    public void setIsActive(int isActive) {
        this.isActive = isActive;
    }

    public String getReasonForDeactivation() {
        return reasonForDeactivation;
    }

    public void setReasonForDeactivation(String reasonForDeactivation) {
        this.reasonForDeactivation = reasonForDeactivation;
    }

    public int getNotificationHandBreak() {
        return notificationHandBreak;
    }

    public void setNotificationHandBreak(int notificationHandBreak) {
        this.notificationHandBreak = notificationHandBreak;
    }

    public String getDateActivated() {
        return dateActivated;
    }

    public void setDateActivated(String dateActivated) {
        this.dateActivated = dateActivated;
    }

    public String getUsingAyaSince() {
        return usingAyaSince;
    }

    public void setUsingAyaSince(String usingAyaSince) {
        this.usingAyaSince = usingAyaSince;
    }

    public String getDateActivatedTag() {
        return dateActivatedTag;
    }

    public void setDateActivatedTag(String dateActivatedTag) {
        this.dateActivatedTag = dateActivatedTag;
    }

    public String getUsingAyaSinceTag() {
        return usingAyaSinceTag;
    }

    public void setUsingAyaSinceTag(String usingAyaSinceTag) {
        this.usingAyaSinceTag = usingAyaSinceTag;
    }

    public String getNumberOfExamToday() {
        return numberOfExamToday;
    }

    public void setNumberOfExamToday(String numberOfExamToday) {
        this.numberOfExamToday = numberOfExamToday;
    }

    public String getNumberOfLiveMainExams() {
        return numberOfLiveMainExams;
    }

    public void setNumberOfLiveMainExams(String numberOfLiveMainExams) {
        this.numberOfLiveMainExams = numberOfLiveMainExams;
    }

    public String getNumberOfExamResultsPending() {
        return numberOfExamResultsPending;
    }

    public void setNumberOfExamResultsPending(String numberOfExamResultsPending) {
        this.numberOfExamResultsPending = numberOfExamResultsPending;
    }

    public String getNumberOfExamStudentResultsPending() {
        return numberOfExamStudentResultsPending;
    }

    public void setNumberOfExamStudentResultsPending(String numberOfExamStudentResultsPending) {
        this.numberOfExamStudentResultsPending = numberOfExamStudentResultsPending;
    }

    public String getNumberOfTotalLecturesToday() {
        return numberOfTotalLecturesToday;
    }

    public void setNumberOfTotalLecturesToday(String numberOfTotalLecturesToday) {
        this.numberOfTotalLecturesToday = numberOfTotalLecturesToday;
    }

    public String getNumberOfLiveLecturesToday() {
        return numberOfLiveLecturesToday;
    }

    public void setNumberOfLiveLecturesToday(String numberOfLiveLecturesToday) {
        this.numberOfLiveLecturesToday = numberOfLiveLecturesToday;
    }

    public String getNumberOfPendingLecturesToday() {
        return numberOfPendingLecturesToday;
    }

    public void setNumberOfPendingLecturesToday(String numberOfPendingLecturesToday) {
        this.numberOfPendingLecturesToday = numberOfPendingLecturesToday;
    }

    public String getNumberOfPendingAttendanceDaily() {
        return numberOfPendingAttendanceDaily;
    }

    public void setNumberOfPendingAttendanceDaily(String numberOfPendingAttendanceDaily) {
        this.numberOfPendingAttendanceDaily = numberOfPendingAttendanceDaily;
    }

    public String getNumberOfPendingAttendanceLecture() {
        return numberOfPendingAttendanceLecture;
    }

    public void setNumberOfPendingAttendanceLecture(String numberOfPendingAttendanceLecture) {
        this.numberOfPendingAttendanceLecture = numberOfPendingAttendanceLecture;
    }

    public String getNumberOfPendingAttendanceDailyEmployees() {
        return numberOfPendingAttendanceDailyEmployees;
    }

    public void setNumberOfPendingAttendanceDailyEmployees(String numberOfPendingAttendanceDailyEmployees) {
        this.numberOfPendingAttendanceDailyEmployees = numberOfPendingAttendanceDailyEmployees;
    }

    public String getNumberOfPendingAttendanceHourlyEmployees() {
        return numberOfPendingAttendanceHourlyEmployees;
    }

    public void setNumberOfPendingAttendanceHourlyEmployees(String numberOfPendingAttendanceHourlyEmployees) {
        this.numberOfPendingAttendanceHourlyEmployees = numberOfPendingAttendanceHourlyEmployees;
    }

    public String getNumberOfAbsenteeStudents() {
        return numberOfAbsenteeStudents;
    }

    public void setNumberOfAbsenteeStudents(String numberOfAbsenteeStudents) {
        this.numberOfAbsenteeStudents = numberOfAbsenteeStudents;
    }

    public String getNumberOfAbsenteeEmployees() {
        return numberOfAbsenteeEmployees;
    }

    public void setNumberOfAbsenteeEmployees(String numberOfAbsenteeEmployees) {
        this.numberOfAbsenteeEmployees = numberOfAbsenteeEmployees;
    }

    public String getNumberOfFeesOverdue() {
        return numberOfFeesOverdue;
    }

    public void setNumberOfFeesOverdue(String numberOfFeesOverdue) {
        this.numberOfFeesOverdue = numberOfFeesOverdue;
    }

    public String getNumberOfFeesDue() {
        return numberOfFeesDue;
    }

    public void setNumberOfFeesDue(String numberOfFeesDue) {
        this.numberOfFeesDue = numberOfFeesDue;
    }

    public String getNumberOfStudentsWithFeesOverdue() {
        return numberOfStudentsWithFeesOverdue;
    }

    public void setNumberOfStudentsWithFeesOverdue(String numberOfStudentsWithFeesOverdue) {
        this.numberOfStudentsWithFeesOverdue = numberOfStudentsWithFeesOverdue;
    }

    public String getNumberOfStudentsWithFeesDue() {
        return numberOfStudentsWithFeesDue;
    }

    public void setNumberOfStudentsWithFeesDue(String numberOfStudentsWithFeesDue) {
        this.numberOfStudentsWithFeesDue = numberOfStudentsWithFeesDue;
    }

    public String getNumberOfNotificationsSentToday() {
        return numberOfNotificationsSentToday;
    }

    public void setNumberOfNotificationsSentToday(String numberOfNotificationsSentToday) {
        this.numberOfNotificationsSentToday = numberOfNotificationsSentToday;
    }

    public String getNumberOfSmsSentToday() {
        return numberOfSmsSentToday;
    }

    public void setNumberOfSmsSentToday(String numberOfSmsSentToday) {
        this.numberOfSmsSentToday = numberOfSmsSentToday;
    }

    public String getNumberOfTasksActive() {
        return numberOfTasksActive;
    }

    public void setNumberOfTasksActive(String numberOfTasksActive) {
        this.numberOfTasksActive = numberOfTasksActive;
    }

    public String getNumberOfTasksCompletedToday() {
        return numberOfTasksCompletedToday;
    }

    public void setNumberOfTasksCompletedToday(String numberOfTasksCompletedToday) {
        this.numberOfTasksCompletedToday = numberOfTasksCompletedToday;
    }

    public String getNumberOfTasksCompleted() {
        return numberOfTasksCompleted;
    }

    public void setNumberOfTasksCompleted(String numberOfTasksCompleted) {
        this.numberOfTasksCompleted = numberOfTasksCompleted;
    }

    public String getNumberOfPlansActive() {
        return numberOfPlansActive;
    }

    public void setNumberOfPlansActive(String numberOfPlansActive) {
        this.numberOfPlansActive = numberOfPlansActive;
    }

    public String getNumberOfPlansCompletedToday() {
        return numberOfPlansCompletedToday;
    }

    public void setNumberOfPlansCompletedToday(String numberOfPlansCompletedToday) {
        this.numberOfPlansCompletedToday = numberOfPlansCompletedToday;
    }

    public String getNumberOfPlansCompleted() {
        return numberOfPlansCompleted;
    }

    public void setNumberOfPlansCompleted(String numberOfPlansCompleted) {
        this.numberOfPlansCompleted = numberOfPlansCompleted;
    }

    public String getNumberOfArticlesPublishedToday() {
        return numberOfArticlesPublishedToday;
    }

    public void setNumberOfArticlesPublishedToday(String numberOfArticlesPublishedToday) {
        this.numberOfArticlesPublishedToday = numberOfArticlesPublishedToday;
    }

    public String getNumberOfArticlesPublishedAllTime() {
        return numberOfArticlesPublishedAllTime;
    }

    public void setNumberOfArticlesPublishedAllTime(String numberOfArticlesPublishedAllTime) {
        this.numberOfArticlesPublishedAllTime = numberOfArticlesPublishedAllTime;
    }

    public String getNumberOfChatsMessagesSentToday() {
        return numberOfChatsMessagesSentToday;
    }

    public void setNumberOfChatsMessagesSentToday(String numberOfChatsMessagesSentToday) {
        this.numberOfChatsMessagesSentToday = numberOfChatsMessagesSentToday;
    }

    public String getNumberOfDiscussionStartedToday() {
        return numberOfDiscussionStartedToday;
    }

    public void setNumberOfDiscussionStartedToday(String numberOfDiscussionStartedToday) {
        this.numberOfDiscussionStartedToday = numberOfDiscussionStartedToday;
    }

    public String getNumberOfQuizzesPlayedToday() {
        return numberOfQuizzesPlayedToday;
    }

    public void setNumberOfQuizzesPlayedToday(String numberOfQuizzesPlayedToday) {
        this.numberOfQuizzesPlayedToday = numberOfQuizzesPlayedToday;
    }

    public String getNumberOfEventsActive() {
        return numberOfEventsActive;
    }

    public void setNumberOfEventsActive(String numberOfEventsActive) {
        this.numberOfEventsActive = numberOfEventsActive;
    }

    public String getNumberOfEventsTotal() {
        return numberOfEventsTotal;
    }

    public void setNumberOfEventsTotal(String numberOfEventsTotal) {
        this.numberOfEventsTotal = numberOfEventsTotal;
    }

    public int getHasEmployeePerformanceReviews() {
        return hasEmployeePerformanceReviews;
    }

    public void setHasEmployeePerformanceReviews(int hasEmployeePerformanceReviews) {
        this.hasEmployeePerformanceReviews = hasEmployeePerformanceReviews;
    }

    public int getTrackEmployeeLocationDuringWorkingHours() {
        return trackEmployeeLocationDuringWorkingHours;
    }

    public void setTrackEmployeeLocationDuringWorkingHours(int trackEmployeeLocationDuringWorkingHours) {
        this.trackEmployeeLocationDuringWorkingHours = trackEmployeeLocationDuringWorkingHours;
    }

    public int getEmployeeReviewShow() {
        return employeeReviewShow;
    }

    public void setEmployeeReviewShow(int employeeReviewShow) {
        this.employeeReviewShow = employeeReviewShow;
    }

    public int getEmployeeReviewShowScores() {
        return employeeReviewShowScores;
    }

    public void setEmployeeReviewShowScores(int employeeReviewShowScores) {
        this.employeeReviewShowScores = employeeReviewShowScores;
    }

    public int getEmployeeReviewInterval() {
        return employeeReviewInterval;
    }

    public void setEmployeeReviewInterval(int employeeReviewInterval) {
        this.employeeReviewInterval = employeeReviewInterval;
    }

    public int getHasSchoolBusService() {
        return hasSchoolBusService;
    }

    public void setHasSchoolBusService(int hasSchoolBusService) {
        this.hasSchoolBusService = hasSchoolBusService;
    }

    public int getAutoConfirmEmployeeLocationAttendance() {
        return autoConfirmEmployeeLocationAttendance;
    }

    public void setAutoConfirmEmployeeLocationAttendance(int autoConfirmEmployeeLocationAttendance) {
        this.autoConfirmEmployeeLocationAttendance = autoConfirmEmployeeLocationAttendance;
    }

    public int getAutoConfirmStudentLocationAttendance() {
        return autoConfirmStudentLocationAttendance;
    }

    public void setAutoConfirmStudentLocationAttendance(int autoConfirmStudentLocationAttendance) {
        this.autoConfirmStudentLocationAttendance = autoConfirmStudentLocationAttendance;
    }

    public int getHasPrivateServer() {
        return hasPrivateServer;
    }

    public void setHasPrivateServer(int hasPrivateServer) {
        this.hasPrivateServer = hasPrivateServer;
    }

    public int getHasEmployeeChatRoom() {
        return hasEmployeeChatRoom;
    }

    public void setHasEmployeeChatRoom(int hasEmployeeChatRoom) {
        this.hasEmployeeChatRoom = hasEmployeeChatRoom;
    }

    public int getHasExStudentChatRoom() {
        return hasExStudentChatRoom;
    }

    public void setHasExStudentChatRoom(int hasExStudentChatRoom) {
        this.hasExStudentChatRoom = hasExStudentChatRoom;
    }

    public int getHasStaffChatRoom() {
        return hasStaffChatRoom;
    }

    public void setHasStaffChatRoom(int hasStaffChatRoom) {
        this.hasStaffChatRoom = hasStaffChatRoom;
    }

    public int getHasTeacherChatRoom() {
        return hasTeacherChatRoom;
    }

    public void setHasTeacherChatRoom(int hasTeacherChatRoom) {
        this.hasTeacherChatRoom = hasTeacherChatRoom;
    }

    public String getHandlerName() {
        return handlerName;
    }

    public void setHandlerName(String handlerName) {
        this.handlerName = handlerName;
    }

    public int getHandlerHasImage() {
        return handlerHasImage;
    }

    public void setHandlerHasImage(int handlerHasImage) {
        this.handlerHasImage = handlerHasImage;
    }

    public String getHandlerImageLink() {
        return handlerImageLink;
    }

    public void setHandlerImageLink(String handlerImageLink) {
        this.handlerImageLink = handlerImageLink;
    }

    public String getHandlerAbb() {
        return handlerAbb;
    }

    public void setHandlerAbb(String handlerAbb) {
        this.handlerAbb = handlerAbb;
    }

    public String getHandlerPhoneNumber() {
        return handlerPhoneNumber;
    }

    public void setHandlerPhoneNumber(String handlerPhoneNumber) {
        this.handlerPhoneNumber = handlerPhoneNumber;
    }

    public String getHandlerEmail() {
        return handlerEmail;
    }

    public void setHandlerEmail(String handlerEmail) {
        this.handlerEmail = handlerEmail;
    }

    public String getWorkingHoursStartTime() {
        return workingHoursStartTime;
    }

    public void setWorkingHoursStartTime(String workingHoursStartTime) {
        this.workingHoursStartTime = workingHoursStartTime;
    }

    public String getWorkingHoursEndTime() {
        return workingHoursEndTime;
    }

    public void setWorkingHoursEndTime(String workingHoursEndTime) {
        this.workingHoursEndTime = workingHoursEndTime;
    }

    public int getNumberOfWorkingHours() {
        return numberOfWorkingHours;
    }

    public void setNumberOfWorkingHours(int numberOfWorkingHours) {
        this.numberOfWorkingHours = numberOfWorkingHours;
    }

    public String getSchoolDoctorName() {
        return schoolDoctorName;
    }

    public void setSchoolDoctorName(String schoolDoctorName) {
        this.schoolDoctorName = schoolDoctorName;
    }

    public String getSchoolDoctorPhoneNumber() {
        return schoolDoctorPhoneNumber;
    }

    public void setSchoolDoctorPhoneNumber(String schoolDoctorPhoneNumber) {
        this.schoolDoctorPhoneNumber = schoolDoctorPhoneNumber;
    }

    public String getNumberOfActiveLeaves() {
        return numberOfActiveLeaves;
    }

    public void setNumberOfActiveLeaves(String numberOfActiveLeaves) {
        this.numberOfActiveLeaves = numberOfActiveLeaves;
    }

    public String getNumberOfPendingLeaves() {
        return numberOfPendingLeaves;
    }

    public void setNumberOfPendingLeaves(String numberOfPendingLeaves) {
        this.numberOfPendingLeaves = numberOfPendingLeaves;
    }

    public String getNumberOfActiveRequests() {
        return numberOfActiveRequests;
    }

    public void setNumberOfActiveRequests(String numberOfActiveRequests) {
        this.numberOfActiveRequests = numberOfActiveRequests;
    }

    public String getNumberOfTotalRequests() {
        return numberOfTotalRequests;
    }

    public void setNumberOfTotalRequests(String numberOfTotalRequests) {
        this.numberOfTotalRequests = numberOfTotalRequests;
    }

    public String getNumberOfNoticesSentToday() {
        return numberOfNoticesSentToday;
    }

    public void setNumberOfNoticesSentToday(String numberOfNoticesSentToday) {
        this.numberOfNoticesSentToday = numberOfNoticesSentToday;
    }

    public String getNumberOfNoticesSentTotal() {
        return numberOfNoticesSentTotal;
    }

    public void setNumberOfNoticesSentTotal(String numberOfNoticesSentTotal) {
        this.numberOfNoticesSentTotal = numberOfNoticesSentTotal;
    }

    public String getNumberOfActiveEnquiries() {
        return numberOfActiveEnquiries;
    }

    public void setNumberOfActiveEnquiries(String numberOfActiveEnquiries) {
        this.numberOfActiveEnquiries = numberOfActiveEnquiries;
    }

    public String getNumberOfTotalEnquiries() {
        return numberOfTotalEnquiries;
    }

    public void setNumberOfTotalEnquiries(String numberOfTotalEnquiries) {
        this.numberOfTotalEnquiries = numberOfTotalEnquiries;
    }
}