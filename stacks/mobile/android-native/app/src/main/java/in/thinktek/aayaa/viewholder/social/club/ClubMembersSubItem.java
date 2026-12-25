package in.thinktek.aayaa.viewholder.social.club;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.CLUB_ADD_ADMIN_MEMBER_CLUB;
import static in.thinktek.aayaa.tools.AppConstants.CLUB_ADD_MEMBER_CLUB;
import static in.thinktek.aayaa.tools.AppConstants.CLUB_REJECT_MEMBER_CLUB;
import static in.thinktek.aayaa.tools.AppConstants.CLUB_REMOVE_ADMIN_MEMBER_CLUB;
import static in.thinktek.aayaa.tools.AppConstants.CLUB_REMOVE_MEMBER_CLUB;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.Button;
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

public class ClubMembersSubItem extends ClubMembersAbstractModelItem<ClubMembersSubItem.ChildViewHolder>
        implements ISectionable<ClubMembersSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ClubMembersSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;
    private Snackbar snackbar;

    public ClubMembersSubItem(String id) {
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
        return R.layout.list_item_club_member;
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
                if (getClubMemberUserName() != null && getClubMemberUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getClubMemberUserName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.linearLayoutRootLayoutClubMembers.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayoutClubMembers.getVisibility() == View.VISIBLE) {

            final ChildViewHolder childViewHolder = holder;

            holder.linearLayoutRootLayoutClubMembers.setBackgroundColor(
                    ContextCompat.getColor(holder.linearLayoutRootLayoutClubMembers.getContext(),
                            ColorProvider.ColorCardBackground()));

            holder.textViewUserName.setText(getClubMemberUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorUserPrimaryText(getClubMemberUserSubAccountType())));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            if (getIsPending() > 0) {
                holder.textViewAddedBy.setText("Applied for membership on " + getMemberSince());
                holder.textViewAddedBy.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewAddedBy.setTextColor(ContextCompat.getColor(holder.textViewAddedBy.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewLastSeen.setVisibility(View.GONE);
            } else {
                holder.textViewAddedBy.setText("Added by - " + getApprovedByAdminUserName());
                holder.textViewAddedBy.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewAddedBy.setTextColor(ContextCompat.getColor(holder.textViewAddedBy.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewLastSeen.setText("Member since\n" + getMemberSince());
                holder.textViewLastSeen.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLastSeen.setTextColor(ContextCompat.getColor(holder.textViewLastSeen.getContext(),
                        ColorProvider.ColorSecondaryText()));
            }

            holder.buttonDisapprove.setTypeface(AppConstants.mTypefaceHeading);
            holder.buttonDisapprove.setTextColor(ContextCompat.getColor(
                    holder.buttonDisapprove.getContext(),R.color.ColorWhite));

            holder.buttonApprove.setTypeface(AppConstants.mTypefaceHeading);
            holder.buttonApprove.setTextColor(ContextCompat.getColor(
                    holder.buttonApprove.getContext(),R.color.ColorWhite));

            if (getUserIsAClubAdmin() > 0) {
                holder.buttonApprove.setVisibility(View.VISIBLE);

                if (getIsPending() > 0) {
                    holder.buttonDisapprove.setBackgroundColor(ContextCompat.getColor(
                            holder.buttonDisapprove.getContext(),R.color.ColorRed));

                    holder.buttonApprove.setBackgroundColor(ContextCompat.getColor(
                            holder.buttonApprove.getContext(),R.color.ColorAttendancePresent));

                    holder.linearLayoutButtons.setWeightSum(2);
                    holder.buttonDisapprove.setVisibility(View.VISIBLE);
                    holder.buttonApprove.setText("Approve");

                    holder.buttonDisapprove.setText("Disapprove");
                    holder.buttonApprove.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(final View view) {
                            childViewHolder.progressBar.setVisibility(View.VISIBLE);
                            childViewHolder.progressBar.animate();
                            childViewHolder.buttonApprove.setEnabled(false);
                            if (snackbar != null) {
                                snackbar.dismiss();
                            }

                            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                    childViewHolder.buttonApprove.getContext());
                            builder.setTitle("Approve application");
                            builder.setMessage(getClubMemberUserName() + "' application will be approved.\n" +
                                    "Do you want to do this ?");
                            builder.setNegativeButton("NO",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            childViewHolder.buttonApprove.setEnabled(true);
                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                        }
                                    });
                            builder.setPositiveButton("YES",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            childViewHolder.buttonApprove.setEnabled(false);
                                            {
                                                setSnackbar(getCoordinatorLayout(), "Accepting club membership application. Please wait !", "info");
                                                String url = URL_API + CLUB_ADD_MEMBER_CLUB;
                                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                                if (IS_COMPRESSED > 0) {
                                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                        @Override
                                                        public void onResponse(String response) {
                                                            Log.d(TAG, "Response CLUB_ADD_MEMBER_CLUB " + response);
                                                            GsonBuilder builder = new GsonBuilder();
                                                            Gson mGson = builder.create();
                                                            boolean error, result;
                                                            String errorMessage;
                                                            childViewHolder.buttonApprove.setEnabled(true);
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
                                                                        setSnackbar(getCoordinatorLayout(), "Application accepted !", "info");
                                                                        setIsPending(0);
                                                                        adapter.notifyDataSetChanged();
                                                                    } else {
                                                                        setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                                    }
                                                                }
                                                            } else {
                                                                setSnackbar(getCoordinatorLayout(), "Unable to accept application. Please try again", "alert");
                                                            }
                                                        }
                                                    }, new Response.ErrorListener() {
                                                        @Override
                                                        public void onErrorResponse(VolleyError error) {
                                                            childViewHolder.buttonApprove.setEnabled(true);
                                                            snackbar.dismiss();
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                            setSnackbar(getCoordinatorLayout(), "Unable to accept application. Please try again", "alert");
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

                                                            params.put("club_pending_member_id", String.valueOf(getClubMemberId()));
                                                            Log.d(TAG, "club_pending_member_id " + String.valueOf(getClubMemberId()));
                                                            return params;
                                                        }
                                                    };

                                                    gZipRequest.setRetryPolicy(new RetryPolicy() {
                                                        @Override
                                                        public int getCurrentTimeout() {
                                                            Log.d(TAG, "getCurrentTimeout called");
                                                            return VOLLEY_TIME_OUT_15_SECONDS;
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
                                                            Log.d(TAG, "Response CLUB_ADD_MEMBER_CLUB " + response);
                                                            GsonBuilder builder = new GsonBuilder();
                                                            Gson mGson = builder.create();
                                                            boolean error, result;
                                                            String errorMessage;
                                                            childViewHolder.buttonApprove.setEnabled(true);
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
                                                                        setSnackbar(getCoordinatorLayout(), "Application accepted !", "info");
                                                                        setIsPending(0);
                                                                        /*adapter.removeItem(holder.getAdapterPosition(), payloads);
                                                                        adapter.notifyItemRangeChanged(holder.getAdapterPosition(), adapter.getItemCount());*/
                                                                        adapter.notifyDataSetChanged();
                                                                    } else {
                                                                        setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                                    }
                                                                }
                                                            } else {
                                                                setSnackbar(getCoordinatorLayout(), "Unable to accept application. Please try again", "alert");
                                                            }
                                                        }
                                                    }, new Response.ErrorListener() {
                                                        @Override
                                                        public void onErrorResponse(VolleyError error) {
                                                            childViewHolder.buttonApprove.setEnabled(true);
                                                            snackbar.dismiss();
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                            setSnackbar(getCoordinatorLayout(), "Unable to accept application. Please try again", "alert");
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

                                                            params.put("club_pending_member_id", String.valueOf(getClubMemberId()));
                                                            Log.d(TAG, "club_pending_member_id " + String.valueOf(getClubMemberId()));
                                                            return params;
                                                        }
                                                    };

                                                    stringRequest.setRetryPolicy(new RetryPolicy() {
                                                        @Override
                                                        public int getCurrentTimeout() {
                                                            Log.d(TAG, "getCurrentTimeout called");
                                                            return VOLLEY_TIME_OUT_15_SECONDS;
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
                                        }
                                    });
                            builder.show();
                        }
                    });

                    holder.buttonDisapprove.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            childViewHolder.progressBar.setVisibility(View.VISIBLE);
                            childViewHolder.progressBar.animate();
                            childViewHolder.buttonDisapprove.setEnabled(false);
                            if (snackbar != null) {
                                snackbar.dismiss();
                            }
                            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                    childViewHolder.buttonDisapprove.getContext());
                            builder.setTitle("Reject application");
                            builder.setMessage(getClubMemberUserName() + "' application will be rejected.\n" +
                                    "Do you want to do this ?");
                            builder.setNegativeButton("NO",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            childViewHolder.buttonDisapprove.setEnabled(true);
                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                        }
                                    });
                            builder.setPositiveButton("YES",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            childViewHolder.buttonDisapprove.setEnabled(false);
                                            setSnackbar(getCoordinatorLayout(), "Rejecting club membership application. Please wait !", "info");
                                            String url = URL_API + CLUB_REJECT_MEMBER_CLUB;
                                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                            if (IS_COMPRESSED > 0) {
                                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response CLUB_REJECT_MEMBER_CLUB " + response);
                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        childViewHolder.buttonDisapprove.setEnabled(true);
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
                                                                    setSnackbar(getCoordinatorLayout(), "Application rejected !", "info");
                                                                    adapter.removeItem(childViewHolder.getAdapterPosition(), payloads);
                                                                    adapter.notifyItemRangeChanged(childViewHolder.getAdapterPosition(), adapter.getItemCount());
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to reject application. Please try again", "alert");
                                                                }
                                                            }
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to reject application. Please try again", "alert");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        childViewHolder.buttonDisapprove.setEnabled(true);
                                                        snackbar.dismiss();
                                                        childViewHolder.progressBar.setVisibility(View.GONE);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to reject application. Please try again", "alert");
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

                                                        params.put("club_pending_member_id", String.valueOf(getClubMemberId()));
                                                        Log.d(TAG, "club_pending_member_id " + String.valueOf(getClubMemberId()));
                                                        return params;
                                                    }
                                                };

                                                gZipRequest.setRetryPolicy(new RetryPolicy() {
                                                    @Override
                                                    public int getCurrentTimeout() {
                                                        Log.d(TAG, "getCurrentTimeout called");
                                                        return VOLLEY_TIME_OUT_15_SECONDS;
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

                                                MySingleton.getInstance(childViewHolder.buttonDisapprove.getContext()).addToRequestQueue(gZipRequest);
                                            } else {
                                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response CLUB_REJECT_MEMBER_CLUB " + response);
                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        childViewHolder.buttonDisapprove.setEnabled(true);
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
                                                                    setSnackbar(getCoordinatorLayout(), "Application rejected !", "info");
                                                                    adapter.removeItem(childViewHolder.getAdapterPosition(), payloads);
                                                                    adapter.notifyItemRangeChanged(childViewHolder.getAdapterPosition(), adapter.getItemCount());
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to reject application. Please try again", "alert");
                                                                }
                                                            }
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to reject application. Please try again", "alert");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        childViewHolder.buttonDisapprove.setEnabled(true);
                                                        snackbar.dismiss();
                                                        childViewHolder.progressBar.setVisibility(View.GONE);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to reject application. Please try again", "alert");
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

                                                        params.put("club_pending_member_id", String.valueOf(getClubMemberId()));
                                                        Log.d(TAG, "club_pending_member_id " + String.valueOf(getClubMemberId()));
                                                        return params;
                                                    }
                                                };

                                                stringRequest.setRetryPolicy(new RetryPolicy() {
                                                    @Override
                                                    public int getCurrentTimeout() {
                                                        Log.d(TAG, "getCurrentTimeout called");
                                                        return VOLLEY_TIME_OUT_15_SECONDS;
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

                                                MySingleton.getInstance(childViewHolder.buttonDisapprove.getContext()).addToRequestQueue(stringRequest);
                                            }
                                        }
                                    });
                            builder.show();
                        }
                    });
                } else {
                    if (getIsAdmin() > 0) {
                        holder.linearLayoutButtons.setWeightSum(1);
                        holder.buttonDisapprove.setVisibility(View.GONE);
                        holder.buttonApprove.setText("Remove as admin");
                        holder.buttonApprove.setBackgroundColor(ContextCompat.getColor(
                                holder.buttonApprove.getContext(),R.color.MainColorPrimary));

                        holder.buttonApprove.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                childViewHolder.progressBar.setVisibility(View.VISIBLE);
                                childViewHolder.progressBar.animate();
                                childViewHolder.buttonApprove.setEnabled(false);
                                if (snackbar != null) {
                                    snackbar.dismiss();
                                }
                                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                        childViewHolder.buttonApprove.getContext());
                                builder.setTitle("Remove admin");
                                builder.setMessage(getClubMemberUserName() + "' will be removed as admin of this club.\n" +
                                        "Do you want to do this ?");
                                builder.setNegativeButton("NO",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog,
                                                                int which) {
                                                dialog.dismiss();
                                                childViewHolder.buttonApprove.setEnabled(true);
                                                childViewHolder.progressBar.setVisibility(View.GONE);
                                            }
                                        });
                                builder.setPositiveButton("YES",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog,
                                                                int which) {
                                                dialog.dismiss();
                                                childViewHolder.buttonApprove.setEnabled(false);
                                                setSnackbar(getCoordinatorLayout(), "Removing club member as admin of this club. Please wait !", "info");
                                                String url = URL_API + CLUB_REMOVE_ADMIN_MEMBER_CLUB;
                                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                                if (IS_COMPRESSED > 0) {
                                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                        @Override
                                                        public void onResponse(String response) {
                                                            Log.d(TAG, "Response CLUB_REMOVE_ADMIN_MEMBER_CLUB " + response);
                                                            GsonBuilder builder = new GsonBuilder();
                                                            Gson mGson = builder.create();
                                                            boolean error, result;
                                                            String errorMessage;
                                                            childViewHolder.buttonApprove.setEnabled(true);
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
                                                                        setSnackbar(getCoordinatorLayout(), "Member removed as admin of the club", "info");
                                                                        setIsAdmin(0);
                                                                            /*adapter.removeItem(holder.getAdapterPosition(), payloads);
                                                                            adapter.notifyItemRangeChanged(holder.getAdapterPosition(), adapter.getItemCount());*/
                                                                        adapter.notifyDataSetChanged();
                                                                    } else {
                                                                        setSnackbar(getCoordinatorLayout(), "Unable to remove member as admin of the club. Please try again", "alert");
                                                                    }
                                                                }
                                                            } else {
                                                                setSnackbar(getCoordinatorLayout(), "Unable to remove member as admin of the club. Please try again", "alert");
                                                            }
                                                        }
                                                    }, new Response.ErrorListener() {
                                                        @Override
                                                        public void onErrorResponse(VolleyError error) {
                                                            childViewHolder.buttonApprove.setEnabled(true);
                                                            snackbar.dismiss();
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                            setSnackbar(getCoordinatorLayout(), "Unable to remove member as admin of the club. Please try again", "alert");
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

                                                            params.put("club_member_id", String.valueOf(getClubMemberId()));
                                                            Log.d(TAG, "club_member_id " + String.valueOf(getClubMemberId()));
                                                            return params;
                                                        }
                                                    };

                                                    gZipRequest.setRetryPolicy(new RetryPolicy() {
                                                        @Override
                                                        public int getCurrentTimeout() {
                                                            Log.d(TAG, "getCurrentTimeout called");
                                                            return VOLLEY_TIME_OUT_15_SECONDS;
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

                                                    MySingleton.getInstance(childViewHolder.buttonApprove.getContext()).addToRequestQueue(gZipRequest);
                                                } else {
                                                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                        @Override
                                                        public void onResponse(String response) {
                                                            Log.d(TAG, "Response CLUB_REMOVE_ADMIN_MEMBER_CLUB " + response);
                                                            GsonBuilder builder = new GsonBuilder();
                                                            Gson mGson = builder.create();
                                                            boolean error, result;
                                                            String errorMessage;
                                                            childViewHolder.buttonApprove.setEnabled(true);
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
                                                                        setSnackbar(getCoordinatorLayout(), "Member removed as admin of the club", "info");
                                                                        setIsAdmin(0);
                                                                            /*adapter.removeItem(holder.getAdapterPosition(), payloads);
                                                                            adapter.notifyItemRangeChanged(holder.getAdapterPosition(), adapter.getItemCount());*/
                                                                        adapter.notifyDataSetChanged();
                                                                    } else {
                                                                        setSnackbar(getCoordinatorLayout(), "Unable to remove member as admin of the club. Please try again", "alert");
                                                                    }
                                                                }
                                                            } else {
                                                                setSnackbar(getCoordinatorLayout(), "Unable to remove member as admin of the club. Please try again", "alert");
                                                            }
                                                        }
                                                    }, new Response.ErrorListener() {
                                                        @Override
                                                        public void onErrorResponse(VolleyError error) {
                                                            childViewHolder.buttonApprove.setEnabled(true);
                                                            snackbar.dismiss();
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                            setSnackbar(getCoordinatorLayout(), "Unable to remove member as admin of the club. Please try again", "alert");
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

                                                            params.put("club_member_id", String.valueOf(getClubMemberId()));
                                                            Log.d(TAG, "club_member_id " + String.valueOf(getClubMemberId()));
                                                            return params;
                                                        }
                                                    };

                                                    stringRequest.setRetryPolicy(new RetryPolicy() {
                                                        @Override
                                                        public int getCurrentTimeout() {
                                                            Log.d(TAG, "getCurrentTimeout called");
                                                            return VOLLEY_TIME_OUT_15_SECONDS;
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

                                                    MySingleton.getInstance(childViewHolder.buttonApprove.getContext()).addToRequestQueue(stringRequest);
                                                }
                                            }
                                        });
                                builder.show();
                            }
                        });
                    } else {
                        holder.linearLayoutButtons.setWeightSum(2);
                        holder.buttonDisapprove.setVisibility(View.VISIBLE);
                        holder.buttonApprove.setText("Remove from club");
                        holder.buttonApprove.setBackgroundColor(ContextCompat.getColor(
                                holder.buttonApprove.getContext(),R.color.ColorRed));
                        holder.buttonApprove.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                childViewHolder.progressBar.setVisibility(View.VISIBLE);
                                childViewHolder.progressBar.animate();
                                childViewHolder.buttonApprove.setEnabled(false);
                                if (snackbar != null) {
                                    snackbar.dismiss();
                                }
                                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                        childViewHolder.buttonApprove.getContext());
                                builder.setTitle("Remove user");
                                builder.setMessage(getClubMemberUserName() + "' will be removed from this club.\n" +
                                        "Do you want to do this ?");
                                builder.setNegativeButton("NO",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog,
                                                                int which) {
                                                dialog.dismiss();
                                                childViewHolder.buttonApprove.setEnabled(true);
                                            }
                                        });
                                builder.setPositiveButton("YES",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog,
                                                                int which) {
                                                dialog.dismiss();
                                                childViewHolder.buttonApprove.setEnabled(false);
                                                setSnackbar(getCoordinatorLayout(), "Removing club member from the club. Please wait !", "info");
                                                String url = URL_API + CLUB_REMOVE_MEMBER_CLUB;
                                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                                if (IS_COMPRESSED > 0) {
                                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                        @Override
                                                        public void onResponse(String response) {
                                                            Log.d(TAG, "Response CLUB_REMOVE_MEMBER_CLUB " + response);
                                                            GsonBuilder builder = new GsonBuilder();
                                                            Gson mGson = builder.create();
                                                            boolean error, result;
                                                            String errorMessage;
                                                            childViewHolder.buttonApprove.setEnabled(true);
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
                                                                        setSnackbar(getCoordinatorLayout(), "Member removed from club", "info");
                                                                        adapter.removeItem(childViewHolder.getAdapterPosition(), payloads);
                                                                        adapter.notifyItemRangeChanged(childViewHolder.getAdapterPosition(), adapter.getItemCount());
                                                                        adapter.notifyDataSetChanged();
                                                                    } else {
                                                                        setSnackbar(getCoordinatorLayout(), "Unable to remove member from club. Please try again", "alert");
                                                                    }
                                                                }
                                                            } else {
                                                                setSnackbar(getCoordinatorLayout(), "Unable to remove member from club. Please try again", "alert");
                                                            }
                                                        }
                                                    }, new Response.ErrorListener() {
                                                        @Override
                                                        public void onErrorResponse(VolleyError error) {
                                                            childViewHolder.buttonApprove.setEnabled(true);
                                                            snackbar.dismiss();
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                            setSnackbar(getCoordinatorLayout(), "Unable to remove member from club. Please try again", "alert");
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

                                                            params.put("club_member_id", String.valueOf(getClubMemberId()));
                                                            Log.d(TAG, "club_member_id " + String.valueOf(getClubMemberId()));
                                                            return params;
                                                        }
                                                    };

                                                    gZipRequest.setRetryPolicy(new RetryPolicy() {
                                                        @Override
                                                        public int getCurrentTimeout() {
                                                            Log.d(TAG, "getCurrentTimeout called");
                                                            return VOLLEY_TIME_OUT_15_SECONDS;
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

                                                    MySingleton.getInstance(childViewHolder.buttonApprove.getContext()).addToRequestQueue(gZipRequest);
                                                } else {
                                                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                        @Override
                                                        public void onResponse(String response) {
                                                            Log.d(TAG, "Response CLUB_REMOVE_MEMBER_CLUB " + response);
                                                            GsonBuilder builder = new GsonBuilder();
                                                            Gson mGson = builder.create();
                                                            boolean error, result;
                                                            String errorMessage;
                                                            childViewHolder.buttonApprove.setEnabled(true);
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
                                                                        setSnackbar(getCoordinatorLayout(), "Member removed from club", "info");
                                                                        adapter.removeItem(childViewHolder.getAdapterPosition(), payloads);
                                                                        adapter.notifyItemRangeChanged(childViewHolder.getAdapterPosition(), adapter.getItemCount());
                                                                        adapter.notifyDataSetChanged();
                                                                    } else {
                                                                        setSnackbar(getCoordinatorLayout(), "Unable to remove member from club. Please try again", "alert");
                                                                    }
                                                                }
                                                            } else {
                                                                setSnackbar(getCoordinatorLayout(), "Unable to remove member from club. Please try again", "alert");
                                                            }
                                                        }
                                                    }, new Response.ErrorListener() {
                                                        @Override
                                                        public void onErrorResponse(VolleyError error) {
                                                            childViewHolder.buttonApprove.setEnabled(true);
                                                            snackbar.dismiss();
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                            setSnackbar(getCoordinatorLayout(), "Unable to remove member from club. Please try again", "alert");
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

                                                            params.put("club_member_id", String.valueOf(getClubMemberId()));
                                                            Log.d(TAG, "club_member_id " + String.valueOf(getClubMemberId()));
                                                            return params;
                                                        }
                                                    };

                                                    stringRequest.setRetryPolicy(new RetryPolicy() {
                                                        @Override
                                                        public int getCurrentTimeout() {
                                                            Log.d(TAG, "getCurrentTimeout called");
                                                            return VOLLEY_TIME_OUT_15_SECONDS;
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

                                                    MySingleton.getInstance(childViewHolder.buttonApprove.getContext()).addToRequestQueue(stringRequest);
                                                }
                                            }
                                        });
                                builder.show();
                            }
                        });

                        holder.buttonDisapprove.setText("Make admin");
                        holder.buttonDisapprove.setBackgroundColor(ContextCompat.getColor(
                                holder.buttonDisapprove.getContext(),R.color.ColorAttendancePresent));
                        holder.buttonDisapprove.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                childViewHolder.progressBar.setVisibility(View.VISIBLE);
                                childViewHolder.progressBar.animate();
                                childViewHolder.buttonDisapprove.setEnabled(false);
                                if (snackbar != null) {
                                    snackbar.dismiss();
                                }
                                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                        childViewHolder.buttonDisapprove.getContext());
                                builder.setTitle("Make user an admin");
                                builder.setMessage(getClubMemberUserName() + "' will be made as an admin in this club.\n" +
                                        "Do you want to do this ?");
                                builder.setNegativeButton("NO",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog,
                                                                int which) {
                                                dialog.dismiss();
                                                childViewHolder.buttonDisapprove.setEnabled(true);
                                                childViewHolder.progressBar.setVisibility(View.GONE);
                                            }
                                        });
                                builder.setPositiveButton("YES",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog,
                                                                int which) {
                                                dialog.dismiss();
                                                childViewHolder.buttonDisapprove.setEnabled(false);
                                                setSnackbar(getCoordinatorLayout(), "Making club member as an admin in the club. Please wait !", "info");
                                                String url = URL_API + CLUB_ADD_ADMIN_MEMBER_CLUB;
                                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                                if (IS_COMPRESSED > 0) {
                                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                        @Override
                                                        public void onResponse(String response) {
                                                            Log.d(TAG, "Response CLUB_ADD_ADMIN_MEMBER_CLUB " + response);
                                                            GsonBuilder builder = new GsonBuilder();
                                                            Gson mGson = builder.create();
                                                            boolean error, result;
                                                            String errorMessage;
                                                            childViewHolder.buttonDisapprove.setEnabled(true);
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
                                                                        setSnackbar(getCoordinatorLayout(), "Member has been made an admin !", "info");
                                                                            /*adapter.removeItem(holder.getAdapterPosition(), payloads);
                                                                            adapter.notifyItemRangeChanged(holder.getAdapterPosition(), adapter.getItemCount());*/
                                                                        setIsAdmin(1);
                                                                        adapter.notifyDataSetChanged();
                                                                    } else {
                                                                        setSnackbar(getCoordinatorLayout(), "Unable to make user as admin in the club. Please try again", "alert");
                                                                    }
                                                                }
                                                            } else {
                                                                setSnackbar(getCoordinatorLayout(), "Unable to make user as admin in the club. Please try again", "alert");
                                                            }
                                                        }
                                                    }, new Response.ErrorListener() {
                                                        @Override
                                                        public void onErrorResponse(VolleyError error) {
                                                            childViewHolder.buttonDisapprove.setEnabled(true);
                                                            snackbar.dismiss();
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                            setSnackbar(getCoordinatorLayout(), "Unable to make user as admin in the club. Please try again", "alert");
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

                                                            params.put("club_member_id", String.valueOf(getClubMemberId()));
                                                            Log.d(TAG, "club_member_id " + String.valueOf(getClubMemberId()));
                                                            return params;
                                                        }
                                                    };

                                                    gZipRequest.setRetryPolicy(new RetryPolicy() {
                                                        @Override
                                                        public int getCurrentTimeout() {
                                                            Log.d(TAG, "getCurrentTimeout called");
                                                            return VOLLEY_TIME_OUT_15_SECONDS;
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

                                                    MySingleton.getInstance(childViewHolder.buttonDisapprove.getContext()).addToRequestQueue(gZipRequest);
                                                } else {
                                                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                        @Override
                                                        public void onResponse(String response) {
                                                            Log.d(TAG, "Response CLUB_ADD_ADMIN_MEMBER_CLUB " + response);
                                                            GsonBuilder builder = new GsonBuilder();
                                                            Gson mGson = builder.create();
                                                            boolean error, result;
                                                            String errorMessage;
                                                            childViewHolder.buttonDisapprove.setEnabled(true);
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
                                                                        setSnackbar(getCoordinatorLayout(), "Member has been made an admin !", "info");
                                                                            /*adapter.removeItem(holder.getAdapterPosition(), payloads);
                                                                            adapter.notifyItemRangeChanged(holder.getAdapterPosition(), adapter.getItemCount());*/
                                                                        setIsAdmin(1);
                                                                        adapter.notifyDataSetChanged();
                                                                    } else {
                                                                        setSnackbar(getCoordinatorLayout(), "Unable to make user as admin in the club. Please try again", "alert");
                                                                    }
                                                                }
                                                            } else {
                                                                setSnackbar(getCoordinatorLayout(), "Unable to make user as admin in the club. Please try again", "alert");
                                                            }
                                                        }
                                                    }, new Response.ErrorListener() {
                                                        @Override
                                                        public void onErrorResponse(VolleyError error) {
                                                            childViewHolder.buttonDisapprove.setEnabled(true);
                                                            snackbar.dismiss();
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                            setSnackbar(getCoordinatorLayout(), "Unable to make user as admin in the club. Please try again", "alert");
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

                                                            params.put("club_member_id", String.valueOf(getClubMemberId()));
                                                            Log.d(TAG, "club_member_id " + String.valueOf(getClubMemberId()));
                                                            return params;
                                                        }
                                                    };

                                                    stringRequest.setRetryPolicy(new RetryPolicy() {
                                                        @Override
                                                        public int getCurrentTimeout() {
                                                            Log.d(TAG, "getCurrentTimeout called");
                                                            return VOLLEY_TIME_OUT_15_SECONDS;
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

                                                    MySingleton.getInstance(childViewHolder.buttonDisapprove.getContext()).addToRequestQueue(stringRequest);
                                                }
                                            }
                                        });
                                builder.show();
                            }
                        });
                    }
                }
            } else {
                holder.buttonApprove.setVisibility(View.GONE);
                holder.buttonDisapprove.setVisibility(View.GONE);
            }

            if (getClubMemberUserHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getClubMemberUserImageLink();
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
                        holder.itemView.getContext(), ColorProvider.ColorPrimary(getClubMemberUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getClubMemberUserAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.textViewUserAbb.setTextColor(ContextCompat.getColor(holder.textViewUserAbb.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getClubMemberUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorPrimary(getClubMemberUserSubAccountType())));
            }
        }


        holder.relativeLayoutImageMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("user_is_prime", 1);
                launchNewIntent.putExtra("user_id", "1");
                launchNewIntent.putExtra("user_name", getClubMemberUserName());
                launchNewIntent.putExtra("user_abb", getClubMemberUserAbb());
                launchNewIntent.putExtra("user_has_image", getClubMemberUserHasImage());
                launchNewIntent.putExtra("user_image_link", getClubMemberUserImageLink());
                launchNewIntent.putExtra("user_sub_account_type", getClubMemberUserSubAccountType());
                launchNewIntent.putExtra("user_is_online", getClubMemberUserIsOnline());
                launchNewIntent.putExtra("user_prime_id", getClubMemberUserPrimeId());
                launchNewIntent.putExtra("user_account_id", getClubMemberUserAccountId());
                view.getContext().startActivity(launchNewIntent);
            }
        });
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getClubMemberUserName() != null) {
            name = getClubMemberUserName();
            Log.v(TAG, "filter called! " + getClubMemberUserName().toLowerCase().trim().contains(constraint));
        }
        return (getClubMemberUserName() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout linearLayoutRootLayoutClubMembers;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewUserPic,
                relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewUserName, textViewAddedBy,
                textViewLastSeen;
        private View viewDivider;
        private LinearLayout linearLayoutButtons;
        private Button buttonApprove, buttonDisapprove;
        private ProgressBar progressBar;


        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.linearLayoutRootLayoutClubMembers = view.findViewById(R.id.root_layout_club_member);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewUserPic = view.findViewById(R.id.relative_layout_image_view_user_pic);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewAddedBy = view.findViewById(R.id.text_view_added_by);

            this.linearLayoutButtons = view.findViewById(R.id.linear_layout_buttons);
            this.buttonApprove = view.findViewById(R.id.button_approve);
            this.buttonDisapprove = view.findViewById(R.id.button_disapprove);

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
        return "ClubMembersSubItem[" + super.toString() + "]";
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