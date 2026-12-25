package in.thinktek.aayaa.model.lists.attendance.student.evaluate;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceEvaluateStudentOverallModel {

    @SerializedName("1")
    private final int totalOverall;
    @SerializedName("2")
    private final int totalOverallStudentAttendance;
    @SerializedName("3")
    private final double totalOverallStudentAttendancePercentage;
    @SerializedName("4")
    private final double totalOverallDivisionAttendancePercentage;
    @SerializedName("5")
    private final double totalOverallClassAttendancePercentage;
    @SerializedName("6")
    private final double totalOverallSchoolAttendancePercentage;
    @SerializedName("7")
    private final String studentFirstName;
    @SerializedName("8")
    private final String studentUserSubAccountType;

    public AttendanceEvaluateStudentOverallModel(int totalOverall, int totalOverallStudentAttendance,
                                                 double totalOverallStudentAttendancePercentage, double totalOverallDivisionAttendancePercentage,
                                                 double totalOverallClassAttendancePercentage, double totalOverallSchoolAttendancePercentage,
                                                 String studentFirstName, String studentUserSubAccountType) {
        this.totalOverall = totalOverall;
        this.totalOverallStudentAttendance = totalOverallStudentAttendance;
        this.totalOverallStudentAttendancePercentage = totalOverallStudentAttendancePercentage;
        this.totalOverallDivisionAttendancePercentage = totalOverallDivisionAttendancePercentage;
        this.totalOverallClassAttendancePercentage = totalOverallClassAttendancePercentage;
        this.totalOverallSchoolAttendancePercentage = totalOverallSchoolAttendancePercentage;
        this.studentFirstName = studentFirstName;
        this.studentUserSubAccountType = studentUserSubAccountType;
    }

    public int getTotalOverall() {
        return totalOverall;
    }

    public int getTotalOverallStudentAttendance() {
        return totalOverallStudentAttendance;
    }

    public double getTotalOverallStudentAttendancePercentage() {
        return totalOverallStudentAttendancePercentage;
    }

    public double getTotalOverallDivisionAttendancePercentage() {
        return totalOverallDivisionAttendancePercentage;
    }

    public double getTotalOverallClassAttendancePercentage() {
        return totalOverallClassAttendancePercentage;
    }

    public double getTotalOverallSchoolAttendancePercentage() {
        return totalOverallSchoolAttendancePercentage;
    }

    public String getStudentFirstName() {
        return studentFirstName;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }
}
