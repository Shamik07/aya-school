package in.thinktek.aayaa.model.lists.examSection.student;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamsStudentObjectModel {
    @SerializedName("1")
    private final List<ExamMainStudentModel> listOfExamMainStudentModel;
    @SerializedName("2")
    private final List<ExamStudentModel> listOfExamStudentModel;

    public ExamsStudentObjectModel(List<ExamMainStudentModel> listOfExamMainStudentModel, List<ExamStudentModel> listOfExamStudentModel) {
        this.listOfExamMainStudentModel = listOfExamMainStudentModel;
        this.listOfExamStudentModel = listOfExamStudentModel;
    }

    public List<ExamMainStudentModel> getListOfExamMainStudentModel() {
        return listOfExamMainStudentModel;
    }

    public List<ExamStudentModel> getListOfExamStudentModel() {
        return listOfExamStudentModel;
    }
}
