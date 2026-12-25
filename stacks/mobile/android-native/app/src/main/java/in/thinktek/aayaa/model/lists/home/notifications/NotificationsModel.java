package in.thinktek.aayaa.model.lists.home.notifications;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class NotificationsModel {
    @SerializedName("1")
    private final int notificationId;
    @SerializedName("2")
    private final String notificationType;
    @SerializedName("3")
    private final String notificationTitle;
    @SerializedName("4")
    private final String notificationDescription;
    @SerializedName("5")
    private final String notificationIntent1;
    @SerializedName("6")
    private final String notificationIntent2;
    @SerializedName("7")
    private final String notificationIntent3;
    @SerializedName("8")
    private final String notificationIntent4;
    @SerializedName("9")
    private final int notificationIsDismissible;
    @SerializedName("10")
    private final int notificationHasImage;
    @SerializedName("11")
    private final String notificationIconImage;
    @SerializedName("12")
    private final String notificationIconText;
    @SerializedName("13")
    private final String notificationDateCreated;

    public NotificationsModel(int notificationId, String notificationType, String notificationTitle,
                              String notificationDescription, String notificationIntent1, String notificationIntent2,
                              String notificationIntent3, String notificationIntent4, int notificationIsDismissible,
                              int notificationHasImage, String notificationIconImage, String notificationIconText,
                              String notificationDateCreated) {
        this.notificationId = notificationId;
        this.notificationType = notificationType;
        this.notificationTitle = notificationTitle;
        this.notificationDescription = notificationDescription;
        this.notificationIntent1 = notificationIntent1;
        this.notificationIntent2 = notificationIntent2;
        this.notificationIntent3 = notificationIntent3;
        this.notificationIntent4 = notificationIntent4;
        this.notificationIsDismissible = notificationIsDismissible;
        this.notificationHasImage = notificationHasImage;
        this.notificationIconImage = notificationIconImage;
        this.notificationIconText = notificationIconText;
        this.notificationDateCreated = notificationDateCreated;
    }

    public int getNotificationId() {
        return notificationId;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public String getNotificationTitle() {
        return notificationTitle;
    }

    public String getNotificationDescription() {
        return notificationDescription;
    }

    public String getNotificationIntent1() {
        return notificationIntent1;
    }

    public String getNotificationIntent2() {
        return notificationIntent2;
    }

    public String getNotificationIntent3() {
        return notificationIntent3;
    }

    public String getNotificationIntent4() {
        return notificationIntent4;
    }

    public int getNotificationIsDismissible() {
        return notificationIsDismissible;
    }

    public int getNotificationHasImage() {
        return notificationHasImage;
    }

    public String getNotificationIconImage() {
        return notificationIconImage;
    }

    public String getNotificationIconText() {
        return notificationIconText;
    }

    public String getNotificationDateCreated() {
        return notificationDateCreated;
    }
}
