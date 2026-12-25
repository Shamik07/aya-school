package in.thinktek.aayaa.viewholder.examSection.list.practice;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ExamPracticeResultListOfStudentsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;

    private int examMaxScore;
    private double examPassingScore; 
    private double examAverageScore;
    private int examResultsUploaded;
    private double examHighestScore; 
    private double examLowestScore;
    private String solutionPaperLink;
    private String questionPaperLink;
    private int examPracticeResultId;
    private String schoolTitle;
    private String studentName;
    private int studentHasImage;
    private String studentImageLink;
    private String studentAbb; 
    private String rank;
    private double marksScored;
    private int resultUploaded;
    private int teacherHasCommented;
    private String teacherCommentTitle;
    private String teacherCommentDescription;
    private int studentAnswerUploaded;
    private int studentId;
    private String studentUserSubAccountType;

    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    ExamPracticeResultListOfStudentsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ExamPracticeResultListOfStudentsAbstractModelItem) {
            ExamPracticeResultListOfStudentsAbstractModelItem inItem = (ExamPracticeResultListOfStudentsAbstractModelItem) inObject;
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

    public String getSolutionPaperLink() {
        return solutionPaperLink;
    }

    public void setSolutionPaperLink(String solutionPaperLink) {
        this.solutionPaperLink = solutionPaperLink;
    }

    public String getQuestionPaperLink() {
        return questionPaperLink;
    }

    public void setQuestionPaperLink(String questionPaperLink) {
        this.questionPaperLink = questionPaperLink;
    }

    public int getExamPracticeResultId() {
        return examPracticeResultId;
    }

    public void setExamPracticeResultId(int examPracticeResultId) {
        this.examPracticeResultId = examPracticeResultId;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public void setSchoolTitle(String schoolTitle) {
        this.schoolTitle = schoolTitle;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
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

    public String getRank() {
        return rank;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public double getMarksScored() {
        return marksScored;
    }

    public void setMarksScored(double marksScored) {
        this.marksScored = marksScored;
    }

    public int getResultUploaded() {
        return resultUploaded;
    }

    public void setResultUploaded(int resultUploaded) {
        this.resultUploaded = resultUploaded;
    }

    public int getTeacherHasCommented() {
        return teacherHasCommented;
    }

    public void setTeacherHasCommented(int teacherHasCommented) {
        this.teacherHasCommented = teacherHasCommented;
    }

    public String getTeacherCommentTitle() {
        return teacherCommentTitle;
    }

    public void setTeacherCommentTitle(String teacherCommentTitle) {
        this.teacherCommentTitle = teacherCommentTitle;
    }

    public String getTeacherCommentDescription() {
        return teacherCommentDescription;
    }

    public void setTeacherCommentDescription(String teacherCommentDescription) {
        this.teacherCommentDescription = teacherCommentDescription;
    }

    public int getStudentAnswerUploaded() {
        return studentAnswerUploaded;
    }

    public void setStudentAnswerUploaded(int studentAnswerUploaded) {
        this.studentAnswerUploaded = studentAnswerUploaded;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public void setStudentUserSubAccountType(String studentUserSubAccountType) {
        this.studentUserSubAccountType = studentUserSubAccountType;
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