package in.thinktek.aayaa.viewholder.schoolUsers;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SchoolUsersTrusteesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int schoolUsersTrusteesRootLayout;
    private int schoolUsersTrusteesAdapterPosition;

    private int trusteeId;
    private String userName;
    private String userPhone;
    private String userEmail;
    private String userAbb;
    private String userJobTitle;
    private String userImageLink;
    private int userHasImage;
    private int userIsOnline;
    private String sendTo;
    private boolean showCallOption = true;

    SchoolUsersTrusteesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SchoolUsersTrusteesAbstractModelItem) {
            SchoolUsersTrusteesAbstractModelItem inItem = (SchoolUsersTrusteesAbstractModelItem) inObject;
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

    public int getSchoolUsersTrusteesRootLayout() {
        return schoolUsersTrusteesRootLayout;
    }

    public void setSchoolUsersTrusteesRootLayout(int schoolUsersTrusteesRootLayout) {
        this.schoolUsersTrusteesRootLayout = schoolUsersTrusteesRootLayout;
    }

    public int getSchoolUsersTrusteesAdapterPosition() {
        return schoolUsersTrusteesAdapterPosition;
    }

    public void setSchoolUsersTrusteesAdapterPosition(int schoolUsersTrusteesAdapterPosition) {
        this.schoolUsersTrusteesAdapterPosition = schoolUsersTrusteesAdapterPosition;
    }

    public int getTrusteeId() {
        return trusteeId;
    }

    public void setTrusteeId(int trusteeId) {
        this.trusteeId = trusteeId;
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

    public boolean isShowCallOption() {
        return showCallOption;
    }

    public void setShowCallOption(boolean showCallOption) {
        this.showCallOption = showCallOption;
    }
}