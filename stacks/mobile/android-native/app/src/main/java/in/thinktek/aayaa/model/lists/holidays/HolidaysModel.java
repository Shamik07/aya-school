package in.thinktek.aayaa.model.lists.holidays;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class HolidaysModel {
    @SerializedName("1")
    private final int holidayId;
    @SerializedName("2")
    private final String holidayTitle;
    @SerializedName("3")
    private final String holidayDescription;
    @SerializedName("4")
    private final int holidayHasImage;
    @SerializedName("5")
    private final String holidayImageLink;
    @SerializedName("6")
    private final String holidayFromDate;
    @SerializedName("7")
    private final String holidayToDate;
    @SerializedName("8")
    private final String holidaySentTo;
    @SerializedName("9")
    private final String holidaySentToUserAccountType;
    @SerializedName("a")
    private final int holidaySentToUserHasImage;
    @SerializedName("b")
    private final String holidaySentToUserImageLink;
    @SerializedName("c")
    private final String holidaySentToUserAbb;
    @SerializedName("d")
    private final int holidayDone;
    @SerializedName("e")
    private final String holidayNumberOfDays;
    @SerializedName("f")
    private final String holidayDaysToHoliday;

    public HolidaysModel(int holidayId, String holidayTitle, String holidayDescription,
                         int holidayHasImage, String holidayImageLink, String holidayFromDate,
                         String holidayToDate, String holidaySentTo, String holidaySentToUserAccountType,
                         int holidaySentToUserHasImage, String holidaySentToUserImageLink, String holidaySentToUserAbb,
                         int holidayDone, String holidayNumberOfDays, String holidayDaysToHoliday) {
        this.holidayId = holidayId;
        this.holidayTitle = holidayTitle;
        this.holidayDescription = holidayDescription;
        this.holidayHasImage = holidayHasImage;
        this.holidayImageLink = holidayImageLink;
        this.holidayFromDate = holidayFromDate;
        this.holidayToDate = holidayToDate;
        this.holidaySentTo = holidaySentTo;
        this.holidaySentToUserAccountType = holidaySentToUserAccountType;
        this.holidaySentToUserHasImage = holidaySentToUserHasImage;
        this.holidaySentToUserImageLink = holidaySentToUserImageLink;
        this.holidaySentToUserAbb = holidaySentToUserAbb;
        this.holidayDone = holidayDone;
        this.holidayNumberOfDays = holidayNumberOfDays;
        this.holidayDaysToHoliday = holidayDaysToHoliday;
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

    public String getHolidayFromDate() {
        return holidayFromDate;
    }

    public String getHolidayToDate() {
        return holidayToDate;
    }

    public String getHolidaySentTo() {
        return holidaySentTo;
    }

    public String getHolidaySentToUserAccountType() {
        return holidaySentToUserAccountType;
    }

    public int getHolidaySentToUserHasImage() {
        return holidaySentToUserHasImage;
    }

    public String getHolidaySentToUserImageLink() {
        return holidaySentToUserImageLink;
    }

    public String getHolidaySentToUserAbb() {
        return holidaySentToUserAbb;
    }

    public int getHolidayDone() {
        return holidayDone;
    }

    public String getHolidayNumberOfDays() {
        return holidayNumberOfDays;
    }

    public String getHolidayDaysToHoliday() {
        return holidayDaysToHoliday;
    }
}