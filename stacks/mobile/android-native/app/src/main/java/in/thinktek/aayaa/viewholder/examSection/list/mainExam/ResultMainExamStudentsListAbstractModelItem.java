package in.thinktek.aayaa.viewholder.examSection.list.mainExam;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ResultMainExamStudentsListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;

    private int examMainResultId;
    private String rollNumber;
    private int resultUploaded;

    private int studentHasImage;
    private String studentImageLink;
    private String studentAbb;
    private String studentFirstName;
    private String studentLastName;
    private String studentUserSubAccountType;

    private String rank;
    private double overall;

    private int teacherHasCommented;
    private String teacherCommentDescription;
    private String teacherCommentTitle;

    private double studentExpectedAverage;
    private String studentEvaluationWords;

    private int canEdit;
    private double examPassingScore;
    private double examAverageScore;
    private int examResultsUploaded;
    private double examHighestScore;
    private double examLowestScore;

    private String teacherName;
    private int teacherHasImage;
    private String teacherImageLink;
    private String teacherAbb;

    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    private View coordinatorLayout;

    ResultMainExamStudentsListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ResultMainExamStudentsListAbstractModelItem) {
            ResultMainExamStudentsListAbstractModelItem inItem = (ResultMainExamStudentsListAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    int getExamMainResultId() {
        return examMainResultId;
    }

    public void setExamMainResultId(int examMainResultId) {
        this.examMainResultId = examMainResultId;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public int getResultUploaded() {
        return resultUploaded;
    }

    public void setResultUploaded(int resultUploaded) {
        this.resultUploaded = resultUploaded;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public void setStudentHasImage(int studentHasImage) {
        this.studentHasImage = studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public void setStudentImageLink(String studentImageLink) {
        this.studentImageLink = studentImageLink;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public void setStudentAbb(String studentAbb) {
        this.studentAbb = studentAbb;
    }

    public String getStudentFirstName() {
        return studentFirstName;
    }

    public void setStudentFirstName(String studentFirstName) {
        this.studentFirstName = studentFirstName;
    }

    public String getStudentLastName() {
        return studentLastName;
    }

    public void setStudentLastName(String studentLastName) {
        this.studentLastName = studentLastName;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public void setStudentUserSubAccountType(String studentUserSubAccountType) {
        this.studentUserSubAccountType = studentUserSubAccountType;
    }

    public String getRank() {
        return rank;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public double getOverall() {
        return overall;
    }

    public void setOverall(double overall) {
        this.overall = overall;
    }

    public int getTeacherHasCommented() {
        return teacherHasCommented;
    }

    public void setTeacherHasCommented(int teacherHasCommented) {
        this.teacherHasCommented = teacherHasCommented;
    }

    public String getTeacherCommentDescription() {
        return teacherCommentDescription;
    }

    public void setTeacherCommentDescription(String teacherCommentDescription) {
        this.teacherCommentDescription = teacherCommentDescription;
    }

    public String getTeacherCommentTitle() {
        return teacherCommentTitle;
    }

    public void setTeacherCommentTitle(String teacherCommentTitle) {
        this.teacherCommentTitle = teacherCommentTitle;
    }

    public double getStudentExpectedAverage() {
        return studentExpectedAverage;
    }

    public void setStudentExpectedAverage(double studentExpectedAverage) {
        this.studentExpectedAverage = studentExpectedAverage;
    }

    public String getStudentEvaluationWords() {
        return studentEvaluationWords;
    }

    public void setStudentEvaluationWords(String studentEvaluationWords) {
        this.studentEvaluationWords = studentEvaluationWords;
    }

    public int getCanEdit() {
        return canEdit;
    }

    public void setCanEdit(int canEdit) {
        this.canEdit = canEdit;
    }

    public double getExamPassingScore() {
        return examPassingScore;
    }

    public void setExamPassingScore(double examPassingScore) {
        this.examPassingScore = examPassingScore;
    }

    public double getExamAverageScore() {
        return examAverageScore;
    }

    public void setExamAverageScore(double examAverageScore) {
        this.examAverageScore = examAverageScore;
    }

    public int getExamResultsUploaded() {
        return examResultsUploaded;
    }

    public void setExamResultsUploaded(int examResultsUploaded) {
        this.examResultsUploaded = examResultsUploaded;
    }

    public double getExamHighestScore() {
        return examHighestScore;
    }

    public void setExamHighestScore(double examHighestScore) {
        this.examHighestScore = examHighestScore;
    }

    public double getExamLowestScore() {
        return examLowestScore;
    }

    public void setExamLowestScore(double examLowestScore) {
        this.examLowestScore = examLowestScore;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public void setTeacherHasImage(int teacherHasImage) {
        this.teacherHasImage = teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public void setTeacherImageLink(String teacherImageLink) {
        this.teacherImageLink = teacherImageLink;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public void setTeacherAbb(String teacherAbb) {
        this.teacherAbb = teacherAbb;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }
}