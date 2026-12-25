package in.thinktek.aayaa.model.individual.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualLessonPlanObjectModel {
    @SerializedName("individual_lesson_plan")
    private final IndividualLessonPlanModel individualLessonPlanModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualLessonPlanObjectModel(IndividualLessonPlanModel individualLessonPlanModel, String errorMessage, boolean error) {
        this.individualLessonPlanModel = individualLessonPlanModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualLessonPlanModel getIndividualLessonPlanModel() {
        return individualLessonPlanModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
