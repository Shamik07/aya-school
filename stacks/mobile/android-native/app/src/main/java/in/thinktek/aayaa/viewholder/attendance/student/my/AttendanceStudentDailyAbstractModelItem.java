package in.thinktek.aayaa.viewholder.attendance.student.my;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AttendanceStudentDailyAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private String attendanceTitle;
    private int attendanceTaken;
    private String attendanceTimeStart;
    private String attendanceTimeEnd;
    private String attendanceTotal;
    private String attendancePresent;
    private String attendanceAbsent;
    private int isToday;
    private int attendanceState;
    private String lateBy;

    private String divisionName;
    private int divisionHasImage;
    private String divisionImageLink;
    private String divisionAbb;

    private int rootLayout;
    private String headerTitle;

    AttendanceStudentDailyAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AttendanceStudentDailyAbstractModelItem) {
            AttendanceStudentDailyAbstractModelItem inItem = (AttendanceStudentDailyAbstractModelItem) inObject;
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

    public String getAttendanceTotal() {
        return attendanceTotal;
    }

    public void setAttendanceTotal(String attendanceTotal) {
        this.attendanceTotal = attendanceTotal;
    }

    public String getAttendancePresent() {
        return attendancePresent;
    }

    public void setAttendancePresent(String attendancePresent) {
        this.attendancePresent = attendancePresent;
    }

    public String getAttendanceAbsent() {
        return attendanceAbsent;
    }

    public void setAttendanceAbsent(String attendanceAbsent) {
        this.attendanceAbsent = attendanceAbsent;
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

    public int getIsToday() {
        return isToday;
    }

    public void setIsToday(int isToday) {
        this.isToday = isToday;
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