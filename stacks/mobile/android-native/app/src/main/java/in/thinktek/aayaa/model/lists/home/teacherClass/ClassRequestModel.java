package in.thinktek.aayaa.model.lists.home.teacherClass;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClassRequestModel {
    @SerializedName("1")
    private final int requestClassTeacherId;
    @SerializedName("2")
    public String requestTitle;
    @SerializedName("3")
    public String requestDescription;
    @SerializedName("4")
    public String createdByUserName;
    @SerializedName("5")
    public int createdByUserHasImage;
    @SerializedName("6")
    public String createdByUserAbb;
    @SerializedName("7")
    public String createdByUserImageLink;
    @SerializedName("8")
    public String createdByUserSubAccountType;
    @SerializedName("9")
    public String dateCreated;
    @SerializedName("a")
    public String dateCreatedTimeStamp;
    @SerializedName("b")
    public int isApproved;
    @SerializedName("c")
    public String replyTitle;
    @SerializedName("d")
    public String dateReplied;
    @SerializedName("e")
    public String numberOfDays;
    @SerializedName("f")
    public String startDate;
    @SerializedName("g")
    public String endDate;
    @SerializedName("h")
    private final int isOnline;

    public ClassRequestModel(int requestClassTeacherId, String requestTitle, String requestDescription,
                             String createdByUserName, int createdByUserHasImage, String createdByUserAbb,
                             String createdByUserImageLink, String createdByUserSubAccountType, String dateCreated,
                             String dateCreatedTimeStamp, int isApproved, String replyTitle,
                             String dateReplied, String numberOfDays, String startDate,
                             String endDate, int isOnline) {
        this.requestClassTeacherId = requestClassTeacherId;
        this.requestTitle = requestTitle;
        this.requestDescription = requestDescription;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateCreatedTimeStamp = dateCreatedTimeStamp;
        this.isApproved = isApproved;
        this.replyTitle = replyTitle;
        this.dateReplied = dateReplied;
        this.numberOfDays = numberOfDays;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isOnline = isOnline;
    }

    public int getRequestClassTeacherId() {
        return requestClassTeacherId;
    }

    public String getRequestTitle() {
        return requestTitle;
    }

    public String getRequestDescription() {
        return requestDescription;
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

    public String getDateCreatedTimeStamp() {
        return dateCreatedTimeStamp;
    }

    public int getIsApproved() {
        return isApproved;
    }

    public String getReplyTitle() {
        return replyTitle;
    }

    public String getDateReplied() {
        return dateReplied;
    }

    public String getNumberOfDays() {
        return numberOfDays;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public int getIsOnline() {
        return isOnline;
    }
}

