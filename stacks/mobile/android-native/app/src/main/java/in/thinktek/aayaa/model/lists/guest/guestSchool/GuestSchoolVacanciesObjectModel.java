package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolVacanciesObjectModel {
    @SerializedName("guest_school_vacancies")
    private final List<GuestSchoolVacanciesModel> mGuestSchoolVacanciesModel;

    public GuestSchoolVacanciesObjectModel(List<GuestSchoolVacanciesModel> guest_school_vacancies) {
        mGuestSchoolVacanciesModel = guest_school_vacancies;

    }
    public List<GuestSchoolVacanciesModel> getGuestSchoolVacanciesModel() {
        return mGuestSchoolVacanciesModel;
    }
}
