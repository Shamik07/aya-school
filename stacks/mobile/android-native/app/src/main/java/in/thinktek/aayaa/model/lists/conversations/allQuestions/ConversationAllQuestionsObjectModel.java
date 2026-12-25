package in.thinktek.aayaa.model.lists.conversations.allQuestions;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ConversationAllQuestionsObjectModel {
    @SerializedName("1")
    private final List<ConversationAllQuestionsModel> listOfConversationAllQuestionsModel;
    @SerializedName("2")
    private final List<ConversationAllQuestionsHeadersModel> listOfConversationAllQuestionsHeadersModel;

    public ConversationAllQuestionsObjectModel(List<ConversationAllQuestionsModel> listOfConversationAllQuestionsModel,
                                               List<ConversationAllQuestionsHeadersModel> listOfConversationAllQuestionsHeadersModel) {
        this.listOfConversationAllQuestionsModel = listOfConversationAllQuestionsModel;
        this.listOfConversationAllQuestionsHeadersModel = listOfConversationAllQuestionsHeadersModel;
    }

    public List<ConversationAllQuestionsModel> getListOfConversationAllQuestionsModel() {
        return listOfConversationAllQuestionsModel;
    }

    public List<ConversationAllQuestionsHeadersModel> getListOfConversationAllQuestionsHeadersModel() {
        return listOfConversationAllQuestionsHeadersModel;
    }
}
