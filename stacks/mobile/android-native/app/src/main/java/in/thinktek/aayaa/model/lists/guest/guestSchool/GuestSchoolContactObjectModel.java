package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolContactObjectModel {
    @SerializedName("contacts")
    private final List<GuestSchoolContactModel> listOfGuestSchoolContactModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public GuestSchoolContactObjectModel(List<GuestSchoolContactModel> listOfGuestSchoolContactModel, String errorMessage, boolean error) {
        this.listOfGuestSchoolContactModel = listOfGuestSchoolContactModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<GuestSchoolContactModel> getListOfGuestSchoolContactModel() {
        return listOfGuestSchoolContactModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
