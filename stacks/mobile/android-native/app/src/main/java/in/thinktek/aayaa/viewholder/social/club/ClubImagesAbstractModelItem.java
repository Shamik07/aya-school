package in.thinktek.aayaa.viewholder.social.club;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ClubImagesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;

    private int clubId;
    private int clubImageId;
    private String clubImageTitle;
    private int isAdmin;
    private String clubImageLink;
    private String dateCreated;
    private String userName;
    private int userHasImage;
    private String userImageLink;
    private String userAbb;
    private int createdByUserPrimeId;
    private int createdByUserAccountId;
    private String createdByUserSubAccountType;

    ClubImagesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ClubImagesAbstractModelItem) {
            ClubImagesAbstractModelItem inItem = (ClubImagesAbstractModelItem) inObject;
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

    public int getClubId() {
        return clubId;
    }

    public void setClubId(int clubId) {
        this.clubId = clubId;
    }

    public int getClubImageId() {
        return clubImageId;
    }

    public void setClubImageId(int clubImageId) {
        this.clubImageId = clubImageId;
    }

    public String getClubImageTitle() {
        return clubImageTitle;
    }

    public void setClubImageTitle(String clubImageTitle) {
        this.clubImageTitle = clubImageTitle;
    }

    public int getIsAdmin() {
        return isAdmin;
    }

    public void setIsAdmin(int isAdmin) {
        this.isAdmin = isAdmin;
    }

    public String getClubImageLink() {
        return clubImageLink;
    }

    public void setClubImageLink(String clubImageLink) {
        this.clubImageLink = clubImageLink;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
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

    public String getUserAbb() {
        return userAbb;
    }

    public void setUserAbb(String userAbb) {
        this.userAbb = userAbb;
    }

    public int getCreatedByUserPrimeId() {
        return createdByUserPrimeId;
    }

    public void setCreatedByUserPrimeId(int createdByUserPrimeId) {
        this.createdByUserPrimeId = createdByUserPrimeId;
    }

    public int getCreatedByUserAccountId() {
        return createdByUserAccountId;
    }

    public void setCreatedByUserAccountId(int createdByUserAccountId) {
        this.createdByUserAccountId = createdByUserAccountId;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public void setCreatedByUserSubAccountType(String createdByUserSubAccountType) {
        this.createdByUserSubAccountType = createdByUserSubAccountType;
    }
}