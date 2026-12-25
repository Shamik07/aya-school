package in.thinktek.aayaa.model.individual.timetable;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualTimetableTemplateObjectModel {
    @SerializedName("individual_timetable_template")
    private final IndividualTimetableTemplateModel individualTimetableTemplateModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualTimetableTemplateObjectModel(IndividualTimetableTemplateModel individualTimetableTemplateModel, String errorMessage, boolean error) {
        this.individualTimetableTemplateModel = individualTimetableTemplateModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualTimetableTemplateModel getIndividualTimetableTemplateModel() {
        return individualTimetableTemplateModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
