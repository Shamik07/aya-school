package in.thinktek.aayaa.model.individual.work;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualAssignModel {
    @SerializedName("1")
    private final int assignTaskId;
    @SerializedName("2")
    private final int hasImage;

    @SerializedName("3")
    private final String imageLink;
    @SerializedName("4")
    private final int isDeleted;
    @SerializedName("5")
    private final String title;
    @SerializedName("6")
    private final String description;
    @SerializedName("7")
    private final String abb;
    @SerializedName("8")
    private final int isExpired;

    @SerializedName("9")
    private final int isLive;
    @SerializedName("a")
    private final int isClosed;
    @SerializedName("b")
    private final int hasSteps;
    @SerializedName("c")
    private final String assignTaskStartDate;
    @SerializedName("d")
    private final String assignTaskStartTime;
    @SerializedName("e")
    private final String assignTaskExpiryDate;

    @SerializedName("f")
    private final String assignTaskExpiryTime;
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
    private final int isCreator;

    @SerializedName("m")
    private final String dateCreated;
    @SerializedName("n")
    private final String dateModified;
    @SerializedName("o")
    private final int numberOfSteps;
    @SerializedName("p")
    private final int numberOfCompletedSteps;
    @SerializedName("q")
    private final int numberOfPeople;

    @SerializedName("r")
    private final int isMute;

    public IndividualAssignModel(int assignTaskId, int hasImage, String imageLink,
                                 int isDeleted, String title, String description, String abb,
                                 int isExpired, int isLive, int isClosed, int hasSteps,
                                 String assignTaskStartDate, String assignTaskStartTime,
                                 String assignTaskExpiryDate, String assignTaskExpiryTime,
                                 String createdByUserName, int createdByUserHasImage,
                                 String createdByUserImageLink, String createdByUserAbb,
                                 String createdByUserSubAccountType, int isCreator,
                                 String dateCreated, String dateModified, int numberOfSteps,
                                 int numberOfCompletedSteps, int numberOfPeople,
                                 int isMute) {
        this.assignTaskId = assignTaskId;
        this.hasImage = hasImage;
        this.imageLink = imageLink;
        this.isDeleted = isDeleted;
        this.title = title;
        this.description = description;
        this.abb = abb;
        this.isExpired = isExpired;
        this.isLive = isLive;
        this.isClosed = isClosed;
        this.hasSteps = hasSteps;
        this.assignTaskStartDate = assignTaskStartDate;
        this.assignTaskStartTime = assignTaskStartTime;
        this.assignTaskExpiryDate = assignTaskExpiryDate;
        this.assignTaskExpiryTime = assignTaskExpiryTime;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.isCreator = isCreator;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.numberOfSteps = numberOfSteps;
        this.numberOfCompletedSteps = numberOfCompletedSteps;
        this.numberOfPeople = numberOfPeople;
        this.isMute = isMute;
    }

    public int getAssignTaskId() {
        return assignTaskId;
    }

    public int getHasImage() {
        return hasImage;
    }

    public String getImageLink() {
        return imageLink;
    }

    public int getIsDeleted() {
        return isDeleted;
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

    public int getIsExpired() {
        return isExpired;
    }

    public int getIsLive() {
        return isLive;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public int getHasSteps() {
        return hasSteps;
    }

    public String getAssignTaskStartDate() {
        return assignTaskStartDate;
    }

    public String getAssignTaskStartTime() {
        return assignTaskStartTime;
    }

    public String getAssignTaskExpiryDate() {
        return assignTaskExpiryDate;
    }

    public String getAssignTaskExpiryTime() {
        return assignTaskExpiryTime;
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

    public int getIsCreator() {
        return isCreator;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public int getNumberOfSteps() {
        return numberOfSteps;
    }

    public int getNumberOfCompletedSteps() {
        return numberOfCompletedSteps;
    }

    public int getNumberOfPeople() {
        return numberOfPeople;
    }

    public int getIsMute() {
        return isMute;
    }
}
