package in.thinktek.aayaa.model.individual.timetable;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualTimetableDailyObjectModel {
    @SerializedName("individual_timetable_daily")
    private final IndividualTimetableDailyModel individualTimetableDailyModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualTimetableDailyObjectModel(IndividualTimetableDailyModel individualTimetableDailyModel, String errorMessage, boolean error) {
        this.individualTimetableDailyModel = individualTimetableDailyModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualTimetableDailyModel getIndividualTimetableDailyModel() {
        return individualTimetableDailyModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
