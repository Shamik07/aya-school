package in.thinktek.aayaa.model.individual.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualGuestSchoolCourseObjectModel {
    @SerializedName("individual_guest_school_course")
    private final IndividualGuestSchoolCourseModel individualGuestSchoolCourseModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualGuestSchoolCourseObjectModel(IndividualGuestSchoolCourseModel individualGuestSchoolCourseModel, String errorMessage, boolean error) {
        this.individualGuestSchoolCourseModel = individualGuestSchoolCourseModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualGuestSchoolCourseModel getIndividualGuestSchoolCourseModel() {
        return individualGuestSchoolCourseModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
