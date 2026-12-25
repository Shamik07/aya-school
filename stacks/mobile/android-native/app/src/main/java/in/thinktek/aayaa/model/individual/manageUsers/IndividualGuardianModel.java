package in.thinktek.aayaa.model.individual.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualGuardianModel {
    @SerializedName("1")
    private final int guardianId;

    @SerializedName("2")
    private final int schoolId;
    @SerializedName("3")
    private final String schoolName;
    @SerializedName("4")
    private final String schoolAbb;
    @SerializedName("5")
    private final int schoolHasImage;
    @SerializedName("6")
    private final String schoolImageLink;

    @SerializedName("7")
    private final int studentId;
    @SerializedName("8")
    private final String studentName;
    @SerializedName("9")
    private final int studentHasImage;
    @SerializedName("a")
    private final String studentUserSubAccountType;
    @SerializedName("b")
    private final String studentImageLink;
    @SerializedName("c")
    private final String studentAbb;

    @SerializedName("d")
    private final int schoolClassId;
    @SerializedName("e")
    private final String className;
    @SerializedName("f")
    private final String classAbb;
    @SerializedName("g")
    private final int classHasImage;
    @SerializedName("h")
    private final String classImageLink;

    @SerializedName("i")
    private final int schoolDivId;
    @SerializedName("j")
    private final String divisionName;
    @SerializedName("k")
    private final String divisionAbb;
    @SerializedName("l")
    private final int divisionHasImage;
    @SerializedName("m")
    private final String divisionImageLink;

    @SerializedName("n")
    private final String guardianFirstName;
    @SerializedName("o")
    private final String guardianMiddleName;
    @SerializedName("p")
    private final String guardianLastName;
    @SerializedName("q")
    private final String guardianAbb;
    @SerializedName("r")
    private final int guardianHasImage;
    @SerializedName("s")
    private final String guardianImageLink;
    @SerializedName("t")
    private final String guardianPhoneNumber;
    @SerializedName("u")
    private final String guardianEmailAddress;
    @SerializedName("v")
    private final String guardianLocalAddress;
    @SerializedName("w")
    private final String guardianSex;
    @SerializedName("x")
    private final String guardianUserSubAccountType;
    @SerializedName("y")
    private final int canLeaveFeedback;

    @SerializedName("z")
    private final int guardianReceiveSmsNotification;
    @SerializedName("a1")
    private final int guardianActivateApp;
    @SerializedName("a2")
    private final int isDeleted;

    @SerializedName("a3")
    private final String createdByUserName;
    @SerializedName("a4")
    private final int createdByUserHasImage;
    @SerializedName("a5")
    private final String createdByUserImageLink;
    @SerializedName("a6")
    private final String createdByUserAbb;
    @SerializedName("a7")
    private final String createdByUserSubAccountType;
    @SerializedName("a8")
    private final String dateCreated;
    @SerializedName("a9")
    private final String dateModified;

    @SerializedName("b1")
    private final String skypeId;
    @SerializedName("b2")
    private final String relationship;

    public IndividualGuardianModel(int guardianId, int schoolId, String schoolName,
                                   String schoolAbb, int schoolHasImage, String schoolImageLink,
                                   int studentId, String studentName, int studentHasImage,
                                   String studentUserSubAccountType, String studentImageLink,
                                   String studentAbb, int schoolClassId, String className,
                                   String classAbb, int classHasImage, String classImageLink,
                                   int schoolDivId, String divisionName, String divisionAbb,
                                   int divisionHasImage, String divisionImageLink,
                                   String guardianFirstName, String guardianMiddleName,
                                   String guardianLastName, String guardianAbb, int guardianHasImage,
                                   String guardianImageLink, String guardianPhoneNumber,
                                   String guardianEmailAddress, String guardianLocalAddress,
                                   String guardianSex, String guardianUserSubAccountType,
                                   int canLeaveFeedback, int guardianReceiveSmsNotification,
                                   int guardianActivateApp, int isDeleted, String createdByUserName,
                                   int createdByUserHasImage, String createdByUserImageLink,
                                   String createdByUserAbb, String createdByUserSubAccountType,
                                   String dateCreated, String dateModified, String skypeId,
                                   String relationship) {
        this.guardianId = guardianId;
        this.schoolId = schoolId;
        this.schoolName = schoolName;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentHasImage = studentHasImage;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.studentImageLink = studentImageLink;
        this.studentAbb = studentAbb;
        this.schoolClassId = schoolClassId;
        this.className = className;
        this.classAbb = classAbb;
        this.classHasImage = classHasImage;
        this.classImageLink = classImageLink;
        this.schoolDivId = schoolDivId;
        this.divisionName = divisionName;
        this.divisionAbb = divisionAbb;
        this.divisionHasImage = divisionHasImage;
        this.divisionImageLink = divisionImageLink;
        this.guardianFirstName = guardianFirstName;
        this.guardianMiddleName = guardianMiddleName;
        this.guardianLastName = guardianLastName;
        this.guardianAbb = guardianAbb;
        this.guardianHasImage = guardianHasImage;
        this.guardianImageLink = guardianImageLink;
        this.guardianPhoneNumber = guardianPhoneNumber;
        this.guardianEmailAddress = guardianEmailAddress;
        this.guardianLocalAddress = guardianLocalAddress;
        this.guardianSex = guardianSex;
        this.guardianUserSubAccountType = guardianUserSubAccountType;
        this.canLeaveFeedback = canLeaveFeedback;
        this.guardianReceiveSmsNotification = guardianReceiveSmsNotification;
        this.guardianActivateApp = guardianActivateApp;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.skypeId = skypeId;
        this.relationship = relationship;
    }

    public int getGuardianId() {
        return guardianId;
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

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public String getStudentAbb() {
        return studentAbb;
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

    public int getSchoolDivId() {
        return schoolDivId;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }

    public int getDivisionHasImage() {
        return divisionHasImage;
    }

    public String getDivisionImageLink() {
        return divisionImageLink;
    }

    public String getGuardianFirstName() {
        return guardianFirstName;
    }

    public String getGuardianMiddleName() {
        return guardianMiddleName;
    }

    public String getGuardianLastName() {
        return guardianLastName;
    }

    public String getGuardianAbb() {
        return guardianAbb;
    }

    public int getGuardianHasImage() {
        return guardianHasImage;
    }

    public String getGuardianImageLink() {
        return guardianImageLink;
    }

    public String getGuardianPhoneNumber() {
        return guardianPhoneNumber;
    }

    public String getGuardianEmailAddress() {
        return guardianEmailAddress;
    }

    public String getGuardianLocalAddress() {
        return guardianLocalAddress;
    }

    public String getGuardianSex() {
        return guardianSex;
    }

    public String getGuardianUserSubAccountType() {
        return guardianUserSubAccountType;
    }

    public int getCanLeaveFeedback() {
        return canLeaveFeedback;
    }

    public int getGuardianReceiveSmsNotification() {
        return guardianReceiveSmsNotification;
    }

    public int getGuardianActivateApp() {
        return guardianActivateApp;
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

    public String getSkypeId() {
        return skypeId;
    }

    public String getRelationship() {
        return relationship;
    }
}
