package in.thinktek.aayaa.model.lists.vacancy;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacanciesShortlistedModel {
    @SerializedName("1")
    private final int vacanciesReplyId;
    @SerializedName("2")
    private final String subjectName;
    @SerializedName("3")
    private final String userName;
    @SerializedName("4")
    private final String userPic;
    @SerializedName("5")
    private final String candidateLastJob;
    @SerializedName("6")
    private final String teachingExperience;
    @SerializedName("7")
    private final String highestQualification;
    @SerializedName("8")
    private final String dateOfBirth;
    @SerializedName("9")
    private final String age;
    @SerializedName("a")
    private final String bio;
    @SerializedName("b")
    private final String resumeLink;
    @SerializedName("c")
    private final String subjectExpYears;
    @SerializedName("d")
    private final int hasReviews;
    @SerializedName("e")
    private final int isInterview;
    @SerializedName("f")
    private final String interviewDate;
    @SerializedName("g")
    private final String interviewTime;
    @SerializedName("h")
    private final String interviewNumber;
    @SerializedName("i")
    private final int isDecline;
    @SerializedName("j")
    private final int isApproved;
    @SerializedName("k")
    private final String interviewDateTimeStamp;
    @SerializedName("l")
    private final long interviewDateTimeMicroSecond;
    @SerializedName("m")
    private final int candidateUserId;
    @SerializedName("n")
    private final int candidateJobProfileId;
    @SerializedName("o")
    private final int candidateHasResume;

    public VacanciesShortlistedModel(int vacanciesReplyId, String subjectName, String userName,
                                     String userPic, String candidateLastJob, String teachingExperience,
                                     String highestQualification, String dateOfBirth, String age, String bio,
                                     String resumeLink, String subjectExpYears, int hasReviews, int isInterview,
                                     String interviewDate, String interviewTime, String interviewNumber, int isDecline,
                                     int isApproved, String interviewDateTimeStamp, long interviewDateTimeMicroSecond,
                                     int candidateUserId, int candidateJobProfileId, int candidateHasResume) {
        this.vacanciesReplyId = vacanciesReplyId;
        this.subjectName = subjectName;
        this.userName = userName;
        this.userPic = userPic;
        this.candidateLastJob = candidateLastJob;
        this.teachingExperience = teachingExperience;
        this.highestQualification = highestQualification;
        this.dateOfBirth = dateOfBirth;
        this.age = age;
        this.bio = bio;
        this.resumeLink = resumeLink;
        this.subjectExpYears = subjectExpYears;
        this.hasReviews = hasReviews;
        this.isInterview = isInterview;
        this.interviewDate = interviewDate;
        this.interviewTime = interviewTime;
        this.interviewNumber = interviewNumber;
        this.isDecline = isDecline;
        this.isApproved = isApproved;
        this.interviewDateTimeStamp = interviewDateTimeStamp;
        this.interviewDateTimeMicroSecond = interviewDateTimeMicroSecond;
        this.candidateUserId = candidateUserId;
        this.candidateJobProfileId = candidateJobProfileId;
        this.candidateHasResume = candidateHasResume;
    }

    public int getVacanciesReplyId() {
        return vacanciesReplyId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserPic() {
        return userPic;
    }

    public String getCandidateLastJob() {
        return candidateLastJob;
    }

    public String getTeachingExperience() {
        return teachingExperience;
    }

    public String getHighestQualification() {
        return highestQualification;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public String getAge() {
        return age;
    }

    public String getBio() {
        return bio;
    }

    public String getResumeLink() {
        return resumeLink;
    }

    public String getSubjectExpYears() {
        return subjectExpYears;
    }

    public int getHasReviews() {
        return hasReviews;
    }

    public int getIsInterview() {
        return isInterview;
    }

    public String getInterviewDate() {
        return interviewDate;
    }

    public String getInterviewTime() {
        return interviewTime;
    }

    public String getInterviewNumber() {
        return interviewNumber;
    }

    public int getIsDecline() {
        return isDecline;
    }

    public int getIsApproved() {
        return isApproved;
    }

    public String getInterviewDateTimeStamp() {
        return interviewDateTimeStamp;
    }

    public long getInterviewDateTimeMicroSecond() {
        return interviewDateTimeMicroSecond;
    }

    public int getCandidateUserId() {
        return candidateUserId;
    }

    public int getCandidateJobProfileId() {
        return candidateJobProfileId;
    }

    public int getCandidateHasResume() {
        return candidateHasResume;
    }
}
