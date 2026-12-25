package in.thinktek.aayaa.model.lists.manageContent.review;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentReviewObjectModel {
    @SerializedName("reviews")
    private final List<ManageContentReviewModel> listOfManageContentReviewModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageContentReviewObjectModel(List<ManageContentReviewModel> listOfManageContentReviewModel, String errorMessage, boolean error) {
        this.listOfManageContentReviewModel = listOfManageContentReviewModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageContentReviewModel> getListOfManageContentReviewModel() {
        return listOfManageContentReviewModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
