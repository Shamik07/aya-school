package in.thinktek.aayaa.viewholder.evaluate.employee;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class EmployeePerformanceReviewAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int employeePerformanceReviewId;
    private String userName;
    private int userHasImage;
    private String userImageLink;
    private String userAbb;
    private String userSubAccountType;
    private String userSupervisorName;
    private int userSupervisorHasImage;
    private String userSupervisorImageLink;
    private String userSupervisorAbb;
    private String userSupervisorSubAccountType;
    private String jobTitle;
    private String employeeMonthlyReviewTitle;
    private String reviewTitle;
    private int isSubmitted;
    private int attendanceAndPunctuality;
    private int communicationSkill;
    private int appearance;
    private int productivity;
    private int workQuantity;
    private int workQuality;
    private int workConsistency;
    private int knowledgeOfJob;
    private int attitude;
    private int judgement;
    private String reviewDate;
    private String reviewDateTag;
    private int attendanceTotal;
    private int attendancePresent;
    private int showScores;
    private String reviewDescription;

    private int isSupervisor;

    private String headerTitle;

    EmployeePerformanceReviewAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof EmployeePerformanceReviewAbstractModelItem) {
            EmployeePerformanceReviewAbstractModelItem inItem = (EmployeePerformanceReviewAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public int getEmployeePerformanceReviewId() {
        return employeePerformanceReviewId;
    }

    public void setEmployeePerformanceReviewId(int employeePerformanceReviewId) {
        this.employeePerformanceReviewId = employeePerformanceReviewId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public void setUserHasImage(int userHasImage) {
        this.userHasImage = userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public void setUserImageLink(String userImageLink) {
        this.userImageLink = userImageLink;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public void setUserAbb(String userAbb) {
        this.userAbb = userAbb;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public void setUserSubAccountType(String userSubAccountType) {
        this.userSubAccountType = userSubAccountType;
    }

    public String getUserSupervisorName() {
        return userSupervisorName;
    }

    public void setUserSupervisorName(String userSupervisorName) {
        this.userSupervisorName = userSupervisorName;
    }

    public int getUserSupervisorHasImage() {
        return userSupervisorHasImage;
    }

    public void setUserSupervisorHasImage(int userSupervisorHasImage) {
        this.userSupervisorHasImage = userSupervisorHasImage;
    }

    public String getUserSupervisorImageLink() {
        return userSupervisorImageLink;
    }

    public void setUserSupervisorImageLink(String userSupervisorImageLink) {
        this.userSupervisorImageLink = userSupervisorImageLink;
    }

    public String getUserSupervisorAbb() {
        return userSupervisorAbb;
    }

    public void setUserSupervisorAbb(String userSupervisorAbb) {
        this.userSupervisorAbb = userSupervisorAbb;
    }

    public String getUserSupervisorSubAccountType() {
        return userSupervisorSubAccountType;
    }

    public void setUserSupervisorSubAccountType(String userSupervisorSubAccountType) {
        this.userSupervisorSubAccountType = userSupervisorSubAccountType;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getEmployeeMonthlyReviewTitle() {
        return employeeMonthlyReviewTitle;
    }

    public void setEmployeeMonthlyReviewTitle(String employeeMonthlyReviewTitle) {
        this.employeeMonthlyReviewTitle = employeeMonthlyReviewTitle;
    }

    public String getReviewTitle() {
        return reviewTitle;
    }

    public void setReviewTitle(String reviewTitle) {
        this.reviewTitle = reviewTitle;
    }

    public int getIsSubmitted() {
        return isSubmitted;
    }

    public void setIsSubmitted(int isSubmitted) {
        this.isSubmitted = isSubmitted;
    }

    public int getAttendanceAndPunctuality() {
        return attendanceAndPunctuality;
    }

    public void setAttendanceAndPunctuality(int attendanceAndPunctuality) {
        this.attendanceAndPunctuality = attendanceAndPunctuality;
    }

    public int getCommunicationSkill() {
        return communicationSkill;
    }

    public void setCommunicationSkill(int communicationSkill) {
        this.communicationSkill = communicationSkill;
    }

    public int getAppearance() {
        return appearance;
    }

    public void setAppearance(int appearance) {
        this.appearance = appearance;
    }

    public int getProductivity() {
        return productivity;
    }

    public void setProductivity(int productivity) {
        this.productivity = productivity;
    }

    public int getWorkQuantity() {
        return workQuantity;
    }

    public void setWorkQuantity(int workQuantity) {
        this.workQuantity = workQuantity;
    }

    public int getWorkQuality() {
        return workQuality;
    }

    public void setWorkQuality(int workQuality) {
        this.workQuality = workQuality;
    }

    public int getWorkConsistency() {
        return workConsistency;
    }

    public void setWorkConsistency(int workConsistency) {
        this.workConsistency = workConsistency;
    }

    public int getKnowledgeOfJob() {
        return knowledgeOfJob;
    }

    public void setKnowledgeOfJob(int knowledgeOfJob) {
        this.knowledgeOfJob = knowledgeOfJob;
    }

    public int getAttitude() {
        return attitude;
    }

    public void setAttitude(int attitude) {
        this.attitude = attitude;
    }

    public int getJudgement() {
        return judgement;
    }

    public void setJudgement(int judgement) {
        this.judgement = judgement;
    }

    public String getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(String reviewDate) {
        this.reviewDate = reviewDate;
    }

    public String getReviewDateTag() {
        return reviewDateTag;
    }

    public void setReviewDateTag(String reviewDateTag) {
        this.reviewDateTag = reviewDateTag;
    }

    public int getAttendanceTotal() {
        return attendanceTotal;
    }

    public void setAttendanceTotal(int attendanceTotal) {
        this.attendanceTotal = attendanceTotal;
    }

    public int getAttendancePresent() {
        return attendancePresent;
    }

    public void setAttendancePresent(int attendancePresent) {
        this.attendancePresent = attendancePresent;
    }

    public int getShowScores() {
        return showScores;
    }

    public void setShowScores(int showScores) {
        this.showScores = showScores;
    }

    public String getReviewDescription() {
        return reviewDescription;
    }

    public void setReviewDescription(String reviewDescription) {
        this.reviewDescription = reviewDescription;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public int getIsSupervisor() {
        return isSupervisor;
    }

    public void setIsSupervisor(int isSupervisor) {
        this.isSupervisor = isSupervisor;
    }
}