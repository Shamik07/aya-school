package in.thinktek.aayaa.model.lists.social.club;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ClubOthersModel {
    @SerializedName("1")
    private final int clubId;
    @SerializedName("2")
    private final String clubTitle;
    @SerializedName("3")
    private final int clubHasTitleImage;
    @SerializedName("4")
    private final String clubTitleImageLink;
    @SerializedName("5")
    private final String clubDescription;
    @SerializedName("6")
    private final int clubNumberOfMembers;
    @SerializedName("7")
    private final String clubAbb;
    @SerializedName("8")
    private final int clubHasImage;
    @SerializedName("9")
    private final String clubImageLink;
    @SerializedName("a")
    private final int clubHasApplied;
    @SerializedName("b")
    private final String clubCreatedSince;

    public ClubOthersModel(int clubId, String clubTitle, int clubHasTitleImage,
                           String clubTitleImageLink, String clubDescription,
                           int clubNumberOfMembers, String clubAbb, int clubHasImage,
                           String clubImageLink, int clubHasApplied,
                           String clubCreatedSince) {
        this.clubId = clubId;
        this.clubTitle = clubTitle;
        this.clubHasTitleImage = clubHasTitleImage;
        this.clubTitleImageLink = clubTitleImageLink;
        this.clubDescription = clubDescription;
        this.clubNumberOfMembers = clubNumberOfMembers;
        this.clubAbb = clubAbb;
        this.clubHasImage = clubHasImage;
        this.clubImageLink = clubImageLink;
        this.clubHasApplied = clubHasApplied;
        this.clubCreatedSince = clubCreatedSince;
    }

    public int getClubId() {
        return clubId;
    }

    public String getClubTitle() {
        return clubTitle;
    }

    public int getClubHasTitleImage() {
        return clubHasTitleImage;
    }

    public String getClubTitleImageLink() {
        return clubTitleImageLink;
    }

    public String getClubDescription() {
        return clubDescription;
    }

    public int getClubNumberOfMembers() {
        return clubNumberOfMembers;
    }

    public String getClubAbb() {
        return clubAbb;
    }

    public int getClubHasImage() {
        return clubHasImage;
    }

    public String getClubImageLink() {
        return clubImageLink;
    }

    public int getClubHasApplied() {
        return clubHasApplied;
    }

    public String getClubCreatedSince() {
        return clubCreatedSince;
    }
}
