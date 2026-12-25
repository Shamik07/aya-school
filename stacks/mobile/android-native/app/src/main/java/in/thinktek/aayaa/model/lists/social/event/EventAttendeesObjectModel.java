package in.thinktek.aayaa.model.lists.social.event;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class EventAttendeesObjectModel {
    @SerializedName("event_attendees")
    private final List<EventAttendeesModel> listOfEventAttendeesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public EventAttendeesObjectModel(List<EventAttendeesModel> listOfEventAttendeesModel, String errorMessage, boolean error) {
        this.listOfEventAttendeesModel = listOfEventAttendeesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<EventAttendeesModel> getListOfEventAttendeesModel() {
        return listOfEventAttendeesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
