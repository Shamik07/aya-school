package in.thinktek.aayaa.model.lists.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class TimetableMyTimetableLecturesModel {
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
    private final int subjectHasImage;
    @SerializedName("8")
    private final String subjectImageLink;
    @SerializedName("9")
    private final String subjectAbb;

    @SerializedName("a")
    private final int isBreak;
    @SerializedName("b")
    private final String startTime;
    @SerializedName("c")
    private final String endTime;
    @SerializedName("d")
    private final String lectureNumber;
    @SerializedName("e")
    private final int lectureState;

    @SerializedName("f")
    private final int chapterSelected;
    @SerializedName("g")
    private final String chapterTitle;
    @SerializedName("h")
    private final String chapterNumber;

    @SerializedName("i")
    private final int isToday;

    @SerializedName("j")
    private final int sessionCreated;
    @SerializedName("k")
    private final int lectureSessionId;
    @SerializedName("l")
    private final String sessionTitle;

    @SerializedName("m")
    private final int classRoomSelected;
    @SerializedName("n")
    private final String classRoomTitle;
    @SerializedName("o")
    private final int classRoomHasImage;
    @SerializedName("p")
    private final String classRoomImageLink;
    @SerializedName("q")
    private final String classRoomAbb;

    public TimetableMyTimetableLecturesModel(int timetableDailyId, String teacherName,
                                             int teacherHasImage, String teacherImageLink,
                                             String teacherAbb, String subjectTitle, int subjectHasImage,
                                             String subjectImageLink, String subjectAbb, int isBreak,
                                             String startTime, String endTime, String lectureNumber,
                                             int lectureState, int chapterSelected, String chapterTitle,
                                             String chapterNumber, int isToday, int sessionCreated,
                                             int lectureSessionId, String sessionTitle, int classRoomSelected,
                                             String classRoomTitle, int classRoomHasImage, String classRoomImageLink,
                                             String classRoomAbb) {
        this.timetableDailyId = timetableDailyId;
        this.teacherName = teacherName;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.teacherAbb = teacherAbb;
        this.subjectTitle = subjectTitle;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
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
        this.lectureSessionId = lectureSessionId;
        this.sessionTitle = sessionTitle;
        this.classRoomSelected = classRoomSelected;
        this.classRoomTitle = classRoomTitle;
        this.classRoomHasImage = classRoomHasImage;
        this.classRoomImageLink = classRoomImageLink;
        this.classRoomAbb = classRoomAbb;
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

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public String getSubjectAbb() {
        return subjectAbb;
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

    public int getLectureSessionId() {
        return lectureSessionId;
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

    public int getClassRoomHasImage() {
        return classRoomHasImage;
    }

    public String getClassRoomImageLink() {
        return classRoomImageLink;
    }

    public String getClassRoomAbb() {
        return classRoomAbb;
    }
}
