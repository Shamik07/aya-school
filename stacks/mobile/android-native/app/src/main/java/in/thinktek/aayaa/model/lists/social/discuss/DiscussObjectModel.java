package in.thinktek.aayaa.model.lists.social.discuss;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class DiscussObjectModel {
    @SerializedName("discuss")
    private final List<DiscussModel> listOfDiscussModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public DiscussObjectModel(List<DiscussModel> listOfDiscussModel, String errorMessage, boolean error) {
        this.listOfDiscussModel = listOfDiscussModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<DiscussModel> getListOfDiscussModel() {
        return listOfDiscussModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
