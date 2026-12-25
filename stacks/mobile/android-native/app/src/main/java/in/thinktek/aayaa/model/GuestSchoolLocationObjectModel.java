package in.thinktek.aayaa.model;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolLocationObjectModel {
    @SerializedName("location")
    private final  GuestSchoolLocationModel guestSchoolLocationModel;
    @SerializedName("error_message")
    private final  String errorMessage;
    @SerializedName("error")
    private final  boolean error;

    public GuestSchoolLocationObjectModel(GuestSchoolLocationModel guestSchoolLocationModel, String errorMessage, boolean error) {
        this.guestSchoolLocationModel = guestSchoolLocationModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public GuestSchoolLocationModel getGuestSchoolLocationModel() {
        return guestSchoolLocationModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
