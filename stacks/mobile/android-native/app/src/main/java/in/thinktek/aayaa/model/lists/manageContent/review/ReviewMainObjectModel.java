package in.thinktek.aayaa.model.lists.manageContent.review;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ReviewMainObjectModel {
    @SerializedName("review_main")
    private final ReviewMainModel reviewMainModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ReviewMainObjectModel(ReviewMainModel reviewMainModel, String errorMessage, boolean error) {
        this.reviewMainModel = reviewMainModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ReviewMainModel getReviewMainModel() {
        return reviewMainModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
