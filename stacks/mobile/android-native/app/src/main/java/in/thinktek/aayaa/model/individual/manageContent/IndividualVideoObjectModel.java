package in.thinktek.aayaa.model.individual.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualVideoObjectModel {
    @SerializedName("individual_video")
    private final IndividualVideoModel individualVideoModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualVideoObjectModel(IndividualVideoModel individualVideoModel, String errorMessage, boolean error) {
        this.individualVideoModel = individualVideoModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualVideoModel getIndividualVideoModel() {
        return individualVideoModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
