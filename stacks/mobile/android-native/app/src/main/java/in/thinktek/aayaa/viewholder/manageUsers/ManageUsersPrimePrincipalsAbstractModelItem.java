package in.thinktek.aayaa.viewholder.manageUsers;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageUsersPrimePrincipalsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int principalId;
    private String userSubAccountType;
    private int userIsOnline;
    private String schoolName;
    private String principalJobTitle;
    private String principalName;
    private String principalAbb;
    private int principalHasImage;
    private String principalImageLink;
    private int principalReceiveSmsNotification;
    private int principalActivateApp;
    private String dateCreatedTag;

    ManageUsersPrimePrincipalsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageUsersPrimePrincipalsAbstractModelItem) {
            ManageUsersPrimePrincipalsAbstractModelItem inItem = (ManageUsersPrimePrincipalsAbstractModelItem) inObject;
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

    public int getPrincipalId() {
        return principalId;
    }

    public void setPrincipalId(int principalId) {
        this.principalId = principalId;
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

    public String getPrincipalJobTitle() {
        return principalJobTitle;
    }

    public void setPrincipalJobTitle(String principalJobTitle) {
        this.principalJobTitle = principalJobTitle;
    }

    public String getPrincipalName() {
        return principalName;
    }

    public void setPrincipalName(String principalName) {
        this.principalName = principalName;
    }

    public String getPrincipalAbb() {
        return principalAbb;
    }

    public void setPrincipalAbb(String principalAbb) {
        this.principalAbb = principalAbb;
    }

    public int getPrincipalHasImage() {
        return principalHasImage;
    }

    public void setPrincipalHasImage(int principalHasImage) {
        this.principalHasImage = principalHasImage;
    }

    public String getPrincipalImageLink() {
        return principalImageLink;
    }

    public void setPrincipalImageLink(String principalImageLink) {
        this.principalImageLink = principalImageLink;
    }

    public int getPrincipalReceiveSmsNotification() {
        return principalReceiveSmsNotification;
    }

    public void setPrincipalReceiveSmsNotification(int principalReceiveSmsNotification) {
        this.principalReceiveSmsNotification = principalReceiveSmsNotification;
    }

    public int getPrincipalActivateApp() {
        return principalActivateApp;
    }

    public void setPrincipalActivateApp(int principalActivateApp) {
        this.principalActivateApp = principalActivateApp;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }

    public void setDateCreatedTag(String dateCreatedTag) {
        this.dateCreatedTag = dateCreatedTag;
    }
}