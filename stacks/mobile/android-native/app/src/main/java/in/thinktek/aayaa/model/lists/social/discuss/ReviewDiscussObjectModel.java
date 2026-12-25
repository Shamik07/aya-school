package in.thinktek.aayaa.model.lists.social.discuss;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ReviewDiscussObjectModel {
    @SerializedName("review_discuss")
    private final List<ReviewDiscussModel> listOfReviewDiscussModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ReviewDiscussObjectModel(List<ReviewDiscussModel> listOfReviewDiscussModel,
                                    String errorMessage, boolean error) {
        this.listOfReviewDiscussModel = listOfReviewDiscussModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ReviewDiscussModel> getListOfReviewDiscussModel() {
        return listOfReviewDiscussModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
