package in.thinktek.aayaa.model.lists.social.event;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class EventItinerariesObjectModel {
    @SerializedName("event_itineraries")
    private final List<EventItinerariesModel> listOfEventItinerariesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public EventItinerariesObjectModel(List<EventItinerariesModel> listOfEventItinerariesModel, String errorMessage, boolean error) {
        this.listOfEventItinerariesModel = listOfEventItinerariesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<EventItinerariesModel> getListOfEventItinerariesModel() {
        return listOfEventItinerariesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
