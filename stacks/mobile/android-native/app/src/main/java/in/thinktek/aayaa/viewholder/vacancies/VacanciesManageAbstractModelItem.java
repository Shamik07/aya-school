package in.thinktek.aayaa.viewholder.vacancies;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class VacanciesManageAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private String vacancyHeaderType;
    private int rootLayout;
    private int vacanciesAdapterPosition;

    private int vacancyId;
    private String vacancyCreatedByName;
    private String vacancyCreatedByAbb;
    private int vacancyCreatedByHasImage;
    private String vacancyCreatedByImageLink;
    private String vacancyCircleColor;
    private String vacancyTitle;
    private String vacancyDescription;
    private String vacancyStreamCourseYearTag;
    private String vacancySubjectTitle;
    private String vacancySalaryTag;
    private String vacancyExpTag;
    private String vacancyTimeTag;
    private String vacancyNumberOfHours;
    private int vacancyHasImage;
    private String vacancyImageLink;
    private String vacancyNumberOfApplicants;
    private String vacancyDateCreated;
    private int isClosed;
    private String vacancyClosedByName;
    private String vacancyDateClosed;
    private View coordinatorLayout;

    VacanciesManageAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof VacanciesManageAbstractModelItem) {
            VacanciesManageAbstractModelItem inItem = (VacanciesManageAbstractModelItem) inObject;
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

    public String getVacancyHeaderType() {
        return vacancyHeaderType;
    }

    public void setVacancyHeaderType(String vacancyHeaderType) {
        this.vacancyHeaderType = vacancyHeaderType;
    }

    public int getVacanciesAdapterPosition() {
        return vacanciesAdapterPosition;
    }

    public void setVacanciesAdapterPosition(int vacanciesAdapterPosition) {
        this.vacanciesAdapterPosition = vacanciesAdapterPosition;
    }

    public int getVacancyId() {
        return vacancyId;
    }

    public void setVacancyId(int vacancyId) {
        this.vacancyId = vacancyId;
    }

    public String getVacancyCreatedByName() {
        return vacancyCreatedByName;
    }

    public void setVacancyCreatedByName(String vacancyCreatedByName) {
        this.vacancyCreatedByName = vacancyCreatedByName;
    }

    public String getVacancyCreatedByAbb() {
        return vacancyCreatedByAbb;
    }

    public void setVacancyCreatedByAbb(String vacancyCreatedByAbb) {
        this.vacancyCreatedByAbb = vacancyCreatedByAbb;
    }

    public int getVacancyCreatedByHasImage() {
        return vacancyCreatedByHasImage;
    }

    public void setVacancyCreatedByHasImage(int vacancyCreatedByHasImage) {
        this.vacancyCreatedByHasImage = vacancyCreatedByHasImage;
    }

    public String getVacancyCreatedByImageLink() {
        return vacancyCreatedByImageLink;
    }

    public void setVacancyCreatedByImageLink(String vacancyCreatedByImageLink) {
        this.vacancyCreatedByImageLink = vacancyCreatedByImageLink;
    }

    public String getVacancyCircleColor() {
        return vacancyCircleColor;
    }

    public void setVacancyCircleColor(String vacancyCircleColor) {
        this.vacancyCircleColor = vacancyCircleColor;
    }

    public String getVacancyTitle() {
        return vacancyTitle;
    }

    public void setVacancyTitle(String vacancyTitle) {
        this.vacancyTitle = vacancyTitle;
    }

    public String getVacancyDescription() {
        return vacancyDescription;
    }

    public void setVacancyDescription(String vacancyDescription) {
        this.vacancyDescription = vacancyDescription;
    }

    public String getVacancyStreamCourseYearTag() {
        return vacancyStreamCourseYearTag;
    }

    public void setVacancyStreamCourseYearTag(String vacancyStreamCourseYearTag) {
        this.vacancyStreamCourseYearTag = vacancyStreamCourseYearTag;
    }

    public String getVacancySubjectTitle() {
        return vacancySubjectTitle;
    }

    public void setVacancySubjectTitle(String vacancySubjectTitle) {
        this.vacancySubjectTitle = vacancySubjectTitle;
    }

    public String getVacancySalaryTag() {
        return vacancySalaryTag;
    }

    public void setVacancySalaryTag(String vacancySalaryTag) {
        this.vacancySalaryTag = vacancySalaryTag;
    }

    public String getVacancyExpTag() {
        return vacancyExpTag;
    }

    public void setVacancyExpTag(String vacancyExpTag) {
        this.vacancyExpTag = vacancyExpTag;
    }

    public String getVacancyTimeTag() {
        return vacancyTimeTag;
    }

    public void setVacancyTimeTag(String vacancyTimeTag) {
        this.vacancyTimeTag = vacancyTimeTag;
    }

    public String getVacancyNumberOfHours() {
        return vacancyNumberOfHours;
    }

    public void setVacancyNumberOfHours(String vacancyNumberOfHours) {
        this.vacancyNumberOfHours = vacancyNumberOfHours;
    }

    public int getVacancyHasImage() {
        return vacancyHasImage;
    }

    public void setVacancyHasImage(int vacancyHasImage) {
        this.vacancyHasImage = vacancyHasImage;
    }

    public String getVacancyImageLink() {
        return vacancyImageLink;
    }

    public void setVacancyImageLink(String vacancyImageLink) {
        this.vacancyImageLink = vacancyImageLink;
    }

    public String getVacancyNumberOfApplicants() {
        return vacancyNumberOfApplicants;
    }

    public void setVacancyNumberOfApplicants(String vacancyNumberOfApplicants) {
        this.vacancyNumberOfApplicants = vacancyNumberOfApplicants;
    }

    public String getVacancyDateCreated() {
        return vacancyDateCreated;
    }

    public void setVacancyDateCreated(String vacancyDateCreated) {
        this.vacancyDateCreated = vacancyDateCreated;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public void setIsClosed(int isClosed) {
        this.isClosed = isClosed;
    }

    public String getVacancyClosedByName() {
        return vacancyClosedByName;
    }

    public void setVacancyClosedByName(String vacancyClosedByName) {
        this.vacancyClosedByName = vacancyClosedByName;
    }

    public String getVacancyDateClosed() {
        return vacancyDateClosed;
    }

    public void setVacancyDateClosed(String vacancyDateClosed) {
        this.vacancyDateClosed = vacancyDateClosed;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}