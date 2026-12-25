package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolReviewsObjectModel {
    @SerializedName("reviews")
    private final List<GuestSchoolReviewsModel> listOfGuestSchoolReviewsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public GuestSchoolReviewsObjectModel(List<GuestSchoolReviewsModel> listOfGuestSchoolReviewsModel, String errorMessage, boolean error) {
        this.listOfGuestSchoolReviewsModel = listOfGuestSchoolReviewsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<GuestSchoolReviewsModel> getListOfGuestSchoolReviewsModel() {
        return listOfGuestSchoolReviewsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
