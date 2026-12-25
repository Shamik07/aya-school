package in.thinktek.aayaa.model.individual.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualHolidayModel {
    @SerializedName("1")
    private final int holidayId;

    @SerializedName("2")
    private final int schoolClassId;
    @SerializedName("3")
    private final String schoolClassName;
    @SerializedName("4")
    private final String schoolClassAbb;
    @SerializedName("5")
    private final int schoolClassHasImage;
    @SerializedName("6")
    private final String schoolClassImageLink;

    @SerializedName("7")
    private final String schoolTitle;
    @SerializedName("8")
    private final String schoolAbb;
    @SerializedName("9")
    private final int schoolHasImage;
    @SerializedName("a")
    private final String schoolImageLink;

    @SerializedName("c")
    private final int schoolDivisionId;
    @SerializedName("d")
    private final String schoolDivisionName;
    @SerializedName("e")
    private final String schoolDivisionAbb;
    @SerializedName("f")
    private final int schoolDivisionHasImage;
    @SerializedName("g")
    private final String schoolDivisionImageLink;

    @SerializedName("h")
    private final int individualUserPrimeId;
    @SerializedName("i")
    private final int individualUserAccountId;
    @SerializedName("j")
    private final String individualUserSubAccountType;

    @SerializedName("k")
    private final String individualUserName;
    @SerializedName("l")
    private final int individualUserHasImage;
    @SerializedName("m")
    private final String individualUserImageLink;
    @SerializedName("n")
    private final String individualUserAbb;

    @SerializedName("o")
    private final String holidayTitle;
    @SerializedName("p")
    private final String holidayDescription;
    @SerializedName("q")
    private final int holidayHasImage;
    @SerializedName("r")
    private final String holidayImageLink;
    @SerializedName("s")
    private final String holidayType;
    @SerializedName("t")
    private final int holidayDone;
    @SerializedName("u")
    private final String holidayFromDate;
    @SerializedName("v")
    private final String holidayToDate;
    @SerializedName("w")
    private final int notificationSent;
    @SerializedName("x")
    private final int numberOfDays;

    @SerializedName("y")
    private final int isDeleted;

    @SerializedName("z")
    private final String createdByAdminName;
    @SerializedName("a1")
    private final int createdByAdminHasImage;
    @SerializedName("a2")
    private final String createdByAdminImageLink;
    @SerializedName("a3")
    private final String createdByAdminAbb;
    @SerializedName("a4")
    private final String createdByUserSubAccountType;

    @SerializedName("a5")
    private final String dateCreated;
    @SerializedName("a6")
    private final String dateModified;
    @SerializedName("a7")
    private final int isRegular;

    public IndividualHolidayModel(int holidayId, int schoolClassId, String schoolClassName,
                                  String schoolClassAbb, int schoolClassHasImage, String schoolClassImageLink,
                                  String schoolTitle, String schoolAbb, int schoolHasImage,
                                  String schoolImageLink, int schoolDivisionId, String schoolDivisionName,
                                  String schoolDivisionAbb, int schoolDivisionHasImage, String schoolDivisionImageLink,
                                  int individualUserPrimeId, int individualUserAccountId, String individualUserSubAccountType,
                                  String individualUserName, int individualUserHasImage, String individualUserImageLink,
                                  String individualUserAbb, String holidayTitle, String holidayDescription,
                                  int holidayHasImage, String holidayImageLink, String holidayType,
                                  int holidayDone, String holidayFromDate, String holidayToDate, int notificationSent,
                                  int numberOfDays, int isDeleted, String createdByAdminName, int createdByAdminHasImage,
                                  String createdByAdminImageLink, String createdByAdminAbb, String createdByUserSubAccountType,
                                  String dateCreated, String dateModified, int isRegular) {
        this.holidayId = holidayId;
        this.schoolClassId = schoolClassId;
        this.schoolClassName = schoolClassName;
        this.schoolClassAbb = schoolClassAbb;
        this.schoolClassHasImage = schoolClassHasImage;
        this.schoolClassImageLink = schoolClassImageLink;
        this.schoolTitle = schoolTitle;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.schoolDivisionId = schoolDivisionId;
        this.schoolDivisionName = schoolDivisionName;
        this.schoolDivisionAbb = schoolDivisionAbb;
        this.schoolDivisionHasImage = schoolDivisionHasImage;
        this.schoolDivisionImageLink = schoolDivisionImageLink;
        this.individualUserPrimeId = individualUserPrimeId;
        this.individualUserAccountId = individualUserAccountId;
        this.individualUserSubAccountType = individualUserSubAccountType;
        this.individualUserName = individualUserName;
        this.individualUserHasImage = individualUserHasImage;
        this.individualUserImageLink = individualUserImageLink;
        this.individualUserAbb = individualUserAbb;
        this.holidayTitle = holidayTitle;
        this.holidayDescription = holidayDescription;
        this.holidayHasImage = holidayHasImage;
        this.holidayImageLink = holidayImageLink;
        this.holidayType = holidayType;
        this.holidayDone = holidayDone;
        this.holidayFromDate = holidayFromDate;
        this.holidayToDate = holidayToDate;
        this.notificationSent = notificationSent;
        this.numberOfDays = numberOfDays;
        this.isDeleted = isDeleted;
        this.createdByAdminName = createdByAdminName;
        this.createdByAdminHasImage = createdByAdminHasImage;
        this.createdByAdminImageLink = createdByAdminImageLink;
        this.createdByAdminAbb = createdByAdminAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.isRegular = isRegular;
    }

    public int getHolidayId() {
        return holidayId;
    }

    public int getSchoolClassId() {
        return schoolClassId;
    }

    public String getSchoolClassName() {
        return schoolClassName;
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

    public String getSchoolTitle() {
        return schoolTitle;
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

    public int getSchoolDivisionId() {
        return schoolDivisionId;
    }

    public String getSchoolDivisionName() {
        return schoolDivisionName;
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

    public int getIndividualUserPrimeId() {
        return individualUserPrimeId;
    }

    public int getIndividualUserAccountId() {
        return individualUserAccountId;
    }

    public String getIndividualUserSubAccountType() {
        return individualUserSubAccountType;
    }

    public String getIndividualUserName() {
        return individualUserName;
    }

    public int getIndividualUserHasImage() {
        return individualUserHasImage;
    }

    public String getIndividualUserImageLink() {
        return individualUserImageLink;
    }

    public String getIndividualUserAbb() {
        return individualUserAbb;
    }

    public String getHolidayTitle() {
        return holidayTitle;
    }

    public String getHolidayDescription() {
        return holidayDescription;
    }

    public int getHolidayHasImage() {
        return holidayHasImage;
    }

    public String getHolidayImageLink() {
        return holidayImageLink;
    }

    public String getHolidayType() {
        return holidayType;
    }

    public int getHolidayDone() {
        return holidayDone;
    }

    public String getHolidayFromDate() {
        return holidayFromDate;
    }

    public String getHolidayToDate() {
        return holidayToDate;
    }

    public int getNotificationSent() {
        return notificationSent;
    }

    public int getNumberOfDays() {
        return numberOfDays;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getCreatedByAdminName() {
        return createdByAdminName;
    }

    public int getCreatedByAdminHasImage() {
        return createdByAdminHasImage;
    }

    public String getCreatedByAdminImageLink() {
        return createdByAdminImageLink;
    }

    public String getCreatedByAdminAbb() {
        return createdByAdminAbb;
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

    public int getIsRegular() {
        return isRegular;
    }
}
