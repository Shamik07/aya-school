package in.thinktek.aayaa.model.lists.notice;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class NoticeSentModel {
    @SerializedName("1")
    private final int notifyId;
    @SerializedName("2")
    private final String notifyTitle;
    @SerializedName("3")
    private final String notifyDescription;
    @SerializedName("4")
    private final int notifyHasImage;
    @SerializedName("5")
    private final String notifyImageLink;
    @SerializedName("6")
    private final String notifySentDate;
    @SerializedName("7")
    private final String notifySentTo;
    @SerializedName("8")
    private final String notifySentToUserAccountType;
    @SerializedName("9")
    private final String notifySentToUserAbb;
    @SerializedName("a")
    private final int notifySentToUserHasImage;
    @SerializedName("b")
    private final String notifySentToUserImageLink;
    @SerializedName("c")
    private final int sendToGuardians;
    @SerializedName("d")
    private final int sendToStudents;
    @SerializedName("e")
    private final int notifySent;
    @SerializedName("f")
    private final int noticeIsExpired;
    @SerializedName("g")
    private final String dateCreated;

    public NoticeSentModel(int notifyId, String notifyTitle, String notifyDescription,
                           int notifyHasImage, String notifyImageLink, String notifySentDate,
                           String notifySentTo, String notifySentToUserAccountType,
                           String notifySentToUserAbb, int notifySentToUserHasImage,
                           String notifySentToUserImageLink, int sendToGuardians,
                           int sendToStudents, int notifySent, int noticeIsExpired,
                           String dateCreated) {
        this.notifyId = notifyId;
        this.notifyTitle = notifyTitle;
        this.notifyDescription = notifyDescription;
        this.notifyHasImage = notifyHasImage;
        this.notifyImageLink = notifyImageLink;
        this.notifySentDate = notifySentDate;
        this.notifySentTo = notifySentTo;
        this.notifySentToUserAccountType = notifySentToUserAccountType;
        this.notifySentToUserAbb = notifySentToUserAbb;
        this.notifySentToUserHasImage = notifySentToUserHasImage;
        this.notifySentToUserImageLink = notifySentToUserImageLink;
        this.sendToGuardians = sendToGuardians;
        this.sendToStudents = sendToStudents;
        this.notifySent = notifySent;
        this.noticeIsExpired = noticeIsExpired;
        this.dateCreated = dateCreated;
    }

    public int getNotifyId() {
        return notifyId;
    }

    public String getNotifyTitle() {
        return notifyTitle;
    }

    public String getNotifyDescription() {
        return notifyDescription;
    }

    public int getNotifyHasImage() {
        return notifyHasImage;
    }

    public String getNotifyImageLink() {
        return notifyImageLink;
    }

    public String getNotifySentDate() {
        return notifySentDate;
    }

    public String getNotifySentTo() {
        return notifySentTo;
    }

    public String getNotifySentToUserAccountType() {
        return notifySentToUserAccountType;
    }

    public String getNotifySentToUserAbb() {
        return notifySentToUserAbb;
    }

    public int getNotifySentToUserHasImage() {
        return notifySentToUserHasImage;
    }

    public String getNotifySentToUserImageLink() {
        return notifySentToUserImageLink;
    }

    public int getSendToGuardians() {
        return sendToGuardians;
    }

    public int getSendToStudents() {
        return sendToStudents;
    }

    public int getNotifySent() {
        return notifySent;
    }

    public int getNoticeIsExpired() {
        return noticeIsExpired;
    }

    public String getDateCreated() {
        return dateCreated;
    }
}