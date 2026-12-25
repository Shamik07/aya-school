package in.thinktek.aayaa.model.lists.social.club;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ClubImagesModel {
    @SerializedName("1")
    private final int clubImageId;
    @SerializedName("2")
    private final String clubImageTitle;
    @SerializedName("3")
    private final int isAdmin;
    @SerializedName("4")
    private final String clubImageLink;
    @SerializedName("5")
    private final String dateCreated;
    @SerializedName("6")
    private final String userName;
    @SerializedName("7")
    private final int userHasImage;
    @SerializedName("8")
    private final String userImageLink;
    @SerializedName("9")
    private final String userAbb;
    @SerializedName("a")
    private final int createdByUserPrimeId;
    @SerializedName("b")
    private final int createdByUserAccountId;
    @SerializedName("c")
    private final String createdByUserSubAccountType;

    public ClubImagesModel(int clubImageId, String clubImageTitle, int isAdmin,
                            String clubImageLink, String dateCreated, String userName,
                            int userHasImage, String userImageLink, String userAbb,
                            int createdByUserPrimeId, int createdByUserAccountId,
                            String createdByUserSubAccountType) {
        this.clubImageId = clubImageId;
        this.clubImageTitle = clubImageTitle;
        this.isAdmin = isAdmin;
        this.clubImageLink = clubImageLink;
        this.dateCreated = dateCreated;
        this.userName = userName;
        this.userHasImage = userHasImage;
        this.userImageLink = userImageLink;
        this.userAbb = userAbb;
        this.createdByUserPrimeId = createdByUserPrimeId;
        this.createdByUserAccountId = createdByUserAccountId;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
    }

    public int getClubImageId() {
        return clubImageId;
    }

    public String getClubImageTitle() {
        return clubImageTitle;
    }

    public int getIsAdmin() {
        return isAdmin;
    }

    public String getClubImageLink() {
        return clubImageLink;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getUserName() {
        return userName;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public int getCreatedByUserPrimeId() {
        return createdByUserPrimeId;
    }

    public int getCreatedByUserAccountId() {
        return createdByUserAccountId;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }
}
