package in.thinktek.aayaa.model.individual.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualCourseUnitObjectModel {
    @SerializedName("individual_course_unit")
    private final IndividualCourseUnitModel individualCourseUnitModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualCourseUnitObjectModel(IndividualCourseUnitModel individualCourseUnitModel, String errorMessage, boolean error) {
        this.individualCourseUnitModel = individualCourseUnitModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualCourseUnitModel getIndividualCourseUnitModel() {
        return individualCourseUnitModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
