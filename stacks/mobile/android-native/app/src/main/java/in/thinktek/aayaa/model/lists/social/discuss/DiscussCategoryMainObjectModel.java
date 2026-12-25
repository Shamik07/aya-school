package in.thinktek.aayaa.model.lists.social.discuss;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class DiscussCategoryMainObjectModel {
    @SerializedName("categories")
    private final DiscussCategoryObjectModel discussCategoryObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public DiscussCategoryMainObjectModel(DiscussCategoryObjectModel discussCategoryObjectModel, String errorMessage, boolean error) {
        this.discussCategoryObjectModel = discussCategoryObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public DiscussCategoryObjectModel getDiscussCategoryObjectModel() {
        return discussCategoryObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
