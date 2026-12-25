package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolResultsMainObjectModel {
    @SerializedName("results")
    private final GuestSchoolResultsObjectModel guestSchoolResultsObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public GuestSchoolResultsMainObjectModel(GuestSchoolResultsObjectModel guestSchoolResultsObjectModel,
                                             String errorMessage, boolean error) {
        this.guestSchoolResultsObjectModel = guestSchoolResultsObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public GuestSchoolResultsObjectModel getGuestSchoolResultsObjectModel() {
        return guestSchoolResultsObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
