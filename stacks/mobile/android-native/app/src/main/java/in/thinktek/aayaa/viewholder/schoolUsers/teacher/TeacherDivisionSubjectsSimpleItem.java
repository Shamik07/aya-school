package in.thinktek.aayaa.viewholder.schoolUsers.teacher;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_SMALL;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.TEACHER_ADD_REMOVE_SCHOOL_DIV_SUBJECT_TEACHER;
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

public class TeacherDivisionSubjectsSimpleItem extends TeacherDivisionSubjectsAbstractModelItem<TeacherDivisionSubjectsSimpleItem.ParentViewHolder>
        implements IFlexible<TeacherDivisionSubjectsSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = TeacherDivisionSubjectsSimpleItem.class.getSimpleName();
    private Snackbar snackbar;
    private String type = "update";

    public TeacherDivisionSubjectsSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public String toString() {
        return "TeacherDivisionSubjectsSimpleItem[" + super.toString() + "]";
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_teacher_division_subject;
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
            holder.rootLayout.setVisibility(getTeacherDivisionSubjectsRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            final ParentViewHolder parentViewHolder = holder;

            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.textViewDivision.setText(getDivisionName());
            holder.textViewDivision.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewDivision.setTextColor(ContextCompat.getColor(holder.textViewDivision.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewSubject.setText(getSubjectTitle());
            holder.textViewSubject.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSubject.setTextColor(ContextCompat.getColor(holder.textViewSubject.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getDivisionHasImage() > 0) {
                holder.circleImageViewDivisionPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutDivisionPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutOuterTextViewDivisionAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewDivisionAbb.setVisibility(View.GONE);
                holder.textViewDivisionAbb.setVisibility(View.GONE);

                String imageLink = getDivisionImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewDivisionPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewDivisionPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewDivisionPic.getContext()).clear(
                            holder.circleImageViewDivisionPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewDivisionPic.setImageResource(
                            R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewDivisionPic.setBorderColor(ContextCompat.getColor(
                        holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewDivisionPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewDivisionPic.setVisibility(View.GONE);
                holder.relativeLayoutDivisionPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewDivisionAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewDivisionAbb.setVisibility(View.VISIBLE);
                holder.textViewDivisionAbb.setVisibility(View.VISIBLE);

                holder.textViewDivisionAbb.setText(getDivisionAbb());
                holder.textViewDivisionAbb.setTypeface(mTypefaceHeading);

                holder.relativeLayoutInnerTextViewDivisionAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewDivisionAbb.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewDivisionAbb.setBackground(ContextCompat.getDrawable(
                        holder.textViewDivisionAbb.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            if (getSubjectHasImage() > 0) {
                holder.circleImageViewSubjectPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutSubjectPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutOuterTextViewSubjectAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewSubjectAbb.setVisibility(View.GONE);
                holder.textViewSubjectAbb.setVisibility(View.GONE);

                String imageLink = getSubjectImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSubjectPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSubjectPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewSubjectPic.getContext()).clear(
                            holder.circleImageViewSubjectPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewSubjectPic.setImageResource(
                            R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewSubjectPic.setBorderColor(ContextCompat.getColor(
                        holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewSubjectPic.setBorderWidth(CIRCLE_STROKE_SMALL);
            } else {
                holder.circleImageViewSubjectPic.setVisibility(View.GONE);
                holder.relativeLayoutSubjectPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewSubjectAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewSubjectAbb.setVisibility(View.VISIBLE);
                holder.textViewSubjectAbb.setVisibility(View.VISIBLE);

                holder.textViewSubjectAbb.setText(getSubjectAbb());
                holder.textViewSubjectAbb.setTypeface(mTypefaceHeading);

                holder.relativeLayoutInnerTextViewSubjectAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewSubjectAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewSubjectAbb.setBackground(ContextCompat.getDrawable(holder.textViewSubjectAbb.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            holder.buttonRemove.setTypeface(mTypefaceHeading);
            holder.buttonRemove.setBackgroundColor(ContextCompat.getColor(holder.buttonRemove.getContext(), R.color.ColorRed));
            holder.buttonRemove.setTextColor(ContextCompat.getColor(holder.buttonRemove.getContext(), R.color.ColorWhite));
            holder.buttonRemove.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    parentViewHolder.progressBar.setVisibility(View.VISIBLE);
                    parentViewHolder.progressBar.animate();
                    parentViewHolder.buttonRemove.setEnabled(false);
                    if (snackbar != null) {
                        snackbar.dismiss();
                    }
                    setSnackbar(getCoordinatorLayout(), "Removing division-subject. Please wait !", "info");
                    String url = URL_API + TEACHER_ADD_REMOVE_SCHOOL_DIV_SUBJECT_TEACHER;
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    if (IS_COMPRESSED > 0) {
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response TEACHER_ADD_REMOVE_SCHOOL_DIV_SUBJECT_TEACHER " + response);
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, result;
                                String errorMessage;
                                parentViewHolder.buttonRemove.setEnabled(true);
                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                if (!response.isEmpty()) {
                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                    error = responseObjectModel.isError();
                                    errorMessage = responseObjectModel.getErrorMessage();
                                    if (error) {
                                        setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                    } else {
                                        result = responseObjectModel.getResponse();
                                        if (result) {
                                            setSnackbar(getCoordinatorLayout(), "Division-Subject removed", "info");
                                            adapter.removeItem(parentViewHolder.getAdapterPosition(), payloads);
                                            adapter.notifyItemRangeChanged(parentViewHolder.getAdapterPosition(), adapter.getItemCount());
                                            adapter.notifyDataSetChanged();
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), "Unable to remove division-subject. Please try again", "alert");
                                        }
                                    }
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "Unable to remove division-subject. Please try again", "alert");
                                }

                                if (snackbar != null) {
                                    snackbar.dismiss();
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                parentViewHolder.buttonRemove.setEnabled(true);
                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                setSnackbar(getCoordinatorLayout(), "Unable to remove division-subject. Please try again", "alert");
                                error.printStackTrace();

                                if (snackbar != null) {
                                    snackbar.dismiss();
                                }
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

                                params.put("school_div_id", String.valueOf(getSchoolDivId()));
                                Log.d(TAG, "school_div_id " + String.valueOf(getSchoolDivId()));
                                params.put("subject_id", String.valueOf(getSubjectId()));
                                Log.d(TAG, "subject_id " + String.valueOf(getSubjectId()));
                                params.put("teacher_id", String.valueOf(getTeacherId()));
                                Log.d(TAG, "teacher_id " + String.valueOf(getTeacherId()));
                                params.put("type", type);
                                Log.d(TAG, "type " + type);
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
                                Log.d(TAG, "Response TEACHER_ADD_REMOVE_SCHOOL_DIV_SUBJECT_TEACHER " + response);
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, result;
                                String errorMessage;
                                parentViewHolder.buttonRemove.setEnabled(true);
                                parentViewHolder.progressBar.setVisibility(View.GONE);
                                if (!response.isEmpty()) {
                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                    error = responseObjectModel.isError();
                                    errorMessage = responseObjectModel.getErrorMessage();
                                    if (error) {
                                        setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                    } else {
                                        result = responseObjectModel.getResponse();
                                        if (result) {
                                            setSnackbar(getCoordinatorLayout(), "Division-Subject removed", "info");
                                            adapter.removeItem(parentViewHolder.getAdapterPosition(), payloads);
                                            adapter.notifyItemRangeChanged(parentViewHolder.getAdapterPosition(), adapter.getItemCount());
                                            adapter.notifyDataSetChanged();
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), "Unable to remove division-subject. Please try again", "alert");
                                        }
                                    }
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "Unable to remove division-subject. Please try again", "alert");
                                }
                                if (snackbar != null) {
                                    snackbar.dismiss();
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                if (snackbar != null) {
                                    snackbar.dismiss();
                                }
                                setSnackbar(getCoordinatorLayout(), "Unable to remove division-subject. Please try again", "alert");
                                parentViewHolder.progressBar.setVisibility(View.GONE);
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

                                params.put("school_div_id", String.valueOf(getSchoolDivId()));
                                Log.d(TAG, "school_div_id " + String.valueOf(getSchoolDivId()));
                                params.put("subject_id", String.valueOf(getSubjectId()));
                                Log.d(TAG, "subject_id " + String.valueOf(getSubjectId()));
                                params.put("teacher_id", String.valueOf(getTeacherId()));
                                Log.d(TAG, "teacher_id " + String.valueOf(getTeacherId()));
                                params.put("type", type);
                                Log.d(TAG, "type " + type);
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

        setTeacherDivisionSubjectsAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getDivisionName() != null) {
            name = getDivisionName();
            Log.v(TAG, "filter called! " + name.toLowerCase().trim().contains(constraint));
        }
        return (name != null && name.toLowerCase().trim().contains(constraint));
    }

    public void setSnackbar(final View coordinatorLayout, final String message, String type) {
        switch (type) {
            case "alert":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "info":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_SHORT)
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

        private TextView textViewDivision, textViewSubject, textViewDivisionAbb, textViewSubjectAbb;
        private CircleImageView circleImageViewDivisionPic, circleImageViewSubjectPic;
        private RelativeLayout relativeLayoutDivisionPic, relativeLayoutOuterTextViewDivisionAbb,
                relativeLayoutInnerTextViewDivisionAbb, relativeLayoutSubjectPic,
                relativeLayoutOuterTextViewSubjectAbb, relativeLayoutInnerTextViewSubjectAbb;
        private LinearLayout rootLayout;
        public Context mContext;
        private androidx.appcompat.widget.AppCompatButton buttonRemove;
        private View viewDivider;
        private ProgressBar progressBar;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.rootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutDivisionPic = view.findViewById(R.id.relative_layout_division_pic);
            this.circleImageViewDivisionPic = view.findViewById(R.id.circle_image_view_division_pic);

            this.relativeLayoutOuterTextViewDivisionAbb = view.findViewById(R.id.relative_layout_outer_text_view_division_abb);
            this.relativeLayoutInnerTextViewDivisionAbb = view.findViewById(R.id.relative_layout_inner_text_view_division_abb);
            this.textViewDivisionAbb = view.findViewById(R.id.text_view_division_abb);

            this.relativeLayoutSubjectPic = view.findViewById(R.id.relative_layout_image_view_subject_pic);
            this.circleImageViewSubjectPic = view.findViewById(R.id.circle_image_view_subject_pic);

            this.relativeLayoutOuterTextViewSubjectAbb = view.findViewById(R.id.relative_layout_outer_text_view_subject_abb);
            this.relativeLayoutInnerTextViewSubjectAbb = view.findViewById(R.id.relative_layout_inner_text_view_subject_abb);
            this.textViewSubjectAbb = view.findViewById(R.id.text_view_subject_abb);

            this.textViewDivision = view.findViewById(R.id.text_view_division);
            this.textViewSubject = view.findViewById(R.id.text_view_subject);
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
}