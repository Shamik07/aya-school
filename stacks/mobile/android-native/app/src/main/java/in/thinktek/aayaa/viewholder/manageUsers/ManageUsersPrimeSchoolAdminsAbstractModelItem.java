package in.thinktek.aayaa.viewholder.manageUsers;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageUsersPrimeSchoolAdminsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int schoolAdminId;
    private String userSubAccountType;
    private int userIsOnline;
    private String schoolName;
    private String schoolAdminJobTitle;
    private String schoolAdminName;
    private String schoolAdminAbb;
    private int schoolAdminHasImage;
    private String schoolAdminImageLink;
    private int schoolAdminReceiveSmsNotification;
    private int schoolAdminActivateApp;
    private String dateCreatedTag;

    ManageUsersPrimeSchoolAdminsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageUsersPrimeSchoolAdminsAbstractModelItem) {
            ManageUsersPrimeSchoolAdminsAbstractModelItem inItem = (ManageUsersPrimeSchoolAdminsAbstractModelItem) inObject;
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

    public int getSchoolAdminId() {
        return schoolAdminId;
    }

    public void setSchoolAdminId(int schoolAdminId) {
        this.schoolAdminId = schoolAdminId;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public void setUserSubAccountType(String userSubAccountType) {
        this.userSubAccountType = userSubAccountType;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public void setUserIsOnline(int userIsOnline) {
        this.userIsOnline = userIsOnline;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public void setSchoolName(String schoolName) {
        this.schoolName = schoolName;
    }

    public String getSchoolAdminJobTitle() {
        return schoolAdminJobTitle;
    }

    public void setSchoolAdminJobTitle(String schoolAdminJobTitle) {
        this.schoolAdminJobTitle = schoolAdminJobTitle;
    }

    public String getSchoolAdminName() {
        return schoolAdminName;
    }

    public void setSchoolAdminName(String schoolAdminName) {
        this.schoolAdminName = schoolAdminName;
    }

    public String getSchoolAdminAbb() {
        return schoolAdminAbb;
    }

    public void setSchoolAdminAbb(String schoolAdminAbb) {
        this.schoolAdminAbb = schoolAdminAbb;
    }

    public int getSchoolAdminHasImage() {
        return schoolAdminHasImage;
    }

    public void setSchoolAdminHasImage(int schoolAdminHasImage) {
        this.schoolAdminHasImage = schoolAdminHasImage;
    }

    public String getSchoolAdminImageLink() {
        return schoolAdminImageLink;
    }

    public void setSchoolAdminImageLink(String schoolAdminImageLink) {
        this.schoolAdminImageLink = schoolAdminImageLink;
    }

    public int getSchoolAdminReceiveSmsNotification() {
        return schoolAdminReceiveSmsNotification;
    }

    public void setSchoolAdminReceiveSmsNotification(int schoolAdminReceiveSmsNotification) {
        this.schoolAdminReceiveSmsNotification = schoolAdminReceiveSmsNotification;
    }

    public int getSchoolAdminActivateApp() {
        return schoolAdminActivateApp;
    }

    public void setSchoolAdminActivateApp(int schoolAdminActivateApp) {
        this.schoolAdminActivateApp = schoolAdminActivateApp;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }

    public void setDateCreatedTag(String dateCreatedTag) {
        this.dateCreatedTag = dateCreatedTag;
    }
}