package in.thinktek.aayaa.model.lists.examSection.list.examPracticeStudents;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamPracticeResultListOfStudentsModel {
    @SerializedName("1")
    private final int examPracticeResultId;
    @SerializedName("2")
    private final String schoolTitle;
    @SerializedName("3")
    private final String studentName;

    @SerializedName("4")
    private final int studentHasImage;
    @SerializedName("5")
    private final String studentImageLink;
    @SerializedName("6")
    private final String studentAbb;
    @SerializedName("7")
    private final String rank;


    @SerializedName("8")
    private final double marksScored;
    @SerializedName("9")
    private final int resultUploaded;

    @SerializedName("a")
    private final int teacherHasCommented;
    @SerializedName("b")
    private final String teacherCommentTitle;
    @SerializedName("c")
    private final String teacherCommentDescription;

    @SerializedName("d")
    private final int studentAnswerUploaded;
    @SerializedName("e")
    private final int studentId;
    @SerializedName("f")
    private final String studentUserSubAccountType;

    public ExamPracticeResultListOfStudentsModel(int examPracticeResultId, String schoolTitle,
                                                 String studentName, int studentHasImage,
                                                 String studentImageLink, String studentAbb, String rank,
                                                 double marksScored, int resultUploaded,
                                                 int teacherHasCommented, String teacherCommentTitle,
                                                 String teacherCommentDescription,
                                                 int studentAnswerUploaded, int studentId,
                                                 String studentUserSubAccountType) {
        this.examPracticeResultId = examPracticeResultId;
        this.schoolTitle = schoolTitle;
        this.studentName = studentName;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.studentAbb = studentAbb;
        this.rank = rank;
        this.marksScored = marksScored;
        this.resultUploaded = resultUploaded;
        this.teacherHasCommented = teacherHasCommented;
        this.teacherCommentTitle = teacherCommentTitle;
        this.teacherCommentDescription = teacherCommentDescription;
        this.studentAnswerUploaded = studentAnswerUploaded;
        this.studentId = studentId;
        this.studentUserSubAccountType = studentUserSubAccountType;
    }

    public int getExamPracticeResultId() {
        return examPracticeResultId;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public String getStudentName() {
        return studentName;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public String getRank() {
        return rank;
    }

    public double getMarksScored() {
        return marksScored;
    }

    public int getResultUploaded() {
        return resultUploaded;
    }

    public int getTeacherHasCommented() {
        return teacherHasCommented;
    }

    public String getTeacherCommentTitle() {
        return teacherCommentTitle;
    }

    public String getTeacherCommentDescription() {
        return teacherCommentDescription;
    }

    public int getStudentAnswerUploaded() {
        return studentAnswerUploaded;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }
}

