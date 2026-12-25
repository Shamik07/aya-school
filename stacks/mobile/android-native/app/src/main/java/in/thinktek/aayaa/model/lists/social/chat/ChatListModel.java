package in.thinktek.aayaa.model.lists.social.chat;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ChatListModel {
    @SerializedName("1")
    private final int chatUserId;
    @SerializedName("2")
    private final int chatId;
    @SerializedName("3")
    private final int isAdmin;
    @SerializedName("4")
    private final int blockedByUser;
    @SerializedName("5")
    private final int muteByUser;
    @SerializedName("6")
    private final int unReadMessageCount;
    @SerializedName("7")
    private final String lastMessage;
    @SerializedName("8")
    private final String chatRoom;
    @SerializedName("9")
    private final int chatIsActive;
    @SerializedName("a")
    private final String title;
    @SerializedName("b")
    private final String description;
    @SerializedName("c")
    private final int chatHasImage;
    @SerializedName("d")
    private final String chatImageLink;
    @SerializedName("e")
    private final String chatAbb;
    @SerializedName("f")
    private final String chatType;
    @SerializedName("g")
    private final String chatLastSeen;
    @SerializedName("h")
    private final int chatOnline;
    @SerializedName("i")
    private final String chatCircleColor;
    @SerializedName("j")
    private final String createdBy;

    public ChatListModel(int chatUserId, int chatId, int isAdmin,
                         int blockedByUser, int muteByUser, int unReadMessageCount,
                         String lastMessage, String chatRoom, int chatIsActive,
                         String title, String description, int chatHasImage,
                         String chatImageLink, String chatAbb, String chatType,
                         String chatLastSeen, int chatOnline,
                         String chatCircleColor, String createdBy) {
        this.chatUserId = chatUserId;
        this.chatId = chatId;
        this.isAdmin = isAdmin;
        this.blockedByUser = blockedByUser;
        this.muteByUser = muteByUser;
        this.unReadMessageCount = unReadMessageCount;
        this.lastMessage = lastMessage;
        this.chatRoom = chatRoom;
        this.chatIsActive = chatIsActive;
        this.title = title;
        this.description = description;
        this.chatHasImage = chatHasImage;
        this.chatImageLink = chatImageLink;
        this.chatAbb = chatAbb;
        this.chatType = chatType;
        this.chatLastSeen = chatLastSeen;
        this.chatOnline = chatOnline;
        this.chatCircleColor = chatCircleColor;
        this.createdBy = createdBy;
    }

    public int getChatUserId() {
        return chatUserId;
    }

    public int getChatId() {
        return chatId;
    }

    public int getIsAdmin() {
        return isAdmin;
    }

    public int getBlockedByUser() {
        return blockedByUser;
    }

    public int getMuteByUser() {
        return muteByUser;
    }

    public int getUnReadMessageCount() {
        return unReadMessageCount;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public String getChatRoom() {
        return chatRoom;
    }

    public int getChatIsActive() {
        return chatIsActive;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getChatHasImage() {
        return chatHasImage;
    }

    public String getChatImageLink() {
        return chatImageLink;
    }

    public String getChatAbb() {
        return chatAbb;
    }

    public String getChatType() {
        return chatType;
    }

    public String getChatLastSeen() {
        return chatLastSeen;
    }

    public int getChatOnline() {
        return chatOnline;
    }

    public String getChatCircleColor() {
        return chatCircleColor;
    }

    public String getCreatedBy() {
        return createdBy;
    }
}

