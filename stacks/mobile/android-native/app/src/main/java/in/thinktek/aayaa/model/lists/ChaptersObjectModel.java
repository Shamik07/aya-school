package in.thinktek.aayaa.model.lists;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ChaptersObjectModel {
    @SerializedName("chapters")
    private final List<ChaptersModel> listOfChaptersModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ChaptersObjectModel(List<ChaptersModel> listOfChaptersModel, String errorMessage, boolean error) {
        this.listOfChaptersModel = listOfChaptersModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ChaptersModel> getListOfChaptersModel() {
        return listOfChaptersModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
