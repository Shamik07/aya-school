package in.thinktek.aayaa.model.response;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ResponseObjectLimitModel {
    @SerializedName("response")
    private final boolean response;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;
    @SerializedName("limit_reached")
    private final boolean studentLimitReached;

    public ResponseObjectLimitModel(boolean response, String errorMessage,
                                    boolean error, boolean studentLimitReached) {
        this.response = response;
        this.errorMessage = errorMessage;
        this.error = error;
        this.studentLimitReached = studentLimitReached;
    }

    public boolean isResponse() {
        return response;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }

    public boolean isStudentLimitReached() {
        return studentLimitReached;
    }
}
