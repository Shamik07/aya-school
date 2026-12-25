package in.thinktek.aayaa.viewholder.home;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.NOTIFICATIONS_DELETE_NOTIFICATION;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;

/**
 * Created by shamik on 20-07-2016.
 */

public class NotificationsSubItem extends NotificationsAbstractModelItem<NotificationsSubItem.ChildViewHolder>
        implements ISectionable<NotificationsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = NotificationsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;
    AlertDialog.Builder builder;
    private AlertDialog alertDialog;
    private Snackbar snackbar;

    public NotificationsSubItem(String id) {
        super(id);
        setDraggable(false);
        setSelectable(false);
    }

    @Override
    public String toString() {
        return "NotificationsSubItem[" + super.toString() + "]";
    }

    @Override
    public IHeader getHeader() {
        return header;
    }

    @Override
    public void setHeader(IHeader header) {
        this.header = header;
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_notifications;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               final int position, List<Object> payloads) {
        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (getRootLayout() == View.GONE) {
            Log.d(TAG, "Here in view");
        } else {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorBackground()));

            holder.mNotificationTitle.setText(getNotificationTitle());
            holder.mNotificationTitle.setTypeface(mTypefaceHeading);
            holder.mNotificationTitle.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            builder = new AlertDialog.Builder(holder.itemView.getContext());

            holder.mNotificationDescription.setText(getNotificationDescription());
            holder.mNotificationDescription.setTypeface(mTypefaceSubHeading);
            holder.mNotificationDescription.setTextColor(ContextCompat.getColor(holder.mNotificationDescription.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.mNotificationTime.setText(General.timeAgo(getNotificationDateCreated()));
            holder.mNotificationTime.setTypeface(mTypefaceSubHeading);
            holder.mNotificationTime.setTextColor(ContextCompat.getColor(holder.mNotificationTime.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            if (getNotificationHasImage() > 0) {
                holder.mRelativeLayoutImageViewNotification.setVisibility(View.VISIBLE);
                holder.mRelativeLayoutTextViewNotification.setVisibility(View.GONE);
                holder.mRelativeLayoutInnerTextViewNotification.setVisibility(View.GONE);

                String imageLink = getNotificationIconImage();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.mImageViewNotificationPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.mImageViewNotificationPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.mImageViewNotificationPic.getContext()).clear(
                            holder.mImageViewNotificationPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.mImageViewNotificationPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                holder.mImageViewNotificationPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.mImageViewNotificationPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                holder.mRelativeLayoutImageViewNotification.setVisibility(View.GONE);
                holder.mRelativeLayoutTextViewNotification.setVisibility(View.VISIBLE);
                holder.mRelativeLayoutInnerTextViewNotification.setVisibility(View.VISIBLE);
                holder.mTextViewNotification.setText(getNotificationIconText());
                holder.mTextViewNotification.setTypeface(mTypefaceHeading);

                holder.mRelativeLayoutInnerTextViewNotification.setBackground(ContextCompat.getDrawable(
                        holder.mRelativeLayoutInnerTextViewNotification.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.mTextViewNotification.setBackground(ContextCompat.getDrawable(holder.mTextViewNotification.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.mTextViewNotification.setTextColor(ContextCompat.getColor(holder.mTextViewNotification.getContext(),
                        R.color.ColorWhite));

            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                builder.setTitle(getNotificationTitle());
                builder.setMessage(getNotificationDescription());

                builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        alertDialog.dismiss();
                    }
                });

                if (getNotificationIsDismissible() > 0) {
                    builder.setNegativeButton("DISMISS", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            String url = URL_API + NOTIFICATIONS_DELETE_NOTIFICATION;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response NOTIFICATIONS_DELETE_NOTIFICATION " + response);
                                        alertDialog.dismiss();

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            if (error) {
                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                            } else {
                                                result = responseObjectModel.getResponse();
                                                if (result) {
                                                    adapter.removeItem(position);
                                                    adapter.notifyItemRemoved(position);
                                                } else {
                                                    setSnackbar(getCoordinatorLayout(), "Unable to dismiss notification. Please try again", "alert");
                                                }
                                            }
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), "Unable to dismiss notification. Please try again", "alert");
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        Log.d(TAG, "onErrorResponse NOTIFICATIONS_DELETE_NOTIFICATION " + error.toString());
                                        error.printStackTrace();
                                        alertDialog.dismiss();
                                    }
                                }) {

                                    @Override
                                    protected Map<String, String> getParams() throws AuthFailureError {
                                        Map<String, String> params = new HashMap<String, String>();
                                        params.put("user_id", USER_ID);
                                        params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                                        params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                                        params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                                        params.put("public_api_token", PUBLIC_API_TOKEN);
                                        params.put("is_prime", IS_PRIME_STRING);
                                        params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                                        params.put("school_id", String.valueOf(SCHOOL_ID));

                                        Log.d(TAG, "user_id " + USER_ID);
                                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                        params.put("notification_id", String.valueOf(getNotificationId()));
                                        Log.d(TAG, "notification_id " + String.valueOf(getNotificationId()));
                                        return params;
                                    }
                                };

                                gZipRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Log.d(TAG, "getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_20_SECONDS;
                                    }

                                    @Override
                                    public int getCurrentRetryCount() {
                                        Log.d(TAG, "getCurrentRetryCount called");
                                        return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                                    }

                                    @Override
                                    public void retry(VolleyError error) throws VolleyError {
                                        VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                                        Log.d(TAG, "retry called");
                                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                                            /* Restart app maybe */
                                            setSnackbar(getCoordinatorLayout(), "Something went wrong here ", "info");
                                            throw error;
                                        }
                                    }
                                });
                                MySingleton.getInstance(alertDialog.getContext()).addToRequestQueue(gZipRequest);
                            } else {
                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response NOTIFICATIONS_DELETE_NOTIFICATION " + response);
                                        alertDialog.dismiss();

                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            if (error) {
                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                            } else {
                                                result = responseObjectModel.getResponse();
                                                if (result) {
                                                    adapter.removeItem(position);
                                                    adapter.notifyItemRemoved(position);
                                                } else {
                                                    setSnackbar(getCoordinatorLayout(), "Unable to dismiss notification. Please try again", "alert");
                                                }
                                            }
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), "Unable to dismiss notification. Please try again", "alert");
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        Log.d(TAG, "onErrorResponse NOTIFICATIONS_DELETE_NOTIFICATION " + error.toString());
                                        error.printStackTrace();
                                        alertDialog.dismiss();
                                    }
                                }) {

                                    @Override
                                    protected Map<String, String> getParams() throws AuthFailureError {
                                        Map<String, String> params = new HashMap<String, String>();
                                        params.put("user_id", USER_ID);
                                        params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                                        params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                                        params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                                        params.put("public_api_token", PUBLIC_API_TOKEN);
                                        params.put("is_prime", IS_PRIME_STRING);
                                        params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                                        params.put("school_id", String.valueOf(SCHOOL_ID));

                                        Log.d(TAG, "user_id " + USER_ID);
                                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                        params.put("notification_id", String.valueOf(getNotificationId()));
                                        Log.d(TAG, "notification_id " + String.valueOf(getNotificationId()));
                                        return params;
                                    }
                                };

                                stringRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Log.d(TAG, "getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_20_SECONDS;
                                    }

                                    @Override
                                    public int getCurrentRetryCount() {
                                        Log.d(TAG, "getCurrentRetryCount called");
                                        return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                                    }

                                    @Override
                                    public void retry(VolleyError error) throws VolleyError {
                                        VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                                        Log.d(TAG, "retry called");
                                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                                            /* Restart app maybe */
                                            setSnackbar(getCoordinatorLayout(), "Something went wrong here ", "info");
                                            throw error;
                                        }
                                    }
                                });
                                MySingleton.getInstance(alertDialog.getContext()).addToRequestQueue(stringRequest);
                            }
                        }
                    });
                }

                alertDialog = builder.create();

                /*Not working fix*/
                TextView textViewMessage = alertDialog.findViewById(android.R.id.message);
                TextView textViewTitle = alertDialog.findViewById(android.R.id.title);
                if (textViewTitle != null) {
                    textViewTitle.setTypeface(mTypefaceHeading);
                    textViewTitle.setTypeface(textViewTitle.getTypeface(), Typeface.BOLD);
                    textViewTitle.setMaxLines(3);
                    textViewTitle.setTextSize(R.dimen.list_item_heading_text_size);
                    textViewTitle.setTextColor(ContextCompat.getColor(alertDialog.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    Log.d(TAG, "Reached here setTextSize ");
                }
                if (textViewMessage != null) {
                    textViewMessage.setTypeface(mTypefaceSubHeading);
                    textViewMessage.setTextSize(R.dimen.list_item_sub_heading_text_size);
                }

                alertDialog.setOnShowListener(new DialogInterface.OnShowListener() {
                    @Override
                    public void onShow(DialogInterface dialogInterface) {
                        Button buttonPositiveButton = alertDialog.getButton(Dialog.BUTTON_POSITIVE);
                        if (buttonPositiveButton != null) {
                            buttonPositiveButton.setTypeface(mTypefaceHeading);
                        }

                        if (getNotificationIsDismissible() > 0) {
                            Button buttonNegativeButton = alertDialog.getButton(Dialog.BUTTON_NEGATIVE);
                            if (buttonNegativeButton != null) {
                                buttonNegativeButton.setTypeface(mTypefaceHeading);
                            }
                        }
                    }
                });
                alertDialog.show();
            }
        });

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getNotificationTitle() != null && getNotificationTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.mNotificationTitle, getNotificationTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getNotificationTitle() != null) {
            name = getNotificationTitle();
            Log.v(TAG, "filter called! " + getNotificationTitle().toLowerCase().trim().contains(constraint));
        }
        return (getNotificationTitle() != null && name.toLowerCase().trim().contains(constraint));
    }

    public void setSnackbar(final View coordinatorLayout, final String message, String type) {
        switch (type) {
            case "alert":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "info":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_INDEFINITE)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "warning":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.warning(snackbar).show();
                break;
            case "confirm":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.confirm(snackbar).show();
                break;
            case "undo":
                Snackbar snackbarLeaveApplied = Snackbar
                        .make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("UNDO", new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Snackbar snackbarLeaveCancelled = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_SHORT);
                                General.ColoredSnackbar.alert(snackbarLeaveCancelled).show();
                            }
                        });
                General.ColoredSnackbar.confirm(snackbarLeaveApplied).show();
                break;
            default:
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
        }
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView mTextViewNotification, mNotificationTitle, mNotificationDescription,
                mNotificationTime;
        private CircleImageView mImageViewNotificationPic;
        private RelativeLayout mRelativeLayoutImageViewNotification, mRelativeLayoutTextViewNotification,
                mRelativeLayoutInnerTextViewNotification;
        private LinearLayout rootLayout;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout);

            this.mRelativeLayoutImageViewNotification = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_notification);
            this.mImageViewNotificationPic = (CircleImageView) view.findViewById(R.id.image_view_notification_pic);

            this.mRelativeLayoutTextViewNotification = (RelativeLayout) view.findViewById(R.id.relative_layout_text_view_notification);
            this.mRelativeLayoutInnerTextViewNotification = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_notification);
            this.mTextViewNotification = (TextView) view.findViewById(R.id.text_view_notification);

            this.mNotificationTitle = (TextView) view.findViewById(R.id.text_view_notification_title);
            this.mNotificationDescription = (TextView) view.findViewById(R.id.text_view_notification_description);

            this.mNotificationTime = (TextView) view.findViewById(R.id.text_view_notification_time);
            this.viewDivider = (View) view.findViewById(R.id.view_divider);
        }

        @Override
        public float getActivationElevation() {
            return in.thinktek.aayaa.tools.Utils.dpToPx(itemView.getContext(), 4f);
        }

        @Override
        public void scrollAnimators(@NonNull List<Animator> animators, int position, boolean isForward) {
            AnimatorHelper.scaleAnimator(animators, itemView, 0f);
        }
    }
}