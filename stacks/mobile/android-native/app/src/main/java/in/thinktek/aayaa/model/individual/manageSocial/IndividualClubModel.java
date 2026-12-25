package in.thinktek.aayaa.model.individual.manageSocial;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualClubModel {
    @SerializedName("1")
    private final String clubTitle;
    @SerializedName("2")
    private final String clubAbb;
    @SerializedName("3")
    private final int clubHasImage;
    @SerializedName("4")
    private final String clubImageLink;
    @SerializedName("5")
    private final String description;
    @SerializedName("6")
    private final int clubHasTitleImage;
    @SerializedName("7")
    private final String clubTitleImage;
    @SerializedName("8")
    private final String clubNumberOfMembers;

    @SerializedName("f")
    private final String schoolTitle;
    @SerializedName("g")
    private final String schoolAbb;
    @SerializedName("h")
    private final int schoolHasImage;
    @SerializedName("i")
    private final String schoolImageLink;

    @SerializedName("j")
    private final int isDeleted;

    @SerializedName("d")
    private final String createdByAdminName;
    @SerializedName("9")
    private final int createdByAdminHasImage;
    @SerializedName("a")
    private final String createdByAdminImageLink;
    @SerializedName("b")
    private final String createdByAdminAbb;
    @SerializedName("c")
    private final String createdByUserSubAccountType;

    @SerializedName("d")
    private final String dateCreated;
    @SerializedName("e")
    private final String dateModified;

    public IndividualClubModel(String clubTitle, String clubAbb, int clubHasImage,
                               String clubImageLink, String description, int clubHasTitleImage,
                               String clubTitleImage, String clubNumberOfMembers, String schoolTitle,
                               String schoolAbb, int schoolHasImage, String schoolImageLink,
                               int isDeleted, String createdByAdminName, int createdByAdminHasImage,
                               String createdByAdminImageLink, String createdByAdminAbb,
                               String createdByUserSubAccountType, String dateCreated,
                               String dateModified) {
        this.clubTitle = clubTitle;
        this.clubAbb = clubAbb;
        this.clubHasImage = clubHasImage;
        this.clubImageLink = clubImageLink;
        this.description = description;
        this.clubHasTitleImage = clubHasTitleImage;
        this.clubTitleImage = clubTitleImage;
        this.clubNumberOfMembers = clubNumberOfMembers;
        this.schoolTitle = schoolTitle;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.isDeleted = isDeleted;
        this.createdByAdminName = createdByAdminName;
        this.createdByAdminHasImage = createdByAdminHasImage;
        this.createdByAdminImageLink = createdByAdminImageLink;
        this.createdByAdminAbb = createdByAdminAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
    }

    public String getClubTitle() {
        return clubTitle;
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

    public String getDescription() {
        return description;
    }

    public int getClubHasTitleImage() {
        return clubHasTitleImage;
    }

    public String getClubTitleImage() {
        return clubTitleImage;
    }

    public String getClubNumberOfMembers() {
        return clubNumberOfMembers;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getCreatedByAdminName() {
        return createdByAdminName;
    }

    public int getCreatedByAdminHasImage() {
        return createdByAdminHasImage;
    }

    public String getCreatedByAdminImageLink() {
        return createdByAdminImageLink;
    }

    public String getCreatedByAdminAbb() {
        return createdByAdminAbb;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }
}
