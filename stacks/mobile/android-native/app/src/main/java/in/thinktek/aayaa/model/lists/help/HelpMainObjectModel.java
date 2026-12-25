package in.thinktek.aayaa.model.lists.help;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class HelpMainObjectModel {
    @SerializedName("help")
    private final HelpObjectModel helpObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public HelpMainObjectModel(HelpObjectModel helpObjectModel, String errorMessage, boolean error) {
        this.helpObjectModel = helpObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public HelpObjectModel getHelpObjectModel() {
        return helpObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
