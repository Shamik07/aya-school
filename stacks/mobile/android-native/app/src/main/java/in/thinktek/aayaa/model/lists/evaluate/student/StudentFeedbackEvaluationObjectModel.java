package in.thinktek.aayaa.model.lists.evaluate.student;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class StudentFeedbackEvaluationObjectModel {

    @SerializedName("1")
    private final List<StudentFeedbackOverallEvaluationModel> listOfStudentFeedbackOverallEvaluationModel;
    @SerializedName("2")
    private final List<StudentFeedbackOverallEvaluationModel> listOfStudentFeedbackOverallSubjectEvaluationModel;
    @SerializedName("3")
    private final List<StudentFeedbackIndividualEvaluationModel> listOfStudentFeedbackIndividualTodayEvaluationModel;
    @SerializedName("4")
    private final List<StudentFeedbackIndividualEvaluationModel> listOfStudentFeedbackIndividualPreviousEvaluationModel;

    public StudentFeedbackEvaluationObjectModel(List<StudentFeedbackOverallEvaluationModel> listOfStudentFeedbackOverallEvaluationModel,
                                                List<StudentFeedbackOverallEvaluationModel> listOfStudentFeedbackOverallSubjectEvaluationModel,
                                                List<StudentFeedbackIndividualEvaluationModel> listOfStudentFeedbackIndividualTodayEvaluationModel,
                                                List<StudentFeedbackIndividualEvaluationModel> listOfStudentFeedbackIndividualPreviousEvaluationModel) {
        this.listOfStudentFeedbackOverallEvaluationModel = listOfStudentFeedbackOverallEvaluationModel;
        this.listOfStudentFeedbackOverallSubjectEvaluationModel = listOfStudentFeedbackOverallSubjectEvaluationModel;
        this.listOfStudentFeedbackIndividualTodayEvaluationModel = listOfStudentFeedbackIndividualTodayEvaluationModel;
        this.listOfStudentFeedbackIndividualPreviousEvaluationModel = listOfStudentFeedbackIndividualPreviousEvaluationModel;
    }

    public List<StudentFeedbackOverallEvaluationModel> getListOfStudentFeedbackOverallEvaluationModel() {
        return listOfStudentFeedbackOverallEvaluationModel;
    }

    public List<StudentFeedbackOverallEvaluationModel> getListOfStudentFeedbackOverallSubjectEvaluationModel() {
        return listOfStudentFeedbackOverallSubjectEvaluationModel;
    }

    public List<StudentFeedbackIndividualEvaluationModel> getListOfStudentFeedbackIndividualTodayEvaluationModel() {
        return listOfStudentFeedbackIndividualTodayEvaluationModel;
    }

    public List<StudentFeedbackIndividualEvaluationModel> getListOfStudentFeedbackIndividualPreviousEvaluationModel() {
        return listOfStudentFeedbackIndividualPreviousEvaluationModel;
    }
}
