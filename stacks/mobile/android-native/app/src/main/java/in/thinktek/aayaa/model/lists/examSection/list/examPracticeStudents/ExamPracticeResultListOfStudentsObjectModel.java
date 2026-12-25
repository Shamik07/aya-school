package in.thinktek.aayaa.model.lists.examSection.list.examPracticeStudents;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamPracticeResultListOfStudentsObjectModel {
    @SerializedName("0")
    private final List<ExamPracticeResultListOfStudentsModel> listOfExamPracticeResultListOfStudentsModel;

    @SerializedName("1")
    private final int examMaxScore;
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
    private final String solutionPaperLink;
    @SerializedName("8")
    private final String questionPaperLink;

    public ExamPracticeResultListOfStudentsObjectModel(List<ExamPracticeResultListOfStudentsModel> listOfExamPracticeResultListOfStudentsModel,
                                                       int examMaxScore, double examPassingScore, double examAverageScore,
                                                       int examResultsUploaded, double examHighestScore, double examLowestScore,
                                                       String solutionPaperLink, String questionPaperLink) {
        this.listOfExamPracticeResultListOfStudentsModel = listOfExamPracticeResultListOfStudentsModel;
        this.examMaxScore = examMaxScore;
        this.examPassingScore = examPassingScore;
        this.examAverageScore = examAverageScore;
        this.examResultsUploaded = examResultsUploaded;
        this.examHighestScore = examHighestScore;
        this.examLowestScore = examLowestScore;
        this.solutionPaperLink = solutionPaperLink;
        this.questionPaperLink = questionPaperLink;
    }

    public List<ExamPracticeResultListOfStudentsModel> getListOfExamPracticeResultListOfStudentsModel() {
        return listOfExamPracticeResultListOfStudentsModel;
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

    public String getSolutionPaperLink() {
        return solutionPaperLink;
    }

    public String getQuestionPaperLink() {
        return questionPaperLink;
    }
}
