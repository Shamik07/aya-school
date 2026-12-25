package in.thinktek.aayaa.model.lists.guest.guestSchool.coursesAndFees;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolCoursesAndFeesMainObjectModel {
    @SerializedName("courses_fees")
    private final GuestSchoolCoursesAndFeesObjectModel guestSchoolCoursesAndFeesObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public GuestSchoolCoursesAndFeesMainObjectModel(GuestSchoolCoursesAndFeesObjectModel guestSchoolCoursesAndFeesObjectModel, String errorMessage, boolean error) {
        this.guestSchoolCoursesAndFeesObjectModel = guestSchoolCoursesAndFeesObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public GuestSchoolCoursesAndFeesObjectModel getGuestSchoolCoursesAndFeesObjectModel() {
        return guestSchoolCoursesAndFeesObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
