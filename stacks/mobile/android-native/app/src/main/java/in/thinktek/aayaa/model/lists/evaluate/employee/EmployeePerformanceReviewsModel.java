package in.thinktek.aayaa.model.lists.evaluate.employee;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class EmployeePerformanceReviewsModel {
    @SerializedName("1")
    private final int employeePerformanceReviewId;
    @SerializedName("2")
    private final String userName;
    @SerializedName("3")
    private final int userHasImage;
    @SerializedName("4")
    private final String userImageLink;
    @SerializedName("5")
    private final String userAbb;
    @SerializedName("6")
    private final String userSubAccountType;
    @SerializedName("7")
    private final String userSupervisorName;
    @SerializedName("8")
    private final int userSupervisorHasImage;
    @SerializedName("9")
    private final String userSupervisorImageLink;
    @SerializedName("a")
    private final String userSupervisorAbb;
    @SerializedName("b")
    private final String userSupervisorSubAccountType;
    @SerializedName("c")
    private final String jobTitle;
    @SerializedName("d")
    private final String employeeMonthlyReviewTitle;
    @SerializedName("e")
    private final String reviewTitle;
    @SerializedName("f")
    private final int isSubmitted;
    @SerializedName("g")
    private final int attendanceAndPunctuality;
    @SerializedName("h")
    private final int communicationSkill;
    @SerializedName("i")
    private final int appearance;
    @SerializedName("j")
    private final int productivity;
    @SerializedName("k")
    private final int workQuantity;
    @SerializedName("l")
    private final int workQuality;
    @SerializedName("m")
    private final int workConsistency;
    @SerializedName("n")
    private final int knowledgeOfJob;
    @SerializedName("o")
    private final int attitude;
    @SerializedName("p")
    private final int judgement;
    @SerializedName("r")
    private final String reviewDate;
    @SerializedName("s")
    private final String reviewDateTag;
    @SerializedName("t")
    private final int attendanceTotal;
    @SerializedName("u")
    private final int attendancePresent;
    @SerializedName("v")
    private final int showScores;
    @SerializedName("w")
    private final String reviewDescription;

    public EmployeePerformanceReviewsModel(int employeePerformanceReviewId, String userName, int userHasImage,
                                           String userImageLink, String userAbb, String userSubAccountType,
                                           String userSupervisorName, int userSupervisorHasImage, String userSupervisorImageLink,
                                           String userSupervisorAbb, String userSupervisorSubAccountType, String jobTitle,
                                           String employeeMonthlyReviewTitle, String reviewTitle, int isSubmitted,
                                           int attendanceAndPunctuality, int communicationSkill, int appearance,
                                           int productivity, int workQuantity, int workQuality, int workConsistency,
                                           int knowledgeOfJob, int attitude, int judgement, String reviewDate,
                                           String reviewDateTag, int attendanceTotal, int attendancePresent,
                                           int showScores, String reviewDescription) {
        this.employeePerformanceReviewId = employeePerformanceReviewId;
        this.userName = userName;
        this.userHasImage = userHasImage;
        this.userImageLink = userImageLink;
        this.userAbb = userAbb;
        this.userSubAccountType = userSubAccountType;
        this.userSupervisorName = userSupervisorName;
        this.userSupervisorHasImage = userSupervisorHasImage;
        this.userSupervisorImageLink = userSupervisorImageLink;
        this.userSupervisorAbb = userSupervisorAbb;
        this.userSupervisorSubAccountType = userSupervisorSubAccountType;
        this.jobTitle = jobTitle;
        this.employeeMonthlyReviewTitle = employeeMonthlyReviewTitle;
        this.reviewTitle = reviewTitle;
        this.isSubmitted = isSubmitted;
        this.attendanceAndPunctuality = attendanceAndPunctuality;
        this.communicationSkill = communicationSkill;
        this.appearance = appearance;
        this.productivity = productivity;
        this.workQuantity = workQuantity;
        this.workQuality = workQuality;
        this.workConsistency = workConsistency;
        this.knowledgeOfJob = knowledgeOfJob;
        this.attitude = attitude;
        this.judgement = judgement;
        this.reviewDate = reviewDate;
        this.reviewDateTag = reviewDateTag;
        this.attendanceTotal = attendanceTotal;
        this.attendancePresent = attendancePresent;
        this.showScores = showScores;
        this.reviewDescription = reviewDescription;
    }

    public int getEmployeePerformanceReviewId() {
        return employeePerformanceReviewId;
    }

    public String getUserName() {
        return userName;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public String getUserSupervisorName() {
        return userSupervisorName;
    }

    public int getUserSupervisorHasImage() {
        return userSupervisorHasImage;
    }

    public String getUserSupervisorImageLink() {
        return userSupervisorImageLink;
    }

    public String getUserSupervisorAbb() {
        return userSupervisorAbb;
    }

    public String getUserSupervisorSubAccountType() {
        return userSupervisorSubAccountType;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public String getEmployeeMonthlyReviewTitle() {
        return employeeMonthlyReviewTitle;
    }

    public String getReviewTitle() {
        return reviewTitle;
    }

    public int getIsSubmitted() {
        return isSubmitted;
    }

    public int getAttendanceAndPunctuality() {
        return attendanceAndPunctuality;
    }

    public int getCommunicationSkill() {
        return communicationSkill;
    }

    public int getAppearance() {
        return appearance;
    }

    public int getProductivity() {
        return productivity;
    }

    public int getWorkQuantity() {
        return workQuantity;
    }

    public int getWorkQuality() {
        return workQuality;
    }

    public int getWorkConsistency() {
        return workConsistency;
    }

    public int getKnowledgeOfJob() {
        return knowledgeOfJob;
    }

    public int getAttitude() {
        return attitude;
    }

    public int getJudgement() {
        return judgement;
    }

    public String getReviewDate() {
        return reviewDate;
    }

    public String getReviewDateTag() {
        return reviewDateTag;
    }

    public int getAttendanceTotal() {
        return attendanceTotal;
    }

    public int getAttendancePresent() {
        return attendancePresent;
    }

    public int getShowScores() {
        return showScores;
    }

    public String getReviewDescription() {
        return reviewDescription;
    }
}