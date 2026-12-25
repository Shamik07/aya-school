package in.thinktek.aayaa.model.lists.desk;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class LessonPlanListObjectModel {
    @SerializedName("lesson_plans")
    private final List<LessonPlanListModel> listOfLessonPlanListModels;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public LessonPlanListObjectModel(List<LessonPlanListModel> listOfLessonPlanListModels,
                                     String errorMessage, boolean error) {
        this.listOfLessonPlanListModels = listOfLessonPlanListModels;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<LessonPlanListModel> getListOfLessonPlanListModels() {
        return listOfLessonPlanListModels;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
