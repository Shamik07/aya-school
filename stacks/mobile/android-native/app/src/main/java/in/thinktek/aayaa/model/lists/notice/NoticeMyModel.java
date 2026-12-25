package in.thinktek.aayaa.model.lists.notice;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class NoticeMyModel {
    @SerializedName("1")
    private final int noticeId;
    @SerializedName("2")
    private final String noticeTitle;
    @SerializedName("3")
    private final String noticeDescription;
    @SerializedName("4")
    private final int noticeHasImage;
    @SerializedName("5")
    private final String noticeImageLink;
    @SerializedName("6")
    private final String noticeSentDate;
    @SerializedName("7")
    private final String noticeSentBy;
    @SerializedName("8")
    private final String noticeSentToUserAccountType;
    @SerializedName("9")
    private final String noticeSentToUserAbb;
    @SerializedName("a")
    private final int noticeSentToUserHasImage;
    @SerializedName("b")
    private final String noticeSentToUserImageLink;
    @SerializedName("c")
    private final String noticeType;

    public NoticeMyModel(int noticeId, String noticeTitle, String noticeDescription,
                         int noticeHasImage, String noticeImageLink, String noticeSentDate,
                         String noticeSentBy, String noticeSentToUserAccountType,
                         String noticeSentToUserAbb, int noticeSentToUserHasImage,
                         String noticeSentToUserImageLink, String noticeType) {
        this.noticeId = noticeId;
        this.noticeTitle = noticeTitle;
        this.noticeDescription = noticeDescription;
        this.noticeHasImage = noticeHasImage;
        this.noticeImageLink = noticeImageLink;
        this.noticeSentDate = noticeSentDate;
        this.noticeSentBy = noticeSentBy;
        this.noticeSentToUserAccountType = noticeSentToUserAccountType;
        this.noticeSentToUserAbb = noticeSentToUserAbb;
        this.noticeSentToUserHasImage = noticeSentToUserHasImage;
        this.noticeSentToUserImageLink = noticeSentToUserImageLink;
        this.noticeType = noticeType;
    }

    public int getNoticeId() {
        return noticeId;
    }

    public String getNoticeTitle() {
        return noticeTitle;
    }

    public String getNoticeDescription() {
        return noticeDescription;
    }

    public int getNoticeHasImage() {
        return noticeHasImage;
    }

    public String getNoticeImageLink() {
        return noticeImageLink;
    }

    public String getNoticeSentDate() {
        return noticeSentDate;
    }

    public String getNoticeSentBy() {
        return noticeSentBy;
    }

    public String getNoticeSentToUserAccountType() {
        return noticeSentToUserAccountType;
    }

    public String getNoticeSentToUserAbb() {
        return noticeSentToUserAbb;
    }

    public int getNoticeSentToUserHasImage() {
        return noticeSentToUserHasImage;
    }

    public String getNoticeSentToUserImageLink() {
        return noticeSentToUserImageLink;
    }

    public String getNoticeType() {
        return noticeType;
    }
}