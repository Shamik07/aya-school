package in.thinktek.aayaa.model.lists.social.discuss;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class DiscussCategoryCategoriesModel {
    @SerializedName("discuss_category_id")
    private final int mDiscussCategoryCategoriesId;
    @SerializedName("discuss_category_title")
    private final String mDiscussCategoryCategoriesTitle;
    @SerializedName("discuss_category_has_image")
    private final int mDiscussCategoryCategoriesHasImage;
    @SerializedName("discuss_category_image_link")
    private final String mDiscussCategoryCategoriesImageLink;
    @SerializedName("discuss_category_abb")
    private final String mDiscussCategoryCategoriesAbb;
    @SerializedName("discuss_category_last_post_time")
    private final String mDiscussCategoryCategoriesLastPostTime;
    @SerializedName("discuss_category_user_type")
    private final String mDiscussCategoryCategoriesUserType;
    @SerializedName("discuss_category_header_type")
    private final String mDiscussCategoryCategoriesHeaderType;

    public DiscussCategoryCategoriesModel(int discuss_category_id, String discuss_category_title, int discuss_category_has_image, String discuss_category_image_link,
                                       String discuss_category_abb, String discuss_category_last_post_time, String discuss_category_user_type, String discuss_category_header_type) {
        mDiscussCategoryCategoriesId = discuss_category_id;
        mDiscussCategoryCategoriesTitle = discuss_category_title;
        mDiscussCategoryCategoriesHasImage = discuss_category_has_image;
        mDiscussCategoryCategoriesImageLink = discuss_category_image_link;
        mDiscussCategoryCategoriesAbb = discuss_category_abb;
        mDiscussCategoryCategoriesLastPostTime = discuss_category_last_post_time;
        mDiscussCategoryCategoriesUserType = discuss_category_user_type;
        mDiscussCategoryCategoriesHeaderType = discuss_category_header_type;
    }

    public int getDiscussCategoryCategoriesId() {
        return mDiscussCategoryCategoriesId;
    }

    public String getDiscussCategoryCategoriesTitle() {
        return mDiscussCategoryCategoriesTitle;
    }

    public int getDiscussCategoryCategoriesHasImage() {
        return mDiscussCategoryCategoriesHasImage;
    }

    public String getDiscussCategoryCategoriesImageLink() {
        return mDiscussCategoryCategoriesImageLink;
    }

    public String getDiscussCategoryCategoriesAbb() {
        return mDiscussCategoryCategoriesAbb;
    }

    public String getDiscussCategoryCategoriesLastPostTime() {
        return mDiscussCategoryCategoriesLastPostTime;
    }

    public String getDiscussCategoryCategoriesUserType() {
        return mDiscussCategoryCategoriesUserType;
    }

    public String getDiscussCategoryCategoriesHeaderType() {
        return mDiscussCategoryCategoriesHeaderType;
    }

}
