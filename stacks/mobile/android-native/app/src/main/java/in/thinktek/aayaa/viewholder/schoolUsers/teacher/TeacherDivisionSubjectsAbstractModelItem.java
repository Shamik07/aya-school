package in.thinktek.aayaa.viewholder.schoolUsers.teacher;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class TeacherDivisionSubjectsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int subjectId;
    private int teacherDivisionSubjectsRootLayout;
    private int teacherDivisionSubjectsAdapterPosition;
    private String subjectTitle;
    private int subjectHasImage;
    private String subjectImageLink;
    private String subjectAbb;
    private int teacherId;
    private View coordinatorLayout;
    private int schoolDivId;
    private String divisionName;
    private String divisionAbb;
    private int divisionHasImage;
    private String divisionImageLink;

    TeacherDivisionSubjectsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof TeacherDivisionSubjectsAbstractModelItem) {
            TeacherDivisionSubjectsAbstractModelItem inItem = (TeacherDivisionSubjectsAbstractModelItem) inObject;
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

    public int getTeacherDivisionSubjectsRootLayout() {
        return teacherDivisionSubjectsRootLayout;
    }

    public void setTeacherDivisionSubjectsRootLayout(int teacherDivisionSubjectsRootLayout) {
        this.teacherDivisionSubjectsRootLayout = teacherDivisionSubjectsRootLayout;
    }

    public int getTeacherDivisionSubjectsAdapterPosition() {
        return teacherDivisionSubjectsAdapterPosition;
    }

    public void setTeacherDivisionSubjectsAdapterPosition(int teacherDivisionSubjectsAdapterPosition) {
        this.teacherDivisionSubjectsAdapterPosition = teacherDivisionSubjectsAdapterPosition;
    }

    public int getSchoolDivId() {
        return schoolDivId;
    }

    public void setSchoolDivId(int schoolDivId) {
        this.schoolDivId = schoolDivId;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public void setDivisionName(String divisionName) {
        this.divisionName = divisionName;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }

    public void setDivisionAbb(String divisionAbb) {
        this.divisionAbb = divisionAbb;
    }

    public int getDivisionHasImage() {
        return divisionHasImage;
    }

    public void setDivisionHasImage(int divisionHasImage) {
        this.divisionHasImage = divisionHasImage;
    }

    public String getDivisionImageLink() {
        return divisionImageLink;
    }

    public void setDivisionImageLink(String divisionImageLink) {
        this.divisionImageLink = divisionImageLink;
    }
}