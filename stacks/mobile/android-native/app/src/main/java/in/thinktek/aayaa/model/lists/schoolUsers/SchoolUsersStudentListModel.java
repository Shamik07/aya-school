package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersStudentListModel {
    @SerializedName("1")
    private final int studentId;
    @SerializedName("2")
    private final String studentHeaderType;
    @SerializedName("3")
    private final String studentName;
    @SerializedName("4")
    private final int studentHasImage;
    @SerializedName("5")
    private final String studentImage;
    @SerializedName("6")
    private final String studentAbb;
    @SerializedName("7")
    private final int studentRollNumber;
    @SerializedName("8")
    private final String studentUserSubAccountType;
    @SerializedName("9")
    private final String studentPhoneNumber;
    @SerializedName("a")
    private final String className;
    @SerializedName("b")
    private final String divisionName;
    @SerializedName("c")
    private final String divisionAbb;

    @SerializedName("d")
    private final int studentLevel;
    @SerializedName("e")
    private final int studentAverage;
    @SerializedName("f")
    private final int autoSet;

    public SchoolUsersStudentListModel(int studentId, String studentHeaderType, String studentName,
                                       int studentHasImage, String studentImage, String studentAbb,
                                       int studentRollNumber, String studentUserSubAccountType,
                                       String studentPhoneNumber, String className, String divisionName,
                                       String divisionAbb, int studentLevel, int studentAverage,
                                       int autoSet) {
        this.studentId = studentId;
        this.studentHeaderType = studentHeaderType;
        this.studentName = studentName;
        this.studentHasImage = studentHasImage;
        this.studentImage = studentImage;
        this.studentAbb = studentAbb;
        this.studentRollNumber = studentRollNumber;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.studentPhoneNumber = studentPhoneNumber;
        this.className = className;
        this.divisionName = divisionName;
        this.divisionAbb = divisionAbb;
        this.studentLevel = studentLevel;
        this.studentAverage = studentAverage;
        this.autoSet = autoSet;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentHeaderType() {
        return studentHeaderType;
    }

    public String getStudentName() {
        return studentName;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public String getStudentImage() {
        return studentImage;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public int getStudentRollNumber() {
        return studentRollNumber;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public String getStudentPhoneNumber() {
        return studentPhoneNumber;
    }

    public String getClassName() {
        return className;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }

    public int getStudentLevel() {
        return studentLevel;
    }

    public int getStudentAverage() {
        return studentAverage;
    }

    public int getAutoSet() {
        return autoSet;
    }
}
