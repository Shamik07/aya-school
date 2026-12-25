package in.thinktek.aayaa.model.lists.social.club;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ClubYoursModel {
    @SerializedName("1")
    private final int clubId;
    @SerializedName("2")
    private final String clubTitle;
    @SerializedName("3")
    private final int clubHasImage;
    @SerializedName("4")
    private final String clubImageLink;
    @SerializedName("5")
    private final String clubAbb;
    @SerializedName("6")
    private final int clubUnReadMessageCount;
    @SerializedName("7")
    private final String clubLastMessage;
    @SerializedName("8")
    private final int clubNumberOfMembers;
    @SerializedName("9")
    private final int clubIsAdmin;
    @SerializedName("a")
    private final int hasTitleImage;
    @SerializedName("b")
    private final String titleImageLink;
    @SerializedName("c")
    private final String clubDescription;

    public ClubYoursModel(int clubId, String clubTitle, int clubHasImage,
                          String clubImageLink, String clubAbb, int clubUnReadMessageCount,
                          String clubLastMessage, int clubNumberOfMembers, int clubIsAdmin,
                          int hasTitleImage, String titleImageLink, String clubDescription) {
        this.clubId = clubId;
        this.clubTitle = clubTitle;
        this.clubHasImage = clubHasImage;
        this.clubImageLink = clubImageLink;
        this.clubAbb = clubAbb;
        this.clubUnReadMessageCount = clubUnReadMessageCount;
        this.clubLastMessage = clubLastMessage;
        this.clubNumberOfMembers = clubNumberOfMembers;
        this.clubIsAdmin = clubIsAdmin;
        this.hasTitleImage = hasTitleImage;
        this.titleImageLink = titleImageLink;
        this.clubDescription = clubDescription;
    }

    public int getClubId() {
        return clubId;
    }

    public String getClubTitle() {
        return clubTitle;
    }

    public int getClubHasImage() {
        return clubHasImage;
    }

    public String getClubImageLink() {
        return clubImageLink;
    }

    public String getClubAbb() {
        return clubAbb;
    }

    public int getClubUnReadMessageCount() {
        return clubUnReadMessageCount;
    }

    public String getClubLastMessage() {
        return clubLastMessage;
    }

    public int getClubNumberOfMembers() {
        return clubNumberOfMembers;
    }

    public int getClubIsAdmin() {
        return clubIsAdmin;
    }

    public int getHasTitleImage() {
        return hasTitleImage;
    }

    public String getTitleImageLink() {
        return titleImageLink;
    }

    public String getClubDescription() {
        return clubDescription;
    }
}
