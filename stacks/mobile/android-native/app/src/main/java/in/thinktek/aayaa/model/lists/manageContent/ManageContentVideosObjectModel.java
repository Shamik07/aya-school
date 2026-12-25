package in.thinktek.aayaa.model.lists.manageContent;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentVideosObjectModel {
    @SerializedName("manage_content_videos")
    private final List<ManageContentVideosModel> listOfManageContentVideosModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageContentVideosObjectModel(List<ManageContentVideosModel> listOfManageContentVideosModel, String errorMessage, boolean error) {
        this.listOfManageContentVideosModel = listOfManageContentVideosModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageContentVideosModel> getListOfManageContentVideosModel() {
        return listOfManageContentVideosModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
