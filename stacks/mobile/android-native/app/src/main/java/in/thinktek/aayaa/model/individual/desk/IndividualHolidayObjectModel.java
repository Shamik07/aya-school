package in.thinktek.aayaa.model.individual.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualHolidayObjectModel {
    @SerializedName("individual_holiday")
    private final IndividualHolidayModel individualHolidayModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualHolidayObjectModel(IndividualHolidayModel individualHolidayModel, String errorMessage, boolean error) {
        this.individualHolidayModel = individualHolidayModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualHolidayModel getIndividualHolidayModel() {
        return individualHolidayModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
