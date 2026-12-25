package in.thinktek.aayaa.viewholder.workflow;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class WorkflowAssignAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int assignTaskId;
    private String assignTaskTitle;
    private String assignTaskAbb;
    private int assignTaskHasImage;
    private String assignTaskImageLink;
    private String assignTaskStartDate;

    private String assignTaskExpiryDate;
    private int assignTaskHasSteps;
    private int assignTaskTotalNumberOfSteps;
    private int assignTaskTotalNumberOfCompletedSteps;

    private String assignTaskRoom;
    private int assignTaskState;

    private String assignTaskTotalMessageCount;
    private String assignTaskLastMessage;
    private String userName;
    private int userHasImage;
    private String userImageLink;
    private String userAbb;
    private String numberOfPeopleAssignTask;
    private String assignTaskUserSubAccountType;
    private String assignTaskDescription;
    private int isCreator;
    private int isMute;

    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    WorkflowAssignAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof WorkflowAssignAbstractModelItem) {
            WorkflowAssignAbstractModelItem inItem = (WorkflowAssignAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getAssignTaskId() {
        return assignTaskId;
    }

    public void setAssignTaskId(int assignTaskId) {
        this.assignTaskId = assignTaskId;
    }

    public String getAssignTaskTitle() {
        return assignTaskTitle;
    }

    public void setAssignTaskTitle(String assignTaskTitle) {
        this.assignTaskTitle = assignTaskTitle;
    }

    public String getAssignTaskAbb() {
        return assignTaskAbb;
    }

    public void setAssignTaskAbb(String assignTaskAbb) {
        this.assignTaskAbb = assignTaskAbb;
    }

    public int getAssignTaskHasImage() {
        return assignTaskHasImage;
    }

    public void setAssignTaskHasImage(int assignTaskHasImage) {
        this.assignTaskHasImage = assignTaskHasImage;
    }

    public String getAssignTaskImageLink() {
        return assignTaskImageLink;
    }

    public void setAssignTaskImageLink(String assignTaskImageLink) {
        this.assignTaskImageLink = assignTaskImageLink;
    }

    public String getAssignTaskStartDate() {
        return assignTaskStartDate;
    }

    public void setAssignTaskStartDate(String assignTaskStartDate) {
        this.assignTaskStartDate = assignTaskStartDate;
    }

    public String getAssignTaskExpiryDate() {
        return assignTaskExpiryDate;
    }

    public void setAssignTaskExpiryDate(String assignTaskExpiryDate) {
        this.assignTaskExpiryDate = assignTaskExpiryDate;
    }

    public int getAssignTaskHasSteps() {
        return assignTaskHasSteps;
    }

    public void setAssignTaskHasSteps(int assignTaskHasSteps) {
        this.assignTaskHasSteps = assignTaskHasSteps;
    }

    public int getAssignTaskTotalNumberOfSteps() {
        return assignTaskTotalNumberOfSteps;
    }

    public void setAssignTaskTotalNumberOfSteps(int assignTaskTotalNumberOfSteps) {
        this.assignTaskTotalNumberOfSteps = assignTaskTotalNumberOfSteps;
    }

    public int getAssignTaskTotalNumberOfCompletedSteps() {
        return assignTaskTotalNumberOfCompletedSteps;
    }

    public void setAssignTaskTotalNumberOfCompletedSteps(int assignTaskTotalNumberOfCompletedSteps) {
        this.assignTaskTotalNumberOfCompletedSteps = assignTaskTotalNumberOfCompletedSteps;
    }

    public String getAssignTaskRoom() {
        return assignTaskRoom;
    }

    public void setAssignTaskRoom(String assignTaskRoom) {
        this.assignTaskRoom = assignTaskRoom;
    }

    public int getAssignTaskState() {
        return assignTaskState;
    }

    public void setAssignTaskState(int assignTaskState) {
        this.assignTaskState = assignTaskState;
    }

    public String getAssignTaskTotalMessageCount() {
        return assignTaskTotalMessageCount;
    }

    public void setAssignTaskTotalMessageCount(String assignTaskTotalMessageCount) {
        this.assignTaskTotalMessageCount = assignTaskTotalMessageCount;
    }

    public String getAssignTaskLastMessage() {
        return assignTaskLastMessage;
    }

    public void setAssignTaskLastMessage(String assignTaskLastMessage) {
        this.assignTaskLastMessage = assignTaskLastMessage;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public void setUserHasImage(int userHasImage) {
        this.userHasImage = userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public void setUserImageLink(String userImageLink) {
        this.userImageLink = userImageLink;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public void setUserAbb(String userAbb) {
        this.userAbb = userAbb;
    }

    public String getNumberOfPeopleAssignTask() {
        return numberOfPeopleAssignTask;
    }

    public void setNumberOfPeopleAssignTask(String numberOfPeopleAssignTask) {
        this.numberOfPeopleAssignTask = numberOfPeopleAssignTask;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public String getAssignTaskUserSubAccountType() {
        return assignTaskUserSubAccountType;
    }

    public void setAssignTaskUserSubAccountType(String assignTaskUserSubAccountType) {
        this.assignTaskUserSubAccountType = assignTaskUserSubAccountType;
    }

    public String getAssignTaskDescription() {
        return assignTaskDescription;
    }

    public void setAssignTaskDescription(String assignTaskDescription) {
        this.assignTaskDescription = assignTaskDescription;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public void setIsCreator(int isCreator) {
        this.isCreator = isCreator;
    }

    public int getIsMute() {
        return isMute;
    }

    public void setIsMute(int isMute) {
        this.isMute = isMute;
    }
}