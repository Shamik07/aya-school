package in.thinktek.aayaa.model.lists.tAndA;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class TandAObjectModel {
    @SerializedName("t_and_a")
    private final TandAResultModel tAndAResultModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public TandAObjectModel(TandAResultModel tAndAResultModel, String errorMessage, boolean error) {
        this.tAndAResultModel = tAndAResultModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public TandAResultModel gettAndAResultModel() {
        return tAndAResultModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
