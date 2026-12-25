package in.thinktek.aayaa.viewholder.schoolUsers;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SchoolUsersStaffAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int schoolUsersStaffRootLayout;
    private int schoolUsersStaffAdapterPosition;

    private int staffId;
    private String userName;
    private String userPhone;
    private String userEmail;
    private String userAbb;
    private String userJobTitle;
    private String userImageLink;
    private int userHasImage;
    private int userIsOnline;
    private String userSubAccountType;
    private boolean showCallOption = true;

    private String sendTo;

    SchoolUsersStaffAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SchoolUsersStaffAbstractModelItem) {
            SchoolUsersStaffAbstractModelItem inItem = (SchoolUsersStaffAbstractModelItem) inObject;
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

    int getSchoolUsersStaffRootLayout() {
        return schoolUsersStaffRootLayout;
    }

    public void setSchoolUsersStaffRootLayout(int schoolUsersStaffRootLayout) {
        this.schoolUsersStaffRootLayout = schoolUsersStaffRootLayout;
    }

    public int getSchoolUsersStaffAdapterPosition() {
        return schoolUsersStaffAdapterPosition;
    }

    public void setSchoolUsersStaffAdapterPosition(int schoolUsersStaffAdapterPosition) {
        this.schoolUsersStaffAdapterPosition = schoolUsersStaffAdapterPosition;
    }

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserPhone() {
        return userPhone;
    }

    public void setUserPhone(String userPhone) {
        this.userPhone = userPhone;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public void setUserAbb(String userAbb) {
        this.userAbb = userAbb;
    }

    public String getUserJobTitle() {
        return userJobTitle;
    }

    public void setUserJobTitle(String userJobTitle) {
        this.userJobTitle = userJobTitle;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public void setUserImageLink(String userImageLink) {
        this.userImageLink = userImageLink;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public void setUserHasImage(int userHasImage) {
        this.userHasImage = userHasImage;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public void setUserIsOnline(int userIsOnline) {
        this.userIsOnline = userIsOnline;
    }

    public String getSendTo() {
        return sendTo;
    }

    public void setSendTo(String sendTo) {
        this.sendTo = sendTo;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public void setUserSubAccountType(String userSubAccountType) {
        this.userSubAccountType = userSubAccountType;
    }

    public boolean isShowCallOption() {
        return showCallOption;
    }

    public void setShowCallOption(boolean showCallOption) {
        this.showCallOption = showCallOption;
    }
}