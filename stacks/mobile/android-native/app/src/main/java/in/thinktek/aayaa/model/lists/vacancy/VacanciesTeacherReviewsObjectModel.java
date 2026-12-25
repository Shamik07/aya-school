package in.thinktek.aayaa.model.lists.vacancy;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacanciesTeacherReviewsObjectModel {
    @SerializedName("list_of_candidate_reviews_left_by_you")
    private final List<VacanciesTeacherReviewsModel> listOfVacanciesTeacherReviewsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public VacanciesTeacherReviewsObjectModel(List<VacanciesTeacherReviewsModel> listOfVacanciesTeacherReviewsModel, String errorMessage, boolean error) {
        this.listOfVacanciesTeacherReviewsModel = listOfVacanciesTeacherReviewsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<VacanciesTeacherReviewsModel> getListOfVacanciesTeacherReviewsModel() {
        return listOfVacanciesTeacherReviewsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
