package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualDocumentObjectModel {
    @SerializedName("individual_document")
    private final IndividualDocumentModel individualDocumentModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualDocumentObjectModel(IndividualDocumentModel individualDocumentModel, String errorMessage, boolean error) {
        this.individualDocumentModel = individualDocumentModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualDocumentModel getIndividualDocumentModel() {
        return individualDocumentModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
