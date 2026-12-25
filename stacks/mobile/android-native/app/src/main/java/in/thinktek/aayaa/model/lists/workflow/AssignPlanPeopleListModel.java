package in.thinktek.aayaa.model.lists.workflow;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AssignPlanPeopleListModel {
    @SerializedName("1")
    private final int assignPlanPeopleId;
    @SerializedName("2")
    private final int isCreator;
    @SerializedName("3")
    private final String assignPlanUserName;
    @SerializedName("4")
    private final int assignPlanUserHasImage;
    @SerializedName("5")
    private final String assignPlanUserImageLink;
    @SerializedName("6")
    private final String assignPlanUserAbb;
    @SerializedName("7")
    private final int isUserOnline;
    @SerializedName("8")
    private final String lastSeen;
    @SerializedName("9")
    private final String jobTitle;
    @SerializedName("a")
    private final String employeeIsPresentTodayText;
    @SerializedName("b")
    private final int assignPlanUserPrimeId;
    @SerializedName("c")
    private final int assignPlanUserAccountId;
    @SerializedName("d")
    private final String assignPlanUserSubAccountType;

    public AssignPlanPeopleListModel(int assignPlanPeopleId, int isCreator, String assignPlanUserName,
                                     int assignPlanUserHasImage, String assignPlanUserImageLink,
                                     String assignPlanUserAbb, int isUserOnline, String lastSeen,
                                     String jobTitle, String employeeIsPresentTodayText,
                                     int assignPlanUserPrimeId, int assignPlanUserAccountId,
                                     String assignPlanUserSubAccountType) {
        this.assignPlanPeopleId = assignPlanPeopleId;
        this.isCreator = isCreator;
        this.assignPlanUserName = assignPlanUserName;
        this.assignPlanUserHasImage = assignPlanUserHasImage;
        this.assignPlanUserImageLink = assignPlanUserImageLink;
        this.assignPlanUserAbb = assignPlanUserAbb;
        this.isUserOnline = isUserOnline;
        this.lastSeen = lastSeen;
        this.jobTitle = jobTitle;
        this.employeeIsPresentTodayText = employeeIsPresentTodayText;
        this.assignPlanUserPrimeId = assignPlanUserPrimeId;
        this.assignPlanUserAccountId = assignPlanUserAccountId;
        this.assignPlanUserSubAccountType = assignPlanUserSubAccountType;
    }

    public int getAssignPlanPeopleId() {
        return assignPlanPeopleId;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public String getAssignPlanUserName() {
        return assignPlanUserName;
    }

    public int getAssignPlanUserHasImage() {
        return assignPlanUserHasImage;
    }

    public String getAssignPlanUserImageLink() {
        return assignPlanUserImageLink;
    }

    public String getAssignPlanUserAbb() {
        return assignPlanUserAbb;
    }

    public int getIsUserOnline() {
        return isUserOnline;
    }

    public String getLastSeen() {
        return lastSeen;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public String getEmployeeIsPresentTodayText() {
        return employeeIsPresentTodayText;
    }

    public int getAssignPlanUserPrimeId() {
        return assignPlanUserPrimeId;
    }

    public int getAssignPlanUserAccountId() {
        return assignPlanUserAccountId;
    }

    public String getAssignPlanUserSubAccountType() {
        return assignPlanUserSubAccountType;
    }
}
