package in.thinktek.aayaa.model.individual.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualSessionModel {
    @SerializedName("1")
    private final int sessionId;
    @SerializedName("2")
    private final int isDeleted;

    @SerializedName("3")
    private final int schoolId;
    @SerializedName("4")
    private final String schoolName;
    @SerializedName("5")
    private final String schoolAbb;
    @SerializedName("6")
    private final int schoolHasImage;
    @SerializedName("7")
    private final String schoolImageLink;

    @SerializedName("8")
    private final String classroomTitle;
    @SerializedName("9")
    private final int classroomHasImage;
    @SerializedName("a")
    private final String classroomImageLink;
    @SerializedName("b")
    private final String classroomAbb;

    @SerializedName("c")
    private final String subjectTitle;
    @SerializedName("d")
    private final int subjectHasImage;
    @SerializedName("e")
    private final String subjectImageLink;
    @SerializedName("f")
    private final String subjectAbb;

    @SerializedName("g")
    private final String divisionName;
    @SerializedName("h")
    private final int divisionHasImage;
    @SerializedName("i")
    private final String divisionImageLink;
    @SerializedName("j")
    private final String divisionAbb;

    @SerializedName("k")
    private final String teacherName;
    @SerializedName("l")
    private final int teacherHasImage;
    @SerializedName("m")
    private final String teacherImageLink;
    @SerializedName("n")
    private final String teacherAbb;
    @SerializedName("o")
    private final String teacherUserSubAccountType;

    @SerializedName("p")
    private final String sessionDate;
    @SerializedName("q")
    private final int sessionNumber;
    @SerializedName("r")
    private final String sessionTitle;
    @SerializedName("s")
    private final String sessionDescription;

    @SerializedName("t")
    private final int isClosed;
    @SerializedName("u")
    private final int activateSessionChat;
    @SerializedName("v")
    private final String sessionChatRoom;
    @SerializedName("w")
    private final int sessionCreated;

    @SerializedName("x")
    private final int chapterId;
    @SerializedName("y")
    private final String chapterName;
    @SerializedName("z")
    private final String chapterPosition;

    @SerializedName("a8")
    private final int lectureIsInProcess;
    @SerializedName("a9")
    private final int lectureIsOver;
    @SerializedName("b1")
    private final int startTimeMilli;
    @SerializedName("b2")
    private final String lectureTimeStamp;
    @SerializedName("b3")
    private final String classroomFloor;

    @SerializedName("b4")
    private final int subjectId;
    @SerializedName("b5")
    private final int hasPopQuiz;
    @SerializedName("b6")
    private final int quizIsActive;

    @SerializedName("b7")
    private final int hasVideoLecture;
    @SerializedName("b8")
    private final int hasVideoLectureQuiz;
    @SerializedName("b9")
    private final int numberOfQuestionsVideoLectureQuiz;

    @SerializedName("c1")
    private final int divisionHasVideoLectureQuizGroups;

    @SerializedName("c2")
    private final int videoLectureStatus;
    @SerializedName("c3")
    private final int videoLectureQuizStatus;


    public IndividualSessionModel(int sessionId, int isDeleted, int schoolId,
                                  String schoolName, String schoolAbb, int schoolHasImage,
                                  String schoolImageLink, String classroomTitle, int classroomHasImage,
                                  String classroomImageLink, String classroomAbb, String subjectTitle,
                                  int subjectHasImage, String subjectImageLink, String subjectAbb,
                                  String divisionName, int divisionHasImage, String divisionImageLink,
                                  String divisionAbb, String teacherName, int teacherHasImage,
                                  String teacherImageLink, String teacherAbb,
                                  String teacherUserSubAccountType, String sessionDate,
                                  int sessionNumber, String sessionTitle, String sessionDescription,
                                  int isClosed, int activateSessionChat, String sessionChatRoom,
                                  int sessionCreated, int chapterId, String chapterName,
                                  String chapterPosition, int lectureIsInProcess, int lectureIsOver,
                                  int startTimeMilli, String lectureTimeStamp, String classroomFloor,
                                  int subjectId, int hasPopQuiz, int quizIsActive,
                                  int hasVideoLecture, int hasVideoLectureQuiz, int numberOfQuestionsVideoLectureQuiz,
                                  int divisionHasVideoLectureQuizGroups, int videoLectureStatus,
                                  int videoLectureQuizStatus) {
        this.sessionId = sessionId;
        this.isDeleted = isDeleted;
        this.schoolId = schoolId;
        this.schoolName = schoolName;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.classroomTitle = classroomTitle;
        this.classroomHasImage = classroomHasImage;
        this.classroomImageLink = classroomImageLink;
        this.classroomAbb = classroomAbb;
        this.subjectTitle = subjectTitle;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
        this.divisionName = divisionName;
        this.divisionHasImage = divisionHasImage;
        this.divisionImageLink = divisionImageLink;
        this.divisionAbb = divisionAbb;
        this.teacherName = teacherName;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.teacherAbb = teacherAbb;
        this.teacherUserSubAccountType = teacherUserSubAccountType;
        this.sessionDate = sessionDate;
        this.sessionNumber = sessionNumber;
        this.sessionTitle = sessionTitle;
        this.sessionDescription = sessionDescription;
        this.isClosed = isClosed;
        this.activateSessionChat = activateSessionChat;
        this.sessionChatRoom = sessionChatRoom;
        this.sessionCreated = sessionCreated;
        this.chapterId = chapterId;
        this.chapterName = chapterName;
        this.chapterPosition = chapterPosition;
        this.lectureIsInProcess = lectureIsInProcess;
        this.lectureIsOver = lectureIsOver;
        this.startTimeMilli = startTimeMilli;
        this.lectureTimeStamp = lectureTimeStamp;
        this.classroomFloor = classroomFloor;
        this.subjectId = subjectId;
        this.hasPopQuiz = hasPopQuiz;
        this.quizIsActive = quizIsActive;
        this.hasVideoLecture = hasVideoLecture;
        this.hasVideoLectureQuiz = hasVideoLectureQuiz;
        this.numberOfQuestionsVideoLectureQuiz = numberOfQuestionsVideoLectureQuiz;
        this.divisionHasVideoLectureQuizGroups = divisionHasVideoLectureQuizGroups;
        this.videoLectureStatus = videoLectureStatus;
        this.videoLectureQuizStatus = videoLectureQuizStatus;
    }

    public int getSessionId() {
        return sessionId;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public String getClassroomTitle() {
        return classroomTitle;
    }

    public int getClassroomHasImage() {
        return classroomHasImage;
    }

    public String getClassroomImageLink() {
        return classroomImageLink;
    }

    public String getClassroomAbb() {
        return classroomAbb;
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

    public String getDivisionName() {
        return divisionName;
    }

    public int getDivisionHasImage() {
        return divisionHasImage;
    }

    public String getDivisionImageLink() {
        return divisionImageLink;
    }

    public String getDivisionAbb() {
        return divisionAbb;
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

    public String getTeacherUserSubAccountType() {
        return teacherUserSubAccountType;
    }

    public String getSessionDate() {
        return sessionDate;
    }

    public int getSessionNumber() {
        return sessionNumber;
    }

    public String getSessionTitle() {
        return sessionTitle;
    }

    public String getSessionDescription() {
        return sessionDescription;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public int getActivateSessionChat() {
        return activateSessionChat;
    }

    public String getSessionChatRoom() {
        return sessionChatRoom;
    }

    public int getSessionCreated() {
        return sessionCreated;
    }

    public int getChapterId() {
        return chapterId;
    }

    public String getChapterName() {
        return chapterName;
    }

    public String getChapterPosition() {
        return chapterPosition;
    }

    public int getLectureIsInProcess() {
        return lectureIsInProcess;
    }

    public int getLectureIsOver() {
        return lectureIsOver;
    }

    public int getStartTimeMilli() {
        return startTimeMilli;
    }

    public String getLectureTimeStamp() {
        return lectureTimeStamp;
    }

    public String getClassroomFloor() {
        return classroomFloor;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public int getHasPopQuiz() {
        return hasPopQuiz;
    }

    public int getQuizIsActive() {
        return quizIsActive;
    }

    public int getHasVideoLecture() {
        return hasVideoLecture;
    }

    public int getHasVideoLectureQuiz() {
        return hasVideoLectureQuiz;
    }

    public int getNumberOfQuestionsVideoLectureQuiz() {
        return numberOfQuestionsVideoLectureQuiz;
    }

    public int getDivisionHasVideoLectureQuizGroups() {
        return divisionHasVideoLectureQuizGroups;
    }

    public int getVideoLectureStatus() {
        return videoLectureStatus;
    }

    public int getVideoLectureQuizStatus() {
        return videoLectureQuizStatus;
    }
}
