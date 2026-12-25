package in.thinktek.aayaa.model.lists.help;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class HelpHeadersModel {
    @SerializedName("1")
    private final String userAccountTypeParent;

    public HelpHeadersModel(String userAccountTypeParent) {
        this.userAccountTypeParent = userAccountTypeParent;
    }

    public String getUserAccountTypeParent() {
        return userAccountTypeParent;
    }
}
