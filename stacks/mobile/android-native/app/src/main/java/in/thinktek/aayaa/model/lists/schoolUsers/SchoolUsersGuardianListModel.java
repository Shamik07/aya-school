package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersGuardianListModel {
    @SerializedName("1")
    private final int guardianId;
    @SerializedName("2")
    private final String guardianHeaderType;
    @SerializedName("3")
    private final String guardianName;
    @SerializedName("4")
    private final int guardianHasImage;
    @SerializedName("5")
    private final String guardianImage;
    @SerializedName("6")
    private final String guardianAbb;
    @SerializedName("7")
    private final int studentRollNumber;
    @SerializedName("8")
    private final String guardianUserSubAccountType;
    @SerializedName("9")
    private final String guardianPhoneNumber;
    @SerializedName("a")
    private final String className;
    @SerializedName("b")
    private final String divisionName;
    @SerializedName("c")
    private final String divisionAbb;
    @SerializedName("d")
    private final String studentName;
    @SerializedName("e")
    private final String studentUserSubAccountType;
    @SerializedName("f")
    private final int studentId;

    public SchoolUsersGuardianListModel(int guardianId, String guardianHeaderType, String guardianName,
                                        int guardianHasImage, String guardianImage, String guardianAbb,
                                        int studentRollNumber, String guardianUserSubAccountType,
                                        String guardianPhoneNumber, String className, String divisionName,
                                        String divisionAbb, String studentName, String studentUserSubAccountType,
                                        int studentId) {
        this.guardianId = guardianId;
        this.guardianHeaderType = guardianHeaderType;
        this.guardianName = guardianName;
        this.guardianHasImage = guardianHasImage;
        this.guardianImage = guardianImage;
        this.guardianAbb = guardianAbb;
        this.studentRollNumber = studentRollNumber;
        this.guardianUserSubAccountType = guardianUserSubAccountType;
        this.guardianPhoneNumber = guardianPhoneNumber;
        this.className = className;
        this.divisionName = divisionName;
        this.divisionAbb = divisionAbb;
        this.studentName = studentName;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.studentId = studentId;
    }

    public int getGuardianId() {
        return guardianId;
    }

    public String getGuardianHeaderType() {
        return guardianHeaderType;
    }

    public String getGuardianName() {
        return guardianName;
    }

    public int getGuardianHasImage() {
        return guardianHasImage;
    }

    public String getGuardianImage() {
        return guardianImage;
    }

    public String getGuardianAbb() {
        return guardianAbb;
    }

    public int getStudentRollNumber() {
        return studentRollNumber;
    }

    public String getGuardianUserSubAccountType() {
        return guardianUserSubAccountType;
    }

    public String getGuardianPhoneNumber() {
        return guardianPhoneNumber;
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

    public String getStudentName() {
        return studentName;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public int getStudentId() {
        return studentId;
    }
}
