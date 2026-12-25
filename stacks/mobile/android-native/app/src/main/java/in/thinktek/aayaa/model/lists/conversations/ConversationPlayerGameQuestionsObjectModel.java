package in.thinktek.aayaa.model.lists.conversations;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ConversationPlayerGameQuestionsObjectModel {
    @SerializedName("questions")
    private final List<ConversationPlayerGameQuestionsModel> listOfConversationPlayerGameQuestionsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ConversationPlayerGameQuestionsObjectModel(List<ConversationPlayerGameQuestionsModel> listOfConversationPlayerGameQuestionsModel, String errorMessage, boolean error) {
        this.listOfConversationPlayerGameQuestionsModel = listOfConversationPlayerGameQuestionsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ConversationPlayerGameQuestionsModel> getListOfConversationPlayerGameQuestionsModel() {
        return listOfConversationPlayerGameQuestionsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
