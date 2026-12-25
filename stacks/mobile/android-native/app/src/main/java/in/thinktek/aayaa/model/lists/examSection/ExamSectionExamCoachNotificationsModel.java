package in.thinktek.aayaa.model.lists.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamSectionExamCoachNotificationsModel {
    @SerializedName("1")
    private final int examCoachNotificationId;

    @SerializedName("2")
    private final String notificationTitle;

    @SerializedName("3")
    private final String examTitle;
    @SerializedName("4")
    private final String examAbb;
    @SerializedName("5")
    private final int examHasImage;
    @SerializedName("6")
    private final String examImageLink;

    @SerializedName("7")
    private final String subjectTitle;

    @SerializedName("8")
    private final String divisionName;
    @SerializedName("9")
    private final String divisionAbb;
    @SerializedName("a")
    private final int divisionHasImage;
    @SerializedName("b")
    private final String divisionImageLink;

    @SerializedName("c")
    private final String teacherName;
    @SerializedName("d")
    private final String teacherAbb;
    @SerializedName("e")
    private final int teacherHasImage;
    @SerializedName("f")
    private final String teacherImageLink;

    @SerializedName("g")
    private final String daysBeforeExam;
    @SerializedName("h")
    private final String notificationDate;
    @SerializedName("i")
    private final String notificationTime;
    @SerializedName("j")
    private final int notificationState;
    @SerializedName("l")
    private final String notificationMessage;

    @SerializedName("m")
    private final String subjectAbb;

    public ExamSectionExamCoachNotificationsModel(int examCoachNotificationId, String notificationTitle, String examTitle,
                                                  String examAbb, int examHasImage, String examImageLink,
                                                  String subjectTitle, String divisionName, String divisionAbb,
                                                  int divisionHasImage, String divisionImageLink, String teacherName,
                                                  String teacherAbb, int teacherHasImage, String teacherImageLink,
                                                  String daysBeforeExam, String notificationDate, String notificationTime,
                                                  int notificationState, String notificationMessage, String subjectAbb) {
        this.examCoachNotificationId = examCoachNotificationId;
        this.notificationTitle = notificationTitle;
        this.examTitle = examTitle;
        this.examAbb = examAbb;
        this.examHasImage = examHasImage;
        this.examImageLink = examImageLink;
        this.subjectTitle = subjectTitle;
        this.divisionName = divisionName;
        this.divisionAbb = divisionAbb;
        this.divisionHasImage = divisionHasImage;
        this.divisionImageLink = divisionImageLink;
        this.teacherName = teacherName;
        this.teacherAbb = teacherAbb;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.daysBeforeExam = daysBeforeExam;
        this.notificationDate = notificationDate;
        this.notificationTime = notificationTime;
        this.notificationState = notificationState;
        this.notificationMessage = notificationMessage;
        this.subjectAbb = subjectAbb;
    }

    public int getExamCoachNotificationId() {
        return examCoachNotificationId;
    }

    public String getNotificationTitle() {
        return notificationTitle;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public String getExamAbb() {
        return examAbb;
    }

    public int getExamHasImage() {
        return examHasImage;
    }

    public String getExamImageLink() {
        return examImageLink;
    }

    public String getSubjectTitle() {
        return subjectTitle;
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

    public String getDaysBeforeExam() {
        return daysBeforeExam;
    }

    public String getNotificationDate() {
        return notificationDate;
    }

    public String getNotificationTime() {
        return notificationTime;
    }

    public int getNotificationState() {
        return notificationState;
    }

    public String getNotificationMessage() {
        return notificationMessage;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }
}

