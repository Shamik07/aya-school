package in.thinktek.aayaa.viewholder.schoolUsers;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SchoolUsersPrincipalsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int schoolUsersPrincipalsRootLayout;
    private int schoolUsersPrincipalsAdapterPosition;

    private int principalId;
    private String userName;
    private String userPhone;
    private String userEmail;
    private String userAbb;
    private String userJobTitle;
    private String userImageLink;
    private int userHasImage;
    private int userIsOnline;
    private String sendTo;
    private String userSubAccountType;
    private boolean showCallOption = true;

    SchoolUsersPrincipalsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SchoolUsersPrincipalsAbstractModelItem) {
            SchoolUsersPrincipalsAbstractModelItem inItem = (SchoolUsersPrincipalsAbstractModelItem) inObject;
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

    public int getSchoolUsersPrincipalsRootLayout() {
        return schoolUsersPrincipalsRootLayout;
    }

    public void setSchoolUsersPrincipalsRootLayout(int schoolUsersPrincipalsRootLayout) {
        this.schoolUsersPrincipalsRootLayout = schoolUsersPrincipalsRootLayout;
    }

    public int getSchoolUsersPrincipalsAdapterPosition() {
        return schoolUsersPrincipalsAdapterPosition;
    }

    public void setSchoolUsersPrincipalsAdapterPosition(int schoolUsersPrincipalsAdapterPosition) {
        this.schoolUsersPrincipalsAdapterPosition = schoolUsersPrincipalsAdapterPosition;
    }

    public int getPrincipalId() {
        return principalId;
    }

    public void setPrincipalId(int principalId) {
        this.principalId = principalId;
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