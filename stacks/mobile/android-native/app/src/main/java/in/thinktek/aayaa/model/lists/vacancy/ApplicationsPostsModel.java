package in.thinktek.aayaa.model.lists.vacancy;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ApplicationsPostsModel {
    @SerializedName("1")
    private final int vacanciesId;
    @SerializedName("2")
    private final String vacanciesTitle;
    @SerializedName("3")
    private final int vacanciesHasPic;
    @SerializedName("4")
    private final String vacanciesPic;
    @SerializedName("5")
    private final String vacanciesExperienceNeeded;
    @SerializedName("6")
    private final String vacanciesNumberOfReplies;
    @SerializedName("7")
    private final String vacanciesSalaryRange;
    @SerializedName("8")
    private final String vacanciesDescription;
    @SerializedName("9")
    private final String vacanciesSubjectName;
    @SerializedName("a")
    private final String streamCourseYearTag;
    @SerializedName("b")
    private final String vacancyTimeRange;
    @SerializedName("c")
    private final String vacancyNumberOfHours;
    @SerializedName("d")
    private final String vacancyDateCreated;
    @SerializedName("e")
    private final String vacancyCreatedBy;
    @SerializedName("f")
    private final int isClosed;
    @SerializedName("g")
    private final String vacancyClosedBy;
    @SerializedName("h")
    private final String vacancyDateClosed;

    @SerializedName("i")
    private final int isApproved;
    @SerializedName("j")
    private final int isRejected;
    @SerializedName("k")
    private final int isDecline;
    @SerializedName("l")
    private final int vacancyShortlistedInterviewNumber;
    @SerializedName("m")
    private final String interviewDateTimeStamp;
    @SerializedName("n")
    private final int interviewDateTimeMicroSecond;
    @SerializedName("o")
    private final String headerType;

    public ApplicationsPostsModel(int vacanciesId, String vacanciesTitle, int vacanciesHasPic,
                                  String vacanciesPic, String vacanciesExperienceNeeded, String vacanciesNumberOfReplies,
                                  String vacanciesSalaryRange, String vacanciesDescription, String vacanciesSubjectName,
                                  String streamCourseYearTag, String vacancyTimeRange, String vacancyNumberOfHours,
                                  String vacancyDateCreated, String vacancyCreatedBy, int isClosed, String vacancyClosedBy,
                                  String vacancyDateClosed, int isApproved, int isRejected, int isDecline,
                                  int vacancyShortlistedInterviewNumber, String interviewDateTimeStamp,
                                  int interviewDateTimeMicroSecond, String headerType) {
        this.vacanciesId = vacanciesId;
        this.vacanciesTitle = vacanciesTitle;
        this.vacanciesHasPic = vacanciesHasPic;
        this.vacanciesPic = vacanciesPic;
        this.vacanciesExperienceNeeded = vacanciesExperienceNeeded;
        this.vacanciesNumberOfReplies = vacanciesNumberOfReplies;
        this.vacanciesSalaryRange = vacanciesSalaryRange;
        this.vacanciesDescription = vacanciesDescription;
        this.vacanciesSubjectName = vacanciesSubjectName;
        this.streamCourseYearTag = streamCourseYearTag;
        this.vacancyTimeRange = vacancyTimeRange;
        this.vacancyNumberOfHours = vacancyNumberOfHours;
        this.vacancyDateCreated = vacancyDateCreated;
        this.vacancyCreatedBy = vacancyCreatedBy;
        this.isClosed = isClosed;
        this.vacancyClosedBy = vacancyClosedBy;
        this.vacancyDateClosed = vacancyDateClosed;
        this.isApproved = isApproved;
        this.isRejected = isRejected;
        this.isDecline = isDecline;
        this.vacancyShortlistedInterviewNumber = vacancyShortlistedInterviewNumber;
        this.interviewDateTimeStamp = interviewDateTimeStamp;
        this.interviewDateTimeMicroSecond = interviewDateTimeMicroSecond;
        this.headerType = headerType;
    }

    public int getVacanciesId() {
        return vacanciesId;
    }

    public String getVacanciesTitle() {
        return vacanciesTitle;
    }

    public int getVacanciesHasPic() {
        return vacanciesHasPic;
    }

    public String getVacanciesPic() {
        return vacanciesPic;
    }

    public String getVacanciesExperienceNeeded() {
        return vacanciesExperienceNeeded;
    }

    public String getVacanciesNumberOfReplies() {
        return vacanciesNumberOfReplies;
    }

    public String getVacanciesSalaryRange() {
        return vacanciesSalaryRange;
    }

    public String getVacanciesDescription() {
        return vacanciesDescription;
    }

    public String getVacanciesSubjectName() {
        return vacanciesSubjectName;
    }

    public String getStreamCourseYearTag() {
        return streamCourseYearTag;
    }

    public String getVacancyTimeRange() {
        return vacancyTimeRange;
    }

    public String getVacancyNumberOfHours() {
        return vacancyNumberOfHours;
    }

    public String getVacancyDateCreated() {
        return vacancyDateCreated;
    }

    public String getVacancyCreatedBy() {
        return vacancyCreatedBy;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public String getVacancyClosedBy() {
        return vacancyClosedBy;
    }

    public String getVacancyDateClosed() {
        return vacancyDateClosed;
    }

    public int getIsApproved() {
        return isApproved;
    }

    public int getIsRejected() {
        return isRejected;
    }

    public int getIsDecline() {
        return isDecline;
    }

    public int getVacancyShortlistedInterviewNumber() {
        return vacancyShortlistedInterviewNumber;
    }

    public String getInterviewDateTimeStamp() {
        return interviewDateTimeStamp;
    }

    public int getInterviewDateTimeMicroSecond() {
        return interviewDateTimeMicroSecond;
    }

    public String getHeaderType() {
        return headerType;
    }
}
