package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualSchoolModel {
    @SerializedName("1")
    private final int schoolId;
    @SerializedName("2")
    private final int isCoaching;

    @SerializedName("3")
    private final String schoolTitle;
    @SerializedName("4")
    private final String schoolDescription;
    @SerializedName("5")
    private final String schoolAbb;
    @SerializedName("6")
    private final int schoolHasImage;
    @SerializedName("7")
    private final String schoolImageLink;

    @SerializedName("8")
    private final String schoolDoctorName;
    @SerializedName("9")
    private final String schoolDoctorPhoneNumber;

    @SerializedName("a")
    private final String exStudentProofTitle;
    @SerializedName("b")
    private final String exStudentProofDescription;

    @SerializedName("c")
    private final int currentNotificationHandBreak;
    @SerializedName("d")
    private final int handlerMainId;

    @SerializedName("e")
    private final String handlerName;
    @SerializedName("f")
    private final int handlerHasImage;
    @SerializedName("g")
    private final String handlerImageLink;
    @SerializedName("h")
    private final String handlerAbb;

    @SerializedName("i")
    private final String handlerPhoneNumber;
    @SerializedName("j")
    private final String handlerEmail;

    @SerializedName("k")
    private final int hasAlumniManagement;
    @SerializedName("l")
    private final int employeeReviewShow;
    @SerializedName("m")
    private final int employeeReviewShowScores;
    @SerializedName("n")
    private final int employeeReviewInterval;
    @SerializedName("o")
    private final int hasSchoolBusService;
    @SerializedName("p")
    private final int autoConfirmEmployeeLocationAttendance;
    @SerializedName("q")
    private final int autoConfirmStudentLocationAttendance;

    @SerializedName("r")
    private final String referenceContactName;
    @SerializedName("s")
    private final String referenceContactPhoneNumber;
    @SerializedName("t")
    private final String referenceContactEmail;
    @SerializedName("u")
    private final int trackEmployeeLocationDuringWorkingHours;

    @SerializedName("v")
    private final int schoolIsActive;
    @SerializedName("w")
    private final int hasEmployeeChatRoom;
    @SerializedName("x")
    private final int hasExStudentChatRoom;
    @SerializedName("y")
    private final int hasTeacherChatRoom;
    @SerializedName("z")
    private final int hasStaffChatRoom;

    @SerializedName("a1")
    private final String address;
    @SerializedName("a2")
    private final String website;
    @SerializedName("a3")
    private final String phone;
    @SerializedName("a4")
    private final String principle;
    @SerializedName("a5")
    private final String vicePrinciple;

    @SerializedName("a6")
    private final String streamName;
    @SerializedName("a7")
    private final String streamAbb;
    @SerializedName("a8")
    private final int streamHasImage;
    @SerializedName("a9")
    private final String streamImageLink;

    @SerializedName("b1")
    private final String handlerMainJobTitle;
    @SerializedName("b2")
    private final String workingHoursStartTime;
    @SerializedName("b3")
    private final String workingHoursEndTime;
    @SerializedName("b4")
    private final String numberOfWorkingHours;
    @SerializedName("b5")
    private final int hasEmployeePerformanceReviews;


    public IndividualSchoolModel(int schoolId, int isCoaching, String schoolTitle, String schoolDescription,
                                 String schoolAbb, int schoolHasImage, String schoolImageLink,
                                 String schoolDoctorName, String schoolDoctorPhoneNumber, String exStudentProofTitle,
                                 String exStudentProofDescription, int currentNotificationHandBreak, int handlerMainId,
                                 String handlerName, int handlerHasImage, String handlerImageLink, String handlerAbb,
                                 String handlerPhoneNumber, String handlerEmail, int hasAlumniManagement,
                                 int employeeReviewShow, int employeeReviewShowScores, int employeeReviewInterval,
                                 int hasSchoolBusService, int autoConfirmEmployeeLocationAttendance, int autoConfirmStudentLocationAttendance,
                                 String referenceContactName, String referenceContactPhoneNumber, String referenceContactEmail,
                                 int trackEmployeeLocationDuringWorkingHours, int schoolIsActive, int hasEmployeeChatRoom,
                                 int hasExStudentChatRoom, int hasTeacherChatRoom, int hasStaffChatRoom, String address,
                                 String website, String phone, String principle, String vicePrinciple, String streamName,
                                 String streamAbb, int streamHasImage, String streamImageLink, String handlerMainJobTitle,
                                 String workingHoursStartTime, String workingHoursEndTime, String numberOfWorkingHours,
                                 int hasEmployeePerformanceReviews) {

        this.schoolId = schoolId;
        this.isCoaching = isCoaching;
        this.schoolTitle = schoolTitle;
        this.schoolDescription = schoolDescription;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.schoolDoctorName = schoolDoctorName;
        this.schoolDoctorPhoneNumber = schoolDoctorPhoneNumber;
        this.exStudentProofTitle = exStudentProofTitle;
        this.exStudentProofDescription = exStudentProofDescription;
        this.currentNotificationHandBreak = currentNotificationHandBreak;
        this.handlerMainId = handlerMainId;
        this.handlerName = handlerName;
        this.handlerHasImage = handlerHasImage;
        this.handlerImageLink = handlerImageLink;
        this.handlerAbb = handlerAbb;
        this.handlerPhoneNumber = handlerPhoneNumber;
        this.handlerEmail = handlerEmail;
        this.hasAlumniManagement = hasAlumniManagement;
        this.employeeReviewShow = employeeReviewShow;
        this.employeeReviewShowScores = employeeReviewShowScores;
        this.employeeReviewInterval = employeeReviewInterval;
        this.hasSchoolBusService = hasSchoolBusService;
        this.autoConfirmEmployeeLocationAttendance = autoConfirmEmployeeLocationAttendance;
        this.autoConfirmStudentLocationAttendance = autoConfirmStudentLocationAttendance;
        this.referenceContactName = referenceContactName;
        this.referenceContactPhoneNumber = referenceContactPhoneNumber;
        this.referenceContactEmail = referenceContactEmail;
        this.trackEmployeeLocationDuringWorkingHours = trackEmployeeLocationDuringWorkingHours;
        this.schoolIsActive = schoolIsActive;
        this.hasEmployeeChatRoom = hasEmployeeChatRoom;
        this.hasExStudentChatRoom = hasExStudentChatRoom;
        this.hasTeacherChatRoom = hasTeacherChatRoom;
        this.hasStaffChatRoom = hasStaffChatRoom;
        this.address = address;
        this.website = website;
        this.phone = phone;
        this.principle = principle;
        this.vicePrinciple = vicePrinciple;
        this.streamName = streamName;
        this.streamAbb = streamAbb;
        this.streamHasImage = streamHasImage;
        this.streamImageLink = streamImageLink;
        this.handlerMainJobTitle = handlerMainJobTitle;
        this.workingHoursStartTime = workingHoursStartTime;
        this.workingHoursEndTime = workingHoursEndTime;
        this.numberOfWorkingHours = numberOfWorkingHours;
        this.hasEmployeePerformanceReviews = hasEmployeePerformanceReviews;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public int getIsCoaching() {
        return isCoaching;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public String getSchoolDescription() {
        return schoolDescription;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public String getSchoolDoctorName() {
        return schoolDoctorName;
    }

    public String getSchoolDoctorPhoneNumber() {
        return schoolDoctorPhoneNumber;
    }

    public String getExStudentProofTitle() {
        return exStudentProofTitle;
    }

    public String getExStudentProofDescription() {
        return exStudentProofDescription;
    }

    public int getCurrentNotificationHandBreak() {
        return currentNotificationHandBreak;
    }

    public int getHandlerMainId() {
        return handlerMainId;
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

    public int getHasAlumniManagement() {
        return hasAlumniManagement;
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

    public String getReferenceContactName() {
        return referenceContactName;
    }

    public String getReferenceContactPhoneNumber() {
        return referenceContactPhoneNumber;
    }

    public String getReferenceContactEmail() {
        return referenceContactEmail;
    }

    public int getTrackEmployeeLocationDuringWorkingHours() {
        return trackEmployeeLocationDuringWorkingHours;
    }

    public int getSchoolIsActive() {
        return schoolIsActive;
    }

    public int getHasEmployeeChatRoom() {
        return hasEmployeeChatRoom;
    }

    public int getHasExStudentChatRoom() {
        return hasExStudentChatRoom;
    }

    public int getHasTeacherChatRoom() {
        return hasTeacherChatRoom;
    }

    public int getHasStaffChatRoom() {
        return hasStaffChatRoom;
    }

    public String getAddress() {
        return address;
    }

    public String getWebsite() {
        return website;
    }

    public String getPhone() {
        return phone;
    }

    public String getPrinciple() {
        return principle;
    }

    public String getVicePrinciple() {
        return vicePrinciple;
    }

    public String getStreamName() {
        return streamName;
    }

    public String getStreamAbb() {
        return streamAbb;
    }

    public int getStreamHasImage() {
        return streamHasImage;
    }

    public String getStreamImageLink() {
        return streamImageLink;
    }

    public String getHandlerMainJobTitle() {
        return handlerMainJobTitle;
    }

    public String getWorkingHoursStartTime() {
        return workingHoursStartTime;
    }

    public String getWorkingHoursEndTime() {
        return workingHoursEndTime;
    }

    public String getNumberOfWorkingHours() {
        return numberOfWorkingHours;
    }

    public int getHasEmployeePerformanceReviews() {
        return hasEmployeePerformanceReviews;
    }
}
