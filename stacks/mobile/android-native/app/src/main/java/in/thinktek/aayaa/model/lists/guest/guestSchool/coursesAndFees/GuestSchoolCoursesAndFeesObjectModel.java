package in.thinktek.aayaa.model.lists.guest.guestSchool.coursesAndFees;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolCoursesAndFeesObjectModel {
    @SerializedName("1")
    private final List<GuestSchoolCoursesAndFeesHeadersModel> listOfGuestSchoolCoursesAndFeesHeadersModel;
    @SerializedName("2")
    private final List<GuestSchoolCoursesAndFeesModel> listOfGuestSchoolCoursesAndFeesModel;

    public GuestSchoolCoursesAndFeesObjectModel(List<GuestSchoolCoursesAndFeesHeadersModel> listOfGuestSchoolCoursesAndFeesHeadersModel,
                                                List<GuestSchoolCoursesAndFeesModel> listOfGuestSchoolCoursesAndFeesModel) {
        this.listOfGuestSchoolCoursesAndFeesHeadersModel = listOfGuestSchoolCoursesAndFeesHeadersModel;
        this.listOfGuestSchoolCoursesAndFeesModel = listOfGuestSchoolCoursesAndFeesModel;
    }

    public List<GuestSchoolCoursesAndFeesHeadersModel> getListOfGuestSchoolCoursesAndFeesHeadersModel() {
        return listOfGuestSchoolCoursesAndFeesHeadersModel;
    }

    public List<GuestSchoolCoursesAndFeesModel> getListOfGuestSchoolCoursesAndFeesModel() {
        return listOfGuestSchoolCoursesAndFeesModel;
    }
}
