package in.thinktek.aayaa.model.lists.attendance.list;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceDailyEmployeeListModel {

    @SerializedName("1")
    private final String employeeDayAttendance1;
    @SerializedName("2")
    private final String employeeDayAttendance2;
    @SerializedName("3")
    private final String employeeDayAttendance3;
    @SerializedName("4")
    private final String employeeDayAttendance4;
    @SerializedName("5")
    private final String employeeDayAttendance5;
    @SerializedName("6")
    private final String employeeDayAttendance6;
    @SerializedName("7")
    private final String employeeDayAttendance7;
    @SerializedName("8")
    private final String employeeDayAttendance8;
    @SerializedName("9")
    private final String employeeDayAttendance9;
    @SerializedName("a")
    private final String employeeDayAttendance10;

    @SerializedName("b")
    private final int employeeDayTag1;
    @SerializedName("c")
    private final int employeeDayTag2;
    @SerializedName("d")
    private final int employeeDayTag3;
    @SerializedName("e")
    private final int employeeDayTag4;
    @SerializedName("f")
    private final int employeeDayTag5;
    @SerializedName("g")
    private final int employeeDayTag6;
    @SerializedName("h")
    private final int employeeDayTag7;
    @SerializedName("i")
    private final int employeeDayTag8;
    @SerializedName("j")
    private final int employeeDayTag9;
    @SerializedName("k")
    private final int employeeDayTag10;

    @SerializedName("l")
    private final String employeeUserName;
    @SerializedName("m")
    private final String employeeUserAbb;
    @SerializedName("n")
    private final int employeeUserHasImage;
    @SerializedName("o")
    private final String employeeUserImageLink;
    @SerializedName("p")
    private final String employeeUserSubAccountType;
    @SerializedName("q")
    private final int employeeIsExpected;
    @SerializedName("r")
    private final String employeeJobTitle;
    @SerializedName("s")
    private final int employeeListDailyAttendanceId;
    @SerializedName("t")
    private final int attendanceTaken;
    @SerializedName("u")
    private final int employeeIsPresent;
    @SerializedName("v")
    private final String shiftStartFinal;
    @SerializedName("w")
    private final int userIsOnline;

    @SerializedName("x")
    private final int isExpired;
    @SerializedName("y")
    private final int isPending;
    @SerializedName("z")
    private final int isLive;
    @SerializedName("0")
    private final int isLate;

    public AttendanceDailyEmployeeListModel(String employeeDayAttendance1, String employeeDayAttendance2,
                                            String employeeDayAttendance3, String employeeDayAttendance4,
                                            String employeeDayAttendance5, String employeeDayAttendance6,
                                            String employeeDayAttendance7, String employeeDayAttendance8,
                                            String employeeDayAttendance9, String employeeDayAttendance10,
                                            int employeeDayTag1, int employeeDayTag2, int employeeDayTag3,
                                            int employeeDayTag4, int employeeDayTag5, int employeeDayTag6,
                                            int employeeDayTag7, int employeeDayTag8, int employeeDayTag9,
                                            int employeeDayTag10, String employeeUserName, String employeeUserAbb,
                                            int employeeUserHasImage, String employeeUserImageLink,
                                            String employeeUserSubAccountType, int employeeIsExpected,
                                            String employeeJobTitle, int employeeListDailyAttendanceId,
                                            int attendanceTaken, int employeeIsPresent,
                                            String shiftStartFinal,int userIsOnline,
                                            int isExpired,int isPending,int isLive,
                                            int isLate) {
        this.employeeDayAttendance1 = employeeDayAttendance1;
        this.employeeDayAttendance2 = employeeDayAttendance2;
        this.employeeDayAttendance3 = employeeDayAttendance3;
        this.employeeDayAttendance4 = employeeDayAttendance4;
        this.employeeDayAttendance5 = employeeDayAttendance5;
        this.employeeDayAttendance6 = employeeDayAttendance6;
        this.employeeDayAttendance7 = employeeDayAttendance7;
        this.employeeDayAttendance8 = employeeDayAttendance8;
        this.employeeDayAttendance9 = employeeDayAttendance9;
        this.employeeDayAttendance10 = employeeDayAttendance10;
        this.employeeDayTag1 = employeeDayTag1;
        this.employeeDayTag2 = employeeDayTag2;
        this.employeeDayTag3 = employeeDayTag3;
        this.employeeDayTag4 = employeeDayTag4;
        this.employeeDayTag5 = employeeDayTag5;
        this.employeeDayTag6 = employeeDayTag6;
        this.employeeDayTag7 = employeeDayTag7;
        this.employeeDayTag8 = employeeDayTag8;
        this.employeeDayTag9 = employeeDayTag9;
        this.employeeDayTag10 = employeeDayTag10;
        this.employeeUserName = employeeUserName;
        this.employeeUserAbb = employeeUserAbb;
        this.employeeUserHasImage = employeeUserHasImage;
        this.employeeUserImageLink = employeeUserImageLink;
        this.employeeUserSubAccountType = employeeUserSubAccountType;
        this.employeeIsExpected = employeeIsExpected;
        this.employeeJobTitle = employeeJobTitle;
        this.employeeListDailyAttendanceId = employeeListDailyAttendanceId;
        this.attendanceTaken = attendanceTaken;
        this.employeeIsPresent = employeeIsPresent;
        this.shiftStartFinal = shiftStartFinal;
        this.userIsOnline = userIsOnline;
        this.isExpired = isExpired;
        this.isPending = isPending;
        this.isLive = isLive;
        this.isLate = isLate;
    }

    public String getEmployeeDayAttendance1() {
        return employeeDayAttendance1;
    }

    public String getEmployeeDayAttendance2() {
        return employeeDayAttendance2;
    }

    public String getEmployeeDayAttendance3() {
        return employeeDayAttendance3;
    }

    public String getEmployeeDayAttendance4() {
        return employeeDayAttendance4;
    }

    public String getEmployeeDayAttendance5() {
        return employeeDayAttendance5;
    }

    public String getEmployeeDayAttendance6() {
        return employeeDayAttendance6;
    }

    public String getEmployeeDayAttendance7() {
        return employeeDayAttendance7;
    }

    public String getEmployeeDayAttendance8() {
        return employeeDayAttendance8;
    }

    public String getEmployeeDayAttendance9() {
        return employeeDayAttendance9;
    }

    public String getEmployeeDayAttendance10() {
        return employeeDayAttendance10;
    }

    public int getEmployeeDayTag1() {
        return employeeDayTag1;
    }

    public int getEmployeeDayTag2() {
        return employeeDayTag2;
    }

    public int getEmployeeDayTag3() {
        return employeeDayTag3;
    }

    public int getEmployeeDayTag4() {
        return employeeDayTag4;
    }

    public int getEmployeeDayTag5() {
        return employeeDayTag5;
    }

    public int getEmployeeDayTag6() {
        return employeeDayTag6;
    }

    public int getEmployeeDayTag7() {
        return employeeDayTag7;
    }

    public int getEmployeeDayTag8() {
        return employeeDayTag8;
    }

    public int getEmployeeDayTag9() {
        return employeeDayTag9;
    }

    public int getEmployeeDayTag10() {
        return employeeDayTag10;
    }

    public String getEmployeeUserName() {
        return employeeUserName;
    }

    public String getEmployeeUserAbb() {
        return employeeUserAbb;
    }

    public int getEmployeeUserHasImage() {
        return employeeUserHasImage;
    }

    public String getEmployeeUserImageLink() {
        return employeeUserImageLink;
    }

    public String getEmployeeUserSubAccountType() {
        return employeeUserSubAccountType;
    }

    public int getEmployeeIsExpected() {
        return employeeIsExpected;
    }

    public String getEmployeeJobTitle() {
        return employeeJobTitle;
    }

    public int getEmployeeListDailyAttendanceId() {
        return employeeListDailyAttendanceId;
    }

    public int getAttendanceTaken() {
        return attendanceTaken;
    }

    public int getEmployeeIsPresent() {
        return employeeIsPresent;
    }

    public String getShiftStartFinal() {
        return shiftStartFinal;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public int getIsExpired() {
        return isExpired;
    }

    public int getIsPending() {
        return isPending;
    }

    public int getIsLive() {
        return isLive;
    }

    public int getIsLate() {
        return isLate;
    }
}
