package in.thinktek.aayaa.viewholder.examSection.list.questions;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class QuestionBankQuestionsListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int questionBankId;
    private int schoolUsedCount;

    private int isPublic;
    private int usedCount;
    private int difficulty;
    private int timeNeeded;

    private int questionHasText;
    private String questionText;
    private int questionHasImage;
    private String questionImageLink;
    private int isMultipleChoice;

    private int isCreator;
    private String createdByUserName;
    private String createdByUserSubAccountType;
    private String dateCreated;

    private String subjectTitle;
    private String chapterTitle;

    private int showChapterName;
    private int showSubjectName;

    private View coordinatorLayout;

    QuestionBankQuestionsListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof QuestionBankQuestionsListAbstractModelItem) {
            QuestionBankQuestionsListAbstractModelItem inItem = (QuestionBankQuestionsListAbstractModelItem) inObject;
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

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public int getQuestionBankId() {
        return questionBankId;
    }

    public void setQuestionBankId(int questionBankId) {
        this.questionBankId = questionBankId;
    }

    public int getSchoolUsedCount() {
        return schoolUsedCount;
    }

    public void setSchoolUsedCount(int schoolUsedCount) {
        this.schoolUsedCount = schoolUsedCount;
    }

    public int getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(int isPublic) {
        this.isPublic = isPublic;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public void setUsedCount(int usedCount) {
        this.usedCount = usedCount;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(int difficulty) {
        this.difficulty = difficulty;
    }

    public int getTimeNeeded() {
        return timeNeeded;
    }

    public void setTimeNeeded(int timeNeeded) {
        this.timeNeeded = timeNeeded;
    }

    public int getQuestionHasText() {
        return questionHasText;
    }

    public void setQuestionHasText(int questionHasText) {
        this.questionHasText = questionHasText;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public int getQuestionHasImage() {
        return questionHasImage;
    }

    public void setQuestionHasImage(int questionHasImage) {
        this.questionHasImage = questionHasImage;
    }

    public String getQuestionImageLink() {
        return questionImageLink;
    }

    public void setQuestionImageLink(String questionImageLink) {
        this.questionImageLink = questionImageLink;
    }

    public int getIsMultipleChoice() {
        return isMultipleChoice;
    }

    public void setIsMultipleChoice(int isMultipleChoice) {
        this.isMultipleChoice = isMultipleChoice;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public void setIsCreator(int isCreator) {
        this.isCreator = isCreator;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public void setCreatedByUserName(String createdByUserName) {
        this.createdByUserName = createdByUserName;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public void setCreatedByUserSubAccountType(String createdByUserSubAccountType) {
        this.createdByUserSubAccountType = createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public void setChapterTitle(String chapterTitle) {
        this.chapterTitle = chapterTitle;
    }

    public int getShowChapterName() {
        return showChapterName;
    }

    public void setShowChapterName(int showChapterName) {
        this.showChapterName = showChapterName;
    }

    public int getShowSubjectName() {
        return showSubjectName;
    }

    public void setShowSubjectName(int showSubjectName) {
        this.showSubjectName = showSubjectName;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}