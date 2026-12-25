package in.thinktek.aayaa.model.lists.attendance;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class HolidaySingleModel {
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
    private final int holidayIconHasImage;
    @SerializedName("8")
    private final String holidayIconImageLink;
    @SerializedName("9")
    private final String holidayIconAbb;
    @SerializedName("a")
    private final String holidayFromDate;
    @SerializedName("b")
    private final String holidayToDate;
    @SerializedName("c")
    private final int holidayNumberOfDays;

    public HolidaySingleModel(int isHoliday, int holidayId, String holidayTitle,
                              String holidayDescription, int holidayHasImage, String holidayImageLink,
                              int holidayIconHasImage, String holidayIconImageLink, String holidayIconAbb,
                              String holidayFromDate, String holidayToDate, int holidayNumberOfDays) {
        this.isHoliday = isHoliday;
        this.holidayId = holidayId;
        this.holidayTitle = holidayTitle;
        this.holidayDescription = holidayDescription;
        this.holidayHasImage = holidayHasImage;
        this.holidayImageLink = holidayImageLink;
        this.holidayIconHasImage = holidayIconHasImage;
        this.holidayIconImageLink = holidayIconImageLink;
        this.holidayIconAbb = holidayIconAbb;
        this.holidayFromDate = holidayFromDate;
        this.holidayToDate = holidayToDate;
        this.holidayNumberOfDays = holidayNumberOfDays;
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

    public int getHolidayIconHasImage() {
        return holidayIconHasImage;
    }

    public String getHolidayIconImageLink() {
        return holidayIconImageLink;
    }

    public String getHolidayIconAbb() {
        return holidayIconAbb;
    }

    public String getHolidayFromDate() {
        return holidayFromDate;
    }

    public String getHolidayToDate() {
        return holidayToDate;
    }

    public int getHolidayNumberOfDays() {
        return holidayNumberOfDays;
    }
}