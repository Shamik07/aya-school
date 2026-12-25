package in.thinktek.aayaa.viewholder.workflow;

import static in.thinktek.aayaa.tools.AppConstants.ASSIGN_REMOVE_SUBORDINATE_OF_ASSIGN;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PLAN_REMOVE_FROM_PLAN;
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

public class AssignPlanPeopleListSimpleItem extends AssignPlanPeopleListAbstractModelItem<AssignPlanPeopleListSimpleItem.ParentViewHolder>
        implements IFlexible<AssignPlanPeopleListSimpleItem.ParentViewHolder>, IFilterable<String> {
    public static final String TAG = AssignPlanPeopleListSimpleItem.class.getSimpleName();

    private Snackbar snackbar;
    private String id;

    public AssignPlanPeopleListSimpleItem(String id) {
        super(id);
        this.id = id;
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_assign_plan_people_list;
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AssignPlanPeopleListSimpleItem) {
            AssignPlanPeopleListSimpleItem inItem = (AssignPlanPeopleListSimpleItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    @SuppressWarnings({"unchecked", "deprecation"})
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, final List<Object> payloads) {
        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            final ParentViewHolder parentViewHolder = holder;

            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);

            holder.textViewUserName.setText(getAssignPlanUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorUserPrimaryText(getAssignPlanUserSubAccountType())));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            if (getIsUserOnline() > 0) {
                holder.textViewLastSeen.setText("Online");
            } else {
                holder.textViewLastSeen.setText(getLastSeen());
            }
            holder.textViewLastSeen.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLastSeen.setTextColor(ContextCompat.getColor(holder.textViewLastSeen.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewJobTitle.setText("Job title - " + getJobTitle());
            holder.textViewJobTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewJobTitle.setTextColor(ContextCompat.getColor(holder.textViewJobTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getEmployeeIsPresentTodayText().equalsIgnoreCase("present")) {
                holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                        R.drawable.bg_bubble_attendance_present));
            } else if (getEmployeeIsPresentTodayText().equalsIgnoreCase("absent")) {
                holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                        R.drawable.bg_bubble_attendance_absent));
            } else if (getEmployeeIsPresentTodayText().equalsIgnoreCase("late")) {
                holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                        R.drawable.bg_bubble_attendance_late));
            } else {
                holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                        CircleProvider.BubbleChat(getAssignPlanUserSubAccountType())));
            }

            holder.textViewAttendance.setText(getEmployeeIsPresentTodayText());
            holder.textViewAttendance.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewAttendance.setTextColor(ContextCompat.getColor(holder.textViewAttendance.getContext(),
                    R.color.ColorWhite));
            holder.textViewAttendance.setVisibility(View.VISIBLE);

            if (getIsCreator() > 0) {
                holder.textViewIsCreator.setText("Creator");
                holder.textViewIsCreator.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewIsCreator.setTextColor(ContextCompat.getColor(holder.textViewIsCreator.getContext(),
                        R.color.ColorWhite));
                holder.textViewIsCreator.setVisibility(View.VISIBLE);
                holder.textViewIsCreator.setBackground(ContextCompat.getDrawable(holder.textViewIsCreator.getContext(),
                        R.drawable.bg_bubble_attendance_late));
            } else {
                holder.textViewIsCreator.setVisibility(View.GONE);
            }

            if (getIsUserOnline() > 0) {
                holder.imageViewUserOnline.setImageDrawable(ContextCompat.getDrawable(
                        holder.imageViewUserOnline.getContext(),
                        R.drawable.circle_user_available));
            } else {
                holder.imageViewUserOnline.setImageDrawable(ContextCompat.getDrawable(
                        holder.imageViewUserOnline.getContext(),
                        R.drawable.circle_user_not_available));
            }

            if (getAssignPlanUserHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getAssignPlanUserImageLink();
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
                        ColorProvider.ColorPrimary(getAssignPlanUserSubAccountType())));

                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getAssignPlanUserAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getAssignPlanUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getAssignPlanUserSubAccountType())));
            }

            if (getCurrentUserIsCreator() > 0) {
                holder.buttonRemove.setVisibility(View.VISIBLE);
            } else {
                holder.buttonRemove.setVisibility(View.GONE);
            }
            holder.buttonRemove.setTypeface(mTypefaceHeading);
            holder.buttonRemove.setTextColor(ContextCompat.getColor(holder.buttonRemove.getContext(), R.color.ColorWhite));
            holder.buttonRemove.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    parentViewHolder.progressBar.setVisibility(View.VISIBLE);
                    parentViewHolder.progressBar.animate();
                    parentViewHolder.buttonRemove.setEnabled(false);
                    if (snackbar != null) {
                        snackbar.dismiss();
                    }
                    android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                            view.getContext());
                    builder.setTitle("Remove user");
                    if (getIsPlan() > 0) {
                        builder.setMessage(getAssignPlanUserName() + " will be removed from this plan.\n" +
                                "Do you want to do this ?");
                    } else {
                        builder.setMessage(getAssignPlanUserName() + " will be removed from this task.\n" +
                                "Do you want to do this ?");
                    }

                    builder.setNegativeButton("NO",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.dismiss();
                                    parentViewHolder.buttonRemove.setEnabled(true);
                                }
                            });
                    builder.setPositiveButton("YES",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.dismiss();
                                    parentViewHolder.buttonRemove.setEnabled(false);
                                    setSnackbar(getCoordinatorLayout(), "Removing user. Please wait !", "info");
                                    String url = "";
                                    if (getIsPlan() > 0) {
                                        url = URL_API + PLAN_REMOVE_FROM_PLAN;
                                    } else {
                                        url = URL_API + ASSIGN_REMOVE_SUBORDINATE_OF_ASSIGN;
                                    }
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
                                                parentViewHolder.buttonRemove.setEnabled(true);
                                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                                if (snackbar != null) {
                                                    snackbar.dismiss();
                                                }
                                                if (!response.isEmpty()) {
                                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                    error = responseObjectModel.isError();
                                                    errorMessage = responseObjectModel.getErrorMessage();
                                                    if (error) {
                                                        setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                    } else {
                                                        result = responseObjectModel.getResponse();
                                                        if (result) {
                                                            setSnackbar(getCoordinatorLayout(), "User removed", "info");
                                                            adapter.removeItem(parentViewHolder.getAdapterPosition(),
                                                                    payloads);
                                                            adapter.notifyItemRangeChanged(parentViewHolder.getAdapterPosition(),
                                                                    adapter.getItemCount());
                                                            adapter.notifyDataSetChanged();
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to remove user. Please try again",
                                                                    "alert");
                                                        }
                                                    }
                                                } else {
                                                    setSnackbar(getCoordinatorLayout(), "Unable to remove user. Please try again",
                                                            "alert");
                                                }
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                parentViewHolder.buttonRemove.setEnabled(true);
                                                if (snackbar != null) {
                                                    snackbar.dismiss();
                                                }
                                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                                setSnackbar(getCoordinatorLayout(), "Unable to remove user. Please try again", "alert");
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

                                                if (getIsPlan() > 0) {
                                                    params.put("plan_people_id", String.valueOf(getAssignPlanPeopleId()));
                                                    Log.d(TAG, "plan_people_id " + String.valueOf(getAssignPlanPeopleId()));
                                                } else {
                                                    params.put("assign_task_people_id", String.valueOf(getAssignPlanPeopleId()));
                                                    Log.d(TAG, "assign_task_people_id " + String.valueOf(getAssignPlanPeopleId()));
                                                }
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

                                        MySingleton.getInstance(parentViewHolder.buttonRemove.getContext()).addToRequestQueue(gZipRequest);
                                    } else {
                                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                Log.d(TAG, "Response CHAT_REMOVE_CHAT_USER " + response);
                                                GsonBuilder builder = new GsonBuilder();
                                                Gson mGson = builder.create();
                                                boolean error, result;
                                                String errorMessage;
                                                parentViewHolder.buttonRemove.setEnabled(true);
                                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                                if (snackbar != null) {
                                                    snackbar.dismiss();
                                                }
                                                if (!response.isEmpty()) {
                                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                    error = responseObjectModel.isError();
                                                    errorMessage = responseObjectModel.getErrorMessage();
                                                    if (error) {
                                                        setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                    } else {
                                                        result = responseObjectModel.getResponse();
                                                        if (result) {
                                                            setSnackbar(getCoordinatorLayout(), "User removed", "info");
                                                            adapter.removeItem(parentViewHolder.getAdapterPosition(), payloads);
                                                            adapter.notifyItemRangeChanged(parentViewHolder.getAdapterPosition(), adapter.getItemCount());
                                                            adapter.notifyDataSetChanged();
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to remove user. Please try again",
                                                                    "alert");
                                                        }
                                                    }
                                                } else {
                                                    setSnackbar(getCoordinatorLayout(), "Unable to remove user. Please try again",
                                                            "alert");
                                                }
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                parentViewHolder.buttonRemove.setEnabled(true);
                                                if (snackbar != null) {
                                                    snackbar.dismiss();
                                                }
                                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                                setSnackbar(getCoordinatorLayout(), "Unable to remove user. Please try again", "alert");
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

                                                if (getIsPlan() > 0) {
                                                    params.put("plan_people_id", String.valueOf(getAssignPlanPeopleId()));
                                                    Log.d(TAG, "plan_people_id " + String.valueOf(getAssignPlanPeopleId()));
                                                } else {
                                                    params.put("assign_task_people_id", String.valueOf(getAssignPlanPeopleId()));
                                                    Log.d(TAG, "assign_task_people_id " + String.valueOf(getAssignPlanPeopleId()));
                                                }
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

                                        MySingleton.getInstance(parentViewHolder.buttonRemove.getContext()).addToRequestQueue(stringRequest);
                                    }
                                }
                            });
                    builder.show();
                }
            });
        }

        holder.relativeLayoutImageMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("user_name", getAssignPlanUserName());
                launchNewIntent.putExtra("user_abb", getAssignPlanUserAbb());
                launchNewIntent.putExtra("user_has_image", getAssignPlanUserHasImage());
                launchNewIntent.putExtra("user_image_link", getAssignPlanUserImageLink());
                launchNewIntent.putExtra("user_sub_account_type", getAssignPlanUserSubAccountType());
                launchNewIntent.putExtra("user_is_online", getIsUserOnline());
                launchNewIntent.putExtra("user_prime_id", getAssignPlanUserPrimeId());
                launchNewIntent.putExtra("user_account_id", getAssignPlanUserAccountId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getAssignPlanUserName() != null && getAssignPlanUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getAssignPlanUserName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getAssignPlanUserName() != null) {
            name = getAssignPlanUserName();
            Log.v(TAG, "filter called! " + getAssignPlanUserName().toLowerCase().trim().contains(constraint));
        }
        return (getAssignPlanUserName() != null && name.toLowerCase().trim().contains(constraint));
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
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewUserPic, relativeLayoutOuterTextViewUserAbb,
                relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewUserName, textViewLastSeen,
                textViewJobTitle, textViewIsCreator, textViewAttendance;

        private ProgressBar progressBar;
        private View viewDivider;

        private ImageView imageViewUserOnline;
        private Button buttonRemove;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewUserPic = view.findViewById(R.id.relative_layout_image_view_user_pic);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutOuterTextViewUserAbb = view.findViewById(R.id.relative_layout_outer_text_view_user_abb);
            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.imageViewUserOnline = view.findViewById(R.id.image_view_user_online);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewJobTitle = view.findViewById(R.id.text_view_job_title);
            this.textViewIsCreator = view.findViewById(R.id.text_view_is_creator);
            this.textViewAttendance = view.findViewById(R.id.text_view_attendance);

            this.textViewLastSeen = view.findViewById(R.id.text_view_last_seen);
            this.buttonRemove = view.findViewById(R.id.button_remove);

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
        return "AssignPlanStepsListSimpleItem[" + super.toString() + "]";
    }

}