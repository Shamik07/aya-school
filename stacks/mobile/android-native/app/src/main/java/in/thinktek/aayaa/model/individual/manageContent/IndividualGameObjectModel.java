package in.thinktek.aayaa.model.individual.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualGameObjectModel {
    @SerializedName("individual_game")
    private final IndividualGameModel individualGameModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualGameObjectModel(IndividualGameModel individualGameModel, String errorMessage, boolean error) {
        this.individualGameModel = individualGameModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualGameModel getIndividualGameModel() {
        return individualGameModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
