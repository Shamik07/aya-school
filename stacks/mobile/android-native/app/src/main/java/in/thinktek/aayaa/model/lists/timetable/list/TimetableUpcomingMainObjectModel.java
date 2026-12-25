package in.thinktek.aayaa.model.lists.timetable.list;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class TimetableUpcomingMainObjectModel {
    @SerializedName("list_of_timetables")
    private final TimetableUpcomingObjectModel timetableUpcomingObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public TimetableUpcomingMainObjectModel(TimetableUpcomingObjectModel timetableUpcomingObjectModel, String errorMessage, boolean error) {
        this.timetableUpcomingObjectModel = timetableUpcomingObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public TimetableUpcomingObjectModel getTimetableUpcomingObjectModel() {
        return timetableUpcomingObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
