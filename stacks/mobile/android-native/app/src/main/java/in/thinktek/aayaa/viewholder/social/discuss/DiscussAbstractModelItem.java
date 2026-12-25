package in.thinktek.aayaa.viewholder.social.discuss;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class DiscussAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int discussRootLayout;
    private int discussAdapterPosition;

    private int discussId;
    private String discussMessage;
    private int discussHasPoll;
    private int discussNumberOfOptions;
    private String discussPollDate;
    private int discussHasPollExpired;
    private int discussHasImage;
    private String discussImageLink;
    private String discussAnswerRoom;
    private String discussTeacherAnswerRoom;
    private int discussTeacherMessagesCount;
    private int discussLikeCount;
    private int discussFavCount;
    private int discussMessagesCount;
    private int discussTotalVoteCount;
    private String discussDateCreated;
    private int discussUserHasFlagged;
    private int discussUserHasLiked;
    private int discussUserHasFav;
    private int discussUserIsMute;
    private int discussUserIsDiscussCreator;
    private int discussCreatedByUserId;
    private int discussCreatedByDiscussUserIsPrime;
    private int discussCreatedByDiscussUserPrimeId;
    private int discussCreatedByDiscussUserAccountId;
    private String discussCreatedByDiscussUserSubAccountType;
    private String discussCreatedByDiscussUserName;
    private String discussCreatedByDiscussUserAbb;
    private int discussCreatedByDiscussUserHasImage;
    private String discussCreatedByDiscussUserImageLink;
    private int discussUserHasAnsweredPoll;
    private String pollOneTitle;
    private String pollTwoTitle;
    private String pollThreeTitle;
    private String pollFourTitle;
    private String pollFiveTitle;
    private int pollOneId;
    private int pollTwoId;
    private int pollThreeId;
    private int pollFourId;
    private int pollFiveId;
    private int discussUserAnsweredPollId;
    private int pollOneVoteCount;
    private int pollTwoVoteCount;
    private int pollThreeVoteCount;
    private int pollFourVoteCount;
    private int pollFiveVoteCount;
    private String discussType;
    private int hasMessage;

    private int canReview;
    private int isFlagged;
    private int discussIsReviewed;
    private int flagCount;
    private String discussSubtitle;

    private boolean showResultsOpened;

    private View coordinatorLayout;

    DiscussAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof DiscussAbstractModelItem) {
            DiscussAbstractModelItem inItem = (DiscussAbstractModelItem) inObject;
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

    public int getDiscussRootLayout() {
        return discussRootLayout;
    }

    public void setDiscussRootLayout(int discussRootLayout) {
        this.discussRootLayout = discussRootLayout;
    }

    public int getDiscussId() {
        return discussId;
    }

    public void setDiscussId(int discussId) {
        this.discussId = discussId;
    }

    public int getDiscussAdapterPosition() {
        return discussAdapterPosition;
    }

    public void setDiscussAdapterPosition(int discussAdapterPosition) {
        this.discussAdapterPosition = discussAdapterPosition;
    }

    public String getDiscussMessage() {
        return discussMessage;
    }

    public void setDiscussMessage(String discussMessage) {
        this.discussMessage = discussMessage;
    }

    public int getDiscussHasPoll() {
        return discussHasPoll;
    }

    public void setDiscussHasPoll(int discussHasPoll) {
        this.discussHasPoll = discussHasPoll;
    }

    public int getDiscussNumberOfOptions() {
        return discussNumberOfOptions;
    }

    public void setDiscussNumberOfOptions(int discussNumberOfOptions) {
        this.discussNumberOfOptions = discussNumberOfOptions;
    }

    public String getDiscussPollDate() {
        return discussPollDate;
    }

    public void setDiscussPollDate(String discussPollDate) {
        this.discussPollDate = discussPollDate;
    }

    public int getDiscussHasPollExpired() {
        return discussHasPollExpired;
    }

    public void setDiscussHasPollExpired(int discussHasPollExpired) {
        this.discussHasPollExpired = discussHasPollExpired;
    }

    public int getDiscussHasImage() {
        return discussHasImage;
    }

    public void setDiscussHasImage(int discussHasImage) {
        this.discussHasImage = discussHasImage;
    }

    public String getDiscussImageLink() {
        return discussImageLink;
    }

    public void setDiscussImageLink(String discussImageLink) {
        this.discussImageLink = discussImageLink;
    }

    public String getDiscussAnswerRoom() {
        return discussAnswerRoom;
    }

    public void setDiscussAnswerRoom(String discussAnswerRoom) {
        this.discussAnswerRoom = discussAnswerRoom;
    }

    public String getDiscussTeacherAnswerRoom() {
        return discussTeacherAnswerRoom;
    }

    public void setDiscussTeacherAnswerRoom(String discussTeacherAnswerRoom) {
        this.discussTeacherAnswerRoom = discussTeacherAnswerRoom;
    }

    public int getDiscussTeacherMessagesCount() {
        return discussTeacherMessagesCount;
    }

    public void setDiscussTeacherMessagesCount(int discussTeacherMessagesCount) {
        this.discussTeacherMessagesCount = discussTeacherMessagesCount;
    }

    public int getDiscussLikeCount() {
        return discussLikeCount;
    }

    public void setDiscussLikeCount(int discussLikeCount) {
        this.discussLikeCount = discussLikeCount;
    }

    public int getDiscussFavCount() {
        return discussFavCount;
    }

    public void setDiscussFavCount(int discussFavCount) {
        this.discussFavCount = discussFavCount;
    }

    public int getDiscussMessagesCount() {
        return discussMessagesCount;
    }

    public void setDiscussMessagesCount(int discussMessagesCount) {
        this.discussMessagesCount = discussMessagesCount;
    }

    public int getDiscussTotalVoteCount() {
        return discussTotalVoteCount;
    }

    public void setDiscussTotalVoteCount(int discussTotalVoteCount) {
        this.discussTotalVoteCount = discussTotalVoteCount;
    }

    public String getDiscussDateCreated() {
        return discussDateCreated;
    }

    public void setDiscussDateCreated(String discussDateCreated) {
        this.discussDateCreated = discussDateCreated;
    }

    public int getDiscussUserHasFlagged() {
        return discussUserHasFlagged;
    }

    public void setDiscussUserHasFlagged(int discussUserHasFlagged) {
        this.discussUserHasFlagged = discussUserHasFlagged;
    }

    public int getDiscussUserHasLiked() {
        return discussUserHasLiked;
    }

    public void setDiscussUserHasLiked(int discussUserHasLiked) {
        this.discussUserHasLiked = discussUserHasLiked;
    }

    public int getDiscussUserHasFav() {
        return discussUserHasFav;
    }

    public void setDiscussUserHasFav(int discussUserHasFav) {
        this.discussUserHasFav = discussUserHasFav;
    }

    public int getDiscussUserIsMute() {
        return discussUserIsMute;
    }

    public void setDiscussUserIsMute(int discussUserIsMute) {
        this.discussUserIsMute = discussUserIsMute;
    }

    public int getDiscussUserIsDiscussCreator() {
        return discussUserIsDiscussCreator;
    }

    public void setDiscussUserIsDiscussCreator(int discussUserIsDiscussCreator) {
        this.discussUserIsDiscussCreator = discussUserIsDiscussCreator;
    }

    public int getDiscussCreatedByUserId() {
        return discussCreatedByUserId;
    }

    public void setDiscussCreatedByUserId(int discussCreatedByUserId) {
        this.discussCreatedByUserId = discussCreatedByUserId;
    }

    public int getDiscussCreatedByDiscussUserIsPrime() {
        return discussCreatedByDiscussUserIsPrime;
    }

    public void setDiscussCreatedByDiscussUserIsPrime(int discussCreatedByDiscussUserIsPrime) {
        this.discussCreatedByDiscussUserIsPrime = discussCreatedByDiscussUserIsPrime;
    }

    public int getDiscussCreatedByDiscussUserPrimeId() {
        return discussCreatedByDiscussUserPrimeId;
    }

    public void setDiscussCreatedByDiscussUserPrimeId(int discussCreatedByDiscussUserPrimeId) {
        this.discussCreatedByDiscussUserPrimeId = discussCreatedByDiscussUserPrimeId;
    }

    public int getDiscussCreatedByDiscussUserAccountId() {
        return discussCreatedByDiscussUserAccountId;
    }

    public void setDiscussCreatedByDiscussUserAccountId(int discussCreatedByDiscussUserAccountId) {
        this.discussCreatedByDiscussUserAccountId = discussCreatedByDiscussUserAccountId;
    }

    public String getDiscussCreatedByDiscussUserSubAccountType() {
        return discussCreatedByDiscussUserSubAccountType;
    }

    public void setDiscussCreatedByDiscussUserSubAccountType(String discussCreatedByDiscussUserSubAccountType) {
        this.discussCreatedByDiscussUserSubAccountType = discussCreatedByDiscussUserSubAccountType;
    }

    public String getDiscussCreatedByDiscussUserName() {
        return discussCreatedByDiscussUserName;
    }

    public void setDiscussCreatedByDiscussUserName(String discussCreatedByDiscussUserName) {
        this.discussCreatedByDiscussUserName = discussCreatedByDiscussUserName;
    }

    public String getDiscussCreatedByDiscussUserAbb() {
        return discussCreatedByDiscussUserAbb;
    }

    public void setDiscussCreatedByDiscussUserAbb(String discussCreatedByDiscussUserAbb) {
        this.discussCreatedByDiscussUserAbb = discussCreatedByDiscussUserAbb;
    }

    public int getDiscussCreatedByDiscussUserHasImage() {
        return discussCreatedByDiscussUserHasImage;
    }

    public void setDiscussCreatedByDiscussUserHasImage(int discussCreatedByDiscussUserHasImage) {
        this.discussCreatedByDiscussUserHasImage = discussCreatedByDiscussUserHasImage;
    }

    public String getDiscussCreatedByDiscussUserImageLink() {
        return discussCreatedByDiscussUserImageLink;
    }

    public void setDiscussCreatedByDiscussUserImageLink(String discussCreatedByDiscussUserImageLink) {
        this.discussCreatedByDiscussUserImageLink = discussCreatedByDiscussUserImageLink;
    }

    public int getDiscussUserHasAnsweredPoll() {
        return discussUserHasAnsweredPoll;
    }

    public void setDiscussUserHasAnsweredPoll(int discussUserHasAnsweredPoll) {
        this.discussUserHasAnsweredPoll = discussUserHasAnsweredPoll;
    }

    public String getPollOneTitle() {
        return pollOneTitle;
    }

    public void setPollOneTitle(String pollOneTitle) {
        this.pollOneTitle = pollOneTitle;
    }

    public String getPollTwoTitle() {
        return pollTwoTitle;
    }

    public void setPollTwoTitle(String pollTwoTitle) {
        this.pollTwoTitle = pollTwoTitle;
    }

    public String getPollThreeTitle() {
        return pollThreeTitle;
    }

    public void setPollThreeTitle(String pollThreeTitle) {
        this.pollThreeTitle = pollThreeTitle;
    }

    public String getPollFourTitle() {
        return pollFourTitle;
    }

    public void setPollFourTitle(String pollFourTitle) {
        this.pollFourTitle = pollFourTitle;
    }

    public String getPollFiveTitle() {
        return pollFiveTitle;
    }

    public void setPollFiveTitle(String pollFiveTitle) {
        this.pollFiveTitle = pollFiveTitle;
    }

    public int getPollOneId() {
        return pollOneId;
    }

    public void setPollOneId(int pollOneId) {
        this.pollOneId = pollOneId;
    }

    public int getPollTwoId() {
        return pollTwoId;
    }

    public void setPollTwoId(int pollTwoId) {
        this.pollTwoId = pollTwoId;
    }

    public int getPollThreeId() {
        return pollThreeId;
    }

    public void setPollThreeId(int pollThreeId) {
        this.pollThreeId = pollThreeId;
    }

    public int getPollFourId() {
        return pollFourId;
    }

    public void setPollFourId(int pollFourId) {
        this.pollFourId = pollFourId;
    }

    public int getPollFiveId() {
        return pollFiveId;
    }

    public void setPollFiveId(int pollFiveId) {
        this.pollFiveId = pollFiveId;
    }

    public int getDiscussUserAnsweredPollId() {
        return discussUserAnsweredPollId;
    }

    public void setDiscussUserAnsweredPollId(int discussUserAnsweredPollId) {
        this.discussUserAnsweredPollId = discussUserAnsweredPollId;
    }

    public int getPollOneVoteCount() {
        return pollOneVoteCount;
    }

    public void setPollOneVoteCount(int pollOneVoteCount) {
        this.pollOneVoteCount = pollOneVoteCount;
    }

    public int getPollTwoVoteCount() {
        return pollTwoVoteCount;
    }

    public void setPollTwoVoteCount(int pollTwoVoteCount) {
        this.pollTwoVoteCount = pollTwoVoteCount;
    }

    public int getPollThreeVoteCount() {
        return pollThreeVoteCount;
    }

    public void setPollThreeVoteCount(int pollThreeVoteCount) {
        this.pollThreeVoteCount = pollThreeVoteCount;
    }

    public int getPollFourVoteCount() {
        return pollFourVoteCount;
    }

    public void setPollFourVoteCount(int pollFourVoteCount) {
        this.pollFourVoteCount = pollFourVoteCount;
    }

    public int getPollFiveVoteCount() {
        return pollFiveVoteCount;
    }

    public void setPollFiveVoteCount(int pollFiveVoteCount) {
        this.pollFiveVoteCount = pollFiveVoteCount;
    }

    public String getDiscussType() {
        return discussType;
    }

    public void setDiscussType(String discussType) {
        this.discussType = discussType;
    }

    public int getCanReview() {
        return canReview;
    }

    public void setCanReview(int canReview) {
        this.canReview = canReview;
    }

    public int getIsFlagged() {
        return isFlagged;
    }

    public void setIsFlagged(int isFlagged) {
        this.isFlagged = isFlagged;
    }

    public int getHasMessage() {
        return hasMessage;
    }

    public void setHasMessage(int hasMessage) {
        this.hasMessage = hasMessage;
    }

    public boolean isShowResultsOpened() {
        return showResultsOpened;
    }

    public void setShowResultsOpened(boolean showResultsOpened) {
        this.showResultsOpened = showResultsOpened;
    }

    public int getDiscussIsReviewed() {
        return discussIsReviewed;
    }

    public void setDiscussIsReviewed(int discussIsReviewed) {
        this.discussIsReviewed = discussIsReviewed;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }

    public int getFlagCount() {
        return flagCount;
    }

    public void setFlagCount(int flagCount) {
        this.flagCount = flagCount;
    }

    public String getDiscussSubtitle() {
        return discussSubtitle;
    }

    public void setDiscussSubtitle(String discussSubtitle) {
        this.discussSubtitle = discussSubtitle;
    }
}