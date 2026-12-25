package in.thinktek.aayaa.model.response;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResponseCanLeaveGuestSchoolReviewObjectModel {
    @SerializedName("response")
    private final ResponseCanLeaveGuestSchoolReviewModel responseCanLeaveGuestSchoolReviewModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ResponseCanLeaveGuestSchoolReviewObjectModel(ResponseCanLeaveGuestSchoolReviewModel responseCanLeaveGuestSchoolReviewModel, String errorMessage, boolean error) {
        this.responseCanLeaveGuestSchoolReviewModel = responseCanLeaveGuestSchoolReviewModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ResponseCanLeaveGuestSchoolReviewModel getResponseCanLeaveGuestSchoolReviewModel() {
        return responseCanLeaveGuestSchoolReviewModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
