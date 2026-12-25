package in.thinktek.aayaa.viewholder.attendance.list;

import static in.thinktek.aayaa.tools.AppConstants.ATTENDANCE_TAKE_EMPLOYEE_DAILY_ATTENDANCE;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.View;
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

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceDailyEmployeeListSimpleItem extends AttendanceDailyEmployeeListAbstractModelItem<AttendanceDailyEmployeeListSimpleItem.ParentViewHolder>
        implements IFlexible<AttendanceDailyEmployeeListSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = AttendanceDailyEmployeeListSimpleItem.class.getSimpleName();
    private Snackbar snackbar;

    public AttendanceDailyEmployeeListSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_attendance_daily_employee_list;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, List<Object> payloads) {
        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            final ParentViewHolder parentViewHolder = holder;

            holder.textViewTakeAttendanceEmployeeUserName.setText(getEmployeeUserName());
            holder.textViewTakeAttendanceEmployeeUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTakeAttendanceEmployeeUserName.setTextColor(ContextCompat.getColor(
                    holder.textViewTakeAttendanceEmployeeUserName.getContext(),
                    ColorProvider.ColorPrimary(getEmployeeUserSubAccountType())));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            if (getUserIsOnline() > 0) {
                holder.imageViewUserOnline.setImageDrawable((ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.circle_user_available)));
            } else {
                holder.imageViewUserOnline.setImageDrawable((ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.circle_user_not_available)));
            }

            holder.textViewTakeAttendanceEmployeeJobTitle.setText("Job title - " + getEmployeeJobTitle());
            holder.textViewTakeAttendanceEmployeeJobTitle.setTypeface(mTypefaceSubHeading);
            holder.textViewTakeAttendanceEmployeeJobTitle.setVisibility(View.VISIBLE);
            holder.textViewTakeAttendanceEmployeeJobTitle.setTextColor(ContextCompat.getColor(
                    holder.textViewTakeAttendanceEmployeeJobTitle.getContext(), ColorProvider.ColorSecondaryText()));

            String isExpected = "Yes";
            if (getEmployeeIsExpected() > 0) {
                isExpected = "Yes";
            } else {
                isExpected = "No";
            }


            if (getIsExpired() > 0) {
                if (getIsPending() > 0) {
                    holder.textViewAttendance.setVisibility(View.VISIBLE);
                    holder.textViewAttendance.setText("Pending");
                    holder.textViewAttendance.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewAttendance.setTextColor(ContextCompat.getColor(holder.textViewAttendance.getContext(),
                            R.color.ColorWhite));
                    holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                            R.drawable.bg_bubble_attendance_late));
                } else {
                    if (getAttendanceTaken() > 0) {
                        if (getEmployeeIsPresent() > 0) {
                            if (getIsLate() > 0) {
                                holder.textViewAttendance.setVisibility(View.VISIBLE);
                                holder.textViewAttendance.setText("Marked as LATE");
                                holder.textViewAttendance.setTypeface(AppConstants.mTypefaceHeading);
                                holder.textViewAttendance.setTextColor(ContextCompat.getColor(holder.textViewAttendance.getContext(),
                                        R.color.ColorWhite));
                                holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                        R.drawable.bg_bubble_attendance_late));
                            } else {
                                holder.textViewAttendance.setVisibility(View.VISIBLE);
                                holder.textViewAttendance.setText("Marked as PRESENT");
                                holder.textViewAttendance.setTypeface(AppConstants.mTypefaceHeading);
                                holder.textViewAttendance.setTextColor(ContextCompat.getColor(holder.textViewAttendance.getContext(),
                                        R.color.ColorWhite));
                                holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                        R.drawable.bg_bubble_attendance_present));
                            }
                        } else {
                            holder.textViewAttendance.setVisibility(View.VISIBLE);
                            holder.textViewAttendance.setText("Marked as ABSENT");
                            holder.textViewAttendance.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewAttendance.setTextColor(ContextCompat.getColor(holder.textViewAttendance.getContext(),
                                    R.color.ColorWhite));
                            holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                    R.drawable.bg_bubble_attendance_absent));
                        }
                    } else {
                        holder.textViewAttendance.setVisibility(View.GONE);
                    }
                }
            } else {
                if (getIsLive() > 0) {
                    holder.textViewAttendance.setVisibility(View.VISIBLE);
                    holder.textViewAttendance.setText("Live");
                    holder.textViewAttendance.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewAttendance.setTextColor(ContextCompat.getColor(holder.textViewAttendance.getContext(),
                            R.color.ColorWhite));
                    holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                            R.drawable.bg_bubble_attendance_holiday));
                } else {
                    if (getIsPending() > 0) {
                        holder.textViewAttendance.setVisibility(View.VISIBLE);
                        holder.textViewAttendance.setText("Pending");
                        holder.textViewAttendance.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewAttendance.setTextColor(ContextCompat.getColor(holder.textViewAttendance.getContext(),
                                R.color.ColorWhite));
                        holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                R.drawable.bg_bubble_attendance_late));
                    } else {
                        if (getAttendanceTaken() > 0) {
                            if (getEmployeeIsPresent() > 0) {
                                if (getIsLate() > 0) {
                                    holder.textViewAttendance.setVisibility(View.VISIBLE);
                                    holder.textViewAttendance.setText("Marked as LATE");
                                    holder.textViewAttendance.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewAttendance.setTextColor(ContextCompat.getColor(holder.textViewAttendance.getContext(),
                                            R.color.ColorWhite));
                                    holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                            R.drawable.bg_bubble_attendance_late));
                                } else {
                                    holder.textViewAttendance.setVisibility(View.VISIBLE);
                                    holder.textViewAttendance.setText("Marked as PRESENT");
                                    holder.textViewAttendance.setTypeface(AppConstants.mTypefaceHeading);
                                    holder.textViewAttendance.setTextColor(ContextCompat.getColor(holder.textViewAttendance.getContext(),
                                            R.color.ColorWhite));
                                    holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                            R.drawable.bg_bubble_attendance_present));
                                }
                            } else {
                                holder.textViewAttendance.setVisibility(View.VISIBLE);
                                holder.textViewAttendance.setText("Marked as ABSENT");
                                holder.textViewAttendance.setTypeface(AppConstants.mTypefaceHeading);
                                holder.textViewAttendance.setTextColor(ContextCompat.getColor(holder.textViewAttendance.getContext(),
                                        R.color.ColorWhite));
                                holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                        R.drawable.bg_bubble_attendance_absent));
                            }
                        } else {
                            holder.textViewAttendance.setVisibility(View.GONE);
                        }
                    }
                }
            }

            holder.textViewTakeAttendanceEmployeeUserExpected.setText("Expected - " + isExpected);
            holder.textViewTakeAttendanceEmployeeUserExpected.setTypeface(mTypefaceSubHeading);
            holder.textViewTakeAttendanceEmployeeUserExpected.setVisibility(View.VISIBLE);
            holder.textViewTakeAttendanceEmployeeUserExpected.setTextColor(ContextCompat.getColor(
                    holder.textViewTakeAttendanceEmployeeUserExpected.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewTakeAttendanceEmployeeShiftStartTime.setText("Shift start time - " + getShiftStartFinal());
            holder.textViewTakeAttendanceEmployeeShiftStartTime.setTypeface(mTypefaceSubHeading);
            holder.textViewTakeAttendanceEmployeeShiftStartTime.setVisibility(View.VISIBLE);
            holder.textViewTakeAttendanceEmployeeShiftStartTime.setTextColor(ContextCompat.getColor(
                    holder.textViewTakeAttendanceEmployeeShiftStartTime.getContext(), ColorProvider.ColorSecondaryText()));

            RelativeLayout relativeLayoutFront, relativeLayoutRear, relativeLayoutTakeAttendanceEmployeeUserBackground, relativeLayoutImageViewTakeAttendanceEmployeeListUserPic,
                    relativeLayoutOuterTextViewTakeAttendanceEmployeeListUserAbb, relativeLayoutInnerTextViewTakeAttendanceEmployeeListUserAbb;
            CircleImageView circleImageViewTakeAttendanceEmployeeUserPic;
            ImageView imageViewTakeAttendanceEmployeeChecked;
            TextView textViewTakeAttendanceEmployeeListAbb;

            relativeLayoutFront = (RelativeLayout) holder.flipViewTakeAttendanceEmployeeFlipLayout.getFrontLayout();
            relativeLayoutRear = (RelativeLayout) holder.flipViewTakeAttendanceEmployeeFlipLayout.getRearLayout();

            circleImageViewTakeAttendanceEmployeeUserPic = (CircleImageView) relativeLayoutFront.findViewById(
                    R.id.circle_image_view_take_attendance_student_list_user_pic);

            imageViewTakeAttendanceEmployeeChecked = (ImageView) relativeLayoutRear.findViewById(
                    R.id.image_view_take_attendance_student_list_checked);
            relativeLayoutTakeAttendanceEmployeeUserBackground = (RelativeLayout) relativeLayoutRear.findViewById(
                    R.id.relative_layout_take_attendance_student_list_user_background);
            relativeLayoutTakeAttendanceEmployeeUserBackground.setBackground(ContextCompat.getDrawable(
                    holder.itemView.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            relativeLayoutImageViewTakeAttendanceEmployeeListUserPic = (RelativeLayout) relativeLayoutFront.findViewById(
                    R.id.relative_layout_image_view_take_attendance_student_list_user_pic);

            relativeLayoutOuterTextViewTakeAttendanceEmployeeListUserAbb = (RelativeLayout) relativeLayoutFront.findViewById(
                    R.id.relative_layout_outer_text_view_take_attendance_student_list_user_abb);
            relativeLayoutInnerTextViewTakeAttendanceEmployeeListUserAbb = (RelativeLayout) relativeLayoutFront.findViewById(
                    R.id.relative_layout_inner_text_view_take_attendance_student_list_user_abb);

            textViewTakeAttendanceEmployeeListAbb = (TextView) relativeLayoutFront.findViewById(
                    R.id.text_view_take_attendance_student_list_abb);

            if (getEmployeeIsPresent() > 0) {
                holder.flipViewTakeAttendanceEmployeeFlipLayout.flip(true);
            } else {
                holder.flipViewTakeAttendanceEmployeeFlipLayout.flip(false);
            }

            final int isPresent = getEmployeeIsPresent();

            holder.flipViewTakeAttendanceEmployeeFlipLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    final eu.davidea.flipview.FlipView tempFlipView = (eu.davidea.flipview.FlipView) view;
                    final int newIsPresent;
                    if (isPresent > 0) {
                        newIsPresent = 0;
                    } else {
                        newIsPresent = 1;
                    }

                    parentViewHolder.flipViewTakeAttendanceEmployeeFlipLayout.setEnabled(false);
                    parentViewHolder.progressBar.setVisibility(View.VISIBLE);
                    parentViewHolder.progressBar.animate();
                    if (snackbar != null) {
                        snackbar.dismiss();
                    }
                    setSnackbar(getCoordinatorLayout(), "Recording " + getEmployeeUserName() + "'s attendance. Please wait !", "info_long");

                    String url = URL_API + ATTENDANCE_TAKE_EMPLOYEE_DAILY_ATTENDANCE;
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    if (IS_COMPRESSED > 0) {
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response ATTENDANCE_TAKE_EMPLOYEE_DAILY_ATTENDANCE " + response);

                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error;
                                String errorMessage;
                                boolean result;
                                if (snackbar != null) {
                                    snackbar.dismiss();
                                }
                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                parentViewHolder.flipViewTakeAttendanceEmployeeFlipLayout.setEnabled(true);
                                if (!response.isEmpty()) {
                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                    error = responseObjectModel.isError();
                                    errorMessage = responseObjectModel.getErrorMessage();
                                    result = responseObjectModel.getResponse();

                                    if (error) {
                                        setSnackbar(getCoordinatorLayout(), "FAILED to mark " + getEmployeeUserName() +
                                                "'s attendance. Please try again !", "alert");
                                        Log.d(TAG, "Response ATTENDANCE_TAKE_EMPLOYEE_DAILY_ATTENDANCE Error " + errorMessage);
                                    } else {
                                        if (result) {
                                            setEmployeeIsPresent(newIsPresent);
                                            adapter.notifyDataSetChanged();
                                            if (newIsPresent > 0) {
                                                tempFlipView.flip(true);
                                            } else {
                                                tempFlipView.flip(false);
                                            }

                                            if (newIsPresent > 0) {
                                                if (getAttendanceTaken() > 0) {
                                                    setSnackbar(getCoordinatorLayout(), "Marked " + getEmployeeUserName() +
                                                            " as LATE", "confirm");
                                                } else {
                                                    setSnackbar(getCoordinatorLayout(), "Marked " + getEmployeeUserName() +
                                                            " as PRESENT", "confirm");
                                                }
                                            } else {
                                                setSnackbar(getCoordinatorLayout(), "Marked " + getEmployeeUserName() +
                                                        " as ABSENT", "confirm");
                                            }
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), "FAILED to mark " + getEmployeeUserName() +
                                                    "'s attendance. Please try again !", "alert");
                                            Log.d(TAG, "Response ATTENDANCE_TAKE_EMPLOYEE_DAILY_ATTENDANCE Error " + errorMessage);
                                        }
                                    }
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "FAILED to mark " + getEmployeeUserName() +
                                            "'s attendance. Please try again !", "alert");
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                snackbar.dismiss();
                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                parentViewHolder.flipViewTakeAttendanceEmployeeFlipLayout.setEnabled(true);
                                setSnackbar(getCoordinatorLayout(), "FAILED to mark " + getEmployeeUserName() +
                                        "'s attendance. Please try again !", "alert");
                                Log.d(TAG, "Response ATTENDANCE_TAKE_EMPLOYEE_DAILY_ATTENDANCE Error " + error);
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

                                params.put("employee_list_daily_attendance_id", String.valueOf(getAttendanceDailyEmployeeListId()));
                                Log.d(TAG, "employee_list_daily_attendance_id " + String.valueOf(getAttendanceDailyEmployeeListId()));
                                params.put("is_present", String.valueOf(newIsPresent));
                                Log.d(TAG, "is_present " + String.valueOf(newIsPresent));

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
                                Log.d(TAG, "Response ATTENDANCE_TAKE_EMPLOYEE_DAILY_ATTENDANCE " + response);

                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error;
                                String errorMessage;
                                boolean result;
                                if (snackbar != null) {
                                    snackbar.dismiss();
                                }
                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                parentViewHolder.flipViewTakeAttendanceEmployeeFlipLayout.setEnabled(true);
                                if (!response.isEmpty()) {
                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                    error = responseObjectModel.isError();
                                    errorMessage = responseObjectModel.getErrorMessage();
                                    result = responseObjectModel.getResponse();

                                    if (error) {
                                        setSnackbar(getCoordinatorLayout(), "FAILED to mark " + getEmployeeUserName() +
                                                "'s attendance. Please try again !", "alert");
                                        Log.d(TAG, "Response ATTENDANCE_TAKE_EMPLOYEE_DAILY_ATTENDANCE Error " + errorMessage);
                                    } else {
                                        if (result) {
                                            setEmployeeIsPresent(newIsPresent);
                                            adapter.notifyDataSetChanged();
                                            if (newIsPresent > 0) {
                                                tempFlipView.flip(true);
                                            } else {
                                                tempFlipView.flip(false);
                                            }

                                            if (newIsPresent > 0) {
                                                if (getAttendanceTaken() > 0) {
                                                    setSnackbar(getCoordinatorLayout(), "Marked " + getEmployeeUserName() +
                                                            " as LATE", "confirm");
                                                } else {
                                                    setSnackbar(getCoordinatorLayout(), "Marked " + getEmployeeUserName() +
                                                            " as PRESENT", "confirm");
                                                }
                                            } else {
                                                setSnackbar(getCoordinatorLayout(), "Marked " + getEmployeeUserName() +
                                                        " as ABSENT", "confirm");
                                            }
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), "FAILED to mark " + getEmployeeUserName() +
                                                    "'s attendance. Please try again !", "alert");
                                            Log.d(TAG, "Response ATTENDANCE_TAKE_EMPLOYEE_DAILY_ATTENDANCE Error " + errorMessage);
                                        }
                                    }
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "FAILED to mark " + getEmployeeUserName() +
                                            "'s attendance. Please try again !", "alert");
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                snackbar.dismiss();
                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                parentViewHolder.flipViewTakeAttendanceEmployeeFlipLayout.setEnabled(true);
                                setSnackbar(getCoordinatorLayout(), "FAILED to mark " + getEmployeeUserName() +
                                        "'s attendance. Please try again !", "alert");
                                Log.d(TAG, "Response ATTENDANCE_TAKE_EMPLOYEE_DAILY_ATTENDANCE Error " + error);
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

                                params.put("employee_list_daily_attendance_id", String.valueOf(getAttendanceDailyEmployeeListId()));
                                Log.d(TAG, "employee_list_daily_attendance_id " + String.valueOf(getAttendanceDailyEmployeeListId()));
                                params.put("is_present", String.valueOf(newIsPresent));
                                Log.d(TAG, "is_present " + String.valueOf(newIsPresent));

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
            });

            if (relativeLayoutFront != null) {
                if (getEmployeeUserHasImage() > 0) {
                    relativeLayoutImageViewTakeAttendanceEmployeeListUserPic.setVisibility(View.VISIBLE);
                    circleImageViewTakeAttendanceEmployeeUserPic.setVisibility(View.VISIBLE);
                    relativeLayoutOuterTextViewTakeAttendanceEmployeeListUserAbb.setVisibility(View.GONE);
                    relativeLayoutInnerTextViewTakeAttendanceEmployeeListUserAbb.setVisibility(View.GONE);
                    textViewTakeAttendanceEmployeeListAbb.setVisibility(View.GONE);

                    String imageLink = getEmployeeUserImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewTakeAttendanceEmployeeUserPic);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewTakeAttendanceEmployeeUserPic);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(circleImageViewTakeAttendanceEmployeeUserPic.getContext()).clear(
                                circleImageViewTakeAttendanceEmployeeUserPic.getRootView());
                        // remove the placeholder (optional); read comments below
                        circleImageViewTakeAttendanceEmployeeUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    if (getEmployeeUserSubAccountType() != null) {
                        circleImageViewTakeAttendanceEmployeeUserPic.setBorderColor(
                                ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary(getEmployeeUserSubAccountType())));
                    } else {
                        circleImageViewTakeAttendanceEmployeeUserPic.setBorderColor(
                                ContextCompat.getColor(holder.itemView.getContext(), R.color.MainColorPrimary));
                    }
                    circleImageViewTakeAttendanceEmployeeUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    relativeLayoutImageViewTakeAttendanceEmployeeListUserPic.setVisibility(View.GONE);
                    circleImageViewTakeAttendanceEmployeeUserPic.setVisibility(View.GONE);
                    relativeLayoutOuterTextViewTakeAttendanceEmployeeListUserAbb.setVisibility(View.VISIBLE);
                    relativeLayoutInnerTextViewTakeAttendanceEmployeeListUserAbb.setVisibility(View.VISIBLE);
                    textViewTakeAttendanceEmployeeListAbb.setVisibility(View.VISIBLE);

                    textViewTakeAttendanceEmployeeListAbb.setText(getEmployeeUserAbb());
                    textViewTakeAttendanceEmployeeListAbb.setTypeface(AppConstants.mTypefaceSubHeading);

                    relativeLayoutInnerTextViewTakeAttendanceEmployeeListUserAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark(getEmployeeUserSubAccountType())));
                    textViewTakeAttendanceEmployeeListAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorPrimary(getEmployeeUserSubAccountType())));
                }
            }

            holder.linearLayoutTakeAttendanceEmployeeListAttendanceMain.setWeightSum(10);
            holder.linearLayoutTakeAttendanceEmployeeListAttendanceMain.setVisibility(View.VISIBLE);

            holder.linearLayoutTakeAttendanceEmployeeListAttendance1.setVisibility(View.VISIBLE);
            holder.linearLayoutTakeAttendanceEmployeeListAttendance2.setVisibility(View.VISIBLE);
            holder.linearLayoutTakeAttendanceEmployeeListAttendance3.setVisibility(View.VISIBLE);
            holder.linearLayoutTakeAttendanceEmployeeListAttendance4.setVisibility(View.VISIBLE);
            holder.linearLayoutTakeAttendanceEmployeeListAttendance5.setVisibility(View.VISIBLE);
            holder.linearLayoutTakeAttendanceEmployeeListAttendance6.setVisibility(View.VISIBLE);
            holder.linearLayoutTakeAttendanceEmployeeListAttendance7.setVisibility(View.VISIBLE);
            holder.linearLayoutTakeAttendanceEmployeeListAttendance8.setVisibility(View.VISIBLE);
            holder.linearLayoutTakeAttendanceEmployeeListAttendance9.setVisibility(View.VISIBLE);
            holder.linearLayoutTakeAttendanceEmployeeListAttendance10.setVisibility(View.VISIBLE);
            holder.textViewDayNumberAttendanceTag1.setVisibility(View.VISIBLE);
            holder.textViewDayNumberAttendanceTag2.setVisibility(View.VISIBLE);
            holder.textViewDayNumberAttendanceTag3.setVisibility(View.VISIBLE);
            holder.textViewDayNumberAttendanceTag4.setVisibility(View.VISIBLE);
            holder.textViewDayNumberAttendanceTag5.setVisibility(View.VISIBLE);
            holder.textViewDayNumberAttendanceTag6.setVisibility(View.VISIBLE);
            holder.textViewDayNumberAttendanceTag7.setVisibility(View.VISIBLE);
            holder.textViewDayNumberAttendanceTag8.setVisibility(View.VISIBLE);
            holder.textViewDayNumberAttendanceTag9.setVisibility(View.VISIBLE);
            holder.textViewDayNumberAttendanceTag10.setVisibility(View.VISIBLE);

            holder.textViewDayNumberAttendanceTag1.setText(String.valueOf(getEmployeeDayTag1()));
            holder.textViewDayNumberAttendanceTag2.setText(String.valueOf(getEmployeeDayTag2()));
            holder.textViewDayNumberAttendanceTag3.setText(String.valueOf(getEmployeeDayTag3()));
            holder.textViewDayNumberAttendanceTag4.setText(String.valueOf(getEmployeeDayTag4()));
            holder.textViewDayNumberAttendanceTag5.setText(String.valueOf(getEmployeeDayTag5()));
            holder.textViewDayNumberAttendanceTag6.setText(String.valueOf(getEmployeeDayTag6()));
            holder.textViewDayNumberAttendanceTag7.setText(String.valueOf(getEmployeeDayTag7()));
            holder.textViewDayNumberAttendanceTag8.setText(String.valueOf(getEmployeeDayTag8()));
            holder.textViewDayNumberAttendanceTag9.setText(String.valueOf(getEmployeeDayTag9()));
            holder.textViewDayNumberAttendanceTag10.setText(String.valueOf(getEmployeeDayTag10()));

            setAttendance(getEmployeeDayAttendance1(), holder.textViewDayNumberAttendance1, holder.textViewDayNumberAttendanceTag1);
            setAttendance(getEmployeeDayAttendance2(), holder.textViewDayNumberAttendance2, holder.textViewDayNumberAttendanceTag2);
            setAttendance(getEmployeeDayAttendance3(), holder.textViewDayNumberAttendance3, holder.textViewDayNumberAttendanceTag3);
            setAttendance(getEmployeeDayAttendance4(), holder.textViewDayNumberAttendance4, holder.textViewDayNumberAttendanceTag4);
            setAttendance(getEmployeeDayAttendance5(), holder.textViewDayNumberAttendance5, holder.textViewDayNumberAttendanceTag5);
            setAttendance(getEmployeeDayAttendance6(), holder.textViewDayNumberAttendance6, holder.textViewDayNumberAttendanceTag6);
            setAttendance(getEmployeeDayAttendance7(), holder.textViewDayNumberAttendance7, holder.textViewDayNumberAttendanceTag7);
            setAttendance(getEmployeeDayAttendance8(), holder.textViewDayNumberAttendance8, holder.textViewDayNumberAttendanceTag8);
            setAttendance(getEmployeeDayAttendance9(), holder.textViewDayNumberAttendance9, holder.textViewDayNumberAttendanceTag9);
            setAttendance(getEmployeeDayAttendance10(), holder.textViewDayNumberAttendance10, holder.textViewDayNumberAttendanceTag10);

            String filter = adapter.getFilter(String.class);
            if (adapter.hasFilter()) {
                Context context = holder.itemView.getContext();
                if(filter != null){
                    if(getEmployeeUserName() != null && getEmployeeUserName().toLowerCase().trim().contains(filter)) {
                        FlexibleUtils.highlightText(holder.textViewTakeAttendanceEmployeeUserName, getEmployeeUserName(), adapter.getFilter(String.class),
                                context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                    }
                }
            }

            setAdapterPosition(holder.getAdapterPosition());
        }
    }

    private void setAttendance(String attendance, TextView textViewDayNumberAttendance, TextView textViewDayNumberAttendanceTag) {
        switch (attendance.toLowerCase()) {
            case "l": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_late);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorText));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_late));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
            }
            break;

            case "p": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_present);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorText));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_present));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
            }
            break;

            case "a": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_absent);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorText));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_absent));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
            }
            break;

            case "h": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_holiday);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorText));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_holiday));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
            }
            break;

            case "n": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_future);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorText));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_na));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
            }
            break;

            default: {
                textViewDayNumberAttendance.setText(R.string.attendance_label_future);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorText));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_na));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
            }
            break;
        }
    }

    public void setSnackbar(final View coordinatorLayout, final String message, String type) {
        switch (type) {
            case "alert":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "info":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "info_long":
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

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";
        if (getEmployeeUserName() != null) {
            name = getEmployeeUserName();
            Log.v(TAG, "filter called! " + getEmployeeUserName().toLowerCase().trim().contains(constraint));
        }
        return (getEmployeeUserName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewTakeAttendanceEmployeeUserName, textViewTakeAttendanceEmployeeUserExpected, textViewTakeAttendanceEmployeeJobTitle, textViewTakeAttendanceEmployeeShiftStartTime;
        private eu.davidea.flipview.FlipView flipViewTakeAttendanceEmployeeFlipLayout;
        private LinearLayout rootLayout;
        public Context mContext;
        private LinearLayout linearLayoutTakeAttendanceEmployeeListAttendanceMain, linearLayoutTakeAttendanceEmployeeListAttendance1, linearLayoutTakeAttendanceEmployeeListAttendance2,
                linearLayoutTakeAttendanceEmployeeListAttendance3, linearLayoutTakeAttendanceEmployeeListAttendance4, linearLayoutTakeAttendanceEmployeeListAttendance5,
                linearLayoutTakeAttendanceEmployeeListAttendance6, linearLayoutTakeAttendanceEmployeeListAttendance7, linearLayoutTakeAttendanceEmployeeListAttendance8,
                linearLayoutTakeAttendanceEmployeeListAttendance9, linearLayoutTakeAttendanceEmployeeListAttendance10;
        private TextView textViewDayNumberAttendance1, textViewDayNumberAttendance2, textViewDayNumberAttendance3, textViewDayNumberAttendance4,
                textViewDayNumberAttendance5, textViewDayNumberAttendance6, textViewDayNumberAttendance7, textViewDayNumberAttendance8, textViewDayNumberAttendance9,
                textViewDayNumberAttendance10;

        private LinearLayout linearLayoutMainContent;

        private TextView textViewDayNumberAttendanceTag1, textViewDayNumberAttendanceTag2, textViewDayNumberAttendanceTag3, textViewDayNumberAttendanceTag4,
                textViewDayNumberAttendanceTag5, textViewDayNumberAttendanceTag6, textViewDayNumberAttendanceTag7, textViewDayNumberAttendanceTag8, textViewDayNumberAttendanceTag9,
                textViewDayNumberAttendanceTag10;
        private ImageView imageViewUserOnline;
        private View viewDivider;
        private ProgressBar progressBar;
        private TextView textViewAttendance;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.rootLayout = view.findViewById(R.id.root_layout);
            this.flipViewTakeAttendanceEmployeeFlipLayout = view.findViewById(R.id.flipview_layout_take_attendance_student_list_user_pic);
            this.imageViewUserOnline = view.findViewById(R.id.image_view_user_online);

            this.linearLayoutMainContent = view.findViewById(R.id.linear_layout_main_content);

            this.textViewTakeAttendanceEmployeeUserName = view.findViewById(R.id.text_view_take_attendance_student_list_user_name);
            this.textViewTakeAttendanceEmployeeJobTitle = view.findViewById(R.id.text_view_job_title);
            this.textViewTakeAttendanceEmployeeShiftStartTime = view.findViewById(R.id.text_view_shift_start_time);
            this.textViewTakeAttendanceEmployeeUserExpected = view.findViewById(R.id.text_take_attendance_student_list_attendance_status);
            this.textViewAttendance = view.findViewById(R.id.text_view_attendance);

            this.linearLayoutTakeAttendanceEmployeeListAttendanceMain = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_main);

            this.linearLayoutTakeAttendanceEmployeeListAttendance1 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_1);
            this.textViewDayNumberAttendance1 = view.findViewById(R.id.text_view_lecture_number_attendance_1);
            this.textViewDayNumberAttendanceTag1 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_1);

            this.linearLayoutTakeAttendanceEmployeeListAttendance2 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_2);
            this.textViewDayNumberAttendance2 = view.findViewById(R.id.text_view_lecture_number_attendance_2);
            this.textViewDayNumberAttendanceTag2 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_2);

            this.linearLayoutTakeAttendanceEmployeeListAttendance3 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_3);
            this.textViewDayNumberAttendance3 = view.findViewById(R.id.text_view_lecture_number_attendance_3);
            this.textViewDayNumberAttendanceTag3 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_3);

            this.linearLayoutTakeAttendanceEmployeeListAttendance4 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_4);
            this.textViewDayNumberAttendance4 = view.findViewById(R.id.text_view_lecture_number_attendance_4);
            this.textViewDayNumberAttendanceTag4 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_4);

            this.linearLayoutTakeAttendanceEmployeeListAttendance5 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_5);
            this.textViewDayNumberAttendance5 = view.findViewById(R.id.text_view_lecture_number_attendance_5);
            this.textViewDayNumberAttendanceTag5 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_5);

            this.linearLayoutTakeAttendanceEmployeeListAttendance6 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_6);
            this.textViewDayNumberAttendance6 = view.findViewById(R.id.text_view_lecture_number_attendance_6);
            this.textViewDayNumberAttendanceTag6 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_6);

            this.linearLayoutTakeAttendanceEmployeeListAttendance7 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_7);
            this.textViewDayNumberAttendance7 = view.findViewById(R.id.text_view_lecture_number_attendance_7);
            this.textViewDayNumberAttendanceTag7 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_7);

            this.linearLayoutTakeAttendanceEmployeeListAttendance8 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_8);
            this.textViewDayNumberAttendance8 = view.findViewById(R.id.text_view_lecture_number_attendance_8);
            this.textViewDayNumberAttendanceTag8 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_8);

            this.linearLayoutTakeAttendanceEmployeeListAttendance9 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_9);
            this.textViewDayNumberAttendance9 = view.findViewById(R.id.text_view_lecture_number_attendance_9);
            this.textViewDayNumberAttendanceTag9 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_9);

            this.linearLayoutTakeAttendanceEmployeeListAttendance10 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_10);
            this.textViewDayNumberAttendance10 = view.findViewById(R.id.text_view_lecture_number_attendance_10);
            this.textViewDayNumberAttendanceTag10 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_10);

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
        return "DailyTakeAttendanceEmployeeListSimpleItem[" + super.toString() + "]";
    }

}