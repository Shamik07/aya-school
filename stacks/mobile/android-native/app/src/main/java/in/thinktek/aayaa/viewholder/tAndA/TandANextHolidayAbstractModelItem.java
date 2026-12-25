package in.thinktek.aayaa.viewholder.tAndA;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class TandANextHolidayAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int tandANextHolidayRootLayout;
    private String tandANextHolidayHeaderType;
    private int isHoliday;
    private int holidayId;
    private String holidayTitle;
    private String holidayDescription;
    private String holidayFromDate;
    private String holidayToDate;
    private int holidayHasImage;
    private String holidayImageLink;
    private String holidayType;
    private int holidayNumberOfDays;
    private int holidayIconHasImage;
    private String holidayIconImageLink;
    private String holidayIconAbb;
    private int holidayNumberOfDaysLeft;

    TandANextHolidayAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof TandANextHolidayAbstractModelItem) {
            TandANextHolidayAbstractModelItem inItem = (TandANextHolidayAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getTandANextHolidayRootLayout() {
        return tandANextHolidayRootLayout;
    }

    public void setTandANextHolidayRootLayout(int tandANextHolidayRootLayout) {
        this.tandANextHolidayRootLayout = tandANextHolidayRootLayout;
    }

    public String getTandANextHolidayHeaderType() {
        return tandANextHolidayHeaderType;
    }

    public void setTandANextHolidayHeaderType(String tandANextHolidayHeaderType) {
        this.tandANextHolidayHeaderType = tandANextHolidayHeaderType;
    }

    public int getIsHoliday() {
        return isHoliday;
    }

    public void setIsHoliday(int isHoliday) {
        this.isHoliday = isHoliday;
    }

    public int getHolidayId() {
        return holidayId;
    }

    public void setHolidayId(int holidayId) {
        this.holidayId = holidayId;
    }

    public String getHolidayTitle() {
        return holidayTitle;
    }

    public void setHolidayTitle(String holidayTitle) {
        this.holidayTitle = holidayTitle;
    }

    public String getHolidayDescription() {
        return holidayDescription;
    }

    public void setHolidayDescription(String holidayDescription) {
        this.holidayDescription = holidayDescription;
    }

    public String getHolidayFromDate() {
        return holidayFromDate;
    }

    public void setHolidayFromDate(String holidayFromDate) {
        this.holidayFromDate = holidayFromDate;
    }

    public String getHolidayToDate() {
        return holidayToDate;
    }

    public void setHolidayToDate(String holidayToDate) {
        this.holidayToDate = holidayToDate;
    }

    public int getHolidayHasImage() {
        return holidayHasImage;
    }

    public void setHolidayHasImage(int holidayHasImage) {
        this.holidayHasImage = holidayHasImage;
    }

    public String getHolidayImageLink() {
        return holidayImageLink;
    }

    public void setHolidayImageLink(String holidayImageLink) {
        this.holidayImageLink = holidayImageLink;
    }

    public String getHolidayType() {
        return holidayType;
    }

    public void setHolidayType(String holidayType) {
        this.holidayType = holidayType;
    }

    public int getHolidayNumberOfDays() {
        return holidayNumberOfDays;
    }

    public void setHolidayNumberOfDays(int holidayNumberOfDays) {
        this.holidayNumberOfDays = holidayNumberOfDays;
    }

    public int getHolidayIconHasImage() {
        return holidayIconHasImage;
    }

    public void setHolidayIconHasImage(int holidayIconHasImage) {
        this.holidayIconHasImage = holidayIconHasImage;
    }

    public String getHolidayIconImageLink() {
        return holidayIconImageLink;
    }

    public void setHolidayIconImageLink(String holidayIconImageLink) {
        this.holidayIconImageLink = holidayIconImageLink;
    }

    public String getHolidayIconAbb() {
        return holidayIconAbb;
    }

    public void setHolidayIconAbb(String holidayIconAbb) {
        this.holidayIconAbb = holidayIconAbb;
    }

    public int getHolidayNumberOfDaysLeft() {
        return holidayNumberOfDaysLeft;
    }

    public void setHolidayNumberOfDaysLeft(int holidayNumberOfDaysLeft) {
        this.holidayNumberOfDaysLeft = holidayNumberOfDaysLeft;
    }
}

