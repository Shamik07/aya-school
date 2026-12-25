package in.thinktek.aayaa.model.individual.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualCourseObjectModel {
    @SerializedName("individual_course")
    private final IndividualCourseModel individualCourseModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualCourseObjectModel(IndividualCourseModel individualCourseModel, String errorMessage, boolean error) {
        this.individualCourseModel = individualCourseModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualCourseModel getIndividualCourseModel() {
        return individualCourseModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
