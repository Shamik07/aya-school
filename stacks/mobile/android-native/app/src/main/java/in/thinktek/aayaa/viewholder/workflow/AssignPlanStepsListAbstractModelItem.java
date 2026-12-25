package in.thinktek.aayaa.viewholder.workflow;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AssignPlanStepsListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    private int assignPlanId;
    private int assignPlanStepsId;
    private String stepTitle;
    private String stepNumber;
    private int isStepCompleted;
    private int isCreator;

    private int createdByUserPrimeId;
    private int createdByUserAccountId;
    private String createdByUserSubAccountType;
    private String dateCreated;
    private String dateCreatedTag;
    private String createdByUserName;
    private int createdByUserHasImage;
    private String createdByUserImageLink;
    private String createdByUserAbb;

    private int completedByUserPrimeId;
    private int completedByUserAccountId;
    private String completedByUserSubAccountType;
    private String dateCompleted;
    private String dateCompletedTag;
    private String completedByUserName;
    private int completedByUserHasImage;
    private String completedByUserImageLink;
    private String completedByUserAbb;

    private View coordinatorLayout;
    private int isPlan;

    AssignPlanStepsListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AssignPlanStepsListAbstractModelItem) {
            AssignPlanStepsListAbstractModelItem inItem = (AssignPlanStepsListAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public int getAssignPlanStepsId() {
        return assignPlanStepsId;
    }

    public void setAssignPlanStepsId(int assignPlanStepsId) {
        this.assignPlanStepsId = assignPlanStepsId;
    }

    public String getStepTitle() {
        return stepTitle;
    }

    public void setStepTitle(String stepTitle) {
        this.stepTitle = stepTitle;
    }

    public String getStepNumber() {
        return stepNumber;
    }

    public void setStepNumber(String stepNumber) {
        this.stepNumber = stepNumber;
    }

    public int getIsStepCompleted() {
        return isStepCompleted;
    }

    public void setIsStepCompleted(int isStepCompleted) {
        this.isStepCompleted = isStepCompleted;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public void setIsCreator(int isCreator) {
        this.isCreator = isCreator;
    }

    public int getCreatedByUserPrimeId() {
        return createdByUserPrimeId;
    }

    public void setCreatedByUserPrimeId(int createdByUserPrimeId) {
        this.createdByUserPrimeId = createdByUserPrimeId;
    }

    public int getCreatedByUserAccountId() {
        return createdByUserAccountId;
    }

    public void setCreatedByUserAccountId(int createdByUserAccountId) {
        this.createdByUserAccountId = createdByUserAccountId;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public void setCreatedByUserSubAccountType(String createdByUserSubAccountType) {
        this.createdByUserSubAccountType = createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }

    public void setDateCreatedTag(String dateCreatedTag) {
        this.dateCreatedTag = dateCreatedTag;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public void setCreatedByUserName(String createdByUserName) {
        this.createdByUserName = createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public void setCreatedByUserHasImage(int createdByUserHasImage) {
        this.createdByUserHasImage = createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public void setCreatedByUserImageLink(String createdByUserImageLink) {
        this.createdByUserImageLink = createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public void setCreatedByUserAbb(String createdByUserAbb) {
        this.createdByUserAbb = createdByUserAbb;
    }

    public int getCompletedByUserPrimeId() {
        return completedByUserPrimeId;
    }

    public void setCompletedByUserPrimeId(int completedByUserPrimeId) {
        this.completedByUserPrimeId = completedByUserPrimeId;
    }

    public int getCompletedByUserAccountId() {
        return completedByUserAccountId;
    }

    public void setCompletedByUserAccountId(int completedByUserAccountId) {
        this.completedByUserAccountId = completedByUserAccountId;
    }

    public String getCompletedByUserSubAccountType() {
        return completedByUserSubAccountType;
    }

    public void setCompletedByUserSubAccountType(String completedByUserSubAccountType) {
        this.completedByUserSubAccountType = completedByUserSubAccountType;
    }

    public String getDateCompleted() {
        return dateCompleted;
    }

    public void setDateCompleted(String dateCompleted) {
        this.dateCompleted = dateCompleted;
    }

    public String getDateCompletedTag() {
        return dateCompletedTag;
    }

    public void setDateCompletedTag(String dateCompletedTag) {
        this.dateCompletedTag = dateCompletedTag;
    }

    public String getCompletedByUserName() {
        return completedByUserName;
    }

    public void setCompletedByUserName(String completedByUserName) {
        this.completedByUserName = completedByUserName;
    }

    public int getCompletedByUserHasImage() {
        return completedByUserHasImage;
    }

    public void setCompletedByUserHasImage(int completedByUserHasImage) {
        this.completedByUserHasImage = completedByUserHasImage;
    }

    public String getCompletedByUserImageLink() {
        return completedByUserImageLink;
    }

    public void setCompletedByUserImageLink(String completedByUserImageLink) {
        this.completedByUserImageLink = completedByUserImageLink;
    }

    public String getCompletedByUserAbb() {
        return completedByUserAbb;
    }

    public void setCompletedByUserAbb(String completedByUserAbb) {
        this.completedByUserAbb = completedByUserAbb;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }

    public int getIsPlan() {
        return isPlan;
    }

    public void setIsPlan(int isPlan) {
        this.isPlan = isPlan;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public int getAssignPlanId() {
        return assignPlanId;
    }

    public void setAssignPlanId(int assignPlanId) {
        this.assignPlanId = assignPlanId;
    }
}
