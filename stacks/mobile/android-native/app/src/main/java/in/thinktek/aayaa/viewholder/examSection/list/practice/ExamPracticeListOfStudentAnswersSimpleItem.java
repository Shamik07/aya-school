package in.thinktek.aayaa.viewholder.examSection.list.practice;

import static in.thinktek.aayaa.tools.AppConstants.EXAMS_REMOVE_STUDENT_ANSWER_IMAGE_PRACTICE_EXAM;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_5_SECONDS;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentTransaction;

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

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.list.examSection.ExamPracticeListOfStudentAnswersActivity;
import in.thinktek.aayaa.ui.activity.single.AnswerImageEditorActivity;
import in.thinktek.aayaa.ui.fragment.SingleImageDialogFragment;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamPracticeListOfStudentAnswersSimpleItem extends ExamPracticeListOfStudentAnswersAbstractModelItem<ExamPracticeListOfStudentAnswersSimpleItem.ParentViewHolder>
        implements IFlexible<ExamPracticeListOfStudentAnswersSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = ExamPracticeListOfStudentAnswersSimpleItem.class.getSimpleName();
    private Snackbar snackbar;

    public ExamPracticeListOfStudentAnswersSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_exam_practice_list_of_student_answers;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, final List<Object> payloads) {
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getMarks() != null && getMarks().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewMarks, getMarks(), adapter.getFilter(String.class),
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
            holder.rootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.rootLayout.setRadius(holder.rootLayout.getContext().getResources().getDimension(
                    R.dimen.card_elevation));
            holder.rootLayout.setCardElevation(holder.rootLayout.getContext().getResources().getDimension(
                    R.dimen.card_radius));
            holder.rootLayout.setUseCompatPadding(false);

            String imageTitleLink = "";
            if(getShowStudentAnswers() > 0){
                imageTitleLink = getStudentImageLink();
            }else{
                if(getMarksSet() > 0){
                    imageTitleLink = getTeacherImageLink();
                }else{
                    imageTitleLink = getStudentImageLink();
                }
            }

            if (imageTitleLink != null) {
                if (imageTitleLink.endsWith("gif")) {
                    Glide.with(holder.itemView.getContext())
                            .load(imageTitleLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewImage);
                } else {
                    Glide.with(holder.itemView.getContext())
                            .asBitmap()
                            .load(imageTitleLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(holder.imageViewImage.getContext()).clear(
                        holder.imageViewImage.getRootView());
                // remove the placeholder (optional); read comments below
                holder.imageViewImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            if(getMarksSet() > 0){
                holder.textViewMarks.setVisibility(View.VISIBLE);
                holder.textViewMarks.setText("Marks - "+getMarks());
                holder.textViewMarks.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewMarks.setTextColor(ContextCompat.getColor(holder.textViewMarks.getContext(),
                        ColorProvider.ColorPrimaryText()));
            }else{
                if(USER_ACCOUNT_TYPE.equalsIgnoreCase("main")){
                    holder.textViewMarks.setVisibility(View.VISIBLE);
                    holder.textViewMarks.setText("Marks not set");
                    holder.textViewMarks.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewMarks.setTextColor(ContextCompat.getColor(holder.textViewMarks.getContext(),
                            R.color.ColorWhite));
                    holder.textViewMarks.setBackgroundColor(ContextCompat.getColor(holder.textViewMarks.getContext(),
                            R.color.ColorWarning));
                }else{
                    holder.textViewMarks.setVisibility(View.GONE);
                }

            }

            if(getCanAdd() > 0){
                if(USER_ACCOUNT_TYPE.equalsIgnoreCase("main")){
                    holder.imageViewDelete.setVisibility(View.GONE);
                    holder.imageViewDelete.setEnabled(false);
                }else{
                    holder.imageViewDelete.setVisibility(View.VISIBLE);
                    holder.imageViewDelete.setEnabled(true);
                }
            }else{
                holder.imageViewDelete.setVisibility(View.GONE);
                holder.imageViewDelete.setEnabled(false);
            }

            final String finalImageTitleLink = imageTitleLink;
            holder.squareLayoutImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(USER_ACCOUNT_TYPE.equalsIgnoreCase("main")){
                        Intent launchNewIntent = new Intent(view.getContext(), AnswerImageEditorActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("exam_practice_student_submission_image_id", getExamPracticeStudentSubmissionImageId());
                        launchNewIntent.putExtra("exam_practice_result_id", getExamPracticeResultId());
                        launchNewIntent.putExtra("image_link", getStudentImageLink());
                        launchNewIntent.putExtra("marks_set", getMarksSet());
                        launchNewIntent.putExtra("marks", getMarks());
                        view.getContext().startActivity(launchNewIntent);
                    }else{
                        Bundle bundle = new Bundle();
                        bundle.putSerializable("image", finalImageTitleLink);
                        bundle.putString("name", "Marks - "+getMarks());
                        bundle.putString("date", "");

                        ExamPracticeListOfStudentAnswersActivity examPracticeListOfStudentAnswersActivity = (ExamPracticeListOfStudentAnswersActivity) view.getContext();
                        FragmentTransaction ft = examPracticeListOfStudentAnswersActivity.getSupportFragmentManager().beginTransaction();
                        SingleImageDialogFragment newFragment = SingleImageDialogFragment.newInstance();
                        newFragment.setArguments(bundle);
                        newFragment.show(ft, "slideshow");
                    }
                }
            });

            final ParentViewHolder parentViewHolder = holder;
            holder.imageViewDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    parentViewHolder.progressBar.setVisibility(View.VISIBLE);
                    parentViewHolder.progressBar.animate();
                    parentViewHolder.imageViewDelete.setEnabled(false);
                    snackbar.dismiss();
                    setSnackbar(getCoordinatorLayout(), "Removing chapter. Please wait !", "info");

                    String url = URL_API + EXAMS_REMOVE_STUDENT_ANSWER_IMAGE_PRACTICE_EXAM;
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    if (IS_COMPRESSED > 0) {
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response EXAMS_REMOVE_STUDENT_ANSWER_IMAGE_PRACTICE_EXAM " + response);
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, result;
                                String errorMessage;
                                parentViewHolder.imageViewDelete.setEnabled(true);
                                parentViewHolder.progressBar.setVisibility(View.GONE);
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
                                            setSnackbar(getCoordinatorLayout(), "Chapter removed", "info");

                                            adapter.removeItem(parentViewHolder.getAdapterPosition(), payloads);
                                            adapter.notifyItemRangeChanged(parentViewHolder.getAdapterPosition(),
                                                    adapter.getItemCount());
                                            adapter.notifyDataSetChanged();
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                        }
                                    }
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "Unable to remove chapter. Please try again", "alert");
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                parentViewHolder.imageViewDelete.setEnabled(true);
                                snackbar.dismiss();
                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                setSnackbar(getCoordinatorLayout(), "Unable to remove chapter. Please try again", "alert");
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

                                params.put("exam_practice_student_submission_image_id", String.valueOf(getExamPracticeStudentSubmissionImageId()));
                                Log.d(TAG, "exam_practice_student_submission_image_id " + String.valueOf(getExamPracticeStudentSubmissionImageId()));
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

                        MySingleton.getInstance(parentViewHolder.imageViewDelete.getContext()).addToRequestQueue(gZipRequest);
                    } else {
                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response EXAMS_REMOVE_STUDENT_ANSWER_IMAGE_PRACTICE_EXAM " + response);
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, result;
                                String errorMessage;
                                parentViewHolder.imageViewDelete.setEnabled(true);
                                parentViewHolder.progressBar.setVisibility(View.GONE);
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
                                            setSnackbar(getCoordinatorLayout(), "Chapter removed", "info");

                                            adapter.removeItem(parentViewHolder.getAdapterPosition(), payloads);
                                            adapter.notifyItemRangeChanged(parentViewHolder.getAdapterPosition(),
                                                    adapter.getItemCount());
                                            adapter.notifyDataSetChanged();
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                        }
                                    }
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "Unable to remove chapter. Please try again", "alert");
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                parentViewHolder.imageViewDelete.setEnabled(true);
                                snackbar.dismiss();
                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                setSnackbar(getCoordinatorLayout(), "Unable to remove chapter. Please try again", "alert");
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

                                params.put("exam_practice_student_submission_image_id", String.valueOf(getExamPracticeStudentSubmissionImageId()));
                                Log.d(TAG, "exam_practice_student_submission_image_id " + String.valueOf(getExamPracticeStudentSubmissionImageId()));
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

                        MySingleton.getInstance(parentViewHolder.imageViewDelete.getContext()).addToRequestQueue(stringRequest);
                    }
                }
            });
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
        String name = "";
        if (getMarks() != null) {
            name = getMarks();
            Log.v(TAG, "filter called! " + getMarks().toLowerCase().trim().contains(constraint));
        }
        return (getMarks() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private CardView rootLayout;
        private SquareLayout squareLayoutImage;
        private ImageView imageViewImage, imageViewDelete;

        private TextView textViewMarks;
        private ProgressBar progressBar;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);
            this.rootLayout = view.findViewById(R.id.root_layout);

            this.squareLayoutImage = view.findViewById(R.id.square_layout_image);
            this.imageViewImage = view.findViewById(R.id.image_view_image);
            this.imageViewDelete = view.findViewById(R.id.image_view_delete);

            this.progressBar = view.findViewById(R.id.progress_bar);
            this.textViewMarks = view.findViewById(R.id.text_view_marks);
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
        return "FeesPaidSimpleItem[" + super.toString() + "]";
    }

}