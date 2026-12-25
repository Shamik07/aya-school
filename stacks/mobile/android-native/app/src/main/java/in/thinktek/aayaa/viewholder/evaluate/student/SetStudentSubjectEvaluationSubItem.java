package in.thinktek.aayaa.viewholder.evaluate.student;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.EXAM_COACH_EVALUATE_STUDENT_EXAM_COACH;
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
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Spinner;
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
import in.thinktek.aayaa.adapter.customSpinnerAdapter.CustomSpinnerStudentLevelAdapter;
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

public class SetStudentSubjectEvaluationSubItem extends SetStudentSubjectEvaluationAbstractModelItem<SetStudentSubjectEvaluationSubItem.ChildViewHolder>
        implements ISectionable<SetStudentSubjectEvaluationSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = SetStudentSubjectEvaluationSubItem.class.getSimpleName();
    private Snackbar snackbar;
    private int level[] = {0, 1, 2, 3, 4, 5};

    /**
     * The header of this item
     */
    private IHeader header;

    public SetStudentSubjectEvaluationSubItem(String id) {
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
        return R.layout.list_item_exam_coach_evaluate_list_of_students;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        // this will be highlighted
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getStudentUserName() != null && getStudentUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewStudentName, getStudentUserName(), adapter.getFilter(String.class),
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
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.textViewStudentName.setText(getStudentUserName());
            holder.textViewStudentName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewStudentName.setTextColor(ContextCompat.getColor(holder.textViewStudentName.getContext(),
                    ColorProvider.ColorPrimary(getStudentUserSubAccountType())));

            holder.textViewStudentRollNumber.setText(String.valueOf(getStudentRollNumber()));
            holder.textViewStudentRollNumber.setTextColor(ContextCompat.getColor(holder.textViewStudentName.getContext(),
                    R.color.ColorWhite));
            holder.textViewStudentRollNumber.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewStudentRollNumber.setBackgroundResource(CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE));

            holder.textViewStudentAverage.setText(String.valueOf(String.valueOf(getStudentAverage())));
            holder.textViewStudentAverage.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewStudentAverage.setBackgroundResource(CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE));
            holder.textViewStudentAverage.setTextColor(ContextCompat.getColor(holder.textViewStudentAverage.getContext(),
                    R.color.ColorWhite));

            CustomSpinnerStudentLevelAdapter customSpinnerStudentLevelAdapter = new CustomSpinnerStudentLevelAdapter(holder.itemView.getContext(),level);
            holder.spinnerExamCoachStudentList.setAdapter(customSpinnerStudentLevelAdapter);
            holder.spinnerExamCoachStudentList.setSelection(getStudentLevel());

            if(getAutoSet() > 0) {
                holder.imageViewExamCoachStudentList.setImageResource(R.drawable.ic_request_denied_24dp);
            }else{
                holder.imageViewExamCoachStudentList.setImageResource(R.drawable.ic_request_approved_24dp);
                Log.d(TAG, "getAutoSet is 0");
            }

            final ChildViewHolder childViewHolder = holder;

            holder.spinnerExamCoachStudentList.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                    int currentStudentLevel = getStudentLevel();
                    final int studentLevel = i;
                    if(studentLevel == currentStudentLevel) {
                        Log.d(TAG, "studentLevel == currentStudentLevel");
                    }else{
                        childViewHolder.spinnerExamCoachStudentList.setEnabled(false);
                        childViewHolder.progressBar.setVisibility(View.VISIBLE);
                        childViewHolder.progressBar.animate();
                        if(snackbar != null){
                            snackbar.dismiss();
                        }
                        setSnackbar(getCoordinatorLayout(),"Setting roll number "+getStudentRollNumber()+"'s evaluation. Please wait !", "info_long");

                        String url = URL_API + EXAM_COACH_EVALUATE_STUDENT_EXAM_COACH;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if(IS_COMPRESSED > 0){
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response EXAM_COACH_EVALUATE_STUDENT_EXAM_COACH " + response);

                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error;
                                    String errorMessage;
                                    boolean result;
                                    if(snackbar != null){
                                        snackbar.dismiss();
                                    }
                                    childViewHolder.progressBar.setVisibility(View.GONE);
                                    childViewHolder.spinnerExamCoachStudentList.setEnabled(true);
                                    if (!response.isEmpty()) {
                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                        error = responseObjectModel.isError();
                                        errorMessage = responseObjectModel.getErrorMessage();
                                        result = responseObjectModel.getResponse();

                                        if (error) {
                                            setSnackbar(getCoordinatorLayout(),"FAILED to set roll number "+getStudentRollNumber()+"'s evaluation. Please try again !", "alert");
                                            Log.d(TAG, "Response EXAM_COACH_EVALUATE_STUDENT_EXAM_COACH Error " + errorMessage);
                                        } else {
                                            if (result) {
                                                childViewHolder.imageViewExamCoachStudentList.setImageResource(R.drawable.ic_request_approved_24dp);
                                                childViewHolder.spinnerExamCoachStudentList.setSelection(studentLevel);

                                                setSnackbar(getCoordinatorLayout(),"Evaluated roll number "+getStudentRollNumber(), "confirm");
                                            } else {
                                                setSnackbar(getCoordinatorLayout(),"FAILED to set roll number "+getStudentRollNumber()+"'s evaluation. Please try again !", "alert");
                                            }
                                        }
                                    } else {
                                        setSnackbar(getCoordinatorLayout(),"FAILED to set roll number "+getStudentRollNumber()+"'s evaluation. Please try again !", "alert");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    if(snackbar != null){
                                        snackbar.dismiss();
                                    }
                                    childViewHolder.progressBar.setVisibility(View.GONE);
                                    childViewHolder.spinnerExamCoachStudentList.setEnabled(true);
                                    setSnackbar(getCoordinatorLayout(),"FAILED to set roll number "+getStudentRollNumber()+"'s evaluation. Please try again !", "alert");
                                    Log.d(TAG, "Response EXAM_COACH_EVALUATE_STUDENT_EXAM_COACH Error " + error);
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

                                    params.put("evaluate_student_id",String.valueOf(getEvaluateStudentId()));
                                    params.put("student_level",String.valueOf(studentLevel));
                                    Log.d(TAG, "evaluate_student_id " + String.valueOf(getEvaluateStudentId()));
                                    Log.d(TAG, "student_level " + String.valueOf(studentLevel));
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
                                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
                                        /* Restart app maybe */
                                        setSnackbar(getCoordinatorLayout(),"Something went wrong here ", "info");
                                        throw error;
                                    }
                                }
                            });

                            MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                        }else{
                            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response EXAM_COACH_EVALUATE_STUDENT_EXAM_COACH " + response);

                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error;
                                    String errorMessage;
                                    boolean result;
                                    if(snackbar != null){
                                        snackbar.dismiss();
                                    }
                                    childViewHolder.progressBar.setVisibility(View.GONE);
                                    childViewHolder.spinnerExamCoachStudentList.setEnabled(true);
                                    if (!response.isEmpty()) {
                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                        error = responseObjectModel.isError();
                                        errorMessage = responseObjectModel.getErrorMessage();
                                        result = responseObjectModel.getResponse();

                                        if (error) {
                                            setSnackbar(getCoordinatorLayout(),"FAILED to set roll number "+getStudentRollNumber()+"'s evaluation. Please try again !", "alert");
                                            Log.d(TAG, "Response EXAM_COACH_EVALUATE_STUDENT_EXAM_COACH Error " + errorMessage);
                                        } else {
                                            if (result) {
                                                childViewHolder.imageViewExamCoachStudentList.setImageResource(R.drawable.ic_request_approved_24dp);
                                                childViewHolder.spinnerExamCoachStudentList.setSelection(studentLevel);

                                                setSnackbar(getCoordinatorLayout(),"Evaluated roll number "+getStudentRollNumber(), "confirm");
                                            } else {
                                                setSnackbar(getCoordinatorLayout(),"FAILED to set roll number "+getStudentRollNumber()+"'s evaluation. Please try again !", "alert");
                                            }
                                        }
                                    } else {
                                        setSnackbar(getCoordinatorLayout(),"FAILED to set roll number "+getStudentRollNumber()+"'s evaluation. Please try again !", "alert");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    if(snackbar != null){
                                        snackbar.dismiss();
                                    }
                                    childViewHolder.progressBar.setVisibility(View.GONE);
                                    childViewHolder.spinnerExamCoachStudentList.setEnabled(true);
                                    setSnackbar(getCoordinatorLayout(),"FAILED to set roll number "+getStudentRollNumber()+"'s evaluation. Please try again !", "alert");
                                    Log.d(TAG, "Response EXAM_COACH_EVALUATE_STUDENT_EXAM_COACH Error " + error);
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

                                    params.put("evaluate_student_id",String.valueOf(getEvaluateStudentId()));
                                    params.put("student_level",String.valueOf(studentLevel));
                                    Log.d(TAG, "evaluate_student_id " + String.valueOf(getEvaluateStudentId()));
                                    Log.d(TAG, "student_level " + String.valueOf(studentLevel));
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
                                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                    if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
                                        /* Restart app maybe */
                                        setSnackbar(getCoordinatorLayout(),"Something went wrong here ", "info");
                                        throw error;
                                    }
                                }
                            });

                            MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                        }
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {
                }
            });

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            if (getStudentUserHasImage() > 0) {
                holder.relativeLayoutStudentPic.setVisibility(View.VISIBLE);
                holder.circleImageViewStudentPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutStudentAbb.setVisibility(View.GONE);
                holder.textViewStudentAbb.setVisibility(View.GONE);

                String imageLink = getStudentUserImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewStudentPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewStudentPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewStudentPic.getContext()).clear(
                            holder.circleImageViewStudentPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewStudentPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewStudentPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getStudentUserSubAccountType())));
                holder.circleImageViewStudentPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.relativeLayoutStudentPic.setVisibility(View.GONE);
                holder.circleImageViewStudentPic.setVisibility(View.GONE);

                holder.relativeLayoutStudentAbb.setVisibility(View.VISIBLE);
                holder.textViewStudentAbb.setVisibility(View.VISIBLE);

                holder.textViewStudentAbb.setText(getStudentUserAbb());
                holder.textViewStudentAbb.setTypeface(mTypefaceHeading);

                holder.relativeLayoutStudentAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutStudentAbb.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewStudentAbb.setBackground(ContextCompat.getDrawable(holder.textViewStudentAbb.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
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
    static final class ChildViewHolder extends ExpandableViewHolder {

        private TextView textViewStudentAbb, textViewStudentRollNumber, textViewStudentAverage, textViewStudentName;
        private LinearLayout rootLayout;
        private CircleImageView circleImageViewStudentPic;
        private RelativeLayout relativeLayoutStudentPic;
        private RelativeLayout relativeLayoutStudentAbb;
        private Spinner spinnerExamCoachStudentList;
        private ImageView imageViewExamCoachStudentList;
        public Context mContext;
        private View viewDivider;
        private ProgressBar progressBar;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.rootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutStudentPic = view.findViewById(R.id.relative_layout_image_view_user_pic);
            this.circleImageViewStudentPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutStudentAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewStudentAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewStudentRollNumber = view.findViewById(R.id.text_view_roll_number);

            this.textViewStudentAverage = view.findViewById(R.id.text_view_student_average);
            this.textViewStudentName = view.findViewById(R.id.text_view_student_name);

            this.spinnerExamCoachStudentList = view.findViewById(R.id.spinner);
            this.imageViewExamCoachStudentList = view.findViewById(R.id.image_view_level_set);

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