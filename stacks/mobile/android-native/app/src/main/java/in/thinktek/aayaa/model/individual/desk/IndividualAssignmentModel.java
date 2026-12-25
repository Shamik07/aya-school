package in.thinktek.aayaa.model.individual.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualAssignmentModel {
    @SerializedName("1")
    private final int assignmentId;
    @SerializedName("2")
    private final String assignmentType;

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
    private final String title;
    @SerializedName("a")
    private final String description;
    @SerializedName("b")
    private final String link;
    @SerializedName("c")
    private final int isExpired;
    @SerializedName("d")
    private final int isSessionToSession;
    @SerializedName("e")
    private final int isClosed;

    @SerializedName("f")
    private final int eachStudentIsUnique;
    @SerializedName("g")
    private final int hasStudentOnlineSubmission;
    @SerializedName("h")
    private final int hasGrading;
    @SerializedName("i")
    private final int checkForPlagiarism;
    @SerializedName("j")
    private final int passingGrade;
    @SerializedName("k")
    private final int maxGrade;

    @SerializedName("l")
    private final int assignmentPaperUploaded;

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
    private final String assignmentStartDate;
    @SerializedName("s")
    private final String assignmentStartTime;
    @SerializedName("t")
    private final String assignmentExpiryDate;
    @SerializedName("u")
    private final String assignmentExpiryTime;

    @SerializedName("v")
    private final int schoolDivId;
    @SerializedName("w")
    private final String divisionName;
    @SerializedName("x")
    private final int divisionHasImage;
    @SerializedName("y")
    private final String divisionImageLink;
    @SerializedName("z")
    private final String divisionAbb;

    @SerializedName("a1")
    private final String createdByUserName;
    @SerializedName("a2")
    private final int createdByUserHasImage;
    @SerializedName("a3")
    private final String createdByUserImageLink;
    @SerializedName("a4")
    private final String createdByUserAbb;
    @SerializedName("a5")
    private final String createdByUserSubAccountType;

    @SerializedName("a6")
    private final String dateCreated;
    @SerializedName("a7")
    private final String dateModified;
    @SerializedName("a8")
    private final int isCreator;

    @SerializedName("a9")
    private final int fromSessionId;
    @SerializedName("b1")
    private final String fromSessionTitle;
    @SerializedName("b2")
    private final int fromSessionHasImage;
    @SerializedName("b3")
    private final String fromSessionImageLink;
    @SerializedName("b4")
    private final String fromSessionAbb;
    @SerializedName("b5")
    private final String fromSessionDescription;

    @SerializedName("b6")
    private final int toSessionId;
    @SerializedName("b7")
    private final String toSessionTitle;
    @SerializedName("b8")
    private final int toSessionHasImage;
    @SerializedName("b9")
    private final String toSessionImageLink;
    @SerializedName("c1")
    private final String toSessionAbb;
    @SerializedName("c2")
    private final String toSessionDescription;

    public IndividualAssignmentModel(int assignmentId, String assignmentType, String teacherName,
                                     String teacherUserSubAccountType, int teacherHasImage,
                                     String teacherImageLink, String teacherAbb, int isDeleted,
                                     String title, String description, String link, int isExpired,
                                     int isSessionToSession, int isClosed, int eachStudentIsUnique,
                                     int hasStudentOnlineSubmission, int hasGrading,
                                     int checkForPlagiarism, int passingGrade, int maxGrade,
                                     int assignmentPaperUploaded, int subjectId, String subjectTitle,
                                     int subjectHasImage, String subjectImageLink,
                                     String subjectAbb, String assignmentStartDate,
                                     String assignmentStartTime, String assignmentExpiryDate,
                                     String assignmentExpiryTime, int schoolDivId,
                                     String divisionName, int divisionHasImage,
                                     String divisionImageLink, String divisionAbb,
                                     String createdByUserName, int createdByUserHasImage,
                                     String createdByUserImageLink, String createdByUserAbb,
                                     String createdByUserSubAccountType, String dateCreated,
                                     String dateModified, int isCreator, int fromSessionId,
                                     String fromSessionTitle, int fromSessionHasImage,
                                     String fromSessionImageLink, String fromSessionAbb,
                                     String fromSessionDescription, int toSessionId,
                                     String toSessionTitle, int toSessionHasImage,
                                     String toSessionImageLink, String toSessionAbb,
                                     String toSessionDescription) {
        this.assignmentId = assignmentId;
        this.assignmentType = assignmentType;
        this.teacherName = teacherName;
        this.teacherUserSubAccountType = teacherUserSubAccountType;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.teacherAbb = teacherAbb;
        this.isDeleted = isDeleted;
        this.title = title;
        this.description = description;
        this.link = link;
        this.isExpired = isExpired;
        this.isSessionToSession = isSessionToSession;
        this.isClosed = isClosed;
        this.eachStudentIsUnique = eachStudentIsUnique;
        this.hasStudentOnlineSubmission = hasStudentOnlineSubmission;
        this.hasGrading = hasGrading;
        this.checkForPlagiarism = checkForPlagiarism;
        this.passingGrade = passingGrade;
        this.maxGrade = maxGrade;
        this.assignmentPaperUploaded = assignmentPaperUploaded;
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
        this.assignmentStartDate = assignmentStartDate;
        this.assignmentStartTime = assignmentStartTime;
        this.assignmentExpiryDate = assignmentExpiryDate;
        this.assignmentExpiryTime = assignmentExpiryTime;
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
        this.fromSessionId = fromSessionId;
        this.fromSessionTitle = fromSessionTitle;
        this.fromSessionHasImage = fromSessionHasImage;
        this.fromSessionImageLink = fromSessionImageLink;
        this.fromSessionAbb = fromSessionAbb;
        this.fromSessionDescription = fromSessionDescription;
        this.toSessionId = toSessionId;
        this.toSessionTitle = toSessionTitle;
        this.toSessionHasImage = toSessionHasImage;
        this.toSessionImageLink = toSessionImageLink;
        this.toSessionAbb = toSessionAbb;
        this.toSessionDescription = toSessionDescription;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public String getAssignmentType() {
        return assignmentType;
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

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getLink() {
        return link;
    }

    public int getIsExpired() {
        return isExpired;
    }

    public int getIsSessionToSession() {
        return isSessionToSession;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public int getEachStudentIsUnique() {
        return eachStudentIsUnique;
    }

    public int getHasStudentOnlineSubmission() {
        return hasStudentOnlineSubmission;
    }

    public int getHasGrading() {
        return hasGrading;
    }

    public int getCheckForPlagiarism() {
        return checkForPlagiarism;
    }

    public int getPassingGrade() {
        return passingGrade;
    }

    public int getMaxGrade() {
        return maxGrade;
    }

    public int getAssignmentPaperUploaded() {
        return assignmentPaperUploaded;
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

    public String getAssignmentStartDate() {
        return assignmentStartDate;
    }

    public String getAssignmentStartTime() {
        return assignmentStartTime;
    }

    public String getAssignmentExpiryDate() {
        return assignmentExpiryDate;
    }

    public String getAssignmentExpiryTime() {
        return assignmentExpiryTime;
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

    public int getFromSessionId() {
        return fromSessionId;
    }

    public String getFromSessionTitle() {
        return fromSessionTitle;
    }

    public int getFromSessionHasImage() {
        return fromSessionHasImage;
    }

    public String getFromSessionImageLink() {
        return fromSessionImageLink;
    }

    public String getFromSessionAbb() {
        return fromSessionAbb;
    }

    public String getFromSessionDescription() {
        return fromSessionDescription;
    }

    public int getToSessionId() {
        return toSessionId;
    }

    public String getToSessionTitle() {
        return toSessionTitle;
    }

    public int getToSessionHasImage() {
        return toSessionHasImage;
    }

    public String getToSessionImageLink() {
        return toSessionImageLink;
    }

    public String getToSessionAbb() {
        return toSessionAbb;
    }

    public String getToSessionDescription() {
        return toSessionDescription;
    }
}
