package in.thinktek.aayaa.model.response;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ResponseCreateUpdateJobProfileModel {
    @SerializedName("result")
    private final boolean result;
    @SerializedName("job_profile_id")
    private final int jobProfileId;

    public ResponseCreateUpdateJobProfileModel(boolean result, int jobProfileId) {
        this.result = result;
        this.jobProfileId = jobProfileId;
    }

    public boolean isResult() {
        return result;
    }

    public int getJobProfileId() {
        return jobProfileId;
    }
}
