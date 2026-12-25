package in.thinktek.aayaa.model.lists.manageContent;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentGifsObjectModel {
    @SerializedName("manage_content_gifs")
    private final List<ManageContentGifsModel> listOfManageContentGifsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageContentGifsObjectModel(List<ManageContentGifsModel> listOfManageContentGifsModel,
                                        String errorMessage, boolean error) {
        this.listOfManageContentGifsModel = listOfManageContentGifsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageContentGifsModel> getListOfManageContentGifsModel() {
        return listOfManageContentGifsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
