package in.thinktek.aayaa.model.individual.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualSubjectObjectModel {
    @SerializedName("individual_subject")
    private final IndividualSubjectModel individualSubjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualSubjectObjectModel(IndividualSubjectModel individualSubjectModel, String errorMessage, boolean error) {
        this.individualSubjectModel = individualSubjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualSubjectModel getIndividualSubjectModel() {
        return individualSubjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
