package in.thinktek.aayaa.model.lists.social.discuss;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class DiscussCategoryModel {
    @SerializedName("1")
    private final int discussCategoryId;
    @SerializedName("2")
    private final String discussCategoryType;
    @SerializedName("3")
    private final String discussCategoryTitle;
    @SerializedName("4")
    private final int discussCategoryHasImage;
    @SerializedName("5")
    private final String discussCategoryImageLink;
    @SerializedName("6")
    private final String discussCategoryAbb;

    public DiscussCategoryModel(int discussCategoryId, String discussCategoryType,
                                String discussCategoryTitle, int discussCategoryHasImage,
                                String discussCategoryImageLink, String discussCategoryAbb) {
        this.discussCategoryId = discussCategoryId;
        this.discussCategoryType = discussCategoryType;
        this.discussCategoryTitle = discussCategoryTitle;
        this.discussCategoryHasImage = discussCategoryHasImage;
        this.discussCategoryImageLink = discussCategoryImageLink;
        this.discussCategoryAbb = discussCategoryAbb;
    }

    public int getDiscussCategoryId() {
        return discussCategoryId;
    }

    public String getDiscussCategoryType() {
        return discussCategoryType;
    }

    public String getDiscussCategoryTitle() {
        return discussCategoryTitle;
    }

    public int getDiscussCategoryHasImage() {
        return discussCategoryHasImage;
    }

    public String getDiscussCategoryImageLink() {
        return discussCategoryImageLink;
    }

    public String getDiscussCategoryAbb() {
        return discussCategoryAbb;
    }
}
