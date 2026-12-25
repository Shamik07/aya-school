package in.thinktek.aayaa.model.individual.request;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualRequestModel {
    @SerializedName("1")
    private final int requestId;
    @SerializedName("2")
    private final String requestType;

    @SerializedName("3")
    private final String requestTitle;
    @SerializedName("4")
    private final String requestDescription;
    @SerializedName("5")
    private final int isLeaveApplication;
    @SerializedName("6")
    private final String leaveStartDate;
    @SerializedName("7")
    private final String leaveEndDate;
    
    @SerializedName("8")
    private final String createdByUserName;
    @SerializedName("9")
    private final int createdByUserHasImage;
    @SerializedName("a")
    private final String createdByUserImageLink;
    @SerializedName("b")
    private final String createdByUserAbb;
    @SerializedName("c")
    private final String createdByUserSubAccountType;
    @SerializedName("d")
    private final String createdByDate;
    @SerializedName("e")
    private final String createdByDateTag;
    
    @SerializedName("f")
    private final int isReplied;
    @SerializedName("g")
    private final int isApproved;

    @SerializedName("h")
    private final String replyTitle;
    @SerializedName("i")
    private final String replyDescription;

    @SerializedName("j")
    private final String repliedByUserName;
    @SerializedName("k")
    private final int repliedByUserHasImage;
    @SerializedName("l")
    private final String repliedByUserImageLink;
    @SerializedName("m")
    private final String repliedByUserAbb;
    @SerializedName("n")
    private final String repliedByUserSubAccountType;
    @SerializedName("o")
    private final String repliedByDate;
    @SerializedName("p")
    private final String repliedByDateTag;
    @SerializedName("q")
    private final int isCreator;
    @SerializedName("r")
    private final int isDeleted;

    public IndividualRequestModel(int requestId, String requestType, String requestTitle,
                                  String requestDescription, int isLeaveApplication, String leaveStartDate,
                                  String leaveEndDate, String createdByUserName, int createdByUserHasImage,
                                  String createdByUserImageLink, String createdByUserAbb, String createdByUserSubAccountType,
                                  String createdByDate, String createdByDateTag, int isReplied,
                                  int isApproved, String replyTitle, String replyDescription,
                                  String repliedByUserName, int repliedByUserHasImage, String repliedByUserImageLink,
                                  String repliedByUserAbb, String repliedByUserSubAccountType, String repliedByDate,
                                  String repliedByDateTag, int isCreator, int isDeleted) {
        this.requestId = requestId;
        this.requestType = requestType;
        this.requestTitle = requestTitle;
        this.requestDescription = requestDescription;
        this.isLeaveApplication = isLeaveApplication;
        this.leaveStartDate = leaveStartDate;
        this.leaveEndDate = leaveEndDate;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.createdByDate = createdByDate;
        this.createdByDateTag = createdByDateTag;
        this.isReplied = isReplied;
        this.isApproved = isApproved;
        this.replyTitle = replyTitle;
        this.replyDescription = replyDescription;
        this.repliedByUserName = repliedByUserName;
        this.repliedByUserHasImage = repliedByUserHasImage;
        this.repliedByUserImageLink = repliedByUserImageLink;
        this.repliedByUserAbb = repliedByUserAbb;
        this.repliedByUserSubAccountType = repliedByUserSubAccountType;
        this.repliedByDate = repliedByDate;
        this.repliedByDateTag = repliedByDateTag;
        this.isCreator = isCreator;
        this.isDeleted = isDeleted;
    }

    public int getRequestId() {
        return requestId;
    }

    public String getRequestType() {
        return requestType;
    }

    public String getRequestTitle() {
        return requestTitle;
    }

    public String getRequestDescription() {
        return requestDescription;
    }

    public int getIsLeaveApplication() {
        return isLeaveApplication;
    }

    public String getLeaveStartDate() {
        return leaveStartDate;
    }

    public String getLeaveEndDate() {
        return leaveEndDate;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getCreatedByDate() {
        return createdByDate;
    }

    public String getCreatedByDateTag() {
        return createdByDateTag;
    }

    public int getIsReplied() {
        return isReplied;
    }

    public int getIsApproved() {
        return isApproved;
    }

    public String getReplyTitle() {
        return replyTitle;
    }

    public String getReplyDescription() {
        return replyDescription;
    }

    public String getRepliedByUserName() {
        return repliedByUserName;
    }

    public int getRepliedByUserHasImage() {
        return repliedByUserHasImage;
    }

    public String getRepliedByUserImageLink() {
        return repliedByUserImageLink;
    }

    public String getRepliedByUserAbb() {
        return repliedByUserAbb;
    }

    public String getRepliedByUserSubAccountType() {
        return repliedByUserSubAccountType;
    }

    public String getRepliedByDate() {
        return repliedByDate;
    }

    public String getRepliedByDateTag() {
        return repliedByDateTag;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public int getIsDeleted() {
        return isDeleted;
    }
}
