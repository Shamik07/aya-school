package in.thinktek.aayaa.model.lists.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class LecturesMyHeaders {
    @SerializedName("1")
    private final String sessionDate;

    public LecturesMyHeaders(String sessionDate) {
        this.sessionDate = sessionDate;
    }

    public String getSessionDate() {
        return sessionDate;
    }
}
