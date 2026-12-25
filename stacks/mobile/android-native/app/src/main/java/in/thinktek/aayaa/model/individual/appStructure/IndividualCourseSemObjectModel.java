package in.thinktek.aayaa.model.individual.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualCourseSemObjectModel {
    @SerializedName("individual_course_sem")
    private final IndividualCourseSemModel individualCourseSemModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualCourseSemObjectModel(IndividualCourseSemModel individualCourseSemModel, String errorMessage, boolean error) {
        this.individualCourseSemModel = individualCourseSemModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualCourseSemModel getIndividualCourseSemModel() {
        return individualCourseSemModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
