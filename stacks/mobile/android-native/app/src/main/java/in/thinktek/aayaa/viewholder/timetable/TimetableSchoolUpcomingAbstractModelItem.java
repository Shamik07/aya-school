package in.thinktek.aayaa.viewholder.timetable;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class TimetableSchoolUpcomingAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;

    private int timetableDailyId;

    private String teacherName;
    private int teacherHasImage;
    private String teacherImageLink;
    private String teacherAbb;

    private String subjectTitle;

    private int isBreak;
    private String startTime;
    private String endTime;
    private String lectureNumber;
    private int lectureState;

    private int chapterSelected;
    private String chapterTitle;
    private String chapterNumber;

    private int isToday;

    private int sessionNumber;
    private int sessionCreated;
    private String sessionTitle;

    private int classRoomSelected;
    private String classRoomTitle;

    private String divisionName;
    private String divisionAbb;

    private boolean noLecturesFound;

    private int timetableUpcomingAdapterPosition;
    private String timetableUpcomingHeaderType;

    private int hasVideoLecture;
    private int videoLectureStatus;


    TimetableSchoolUpcomingAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof TimetableSchoolUpcomingAbstractModelItem) {
            TimetableSchoolUpcomingAbstractModelItem inItem = (TimetableSchoolUpcomingAbstractModelItem) inObject;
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

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getTimetableDailyId() {
        return timetableDailyId;
    }

    public void setTimetableDailyId(int timetableDailyId) {
        this.timetableDailyId = timetableDailyId;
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

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public int getIsBreak() {
        return isBreak;
    }

    public void setIsBreak(int isBreak) {
        this.isBreak = isBreak;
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

    public String getLectureNumber() {
        return lectureNumber;
    }

    public void setLectureNumber(String lectureNumber) {
        this.lectureNumber = lectureNumber;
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

    public String getChapterNumber() {
        return chapterNumber;
    }

    public void setChapterNumber(String chapterNumber) {
        this.chapterNumber = chapterNumber;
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

    public int getClassRoomSelected() {
        return classRoomSelected;
    }

    public void setClassRoomSelected(int classRoomSelected) {
        this.classRoomSelected = classRoomSelected;
    }

    public String getClassRoomTitle() {
        return classRoomTitle;
    }

    public void setClassRoomTitle(String classRoomTitle) {
        this.classRoomTitle = classRoomTitle;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public void setDivisionName(String divisionName) {
        this.divisionName = divisionName;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }

    public void setDivisionAbb(String divisionAbb) {
        this.divisionAbb = divisionAbb;
    }

    public int getTimetableUpcomingAdapterPosition() {
        return timetableUpcomingAdapterPosition;
    }

    public void setTimetableUpcomingAdapterPosition(int timetableUpcomingAdapterPosition) {
        this.timetableUpcomingAdapterPosition = timetableUpcomingAdapterPosition;
    }

    public String getTimetableUpcomingHeaderType() {
        return timetableUpcomingHeaderType;
    }

    public void setTimetableUpcomingHeaderType(String timetableUpcomingHeaderType) {
        this.timetableUpcomingHeaderType = timetableUpcomingHeaderType;
    }

    public int getSessionNumber() {
        return sessionNumber;
    }

    public void setSessionNumber(int sessionNumber) {
        this.sessionNumber = sessionNumber;
    }

    public boolean isNoLecturesFound() {
        return noLecturesFound;
    }

    public void setNoLecturesFound(boolean noLecturesFound) {
        this.noLecturesFound = noLecturesFound;
    }

    public int getHasVideoLecture() {
        return hasVideoLecture;
    }

    public void setHasVideoLecture(int hasVideoLecture) {
        this.hasVideoLecture = hasVideoLecture;
    }

    public int getVideoLectureStatus() {
        return videoLectureStatus;
    }

    public void setVideoLectureStatus(int videoLectureStatus) {
        this.videoLectureStatus = videoLectureStatus;
    }
}