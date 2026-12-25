package in.thinktek.aayaa.viewholder.schoolUsers.teacher;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class TeacherClassesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int schoolClassId;
    private int teacherClassesRootLayout;
    private int teacherClassesAdapterPosition;
    private String className;
    private int classHasImage;
    private String classImageLink;
    private String classAbb;
    private int teacherId;
    private View coordinatorLayout;

    TeacherClassesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof TeacherClassesAbstractModelItem) {
            TeacherClassesAbstractModelItem inItem = (TeacherClassesAbstractModelItem) inObject;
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

    public int getSchoolClassId() {
        return schoolClassId;
    }

    public void setSchoolClassId(int schoolClassId) {
        this.schoolClassId = schoolClassId;
    }

    public int getTeacherClassesRootLayout() {
        return teacherClassesRootLayout;
    }

    public void setTeacherClassesRootLayout(int teacherClassesRootLayout) {
        this.teacherClassesRootLayout = teacherClassesRootLayout;
    }

    public int getTeacherClassesAdapterPosition() {
        return teacherClassesAdapterPosition;
    }

    public void setTeacherClassesAdapterPosition(int teacherClassesAdapterPosition) {
        this.teacherClassesAdapterPosition = teacherClassesAdapterPosition;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public int getClassHasImage() {
        return classHasImage;
    }

    public void setClassHasImage(int classHasImage) {
        this.classHasImage = classHasImage;
    }

    public String getClassImageLink() {
        return classImageLink;
    }

    public void setClassImageLink(String classImageLink) {
        this.classImageLink = classImageLink;
    }

    public String getClassAbb() {
        return classAbb;
    }

    public void setClassAbb(String classAbb) {
        this.classAbb = classAbb;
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