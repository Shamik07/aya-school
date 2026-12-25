package in.thinktek.aayaa.model.lists.holidays;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class HolidaysObjectModel {
    
    @SerializedName("holidays")
    private final List<HolidaysModel> holidaysModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public HolidaysObjectModel(List<HolidaysModel> holidaysModel, String errorMessage, boolean error) {
        this.holidaysModel = holidaysModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<HolidaysModel> getHolidaysModel() {
        return holidaysModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
