package in.thinktek.aayaa.model.lists.workflow;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class WorkflowUnAssignedEmployeesModel {
    @SerializedName("1")
    private final int employeeId;
    @SerializedName("2")
    private final String userName;
    @SerializedName("3")
    private final String userAbb;
    @SerializedName("4")
    private final String userLastSeen;
    @SerializedName("5")
    private final String employeeUserSubAccountType;
    @SerializedName("6")
    private final int userHasImage;
    @SerializedName("7")
    private final String userImageLink;

    @SerializedName("8")
    private final int userIsOnline;
    @SerializedName("9")
    private final String employeeIsPresentTodayText;
    @SerializedName("a")
    private final String jobTitle;
    @SerializedName("b")
    private final int numberOfActiveTasks;

    @SerializedName("c")
    private final int contactExists;
    @SerializedName("d")
    private final int contactId;
    @SerializedName("e")
    private final int employeeUserPrimeId;
    @SerializedName("f")
    private final int employeeUserAccountId;

    public WorkflowUnAssignedEmployeesModel(int employeeId, String userName, String userAbb, String userLastSeen,
                                            String employeeUserSubAccountType, int userHasImage, String userImageLink,
                                            int userIsOnline, String employeeIsPresentTodayText, String jobTitle,
                                            int numberOfActiveTasks, int contactExists, int contactId,
                                            int employeeUserPrimeId, int employeeUserAccountId) {
        this.employeeId = employeeId;
        this.userName = userName;
        this.userAbb = userAbb;
        this.userLastSeen = userLastSeen;
        this.employeeUserSubAccountType = employeeUserSubAccountType;
        this.userHasImage = userHasImage;
        this.userImageLink = userImageLink;
        this.userIsOnline = userIsOnline;
        this.employeeIsPresentTodayText = employeeIsPresentTodayText;
        this.jobTitle = jobTitle;
        this.numberOfActiveTasks = numberOfActiveTasks;
        this.contactExists = contactExists;
        this.contactId = contactId;
        this.employeeUserPrimeId = employeeUserPrimeId;
        this.employeeUserAccountId = employeeUserAccountId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public String getUserLastSeen() {
        return userLastSeen;
    }

    public String getEmployeeUserSubAccountType() {
        return employeeUserSubAccountType;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public String getEmployeeIsPresentTodayText() {
        return employeeIsPresentTodayText;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public int getNumberOfActiveTasks() {
        return numberOfActiveTasks;
    }

    public int getContactExists() {
        return contactExists;
    }

    public int getContactId() {
        return contactId;
    }

    public int getEmployeeUserPrimeId() {
        return employeeUserPrimeId;
    }

    public int getEmployeeUserAccountId() {
        return employeeUserAccountId;
    }
}

