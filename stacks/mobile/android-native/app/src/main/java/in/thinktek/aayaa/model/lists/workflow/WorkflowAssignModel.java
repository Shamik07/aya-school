package in.thinktek.aayaa.model.lists.workflow;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class WorkflowAssignModel {
    @SerializedName("1")
    private final int assignTaskId;
    @SerializedName("2")
    private final String assignTaskTitle;
    @SerializedName("3")
    private final String assignTaskAbb;
    @SerializedName("4")
    private final int assignTaskHasImage;
    @SerializedName("5")
    private final String assignTaskImageLink;
    @SerializedName("6")
    private final String assignTaskStartDate;

    @SerializedName("7")
    private final String assignTaskExpiryDate;
    @SerializedName("8")
    private final int assignTaskHasSteps;
    @SerializedName("9")
    private final int assignTaskTotalNumberOfSteps;
    @SerializedName("a")
    private final int assignTaskTotalNumberOfCompletedSteps;

    @SerializedName("b")
    private final String assignTaskRoom;
    @SerializedName("c")
    private final int assignTaskState;

    @SerializedName("d")
    private final String assignTaskTotalMessageCount;
    @SerializedName("e")
    private final String assignTaskLastMessage;
    @SerializedName("f")
    private final String userName;
    @SerializedName("g")
    private final int userHasImage;
    @SerializedName("h")
    private final String userImageLink;
    @SerializedName("i")
    private final String userAbb;
    @SerializedName("j")
    private final String numberOfPeopleAssignTask;
    @SerializedName("k")
    private final String assignTaskUserSubAccountType;
    @SerializedName("l")
    private final String assignTaskDescription;
    @SerializedName("m")
    private final int isCreator;
    @SerializedName("n")
    private final int isMute;

    public WorkflowAssignModel(int assignTaskId, String assignTaskTitle, String assignTaskAbb,
                               int assignTaskHasImage, String assignTaskImageLink,
                               String assignTaskStartDate, String assignTaskExpiryDate,
                               int assignTaskHasSteps, int assignTaskTotalNumberOfSteps,
                               int assignTaskTotalNumberOfCompletedSteps, String assignTaskRoom,
                               int assignTaskState, String assignTaskTotalMessageCount,
                               String assignTaskLastMessage, String userName, int userHasImage,
                               String userImageLink, String userAbb, String numberOfPeopleAssignTask,
                               String assignTaskUserSubAccountType, String assignTaskDescription,
                               int isCreator,int isMute) {
        this.assignTaskId = assignTaskId;
        this.assignTaskTitle = assignTaskTitle;
        this.assignTaskAbb = assignTaskAbb;
        this.assignTaskHasImage = assignTaskHasImage;
        this.assignTaskImageLink = assignTaskImageLink;
        this.assignTaskStartDate = assignTaskStartDate;
        this.assignTaskExpiryDate = assignTaskExpiryDate;
        this.assignTaskHasSteps = assignTaskHasSteps;
        this.assignTaskTotalNumberOfSteps = assignTaskTotalNumberOfSteps;
        this.assignTaskTotalNumberOfCompletedSteps = assignTaskTotalNumberOfCompletedSteps;
        this.assignTaskRoom = assignTaskRoom;
        this.assignTaskState = assignTaskState;
        this.assignTaskTotalMessageCount = assignTaskTotalMessageCount;
        this.assignTaskLastMessage = assignTaskLastMessage;
        this.userName = userName;
        this.userHasImage = userHasImage;
        this.userImageLink = userImageLink;
        this.userAbb = userAbb;
        this.numberOfPeopleAssignTask = numberOfPeopleAssignTask;
        this.assignTaskUserSubAccountType = assignTaskUserSubAccountType;
        this.assignTaskDescription = assignTaskDescription;
        this.isCreator = isCreator;
        this.isMute = isMute;
    }

    public int getAssignTaskId() {
        return assignTaskId;
    }

    public String getAssignTaskTitle() {
        return assignTaskTitle;
    }

    public String getAssignTaskAbb() {
        return assignTaskAbb;
    }

    public int getAssignTaskHasImage() {
        return assignTaskHasImage;
    }

    public String getAssignTaskImageLink() {
        return assignTaskImageLink;
    }

    public String getAssignTaskStartDate() {
        return assignTaskStartDate;
    }

    public String getAssignTaskExpiryDate() {
        return assignTaskExpiryDate;
    }

    public int getAssignTaskHasSteps() {
        return assignTaskHasSteps;
    }

    public int getAssignTaskTotalNumberOfSteps() {
        return assignTaskTotalNumberOfSteps;
    }

    public int getAssignTaskTotalNumberOfCompletedSteps() {
        return assignTaskTotalNumberOfCompletedSteps;
    }

    public String getAssignTaskRoom() {
        return assignTaskRoom;
    }

    public int getAssignTaskState() {
        return assignTaskState;
    }

    public String getAssignTaskTotalMessageCount() {
        return assignTaskTotalMessageCount;
    }

    public String getAssignTaskLastMessage() {
        return assignTaskLastMessage;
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

    public String getNumberOfPeopleAssignTask() {
        return numberOfPeopleAssignTask;
    }

    public String getAssignTaskUserSubAccountType() {
        return assignTaskUserSubAccountType;
    }

    public String getAssignTaskDescription() {
        return assignTaskDescription;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public int getIsMute() {
        return isMute;
    }
}

