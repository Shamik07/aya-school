package in.thinktek.aayaa.model.lists.examSection.list.questions;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuestionPaperSectionsObjectModel {
    @SerializedName("sections")
    private final List<QuestionPaperSectionsModel> listOfQuestionPaperSectionsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public QuestionPaperSectionsObjectModel(List<QuestionPaperSectionsModel> listOfQuestionPaperSectionsModel,
                                            String errorMessage, boolean error) {
        this.listOfQuestionPaperSectionsModel = listOfQuestionPaperSectionsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<QuestionPaperSectionsModel> getListOfQuestionPaperSectionsModel() {
        return listOfQuestionPaperSectionsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
