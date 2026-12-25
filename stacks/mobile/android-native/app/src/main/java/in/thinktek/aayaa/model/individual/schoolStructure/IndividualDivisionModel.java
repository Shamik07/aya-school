package in.thinktek.aayaa.model.individual.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualDivisionModel {
    @SerializedName("1")
    private final String divName;
    @SerializedName("2")
    private final String divAbb;
    @SerializedName("3")
    private final int divHasImage;
    @SerializedName("4")
    private final String divImageLink;

    @SerializedName("5")
    private final int schoolClassId;
    @SerializedName("6")
    private final String className;
    @SerializedName("7")
    private final String classAbb;
    @SerializedName("8")
    private final int classHasImage;
    @SerializedName("9")
    private final String classImageLink;

    @SerializedName("a")
    private final int schoolId;
    @SerializedName("b")
    private final String schoolName;
    @SerializedName("c")
    private final String schoolAbb;
    @SerializedName("d")
    private final int schoolHasImage;
    @SerializedName("e")
    private final String schoolImageLink;

    @SerializedName("f")
    private final int divisionMonitorSelected;

    @SerializedName("g")
    private final int hasStudentChatRoom;
    @SerializedName("h")
    private final int hasGuardianChatRoom;
    @SerializedName("i")
    private final int autoAttendance;
    @SerializedName("j")
    private final int trackStudentLocationDuringSchoolHours;
    @SerializedName("k")
    private final int hasLectureAttendance;
    @SerializedName("l")
    private final int sendDailyTimetableNotificationBeforeHours;
    @SerializedName("m")
    private final int classTeacherSelected;
    @SerializedName("n")
    private final int divisionMonitorsCanReviewNews;
    @SerializedName("o")
    private final int rollNumbersBasedOnLastName;

    @SerializedName("p")
    private final int isDeleted;
    
    @SerializedName("q")
    private final String createdByUserName;
    @SerializedName("r")
    private final int createdByUserHasImage;
    @SerializedName("s")
    private final String createdByUserAbb;
    @SerializedName("t")
    private final String createdByUserImageLink;
    @SerializedName("u")
    private final String createdByUserSubAccountType;
    @SerializedName("v")
    private final String dateCreated;
    @SerializedName("w")
    private final String dateModified;
    @SerializedName("x")
    private final String divDescription;

    @SerializedName("y")
    private final int classTeacherTeacherId;
    @SerializedName("z")
    private final String classTeacherName;
    @SerializedName("a1")
    private final String classTeacherAbb;
    @SerializedName("a2")
    private final int classTeacherHasImage;
    @SerializedName("a3")
    private final String classTeacherImageLink;
    @SerializedName("a4")
    private final int defaultAttendancePresent;

    public IndividualDivisionModel(String divName, String divAbb, int divHasImage,
                                   String divImageLink, int schoolClassId, String className,
                                   String classAbb, int classHasImage, String classImageLink,
                                   int schoolId, String schoolName, String schoolAbb,
                                   int schoolHasImage, String schoolImageLink, int divisionMonitorSelected,
                                   int hasStudentChatRoom, int hasGuardianChatRoom, int autoAttendance,
                                   int trackStudentLocationDuringSchoolHours, int hasLectureAttendance,
                                   int sendDailyTimetableNotificationBeforeHours, int classTeacherSelected,
                                   int divisionMonitorsCanReviewNews, int rollNumbersBasedOnLastName,
                                   int isDeleted, String createdByUserName, int createdByUserHasImage,
                                   String createdByUserAbb, String createdByUserImageLink, String createdByUserSubAccountType,
                                   String dateCreated, String dateModified, String divDescription, int classTeacherTeacherId,
                                   String classTeacherName, String classTeacherAbb, int classTeacherHasImage,
                                   String classTeacherImageLink, int defaultAttendancePresent) {
        this.divName = divName;
        this.divAbb = divAbb;
        this.divHasImage = divHasImage;
        this.divImageLink = divImageLink;
        this.schoolClassId = schoolClassId;
        this.className = className;
        this.classAbb = classAbb;
        this.classHasImage = classHasImage;
        this.classImageLink = classImageLink;
        this.schoolId = schoolId;
        this.schoolName = schoolName;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.divisionMonitorSelected = divisionMonitorSelected;
        this.hasStudentChatRoom = hasStudentChatRoom;
        this.hasGuardianChatRoom = hasGuardianChatRoom;
        this.autoAttendance = autoAttendance;
        this.trackStudentLocationDuringSchoolHours = trackStudentLocationDuringSchoolHours;
        this.hasLectureAttendance = hasLectureAttendance;
        this.sendDailyTimetableNotificationBeforeHours = sendDailyTimetableNotificationBeforeHours;
        this.classTeacherSelected = classTeacherSelected;
        this.divisionMonitorsCanReviewNews = divisionMonitorsCanReviewNews;
        this.rollNumbersBasedOnLastName = rollNumbersBasedOnLastName;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.divDescription = divDescription;
        this.classTeacherTeacherId = classTeacherTeacherId;
        this.classTeacherName = classTeacherName;
        this.classTeacherAbb = classTeacherAbb;
        this.classTeacherHasImage = classTeacherHasImage;
        this.classTeacherImageLink = classTeacherImageLink;
        this.defaultAttendancePresent = defaultAttendancePresent;
    }

    public String getDivName() {
        return divName;
    }

    public String getDivAbb() {
        return divAbb;
    }

    public int getDivHasImage() {
        return divHasImage;
    }

    public String getDivImageLink() {
        return divImageLink;
    }

    public int getSchoolClassId() {
        return schoolClassId;
    }

    public String getClassName() {
        return className;
    }

    public String getClassAbb() {
        return classAbb;
    }

    public int getClassHasImage() {
        return classHasImage;
    }

    public String getClassImageLink() {
        return classImageLink;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public String getSchoolName() {
        return schoolName;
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

    public int getDivisionMonitorSelected() {
        return divisionMonitorSelected;
    }

    public int getHasStudentChatRoom() {
        return hasStudentChatRoom;
    }

    public int getHasGuardianChatRoom() {
        return hasGuardianChatRoom;
    }

    public int getAutoAttendance() {
        return autoAttendance;
    }

    public int getTrackStudentLocationDuringSchoolHours() {
        return trackStudentLocationDuringSchoolHours;
    }

    public int getHasLectureAttendance() {
        return hasLectureAttendance;
    }

    public int getSendDailyTimetableNotificationBeforeHours() {
        return sendDailyTimetableNotificationBeforeHours;
    }

    public int getClassTeacherSelected() {
        return classTeacherSelected;
    }

    public int getDivisionMonitorsCanReviewNews() {
        return divisionMonitorsCanReviewNews;
    }

    public int getRollNumbersBasedOnLastName() {
        return rollNumbersBasedOnLastName;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public String getDivDescription() {
        return divDescription;
    }

    public int getClassTeacherTeacherId() {
        return classTeacherTeacherId;
    }

    public String getClassTeacherName() {
        return classTeacherName;
    }

    public String getClassTeacherAbb() {
        return classTeacherAbb;
    }

    public int getClassTeacherHasImage() {
        return classTeacherHasImage;
    }

    public String getClassTeacherImageLink() {
        return classTeacherImageLink;
    }

    public int getDefaultAttendancePresent() {
        return defaultAttendancePresent;
    }
}
