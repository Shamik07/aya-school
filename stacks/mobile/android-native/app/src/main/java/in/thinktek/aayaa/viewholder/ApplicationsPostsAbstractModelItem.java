package in.thinktek.aayaa.viewholder;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ApplicationsPostsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private String applicationsPostsHeaderType;
    private int rootLayout;
    private int vacanciesAdapterPosition;

    private int vacanciesId;
    private String vacanciesTitle;
    private int vacanciesHasPic;
    private String vacanciesPic;
    private String vacanciesExperienceNeeded;
    private String vacanciesNumberOfReplies;
    private String vacanciesSalaryRange;
    private String vacanciesDescription;
    private String vacanciesSubjectName;
    private String streamCourseYearTag;
    private String vacancyTimeRange;
    private String vacancyNumberOfHours;
    private String vacancyDateCreated;
    private String vacancyCreatedBy;
    private int isClosed;
    private String vacancyClosedBy;
    private String vacancyDateClosed;
    private int isApproved;
    private int isRejected;
    private int isDecline;
    private int vacancyShortlistedInterviewNumber;
    private String interviewDateTimeStamp;
    private int interviewDateTimeMicroSecond;
    private String headerType;


    ApplicationsPostsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ApplicationsPostsAbstractModelItem) {
            ApplicationsPostsAbstractModelItem inItem = (ApplicationsPostsAbstractModelItem) inObject;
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

    public String getApplicationsPostsHeaderType() {
        return applicationsPostsHeaderType;
    }

    public void setApplicationsPostsHeaderType(String applicationsPostsHeaderType) {
        this.applicationsPostsHeaderType = applicationsPostsHeaderType;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getVacanciesAdapterPosition() {
        return vacanciesAdapterPosition;
    }

    public void setVacanciesAdapterPosition(int vacanciesAdapterPosition) {
        this.vacanciesAdapterPosition = vacanciesAdapterPosition;
    }

    public int getVacanciesId() {
        return vacanciesId;
    }

    public void setVacanciesId(int vacanciesId) {
        this.vacanciesId = vacanciesId;
    }

    public String getVacanciesTitle() {
        return vacanciesTitle;
    }

    public void setVacanciesTitle(String vacanciesTitle) {
        this.vacanciesTitle = vacanciesTitle;
    }

    public int getVacanciesHasPic() {
        return vacanciesHasPic;
    }

    public void setVacanciesHasPic(int vacanciesHasPic) {
        this.vacanciesHasPic = vacanciesHasPic;
    }

    public String getVacanciesPic() {
        return vacanciesPic;
    }

    public void setVacanciesPic(String vacanciesPic) {
        this.vacanciesPic = vacanciesPic;
    }

    public String getVacanciesExperienceNeeded() {
        return vacanciesExperienceNeeded;
    }

    public void setVacanciesExperienceNeeded(String vacanciesExperienceNeeded) {
        this.vacanciesExperienceNeeded = vacanciesExperienceNeeded;
    }

    public String getVacanciesNumberOfReplies() {
        return vacanciesNumberOfReplies;
    }

    public void setVacanciesNumberOfReplies(String vacanciesNumberOfReplies) {
        this.vacanciesNumberOfReplies = vacanciesNumberOfReplies;
    }

    public String getVacanciesSalaryRange() {
        return vacanciesSalaryRange;
    }

    public void setVacanciesSalaryRange(String vacanciesSalaryRange) {
        this.vacanciesSalaryRange = vacanciesSalaryRange;
    }

    public String getVacanciesDescription() {
        return vacanciesDescription;
    }

    public void setVacanciesDescription(String vacanciesDescription) {
        this.vacanciesDescription = vacanciesDescription;
    }

    public String getVacanciesSubjectName() {
        return vacanciesSubjectName;
    }

    public void setVacanciesSubjectName(String vacanciesSubjectName) {
        this.vacanciesSubjectName = vacanciesSubjectName;
    }

    public String getStreamCourseYearTag() {
        return streamCourseYearTag;
    }

    public void setStreamCourseYearTag(String streamCourseYearTag) {
        this.streamCourseYearTag = streamCourseYearTag;
    }

    public String getVacancyTimeRange() {
        return vacancyTimeRange;
    }

    public void setVacancyTimeRange(String vacancyTimeRange) {
        this.vacancyTimeRange = vacancyTimeRange;
    }

    public String getVacancyNumberOfHours() {
        return vacancyNumberOfHours;
    }

    public void setVacancyNumberOfHours(String vacancyNumberOfHours) {
        this.vacancyNumberOfHours = vacancyNumberOfHours;
    }

    public String getVacancyDateCreated() {
        return vacancyDateCreated;
    }

    public void setVacancyDateCreated(String vacancyDateCreated) {
        this.vacancyDateCreated = vacancyDateCreated;
    }

    public String getVacancyCreatedBy() {
        return vacancyCreatedBy;
    }

    public void setVacancyCreatedBy(String vacancyCreatedBy) {
        this.vacancyCreatedBy = vacancyCreatedBy;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public void setIsClosed(int isClosed) {
        this.isClosed = isClosed;
    }

    public String getVacancyClosedBy() {
        return vacancyClosedBy;
    }

    public void setVacancyClosedBy(String vacancyClosedBy) {
        this.vacancyClosedBy = vacancyClosedBy;
    }

    public String getVacancyDateClosed() {
        return vacancyDateClosed;
    }

    public void setVacancyDateClosed(String vacancyDateClosed) {
        this.vacancyDateClosed = vacancyDateClosed;
    }

    public int getIsApproved() {
        return isApproved;
    }

    public void setIsApproved(int isApproved) {
        this.isApproved = isApproved;
    }

    public int getIsRejected() {
        return isRejected;
    }

    public void setIsRejected(int isRejected) {
        this.isRejected = isRejected;
    }

    public int getIsDecline() {
        return isDecline;
    }

    public void setIsDecline(int isDecline) {
        this.isDecline = isDecline;
    }

    public int getVacancyShortlistedInterviewNumber() {
        return vacancyShortlistedInterviewNumber;
    }

    public void setVacancyShortlistedInterviewNumber(int vacancyShortlistedInterviewNumber) {
        this.vacancyShortlistedInterviewNumber = vacancyShortlistedInterviewNumber;
    }

    public String getInterviewDateTimeStamp() {
        return interviewDateTimeStamp;
    }

    public void setInterviewDateTimeStamp(String interviewDateTimeStamp) {
        this.interviewDateTimeStamp = interviewDateTimeStamp;
    }

    public int getInterviewDateTimeMicroSecond() {
        return interviewDateTimeMicroSecond;
    }

    public void setInterviewDateTimeMicroSecond(int interviewDateTimeMicroSecond) {
        this.interviewDateTimeMicroSecond = interviewDateTimeMicroSecond;
    }

    public String getHeaderType() {
        return headerType;
    }

    public void setHeaderType(String headerType) {
        this.headerType = headerType;
    }
}