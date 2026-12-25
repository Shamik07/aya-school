package in.thinktek.aayaa.model.lists.examSection.list;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class SectionsOfQuestionPaperModel {
    @SerializedName("z")
    private final int questionPaperSectionId;
    @SerializedName("1")
    private final int numberOfQuestions;

    @SerializedName("2")
    private final String errorMessage;
    @SerializedName("3")
    private final int sectionTimeNeeded;
    @SerializedName("4")
    private final int sectionMarks;
    @SerializedName("5")
    private final int questionTime;

    @SerializedName("6")
    private final int questionMarks;
    @SerializedName("7")
    private final int numberOfQuestionSelected;
    @SerializedName("8")
    private final int sectionNumber;

    public SectionsOfQuestionPaperModel(int questionPaperSectionId, int numberOfQuestions,
                                        String errorMessage, int sectionTimeNeeded, int sectionMarks,
                                        int questionTime, int questionMarks, int numberOfQuestionSelected,
                                        int sectionNumber) {
        this.questionPaperSectionId = questionPaperSectionId;
        this.numberOfQuestions = numberOfQuestions;
        this.errorMessage = errorMessage;
        this.sectionTimeNeeded = sectionTimeNeeded;
        this.sectionMarks = sectionMarks;
        this.questionTime = questionTime;
        this.questionMarks = questionMarks;
        this.numberOfQuestionSelected = numberOfQuestionSelected;
        this.sectionNumber = sectionNumber;
    }

    public int getQuestionPaperSectionId() {
        return questionPaperSectionId;
    }

    public int getNumberOfQuestions() {
        return numberOfQuestions;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public int getSectionTimeNeeded() {
        return sectionTimeNeeded;
    }

    public int getSectionMarks() {
        return sectionMarks;
    }

    public int getQuestionTime() {
        return questionTime;
    }

    public int getQuestionMarks() {
        return questionMarks;
    }

    public int getNumberOfQuestionSelected() {
        return numberOfQuestionSelected;
    }

    public int getSectionNumber() {
        return sectionNumber;
    }
}
