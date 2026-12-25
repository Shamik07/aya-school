package in.thinktek.aayaa.viewholder.desk;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class LecturesMyAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int lectureMyRootLayout;

    private int sessionId;

    private String teacherDivisionName;
    private int teacherDivisionHasImage;
    private String teacherDivisionImageLink;
    private String teacherDivisionAbb;

    private String subjectTitle;
    private int subjectHasImage;
    private String subjectImageLink;
    private String subjectAbb;

    private String sessionNumber;
    private String startTime;
    private String endTime;
    private String periodNumber;
    private int lectureState;

    private int chapterSelected;
    private String chapterTitle;
    private String chapterPosition;

    private int isToday;

    private int sessionCreated;
    private String sessionTitle;
    private String sessionDescription;
    private int activateSessionChat;
    private String sessionDate;
    private int attendanceState;

    private String lectureMyHeaderTitle;

    LecturesMyAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof LecturesMyAbstractModelItem) {
            LecturesMyAbstractModelItem inItem = (LecturesMyAbstractModelItem) inObject;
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

    public int getLectureMyRootLayout() {
        return lectureMyRootLayout;
    }

    public void setLectureMyRootLayout(int lectureMyRootLayout) {
        this.lectureMyRootLayout = lectureMyRootLayout;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public String getTeacherDivisionName() {
        return teacherDivisionName;
    }

    public void setTeacherDivisionName(String teacherDivisionName) {
        this.teacherDivisionName = teacherDivisionName;
    }

    public int getTeacherDivisionHasImage() {
        return teacherDivisionHasImage;
    }

    public void setTeacherDivisionHasImage(int teacherDivisionHasImage) {
        this.teacherDivisionHasImage = teacherDivisionHasImage;
    }

    public String getTeacherDivisionImageLink() {
        return teacherDivisionImageLink;
    }

    public void setTeacherDivisionImageLink(String teacherDivisionImageLink) {
        this.teacherDivisionImageLink = teacherDivisionImageLink;
    }

    public String getTeacherDivisionAbb() {
        return teacherDivisionAbb;
    }

    public void setTeacherDivisionAbb(String teacherDivisionAbb) {
        this.teacherDivisionAbb = teacherDivisionAbb;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public void setSubjectHasImage(int subjectHasImage) {
        this.subjectHasImage = subjectHasImage;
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

    public String getSessionNumber() {
        return sessionNumber;
    }

    public void setSessionNumber(String sessionNumber) {
        this.sessionNumber = sessionNumber;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getPeriodNumber() {
        return periodNumber;
    }

    public void setPeriodNumber(String periodNumber) {
        this.periodNumber = periodNumber;
    }

    public int getLectureState() {
        return lectureState;
    }

    public void setLectureState(int lectureState) {
        this.lectureState = lectureState;
    }

    public int getChapterSelected() {
        return chapterSelected;
    }

    public void setChapterSelected(int chapterSelected) {
        this.chapterSelected = chapterSelected;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public void setChapterTitle(String chapterTitle) {
        this.chapterTitle = chapterTitle;
    }

    public String getChapterPosition() {
        return chapterPosition;
    }

    public void setChapterPosition(String chapterPosition) {
        this.chapterPosition = chapterPosition;
    }

    public int getIsToday() {
        return isToday;
    }

    public void setIsToday(int isToday) {
        this.isToday = isToday;
    }

    public int getSessionCreated() {
        return sessionCreated;
    }

    public void setSessionCreated(int sessionCreated) {
        this.sessionCreated = sessionCreated;
    }

    public String getSessionTitle() {
        return sessionTitle;
    }

    public void setSessionTitle(String sessionTitle) {
        this.sessionTitle = sessionTitle;
    }

    public String getSessionDescription() {
        return sessionDescription;
    }

    public void setSessionDescription(String sessionDescription) {
        this.sessionDescription = sessionDescription;
    }

    public int getActivateSessionChat() {
        return activateSessionChat;
    }

    public void setActivateSessionChat(int activateSessionChat) {
        this.activateSessionChat = activateSessionChat;
    }

    public String getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(String sessionDate) {
        this.sessionDate = sessionDate;
    }

    public String getLectureMyHeaderTitle() {
        return lectureMyHeaderTitle;
    }

    public void setLectureMyHeaderTitle(String lectureMyHeaderTitle) {
        this.lectureMyHeaderTitle = lectureMyHeaderTitle;
    }

    public int getAttendanceState() {
        return attendanceState;
    }

    public void setAttendanceState(int attendanceState) {
        this.attendanceState = attendanceState;
    }
}