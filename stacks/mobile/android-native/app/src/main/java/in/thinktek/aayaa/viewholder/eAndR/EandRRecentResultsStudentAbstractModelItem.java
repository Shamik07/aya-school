package in.thinktek.aayaa.viewholder.eAndR;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class EandRRecentResultsStudentAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int resultId;
    private String resultTitle;
    private int resultIsMain;
    private int resultIsPartOfExamMain;
    private double resultOverall;
    private String mainExamName;
    private String rank;
    private String passingMarks;
    private String maximumMarks;
    private int isPending; // always 0
    private String examDate;
    private String resultDate;
    private String numberOfStudents;
    private String allPapersChecked;
    private String numberOfPapers;
    private String subjectName;
    private String eAndRRecentResultsStudentHeaderType;
    private int eAndRRecentResultsStudentItemRootLayout;
    private int teacherHasCommented;
    private String teacherComment;
    private String teacherName;

    EandRRecentResultsStudentAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof EandRRecentResultsStudentAbstractModelItem) {
            EandRRecentResultsStudentAbstractModelItem inItem = (EandRRecentResultsStudentAbstractModelItem) inObject;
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

    public int getResultId() {
        return resultId;
    }

    public void setResultId(int resultId) {
        this.resultId = resultId;
    }

    public String getResultTitle() {
        return resultTitle;
    }

    public void setResultTitle(String resultTitle) {
        this.resultTitle = resultTitle;
    }

    public int getResultIsMain() {
        return resultIsMain;
    }

    public void setResultIsMain(int resultIsMain) {
        this.resultIsMain = resultIsMain;
    }

    public double getResultOverall() {
        return resultOverall;
    }

    public void setResultOverall(double resultOverall) {
        this.resultOverall = resultOverall;
    }

    public String getMainExamName() {
        return mainExamName;
    }

    public void setMainExamName(String mainExamName) {
        this.mainExamName = mainExamName;
    }

    public String getRank() {
        return rank;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public String getPassingMarks() {
        return passingMarks;
    }

    public void setPassingMarks(String passingMarks) {
        this.passingMarks = passingMarks;
    }

    public String getMaximumMarks() {
        return maximumMarks;
    }

    public void setMaximumMarks(String maximumMarks) {
        this.maximumMarks = maximumMarks;
    }

    public int getIsPending() {
        return isPending;
    }

    public void setIsPending(int isPending) {
        this.isPending = isPending;
    }

    public String getExamDate() {
        return examDate;
    }

    public void setExamDate(String examDate) {
        this.examDate = examDate;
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

    public String getAllPapersChecked() {
        return allPapersChecked;
    }

    public void setAllPapersChecked(String allPapersChecked) {
        this.allPapersChecked = allPapersChecked;
    }

    public String getNumberOfPapers() {
        return numberOfPapers;
    }

    public void setNumberOfPapers(String numberOfPapers) {
        this.numberOfPapers = numberOfPapers;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public int geteAndRRecentResultsStudentItemRootLayout() {
        return eAndRRecentResultsStudentItemRootLayout;
    }

    public void seteAndRRecentResultsStudentItemRootLayout(int eAndRRecentResultsStudentItemRootLayout) {
        this.eAndRRecentResultsStudentItemRootLayout = eAndRRecentResultsStudentItemRootLayout;
    }

    public String geteAndRRecentResultsStudentHeaderType() {
        return eAndRRecentResultsStudentHeaderType;
    }

    public void seteAndRRecentResultsStudentHeaderType(String eAndRRecentResultsStudentHeaderType) {
        this.eAndRRecentResultsStudentHeaderType = eAndRRecentResultsStudentHeaderType;
    }

    public int getResultIsPartOfExamMain() {
        return resultIsPartOfExamMain;
    }

    public void setResultIsPartOfExamMain(int resultIsPartOfExamMain) {
        this.resultIsPartOfExamMain = resultIsPartOfExamMain;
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

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }
}