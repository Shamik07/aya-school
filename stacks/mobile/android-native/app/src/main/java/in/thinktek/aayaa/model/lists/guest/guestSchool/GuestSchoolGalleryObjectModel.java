package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolGalleryObjectModel {
    @SerializedName("gallery")
    private final List<GuestSchoolGalleryModel> listOfGuestSchoolGalleryModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public GuestSchoolGalleryObjectModel(List<GuestSchoolGalleryModel> listOfGuestSchoolGalleryModel, String errorMessage, boolean error) {
        this.listOfGuestSchoolGalleryModel = listOfGuestSchoolGalleryModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<GuestSchoolGalleryModel> getListOfGuestSchoolGalleryModel() {
        return listOfGuestSchoolGalleryModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
