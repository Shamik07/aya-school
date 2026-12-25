package in.thinktek.aayaa.viewholder.tAndA;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class TandANextExamAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int tandANextExamRootLayout;
    private String tandANextExamHeaderType;
    private int examId;
    private String examSubjectTitle;
    private String examSubjectAbb;
    private int examSubjectHasImage;
    private String examSubjectImageLink;
    private String examType;
    private int examMaxScore;
    private int examPassingScore;
    private String examStartTime;
    private String examEndTime;
    private int examDaysLeft;
    private int examHasImage;
    private String examImageLink;
    private String examAbb;
    private String examTitle;
    private String examDescription;
    private int examIsMainExam;
    private String examMainTitle;
    private String examTeacherName;
    private String examTeacherAbb;
    private int examTeacherHasImage;
    private String examTeacherImageLink;
    private String examInTime;


    TandANextExamAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof TandANextExamAbstractModelItem) {
            TandANextExamAbstractModelItem inItem = (TandANextExamAbstractModelItem) inObject;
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

    public int getTandANextExamRootLayout() {
        return tandANextExamRootLayout;
    }

    public void setTandANextExamRootLayout(int tandANextExamRootLayout) {
        this.tandANextExamRootLayout = tandANextExamRootLayout;
    }

    public String getTandANextExamHeaderType() {
        return tandANextExamHeaderType;
    }

    public void setTandANextExamHeaderType(String tandANextExamHeaderType) {
        this.tandANextExamHeaderType = tandANextExamHeaderType;
    }

    public int getExamId() {
        return examId;
    }

    public void setExamId(int examId) {
        this.examId = examId;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public void setExamTitle(String examTitle) {
        this.examTitle = examTitle;
    }

    public String getExamSubjectTitle() {
        return examSubjectTitle;
    }

    public void setExamSubjectTitle(String examSubjectTitle) {
        this.examSubjectTitle = examSubjectTitle;
    }

    public String getExamSubjectAbb() {
        return examSubjectAbb;
    }

    public void setExamSubjectAbb(String examSubjectAbb) {
        this.examSubjectAbb = examSubjectAbb;
    }

    public int getExamSubjectHasImage() {
        return examSubjectHasImage;
    }

    public void setExamSubjectHasImage(int examSubjectHasImage) {
        this.examSubjectHasImage = examSubjectHasImage;
    }

    public String getExamSubjectImageLink() {
        return examSubjectImageLink;
    }

    public void setExamSubjectImageLink(String examSubjectImageLink) {
        this.examSubjectImageLink = examSubjectImageLink;
    }

    public String getExamType() {
        return examType;
    }

    public void setExamType(String examType) {
        this.examType = examType;
    }

    public int getExamMaxScore() {
        return examMaxScore;
    }

    public void setExamMaxScore(int examMaxScore) {
        this.examMaxScore = examMaxScore;
    }

    public int getExamPassingScore() {
        return examPassingScore;
    }

    public void setExamPassingScore(int examPassingScore) {
        this.examPassingScore = examPassingScore;
    }

    public String getExamStartTime() {
        return examStartTime;
    }

    public void setExamStartTime(String examStartTime) {
        this.examStartTime = examStartTime;
    }

    public String getExamEndTime() {
        return examEndTime;
    }

    public void setExamEndTime(String examEndTime) {
        this.examEndTime = examEndTime;
    }

    public int getExamDaysLeft() {
        return examDaysLeft;
    }

    public void setExamDaysLeft(int examDaysLeft) {
        this.examDaysLeft = examDaysLeft;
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

    public String getExamAbb() {
        return examAbb;
    }

    public void setExamAbb(String examAbb) {
        this.examAbb = examAbb;
    }

    public String getExamDescription() {
        return examDescription;
    }

    public void setExamDescription(String examDescription) {
        this.examDescription = examDescription;
    }

    public int getExamIsMainExam() {
        return examIsMainExam;
    }

    public void setExamIsMainExam(int examIsMainExam) {
        this.examIsMainExam = examIsMainExam;
    }

    public String getExamMainTitle() {
        return examMainTitle;
    }

    public void setExamMainTitle(String examMainTitle) {
        this.examMainTitle = examMainTitle;
    }

    public String getExamTeacherName() {
        return examTeacherName;
    }

    public void setExamTeacherName(String examTeacherName) {
        this.examTeacherName = examTeacherName;
    }

    public String getExamTeacherAbb() {
        return examTeacherAbb;
    }

    public void setExamTeacherAbb(String examTeacherAbb) {
        this.examTeacherAbb = examTeacherAbb;
    }

    public int getExamTeacherHasImage() {
        return examTeacherHasImage;
    }

    public void setExamTeacherHasImage(int examTeacherHasImage) {
        this.examTeacherHasImage = examTeacherHasImage;
    }

    public String getExamTeacherImageLink() {
        return examTeacherImageLink;
    }

    public void setExamTeacherImageLink(String examTeacherImageLink) {
        this.examTeacherImageLink = examTeacherImageLink;
    }

    public String getExamInTime() {
        return examInTime;
    }

    public void setExamInTime(String examInTime) {
        this.examInTime = examInTime;
    }
}