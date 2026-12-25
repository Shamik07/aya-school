package in.thinktek.aayaa.model.lists.examSection;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class PracticeExamsObjectModel {
    @SerializedName("exams")
    private final List<PracticeExamsModel> listOfPracticeExamsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public PracticeExamsObjectModel(List<PracticeExamsModel> listOfPracticeExamsModel, String errorMessage, boolean error) {
        this.listOfPracticeExamsModel = listOfPracticeExamsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<PracticeExamsModel> getListOfPracticeExamsModel() {
        return listOfPracticeExamsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
