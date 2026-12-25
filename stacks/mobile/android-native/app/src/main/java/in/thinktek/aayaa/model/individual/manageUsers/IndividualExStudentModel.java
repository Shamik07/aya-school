package in.thinktek.aayaa.model.individual.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualExStudentModel {
    @SerializedName("1")
    private final int schoolClassId;
    @SerializedName("2")
    private final String className;
    @SerializedName("3")
    private final String classAbb;
    @SerializedName("4")
    private final int classHasImage;
    @SerializedName("5")
    private final String classImageLink;

    @SerializedName("6")
    private final int schoolDivisionId;
    @SerializedName("7")
    private final String divisionName;
    @SerializedName("8")
    private final String divisionAbb;
    @SerializedName("9")
    private final int divisionHasImage;
    @SerializedName("a")
    private final String divisionImageLink;

    @SerializedName("b")
    private final int schoolId;
    @SerializedName("c")
    private final String schoolName;
    @SerializedName("d")
    private final String schoolAbb;
    @SerializedName("e")
    private final int schoolHasImage;
    @SerializedName("f")
    private final String schoolImageLink;

    @SerializedName("g")
    private final String exStudentFirstName;
    @SerializedName("h")
    private final String exStudentMiddleName;
    @SerializedName("i")
    private final String exStudentLastName;
    @SerializedName("j")
    private final String exStudentAbb;
    @SerializedName("k")
    private final int exStudentHasImage;
    @SerializedName("l")
    private final String exStudentImageLink;
    @SerializedName("m")
    private final String exStudentDateOfBirth;
    @SerializedName("n")
    private final String exStudentSex;
    @SerializedName("o")
    private final String exStudentPhoneNumber;
    @SerializedName("p")
    private final String exStudentEmailAddress;

    @SerializedName("q")
    private final int exStudentReceiveSmsNotification;
    @SerializedName("r")
    private final int exStudentActivateApp;

    @SerializedName("s")
    private final int isDeleted;

    @SerializedName("t")
    private final String createdByUserName;
    @SerializedName("u")
    private final int createdByUserHasImage;
    @SerializedName("v")
    private final String createdByUserImageLink;
    @SerializedName("w")
    private final String createdByUserAbb;
    @SerializedName("x")
    private final String createdByUserSubAccountType;
    @SerializedName("y")
    private final String dateCreated;
    @SerializedName("z")
    private final String dateModified;

    @SerializedName("a1")
    private final int isFeaturedAlumnia;
    @SerializedName("a2")
    private final String skypeId;

    public IndividualExStudentModel(int schoolClassId, String className, String classAbb,
                                    int classHasImage, String classImageLink, int schoolDivisionId,
                                    String divisionName, String divisionAbb, int divisionHasImage,
                                    String divisionImageLink, int schoolId, String schoolName,
                                    String schoolAbb, int schoolHasImage, String schoolImageLink,
                                    String exStudentFirstName, String exStudentMiddleName,
                                    String exStudentLastName, String exStudentAbb, int exStudentHasImage,
                                    String exStudentImageLink, String exStudentDateOfBirth,
                                    String exStudentSex, String exStudentPhoneNumber,
                                    String exStudentEmailAddress, int exStudentReceiveSmsNotification,
                                    int exStudentActivateApp, int isDeleted, String createdByUserName,
                                    int createdByUserHasImage, String createdByUserImageLink,
                                    String createdByUserAbb, String createdByUserSubAccountType,
                                    String dateCreated, String dateModified, int isFeaturedAlumnia,
                                    String skypeId) {
        this.schoolClassId = schoolClassId;
        this.className = className;
        this.classAbb = classAbb;
        this.classHasImage = classHasImage;
        this.classImageLink = classImageLink;
        this.schoolDivisionId = schoolDivisionId;
        this.divisionName = divisionName;
        this.divisionAbb = divisionAbb;
        this.divisionHasImage = divisionHasImage;
        this.divisionImageLink = divisionImageLink;
        this.schoolId = schoolId;
        this.schoolName = schoolName;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.exStudentFirstName = exStudentFirstName;
        this.exStudentMiddleName = exStudentMiddleName;
        this.exStudentLastName = exStudentLastName;
        this.exStudentAbb = exStudentAbb;
        this.exStudentHasImage = exStudentHasImage;
        this.exStudentImageLink = exStudentImageLink;
        this.exStudentDateOfBirth = exStudentDateOfBirth;
        this.exStudentSex = exStudentSex;
        this.exStudentPhoneNumber = exStudentPhoneNumber;
        this.exStudentEmailAddress = exStudentEmailAddress;
        this.exStudentReceiveSmsNotification = exStudentReceiveSmsNotification;
        this.exStudentActivateApp = exStudentActivateApp;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.isFeaturedAlumnia = isFeaturedAlumnia;
        this.skypeId = skypeId;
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

    public int getSchoolDivisionId() {
        return schoolDivisionId;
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

    public String getExStudentFirstName() {
        return exStudentFirstName;
    }

    public String getExStudentMiddleName() {
        return exStudentMiddleName;
    }

    public String getExStudentLastName() {
        return exStudentLastName;
    }

    public String getExStudentAbb() {
        return exStudentAbb;
    }

    public int getExStudentHasImage() {
        return exStudentHasImage;
    }

    public String getExStudentImageLink() {
        return exStudentImageLink;
    }

    public String getExStudentDateOfBirth() {
        return exStudentDateOfBirth;
    }

    public String getExStudentSex() {
        return exStudentSex;
    }

    public String getExStudentPhoneNumber() {
        return exStudentPhoneNumber;
    }

    public String getExStudentEmailAddress() {
        return exStudentEmailAddress;
    }

    public int getExStudentReceiveSmsNotification() {
        return exStudentReceiveSmsNotification;
    }

    public int getExStudentActivateApp() {
        return exStudentActivateApp;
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

    public int getIsFeaturedAlumnia() {
        return isFeaturedAlumnia;
    }

    public String getSkypeId() {
        return skypeId;
    }
}
