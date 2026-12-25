package in.thinktek.aayaa.model.lists.examSection.list.questions;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class QuestionBankQuestionsModel {
    @SerializedName("0")
    private final int questionBankId;
    @SerializedName("1")
    private final int schoolUsedCount;

    @SerializedName("2")
    private final int isPublic;
    @SerializedName("3")
    private final int usedCount;
    @SerializedName("4")
    private final int difficulty;
    @SerializedName("5")
    private final int timeNeeded;

    @SerializedName("6")
    private final int questionHasText;
    @SerializedName("7")
    private final String questionText;
    @SerializedName("8")
    private final int questionHasImage;
    @SerializedName("9")
    private final String questionImageLink;
    @SerializedName("a")
    private final int isMultipleChoice;

    @SerializedName("b")
    private final int isCreator;
    @SerializedName("c")
    private final String createdByUserName;
    @SerializedName("d")
    private final String createdByUserSubAccountType;
    @SerializedName("e")
    private final String dateCreated;

    @SerializedName("f")
    private final String subjectTitle;
    @SerializedName("g")
    private final String chapterTitle;

    public QuestionBankQuestionsModel(int questionBankId, int schoolUsedCount, int isPublic,
                                      int usedCount, int difficulty, int timeNeeded, int questionHasText,
                                      String questionText, int questionHasImage, String questionImageLink,
                                      int isMultipleChoice, int isCreator, String createdByUserName,
                                      String createdByUserSubAccountType, String dateCreated,
                                      String subjectTitle, String chapterTitle) {
        this.questionBankId = questionBankId;
        this.schoolUsedCount = schoolUsedCount;
        this.isPublic = isPublic;
        this.usedCount = usedCount;
        this.difficulty = difficulty;
        this.timeNeeded = timeNeeded;
        this.questionHasText = questionHasText;
        this.questionText = questionText;
        this.questionHasImage = questionHasImage;
        this.questionImageLink = questionImageLink;
        this.isMultipleChoice = isMultipleChoice;
        this.isCreator = isCreator;
        this.createdByUserName = createdByUserName;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.subjectTitle = subjectTitle;
        this.chapterTitle = chapterTitle;
    }

    public int getQuestionBankId() {
        return questionBankId;
    }

    public int getSchoolUsedCount() {
        return schoolUsedCount;
    }

    public int getIsPublic() {
        return isPublic;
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

    public int getQuestionHasImage() {
        return questionHasImage;
    }

    public String getQuestionImageLink() {
        return questionImageLink;
    }

    public int getIsMultipleChoice() {
        return isMultipleChoice;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }
}
