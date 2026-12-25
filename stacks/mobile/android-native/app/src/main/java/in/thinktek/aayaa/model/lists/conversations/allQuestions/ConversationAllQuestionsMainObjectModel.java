package in.thinktek.aayaa.model.lists.conversations.allQuestions;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ConversationAllQuestionsMainObjectModel {
    @SerializedName("questions")
    private final ConversationAllQuestionsObjectModel conversationAllQuestionsObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ConversationAllQuestionsMainObjectModel(ConversationAllQuestionsObjectModel conversationAllQuestionsObjectModel,
                                                   String errorMessage, boolean error) {
        this.conversationAllQuestionsObjectModel = conversationAllQuestionsObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ConversationAllQuestionsObjectModel getConversationAllQuestionsObjectModel() {
        return conversationAllQuestionsObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
