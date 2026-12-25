package in.thinktek.aayaa.viewholder.examSection.list;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class QuestionsOfQuestionPaperAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int questionPaperQuestionId;

    private int marks;
    private String chapterTitle;
    private int isLocal;
    private int usedCount;
    private int difficulty;
    private int timeNeeded;
    private int questionHasText;
    private String questionText;
    private String answerText;
    private int answerHasText;
    private int questionHasImage;
    private String questionImageLink;
    private int answerHasImage;
    private String answerImageLink;
    private int isMultipleChoice;
    private int hasChoiceOne;
    private int hasChoiceTwo;
    private int hasChoiceThree;
    private int hasChoiceFour;
    private String choiceOneText;
    private String choiceTwoText;
    private String choiceThreeText;
    private String choiceFourText;
    private int choiceOneIsAnswer;
    private int choiceTwoIsAnswer;
    private int choiceThreeIsAnswer;
    private int choiceFourIsAnswer;
    private int schoolUsedCount;
    private int questionPaperSectionId;

    private int numberOfQuestions;
    private String errorMessage;
    private int sectionTimeNeeded;
    private int sectionMarks;
    private int questionTime;
    private int questionMarks;
    private int numberOfQuestionSelected;
    private int sectionNumber;
    private int headerIsEmpty;

    private int questionPaperIsSet;
    
    private View coordinatorLayout;


    QuestionsOfQuestionPaperAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof QuestionsOfQuestionPaperAbstractModelItem) {
            QuestionsOfQuestionPaperAbstractModelItem inItem = (QuestionsOfQuestionPaperAbstractModelItem) inObject;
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

    public int getQuestionPaperQuestionId() {
        return questionPaperQuestionId;
    }

    public void setQuestionPaperQuestionId(int questionPaperQuestionId) {
        this.questionPaperQuestionId = questionPaperQuestionId;
    }

    public int getMarks() {
        return marks;
    }

    public void setMarks(int marks) {
        this.marks = marks;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public void setChapterTitle(String chapterTitle) {
        this.chapterTitle = chapterTitle;
    }

    public int getIsLocal() {
        return isLocal;
    }

    public void setIsLocal(int isLocal) {
        this.isLocal = isLocal;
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

    public String getAnswerText() {
        return answerText;
    }

    public void setAnswerText(String answerText) {
        this.answerText = answerText;
    }

    public int getAnswerHasText() {
        return answerHasText;
    }

    public void setAnswerHasText(int answerHasText) {
        this.answerHasText = answerHasText;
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

    public int getAnswerHasImage() {
        return answerHasImage;
    }

    public void setAnswerHasImage(int answerHasImage) {
        this.answerHasImage = answerHasImage;
    }

    public String getAnswerImageLink() {
        return answerImageLink;
    }

    public void setAnswerImageLink(String answerImageLink) {
        this.answerImageLink = answerImageLink;
    }

    public int getIsMultipleChoice() {
        return isMultipleChoice;
    }

    public void setIsMultipleChoice(int isMultipleChoice) {
        this.isMultipleChoice = isMultipleChoice;
    }

    public int getHasChoiceOne() {
        return hasChoiceOne;
    }

    public void setHasChoiceOne(int hasChoiceOne) {
        this.hasChoiceOne = hasChoiceOne;
    }

    public int getHasChoiceTwo() {
        return hasChoiceTwo;
    }

    public void setHasChoiceTwo(int hasChoiceTwo) {
        this.hasChoiceTwo = hasChoiceTwo;
    }

    public int getHasChoiceThree() {
        return hasChoiceThree;
    }

    public void setHasChoiceThree(int hasChoiceThree) {
        this.hasChoiceThree = hasChoiceThree;
    }

    public int getHasChoiceFour() {
        return hasChoiceFour;
    }

    public void setHasChoiceFour(int hasChoiceFour) {
        this.hasChoiceFour = hasChoiceFour;
    }

    public String getChoiceOneText() {
        return choiceOneText;
    }

    public void setChoiceOneText(String choiceOneText) {
        this.choiceOneText = choiceOneText;
    }

    public String getChoiceTwoText() {
        return choiceTwoText;
    }

    public void setChoiceTwoText(String choiceTwoText) {
        this.choiceTwoText = choiceTwoText;
    }

    public String getChoiceThreeText() {
        return choiceThreeText;
    }

    public void setChoiceThreeText(String choiceThreeText) {
        this.choiceThreeText = choiceThreeText;
    }

    public String getChoiceFourText() {
        return choiceFourText;
    }

    public void setChoiceFourText(String choiceFourText) {
        this.choiceFourText = choiceFourText;
    }

    public int getChoiceOneIsAnswer() {
        return choiceOneIsAnswer;
    }

    public void setChoiceOneIsAnswer(int choiceOneIsAnswer) {
        this.choiceOneIsAnswer = choiceOneIsAnswer;
    }

    public int getChoiceTwoIsAnswer() {
        return choiceTwoIsAnswer;
    }

    public void setChoiceTwoIsAnswer(int choiceTwoIsAnswer) {
        this.choiceTwoIsAnswer = choiceTwoIsAnswer;
    }

    public int getChoiceThreeIsAnswer() {
        return choiceThreeIsAnswer;
    }

    public void setChoiceThreeIsAnswer(int choiceThreeIsAnswer) {
        this.choiceThreeIsAnswer = choiceThreeIsAnswer;
    }

    public int getChoiceFourIsAnswer() {
        return choiceFourIsAnswer;
    }

    public void setChoiceFourIsAnswer(int choiceFourIsAnswer) {
        this.choiceFourIsAnswer = choiceFourIsAnswer;
    }

    public int getSchoolUsedCount() {
        return schoolUsedCount;
    }

    public void setSchoolUsedCount(int schoolUsedCount) {
        this.schoolUsedCount = schoolUsedCount;
    }

    public int getQuestionPaperSectionId() {
        return questionPaperSectionId;
    }

    public void setQuestionPaperSectionId(int questionPaperSectionId) {
        this.questionPaperSectionId = questionPaperSectionId;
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

    public int getSectionTimeNeeded() {
        return sectionTimeNeeded;
    }

    public void setSectionTimeNeeded(int sectionTimeNeeded) {
        this.sectionTimeNeeded = sectionTimeNeeded;
    }

    public int getSectionMarks() {
        return sectionMarks;
    }

    public void setSectionMarks(int sectionMarks) {
        this.sectionMarks = sectionMarks;
    }

    public int getQuestionTime() {
        return questionTime;
    }

    public void setQuestionTime(int questionTime) {
        this.questionTime = questionTime;
    }

    public int getQuestionMarks() {
        return questionMarks;
    }

    public void setQuestionMarks(int questionMarks) {
        this.questionMarks = questionMarks;
    }

    public int getNumberOfQuestionSelected() {
        return numberOfQuestionSelected;
    }

    public void setNumberOfQuestionSelected(int numberOfQuestionSelected) {
        this.numberOfQuestionSelected = numberOfQuestionSelected;
    }

    public int getSectionNumber() {
        return sectionNumber;
    }

    public void setSectionNumber(int sectionNumber) {
        this.sectionNumber = sectionNumber;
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

    public int getHeaderIsEmpty() {
        return headerIsEmpty;
    }

    public void setHeaderIsEmpty(int headerIsEmpty) {
        this.headerIsEmpty = headerIsEmpty;
    }
}