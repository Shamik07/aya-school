package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualContactViewObjectModel {
    @SerializedName("contact")
    private final IndividualContactViewModel individualContactViewModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualContactViewObjectModel(IndividualContactViewModel individualContactViewModel, String errorMessage, boolean error) {
        this.individualContactViewModel = individualContactViewModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualContactViewModel getIndividualContactViewModel() {
        return individualContactViewModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
