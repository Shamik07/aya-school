package in.thinktek.aayaa.model.lists.guest;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestListOfSchoolsObjectModel {
    @SerializedName("list_of_schools")
    private final List<GuestListOfSchoolsModel> listOfGuestListOfSchoolsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public GuestListOfSchoolsObjectModel(List<GuestListOfSchoolsModel> listOfGuestListOfSchoolsModel, String errorMessage, boolean error) {
        this.listOfGuestListOfSchoolsModel = listOfGuestListOfSchoolsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<GuestListOfSchoolsModel> getListOfGuestListOfSchoolsModel() {
        return listOfGuestListOfSchoolsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
