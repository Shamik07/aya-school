package in.thinktek.aayaa.model.individual.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualGifCategoryObjectModel {
    @SerializedName("individual_gif_category")
    private final IndividualGifCategoryModel individualGifCategoryModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualGifCategoryObjectModel(IndividualGifCategoryModel individualGifCategoryModel, String errorMessage, boolean error) {
        this.individualGifCategoryModel = individualGifCategoryModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualGifCategoryModel getIndividualGifCategoryModel() {
        return individualGifCategoryModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
