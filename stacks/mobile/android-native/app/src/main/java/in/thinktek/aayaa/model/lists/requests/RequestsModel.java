package in.thinktek.aayaa.model.lists.requests;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class RequestsModel {
    @SerializedName("1")
    private final int requestId;

    @SerializedName("2")
    private final String requestTitle;
    @SerializedName("3")
    private final String requestDescription;
    @SerializedName("4")
    private final int isApproved;
    @SerializedName("5")
    private final int isReplied;
    @SerializedName("6")
    private final int isOnline;
    @SerializedName("7")
    private final String replyUserName;
    @SerializedName("8")
    private final int replyUserHasImage;
    @SerializedName("9")
    private final String replyUserImageLink;
    @SerializedName("a")
    private final String replyUserAbb;
    @SerializedName("b")
    private final String replyUserSubAccountType;

    @SerializedName("c")
    private final String replyTitle;
    @SerializedName("d")
    private final String dateReplied;
    @SerializedName("e")
    private final String createdByUserName;
    @SerializedName("f")
    private final int createdByUserHasImage;
    @SerializedName("g")
    private final String createdByUserAbb;
    @SerializedName("h")
    private final String createdByUserImageLink;
    @SerializedName("i")
    private final String createdByUserSubAccountType;
    @SerializedName("j")
    private final String dateCreated;

    @SerializedName("k")
    private final int isLeaveApplication;
    @SerializedName("l")
    private final String leaveFromDate;
    @SerializedName("m")
    private final String leaveToDate;
    @SerializedName("n")
    private final String leaveNumberOfDays;

    @SerializedName("o")
    private final int isCreator;

    public RequestsModel(int requestId, String requestTitle, String requestDescription,
                         int isApproved, int isReplied, int isOnline, String replyUserName,
                         int replyUserHasImage, String replyUserImageLink, String replyUserAbb,
                         String replyUserSubAccountType, String replyTitle, String dateReplied,
                         String createdByUserName, int createdByUserHasImage, String createdByUserAbb,
                         String createdByUserImageLink, String createdByUserSubAccountType,
                         String dateCreated, int isLeaveApplication, String leaveFromDate,
                         String leaveToDate, String leaveNumberOfDays, int isCreator) {
        this.requestId = requestId;
        this.requestTitle = requestTitle;
        this.requestDescription = requestDescription;
        this.isApproved = isApproved;
        this.isReplied = isReplied;
        this.isOnline = isOnline;
        this.replyUserName = replyUserName;
        this.replyUserHasImage = replyUserHasImage;
        this.replyUserImageLink = replyUserImageLink;
        this.replyUserAbb = replyUserAbb;
        this.replyUserSubAccountType = replyUserSubAccountType;
        this.replyTitle = replyTitle;
        this.dateReplied = dateReplied;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.isLeaveApplication = isLeaveApplication;
        this.leaveFromDate = leaveFromDate;
        this.leaveToDate = leaveToDate;
        this.leaveNumberOfDays = leaveNumberOfDays;
        this.isCreator = isCreator;
    }

    public int getRequestId() {
        return requestId;
    }

    public String getRequestTitle() {
        return requestTitle;
    }

    public String getRequestDescription() {
        return requestDescription;
    }

    public int getIsApproved() {
        return isApproved;
    }

    public int getIsReplied() {
        return isReplied;
    }

    public int getIsOnline() {
        return isOnline;
    }

    public String getReplyUserName() {
        return replyUserName;
    }

    public int getReplyUserHasImage() {
        return replyUserHasImage;
    }

    public String getReplyUserImageLink() {
        return replyUserImageLink;
    }

    public String getReplyUserAbb() {
        return replyUserAbb;
    }

    public String getReplyUserSubAccountType() {
        return replyUserSubAccountType;
    }

    public String getReplyTitle() {
        return replyTitle;
    }

    public String getDateReplied() {
        return dateReplied;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public int getIsLeaveApplication() {
        return isLeaveApplication;
    }

    public String getLeaveFromDate() {
        return leaveFromDate;
    }

    public String getLeaveToDate() {
        return leaveToDate;
    }

    public String getLeaveNumberOfDays() {
        return leaveNumberOfDays;
    }

    public int getIsCreator() {
        return isCreator;
    }
}
