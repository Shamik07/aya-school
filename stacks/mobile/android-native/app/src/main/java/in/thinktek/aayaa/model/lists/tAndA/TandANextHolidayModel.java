package in.thinktek.aayaa.model.lists.tAndA;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class TandANextHolidayModel {

    @SerializedName("1")
    private final int isHoliday;
    @SerializedName("2")
    private final int holidayId;
    @SerializedName("3")
    private final String holidayTitle;
    @SerializedName("4")
    private final String holidayDescription;
    @SerializedName("5")
    private final String holidayFromDate;
    @SerializedName("6")
    private final String holidayToDate;
    @SerializedName("7")
    private final int holidayHasImage;
    @SerializedName("8")
    private final String holidayImageLink;
    @SerializedName("9")
    private final String holidayType;
    @SerializedName("a")
    private final int holidayNumberOfDays;
    @SerializedName("b")
    private final int holidayIconHasImage;
    @SerializedName("c")
    private final String holidayIconImageLink;
    @SerializedName("d")
    private final String holidayIconAbb;
    @SerializedName("e")
    private final int holidayNumberOfDaysLeft;

    public TandANextHolidayModel(int isHoliday, int holidayId, String holidayTitle, String holidayDescription,
                                 String holidayFromDate, String holidayToDate, int holidayHasImage,
                                 String holidayImageLink, String holidayType, int holidayNumberOfDays,
                                 int holidayIconHasImage, String holidayIconImageLink, String holidayIconAbb,
                                 int holidayNumberOfDaysLeft) {
        this.isHoliday = isHoliday;
        this.holidayId = holidayId;
        this.holidayTitle = holidayTitle;
        this.holidayDescription = holidayDescription;
        this.holidayFromDate = holidayFromDate;
        this.holidayToDate = holidayToDate;
        this.holidayHasImage = holidayHasImage;
        this.holidayImageLink = holidayImageLink;
        this.holidayType = holidayType;
        this.holidayNumberOfDays = holidayNumberOfDays;
        this.holidayIconHasImage = holidayIconHasImage;
        this.holidayIconImageLink = holidayIconImageLink;
        this.holidayIconAbb = holidayIconAbb;
        this.holidayNumberOfDaysLeft = holidayNumberOfDaysLeft;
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

    public String getHolidayFromDate() {
        return holidayFromDate;
    }

    public String getHolidayToDate() {
        return holidayToDate;
    }

    public int getHolidayHasImage() {
        return holidayHasImage;
    }

    public String getHolidayImageLink() {
        return holidayImageLink;
    }

    public String getHolidayType() {
        return holidayType;
    }

    public int getHolidayNumberOfDays() {
        return holidayNumberOfDays;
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

    public int getHolidayNumberOfDaysLeft() {
        return holidayNumberOfDaysLeft;
    }
}
