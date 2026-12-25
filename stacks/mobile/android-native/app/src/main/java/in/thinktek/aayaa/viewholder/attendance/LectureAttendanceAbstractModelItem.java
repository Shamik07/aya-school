package in.thinktek.aayaa.viewholder.attendance;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class LectureAttendanceAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int attendanceLectureId;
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
    private String periodNumber;
    private String subjectTitle;
    private int isToday;
    private String hourOfAttendance;
    private String dateTag;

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

    private boolean isForStudents;
    private boolean noAttendanceFound;
    private int lectureAttendanceRootLayout;
    private String lectureAttendanceHeaderType;

    LectureAttendanceAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof LectureAttendanceAbstractModelItem) {
            LectureAttendanceAbstractModelItem inItem = (LectureAttendanceAbstractModelItem) inObject;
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

    int getAttendanceLectureId() {
        return attendanceLectureId;
    }

    public void setAttendanceLectureId(int attendanceLectureId) {
        this.attendanceLectureId = attendanceLectureId;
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

    public boolean isNoAttendanceFound() {
        return noAttendanceFound;
    }

    public void setNoAttendanceFound(boolean noAttendanceFound) {
        this.noAttendanceFound = noAttendanceFound;
    }

    public int getLectureAttendanceRootLayout() {
        return lectureAttendanceRootLayout;
    }

    public void setLectureAttendanceRootLayout(int lectureAttendanceRootLayout) {
        this.lectureAttendanceRootLayout = lectureAttendanceRootLayout;
    }

    public String getLectureAttendanceHeaderType() {
        return lectureAttendanceHeaderType;
    }

    public void setLectureAttendanceHeaderType(String lectureAttendanceHeaderType) {
        this.lectureAttendanceHeaderType = lectureAttendanceHeaderType;
    }

    public String getPeriodNumber() {
        return periodNumber;
    }

    public void setPeriodNumber(String periodNumber) {
        this.periodNumber = periodNumber;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public boolean isForStudents() {
        return isForStudents;
    }

    public void setForStudents(boolean forStudents) {
        isForStudents = forStudents;
    }

    public String getHourOfAttendance() {
        return hourOfAttendance;
    }

    public void setHourOfAttendance(String hourOfAttendance) {
        this.hourOfAttendance = hourOfAttendance;
    }

    public String getDateTag() {
        return dateTag;
    }

    public void setDateTag(String dateTag) {
        this.dateTag = dateTag;
    }
}