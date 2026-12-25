package in.thinktek.aayaa.model.lists.conversations.allQuestions;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ConversationAllQuestionsHeadersModel {
    @SerializedName("1")
    private final String wordType;

    public ConversationAllQuestionsHeadersModel(String wordType) {
        this.wordType = wordType;
    }

    public String getWordType() {
        return wordType;
    }
}
