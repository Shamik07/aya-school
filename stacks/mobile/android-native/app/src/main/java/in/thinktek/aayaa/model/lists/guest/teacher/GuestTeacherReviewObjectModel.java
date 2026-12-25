package in.thinktek.aayaa.model.lists.guest.teacher;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestTeacherReviewObjectModel {
    @SerializedName("list_of_guest_teacher_reviews")
    private final List<GuestTeacherReviewModel> listOfGuestTeacherReviewModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public GuestTeacherReviewObjectModel(List<GuestTeacherReviewModel> listOfGuestTeacherReviewModel, String errorMessage, boolean error) {
        this.listOfGuestTeacherReviewModel = listOfGuestTeacherReviewModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<GuestTeacherReviewModel> getListOfGuestTeacherReviewModel() {
        return listOfGuestTeacherReviewModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
