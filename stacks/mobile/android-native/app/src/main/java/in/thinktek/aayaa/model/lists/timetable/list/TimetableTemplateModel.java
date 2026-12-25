package in.thinktek.aayaa.model.lists.timetable.list;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class TimetableTemplateModel {
    @SerializedName("1")
    private final int timeTableTemplateId;
    @SerializedName("2")
    public String subjectTitle;
    @SerializedName("3")
    private final String subjectAbb;
    
    @SerializedName("4")
    public String teacherName;
    @SerializedName("5")
    public String teacherAbb;
    @SerializedName("6")
    public int teacherHasImage;
    @SerializedName("7")
    public String teacherImageLink;

    @SerializedName("8")
    public String divisionName;
    @SerializedName("9")
    public String divisionAbb;
    @SerializedName("a")
    public int divisionHasImage;
    @SerializedName("b")
    public String divisionImageLink;

    @SerializedName("c")
    public int isBreak;
    @SerializedName("d")
    public int classroomSelected;
    @SerializedName("e")
    public String classroomName;
    
    @SerializedName("f")
    public String lectureStartTime;
    @SerializedName("g")
    public String lectureEndTime;
    @SerializedName("h")
    public String lectureNumber;
    @SerializedName("i")
    public String lectureDuration;

    public TimetableTemplateModel(int timeTableTemplateId, String subjectTitle, String subjectAbb,
                                  String teacherName, String teacherAbb, int teacherHasImage,
                                  String teacherImageLink, String divisionName, String divisionAbb,
                                  int divisionHasImage, String divisionImageLink, int isBreak,
                                  int classroomSelected, String classroomName, String lectureStartTime,
                                  String lectureEndTime, String lectureNumber, String lectureDuration) {
        this.timeTableTemplateId = timeTableTemplateId;
        this.subjectTitle = subjectTitle;
        this.subjectAbb = subjectAbb;
        this.teacherName = teacherName;
        this.teacherAbb = teacherAbb;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.divisionName = divisionName;
        this.divisionAbb = divisionAbb;
        this.divisionHasImage = divisionHasImage;
        this.divisionImageLink = divisionImageLink;
        this.isBreak = isBreak;
        this.classroomSelected = classroomSelected;
        this.classroomName = classroomName;
        this.lectureStartTime = lectureStartTime;
        this.lectureEndTime = lectureEndTime;
        this.lectureNumber = lectureNumber;
        this.lectureDuration = lectureDuration;
    }

    public int getTimeTableTemplateId() {
        return timeTableTemplateId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }

    public int getDivisionHasImage() {
        return divisionHasImage;
    }

    public String getDivisionImageLink() {
        return divisionImageLink;
    }

    public int getIsBreak() {
        return isBreak;
    }

    public int getClassroomSelected() {
        return classroomSelected;
    }

    public String getClassroomName() {
        return classroomName;
    }

    public String getLectureStartTime() {
        return lectureStartTime;
    }

    public String getLectureEndTime() {
        return lectureEndTime;
    }

    public String getLectureNumber() {
        return lectureNumber;
    }

    public String getLectureDuration() {
        return lectureDuration;
    }
}
