package in.thinktek.aayaa.model.lists;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 28-09-2017.
 */

public class EnquiriesModel {
    @SerializedName("1")
    private final int enquiryId;
    @SerializedName("2")
    private final int enquiryType;

    @SerializedName("3")
    private final String enquiryTitle;
    @SerializedName("4")
    private final int enquiryHasImage;
    @SerializedName("5")
    private final String enquiryImageLink;
    @SerializedName("6")
    private final String enquiryUserAccountType;

    @SerializedName("7")
    private final int isClosed;
    @SerializedName("8")
    private final String enquiryRoom;

    @SerializedName("9")
    private final String schoolTitle;

    @SerializedName("a")
    private final int isOnline;
    @SerializedName("b")
    private final String userName;
    @SerializedName("c")
    private final String userAbb;
    @SerializedName("d")
    private final int userHasImage;
    @SerializedName("e")
    private final String userImageLink;

    @SerializedName("f")
    private final int unReadMessageCount;
    @SerializedName("g")
    private final int isMute;
    @SerializedName("h")
    private final String lastMessage;

    @SerializedName("i")
    private final String dateClosed;
    @SerializedName("j")
    private final String dateCreated;

    @SerializedName("l")
    private final String enquiryDescription;

    public EnquiriesModel(int enquiryId, int enquiryType, String enquiryTitle,
                          int enquiryHasImage, String enquiryImageLink, String enquiryUserAccountType,
                          int isClosed, String enquiryRoom, String schoolTitle,
                          int isOnline, String userName, String userAbb, int userHasImage,
                          String userImageLink, int unReadMessageCount, int isMute,
                          String lastMessage, String dateClosed, String dateCreated,
                          String enquiryDescription) {
        this.enquiryId = enquiryId;
        this.enquiryType = enquiryType;
        this.enquiryTitle = enquiryTitle;
        this.enquiryHasImage = enquiryHasImage;
        this.enquiryImageLink = enquiryImageLink;
        this.enquiryUserAccountType = enquiryUserAccountType;
        this.isClosed = isClosed;
        this.enquiryRoom = enquiryRoom;
        this.schoolTitle = schoolTitle;
        this.isOnline = isOnline;
        this.userName = userName;
        this.userAbb = userAbb;
        this.userHasImage = userHasImage;
        this.userImageLink = userImageLink;
        this.unReadMessageCount = unReadMessageCount;
        this.isMute = isMute;
        this.lastMessage = lastMessage;
        this.dateClosed = dateClosed;
        this.dateCreated = dateCreated;
        this.enquiryDescription = enquiryDescription;
    }

    public int getEnquiryId() {
        return enquiryId;
    }

    public int getEnquiryType() {
        return enquiryType;
    }

    public String getEnquiryTitle() {
        return enquiryTitle;
    }

    public int getEnquiryHasImage() {
        return enquiryHasImage;
    }

    public String getEnquiryImageLink() {
        return enquiryImageLink;
    }

    public String getEnquiryUserAccountType() {
        return enquiryUserAccountType;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public String getEnquiryRoom() {
        return enquiryRoom;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public int getIsOnline() {
        return isOnline;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public int getUnReadMessageCount() {
        return unReadMessageCount;
    }

    public int getIsMute() {
        return isMute;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public String getDateClosed() {
        return dateClosed;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getEnquiryDescription() {
        return enquiryDescription;
    }
}
