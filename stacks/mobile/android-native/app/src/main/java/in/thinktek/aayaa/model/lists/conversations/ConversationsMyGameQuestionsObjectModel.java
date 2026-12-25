package in.thinktek.aayaa.model.lists.conversations;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ConversationsMyGameQuestionsObjectModel {
    @SerializedName("questions")
    private final List<ConversationsMyGameQuestionsModel> listOfConversationsMyGameQuestionsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ConversationsMyGameQuestionsObjectModel(List<ConversationsMyGameQuestionsModel> listOfConversationsMyGameQuestionsModel, String errorMessage, boolean error) {
        this.listOfConversationsMyGameQuestionsModel = listOfConversationsMyGameQuestionsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ConversationsMyGameQuestionsModel> getListOfConversationsMyGameQuestionsModel() {
        return listOfConversationsMyGameQuestionsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
