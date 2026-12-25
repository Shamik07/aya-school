package in.thinktek.aayaa.model.lists.desk;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class LessonPlanPagesListObjectModel {
    @SerializedName("lesson_plan_pages")
    private final List<LessonPlanPagesListModel> listOfLessonPlanPagesListModels;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public LessonPlanPagesListObjectModel(List<LessonPlanPagesListModel> listOfLessonPlanPagesListModels,
                                          String errorMessage, boolean error) {
        this.listOfLessonPlanPagesListModels = listOfLessonPlanPagesListModels;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<LessonPlanPagesListModel> getListOfLessonPlanPagesListModels() {
        return listOfLessonPlanPagesListModels;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
