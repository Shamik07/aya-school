package in.thinktek.aayaa.model.lists.manageContent.quiz.quizDataSet;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class QuizDataSetModel {
    @SerializedName("1")
    private final int quizDatabaseId;
    @SerializedName("2")
    private final int questionHasText;
    @SerializedName("3")
    private final String question;
    @SerializedName("4")
    private final int questionHasImage;
    @SerializedName("5")
    private final String questionImageLink;
    @SerializedName("6")
    private final int numberOfOptions;
    @SerializedName("7")
    private final String optionA;
    @SerializedName("8")
    private final String optionB;
    @SerializedName("9")
    private final String optionC;
    @SerializedName("a")
    private final String optionD;
    @SerializedName("b")
    private final int optionAIsAnswer;
    @SerializedName("c")
    private final int optionBIsAnswer;
    @SerializedName("d")
    private final int optionCIsAnswer;
    @SerializedName("e")
    private final int optionDIsAnswer;

    public QuizDataSetModel(int quizDatabaseId, int questionHasText, String question,
                            int questionHasImage, String questionImageLink, int numberOfOptions,
                            String optionA, String optionB, String optionC, String optionD,
                            int optionAIsAnswer, int optionBIsAnswer, int optionCIsAnswer,
                            int optionDIsAnswer) {
        this.quizDatabaseId = quizDatabaseId;
        this.questionHasText = questionHasText;
        this.question = question;
        this.questionHasImage = questionHasImage;
        this.questionImageLink = questionImageLink;
        this.numberOfOptions = numberOfOptions;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.optionAIsAnswer = optionAIsAnswer;
        this.optionBIsAnswer = optionBIsAnswer;
        this.optionCIsAnswer = optionCIsAnswer;
        this.optionDIsAnswer = optionDIsAnswer;
    }

    public int getQuizDatabaseId() {
        return quizDatabaseId;
    }

    public int getQuestionHasText() {
        return questionHasText;
    }

    public String getQuestion() {
        return question;
    }

    public int getQuestionHasImage() {
        return questionHasImage;
    }

    public String getQuestionImageLink() {
        return questionImageLink;
    }

    public int getNumberOfOptions() {
        return numberOfOptions;
    }

    public String getOptionA() {
        return optionA;
    }

    public String getOptionB() {
        return optionB;
    }

    public String getOptionC() {
        return optionC;
    }

    public String getOptionD() {
        return optionD;
    }

    public int getOptionAIsAnswer() {
        return optionAIsAnswer;
    }

    public int getOptionBIsAnswer() {
        return optionBIsAnswer;
    }

    public int getOptionCIsAnswer() {
        return optionCIsAnswer;
    }

    public int getOptionDIsAnswer() {
        return optionDIsAnswer;
    }
}
