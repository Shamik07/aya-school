package in.thinktek.aayaa.model.lists.library.quiz;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class PopQuizLeaderBoardObjectModel {
    @SerializedName("students")
    private final List<PopQuizLeaderBoardModel> listOfPopQuizLeaderBoardModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public PopQuizLeaderBoardObjectModel(List<PopQuizLeaderBoardModel> listOfPopQuizLeaderBoardModel
            , String errorMessage, boolean error) {
        this.listOfPopQuizLeaderBoardModel = listOfPopQuizLeaderBoardModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<PopQuizLeaderBoardModel> getListOfPopQuizLeaderBoardModel() {
        return listOfPopQuizLeaderBoardModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
