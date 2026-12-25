package in.thinktek.aayaa.viewholder.assignment;

import static android.view.View.GONE;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGNMENT_REMOVE_STUDENT_TO_ASSIGNMENT;
import static in.thinktek.aayaa.tools.AppConstants.ASSIGNMENT_TEACHER_STUDENT_SUBMITTED_ASSIGNMENT;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.ui.activity.single.AssignmentViewActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AssignmentListOfStudentsSubItem extends AssignmentListOfStudentsAbstractModelItem<AssignmentListOfStudentsSubItem.ChildViewHolder>
        implements ISectionable<AssignmentListOfStudentsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {
    public static final String TAG = AssignmentListOfStudentsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;
    private Snackbar snackbar;

    public AssignmentListOfStudentsSubItem(String id) {
        super(id);
        setDraggable(false); /// NOTICE ME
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
        return R.layout.list_item_assignment_list_of_students;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, final List<Object> payloads) {
        try {
            holder.cardViewRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            final ChildViewHolder childViewHolder = holder;

            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            Log.d(TAG, "student name - " + getStudentName());
            holder.textViewStudentName.setVisibility(View.VISIBLE);
            holder.textViewStudentName.setText(getStudentName());
            holder.textViewStudentName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewStudentName.setTextColor(ContextCompat.getColor(holder.textViewStudentName.getContext(),
                    ColorProvider.ColorUserPrimaryText(getStudentUserSubAccountType())));

            if (getHasGrading() > 0) {
                if (getCheckedByTeacher() > 0) {
                    holder.textViewStudentRank.setVisibility(View.VISIBLE);
                    holder.textViewStudentMarks.setVisibility(View.VISIBLE);

                    holder.textViewStudentRank.setText(getRank());
                    holder.textViewStudentRank.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewStudentRank.setTextColor(ContextCompat.getColor(holder.textViewStudentRank.getContext(),
                            ColorProvider.ColorUserPrimaryText(getStudentUserSubAccountType())));

                    holder.textViewStudentMarks.setText(String.valueOf(getGrade()) + " marks");
                    holder.textViewStudentMarks.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewStudentMarks.setTextColor(ContextCompat.getColor(holder.textViewStudentRank.getContext(),
                            ColorProvider.ColorUserPrimaryText(getStudentUserSubAccountType())));

                    if (getGrade() >= getPassingGrade()) {
                        holder.textViewStudentMarks.setText("Result - PASSED with " + String.valueOf(getGrade()) + " marks");
                        holder.textViewStudentMarks.setTextColor(ContextCompat.getColor(holder.textViewStudentMarks.getContext(),
                                R.color.ColorGreen));
                    } else {
                        holder.textViewStudentMarks.setText("Result - FAILED with " + String.valueOf(getGrade()) + " marks");
                        holder.textViewStudentMarks.setTextColor(ContextCompat.getColor(holder.textViewStudentMarks.getContext(),
                                R.color.ColorRed));
                    }
                } else {
                    holder.textViewStudentRank.setVisibility(GONE);
                    holder.textViewStudentMarks.setVisibility(GONE);
                }
            } else {
                holder.textViewStudentRank.setVisibility(GONE);
                holder.textViewStudentMarks.setVisibility(GONE);
            }

            if (getCheckedByTeacher() > 0) {
                holder.linearLayoutCompletedByStudent.setVisibility(GONE);
            } else {
                holder.linearLayoutCompletedByStudent.setVisibility(View.VISIBLE);
                if (getCompletedByStudent() > 0) {
                    holder.imageViewCompletedByStudent.setImageDrawable(ContextCompat.getDrawable(holder.imageViewCompletedByStudent.getContext(),
                            R.drawable.ic_request_approved_24dp));
                } else {
                    if (getIsExpired() > 0) {
                        holder.imageViewCompletedByStudent.setImageDrawable(ContextCompat.getDrawable(holder.imageViewCompletedByStudent.getContext(),
                                R.drawable.ic_request_denied_24dp));
                    } else {
                        holder.imageViewCompletedByStudent.setImageDrawable(ContextCompat.getDrawable(holder.imageViewCompletedByStudent.getContext(),
                                R.drawable.ic_warning_yellow_24dp));
                    }
                }

                holder.imageViewCompletedByStudent.setVisibility(View.VISIBLE);
                holder.textViewCompletedByStudent.setText("Completed by student - ");
                holder.textViewCompletedByStudent.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewCompletedByStudent.setTextColor(ContextCompat.getColor(holder.textViewCompletedByStudent.getContext(),
                        ColorProvider.ColorSecondaryText()));
            }

            if (getTeacherHasCommented() > 0) {
                holder.linearLayoutTeacherHasCommented.setVisibility(View.VISIBLE);
                holder.imageViewTeacherHasCommented.setImageDrawable(ContextCompat.getDrawable(holder.imageViewTeacherHasCommented.getContext(),
                        R.drawable.ic_request_approved_24dp));

                holder.linearLayoutTeacherComment.setVisibility(View.VISIBLE);

                holder.textViewTeacherCommentTag.setText("Teacher's comment");
                holder.textViewTeacherCommentTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewTeacherCommentTag.setTextColor(ContextCompat.getColor(holder.textViewTeacherCommentTag.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewTeacherComment.setText(getTeacherComment());
                holder.textViewTeacherComment.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTeacherComment.setTextColor(ContextCompat.getColor(holder.textViewTeacherComment.getContext(),
                        ColorProvider.ColorSecondaryText()));
            } else {
                holder.linearLayoutTeacherHasCommented.setVisibility(View.VISIBLE);
                holder.linearLayoutTeacherComment.setVisibility(View.GONE);
                if (getCheckedByTeacher() > 0) {
                    holder.imageViewTeacherHasCommented.setVisibility(View.VISIBLE);
                    if (getIsExpired() > 0) {
                        holder.imageViewTeacherHasCommented.setImageDrawable(ContextCompat.getDrawable(holder.imageViewTeacherHasCommented.getContext(),
                                R.drawable.ic_request_denied_24dp));
                    } else {
                        holder.imageViewTeacherHasCommented.setImageDrawable(ContextCompat.getDrawable(holder.imageViewTeacherHasCommented.getContext(),
                                R.drawable.ic_warning_yellow_24dp));
                    }
                } else {
                    holder.imageViewTeacherHasCommented.setVisibility(View.GONE);
                    holder.textViewTeacherHasCommented.setVisibility(View.GONE);
                }
            }

            holder.textViewTeacherHasCommented.setText("Teacher has commented - ");
            holder.textViewTeacherHasCommented.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTeacherHasCommented.setTextColor(ContextCompat.getColor(holder.textViewTeacherHasCommented.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getCheckForPlagiarism() > 0) {
                if (getAssignmentHasOnlineSubmission() > 0) {
                    if (getCompletedByStudent() > 0) {
                        holder.linearLayoutCheckedForPlagiarism.setVisibility(View.VISIBLE);
                        holder.linearLayoutPlagiarismResult.setVisibility(View.VISIBLE);

                        holder.imageViewCompletedByStudent.setImageDrawable(ContextCompat.getDrawable(holder.imageViewCompletedByStudent.getContext(),
                                R.drawable.ic_request_approved_24dp));
                        holder.textViewCheckedForPlagiarism.setText("Checked for plagiarism -");
                        holder.textViewCheckedForPlagiarism.setTypeface(AppConstants.mTypefaceSubHeading);
                        holder.textViewCheckedForPlagiarism.setTextColor(ContextCompat.getColor(holder.textViewCheckedForPlagiarism.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        if (getCheckedForPlagiarism() > 0) {
                            if (getPlagiarismResult() >= 0 && getPlagiarismResult() < 35) {
                                holder.textViewPlagiarismResult.setBackground(ContextCompat.getDrawable(holder.textViewPlagiarismResult.getContext(),
                                        R.drawable.circle_student_level_exceptional));
                            } else if (getPlagiarismResult() > 35 && getPlagiarismResult() < 65) {
                                holder.textViewPlagiarismResult.setBackground(ContextCompat.getDrawable(holder.textViewPlagiarismResult.getContext(),
                                        R.drawable.circle_student_level_high));
                            } else if (getPlagiarismResult() > 65 && getPlagiarismResult() < 90) {
                                holder.textViewPlagiarismResult.setBackground(ContextCompat.getDrawable(holder.textViewPlagiarismResult.getContext(),
                                        R.drawable.circle_student_level_average));
                            } else {
                                holder.textViewPlagiarismResult.setBackground(ContextCompat.getDrawable(holder.textViewPlagiarismResult.getContext(),
                                        R.drawable.circle_student_level_low));
                            }

                            holder.textViewPlagiarismResult.setText(String.valueOf(getPlagiarismResult()));
                            holder.textViewPlagiarismResult.setTypeface(AppConstants.mTypefaceHeading);
                            holder.textViewPlagiarismResult.setTextColor(ContextCompat.getColor(holder.textViewPlagiarismResult.getContext(), R.color.ColorWhite));

                            holder.textViewPlagiarismResultTag.setText("Plagiarism level % - ");

                            holder.imageViewCheckedForPlagiarism.setImageDrawable(ContextCompat.getDrawable(holder.imageViewCheckedForPlagiarism.getContext(),
                                    R.drawable.ic_request_approved_24dp));
                        } else {
                            holder.textViewPlagiarismResult.setVisibility(View.GONE);
                            holder.textViewPlagiarismResultTag.setText("Plagiarism level % - Not yet checked");

                            holder.imageViewCheckedForPlagiarism.setImageDrawable(ContextCompat.getDrawable(holder.imageViewCheckedForPlagiarism.getContext(),
                                    R.drawable.ic_request_denied_24dp));
                        }
                        holder.textViewPlagiarismResultTag.setTypeface(AppConstants.mTypefaceSubHeading);
                        holder.textViewPlagiarismResultTag.setTextColor(ContextCompat.getColor(holder.textViewPlagiarismResultTag.getContext(),
                                ColorProvider.ColorSecondaryText()));
                    } else {
                        holder.linearLayoutCheckedForPlagiarism.setVisibility(View.GONE);
                        holder.linearLayoutPlagiarismResult.setVisibility(View.GONE);

                        holder.imageViewCompletedByStudent.setImageDrawable(ContextCompat.getDrawable(holder.imageViewCompletedByStudent.getContext(),
                                R.drawable.ic_request_denied_24dp));
                    }
                } else {
                    holder.linearLayoutCheckedForPlagiarism.setVisibility(View.GONE);
                    holder.linearLayoutPlagiarismResult.setVisibility(View.GONE);
                }
            } else {
                holder.linearLayoutCheckedForPlagiarism.setVisibility(View.GONE);
                holder.linearLayoutPlagiarismResult.setVisibility(View.GONE);
            }

            holder.textViewAttendance.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewAttendance.setTextColor(ContextCompat.getColor(holder.textViewAttendance.getContext(), R.color.ColorWhite));

            switch (getAttendanceToday()) {
                case 0: {
                    /*NA*/
                    holder.textViewAttendance.setText("NA");
                    holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                            R.drawable.bg_bubble_attendance_na));
                }
                break;

                case 1: {
                    /*Absent*/
                    holder.textViewAttendance.setText("Absent");
                    holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                            R.drawable.bg_bubble_attendance_absent));
                }
                break;

                case 2: {
                    /*Present*/
                    holder.textViewAttendance.setText("Present");
                    holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                            R.drawable.bg_bubble_attendance_present));
                }
                break;

                case 3: {
                    /*Late*/
                    holder.textViewAttendance.setText("Late");
                    holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                            R.drawable.bg_bubble_attendance_late));
                }
                break;

                case 4: {
                    /*Pending*/
                    holder.textViewAttendance.setText("Pending");
                    holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                            R.drawable.bg_bubble_attendance_pending));
                }
                break;

                case 5: {
                    /*Holiday*/
                    holder.textViewAttendance.setText("Holiday");
                    holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                            R.drawable.bg_bubble_attendance_holiday));
                }
                break;
            }

            if (getCheckedByTeacher() > 0 || getIsResubmission() > 0) {
                holder.buttonRemove.setVisibility(View.GONE);
            } else {
                holder.buttonRemove.setVisibility(View.VISIBLE);
            }

            if(USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")){
                holder.buttonRemove.setText("REMOVE");
                holder.buttonRemove.setTypeface(mTypefaceHeading);
                holder.buttonRemove.setBackgroundColor(ContextCompat.getColor(holder.buttonRemove.getContext(), R.color.ColorRed));
                holder.buttonRemove.setTextColor(ContextCompat.getColor(holder.buttonRemove.getContext(), R.color.ColorWhite));
                holder.buttonRemove.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (snackbar != null) {
                            snackbar.dismiss();
                        }
                        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                view.getContext());
                        builder.setTitle("Remove student");
                        builder.setMessage("The student '" + getStudentName() + "' will be removed from the assignment.\n" +
                                "Do you want to remove this student ?");
                        builder.setNegativeButton("NO",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog,
                                                        int which) {
                                        dialog.dismiss();
                                    }
                                });
                        builder.setPositiveButton("YES",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog,
                                                        int which) {
                                        dialog.dismiss();
                                        childViewHolder.buttonRemove.setEnabled(false);
                                        final ProgressDialog progressDialog;
                                        progressDialog = new ProgressDialog(childViewHolder.buttonRemove.getContext());
                                        progressDialog.setMessage("Removing ....");
                                        progressDialog.setTitle("Remove student from assignment");
                                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                        progressDialog.show();
                                        String url = URL_API + ASSIGNMENT_REMOVE_STUDENT_TO_ASSIGNMENT;
                                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                        if (IS_COMPRESSED > 0) {
                                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                @Override
                                                public void onResponse(String response) {
                                                    Log.d(TAG, "Response ASSIGNMENT_REMOVE_STUDENT_TO_ASSIGNMENT " + response);

                                                    GsonBuilder builder = new GsonBuilder();
                                                    Gson mGson = builder.create();
                                                    boolean error;
                                                    String errorMessage;
                                                    childViewHolder.buttonRemove.setEnabled(true);
                                                    if (!response.isEmpty()) {
                                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                        error = responseObjectModel.isError();
                                                        errorMessage = responseObjectModel.getErrorMessage();
                                                        if (error) {
                                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Student removed", "info");
                                                            adapter.removeItem(childViewHolder.getAdapterPosition(), payloads);
                                                            adapter.notifyItemRangeChanged(childViewHolder.getAdapterPosition(),
                                                                    adapter.getItemCount());
                                                            adapter.notifyDataSetChanged();
                                                        }
                                                        progressDialog.dismiss();
                                                    } else {
                                                        setSnackbar(getCoordinatorLayout(), "Unable to remove student. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                        Log.d(TAG, "Response is empty error");
                                                    }
                                                }
                                            }, new Response.ErrorListener() {
                                                @Override
                                                public void onErrorResponse(VolleyError error) {
                                                    childViewHolder.buttonRemove.setEnabled(true);
                                                    setSnackbar(getCoordinatorLayout(), "Unable to remove student. Please try again", "alert");
                                                    progressDialog.dismiss();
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

                                                    params.put("assignment_id", String.valueOf(getAssignmentId()));
                                                    Log.d(TAG, "assignment_id " + String.valueOf(getAssignmentId()));
                                                    params.put("assignment_result_id", String.valueOf(getAssignmentResultId()));
                                                    Log.d(TAG, "assignment_result_id " + String.valueOf(getAssignmentResultId()));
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

                                            MySingleton.getInstance(childViewHolder.buttonRemove.getContext()).addToRequestQueue(gZipRequest);
                                        } else {
                                            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                @Override
                                                public void onResponse(String response) {
                                                    Log.d(TAG, "Response ASSIGNMENT_REMOVE_STUDENT_TO_ASSIGNMENT " + response);

                                                    GsonBuilder builder = new GsonBuilder();
                                                    Gson mGson = builder.create();
                                                    boolean error;
                                                    String errorMessage;
                                                    childViewHolder.buttonRemove.setEnabled(true);
                                                    if (!response.isEmpty()) {
                                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                        error = responseObjectModel.isError();
                                                        errorMessage = responseObjectModel.getErrorMessage();
                                                        if (error) {
                                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Student removed", "info");
                                                            adapter.removeItem(childViewHolder.getAdapterPosition(), payloads);
                                                            adapter.notifyItemRangeChanged(childViewHolder.getAdapterPosition(), adapter.getItemCount());
                                                            adapter.notifyDataSetChanged();
                                                        }
                                                        progressDialog.dismiss();
                                                    } else {
                                                        setSnackbar(getCoordinatorLayout(), "Unable to remove student. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                        Log.d(TAG, "Response is empty error");
                                                    }
                                                }
                                            }, new Response.ErrorListener() {
                                                @Override
                                                public void onErrorResponse(VolleyError error) {
                                                    childViewHolder.buttonRemove.setEnabled(true);
                                                    setSnackbar(getCoordinatorLayout(), "Unable to remove student. Please try again", "alert");
                                                    progressDialog.dismiss();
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

                                                    params.put("assignment_id", String.valueOf(getAssignmentId()));
                                                    Log.d(TAG, "assignment_id " + String.valueOf(getAssignmentId()));
                                                    params.put("assignment_result_id", String.valueOf(getAssignmentResultId()));
                                                    Log.d(TAG, "assignment_result_id " + String.valueOf(getAssignmentResultId()));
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

                                            MySingleton.getInstance(childViewHolder.buttonRemove.getContext()).addToRequestQueue(stringRequest);
                                        }
                                    }
                                });
                        builder.show();
                    }
                });

                if (getAssignmentHasOnlineSubmission() == 0 && getCheckedByTeacher() == 0
                        && getIsPending() == 0 && getCompletedByStudent() == 1) {
                    holder.buttonCollectAssignment.setVisibility(View.VISIBLE);
                    holder.linearLayoutButtons.setWeightSum(2);
                } else {
                    holder.linearLayoutButtons.setWeightSum(1);
                    holder.buttonCollectAssignment.setVisibility(View.GONE);
                }

                holder.buttonCollectAssignment.setText("Collect");
                holder.buttonCollectAssignment.setTypeface(mTypefaceHeading);
                holder.buttonCollectAssignment.setBackgroundColor(ContextCompat.getColor(
                        holder.buttonCollectAssignment.getContext(), R.color.MainColorPrimary));
                holder.buttonCollectAssignment.setTextColor(ContextCompat.getColor(holder.buttonCollectAssignment.getContext(),
                        R.color.ColorWhite));
                holder.buttonCollectAssignment.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (snackbar != null) {
                            snackbar.dismiss();
                        }
                        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                                view.getContext());
                        builder.setTitle("Collect student assignment");
                        builder.setMessage(getStudentName() + "' has submitted the assignment to you.\n" +
                                "Do you have the assignment ?");
                        builder.setNegativeButton("NO",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog,
                                                        int which) {
                                        dialog.dismiss();
                                    }
                                });
                        builder.setPositiveButton("YES",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog,
                                                        int which) {
                                        dialog.dismiss();
                                        childViewHolder.buttonCollectAssignment.setEnabled(false);
                                        final ProgressDialog progressDialog;
                                        progressDialog = new ProgressDialog(childViewHolder.buttonCollectAssignment.getContext());
                                        progressDialog.setMessage("Marking ....");
                                        progressDialog.setTitle("Student has submitted the assignment");
                                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                        progressDialog.show();
                                        String url = URL_API + ASSIGNMENT_TEACHER_STUDENT_SUBMITTED_ASSIGNMENT;
                                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                        if (IS_COMPRESSED > 0) {
                                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                @Override
                                                public void onResponse(String response) {
                                                    Log.d(TAG, "Response ASSIGNMENT_TEACHER_STUDENT_SUBMITTED_ASSIGNMENT " + response);

                                                    GsonBuilder builder = new GsonBuilder();
                                                    Gson mGson = builder.create();
                                                    boolean error;
                                                    String errorMessage;
                                                    childViewHolder.buttonCollectAssignment.setEnabled(true);
                                                    if (!response.isEmpty()) {
                                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                        error = responseObjectModel.isError();
                                                        errorMessage = responseObjectModel.getErrorMessage();
                                                        if (error) {
                                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Assignment marked as submitted", "info");
                                                            adapter.removeItem(childViewHolder.getAdapterPosition(), payloads);
                                                            adapter.notifyItemRangeChanged(childViewHolder.getAdapterPosition(), adapter.getItemCount());
                                                            adapter.notifyDataSetChanged();
                                                        }
                                                        progressDialog.dismiss();
                                                    } else {
                                                        setSnackbar(getCoordinatorLayout(), "Unable to mark assignment as submitted. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                        Log.d(TAG, "Response is empty error");
                                                    }
                                                }
                                            }, new Response.ErrorListener() {
                                                @Override
                                                public void onErrorResponse(VolleyError error) {
                                                    childViewHolder.buttonCollectAssignment.setEnabled(true);
                                                    setSnackbar(getCoordinatorLayout(), "Unable to mark assignment as submitted. Please try again", "alert");
                                                    progressDialog.dismiss();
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

                                                    params.put("assignment_result_id", String.valueOf(getAssignmentResultId()));
                                                    Log.d(TAG, "assignment_result_id " + String.valueOf(getAssignmentResultId()));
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

                                            MySingleton.getInstance(childViewHolder.buttonCollectAssignment.getContext()).addToRequestQueue(gZipRequest);
                                        } else {
                                            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                                @Override
                                                public void onResponse(String response) {
                                                    Log.d(TAG, "Response ASSIGNMENT_TEACHER_STUDENT_SUBMITTED_ASSIGNMENT " + response);

                                                    GsonBuilder builder = new GsonBuilder();
                                                    Gson mGson = builder.create();
                                                    boolean error;
                                                    String errorMessage;
                                                    childViewHolder.buttonCollectAssignment.setEnabled(true);
                                                    if (!response.isEmpty()) {
                                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                        error = responseObjectModel.isError();
                                                        errorMessage = responseObjectModel.getErrorMessage();
                                                        if (error) {
                                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Assignment marked as submitted", "info");
                                                            adapter.removeItem(childViewHolder.getAdapterPosition(), payloads);
                                                            adapter.notifyItemRangeChanged(childViewHolder.getAdapterPosition(), adapter.getItemCount());
                                                            adapter.notifyDataSetChanged();
                                                        }
                                                        progressDialog.dismiss();
                                                    } else {
                                                        setSnackbar(getCoordinatorLayout(), "Unable to mark assignment as submitted. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                        Log.d(TAG, "Response is empty error");
                                                    }
                                                }
                                            }, new Response.ErrorListener() {
                                                @Override
                                                public void onErrorResponse(VolleyError error) {
                                                    childViewHolder.buttonCollectAssignment.setEnabled(true);
                                                    setSnackbar(getCoordinatorLayout(), "Unable to mark assignment as submitted. Please try again", "alert");
                                                    progressDialog.dismiss();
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

                                                    params.put("assignment_result_id", String.valueOf(getAssignmentResultId()));
                                                    Log.d(TAG, "assignment_result_id " + String.valueOf(getAssignmentResultId()));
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

                                            MySingleton.getInstance(childViewHolder.buttonCollectAssignment.getContext()).addToRequestQueue(stringRequest);
                                        }
                                    }
                                });
                        builder.show();
                    }
                });
            }else{
                holder.linearLayoutButtons.setVisibility(View.GONE);
            }

            if (getStudentHasImage() > 0) {
                holder.circleImageViewLevel2Pic.setVisibility(View.VISIBLE);
                holder.relativeLayoutLevel2Pic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(GONE);
                holder.textViewLevel2Abb.setVisibility(GONE);

                String imageLink = getStudentImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewLevel2Pic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewLevel2Pic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewLevel2Pic.getContext()).clear(
                            holder.circleImageViewLevel2Pic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewLevel2Pic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewLevel2Pic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getStudentUserSubAccountType())));

                holder.circleImageViewLevel2Pic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewLevel2Pic.setVisibility(GONE);
                holder.relativeLayoutLevel2Pic.setVisibility(GONE);

                holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(View.VISIBLE);
                holder.textViewLevel2Abb.setVisibility(View.VISIBLE);

                holder.textViewLevel2Abb.setText(getStudentAbb());
                holder.textViewLevel2Abb.setTypeface(mTypefaceHeading);
                holder.textViewLevel2Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel2Abb.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLevel2Abb.getContext(),
                        CircleProvider.ColorDark(getStudentUserSubAccountType())));
                holder.textViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel2Abb.getContext(),
                        CircleProvider.ColorPrimary(getStudentUserSubAccountType())));
            }

            holder.relativeLayoutLevel1And3Main.setVisibility(View.VISIBLE);

            holder.textViewLevel1Abb.setText(getStudentRollNumber());
            holder.textViewLevel1Abb.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewLevel1Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel1Abb.getContext(), R.color.ColorWhite));
            holder.textViewLevel1Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel1Abb.getContext(),
                    CircleProvider.ColorPrimary(getStudentUserSubAccountType())));
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getStudentName() != null && getStudentName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewStudentName, getStudentName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        if(USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")){
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    Intent launchNewIntent = new Intent(view.getContext(), AssignmentViewActivity.class);
                    launchNewIntent.putExtra("activity_title", getStudentName());
                    launchNewIntent.putExtra("assignment_result_id", getAssignmentResultId());
                    launchNewIntent.putExtra("can_edit", getCanEdit());
                    view.getContext().startActivity(launchNewIntent);
                    // ((Activity)view.getContext()).finish();
                }
            });
        }

        setAdapterPosition(holder.getAdapterPosition());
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
        name = getStudentName();
        Log.v(TAG, "filter called! " + name.toLowerCase().trim().contains(constraint));
        return (name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private CardView cardViewRootLayout;
        private TextView textViewStudentName, textViewStudentRank, textViewStudentMarks;

        private RelativeLayout relativeLayoutLevel2PicMain, relativeLayoutLevel2Pic;
        private CircleImageView circleImageViewLevel2Pic;
        private RelativeLayout relativeLayoutOuterTextViewLevel2Abb,
                relativeLayoutInnerTextViewLevel2Abb;
        private TextView textViewLevel2Abb;

        private RelativeLayout relativeLayoutLevel1And3Main;
        private TextView textViewLevel1Abb;

        private LinearLayout linearLayoutCompletedByStudent;
        private TextView textViewCompletedByStudent;
        private ImageView imageViewCompletedByStudent;

        private LinearLayout linearLayoutTeacherHasCommented;
        private TextView textViewTeacherHasCommented;
        private ImageView imageViewTeacherHasCommented;

        private LinearLayout linearLayoutCheckedForPlagiarism;
        private TextView textViewCheckedForPlagiarism;
        private ImageView imageViewCheckedForPlagiarism;

        private LinearLayout linearLayoutPlagiarismResult;
        private TextView textViewPlagiarismResultTag;
        private TextView textViewPlagiarismResult;

        private TextView textViewAttendance;

        private LinearLayout linearLayoutTeacherComment;
        private TextView textViewTeacherCommentTag;
        private TextView textViewTeacherComment;

        private LinearLayout linearLayoutButtons;
        private Button buttonRemove;
        private Button buttonCollectAssignment;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.textViewStudentName = view.findViewById(R.id.text_view_student_name);
            this.textViewStudentRank = view.findViewById(R.id.text_view_title_student_rank);
            this.textViewStudentMarks = view.findViewById(R.id.text_view_title_student_marks);

            this.relativeLayoutLevel2PicMain = view.findViewById(R.id.relative_layout_level_2_pic_main);
            this.relativeLayoutLevel2Pic = view.findViewById(R.id.relative_layout_level_2_pic);
            this.circleImageViewLevel2Pic = view.findViewById(R.id.circle_image_view_level_2_pic);
            this.relativeLayoutOuterTextViewLevel2Abb = view.findViewById(R.id.relative_layout_outer_text_view_level_2_abb);
            this.relativeLayoutInnerTextViewLevel2Abb = view.findViewById(R.id.relative_layout_inner_text_view_level_2_abb);
            this.textViewLevel2Abb = view.findViewById(R.id.text_view_level_2_abb);

            this.relativeLayoutLevel1And3Main = view.findViewById(R.id.relative_layout_level_1_3_main);
            this.textViewLevel1Abb = view.findViewById(R.id.text_view_level_1_abb);

            this.linearLayoutCompletedByStudent = view.findViewById(R.id.linear_layout_completed_by_student);
            this.textViewCompletedByStudent = view.findViewById(R.id.text_view_completed_by_student);
            this.imageViewCompletedByStudent = view.findViewById(R.id.image_view_completed_by_student);

            this.linearLayoutTeacherHasCommented =  view.findViewById(R.id.linear_layout_teacher_has_commented);
            this.textViewTeacherHasCommented =  view.findViewById(R.id.text_view_teacher_has_commented);
            this.imageViewTeacherHasCommented =  view.findViewById(R.id.image_view_teacher_has_commented);

            this.linearLayoutCheckedForPlagiarism =  view.findViewById(R.id.linear_layout_checked_for_plagiarism);
            this.textViewCheckedForPlagiarism =  view.findViewById(R.id.text_view_checked_for_plagiarism);
            this.imageViewCheckedForPlagiarism =  view.findViewById(R.id.image_view_checked_for_plagiarism);

            this.linearLayoutPlagiarismResult =  view.findViewById(R.id.linear_layout_plagiarism_result);
            this.textViewPlagiarismResultTag =  view.findViewById(R.id.text_view_plagiarism_result_tag);
            this.textViewPlagiarismResult =  view.findViewById(R.id.text_view_plagiarism_result);

            this.textViewAttendance =  view.findViewById(R.id.text_view_attendance);

            this.linearLayoutTeacherComment =  view.findViewById(R.id.linear_layout_main_teacher_comment);
            this.textViewTeacherCommentTag =  view.findViewById(R.id.text_view_teachers_comment_tag);
            this.textViewTeacherComment =  view.findViewById(R.id.text_view_teacher_comment);

            this.linearLayoutButtons =  view.findViewById(R.id.linear_layout_buttons);
            this.buttonRemove =  view.findViewById(R.id.button_remove);
            this.buttonCollectAssignment =  view.findViewById(R.id.button_collect_assignment);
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
        return "ResultMainExamStudentsListSubItem[" + super.toString() + "]";
    }

}