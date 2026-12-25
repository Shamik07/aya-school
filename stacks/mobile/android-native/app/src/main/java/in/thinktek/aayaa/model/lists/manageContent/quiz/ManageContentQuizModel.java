package in.thinktek.aayaa.model.lists.manageContent.quiz;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ManageContentQuizModel {
    @SerializedName("1")
    private final int quizDatabaseId;
    @SerializedName("2")
    private final String quizDatabaseQuestion;
    @SerializedName("3")
    private final int quizDatabaseQuestionHasText;
    @SerializedName("4")
    private final String quizDatabaseQuestionImageLink;
    @SerializedName("5")
    private final int quizDatabaseQuestionHasImage;

    @SerializedName("6")
    private final int quizDatabaseNumberOfOptions;
    @SerializedName("7")
    private final int usedCount;
    @SerializedName("8")
    private final int correctlyAnsweredCount;
    @SerializedName("9")
    private final String subjectTitle;

    @SerializedName("a")
    private final String chapterName;
    @SerializedName("b")
    private final String dateCreated;

    public ManageContentQuizModel(int quizDatabaseId, String quizDatabaseQuestion, int quizDatabaseQuestionHasText,
                                  String quizDatabaseQuestionImageLink, int quizDatabaseQuestionHasImage,
                                  int quizDatabaseNumberOfOptions, int usedCount, int correctlyAnsweredCount,
                                  String subjectTitle, String chapterName,
                                  String dateCreated) {
        this.quizDatabaseId = quizDatabaseId;
        this.quizDatabaseQuestion = quizDatabaseQuestion;
        this.quizDatabaseQuestionHasText = quizDatabaseQuestionHasText;
        this.quizDatabaseQuestionImageLink = quizDatabaseQuestionImageLink;
        this.quizDatabaseQuestionHasImage = quizDatabaseQuestionHasImage;
        this.quizDatabaseNumberOfOptions = quizDatabaseNumberOfOptions;
        this.usedCount = usedCount;
        this.correctlyAnsweredCount = correctlyAnsweredCount;
        this.subjectTitle = subjectTitle;
        this.chapterName = chapterName;
        this.dateCreated = dateCreated;
    }

    public int getQuizDatabaseId() {
        return quizDatabaseId;
    }

    public String getQuizDatabaseQuestion() {
        return quizDatabaseQuestion;
    }

    public int getQuizDatabaseQuestionHasText() {
        return quizDatabaseQuestionHasText;
    }

    public String getQuizDatabaseQuestionImageLink() {
        return quizDatabaseQuestionImageLink;
    }

    public int getQuizDatabaseQuestionHasImage() {
        return quizDatabaseQuestionHasImage;
    }

    public int getQuizDatabaseNumberOfOptions() {
        return quizDatabaseNumberOfOptions;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public int getCorrectlyAnsweredCount() {
        return correctlyAnsweredCount;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public String getChapterName() {
        return chapterName;
    }

    public String getDateCreated() {
        return dateCreated;
    }
}
