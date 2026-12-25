package in.thinktek.aayaa.viewholder.home;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class NotificationsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private int notificationId;
    private String notificationType;
    private String notificationTitle;
    private String notificationDescription;
    private String notificationIntent1;
    private String notificationIntent2;
    private String notificationIntent3;
    private String notificationIntent4;
    private int notificationIsDismissible;
    private int notificationHasImage;
    private String notificationIconImage;
    private String notificationIconText;
    private String notificationDateCreated;

    private String notificationsHeaderTitle;
    private View coordinatorLayout;

    NotificationsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof NotificationsAbstractModelItem) {
            NotificationsAbstractModelItem inItem = (NotificationsAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    int getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }

    public String getNotificationTitle() {
        return notificationTitle;
    }

    public void setNotificationTitle(String notificationTitle) {
        this.notificationTitle = notificationTitle;
    }

    public String getNotificationDescription() {
        return notificationDescription;
    }

    public void setNotificationDescription(String notificationDescription) {
        this.notificationDescription = notificationDescription;
    }

    public String getNotificationIntent1() {
        return notificationIntent1;
    }

    public void setNotificationIntent1(String notificationIntent1) {
        this.notificationIntent1 = notificationIntent1;
    }

    public String getNotificationIntent2() {
        return notificationIntent2;
    }

    public void setNotificationIntent2(String notificationIntent2) {
        this.notificationIntent2 = notificationIntent2;
    }

    public String getNotificationIntent3() {
        return notificationIntent3;
    }

    public void setNotificationIntent3(String notificationIntent3) {
        this.notificationIntent3 = notificationIntent3;
    }

    public String getNotificationIntent4() {
        return notificationIntent4;
    }

    public void setNotificationIntent4(String notificationIntent4) {
        this.notificationIntent4 = notificationIntent4;
    }

    public int getNotificationIsDismissible() {
        return notificationIsDismissible;
    }

    public void setNotificationIsDismissible(int notificationIsDismissible) {
        this.notificationIsDismissible = notificationIsDismissible;
    }

    public int getNotificationHasImage() {
        return notificationHasImage;
    }

    public void setNotificationHasImage(int notificationHasImage) {
        this.notificationHasImage = notificationHasImage;
    }

    public String getNotificationIconImage() {
        return notificationIconImage;
    }

    public void setNotificationIconImage(String notificationIconImage) {
        this.notificationIconImage = notificationIconImage;
    }

    public String getNotificationIconText() {
        return notificationIconText;
    }

    public void setNotificationIconText(String notificationIconText) {
        this.notificationIconText = notificationIconText;
    }

    public String getNotificationDateCreated() {
        return notificationDateCreated;
    }

    public void setNotificationDateCreated(String notificationDateCreated) {
        this.notificationDateCreated = notificationDateCreated;
    }

    public String getNotificationsHeaderTitle() {
        return notificationsHeaderTitle;
    }

    public void setNotificationsHeaderTitle(String notificationsHeaderTitle) {
        this.notificationsHeaderTitle = notificationsHeaderTitle;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}