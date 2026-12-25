package in.thinktek.aayaa.model.individual.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualMainExamModel {
    @SerializedName("1")
    private final int examMainId;
    @SerializedName("2")
    private final int examResultsUploaded;

    @SerializedName("3")
    private final int schoolClassId;
    @SerializedName("4")
    private final String className;
    @SerializedName("5")
    private final int classHasImage;
    @SerializedName("6")
    private final String classImageLink;
    @SerializedName("7")
    private final String classAbb;

    @SerializedName("8")
    private final int isDeleted;
    @SerializedName("9")
    private final int examConducted;

    @SerializedName("a")
    private final int notificationSent;
    @SerializedName("b")
    private final int oneDayNotificationSent;

    @SerializedName("c")
    private final String startDate;
    @SerializedName("d")
    private final String endDate;
    @SerializedName("e")
    private final int isPublic;

    @SerializedName("f")
    private final int maxMarks;
    @SerializedName("g")
    private final int passingMarks;

    @SerializedName("h")
    private final int oneWeekNotificationSent;
    @SerializedName("i")
    private final String title;
    @SerializedName("j")
    private final String description;

    @SerializedName("k")
    private final int schoolDivId;
    @SerializedName("l")
    private final String divisionName;
    @SerializedName("m")
    private final int divisionHasImage;
    @SerializedName("n")
    private final String divisionImageLink;
    @SerializedName("o")
    private final String divisionAbb;
    
    @SerializedName("p")
    private final String createdByUserName;
    @SerializedName("q")
    private final int createdByUserHasImage;
    @SerializedName("r")
    private final String createdByUserImageLink;
    @SerializedName("s")
    private final String createdByUserAbb;
    @SerializedName("t")
    private final String createdByUserSubAccountType;
    @SerializedName("u")
    private final String dateCreated;
    @SerializedName("v")
    private final String dateModified;

    @SerializedName("w")
    private final String examMainAbb;
    @SerializedName("x")
    private final int examMainHasImage;
    @SerializedName("y")
    private final String examMainImageLink;

    @SerializedName("z")
    private final int awardAchievements;
    @SerializedName("a1")
    private final int firstPoints;
    @SerializedName("a2")
    private final int secondPoints;
    @SerializedName("a3")
    private final int thirdPoints;
    @SerializedName("a4")
    private final int isCreator;


    public IndividualMainExamModel(int examMainId, int examResultsUploaded, int schoolClassId,
                                   String className, int classHasImage, String classImageLink,
                                   String classAbb, int isDeleted, int examConducted,
                                   int notificationSent, int oneDayNotificationSent,
                                   String startDate, String endDate, int isPublic, int maxMarks,
                                   int passingMarks, int oneWeekNotificationSent, String title,
                                   String description, int schoolDivId, String divisionName,
                                   int divisionHasImage, String divisionImageLink, String divisionAbb,
                                   String createdByUserName, int createdByUserHasImage,
                                   String createdByUserImageLink, String createdByUserAbb,
                                   String createdByUserSubAccountType, String dateCreated,
                                   String dateModified, String examMainAbb, int examMainHasImage,
                                   String examMainImageLink, int awardAchievements,
                                   int firstPoints, int secondPoints, int thirdPoints,
                                   int isCreator) {
        this.examMainId = examMainId;
        this.examResultsUploaded = examResultsUploaded;
        this.schoolClassId = schoolClassId;
        this.className = className;
        this.classHasImage = classHasImage;
        this.classImageLink = classImageLink;
        this.classAbb = classAbb;
        this.isDeleted = isDeleted;
        this.examConducted = examConducted;
        this.notificationSent = notificationSent;
        this.oneDayNotificationSent = oneDayNotificationSent;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isPublic = isPublic;
        this.maxMarks = maxMarks;
        this.passingMarks = passingMarks;
        this.oneWeekNotificationSent = oneWeekNotificationSent;
        this.title = title;
        this.description = description;
        this.schoolDivId = schoolDivId;
        this.divisionName = divisionName;
        this.divisionHasImage = divisionHasImage;
        this.divisionImageLink = divisionImageLink;
        this.divisionAbb = divisionAbb;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.examMainAbb = examMainAbb;
        this.examMainHasImage = examMainHasImage;
        this.examMainImageLink = examMainImageLink;
        this.awardAchievements = awardAchievements;
        this.firstPoints = firstPoints;
        this.secondPoints = secondPoints;
        this.thirdPoints = thirdPoints;
        this.isCreator = isCreator;
    }

    public int getExamMainId() {
        return examMainId;
    }

    public int getExamResultsUploaded() {
        return examResultsUploaded;
    }

    public int getSchoolClassId() {
        return schoolClassId;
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

    public int getIsDeleted() {
        return isDeleted;
    }

    public int getExamConducted() {
        return examConducted;
    }

    public int getNotificationSent() {
        return notificationSent;
    }

    public int getOneDayNotificationSent() {
        return oneDayNotificationSent;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public int getIsPublic() {
        return isPublic;
    }

    public int getMaxMarks() {
        return maxMarks;
    }

    public int getPassingMarks() {
        return passingMarks;
    }

    public int getOneWeekNotificationSent() {
        return oneWeekNotificationSent;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getSchoolDivId() {
        return schoolDivId;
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

    public String getExamMainAbb() {
        return examMainAbb;
    }

    public int getExamMainHasImage() {
        return examMainHasImage;
    }

    public String getExamMainImageLink() {
        return examMainImageLink;
    }

    public int getAwardAchievements() {
        return awardAchievements;
    }

    public int getFirstPoints() {
        return firstPoints;
    }

    public int getSecondPoints() {
        return secondPoints;
    }

    public int getThirdPoints() {
        return thirdPoints;
    }

    public int getIsCreator() {
        return isCreator;
    }
}
