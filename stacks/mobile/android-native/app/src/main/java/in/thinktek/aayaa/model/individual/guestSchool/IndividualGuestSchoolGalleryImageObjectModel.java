package in.thinktek.aayaa.model.individual.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualGuestSchoolGalleryImageObjectModel {
    @SerializedName("individual_guest_school_image")
    private final IndividualGuestSchoolGalleryImageModel individualGuestSchoolGalleryImageModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public IndividualGuestSchoolGalleryImageObjectModel(IndividualGuestSchoolGalleryImageModel individualGuestSchoolGalleryImageModel, String errorMessage, boolean error) {
        this.individualGuestSchoolGalleryImageModel = individualGuestSchoolGalleryImageModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public IndividualGuestSchoolGalleryImageModel getIndividualGuestSchoolGalleryImageModel() {
        return individualGuestSchoolGalleryImageModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
