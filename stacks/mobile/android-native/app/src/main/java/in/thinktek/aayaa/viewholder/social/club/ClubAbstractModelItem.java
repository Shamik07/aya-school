package in.thinktek.aayaa.viewholder.social.club;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.model.lists.social.club.ClubOthersModel;
import in.thinktek.aayaa.model.lists.social.club.ClubYoursModel;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ClubAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int clubYoursRootLayout;
    private String clubYoursHeaderType;
    private int clubId;
    private String clubTitle;
    private int clubUnReadMessageCount;
    private String clubLastMessage;
    private int clubNumberOfMembers;
    private String clubAbb;
    private int clubHasImage;
    private String clubImageLink;
    private int clubIsAdmin;
    private int hasTitleImage;
    private String titleImage;
    private ClubYoursModel clubYoursModel;

    private int isOthers;
    private int clubHasTitleImage;
    private String clubTitleImageLink;
    private String clubDescription;
    private String clubCreatedSince;
    private int clubHasApplied;
    private ClubOthersModel clubOthersModel;

    ClubAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ClubAbstractModelItem) {
            ClubAbstractModelItem inItem = (ClubAbstractModelItem) inObject;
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

    public int getClubYoursRootLayout() {
        return clubYoursRootLayout;
    }

    public void setClubYoursRootLayout(int clubYoursRootLayout) {
        this.clubYoursRootLayout = clubYoursRootLayout;
    }

    public String getClubYoursHeaderType() {
        return clubYoursHeaderType;
    }

    public void setClubYoursHeaderType(String clubYoursHeaderType) {
        this.clubYoursHeaderType = clubYoursHeaderType;
    }

    public int getClubId() {
        return clubId;
    }

    public void setClubId(int clubId) {
        this.clubId = clubId;
    }

    public String getClubTitle() {
        return clubTitle;
    }

    public void setClubTitle(String clubTitle) {
        this.clubTitle = clubTitle;
    }

    public int getClubUnReadMessageCount() {
        return clubUnReadMessageCount;
    }

    public void setClubUnReadMessageCount(int clubUnReadMessageCount) {
        this.clubUnReadMessageCount = clubUnReadMessageCount;
    }

    public String getClubLastMessage() {
        return clubLastMessage;
    }

    public void setClubLastMessage(String clubLastMessage) {
        this.clubLastMessage = clubLastMessage;
    }

    public int getClubNumberOfMembers() {
        return clubNumberOfMembers;
    }

    public void setClubNumberOfMembers(int clubNumberOfMembers) {
        this.clubNumberOfMembers = clubNumberOfMembers;
    }

    public String getClubAbb() {
        return clubAbb;
    }

    public void setClubAbb(String clubAbb) {
        this.clubAbb = clubAbb;
    }

    public int getClubHasImage() {
        return clubHasImage;
    }

    public void setClubHasImage(int clubHasImage) {
        this.clubHasImage = clubHasImage;
    }

    public String getClubImageLink() {
        return clubImageLink;
    }

    public void setClubImageLink(String clubImageLink) {
        this.clubImageLink = clubImageLink;
    }

    public int getClubIsAdmin() {
        return clubIsAdmin;
    }

    public void setClubIsAdmin(int clubIsAdmin) {
        this.clubIsAdmin = clubIsAdmin;
    }

    public int getHasTitleImage() {
        return hasTitleImage;
    }

    public void setHasTitleImage(int hasTitleImage) {
        this.hasTitleImage = hasTitleImage;
    }

    public String getTitleImage() {
        return titleImage;
    }

    public void setTitleImage(String titleImage) {
        this.titleImage = titleImage;
    }

    public ClubYoursModel getClubYoursModel() {
        return clubYoursModel;
    }

    public void setClubYoursModel(ClubYoursModel clubYoursModel) {
        this.clubYoursModel = clubYoursModel;
    }

    public int getIsOthers() {
        return isOthers;
    }

    public void setIsOthers(int isOthers) {
        this.isOthers = isOthers;
    }

    public int getClubHasTitleImage() {
        return clubHasTitleImage;
    }

    public void setClubHasTitleImage(int clubHasTitleImage) {
        this.clubHasTitleImage = clubHasTitleImage;
    }

    public String getClubTitleImageLink() {
        return clubTitleImageLink;
    }

    public void setClubTitleImageLink(String clubTitleImageLink) {
        this.clubTitleImageLink = clubTitleImageLink;
    }

    public String getClubDescription() {
        return clubDescription;
    }

    public void setClubDescription(String clubDescription) {
        this.clubDescription = clubDescription;
    }

    public String getClubCreatedSince() {
        return clubCreatedSince;
    }

    public void setClubCreatedSince(String clubCreatedSince) {
        this.clubCreatedSince = clubCreatedSince;
    }

    public int getClubHasApplied() {
        return clubHasApplied;
    }

    public void setClubHasApplied(int clubHasApplied) {
        this.clubHasApplied = clubHasApplied;
    }

    public ClubOthersModel getClubOthersModel() {
        return clubOthersModel;
    }

    public void setClubOthersModel(ClubOthersModel clubOthersModel) {
        this.clubOthersModel = clubOthersModel;
    }
}