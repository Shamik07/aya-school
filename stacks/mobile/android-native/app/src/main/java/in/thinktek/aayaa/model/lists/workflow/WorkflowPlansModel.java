package in.thinktek.aayaa.model.lists.workflow;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class WorkflowPlansModel {
    @SerializedName("1")
    private final int planId;
    @SerializedName("2")
    private final String planTitle;
    @SerializedName("3")
    private final String planAbb;
    @SerializedName("4")
    private final int planHasImage;
    @SerializedName("5")
    private final String planImageLink;
    @SerializedName("6")
    private final String planStartDate;

    @SerializedName("7")
    private final String planExpiryDate;
    @SerializedName("8")
    private final int planHasSteps;
    @SerializedName("9")
    private final int planTotalNumberOfSteps;
    @SerializedName("a")
    private final int planTotalNumberOfCompletedSteps;

    @SerializedName("b")
    private final String planRoom;
    @SerializedName("c")
    private final int planState;

    @SerializedName("d")
    private final String planTotalMessageCount;
    @SerializedName("e")
    private final String planLastMessage;
    @SerializedName("f")
    private final String userName;
    @SerializedName("g")
    private final int userHasImage;
    @SerializedName("h")
    private final String userImageLink;
    @SerializedName("i")
    private final String userAbb;
    @SerializedName("j")
    private final String numberOfPeoplePlan;
    @SerializedName("k")
    private final String planUserSubAccountType;
    @SerializedName("l")
    private final String planDescription;
    @SerializedName("m")
    private final int isCreator;
    @SerializedName("n")
    private final int isMute;

    public WorkflowPlansModel(int planId, String planTitle, String planAbb,
                              int planHasImage, String planImageLink, String planStartDate,
                              String planExpiryDate, int planHasSteps, int planTotalNumberOfSteps,
                              int planTotalNumberOfCompletedSteps, String planRoom, int planState,
                              String planTotalMessageCount, String planLastMessage,
                              String userName, int userHasImage, String userImageLink,
                              String userAbb, String numberOfPeoplePlan,
                              String planUserSubAccountType, String planDescription,
                              int isCreator, int isMute) {
        this.planId = planId;
        this.planTitle = planTitle;
        this.planAbb = planAbb;
        this.planHasImage = planHasImage;
        this.planImageLink = planImageLink;
        this.planStartDate = planStartDate;
        this.planExpiryDate = planExpiryDate;
        this.planHasSteps = planHasSteps;
        this.planTotalNumberOfSteps = planTotalNumberOfSteps;
        this.planTotalNumberOfCompletedSteps = planTotalNumberOfCompletedSteps;
        this.planRoom = planRoom;
        this.planState = planState;
        this.planTotalMessageCount = planTotalMessageCount;
        this.planLastMessage = planLastMessage;
        this.userName = userName;
        this.userHasImage = userHasImage;
        this.userImageLink = userImageLink;
        this.userAbb = userAbb;
        this.numberOfPeoplePlan = numberOfPeoplePlan;
        this.planUserSubAccountType = planUserSubAccountType;
        this.planDescription = planDescription;
        this.isCreator = isCreator;
        this.isMute = isMute;
    }

    public int getPlanId() {
        return planId;
    }

    public String getPlanTitle() {
        return planTitle;
    }

    public String getPlanAbb() {
        return planAbb;
    }

    public int getPlanHasImage() {
        return planHasImage;
    }

    public String getPlanImageLink() {
        return planImageLink;
    }

    public String getPlanStartDate() {
        return planStartDate;
    }

    public String getPlanExpiryDate() {
        return planExpiryDate;
    }

    public int getPlanHasSteps() {
        return planHasSteps;
    }

    public int getPlanTotalNumberOfSteps() {
        return planTotalNumberOfSteps;
    }

    public int getPlanTotalNumberOfCompletedSteps() {
        return planTotalNumberOfCompletedSteps;
    }

    public String getPlanRoom() {
        return planRoom;
    }

    public int getPlanState() {
        return planState;
    }

    public String getPlanTotalMessageCount() {
        return planTotalMessageCount;
    }

    public String getPlanLastMessage() {
        return planLastMessage;
    }

    public String getUserName() {
        return userName;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public String getNumberOfPeoplePlan() {
        return numberOfPeoplePlan;
    }

    public String getPlanUserSubAccountType() {
        return planUserSubAccountType;
    }

    public String getPlanDescription() {
        return planDescription;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public int getIsMute() {
        return isMute;
    }
}

