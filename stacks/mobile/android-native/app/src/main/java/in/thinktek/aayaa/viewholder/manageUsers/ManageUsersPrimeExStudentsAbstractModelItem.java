package in.thinktek.aayaa.viewholder.manageUsers;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageUsersPrimeExStudentsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int exStudentId;
    private String userSubAccountType;
    private int userIsOnline;
    private String schoolName;
    private String yearName;
    private String exStudentName;
    private String exStudentAbb;
    private int exStudentHasImage;
    private String exStudentImageLink;
    private int exStudentReceiveSmsNotification;
    private int exStudentActivateApp;
    private String dateCreatedTag;

    ManageUsersPrimeExStudentsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageUsersPrimeExStudentsAbstractModelItem) {
            ManageUsersPrimeExStudentsAbstractModelItem inItem = (ManageUsersPrimeExStudentsAbstractModelItem) inObject;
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

    public int getExStudentId() {
        return exStudentId;
    }

    public void setExStudentId(int exStudentId) {
        this.exStudentId = exStudentId;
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

    public String getYearName() {
        return yearName;
    }

    public void setYearName(String yearName) {
        this.yearName = yearName;
    }

    public String getExStudentName() {
        return exStudentName;
    }

    public void setExStudentName(String exStudentName) {
        this.exStudentName = exStudentName;
    }

    public String getExStudentAbb() {
        return exStudentAbb;
    }

    public void setExStudentAbb(String exStudentAbb) {
        this.exStudentAbb = exStudentAbb;
    }

    public int getExStudentHasImage() {
        return exStudentHasImage;
    }

    public void setExStudentHasImage(int exStudentHasImage) {
        this.exStudentHasImage = exStudentHasImage;
    }

    public String getExStudentImageLink() {
        return exStudentImageLink;
    }

    public void setExStudentImageLink(String exStudentImageLink) {
        this.exStudentImageLink = exStudentImageLink;
    }

    public int getExStudentReceiveSmsNotification() {
        return exStudentReceiveSmsNotification;
    }

    public void setExStudentReceiveSmsNotification(int exStudentReceiveSmsNotification) {
        this.exStudentReceiveSmsNotification = exStudentReceiveSmsNotification;
    }

    public int getExStudentActivateApp() {
        return exStudentActivateApp;
    }

    public void setExStudentActivateApp(int exStudentActivateApp) {
        this.exStudentActivateApp = exStudentActivateApp;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }

    public void setDateCreatedTag(String dateCreatedTag) {
        this.dateCreatedTag = dateCreatedTag;
    }
}