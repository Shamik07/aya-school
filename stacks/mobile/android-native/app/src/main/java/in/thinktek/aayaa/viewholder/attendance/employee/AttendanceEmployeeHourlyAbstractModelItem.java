package in.thinktek.aayaa.viewholder.attendance.employee;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AttendanceEmployeeHourlyAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;

    private String attendanceTitle;
    private int attendanceTaken;
    private String attendanceTimeStart;
    private String attendanceTimeEnd;
    private int attendanceTotal;
    private int attendancePresent;
    private int attendanceAbsent;
    private int hourOfAttendance;
    private int isToday;
    private String dateTag;
    private int attendanceState;
    private String lateBy;

    private int dailyAttendanceState;
    private int rootLayout;
    private String headerTitle;

    AttendanceEmployeeHourlyAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AttendanceEmployeeHourlyAbstractModelItem) {
            AttendanceEmployeeHourlyAbstractModelItem inItem = (AttendanceEmployeeHourlyAbstractModelItem) inObject;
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

    public String getAttendanceTitle() {
        return attendanceTitle;
    }

    public void setAttendanceTitle(String attendanceTitle) {
        this.attendanceTitle = attendanceTitle;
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

    public int getHourOfAttendance() {
        return hourOfAttendance;
    }

    public void setHourOfAttendance(int hourOfAttendance) {
        this.hourOfAttendance = hourOfAttendance;
    }

    public int getIsToday() {
        return isToday;
    }

    public void setIsToday(int isToday) {
        this.isToday = isToday;
    }

    public String getDateTag() {
        return dateTag;
    }

    public void setDateTag(String dateTag) {
        this.dateTag = dateTag;
    }

    public int getAttendanceState() {
        return attendanceState;
    }

    public void setAttendanceState(int attendanceState) {
        this.attendanceState = attendanceState;
    }

    public String getLateBy() {
        return lateBy;
    }

    public void setLateBy(String lateBy) {
        this.lateBy = lateBy;
    }

    public int getDailyAttendanceState() {
        return dailyAttendanceState;
    }

    public void setDailyAttendanceState(int dailyAttendanceState) {
        this.dailyAttendanceState = dailyAttendanceState;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

}