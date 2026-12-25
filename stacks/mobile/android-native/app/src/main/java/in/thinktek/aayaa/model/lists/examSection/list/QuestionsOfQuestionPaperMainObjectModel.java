package in.thinktek.aayaa.model.lists.examSection.list;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuestionsOfQuestionPaperMainObjectModel {
    @SerializedName("questions")
    private final QuestionsOfQuestionPaperObjectModel questionsOfQuestionPaperObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public QuestionsOfQuestionPaperMainObjectModel(QuestionsOfQuestionPaperObjectModel questionsOfQuestionPaperObjectModel,
                                                   String errorMessage, boolean error) {
        this.questionsOfQuestionPaperObjectModel = questionsOfQuestionPaperObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public QuestionsOfQuestionPaperObjectModel getQuestionsOfQuestionPaperObjectModel() {
        return questionsOfQuestionPaperObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
