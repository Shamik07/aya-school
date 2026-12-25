package in.thinktek.aayaa.model.lists.subscription;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolAdminDashboardObjectModel {
    @SerializedName("dashboard")
    private final SchoolAdminDashboardModel schoolAdminDashboardModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SchoolAdminDashboardObjectModel(SchoolAdminDashboardModel schoolAdminDashboardModel, String errorMessage, boolean error) {
        this.schoolAdminDashboardModel = schoolAdminDashboardModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public SchoolAdminDashboardModel getSchoolAdminDashboardModel() {
        return schoolAdminDashboardModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
