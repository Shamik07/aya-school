package in.thinktek.aayaa.viewholder.social.chat;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ChatListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int chatUserId;
    private int chatId;
    private int isAdmin;
    private int blockedByUser;
    private int muteByUser;
    private int unReadMessageCount;
    private String lastMessage;
    private String chatRoom;
    private int chatIsActive;
    private String title;
    private String description;
    private int chatHasImage;
    private String chatImageLink;
    private String chatAbb;
    private String chatType;
    private String chatLastSeen;
    private int chatOnline;
    private String chatCircleColor;
    private String createdBy;

    private String chatListHeaderTitle;
    private int rootLayout;

    ChatListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ChatListAbstractModelItem) {
            ChatListAbstractModelItem inItem = (ChatListAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public int getChatUserId() {
        return chatUserId;
    }

    public void setChatUserId(int chatUserId) {
        this.chatUserId = chatUserId;
    }

    public int getChatId() {
        return chatId;
    }

    public void setChatId(int chatId) {
        this.chatId = chatId;
    }

    public int getIsAdmin() {
        return isAdmin;
    }

    public void setIsAdmin(int isAdmin) {
        this.isAdmin = isAdmin;
    }

    public int getBlockedByUser() {
        return blockedByUser;
    }

    public void setBlockedByUser(int blockedByUser) {
        this.blockedByUser = blockedByUser;
    }

    public int getMuteByUser() {
        return muteByUser;
    }

    public void setMuteByUser(int muteByUser) {
        this.muteByUser = muteByUser;
    }

    public int getUnReadMessageCount() {
        return unReadMessageCount;
    }

    public void setUnReadMessageCount(int unReadMessageCount) {
        this.unReadMessageCount = unReadMessageCount;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public String getChatRoom() {
        return chatRoom;
    }

    public void setChatRoom(String chatRoom) {
        this.chatRoom = chatRoom;
    }

    public int getChatIsActive() {
        return chatIsActive;
    }

    public void setChatIsActive(int chatIsActive) {
        this.chatIsActive = chatIsActive;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getChatHasImage() {
        return chatHasImage;
    }

    public void setChatHasImage(int chatHasImage) {
        this.chatHasImage = chatHasImage;
    }

    public String getChatImageLink() {
        return chatImageLink;
    }

    public void setChatImageLink(String chatImageLink) {
        this.chatImageLink = chatImageLink;
    }

    public String getChatAbb() {
        return chatAbb;
    }

    public void setChatAbb(String chatAbb) {
        this.chatAbb = chatAbb;
    }

    public String getChatType() {
        return chatType;
    }

    public void setChatType(String chatType) {
        this.chatType = chatType;
    }

    public String getChatLastSeen() {
        return chatLastSeen;
    }

    public void setChatLastSeen(String chatLastSeen) {
        this.chatLastSeen = chatLastSeen;
    }

    public int getChatOnline() {
        return chatOnline;
    }

    public void setChatOnline(int chatOnline) {
        this.chatOnline = chatOnline;
    }

    public String getChatCircleColor() {
        return chatCircleColor;
    }

    public void setChatCircleColor(String chatCircleColor) {
        this.chatCircleColor = chatCircleColor;
    }

    public String getChatListHeaderTitle() {
        return chatListHeaderTitle;
    }

    public void setChatListHeaderTitle(String chatListHeaderTitle) {
        this.chatListHeaderTitle = chatListHeaderTitle;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}