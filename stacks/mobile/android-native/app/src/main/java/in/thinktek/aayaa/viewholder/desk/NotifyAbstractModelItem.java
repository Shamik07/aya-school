package in.thinktek.aayaa.viewholder.desk;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class NotifyAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int notifyId;
    private int rootLayout;
    private String notifyTitle;
    private String notifyDescription;
    private int notifyHasImage;
    private String notifyImageLink;
    private String notifySentDate;
    private String notifySentTo;
    private String notifySentToUserAccountType;
    private int notifySentToUserHasImage;
    private String notifySentToUserImageLink;
    private String notifySentToUserAbb;
    private String notifyType;
    private String notifyHeaderType;
    private int notifyAdapterPosition;
    private int notifySent;
    private int noticeIsExpired;
    private boolean noNoticesFound;
    private int sendToGuardians;
    private int sendToStudents;
    private String dateCreated;


    NotifyAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof NotifyAbstractModelItem) {
            NotifyAbstractModelItem inItem = (NotifyAbstractModelItem) inObject;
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

    public int getNotifyId() {
        return notifyId;
    }

    public void setNotifyId(int notifyId) {
        this.notifyId = notifyId;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public String getNotifyTitle() {
        return notifyTitle;
    }

    public void setNotifyTitle(String notifyTitle) {
        this.notifyTitle = notifyTitle;
    }

    public int getNotifyHasImage() {
        return notifyHasImage;
    }

    public void setNotifyHasImage(int notifyHasImage) {
        this.notifyHasImage = notifyHasImage;
    }

    public String getNotifyImageLink() {
        return notifyImageLink;
    }

    public void setNotifyImageLink(String notifyImageLink) {
        this.notifyImageLink = notifyImageLink;
    }

    public String getNotifySentDate() {
        return notifySentDate;
    }

    public void setNotifySentDate(String notifySentDate) {
        this.notifySentDate = notifySentDate;
    }

    public String getNotifySentTo() {
        return notifySentTo;
    }

    public void setNotifySentTo(String notifySentTo) {
        this.notifySentTo = notifySentTo;
    }

    public String getNotifySentToUserAccountType() {
        return notifySentToUserAccountType;
    }

    public void setNotifySentToUserAccountType(String notifySentToUserAccountType) {
        this.notifySentToUserAccountType = notifySentToUserAccountType;
    }

    public int getNotifySentToUserHasImage() {
        return notifySentToUserHasImage;
    }

    public void setNotifySentToUserHasImage(int notifySentToUserHasImage) {
        this.notifySentToUserHasImage = notifySentToUserHasImage;
    }

    public String getNotifySentToUserImageLink() {
        return notifySentToUserImageLink;
    }

    public void setNotifySentToUserImageLink(String notifySentToUserImageLink) {
        this.notifySentToUserImageLink = notifySentToUserImageLink;
    }

    public String getNotifySentToUserAbb() {
        return notifySentToUserAbb;
    }

    public void setNotifySentToUserAbb(String notifySentToUserAbb) {
        this.notifySentToUserAbb = notifySentToUserAbb;
    }

    public String getNotifyDescription() {
        return notifyDescription;
    }

    public void setNotifyDescription(String notifyDescription) {
        this.notifyDescription = notifyDescription;
    }

    public String getNotifyType() {
        return notifyType;
    }

    public void setNotifyType(String notifyType) {
        this.notifyType = notifyType;
    }

    public int getNotifyAdapterPosition() {
        return notifyAdapterPosition;
    }

    public void setNotifyAdapterPosition(int notifyAdapterPosition) {
        this.notifyAdapterPosition = notifyAdapterPosition;
    }

    public int getNotifySent() {
        return notifySent;
    }

    public void setNotifySent(int notifySent) {
        this.notifySent = notifySent;
    }

    public String getNotifyHeaderType() {
        return notifyHeaderType;
    }

    public void setNotifyHeaderType(String notifyHeaderType) {
        this.notifyHeaderType = notifyHeaderType;
    }

    public int getNoticeIsExpired() {
        return noticeIsExpired;
    }

    public void setNoticeIsExpired(int noticeIsExpired) {
        this.noticeIsExpired = noticeIsExpired;
    }

    boolean isNoNoticesFound() {
        return noNoticesFound;
    }

    public void setNoNoticesFound(boolean noNoticesFound) {
        this.noNoticesFound = noNoticesFound;
    }

    public int getSendToGuardians() {
        return sendToGuardians;
    }

    public void setSendToGuardians(int sendToGuardians) {
        this.sendToGuardians = sendToGuardians;
    }

    public int getSendToStudents() {
        return sendToStudents;
    }

    public void setSendToStudents(int sendToStudents) {
        this.sendToStudents = sendToStudents;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }
}