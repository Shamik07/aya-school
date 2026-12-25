package in.thinktek.aayaa.model.lists.alumniManagement;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AlumniManagementBatchMainObjectModel {
    @SerializedName("batches")
    private final AlumniManagementBatchObjectModel alumniManagementBatchObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public AlumniManagementBatchMainObjectModel(AlumniManagementBatchObjectModel alumniManagementBatchObjectModel, String errorMessage, boolean error) {
        this.alumniManagementBatchObjectModel = alumniManagementBatchObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public AlumniManagementBatchObjectModel getAlumniManagementBatchObjectModel() {
        return alumniManagementBatchObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
