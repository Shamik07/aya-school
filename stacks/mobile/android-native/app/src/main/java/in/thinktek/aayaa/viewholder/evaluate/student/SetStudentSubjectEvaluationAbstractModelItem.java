package in.thinktek.aayaa.viewholder.evaluate.student;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SetStudentSubjectEvaluationAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private String headerType;
    private int rootLayout;
    private int adapterPosition;

    private int evaluateStudentId;
    private int studentRollNumber;
    private String studentUserSubAccountType;
    private String studentUserName;
    private String studentUserAbb;
    private int studentUserHasImage;
    private String studentUserImageLink;

    private int studentLevel;
    private int studentAverage;
    private int autoSet;

    private View coordinatorLayout;

    SetStudentSubjectEvaluationAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SetStudentSubjectEvaluationAbstractModelItem) {
            SetStudentSubjectEvaluationAbstractModelItem inItem = (SetStudentSubjectEvaluationAbstractModelItem) inObject;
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

    public String getHeaderType() {
        return headerType;
    }

    public void setHeaderType(String headerType) {
        this.headerType = headerType;
    }

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public int getEvaluateStudentId() {
        return evaluateStudentId;
    }

    public void setEvaluateStudentId(int evaluateStudentId) {
        this.evaluateStudentId = evaluateStudentId;
    }

    public int getStudentRollNumber() {
        return studentRollNumber;
    }

    public void setStudentRollNumber(int studentRollNumber) {
        this.studentRollNumber = studentRollNumber;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public void setStudentUserSubAccountType(String studentUserSubAccountType) {
        this.studentUserSubAccountType = studentUserSubAccountType;
    }

    public String getStudentUserName() {
        return studentUserName;
    }

    public void setStudentUserName(String studentUserName) {
        this.studentUserName = studentUserName;
    }

    public String getStudentUserAbb() {
        return studentUserAbb;
    }

    public void setStudentUserAbb(String studentUserAbb) {
        this.studentUserAbb = studentUserAbb;
    }

    public int getStudentUserHasImage() {
        return studentUserHasImage;
    }

    public void setStudentUserHasImage(int studentUserHasImage) {
        this.studentUserHasImage = studentUserHasImage;
    }

    public String getStudentUserImageLink() {
        return studentUserImageLink;
    }

    public void setStudentUserImageLink(String studentUserImageLink) {
        this.studentUserImageLink = studentUserImageLink;
    }

    public int getStudentLevel() {
        return studentLevel;
    }

    public void setStudentLevel(int studentLevel) {
        this.studentLevel = studentLevel;
    }

    public int getStudentAverage() {
        return studentAverage;
    }

    public void setStudentAverage(int studentAverage) {
        this.studentAverage = studentAverage;
    }

    public int getAutoSet() {
        return autoSet;
    }

    public void setAutoSet(int autoSet) {
        this.autoSet = autoSet;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}