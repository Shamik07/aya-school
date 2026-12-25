package in.thinktek.aayaa.viewholder.examSection;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ExamSectionMainExamsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int examMainId;
    private int examState;

    private String examMaxScore;
    private String examPassingScore;

    private String examTitle;
    private String examDescription;

    private int daysLeft;
    private String examStartDate;
    private String examEndDate;

    private String examMainAbb;
    private int examMainHasImage;
    private String examMainImageLink;

    private int differenceInMilliSeconds;

    private String numberOfExams;
    private String numberOfExamsLeft;
    private String nextExamDate;
    private String nextExamTitle;
    private String examInTime;

    private String schoolDivName;
    private String schoolDivAbb;
    private int schoolDivHasImage;
    private String schoolDivImageLink;

    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    ExamSectionMainExamsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ExamSectionMainExamsAbstractModelItem) {
            ExamSectionMainExamsAbstractModelItem inItem = (ExamSectionMainExamsAbstractModelItem) inObject;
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

    public String getExamMaxScore() {
        return examMaxScore;
    }

    public void setExamMaxScore(String examMaxScore) {
        this.examMaxScore = examMaxScore;
    }

    public String getExamPassingScore() {
        return examPassingScore;
    }

    public void setExamPassingScore(String examPassingScore) {
        this.examPassingScore = examPassingScore;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public void setExamTitle(String examTitle) {
        this.examTitle = examTitle;
    }

    public String getExamDescription() {
        return examDescription;
    }

    public void setExamDescription(String examDescription) {
        this.examDescription = examDescription;
    }

    public int getDaysLeft() {
        return daysLeft;
    }

    public void setDaysLeft(int daysLeft) {
        this.daysLeft = daysLeft;
    }

    public String getExamStartDate() {
        return examStartDate;
    }

    public void setExamStartDate(String examStartDate) {
        this.examStartDate = examStartDate;
    }

    public String getExamEndDate() {
        return examEndDate;
    }

    public void setExamEndDate(String examEndDate) {
        this.examEndDate = examEndDate;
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

    public int getDifferenceInMilliSeconds() {
        return differenceInMilliSeconds;
    }

    public void setDifferenceInMilliSeconds(int differenceInMilliSeconds) {
        this.differenceInMilliSeconds = differenceInMilliSeconds;
    }

    public String getNumberOfExams() {
        return numberOfExams;
    }

    public void setNumberOfExams(String numberOfExams) {
        this.numberOfExams = numberOfExams;
    }

    public String getNumberOfExamsLeft() {
        return numberOfExamsLeft;
    }

    public void setNumberOfExamsLeft(String numberOfExamsLeft) {
        this.numberOfExamsLeft = numberOfExamsLeft;
    }

    public String getNextExamDate() {
        return nextExamDate;
    }

    public void setNextExamDate(String nextExamDate) {
        this.nextExamDate = nextExamDate;
    }

    public String getNextExamTitle() {
        return nextExamTitle;
    }

    public void setNextExamTitle(String nextExamTitle) {
        this.nextExamTitle = nextExamTitle;
    }

    public String getExamInTime() {
        return examInTime;
    }

    public void setExamInTime(String examInTime) {
        this.examInTime = examInTime;
    }

    public String getSchoolDivName() {
        return schoolDivName;
    }

    public void setSchoolDivName(String schoolDivName) {
        this.schoolDivName = schoolDivName;
    }

    public String getSchoolDivAbb() {
        return schoolDivAbb;
    }

    public void setSchoolDivAbb(String schoolDivAbb) {
        this.schoolDivAbb = schoolDivAbb;
    }

    public int getSchoolDivHasImage() {
        return schoolDivHasImage;
    }

    public void setSchoolDivHasImage(int schoolDivHasImage) {
        this.schoolDivHasImage = schoolDivHasImage;
    }

    public String getSchoolDivImageLink() {
        return schoolDivImageLink;
    }

    public void setSchoolDivImageLink(String schoolDivImageLink) {
        this.schoolDivImageLink = schoolDivImageLink;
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