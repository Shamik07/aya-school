package in.thinktek.aayaa.model.lists;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SettingsModel {
    @SerializedName("1")
    private final int settingId;
    @SerializedName("2")
    private final int isOn;
    @SerializedName("3")
    private final String title;
    @SerializedName("4")
    private final String type;

    public SettingsModel(int settingId, int isOn, String title, String type) {
        this.settingId = settingId;
        this.isOn = isOn;
        this.title = title;
        this.type = type;
    }

    public int getSettingId() {
        return settingId;
    }

    public int getIsOn() {
        return isOn;
    }

    public String getTitle() {
        return title;
    }

    public String getType() {
        return type;
    }
}
