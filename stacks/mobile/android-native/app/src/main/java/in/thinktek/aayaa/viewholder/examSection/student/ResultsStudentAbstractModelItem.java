package in.thinktek.aayaa.viewholder.examSection.student;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ResultsStudentAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;

    private int examResultId;
    private String examTitle;
    private int isPracticeExam;
    private int isExamMain;
    private double obtainedScore;
    private String examMainTitle;
    private String rank;
    private double examPassingMarks;
    private double examMaxScore;
    private int resultUploaded;
    private String examConductedOn;
    private String resultDate;
    private String numberOfStudents;
    private int examResultsUploaded;
    private String numberOfPapers;
    private String subjectTitle;
    private int teacherHasCommented;
    private String teacherCommentTitle;
    private String teacherName;
    private String teacherComment;
    private double examAverageScore;
    private double examHighestScore;
    private double examLowestScore;
    private int isPartOfMainExam;

    private String headerTitle;


    ResultsStudentAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ResultsStudentAbstractModelItem) {
            ResultsStudentAbstractModelItem inItem = (ResultsStudentAbstractModelItem) inObject;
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

    public int getExamResultId() {
        return examResultId;
    }

    public void setExamResultId(int examResultId) {
        this.examResultId = examResultId;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public void setExamTitle(String examTitle) {
        this.examTitle = examTitle;
    }

    int getIsExamMain() {
        return isExamMain;
    }

    public void setIsExamMain(int isExamMain) {
        this.isExamMain = isExamMain;
    }

    public double getObtainedScore() {
        return obtainedScore;
    }

    public void setObtainedScore(double obtainedScore) {
        this.obtainedScore = obtainedScore;
    }

    public String getExamMainTitle() {
        return examMainTitle;
    }

    public void setExamMainTitle(String examMainTitle) {
        this.examMainTitle = examMainTitle;
    }

    public String getRank() {
        return rank;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public double getExamPassingMarks() {
        return examPassingMarks;
    }

    public void setExamPassingMarks(double examPassingMarks) {
        this.examPassingMarks = examPassingMarks;
    }

    public double getExamMaxScore() {
        return examMaxScore;
    }

    public void setExamMaxScore(double examMaxScore) {
        this.examMaxScore = examMaxScore;
    }

    public int getResultUploaded() {
        return resultUploaded;
    }

    public void setResultUploaded(int resultUploaded) {
        this.resultUploaded = resultUploaded;
    }

    public String getExamConductedOn() {
        return examConductedOn;
    }

    public void setExamConductedOn(String examConductedOn) {
        this.examConductedOn = examConductedOn;
    }

    public String getResultDate() {
        return resultDate;
    }

    public void setResultDate(String resultDate) {
        this.resultDate = resultDate;
    }

    public String getNumberOfStudents() {
        return numberOfStudents;
    }

    public void setNumberOfStudents(String numberOfStudents) {
        this.numberOfStudents = numberOfStudents;
    }

    public int getExamResultsUploaded() {
        return examResultsUploaded;
    }

    public void setExamResultsUploaded(int examResultsUploaded) {
        this.examResultsUploaded = examResultsUploaded;
    }

    public String getNumberOfPapers() {
        return numberOfPapers;
    }

    public void setNumberOfPapers(String numberOfPapers) {
        this.numberOfPapers = numberOfPapers;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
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

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public void setTeacherComment(String teacherComment) {
        this.teacherComment = teacherComment;
    }

    public double getExamAverageScore() {
        return examAverageScore;
    }

    public void setExamAverageScore(double examAverageScore) {
        this.examAverageScore = examAverageScore;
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

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public int getIsPracticeExam() {
        return isPracticeExam;
    }

    public void setIsPracticeExam(int isPracticeExam) {
        this.isPracticeExam = isPracticeExam;
    }

    public int getIsPartOfMainExam() {
        return isPartOfMainExam;
    }

    public void setIsPartOfMainExam(int isPartOfMainExam) {
        this.isPartOfMainExam = isPartOfMainExam;
    }
}