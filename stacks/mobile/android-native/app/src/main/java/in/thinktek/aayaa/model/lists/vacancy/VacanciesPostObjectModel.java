package in.thinktek.aayaa.model.lists.vacancy;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacanciesPostObjectModel {
    @SerializedName("list_of_post_vacancies")
    private final List<VacanciesPostModel> listOfVacanciesPost;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public VacanciesPostObjectModel(List<VacanciesPostModel> listOfVacanciesPost, String errorMessage, boolean error) {
        this.listOfVacanciesPost = listOfVacanciesPost;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<VacanciesPostModel> getListOfVacanciesPost() {
        return listOfVacanciesPost;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
