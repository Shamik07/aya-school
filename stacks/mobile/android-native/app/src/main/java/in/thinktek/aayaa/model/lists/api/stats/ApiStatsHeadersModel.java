package in.thinktek.aayaa.model.lists.api.stats;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class ApiStatsHeadersModel {
    @SerializedName("1")
    public String userAccountType;

    public ApiStatsHeadersModel(String userAccountType) {
        this.userAccountType = userAccountType;
    }

    public String getUserAccountType() {
        return userAccountType;
    }
}