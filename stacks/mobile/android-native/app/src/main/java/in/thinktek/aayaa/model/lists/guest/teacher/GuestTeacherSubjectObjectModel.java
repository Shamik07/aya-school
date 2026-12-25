package in.thinktek.aayaa.model.lists.guest.teacher;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestTeacherSubjectObjectModel {
    @SerializedName("list_of_subjects_guest_teacher")
    private final List<GuestTeacherSubjectModel> listOfGuestTeacherSubjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public GuestTeacherSubjectObjectModel(List<GuestTeacherSubjectModel> listOfGuestTeacherSubjectModel, String errorMessage, boolean error) {
        this.listOfGuestTeacherSubjectModel = listOfGuestTeacherSubjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<GuestTeacherSubjectModel> getListOfGuestTeacherSubjectModel() {
        return listOfGuestTeacherSubjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
