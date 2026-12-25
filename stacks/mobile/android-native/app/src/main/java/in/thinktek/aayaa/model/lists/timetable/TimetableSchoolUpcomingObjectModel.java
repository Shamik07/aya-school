package in.thinktek.aayaa.model.lists.timetable;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class TimetableSchoolUpcomingObjectModel {
    @SerializedName("lectures")
    private final List<TimetableSchoolUpcomingLecturesModel> listOfTimetableSchoolUpcomingLecturesModel;
    @SerializedName("header_name")
    private final String headerName;

    public TimetableSchoolUpcomingObjectModel(List<TimetableSchoolUpcomingLecturesModel> listOfTimetableSchoolUpcomingLecturesModel,
                                              String headerName) {
        this.listOfTimetableSchoolUpcomingLecturesModel = listOfTimetableSchoolUpcomingLecturesModel;
        this.headerName = headerName;
    }

    public List<TimetableSchoolUpcomingLecturesModel> getListOfTimetableSchoolUpcomingLecturesModel() {
        return listOfTimetableSchoolUpcomingLecturesModel;
    }

    public String getHeaderName() {
        return headerName;
    }
}
