package in.thinktek.aayaa.model.lists.vacancy;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacanciesShortlistedObjectModel {
    @SerializedName("list_of_shortlisted_vacancies")
    private final List<VacanciesShortlistedModel> listOfVacanciesShortlistedModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public VacanciesShortlistedObjectModel(List<VacanciesShortlistedModel> listOfVacanciesShortlistedModel, String errorMessage, boolean error) {
        this.listOfVacanciesShortlistedModel = listOfVacanciesShortlistedModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<VacanciesShortlistedModel> getListOfVacanciesShortlistedModel() {
        return listOfVacanciesShortlistedModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
