package in.thinktek.aayaa.viewholder.examSection.list.practice;

import static in.thinktek.aayaa.tools.AppConstants.EXAMS_REMOVE_CHAPTER_PRACTICE_EXAM;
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
import android.content.Intent;
import android.util.Log;
import android.view.View;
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
import in.thinktek.aayaa.ui.activity.createEditView.appStructure.CreateEditAppStructureChaptersActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamPracticeChaptersSimpleItem extends ExamPracticeChaptersAbstractModelItem<ExamPracticeChaptersSimpleItem.ParentViewHolder>
        implements IFlexible<ExamPracticeChaptersSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = ExamPracticeChaptersSimpleItem.class.getSimpleName();
    private Snackbar snackbar;
    
    public ExamPracticeChaptersSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_exam_practice_chapter;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, final List<Object> payloads) {
        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);

            holder.textViewChapterName.setText(getChapterTitle());
            holder.textViewChapterName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewChapterName.setTextColor(ContextCompat.getColor(holder.textViewChapterName.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewDescription.setText(getChapterDescription());
            holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewChapterNumber.setText(String.valueOf(getChapterNumber()));
            holder.textViewChapterNumber.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewChapterNumber.setTextColor(ContextCompat.getColor(
                    holder.textViewChapterNumber.getContext(), R.color.ColorWhite));
            holder.textViewChapterNumber.setBackground(ContextCompat.getDrawable(
                    holder.textViewChapterNumber.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            
            holder.circleImageViewChapterPic.setVisibility(View.GONE);
            holder.relativeLayoutImageViewChapterPic.setVisibility(View.GONE);

            holder.relativeLayoutOuterTextViewChapterAbb.setVisibility(View.VISIBLE);
            holder.relativeLayoutInnerTextViewChapterAbb.setVisibility(View.VISIBLE);
            holder.textViewChapterAbb.setVisibility(View.VISIBLE);

            holder.textViewChapterAbb.setText(getChapterNumber());
            holder.textViewChapterAbb.setTypeface(mTypefaceHeading);
            holder.relativeLayoutInnerTextViewChapterAbb.setBackground(ContextCompat.getDrawable(
                    holder.relativeLayoutInnerTextViewChapterAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            holder.textViewChapterAbb.setBackground(ContextCompat.getDrawable(holder.textViewChapterAbb.getContext(), 
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));

            if(getCanEdit() > 0){
                holder.buttonRemove.setVisibility(View.VISIBLE);
            }
            holder.buttonRemove.setTypeface(mTypefaceHeading);
            holder.buttonRemove.setBackgroundColor(ContextCompat.getColor(holder.buttonRemove.getContext(),
                    R.color.ColorRed));
            holder.buttonRemove.setText("REMOVE");

            final ParentViewHolder parentViewHolder = holder;
            holder.buttonRemove.setTextColor(ContextCompat.getColor(holder.buttonRemove.getContext(),
                    R.color.ColorWhite));
            holder.buttonRemove.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    parentViewHolder.progressBar.setVisibility(View.VISIBLE);
                    parentViewHolder.progressBar.animate();
                    parentViewHolder.buttonRemove.setEnabled(false);
                    snackbar.dismiss();
                    setSnackbar(getCoordinatorLayout(), "Removing chapter. Please wait !", "info");

                    String url = URL_API + EXAMS_REMOVE_CHAPTER_PRACTICE_EXAM;
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    if (IS_COMPRESSED > 0) {
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response EXAMS_REMOVE_CHAPTER_PRACTICE_EXAM " + response);
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, result;
                                String errorMessage;
                                parentViewHolder.buttonRemove.setEnabled(true);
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
                                parentViewHolder.buttonRemove.setEnabled(true);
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

                                params.put("exam_practice_chapter_id", String.valueOf(getExamPracticeChapterId()));
                                Log.d(TAG, "exam_practice_chapter_id " + String.valueOf(getExamPracticeChapterId()));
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
                                Log.d(TAG, "Response EXAMS_REMOVE_CHAPTER_PRACTICE_EXAM " + response);
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, result;
                                String errorMessage;
                                parentViewHolder.buttonRemove.setEnabled(true);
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
                                parentViewHolder.buttonRemove.setEnabled(true);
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

                                params.put("exam_practice_chapter_id", String.valueOf(getExamPracticeChapterId()));
                                Log.d(TAG, "exam_practice_chapter_id " + String.valueOf(getExamPracticeChapterId()));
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
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getChapterTitle() != null && getChapterTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewChapterName, getChapterTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditAppStructureChaptersActivity.class);
                launchNewIntent.putExtra("type", "edit");
                launchNewIntent.putExtra("activity_title", getChapterTitle());
                launchNewIntent.putExtra("chapter_id", getChapterId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";

        if (getChapterTitle() != null) {
            name = getChapterTitle();
            Log.v(TAG, "filter called! " + getChapterTitle().toLowerCase().trim().contains(constraint));
        }

        return (getChapterTitle() != null && name.toLowerCase().trim().contains(constraint));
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
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewChapterPic, relativeLayoutOuterTextViewChapterAbb,
                relativeLayoutInnerTextViewChapterAbb;
        private CircleImageView circleImageViewChapterPic;
        private TextView textViewChapterAbb, textViewChapterNumber, textViewChapterName, textViewDescription;
               
        private View viewDivider;
        private androidx.appcompat.widget.AppCompatButton buttonRemove;
        private ProgressBar progressBar;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewChapterPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_chapter_pic);
            this.circleImageViewChapterPic = (CircleImageView) view.findViewById(R.id.circle_image_view_chapter_pic);

            this.relativeLayoutOuterTextViewChapterAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_chapter_abb);
            this.relativeLayoutInnerTextViewChapterAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_chapter_abb);
            this.textViewChapterAbb = (TextView) view.findViewById(R.id.text_view_chapter_abb);
            this.textViewChapterNumber = (TextView) view.findViewById(R.id.text_view_chapter_number);

            this.textViewChapterName = (TextView) view.findViewById(R.id.text_view_chapter_name);
            this.textViewDescription = (TextView) view.findViewById(R.id.text_view_description);
            this.buttonRemove = view.findViewById(R.id.button_remove);

            this.progressBar = view.findViewById(R.id.progress_bar);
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

    @Override
    public String toString() {
        return "AlumniManagementYearSimpleItem[" + super.toString() + "]";
    }

}