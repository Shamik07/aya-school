package in.thinktek.aayaa.model.individual.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualCourseYearObjectModel {
    @SerializedName("individual_course_year")
    private final IndividualCourseYearModel individualCourseYearModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualCourseYearObjectModel(IndividualCourseYearModel individualCourseYearModel, String errorMessage, boolean error) {
        this.individualCourseYearModel = individualCourseYearModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualCourseYearModel getIndividualCourseYearModel() {
        return individualCourseYearModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
