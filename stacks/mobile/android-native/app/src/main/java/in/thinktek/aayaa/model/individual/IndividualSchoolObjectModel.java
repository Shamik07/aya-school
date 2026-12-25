package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualSchoolObjectModel {
    @SerializedName("individual_prime_school")
    private final IndividualSchoolModel individualSchoolModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualSchoolObjectModel(IndividualSchoolModel individualSchoolModel, String errorMessage, boolean error) {
        this.individualSchoolModel = individualSchoolModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualSchoolModel getIndividualSchoolModel() {
        return individualSchoolModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
