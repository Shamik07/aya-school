package in.thinktek.aayaa.model.lists.workflow;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AssignPlanStepsListModel {
    @SerializedName("1")
    private final int assignPlanStepsId;
    @SerializedName("2")
    private final String stepTitle;
    @SerializedName("3")
    private final String stepNumber;
    @SerializedName("4")
    private final int isStepCompleted;
    @SerializedName("5")
    private final int isCreator;
    @SerializedName("6")
    private final int createdByUserPrimeId;
    @SerializedName("7")
    private final int createdByUserAccountId;
    @SerializedName("8")
    private final String createdByUserSubAccountType;
    @SerializedName("9")
    private final String dateCreated;
    @SerializedName("a")
    private final String dateCreatedTag;
    @SerializedName("b")
    private final String createdByUserName;
    @SerializedName("c")
    private final int createdByUserHasImage;
    @SerializedName("d")
    private final String createdByUserImageLink;
    @SerializedName("e")
    private final String createdByUserAbb;
    @SerializedName("f")
    private final int completedByUserPrimeId;
    @SerializedName("g")
    private final int completedByUserAccountId;
    @SerializedName("h")
    private final String completedByUserSubAccountType;
    @SerializedName("i")
    private final String dateCompleted;
    @SerializedName("j")
    private final String dateCompletedTag;
    @SerializedName("k")
    private final String completedByUserName;
    @SerializedName("l")
    private final int completedByUserHasImage;
    @SerializedName("m")
    private final String completedByUserImageLink;
    @SerializedName("n")
    private final String completedByUserAbb;

    public AssignPlanStepsListModel(int assignPlanStepsId, String stepTitle,
                                    String stepNumber, int isStepCompleted,
                                    int isCreator, int createdByUserPrimeId,
                                    int createdByUserAccountId, String createdByUserSubAccountType,
                                    String dateCreated, String dateCreatedTag,
                                    String createdByUserName, int createdByUserHasImage,
                                    String createdByUserImageLink, String createdByUserAbb,
                                    int completedByUserPrimeId, int completedByUserAccountId,
                                    String completedByUserSubAccountType, String dateCompleted,
                                    String dateCompletedTag, String completedByUserName,
                                    int completedByUserHasImage, String completedByUserImageLink,
                                    String completedByUserAbb) {
        this.assignPlanStepsId = assignPlanStepsId;
        this.stepTitle = stepTitle;
        this.stepNumber = stepNumber;
        this.isStepCompleted = isStepCompleted;
        this.isCreator = isCreator;
        this.createdByUserPrimeId = createdByUserPrimeId;
        this.createdByUserAccountId = createdByUserAccountId;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateCreatedTag = dateCreatedTag;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.completedByUserPrimeId = completedByUserPrimeId;
        this.completedByUserAccountId = completedByUserAccountId;
        this.completedByUserSubAccountType = completedByUserSubAccountType;
        this.dateCompleted = dateCompleted;
        this.dateCompletedTag = dateCompletedTag;
        this.completedByUserName = completedByUserName;
        this.completedByUserHasImage = completedByUserHasImage;
        this.completedByUserImageLink = completedByUserImageLink;
        this.completedByUserAbb = completedByUserAbb;
    }

    public int getAssignPlanStepsId() {
        return assignPlanStepsId;
    }

    public String getStepTitle() {
        return stepTitle;
    }

    public String getStepNumber() {
        return stepNumber;
    }

    public int getIsStepCompleted() {
        return isStepCompleted;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public int getCreatedByUserPrimeId() {
        return createdByUserPrimeId;
    }

    public int getCreatedByUserAccountId() {
        return createdByUserAccountId;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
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

    public int getCompletedByUserPrimeId() {
        return completedByUserPrimeId;
    }

    public int getCompletedByUserAccountId() {
        return completedByUserAccountId;
    }

    public String getCompletedByUserSubAccountType() {
        return completedByUserSubAccountType;
    }

    public String getDateCompleted() {
        return dateCompleted;
    }

    public String getDateCompletedTag() {
        return dateCompletedTag;
    }

    public String getCompletedByUserName() {
        return completedByUserName;
    }

    public int getCompletedByUserHasImage() {
        return completedByUserHasImage;
    }

    public String getCompletedByUserImageLink() {
        return completedByUserImageLink;
    }

    public String getCompletedByUserAbb() {
        return completedByUserAbb;
    }
}
