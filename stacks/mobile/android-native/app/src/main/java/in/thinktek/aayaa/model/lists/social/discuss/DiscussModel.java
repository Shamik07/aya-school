package in.thinktek.aayaa.model.lists.social.discuss;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class DiscussModel {
    @SerializedName("0")
    private final int discussId;
    @SerializedName("1")
    private final String discussMessage;
    @SerializedName("2")
    private final int discussHasPoll;
    @SerializedName("3")
    private final int discussNumberOfOptions;
    @SerializedName("4")
    private final String discussPollDate;
    @SerializedName("5")
    private final int discussHasPollExpired;
    @SerializedName("6")
    private final int discussHasImage;
    @SerializedName("7")
    private final String discussImageLink;
    @SerializedName("8")
    private final String discussAnswerRoom;
    @SerializedName("9")
    private final String discussTeacherAnswerRoom;
    @SerializedName("a")
    private final int discussTeacherMessagesCount;
    @SerializedName("b")
    private final int discussLikeCount;
    @SerializedName("c")
    private final int discussFavCount;
    @SerializedName("d")
    private final int discussMessagesCount;
    @SerializedName("e")
    private final int discussTotalVoteCount;
    @SerializedName("f")
    private final String discussDateCreated;
    @SerializedName("g")
    private final int discussUserHasFlagged;
    @SerializedName("h")
    private final int discussUserHasLiked;
    @SerializedName("i")
    private final int discussUserHasFav;
    @SerializedName("j")
    private final int discussUserIsMute;
    @SerializedName("k")
    private final int discussUserIsDiscussCreator;
    @SerializedName("l")
    private final int discussCreatedByUserId;
    @SerializedName("m")
    private final int discussCreatedByDiscussUserIsPrime;
    @SerializedName("n")
    private final int discussCreatedByDiscussUserPrimeId;
    @SerializedName("o")
    private final int discussCreatedByDiscussUserAccountId;
    @SerializedName("p")
    private final String discussCreatedByDiscussUserSubAccountType;
    @SerializedName("q")
    private final String discussCreatedByDiscussUserName;
    @SerializedName("r")
    private final String discussCreatedByDiscussUserAbb;
    @SerializedName("s")
    private final int discussCreatedByDiscussUserHasImage;
    @SerializedName("t")
    private final String discussCreatedByDiscussUserImageLink;
    @SerializedName("u")
    private final int discussUserHasAnsweredPoll;
    @SerializedName("v")
    private final String pollOneTitle;
    @SerializedName("w")
    private final String pollTwoTitle;
    @SerializedName("x")
    private final String pollThreeTitle;
    @SerializedName("y")
    private final String pollFourTitle;
    @SerializedName("z")
    private final String pollFiveTitle;
    @SerializedName("A")
    private final int pollOneId;
    @SerializedName("B")
    private final int pollTwoId;
    @SerializedName("C")
    private final int pollThreeId;
    @SerializedName("D")
    private final int pollFourId;
    @SerializedName("E")
    private final int pollFiveId;
    @SerializedName("F")
    private final int discussUserAnsweredPollId;
    @SerializedName("G")
    private final int pollOneVoteCount;
    @SerializedName("H")
    private final int pollTwoVoteCount;
    @SerializedName("I")
    private final int pollThreeVoteCount;
    @SerializedName("J")
    private final int pollFourVoteCount;
    @SerializedName("K")
    private final int pollFiveVoteCount;
    @SerializedName("L")
    private final String discussType;
    @SerializedName("M")
    private final int isFlagged;
    @SerializedName("N")
    private final int hasMessage;
    @SerializedName("O")
    private final int discussIsReviewed;
    @SerializedName("P")
    private final int flagCount;
    @SerializedName("Q")
    private final String discussSubtitle;

    public DiscussModel(int discussId, String discussMessage, int discussHasPoll, 
                        int discussNumberOfOptions, String discussPollDate, int discussHasPollExpired, 
                        int discussHasImage, String discussImageLink, String discussAnswerRoom, 
                        String discussTeacherAnswerRoom, int discussTeacherMessagesCount, 
                        int discussLikeCount, int discussFavCount, int discussMessagesCount, 
                        int discussTotalVoteCount, String discussDateCreated, int discussUserHasFlagged, 
                        int discussUserHasLiked, int discussUserHasFav, int discussUserIsMute, 
                        int discussUserIsDiscussCreator, int discussCreatedByUserId, 
                        int discussCreatedByDiscussUserIsPrime, int discussCreatedByDiscussUserPrimeId, 
                        int discussCreatedByDiscussUserAccountId, String discussCreatedByDiscussUserSubAccountType, 
                        String discussCreatedByDiscussUserName, String discussCreatedByDiscussUserAbb, 
                        int discussCreatedByDiscussUserHasImage, String discussCreatedByDiscussUserImageLink, 
                        int discussUserHasAnsweredPoll, String pollOneTitle, String pollTwoTitle, 
                        String pollThreeTitle, String pollFourTitle, String pollFiveTitle, 
                        int pollOneId, int pollTwoId, int pollThreeId, int pollFourId, 
                        int pollFiveId, int discussUserAnsweredPollId, int pollOneVoteCount, 
                        int pollTwoVoteCount, int pollThreeVoteCount, int pollFourVoteCount, 
                        int pollFiveVoteCount, String discussType, int isFlagged,
                        int hasMessage,int discussIsReviewed,int flagCount,String discussSubtitle) {
        this.discussId = discussId;
        this.discussMessage = discussMessage;
        this.discussHasPoll = discussHasPoll;
        this.discussNumberOfOptions = discussNumberOfOptions;
        this.discussPollDate = discussPollDate;
        this.discussHasPollExpired = discussHasPollExpired;
        this.discussHasImage = discussHasImage;
        this.discussImageLink = discussImageLink;
        this.discussAnswerRoom = discussAnswerRoom;
        this.discussTeacherAnswerRoom = discussTeacherAnswerRoom;
        this.discussTeacherMessagesCount = discussTeacherMessagesCount;
        this.discussLikeCount = discussLikeCount;
        this.discussFavCount = discussFavCount;
        this.discussMessagesCount = discussMessagesCount;
        this.discussTotalVoteCount = discussTotalVoteCount;
        this.discussDateCreated = discussDateCreated;
        this.discussUserHasFlagged = discussUserHasFlagged;
        this.discussUserHasLiked = discussUserHasLiked;
        this.discussUserHasFav = discussUserHasFav;
        this.discussUserIsMute = discussUserIsMute;
        this.discussUserIsDiscussCreator = discussUserIsDiscussCreator;
        this.discussCreatedByUserId = discussCreatedByUserId;
        this.discussCreatedByDiscussUserIsPrime = discussCreatedByDiscussUserIsPrime;
        this.discussCreatedByDiscussUserPrimeId = discussCreatedByDiscussUserPrimeId;
        this.discussCreatedByDiscussUserAccountId = discussCreatedByDiscussUserAccountId;
        this.discussCreatedByDiscussUserSubAccountType = discussCreatedByDiscussUserSubAccountType;
        this.discussCreatedByDiscussUserName = discussCreatedByDiscussUserName;
        this.discussCreatedByDiscussUserAbb = discussCreatedByDiscussUserAbb;
        this.discussCreatedByDiscussUserHasImage = discussCreatedByDiscussUserHasImage;
        this.discussCreatedByDiscussUserImageLink = discussCreatedByDiscussUserImageLink;
        this.discussUserHasAnsweredPoll = discussUserHasAnsweredPoll;
        this.pollOneTitle = pollOneTitle;
        this.pollTwoTitle = pollTwoTitle;
        this.pollThreeTitle = pollThreeTitle;
        this.pollFourTitle = pollFourTitle;
        this.pollFiveTitle = pollFiveTitle;
        this.pollOneId = pollOneId;
        this.pollTwoId = pollTwoId;
        this.pollThreeId = pollThreeId;
        this.pollFourId = pollFourId;
        this.pollFiveId = pollFiveId;
        this.discussUserAnsweredPollId = discussUserAnsweredPollId;
        this.pollOneVoteCount = pollOneVoteCount;
        this.pollTwoVoteCount = pollTwoVoteCount;
        this.pollThreeVoteCount = pollThreeVoteCount;
        this.pollFourVoteCount = pollFourVoteCount;
        this.pollFiveVoteCount = pollFiveVoteCount;
        this.discussType = discussType;
        this.isFlagged = isFlagged;
        this.hasMessage = hasMessage;
        this.discussIsReviewed = discussIsReviewed;
        this.flagCount = flagCount;
        this.discussSubtitle = discussSubtitle;
    }

    public int getDiscussId() {
        return discussId;
    }

    public String getDiscussMessage() {
        return discussMessage;
    }

    public int getDiscussHasPoll() {
        return discussHasPoll;
    }

    public int getDiscussNumberOfOptions() {
        return discussNumberOfOptions;
    }

    public String getDiscussPollDate() {
        return discussPollDate;
    }

    public int getDiscussHasPollExpired() {
        return discussHasPollExpired;
    }

    public int getDiscussHasImage() {
        return discussHasImage;
    }

    public String getDiscussImageLink() {
        return discussImageLink;
    }

    public String getDiscussAnswerRoom() {
        return discussAnswerRoom;
    }

    public String getDiscussTeacherAnswerRoom() {
        return discussTeacherAnswerRoom;
    }

    public int getDiscussTeacherMessagesCount() {
        return discussTeacherMessagesCount;
    }

    public int getDiscussLikeCount() {
        return discussLikeCount;
    }

    public int getDiscussFavCount() {
        return discussFavCount;
    }

    public int getDiscussMessagesCount() {
        return discussMessagesCount;
    }

    public int getDiscussTotalVoteCount() {
        return discussTotalVoteCount;
    }

    public String getDiscussDateCreated() {
        return discussDateCreated;
    }

    public int getDiscussUserHasFlagged() {
        return discussUserHasFlagged;
    }

    public int getDiscussUserHasLiked() {
        return discussUserHasLiked;
    }

    public int getDiscussUserHasFav() {
        return discussUserHasFav;
    }

    public int getDiscussUserIsMute() {
        return discussUserIsMute;
    }

    public int getDiscussUserIsDiscussCreator() {
        return discussUserIsDiscussCreator;
    }

    public int getDiscussCreatedByUserId() {
        return discussCreatedByUserId;
    }

    public int getDiscussCreatedByDiscussUserIsPrime() {
        return discussCreatedByDiscussUserIsPrime;
    }

    public int getDiscussCreatedByDiscussUserPrimeId() {
        return discussCreatedByDiscussUserPrimeId;
    }

    public int getDiscussCreatedByDiscussUserAccountId() {
        return discussCreatedByDiscussUserAccountId;
    }

    public String getDiscussCreatedByDiscussUserSubAccountType() {
        return discussCreatedByDiscussUserSubAccountType;
    }

    public String getDiscussCreatedByDiscussUserName() {
        return discussCreatedByDiscussUserName;
    }

    public String getDiscussCreatedByDiscussUserAbb() {
        return discussCreatedByDiscussUserAbb;
    }

    public int getDiscussCreatedByDiscussUserHasImage() {
        return discussCreatedByDiscussUserHasImage;
    }

    public String getDiscussCreatedByDiscussUserImageLink() {
        return discussCreatedByDiscussUserImageLink;
    }

    public int getDiscussUserHasAnsweredPoll() {
        return discussUserHasAnsweredPoll;
    }

    public String getPollOneTitle() {
        return pollOneTitle;
    }

    public String getPollTwoTitle() {
        return pollTwoTitle;
    }

    public String getPollThreeTitle() {
        return pollThreeTitle;
    }

    public String getPollFourTitle() {
        return pollFourTitle;
    }

    public String getPollFiveTitle() {
        return pollFiveTitle;
    }

    public int getPollOneId() {
        return pollOneId;
    }

    public int getPollTwoId() {
        return pollTwoId;
    }

    public int getPollThreeId() {
        return pollThreeId;
    }

    public int getPollFourId() {
        return pollFourId;
    }

    public int getPollFiveId() {
        return pollFiveId;
    }

    public int getDiscussUserAnsweredPollId() {
        return discussUserAnsweredPollId;
    }

    public int getPollOneVoteCount() {
        return pollOneVoteCount;
    }

    public int getPollTwoVoteCount() {
        return pollTwoVoteCount;
    }

    public int getPollThreeVoteCount() {
        return pollThreeVoteCount;
    }

    public int getPollFourVoteCount() {
        return pollFourVoteCount;
    }

    public int getPollFiveVoteCount() {
        return pollFiveVoteCount;
    }

    public String getDiscussType() {
        return discussType;
    }

    public int getIsFlagged() {
        return isFlagged;
    }

    public int getHasMessage() {
        return hasMessage;
    }

    public int getDiscussIsReviewed() {
        return discussIsReviewed;
    }

    public int getFlagCount() {
        return flagCount;
    }

    public String getDiscussSubtitle() {
        return discussSubtitle;
    }
}
