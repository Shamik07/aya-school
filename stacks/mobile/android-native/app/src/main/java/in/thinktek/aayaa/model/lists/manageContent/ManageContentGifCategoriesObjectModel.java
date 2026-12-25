package in.thinktek.aayaa.model.lists.manageContent;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentGifCategoriesObjectModel {
    @SerializedName("manage_content_gif_categories")
    private final List<ManageContentGifCategoriesModel> listOfManageContentGifCategoriesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageContentGifCategoriesObjectModel(List<ManageContentGifCategoriesModel> listOfManageContentGifCategoriesModel,
                                                 String errorMessage, boolean error) {
        this.listOfManageContentGifCategoriesModel = listOfManageContentGifCategoriesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageContentGifCategoriesModel> getListOfManageContentGifCategoriesModel() {
        return listOfManageContentGifCategoriesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
