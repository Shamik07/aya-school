package in.thinktek.aayaa.viewholder.conversations;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ConversationsMyGamesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int conversationGameId;
    private int isCreator;
    private String userName;
    private int userHasProfilePic;
    private String userProfilePic;
    private String userAbb;
    private int userPrimeId;
    private int userAccountId;
    private String userSubAccountType;
    private String dateCreated;
    private int isClosed;
    private int points;
    private String title;
    private int isLeader;
    private int leaderPoints;
    private String leaderUserName;

    private String headerTitle;

    ConversationsMyGamesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ConversationsMyGamesAbstractModelItem) {
            ConversationsMyGamesAbstractModelItem inItem = (ConversationsMyGamesAbstractModelItem) inObject;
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

    int getConversationGameId() {
        return conversationGameId;
    }

    public void setConversationGameId(int conversationGameId) {
        this.conversationGameId = conversationGameId;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public void setIsCreator(int isCreator) {
        this.isCreator = isCreator;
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

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public void setIsClosed(int isClosed) {
        this.isClosed = isClosed;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    int getIsLeader() {
        return isLeader;
    }

    public void setIsLeader(int isLeader) {
        this.isLeader = isLeader;
    }

    int getLeaderPoints() {
        return leaderPoints;
    }

    public void setLeaderPoints(int leaderPoints) {
        this.leaderPoints = leaderPoints;
    }

    String getLeaderUserName() {
        return leaderUserName;
    }

    public void setLeaderUserName(String leaderUserName) {
        this.leaderUserName = leaderUserName;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }
}