package in.thinktek.aayaa.model.lists;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SettingListModel {
    @SerializedName("settings")
    private final List<SettingsModel> listOfSettingsModel;
    @SerializedName("headers")
    private final String[] headers;

    public SettingListModel(List<SettingsModel> listOfSettingsModel, String[] headers) {
        this.listOfSettingsModel = listOfSettingsModel;
        this.headers = headers;
    }

    public List<SettingsModel> getListOfSettingsModel() {
        return listOfSettingsModel;
    }

    public String[] getHeaders() {
        return headers;
    }
}
