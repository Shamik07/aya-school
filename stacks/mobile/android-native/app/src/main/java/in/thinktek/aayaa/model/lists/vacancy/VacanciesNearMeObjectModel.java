package in.thinktek.aayaa.model.lists.vacancy;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacanciesNearMeObjectModel {
    @SerializedName("list_of_vacancies")
    private final List<VacanciesNearMeModel> listOfVacanciesNearMeModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public VacanciesNearMeObjectModel(List<VacanciesNearMeModel> listOfVacanciesNearMeModel, String errorMessage, boolean error) {
        this.listOfVacanciesNearMeModel = listOfVacanciesNearMeModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<VacanciesNearMeModel> getListOfVacanciesNearMeModel() {
        return listOfVacanciesNearMeModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
