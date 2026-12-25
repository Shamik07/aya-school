package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualVacancyObjectModel {
    @SerializedName("individual_vacancy")
    private final IndividualVacancyModel individualVacancyModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualVacancyObjectModel(IndividualVacancyModel individualVacancyModel, String errorMessage, boolean error) {
        this.individualVacancyModel = individualVacancyModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualVacancyModel getIndividualVacancyModel() {
        return individualVacancyModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
