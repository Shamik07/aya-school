package in.thinktek.aayaa.model.individual.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualAchievementModel {
    @SerializedName("1")
    private final int achievementId;
    @SerializedName("2")
    private final int achievementHasImage;

    @SerializedName("3")
    private final String achievementImageLink;
    @SerializedName("4")
    private final int achievementHasTitleImage;
    @SerializedName("5")
    private final String achievementTitleImageLink;
    @SerializedName("6")
    private final String title;
    @SerializedName("7")
    private final String description;
    @SerializedName("8")
    private final String abb;

    @SerializedName("9")
    private final int isDeleted;
    @SerializedName("a")
    private final int isAwarded;
    @SerializedName("b")
    private final int createdByTeacher;
    @SerializedName("c")
    private final int schoolDivId;
    @SerializedName("d")
    private final int schoolClassId;
    @SerializedName("e")
    private final String points;

    @SerializedName("f")
    private final int isCreator;
    @SerializedName("g")
    private final String createdByUserName;
    @SerializedName("h")
    private final int createdByUserHasImage;
    @SerializedName("i")
    private final String createdByUserImageLink;
    @SerializedName("j")
    private final String createdByUserAbb;
    @SerializedName("k")
    private final String createdByUserSubAccountType;

    @SerializedName("l")
    private final String awardedToStudentUserName;
    @SerializedName("m")
    private final String awardedToStudentUserImageLink;
    @SerializedName("n")
    private final String awardedToStudentUserAbb;
    @SerializedName("o")
    private final int awardedToStudentUserHasImage;
    @SerializedName("p")
    private final String awardedToStudentUserSubAccountType;

    @SerializedName("q")
    private final String dateCreated;
    @SerializedName("r")
    private final String dateModified;

    @SerializedName("s")
    private final String className;
    @SerializedName("t")
    private final int classHasImage;
    @SerializedName("u")
    private final String classImageLink;
    @SerializedName("v")
    private final String classAbb;

    @SerializedName("w")
    private final String divisionName;
    @SerializedName("x")
    private final int divisionHasImage;
    @SerializedName("y")
    private final String divisionImageLink;
    @SerializedName("z")
    private final String divisionAbb;

    public IndividualAchievementModel(int achievementId, int achievementHasImage,
                                      String achievementImageLink, int achievementHasTitleImage,
                                      String achievementTitleImageLink, String title, String description,
                                      String abb, int isDeleted, int isAwarded, int createdByTeacher,
                                      int schoolDivId, int schoolClassId, String points, int isCreator,
                                      String createdByUserName, int createdByUserHasImage,
                                      String createdByUserImageLink, String createdByUserAbb,
                                      String createdByUserSubAccountType, String awardedToStudentUserName,
                                      String awardedToStudentUserImageLink, String awardedToStudentUserAbb,
                                      int awardedToStudentUserHasImage, String awardedToStudentUserSubAccountType,
                                      String dateCreated, String dateModified, String className,
                                      int classHasImage, String classImageLink, String classAbb,
                                      String divisionName, int divisionHasImage, String divisionImageLink,
                                      String divisionAbb) {
        this.achievementId = achievementId;
        this.achievementHasImage = achievementHasImage;
        this.achievementImageLink = achievementImageLink;
        this.achievementHasTitleImage = achievementHasTitleImage;
        this.achievementTitleImageLink = achievementTitleImageLink;
        this.title = title;
        this.description = description;
        this.abb = abb;
        this.isDeleted = isDeleted;
        this.isAwarded = isAwarded;
        this.createdByTeacher = createdByTeacher;
        this.schoolDivId = schoolDivId;
        this.schoolClassId = schoolClassId;
        this.points = points;
        this.isCreator = isCreator;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.awardedToStudentUserName = awardedToStudentUserName;
        this.awardedToStudentUserImageLink = awardedToStudentUserImageLink;
        this.awardedToStudentUserAbb = awardedToStudentUserAbb;
        this.awardedToStudentUserHasImage = awardedToStudentUserHasImage;
        this.awardedToStudentUserSubAccountType = awardedToStudentUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.className = className;
        this.classHasImage = classHasImage;
        this.classImageLink = classImageLink;
        this.classAbb = classAbb;
        this.divisionName = divisionName;
        this.divisionHasImage = divisionHasImage;
        this.divisionImageLink = divisionImageLink;
        this.divisionAbb = divisionAbb;
    }

    public int getAchievementId() {
        return achievementId;
    }

    public int getAchievementHasImage() {
        return achievementHasImage;
    }

    public String getAchievementImageLink() {
        return achievementImageLink;
    }

    public int getAchievementHasTitleImage() {
        return achievementHasTitleImage;
    }

    public String getAchievementTitleImageLink() {
        return achievementTitleImageLink;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getAbb() {
        return abb;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public int getIsAwarded() {
        return isAwarded;
    }

    public int getCreatedByTeacher() {
        return createdByTeacher;
    }

    public int getSchoolDivId() {
        return schoolDivId;
    }

    public int getSchoolClassId() {
        return schoolClassId;
    }

    public String getPoints() {
        return points;
    }

    public int getIsCreator() {
        return isCreator;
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

    public String getAwardedToStudentUserName() {
        return awardedToStudentUserName;
    }

    public String getAwardedToStudentUserImageLink() {
        return awardedToStudentUserImageLink;
    }

    public String getAwardedToStudentUserAbb() {
        return awardedToStudentUserAbb;
    }

    public int getAwardedToStudentUserHasImage() {
        return awardedToStudentUserHasImage;
    }

    public String getAwardedToStudentUserSubAccountType() {
        return awardedToStudentUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public String getClassName() {
        return className;
    }

    public int getClassHasImage() {
        return classHasImage;
    }

    public String getClassImageLink() {
        return classImageLink;
    }

    public String getClassAbb() {
        return classAbb;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public int getDivisionHasImage() {
        return divisionHasImage;
    }

    public String getDivisionImageLink() {
        return divisionImageLink;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }
}
