package in.thinktek.aayaa.viewholder.examSection.list;

import static in.thinktek.aayaa.tools.AppConstants.EXAMS_REMOVE_QUESTION_PAPER_QUESTION;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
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
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuestionsOfQuestionPaperSubItem extends QuestionsOfQuestionPaperAbstractModelItem<QuestionsOfQuestionPaperSubItem.ChildViewHolder>
        implements ISectionable<QuestionsOfQuestionPaperSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = QuestionsOfQuestionPaperSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;
    private Snackbar snackbar;

    public QuestionsOfQuestionPaperSubItem(String id) {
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
        return R.layout.list_item_question_of_question_paper;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, final ChildViewHolder holder,
                               int position, final List<Object> payloads) {
        try {
            holder.cardViewRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources()
                    .getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources()
                    .getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.linearLayoutHeader.setVisibility(View.VISIBLE);

            holder.textViewChapter.setVisibility(View.VISIBLE);
            holder.textViewChapter.setText("Chapter - " + getChapterTitle());
            holder.textViewChapter.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewChapter.setTextColor(ContextCompat.getColor(holder.textViewChapter.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if(getQuestionPaperIsSet() > 0){
                holder.imageButtonDelete.setVisibility(View.GONE);
            }else{
                holder.imageButtonDelete.setVisibility(View.VISIBLE);
            }

            holder.imageButtonDelete.setBackgroundColor(ContextCompat.getColor(holder.imageButtonDelete.getContext(),
                    R.color.ColorRed));
            holder.imageButtonDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    holder.progressBar.setVisibility(View.VISIBLE);
                    holder.progressBar.animate();
                    if (snackbar != null) {
                        snackbar.dismiss();
                    }
                    setSnackbar(getCoordinatorLayout(), "Removing question from question paper. Please wait !"
                            , "info_long");

                    String url = URL_API + EXAMS_REMOVE_QUESTION_PAPER_QUESTION;
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    if (IS_COMPRESSED > 0) {
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response register " + response);
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error;
                                String errorMessage;
                                boolean result;
                                holder.progressBar.setVisibility(View.GONE);
                                snackbar.dismiss();
                                if (!response.isEmpty()) {
                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                    error = responseObjectModel.isError();
                                    errorMessage = responseObjectModel.getErrorMessage();
                                    result = responseObjectModel.getResponse();

                                    if (error) {
                                        setSnackbar(getCoordinatorLayout(), "Could'not remove question from question paper. Please try again !", "alert");
                                        Log.d(TAG, "Response Error " + errorMessage);
                                    } else {
                                        if (result) {
                                            setSnackbar(getCoordinatorLayout(), "Question removed ! Press generate to add new question", "confirm");
                                            adapter.removeItem(holder.getAdapterPosition(), payloads);
                                            adapter.notifyItemRangeChanged(holder.getAdapterPosition(), adapter.getItemCount());
                                            adapter.notifyDataSetChanged();
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), "Could'not remove question from question paper. Please try again !", "alert");
                                        }
                                    }
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                holder.progressBar.setVisibility(View.GONE);
                                snackbar.dismiss();
                                setSnackbar(getCoordinatorLayout(), "Could'not remove question from question paper. Please try again !", "alert");
                                Log.d(TAG, "Response Error " + error);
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

                                params.put("question_paper_question_id", String.valueOf(getQuestionPaperQuestionId()));

                                Log.d(TAG, "user_id " + USER_ID);
                                Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                Log.d(TAG, "question_paper_question_id " + String.valueOf(getQuestionPaperQuestionId()));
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
                                if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                                    /* Restart app maybe */
                                    throw error;
                                }
                            }
                        });
                        MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                    } else {
                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response register " + response);
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error;
                                String errorMessage;
                                boolean result;
                                holder.progressBar.setVisibility(View.GONE);
                                snackbar.dismiss();
                                if (!response.isEmpty()) {
                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                    error = responseObjectModel.isError();
                                    errorMessage = responseObjectModel.getErrorMessage();
                                    result = responseObjectModel.getResponse();

                                    if (error) {
                                        setSnackbar(getCoordinatorLayout(), "Could'not remove question from question paper. Please try again !", "alert");
                                        Log.d(TAG, "Response Error " + errorMessage);
                                    } else {
                                        if (result) {
                                            setSnackbar(getCoordinatorLayout(), "Question removed ! Press generate to add new question", "confirm");
                                            adapter.removeItem(holder.getAdapterPosition(), payloads);
                                            adapter.notifyItemRangeChanged(holder.getAdapterPosition(), adapter.getItemCount());
                                            adapter.notifyDataSetChanged();
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), "Could'not remove question from question paper. Please try again !", "alert");
                                        }
                                    }
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                holder.progressBar.setVisibility(View.GONE);
                                snackbar.dismiss();
                                setSnackbar(getCoordinatorLayout(), "Could'not remove question from question paper. Please try again !", "alert");
                                Log.d(TAG, "Response Error " + error);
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

                                params.put("question_paper_question_id", String.valueOf(getQuestionPaperQuestionId()));

                                Log.d(TAG, "user_id " + USER_ID);
                                Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                Log.d(TAG, "question_paper_question_id " + String.valueOf(getQuestionPaperQuestionId()));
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
                                if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                                    /* Restart app maybe */
                                    throw error;
                                }
                            }
                        });
                        MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                    }
                }
            });

            if(getIsMultipleChoice() > 0){
                holder.textViewIsMultipleChoice.setText("Is multiple choice - Yes");
            }else{
                holder.textViewIsMultipleChoice.setText("Is multiple choice - No");
            }
            holder.textViewIsMultipleChoice.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewIsMultipleChoice.setTextColor(ContextCompat.getColor(holder.textViewIsMultipleChoice.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if(getIsLocal() > 0){
                holder.textViewIsPublic.setText("Is local - Yes");
            }else{
                holder.textViewIsPublic.setText("Is local - No");
            }
            holder.textViewIsPublic.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewIsPublic.setTextColor(ContextCompat.getColor(holder.textViewIsPublic.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDifficulty.setText("Difficulty - "+String.valueOf(getDifficulty()));
            holder.textViewDifficulty.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDifficulty.setTextColor(ContextCompat.getColor(holder.textViewDifficulty.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewTimeNeeded.setText("Time needed - "+String.valueOf(getTimeNeeded())+" seconds");
            holder.textViewTimeNeeded.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTimeNeeded.setTextColor(ContextCompat.getColor(holder.textViewTimeNeeded.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewUsedCount.setText("Used count - "+String.valueOf(getUsedCount()));
            holder.textViewUsedCount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUsedCount.setTextColor(ContextCompat.getColor(holder.textViewUsedCount.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewSchoolUsedCount.setText("School used count - "+String.valueOf(getSchoolUsedCount()));
            holder.textViewSchoolUsedCount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSchoolUsedCount.setTextColor(ContextCompat.getColor(holder.textViewSchoolUsedCount.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if(getQuestionHasImage() > 0){
                holder.squareLayoutQuestionImage.setVisibility(View.VISIBLE);
                String questionImage = getQuestionImageLink();
                if (questionImage != null) {
                    if (questionImage.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(questionImage)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewQuestionImage);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(questionImage)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewQuestionImage);
                    }
                } else {
                    Glide.with(holder.imageViewQuestionImage.getContext()).clear(
                            holder.imageViewQuestionImage.getRootView());
                    holder.imageViewQuestionImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
            }else{
                holder.squareLayoutQuestionImage.setVisibility(View.GONE);
            }

            if(getAnswerHasImage() > 0){
                holder.squareLayoutAnswerImage.setVisibility(View.VISIBLE);
                String answerImage = getAnswerImageLink();
                if (answerImage != null) {
                    if (answerImage.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(answerImage)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewAnswerImage);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(answerImage)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewAnswerImage);
                    }
                } else {
                    Glide.with(holder.imageViewAnswerImage.getContext()).clear(
                            holder.imageViewAnswerImage.getRootView());
                    holder.imageViewAnswerImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
            }else{
                holder.squareLayoutAnswerImage.setVisibility(View.GONE);
            }

            if(getQuestionHasText() > 0){
                holder.textViewQuestionText.setText(getQuestionText());
                holder.textViewQuestionText.setVisibility(View.VISIBLE);
                holder.textViewQuestionText.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewQuestionText.setTextColor(ContextCompat.getColor(
                        holder.textViewQuestionText.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
            }else{
                holder.textViewQuestionText.setVisibility(View.GONE);
            }

            if(getAnswerHasText() > 0){
                holder.textViewAnswerText.setText(getAnswerText());
                holder.textViewAnswerText.setVisibility(View.VISIBLE);
                holder.textViewAnswerText.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewAnswerText.setTextColor(ContextCompat.getColor(
                        holder.textViewAnswerText.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
            }else{
                holder.textViewAnswerText.setVisibility(View.GONE);
            }

            if(getIsMultipleChoice() > 0){
                holder.linearLayoutMultipleChoice.setVisibility(View.VISIBLE);

                holder.checkBoxChoiceOne.setEnabled(false);
                holder.checkBoxChoiceOne.setText(getChoiceOneText());
                holder.checkBoxChoiceOne.setTextColor(ContextCompat.getColor(holder.checkBoxChoiceOne.getContext(),
                        ColorProvider.ColorSecondaryText()));
                holder.checkBoxChoiceOne.setTypeface(mTypefaceSubHeading);

                if(getChoiceOneIsAnswer() > 0){
                    holder.checkBoxChoiceOne.setChecked(true);
                }else{
                    holder.checkBoxChoiceOne.setChecked(false);
                }

                holder.checkBoxChoiceTwo.setEnabled(false);
                holder.checkBoxChoiceTwo.setText(getChoiceTwoText());
                holder.checkBoxChoiceTwo.setTextColor(ContextCompat.getColor(holder.checkBoxChoiceTwo.getContext(),
                        ColorProvider.ColorSecondaryText()));
                holder.checkBoxChoiceTwo.setTypeface(mTypefaceSubHeading);

                if(getChoiceTwoIsAnswer() > 0){
                    holder.checkBoxChoiceTwo.setChecked(true);
                }else{
                    holder.checkBoxChoiceTwo.setChecked(false);
                }

                if(getHasChoiceThree() > 0){
                    holder.checkBoxChoiceThree.setEnabled(false);
                    holder.checkBoxChoiceThree.setVisibility(View.VISIBLE);
                    holder.checkBoxChoiceThree.setText(getChoiceThreeText());
                    holder.checkBoxChoiceThree.setTextColor(ContextCompat.getColor(holder.checkBoxChoiceThree.getContext(),
                            ColorProvider.ColorSecondaryText()));
                    holder.checkBoxChoiceThree.setTypeface(mTypefaceSubHeading);

                    if(getChoiceThreeIsAnswer() > 0){
                        holder.checkBoxChoiceThree.setChecked(true);
                    }else{
                        holder.checkBoxChoiceThree.setChecked(false);
                    }
                }else{
                    holder.checkBoxChoiceThree.setVisibility(View.GONE);
                }


                if(getHasChoiceFour() > 0){
                    holder.checkBoxChoiceFour.setEnabled(false);
                    holder.checkBoxChoiceFour.setVisibility(View.VISIBLE);
                    holder.checkBoxChoiceFour.setText(getChoiceFourText());
                    holder.checkBoxChoiceFour.setTextColor(ContextCompat.getColor(holder.checkBoxChoiceFour.getContext(),
                            ColorProvider.ColorSecondaryText()));
                    holder.checkBoxChoiceFour.setTypeface(mTypefaceSubHeading);

                    if(getChoiceFourIsAnswer() > 0){
                        holder.checkBoxChoiceFour.setChecked(true);
                    }else{
                        holder.checkBoxChoiceFour.setChecked(false);
                    }
                }else{
                    holder.checkBoxChoiceFour.setVisibility(View.GONE);
                }
            }else{
                holder.linearLayoutMultipleChoice.setVisibility(View.GONE);
            }
        }

        // this will be highlighted
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getChapterTitle() != null && getChapterTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewChapter, getChapterTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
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

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout linearLayoutHeader;
        private ImageButton imageButtonDelete;
        private TextView textViewIsMultipleChoice, textViewIsPublic, textViewDifficulty,
                textViewTimeNeeded, textViewUsedCount, textViewSchoolUsedCount, textViewChapter;

        private CardView cardViewRootLayout;

        private TextView textViewQuestionText;
        private SquareLayout squareLayoutQuestionImage;
        private ImageView imageViewQuestionImage;
        private TextView textViewAnswerText;
        private SquareLayout squareLayoutAnswerImage;
        private ImageView imageViewAnswerImage;
        public Context mContext;

        private LinearLayout linearLayoutMultipleChoice;
        private CheckBox checkBoxChoiceOne;
        private CheckBox checkBoxChoiceTwo;
        private CheckBox checkBoxChoiceThree;
        private CheckBox checkBoxChoiceFour;
        private ProgressBar progressBar;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.linearLayoutHeader = view.findViewById(R.id.linear_layout_header);
            this.textViewChapter = view.findViewById(R.id.text_view_chapter);
            this.imageButtonDelete = view.findViewById(R.id.image_button_delete);

            this.textViewIsMultipleChoice = view.findViewById(R.id.text_view_is_multiple_choice);
            this.textViewIsPublic = view.findViewById(R.id.text_view_is_public);

            this.textViewDifficulty = view.findViewById(R.id.text_view_difficulty);
            this.textViewTimeNeeded = view.findViewById(R.id.text_view_time_needed);

            this.textViewUsedCount = view.findViewById(R.id.text_view_used_count);
            this.textViewSchoolUsedCount = view.findViewById(R.id.text_view_school_used_count);

            this.squareLayoutQuestionImage = view.findViewById(R.id.square_layout_question_image);
            this.imageViewQuestionImage = view.findViewById(R.id.image_view_question_image);
            this.textViewQuestionText = view.findViewById(R.id.text_view_question_text);

            this.squareLayoutAnswerImage = view.findViewById(R.id.square_layout_answer_image);
            this.imageViewAnswerImage = view.findViewById(R.id.image_view_answer_image);
            this.textViewAnswerText = view.findViewById(R.id.text_view_answer_text);

            this.linearLayoutMultipleChoice = view.findViewById(R.id.linear_layout_multiple_choice);
            this.checkBoxChoiceOne = view.findViewById(R.id.check_box_choice_one);
            this.checkBoxChoiceTwo = view.findViewById(R.id.check_box_choice_two);
            this.checkBoxChoiceThree = view.findViewById(R.id.check_box_choice_three);
            this.checkBoxChoiceFour = view.findViewById(R.id.check_box_choice_four);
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
        return "ClientReminderNotesSubItem[" + super.toString() + "]";
    }

}