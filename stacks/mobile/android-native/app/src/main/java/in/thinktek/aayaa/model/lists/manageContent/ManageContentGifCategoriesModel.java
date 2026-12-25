package in.thinktek.aayaa.model.lists.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ManageContentGifCategoriesModel {
    @SerializedName("1")
    private final int gifCategoryId;
    @SerializedName("2")
    private final int gifCategoryNumberOfGifs;
    @SerializedName("3")
    private final int gifCategoryUsedCount;
    @SerializedName("4")
    private final String gifCategoryTitle;
    @SerializedName("5")
    private final String gifCategoryIconLink;
    @SerializedName("6")
    private final String dateCreated;

    public ManageContentGifCategoriesModel(int gifCategoryId, int gifCategoryNumberOfGifs,
                                           int gifCategoryUsedCount, String gifCategoryTitle,
                                           String gifCategoryIconLink, String dateCreated) {
        this.gifCategoryId = gifCategoryId;
        this.gifCategoryNumberOfGifs = gifCategoryNumberOfGifs;
        this.gifCategoryUsedCount = gifCategoryUsedCount;
        this.gifCategoryTitle = gifCategoryTitle;
        this.gifCategoryIconLink = gifCategoryIconLink;
        this.dateCreated = dateCreated;
    }

    public int getGifCategoryId() {
        return gifCategoryId;
    }

    public int getGifCategoryNumberOfGifs() {
        return gifCategoryNumberOfGifs;
    }

    public int getGifCategoryUsedCount() {
        return gifCategoryUsedCount;
    }

    public String getGifCategoryTitle() {
        return gifCategoryTitle;
    }

    public String getGifCategoryIconLink() {
        return gifCategoryIconLink;
    }

    public String getDateCreated() {
        return dateCreated;
    }
}
