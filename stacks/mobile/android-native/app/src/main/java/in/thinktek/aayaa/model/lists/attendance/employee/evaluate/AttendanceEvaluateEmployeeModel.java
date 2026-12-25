package in.thinktek.aayaa.model.lists.attendance.employee.evaluate;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceEvaluateEmployeeModel {

    @SerializedName("1")
    private final int totalOverall;
    @SerializedName("2")
    private final int totalOverallEmployeeAttendance;
    @SerializedName("3")
    private final double totalOverallEmployeeAttendancePercentage;
    @SerializedName("4")
    private final double totalOverallSchoolAttendancePercentage;

    public AttendanceEvaluateEmployeeModel(int totalOverall, int totalOverallEmployeeAttendance,
                                           double totalOverallEmployeeAttendancePercentage,
                                           double totalOverallSchoolAttendancePercentage) {
        this.totalOverall = totalOverall;
        this.totalOverallEmployeeAttendance = totalOverallEmployeeAttendance;
        this.totalOverallEmployeeAttendancePercentage = totalOverallEmployeeAttendancePercentage;
        this.totalOverallSchoolAttendancePercentage = totalOverallSchoolAttendancePercentage;
    }

    public int getTotalOverall() {
        return totalOverall;
    }

    public int getTotalOverallEmployeeAttendance() {
        return totalOverallEmployeeAttendance;
    }

    public double getTotalOverallEmployeeAttendancePercentage() {
        return totalOverallEmployeeAttendancePercentage;
    }

    public double getTotalOverallSchoolAttendancePercentage() {
        return totalOverallSchoolAttendancePercentage;
    }
}
