package in.thinktek.aayaa.viewholder.vacancies;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class VacanciesRepliesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int vacanciesReplyId;

    private String subjectName;
    private String userName;
    private String userPic;
    private String candidateLastJob;
    private String teachingExperience;
    private String highestQualification;
    private String dateOfBirth;
    private String age;
    private String bio;
    private String resumeLink;
    private String subjectExpYears;
    private int hasReviews;
    private int candidateUserId;
    private int candidateJobProfileId;
    private int candidateHasResume;
    private View coordinatorLayout;

    private int vacanciesAdapterPosition;

    VacanciesRepliesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof VacanciesRepliesAbstractModelItem) {
            VacanciesRepliesAbstractModelItem inItem = (VacanciesRepliesAbstractModelItem) inObject;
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

    int getVacanciesReplyId() {
        return vacanciesReplyId;
    }

    public void setVacanciesReplyId(int vacanciesReplyId) {
        this.vacanciesReplyId = vacanciesReplyId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserPic() {
        return userPic;
    }

    public void setUserPic(String userPic) {
        this.userPic = userPic;
    }

    public String getCandidateLastJob() {
        return candidateLastJob;
    }

    public void setCandidateLastJob(String candidateLastJob) {
        this.candidateLastJob = candidateLastJob;
    }

    public String getTeachingExperience() {
        return teachingExperience;
    }

    public void setTeachingExperience(String teachingExperience) {
        this.teachingExperience = teachingExperience;
    }

    public String getHighestQualification() {
        return highestQualification;
    }

    public void setHighestQualification(String highestQualification) {
        this.highestQualification = highestQualification;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getResumeLink() {
        return resumeLink;
    }

    public void setResumeLink(String resumeLink) {
        this.resumeLink = resumeLink;
    }

    public String getSubjectExpYears() {
        return subjectExpYears;
    }

    public void setSubjectExpYears(String subjectExpYears) {
        this.subjectExpYears = subjectExpYears;
    }

    public int getHasReviews() {
        return hasReviews;
    }

    public void setHasReviews(int hasReviews) {
        this.hasReviews = hasReviews;
    }

    public int getVacanciesAdapterPosition() {
        return vacanciesAdapterPosition;
    }

    void setVacanciesAdapterPosition(int vacanciesAdapterPosition) {
        this.vacanciesAdapterPosition = vacanciesAdapterPosition;
    }


    public int getCandidateUserId() {
        return candidateUserId;
    }

    public void setCandidateUserId(int candidateUserId) {
        this.candidateUserId = candidateUserId;
    }

    public int getCandidateJobProfileId() {
        return candidateJobProfileId;
    }

    public void setCandidateJobProfileId(int candidateJobProfileId) {
        this.candidateJobProfileId = candidateJobProfileId;
    }

    public int getCandidateHasResume() {
        return candidateHasResume;
    }

    public void setCandidateHasResume(int candidateHasResume) {
        this.candidateHasResume = candidateHasResume;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}