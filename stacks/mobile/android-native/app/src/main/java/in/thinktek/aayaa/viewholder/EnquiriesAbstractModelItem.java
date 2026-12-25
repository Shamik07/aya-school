package in.thinktek.aayaa.viewholder;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class EnquiriesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int manageGuestSchoolEnquiryAdapterPosition;

    private int enquiryId;
    private int enquiryType;

    private String enquiryTitle;
    private int enquiryHasImage;
    private String enquiryImageLink;
    private String enquiryUserAccountType;

    private int isClosed;
    private String enquiryRoom;

    private String schoolTitle;

    private int isOnline;
    private String userName;
    private String userAbb;
    private int userHasImage;
    private String userImageLink;

    private int unReadMessageCount;
    private int isMute;
    private String lastMessage;
    private String dateClosed;
    private String dateCreated;
    private String databaseType;
    private String enquiryDescription;

    private String enquiryHeaderType;

    EnquiriesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof EnquiriesAbstractModelItem) {
            EnquiriesAbstractModelItem inItem = (EnquiriesAbstractModelItem) inObject;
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

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getManageGuestSchoolEnquiryAdapterPosition() {
        return manageGuestSchoolEnquiryAdapterPosition;
    }

    public void setManageGuestSchoolEnquiryAdapterPosition(int manageGuestSchoolEnquiryAdapterPosition) {
        this.manageGuestSchoolEnquiryAdapterPosition = manageGuestSchoolEnquiryAdapterPosition;
    }

    public int getEnquiryId() {
        return enquiryId;
    }

    public void setEnquiryId(int enquiryId) {
        this.enquiryId = enquiryId;
    }

    public int getEnquiryType() {
        return enquiryType;
    }

    public void setEnquiryType(int enquiryType) {
        this.enquiryType = enquiryType;
    }

    public String getEnquiryTitle() {
        return enquiryTitle;
    }

    public void setEnquiryTitle(String enquiryTitle) {
        this.enquiryTitle = enquiryTitle;
    }

    public int getEnquiryHasImage() {
        return enquiryHasImage;
    }

    public void setEnquiryHasImage(int enquiryHasImage) {
        this.enquiryHasImage = enquiryHasImage;
    }

    public String getEnquiryImageLink() {
        return enquiryImageLink;
    }

    public void setEnquiryImageLink(String enquiryImageLink) {
        this.enquiryImageLink = enquiryImageLink;
    }

    public String getEnquiryUserAccountType() {
        return enquiryUserAccountType;
    }

    public void setEnquiryUserAccountType(String enquiryUserAccountType) {
        this.enquiryUserAccountType = enquiryUserAccountType;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public void setIsClosed(int isClosed) {
        this.isClosed = isClosed;
    }

    public String getEnquiryRoom() {
        return enquiryRoom;
    }

    public void setEnquiryRoom(String enquiryRoom) {
        this.enquiryRoom = enquiryRoom;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public void setSchoolTitle(String schoolTitle) {
        this.schoolTitle = schoolTitle;
    }

    public int getIsOnline() {
        return isOnline;
    }

    public void setIsOnline(int isOnline) {
        this.isOnline = isOnline;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public void setUserAbb(String userAbb) {
        this.userAbb = userAbb;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public void setUserHasImage(int userHasImage) {
        this.userHasImage = userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public void setUserImageLink(String userImageLink) {
        this.userImageLink = userImageLink;
    }

    public int getUnReadMessageCount() {
        return unReadMessageCount;
    }

    public void setUnReadMessageCount(int unReadMessageCount) {
        this.unReadMessageCount = unReadMessageCount;
    }

    public int getIsMute() {
        return isMute;
    }

    public void setIsMute(int isMute) {
        this.isMute = isMute;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public String getDateClosed() {
        return dateClosed;
    }

    public void setDateClosed(String dateClosed) {
        this.dateClosed = dateClosed;
    }

    public String getDatabaseType() {
        return databaseType;
    }

    public void setDatabaseType(String databaseType) {
        this.databaseType = databaseType;
    }

    public String getEnquiryHeaderType() {
        return enquiryHeaderType;
    }

    public void setEnquiryHeaderType(String enquiryHeaderType) {
        this.enquiryHeaderType = enquiryHeaderType;
    }

    public String getEnquiryDescription() {
        return enquiryDescription;
    }

    public void setEnquiryDescription(String enquiryDescription) {
        this.enquiryDescription = enquiryDescription;
    }
}