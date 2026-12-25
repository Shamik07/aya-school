package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolPrincipalObjectModel {
    @SerializedName("principals")
    private final List<GuestSchoolPrincipalModel> listOfGuestSchoolPrincipalModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public GuestSchoolPrincipalObjectModel(List<GuestSchoolPrincipalModel> listOfGuestSchoolPrincipalModel, String errorMessage, boolean error) {
        this.listOfGuestSchoolPrincipalModel = listOfGuestSchoolPrincipalModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<GuestSchoolPrincipalModel> getListOfGuestSchoolPrincipalModel() {
        return listOfGuestSchoolPrincipalModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
