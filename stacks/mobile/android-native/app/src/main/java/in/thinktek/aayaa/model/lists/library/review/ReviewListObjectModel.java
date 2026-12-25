package in.thinktek.aayaa.model.lists.library.review;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ReviewListObjectModel {
    @SerializedName("reviews")
    private final List<ReviewListModel> listOfReviewListModels;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ReviewListObjectModel(List<ReviewListModel> listOfReviewListModels,
                                 String errorMessage, boolean error) {
        this.listOfReviewListModels = listOfReviewListModels;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ReviewListModel> getListOfReviewListModels() {
        return listOfReviewListModels;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
