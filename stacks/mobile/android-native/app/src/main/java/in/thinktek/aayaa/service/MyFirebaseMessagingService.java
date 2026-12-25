package in.thinktek.aayaa.service;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.media.RingtoneManager;
import android.net.Uri;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.ImageRequest;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Arrays;

import in.thinktek.aayaa.MainActivity;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.ui.activity.start.SplashActivity;

/**
 * Created by shamik on 26-07-2016.
 */

public class MyFirebaseMessagingService extends com.google.firebase.messaging.FirebaseMessagingService {

    public static final String TAG = MyFirebaseMessagingService.class.getSimpleName();
    SharedPreferences sharedPreferences;

    @Override
    public void onNewToken(String token) {
        Log.d(TAG, "Refreshed token: " + token);
        //token = FirebaseServiceAdapter.getLegacyTokenOrNull(this);
        //Log.d(TAG, "Refreshed token: " + token);
        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("user_token", token);
        Log.d(TAG, "onTokenRefresh token is " + token);
        editor.apply();
        General.registerTokenWithoutSnackBar(this);
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        String launchActivity = remoteMessage.getData().get("launch_activity");
        String message = remoteMessage.getData().get("message");
        String title = remoteMessage.getData().get("title");
        int notificationLookType = Integer.parseInt(remoteMessage.getData().get("notification_type"));
        int notificationId = Integer.parseInt(remoteMessage.getData().get("notification_id"));
        String groupTag = remoteMessage.getData().get("group_tag");
        int badgeNumber = Integer.parseInt(remoteMessage.getData().get("badge_number")); // == contentInfo
        Boolean hasLargeIcon = Boolean.valueOf(remoteMessage.getData().get("has_large_icon"));
        String largeIconImageLink = remoteMessage.getData().get("large_icon_image_link");
        String notificationChannelId = remoteMessage.getData().get("notification_channel_id");

        /* - no need - MOVE TO ACTIVITY INTENT */
        String tempUserSubAccountType = remoteMessage.getData().get("user_sub_account_type");
        /*USER_SUB_ACCOUNT_TYPE = tempUserSubAccountType;
        SCHOOL_NAME = remoteMessage.getData().get("school_name");
        USER_ID = remoteMessage.getData().get("user_id");
        USER_PRIME_ID = Integer.parseInt(remoteMessage.getData().get("user_prime_id"));
        USER_ACCOUNT_ID = Integer.parseInt(remoteMessage.getData().get("user_account_id"));
        SCHOOL_ID = Integer.parseInt(remoteMessage.getData().get("school_id"));
        IS_PRIME = Boolean.valueOf(remoteMessage.getData().get("is_prime"));
        if (IS_PRIME) {
            IS_PRIME_STRING = "true";
        } else {
            IS_PRIME_STRING = "false";
        }*/

        switch (notificationLookType) {
            /* Normal */
            case 0: {
                showNotificationNormal(title, message, launchActivity, badgeNumber, tempUserSubAccountType,
                        hasLargeIcon, largeIconImageLink, notificationChannelId, notificationId, groupTag);
            }
            break;

            /* image */
            case 1: {
                String imageLink = remoteMessage.getData().get("image_link");
                showNotificationBigPicture(title, message, launchActivity, badgeNumber, tempUserSubAccountType,
                        hasLargeIcon, largeIconImageLink, notificationChannelId, notificationId, groupTag,
                        imageLink);
            }
            break;

            /* big text */
            case 2: {
                String bigText = remoteMessage.getData().get("big_text");
                showNotificationBigText(title, message, launchActivity, badgeNumber, tempUserSubAccountType,
                        hasLargeIcon, largeIconImageLink, notificationChannelId, notificationId, groupTag,
                        bigText);
            }
            break;

            /* inbox style */
            case 3: {
                Log.d(TAG, "lines " + remoteMessage.getData().get("lines"));
                String stringLine = remoteMessage.getData().get("lines");
                String rephrase = stringLine.substring(1, stringLine.length());
                String rephraseLast = rephrase.substring(0, rephrase.length() - 1);
                String[] lines = rephraseLast.split(",");
                Log.d(TAG, "lines string array " + Arrays.toString(lines));

                showNotificationInboxStyle(title, message, launchActivity, badgeNumber, tempUserSubAccountType,
                        hasLargeIcon, largeIconImageLink, notificationChannelId, notificationId, groupTag,
                        lines);
            }
            break;

            default: {
                showNotificationNormal(title, message, launchActivity, badgeNumber, tempUserSubAccountType,
                        hasLargeIcon, largeIconImageLink, notificationChannelId, notificationId, groupTag);
            }
            break;
        }

        /*showNotification(title, message, launchActivity, notificationLookType,
                imageLink, bigText, badgeNumber, tempUserSubAccountType,
                hasLargeIcon, largeIconImageLink, notificationChannelId);*/
    }

