package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolFoundersObjectModel {
    @SerializedName("founders")
    private final List<GuestSchoolFoundersModel> listOfGuestSchoolFoundersModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public GuestSchoolFoundersObjectModel(List<GuestSchoolFoundersModel> listOfGuestSchoolFoundersModel, String errorMessage, boolean error) {
        this.listOfGuestSchoolFoundersModel = listOfGuestSchoolFoundersModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<GuestSchoolFoundersModel> getListOfGuestSchoolFoundersModel() {
        return listOfGuestSchoolFoundersModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
