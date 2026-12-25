package in.thinktek.aayaa.model.individual.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualExamCoachNotificationModel {
    @SerializedName("1")
    private final int examId;
    @SerializedName("2")
    private final String notificationTitle;
    @SerializedName("3")
    private final int notificationSent;

    @SerializedName("4")
    private final String notificationExceptional;
    @SerializedName("5")
    private final String notificationHigh;
    @SerializedName("6")
    private final String notificationAboveAverage;
    @SerializedName("7")
    private final String notificationAverage;
    @SerializedName("8")
    private final String notificationBelowAverage;
    @SerializedName("9")
    private final String notificationLow;

    @SerializedName("a")
    private final int isDeleted;

    @SerializedName("b")
    private final String examTitle;
    @SerializedName("c")
    private final String examAbb;
    @SerializedName("d")
    private final int examHasImage;
    @SerializedName("e")
    private final String examImageLink;
    @SerializedName("f")
    private final String daysBeforeExam;

    @SerializedName("g")
    private final String notificationDate;
    @SerializedName("h")
    private final String notificationTime;

    @SerializedName("i")
    private final String createdByUserName;
    @SerializedName("j")
    private final int createdByUserHasImage;
    @SerializedName("k")
    private final String createdByUserImageLink;
    @SerializedName("l")
    private final String createdByUserAbb;
    @SerializedName("m")
    private final String createdByUserSubAccountType;

    @SerializedName("n")
    private final String dateCreated;
    @SerializedName("o")
    private final String dateModified;
    @SerializedName("p")
    private final int isCreator;

    public IndividualExamCoachNotificationModel(int examId, String notificationTitle, int notificationSent,
                                                String notificationExceptional, String notificationHigh,
                                                String notificationAboveAverage, String notificationAverage,
                                                String notificationBelowAverage, String notificationLow, int isDeleted,
                                                String examTitle, String examAbb, int examHasImage, String examImageLink,
                                                String daysBeforeExam, String notificationDate, String notificationTime,
                                                String createdByUserName, int createdByUserHasImage,
                                                String createdByUserImageLink, String createdByUserAbb,
                                                String createdByUserSubAccountType, String dateCreated,
                                                String dateModified, int isCreator) {
        this.examId = examId;
        this.notificationTitle = notificationTitle;
        this.notificationSent = notificationSent;
        this.notificationExceptional = notificationExceptional;
        this.notificationHigh = notificationHigh;
        this.notificationAboveAverage = notificationAboveAverage;
        this.notificationAverage = notificationAverage;
        this.notificationBelowAverage = notificationBelowAverage;
        this.notificationLow = notificationLow;
        this.isDeleted = isDeleted;
        this.examTitle = examTitle;
        this.examAbb = examAbb;
        this.examHasImage = examHasImage;
        this.examImageLink = examImageLink;
        this.daysBeforeExam = daysBeforeExam;
        this.notificationDate = notificationDate;
        this.notificationTime = notificationTime;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.isCreator = isCreator;
    }

    public int getExamId() {
        return examId;
    }

    public String getNotificationTitle() {
        return notificationTitle;
    }

    public int getNotificationSent() {
        return notificationSent;
    }

    public String getNotificationExceptional() {
        return notificationExceptional;
    }

    public String getNotificationHigh() {
        return notificationHigh;
    }

    public String getNotificationAboveAverage() {
        return notificationAboveAverage;
    }

    public String getNotificationAverage() {
        return notificationAverage;
    }

    public String getNotificationBelowAverage() {
        return notificationBelowAverage;
    }

    public String getNotificationLow() {
        return notificationLow;
    }

    public int getIsDeleted() {
        return isDeleted;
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

    public String getDaysBeforeExam() {
        return daysBeforeExam;
    }

    public String getNotificationDate() {
        return notificationDate;
    }

    public String getNotificationTime() {
        return notificationTime;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public int getIsCreator() {
        return isCreator;
    }
}
