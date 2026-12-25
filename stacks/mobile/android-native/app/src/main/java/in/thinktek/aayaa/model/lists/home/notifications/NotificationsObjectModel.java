package in.thinktek.aayaa.model.lists.home.notifications;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class NotificationsObjectModel {
    @SerializedName("list_of_notifications")
    private final NotificationListModel notificationListModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public NotificationsObjectModel(NotificationListModel notificationListModel, String errorMessage, boolean error) {
        this.notificationListModel = notificationListModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public NotificationListModel getNotificationListModel() {
        return notificationListModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
