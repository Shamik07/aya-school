package in.thinktek.aayaa.model.lists.desk.achievement;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AchievementsMyModel {
    @SerializedName("1")
    private final int achievementId;
    @SerializedName("2")
    private final String achievementTitle;
    @SerializedName("3")
    private final String achievementDescription;
    @SerializedName("4")
    private final String achievementPoints;
    @SerializedName("5")
    private final int achievementHasImage;
    @SerializedName("6")
    private final String achievementImageLink;
    @SerializedName("7")
    private final String achievementAbb;
    @SerializedName("8")
    private final String achievementAwardedBy;
    @SerializedName("9")
    private final String achievementDate;

    @SerializedName("a")
    private final int studentUserHasImage;
    @SerializedName("b")
    private final String studentUserImageLink;
    @SerializedName("c")
    private final String studentUserAbb;
    @SerializedName("d")
    private final String studentUserSubAccountType;
    @SerializedName("e")
    private final String classDivisionTag;
    @SerializedName("f")
    private final String studentRollNumber;

    @SerializedName("g")
    private final int isAwarded;
    @SerializedName("h")
    private final int isCreatedBySchool;

    public AchievementsMyModel(int achievementId, String achievementTitle, String achievementDescription,
                               String achievementPoints, int achievementHasImage, String achievementImageLink,
                               String achievementAbb, String achievementAwardedBy, String achievementDate,
                               int studentUserHasImage, String studentUserImageLink, String studentUserAbb,
                               String studentUserSubAccountType, String classDivisionTag,
                               String studentRollNumber, int isAwarded,
                               int isCreatedBySchool) {
        this.achievementId = achievementId;
        this.achievementTitle = achievementTitle;
        this.achievementDescription = achievementDescription;
        this.achievementPoints = achievementPoints;
        this.achievementHasImage = achievementHasImage;
        this.achievementImageLink = achievementImageLink;
        this.achievementAbb = achievementAbb;
        this.achievementAwardedBy = achievementAwardedBy;
        this.achievementDate = achievementDate;
        this.studentUserHasImage = studentUserHasImage;
        this.studentUserImageLink = studentUserImageLink;
        this.studentUserAbb = studentUserAbb;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.classDivisionTag = classDivisionTag;
        this.studentRollNumber = studentRollNumber;
        this.isAwarded = isAwarded;
        this.isCreatedBySchool = isCreatedBySchool;
    }

    public int getAchievementId() {
        return achievementId;
    }

    public String getAchievementTitle() {
        return achievementTitle;
    }

    public String getAchievementDescription() {
        return achievementDescription;
    }

    public String getAchievementPoints() {
        return achievementPoints;
    }

    public int getAchievementHasImage() {
        return achievementHasImage;
    }

    public String getAchievementImageLink() {
        return achievementImageLink;
    }

    public String getAchievementAbb() {
        return achievementAbb;
    }

    public String getAchievementAwardedBy() {
        return achievementAwardedBy;
    }

    public String getAchievementDate() {
        return achievementDate;
    }

    public int getStudentUserHasImage() {
        return studentUserHasImage;
    }

    public String getStudentUserImageLink() {
        return studentUserImageLink;
    }

    public String getStudentUserAbb() {
        return studentUserAbb;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public String getClassDivisionTag() {
        return classDivisionTag;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public int getIsAwarded() {
        return isAwarded;
    }

    public int getIsCreatedBySchool() {
        return isCreatedBySchool;
    }
}
