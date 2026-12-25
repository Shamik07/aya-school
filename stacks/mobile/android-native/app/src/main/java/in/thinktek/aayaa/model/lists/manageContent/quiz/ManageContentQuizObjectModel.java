package in.thinktek.aayaa.model.lists.manageContent.quiz;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentQuizObjectModel {
    @SerializedName("manage_content_quiz")
    private final List<ManageContentQuizModel> listOfManageContentQuizModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageContentQuizObjectModel(List<ManageContentQuizModel> listOfManageContentQuizModel, String errorMessage, boolean error) {
        this.listOfManageContentQuizModel = listOfManageContentQuizModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageContentQuizModel> getListOfManageContentQuizModel() {
        return listOfManageContentQuizModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
