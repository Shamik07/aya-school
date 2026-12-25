package in.thinktek.aayaa.viewholder.vacancies;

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
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_CLOSE_VACANCY;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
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
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacanciesManageSubItem extends VacanciesManageAbstractModelItem<VacanciesManageSubItem.ChildViewHolder>
        implements ISectionable<VacanciesManageSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = VacanciesManageSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public VacanciesManageSubItem(String id) {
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
        return R.layout.list_item_vacancies_manage;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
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

            holder.textViewVacancyTitle.setText(getVacancyTitle());
            holder.textViewVacancyTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewVacancyTitle.setTextColor(ContextCompat.getColor(
                    holder.textViewVacancyTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));


            if (getVacancyHasImage() > 0) {
                holder.imageViewPicVacanciesNearMe.setVisibility(View.VISIBLE);
                holder.squareLayoutPicVacanciesNearMe.setVisibility(View.VISIBLE);

                String imageLink = getVacancyImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPicVacanciesNearMe);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPicVacanciesNearMe);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.imageViewPicVacanciesNearMe.getContext()).clear(
                            holder.imageViewPicVacanciesNearMe.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.imageViewPicVacanciesNearMe.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
            } else {
                holder.imageViewPicVacanciesNearMe.setVisibility(View.GONE);
                holder.squareLayoutPicVacanciesNearMe.setVisibility(View.GONE);
            }

            if (getVacancyCreatedByHasImage() > 0) {
                holder.circleImageViewSchoolPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewSchoolPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewSchoolAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewSchoolAbb.setVisibility(View.GONE);
                holder.textViewSchoolAbb.setVisibility(View.GONE);

                String imageLink = getVacancyCreatedByImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSchoolPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSchoolPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewSchoolPic.getContext()).clear(
                            holder.circleImageViewSchoolPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewSchoolPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewSchoolPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getVacancyCircleColor())));
                holder.circleImageViewSchoolPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewSchoolPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewSchoolPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewSchoolAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewSchoolAbb.setVisibility(View.VISIBLE);
                holder.textViewSchoolAbb.setVisibility(View.VISIBLE);

                holder.textViewSchoolAbb.setText(getVacancyCreatedByAbb());
                holder.textViewSchoolAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewSchoolAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewSchoolAbb.getContext(), CircleProvider.ColorDark(getVacancyCircleColor())));
                holder.textViewSchoolAbb.setBackground(ContextCompat.getDrawable(holder.textViewSchoolAbb.getContext(),
                        CircleProvider.ColorDark(getVacancyCircleColor())));
            }

            holder.textViewSchoolName.setText(getVacancyCreatedByName());
            holder.textViewSchoolName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSchoolName.setTextColor(ContextCompat.getColor(holder.textViewSchoolName.getContext(),
                    ColorProvider.ColorPrimary(getVacancyCircleColor())));


            holder.textViewForVacanciesNearMe.setText("For - " + getVacancyStreamCourseYearTag());
            holder.textViewForVacanciesNearMe.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewForVacanciesNearMe.setTextColor(ContextCompat.getColor(
                    holder.textViewForVacanciesNearMe.getContext(), ColorProvider.ColorPrimaryText()));

            holder.textViewSubjectVacanciesNearMe.setText("Subject - " + getVacancySubjectTitle());
            holder.textViewSubjectVacanciesNearMe.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSubjectVacanciesNearMe.setTextColor(ContextCompat.getColor(
                    holder.textViewSubjectVacanciesNearMe.getContext(), ColorProvider.ColorPrimaryText()));

            if (getIsClosed() > 0) {
                holder.textViewClosedDetails.setVisibility(View.VISIBLE);
                holder.textViewClosedDetails.setText("Closed - " + getVacancyDateClosed() + " by " + getVacancyClosedByName());
                holder.textViewClosedDetails.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewClosedDetails.setTextColor(ContextCompat.getColor(
                        holder.textViewClosedDetails.getContext(), ColorProvider.ColorPrimaryText()));
            } else {
                holder.textViewClosedDetails.setVisibility(View.GONE);
            }

            holder.textViewDurationVacanciesNearMe.setText(getVacancyExpTag());
            holder.textViewDurationVacanciesNearMe.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDurationVacanciesNearMe.setTextColor(ContextCompat.getColor(
                    holder.textViewDurationVacanciesNearMe.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewRepliesVacanciesNearMe.setText(getVacancyNumberOfApplicants() + " replies");
            holder.textViewRepliesVacanciesNearMe.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewRepliesVacanciesNearMe.setTextColor(ContextCompat.getColor(
                    holder.textViewRepliesVacanciesNearMe.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewSalaryRangeVacanciesNearMe.setText(getVacancySalaryTag());
            holder.textViewSalaryRangeVacanciesNearMe.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSalaryRangeVacanciesNearMe.setTextColor(ContextCompat.getColor(
                    holder.textViewSalaryRangeVacanciesNearMe.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfHoursVacanciesNearMe.setText(getVacancyNumberOfHours() + " hours");
            holder.textViewNumberOfHoursVacanciesNearMe.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfHoursVacanciesNearMe.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfHoursVacanciesNearMe.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewTimeRangeVacanciesNearMe.setText(getVacancyTimeTag());
            holder.textViewTimeRangeVacanciesNearMe.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTimeRangeVacanciesNearMe.setTextColor(ContextCompat.getColor(
                    holder.textViewTimeRangeVacanciesNearMe.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewDateCreatedVacanciesNearMe.setText("Posted " + getVacancyDateCreated());
            holder.textViewDateCreatedVacanciesNearMe.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateCreatedVacanciesNearMe.setTextColor(ContextCompat.getColor(
                    holder.textViewDateCreatedVacanciesNearMe.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewDescriptionVacanciesNearMe.setText(getVacancyDescription());
            holder.textViewDescriptionVacanciesNearMe.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescriptionVacanciesNearMe.setTextColor(ContextCompat.getColor(
                    holder.textViewDescriptionVacanciesNearMe.getContext(), ColorProvider.ColorSecondaryText()));

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("main")) {
                if (getIsClosed() > 0) {
                    holder.buttonVacancyStatus.setVisibility(View.GONE);
                } else {
                    holder.buttonVacancyStatus.setVisibility(View.VISIBLE);
                    holder.buttonVacancyStatus.setText("CLOSE");
                    holder.buttonVacancyStatus.setEnabled(true);
                    holder.buttonVacancyStatus.setTextColor(ContextCompat.getColor(
                            holder.buttonVacancyStatus.getContext(), R.color.ColorWhite));
                    holder.buttonVacancyStatus.setTypeface(AppConstants.mTypefaceHeading);
                    holder.buttonVacancyStatus.setBackgroundColor(ContextCompat.getColor(
                            holder.buttonVacancyStatus.getContext(), R.color.ColorRed));

                    holder.buttonVacancyStatus.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            final ProgressDialog progressDialog = new ProgressDialog(view.getContext());
                            progressDialog.setMessage("Closing ....");
                            progressDialog.setTitle("Close vacancy");
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            childViewHolder.buttonVacancyStatus.setEnabled(false);

                            String url = URL_API + VACANCY_CLOSE_VACANCY;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        childViewHolder.buttonVacancyStatus.setEnabled(true);
                                        Log.d(TAG, "Response VACANCY_CLOSE_VACANCY " + response);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            if (error) {
                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                result = responseObjectModel.getResponse();
                                                if (result) {
                                                    setSnackbar(getCoordinatorLayout(), "Vacancy has been closed", "info");
                                                    progressDialog.dismiss();
                                                    setIsClosed(1);
                                                    adapter.notifyDataSetChanged();
                                                } else {
                                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), "Unable to close vacancy. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        childViewHolder.buttonVacancyStatus.setEnabled(true);
                                        setSnackbar(getCoordinatorLayout(), "Unable to close vacancy. Please try again", "alert");
                                        progressDialog.dismiss();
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

                                        params.put("vacancy_id", String.valueOf(getVacancyId()));
                                        Log.d(TAG, "vacancy_id " + String.valueOf(getVacancyId()));
                                        return params;
                                    }
                                };

                                gZipRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Log.d(TAG, "getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_20_SECONDS;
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
                                        childViewHolder.buttonVacancyStatus.setEnabled(true);
                                        Log.d(TAG, "Response VACANCY_CLOSE_VACANCY " + response);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            if (error) {
                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                result = responseObjectModel.getResponse();
                                                if (result) {
                                                    setSnackbar(getCoordinatorLayout(), "Vacancy has been closed", "info");
                                                    progressDialog.dismiss();
                                                    setIsClosed(1);
                                                    adapter.notifyDataSetChanged();
                                                } else {
                                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), "Unable to close vacancy. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        childViewHolder.buttonVacancyStatus.setEnabled(true);
                                        setSnackbar(getCoordinatorLayout(), "Unable to close vacancy. Please try again", "alert");
                                        progressDialog.dismiss();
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

                                        params.put("vacancy_id", String.valueOf(getVacancyId()));
                                        Log.d(TAG, "vacancy_id " + String.valueOf(getVacancyId()));
                                        return params;
                                    }
                                };

                                stringRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Log.d(TAG, "getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_20_SECONDS;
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
                }
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getVacancyCreatedByName() != null && getVacancyCreatedByName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSchoolName, getVacancyCreatedByName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }

                if (getVacancySubjectTitle() != null && getVacancySubjectTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSubjectVacanciesNearMe, getVacancySubjectTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setVacanciesAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";
        if (getVacancyCreatedByName() != null) {
            name = getVacancyCreatedByName();
            Log.v(TAG, "filter called! " + getVacancyCreatedByName().toLowerCase().trim().contains(constraint));
        }

        String subjectTitle = "";
        if (getVacancySubjectTitle() != null) {
            subjectTitle = getVacancySubjectTitle();
            Log.v(TAG, "filter called! " + getVacancySubjectTitle().toLowerCase().trim().contains(constraint));
        }
        return (getVacancyCreatedByName() != null && name.toLowerCase().trim().contains(constraint)) ||
                (getVacancySubjectTitle() != null && subjectTitle.toLowerCase().trim().contains(constraint));
    }

    public void setSnackbar(final View coordinatorLayout, final String message, String type) {
        Snackbar snackbar;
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
    static final class ChildViewHolder extends ExpandableViewHolder {

        private TextView textViewDurationVacanciesNearMe,
                textViewRepliesVacanciesNearMe, textViewSalaryRangeVacanciesNearMe, textViewDescriptionVacanciesNearMe,
                textViewSubjectVacanciesNearMe, textViewNumberOfHoursVacanciesNearMe, textViewTimeRangeVacanciesNearMe,
                textViewForVacanciesNearMe, textViewDateCreatedVacanciesNearMe, textViewSchoolAbb,
                textViewSchoolName, textViewVacancyTitle, textViewClosedDetails;
        private LinearLayout linearLayoutMain;
        private CardView cardViewRootLayout;
        public Context mContext;
        private SquareLayout squareLayoutPicVacanciesNearMe;
        private ImageView imageViewPicVacanciesNearMe;
        private Button buttonVacancyStatus;
        private RelativeLayout relativeLayoutImageViewSchoolPic, relativeLayoutOuterTextViewSchoolAbb,
                relativeLayoutInnerTextViewSchoolAbb;
        private CircleImageView circleImageViewSchoolPic;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.squareLayoutPicVacanciesNearMe = view.findViewById(R.id.square_layout_pic_vacancies_near_me);
            this.imageViewPicVacanciesNearMe = view.findViewById(R.id.image_view_vacancies_near_me_pic);

            this.linearLayoutMain = view.findViewById(R.id.linear_layout_main);
            this.relativeLayoutImageViewSchoolPic = view.findViewById(R.id.relative_layout_image_view_school_pic);
            this.circleImageViewSchoolPic = view.findViewById(R.id.circle_image_view_school_pic);

            this.relativeLayoutOuterTextViewSchoolAbb = view.findViewById(R.id.relative_layout_outer_text_view_school_abb);
            this.relativeLayoutInnerTextViewSchoolAbb = view.findViewById(R.id.relative_layout_inner_text_view_school_abb);
            this.textViewSchoolAbb = view.findViewById(R.id.text_view_school_abb);

            this.textViewSchoolName = view.findViewById(R.id.text_view_school_name);
            this.textViewVacancyTitle = view.findViewById(R.id.text_view_title);

            this.textViewForVacanciesNearMe = view.findViewById(R.id.text_view_vacancy_for);
            this.textViewSubjectVacanciesNearMe = view.findViewById(R.id.text_view_vacancy_subject);
            this.textViewClosedDetails = view.findViewById(R.id.text_view_closed_details);

            this.textViewDurationVacanciesNearMe = view.findViewById(R.id.text_view_vacancy_exp);
            this.textViewRepliesVacanciesNearMe = view.findViewById(R.id.text_view_vacancy_replies);
            this.textViewSalaryRangeVacanciesNearMe = view.findViewById(R.id.text_view_vacancy_salary_range);
            this.textViewNumberOfHoursVacanciesNearMe = view.findViewById(R.id.text_view_number_of_hours);
            this.textViewTimeRangeVacanciesNearMe = view.findViewById(R.id.text_view_time_range);
            this.textViewDateCreatedVacanciesNearMe = view.findViewById(R.id.text_view_date_created);

            this.textViewDescriptionVacanciesNearMe = view.findViewById(R.id.text_view_vacancy_description);

            this.buttonVacancyStatus = view.findViewById(R.id.button_vacancy_status);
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
        return "VacanciesManageSubItem[" + super.toString() + "]";
    }

}