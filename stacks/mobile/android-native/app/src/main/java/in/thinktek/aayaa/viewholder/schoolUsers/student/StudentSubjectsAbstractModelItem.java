package in.thinktek.aayaa.viewholder.schoolUsers.student;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class StudentSubjectsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int studentSubjectsRootLayout;
    private int studentSubjectsAdapterPosition;
    private int subjectStudentId;
    private String subjectTitle;
    private int subjectIsOptional;
    private int subjectHasImage;
    private String subjectImageLink;
    private String subjectAbb;
    private int isDeleted;
    private View coordinatorLayout;

    StudentSubjectsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof StudentSubjectsAbstractModelItem) {
            StudentSubjectsAbstractModelItem inItem = (StudentSubjectsAbstractModelItem) inObject;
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

    public int getStudentSubjectsRootLayout() {
        return studentSubjectsRootLayout;
    }

    public void setStudentSubjectsRootLayout(int studentSubjectsRootLayout) {
        this.studentSubjectsRootLayout = studentSubjectsRootLayout;
    }

    public int getStudentSubjectsAdapterPosition() {
        return studentSubjectsAdapterPosition;
    }

    public void setStudentSubjectsAdapterPosition(int studentSubjectsAdapterPosition) {
        this.studentSubjectsAdapterPosition = studentSubjectsAdapterPosition;
    }

    public int getSubjectStudentId() {
        return subjectStudentId;
    }

    public void setSubjectStudentId(int subjectStudentId) {
        this.subjectStudentId = subjectStudentId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public int getSubjectIsOptional() {
        return subjectIsOptional;
    }

    public void setSubjectIsOptional(int subjectIsOptional) {
        this.subjectIsOptional = subjectIsOptional;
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

    public int getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(int isDeleted) {
        this.isDeleted = isDeleted;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}