package in.thinktek.aayaa.model.lists.home.notifications;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class NotificationHeadersModel {
    @SerializedName("1")
    private final String headerTitle;

    public NotificationHeadersModel(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }
}
