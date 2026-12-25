package in.thinktek.aayaa.model.individual.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualExamCoachNotificationObjectModel {
    @SerializedName("individual_notification")
    private final IndividualExamCoachNotificationModel individualExamCoachNotificationModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualExamCoachNotificationObjectModel(IndividualExamCoachNotificationModel individualExamCoachNotificationModel, String errorMessage, boolean error) {
        this.individualExamCoachNotificationModel = individualExamCoachNotificationModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualExamCoachNotificationModel getIndividualExamCoachNotificationModel() {
        return individualExamCoachNotificationModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
