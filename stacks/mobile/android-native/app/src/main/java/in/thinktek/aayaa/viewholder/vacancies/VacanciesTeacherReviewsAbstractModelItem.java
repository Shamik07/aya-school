package in.thinktek.aayaa.viewholder.vacancies;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class VacanciesTeacherReviewsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private String vacanciesTeacherReviewHeaderType;
    private int rootLayout;
    private int vacanciesTeacherReviewAdapterPosition;

    private int guestTeacherReviewId;
    private String reviewTitle;
    private String reviewDescription;
    private int review;
    private String teacherName;
    private String teacherImageLink;
    private String hiredForThePostOf;

    private int reviewLeft;
    private String dateApproved;

    VacanciesTeacherReviewsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof VacanciesTeacherReviewsAbstractModelItem) {
            VacanciesTeacherReviewsAbstractModelItem inItem = (VacanciesTeacherReviewsAbstractModelItem) inObject;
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

    public String getVacanciesTeacherReviewHeaderType() {
        return vacanciesTeacherReviewHeaderType;
    }

    public void setVacanciesTeacherReviewHeaderType(String vacanciesTeacherReviewHeaderType) {
        this.vacanciesTeacherReviewHeaderType = vacanciesTeacherReviewHeaderType;
    }

    public int getVacanciesTeacherReviewAdapterPosition() {
        return vacanciesTeacherReviewAdapterPosition;
    }

    public void setVacanciesTeacherReviewAdapterPosition(int vacanciesTeacherReviewAdapterPosition) {
        this.vacanciesTeacherReviewAdapterPosition = vacanciesTeacherReviewAdapterPosition;
    }

    public int getGuestTeacherReviewId() {
        return guestTeacherReviewId;
    }

    public void setGuestTeacherReviewId(int guestTeacherReviewId) {
        this.guestTeacherReviewId = guestTeacherReviewId;
    }

    public String getReviewTitle() {
        return reviewTitle;
    }

    public void setReviewTitle(String reviewTitle) {
        this.reviewTitle = reviewTitle;
    }

    public String getReviewDescription() {
        return reviewDescription;
    }

    public void setReviewDescription(String reviewDescription) {
        this.reviewDescription = reviewDescription;
    }

    public int getReview() {
        return review;
    }

    public void setReview(int review) {
        this.review = review;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public void setTeacherImageLink(String teacherImageLink) {
        this.teacherImageLink = teacherImageLink;
    }

    public String getHiredForThePostOf() {
        return hiredForThePostOf;
    }

    public void setHiredForThePostOf(String hiredForThePostOf) {
        this.hiredForThePostOf = hiredForThePostOf;
    }

    public int getReviewLeft() {
        return reviewLeft;
    }

    public void setReviewLeft(int reviewLeft) {
        this.reviewLeft = reviewLeft;
    }

    public String getDateApproved() {
        return dateApproved;
    }

    public void setDateApproved(String dateApproved) {
        this.dateApproved = dateApproved;
    }
}