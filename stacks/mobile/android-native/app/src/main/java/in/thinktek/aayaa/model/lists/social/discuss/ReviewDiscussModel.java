package in.thinktek.aayaa.model.lists.social.discuss;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ReviewDiscussModel {
    @SerializedName("discuss_id")
    private final int discussId;
    @SerializedName("discuss_type")
    private final String discussType;
    @SerializedName("discuss_message")
    private final String discussMessage;
    @SerializedName("discuss_has_message")
    private final int discussHasMessage;
    @SerializedName("discuss_has_poll")
    private final int discussHasPoll;
    @SerializedName("discuss_number_of_options")
    private final int discussNumberOfOptions;
    @SerializedName("discuss_poll_expiry_date")
    private final String discussPollExpiryDate;
    @SerializedName("discuss_has_poll_expired")
    private final int discussHasPollExpired;
    @SerializedName("discuss_has_image")
    private final int discussHasImage;
    @SerializedName("discuss_image_link")
    private final String discussImageLink;
    @SerializedName("discuss_answer_room")
    private final String discussAnswerRoom;
    @SerializedName("discuss_is_flagged")
    private final int discussIsFlagged;
    @SerializedName("discuss_flag_reviewed")
    private final int discussFlagReviewed;
    @SerializedName("discuss_flag_count")
    private final int discussFlagCount;
    @SerializedName("discuss_like_count")
    private final int discussLinkCount;
    @SerializedName("discuss_fav_count")
    private final int discussFavCount;
    @SerializedName("discuss_message_count")
    private final int getDiscussMessageCount;
    @SerializedName("discuss_total_vote_count")
    private final int discussTotalVoteCount;
    @SerializedName("discuss_poll_one_vote_count")
    private final int discussPollOneVoteCount;
    @SerializedName("discuss_poll_two_vote_count")
    private final int discussPollTwoVoteCount;
    @SerializedName("discuss_poll_three_vote_count")
    private final int discussPollThreeVoteCount;
    @SerializedName("discuss_poll_four_vote_count")
    private final int discussPollFourVoteCount;
    @SerializedName("discuss_poll_five_vote_count")
    private final int discussPollFiveVoteCount;
    @SerializedName("discuss_poll_one_title")
    private final String discussPollOneTitle;
    @SerializedName("discuss_poll_two_title")
    private final String discussPollTwoVTitle;
    @SerializedName("discuss_poll_three_title")
    private final String discussPollThreeTitle;
    @SerializedName("discuss_poll_four_title")
    private final String discussPollFourTitle;
    @SerializedName("discuss_poll_five_title")
    private final String discussPollFiveTitle;
    @SerializedName("school_id")
    private final int schoolId;
    @SerializedName("school_name")
    private final String schoolName;
    @SerializedName("school_abb")
    private final String schoolAbb;
    @SerializedName("school_has_image")
    private final int schoolHasImage;
    @SerializedName("school_image_link")
    private final String schoolImageLink;
    @SerializedName("created_by_user_name")
    private final String createdByUserName;
    @SerializedName("created_by_user_sub_account_type")
    private final String createdByUserSubAccountType;
    @SerializedName("created_by_user_abb")
    private final String createdByUserAbb;
    @SerializedName("created_by_user_has_image")
    private final int createdByUserHasImage;
    @SerializedName("created_by_user_image_link")
    private final String createdByUserImageLink;
    @SerializedName("date_created")
    private final String dateCreated;

    public ReviewDiscussModel(int discussId, String discussType, String discussMessage, int discussHasMessage,
                              int discussHasPoll, int discussNumberOfOptions, String discussPollExpiryDate,
                              int discussHasPollExpired, int discussHasImage, String discussImageLink,
                              String discussAnswerRoom, int discussIsFlagged, int discussFlagReviewed,
                              int discussFlagCount, int discussLinkCount, int discussFavCount, int getDiscussMessageCount,
                              int discussTotalVoteCount, int discussPollOneVoteCount, int discussPollTwoVoteCount,
                              int discussPollThreeVoteCount, int discussPollFourVoteCount, int discussPollFiveVoteCount,
                              String discussPollOneTitle, String discussPollTwoVTitle, String discussPollThreeTitle,
                              String discussPollFourTitle, String discussPollFiveTitle, int schoolId, String schoolName,
                              String schoolAbb, int schoolHasImage, String schoolImageLink, String createdByUserName,
                              String createdByUserSubAccountType, String createdByUserAbb, int createdByUserHasImage,
                              String createdByUserImageLink, String dateCreated) {

        this.discussId = discussId;
        this.discussType = discussType;
        this.discussMessage = discussMessage;
        this.discussHasMessage = discussHasMessage;
        this.discussHasPoll = discussHasPoll;
        this.discussNumberOfOptions = discussNumberOfOptions;
        this.discussPollExpiryDate = discussPollExpiryDate;
        this.discussHasPollExpired = discussHasPollExpired;
        this.discussHasImage = discussHasImage;
        this.discussImageLink = discussImageLink;
        this.discussAnswerRoom = discussAnswerRoom;
        this.discussIsFlagged = discussIsFlagged;
        this.discussFlagReviewed = discussFlagReviewed;
        this.discussFlagCount = discussFlagCount;
        this.discussLinkCount = discussLinkCount;
        this.discussFavCount = discussFavCount;
        this.getDiscussMessageCount = getDiscussMessageCount;
        this.discussTotalVoteCount = discussTotalVoteCount;
        this.discussPollOneVoteCount = discussPollOneVoteCount;
        this.discussPollTwoVoteCount = discussPollTwoVoteCount;
        this.discussPollThreeVoteCount = discussPollThreeVoteCount;
        this.discussPollFourVoteCount = discussPollFourVoteCount;
        this.discussPollFiveVoteCount = discussPollFiveVoteCount;
        this.discussPollOneTitle = discussPollOneTitle;
        this.discussPollTwoVTitle = discussPollTwoVTitle;
        this.discussPollThreeTitle = discussPollThreeTitle;
        this.discussPollFourTitle = discussPollFourTitle;
        this.discussPollFiveTitle = discussPollFiveTitle;
        this.schoolId = schoolId;
        this.schoolName = schoolName;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.createdByUserName = createdByUserName;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.dateCreated = dateCreated;
    }

    public int getDiscussId() {
        return discussId;
    }

    public String getDiscussType() {
        return discussType;
    }

    public String getDiscussMessage() {
        return discussMessage;
    }

    public int getDiscussHasMessage() {
        return discussHasMessage;
    }

    public int getDiscussHasPoll() {
        return discussHasPoll;
    }

    public int getDiscussNumberOfOptions() {
        return discussNumberOfOptions;
    }

    public String getDiscussPollExpiryDate() {
        return discussPollExpiryDate;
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

    public int getDiscussIsFlagged() {
        return discussIsFlagged;
    }

    public int getDiscussFlagReviewed() {
        return discussFlagReviewed;
    }

    public int getDiscussFlagCount() {
        return discussFlagCount;
    }

    public int getDiscussLinkCount() {
        return discussLinkCount;
    }

    public int getDiscussFavCount() {
        return discussFavCount;
    }

    public int getGetDiscussMessageCount() {
        return getDiscussMessageCount;
    }

    public int getDiscussTotalVoteCount() {
        return discussTotalVoteCount;
    }

    public int getDiscussPollOneVoteCount() {
        return discussPollOneVoteCount;
    }

    public int getDiscussPollTwoVoteCount() {
        return discussPollTwoVoteCount;
    }

    public int getDiscussPollThreeVoteCount() {
        return discussPollThreeVoteCount;
    }

    public int getDiscussPollFourVoteCount() {
        return discussPollFourVoteCount;
    }

    public int getDiscussPollFiveVoteCount() {
        return discussPollFiveVoteCount;
    }

    public String getDiscussPollOneTitle() {
        return discussPollOneTitle;
    }

    public String getDiscussPollTwoVTitle() {
        return discussPollTwoVTitle;
    }

    public String getDiscussPollThreeTitle() {
        return discussPollThreeTitle;
    }

    public String getDiscussPollFourTitle() {
        return discussPollFourTitle;
    }

    public String getDiscussPollFiveTitle() {
        return discussPollFiveTitle;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getDateCreated() {
        return dateCreated;
    }
}
