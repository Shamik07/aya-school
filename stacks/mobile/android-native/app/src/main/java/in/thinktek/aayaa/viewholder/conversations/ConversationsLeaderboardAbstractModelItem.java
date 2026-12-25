package in.thinktek.aayaa.viewholder.conversations;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ConversationsLeaderboardAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {


    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int conversationPlayerId;
    private String points;
    private String userName;
    private int userHasProfilePic;
    private String userProfilePic;
    private String userAbb;
    private int userPrimeId;
    private int userAccountId;
    private String userSubAccountType;
    private View coordinatorLayout;

    private int rank;
    private int isCreator;
    private int isClosed;
    private int currentPlayerIsCreator;

    ConversationsLeaderboardAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ConversationsLeaderboardAbstractModelItem) {
            ConversationsLeaderboardAbstractModelItem inItem = (ConversationsLeaderboardAbstractModelItem) inObject;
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

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public int getConversationPlayerId() {
        return conversationPlayerId;
    }

    public void setConversationPlayerId(int conversationPlayerId) {
        this.conversationPlayerId = conversationPlayerId;
    }

    public String getPoints() {
        return points;
    }

    public void setPoints(String points) {
        this.points = points;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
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

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public void setUserSubAccountType(String userSubAccountType) {
        this.userSubAccountType = userSubAccountType;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public void setIsCreator(int isCreator) {
        this.isCreator = isCreator;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public void setIsClosed(int isClosed) {
        this.isClosed = isClosed;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }

    public int getCurrentPlayerIsCreator() {
        return currentPlayerIsCreator;
    }

    public void setCurrentPlayerIsCreator(int currentPlayerIsCreator) {
        this.currentPlayerIsCreator = currentPlayerIsCreator;
    }
}