package in.thinktek.aayaa.model.lists.examSection;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamSectionExamCoachNotificationsObjectModel {
    @SerializedName("exam_coach_notifications")
    private final List<ExamSectionExamCoachNotificationsModel> listOfExamSectionExamCoachNotificationsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ExamSectionExamCoachNotificationsObjectModel(List<ExamSectionExamCoachNotificationsModel> listOfExamSectionExamCoachNotificationsModel, String errorMessage, boolean error) {
        this.listOfExamSectionExamCoachNotificationsModel = listOfExamSectionExamCoachNotificationsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ExamSectionExamCoachNotificationsModel> getListOfExamSectionExamCoachNotificationsModel() {
        return listOfExamSectionExamCoachNotificationsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
