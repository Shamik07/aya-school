package in.thinktek.aayaa.viewholder.manageUsers;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageUsersPrimeTrusteesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int trusteeId;
    private String userSubAccountType;
    private int userIsOnline;
    private String schoolName;
    private String trusteeJobTitle;
    private String trusteeName;
    private String trusteeAbb;
    private int trusteeHasImage;
    private String trusteeImageLink;
    private int trusteeReceiveSmsNotification;
    private int trusteeActivateApp;
    private String dateCreatedTag;

    ManageUsersPrimeTrusteesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageUsersPrimeTrusteesAbstractModelItem) {
            ManageUsersPrimeTrusteesAbstractModelItem inItem = (ManageUsersPrimeTrusteesAbstractModelItem) inObject;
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

    public int getTrusteeId() {
        return trusteeId;
    }

    public void setTrusteeId(int trusteeId) {
        this.trusteeId = trusteeId;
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

    public String getTrusteeJobTitle() {
        return trusteeJobTitle;
    }

    public void setTrusteeJobTitle(String trusteeJobTitle) {
        this.trusteeJobTitle = trusteeJobTitle;
    }

    public String getTrusteeName() {
        return trusteeName;
    }

    public void setTrusteeName(String trusteeName) {
        this.trusteeName = trusteeName;
    }

    public String getTrusteeAbb() {
        return trusteeAbb;
    }

    public void setTrusteeAbb(String trusteeAbb) {
        this.trusteeAbb = trusteeAbb;
    }

    public int getTrusteeHasImage() {
        return trusteeHasImage;
    }

    public void setTrusteeHasImage(int trusteeHasImage) {
        this.trusteeHasImage = trusteeHasImage;
    }

    public String getTrusteeImageLink() {
        return trusteeImageLink;
    }

    public void setTrusteeImageLink(String trusteeImageLink) {
        this.trusteeImageLink = trusteeImageLink;
    }

    public int getTrusteeReceiveSmsNotification() {
        return trusteeReceiveSmsNotification;
    }

    public void setTrusteeReceiveSmsNotification(int trusteeReceiveSmsNotification) {
        this.trusteeReceiveSmsNotification = trusteeReceiveSmsNotification;
    }

    public int getTrusteeActivateApp() {
        return trusteeActivateApp;
    }

    public void setTrusteeActivateApp(int trusteeActivateApp) {
        this.trusteeActivateApp = trusteeActivateApp;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }

    public void setDateCreatedTag(String dateCreatedTag) {
        this.dateCreatedTag = dateCreatedTag;
    }
}