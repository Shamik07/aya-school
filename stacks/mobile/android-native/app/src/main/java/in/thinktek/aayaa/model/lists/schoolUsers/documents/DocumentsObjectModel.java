package in.thinktek.aayaa.model.lists.schoolUsers.documents;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class DocumentsObjectModel {
    @SerializedName("documents")
    private final List<DocumentsModel> listOfDocumentsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public DocumentsObjectModel(List<DocumentsModel> listOfDocumentsModel, String errorMessage, boolean error) {
        this.listOfDocumentsModel = listOfDocumentsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<DocumentsModel> getListOfDocumentsModel() {
        return listOfDocumentsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
