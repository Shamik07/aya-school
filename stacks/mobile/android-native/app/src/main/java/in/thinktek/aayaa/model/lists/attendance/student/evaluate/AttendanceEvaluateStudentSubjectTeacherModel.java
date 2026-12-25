package in.thinktek.aayaa.model.lists.attendance.student.evaluate;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceEvaluateStudentSubjectTeacherModel {

    @SerializedName("1")
    private final int totalSubject;
    @SerializedName("2")
    private final int totalSubjectStudentAttendance;
    @SerializedName("3")
    private final double totalSubjectStudentAttendancePercentage;
    @SerializedName("4")
    private final double totalSubjectDivisionAttendancePercentage;
    @SerializedName("5")
    private final double totalSubjectClassAttendancePercentage;
    @SerializedName("6")
    private final String subjectTitle;
    @SerializedName("7")
    private final String teacherName;
    @SerializedName("8")
    private final int teacherHasImage;
    @SerializedName("9")
    private final String teacherAbb;
    @SerializedName("a")
    private final String teacherImageLink;
    @SerializedName("b")
    private final int teacherId;
    @SerializedName("c")
    private final int teacherUserPrimeId;
    @SerializedName("d")
    private final String teacherUserSubAccountType;
    @SerializedName("e")
    private final String studentFirstName;
    @SerializedName("f")
    private final String studentUserSubAccountType;

    public AttendanceEvaluateStudentSubjectTeacherModel(int totalSubject, int totalSubjectStudentAttendance,
                                                        double totalSubjectStudentAttendancePercentage, double totalSubjectDivisionAttendancePercentage,
                                                        double totalSubjectClassAttendancePercentage, String subjectTitle, String teacherName,
                                                        int teacherHasImage, String teacherAbb, String teacherImageLink, int teacherId,
                                                        int teacherUserPrimeId, String teacherUserSubAccountType,
                                                        String studentFirstName, String studentUserSubAccountType) {
        this.totalSubject = totalSubject;
        this.totalSubjectStudentAttendance = totalSubjectStudentAttendance;
        this.totalSubjectStudentAttendancePercentage = totalSubjectStudentAttendancePercentage;
        this.totalSubjectDivisionAttendancePercentage = totalSubjectDivisionAttendancePercentage;
        this.totalSubjectClassAttendancePercentage = totalSubjectClassAttendancePercentage;
        this.subjectTitle = subjectTitle;
        this.teacherName = teacherName;
        this.teacherHasImage = teacherHasImage;
        this.teacherAbb = teacherAbb;
        this.teacherImageLink = teacherImageLink;
        this.teacherId = teacherId;
        this.teacherUserPrimeId = teacherUserPrimeId;
        this.teacherUserSubAccountType = teacherUserSubAccountType;
        this.studentFirstName = studentFirstName;
        this.studentUserSubAccountType = studentUserSubAccountType;
    }

    public int getTotalSubject() {
        return totalSubject;
    }

    public int getTotalSubjectStudentAttendance() {
        return totalSubjectStudentAttendance;
    }

    public double getTotalSubjectStudentAttendancePercentage() {
        return totalSubjectStudentAttendancePercentage;
    }

    public double getTotalSubjectDivisionAttendancePercentage() {
        return totalSubjectDivisionAttendancePercentage;
    }

    public double getTotalSubjectClassAttendancePercentage() {
        return totalSubjectClassAttendancePercentage;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public int getTeacherUserPrimeId() {
        return teacherUserPrimeId;
    }

    public String getTeacherUserSubAccountType() {
        return teacherUserSubAccountType;
    }

    public String getStudentFirstName() {
        return studentFirstName;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }
}
