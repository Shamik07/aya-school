package in.thinktek.aayaa.viewholder.examSection;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ExamMainExamsStudentAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int examMainId;
    private int examState;
    private String examTitle;
    private String examFrom;
    private String examTo;
    private String numberOfPapers;
    private String numberOfPapersLeft;
    private String nextPaperDate;
    private String nextPaperTitle;
    private String examDescription;
    private String numberOfDaysLeft;
    private int examStartTimeMilliseconds;
    private int examMainExamsStudentRootLayout;
    private String examMainExamsStudentHeaderType;
    private String timeStamp;


    ExamMainExamsStudentAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ExamMainExamsStudentAbstractModelItem) {
            ExamMainExamsStudentAbstractModelItem inItem = (ExamMainExamsStudentAbstractModelItem) inObject;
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

    public int getExamMainId() {
        return examMainId;
    }

    public void setExamMainId(int examMainId) {
        this.examMainId = examMainId;
    }

    String getExamMainExamsStudentHeaderType() {
        return examMainExamsStudentHeaderType;
    }

    public void setExamMainExamsStudentHeaderType(String examMainExamsStudentHeaderType) {
        this.examMainExamsStudentHeaderType = examMainExamsStudentHeaderType;
    }

    public int getExamState() {
        return examState;
    }

    public void setExamState(int examState) {
        this.examState = examState;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public void setExamTitle(String examTitle) {
        this.examTitle = examTitle;
    }

    public String getExamFrom() {
        return examFrom;
    }

    public void setExamFrom(String examFrom) {
        this.examFrom = examFrom;
    }

    public String getExamTo() {
        return examTo;
    }

    public void setExamTo(String examTo) {
        this.examTo = examTo;
    }

    public String getNumberOfPapers() {
        return numberOfPapers;
    }

    public void setNumberOfPapers(String numberOfPapers) {
        this.numberOfPapers = numberOfPapers;
    }

    public String getNumberOfPapersLeft() {
        return numberOfPapersLeft;
    }

    public void setNumberOfPapersLeft(String numberOfPapersLeft) {
        this.numberOfPapersLeft = numberOfPapersLeft;
    }

    public String getNextPaperDate() {
        return nextPaperDate;
    }

    public void setNextPaperDate(String nextPaperDate) {
        this.nextPaperDate = nextPaperDate;
    }

    public String getNextPaperTitle() {
        return nextPaperTitle;
    }

    public void setNextPaperTitle(String nextPaperTitle) {
        this.nextPaperTitle = nextPaperTitle;
    }

    public String getExamDescription() {
        return examDescription;
    }

    public void setExamDescription(String examDescription) {
        this.examDescription = examDescription;
    }

    public String getNumberOfDaysLeft() {
        return numberOfDaysLeft;
    }

    public void setNumberOfDaysLeft(String numberOfDaysLeft) {
        this.numberOfDaysLeft = numberOfDaysLeft;
    }

    public int getExamStartTimeMilliseconds() {
        return examStartTimeMilliseconds;
    }

    public void setExamStartTimeMilliseconds(int examStartTimeMilliseconds) {
        this.examStartTimeMilliseconds = examStartTimeMilliseconds;
    }

    public int getExamMainExamsStudentRootLayout() {
        return examMainExamsStudentRootLayout;
    }

    public void setExamMainExamsStudentRootLayout(int examMainExamsStudentRootLayout) {
        this.examMainExamsStudentRootLayout = examMainExamsStudentRootLayout;
    }

    public String getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(String timeStamp) {
        this.timeStamp = timeStamp;
    }
}