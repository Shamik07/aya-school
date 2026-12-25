package in.thinktek.aayaa.viewholder.examSection.list.exam;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ResultExamStudentsListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;

    private int examResultId;
    private String rollNumber;
    private int resultUploaded;

    private int studentHasImage;
    private String studentImageLink;
    private String studentAbb;
    private String studentFirstName;
    private String studentLastName;
    private String studentUserSubAccountType;

    private String rank;
    private double obtainedScore;

    private int teacherHasCommented;
    private String teacherComment;
    private String teacherCommentTitle;

    private int studentPaperLinkAttached;
    private String studentPaperLink;
    private int studentExpectedAverage;
    private String studentEvaluationWords;

    private int canEdit;
    private int examMaxScore;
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

    ResultExamStudentsListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ResultExamStudentsListAbstractModelItem) {
            ResultExamStudentsListAbstractModelItem inItem = (ResultExamStudentsListAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getExamResultId() {
        return examResultId;
    }

    public void setExamResultId(int examResultId) {
        this.examResultId = examResultId;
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

    public double getObtainedScore() {
        return obtainedScore;
    }

    public void setObtainedScore(double obtainedScore) {
        this.obtainedScore = obtainedScore;
    }

    public int getTeacherHasCommented() {
        return teacherHasCommented;
    }

    public void setTeacherHasCommented(int teacherHasCommented) {
        this.teacherHasCommented = teacherHasCommented;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public void setTeacherComment(String teacherComment) {
        this.teacherComment = teacherComment;
    }

    public String getTeacherCommentTitle() {
        return teacherCommentTitle;
    }

    public void setTeacherCommentTitle(String teacherCommentTitle) {
        this.teacherCommentTitle = teacherCommentTitle;
    }

    public int getStudentPaperLinkAttached() {
        return studentPaperLinkAttached;
    }

    public void setStudentPaperLinkAttached(int studentPaperLinkAttached) {
        this.studentPaperLinkAttached = studentPaperLinkAttached;
    }

    public String getStudentPaperLink() {
        return studentPaperLink;
    }

    public void setStudentPaperLink(String studentPaperLink) {
        this.studentPaperLink = studentPaperLink;
    }

    public int getStudentExpectedAverage() {
        return studentExpectedAverage;
    }

    public void setStudentExpectedAverage(int studentExpectedAverage) {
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

    public int getExamMaxScore() {
        return examMaxScore;
    }

    public void setExamMaxScore(int examMaxScore) {
        this.examMaxScore = examMaxScore;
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