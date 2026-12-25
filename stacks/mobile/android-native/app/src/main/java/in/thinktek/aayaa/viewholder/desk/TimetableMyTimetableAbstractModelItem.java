package in.thinktek.aayaa.viewholder.desk;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class TimetableMyTimetableAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;

    private int timetableDailyId;

    private String teacherName;
    private int teacherHasImage;
    private String teacherImageLink;
    private String teacherAbb;

    private String subjectTitle;
    private int subjectHasImage;
    private String subjectImageLink;
    private String subjectAbb;

    private int isBreak;
    private String startTime;
    private String endTime;
    private String lectureNumber;
    private int lectureState;

    private int chapterSelected;
    private String chapterTitle;
    private String chapterNumber;

    private int isToday;

    private int sessionCreated;
    private int lectureSessionId;
    private String sessionTitle;

    private int classRoomSelected;
    private String classRoomTitle;
    private int classRoomHasImage;
    private String classRoomImageLink;
    private String classRoomAbb;

    private int isHoliday;
    private int holidayId;
    private String holidayTitle;
    private String holidayDescription;
    private int holidayHasImage;
    private String holidayImageLink;
    private String holidayFrom;
    private String holidayTo;

    private int timetableMyAdapterPosition;
    private String timetableMyHeaderType;

    private boolean noLecturesFound;

    TimetableMyTimetableAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof TimetableMyTimetableAbstractModelItem) {
            TimetableMyTimetableAbstractModelItem inItem = (TimetableMyTimetableAbstractModelItem) inObject;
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

    public int getLectureSessionId() {
        return lectureSessionId;
    }

    public void setLectureSessionId(int lectureSessionId) {
        this.lectureSessionId = lectureSessionId;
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

    public int getClassRoomHasImage() {
        return classRoomHasImage;
    }

    public void setClassRoomHasImage(int classRoomHasImage) {
        this.classRoomHasImage = classRoomHasImage;
    }

    public String getClassRoomImageLink() {
        return classRoomImageLink;
    }

    public void setClassRoomImageLink(String classRoomImageLink) {
        this.classRoomImageLink = classRoomImageLink;
    }

    public String getClassRoomAbb() {
        return classRoomAbb;
    }

    public void setClassRoomAbb(String classRoomAbb) {
        this.classRoomAbb = classRoomAbb;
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

    public String getHolidayFrom() {
        return holidayFrom;
    }

    public void setHolidayFrom(String holidayFrom) {
        this.holidayFrom = holidayFrom;
    }

    public String getHolidayTo() {
        return holidayTo;
    }

    public void setHolidayTo(String holidayTo) {
        this.holidayTo = holidayTo;
    }

    public int getTimetableMyAdapterPosition() {
        return timetableMyAdapterPosition;
    }

    public void setTimetableMyAdapterPosition(int timetableMyAdapterPosition) {
        this.timetableMyAdapterPosition = timetableMyAdapterPosition;
    }

    public String getTimetableMyHeaderType() {
        return timetableMyHeaderType;
    }

    public void setTimetableMyHeaderType(String timetableMyHeaderType) {
        this.timetableMyHeaderType = timetableMyHeaderType;
    }

    public boolean isNoLecturesFound() {
        return noLecturesFound;
    }

    public void setNoLecturesFound(boolean noLecturesFound) {
        this.noLecturesFound = noLecturesFound;
    }
}