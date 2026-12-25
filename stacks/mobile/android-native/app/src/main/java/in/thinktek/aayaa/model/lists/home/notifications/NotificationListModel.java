package in.thinktek.aayaa.model.lists.home.notifications;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class NotificationListModel {
    @SerializedName("notifications")
    private final List<NotificationsModel> listOfNotificationsModel;
    @SerializedName("headers")
    private final List<NotificationHeadersModel> listOfNotificationHeadersModel;

    public NotificationListModel(List<NotificationsModel> listOfNotificationsModel, List<NotificationHeadersModel> listOfNotificationHeadersModel) {
        this.listOfNotificationsModel = listOfNotificationsModel;
        this.listOfNotificationHeadersModel = listOfNotificationHeadersModel;
    }

    public List<NotificationsModel> getListOfNotificationsModel() {
        return listOfNotificationsModel;
    }

    public List<NotificationHeadersModel> getListOfNotificationHeadersModel() {
        return listOfNotificationHeadersModel;
    }
}
