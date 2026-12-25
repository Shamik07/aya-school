package in.thinktek.aayaa.viewholder.workflow;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class WorkflowPlansAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int planId;
    private String planTitle;
    private String planAbb;
    private int planHasImage;
    private String planImageLink;
    private String planStartDate;

    private String planExpiryDate;
    private int planHasSteps;
    private int planTotalNumberOfSteps;
    private int planTotalNumberOfCompletedSteps;

    private String planRoom;
    private int planState;

    private String planTotalMessageCount;
    private String planLastMessage;
    private String userName;
    private int userHasImage;
    private String userImageLink;
    private String userAbb;
    private String numberOfPeoplePlan;
    private String planUserSubAccountType;
    private String planDescription;
    private int isCreator;
    private int isMute;

    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    WorkflowPlansAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof WorkflowPlansAbstractModelItem) {
            WorkflowPlansAbstractModelItem inItem = (WorkflowPlansAbstractModelItem) inObject;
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

    public int getPlanId() {
        return planId;
    }

    public void setPlanId(int planId) {
        this.planId = planId;
    }

    public String getPlanTitle() {
        return planTitle;
    }

    public void setPlanTitle(String planTitle) {
        this.planTitle = planTitle;
    }

    public String getPlanAbb() {
        return planAbb;
    }

    public void setPlanAbb(String planAbb) {
        this.planAbb = planAbb;
    }

    public int getPlanHasImage() {
        return planHasImage;
    }

    public void setPlanHasImage(int planHasImage) {
        this.planHasImage = planHasImage;
    }

    public String getPlanImageLink() {
        return planImageLink;
    }

    public void setPlanImageLink(String planImageLink) {
        this.planImageLink = planImageLink;
    }

    public String getPlanStartDate() {
        return planStartDate;
    }

    public void setPlanStartDate(String planStartDate) {
        this.planStartDate = planStartDate;
    }

    public String getPlanExpiryDate() {
        return planExpiryDate;
    }

    public void setPlanExpiryDate(String planExpiryDate) {
        this.planExpiryDate = planExpiryDate;
    }

    public int getPlanHasSteps() {
        return planHasSteps;
    }

    public void setPlanHasSteps(int planHasSteps) {
        this.planHasSteps = planHasSteps;
    }

    public int getPlanTotalNumberOfSteps() {
        return planTotalNumberOfSteps;
    }

    public void setPlanTotalNumberOfSteps(int planTotalNumberOfSteps) {
        this.planTotalNumberOfSteps = planTotalNumberOfSteps;
    }

    public int getPlanTotalNumberOfCompletedSteps() {
        return planTotalNumberOfCompletedSteps;
    }

    public void setPlanTotalNumberOfCompletedSteps(int planTotalNumberOfCompletedSteps) {
        this.planTotalNumberOfCompletedSteps = planTotalNumberOfCompletedSteps;
    }

    public String getPlanRoom() {
        return planRoom;
    }

    public void setPlanRoom(String planRoom) {
        this.planRoom = planRoom;
    }

    public int getPlanState() {
        return planState;
    }

    public void setPlanState(int planState) {
        this.planState = planState;
    }

    public String getPlanTotalMessageCount() {
        return planTotalMessageCount;
    }

    public void setPlanTotalMessageCount(String planTotalMessageCount) {
        this.planTotalMessageCount = planTotalMessageCount;
    }

    public String getPlanLastMessage() {
        return planLastMessage;
    }

    public void setPlanLastMessage(String planLastMessage) {
        this.planLastMessage = planLastMessage;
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

    public String getNumberOfPeoplePlan() {
        return numberOfPeoplePlan;
    }

    public void setNumberOfPeoplePlan(String numberOfPeoplePlan) {
        this.numberOfPeoplePlan = numberOfPeoplePlan;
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

    public String getPlanUserSubAccountType() {
        return planUserSubAccountType;
    }

    public void setPlanUserSubAccountType(String planUserSubAccountType) {
        this.planUserSubAccountType = planUserSubAccountType;
    }

    public String getPlanDescription() {
        return planDescription;
    }

    public void setPlanDescription(String planDescription) {
        this.planDescription = planDescription;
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