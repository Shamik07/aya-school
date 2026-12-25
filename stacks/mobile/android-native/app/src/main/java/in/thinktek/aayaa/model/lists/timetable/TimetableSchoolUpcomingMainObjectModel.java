package in.thinktek.aayaa.model.lists.timetable;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class TimetableSchoolUpcomingMainObjectModel {
    @SerializedName("list_of_timetables")
    private final List<TimetableSchoolUpcomingObjectModel> listOfTimetableSchoolUpcomingObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public TimetableSchoolUpcomingMainObjectModel(List<TimetableSchoolUpcomingObjectModel> listOfTimetableSchoolUpcomingObjectModel, String errorMessage, boolean error) {
        this.listOfTimetableSchoolUpcomingObjectModel = listOfTimetableSchoolUpcomingObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<TimetableSchoolUpcomingObjectModel> getListOfTimetableSchoolUpcomingObjectModel() {
        return listOfTimetableSchoolUpcomingObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
