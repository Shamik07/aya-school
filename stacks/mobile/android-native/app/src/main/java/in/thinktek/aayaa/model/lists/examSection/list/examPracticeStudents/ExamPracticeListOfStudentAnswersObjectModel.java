package in.thinktek.aayaa.model.lists.examSection.list.examPracticeStudents;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamPracticeListOfStudentAnswersObjectModel {
    @SerializedName("0")
    private final List<ExamPracticeListOfStudentAnswersModel> listOfExamPracticeListOfStudentAnswersModel;
    @SerializedName("1")
    private final int canAdd;
    @SerializedName("2")
    private final int differenceInMilliSeconds;
    @SerializedName("3")
    private final String totalMarksScored;
    @SerializedName("4")
    private final String maxMarks;

    public ExamPracticeListOfStudentAnswersObjectModel(List<ExamPracticeListOfStudentAnswersModel> listOfExamPracticeListOfStudentAnswersModel,
                                                       int canAdd, int differenceInMilliSeconds, String totalMarksScored,
                                                       String maxMarks) {
        this.listOfExamPracticeListOfStudentAnswersModel = listOfExamPracticeListOfStudentAnswersModel;
        this.canAdd = canAdd;
        this.differenceInMilliSeconds = differenceInMilliSeconds;
        this.totalMarksScored = totalMarksScored;
        this.maxMarks = maxMarks;
    }

    public List<ExamPracticeListOfStudentAnswersModel> getListOfExamPracticeListOfStudentAnswersModel() {
        return listOfExamPracticeListOfStudentAnswersModel;
    }

    public int getCanAdd() {
        return canAdd;
    }

    public int getDifferenceInMilliSeconds() {
        return differenceInMilliSeconds;
    }

    public String getTotalMarksScored() {
        return totalMarksScored;
    }

    public String getMaxMarks() {
        return maxMarks;
    }
}
