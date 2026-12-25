package in.thinktek.aayaa.viewholder.examSection.list.practice;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ExamPracticeListOfStudentAnswersAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;

    private int examPracticeStudentSubmissionImageId;
    private int marksSet;
    private String marks;
    private String studentImageLink;
    private String teacherImageLink;
    private int canAdd;
    private int differenceInMilliSeconds;
    private int examPracticeResultId;
    private View coordinatorLayout;
    private int showStudentAnswers;


    ExamPracticeListOfStudentAnswersAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ExamPracticeListOfStudentAnswersAbstractModelItem) {
            ExamPracticeListOfStudentAnswersAbstractModelItem inItem = (ExamPracticeListOfStudentAnswersAbstractModelItem) inObject;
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

    public int getExamPracticeStudentSubmissionImageId() {
        return examPracticeStudentSubmissionImageId;
    }

    public void setExamPracticeStudentSubmissionImageId(int examPracticeStudentSubmissionImageId) {
        this.examPracticeStudentSubmissionImageId = examPracticeStudentSubmissionImageId;
    }

    public int getMarksSet() {
        return marksSet;
    }

    public void setMarksSet(int marksSet) {
        this.marksSet = marksSet;
    }

    public String getMarks() {
        return marks;
    }

    public void setMarks(String marks) {
        this.marks = marks;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public void setStudentImageLink(String studentImageLink) {
        this.studentImageLink = studentImageLink;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public void setTeacherImageLink(String teacherImageLink) {
        this.teacherImageLink = teacherImageLink;
    }

    public int getCanAdd() {
        return canAdd;
    }

    public void setCanAdd(int canAdd) {
        this.canAdd = canAdd;
    }

    public int getDifferenceInMilliSeconds() {
        return differenceInMilliSeconds;
    }

    public void setDifferenceInMilliSeconds(int differenceInMilliSeconds) {
        this.differenceInMilliSeconds = differenceInMilliSeconds;
    }

    public int getExamPracticeResultId() {
        return examPracticeResultId;
    }

    public void setExamPracticeResultId(int examPracticeResultId) {
        this.examPracticeResultId = examPracticeResultId;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }

    public int getShowStudentAnswers() {
        return showStudentAnswers;
    }

    public void setShowStudentAnswers(int showStudentAnswers) {
        this.showStudentAnswers = showStudentAnswers;
    }
}