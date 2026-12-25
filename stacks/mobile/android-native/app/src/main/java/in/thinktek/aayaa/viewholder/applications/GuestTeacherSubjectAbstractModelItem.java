package in.thinktek.aayaa.viewholder.applications;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class GuestTeacherSubjectAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int guestTeacherSubjectId;
    private int guestTeacherSubjectRootLayout;
    private int guestTeacherSubjectAdapterPosition;
    private String subjectTitle;
    private int subjectHasImage;
    private String subjectImageLink;
    private String subjectAbb;
    private int exp;
    private double salaryPerLecture;

    GuestTeacherSubjectAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof GuestTeacherSubjectAbstractModelItem) {
            GuestTeacherSubjectAbstractModelItem inItem = (GuestTeacherSubjectAbstractModelItem) inObject;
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

    public int getGuestTeacherSubjectId() {
        return guestTeacherSubjectId;
    }

    public void setGuestTeacherSubjectId(int guestTeacherSubjectId) {
        this.guestTeacherSubjectId = guestTeacherSubjectId;
    }

    public int getGuestTeacherSubjectRootLayout() {
        return guestTeacherSubjectRootLayout;
    }

    public void setGuestTeacherSubjectRootLayout(int guestTeacherSubjectRootLayout) {
        this.guestTeacherSubjectRootLayout = guestTeacherSubjectRootLayout;
    }

    public int getGuestTeacherSubjectAdapterPosition() {
        return guestTeacherSubjectAdapterPosition;
    }

    public void setGuestTeacherSubjectAdapterPosition(int guestTeacherSubjectAdapterPosition) {
        this.guestTeacherSubjectAdapterPosition = guestTeacherSubjectAdapterPosition;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public void setSubjectHasImage(int subjectHasImage) {
        this.subjectHasImage = subjectHasImage;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public void setSubjectImageLink(String subjectImageLink) {
        this.subjectImageLink = subjectImageLink;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public void setSubjectAbb(String subjectAbb) {
        this.subjectAbb = subjectAbb;
    }

    public int getExp() {
        return exp;
    }

    public void setExp(int exp) {
        this.exp = exp;
    }

    public double getSalaryPerLecture() {
        return salaryPerLecture;
    }

    public void setSalaryPerLecture(double salaryPerLecture) {
        this.salaryPerLecture = salaryPerLecture;
    }
}