package in.thinktek.aayaa.viewholder.manageContent;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageContentGamesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int manageContentGamesRootLayout;
    private int manageContentGamesAdapterPosition;
    private int manageContentGameId;
    private String manageContentGameTitle;
    private String manageContentGameDescription;
    private String manageContentGameImageLink;
    private String manageContentGameLink;
    private String manageContentGameAuthor;
    private String manageContentGameRating;
    private int manageContentGameIsPublic;
    private int manageContentGameClickCount;
    private String manageContentGamePackageName;

    private String manageContentGameSubjectTitle;

    private String manageContentGameSchoolTitle;

    private String dateCreated;

    ManageContentGamesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageContentGamesAbstractModelItem) {
            ManageContentGamesAbstractModelItem inItem = (ManageContentGamesAbstractModelItem) inObject;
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

    int getManageContentGamesRootLayout() {
        return manageContentGamesRootLayout;
    }

    public void setManageContentGamesRootLayout(int manageContentGamesRootLayout) {
        this.manageContentGamesRootLayout = manageContentGamesRootLayout;
    }

    public int getManageContentGamesAdapterPosition() {
        return manageContentGamesAdapterPosition;
    }

    public void setManageContentGamesAdapterPosition(int manageContentGamesAdapterPosition) {
        this.manageContentGamesAdapterPosition = manageContentGamesAdapterPosition;
    }

    public int getManageContentGameId() {
        return manageContentGameId;
    }

    public void setManageContentGameId(int manageContentGameId) {
        this.manageContentGameId = manageContentGameId;
    }

    public String getManageContentGameTitle() {
        return manageContentGameTitle;
    }

    public void setManageContentGameTitle(String manageContentGameTitle) {
        this.manageContentGameTitle = manageContentGameTitle;
    }

    public String getManageContentGameDescription() {
        return manageContentGameDescription;
    }

    public void setManageContentGameDescription(String manageContentGameDescription) {
        this.manageContentGameDescription = manageContentGameDescription;
    }

    public String getManageContentGameImageLink() {
        return manageContentGameImageLink;
    }

    public void setManageContentGameImageLink(String manageContentGameImageLink) {
        this.manageContentGameImageLink = manageContentGameImageLink;
    }

    public String getManageContentGameLink() {
        return manageContentGameLink;
    }

    public void setManageContentGameLink(String manageContentGameLink) {
        this.manageContentGameLink = manageContentGameLink;
    }

    public String getManageContentGameAuthor() {
        return manageContentGameAuthor;
    }

    public void setManageContentGameAuthor(String manageContentGameAuthor) {
        this.manageContentGameAuthor = manageContentGameAuthor;
    }

    public String getManageContentGameRating() {
        return manageContentGameRating;
    }

    public void setManageContentGameRating(String manageContentGameRating) {
        this.manageContentGameRating = manageContentGameRating;
    }

    public String getManageContentGamePackageName() {
        return manageContentGamePackageName;
    }

    public void setManageContentGamePackageName(String manageContentGamePackageName) {
        this.manageContentGamePackageName = manageContentGamePackageName;
    }

    public int getManageContentGameIsPublic() {
        return manageContentGameIsPublic;
    }

    public void setManageContentGameIsPublic(int manageContentGameIsPublic) {
        this.manageContentGameIsPublic = manageContentGameIsPublic;
    }

    public int getManageContentGameClickCount() {
        return manageContentGameClickCount;
    }

    public void setManageContentGameClickCount(int manageContentGameClickCount) {
        this.manageContentGameClickCount = manageContentGameClickCount;
    }

    public String getManageContentGameSubjectTitle() {
        return manageContentGameSubjectTitle;
    }

    public void setManageContentGameSubjectTitle(String manageContentGameSubjectTitle) {
        this.manageContentGameSubjectTitle = manageContentGameSubjectTitle;
    }

    public String getManageContentGameSchoolTitle() {
        return manageContentGameSchoolTitle;
    }

    public void setManageContentGameSchoolTitle(String manageContentGameSchoolTitle) {
        this.manageContentGameSchoolTitle = manageContentGameSchoolTitle;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }
}