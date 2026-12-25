package in.thinktek.aayaa.model.lists.timetable.list;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class TimetableUpcomingModel {
    @SerializedName("1")
    public int timetableDailyId;

    @SerializedName("2")
    public String subjectTitle;
    @SerializedName("3")
    public String subjectAbb;

    @SerializedName("4")
    public String teacherName;
    @SerializedName("5")
    public String teacherAbb;
    @SerializedName("6")
    public int teacherHasImage;
    @SerializedName("7")
    public String teacherImageLink;

    @SerializedName("8")
    public int isBreak;
    @SerializedName("9")
    public String lectureStartTime;
    @SerializedName("a")
    public String lectureEndTime;
    @SerializedName("b")
    public String lectureNumber;
    @SerializedName("c")
    public int lectureState;

    @SerializedName("d")
    public int chapterSelected;
    @SerializedName("e")
    public String chapterTitle;
    @SerializedName("f")
    public String chapterPosition;

    @SerializedName("g")
    public int sessionCreated;
    @SerializedName("h")
    public String sessionTitle;
    @SerializedName("i")
    public String sessionNumber;

    @SerializedName("j")
    public int classroomSelected;
    @SerializedName("k")
    public String classroomName;

    @SerializedName("l")
    public String divisionName;
    @SerializedName("m")
    public String divisionAbb;
    @SerializedName("n")
    public int divisionHasImage;
    @SerializedName("o")
    public String divisionImageLink;

    public TimetableUpcomingModel(int timetableDailyId, String subjectTitle, String subjectAbb,
                                  String teacherName, String teacherAbb, int teacherHasImage,
                                  String teacherImageLink, int isBreak, String lectureStartTime,
                                  String lectureEndTime, String lectureNumber, int lectureState,
                                  int chapterSelected, String chapterTitle, String chapterPosition,
                                  int sessionCreated, String sessionTitle, String sessionNumber,
                                  int classroomSelected, String classroomName, String divisionName,
                                  String divisionAbb, int divisionHasImage, String divisionImageLink) {
        this.timetableDailyId = timetableDailyId;
        this.subjectTitle = subjectTitle;
        this.subjectAbb = subjectAbb;
        this.teacherName = teacherName;
        this.teacherAbb = teacherAbb;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.isBreak = isBreak;
        this.lectureStartTime = lectureStartTime;
        this.lectureEndTime = lectureEndTime;
        this.lectureNumber = lectureNumber;
        this.lectureState = lectureState;
        this.chapterSelected = chapterSelected;
        this.chapterTitle = chapterTitle;
        this.chapterPosition = chapterPosition;
        this.sessionCreated = sessionCreated;
        this.sessionTitle = sessionTitle;
        this.sessionNumber = sessionNumber;
        this.classroomSelected = classroomSelected;
        this.classroomName = classroomName;
        this.divisionName = divisionName;
        this.divisionAbb = divisionAbb;
        this.divisionHasImage = divisionHasImage;
        this.divisionImageLink = divisionImageLink;
    }

    public int getTimetableDailyId() {
        return timetableDailyId;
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

    public int getIsBreak() {
        return isBreak;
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

    public int getLectureState() {
        return lectureState;
    }

    public int getChapterSelected() {
        return chapterSelected;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public String getChapterPosition() {
        return chapterPosition;
    }

    public int getSessionCreated() {
        return sessionCreated;
    }

    public String getSessionTitle() {
        return sessionTitle;
    }

    public String getSessionNumber() {
        return sessionNumber;
    }

    public int getClassroomSelected() {
        return classroomSelected;
    }

    public String getClassroomName() {
        return classroomName;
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
}
