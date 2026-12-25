package in.thinktek.aayaa.model;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ResultsExamStudentModel {
    @SerializedName("1")
    private final int resultId;
    @SerializedName("2")
    private final String resultTitle;
    @SerializedName("3")
    private final int resultIsMain;
    @SerializedName("4")
    private final double resultOverall;
    @SerializedName("5")
    private final String mainExamName;
    @SerializedName("6")
    private final String rank;
    @SerializedName("7")
    private final String passingMarks;
    @SerializedName("8")
    private final String maximumMarks;
    @SerializedName("9")
    private final int isPending;
    @SerializedName("a")
    private final String examDate;
    @SerializedName("b")
    private final String resultDate;
    @SerializedName("c")
    private final String numberOfStudents;
    @SerializedName("d")
    private final String allPapersChecked;
    @SerializedName("e")
    private final String numberOfPapers;
    @SerializedName("f")
    private final String subjectName;
    @SerializedName("g")
    private final int teacherHasCommented;
    @SerializedName("h")
    private final String teacherComment;
    @SerializedName("i")
    private final String teacherName;

    public ResultsExamStudentModel(int resultId, String resultTitle, int resultIsMain, double resultOverall,
                                   String mainExamName, String rank, String passingMarks, String maximumMarks,
                                   int isPending, String examDate, String resultDate, String numberOfStudents,
                                   String allPapersChecked, String numberOfPapers, String subjectName,
                                   int teacherHasCommented, String teacherComment, String teacherName) {
        this.resultId = resultId;
        this.resultTitle = resultTitle;
        this.resultIsMain = resultIsMain;
        this.resultOverall = resultOverall;
        this.mainExamName = mainExamName;
        this.rank = rank;
        this.passingMarks = passingMarks;
        this.maximumMarks = maximumMarks;
        this.isPending = isPending;
        this.examDate = examDate;
        this.resultDate = resultDate;
        this.numberOfStudents = numberOfStudents;
        this.allPapersChecked = allPapersChecked;
        this.numberOfPapers = numberOfPapers;
        this.subjectName = subjectName;
        this.teacherHasCommented = teacherHasCommented;
        this.teacherComment = teacherComment;
        this.teacherName = teacherName;
    }

    public int getResultId() {
        return resultId;
    }

    public String getResultTitle() {
        return resultTitle;
    }

    public int getResultIsMain() {
        return resultIsMain;
    }

    public double getResultOverall() {
        return resultOverall;
    }

    public String getMainExamName() {
        return mainExamName;
    }

    public String getRank() {
        return rank;
    }

    public String getPassingMarks() {
        return passingMarks;
    }

    public String getMaximumMarks() {
        return maximumMarks;
    }

    public int getIsPending() {
        return isPending;
    }

    public String getExamDate() {
        return examDate;
    }

    public String getResultDate() {
        return resultDate;
    }

    public String getNumberOfStudents() {
        return numberOfStudents;
    }

    public String getAllPapersChecked() {
        return allPapersChecked;
    }

    public String getNumberOfPapers() {
        return numberOfPapers;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public int getTeacherHasCommented() {
        return teacherHasCommented;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public String getTeacherName() {
        return teacherName;
    }
}
