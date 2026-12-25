package in.thinktek.aayaa.viewholder.attendance.list;

import static in.thinktek.aayaa.tools.AppConstants.ATTENDANCE_TAKE_STUDENT_PERIOD_ATTENDANCE;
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

public class AttendancePeriodStudentListSimpleItem extends AttendancePeriodStudentListAbstractModelItem<AttendancePeriodStudentListSimpleItem.ParentViewHolder>
        implements IFlexible<AttendancePeriodStudentListSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = AttendancePeriodStudentListSimpleItem.class.getSimpleName();

    private Snackbar snackbar;

    public AttendancePeriodStudentListSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_attendance_period_student_list;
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
            final ParentViewHolder parentViewHolder = holder;

            holder.rootLayout.setBackgroundColor(
                    ContextCompat.getColor(holder.rootLayout.getContext(),
                            ColorProvider.ColorCardBackground()));

            holder.textViewTakeAttendanceStudentUserName.setText(getStudentUserName());
            holder.textViewTakeAttendanceStudentUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTakeAttendanceStudentUserName.setTextColor(ContextCompat.getColor(holder.textViewTakeAttendanceStudentUserName.getContext(), ColorProvider.ColorPrimary(getStudentUserSubAccountType())));

            holder.textViewTakeAttendanceStudentUserRollNumber.setText(getStudentRollNumber());
            holder.textViewTakeAttendanceStudentUserRollNumber.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTakeAttendanceStudentUserRollNumber.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorPrimary(getStudentUserSubAccountType())));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            String isExpected = "Yes";
            if (getStudentIsExpected() > 0) {
                isExpected = "Yes";
            } else {
                isExpected = "No";
            }

            holder.textViewTakeAttendanceStudentUserExpected.setText("Expected - " + isExpected);
            holder.textViewTakeAttendanceStudentUserExpected.setTypeface(mTypefaceSubHeading);
            holder.textViewTakeAttendanceStudentUserExpected.setVisibility(View.VISIBLE);
            holder.textViewTakeAttendanceStudentUserExpected.setTextColor(ContextCompat.getColor(holder.textViewTakeAttendanceStudentUserExpected.getContext(), ColorProvider.ColorSecondaryText()));


            RelativeLayout relativeLayoutFront, relativeLayoutRear, relativeLayoutTakeAttendanceStudentUserBackground, relativeLayoutImageViewTakeAttendanceStudentListUserPic,
                    relativeLayoutOuterTextViewTakeAttendanceStudentListUserAbb, relativeLayoutInnerTextViewTakeAttendanceStudentListUserAbb;
            CircleImageView circleImageViewTakeAttendanceStudentUserPic;
            ImageView imageViewTakeAttendanceStudentChecked;
            TextView textViewTakeAttendanceStudentListAbb;

            relativeLayoutFront = (RelativeLayout) holder.flipViewTakeAttendanceStudentFlipLayout.getFrontLayout();
            relativeLayoutRear = (RelativeLayout) holder.flipViewTakeAttendanceStudentFlipLayout.getRearLayout();

            circleImageViewTakeAttendanceStudentUserPic = (CircleImageView) relativeLayoutFront.findViewById(R.id.circle_image_view_take_attendance_student_list_user_pic);

            imageViewTakeAttendanceStudentChecked = (ImageView) relativeLayoutRear.findViewById(R.id.image_view_take_attendance_student_list_checked);
            relativeLayoutTakeAttendanceStudentUserBackground = (RelativeLayout) relativeLayoutRear.findViewById(R.id.relative_layout_take_attendance_student_list_user_background);
            relativeLayoutTakeAttendanceStudentUserBackground.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            relativeLayoutImageViewTakeAttendanceStudentListUserPic = (RelativeLayout) relativeLayoutFront.findViewById(R.id.relative_layout_image_view_take_attendance_student_list_user_pic);

            relativeLayoutOuterTextViewTakeAttendanceStudentListUserAbb = (RelativeLayout) relativeLayoutFront.findViewById(R.id.relative_layout_outer_text_view_take_attendance_student_list_user_abb);
            relativeLayoutInnerTextViewTakeAttendanceStudentListUserAbb = (RelativeLayout) relativeLayoutFront.findViewById(R.id.relative_layout_inner_text_view_take_attendance_student_list_user_abb);

            textViewTakeAttendanceStudentListAbb = (TextView) relativeLayoutFront.findViewById(R.id.text_view_take_attendance_student_list_abb);

            if (getStudentIsPresent() > 0) {
                holder.flipViewTakeAttendanceStudentFlipLayout.flip(true);
            } else {
                holder.flipViewTakeAttendanceStudentFlipLayout.flip(false);
            }

            final int isPresent = getStudentIsPresent();

            holder.flipViewTakeAttendanceStudentFlipLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    final eu.davidea.flipview.FlipView tempFlipView = (eu.davidea.flipview.FlipView) view;
                    final int newIsPresent;
                    if (isPresent > 0) {
                        newIsPresent = 0;
                    } else {
                        newIsPresent = 1;
                    }
                    parentViewHolder.flipViewTakeAttendanceStudentFlipLayout.setEnabled(false);
                    parentViewHolder.progressBar.setVisibility(View.VISIBLE);
                    parentViewHolder.progressBar.animate();
                    if (snackbar != null) {
                        snackbar.dismiss();
                    }
                    setSnackbar(getCoordinatorLayout(), "Recording roll number " + getStudentRollNumber() + "'s attendance. Please wait !", "info_long");

                    String url = URL_API + ATTENDANCE_TAKE_STUDENT_PERIOD_ATTENDANCE;
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    if (IS_COMPRESSED > 0) {
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response ATTENDANCE_TAKE_STUDENT_PERIOD_ATTENDANCE " + response);

                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error;
                                String errorMessage;
                                boolean result;
                                parentViewHolder.flipViewTakeAttendanceStudentFlipLayout.setEnabled(true);
                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                snackbar.dismiss();
                                if (!response.isEmpty()) {
                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                    error = responseObjectModel.isError();
                                    errorMessage = responseObjectModel.getErrorMessage();
                                    result = responseObjectModel.getResponse();

                                    if (error) {
                                        setSnackbar(getCoordinatorLayout(), "FAILED to mark roll number " + getStudentRollNumber() + "'s attendance. Please try again !", "alert");
                                        Log.d(TAG, "Response ATTENDANCE_TAKE_STUDENT_PERIOD_ATTENDANCE Error " + errorMessage);
                                    } else {
                                        if (result) {
                                            setStudentIsPresent(newIsPresent);
                                            adapter.notifyDataSetChanged();

                                            if (newIsPresent > 0) {
                                                parentViewHolder.flipViewTakeAttendanceStudentFlipLayout.flip(true);
                                            } else {
                                                parentViewHolder.flipViewTakeAttendanceStudentFlipLayout.flip(false);
                                            }

                                            if (newIsPresent > 0) {
                                                if (getAttendanceTaken() > 0) {
                                                    setSnackbar(getCoordinatorLayout(), "Marked roll number " + getStudentRollNumber() + " as LATE", "confirm");
                                                } else {
                                                    setSnackbar(getCoordinatorLayout(), "Marked roll number " + getStudentRollNumber() + " as PRESENT", "confirm");
                                                }
                                            } else {
                                                setSnackbar(getCoordinatorLayout(), "Marked roll number " + getStudentRollNumber() + " as ABSENT", "confirm");
                                            }
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), "FAILED to mark roll number " + getStudentRollNumber() + "'s attendance. Please try again !", "alert");
                                            Log.d(TAG, "Response ATTENDANCE_TAKE_STUDENT_PERIOD_ATTENDANCE Error " + errorMessage);
                                        }
                                    }
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "FAILED to mark roll number " + getStudentRollNumber() + "'s attendance. Please try again !", "alert");
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                parentViewHolder.flipViewTakeAttendanceStudentFlipLayout.setEnabled(true);
                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                snackbar.dismiss();
                                setSnackbar(getCoordinatorLayout(), "FAILED to mark roll number " + getStudentRollNumber() + "'s attendance. Please try again !", "alert");
                                Log.d(TAG, "Response ATTENDANCE_TAKE_STUDENT_PERIOD_ATTENDANCE Error " + error);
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

                                params.put("attendance_period_student_list_id", String.valueOf(getAttendancePeriodStudentListId()));
                                Log.d(TAG, "attendance_period_student_list_id " + String.valueOf(getAttendancePeriodStudentListId()));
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
                                Log.d(TAG, "Response ATTENDANCE_TAKE_STUDENT_PERIOD_ATTENDANCE " + response);

                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error;
                                String errorMessage;
                                boolean result;
                                parentViewHolder.flipViewTakeAttendanceStudentFlipLayout.setEnabled(true);
                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                snackbar.dismiss();
                                if (!response.isEmpty()) {
                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                    error = responseObjectModel.isError();
                                    errorMessage = responseObjectModel.getErrorMessage();
                                    result = responseObjectModel.getResponse();

                                    if (error) {
                                        setSnackbar(getCoordinatorLayout(), "FAILED to mark roll number " + getStudentRollNumber() + "'s attendance. Please try again !", "alert");
                                        Log.d(TAG, "Response ATTENDANCE_TAKE_STUDENT_PERIOD_ATTENDANCE Error " + errorMessage);
                                    } else {
                                        if (result) {
                                            setStudentIsPresent(newIsPresent);
                                            adapter.notifyDataSetChanged();

                                            if (newIsPresent > 0) {
                                                parentViewHolder.flipViewTakeAttendanceStudentFlipLayout.flip(true);
                                            } else {
                                                parentViewHolder.flipViewTakeAttendanceStudentFlipLayout.flip(false);
                                            }

                                            if (newIsPresent > 0) {
                                                if (getAttendanceTaken() > 0) {
                                                    setSnackbar(getCoordinatorLayout(), "Marked roll number " + getStudentRollNumber() + " as LATE", "confirm");
                                                } else {
                                                    setSnackbar(getCoordinatorLayout(), "Marked roll number " + getStudentRollNumber() + " as PRESENT", "confirm");
                                                }
                                            } else {
                                                setSnackbar(getCoordinatorLayout(), "Marked roll number " + getStudentRollNumber() + " as ABSENT", "confirm");
                                            }
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), "FAILED to mark roll number " + getStudentRollNumber() + "'s attendance. Please try again !", "alert");
                                            Log.d(TAG, "Response ATTENDANCE_TAKE_STUDENT_PERIOD_ATTENDANCE Error " + errorMessage);
                                        }
                                    }
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "FAILED to mark roll number " + getStudentRollNumber() + "'s attendance. Please try again !", "alert");
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                parentViewHolder.flipViewTakeAttendanceStudentFlipLayout.setEnabled(true);
                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                snackbar.dismiss();
                                setSnackbar(getCoordinatorLayout(), "FAILED to mark roll number " + getStudentRollNumber() + "'s attendance. Please try again !", "alert");
                                Log.d(TAG, "Response ATTENDANCE_TAKE_STUDENT_PERIOD_ATTENDANCE Error " + error);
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

                                params.put("attendance_period_student_list_id", String.valueOf(getAttendancePeriodStudentListId()));
                                Log.d(TAG, "attendance_period_student_list_id " + String.valueOf(getAttendancePeriodStudentListId()));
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
                if (getStudentUserHasImage() > 0) {
                    relativeLayoutImageViewTakeAttendanceStudentListUserPic.setVisibility(View.VISIBLE);
                    circleImageViewTakeAttendanceStudentUserPic.setVisibility(View.VISIBLE);
                    relativeLayoutOuterTextViewTakeAttendanceStudentListUserAbb.setVisibility(View.GONE);
                    relativeLayoutInnerTextViewTakeAttendanceStudentListUserAbb.setVisibility(View.GONE);
                    textViewTakeAttendanceStudentListAbb.setVisibility(View.GONE);

                    String imageLink = getStudentUserImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewTakeAttendanceStudentUserPic);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewTakeAttendanceStudentUserPic);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(circleImageViewTakeAttendanceStudentUserPic.getContext()).clear(
                                circleImageViewTakeAttendanceStudentUserPic.getRootView());
                        // remove the placeholder (optional); read comments below
                        circleImageViewTakeAttendanceStudentUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    if (getStudentUserSubAccountType() != null) {
                        circleImageViewTakeAttendanceStudentUserPic.setBorderColor(ContextCompat.getColor(
                                holder.itemView.getContext(), ColorProvider.ColorPrimary(getStudentUserSubAccountType())));
                    } else {
                        circleImageViewTakeAttendanceStudentUserPic.setBorderColor(ContextCompat.getColor(
                                holder.itemView.getContext(), R.color.MainColorPrimary));
                    }

                    circleImageViewTakeAttendanceStudentUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    relativeLayoutImageViewTakeAttendanceStudentListUserPic.setVisibility(View.GONE);
                    circleImageViewTakeAttendanceStudentUserPic.setVisibility(View.GONE);
                    relativeLayoutOuterTextViewTakeAttendanceStudentListUserAbb.setVisibility(View.VISIBLE);
                    relativeLayoutInnerTextViewTakeAttendanceStudentListUserAbb.setVisibility(View.VISIBLE);
                    textViewTakeAttendanceStudentListAbb.setVisibility(View.VISIBLE);

                    textViewTakeAttendanceStudentListAbb.setText(getStudentUserAbb());
                    textViewTakeAttendanceStudentListAbb.setTypeface(AppConstants.mTypefaceSubHeading);

                    relativeLayoutInnerTextViewTakeAttendanceStudentListUserAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark(getStudentUserSubAccountType())));
                    textViewTakeAttendanceStudentListAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorPrimary(getStudentUserSubAccountType())));
                }
            }

            holder.linearLayoutTakeAttendanceStudentListAttendanceMain.setWeightSum(getNumberOfLectures());
            holder.linearLayoutTakeAttendanceStudentListAttendanceMain.setVisibility(View.VISIBLE);

            if (getNumberOfLectures() > 0) {
                holder.linearLayoutTakeAttendanceStudentListAttendance1.setVisibility(View.VISIBLE);
                setAttendance(getStudentDayAttendance1(), holder.textViewDayNumberAttendance1, holder.textViewDayNumberAttendanceTag1);
                holder.textViewDayNumberAttendanceTag1.setText("1");
            } else {
                holder.linearLayoutTakeAttendanceStudentListAttendance1.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 1) {
                holder.linearLayoutTakeAttendanceStudentListAttendance2.setVisibility(View.VISIBLE);
                setAttendance(getStudentDayAttendance2(), holder.textViewDayNumberAttendance2, holder.textViewDayNumberAttendanceTag2);
                holder.textViewDayNumberAttendanceTag2.setText("2");
            } else {
                holder.linearLayoutTakeAttendanceStudentListAttendance2.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 2) {
                holder.linearLayoutTakeAttendanceStudentListAttendance3.setVisibility(View.VISIBLE);
                setAttendance(getStudentDayAttendance3(), holder.textViewDayNumberAttendance3, holder.textViewDayNumberAttendanceTag3);
                holder.textViewDayNumberAttendanceTag3.setText("3");
            } else {
                holder.linearLayoutTakeAttendanceStudentListAttendance3.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 3) {
                holder.linearLayoutTakeAttendanceStudentListAttendance4.setVisibility(View.VISIBLE);
                setAttendance(getStudentDayAttendance4(), holder.textViewDayNumberAttendance4, holder.textViewDayNumberAttendanceTag4);
                holder.textViewDayNumberAttendanceTag4.setText("4");
            } else {
                holder.linearLayoutTakeAttendanceStudentListAttendance4.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 4) {
                holder.linearLayoutTakeAttendanceStudentListAttendance5.setVisibility(View.VISIBLE);
                setAttendance(getStudentDayAttendance5(), holder.textViewDayNumberAttendance5, holder.textViewDayNumberAttendanceTag5);
                holder.textViewDayNumberAttendanceTag5.setText("5");
            } else {
                holder.linearLayoutTakeAttendanceStudentListAttendance5.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 5) {
                holder.linearLayoutTakeAttendanceStudentListAttendance6.setVisibility(View.VISIBLE);
                setAttendance(getStudentDayAttendance6(), holder.textViewDayNumberAttendance6, holder.textViewDayNumberAttendanceTag6);
                holder.textViewDayNumberAttendanceTag6.setText("6");
            } else {
                holder.linearLayoutTakeAttendanceStudentListAttendance6.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 6) {
                holder.linearLayoutTakeAttendanceStudentListAttendance7.setVisibility(View.VISIBLE);
                setAttendance(getStudentDayAttendance7(), holder.textViewDayNumberAttendance7, holder.textViewDayNumberAttendanceTag7);
                holder.textViewDayNumberAttendanceTag7.setText("7");
            } else {
                holder.linearLayoutTakeAttendanceStudentListAttendance7.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 7) {
                holder.linearLayoutTakeAttendanceStudentListAttendance8.setVisibility(View.VISIBLE);
                setAttendance(getStudentDayAttendance8(), holder.textViewDayNumberAttendance8, holder.textViewDayNumberAttendanceTag8);
                holder.textViewDayNumberAttendanceTag8.setText("8");
            } else {
                holder.linearLayoutTakeAttendanceStudentListAttendance8.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 8) {
                holder.linearLayoutTakeAttendanceStudentListAttendance9.setVisibility(View.VISIBLE);
                setAttendance(getStudentDayAttendance9(), holder.textViewDayNumberAttendance9, holder.textViewDayNumberAttendanceTag9);
                holder.textViewDayNumberAttendanceTag9.setText("9");
            } else {
                holder.linearLayoutTakeAttendanceStudentListAttendance9.setVisibility(View.GONE);
            }

            if (getNumberOfLectures() > 9) {
                holder.linearLayoutTakeAttendanceStudentListAttendance10.setVisibility(View.VISIBLE);
                setAttendance(getStudentDayAttendance10(), holder.textViewDayNumberAttendance10, holder.textViewDayNumberAttendanceTag10);
                holder.textViewDayNumberAttendanceTag10.setText("10");
            } else {
                holder.linearLayoutTakeAttendanceStudentListAttendance10.setVisibility(View.GONE);
            }

            String filter = adapter.getFilter(String.class);
            if (adapter.hasFilter()) {
                Context context = holder.itemView.getContext();
                if (filter != null) {
                    if (getStudentUserName() != null && getStudentUserName().toLowerCase().trim().contains(filter)) {
                        FlexibleUtils.highlightText(holder.textViewTakeAttendanceStudentUserName, getStudentUserName(), adapter.getFilter(String.class),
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
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorWhite));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_late));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
                textViewDayNumberAttendanceTag.setTextColor(ContextCompat.getColor(textViewDayNumberAttendanceTag.getContext(), R.color.ColorPrimaryText));
            }
            break;

            case "p": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_present);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorWhite));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_present));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
                textViewDayNumberAttendanceTag.setTextColor(ContextCompat.getColor(textViewDayNumberAttendanceTag.getContext(), R.color.ColorPrimaryText));
            }
            break;

            case "a": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_absent);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorWhite));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_absent));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
                textViewDayNumberAttendanceTag.setTextColor(ContextCompat.getColor(textViewDayNumberAttendanceTag.getContext(), R.color.ColorPrimaryText));
            }
            break;

            case "h": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_holiday);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorWhite));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_holiday));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
                textViewDayNumberAttendanceTag.setTextColor(ContextCompat.getColor(textViewDayNumberAttendanceTag.getContext(), R.color.ColorPrimaryText));
            }
            break;

            case "f": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_future);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorWhite));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_future));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
                textViewDayNumberAttendanceTag.setTextColor(ContextCompat.getColor(textViewDayNumberAttendanceTag.getContext(), R.color.ColorPrimaryText));
            }
            break;

            case "n": {
                textViewDayNumberAttendance.setText(R.string.attendance_label_na);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorWhite));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_na));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
                textViewDayNumberAttendanceTag.setTextColor(ContextCompat.getColor(textViewDayNumberAttendanceTag.getContext(), R.color.ColorPrimaryText));
            }
            break;

            default: {
                textViewDayNumberAttendance.setText(R.string.attendance_label_future);
                textViewDayNumberAttendance.setTypeface(mTypefaceHeading);
                textViewDayNumberAttendance.setTextColor(ContextCompat.getColor(textViewDayNumberAttendance.getContext(), R.color.ColorWhite));
                textViewDayNumberAttendance.setBackground(ContextCompat.getDrawable(textViewDayNumberAttendance.getContext(), R.drawable.circle_attendance_na));
                textViewDayNumberAttendanceTag.setTypeface(mTypefaceSubHeading);
                textViewDayNumberAttendanceTag.setTextColor(ContextCompat.getColor(textViewDayNumberAttendanceTag.getContext(), R.color.ColorPrimaryText));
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
        if (getStudentUserName() != null) {
            name = getStudentUserName();
            Log.v(TAG, "filter called! " + getStudentUserName().toLowerCase().trim().contains(constraint));
        }
        return (getStudentUserName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewTakeAttendanceStudentUserName, textViewTakeAttendanceStudentUserRollNumber, textViewTakeAttendanceStudentUserExpected;
        private eu.davidea.flipview.FlipView flipViewTakeAttendanceStudentFlipLayout;
        private LinearLayout rootLayout;
        public Context mContext;
        private LinearLayout linearLayoutTakeAttendanceStudentListAttendanceMain, linearLayoutTakeAttendanceStudentListAttendance1, linearLayoutTakeAttendanceStudentListAttendance2,
                linearLayoutTakeAttendanceStudentListAttendance3, linearLayoutTakeAttendanceStudentListAttendance4, linearLayoutTakeAttendanceStudentListAttendance5,
                linearLayoutTakeAttendanceStudentListAttendance6, linearLayoutTakeAttendanceStudentListAttendance7, linearLayoutTakeAttendanceStudentListAttendance8,
                linearLayoutTakeAttendanceStudentListAttendance9, linearLayoutTakeAttendanceStudentListAttendance10;
        private TextView textViewDayNumberAttendance1, textViewDayNumberAttendance2, textViewDayNumberAttendance3, textViewDayNumberAttendance4,
                textViewDayNumberAttendance5, textViewDayNumberAttendance6, textViewDayNumberAttendance7, textViewDayNumberAttendance8, textViewDayNumberAttendance9,
                textViewDayNumberAttendance10;

        private LinearLayout linearLayoutMainContent;

        private TextView textViewDayNumberAttendanceTag1, textViewDayNumberAttendanceTag2, textViewDayNumberAttendanceTag3, textViewDayNumberAttendanceTag4,
                textViewDayNumberAttendanceTag5, textViewDayNumberAttendanceTag6, textViewDayNumberAttendanceTag7, textViewDayNumberAttendanceTag8, textViewDayNumberAttendanceTag9,
                textViewDayNumberAttendanceTag10;

        private View viewDivider;
        private ProgressBar progressBar;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.rootLayout = view.findViewById(R.id.root_layout);
            this.flipViewTakeAttendanceStudentFlipLayout = view.findViewById(R.id.flipview_layout_take_attendance_student_list_user_pic);

            this.linearLayoutMainContent = view.findViewById(R.id.linear_layout_main_content);

            this.textViewTakeAttendanceStudentUserName = view.findViewById(R.id.text_view_take_attendance_student_list_user_name);
            this.textViewTakeAttendanceStudentUserRollNumber = view.findViewById(R.id.text_view_take_attendance_student_list_roll_number);
            this.textViewTakeAttendanceStudentUserExpected = view.findViewById(R.id.text_take_attendance_student_list_attendance_status);

            this.linearLayoutTakeAttendanceStudentListAttendanceMain = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_main);

            this.linearLayoutTakeAttendanceStudentListAttendance1 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_1);
            this.textViewDayNumberAttendance1 = view.findViewById(R.id.text_view_lecture_number_attendance_1);
            this.textViewDayNumberAttendanceTag1 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_1);

            this.linearLayoutTakeAttendanceStudentListAttendance2 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_2);
            this.textViewDayNumberAttendance2 = view.findViewById(R.id.text_view_lecture_number_attendance_2);
            this.textViewDayNumberAttendanceTag2 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_2);

            this.linearLayoutTakeAttendanceStudentListAttendance3 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_3);
            this.textViewDayNumberAttendance3 = view.findViewById(R.id.text_view_lecture_number_attendance_3);
            this.textViewDayNumberAttendanceTag3 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_3);

            this.linearLayoutTakeAttendanceStudentListAttendance4 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_4);
            this.textViewDayNumberAttendance4 = view.findViewById(R.id.text_view_lecture_number_attendance_4);
            this.textViewDayNumberAttendanceTag4 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_4);

            this.linearLayoutTakeAttendanceStudentListAttendance5 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_5);
            this.textViewDayNumberAttendance5 = view.findViewById(R.id.text_view_lecture_number_attendance_5);
            this.textViewDayNumberAttendanceTag5 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_5);

            this.linearLayoutTakeAttendanceStudentListAttendance6 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_6);
            this.textViewDayNumberAttendance6 = view.findViewById(R.id.text_view_lecture_number_attendance_6);
            this.textViewDayNumberAttendanceTag6 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_6);

            this.linearLayoutTakeAttendanceStudentListAttendance7 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_7);
            this.textViewDayNumberAttendance7 = view.findViewById(R.id.text_view_lecture_number_attendance_7);
            this.textViewDayNumberAttendanceTag7 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_7);

            this.linearLayoutTakeAttendanceStudentListAttendance8 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_8);
            this.textViewDayNumberAttendance8 = view.findViewById(R.id.text_view_lecture_number_attendance_8);
            this.textViewDayNumberAttendanceTag8 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_8);

            this.linearLayoutTakeAttendanceStudentListAttendance9 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_9);
            this.textViewDayNumberAttendance9 = view.findViewById(R.id.text_view_lecture_number_attendance_9);
            this.textViewDayNumberAttendanceTag9 = view.findViewById(R.id.text_view_lecture_number_attendance_tag_9);

            this.linearLayoutTakeAttendanceStudentListAttendance10 = view.findViewById(R.id.linear_layout_take_attendance_student_list_attendance_10);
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
        return "PeriodTakeAttendanceStudentListSimpleItem[" + super.toString() + "]";
    }

}