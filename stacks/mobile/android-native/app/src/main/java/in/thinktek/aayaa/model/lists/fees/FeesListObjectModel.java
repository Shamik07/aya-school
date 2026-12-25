package in.thinktek.aayaa.model.lists.fees;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeesListObjectModel {
    @SerializedName("fees")
    private final List<FeesListModel> listOfFeesListModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public FeesListObjectModel(List<FeesListModel> listOfFeesListModel, String errorMessage, boolean error) {
        this.listOfFeesListModel = listOfFeesListModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<FeesListModel> getListOfFeesListModel() {
        return listOfFeesListModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
