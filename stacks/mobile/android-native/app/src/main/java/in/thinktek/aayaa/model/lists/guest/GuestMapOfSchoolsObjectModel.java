package in.thinktek.aayaa.model.lists.guest;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestMapOfSchoolsObjectModel {
    @SerializedName("list_of_schools")
    private final List<GuestMapOfSchoolsModel> listOfGuestMapOfSchoolsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public GuestMapOfSchoolsObjectModel(List<GuestMapOfSchoolsModel> listOfGuestMapOfSchoolsModel, String errorMessage, boolean error) {
        this.listOfGuestMapOfSchoolsModel = listOfGuestMapOfSchoolsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<GuestMapOfSchoolsModel> getListOfGuestMapOfSchoolsModel() {
        return listOfGuestMapOfSchoolsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
