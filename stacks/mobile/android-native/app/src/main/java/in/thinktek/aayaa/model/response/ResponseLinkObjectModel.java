package in.thinktek.aayaa.model.response;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResponseLinkObjectModel {
    @SerializedName("link")
    private final String link;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ResponseLinkObjectModel(String link, String errorMessage, boolean error) {
        this.link = link;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public String getLink() {
        return link;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
