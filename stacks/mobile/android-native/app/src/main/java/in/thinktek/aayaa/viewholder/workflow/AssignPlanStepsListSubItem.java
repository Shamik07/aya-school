package in.thinktek.aayaa.viewholder.workflow;

import static in.thinktek.aayaa.tools.AppConstants.ASSIGN_COMPLETE_ASSIGN_STEP_ID;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGN_UNDO_COMPLETE_ASSIGN_STEP_ID;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PLAN_COMPLETE_STEP_PLAN;
import static in.thinktek.aayaa.tools.AppConstants.PLAN_UNDO_COMPLETE_STEP_PLAN;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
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
import androidx.cardview.widget.CardView;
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
import in.thinktek.aayaa.ui.activity.createEditView.work.CreateEditViewAssignStepActivity;
import in.thinktek.aayaa.ui.activity.createEditView.work.CreateEditViewPlanStepActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AssignPlanStepsListSubItem extends AssignPlanStepsListAbstractModelItem<AssignPlanStepsListSubItem.ChildViewHolder>
        implements ISectionable<AssignPlanStepsListSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = AssignPlanStepsListSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;
    private String id;
    private Snackbar snackbar;

    public AssignPlanStepsListSubItem(String id) {
        super(id);
        this.id = id;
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
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_assign_plan_steps_list;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AssignPlanStepsListSubItem) {
            AssignPlanStepsListSubItem inItem = (AssignPlanStepsListSubItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getStepTitle() != null && getStepTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewStepTitle, getStepTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.cardViewRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            final ChildViewHolder childViewHolder = holder;

            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);


            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);

            holder.textViewStepTitle.setText(getStepTitle());
            holder.textViewStepTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewStepTitle.setTextColor(ContextCompat.getColor(holder.textViewStepTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewUserName.setVisibility(View.VISIBLE);
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceSubHeading);
            if (getIsStepCompleted() > 0) {
                holder.textViewUserName.setVisibility(View.VISIBLE);
                holder.textViewUserName.setText("Completed by - " + getCompletedByUserName());
                holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                        ColorProvider.ColorPrimary(getCompletedByUserSubAccountType())));
            } else {
                if (getIsPlan() > 0) {
                    holder.textViewUserName.setVisibility(View.VISIBLE);
                    holder.textViewUserName.setText("Created by - " + getCreatedByUserName());
                    holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                            ColorProvider.ColorPrimary(getCompletedByUserSubAccountType())));
                } else {
                    holder.textViewUserName.setVisibility(View.GONE);
                }
            }

            holder.textViewDateCreated.setVisibility(View.VISIBLE);
            holder.textViewDateCreated.setText("Date created - " + getDateCreated() + ", or " + getDateCreatedTag());
            holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateCreated.setTextColor(ContextCompat.getColor(holder.textViewDateCreated.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getIsStepCompleted() > 0) {
                holder.textViewDateCompleted.setVisibility(View.VISIBLE);
                holder.textViewDateCompleted.setText("Date completed - " + getDateCompleted() + ", or " + getDateCompletedTag());
                holder.textViewDateCompleted.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDateCompleted.setTextColor(ContextCompat.getColor(holder.textViewDateCompleted.getContext(),
                        ColorProvider.ColorSecondaryText()));
            } else {
                holder.textViewDateCompleted.setVisibility(View.GONE);
            }

            holder.buttonComplete.setVisibility(View.VISIBLE);
            holder.buttonComplete.setTypeface(mTypefaceHeading);
            holder.buttonComplete.setTextColor(ContextCompat.getColor(holder.buttonComplete.getContext(),
                    R.color.ColorWhite));
            if (getIsStepCompleted() > 0) {
                holder.buttonComplete.setText("Undo complete");
                holder.buttonComplete.setBackgroundColor(ContextCompat.getColor(holder.buttonComplete.getContext(),
                        R.color.ColorWarning));
            } else {
                holder.buttonComplete.setText("Complete");
                holder.buttonComplete.setBackgroundColor(ContextCompat.getColor(holder.buttonComplete.getContext(),
                        R.color.MainColorPrimary));
            }


            holder.relativeLayoutOuterTextViewStepNumber.setVisibility(View.VISIBLE);
            holder.relativeLayoutInnerTextViewStepNumber.setVisibility(View.VISIBLE);
            holder.textViewStepNumber.setVisibility(View.VISIBLE);
            holder.textViewStepNumber.setText(getStepNumber());
            holder.textViewStepNumber.setTypeface(mTypefaceHeading);
            holder.relativeLayoutInnerTextViewStepNumber.setBackground(ContextCompat.getDrawable(
                    holder.relativeLayoutInnerTextViewStepNumber.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            holder.textViewStepNumber.setBackground(ContextCompat.getDrawable(
                    holder.textViewStepNumber.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));


            holder.buttonComplete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    childViewHolder.progressBar.setVisibility(View.VISIBLE);
                    childViewHolder.progressBar.animate();
                    childViewHolder.buttonComplete.setEnabled(false);
                    if (snackbar != null) {
                        snackbar.dismiss();
                    }

                    if (getIsPlan() > 0) {
                        if (getIsStepCompleted() > 0) {
                            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                    view.getContext());
                            builder.setTitle("Undo step complete");
                            builder.setMessage("'" + getStepTitle() + "' will be marked as uncompleted in this plan.\n" +
                                    "Do you want to do this ?");
                            builder.setNegativeButton("NO",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            childViewHolder.buttonComplete.setEnabled(true);
                                        }
                                    });
                            builder.setPositiveButton("YES",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            childViewHolder.buttonComplete.setEnabled(false);
                                            String url = URL_API + PLAN_UNDO_COMPLETE_STEP_PLAN;
                                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                            if (IS_COMPRESSED > 0) {
                                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response PLAN_UNDO_COMPLETE_STEP_PLAN " + response);

                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        childViewHolder.buttonComplete.setEnabled(true);
                                                        if (!response.isEmpty()) {
                                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                            error = responseObjectModel.isError();
                                                            errorMessage = responseObjectModel.getErrorMessage();
                                                            if (error) {
                                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                            } else {
                                                                result = responseObjectModel.getResponse();
                                                                if (result) {
                                                                    setSnackbar(getCoordinatorLayout(), "Step marked as uncompleted", "info");
                                                                    setIsStepCompleted(0);
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to mark step as uncompleted. Please try again", "alert");
                                                                }
                                                            }
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to mark step as uncompleted. Please try again", "alert");
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                            Log.d(TAG, "Response is empty error");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        childViewHolder.buttonComplete.setEnabled(true);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to mark step as uncompleted. Please try again", "alert");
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

                                                        params.put("plan_step_id", String.valueOf(getAssignPlanStepsId()));
                                                        Log.d(TAG, "plan_step_id " + String.valueOf(getAssignPlanStepsId()));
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

                                                MySingleton.getInstance(childViewHolder.buttonComplete.getContext()).addToRequestQueue(gZipRequest);
                                            } else {
                                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response PLAN_UNDO_COMPLETE_STEP_PLAN " + response);

                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        childViewHolder.buttonComplete.setEnabled(true);
                                                        if (!response.isEmpty()) {
                                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                            error = responseObjectModel.isError();
                                                            errorMessage = responseObjectModel.getErrorMessage();
                                                            if (error) {
                                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                            } else {
                                                                result = responseObjectModel.getResponse();
                                                                if (result) {
                                                                    setSnackbar(getCoordinatorLayout(), "Step marked as uncompleted", "info");
                                                                    setIsStepCompleted(0);
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to mark step as uncompleted. Please try again", "alert");
                                                                }
                                                            }
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to mark step as uncompleted. Please try again", "alert");
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                            Log.d(TAG, "Response is empty error");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        childViewHolder.buttonComplete.setEnabled(true);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to mark step as uncompleted. Please try again", "alert");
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

                                                        params.put("plan_step_id", String.valueOf(getAssignPlanStepsId()));
                                                        Log.d(TAG, "plan_step_id " + String.valueOf(getAssignPlanStepsId()));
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

                                                MySingleton.getInstance(childViewHolder.buttonComplete.getContext()).addToRequestQueue(stringRequest);
                                            }
                                        }
                                    });
                            builder.show();
                        } else {
                            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                    view.getContext());
                            builder.setTitle("Step completed");
                            builder.setMessage("'" + getStepTitle() + "' will be marked as completed in this plan.\n" +
                                    "Do you want to do this ?");
                            builder.setNegativeButton("NO",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            childViewHolder.buttonComplete.setEnabled(true);
                                        }
                                    });
                            builder.setPositiveButton("YES",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            childViewHolder.buttonComplete.setEnabled(false);
                                            String url = URL_API + PLAN_COMPLETE_STEP_PLAN;
                                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                            if (IS_COMPRESSED > 0) {
                                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response PLAN_COMPLETE_STEP_PLAN " + response);

                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        childViewHolder.buttonComplete.setEnabled(true);
                                                        if (!response.isEmpty()) {
                                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                            error = responseObjectModel.isError();
                                                            errorMessage = responseObjectModel.getErrorMessage();
                                                            if (error) {
                                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                            } else {
                                                                result = responseObjectModel.getResponse();
                                                                if (result) {
                                                                    setSnackbar(getCoordinatorLayout(), "Step marked as completed", "info");
                                                                    setIsStepCompleted(1);
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to mark step as completed. Please try again", "alert");
                                                                }
                                                            }
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to mark step as completed. Please try again", "alert");
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                            Log.d(TAG, "Response is empty error");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        childViewHolder.buttonComplete.setEnabled(true);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to mark step as completed. Please try again", "alert");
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

                                                        params.put("plan_step_id", String.valueOf(getAssignPlanStepsId()));
                                                        Log.d(TAG, "plan_step_id " + String.valueOf(getAssignPlanStepsId()));
                                                        params.put("plan_id", String.valueOf(getAssignPlanId()));
                                                        Log.d(TAG, "plan_id " + String.valueOf(getAssignPlanId()));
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

                                                MySingleton.getInstance(childViewHolder.buttonComplete.getContext()).addToRequestQueue(gZipRequest);
                                            } else {
                                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response PLAN_COMPLETE_STEP_PLAN " + response);

                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        childViewHolder.buttonComplete.setEnabled(true);
                                                        if (!response.isEmpty()) {
                                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                            error = responseObjectModel.isError();
                                                            errorMessage = responseObjectModel.getErrorMessage();
                                                            if (error) {
                                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                            } else {
                                                                result = responseObjectModel.getResponse();
                                                                if (result) {
                                                                    setSnackbar(getCoordinatorLayout(), "Step marked as completed", "info");
                                                                    setIsStepCompleted(1);
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to mark step as completed. Please try again", "alert");
                                                                }
                                                            }
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to mark step as completed. Please try again", "alert");
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                            Log.d(TAG, "Response is empty error");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        childViewHolder.buttonComplete.setEnabled(true);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to mark step as completed. Please try again", "alert");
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

                                                        params.put("plan_step_id", String.valueOf(getAssignPlanStepsId()));
                                                        Log.d(TAG, "plan_step_id " + String.valueOf(getAssignPlanStepsId()));
                                                        params.put("plan_id", String.valueOf(getAssignPlanId()));
                                                        Log.d(TAG, "plan_id " + String.valueOf(getAssignPlanId()));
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

                                                MySingleton.getInstance(childViewHolder.buttonComplete.getContext()).addToRequestQueue(stringRequest);
                                            }
                                        }
                                    });
                            builder.show();
                        }
                    } else {
                        if (getIsStepCompleted() > 0) {
                            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                    view.getContext());
                            builder.setTitle("Undo step complete");
                            builder.setMessage("'" + getStepTitle() + "' will be marked as uncompleted in this assign.\n" +
                                    "Do you want to do this ?");
                            builder.setNegativeButton("NO",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            childViewHolder.buttonComplete.setEnabled(true);
                                        }
                                    });
                            builder.setPositiveButton("YES",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            childViewHolder.buttonComplete.setEnabled(false);
                                            String url = URL_API + ASSIGN_UNDO_COMPLETE_ASSIGN_STEP_ID;
                                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                            if (IS_COMPRESSED > 0) {
                                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response ASSIGN_UNDO_COMPLETE_ASSIGN_STEP_ID " + response);

                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        childViewHolder.buttonComplete.setEnabled(true);
                                                        if (!response.isEmpty()) {
                                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                            error = responseObjectModel.isError();
                                                            errorMessage = responseObjectModel.getErrorMessage();
                                                            if (error) {
                                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                            } else {
                                                                result = responseObjectModel.getResponse();
                                                                if (result) {
                                                                    setSnackbar(getCoordinatorLayout(), "Step marked as uncompleted", "info");
                                                                    setIsStepCompleted(0);
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to mark step as uncompleted. Please try again", "alert");
                                                                }
                                                            }
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to mark step as uncompleted. Please try again", "alert");
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                            Log.d(TAG, "Response is empty error");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        childViewHolder.buttonComplete.setEnabled(true);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to mark step as uncompleted. Please try again", "alert");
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

                                                        params.put("assign_task_id", String.valueOf(getAssignPlanId()));
                                                        Log.d(TAG, "assign_task_id " + String.valueOf(getAssignPlanId()));
                                                        params.put("assign_step_id", String.valueOf(getAssignPlanStepsId()));
                                                        Log.d(TAG, "assign_step_id " + String.valueOf(getAssignPlanStepsId()));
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

                                                MySingleton.getInstance(childViewHolder.buttonComplete.getContext()).addToRequestQueue(gZipRequest);
                                            } else {
                                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response ASSIGN_UNDO_COMPLETE_ASSIGN_STEP_ID " + response);

                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        childViewHolder.buttonComplete.setEnabled(true);
                                                        if (!response.isEmpty()) {
                                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                            error = responseObjectModel.isError();
                                                            errorMessage = responseObjectModel.getErrorMessage();
                                                            if (error) {
                                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                            } else {
                                                                result = responseObjectModel.getResponse();
                                                                if (result) {
                                                                    setSnackbar(getCoordinatorLayout(), "Step marked as uncompleted", "info");
                                                                    setIsStepCompleted(0);
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to mark step as uncompleted. Please try again", "alert");
                                                                }
                                                            }
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to mark step as uncompleted. Please try again", "alert");
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                            Log.d(TAG, "Response is empty error");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        childViewHolder.buttonComplete.setEnabled(true);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to mark step as uncompleted. Please try again", "alert");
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

                                                        params.put("assign_task_id", String.valueOf(getAssignPlanId()));
                                                        Log.d(TAG, "assign_task_id " + String.valueOf(getAssignPlanId()));
                                                        params.put("assign_step_id", String.valueOf(getAssignPlanStepsId()));
                                                        Log.d(TAG, "assign_step_id " + String.valueOf(getAssignPlanStepsId()));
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

                                                MySingleton.getInstance(childViewHolder.buttonComplete.getContext()).addToRequestQueue(stringRequest);
                                            }
                                        }
                                    });
                            builder.show();
                        } else {
                            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                    view.getContext());
                            builder.setTitle("Step completed");
                            builder.setMessage("'" + getStepTitle() + "' will be marked as completed in this assign task.\n" +
                                    "Do you want to do this ?");
                            builder.setNegativeButton("NO",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            childViewHolder.buttonComplete.setEnabled(true);
                                        }
                                    });
                            builder.setPositiveButton("YES",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int which) {
                                            dialog.dismiss();
                                            childViewHolder.buttonComplete.setEnabled(false);
                                            String url = URL_API + ASSIGN_COMPLETE_ASSIGN_STEP_ID;
                                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                            if (IS_COMPRESSED > 0) {
                                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response ASSIGN_COMPLETE_ASSIGN_STEP_ID " + response);

                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        childViewHolder.buttonComplete.setEnabled(true);
                                                        if (!response.isEmpty()) {
                                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                            error = responseObjectModel.isError();
                                                            errorMessage = responseObjectModel.getErrorMessage();
                                                            if (error) {
                                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                            } else {
                                                                result = responseObjectModel.getResponse();
                                                                if (result) {
                                                                    setSnackbar(getCoordinatorLayout(), "Step marked as completed", "info");
                                                                    setIsStepCompleted(1);
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to mark step as completed. Please try again", "alert");
                                                                }
                                                            }
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to mark step as completed. Please try again", "alert");
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                            Log.d(TAG, "Response is empty error");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        childViewHolder.buttonComplete.setEnabled(true);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to mark step as completed. Please try again", "alert");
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

                                                        params.put("assign_task_id", String.valueOf(getAssignPlanId()));
                                                        Log.d(TAG, "assign_task_id " + String.valueOf(getAssignPlanId()));
                                                        params.put("assign_step_id", String.valueOf(getAssignPlanStepsId()));
                                                        Log.d(TAG, "assign_step_id " + String.valueOf(getAssignPlanStepsId()));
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

                                                MySingleton.getInstance(childViewHolder.buttonComplete.getContext()).addToRequestQueue(gZipRequest);
                                            } else {
                                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                    @Override
                                                    public void onResponse(String response) {
                                                        Log.d(TAG, "Response ASSIGN_COMPLETE_ASSIGN_STEP_ID " + response);

                                                        GsonBuilder builder = new GsonBuilder();
                                                        Gson mGson = builder.create();
                                                        boolean error, result;
                                                        String errorMessage;
                                                        childViewHolder.buttonComplete.setEnabled(true);
                                                        if (!response.isEmpty()) {
                                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                            error = responseObjectModel.isError();
                                                            errorMessage = responseObjectModel.getErrorMessage();
                                                            if (error) {
                                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                            } else {
                                                                result = responseObjectModel.getResponse();
                                                                if (result) {
                                                                    setSnackbar(getCoordinatorLayout(), "Step marked as completed", "info");
                                                                    setIsStepCompleted(1);
                                                                    adapter.notifyDataSetChanged();
                                                                } else {
                                                                    setSnackbar(getCoordinatorLayout(), "Unable to mark step as completed. Please try again", "alert");
                                                                }
                                                            }
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to mark step as completed. Please try again", "alert");
                                                            childViewHolder.progressBar.setVisibility(View.GONE);
                                                            Log.d(TAG, "Response is empty error");
                                                        }
                                                    }
                                                }, new Response.ErrorListener() {
                                                    @Override
                                                    public void onErrorResponse(VolleyError error) {
                                                        childViewHolder.buttonComplete.setEnabled(true);
                                                        setSnackbar(getCoordinatorLayout(), "Unable to mark step as completed. Please try again", "alert");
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

                                                        params.put("assign_task_id", String.valueOf(getAssignPlanId()));
                                                        Log.d(TAG, "assign_task_id " + String.valueOf(getAssignPlanId()));
                                                        params.put("assign_step_id", String.valueOf(getAssignPlanStepsId()));
                                                        Log.d(TAG, "assign_step_id " + String.valueOf(getAssignPlanStepsId()));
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

                                                MySingleton.getInstance(childViewHolder.buttonComplete.getContext()).addToRequestQueue(stringRequest);
                                            }
                                        }
                                    });
                            builder.show();
                        }
                    }
                }
            });

            if (getIsPlan() > 0) {
                holder.relativeLayoutLevel3ImageMain.setVisibility(View.VISIBLE);
                if (getIsStepCompleted() > 0) {
                    if (getCompletedByUserHasImage() > 0) {
                        holder.circleImageViewLevel3Pic.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLevel3Pic.setVisibility(View.VISIBLE);

                        holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.GONE);
                        holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.GONE);
                        holder.textViewLevel3Abb.setVisibility(View.GONE);

                        String imageLink = getCompletedByUserImageLink();

                        if (imageLink != null) {

                            if (imageLink.endsWith("gif")) {
                                Glide.with(holder.itemView.getContext())
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewLevel3Pic);
                            } else {
                                Glide.with(holder.itemView.getContext())
                                        .asBitmap()
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewLevel3Pic);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(holder.circleImageViewLevel3Pic.getContext()).clear(
                                    holder.circleImageViewLevel3Pic.getRootView());
                            // remove the placeholder (optional); read comments below
                            holder.circleImageViewLevel3Pic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                        }

                        holder.circleImageViewLevel3Pic.setBorderColor(ContextCompat.getColor(
                                holder.itemView.getContext(), ColorProvider.ColorPrimary(getCompletedByUserSubAccountType())));
                        holder.circleImageViewLevel3Pic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                    } else {
                        holder.circleImageViewLevel3Pic.setVisibility(View.GONE);
                        holder.relativeLayoutLevel3Pic.setVisibility(View.GONE);

                        holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.VISIBLE);
                        holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.VISIBLE);
                        holder.textViewLevel3Abb.setVisibility(View.VISIBLE);

                        holder.textViewLevel3Abb.setText(getCompletedByUserAbb());
                        holder.textViewLevel3Abb.setTypeface(mTypefaceHeading);
                        holder.relativeLayoutInnerTextViewLevel3Abb.setBackground(ContextCompat.getDrawable(
                                holder.relativeLayoutInnerTextViewLevel3Abb.getContext(), CircleProvider.ColorDark(getCompletedByUserSubAccountType())));
                        holder.textViewLevel3Abb.setBackground(ContextCompat.getDrawable(
                                holder.textViewLevel3Abb.getContext(), CircleProvider.ColorDark(getCompletedByUserSubAccountType())));
                    }
                } else {
                    if (getCreatedByUserHasImage() > 0) {
                        holder.circleImageViewLevel3Pic.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLevel3Pic.setVisibility(View.VISIBLE);

                        holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.GONE);
                        holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.GONE);
                        holder.textViewLevel3Abb.setVisibility(View.GONE);

                        String imageLink = getCreatedByUserImageLink();

                        Log.d("JSON", "imageLink Pre " + imageLink);
                        if (imageLink == null) {
                            imageLink = "http:\\/\\/scontent-a-fra.cdninstagram.com\\/hphotos-xpf1\\/t51.2885-15\\/s306x306\\/e15\\/10665483_429615813855717_1490926670_n.jpg";
                        }

                        imageLink = getCreatedByUserImageLink();
                        Log.d("JSON", "imageLink Post " + imageLink);

                        if (imageLink != null) {

                            if (imageLink.endsWith("gif")) {
                                Glide.with(holder.itemView.getContext())
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewLevel3Pic);
                            } else {
                                Glide.with(holder.itemView.getContext())
                                        .asBitmap()
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewLevel3Pic);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(holder.circleImageViewLevel3Pic.getContext()).clear(
                                    holder.circleImageViewLevel3Pic.getRootView());
                            // remove the placeholder (optional); read comments below
                            holder.circleImageViewLevel3Pic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                        }

                        holder.circleImageViewLevel3Pic.setBorderColor(ContextCompat.getColor(
                                holder.itemView.getContext(), ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));
                        holder.circleImageViewLevel3Pic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                    } else {
                        holder.circleImageViewLevel3Pic.setVisibility(View.GONE);
                        holder.relativeLayoutLevel3Pic.setVisibility(View.GONE);

                        holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.VISIBLE);
                        holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.VISIBLE);
                        holder.textViewLevel3Abb.setVisibility(View.VISIBLE);

                        holder.textViewLevel3Abb.setText(getCreatedByUserAbb());
                        holder.textViewLevel3Abb.setTypeface(mTypefaceHeading);
                        holder.relativeLayoutInnerTextViewLevel3Abb.setBackground(ContextCompat.getDrawable(
                                holder.relativeLayoutInnerTextViewLevel3Abb.getContext(), CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                        holder.textViewLevel3Abb.setBackground(ContextCompat.getDrawable(
                                holder.textViewLevel3Abb.getContext(), CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                    }
                }
            } else {
                if (getIsStepCompleted() > 0) {
                    holder.relativeLayoutLevel3ImageMain.setVisibility(View.VISIBLE);
                    if (getCompletedByUserHasImage() > 0) {
                        holder.circleImageViewLevel3Pic.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLevel3Pic.setVisibility(View.VISIBLE);

                        holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.GONE);
                        holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.GONE);
                        holder.textViewLevel3Abb.setVisibility(View.GONE);

                        String imageLink = getCompletedByUserImageLink();

                        if (imageLink != null) {
                            if (imageLink.endsWith("gif")) {
                                Glide.with(holder.itemView.getContext())
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewLevel3Pic);
                            } else {
                                Glide.with(holder.itemView.getContext())
                                        .asBitmap()
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewLevel3Pic);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(holder.circleImageViewLevel3Pic.getContext()).clear(
                                    holder.circleImageViewLevel3Pic.getRootView());
                            // remove the placeholder (optional); read comments below
                            holder.circleImageViewLevel3Pic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                        }

                        holder.circleImageViewLevel3Pic.setBorderColor(ContextCompat.getColor(
                                holder.itemView.getContext(), ColorProvider.ColorPrimary(getCompletedByUserSubAccountType())));
                        holder.circleImageViewLevel3Pic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                    } else {
                        holder.circleImageViewLevel3Pic.setVisibility(View.GONE);
                        holder.relativeLayoutLevel3Pic.setVisibility(View.GONE);

                        holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.VISIBLE);
                        holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.VISIBLE);
                        holder.textViewLevel3Abb.setVisibility(View.VISIBLE);

                        holder.textViewLevel3Abb.setText(getCompletedByUserAbb());
                        holder.textViewLevel3Abb.setTypeface(mTypefaceHeading);
                        holder.relativeLayoutInnerTextViewLevel3Abb.setBackground(ContextCompat.getDrawable(
                                holder.relativeLayoutInnerTextViewLevel3Abb.getContext(), CircleProvider.ColorDark(getCompletedByUserSubAccountType())));
                        holder.textViewLevel3Abb.setBackground(ContextCompat.getDrawable(
                                holder.textViewLevel3Abb.getContext(), CircleProvider.ColorDark(getCompletedByUserSubAccountType())));
                    }
                } else {
                    holder.relativeLayoutLevel3ImageMain.setVisibility(View.GONE);

                    holder.circleImageViewLevel3Pic.setVisibility(View.GONE);
                    holder.relativeLayoutLevel3Pic.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.GONE);
                    holder.textViewLevel3Abb.setVisibility(View.GONE);
                }
            }
        }


        holder.linearLayoutDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (getIsPlan() > 0) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewPlanStepActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("plan_step_id", getAssignPlanStepsId());
                    launchNewIntent.putExtra("plan_id", getAssignPlanId());
                    launchNewIntent.putExtra("step_title", getStepTitle());
                    launchNewIntent.putExtra("step_number", getStepNumber());
                    launchNewIntent.putExtra("is_creator", getIsCreator());
                    launchNewIntent.putExtra("is_completed", getIsStepCompleted());

                    launchNewIntent.putExtra("created_by_user_name", getCreatedByUserName());
                    launchNewIntent.putExtra("created_by_user_abb", getCreatedByUserAbb());
                    launchNewIntent.putExtra("created_by_user_has_image", getCreatedByUserHasImage());
                    launchNewIntent.putExtra("created_by_user_image_link", getCreatedByUserImageLink());
                    launchNewIntent.putExtra("created_by_user_sub_account_type", getCreatedByUserSubAccountType());
                    launchNewIntent.putExtra("created_by_date_created", getDateCreated());
                    launchNewIntent.putExtra("created_by_date_modified", getDateCreatedTag());
                    launchNewIntent.putExtra("created_by_user_prime_id", getCreatedByUserPrimeId());
                    launchNewIntent.putExtra("created_by_user_account_id", getCreatedByUserAccountId());

                    launchNewIntent.putExtra("completed_by_user_name", getCompletedByUserName());
                    launchNewIntent.putExtra("completed_by_user_abb", getCompletedByUserAbb());
                    launchNewIntent.putExtra("completed_by_user_has_image", getCompletedByUserHasImage());
                    launchNewIntent.putExtra("completed_by_user_image_link", getCompletedByUserImageLink());
                    launchNewIntent.putExtra("completed_by_user_sub_account_type", getCompletedByUserSubAccountType());
                    launchNewIntent.putExtra("completed_by_date_completed", getDateCompleted());
                    launchNewIntent.putExtra("completed_by_date_created_tag", getDateCompletedTag());
                    launchNewIntent.putExtra("completed_by_user_prime_id", getCompletedByUserPrimeId());
                    launchNewIntent.putExtra("completed_by_user_account_id", getCompletedByUserAccountId());
                    view.getContext().startActivity(launchNewIntent);
                } else {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewAssignStepActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("assign_step_id", getAssignPlanStepsId());
                    launchNewIntent.putExtra("assign_task_id", getAssignPlanId());
                    launchNewIntent.putExtra("step_title", getStepTitle());
                    launchNewIntent.putExtra("step_number", getStepNumber());
                    launchNewIntent.putExtra("is_creator", getIsCreator());
                    launchNewIntent.putExtra("is_completed", getIsStepCompleted());

                    launchNewIntent.putExtra("created_by_user_name", getCreatedByUserName());
                    launchNewIntent.putExtra("created_by_user_abb", getCreatedByUserAbb());
                    launchNewIntent.putExtra("created_by_user_has_image", getCreatedByUserHasImage());
                    launchNewIntent.putExtra("created_by_user_image_link", getCreatedByUserImageLink());
                    launchNewIntent.putExtra("created_by_user_sub_account_type", getCreatedByUserSubAccountType());
                    launchNewIntent.putExtra("created_by_date_created", getDateCreated());
                    launchNewIntent.putExtra("created_by_date_modified", getDateCreatedTag());
                    launchNewIntent.putExtra("created_by_user_prime_id", getCreatedByUserPrimeId());
                    launchNewIntent.putExtra("created_by_user_account_id", getCreatedByUserAccountId());

                    launchNewIntent.putExtra("completed_by_user_name", getCompletedByUserName());
                    launchNewIntent.putExtra("completed_by_user_abb", getCompletedByUserAbb());
                    launchNewIntent.putExtra("completed_by_user_has_image", getCompletedByUserHasImage());
                    launchNewIntent.putExtra("completed_by_user_image_link", getCompletedByUserImageLink());
                    launchNewIntent.putExtra("completed_by_user_sub_account_type", getCompletedByUserSubAccountType());
                    launchNewIntent.putExtra("completed_by_date_completed", getDateCompleted());
                    launchNewIntent.putExtra("completed_by_date_created_tag", getDateCompletedTag());
                    launchNewIntent.putExtra("completed_by_user_prime_id", getCompletedByUserPrimeId());
                    launchNewIntent.putExtra("completed_by_user_account_id", getCompletedByUserAccountId());
                    view.getContext().startActivity(launchNewIntent);
                }
            }
        });

        setAdapterPosition(holder.getAdapterPosition());

        if (getIsStepCompleted() > 0) {
            holder.relativeLayoutImageMain.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("user_name", getCompletedByUserName());
                    launchNewIntent.putExtra("user_abb", getCompletedByUserAbb());
                    launchNewIntent.putExtra("user_has_image", getCompletedByUserHasImage());
                    launchNewIntent.putExtra("user_image_link", getCompletedByUserImageLink());
                    launchNewIntent.putExtra("user_sub_account_type", getCompletedByUserSubAccountType());
                    launchNewIntent.putExtra("user_is_online", 0);
                    launchNewIntent.putExtra("user_prime_id", getCompletedByUserPrimeId());
                    launchNewIntent.putExtra("user_account_id", getCompletedByUserAccountId());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        } else {
            if (getIsPlan() > 0) {
                holder.relativeLayoutImageMain.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("user_name", getCreatedByUserName());
                        launchNewIntent.putExtra("user_abb", getCreatedByUserAbb());
                        launchNewIntent.putExtra("user_has_image", getCreatedByUserHasImage());
                        launchNewIntent.putExtra("user_image_link", getCreatedByUserImageLink());
                        launchNewIntent.putExtra("user_sub_account_type", getCreatedByUserSubAccountType());
                        launchNewIntent.putExtra("user_is_online", 0);
                        launchNewIntent.putExtra("user_prime_id", getCreatedByUserPrimeId());
                        launchNewIntent.putExtra("user_account_id", getCreatedByUserAccountId());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";
        if (getStepTitle() != null) {
            name = getStepTitle();
            Log.v(TAG, "filter called! " + getStepTitle().toLowerCase().trim().contains(constraint));
        }
        return (getStepTitle() != null && name.toLowerCase().trim().contains(constraint));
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

        private LinearLayout linearLayoutDetails;
        private CardView cardViewRootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutOuterTextViewStepNumber,
                relativeLayoutInnerTextViewStepNumber, relativeLayoutLevel3ImageMain, relativeLayoutLevel3Pic,
                relativeLayoutOuterTextViewLevel3Abb, relativeLayoutInnerTextViewLevel3Abb;
        private TextView textViewStepNumber, textViewStepTitle, textViewUserName,
                textViewDateCreated, textViewDateCompleted, textViewLevel3Abb;

        private CircleImageView circleImageViewLevel3Pic;

        private ProgressBar progressBar;

        private Button buttonComplete;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);
            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutOuterTextViewStepNumber = view.findViewById(R.id.relative_layout_outer_text_view_step_number);
            this.relativeLayoutInnerTextViewStepNumber = view.findViewById(R.id.relative_layout_inner_text_view_step_number);
            this.textViewStepNumber = view.findViewById(R.id.text_view_step_number);

            this.relativeLayoutLevel3ImageMain = view.findViewById(R.id.relative_layout_level_1_3_main);
            this.relativeLayoutLevel3Pic = view.findViewById(R.id.relative_layout_image_view_level_3_pic);
            this.circleImageViewLevel3Pic = view.findViewById(R.id.circle_image_view_level_3_pic);

            this.relativeLayoutOuterTextViewLevel3Abb = view.findViewById(R.id.relative_layout_outer_text_view_level_3_abb);
            this.relativeLayoutInnerTextViewLevel3Abb = view.findViewById(R.id.relative_layout_inner_text_view_level_3_abb);
            this.textViewLevel3Abb = view.findViewById(R.id.text_view_level_3_abb);

            this.linearLayoutDetails = view.findViewById(R.id.linear_layout_details);
            this.textViewStepTitle = view.findViewById(R.id.text_view_step_title);
            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewDateCreated = view.findViewById(R.id.text_view_date_created);
            this.textViewDateCompleted = view.findViewById(R.id.text_view_date_completed);

            this.buttonComplete = view.findViewById(R.id.button_complete);

            this.progressBar = view.findViewById(R.id.progress_bar);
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