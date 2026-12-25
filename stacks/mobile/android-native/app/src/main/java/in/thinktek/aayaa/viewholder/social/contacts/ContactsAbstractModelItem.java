package in.thinktek.aayaa.viewholder.social.contacts;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ContactsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int contactRequestId;
    private int contactId;
    private int hasChat;
    private int chatId;
    private String chatRoom;
    private String userName;
    private String userSubAccountType;
    private String userEmail;
    private String userStatus;
    private String userAbb;
    private int userHasProfilePic;
    private String userProfilePic;
    private String userRectanglePicLink;
    private int userOnline;
    private String userLastSeen;
    private String headerType;
    private int isFixed;
    private int rootLayout;

    private int userPrimeId;
    private int userAccountId;


    ContactsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ContactsAbstractModelItem) {
            ContactsAbstractModelItem inItem = (ContactsAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getContactRequestId() {
        return contactRequestId;
    }

    public void setContactRequestId(int contactRequestId) {
        this.contactRequestId = contactRequestId;
    }

    public int getContactId() {
        return contactId;
    }

    public void setContactId(int contactId) {
        this.contactId = contactId;
    }

    public int getHasChat() {
        return hasChat;
    }

    public void setHasChat(int hasChat) {
        this.hasChat = hasChat;
    }

    public int getChatId() {
        return chatId;
    }

    public void setChatId(int chatId) {
        this.chatId = chatId;
    }

    public String getChatRoom() {
        return chatRoom;
    }

    public void setChatRoom(String chatRoom) {
        this.chatRoom = chatRoom;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public void setUserSubAccountType(String userSubAccountType) {
        this.userSubAccountType = userSubAccountType;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getUserStatus() {
        return userStatus;
    }

    public void setUserStatus(String userStatus) {
        this.userStatus = userStatus;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public void setUserAbb(String userAbb) {
        this.userAbb = userAbb;
    }

    public int getUserHasProfilePic() {
        return userHasProfilePic;
    }

    public void setUserHasProfilePic(int userHasProfilePic) {
        this.userHasProfilePic = userHasProfilePic;
    }

    public String getUserProfilePic() {
        return userProfilePic;
    }

    public void setUserProfilePic(String userProfilePic) {
        this.userProfilePic = userProfilePic;
    }

    public String getUserRectanglePicLink() {
        return userRectanglePicLink;
    }

    public void setUserRectanglePicLink(String userRectanglePicLink) {
        this.userRectanglePicLink = userRectanglePicLink;
    }

    public int getUserOnline() {
        return userOnline;
    }

    public void setUserOnline(int userOnline) {
        this.userOnline = userOnline;
    }

    public String getUserLastSeen() {
        return userLastSeen;
    }

    public void setUserLastSeen(String userLastSeen) {
        this.userLastSeen = userLastSeen;
    }

    public String getHeaderType() {
        return headerType;
    }

    public void setHeaderType(String headerType) {
        this.headerType = headerType;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getIsFixed() {
        return isFixed;
    }

    public void setIsFixed(int isFixed) {
        this.isFixed = isFixed;
    }

    public int getUserPrimeId() {
        return userPrimeId;
    }

    public void setUserPrimeId(int userPrimeId) {
        this.userPrimeId = userPrimeId;
    }

    public int getUserAccountId() {
        return userAccountId;
    }

    public void setUserAccountId(int userAccountId) {
        this.userAccountId = userAccountId;
    }
}