package in.thinktek.aayaa.model.lists.desk;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class TimetableMyTimetableUpcomingObjectModel {
    @SerializedName("list_of_timetables")
    private final List<TimetableMyObjectModel> listOfTimetableMyUpcomingObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public TimetableMyTimetableUpcomingObjectModel(List<TimetableMyObjectModel> listOfTimetableMyUpcomingObjectModel, String errorMessage, boolean error) {
        this.listOfTimetableMyUpcomingObjectModel = listOfTimetableMyUpcomingObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<TimetableMyObjectModel> getListOfTimetableMyUpcomingObjectModel() {
        return listOfTimetableMyUpcomingObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
