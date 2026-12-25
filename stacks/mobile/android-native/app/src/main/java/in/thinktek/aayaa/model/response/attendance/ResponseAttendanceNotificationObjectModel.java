package in.thinktek.aayaa.model.response.attendance;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResponseAttendanceNotificationObjectModel {
    @SerializedName("attendance_notification")
    private final ResponseAttendanceModel responseAttendanceModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ResponseAttendanceNotificationObjectModel(ResponseAttendanceModel responseAttendanceModel,
                                                     String errorMessage, boolean error) {
        this.responseAttendanceModel = responseAttendanceModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ResponseAttendanceModel getResponseAttendanceModel() {
        return responseAttendanceModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
