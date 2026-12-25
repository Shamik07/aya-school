package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolVacanciesModel {
    @SerializedName("school_vacancies_id")
    private final int mSchoolVacanciesId;
    @SerializedName("school_vacancies_has_applied")
    private final int mSchoolVacanciesHasApplied;
    @SerializedName("school_vacancies_image_link")
    public String mSchoolVacanciesImageLink;
    @SerializedName("school_vacancies_title")
    public String mSchoolVacanciesTitle;
    @SerializedName("school_vacancies_heading")
    public String mSchoolVacanciesHeading;
    @SerializedName("school_vacancies_duration")
    private final String mSchoolVacanciesDuration;
    @SerializedName("school_vacancies_description")
    public String mSchoolVacanciesDescription;

    public GuestSchoolVacanciesModel(int school_vacancies_id, int school_vacancies_has_applied, String school_vacancies_image_link, 
                                     String school_vacancies_title, String school_vacancies_heading, 
                                     String school_vacancies_duration, String school_vacancies_description) {
        mSchoolVacanciesId = school_vacancies_id;
        mSchoolVacanciesHasApplied = school_vacancies_has_applied;
        mSchoolVacanciesImageLink = school_vacancies_image_link;
        mSchoolVacanciesTitle = school_vacancies_title;
        mSchoolVacanciesHeading = school_vacancies_heading;
        mSchoolVacanciesDuration = school_vacancies_duration;
        mSchoolVacanciesDescription = school_vacancies_description;
    }

    public int getSchoolVacanciesId() {
        return mSchoolVacanciesId;
    }

    public int getSchoolVacanciesHasApplied() {
        return mSchoolVacanciesHasApplied;
    }

    public String getSchoolVacanciesImageLink() {
        return mSchoolVacanciesImageLink;
    }

    public String getSchoolVacanciesTitle() {
        return mSchoolVacanciesTitle;
    }

    public String getSchoolVacanciesHeading() {
        return mSchoolVacanciesHeading;
    }

    public String getSchoolVacanciesDuration() {
        return mSchoolVacanciesDuration;
    }

    public String getSchoolVacanciesDescription() {
        return mSchoolVacanciesDescription;
    }
}
