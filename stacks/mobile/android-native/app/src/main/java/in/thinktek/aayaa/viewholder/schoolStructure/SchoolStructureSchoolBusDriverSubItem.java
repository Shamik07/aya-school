package in.thinktek.aayaa.viewholder.schoolStructure;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_BUS_ADD_REMOVE_SCHOOL_BUS_SCHOOL_DRIVER;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_5_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.Manifest;
import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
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
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewManageUsersStaffActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureSchoolBusDriverSubItem extends SchoolStructureSchoolBusDriverAbstractModelItem<SchoolStructureSchoolBusDriverSubItem.ChildViewHolder>
        implements ISectionable<SchoolStructureSchoolBusDriverSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = SchoolStructureSchoolBusDriverSubItem.class.getSimpleName();
    private Snackbar snackbar;

    private IHeader header;

    public SchoolStructureSchoolBusDriverSubItem(String id) {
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
        return R.layout.list_item_school_bus_students;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @SuppressWarnings("deprecation")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, final List<Object> payloads) {
        // this will be highlighted
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getStaffUserName() != null && getStaffUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewStaffName, getStaffUserName(), adapter.getFilter(String.class),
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
            final ChildViewHolder childViewHolder = holder;

            holder.linearLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.textViewStaffName.setText(getStaffUserName());
            holder.textViewStaffName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewStaffName.setTextColor(ContextCompat.getColor(holder.textViewStaffName.getContext(),
                    ColorProvider.ColorPrimary(getStaffUserSubAccountType())));

            holder.textViewStaffPhoneNumber.setText("Phone - " + getPhoneNumber());
            holder.textViewStaffPhoneNumber.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewStaffPhoneNumber.setTextColor(ContextCompat.getColor(holder.textViewClassDivision.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewClassDivision.setVisibility(View.GONE);

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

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

            switch (getEmployeeIsPresentToday()) {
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

            if (getStaffUserHasImage() > 0) {
                holder.circleImageViewSelectUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutCircleImageViewSelect.setVisibility(View.VISIBLE);
                holder.relativeLayoutOuterTextViewAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewAbb.setVisibility(View.GONE);
                holder.textViewSelectAbb.setVisibility(View.GONE);

                String imageLink = getStaffUserImageLink();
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
                        ColorProvider.ColorPrimary(getStaffUserSubAccountType())));
                holder.circleImageViewSelectUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewSelectUserPic.setVisibility(View.GONE);
                holder.relativeLayoutCircleImageViewSelect.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewAbb.setVisibility(View.VISIBLE);
                holder.textViewSelectAbb.setVisibility(View.VISIBLE);

                holder.textViewSelectAbb.setText(getStaffUserAbb());
                holder.textViewSelectAbb.setTypeface(mTypefaceHeading);

                holder.relativeLayoutInnerTextViewAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewAbb.getContext(), CircleProvider.ColorDark(getStaffUserSubAccountType())));
                holder.textViewSelectAbb.setBackground(ContextCompat.getDrawable(
                        holder.textViewSelectAbb.getContext(), CircleProvider.ColorDark(getStaffUserSubAccountType())));
            }

            holder.buttonRemove.setTypeface(mTypefaceHeading);
            holder.buttonRemove.setBackgroundColor(ContextCompat.getColor(holder.buttonRemove.getContext(), R.color.ColorRed));
            holder.buttonRemove.setTextColor(ContextCompat.getColor(holder.buttonRemove.getContext(), R.color.ColorWhite));
            holder.buttonRemove.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    childViewHolder.progressBar.setVisibility(View.VISIBLE);
                    childViewHolder.progressBar.animate();
                    childViewHolder.buttonRemove.setEnabled(false);
                    if (snackbar != null) {
                        snackbar.dismiss();
                    }
                    setSnackbar(getCoordinatorLayout(), "Removing bus driver. Please wait !", "info");
                    String url = URL_API + SCHOOL_BUS_ADD_REMOVE_SCHOOL_BUS_SCHOOL_DRIVER;
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    if (IS_COMPRESSED > 0) {
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response SCHOOL_BUS_ADD_REMOVE_SCHOOL_BUS_SCHOOL_DRIVER " + response);
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error;
                                String errorMessage;
                                childViewHolder.buttonRemove.setEnabled(true);
                                childViewHolder.progressBar.setVisibility(View.GONE);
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
                                        setSnackbar(getCoordinatorLayout(), "Bus driver removed", "info");
                                        adapter.removeItem(childViewHolder.getAdapterPosition(), payloads);
                                        adapter.notifyItemRangeChanged(childViewHolder.getAdapterPosition(),
                                                adapter.getItemCount());
                                        adapter.notifyDataSetChanged();
                                    }
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "Unable to remove bus driver. Please try again", "alert");
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                childViewHolder.buttonRemove.setEnabled(true);
                                if (snackbar != null) {
                                    snackbar.dismiss();
                                }
                                childViewHolder.progressBar.setVisibility(View.GONE);
                                setSnackbar(getCoordinatorLayout(), "Unable to remove bus driver. Please try again", "alert");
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
                                params.put("student_id", String.valueOf(getStaffId()));
                                Log.d(TAG, "student_id " + String.valueOf(getStaffId()));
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

                        MySingleton.getInstance(childViewHolder.buttonRemove.getContext()).addToRequestQueue(gZipRequest);
                    } else {
                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Log.d(TAG, "Response SCHOOL_BUS_ADD_REMOVE_SCHOOL_BUS_SCHOOL_DRIVER " + response);
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error;
                                String errorMessage;
                                childViewHolder.buttonRemove.setEnabled(true);
                                childViewHolder.progressBar.setVisibility(View.GONE);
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
                                        setSnackbar(getCoordinatorLayout(), "Bus driver removed", "info");
                                        adapter.removeItem(childViewHolder.getAdapterPosition(), payloads);
                                        adapter.notifyItemRangeChanged(childViewHolder.getAdapterPosition(),
                                                adapter.getItemCount());
                                        adapter.notifyDataSetChanged();
                                    }
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "Unable to remove bus driver. Please try again", "alert");
                                }
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                childViewHolder.buttonRemove.setEnabled(true);
                                if (snackbar != null) {
                                    snackbar.dismiss();
                                }
                                childViewHolder.progressBar.setVisibility(View.GONE);
                                setSnackbar(getCoordinatorLayout(), "Unable to remove bus driver. Please try again", "alert");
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
                                params.put("student_id", String.valueOf(getStaffId()));
                                Log.d(TAG, "student_id " + String.valueOf(getStaffId()));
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

                        MySingleton.getInstance(childViewHolder.buttonRemove.getContext()).addToRequestQueue(stringRequest);
                    }
                }
            });
        }


        holder.relativeLayoutCircleMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageUsersStaffActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("activity_title", getStaffUserName());
                launchNewIntent.putExtra("staff_id", getStaffId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        holder.linearLayoutContent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Uri call = Uri.parse("tel:" + getPhoneNumber());
                Intent surf = new Intent(Intent.ACTION_CALL, call);
                if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.CALL_PHONE)
                        != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    return;
                }
                view.getContext().startActivity(surf);
            }
        });

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";
        if (getStaffUserName() != null) {
            name = getStaffUserName();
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
    static final class ChildViewHolder extends ExpandableViewHolder {

        private TextView textViewStaffName, textViewStaffPhoneNumber, textViewClassDivision,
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

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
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

            this.textViewStaffName = view.findViewById(R.id.text_view_name);
            this.textViewStaffPhoneNumber = view.findViewById(R.id.text_view_address);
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

    @Override
    public String toString() {
        return "SchoolStructureSchoolBusDriverSubItem[" + super.toString() + "]";
    }

}