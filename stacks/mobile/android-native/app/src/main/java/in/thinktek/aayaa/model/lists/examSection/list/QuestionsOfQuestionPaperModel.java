package in.thinktek.aayaa.model.lists.examSection.list;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class QuestionsOfQuestionPaperModel {
    @SerializedName("z")
    private final int questionPaperQuestionId;
    @SerializedName("1")
    private final int marks;

    @SerializedName("2")
    private final String chapterTitle;
    @SerializedName("3")
    private final int isLocal;
    @SerializedName("4")
    private final int usedCount;
    @SerializedName("5")
    private final int difficulty;
    @SerializedName("6")
    private final int timeNeeded;

    @SerializedName("7")
    private final int questionHasText;
    @SerializedName("8")
    private final String questionText;
    @SerializedName("9")
    private final String answerText;
    @SerializedName("a")
    private final int answerHasText;

    @SerializedName("b")
    private final int questionHasImage;
    @SerializedName("c")
    private final String questionImageLink;
    @SerializedName("d")
    private final int answerHasImage;
    @SerializedName("e")
    private final String answerImageLink;
    @SerializedName("f")
    private final int isMultipleChoice;

    @SerializedName("g")
    private final int hasChoiceOne;
    @SerializedName("h")
    private final int hasChoiceTwo;
    @SerializedName("i")
    private final int hasChoiceThree;
    @SerializedName("j")
    private final int hasChoiceFour;

    @SerializedName("k")
    private final String choiceOneText;
    @SerializedName("l")
    private final String choiceTwoText;
    @SerializedName("m")
    private final String choiceThreeText;
    @SerializedName("n")
    private final String choiceFourText;

    @SerializedName("o")
    private final int choiceOneIsAnswer;
    @SerializedName("p")
    private final int choiceTwoIsAnswer;
    @SerializedName("q")
    private final int choiceThreeIsAnswer;
    @SerializedName("r")
    private final int choiceFourIsAnswer;

    @SerializedName("s")
    private final int schoolUsedCount;
    @SerializedName("t")
    private final int questionPaperSectionId;

    public QuestionsOfQuestionPaperModel(int questionPaperQuestionId, int marks, String chapterTitle,
                                         int isLocal, int usedCount, int difficulty, int timeNeeded,
                                         int questionHasText, String questionText, String answerText,
                                         int answerHasText, int questionHasImage, String questionImageLink,
                                         int answerHasImage, String answerImageLink, int isMultipleChoice,
                                         int hasChoiceOne, int hasChoiceTwo, int hasChoiceThree,
                                         int hasChoiceFour, String choiceOneText, String choiceTwoText,
                                         String choiceThreeText, String choiceFourText,
                                         int choiceOneIsAnswer, int choiceTwoIsAnswer,
                                         int choiceThreeIsAnswer, int choiceFourIsAnswer,
                                         int schoolUsedCount, int questionPaperSectionId) {
        this.questionPaperQuestionId = questionPaperQuestionId;
        this.marks = marks;
        this.chapterTitle = chapterTitle;
        this.isLocal = isLocal;
        this.usedCount = usedCount;
        this.difficulty = difficulty;
        this.timeNeeded = timeNeeded;
        this.questionHasText = questionHasText;
        this.questionText = questionText;
        this.answerText = answerText;
        this.answerHasText = answerHasText;
        this.questionHasImage = questionHasImage;
        this.questionImageLink = questionImageLink;
        this.answerHasImage = answerHasImage;
        this.answerImageLink = answerImageLink;
        this.isMultipleChoice = isMultipleChoice;
        this.hasChoiceOne = hasChoiceOne;
        this.hasChoiceTwo = hasChoiceTwo;
        this.hasChoiceThree = hasChoiceThree;
        this.hasChoiceFour = hasChoiceFour;
        this.choiceOneText = choiceOneText;
        this.choiceTwoText = choiceTwoText;
        this.choiceThreeText = choiceThreeText;
        this.choiceFourText = choiceFourText;
        this.choiceOneIsAnswer = choiceOneIsAnswer;
        this.choiceTwoIsAnswer = choiceTwoIsAnswer;
        this.choiceThreeIsAnswer = choiceThreeIsAnswer;
        this.choiceFourIsAnswer = choiceFourIsAnswer;
        this.schoolUsedCount = schoolUsedCount;
        this.questionPaperSectionId = questionPaperSectionId;
    }

    public int getQuestionPaperQuestionId() {
        return questionPaperQuestionId;
    }

    public int getMarks() {
        return marks;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public int getIsLocal() {
        return isLocal;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public int getTimeNeeded() {
        return timeNeeded;
    }

    public int getQuestionHasText() {
        return questionHasText;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String getAnswerText() {
        return answerText;
    }

    public int getAnswerHasText() {
        return answerHasText;
    }

    public int getQuestionHasImage() {
        return questionHasImage;
    }

    public String getQuestionImageLink() {
        return questionImageLink;
    }

    public int getAnswerHasImage() {
        return answerHasImage;
    }

    public String getAnswerImageLink() {
        return answerImageLink;
    }

    public int getIsMultipleChoice() {
        return isMultipleChoice;
    }

    public int getHasChoiceOne() {
        return hasChoiceOne;
    }

    public int getHasChoiceTwo() {
        return hasChoiceTwo;
    }

    public int getHasChoiceThree() {
        return hasChoiceThree;
    }

    public int getHasChoiceFour() {
        return hasChoiceFour;
    }

    public String getChoiceOneText() {
        return choiceOneText;
    }

    public String getChoiceTwoText() {
        return choiceTwoText;
    }

    public String getChoiceThreeText() {
        return choiceThreeText;
    }

    public String getChoiceFourText() {
        return choiceFourText;
    }

    public int getChoiceOneIsAnswer() {
        return choiceOneIsAnswer;
    }

    public int getChoiceTwoIsAnswer() {
        return choiceTwoIsAnswer;
    }

    public int getChoiceThreeIsAnswer() {
        return choiceThreeIsAnswer;
    }

    public int getChoiceFourIsAnswer() {
        return choiceFourIsAnswer;
    }

    public int getSchoolUsedCount() {
        return schoolUsedCount;
    }

    public int getQuestionPaperSectionId() {
        return questionPaperSectionId;
    }
}
