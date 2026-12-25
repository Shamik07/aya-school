package in.thinktek.aayaa.model.lists.examSection.list.questions;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class QuestionPaperSectionsModel {
    @SerializedName("a")
    private final int minDifficulty;
    @SerializedName("1")
    private final int maxDifficulty;

    @SerializedName("2")
    private final int sectionNumber;
    @SerializedName("3")
    private final int hasMultipleChoice;
    @SerializedName("4")
    private final int marks;
    @SerializedName("5")
    private final int timeNeeded;

    @SerializedName("6")
    private final int numberOfQuestions;
    @SerializedName("7")
    private final String errorMessage;
    @SerializedName("8")
    private final int questionPaperSectionId;

    public QuestionPaperSectionsModel(int minDifficulty, int maxDifficulty, int sectionNumber,
                                      int hasMultipleChoice, int marks, int timeNeeded,
                                      int numberOfQuestions, String errorMessage,
                                      int questionPaperSectionId) {
        this.minDifficulty = minDifficulty;
        this.maxDifficulty = maxDifficulty;
        this.sectionNumber = sectionNumber;
        this.hasMultipleChoice = hasMultipleChoice;
        this.marks = marks;
        this.timeNeeded = timeNeeded;
        this.numberOfQuestions = numberOfQuestions;
        this.errorMessage = errorMessage;
        this.questionPaperSectionId = questionPaperSectionId;
    }

    public int getMinDifficulty() {
        return minDifficulty;
    }

    public int getMaxDifficulty() {
        return maxDifficulty;
    }

    public int getSectionNumber() {
        return sectionNumber;
    }

    public int getHasMultipleChoice() {
        return hasMultipleChoice;
    }

    public int getMarks() {
        return marks;
    }

    public int getTimeNeeded() {
        return timeNeeded;
    }

    public int getNumberOfQuestions() {
        return numberOfQuestions;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public int getQuestionPaperSectionId() {
        return questionPaperSectionId;
    }
}
