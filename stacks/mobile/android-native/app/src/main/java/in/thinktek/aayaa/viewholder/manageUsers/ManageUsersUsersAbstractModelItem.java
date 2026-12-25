package in.thinktek.aayaa.viewholder.manageUsers;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageUsersUsersAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {


    private String id;
    private int rootLayout;
    private int adapterPosition;

    private String userId;
    private String userName;
    private String userPhone;
    private String userEmail;
    private String userAbb;
    private String userDateCreated;
    private int userHasImage;
    private String userImageLink;
    private int userIsOnline;
    private int userIsPrime;
    private int userIsBlocked;
    private String userLastSeen;
    private int userOtpVerified;
    private String userAppVersion;
    private String primaryUserAccountType;
    private String schoolName;


    ManageUsersUsersAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageUsersUsersAbstractModelItem) {
            ManageUsersUsersAbstractModelItem inItem = (ManageUsersUsersAbstractModelItem) inObject;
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

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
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

    public String getUserDateCreated() {
        return userDateCreated;
    }

    public void setUserDateCreated(String userDateCreated) {
        this.userDateCreated = userDateCreated;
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

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public void setUserIsOnline(int userIsOnline) {
        this.userIsOnline = userIsOnline;
    }

    public int getUserIsPrime() {
        return userIsPrime;
    }

    public void setUserIsPrime(int userIsPrime) {
        this.userIsPrime = userIsPrime;
    }

    public int getUserIsBlocked() {
        return userIsBlocked;
    }

    public void setUserIsBlocked(int userIsBlocked) {
        this.userIsBlocked = userIsBlocked;
    }

    public String getUserLastSeen() {
        return userLastSeen;
    }

    public void setUserLastSeen(String userLastSeen) {
        this.userLastSeen = userLastSeen;
    }

    public int getUserOtpVerified() {
        return userOtpVerified;
    }

    public void setUserOtpVerified(int userOtpVerified) {
        this.userOtpVerified = userOtpVerified;
    }

    public String getUserAppVersion() {
        return userAppVersion;
    }

    public void setUserAppVersion(String userAppVersion) {
        this.userAppVersion = userAppVersion;
    }

    public String getPrimaryUserAccountType() {
        return primaryUserAccountType;
    }

    public void setPrimaryUserAccountType(String primaryUserAccountType) {
        this.primaryUserAccountType = primaryUserAccountType;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public void setSchoolName(String schoolName) {
        this.schoolName = schoolName;
    }
}