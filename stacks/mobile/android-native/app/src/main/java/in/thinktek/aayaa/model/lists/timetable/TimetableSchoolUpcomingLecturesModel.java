package in.thinktek.aayaa.model.lists.timetable;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class TimetableSchoolUpcomingLecturesModel {
    @SerializedName("1")
    private final int timetableDailyId;

    @SerializedName("2")
    private final String teacherName;
    @SerializedName("3")
    private final int teacherHasImage;
    @SerializedName("4")
    private final String teacherImageLink;
    @SerializedName("5")
    private final String teacherAbb;

    @SerializedName("6")
    private final String subjectTitle;

    @SerializedName("7")
    private final int isBreak;
    @SerializedName("8")
    private final String startTime;
    @SerializedName("9")
    private final String endTime;
    @SerializedName("a")
    private final String lectureNumber;
    @SerializedName("b")
    private final int lectureState;

    @SerializedName("c")
    private final int chapterSelected;
    @SerializedName("d")
    private final String chapterTitle;
    @SerializedName("e")
    private final String chapterNumber;

    @SerializedName("f")
    private final int isToday;

    @SerializedName("g")
    private final int sessionCreated;
    @SerializedName("h")
    private final String sessionTitle;

    @SerializedName("i")
    private final int classRoomSelected;
    @SerializedName("j")
    private final String classRoomTitle;

    @SerializedName("k")
    private final String divisionName;
    @SerializedName("l")
    private final int sessionNumber;
    @SerializedName("m")
    private final String divisionAbb;

    @SerializedName("n")
    private final int hasVideoLecture;
    @SerializedName("o")
    private final int videoLectureStatus;

    public TimetableSchoolUpcomingLecturesModel(int timetableDailyId, String teacherName, int teacherHasImage,
                                                String teacherImageLink, String teacherAbb, String subjectTitle,
                                                int isBreak, String startTime, String endTime, String lectureNumber,
                                                int lectureState, int chapterSelected, String chapterTitle,
                                                String chapterNumber, int isToday, int sessionCreated,
                                                String sessionTitle, int classRoomSelected, String classRoomTitle,
                                                String divisionName, int sessionNumber, String divisionAbb,
                                                int hasVideoLecture, int videoLectureStatus
                                                ) {
        this.timetableDailyId = timetableDailyId;
        this.teacherName = teacherName;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.teacherAbb = teacherAbb;
        this.subjectTitle = subjectTitle;
        this.isBreak = isBreak;
        this.startTime = startTime;
        this.endTime = endTime;
        this.lectureNumber = lectureNumber;
        this.lectureState = lectureState;
        this.chapterSelected = chapterSelected;
        this.chapterTitle = chapterTitle;
        this.chapterNumber = chapterNumber;
        this.isToday = isToday;
        this.sessionCreated = sessionCreated;
        this.sessionTitle = sessionTitle;
        this.classRoomSelected = classRoomSelected;
        this.classRoomTitle = classRoomTitle;
        this.divisionName = divisionName;
        this.sessionNumber = sessionNumber;
        this.divisionAbb = divisionAbb;
        this.hasVideoLecture = hasVideoLecture;
        this.videoLectureStatus = videoLectureStatus;
    }

    public int getTimetableDailyId() {
        return timetableDailyId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public int getIsBreak() {
        return isBreak;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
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

    public String getChapterNumber() {
        return chapterNumber;
    }

    public int getIsToday() {
        return isToday;
    }

    public int getSessionCreated() {
        return sessionCreated;
    }

    public String getSessionTitle() {
        return sessionTitle;
    }

    public int getClassRoomSelected() {
        return classRoomSelected;
    }

    public String getClassRoomTitle() {
        return classRoomTitle;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public int getSessionNumber() {
        return sessionNumber;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }

    public int getHasVideoLecture() {
        return hasVideoLecture;
    }

    public int getVideoLectureStatus() {
        return videoLectureStatus;
    }
}
