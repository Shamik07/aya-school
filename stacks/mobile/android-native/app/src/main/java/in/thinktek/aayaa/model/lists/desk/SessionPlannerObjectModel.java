package in.thinktek.aayaa.model.lists.desk;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SessionPlannerObjectModel {
    @SerializedName("sessions")
    private final List<SessionsMyModel> listOfSessionsMyModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SessionPlannerObjectModel(List<SessionsMyModel> listOfSessionsMyModel, String errorMessage, boolean error) {
        this.listOfSessionsMyModel = listOfSessionsMyModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<SessionsMyModel> getListOfSessionsMyModel() {
        return listOfSessionsMyModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
