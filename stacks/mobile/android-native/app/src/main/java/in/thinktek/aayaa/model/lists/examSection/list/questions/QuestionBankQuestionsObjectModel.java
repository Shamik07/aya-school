package in.thinktek.aayaa.model.lists.examSection.list.questions;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuestionBankQuestionsObjectModel {
    @SerializedName("questions")
    private final List<QuestionBankQuestionsModel> listOfQuestionBankQuestionsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public QuestionBankQuestionsObjectModel(List<QuestionBankQuestionsModel> listOfQuestionBankQuestionsModel,
                                            String errorMessage, boolean error) {
        this.listOfQuestionBankQuestionsModel = listOfQuestionBankQuestionsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<QuestionBankQuestionsModel> getListOfQuestionBankQuestionsModel() {
        return listOfQuestionBankQuestionsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
