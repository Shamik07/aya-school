package in.thinktek.aayaa.model.individual.examSection;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualQuestionBankQuestionModel {
    @SerializedName("1")
    private final int questionBankId;
    @SerializedName("2")
    private final int schoolId;
    @SerializedName("3")
    private final int isPublic;
    
    @SerializedName("4")
    private final int chapterId;
    @SerializedName("5")
    private final String chapterName;
    @SerializedName("6")
    private final String chapterAbb;
    @SerializedName("7")
    private final int chapterHasImage;
    @SerializedName("8")
    private final String chapterImageLink;

    @SerializedName("9")
    private final int subjectId;
    @SerializedName("a")
    private final String subjectTitle;
    @SerializedName("b")
    private final int subjectHasImage;
    @SerializedName("c")
    private final String subjectImageLink;
    @SerializedName("d")
    private final String subjectAbb;

    @SerializedName("e")
    private final int isDeleted;
    @SerializedName("f")
    private final String createdByUserName;
    @SerializedName("g")
    private final int createdByUserHasImage;
    @SerializedName("h")
    private final String createdByUserSubAccountType;
    @SerializedName("i")
    private final String createdByUserImageLink;
    @SerializedName("j")
    private final String createdByUserAbb;
    @SerializedName("k")
    private final String createdByUserDescription;
    @SerializedName("l")
    private final String dateCreated;
    @SerializedName("m")
    private final String dateModified;
    
    @SerializedName("n")
    private final int isCreator;
    @SerializedName("o")
    private final int usedCount;
    @SerializedName("p")
    private final int difficulty;
    @SerializedName("q")
    private final int timeNeeded;

    @SerializedName("r")
    private final int questionHasText;
    @SerializedName("s")
    private final String questionText;
    @SerializedName("t")
    private final int answerHasText;
    @SerializedName("u")
    private final String answerText;
    @SerializedName("v")
    private final int questionHasImage;
    @SerializedName("w")
    private final String questionImageLink;
    @SerializedName("x")
    private final int answerHasImage;
    @SerializedName("y")
    private final String answerImageLink;

    @SerializedName("z")
    private final int isMultipleChoice;
    @SerializedName("a1")
    private final int hasChoiceOne;
    @SerializedName("a2")
    private final int hasChoiceTwo;
    @SerializedName("a3")
    private final int hasChoiceThree;
    @SerializedName("a4")
    private final int hasChoiceFour;

    @SerializedName("a5")
    private final int choiceOneIsAnswer;
    @SerializedName("a6")
    private final int choiceTwoIsAnswer;
    @SerializedName("a7")
    private final int choiceThreeIsAnswer;
    @SerializedName("a8")
    private final int choiceFourIsAnswer;

    @SerializedName("a9")
    private final String choiceOneText;
    @SerializedName("b1")
    private final String choiceTwoText;
    @SerializedName("b2")
    private final String choiceThreeText;
    @SerializedName("b3")
    private final String choiceFourText;

    public IndividualQuestionBankQuestionModel(int questionBankId, int schoolId, int isPublic,
                                               int chapterId, String chapterName, String chapterAbb,
                                               int chapterHasImage, String chapterImageLink, int subjectId,
                                               String subjectTitle, int subjectHasImage, String subjectImageLink,
                                               String subjectAbb, int isDeleted, String createdByUserName,
                                               int createdByUserHasImage, String createdByUserSubAccountType,
                                               String createdByUserImageLink, String createdByUserAbb,
                                               String createdByUserDescription, String dateCreated, String dateModified,
                                               int isCreator, int usedCount, int difficulty, int timeNeeded,
                                               int questionHasText, String questionText, int answerHasText,
                                               String answerText, int questionHasImage, String questionImageLink,
                                               int answerHasImage, String answerImageLink, int isMultipleChoice,
                                               int hasChoiceOne, int hasChoiceTwo, int hasChoiceThree,
                                               int hasChoiceFour, int choiceOneIsAnswer, int choiceTwoIsAnswer,
                                               int choiceThreeIsAnswer, int choiceFourIsAnswer, String choiceOneText,
                                               String choiceTwoText, String choiceThreeText, String choiceFourText) {
        this.questionBankId = questionBankId;
        this.schoolId = schoolId;
        this.isPublic = isPublic;
        this.chapterId = chapterId;
        this.chapterName = chapterName;
        this.chapterAbb = chapterAbb;
        this.chapterHasImage = chapterHasImage;
        this.chapterImageLink = chapterImageLink;
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserDescription = createdByUserDescription;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.isCreator = isCreator;
        this.usedCount = usedCount;
        this.difficulty = difficulty;
        this.timeNeeded = timeNeeded;
        this.questionHasText = questionHasText;
        this.questionText = questionText;
        this.answerHasText = answerHasText;
        this.answerText = answerText;
        this.questionHasImage = questionHasImage;
        this.questionImageLink = questionImageLink;
        this.answerHasImage = answerHasImage;
        this.answerImageLink = answerImageLink;
        this.isMultipleChoice = isMultipleChoice;
        this.hasChoiceOne = hasChoiceOne;
        this.hasChoiceTwo = hasChoiceTwo;
        this.hasChoiceThree = hasChoiceThree;
        this.hasChoiceFour = hasChoiceFour;
        this.choiceOneIsAnswer = choiceOneIsAnswer;
        this.choiceTwoIsAnswer = choiceTwoIsAnswer;
        this.choiceThreeIsAnswer = choiceThreeIsAnswer;
        this.choiceFourIsAnswer = choiceFourIsAnswer;
        this.choiceOneText = choiceOneText;
        this.choiceTwoText = choiceTwoText;
        this.choiceThreeText = choiceThreeText;
        this.choiceFourText = choiceFourText;
    }

    public int getQuestionBankId() {
        return questionBankId;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public int getIsPublic() {
        return isPublic;
    }

    public int getChapterId() {
        return chapterId;
    }

    public String getChapterName() {
        return chapterName;
    }

    public String getChapterAbb() {
        return chapterAbb;
    }

    public int getChapterHasImage() {
        return chapterHasImage;
    }

    public String getChapterImageLink() {
        return chapterImageLink;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserDescription() {
        return createdByUserDescription;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public int getIsCreator() {
        return isCreator;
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

    public int getAnswerHasText() {
        return answerHasText;
    }

    public String getAnswerText() {
        return answerText;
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
}