    private void showNotificationInboxStyle(String title, String message, String launchActivity, int badgeNumber,
                                            String tempUserSubAccountType, Boolean hasLargeIcon, String largeIconImageLink,
                                            String notificationChannelId, final int notificationId, String groupTag, String[] lines) {
        Intent intent;
        intent = getLaunchActivityIntent(launchActivity);

        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        // FLAG_UPDATE_CURRENT Two or more different notifications
        // FLAG_ONE_SHOT for single notifications .. collapsed one .. xyz has messaged you eg

        int icon = R.drawable.aayaa_notification_logo_white;
        Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        final NotificationCompat.Builder builder = new NotificationCompat.Builder(this, notificationChannelId)
                .setAutoCancel(true)
                .setSound(defaultSoundUri)
                .setSmallIcon(icon)
                .setColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(tempUserSubAccountType)))
                .setGroup(groupTag)
                .setGroupSummary(true)
                .setContentTitle(title)
                .setContentText(message)
                .setChannelId(notificationChannelId)
                .setContentIntent(pendingIntent);

        final NotificationCompat.InboxStyle style
                = new NotificationCompat.InboxStyle(builder);

        style.setBigContentTitle(title);
        style.setSummaryText(message);

        for (int j = 0; j < lines.length; j++) {
            String stringLine = lines[j];
            String rephrase = stringLine.substring(1, stringLine.length());
            String rephraseLast = rephrase.substring(0, rephrase.length() - 1);
            style.addLine(rephraseLast);
        }

        if(badgeNumber > 0){
            builder.setNumber(badgeNumber); /* puts a number extreme right*/
            builder.setContentInfo(String.valueOf(badgeNumber));
        }

        if (hasLargeIcon) {
            ImageRequest imageRequest = new ImageRequest(largeIconImageLink, new Response.Listener<Bitmap>() {
                @Override
                public void onResponse(Bitmap response) {
                    builder.setLargeIcon(General.getCircularBitmap(response));
                    NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                    if (manager != null) {
                        manager.notify(notificationId, builder.build());
                        response.recycle();
                    }
                    response.recycle();

                }
            }, 0, 0, null, Bitmap.Config.RGB_565, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {

                }
            });
            MySingleton.getInstance(this).addToRequestQueue(imageRequest);
        }else{
            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.notify(notificationId, builder.build());
            }
        }
    }

    private void showNotificationBigText(String title, String message, String launchActivity, int badgeNumber,
                                         String tempUserSubAccountType, Boolean hasLargeIcon, String largeIconImageLink,
                                         String notificationChannelId, final int notificationId, String groupTag, String bigText) {
        Intent intent;
        intent = getLaunchActivityIntent(launchActivity);

        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        // FLAG_UPDATE_CURRENT Two or more different notifications
        // FLAG_ONE_SHOT for single notifications .. collapsed one .. xyz has messaged you eg

        int icon = R.drawable.aayaa_notification_logo_white;
        Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        final NotificationCompat.Builder builder = new NotificationCompat.Builder(this, notificationChannelId)
                .setAutoCancel(true)
                .setSound(defaultSoundUri)
                .setSmallIcon(icon)
                .setColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(tempUserSubAccountType)))
                .setGroup(groupTag)
                .setGroupSummary(true)
                .setContentTitle(title)
                .setContentText(message)
                .setChannelId(notificationChannelId)
                .setContentIntent(pendingIntent);

        final NotificationCompat.BigTextStyle style
                = new NotificationCompat.BigTextStyle(builder);

        style.setBigContentTitle(title);
        style.setSummaryText(message);
        style.bigText(bigText);

        if(badgeNumber > 0){
            builder.setNumber(badgeNumber); /* puts a number extreme right*/
            builder.setContentInfo(String.valueOf(badgeNumber));
        }

        if (hasLargeIcon) {
            ImageRequest imageRequest = new ImageRequest(largeIconImageLink, new Response.Listener<Bitmap>() {
                @Override
                public void onResponse(Bitmap response) {
                    builder.setLargeIcon(General.getCircularBitmap(response));
                    NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                    if (manager != null) {
                        manager.notify(notificationId, builder.build());
                        response.recycle();
                    }
                    response.recycle();

                }
            }, 0, 0, null, Bitmap.Config.RGB_565, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {

                }
            });
            MySingleton.getInstance(this).addToRequestQueue(imageRequest);
        }else{
            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.notify(notificationId, builder.build());
            }
        }
    }

    private void showNotificationBigPicture(String title, String message, String launchActivity, int badgeNumber,
                                            String tempUserSubAccountType, Boolean hasLargeIcon, final String largeIconImageLink,
                                            String notificationChannelId, final int notificationId, String groupTag, final String imageLink) {
        Intent intent;
        intent = getLaunchActivityIntent(launchActivity);

        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        // FLAG_UPDATE_CURRENT Two or more different notifications
        // FLAG_ONE_SHOT for single notifications .. collapsed one .. xyz has messaged you eg

        int icon = R.drawable.aayaa_notification_logo_white;
        Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        final NotificationCompat.Builder builder = new NotificationCompat.Builder(this, notificationChannelId)
                .setAutoCancel(true)
                .setSound(defaultSoundUri)
                .setSmallIcon(icon)
                .setColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(tempUserSubAccountType)))
                .setGroup(groupTag)
                .setGroupSummary(true)
                .setContentTitle(title)
                .setContentText(message)
                .setChannelId(notificationChannelId)
                .setContentIntent(pendingIntent);

        final NotificationCompat.BigPictureStyle style
                = new NotificationCompat.BigPictureStyle(builder);

        style.setBigContentTitle(title);
        style.setSummaryText(message);

        if(badgeNumber > 0){
            builder.setNumber(badgeNumber); /* puts a number extreme right*/
            builder.setContentInfo(String.valueOf(badgeNumber));
        }

        if (hasLargeIcon) {
            ImageRequest imageRequest = new ImageRequest(largeIconImageLink, new Response.Listener<Bitmap>() {
                @Override
                public void onResponse(Bitmap response) {
                    builder.setLargeIcon(General.getCircularBitmap(response));
                    /* Download big picture and set it*/
                    ImageRequest imageRequest = new ImageRequest(imageLink, new Response.Listener<Bitmap>() {
                        @Override
                        public void onResponse(Bitmap response) {
                            builder.setStyle(style);
                            style.bigPicture(response);
                            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                            if (manager != null) {
                                manager.notify(notificationId, builder.build());
                            }
                            response.recycle();
                        }
                    }, 0, 0, null, Bitmap.Config.RGB_565, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {

                        }
                    });
                    MySingleton.getInstance(getApplicationContext()).addToRequestQueue(imageRequest);
                    response.recycle();

                }
            }, 0, 0, null, Bitmap.Config.RGB_565, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {

                }
            });
            MySingleton.getInstance(this).addToRequestQueue(imageRequest);
        }else{
            /* Download big picture and set it*/
            ImageRequest imageRequest = new ImageRequest(imageLink, new Response.Listener<Bitmap>() {
                @Override
                public void onResponse(Bitmap response) {
                    builder.setStyle(style);
                    style.bigPicture(response);
                    NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                    if (manager != null) {
                        manager.notify(notificationId, builder.build());
                        response.recycle();
                    }
                }
            }, 0, 0, null, Bitmap.Config.RGB_565, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {

                }
            });
            MySingleton.getInstance(getApplicationContext()).addToRequestQueue(imageRequest);
        }
    }

    private void showNotificationNormal(String title, String message, String launchActivity, int badgeNumber,
                                        String tempUserSubAccountType, Boolean hasLargeIcon, String largeIconImageLink,
                                        String notificationChannelId, final int notificationId, String groupTag) {
        Intent intent;
        intent = getLaunchActivityIntent(launchActivity);

        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        // FLAG_UPDATE_CURRENT Two or more different notifications
        // FLAG_ONE_SHOT for single notifications .. collapsed one .. xyz has messaged you eg

        int icon = R.drawable.aayaa_notification_logo_white;
        Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        final NotificationCompat.Builder builder = new NotificationCompat.Builder(this, notificationChannelId)
                .setAutoCancel(true)
                .setContentTitle(title)
                .setContentText(message)
                .setSound(defaultSoundUri)
                .setSmallIcon(icon)
                .setColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(tempUserSubAccountType)))
                .setGroup(groupTag)
                .setGroupSummary(true)
                .setChannelId(notificationChannelId)
                .setContentIntent(pendingIntent);

        if(badgeNumber > 0){
            builder.setNumber(badgeNumber); /* puts a number extreme right*/
            builder.setBadgeIconType(NotificationCompat.BADGE_ICON_SMALL);
            builder.setContentInfo(String.valueOf(badgeNumber));
        }

        if (hasLargeIcon) {
            ImageRequest imageRequest = new ImageRequest(largeIconImageLink, new Response.Listener<Bitmap>() {
                @Override
                public void onResponse(Bitmap response) {
                    builder.setLargeIcon(General.getCircularBitmap(response));
                    NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                    if (manager != null) {
                        manager.notify(notificationId, builder.build());
                    }
                    response.recycle();

                }
            }, 0, 0, null, Bitmap.Config.RGB_565, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {

                }
            });
            MySingleton.getInstance(this).addToRequestQueue(imageRequest);
        }else{
            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.notify(notificationId, builder.build());
            }
        }
    }

    private void showNotification(String title, String message, String launchActivity, final int notificationLookType,
                                  final String imageLink, final String bigText, int badgeNumber, String tempUserSubAccountType,
                                  Boolean hasLargeIcon, String largeIconImageLink, String notificationChannelId) {
        Intent intent;
        intent = getLaunchActivityIntent(launchActivity);

        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        // FLAG_UPDATE_CURRENT Two or more different notifications
        // FLAG_ONE_SHOT for single notifications .. collapsed one .. xyz has messaged you eg

        int icon = R.drawable.aayaa_notification_logo_white;
        Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        final NotificationCompat.Builder builder = new NotificationCompat.Builder(this, notificationChannelId)
                .setAutoCancel(true)
                .setContentTitle(title)
                .setContentText(message)
                .setSound(defaultSoundUri)
                .setSmallIcon(icon)
                .setChannelId(notificationChannelId)
                .setNumber(badgeNumber) /* puts a number extreme right*/
                .setColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(tempUserSubAccountType)))
                .setContentIntent(pendingIntent);

        if (hasLargeIcon) {
            ImageRequest imageRequest = new ImageRequest(largeIconImageLink, new Response.Listener<Bitmap>() {
                @Override
                public void onResponse(Bitmap response) {
                    builder.setLargeIcon(General.getCircularBitmap(response));
                    switch (notificationLookType) {
                        case 0: {
                            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                            if (manager != null) {
                                manager.notify(0, builder.build());
                            }
                            response.recycle();
                        }
                        break;

                        case 1: {
                            ImageRequest imageRequest = new ImageRequest(imageLink, new Response.Listener<Bitmap>() {
                                @Override
                                public void onResponse(Bitmap response) {
                                    builder.setStyle(new NotificationCompat.BigPictureStyle().bigPicture(response));
                                    NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                                    if (manager != null) {
                                        manager.notify(0, builder.build());
                                        response.recycle();
                                    }
                                }
                            }, 0, 0, null, Bitmap.Config.RGB_565, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {

                                }
                            });
                            MySingleton.getInstance(getApplicationContext()).addToRequestQueue(imageRequest);
                        }
                        break;

                        case 2: {
                            builder.setStyle(new NotificationCompat.BigTextStyle()
                                    .bigText(bigText));
                            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                            if (manager != null) {
                                manager.notify(0, builder.build());
                            }
                            response.recycle();
                        }
                        break;

                        default: {
                            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                            if (manager != null) {
                                manager.notify(0, builder.build());
                            }
                            response.recycle();
                        }
                        break;
                    }
                }
            }, 0, 0, null, Bitmap.Config.RGB_565, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {

                }
            });
            MySingleton.getInstance(this).addToRequestQueue(imageRequest);

        } else {
            switch (notificationLookType) {
                case 0: {
                    NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                    if (manager != null) {
                        manager.notify(0, builder.build());
                    }
                }
                break;

                case 1: {
                    ImageRequest imageRequest = new ImageRequest(imageLink, new Response.Listener<Bitmap>() {
                        @Override
                        public void onResponse(Bitmap response) {
                            builder.setStyle(new NotificationCompat.BigPictureStyle().bigPicture(response));
                            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                            if (manager != null) {
                                manager.notify(0, builder.build());
                            }
                        }
                    }, 0, 0, null, Bitmap.Config.RGB_565, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {

                        }
                    });
                    MySingleton.getInstance(this).addToRequestQueue(imageRequest);
                }
                break;

                case 2: {
                    builder.setStyle(new NotificationCompat.BigTextStyle()
                            .bigText(bigText));
                    NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                    if (manager != null) {
                        manager.notify(0, builder.build());
                    }
                }
                break;

                default: {
                    NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                    if (manager != null) {
                        manager.notify(0, builder.build());
                    }
                }
                break;
            }
        }
    }

    private Intent getLaunchActivityIntent(String launchActivity) {
        Intent intent;
        switch (launchActivity) {
            case "MainActivity": {
                intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            }
            return intent;

            case "SplashActivity": {
                intent = new Intent(this, SplashActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            }
            return intent;

            default: {
                intent = new Intent(this, SplashActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            }
            return intent;
        }
    }

}
