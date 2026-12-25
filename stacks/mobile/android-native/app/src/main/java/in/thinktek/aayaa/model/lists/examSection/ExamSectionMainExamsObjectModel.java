package in.thinktek.aayaa.model.lists.examSection;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamSectionMainExamsObjectModel {
    @SerializedName("main_exams")
    private final List<ExamSectionMainExamsModel> listOfExamSectionMainExamsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ExamSectionMainExamsObjectModel(List<ExamSectionMainExamsModel> listOfExamSectionMainExamsModel, String errorMessage, boolean error) {
        this.listOfExamSectionMainExamsModel = listOfExamSectionMainExamsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ExamSectionMainExamsModel> getListOfExamSectionMainExamsModel() {
        return listOfExamSectionMainExamsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
