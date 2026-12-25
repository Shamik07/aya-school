package in.thinktek.aayaa.model.lists.conversations;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ConversationsMyGameQuestionsModel {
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
    @SerializedName("8")
    private final String userName;
    @SerializedName("9")
    private final int userHasProfilePic;
    @SerializedName("a")
    private final String userProfilePic;
    @SerializedName("b")
    private final String userAbb;
    @SerializedName("c")
    private final int playerUserPrimeId;
    @SerializedName("d")
    private final int playerUserAccountId;
    @SerializedName("e")
    private final String playerUserSubAccountType;

    public ConversationsMyGameQuestionsModel(int conversationWordId, int isAnswered, int isPending,
                                             int hasImage, String imageLink, String word,
                                             String userName, int userHasProfilePic, String userProfilePic,
                                             String userAbb, int playerUserPrimeId, int playerUserAccountId,
                                             String playerUserSubAccountType) {
        this.conversationWordId = conversationWordId;
        this.isAnswered = isAnswered;
        this.isPending = isPending;
        this.hasImage = hasImage;
        this.imageLink = imageLink;
        this.word = word;
        this.userName = userName;
        this.userHasProfilePic = userHasProfilePic;
        this.userProfilePic = userProfilePic;
        this.userAbb = userAbb;
        this.playerUserPrimeId = playerUserPrimeId;
        this.playerUserAccountId = playerUserAccountId;
        this.playerUserSubAccountType = playerUserSubAccountType;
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

    public String getUserName() {
        return userName;
    }

    public int getUserHasProfilePic() {
        return userHasProfilePic;
    }

    public String getUserProfilePic() {
        return userProfilePic;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public int getPlayerUserPrimeId() {
        return playerUserPrimeId;
    }

    public int getPlayerUserAccountId() {
        return playerUserAccountId;
    }

    public String getPlayerUserSubAccountType() {
        return playerUserSubAccountType;
    }
}
