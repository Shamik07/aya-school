package in.thinktek.aayaa.model.lists.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ManageContentGifsModel {
    @SerializedName("1")
    private final int gifId;
    @SerializedName("2")
    private final String gifTitle;
    @SerializedName("3")
    private final String gifLink;
    @SerializedName("4")
    private final int gifUsedCount;
    @SerializedName("5")
    private final String gifCategoryName;
    @SerializedName("6")
    private final String gifCategoryImageLink;
    @SerializedName("7")
    private final String dateCreated;

    public ManageContentGifsModel(int gifId, String gifTitle, String gifLink,
                                  int gifUsedCount, String gifCategoryName,
                                  String gifCategoryImageLink, String dateCreated) {
        this.gifId = gifId;
        this.gifTitle = gifTitle;
        this.gifLink = gifLink;
        this.gifUsedCount = gifUsedCount;
        this.gifCategoryName = gifCategoryName;
        this.gifCategoryImageLink = gifCategoryImageLink;
        this.dateCreated = dateCreated;
    }

    public int getGifId() {
        return gifId;
    }

    public String getGifTitle() {
        return gifTitle;
    }

    public String getGifLink() {
        return gifLink;
    }

    public int getGifUsedCount() {
        return gifUsedCount;
    }

    public String getGifCategoryName() {
        return gifCategoryName;
    }

    public String getGifCategoryImageLink() {
        return gifCategoryImageLink;
    }

    public String getDateCreated() {
        return dateCreated;
    }
}
