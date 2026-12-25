package in.thinktek.aayaa.model.lists.evaluate.student;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class StudentFeedbackOverallEvaluationModel {
    @SerializedName("1")
    private final int total;
    @SerializedName("2")
    private final int totalYes;
    @SerializedName("3")
    private final double divisionFeedbackResultAveragePercentage;
    @SerializedName("4")
    private final double studentFeedbackResultPercentage;
    @SerializedName("5")
    private final String header;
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
    private final int totalNumberOfStudentDoubtsAsked;
    @SerializedName("f")
    private final int totalNumberOfDivisionDoubtsAsked;

    public StudentFeedbackOverallEvaluationModel(int total, int totalYes, double divisionFeedbackResultAveragePercentage,
                                                 double studentFeedbackResultPercentage, String header, String subjectTitle,
                                                 String teacherName, int teacherHasImage, String teacherAbb, String teacherImageLink,
                                                 int teacherId, int teacherUserPrimeId, String teacherUserSubAccountType,
                                                 int totalNumberOfStudentDoubtsAsked, int totalNumberOfDivisionDoubtsAsked) {
        this.total = total;
        this.totalYes = totalYes;
        this.divisionFeedbackResultAveragePercentage = divisionFeedbackResultAveragePercentage;
        this.studentFeedbackResultPercentage = studentFeedbackResultPercentage;
        this.header = header;
        this.subjectTitle = subjectTitle;
        this.teacherName = teacherName;
        this.teacherHasImage = teacherHasImage;
        this.teacherAbb = teacherAbb;
        this.teacherImageLink = teacherImageLink;
        this.teacherId = teacherId;
        this.teacherUserPrimeId = teacherUserPrimeId;
        this.teacherUserSubAccountType = teacherUserSubAccountType;
        this.totalNumberOfStudentDoubtsAsked = totalNumberOfStudentDoubtsAsked;
        this.totalNumberOfDivisionDoubtsAsked = totalNumberOfDivisionDoubtsAsked;
    }

    public int getTotal() {
        return total;
    }

    public int getTotalYes() {
        return totalYes;
    }

    public double getDivisionFeedbackResultAveragePercentage() {
        return divisionFeedbackResultAveragePercentage;
    }

    public double getStudentFeedbackResultPercentage() {
        return studentFeedbackResultPercentage;
    }

    public String getHeader() {
        return header;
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

    public int getTotalNumberOfStudentDoubtsAsked() {
        return totalNumberOfStudentDoubtsAsked;
    }

    public int getTotalNumberOfDivisionDoubtsAsked() {
        return totalNumberOfDivisionDoubtsAsked;
    }
}