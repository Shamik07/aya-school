package in.thinktek.aayaa.viewholder.schoolStructure.schoolBus;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_BUS_ADD_REMOVE_SCHOOL_BUS_STUDENT;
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
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersStudentActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolBusStudentsSimpleItem extends SchoolBusStudentsAbstractModelItem<SchoolBusStudentsSimpleItem.ParentViewHolder>
        implements IFlexible<SchoolBusStudentsSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = SchoolBusStudentsSimpleItem.class.getSimpleName();
    private Snackbar snackbar;

    public SchoolBusStudentsSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public String toString() {
        return "SchoolBusStudentsSimpleItem[" + super.toString() + "]";
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_school_bus_students;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, final List<Object> payloads) {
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
            holder.linearLayoutRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayout.getVisibility() == View.VISIBLE) {
            final ParentViewHolder parentViewHolder = holder;

            holder.linearLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.textViewStudentName.setText(getStudentUserName());
            holder.textViewStudentName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewStudentName.setTextColor(ContextCompat.getColor(holder.textViewStudentName.getContext(),
                    ColorProvider.ColorPrimary(getStudentUserSubAccountType())));

            holder.textViewStudentAddress.setText(getStudentAddress());
            holder.textViewStudentAddress.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewStudentAddress.setTextColor(ContextCompat.getColor(holder.textViewClassDivision.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewClassDivision.setText("Class - " + getClassName() + ", Division - " + getDivisionName());
            holder.textViewClassDivision.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewClassDivision.setTextColor(ContextCompat.getColor(holder.textViewClassDivision.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            holder.imageViewUserOnline.setVisibility(View.VISIBLE);
            holder.textViewAttendance.setVisibility(View.VISIBLE);
            if (getIsOnline() > 0) {
                holder.imageViewUserOnline.setImageDrawable(ContextCompat.getDrawable(holder.imageViewUserOnline.getContext(),
                        R.drawable.circle_user_available));
            } else {
                holder.imageViewUserOnline.setImageDrawable(ContextCompat.getDrawable(holder.imageViewUserOnline.getContext(),
                        R.drawable.circle_user_not_available));
            }


            holder.textViewAttendance.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewAttendance.setTextColor(ContextCompat.getColor(holder.textViewAttendance.getContext(), R.color.ColorWhite));

            switch (getStudentAttendance()) {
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

            if (getStudentUserHasImage() > 0) {
                holder.circleImageViewSelectUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutCircleImageViewSelect.setVisibility(View.VISIBLE);
                holder.relativeLayoutOuterTextViewAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewAbb.setVisibility(View.GONE);
                holder.textViewSelectAbb.setVisibility(View.GONE);

                String imageLink = getStudentUserImageLink();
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

                holder.circleImageViewSelectUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getStudentUserSubAccountType())));
                holder.circleImageViewSelectUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewSelectUserPic.setVisibility(View.GONE);
                holder.relativeLayoutCircleImageViewSelect.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewAbb.setVisibility(View.VISIBLE);
                holder.textViewSelectAbb.setVisibility(View.VISIBLE);

                holder.textViewSelectAbb.setText(getStudentUserAbb());
                holder.textViewSelectAbb.setTypeface(mTypefaceHeading);

                holder.relativeLayoutInnerTextViewAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewAbb.getContext(), CircleProvider.ColorDark(getStudentUserSubAccountType())));
                holder.textViewSelectAbb.setBackground(ContextCompat.getDrawable(
                        holder.textViewSelectAbb.getContext(), CircleProvider.ColorDark(getStudentUserSubAccountType())));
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
                    setSnackbar(getCoordinatorLayout(), "Removing student. Please wait !", "info");
                    String url = URL_API + SCHOOL_BUS_ADD_REMOVE_SCHOOL_BUS_STUDENT;
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    if (IS_COMPRESSED > 0) {
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response SCHOOL_BUS_ADD_REMOVE_SCHOOL_BUS_STUDENT " + response);
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error;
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
                                        setSnackbar(getCoordinatorLayout(), "Student removed", "info");
                                        adapter.removeItem(parentViewHolder.getAdapterPosition(), payloads);
                                        adapter.notifyItemRangeChanged(parentViewHolder.getAdapterPosition(),
                                                adapter.getItemCount());
                                        adapter.notifyDataSetChanged();
                                    }
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "Unable to remove student. Please try again", "alert");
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
                                setSnackbar(getCoordinatorLayout(), "Unable to remove student. Please try again", "alert");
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

                                params.put("school_bus_id", String.valueOf(getSchoolBusId()));
                                Log.d(TAG, "school_bus_id " + String.valueOf(getSchoolBusId()));
                                params.put("student_id", String.valueOf(getStudentId()));
                                Log.d(TAG, "student_id " + String.valueOf(getStudentId()));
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
                                Log.d(TAG, "Response SCHOOL_BUS_ADD_REMOVE_SCHOOL_BUS_STUDENT " + response);
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error;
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
                                        setSnackbar(getCoordinatorLayout(), "Student removed", "info");
                                        adapter.removeItem(parentViewHolder.getAdapterPosition(), payloads);
                                        adapter.notifyItemRangeChanged(parentViewHolder.getAdapterPosition(), adapter.getItemCount());
                                        adapter.notifyDataSetChanged();
                                    }
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "Unable to remove student. Please try again", "alert");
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
                                setSnackbar(getCoordinatorLayout(), "Unable to remove student. Please try again", "alert");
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

                                params.put("school_bus_id", String.valueOf(getSchoolBusId()));
                                Log.d(TAG, "school_bus_id " + String.valueOf(getSchoolBusId()));
                                params.put("student_id", String.valueOf(getStudentId()));
                                Log.d(TAG, "student_id " + String.valueOf(getStudentId()));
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


        holder.relativeLayoutCircleMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersStudentActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("activity_title", getStudentUserName());
                launchNewIntent.putExtra("student_id", getStudentId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        holder.linearLayoutContent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersStudentActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("activity_title", getStudentUserName());
                launchNewIntent.putExtra("student_id", getStudentId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";
        if (getStudentUserName() != null) {
            name = getStudentUserName();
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

        private TextView textViewStudentName, textViewStudentAddress, textViewClassDivision,
                textViewSelectAbb, textViewAttendance;
        private CircleImageView circleImageViewSelectUserPic;
        private RelativeLayout relativeLayoutCircleImageViewSelect, relativeLayoutOuterTextViewAbb,
                relativeLayoutInnerTextViewAbb, relativeLayoutCircleMain;
        private LinearLayout linearLayoutRootLayout, linearLayoutContent;
        public Context mContext;
        private View viewDivider;
        private ImageView imageViewUserOnline;
        private androidx.appcompat.widget.AppCompatButton buttonRemove;
        private ProgressBar progressBar;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.linearLayoutRootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutCircleMain = view.findViewById(R.id.relative_layout_circle_main);

            this.circleImageViewSelectUserPic = view.findViewById(R.id.circle_image_view_pic);
            this.relativeLayoutCircleImageViewSelect = view.findViewById(R.id.relative_layout_circle_image_view_pic);

            this.relativeLayoutOuterTextViewAbb = view.findViewById(R.id.relative_layout_text_view_abb);
            this.relativeLayoutInnerTextViewAbb = view.findViewById(R.id.relative_layout_inner_text_view_abb);
            this.textViewSelectAbb = view.findViewById(R.id.text_view_abb);

            this.imageViewUserOnline = view.findViewById(R.id.image_view_user_online);

            this.linearLayoutContent = view.findViewById(R.id.linear_layout_content);

            this.textViewStudentName = view.findViewById(R.id.text_view_name);
            this.textViewStudentAddress = view.findViewById(R.id.text_view_address);
            this.textViewClassDivision = view.findViewById(R.id.text_view_class_division);
            this.textViewAttendance = view.findViewById(R.id.text_view_attendance);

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