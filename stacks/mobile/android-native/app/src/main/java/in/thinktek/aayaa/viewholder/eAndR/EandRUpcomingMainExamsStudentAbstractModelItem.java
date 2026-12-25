package in.thinktek.aayaa.viewholder.eAndR;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class EandRUpcomingMainExamsStudentAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int eAndRUpcomingMainExamsStudentRootLayout;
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
    private String eAndRHeaderTypeUpcomingMainExamsStudent;
    private int examMainMaxScore;
    private int examMainPassingScore;
    private String examMainAbb;
    private int examMainHasImage;
    private String examMainImageLink;
    private String timeStamp;

    EandRUpcomingMainExamsStudentAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof EandRUpcomingMainExamsStudentAbstractModelItem) {
            EandRUpcomingMainExamsStudentAbstractModelItem inItem = (EandRUpcomingMainExamsStudentAbstractModelItem) inObject;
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

    int geteAndRUpcomingMainExamsStudentRootLayout() {
        return eAndRUpcomingMainExamsStudentRootLayout;
    }

    public void seteAndRUpcomingMainExamsStudentRootLayout(int eAndRUpcomingMainExamsStudentRootLayout) {
        this.eAndRUpcomingMainExamsStudentRootLayout = eAndRUpcomingMainExamsStudentRootLayout;
    }

    String geteAndRHeaderTypeUpcomingMainExamsStudent() {
        return eAndRHeaderTypeUpcomingMainExamsStudent;
    }

    public void seteAndRHeaderTypeUpcomingMainExamsStudent(String eAndRHeaderTypeUpcomingMainExamsStudent) {
        this.eAndRHeaderTypeUpcomingMainExamsStudent = eAndRHeaderTypeUpcomingMainExamsStudent;
    }

    public int getExamMainId() {
        return examMainId;
    }

    public void setExamMainId(int examMainId) {
        this.examMainId = examMainId;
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

    String getNumberOfPapersLeft() {
        return numberOfPapersLeft;
    }

    public void setNumberOfPapersLeft(String numberOfPapersLeft) {
        this.numberOfPapersLeft = numberOfPapersLeft;
    }

    String getNextPaperDate() {
        return nextPaperDate;
    }

    public void setNextPaperDate(String nextPaperDate) {
        this.nextPaperDate = nextPaperDate;
    }

    String getNextPaperTitle() {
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

    public int getExamMainMaxScore() {
        return examMainMaxScore;
    }

    public void setExamMainMaxScore(int examMainMaxScore) {
        this.examMainMaxScore = examMainMaxScore;
    }

    public int getExamMainPassingScore() {
        return examMainPassingScore;
    }

    public void setExamMainPassingScore(int examMainPassingScore) {
        this.examMainPassingScore = examMainPassingScore;
    }

    public String getExamMainAbb() {
        return examMainAbb;
    }

    public void setExamMainAbb(String examMainAbb) {
        this.examMainAbb = examMainAbb;
    }

    public int getExamMainHasImage() {
        return examMainHasImage;
    }

    public void setExamMainHasImage(int examMainHasImage) {
        this.examMainHasImage = examMainHasImage;
    }

    public String getExamMainImageLink() {
        return examMainImageLink;
    }

    public void setExamMainImageLink(String examMainImageLink) {
        this.examMainImageLink = examMainImageLink;
    }

    public String getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(String timeStamp) {
        this.timeStamp = timeStamp;
    }
}