package in.thinktek.aayaa.viewholder.social.event.eventDetails;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.EVENTS_ADD_EVENT_COORDINATOR;
import static in.thinktek.aayaa.tools.AppConstants.EVENTS_REMOVE_EVENT_COORDINATOR;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_5_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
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
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.ui.activity.UserProfileViewActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class EventAttendeesSubItem extends EventAttendeesAbstractModelItem<EventAttendeesSubItem.ChildViewHolder>
        implements ISectionable<EventAttendeesSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = EventAttendeesSubItem.class.getSimpleName();

    private IHeader header;
    private Snackbar snackbar;

    public EventAttendeesSubItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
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
        return R.layout.list_item_event_attendee;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, final List<Object> payloads) {
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getEventAttendeeUserName() != null && getEventAttendeeUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getEventAttendeeUserName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(
                    ContextCompat.getColor(holder.rootLayout.getContext(),
                            ColorProvider.ColorCardBackground()));

            holder.textViewUserName.setText(getEventAttendeeUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorUserPrimaryText(getEventAttendeeUserSubAccountType())));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewLastSeen.setText(getEventAttendeeUserLastSeen());
            holder.textViewLastSeen.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLastSeen.setTextColor(ContextCompat.getColor(holder.textViewLastSeen.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getCanEdit() > 0) {
                holder.aSwitchEventCoordinator.setVisibility(View.VISIBLE);
                holder.aSwitchEventCoordinator.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.aSwitchEventCoordinator.setTextColor(ContextCompat.getColor(holder.aSwitchEventCoordinator.getContext(),
                        ColorProvider.ColorPrimaryText()));

                final ChildViewHolder childViewHolderFinal = holder;
                if (getIsCoordinator() > 0) {
                    holder.aSwitchEventCoordinator.setText("Remove as event coordinator - ");
                    holder.aSwitchEventCoordinator.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                        @Override
                        public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                            childViewHolderFinal.progressBar.setVisibility(View.VISIBLE);
                            childViewHolderFinal.progressBar.animate();
                            childViewHolderFinal.aSwitchEventCoordinator.setEnabled(false);
                            if (snackbar != null) {
                                snackbar.dismiss();
                            }
                            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                    childViewHolderFinal.aSwitchEventCoordinator.getContext());
                            builder.setTitle("Remove as event coordinator");
                            builder.setMessage(getEventAttendeeUserName() + "' will be removed as event coordinator of this event.\n" +
                                    "Do you want to do this ?");
                            builder.setNegativeButton("NO",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            childViewHolderFinal.aSwitchEventCoordinator.setEnabled(true);
                                        }
                                    });
                            builder.setPositiveButton("YES",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            childViewHolderFinal.aSwitchEventCoordinator.setEnabled(false);
                                            setSnackbar(getCoordinatorLayout(), "Removing event attendee as event coordinator of this event. Please wait !", "info");
                                            String url = URL_API + EVENTS_REMOVE_EVENT_COORDINATOR;
                                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                            if (IS_COMPRESSED > 0) {
                                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response EVENTS_REMOVE_EVENT_COORDINATOR " + response);
                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        childViewHolderFinal.aSwitchEventCoordinator.setEnabled(true);
                                                        childViewHolderFinal.progressBar.setVisibility(View.GONE);
                                                        snackbar.dismiss();
                                                        if (!response.isEmpty()) {
                                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                            error = responseObjectModel.isError();
                                                            errorMessage = responseObjectModel.getErrorMessage();
                                                            if (error) {
                                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                            } else {
                                                                result = responseObjectModel.getResponse();
                                                                if (result) {
                                                                    setSnackbar(getCoordinatorLayout(), "Attendee removed as event coordinator of the event", "info");
                                                                    setIsCoordinator(0);
                                                                    adapter.removeItem(childViewHolderFinal.getAdapterPosition(), payloads);
                                                                    adapter.notifyItemRangeChanged(childViewHolderFinal.getAdapterPosition(), adapter.getItemCount());
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to remove attendee as event coordinator of the event. Please try again", "alert");
                                                                }
                                                            }
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to remove attendee as event coordinator of the event. Please try again", "alert");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        childViewHolderFinal.aSwitchEventCoordinator.setEnabled(true);
                                                        snackbar.dismiss();
                                                        childViewHolderFinal.progressBar.setVisibility(View.GONE);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to remove attendee as admin of the event. Please try again", "alert");
                                                        error.printStackTrace();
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

                                                        params.put("event_attendee_id", String.valueOf(getEventAttendeeId()));
                                                        Log.d(TAG, "event_attendee_id " + String.valueOf(getEventAttendeeId()));
                                                        return params;
                                                    }
                                                };

                                                gZipRequest.setRetryPolicy(new RetryPolicy() {
                                                    @Override
                                                    public int getCurrentTimeout() {
                                                        Log.d(TAG, "getCurrentTimeout called");
                                                        return VOLLEY_TIME_OUT_5_SECONDS;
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

                                                MySingleton.getInstance(childViewHolderFinal.aSwitchEventCoordinator.getContext()).addToRequestQueue(gZipRequest);
                                            } else {
                                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response EVENTS_REMOVE_EVENT_COORDINATOR " + response);
                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        childViewHolderFinal.aSwitchEventCoordinator.setEnabled(true);
                                                        childViewHolderFinal.progressBar.setVisibility(View.GONE);
                                                        snackbar.dismiss();
                                                        if (!response.isEmpty()) {
                                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                            error = responseObjectModel.isError();
                                                            errorMessage = responseObjectModel.getErrorMessage();
                                                            if (error) {
                                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                            } else {
                                                                result = responseObjectModel.getResponse();
                                                                if (result) {
                                                                    setSnackbar(getCoordinatorLayout(), "Attendee removed as event coordinator of the event", "info");
                                                                    setIsCoordinator(0);
                                                                    adapter.removeItem(childViewHolderFinal.getAdapterPosition(), payloads);
                                                                    adapter.notifyItemRangeChanged(childViewHolderFinal.getAdapterPosition(), adapter.getItemCount());
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to remove attendee as event coordinator of the event. Please try again", "alert");
                                                                }
                                                            }
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to remove attendee as event coordinator of the event. Please try again", "alert");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        childViewHolderFinal.aSwitchEventCoordinator.setEnabled(true);
                                                        snackbar.dismiss();
                                                        childViewHolderFinal.progressBar.setVisibility(View.GONE);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to remove attendee as event coordinator of the event. Please try again", "alert");
                                                        error.printStackTrace();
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

                                                        params.put("event_attendee_id", String.valueOf(getEventAttendeeId()));
                                                        Log.d(TAG, "event_attendee_id " + String.valueOf(getEventAttendeeId()));
                                                        return params;
                                                    }
                                                };

                                                stringRequest.setRetryPolicy(new RetryPolicy() {
                                                    @Override
                                                    public int getCurrentTimeout() {
                                                        Log.d(TAG, "getCurrentTimeout called");
                                                        return VOLLEY_TIME_OUT_5_SECONDS;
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

                                                MySingleton.getInstance(childViewHolderFinal.aSwitchEventCoordinator.getContext()).addToRequestQueue(stringRequest);
                                            }
                                        }
                                    });
                            builder.show();
                        }
                    });
                } else {
                    holder.aSwitchEventCoordinator.setText("Make event coordinator - ");
                    holder.aSwitchEventCoordinator.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                        @Override
                        public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                            childViewHolderFinal.progressBar.setVisibility(View.VISIBLE);
                            childViewHolderFinal.progressBar.animate();
                            childViewHolderFinal.aSwitchEventCoordinator.setEnabled(false);
                            if (snackbar != null) {
                                snackbar.dismiss();
                            }
                            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                    childViewHolderFinal.aSwitchEventCoordinator.getContext());
                            builder.setTitle("Make user an event coordinator");
                            builder.setMessage(getEventAttendeeUserName() + "' will be made as an event coordinator in this event.\n" +
                                    "Do you want to do this ?");
                            builder.setNegativeButton("NO",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            childViewHolderFinal.aSwitchEventCoordinator.setEnabled(true);
                                        }
                                    });
                            builder.setPositiveButton("YES",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            childViewHolderFinal.aSwitchEventCoordinator.setEnabled(false);
                                            setSnackbar(getCoordinatorLayout(), "Making attendee an event coordinator in the event. Please wait !", "info");
                                            String url = URL_API + EVENTS_ADD_EVENT_COORDINATOR;
                                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                            if (IS_COMPRESSED > 0) {
                                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response EVENTS_ADD_EVENT_COORDINATOR " + response);
                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        childViewHolderFinal.aSwitchEventCoordinator.setEnabled(true);
                                                        childViewHolderFinal.progressBar.setVisibility(View.GONE);
                                                        snackbar.dismiss();
                                                        if (!response.isEmpty()) {
                                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                            error = responseObjectModel.isError();
                                                            errorMessage = responseObjectModel.getErrorMessage();
                                                            if (error) {
                                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                            } else {
                                                                result = responseObjectModel.getResponse();
                                                                if (result) {
                                                                    setSnackbar(getCoordinatorLayout(), "Attendee has been made an event coordinator !", "info");
                                                                    adapter.removeItem(childViewHolderFinal.getAdapterPosition(), payloads);
                                                                    adapter.notifyItemRangeChanged(childViewHolderFinal.getAdapterPosition(), adapter.getItemCount());
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to make attendee an event coordinator. Please try again", "alert");
                                                                }
                                                            }
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to make attendee an event coordinator. Please try again", "alert");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        childViewHolderFinal.aSwitchEventCoordinator.setEnabled(true);
                                                        snackbar.dismiss();
                                                        childViewHolderFinal.progressBar.setVisibility(View.GONE);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to make attendee an event coordinator. Please try again", "alert");
                                                        error.printStackTrace();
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

                                                        params.put("event_attendee_id", String.valueOf(getEventAttendeeId()));
                                                        Log.d(TAG, "event_attendee_id " + String.valueOf(getEventAttendeeId()));
                                                        return params;
                                                    }
                                                };

                                                gZipRequest.setRetryPolicy(new RetryPolicy() {
                                                    @Override
                                                    public int getCurrentTimeout() {
                                                        Log.d(TAG, "getCurrentTimeout called");
                                                        return VOLLEY_TIME_OUT_5_SECONDS;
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

                                                MySingleton.getInstance(childViewHolderFinal.aSwitchEventCoordinator.getContext()).addToRequestQueue(gZipRequest);
                                            } else {
                                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response EVENTS_ADD_EVENT_COORDINATOR " + response);
                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        childViewHolderFinal.aSwitchEventCoordinator.setEnabled(true);
                                                        childViewHolderFinal.progressBar.setVisibility(View.GONE);
                                                        snackbar.dismiss();
                                                        if (!response.isEmpty()) {
                                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                            error = responseObjectModel.isError();
                                                            errorMessage = responseObjectModel.getErrorMessage();
                                                            if (error) {
                                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                            } else {
                                                                result = responseObjectModel.getResponse();
                                                                if (result) {
                                                                    setSnackbar(getCoordinatorLayout(), "Attendee has been made an event coordinator !", "info");
                                                                    adapter.removeItem(childViewHolderFinal.getAdapterPosition(), payloads);
                                                                    adapter.notifyItemRangeChanged(childViewHolderFinal.getAdapterPosition(), adapter.getItemCount());
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to make attendee an event coordinator. Please try again", "alert");
                                                                }
                                                            }
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to make attendee an event coordinator. Please try again", "alert");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        childViewHolderFinal.aSwitchEventCoordinator.setEnabled(true);
                                                        snackbar.dismiss();
                                                        childViewHolderFinal.progressBar.setVisibility(View.GONE);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to make attendee an event coordinator. Please try again", "alert");
                                                        error.printStackTrace();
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

                                                        params.put("event_attendee_id", String.valueOf(getEventAttendeeId()));
                                                        Log.d(TAG, "event_attendee_id " + String.valueOf(getEventAttendeeId()));
                                                        return params;
                                                    }
                                                };

                                                stringRequest.setRetryPolicy(new RetryPolicy() {
                                                    @Override
                                                    public int getCurrentTimeout() {
                                                        Log.d(TAG, "getCurrentTimeout called");
                                                        return VOLLEY_TIME_OUT_5_SECONDS;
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

                                                MySingleton.getInstance(childViewHolderFinal.aSwitchEventCoordinator.getContext()).addToRequestQueue(stringRequest);
                                            }
                                        }
                                    });
                            builder.show();
                        }
                    });
                }
            } else {
                holder.aSwitchEventCoordinator.setVisibility(View.GONE);
            }

            if (getEventAttendeeUserHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getEventAttendeeUserImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewUserPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewUserPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewUserPic.getContext()).clear(
                            holder.circleImageViewUserPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getEventAttendeeUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getEventAttendeeUserAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.textViewUserAbb.setTextColor(ContextCompat.getColor(holder.textViewUserAbb.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(getEventAttendeeUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(), CircleProvider.ColorPrimary(getEventAttendeeUserSubAccountType())));
            }

            holder.relativeLayoutImageMain.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("user_is_prime", getEventUserIsPrime());
                    launchNewIntent.putExtra("user_id", getEventUserId());
                    launchNewIntent.putExtra("user_name", getEventAttendeeUserName());
                    launchNewIntent.putExtra("user_abb", getEventAttendeeUserAbb());
                    launchNewIntent.putExtra("user_has_image", getEventAttendeeUserHasImage());
                    launchNewIntent.putExtra("user_image_link", getEventAttendeeUserImageLink());
                    launchNewIntent.putExtra("user_sub_account_type", getEventAttendeeUserSubAccountType());
                    launchNewIntent.putExtra("user_is_online", getUserIsOnline());
                    launchNewIntent.putExtra("user_prime_id", getEventUserPrimeId());
                    launchNewIntent.putExtra("user_account_id", getEventUserAccountId());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getEventAttendeeUserName() != null) {
            name = getEventAttendeeUserName();
            Log.v(TAG, "filter called! " + getEventAttendeeUserName().toLowerCase().trim().contains(constraint));
        }
        return (getEventAttendeeUserName() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewUserPic,
                relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewUserName,
                textViewLastSeen;
        private View viewDivider;
        private Switch aSwitchEventCoordinator;
        private ProgressBar progressBar;


        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout_event_attendee);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewUserPic = view.findViewById(R.id.relative_layout_image_view_user_pic);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);
            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.aSwitchEventCoordinator = view.findViewById(R.id.switch_event_coordinator);

            this.textViewLastSeen = view.findViewById(R.id.text_view_last_seen);

            this.progressBar = view.findViewById(R.id.progress_bar);
            this.viewDivider = view.findViewById(R.id.view_divider);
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

    @Override
    public String toString() {
        return "EventAttendeesSubItem[" + super.toString() + "]";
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
}