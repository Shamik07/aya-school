package in.thinktek.aayaa.viewholder.social.chat;

import static in.thinktek.aayaa.tools.AppConstants.CHAT_MAKE_CHAT_USER_ADMIN;
import static in.thinktek.aayaa.tools.AppConstants.CHAT_REMOVE_CHAT_USER;
import static in.thinktek.aayaa.tools.AppConstants.CHAT_REMOVE_CHAT_USER_ADMIN;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_5_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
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
import eu.davidea.viewholders.ExpandableViewHolder;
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

public class ChatUsersListSubItem extends ChatUsersListAbstractModelItem<ChatUsersListSubItem.ChildViewHolder>
        implements ISectionable<ChatUsersListSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ChatUsersListSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;
    private Snackbar snackbar;

    public ChatUsersListSubItem(String id) {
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
        return R.layout.list_item_chat_users_list;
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
            if(filter != null){
                if(getUserName() != null && getUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getUserName(), adapter.getFilter(String.class),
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
            final ChildViewHolder childViewHolder = holder;

            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);

            holder.textViewUserName.setText(getUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorPrimary(getChatUserSubAccountType())));

            holder.textViewStatus.setVisibility(View.VISIBLE);
            holder.textViewStatus.setText("Status - " + getUserStatus());
            holder.textViewStatus.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewStatus.setTextColor(ContextCompat.getColor(holder.textViewStatus.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewJoined.setVisibility(View.VISIBLE);
            holder.textViewJoined.setText("Joined - " + getJoinedAgo());
            holder.textViewJoined.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewJoined.setTextColor(ContextCompat.getColor(holder.textViewJoined.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getIsCreator() > 0) {
                holder.textViewIsCreator.setVisibility(View.VISIBLE);
                holder.textViewIsCreator.setText("Creator");
                holder.textViewIsCreator.setBackground(ContextCompat.getDrawable(holder.textViewIsCreator.getContext(),
                        R.drawable.bg_bubble_attendance_late));
                holder.textViewIsCreator.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewIsCreator.setTextColor(ContextCompat.getColor(holder.textViewIsCreator.getContext(),
                        R.color.ColorWhite));

            } else {
                holder.textViewIsCreator.setVisibility(View.GONE);
            }

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            if (getIsUserOnline() > 0) {
                holder.textViewLastSeen.setText("Online");
                holder.imageViewUserOnline.setImageDrawable(ContextCompat.getDrawable(
                        holder.imageViewUserOnline.getContext(),
                        R.drawable.circle_user_available));
            } else {
                holder.textViewLastSeen.setText(getLastSeen());
                holder.imageViewUserOnline.setImageDrawable(ContextCompat.getDrawable(
                        holder.imageViewUserOnline.getContext(),
                        R.drawable.circle_user_not_available));
            }

            holder.textViewLastSeen.setVisibility(View.VISIBLE);
            holder.textViewLastSeen.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLastSeen.setTextColor(ContextCompat.getColor(holder.textViewLastSeen.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getCurrentUserIsAdmin() > 0) {
                holder.linearLayoutContent.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(final View view) {
                        if (getIsAdmin() > 0) {
                            android.app.AlertDialog.Builder dialogBuilder = new android.app.AlertDialog.Builder(view.getContext());
                            dialogBuilder.setTitle("Modify user");
                            dialogBuilder.setNegativeButton("Remove Admin", null);
                            dialogBuilder.setNeutralButton("Back", null);

                            final android.app.AlertDialog alertDialog = dialogBuilder.create();
                            alertDialog.setOnShowListener(new DialogInterface.OnShowListener() {
                                @Override
                                public void onShow(DialogInterface dialogInterface) {
                                    Button negativeButton = ((AlertDialog) dialogInterface).getButton(DialogInterface.BUTTON_NEGATIVE);
                                    negativeButton.setTextColor(ContextCompat.getColor(view.getContext(), R.color.ColorWhite));
                                    negativeButton.setBackgroundColor(view.getContext().getResources().getColor(R.color.ColorRed));
                                    negativeButton.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            childViewHolder.progressBar.setVisibility(View.VISIBLE);
                                            childViewHolder.progressBar.animate();
                                            if (snackbar != null) {
                                                snackbar.dismiss();
                                            }

                                            setSnackbar(getCoordinatorLayout(), "Removing chat user as an admin. Please wait !", "info");
                                            String url = URL_API + CHAT_REMOVE_CHAT_USER_ADMIN;
                                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                            if (IS_COMPRESSED > 0) {
                                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response CHAT_REMOVE_CHAT_USER_ADMIN " + response);
                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        alertDialog.dismiss();
                                                        childViewHolder.progressBar.setVisibility(View.GONE);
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
                                                                    setSnackbar(getCoordinatorLayout(), "User removed from chat as admin", "info");
                                                                    setIsAdmin(0);
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to remove user from chat as admin. Please try again", "alert");
                                                                }
                                                            }
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to remove user from chat as admin. Please try again", "alert");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        alertDialog.dismiss();
                                                        snackbar.dismiss();
                                                        childViewHolder.progressBar.setVisibility(View.GONE);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to remove user from chat as admin. Please try again", "alert");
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

                                                        params.put("chat_id", String.valueOf(getChatId()));
                                                        params.put("admin_chat_user_id", String.valueOf(getChatUserId()));
                                                        Log.d(TAG, "chat_id " + String.valueOf(getChatId()));
                                                        Log.d(TAG, "admin_chat_user_id " + String.valueOf(getChatUserId()));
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
                                                MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                                            } else {
                                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response CHAT_REMOVE_CHAT_USER_ADMIN " + response);
                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        alertDialog.dismiss();
                                                        childViewHolder.progressBar.setVisibility(View.GONE);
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
                                                                    setSnackbar(getCoordinatorLayout(), "User removed from chat as admin", "info");
                                                                    setIsAdmin(0);
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to remove user from chat as admin. Please try again", "alert");
                                                                }
                                                            }
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to remove user from chat as admin. Please try again", "alert");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        alertDialog.dismiss();
                                                        snackbar.dismiss();
                                                        childViewHolder.progressBar.setVisibility(View.GONE);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to remove user from chat as admin. Please try again", "alert");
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

                                                        params.put("chat_id", String.valueOf(getChatId()));
                                                        params.put("admin_chat_user_id", String.valueOf(getChatUserId()));
                                                        Log.d(TAG, "chat_id " + String.valueOf(getChatId()));
                                                        Log.d(TAG, "admin_chat_user_id " + String.valueOf(getChatUserId()));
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
                                                MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                                            }
                                        }
                                    });

                                    Button dismissButton = ((AlertDialog) dialogInterface).getButton(DialogInterface.BUTTON_NEUTRAL);
                                    dismissButton.setTextColor(ContextCompat.getColor(view.getContext(), R.color.ColorWhite));
                                    dismissButton.setBackgroundColor(ContextCompat.getColor(view.getContext(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                                    dismissButton.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            alertDialog.dismiss();
                                        }
                                    });
                                }
                            });

                            alertDialog.show();
                        } else {
                            android.app.AlertDialog.Builder dialogBuilder = new android.app.AlertDialog.Builder(view.getContext());
                            dialogBuilder.setTitle("Modify user");
                            dialogBuilder.setPositiveButton("Make Admin", null);
                            dialogBuilder.setNegativeButton("Remove", null);
                            dialogBuilder.setNeutralButton("Back", null);

                            final android.app.AlertDialog alertDialog = dialogBuilder.create();
                            alertDialog.setOnShowListener(new DialogInterface.OnShowListener() {
                                @Override
                                public void onShow(DialogInterface dialogInterface) {

                                    Button positiveButton = ((AlertDialog) dialogInterface).getButton(DialogInterface.BUTTON_POSITIVE);
                                    positiveButton.setTextColor(ContextCompat.getColor(view.getContext(), R.color.ColorWhite));
                                    positiveButton.setBackgroundColor(view.getContext().getResources().getColor(R.color.ColorWarning));
                                    positiveButton.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            childViewHolder.progressBar.setVisibility(View.VISIBLE);
                                            childViewHolder.progressBar.animate();
                                            if (snackbar != null) {
                                                snackbar.dismiss();
                                            }

                                            String url = URL_API + CHAT_MAKE_CHAT_USER_ADMIN;
                                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                            if (IS_COMPRESSED > 0) {
                                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response CHAT_MAKE_CHAT_USER_ADMIN " + response);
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
                                                                    setSnackbar(getCoordinatorLayout(), "User set as admin", "info");
                                                                    setIsAdmin(1);
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to set user as admin. Please try again", "alert");
                                                                    Log.d(TAG, "Response is empty error");
                                                                }
                                                            }
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to set user as admin. Please try again", "alert");
                                                            Log.d(TAG, "Response is empty error");
                                                        }
                                                        childViewHolder.progressBar.setVisibility(View.GONE);
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        alertDialog.dismiss();
                                                        setSnackbar(getCoordinatorLayout(), "Unable to set user as admin. Please try again", "alert");
                                                        childViewHolder.progressBar.setVisibility(View.GONE);
                                                        error.printStackTrace();
                                                        Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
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

                                                        params.put("chat_id", String.valueOf(getChatId()));
                                                        Log.d(TAG, "chat_id " + String.valueOf(getChatId()));
                                                        params.put("admin_chat_user_id", String.valueOf(getChatUserId()));
                                                        Log.d(TAG, "admin_chat_user_id " + String.valueOf(getChatUserId()));
                                                        return params;
                                                    }
                                                };

                                                gZipRequest.setRetryPolicy(new RetryPolicy() {
                                                    @Override
                                                    public int getCurrentTimeout() {
                                                        Log.d(TAG, "getCurrentTimeout called");
                                                        return VOLLEY_TIME_OUT_10_SECONDS;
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

                                                MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                                            } else {
                                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response CHAT_MAKE_CHAT_USER_ADMIN " + response);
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
                                                                    setSnackbar(getCoordinatorLayout(), "User set as admin", "info");
                                                                    setIsAdmin(1);
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to set user as admin. Please try again", "alert");
                                                                    Log.d(TAG, "Response is empty error");
                                                                }
                                                            }
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to set user as admin. Please try again", "alert");
                                                            Log.d(TAG, "Response is empty error");
                                                        }
                                                        childViewHolder.progressBar.setVisibility(View.GONE);
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        alertDialog.dismiss();
                                                        setSnackbar(getCoordinatorLayout(), "Unable to set user as admin. Please try again", "alert");
                                                        childViewHolder.progressBar.setVisibility(View.GONE);
                                                        error.printStackTrace();
                                                        Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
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

                                                        params.put("chat_id", String.valueOf(getChatId()));
                                                        Log.d(TAG, "chat_id " + String.valueOf(getChatId()));
                                                        params.put("admin_chat_user_id", String.valueOf(getChatUserId()));
                                                        Log.d(TAG, "admin_chat_user_id " + String.valueOf(getChatUserId()));
                                                        return params;
                                                    }
                                                };

                                                stringRequest.setRetryPolicy(new RetryPolicy() {
                                                    @Override
                                                    public int getCurrentTimeout() {
                                                        Log.d(TAG, "getCurrentTimeout called");
                                                        return VOLLEY_TIME_OUT_10_SECONDS;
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
                                                MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                                            }
                                        }
                                    });

                                    Button negativeButton = ((AlertDialog) dialogInterface).getButton(DialogInterface.BUTTON_NEGATIVE);
                                    negativeButton.setTextColor(ContextCompat.getColor(view.getContext(), R.color.ColorWhite));
                                    negativeButton.setBackgroundColor(view.getContext().getResources().getColor(R.color.ColorRed));
                                    negativeButton.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            childViewHolder.progressBar.setVisibility(View.VISIBLE);
                                            childViewHolder.progressBar.animate();
                                            if (snackbar != null) {
                                                snackbar.dismiss();
                                            }

                                            setSnackbar(getCoordinatorLayout(), "Removing chat user from the chat. Please wait !", "info");
                                            String url = URL_API + CHAT_REMOVE_CHAT_USER;
                                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                            if (IS_COMPRESSED > 0) {
                                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response CHAT_REMOVE_CHAT_USER " + response);
                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        alertDialog.dismiss();
                                                        childViewHolder.progressBar.setVisibility(View.GONE);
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
                                                                    setSnackbar(getCoordinatorLayout(), "User removed from chat", "info");
                                                                    adapter.removeItem(childViewHolder.getAdapterPosition(), payloads);
                                                                    adapter.notifyItemRangeChanged(childViewHolder.getAdapterPosition(), adapter.getItemCount());
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to remove user from chat. Please try again", "alert");
                                                                }
                                                            }
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to remove user from chat. Please try again",
                                                                    "alert");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        alertDialog.dismiss();
                                                        snackbar.dismiss();
                                                        childViewHolder.progressBar.setVisibility(View.GONE);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to remove user from chat. Please try again", "alert");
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

                                                        params.put("chat_id", String.valueOf(getChatId()));
                                                        params.put("removed_chat_user_id", String.valueOf(getChatUserId()));
                                                        Log.d(TAG, "chat_id " + String.valueOf(getChatId()));
                                                        Log.d(TAG, "removed_chat_user_id " + String.valueOf(getChatUserId()));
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

                                                MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                                            } else {
                                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response CHAT_REMOVE_CHAT_USER " + response);
                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        alertDialog.dismiss();
                                                        childViewHolder.progressBar.setVisibility(View.GONE);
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
                                                                    setSnackbar(getCoordinatorLayout(), "User removed from chat", "info");
                                                                    adapter.removeItem(childViewHolder.getAdapterPosition(), payloads);
                                                                    adapter.notifyItemRangeChanged(childViewHolder.getAdapterPosition(), adapter.getItemCount());
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to remove user from chat. Please try again", "alert");
                                                                }
                                                            }
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to remove user from chat. Please try again",
                                                                    "alert");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        alertDialog.dismiss();
                                                        snackbar.dismiss();
                                                        childViewHolder.progressBar.setVisibility(View.GONE);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to remove user from chat. Please try again", "alert");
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

                                                        params.put("chat_id", String.valueOf(getChatId()));
                                                        params.put("removed_chat_user_id", String.valueOf(getChatUserId()));
                                                        Log.d(TAG, "chat_id " + String.valueOf(getChatId()));
                                                        Log.d(TAG, "removed_chat_user_id " + String.valueOf(getChatUserId()));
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
                                                MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                                            }
                                        }
                                    });

                                    Button dismissButton = ((AlertDialog) dialogInterface).getButton(DialogInterface.BUTTON_NEUTRAL);
                                    dismissButton.setTextColor(ContextCompat.getColor(view.getContext(), R.color.ColorWhite));
                                    dismissButton.setBackgroundColor(ContextCompat.getColor(view.getContext(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                                    dismissButton.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            alertDialog.dismiss();
                                        }
                                    });
                                }
                            });

                            alertDialog.show();
                        }
                    }
                });
            }

            if (getUserHasProfilePic() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getUserProfilePic();

                Log.d("JSON", "imageLink Pre " + imageLink);
                if (imageLink == null) {
                    imageLink = "http:\\/\\/scontent-a-fra.cdninstagram.com\\/hphotos-xpf1\\/t51.2885-15\\/s306x306\\/e15\\/10665483_429615813855717_1490926670_n.jpg";
                }

                imageLink = getUserProfilePic();
                Log.d("JSON", "imageLink Post " + imageLink);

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

                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(
                        holder.itemView.getContext(), ColorProvider.ColorPrimary(getChatUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getUserAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(getChatUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.textViewUserAbb.getContext(), CircleProvider.ColorDark(getChatUserSubAccountType())));
            }
        }

        setAdapterPosition(holder.getAdapterPosition());

        holder.relativeLayoutImageMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("user_name", getUserName());
                launchNewIntent.putExtra("user_abb", getUserAbb());
                launchNewIntent.putExtra("user_has_image", getUserHasProfilePic());
                launchNewIntent.putExtra("user_image_link", getUserProfilePic());
                launchNewIntent.putExtra("user_sub_account_type", getChatUserSubAccountType());
                launchNewIntent.putExtra("user_is_online", getIsUserOnline());
                launchNewIntent.putExtra("user_prime_id", getChatUserPrimeId());
                launchNewIntent.putExtra("user_account_id", getChatUserAccountId());
                view.getContext().startActivity(launchNewIntent);
            }
        });
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getUserName() != null) {
            name = getUserName();
            Log.v(TAG, "filter called! " + getUserName().toLowerCase().trim().contains(constraint));
        }
        return (getUserName() != null && name.toLowerCase().trim().contains(constraint));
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
    static final class ChildViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout, linearLayoutContent;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewUserPic, relativeLayoutOuterTextViewUserAbb,
                relativeLayoutInnerTextViewUserAbb, relativeLayoutImage;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewUserName, textViewStatus,
                textViewJoined, textViewIsCreator;
        private ImageView imageViewUserOnline;

        private ProgressBar progressBar;
        private View viewDivider;
        private TextView textViewLastSeen;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutImage = view.findViewById(R.id.relative_layout_image);
            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewUserPic = view.findViewById(R.id.relative_layout_image_view_user_pic);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutOuterTextViewUserAbb = view.findViewById(R.id.relative_layout_outer_text_view_user_abb);
            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);
            this.imageViewUserOnline = view.findViewById(R.id.image_view_user_online);

            this.linearLayoutContent = view.findViewById(R.id.linear_layout_content);
            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewStatus = view.findViewById(R.id.text_view_status);
            this.textViewJoined = view.findViewById(R.id.text_view_joined);

            this.textViewIsCreator = view.findViewById(R.id.text_view_is_creator);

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
        return "AssignPlanStepsListSubItem[" + super.toString() + "]";
    }
}