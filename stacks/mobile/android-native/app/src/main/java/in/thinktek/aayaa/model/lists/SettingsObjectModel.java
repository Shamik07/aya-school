package in.thinktek.aayaa.model.lists;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SettingsObjectModel {
    @SerializedName("1")
    private final SettingListModel settingListModel;
    @SerializedName("2")
    private final String errorMessage;
    @SerializedName("3")
    private final boolean error;

    public SettingsObjectModel(SettingListModel settingListModel, String errorMessage, boolean error) {
        this.settingListModel = settingListModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public SettingListModel getSettingListModel() {
        return settingListModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
