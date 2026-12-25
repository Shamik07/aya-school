package in.thinktek.aayaa.viewholder.workflow;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class WorkflowUnAssignedEmployeesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int employeeId;
    private String userName;
    private String userAbb;
    private String userLastSeen;
    private String employeeUserSubAccountType;
    private int userHasImage;
    private String userImageLink;

    private int userIsOnline;
    private String employeeIsPresentTodayText;
    private String jobTitle;

    private int numberOfActiveTasks;

    private int contactExists;
    private int contactId;
    private int employeeUserPrimeId;
    private int employeeUserAccountId;

    WorkflowUnAssignedEmployeesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof WorkflowUnAssignedEmployeesAbstractModelItem) {
            WorkflowUnAssignedEmployeesAbstractModelItem inItem = (WorkflowUnAssignedEmployeesAbstractModelItem) inObject;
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

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public void setUserAbb(String userAbb) {
        this.userAbb = userAbb;
    }

    public String getUserLastSeen() {
        return userLastSeen;
    }

    public void setUserLastSeen(String userLastSeen) {
        this.userLastSeen = userLastSeen;
    }

    public String getEmployeeUserSubAccountType() {
        return employeeUserSubAccountType;
    }

    public void setEmployeeUserSubAccountType(String employeeUserSubAccountType) {
        this.employeeUserSubAccountType = employeeUserSubAccountType;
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

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public void setUserIsOnline(int userIsOnline) {
        this.userIsOnline = userIsOnline;
    }

    public String getEmployeeIsPresentTodayText() {
        return employeeIsPresentTodayText;
    }

    public void setEmployeeIsPresentTodayText(String employeeIsPresentTodayText) {
        this.employeeIsPresentTodayText = employeeIsPresentTodayText;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public int getNumberOfActiveTasks() {
        return numberOfActiveTasks;
    }

    public void setNumberOfActiveTasks(int numberOfActiveTasks) {
        this.numberOfActiveTasks = numberOfActiveTasks;
    }

    public int getContactExists() {
        return contactExists;
    }

    public void setContactExists(int contactExists) {
        this.contactExists = contactExists;
    }

    public int getContactId() {
        return contactId;
    }

    public void setContactId(int contactId) {
        this.contactId = contactId;
    }

    public int getEmployeeUserPrimeId() {
        return employeeUserPrimeId;
    }

    public void setEmployeeUserPrimeId(int employeeUserPrimeId) {
        this.employeeUserPrimeId = employeeUserPrimeId;
    }

    public int getEmployeeUserAccountId() {
        return employeeUserAccountId;
    }

    public void setEmployeeUserAccountId(int employeeUserAccountId) {
        this.employeeUserAccountId = employeeUserAccountId;
    }
}