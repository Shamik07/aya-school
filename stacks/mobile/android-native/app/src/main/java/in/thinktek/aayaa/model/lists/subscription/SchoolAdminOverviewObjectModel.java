package in.thinktek.aayaa.model.lists.subscription;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolAdminOverviewObjectModel {
    @SerializedName("overview")
    private final SchoolAdminOverviewModel schoolAdminOverviewModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SchoolAdminOverviewObjectModel(SchoolAdminOverviewModel schoolAdminOverviewModel, String errorMessage, boolean error) {
        this.schoolAdminOverviewModel = schoolAdminOverviewModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public SchoolAdminOverviewModel getSchoolAdminOverviewModel() {
        return schoolAdminOverviewModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
