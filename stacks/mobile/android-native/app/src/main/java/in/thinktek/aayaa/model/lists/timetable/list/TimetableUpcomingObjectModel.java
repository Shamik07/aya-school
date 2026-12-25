package in.thinktek.aayaa.model.lists.timetable.list;

import com.google.gson.annotations.SerializedName;

import java.util.List;

import in.thinktek.aayaa.model.lists.attendance.HolidaySingleModel;

/**
 * Created by shamik on 20-07-2016.
 */

public class TimetableUpcomingObjectModel {
    @SerializedName("lectures")
    private final List<TimetableUpcomingModel> listOfTimetableUpcomingModel;
    @SerializedName("holiday")
    private final HolidaySingleModel holidaySingleModel;

    public TimetableUpcomingObjectModel(List<TimetableUpcomingModel> listOfTimetableUpcomingModel, HolidaySingleModel holidaySingleModel) {
        this.listOfTimetableUpcomingModel = listOfTimetableUpcomingModel;
        this.holidaySingleModel = holidaySingleModel;
    }

    public List<TimetableUpcomingModel> getListOfTimetableUpcomingModel() {
        return listOfTimetableUpcomingModel;
    }

    public HolidaySingleModel getHolidaySingleModel() {
        return holidaySingleModel;
    }
}
