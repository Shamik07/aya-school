package in.thinktek.aayaa.model.individual.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualExamModel {
    @SerializedName("1")
    private final int examId;
    @SerializedName("2")
    private final String examType;

    @SerializedName("3")
    private final String teacherName;
    @SerializedName("4")
    private final String teacherUserSubAccountType;
    @SerializedName("5")
    private final int teacherHasImage;
    @SerializedName("6")
    private final String teacherImageLink;
    @SerializedName("7")
    private final String teacherAbb;
    
    @SerializedName("8")
    private final int isDeleted;
    @SerializedName("9")
    private final int examConducted;

    @SerializedName("a")
    private final int examResultsUploaded;
    @SerializedName("b")
    private final int notificationSent;
    @SerializedName("c")
    private final int oneDayNotificationSent;

    @SerializedName("d")
    private final String examDate;
    @SerializedName("e")
    private final String startTime;
    @SerializedName("f")
    private final String endTime;

    @SerializedName("g")
    private final int maxMarks;
    @SerializedName("h")
    private final int passingMarks;

    @SerializedName("i")
    private final int questionPaperLinkUploaded;
    @SerializedName("j")
    private final String questionPaperLink;
    @SerializedName("k")
    private final int solutionPaperLinkUploaded;
    @SerializedName("l")
    private final String solutionPaperLink;

    @SerializedName("m")
    private final int subjectId;
    @SerializedName("n")
    private final String subjectTitle;
    @SerializedName("o")
    private final int subjectHasImage;
    @SerializedName("p")
    private final String subjectImageLink;
    @SerializedName("q")
    private final String subjectAbb;

    @SerializedName("r")
    private final int isPartOfMainExam;
    @SerializedName("s")
    private final int examMainId;
    @SerializedName("t")
    private final String examMainTitle;
    @SerializedName("u")
    private final int examMainHasImage;
    @SerializedName("v")
    private final String examMainImageLink;
    @SerializedName("w")
    private final String examMainAbb;

    @SerializedName("x")
    private final int schoolDivId;
    @SerializedName("y")
    private final String divisionName;
    @SerializedName("z")
    private final int divisionHasImage;
    @SerializedName("a1")
    private final String divisionImageLink;
    @SerializedName("a2")
    private final String divisionAbb;

    @SerializedName("a3")
    private final String createdByUserName;
    @SerializedName("a4")
    private final int createdByUserHasImage;
    @SerializedName("a5")
    private final String createdByUserImageLink;
    @SerializedName("a6")
    private final String createdByUserAbb;
    @SerializedName("a7")
    private final String createdByUserSubAccountType;
    @SerializedName("a8")
    private final String dateCreated;
    @SerializedName("a9")
    private final String dateModified;
    @SerializedName("b1")
    private final int isCreator;

    @SerializedName("b2")
    private final String examAbb;
    @SerializedName("b3")
    private final String examTitle;
    @SerializedName("b4")
    private final String description;
    @SerializedName("b5")
    private final int examHasImage;
    @SerializedName("b6")
    private final String examImageLink;

    @SerializedName("b7")
    private final int isPublic;
    @SerializedName("b8")
    private final int awardAchievements;
    @SerializedName("b9")
    private final int firstPoints;
    @SerializedName("c1")
    private final int secondPoints;
    @SerializedName("c2")
    private final int thirdPoints;

    @SerializedName("c3")
    private final int questionPaperIsSet;
    @SerializedName("c4")
    private final int hasOutSideQuestions;

    public IndividualExamModel(int examId, String examType, String teacherName,
                               String teacherUserSubAccountType, int teacherHasImage,
                               String teacherImageLink, String teacherAbb, int isDeleted,
                               int examConducted, int examResultsUploaded, int notificationSent,
                               int oneDayNotificationSent, String examDate, String startTime,
                               String endTime, int maxMarks, int passingMarks, int questionPaperLinkUploaded,
                               String questionPaperLink, int solutionPaperLinkUploaded,
                               String solutionPaperLink, int subjectId, String subjectTitle,
                               int subjectHasImage, String subjectImageLink, String subjectAbb,
                               int isPartOfMainExam, int examMainId, String examMainTitle,
                               int examMainHasImage, String examMainImageLink, String examMainAbb,
                               int schoolDivId, String divisionName, int divisionHasImage,
                               String divisionImageLink, String divisionAbb, String createdByUserName,
                               int createdByUserHasImage, String createdByUserImageLink,
                               String createdByUserAbb, String createdByUserSubAccountType,
                               String dateCreated, String dateModified, int isCreator, String examAbb,
                               String examTitle, String description, int examHasImage,
                               String examImageLink, int isPublic, int awardAchievements,
                               int firstPoints,  int secondPoints,  int thirdPoints,
                               int questionPaperIsSet, int hasOutSideQuestions) {
        this.examId = examId;
        this.examType = examType;
        this.teacherName = teacherName;
        this.teacherUserSubAccountType = teacherUserSubAccountType;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.teacherAbb = teacherAbb;
        this.isDeleted = isDeleted;
        this.examConducted = examConducted;
        this.examResultsUploaded = examResultsUploaded;
        this.notificationSent = notificationSent;
        this.oneDayNotificationSent = oneDayNotificationSent;
        this.examDate = examDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.maxMarks = maxMarks;
        this.passingMarks = passingMarks;
        this.questionPaperLinkUploaded = questionPaperLinkUploaded;
        this.questionPaperLink = questionPaperLink;
        this.solutionPaperLinkUploaded = solutionPaperLinkUploaded;
        this.solutionPaperLink = solutionPaperLink;
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
        this.isPartOfMainExam = isPartOfMainExam;
        this.examMainId = examMainId;
        this.examMainTitle = examMainTitle;
        this.examMainHasImage = examMainHasImage;
        this.examMainImageLink = examMainImageLink;
        this.examMainAbb = examMainAbb;
        this.schoolDivId = schoolDivId;
        this.divisionName = divisionName;
        this.divisionHasImage = divisionHasImage;
        this.divisionImageLink = divisionImageLink;
        this.divisionAbb = divisionAbb;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.isCreator = isCreator;
        this.examAbb = examAbb;
        this.examTitle = examTitle;
        this.description = description;
        this.examHasImage = examHasImage;
        this.examImageLink = examImageLink;
        this.isPublic = isPublic;
        this.awardAchievements = awardAchievements;
        this.firstPoints = firstPoints;
        this.secondPoints = secondPoints;
        this.thirdPoints = thirdPoints;
        this.questionPaperIsSet = questionPaperIsSet;
        this.hasOutSideQuestions = hasOutSideQuestions;
    }

    public int getExamId() {
        return examId;
    }

    public String getExamType() {
        return examType;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getTeacherUserSubAccountType() {
        return teacherUserSubAccountType;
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

    public int getIsDeleted() {
        return isDeleted;
    }

    public int getExamConducted() {
        return examConducted;
    }

    public int getExamResultsUploaded() {
        return examResultsUploaded;
    }

    public int getNotificationSent() {
        return notificationSent;
    }

    public int getOneDayNotificationSent() {
        return oneDayNotificationSent;
    }

    public String getExamDate() {
        return examDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public int getMaxMarks() {
        return maxMarks;
    }

    public int getPassingMarks() {
        return passingMarks;
    }

    public int getQuestionPaperLinkUploaded() {
        return questionPaperLinkUploaded;
    }

    public String getQuestionPaperLink() {
        return questionPaperLink;
    }

    public int getSolutionPaperLinkUploaded() {
        return solutionPaperLinkUploaded;
    }

    public String getSolutionPaperLink() {
        return solutionPaperLink;
    }

    public int getSubjectId() {
        return subjectId;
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

    public int getIsPartOfMainExam() {
        return isPartOfMainExam;
    }

    public int getExamMainId() {
        return examMainId;
    }

    public String getExamMainTitle() {
        return examMainTitle;
    }

    public int getExamMainHasImage() {
        return examMainHasImage;
    }

    public String getExamMainImageLink() {
        return examMainImageLink;
    }

    public String getExamMainAbb() {
        return examMainAbb;
    }

    public int getSchoolDivId() {
        return schoolDivId;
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

    public String getExamAbb() {
        return examAbb;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public String getDescription() {
        return description;
    }

    public int getExamHasImage() {
        return examHasImage;
    }

    public String getExamImageLink() {
        return examImageLink;
    }

    public int getIsPublic() {
        return isPublic;
    }

    public int getAwardAchievements() {
        return awardAchievements;
    }

    public int getFirstPoints() {
        return firstPoints;
    }

    public int getSecondPoints() {
        return secondPoints;
    }

    public int getThirdPoints() {
        return thirdPoints;
    }

    public int getQuestionPaperIsSet() {
        return questionPaperIsSet;
    }

    public int getHasOutSideQuestions() {
        return hasOutSideQuestions;
    }
}
