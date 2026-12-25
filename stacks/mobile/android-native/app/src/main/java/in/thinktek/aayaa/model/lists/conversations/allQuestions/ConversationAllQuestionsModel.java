package in.thinktek.aayaa.model.lists.conversations.allQuestions;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ConversationAllQuestionsModel {
    @SerializedName("1")
    private final int conversationQuestionId;
    @SerializedName("2")
    private final int hasImage;
    @SerializedName("3")
    private final String imageLink;
    @SerializedName("4")
    private final String word;
    @SerializedName("5")
    private final String type;
    @SerializedName("6")
    private final String usedCount;
    @SerializedName("7")
    private final String dateCreated;
    @SerializedName("8")
    private final int isDeleted;

    public ConversationAllQuestionsModel(int conversationQuestionId, int hasImage, String imageLink,
                                         String word, String type, String usedCount,
                                         String dateCreated,int isDeleted) {
        this.conversationQuestionId = conversationQuestionId;
        this.hasImage = hasImage;
        this.imageLink = imageLink;
        this.word = word;
        this.type = type;
        this.usedCount = usedCount;
        this.dateCreated = dateCreated;
        this.isDeleted = isDeleted;
    }

    public int getConversationQuestionId() {
        return conversationQuestionId;
    }

    public int getHasImage() {
        return hasImage;
    }

    public String getImageLink() {
        return imageLink;
    }

    public String getWord() {
        return word;
    }

    public String getType() {
        return type;
    }

    public String getUsedCount() {
        return usedCount;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public int getIsDeleted() {
        return isDeleted;
    }
}
