package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class EmployeeSubordinatesModel {
    @SerializedName("1")
    private final int assignSubordinateId;
    @SerializedName("2")
    private final String employeeName;
    @SerializedName("3")
    private final String employeeJobTitle;
    @SerializedName("4")
    private final int employeeHasImage;
    @SerializedName("5")
    private final String employeeImageLink;
    @SerializedName("6")
    private final String employeeAbb;
    @SerializedName("7")
    private final String employeeUserSubAccountType;
    @SerializedName("8")
    private final int employeeUserIsOnline;
    @SerializedName("9")
    private final String employeeAttendanceTodayText;

    public EmployeeSubordinatesModel(int assignSubordinateId, String employeeName,
                                     String employeeJobTitle, int employeeHasImage,
                                     String employeeImageLink, String employeeAbb,
                                     String employeeUserSubAccountType, int employeeUserIsOnline,
                                     String employeeAttendanceTodayText) {
        this.assignSubordinateId = assignSubordinateId;
        this.employeeName = employeeName;
        this.employeeJobTitle = employeeJobTitle;
        this.employeeHasImage = employeeHasImage;
        this.employeeImageLink = employeeImageLink;
        this.employeeAbb = employeeAbb;
        this.employeeUserSubAccountType = employeeUserSubAccountType;
        this.employeeUserIsOnline = employeeUserIsOnline;
        this.employeeAttendanceTodayText = employeeAttendanceTodayText;
    }

    public int getAssignSubordinateId() {
        return assignSubordinateId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getEmployeeJobTitle() {
        return employeeJobTitle;
    }

    public int getEmployeeHasImage() {
        return employeeHasImage;
    }

    public String getEmployeeImageLink() {
        return employeeImageLink;
    }

    public String getEmployeeAbb() {
        return employeeAbb;
    }

    public String getEmployeeUserSubAccountType() {
        return employeeUserSubAccountType;
    }

    public int getEmployeeUserIsOnline() {
        return employeeUserIsOnline;
    }

    public String getEmployeeAttendanceTodayText() {
        return employeeAttendanceTodayText;
    }
}
