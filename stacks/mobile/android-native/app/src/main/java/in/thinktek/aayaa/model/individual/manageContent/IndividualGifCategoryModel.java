package in.thinktek.aayaa.model.individual.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualGifCategoryModel {
    @SerializedName("1")
    private final int gifCategoryId;
    @SerializedName("2")
    private final String gifCategoryTitle;
    @SerializedName("3")
    private final String gifCategoryImageLink;
    @SerializedName("4")
    private final int isDeleted;
    @SerializedName("5")
    private final String createdByUserName;
    @SerializedName("6")
    private final int createdByUserHasImage;
    @SerializedName("7")
    private final String createdByUserImageLink;
    @SerializedName("8")
    private final String createdByUserAbb;
    @SerializedName("9")
    private final String createdByUserSubAccountType;
    @SerializedName("a")
    private final String dateCreated;
    @SerializedName("b")
    private final String dateModified;

    public IndividualGifCategoryModel(int gifCategoryId, String gifCategoryTitle, String gifCategoryImageLink,
                                      int isDeleted, String createdByUserName, int createdByUserHasImage,
                                      String createdByUserImageLink, String createdByUserAbb, String createdByUserSubAccountType,
                                      String dateCreated, String dateModified) {
        this.gifCategoryId = gifCategoryId;
        this.gifCategoryTitle = gifCategoryTitle;
        this.gifCategoryImageLink = gifCategoryImageLink;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
    }

    public int getGifCategoryId() {
        return gifCategoryId;
    }

    public String getGifCategoryTitle() {
        return gifCategoryTitle;
    }

    public String getGifCategoryImageLink() {
        return gifCategoryImageLink;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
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
