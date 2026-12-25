package in.thinktek.aayaa.viewholder.examSection;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ExamSectionMainExamResultsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;

    private int examMainId;
    private String examTitle;

    private String examAbb;
    private int examHasImage;
    private String examImageLink;

    private String numberOfStudents;
    private String numberOfChecked;
    private String numberOfCommented;

    private String numberOfPapers;
    private String examStartDate;

    private String divisionName;
    private String divisionAbb;
    private int divisionHasImage;
    private String divisionImageLink;

    private String teacherName;
    private String teacherAbb;
    private int teacherHasImage;
    private String teacherImageLink;

    private int resultState;

    private String firstRankerFirstName;
    private String secondRankerFirstName;
    private String thirdRankerFirstName;

    private String firstRankerLastName;
    private String secondRankerLastName;
    private String thirdRankerLastName;

    private float firstRankerPercentage;
    private float secondRankerPercentage;
    private float thirdRankerPercentage;
    private float averageRankerPercentage;
    private int hasClassTeacher;

    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    ExamSectionMainExamResultsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ExamSectionMainExamResultsAbstractModelItem) {
            ExamSectionMainExamResultsAbstractModelItem inItem = (ExamSectionMainExamResultsAbstractModelItem) inObject;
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

    public String getExamTitle() {
        return examTitle;
    }

    public void setExamTitle(String examTitle) {
        this.examTitle = examTitle;
    }

    public String getExamAbb() {
        return examAbb;
    }

    public void setExamAbb(String examAbb) {
        this.examAbb = examAbb;
    }

    public int getExamHasImage() {
        return examHasImage;
    }

    public void setExamHasImage(int examHasImage) {
        this.examHasImage = examHasImage;
    }

    public String getExamImageLink() {
        return examImageLink;
    }

    public void setExamImageLink(String examImageLink) {
        this.examImageLink = examImageLink;
    }

    public String getNumberOfStudents() {
        return numberOfStudents;
    }

    public void setNumberOfStudents(String numberOfStudents) {
        this.numberOfStudents = numberOfStudents;
    }

    public String getNumberOfChecked() {
        return numberOfChecked;
    }

    public void setNumberOfChecked(String numberOfChecked) {
        this.numberOfChecked = numberOfChecked;
    }

    public String getNumberOfCommented() {
        return numberOfCommented;
    }

    public void setNumberOfCommented(String numberOfCommented) {
        this.numberOfCommented = numberOfCommented;
    }

    public String getNumberOfPapers() {
        return numberOfPapers;
    }

    public void setNumberOfPapers(String numberOfPapers) {
        this.numberOfPapers = numberOfPapers;
    }

    public String getExamStartDate() {
        return examStartDate;
    }

    public void setExamStartDate(String examStartDate) {
        this.examStartDate = examStartDate;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public void setDivisionName(String divisionName) {
        this.divisionName = divisionName;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }

    public void setDivisionAbb(String divisionAbb) {
        this.divisionAbb = divisionAbb;
    }

    public int getDivisionHasImage() {
        return divisionHasImage;
    }

    public void setDivisionHasImage(int divisionHasImage) {
        this.divisionHasImage = divisionHasImage;
    }

    public String getDivisionImageLink() {
        return divisionImageLink;
    }

    public void setDivisionImageLink(String divisionImageLink) {
        this.divisionImageLink = divisionImageLink;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public void setTeacherAbb(String teacherAbb) {
        this.teacherAbb = teacherAbb;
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

    public int getResultState() {
        return resultState;
    }

    public void setResultState(int resultState) {
        this.resultState = resultState;
    }

    public String getFirstRankerFirstName() {
        return firstRankerFirstName;
    }

    public void setFirstRankerFirstName(String firstRankerFirstName) {
        this.firstRankerFirstName = firstRankerFirstName;
    }

    public String getSecondRankerFirstName() {
        return secondRankerFirstName;
    }

    public void setSecondRankerFirstName(String secondRankerFirstName) {
        this.secondRankerFirstName = secondRankerFirstName;
    }

    public String getThirdRankerFirstName() {
        return thirdRankerFirstName;
    }

    public void setThirdRankerFirstName(String thirdRankerFirstName) {
        this.thirdRankerFirstName = thirdRankerFirstName;
    }

    public String getFirstRankerLastName() {
        return firstRankerLastName;
    }

    public void setFirstRankerLastName(String firstRankerLastName) {
        this.firstRankerLastName = firstRankerLastName;
    }

    public String getSecondRankerLastName() {
        return secondRankerLastName;
    }

    public void setSecondRankerLastName(String secondRankerLastName) {
        this.secondRankerLastName = secondRankerLastName;
    }

    public String getThirdRankerLastName() {
        return thirdRankerLastName;
    }

    public void setThirdRankerLastName(String thirdRankerLastName) {
        this.thirdRankerLastName = thirdRankerLastName;
    }

    public float getFirstRankerPercentage() {
        return firstRankerPercentage;
    }

    public void setFirstRankerPercentage(float firstRankerPercentage) {
        this.firstRankerPercentage = firstRankerPercentage;
    }

    public float getSecondRankerPercentage() {
        return secondRankerPercentage;
    }

    public void setSecondRankerPercentage(float secondRankerPercentage) {
        this.secondRankerPercentage = secondRankerPercentage;
    }

    public float getThirdRankerPercentage() {
        return thirdRankerPercentage;
    }

    public void setThirdRankerPercentage(float thirdRankerPercentage) {
        this.thirdRankerPercentage = thirdRankerPercentage;
    }

    public float getAverageRankerPercentage() {
        return averageRankerPercentage;
    }

    public void setAverageRankerPercentage(float averageRankerPercentage) {
        this.averageRankerPercentage = averageRankerPercentage;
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

    public int getHasClassTeacher() {
        return hasClassTeacher;
    }

    public void setHasClassTeacher(int hasClassTeacher) {
        this.hasClassTeacher = hasClassTeacher;
    }
}