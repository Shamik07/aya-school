package in.thinktek.aayaa.viewholder.workflow;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AssignPlanPeopleListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int assignPlanPeopleId;
    private int isCreator;
    private int isPlan;
    private String assignPlanUserName;
    private int assignPlanUserHasImage;
    private String assignPlanUserImageLink;
    private String assignPlanUserAbb;
    private int isUserOnline;
    private String lastSeen;
    private String jobTitle;
    private String employeeIsPresentTodayText;

    private int assignPlanUserPrimeId;
    private int assignPlanUserAccountId;
    private String assignPlanUserSubAccountType;

    private View coordinatorLayout;
    private int currentUserIsCreator;

    AssignPlanPeopleListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AssignPlanPeopleListAbstractModelItem) {
            AssignPlanPeopleListAbstractModelItem inItem = (AssignPlanPeopleListAbstractModelItem) inObject;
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

    @Override
    public int hashCode() {
        return super.hashCode();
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

    public int getAssignPlanPeopleId() {
        return assignPlanPeopleId;
    }

    public void setAssignPlanPeopleId(int assignPlanPeopleId) {
        this.assignPlanPeopleId = assignPlanPeopleId;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public void setIsCreator(int isCreator) {
        this.isCreator = isCreator;
    }

    public int getIsPlan() {
        return isPlan;
    }

    public void setIsPlan(int isPlan) {
        this.isPlan = isPlan;
    }

    public String getAssignPlanUserName() {
        return assignPlanUserName;
    }

    public void setAssignPlanUserName(String assignPlanUserName) {
        this.assignPlanUserName = assignPlanUserName;
    }

    public int getAssignPlanUserHasImage() {
        return assignPlanUserHasImage;
    }

    public void setAssignPlanUserHasImage(int assignPlanUserHasImage) {
        this.assignPlanUserHasImage = assignPlanUserHasImage;
    }

    public String getAssignPlanUserImageLink() {
        return assignPlanUserImageLink;
    }

    public void setAssignPlanUserImageLink(String assignPlanUserImageLink) {
        this.assignPlanUserImageLink = assignPlanUserImageLink;
    }

    public String getAssignPlanUserAbb() {
        return assignPlanUserAbb;
    }

    public void setAssignPlanUserAbb(String assignPlanUserAbb) {
        this.assignPlanUserAbb = assignPlanUserAbb;
    }

    public int getIsUserOnline() {
        return isUserOnline;
    }

    public void setIsUserOnline(int isUserOnline) {
        this.isUserOnline = isUserOnline;
    }

    public String getLastSeen() {
        return lastSeen;
    }

    public void setLastSeen(String lastSeen) {
        this.lastSeen = lastSeen;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getEmployeeIsPresentTodayText() {
        return employeeIsPresentTodayText;
    }

    public void setEmployeeIsPresentTodayText(String employeeIsPresentTodayText) {
        this.employeeIsPresentTodayText = employeeIsPresentTodayText;
    }

    public int getAssignPlanUserPrimeId() {
        return assignPlanUserPrimeId;
    }

    public void setAssignPlanUserPrimeId(int assignPlanUserPrimeId) {
        this.assignPlanUserPrimeId = assignPlanUserPrimeId;
    }

    public int getAssignPlanUserAccountId() {
        return assignPlanUserAccountId;
    }

    public void setAssignPlanUserAccountId(int assignPlanUserAccountId) {
        this.assignPlanUserAccountId = assignPlanUserAccountId;
    }

    public String getAssignPlanUserSubAccountType() {
        return assignPlanUserSubAccountType;
    }

    public void setAssignPlanUserSubAccountType(String assignPlanUserSubAccountType) {
        this.assignPlanUserSubAccountType = assignPlanUserSubAccountType;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }

    public int getCurrentUserIsCreator() {
        return currentUserIsCreator;
    }

    public void setCurrentUserIsCreator(int currentUserIsCreator) {
        this.currentUserIsCreator = currentUserIsCreator;
    }
}