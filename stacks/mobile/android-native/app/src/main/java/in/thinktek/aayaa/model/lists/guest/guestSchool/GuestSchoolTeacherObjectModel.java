package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolTeacherObjectModel {
    @SerializedName("teachers")
    private final List<GuestSchoolTeacherModel> listOfGuestSchoolTeacherModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public GuestSchoolTeacherObjectModel(List<GuestSchoolTeacherModel> listOfGuestSchoolTeacherModel, String errorMessage, boolean error) {
        this.listOfGuestSchoolTeacherModel = listOfGuestSchoolTeacherModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<GuestSchoolTeacherModel> getListOfGuestSchoolTeacherModel() {
        return listOfGuestSchoolTeacherModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
