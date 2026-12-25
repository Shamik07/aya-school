package in.thinktek.aayaa.model.lists.social.event;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class EventImagesObjectModel {
    @SerializedName("event_images")
    private final List<EventImagesModel> listOfEventImagesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public EventImagesObjectModel(List<EventImagesModel> listOfEventImagesModel, String errorMessage, boolean error) {
        this.listOfEventImagesModel = listOfEventImagesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<EventImagesModel> getListOfEventImagesModel() {
        return listOfEventImagesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
