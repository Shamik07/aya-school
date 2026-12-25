package in.thinktek.aayaa.model.lists.examSection.list;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuestionsOfQuestionPaperObjectModel {
    @SerializedName("1")
    private final List<SectionsOfQuestionPaperModel> listOfSectionsOfQuestionPaperModel;
    @SerializedName("2")
    private final List<QuestionsOfQuestionPaperModel> listOfQuestionsOfQuestionPaperModel;

    public QuestionsOfQuestionPaperObjectModel(List<SectionsOfQuestionPaperModel> listOfSectionsOfQuestionPaperModel,
                                               List<QuestionsOfQuestionPaperModel> listOfQuestionsOfQuestionPaperModel) {
        this.listOfSectionsOfQuestionPaperModel = listOfSectionsOfQuestionPaperModel;
        this.listOfQuestionsOfQuestionPaperModel = listOfQuestionsOfQuestionPaperModel;
    }

    public List<SectionsOfQuestionPaperModel> getListOfSectionsOfQuestionPaperModel() {
        return listOfSectionsOfQuestionPaperModel;
    }

    public List<QuestionsOfQuestionPaperModel> getListOfQuestionsOfQuestionPaperModel() {
        return listOfQuestionsOfQuestionPaperModel;
    }
}
