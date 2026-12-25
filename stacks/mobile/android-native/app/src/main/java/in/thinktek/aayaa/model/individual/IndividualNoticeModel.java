package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualNoticeModel {
    @SerializedName("1")
    private final int notifyId;
    @SerializedName("2")
    private final String title;
    @SerializedName("3")
    private final String description;
    @SerializedName("4")
    private final int notifyHasImage;
    @SerializedName("5")
    private final String notifyImageLink;
    @SerializedName("6")
    private final String notifyType;
    @SerializedName("7")
    private final int notifySent;
    @SerializedName("8")
    private final int isExpired;

    @SerializedName("9")
    private final String sentDate;
    @SerializedName("a")
    private final String sentTime;
    @SerializedName("b")
    private final String expiryDate;
    @SerializedName("c")
    private final String expiryTime;

    @SerializedName("d")
    private final int schoolId;
    @SerializedName("e")
    private final String schoolTitle;
    @SerializedName("f")
    private final int schoolHasImage;
    @SerializedName("g")
    private final String schoolImageLink;
    @SerializedName("h")
    private final String schoolAbb;


    @SerializedName("i")
    private final int isDeleted;
    @SerializedName("j")
    private final String createdByUserName;
    @SerializedName("k")
    private final int createdByUserHasImage;
    @SerializedName("l")
    private final String createdByUserImageLink;
    @SerializedName("m")
    private final String createdByUserAbb;
    @SerializedName("n")
    private final String createdByUserSubAccountType;
    @SerializedName("o")
    private final String dateCreated;
    @SerializedName("p")
    private final String dateModified;

    @SerializedName("r")
    private final int sendToStudents;
    @SerializedName("s")
    private final int sendToGuardians;
    @SerializedName("t")
    private final int sendToTeachers;

    @SerializedName("a5")
    private final int schoolClassId;
    @SerializedName("a6")
    private final String schoolClassTitle;
    @SerializedName("a7")
    private final String schoolClassAbb;
    @SerializedName("a8")
    private final int schoolClassHasImage;
    @SerializedName("a9")
    private final String schoolClassImageLink;

    @SerializedName("b1")
    private final int schoolDivisionId;
    @SerializedName("b2")
    private final String schoolDivisionTitle;
    @SerializedName("b3")
    private final String schoolDivisionAbb;
    @SerializedName("b4")
    private final int schoolDivisionHasImage;
    @SerializedName("b5")
    private final String schoolDivisionImageLink;

    @SerializedName("b6")
    private final int teacherId;
    @SerializedName("b7")
    private final String teacherName;
    @SerializedName("b8")
    private final String teacherAbb;
    @SerializedName("b9")
    private final int teacherHasImage;
    @SerializedName("c1")
    private final String teacherImageLink;
    @SerializedName("c2")
    private final String teacherUserSubAccountType;

    @SerializedName("c3")
    private final int subjectId;
    @SerializedName("c4")
    private final String subjectTitle;
    @SerializedName("c5")
    private final String subjectAbb;
    @SerializedName("c6")
    private final int subjectHasImage;
    @SerializedName("c7")
    private final String subjectImageLink;

    @SerializedName("c8")
    private final String receiverUserName;
    @SerializedName("c9")
    private final int receiverUserHasImage;
    @SerializedName("d1")
    private final String receiverUserImageLink;
    @SerializedName("d2")
    private final String receiverUserAbb;
    @SerializedName("d3")
    private final String receiverUserSubAccountType;
    @SerializedName("d4")
    private final int receiverId;
    @SerializedName("d5")
    private final int receiverUserAccountId;


    public IndividualNoticeModel(int notifyId, String title, String description,
                                 int notifyHasImage, String notifyImageLink, String notifyType,
                                 int notifySent, int isExpired, String sentDate,
                                 String sentTime, String expiryDate, String expiryTime,
                                 int schoolId, String schoolTitle, int schoolHasImage,
                                 String schoolImageLink, String schoolAbb, int isDeleted,
                                 String createdByUserName, int createdByUserHasImage, String createdByUserImageLink,
                                 String createdByUserAbb, String createdByUserSubAccountType,
                                 String dateCreated, String dateModified, int sendToStudents,
                                 int sendToGuardians, int sendToTeachers,
                                 int schoolClassId, String schoolClassTitle, String schoolClassAbb,
                                 int schoolClassHasImage, String schoolClassImageLink, int schoolDivisionId,
                                 String schoolDivisionTitle, String schoolDivisionAbb, int schoolDivisionHasImage,
                                 String schoolDivisionImageLink, int teacherId, String teacherName,
                                 String teacherAbb, int teacherHasImage, String teacherImageLink,
                                 String teacherUserSubAccountType, int subjectId, String subjectTitle,
                                 String subjectAbb, int subjectHasImage, String subjectImageLink,
                                 String receiverUserName, int receiverUserHasImage, String receiverUserImageLink,
                                 String receiverUserAbb, String receiverUserSubAccountType,
                                 int receiverId,int receiverUserAccountId) {
        this.notifyId = notifyId;
        this.title = title;
        this.description = description;
        this.notifyHasImage = notifyHasImage;
        this.notifyImageLink = notifyImageLink;
        this.notifyType = notifyType;
        this.notifySent = notifySent;
        this.isExpired = isExpired;
        this.sentDate = sentDate;
        this.sentTime = sentTime;
        this.expiryDate = expiryDate;
        this.expiryTime = expiryTime;
        this.schoolId = schoolId;
        this.schoolTitle = schoolTitle;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.schoolAbb = schoolAbb;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.sendToStudents = sendToStudents;
        this.sendToGuardians = sendToGuardians;
        this.sendToTeachers = sendToTeachers;
        this.schoolClassId = schoolClassId;
        this.schoolClassTitle = schoolClassTitle;
        this.schoolClassAbb = schoolClassAbb;
        this.schoolClassHasImage = schoolClassHasImage;
        this.schoolClassImageLink = schoolClassImageLink;
        this.schoolDivisionId = schoolDivisionId;
        this.schoolDivisionTitle = schoolDivisionTitle;
        this.schoolDivisionAbb = schoolDivisionAbb;
        this.schoolDivisionHasImage = schoolDivisionHasImage;
        this.schoolDivisionImageLink = schoolDivisionImageLink;
        this.teacherId = teacherId;
        this.teacherName = teacherName;
        this.teacherAbb = teacherAbb;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.teacherUserSubAccountType = teacherUserSubAccountType;
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
        this.subjectAbb = subjectAbb;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.receiverUserName = receiverUserName;
        this.receiverUserHasImage = receiverUserHasImage;
        this.receiverUserImageLink = receiverUserImageLink;
        this.receiverUserAbb = receiverUserAbb;
        this.receiverUserSubAccountType = receiverUserSubAccountType;
        this.receiverId = receiverId;
        this.receiverUserAccountId = receiverUserAccountId;
    }

    public int getNotifyId() {
        return notifyId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getNotifyHasImage() {
        return notifyHasImage;
    }

    public String getNotifyImageLink() {
        return notifyImageLink;
    }

    public String getNotifyType() {
        return notifyType;
    }

    public int getNotifySent() {
        return notifySent;
    }

    public int getIsExpired() {
        return isExpired;
    }

    public String getSentDate() {
        return sentDate;
    }

    public String getSentTime() {
        return sentTime;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public String getExpiryTime() {
        return expiryTime;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public String getSchoolAbb() {
        return schoolAbb;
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

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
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

    public int getSendToStudents() {
        return sendToStudents;
    }

    public int getSendToGuardians() {
        return sendToGuardians;
    }

    public int getSendToTeachers() {
        return sendToTeachers;
    }

    public int getSchoolClassId() {
        return schoolClassId;
    }

    public String getSchoolClassTitle() {
        return schoolClassTitle;
    }

    public String getSchoolClassAbb() {
        return schoolClassAbb;
    }

    public int getSchoolClassHasImage() {
        return schoolClassHasImage;
    }

    public String getSchoolClassImageLink() {
        return schoolClassImageLink;
    }

    public int getSchoolDivisionId() {
        return schoolDivisionId;
    }

    public String getSchoolDivisionTitle() {
        return schoolDivisionTitle;
    }

    public String getSchoolDivisionAbb() {
        return schoolDivisionAbb;
    }

    public int getSchoolDivisionHasImage() {
        return schoolDivisionHasImage;
    }

    public String getSchoolDivisionImageLink() {
        return schoolDivisionImageLink;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public String getTeacherUserSubAccountType() {
        return teacherUserSubAccountType;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public String getReceiverUserName() {
        return receiverUserName;
    }

    public int getReceiverUserHasImage() {
        return receiverUserHasImage;
    }

    public String getReceiverUserImageLink() {
        return receiverUserImageLink;
    }

    public String getReceiverUserAbb() {
        return receiverUserAbb;
    }

    public String getReceiverUserSubAccountType() {
        return receiverUserSubAccountType;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public int getReceiverUserAccountId() {
        return receiverUserAccountId;
    }
}
