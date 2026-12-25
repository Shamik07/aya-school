package in.thinktek.aayaa.viewholder.examSection.list.questions;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class QuestionPaperSectionsListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int minDifficulty;
    private int maxDifficulty;
    private int sectionNumber;
    private int hasMultipleChoice;
    private int marks;
    private int timeNeeded;
    private int numberOfQuestions;
    private String errorMessage;
    private int questionPaperSectionId;
    private int questionPaperIsSet;

    private View coordinatorLayout;

    QuestionPaperSectionsListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof QuestionPaperSectionsListAbstractModelItem) {
            QuestionPaperSectionsListAbstractModelItem inItem = (QuestionPaperSectionsListAbstractModelItem) inObject;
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

    public int getMinDifficulty() {
        return minDifficulty;
    }

    public void setMinDifficulty(int minDifficulty) {
        this.minDifficulty = minDifficulty;
    }

    public int getMaxDifficulty() {
        return maxDifficulty;
    }

    public void setMaxDifficulty(int maxDifficulty) {
        this.maxDifficulty = maxDifficulty;
    }

    public int getSectionNumber() {
        return sectionNumber;
    }

    public void setSectionNumber(int sectionNumber) {
        this.sectionNumber = sectionNumber;
    }

    public int getHasMultipleChoice() {
        return hasMultipleChoice;
    }

    public void setHasMultipleChoice(int hasMultipleChoice) {
        this.hasMultipleChoice = hasMultipleChoice;
    }

    public int getMarks() {
        return marks;
    }

    public void setMarks(int marks) {
        this.marks = marks;
    }

    public int getTimeNeeded() {
        return timeNeeded;
    }

    public void setTimeNeeded(int timeNeeded) {
        this.timeNeeded = timeNeeded;
    }

    public int getNumberOfQuestions() {
        return numberOfQuestions;
    }

    public void setNumberOfQuestions(int numberOfQuestions) {
        this.numberOfQuestions = numberOfQuestions;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public int getQuestionPaperSectionId() {
        return questionPaperSectionId;
    }

    public void setQuestionPaperSectionId(int questionPaperSectionId) {
        this.questionPaperSectionId = questionPaperSectionId;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }

    public int getQuestionPaperIsSet() {
        return questionPaperIsSet;
    }

    public void setQuestionPaperIsSet(int questionPaperIsSet) {
        this.questionPaperIsSet = questionPaperIsSet;
    }
}