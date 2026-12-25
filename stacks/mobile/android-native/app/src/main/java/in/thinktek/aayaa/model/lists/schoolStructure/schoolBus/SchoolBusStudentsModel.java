package in.thinktek.aayaa.model.lists.schoolStructure.schoolBus;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class SchoolBusStudentsModel {
    @SerializedName("1")
    private final int studentId;
    @SerializedName("2")
    private final int isOnline;
    @SerializedName("3")
    private final String studentUserName;
    @SerializedName("4")
    private final int studentUserHasImage;
    @SerializedName("5")
    private final String studentUserImageLink;
    @SerializedName("6")
    private final String studentUserAbb;
    @SerializedName("7")
    private final String className;
    @SerializedName("8")
    private final String divisionName;
    @SerializedName("9")
    private final String studentAddress;
    @SerializedName("a")
    private final int studentAttendance;
    @SerializedName("b")
    private final String studentUserSubAccountType;


    public SchoolBusStudentsModel(int studentId, int isOnline, String studentUserName,
                                  int studentUserHasImage, String studentUserImageLink,
                                  String studentUserAbb, String className, String divisionName,
                                  String studentAddress, int studentAttendance,
                                  String studentUserSubAccountType) {
        this.studentId = studentId;
        this.isOnline = isOnline;
        this.studentUserName = studentUserName;
        this.studentUserHasImage = studentUserHasImage;
        this.studentUserImageLink = studentUserImageLink;
        this.studentUserAbb = studentUserAbb;
        this.className = className;
        this.divisionName = divisionName;
        this.studentAddress = studentAddress;
        this.studentAttendance = studentAttendance;
        this.studentUserSubAccountType = studentUserSubAccountType;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getIsOnline() {
        return isOnline;
    }

    public String getStudentUserName() {
        return studentUserName;
    }

    public int getStudentUserHasImage() {
        return studentUserHasImage;
    }

    public String getStudentUserImageLink() {
        return studentUserImageLink;
    }

    public String getStudentUserAbb() {
        return studentUserAbb;
    }

    public String getClassName() {
        return className;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public String getStudentAddress() {
        return studentAddress;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public int getStudentAttendance() {
        return studentAttendance;
    }
}
