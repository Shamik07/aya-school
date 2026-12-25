package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolStaffObjectModel {
    @SerializedName("staff")
    private final List<GuestSchoolStaffModel> listOfGuestSchoolStaffModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public GuestSchoolStaffObjectModel(List<GuestSchoolStaffModel> listOfGuestSchoolStaffModel, String errorMessage, boolean error) {
        this.listOfGuestSchoolStaffModel = listOfGuestSchoolStaffModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<GuestSchoolStaffModel> getListOfGuestSchoolStaffModel() {
        return listOfGuestSchoolStaffModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
