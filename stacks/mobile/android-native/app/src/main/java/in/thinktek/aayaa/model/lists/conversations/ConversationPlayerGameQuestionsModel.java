package in.thinktek.aayaa.model.lists.conversations;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ConversationPlayerGameQuestionsModel {
    @SerializedName("1")
    private final int conversationWordId;
    @SerializedName("3")
    private final int isAnswered;
    @SerializedName("4")
    private final int isPending;
    @SerializedName("5")
    private final int hasImage;
    @SerializedName("6")
    private final String imageLink;
    @SerializedName("7")
    private final String word;

    public ConversationPlayerGameQuestionsModel(int conversationWordId,
                                                int isAnswered, int isPending, int hasImage,
                                                String imageLink, String word) {
        this.conversationWordId = conversationWordId;
        this.isAnswered = isAnswered;
        this.isPending = isPending;
        this.hasImage = hasImage;
        this.imageLink = imageLink;
        this.word = word;
    }

    public int getConversationWordId() {
        return conversationWordId;
    }

    public int getIsAnswered() {
        return isAnswered;
    }

    public int getIsPending() {
        return isPending;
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
}
