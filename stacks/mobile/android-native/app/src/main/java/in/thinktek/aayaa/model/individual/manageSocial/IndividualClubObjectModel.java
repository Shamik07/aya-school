package in.thinktek.aayaa.model.individual.manageSocial;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualClubObjectModel {
    @SerializedName("individual_club")
    private final IndividualClubModel individualClubModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualClubObjectModel(IndividualClubModel individualClubModel, String errorMessage, boolean error) {
        this.individualClubModel = individualClubModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualClubModel getIndividualClubModel() {
        return individualClubModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
