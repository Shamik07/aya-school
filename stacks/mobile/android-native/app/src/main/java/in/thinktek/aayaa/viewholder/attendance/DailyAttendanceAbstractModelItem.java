package in.thinktek.aayaa.viewholder.attendance;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class DailyAttendanceAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int attendanceDailyId;
    private String attendanceTitle;
    private String divisionName;
    private int divisionHasImage;
    private String divisionImageLink;
    private String divisionAbb;
    private int attendanceTaken;
    private String attendanceTimeStart;
    private String attendanceTimeEnd;
    private int attendanceTotal;
    private int attendancePresent;
    private int attendanceAbsent;
    private int isToday;

    private int isHoliday;
    private int holidayId;
    private String holidayTitle;
    private String holidayDescription;
    private int holidayHasImage;
    private String holidayImageLink;
    private int holidayIconHasImage;
    private String holidayIconImageLink;
    private String holidayIconAbb;
    private String holidayFromDate;
    private String holidayToDate;
    private int holidayNumberOfDays;

    private boolean noAttendanceFound;
    private boolean isForStudents;
    private int dailyAttendanceRootLayout;
    private String dailyAttendanceHeaderType;

    DailyAttendanceAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof DailyAttendanceAbstractModelItem) {
            DailyAttendanceAbstractModelItem inItem = (DailyAttendanceAbstractModelItem) inObject;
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

    public int getAttendanceDailyId() {
        return attendanceDailyId;
    }

    public void setAttendanceDailyId(int attendanceDailyId) {
        this.attendanceDailyId = attendanceDailyId;
    }

    public String getAttendanceTitle() {
        return attendanceTitle;
    }

    public void setAttendanceTitle(String attendanceTitle) {
        this.attendanceTitle = attendanceTitle;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public void setDivisionName(String divisionName) {
        this.divisionName = divisionName;
    }

    public int getDivisionHasImage() {
        return divisionHasImage;
    }

    public void setDivisionHasImage(int divisionHasImage) {
        this.divisionHasImage = divisionHasImage;
    }

    public String getDivisionImageLink() {
        return divisionImageLink;
    }

    public void setDivisionImageLink(String divisionImageLink) {
        this.divisionImageLink = divisionImageLink;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }

    public void setDivisionAbb(String divisionAbb) {
        this.divisionAbb = divisionAbb;
    }

    public int getAttendanceTaken() {
        return attendanceTaken;
    }

    public void setAttendanceTaken(int attendanceTaken) {
        this.attendanceTaken = attendanceTaken;
    }

    public String getAttendanceTimeStart() {
        return attendanceTimeStart;
    }

    public void setAttendanceTimeStart(String attendanceTimeStart) {
        this.attendanceTimeStart = attendanceTimeStart;
    }

    public String getAttendanceTimeEnd() {
        return attendanceTimeEnd;
    }

    public void setAttendanceTimeEnd(String attendanceTimeEnd) {
        this.attendanceTimeEnd = attendanceTimeEnd;
    }

    public int getAttendanceTotal() {
        return attendanceTotal;
    }

    public void setAttendanceTotal(int attendanceTotal) {
        this.attendanceTotal = attendanceTotal;
    }

    public int getAttendancePresent() {
        return attendancePresent;
    }

    public void setAttendancePresent(int attendancePresent) {
        this.attendancePresent = attendancePresent;
    }

    public int getAttendanceAbsent() {
        return attendanceAbsent;
    }

    public void setAttendanceAbsent(int attendanceAbsent) {
        this.attendanceAbsent = attendanceAbsent;
    }

    public int getIsToday() {
        return isToday;
    }

    public void setIsToday(int isToday) {
        this.isToday = isToday;
    }

    public String getDailyAttendanceHeaderType() {
        return dailyAttendanceHeaderType;
    }

    public void setDailyAttendanceHeaderType(String dailyAttendanceHeaderType) {
        this.dailyAttendanceHeaderType = dailyAttendanceHeaderType;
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

    public int getHolidayNumberOfDays() {
        return holidayNumberOfDays;
    }

    public void setHolidayNumberOfDays(int holidayNumberOfDays) {
        this.holidayNumberOfDays = holidayNumberOfDays;
    }

    public int getDailyAttendanceRootLayout() {
        return dailyAttendanceRootLayout;
    }

    public void setDailyAttendanceRootLayout(int dailyAttendanceRootLayout) {
        this.dailyAttendanceRootLayout = dailyAttendanceRootLayout;
    }

    public boolean isNoAttendanceFound() {
        return noAttendanceFound;
    }

    public void setNoAttendanceFound(boolean noAttendanceFound) {
        this.noAttendanceFound = noAttendanceFound;
    }

    public boolean isForStudents() {
        return isForStudents;
    }

    public void setForStudents(boolean forStudents) {
        isForStudents = forStudents;
    }
}