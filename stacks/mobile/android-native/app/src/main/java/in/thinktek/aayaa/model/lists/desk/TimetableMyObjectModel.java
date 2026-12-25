package in.thinktek.aayaa.model.lists.desk;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class TimetableMyObjectModel {
    @SerializedName("lectures")
    private final List<TimetableMyTimetableLecturesModel> listOfTimetableMyTimetableLecturesModel;
    @SerializedName("header_name")
    private final String headerName;
    @SerializedName("1")
    private final int isHoliday;
    @SerializedName("2")
    private final int holidayId;
    @SerializedName("3")
    private final String holidayTitle;
    @SerializedName("4")
    private final String holidayDescription;
    @SerializedName("5")
    private final int holidayHasImage;
    @SerializedName("6")
    private final String holidayImageLink;
    @SerializedName("7")
    private final String holidayFrom;
    @SerializedName("8")
    private final String holidayTo;

    public TimetableMyObjectModel(List<TimetableMyTimetableLecturesModel> listOfTimetableMyTimetableLecturesModel,
                                  String headerName, int isHoliday, int holidayId, String holidayTitle,
                                  String holidayDescription, int holidayHasImage, String holidayImageLink,
                                  String holidayFrom, String holidayTo) {
        this.listOfTimetableMyTimetableLecturesModel = listOfTimetableMyTimetableLecturesModel;
        this.headerName = headerName;
        this.isHoliday = isHoliday;
        this.holidayId = holidayId;
        this.holidayTitle = holidayTitle;
        this.holidayDescription = holidayDescription;
        this.holidayHasImage = holidayHasImage;
        this.holidayImageLink = holidayImageLink;
        this.holidayFrom = holidayFrom;
        this.holidayTo = holidayTo;
    }

    public List<TimetableMyTimetableLecturesModel> getListOfTimetableMyTimetableLecturesModel() {
        return listOfTimetableMyTimetableLecturesModel;
    }

    public String getHeaderName() {
        return headerName;
    }

    public int getIsHoliday() {
        return isHoliday;
    }

    public int getHolidayId() {
        return holidayId;
    }

    public String getHolidayTitle() {
        return holidayTitle;
    }

    public String getHolidayDescription() {
        return holidayDescription;
    }

    public int getHolidayHasImage() {
        return holidayHasImage;
    }

    public String getHolidayImageLink() {
        return holidayImageLink;
    }

    public String getHolidayFrom() {
        return holidayFrom;
    }

    public String getHolidayTo() {
        return holidayTo;
    }
}
