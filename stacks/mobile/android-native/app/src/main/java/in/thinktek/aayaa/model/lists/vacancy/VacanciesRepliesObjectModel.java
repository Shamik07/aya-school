package in.thinktek.aayaa.model.lists.vacancy;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacanciesRepliesObjectModel {
    @SerializedName("list_of_replies_vacancies")
    private final List<VacanciesRepliesModel> listVacanciesRepliesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public VacanciesRepliesObjectModel(List<VacanciesRepliesModel> listVacanciesRepliesModel,
                                       String errorMessage, boolean error) {
        this.listVacanciesRepliesModel = listVacanciesRepliesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<VacanciesRepliesModel> getListVacanciesRepliesModel() {
        return listVacanciesRepliesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
