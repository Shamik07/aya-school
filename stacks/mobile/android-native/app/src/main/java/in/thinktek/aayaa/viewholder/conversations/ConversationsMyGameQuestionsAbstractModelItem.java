package in.thinktek.aayaa.viewholder.conversations;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ConversationsMyGameQuestionsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int conversationGameId;
    private int isCreator;
    private int conversationWordId;
    private int isClosed;
    private int isAnswered;
    private int isPending;
    private int hasImage;
    private String imageLink;
    private String word;
    private String userName;
    private int userHasProfilePic;
    private String userProfilePic;
    private String userAbb;
    private int playerUserPrimeId;
    private int playerUserAccountId;
    private String playerUserSubAccountType;

    private View coordinatorLayout;

    private String headerTitle;

    ConversationsMyGameQuestionsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ConversationsMyGameQuestionsAbstractModelItem) {
            ConversationsMyGameQuestionsAbstractModelItem inItem = (ConversationsMyGameQuestionsAbstractModelItem) inObject;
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

    public int getConversationGameId() {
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

    public int getConversationWordId() {
        return conversationWordId;
    }

    public void setConversationWordId(int conversationWordId) {
        this.conversationWordId = conversationWordId;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public void setIsClosed(int isClosed) {
        this.isClosed = isClosed;
    }

    public int getIsAnswered() {
        return isAnswered;
    }

    public void setIsAnswered(int isAnswered) {
        this.isAnswered = isAnswered;
    }

    public int getIsPending() {
        return isPending;
    }

    public void setIsPending(int isPending) {
        this.isPending = isPending;
    }

    public int getHasImage() {
        return hasImage;
    }

    public void setHasImage(int hasImage) {
        this.hasImage = hasImage;
    }

    public String getImageLink() {
        return imageLink;
    }

    public void setImageLink(String imageLink) {
        this.imageLink = imageLink;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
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

    public int getPlayerUserPrimeId() {
        return playerUserPrimeId;
    }

    public void setPlayerUserPrimeId(int playerUserPrimeId) {
        this.playerUserPrimeId = playerUserPrimeId;
    }

    public int getPlayerUserAccountId() {
        return playerUserAccountId;
    }

    public void setPlayerUserAccountId(int playerUserAccountId) {
        this.playerUserAccountId = playerUserAccountId;
    }

    public String getPlayerUserSubAccountType() {
        return playerUserSubAccountType;
    }

    public void setPlayerUserSubAccountType(String playerUserSubAccountType) {
        this.playerUserSubAccountType = playerUserSubAccountType;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}