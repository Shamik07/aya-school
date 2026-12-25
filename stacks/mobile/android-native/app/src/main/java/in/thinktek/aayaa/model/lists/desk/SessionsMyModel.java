package in.thinktek.aayaa.model.lists.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class SessionsMyModel {
    @SerializedName("1")
    private final int sessionId;

    @SerializedName("2")
    private final String teacherDivisionName;
    @SerializedName("3")
    private final int teacherDivisionHasImage;
    @SerializedName("4")
    private final String teacherDivisionImageLink;
    @SerializedName("5")
    private final String teacherDivisionAbb;

    @SerializedName("6")
    private final String subjectTitle;
    @SerializedName("7")
    private final int subjectHasImage;
    @SerializedName("8")
    private final String subjectImageLink;
    @SerializedName("9")
    private final String subjectAbb;

    @SerializedName("a")
    private final String sessionNumber;
    @SerializedName("b")
    private final String startTime;
    @SerializedName("c")
    private final String endTime;
    @SerializedName("d")
    private final String periodNumber;
    @SerializedName("e")
    private final int lectureState;

    @SerializedName("f")
    private final int chapterSelected;
    @SerializedName("g")
    private final String chapterTitle;
    @SerializedName("h")
    private final String chapterPosition;

    @SerializedName("i")
    private final int activateSessionChat;
    @SerializedName("j")
    private final int sessionCreated;
    @SerializedName("k")
    private final String sessionTitle;
    @SerializedName("l")
    private final String sessionDescription;
    @SerializedName("m")
    private final String sessionDate;

    @SerializedName("n")
    private final int isToday;
    @SerializedName("o")
    private final int attendanceState;

    public SessionsMyModel(int sessionId, String teacherDivisionName, int teacherDivisionHasImage,
                           String teacherDivisionImageLink, String teacherDivisionAbb, String subjectTitle,
                           int subjectHasImage, String subjectImageLink, String subjectAbb,
                           String sessionNumber, String startTime, String endTime,
                           String periodNumber, int lectureState, int chapterSelected,
                           String chapterTitle, String chapterPosition, int activateSessionChat,
                           int sessionCreated, String sessionTitle, String sessionDescription,
                           String sessionDate, int isToday, int attendanceState) {
        this.sessionId = sessionId;
        this.teacherDivisionName = teacherDivisionName;
        this.teacherDivisionHasImage = teacherDivisionHasImage;
        this.teacherDivisionImageLink = teacherDivisionImageLink;
        this.teacherDivisionAbb = teacherDivisionAbb;
        this.subjectTitle = subjectTitle;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
        this.sessionNumber = sessionNumber;
        this.startTime = startTime;
        this.endTime = endTime;
        this.periodNumber = periodNumber;
        this.lectureState = lectureState;
        this.chapterSelected = chapterSelected;
        this.chapterTitle = chapterTitle;
        this.chapterPosition = chapterPosition;
        this.activateSessionChat = activateSessionChat;
        this.sessionCreated = sessionCreated;
        this.sessionTitle = sessionTitle;
        this.sessionDescription = sessionDescription;
        this.sessionDate = sessionDate;
        this.isToday = isToday;
        this.attendanceState = attendanceState;
    }

    public int getSessionId() {
        return sessionId;
    }

    public String getTeacherDivisionName() {
        return teacherDivisionName;
    }

    public int getTeacherDivisionHasImage() {
        return teacherDivisionHasImage;
    }

    public String getTeacherDivisionImageLink() {
        return teacherDivisionImageLink;
    }

    public String getTeacherDivisionAbb() {
        return teacherDivisionAbb;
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

    public String getSessionNumber() {
        return sessionNumber;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getPeriodNumber() {
        return periodNumber;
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

    public int getActivateSessionChat() {
        return activateSessionChat;
    }

    public int getSessionCreated() {
        return sessionCreated;
    }

    public String getSessionTitle() {
        return sessionTitle;
    }

    public String getSessionDescription() {
        return sessionDescription;
    }

    public String getSessionDate() {
        return sessionDate;
    }

    public int getIsToday() {
        return isToday;
    }

    public int getAttendanceState() {
        return attendanceState;
    }
}
