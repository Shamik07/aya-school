package in.thinktek.aayaa.viewholder.schoolUsers.student;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.SUBJECTS_ADD_REMOVE_STUDENT_SUBJECT;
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

public class StudentSubjectsSimpleItem extends StudentSubjectsAbstractModelItem<StudentSubjectsSimpleItem.ParentViewHolder>
        implements IFlexible<StudentSubjectsSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = StudentSubjectsSimpleItem.class.getSimpleName();
    private Snackbar snackbar;

    public StudentSubjectsSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public String toString() {
        return "StudentSubjectsSimpleItem[" + super.toString() + "]";
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_student_subject;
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
            if (filter != null) {
                if (getSubjectTitle() != null && getSubjectTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSelectName, getSubjectTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.rootLayout.setVisibility(getStudentSubjectsRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.textViewSelectName.setText(getSubjectTitle());
            holder.textViewSelectName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSelectName.setTextColor(ContextCompat.getColor(holder.textViewSelectName.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            if (getSubjectIsOptional() > 0) {
                holder.textViewIsOptional.setText("Is optional - Yes");
                holder.buttonRemove.setVisibility(View.VISIBLE);
            } else {
                holder.textViewIsOptional.setText("Is optional - No");
                holder.buttonRemove.setVisibility(View.GONE);
            }
            holder.textViewIsOptional.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewIsOptional.setTextColor(ContextCompat.getColor(holder.textViewIsOptional.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            if (getSubjectHasImage() > 0) {
                holder.circleImageViewSelectUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutCircleImageViewSelect.setVisibility(View.VISIBLE);
                holder.relativeLayoutOuterTextViewAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewAbb.setVisibility(View.GONE);
                holder.textViewSelectAbb.setVisibility(View.GONE);

                String imageLink = getSubjectImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSelectUserPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSelectUserPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewSelectUserPic.getContext()).clear(
                            holder.circleImageViewSelectUserPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewSelectUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewSelectUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewSelectUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewSelectUserPic.setVisibility(View.GONE);
                holder.relativeLayoutCircleImageViewSelect.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewAbb.setVisibility(View.VISIBLE);
                holder.textViewSelectAbb.setVisibility(View.VISIBLE);

                holder.textViewSelectAbb.setText(getSubjectAbb());
                holder.textViewSelectAbb.setTypeface(mTypefaceHeading);

                holder.relativeLayoutInnerTextViewAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewSelectAbb.setBackground(ContextCompat.getDrawable(holder.textViewSelectAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            holder.buttonRemove.setTypeface(mTypefaceHeading);
            if (getIsDeleted() > 0) {
                holder.buttonRemove.setBackgroundColor(ContextCompat.getColor(holder.buttonRemove.getContext(),
                        R.color.GuestColorAccent));
                holder.buttonRemove.setText("ADD");
            } else {
                holder.buttonRemove.setBackgroundColor(ContextCompat.getColor(holder.buttonRemove.getContext(),
                        R.color.ColorRed));
                holder.buttonRemove.setText("REMOVE");
            }

            final ParentViewHolder parentViewHolder = holder;
            holder.buttonRemove.setTextColor(ContextCompat.getColor(holder.buttonRemove.getContext(),
                    R.color.ColorWhite));
            holder.buttonRemove.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    parentViewHolder.progressBar.setVisibility(View.VISIBLE);
                    parentViewHolder.progressBar.animate();
                    parentViewHolder.buttonRemove.setEnabled(false);
                    if (snackbar != null) {
                        snackbar.dismiss();
                    }
                    if (getIsDeleted() > 0) {
                        setSnackbar(getCoordinatorLayout(), "Adding subject. Please wait !", "info");
                    } else {
                        setSnackbar(getCoordinatorLayout(), "Removing subject. Please wait !", "info");
                    }

                    String url = URL_API + SUBJECTS_ADD_REMOVE_STUDENT_SUBJECT;
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    if (IS_COMPRESSED > 0) {
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response SUBJECTS_ADD_REMOVE_STUDENT_SUBJECT " + response);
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
                                            if (getIsDeleted() > 0) {
                                                setSnackbar(getCoordinatorLayout(), "Subject added", "info");
                                                setIsDeleted(0);
                                            } else {
                                                adapter.removeItem(parentViewHolder.getAdapterPosition(), payloads);
                                                setSnackbar(getCoordinatorLayout(), "Subject removed", "info");
                                                setIsDeleted(1);
                                            }

                                            adapter.notifyItemRangeChanged(parentViewHolder.getAdapterPosition(), adapter.getItemCount());
                                            adapter.notifyDataSetChanged();
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                        }
                                    }
                                } else {
                                    if (getIsDeleted() > 0) {
                                        setSnackbar(getCoordinatorLayout(), "Unable to add subject. Please try again", "alert");
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Unable to remove subject. Please try again", "alert");
                                    }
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
                                if (getIsDeleted() > 0) {
                                    setSnackbar(getCoordinatorLayout(), "Unable to add subject. Please try again", "alert");
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "Unable to remove subject. Please try again", "alert");
                                }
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

                                params.put("subject_student_id", String.valueOf(getSubjectStudentId()));
                                Log.d(TAG, "subject_student_id " + String.valueOf(getSubjectStudentId()));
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
                                Log.d(TAG, "Response SUBJECTS_ADD_REMOVE_STUDENT_SUBJECT " + response);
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
                                            if (getIsDeleted() > 0) {
                                                setSnackbar(getCoordinatorLayout(), "Subject added", "info");
                                                setIsDeleted(0);
                                            } else {
                                                adapter.removeItem(parentViewHolder.getAdapterPosition(), payloads);
                                                setSnackbar(getCoordinatorLayout(), "Subject removed", "info");
                                                setIsDeleted(1);
                                            }

                                            adapter.notifyItemRangeChanged(parentViewHolder.getAdapterPosition(), adapter.getItemCount());
                                            adapter.notifyDataSetChanged();
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                        }
                                    }
                                } else {
                                    if (getIsDeleted() > 0) {
                                        setSnackbar(getCoordinatorLayout(), "Unable to add subject. Please try again", "alert");
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Unable to remove subject. Please try again", "alert");
                                    }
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
                                if (getIsDeleted() > 0) {
                                    setSnackbar(getCoordinatorLayout(), "Unable to add subject. Please try again", "alert");
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "Unable to remove subject. Please try again", "alert");
                                }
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

                                params.put("subject_student_id", String.valueOf(getSubjectStudentId()));
                                Log.d(TAG, "subject_student_id " + String.valueOf(getSubjectStudentId()));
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

        setStudentSubjectsAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getSubjectTitle() != null) {
            name = getSubjectTitle();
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

        private TextView textViewSelectName, textViewSelectAbb, textViewIsOptional;
        private CircleImageView circleImageViewSelectUserPic;
        private RelativeLayout relativeLayoutCircleImageViewSelect, relativeLayoutOuterTextViewAbb, relativeLayoutInnerTextViewAbb;
        private LinearLayout rootLayout;
        public Context mContext;
        private androidx.appcompat.widget.AppCompatButton buttonRemove;
        private View viewDivider;
        private ProgressBar progressBar;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.rootLayout = view.findViewById(R.id.root_layout_select);

            this.circleImageViewSelectUserPic = view.findViewById(R.id.circle_image_view_pic);
            this.relativeLayoutCircleImageViewSelect = view.findViewById(R.id.relative_layout_circle_image_view_pic);

            this.relativeLayoutOuterTextViewAbb = view.findViewById(R.id.relative_layout_text_view_abb);
            this.relativeLayoutInnerTextViewAbb = view.findViewById(R.id.relative_layout_inner_text_view_abb);
            this.textViewSelectAbb = view.findViewById(R.id.text_view_abb);

            this.textViewSelectName = view.findViewById(R.id.text_view_name);
            this.textViewIsOptional = view.findViewById(R.id.text_view_is_optional);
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