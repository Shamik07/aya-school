package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualGuestTeacherSubjectObjectModel {
    @SerializedName("individual_guest_teacher_subject")
    private final IndividualGuestTeacherSubjectModel individualGuestTeacherSubjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualGuestTeacherSubjectObjectModel(IndividualGuestTeacherSubjectModel individualGuestTeacherSubjectModel, String errorMessage, boolean error) {
        this.individualGuestTeacherSubjectModel = individualGuestTeacherSubjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualGuestTeacherSubjectModel getIndividualGuestTeacherSubjectModel() {
        return individualGuestTeacherSubjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
