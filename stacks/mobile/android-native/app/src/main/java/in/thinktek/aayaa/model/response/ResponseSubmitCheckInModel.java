package in.thinktek.aayaa.model.response;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ResponseSubmitCheckInModel {
    @SerializedName("result")
    private final boolean result;
    @SerializedName("location_result")
    private final boolean locationResult;
    @SerializedName("location")
    private final String location;

    public ResponseSubmitCheckInModel(boolean result, boolean locationResult, String location) {
        this.result = result;
        this.locationResult = locationResult;
        this.location = location;
    }

    public boolean isResult() {
        return result;
    }

    public boolean isLocationResult() {
        return locationResult;
    }

    public String getLocation() {
        return location;
    }
}
