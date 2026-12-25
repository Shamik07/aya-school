package in.thinktek.aayaa.model.lists.vacancy;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacanciesManageObjectModel {
    @SerializedName("list_of_vacancies")
    private final List<VacanciesManageModel> listOfVacanciesManageModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public VacanciesManageObjectModel(List<VacanciesManageModel> listOfVacanciesManageModel, String errorMessage, boolean error) {
        this.listOfVacanciesManageModel = listOfVacanciesManageModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<VacanciesManageModel> getListOfVacanciesManageModel() {
        return listOfVacanciesManageModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
