package in.thinktek.aayaa.model.lists.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class LecturesMyMainObjectModel {
    @SerializedName("sessions")
    private final LecturesMyObjectModel lecturesMyObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public LecturesMyMainObjectModel(LecturesMyObjectModel lecturesMyObjectModel, String errorMessage, boolean error) {
        this.lecturesMyObjectModel = lecturesMyObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public LecturesMyObjectModel getLecturesMyObjectModel() {
        return lecturesMyObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
