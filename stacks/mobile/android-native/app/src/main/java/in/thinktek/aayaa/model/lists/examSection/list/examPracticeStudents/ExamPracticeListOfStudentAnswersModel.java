package in.thinktek.aayaa.model.lists.examSection.list.examPracticeStudents;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ExamPracticeListOfStudentAnswersModel {
    @SerializedName("1")
    private final int examPracticeStudentSubmissionImageId;
    @SerializedName("2")
    private final int marksSet;
    @SerializedName("3")
    private final String marks;
    @SerializedName("4")
    private final String studentImageLink;
    @SerializedName("5")
    private final String teacherImageLink;

    public ExamPracticeListOfStudentAnswersModel(int examPracticeStudentSubmissionImageId, int marksSet, String marks,
                                                 String studentImageLink, String teacherImageLink) {
        this.examPracticeStudentSubmissionImageId = examPracticeStudentSubmissionImageId;
        this.marksSet = marksSet;
        this.marks = marks;
        this.studentImageLink = studentImageLink;
        this.teacherImageLink = teacherImageLink;
    }

    public int getExamPracticeStudentSubmissionImageId() {
        return examPracticeStudentSubmissionImageId;
    }

    public int getMarksSet() {
        return marksSet;
    }

    public String getMarks() {
        return marks;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }
}
