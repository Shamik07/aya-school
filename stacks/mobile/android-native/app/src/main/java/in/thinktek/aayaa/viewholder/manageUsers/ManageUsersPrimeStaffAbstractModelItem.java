package in.thinktek.aayaa.viewholder.manageUsers;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageUsersPrimeStaffAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int adapterPosition;
    private int staffId;
    private String userSubAccountType;
    private int userIsOnline;
    private String schoolName;
    private String staffJobTitle;
    private String staffName;
    private String staffAbb;
    private int staffHasImage;
    private String staffImageLink;
    private int staffReceiveSmsNotification;
    private int staffActivateApp;
    private String dateCreatedTag;

    ManageUsersPrimeStaffAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageUsersPrimeStaffAbstractModelItem) {
            ManageUsersPrimeStaffAbstractModelItem inItem = (ManageUsersPrimeStaffAbstractModelItem) inObject;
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

    public int getRootLayout() {
        return rootLayout;
    }

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public int getStaffId() {
        return staffId;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public String getStaffJobTitle() {
        return staffJobTitle;
    }

    public String getStaffName() {
        return staffName;
    }

    public String getStaffAbb() {
        return staffAbb;
    }

    public int getStaffHasImage() {
        return staffHasImage;
    }

    public String getStaffImageLink() {
        return staffImageLink;
    }

    public int getStaffReceiveSmsNotification() {
        return staffReceiveSmsNotification;
    }

    public int getStaffActivateApp() {
        return staffActivateApp;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public void setUserSubAccountType(String userSubAccountType) {
        this.userSubAccountType = userSubAccountType;
    }

    public void setUserIsOnline(int userIsOnline) {
        this.userIsOnline = userIsOnline;
    }

    public void setSchoolName(String schoolName) {
        this.schoolName = schoolName;
    }

    public void setStaffJobTitle(String staffJobTitle) {
        this.staffJobTitle = staffJobTitle;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public void setStaffAbb(String staffAbb) {
        this.staffAbb = staffAbb;
    }

    public void setStaffHasImage(int staffHasImage) {
        this.staffHasImage = staffHasImage;
    }

    public void setStaffImageLink(String staffImageLink) {
        this.staffImageLink = staffImageLink;
    }

    public void setStaffReceiveSmsNotification(int staffReceiveSmsNotification) {
        this.staffReceiveSmsNotification = staffReceiveSmsNotification;
    }

    public void setStaffActivateApp(int staffActivateApp) {
        this.staffActivateApp = staffActivateApp;
    }

    public void setDateCreatedTag(String dateCreatedTag) {
        this.dateCreatedTag = dateCreatedTag;
    }
}