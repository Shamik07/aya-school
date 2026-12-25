package in.thinktek.aayaa.viewholder.desk.notice;


import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class NoticeMyAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int noticeRootLayout;

    private int noticeId;
    private String noticeTitle;
    private String noticeDescription;
    private int noticeHasImage;
    private String noticeImageLink;
    private String noticeSentDate;
    private String noticeSentBy;
    private String noticeSentToUserAccountType;
    private String noticeSentToUserAbb;
    private int noticeSentToUserHasImage;
    private String noticeSentToUserImageLink;
    private String noticeType;

    NoticeMyAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof NoticeMyAbstractModelItem) {
            NoticeMyAbstractModelItem inItem = (NoticeMyAbstractModelItem) inObject;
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

    public int getNoticeRootLayout() {
        return noticeRootLayout;
    }

    public void setNoticeRootLayout(int noticeRootLayout) {
        this.noticeRootLayout = noticeRootLayout;
    }

    public int getNoticeId() {
        return noticeId;
    }

    public void setNoticeId(int noticeId) {
        this.noticeId = noticeId;
    }

    public String getNoticeTitle() {
        return noticeTitle;
    }

    public void setNoticeTitle(String noticeTitle) {
        this.noticeTitle = noticeTitle;
    }

    public String getNoticeDescription() {
        return noticeDescription;
    }

    public void setNoticeDescription(String noticeDescription) {
        this.noticeDescription = noticeDescription;
    }

    public int getNoticeHasImage() {
        return noticeHasImage;
    }

    public void setNoticeHasImage(int noticeHasImage) {
        this.noticeHasImage = noticeHasImage;
    }

    public String getNoticeImageLink() {
        return noticeImageLink;
    }

    public void setNoticeImageLink(String noticeImageLink) {
        this.noticeImageLink = noticeImageLink;
    }

    public String getNoticeSentDate() {
        return noticeSentDate;
    }

    public void setNoticeSentDate(String noticeSentDate) {
        this.noticeSentDate = noticeSentDate;
    }

    public String getNoticeSentBy() {
        return noticeSentBy;
    }

    public void setNoticeSentBy(String noticeSentBy) {
        this.noticeSentBy = noticeSentBy;
    }

    public String getNoticeSentToUserAccountType() {
        return noticeSentToUserAccountType;
    }

    public void setNoticeSentToUserAccountType(String noticeSentToUserAccountType) {
        this.noticeSentToUserAccountType = noticeSentToUserAccountType;
    }

    public String getNoticeSentToUserAbb() {
        return noticeSentToUserAbb;
    }

    public void setNoticeSentToUserAbb(String noticeSentToUserAbb) {
        this.noticeSentToUserAbb = noticeSentToUserAbb;
    }

    public int getNoticeSentToUserHasImage() {
        return noticeSentToUserHasImage;
    }

    public void setNoticeSentToUserHasImage(int noticeSentToUserHasImage) {
        this.noticeSentToUserHasImage = noticeSentToUserHasImage;
    }

    public String getNoticeSentToUserImageLink() {
        return noticeSentToUserImageLink;
    }

    public void setNoticeSentToUserImageLink(String noticeSentToUserImageLink) {
        this.noticeSentToUserImageLink = noticeSentToUserImageLink;
    }

    public String getNoticeType() {
        return noticeType;
    }

    public void setNoticeType(String noticeType) {
        this.noticeType = noticeType;
    }
}