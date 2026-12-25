package in.thinktek.aayaa.model.response;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResponseEnquiriesCheckForActiveEnquiryObjectModel {
    @SerializedName("active_enquiry")
    private final boolean activeEnquiry;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ResponseEnquiriesCheckForActiveEnquiryObjectModel(boolean activeEnquiry, String errorMessage, boolean error) {
        this.activeEnquiry = activeEnquiry;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public boolean isActiveEnquiry() {
        return activeEnquiry;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
