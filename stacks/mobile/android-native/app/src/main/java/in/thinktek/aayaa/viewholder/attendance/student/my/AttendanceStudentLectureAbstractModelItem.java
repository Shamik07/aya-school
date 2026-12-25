package in.thinktek.aayaa.viewholder.attendance.student.my;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AttendanceStudentLectureAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;

    private String attendanceTitle;
    private String teacherName;
    private int teacherHasImage;
    private String teacherImageLink;
    private String teacherAbb;
    private int attendanceTaken;
    private String attendanceTimeStart;
    private String attendanceTimeEnd;
    private String attendanceTotal;
    private String attendancePresent;
    private String attendanceAbsent;
    private int isToday;
    private String periodNumber;
    private String subjectTitle;
    private int attendanceState;
    private String subjectImageLink;
    private String subjectAbb;
    private int subjectHasImage;
    private int sessionId;
    private String lateBy;
    private String attendanceDate;

    private int dailyAttendanceState;
    private int rootLayout;
    private String headerTitle;

    AttendanceStudentLectureAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AttendanceStudentLectureAbstractModelItem) {
            AttendanceStudentLectureAbstractModelItem inItem = (AttendanceStudentLectureAbstractModelItem) inObject;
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

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public void setTeacherHasImage(int teacherHasImage) {
        this.teacherHasImage = teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public void setTeacherImageLink(String teacherImageLink) {
        this.teacherImageLink = teacherImageLink;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public void setTeacherAbb(String teacherAbb) {
        this.teacherAbb = teacherAbb;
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

    public int getIsToday() {
        return isToday;
    }

    public void setIsToday(int isToday) {
        this.isToday = isToday;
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

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public void setSubjectImageLink(String subjectImageLink) {
        this.subjectImageLink = subjectImageLink;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public void setSubjectAbb(String subjectAbb) {
        this.subjectAbb = subjectAbb;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public void setSubjectHasImage(int subjectHasImage) {
        this.subjectHasImage = subjectHasImage;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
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

    public String getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(String attendanceDate) {
        this.attendanceDate = attendanceDate;
    }
}