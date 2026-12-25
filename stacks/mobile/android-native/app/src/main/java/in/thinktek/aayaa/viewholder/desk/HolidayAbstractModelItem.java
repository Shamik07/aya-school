package in.thinktek.aayaa.viewholder.desk;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class HolidayAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int holidayId;
    private int rootLayout;
    private String holidayTitle;
    private int holidayHasImage;
    private String holidayImageLink;
    private String holidayFromDate;
    private String holidayToDate;
    private String holidaySentTo;
    private String holidaySentToUserAccountType;
    private int holidaySentToUserHasImage;
    private String holidaySentToUserImageLink;
    private String holidaySentToUserAbb;
    private String holidayDescription;
    private String holidayType;
    private String holidayHeaderType;
    private int holidayAdapterPosition;
    private int holidayDone;
    private String holidayNumberOfDays;
    private String holidayDaysToHoliday;

    private boolean noHolidaysFound;

    HolidayAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof HolidayAbstractModelItem) {
            HolidayAbstractModelItem inItem = (HolidayAbstractModelItem) inObject;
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

    public int getHolidayId() {
        return holidayId;
    }

    public void setHolidayId(int holidayId) {
        this.holidayId = holidayId;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public String getHolidayTitle() {
        return holidayTitle;
    }

    public void setHolidayTitle(String holidayTitle) {
        this.holidayTitle = holidayTitle;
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

    public String getHolidaySentTo() {
        return holidaySentTo;
    }

    public void setHolidaySentTo(String holidaySentTo) {
        this.holidaySentTo = holidaySentTo;
    }

    public String getHolidaySentToUserAccountType() {
        return holidaySentToUserAccountType;
    }

    public void setHolidaySentToUserAccountType(String holidaySentToUserAccountType) {
        this.holidaySentToUserAccountType = holidaySentToUserAccountType;
    }

    public int getHolidaySentToUserHasImage() {
        return holidaySentToUserHasImage;
    }

    public void setHolidaySentToUserHasImage(int holidaySentToUserHasImage) {
        this.holidaySentToUserHasImage = holidaySentToUserHasImage;
    }

    public String getHolidaySentToUserImageLink() {
        return holidaySentToUserImageLink;
    }

    public void setHolidaySentToUserImageLink(String holidaySentToUserImageLink) {
        this.holidaySentToUserImageLink = holidaySentToUserImageLink;
    }

    public String getHolidaySentToUserAbb() {
        return holidaySentToUserAbb;
    }

    public void setHolidaySentToUserAbb(String holidaySentToUserAbb) {
        this.holidaySentToUserAbb = holidaySentToUserAbb;
    }

    public String getHolidayDescription() {
        return holidayDescription;
    }

    public void setHolidayDescription(String holidayDescription) {
        this.holidayDescription = holidayDescription;
    }

    public String getHolidayType() {
        return holidayType;
    }

    public void setHolidayType(String holidayType) {
        this.holidayType = holidayType;
    }

    String getHolidayHeaderType() {
        return holidayHeaderType;
    }

    public void setHolidayHeaderType(String holidayHeaderType) {
        this.holidayHeaderType = holidayHeaderType;
    }

    public int getHolidayAdapterPosition() {
        return holidayAdapterPosition;
    }

    void setHolidayAdapterPosition(int holidayAdapterPosition) {
        this.holidayAdapterPosition = holidayAdapterPosition;
    }

    public int getHolidayDone() {
        return holidayDone;
    }

    public void setHolidayDone(int holidayDone) {
        this.holidayDone = holidayDone;
    }

    public String getHolidayNumberOfDays() {
        return holidayNumberOfDays;
    }

    public void setHolidayNumberOfDays(String holidayNumberOfDays) {
        this.holidayNumberOfDays = holidayNumberOfDays;
    }

    public String getHolidayDaysToHoliday() {
        return holidayDaysToHoliday;
    }

    public void setHolidayDaysToHoliday(String holidayDaysToHoliday) {
        this.holidayDaysToHoliday = holidayDaysToHoliday;
    }

    boolean isNoHolidaysFound() {
        return noHolidaysFound;
    }

    public void setNoHolidaysFound(boolean noHolidaysFound) {
        this.noHolidaysFound = noHolidaysFound;
    }
}