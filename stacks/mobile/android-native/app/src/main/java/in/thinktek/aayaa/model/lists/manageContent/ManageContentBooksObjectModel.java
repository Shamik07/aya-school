package in.thinktek.aayaa.model.lists.manageContent;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentBooksObjectModel {
    @SerializedName("manage_content_books")
    private final List<ManageContentBooksModel> listOfManageContentBooksModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageContentBooksObjectModel(List<ManageContentBooksModel> listOfManageContentBooksModel, String errorMessage, boolean error) {
        this.listOfManageContentBooksModel = listOfManageContentBooksModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageContentBooksModel> getListOfManageContentBooksModel() {
        return listOfManageContentBooksModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
