package in.thinktek.aayaa.viewholder.manageContent;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageContentAppsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int manageContentAppsRootLayout;
    private int manageContentAppsAdapterPosition;
    private int manageContentAppId;
    private String manageContentAppTitle;
    private String manageContentAppDescription;
    private String manageContentAppImageLink;
    private String manageContentAppLink;
    private String manageContentAppPackageName;
    private String manageContentAppAuthor;
    private String manageContentAppRating;
    private int manageContentAppIsPublic;
    private int manageContentAppClickCount;

    private String manageContentAppSubjectTitle;
    private String manageContentAppSchoolTitle;

    private String dateCreated;

    ManageContentAppsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageContentAppsAbstractModelItem) {
            ManageContentAppsAbstractModelItem inItem = (ManageContentAppsAbstractModelItem) inObject;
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

    int getManageContentAppsRootLayout() {
        return manageContentAppsRootLayout;
    }

    public void setManageContentAppsRootLayout(int manageContentAppsRootLayout) {
        this.manageContentAppsRootLayout = manageContentAppsRootLayout;
    }

    public int getManageContentAppsAdapterPosition() {
        return manageContentAppsAdapterPosition;
    }

    public void setManageContentAppsAdapterPosition(int manageContentAppsAdapterPosition) {
        this.manageContentAppsAdapterPosition = manageContentAppsAdapterPosition;
    }

    public int getManageContentAppId() {
        return manageContentAppId;
    }

    public void setManageContentAppId(int manageContentAppId) {
        this.manageContentAppId = manageContentAppId;
    }

    public String getManageContentAppTitle() {
        return manageContentAppTitle;
    }

    public void setManageContentAppTitle(String manageContentAppTitle) {
        this.manageContentAppTitle = manageContentAppTitle;
    }

    public String getManageContentAppDescription() {
        return manageContentAppDescription;
    }

    public void setManageContentAppDescription(String manageContentAppDescription) {
        this.manageContentAppDescription = manageContentAppDescription;
    }

    public String getManageContentAppImageLink() {
        return manageContentAppImageLink;
    }

    public void setManageContentAppImageLink(String manageContentAppImageLink) {
        this.manageContentAppImageLink = manageContentAppImageLink;
    }

    public String getManageContentAppLink() {
        return manageContentAppLink;
    }

    public void setManageContentAppLink(String manageContentAppLink) {
        this.manageContentAppLink = manageContentAppLink;
    }

    public int getManageContentAppClickCount() {
        return manageContentAppClickCount;
    }

    public void setManageContentAppClickCount(int manageContentAppClickCount) {
        this.manageContentAppClickCount = manageContentAppClickCount;
    }

    public String getManageContentAppAuthor() {
        return manageContentAppAuthor;
    }

    public void setManageContentAppAuthor(String manageContentAppAuthor) {
        this.manageContentAppAuthor = manageContentAppAuthor;
    }

    public String getManageContentAppRating() {
        return manageContentAppRating;
    }

    public void setManageContentAppRating(String manageContentAppRating) {
        this.manageContentAppRating = manageContentAppRating;
    }

    public int getManageContentAppIsPublic() {
        return manageContentAppIsPublic;
    }

    public void setManageContentAppIsPublic(int manageContentAppIsPublic) {
        this.manageContentAppIsPublic = manageContentAppIsPublic;
    }

    public String getManageContentAppPackageName() {
        return manageContentAppPackageName;
    }

    public void setManageContentAppPackageName(String manageContentAppPackageName) {
        this.manageContentAppPackageName = manageContentAppPackageName;
    }

    public String getManageContentAppSubjectTitle() {
        return manageContentAppSubjectTitle;
    }

    public void setManageContentAppSubjectTitle(String manageContentAppSubjectTitle) {
        this.manageContentAppSubjectTitle = manageContentAppSubjectTitle;
    }

    public String getManageContentAppSchoolTitle() {
        return manageContentAppSchoolTitle;
    }

    public void setManageContentAppSchoolTitle(String manageContentAppSchoolTitle) {
        this.manageContentAppSchoolTitle = manageContentAppSchoolTitle;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }
}