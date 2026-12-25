package in.thinktek.aayaa.model.lists.examSection.list.examMain;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResultMainExamStudentsListObjectModel {
    @SerializedName("0")
    private final List<ResultMainExamStudentsListModel> listOfResultMainExamStudentsListModel;

    @SerializedName("1")
    private final int canEdit;
    @SerializedName("2")
    private final double examPassingScore;
    @SerializedName("3")
    private final double examAverageScore;
    @SerializedName("4")
    private final int examResultsUploaded;
    @SerializedName("5")
    private final double examHighestScore;
    @SerializedName("6")
    private final double examLowestScore;

    @SerializedName("7")
    private final String teacherName;
    @SerializedName("8")
    private final int teacherHasImage;
    @SerializedName("9")
    private final String teacherImageLink;
    @SerializedName("a")
    private final String teacherAbb;

    public ResultMainExamStudentsListObjectModel(List<ResultMainExamStudentsListModel> listOfResultMainExamStudentsListModel,
                                                 int canEdit, double examPassingScore, double examAverageScore,
                                                 int examResultsUploaded, double examHighestScore,
                                                 double examLowestScore, String teacherName, int teacherHasImage,
                                                 String teacherImageLink, String teacherAbb) {
        this.listOfResultMainExamStudentsListModel = listOfResultMainExamStudentsListModel;
        this.canEdit = canEdit;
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

    public List<ResultMainExamStudentsListModel> getListOfResultMainExamStudentsListModel() {
        return listOfResultMainExamStudentsListModel;
    }

    public int getCanEdit() {
        return canEdit;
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
