package in.thinktek.aayaa.viewholder.schoolUsers.teacher;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class TeacherSubjectsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int subjectId;
    private int teacherSubjectsRootLayout;
    private int teacherSubjectsAdapterPosition;
    private String subjectTitle;
    private int subjectHasImage;
    private String subjectImageLink;
    private String subjectAbb;
    private int teacherId;
    private View coordinatorLayout;

    TeacherSubjectsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof TeacherSubjectsAbstractModelItem) {
            TeacherSubjectsAbstractModelItem inItem = (TeacherSubjectsAbstractModelItem) inObject;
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

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public int getTeacherSubjectsRootLayout() {
        return teacherSubjectsRootLayout;
    }

    public void setTeacherSubjectsRootLayout(int teacherSubjectsRootLayout) {
        this.teacherSubjectsRootLayout = teacherSubjectsRootLayout;
    }

    public int getTeacherSubjectsAdapterPosition() {
        return teacherSubjectsAdapterPosition;
    }

    public void setTeacherSubjectsAdapterPosition(int teacherSubjectsAdapterPosition) {
        this.teacherSubjectsAdapterPosition = teacherSubjectsAdapterPosition;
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

    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}