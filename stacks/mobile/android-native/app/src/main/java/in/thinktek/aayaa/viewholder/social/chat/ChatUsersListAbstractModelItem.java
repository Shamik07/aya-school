package in.thinktek.aayaa.viewholder.social.chat;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ChatUsersListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private String headerTitle;
    private int rootLayout;
    private int adapterPosition;

    private int chatId;
    private int chatUserId;
    private int isCreator;
    private int isAdmin;
    private int currentUserIsAdmin;
    private String userName;
    private String userStatus;
    private int userHasProfilePic;
    private String userProfilePic;
    private String userAbb;
    private int isUserOnline;
    private String lastSeen;
    private String joinedAgo;
    private int chatUserPrimeId;
    private int chatUserAccountId;
    private String chatUserSubAccountType;

    private View coordinatorLayout;

    ChatUsersListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ChatUsersListAbstractModelItem) {
            ChatUsersListAbstractModelItem inItem = (ChatUsersListAbstractModelItem) inObject;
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

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public int getChatUserId() {
        return chatUserId;
    }

    public void setChatUserId(int chatUserId) {
        this.chatUserId = chatUserId;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public void setIsCreator(int isCreator) {
        this.isCreator = isCreator;
    }

    public int getIsAdmin() {
        return isAdmin;
    }

    public void setIsAdmin(int isAdmin) {
        this.isAdmin = isAdmin;
    }

    public int getCurrentUserIsAdmin() {
        return currentUserIsAdmin;
    }

    public void setCurrentUserIsAdmin(int currentUserIsAdmin) {
        this.currentUserIsAdmin = currentUserIsAdmin;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserStatus() {
        return userStatus;
    }

    public void setUserStatus(String userStatus) {
        this.userStatus = userStatus;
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

    public String getUserAbb() {
        return userAbb;
    }

    public void setUserAbb(String userAbb) {
        this.userAbb = userAbb;
    }

    public int getIsUserOnline() {
        return isUserOnline;
    }

    public void setIsUserOnline(int isUserOnline) {
        this.isUserOnline = isUserOnline;
    }

    public String getLastSeen() {
        return lastSeen;
    }

    public void setLastSeen(String lastSeen) {
        this.lastSeen = lastSeen;
    }

    public String getJoinedAgo() {
        return joinedAgo;
    }

    public void setJoinedAgo(String joinedAgo) {
        this.joinedAgo = joinedAgo;
    }

    public int getChatUserPrimeId() {
        return chatUserPrimeId;
    }

    public void setChatUserPrimeId(int chatUserPrimeId) {
        this.chatUserPrimeId = chatUserPrimeId;
    }

    public int getChatUserAccountId() {
        return chatUserAccountId;
    }

    public void setChatUserAccountId(int chatUserAccountId) {
        this.chatUserAccountId = chatUserAccountId;
    }

    public String getChatUserSubAccountType() {
        return chatUserSubAccountType;
    }

    public void setChatUserSubAccountType(String chatUserSubAccountType) {
        this.chatUserSubAccountType = chatUserSubAccountType;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }

    public int getChatId() {
        return chatId;
    }

    public void setChatId(int chatId) {
        this.chatId = chatId;
    }
}
