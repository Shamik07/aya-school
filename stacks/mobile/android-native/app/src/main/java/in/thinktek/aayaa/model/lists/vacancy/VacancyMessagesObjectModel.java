package in.thinktek.aayaa.model.lists.vacancy;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacancyMessagesObjectModel {
    @SerializedName("messages")
    private final List<VacancyMessagesModel> listOfVacancyMessages;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public VacancyMessagesObjectModel(List<VacancyMessagesModel> listOfVacancyMessages, String errorMessage, boolean error) {
        this.listOfVacancyMessages = listOfVacancyMessages;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<VacancyMessagesModel> getListOfVacancyMessages() {
        return listOfVacancyMessages;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
