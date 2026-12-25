package in.thinktek.aayaa.model.lists.examSection.list.exam;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResultExamStudentsListObjectModel {
    @SerializedName("0")
    private final List<ResultExamStudentsListModel> listOfResultExamStudentsListModel;

    @SerializedName("1")
    private final int canEdit;
    @SerializedName("2")
    private final int examMaxScore;
    @SerializedName("3")
    private final double examPassingScore;
    @SerializedName("4")
    private final double examAverageScore;
    @SerializedName("5")
    private final int examResultsUploaded;
    @SerializedName("6")
    private final double examHighestScore;
    @SerializedName("7")
    private final double examLowestScore;

    @SerializedName("8")
    private final String teacherName;
    @SerializedName("9")
    private final int teacherHasImage;
    @SerializedName("a")
    private final String teacherImageLink;
    @SerializedName("b")
    private final String teacherAbb;

    public ResultExamStudentsListObjectModel(List<ResultExamStudentsListModel> listOfResultExamStudentsListModel,
                                             int canEdit, int examMaxScore, double examPassingScore,
                                             double examAverageScore, int examResultsUploaded,
                                             double examHighestScore, double examLowestScore, String teacherName,
                                             int teacherHasImage, String teacherImageLink, String teacherAbb) {
        this.listOfResultExamStudentsListModel = listOfResultExamStudentsListModel;
        this.canEdit = canEdit;
        this.examMaxScore = examMaxScore;
        this.examPassingScore = examPassingScore;
        this.examAverageScore = examAverageScore;
        this.examResultsUploaded = examResultsUploaded;
        this.examHighestScore = examHighestScore;
        this.examLowestScore = examLowestScore;
        this.teacherName = teacherName;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.teacherAbb = teacherAbb;
    }

    public List<ResultExamStudentsListModel> getListOfResultExamStudentsListModel() {
        return listOfResultExamStudentsListModel;
    }

    public int getCanEdit() {
        return canEdit;
    }

    public int getExamMaxScore() {
        return examMaxScore;
    }

    public double getExamPassingScore() {
        return examPassingScore;
    }

    public double getExamAverageScore() {
        return examAverageScore;
    }

    public int getExamResultsUploaded() {
        return examResultsUploaded;
    }

    public double getExamHighestScore() {
        return examHighestScore;
    }

    public double getExamLowestScore() {
        return examLowestScore;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }
}
