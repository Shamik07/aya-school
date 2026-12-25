package in.thinktek.aayaa.viewholder.timetable;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class TimetableTemplateAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int timeTableTemplateId;
    private int rootLayout;
    private String subjectTitle;
    private String subjectAbb;

    private String teacherName;
    private String teacherAbb;
    private int teacherHasImage;
    private String teacherImageLink;

    private String divisionName;
    private String divisionAbb;
    private int divisionHasImage;
    private String divisionImageLink;

    private int isBreak;
    private String classroomName;

    private String lectureStartTime;
    private String lectureEndTime;
    private String lectureNumber;
    private String lectureDuration;

    private String showTimetableFor;

    private int adapterPosition;
    private int classroomSelected;
    private int isBlankView;

    TimetableTemplateAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof TimetableTemplateAbstractModelItem) {
            TimetableTemplateAbstractModelItem inItem = (TimetableTemplateAbstractModelItem) inObject;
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

    public int getTimeTableTemplateId() {
        return timeTableTemplateId;
    }

    public void setTimeTableTemplateId(int timeTableTemplateId) {
        this.timeTableTemplateId = timeTableTemplateId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public void setSubjectAbb(String subjectAbb) {
        this.subjectAbb = subjectAbb;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public void setTeacherAbb(String teacherAbb) {
        this.teacherAbb = teacherAbb;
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

    public int getIsBreak() {
        return isBreak;
    }

    public void setIsBreak(int isBreak) {
        this.isBreak = isBreak;
    }

    public String getClassroomName() {
        return classroomName;
    }

    public void setClassroomName(String classroomName) {
        this.classroomName = classroomName;
    }

    public String getLectureStartTime() {
        return lectureStartTime;
    }

    public void setLectureStartTime(String lectureStartTime) {
        this.lectureStartTime = lectureStartTime;
    }

    public String getLectureEndTime() {
        return lectureEndTime;
    }

    public void setLectureEndTime(String lectureEndTime) {
        this.lectureEndTime = lectureEndTime;
    }

    public String getLectureNumber() {
        return lectureNumber;
    }

    public void setLectureNumber(String lectureNumber) {
        this.lectureNumber = lectureNumber;
    }

    public String getLectureDuration() {
        return lectureDuration;
    }

    public void setLectureDuration(String lectureDuration) {
        this.lectureDuration = lectureDuration;
    }

    public String getShowTimetableFor() {
        return showTimetableFor;
    }

    public void setShowTimetableFor(String showTimetableFor) {
        this.showTimetableFor = showTimetableFor;
    }

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public int getClassroomSelected() {
        return classroomSelected;
    }

    public void setClassroomSelected(int classroomSelected) {
        this.classroomSelected = classroomSelected;
    }

    public int getIsBlankView() {
        return isBlankView;
    }

    public void setIsBlankView(int isBlankView) {
        this.isBlankView = isBlankView;
    }
}