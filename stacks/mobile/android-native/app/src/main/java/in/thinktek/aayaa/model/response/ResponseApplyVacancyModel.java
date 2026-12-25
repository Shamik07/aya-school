package in.thinktek.aayaa.model.response;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ResponseApplyVacancyModel {
    @SerializedName("result")
    private final boolean result;
    @SerializedName("message")
    private final String message;

    public ResponseApplyVacancyModel(boolean result, String message) {
        this.result = result;
        this.message = message;
    }

    public boolean isResult() {
        return result;
    }

    public String getMessage() {
        return message;
    }
}
