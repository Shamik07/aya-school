package in.thinktek.aayaa.model.lists.examSection;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamSectionExamsObjectModel {
    @SerializedName("exams")
    private final List<ExamSectionExamsModel> listOfExamSectionExamsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ExamSectionExamsObjectModel(List<ExamSectionExamsModel> listOfExamSectionExamsModel, String errorMessage, boolean error) {
        this.listOfExamSectionExamsModel = listOfExamSectionExamsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ExamSectionExamsModel> getListOfExamSectionExamsModel() {
        return listOfExamSectionExamsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
