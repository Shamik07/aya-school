package in.thinktek.aayaa.model.lists.vacancy;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacanciesPostModel {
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

    public VacanciesPostModel(int vacanciesId, String vacanciesTitle, int vacanciesHasPic,
                              String vacanciesPic, String vacanciesExperienceNeeded,
                              String vacanciesNumberOfReplies, String vacanciesSalaryRange,
                              String vacanciesDescription, String vacanciesSubjectName,
                              String streamCourseYearTag, String vacancyTimeRange,
                              String vacancyNumberOfHours, String vacancyDateCreated,
                              String vacancyCreatedBy, int isClosed, String vacancyClosedBy,
                              String vacancyDateClosed) {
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
}
