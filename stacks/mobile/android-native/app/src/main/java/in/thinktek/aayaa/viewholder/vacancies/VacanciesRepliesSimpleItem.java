package in.thinktek.aayaa.viewholder.vacancies;

import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_HAS_JOB_PROFILE;
import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_HAS_RESUME;
import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_JOB_PROFILE_ID;
import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_RESUME_LINK;
import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_REJECT_CANDIDATE;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_SHORTLIST_CANDIDATE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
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
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.ui.activity.viewpager.CandidateProfileActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacanciesRepliesSimpleItem extends VacanciesRepliesAbstractModelItem<VacanciesRepliesSimpleItem.ParentViewHolder>
        implements IFlexible<VacanciesRepliesSimpleItem.ParentViewHolder>, IFilterable<String>{
    public static final String TAG = VacanciesRepliesSimpleItem.class.getSimpleName();

    public VacanciesRepliesSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_vacancies_replies;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               final int position, List<Object> payloads) {
            try {
                holder.cardViewRootLayout.setVisibility(getRootLayout());
            } catch (Exception e) {
                Log.d(TAG, "Unable to set UI");
            }

            if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
                holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                        holder.cardViewRootLayout.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(
                        R.dimen.card_elevation));
                holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(
                        R.dimen.card_radius));
                holder.cardViewRootLayout.setUseCompatPadding(false);

                holder.cardViewRootLayout.setVisibility(View.VISIBLE);
                
                holder.textViewUserName.setText(getUserName());
                holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewWorkExperienceVacancy.setText("Teaching exp - " + getTeachingExperience() + " years");
                holder.textViewWorkExperienceVacancy.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewWorkExperienceVacancy.setTextColor(ContextCompat.getColor(
                        holder.textViewWorkExperienceVacancy.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewSubjectExperience.setText("Subject exp - " + getSubjectExpYears() + " years");
                holder.textViewSubjectExperience.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewSubjectExperience.setTextColor(ContextCompat.getColor(
                        holder.textViewSubjectExperience.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewQualificationVacancy.setText(getHighestQualification());
                holder.textViewQualificationVacancy.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewQualificationVacancy.setTextColor(ContextCompat.getColor(
                        holder.textViewQualificationVacancy.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewCurrentlyWorkingAtVacancy.setText(getCandidateLastJob());
                holder.textViewCurrentlyWorkingAtVacancy.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewCurrentlyWorkingAtVacancy.setTextColor(ContextCompat.getColor(
                        holder.textViewCurrentlyWorkingAtVacancy.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewDateOfBirth.setText(getDateOfBirth());
                holder.textViewDateOfBirth.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDateOfBirth.setTextColor(ContextCompat.getColor(holder.textViewDateOfBirth.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewAgeVacancy.setText(getAge() + " years old");
                holder.textViewAgeVacancy.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewAgeVacancy.setTextColor(ContextCompat.getColor(holder.textViewAgeVacancy.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewBioVacancy.setText(getBio());
                holder.textViewBioVacancy.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewBioVacancy.setTextColor(ContextCompat.getColor(holder.textViewBioVacancy.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewApplyingForPostVacancy.setText("Applying for the post of - " + getSubjectName() + " teacher");
                holder.textViewApplyingForPostVacancy.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewApplyingForPostVacancy.setTextColor(ContextCompat.getColor(holder.textViewApplyingForPostVacancy.getContext(),
                        ColorProvider.ColorPrimaryText()));
                
                if (getHasReviews() > 0) {
                    holder.imageViewPicFavorite.setVisibility(View.VISIBLE);
                } else {
                    holder.imageViewPicFavorite.setVisibility(View.GONE);
                }

                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);

                String imageLink = getUserPic();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewUserPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewUserPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewUserPic.getContext()).clear(
                            holder.circleImageViewUserPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary("Guest")));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);

                holder.buttonApplicationRejectVacancy.setText("Reject");
                holder.buttonApplicationRejectVacancy.setTypeface(AppConstants.mTypefaceHeading);
                holder.buttonApplicationRejectVacancy.setBackgroundColor(ContextCompat.getColor(
                        holder.buttonApplicationRejectVacancy.getContext(),
                        R.color.ColorRed));
                holder.buttonApplicationRejectVacancy.setTextColor(ContextCompat.getColor(
                        holder.buttonApplicationRejectVacancy.getContext(),
                        R.color.ColorWhite));
                holder.buttonApplicationRejectVacancy.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(final View view) {
                        // VOLLEY CODE FOR REJECTION
                        setSnackbar(getCoordinatorLayout(), "Rejecting candidate ... ", "info");
                        
                        final ProgressDialog progressDialog;
                        progressDialog = new ProgressDialog(view.getContext());
                        progressDialog.setMessage("Rejecting candidate ....");
                        progressDialog.setTitle("Candidate rejection");
                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                        progressDialog.show();
                        
                        String url = URL_API + VACANCY_REJECT_CANDIDATE;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if (IS_COMPRESSED > 0) {
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response buttonApplicationRejectVacancy " + response);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    ResponseObjectModel responseObjectModel;
                                    boolean error,result;
                                    String errorMessage;
                                    progressDialog.dismiss();

                                    responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                    error = responseObjectModel.isError();
                                    errorMessage = responseObjectModel.getErrorMessage();

                                    if (error) {
                                        setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                    } else {
                                        result = responseObjectModel.getResponse();
                                        if(result){
                                            setSnackbar(getCoordinatorLayout(), "Candidate has been rejected", "confirm");
                                            adapter.removeItem(getVacanciesAdapterPosition());
                                            adapter.notifyDataSetChanged();
                                        }else{
                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                        }
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {

                                    setSnackbar(getCoordinatorLayout(), "Could not reject the candidate. Please Try again", "alert");
                                    // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
                                    error.printStackTrace();
                                    progressDialog.dismiss();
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

                                    params.put("vacancy_reply_id", String.valueOf(getVacanciesReplyId()));

                                    Log.d(TAG, "user_id " + USER_ID);
                                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                    Log.d(TAG, "vacancy_reply_id " + String.valueOf(getVacanciesReplyId()));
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
                                    Log.d(TAG, "Response buttonApplicationRejectVacancy " + response);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    ResponseObjectModel responseObjectModel;
                                    boolean error,result;
                                    String errorMessage;
                                    progressDialog.dismiss();

                                    responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                    error = responseObjectModel.isError();
                                    errorMessage = responseObjectModel.getErrorMessage();

                                    if (error) {
                                        setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                    } else {
                                        result = responseObjectModel.getResponse();
                                        if(result){
                                            setSnackbar(getCoordinatorLayout(), "Candidate has been rejected", "confirm");
                                            adapter.removeItem(getVacanciesAdapterPosition());
                                            adapter.notifyDataSetChanged();
                                        }else{
                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                        }
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {

                                    setSnackbar(getCoordinatorLayout(), "Could not reject the candidate. Please Try again", "alert");
                                    // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
                                    error.printStackTrace();
                                    progressDialog.dismiss();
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

                                    params.put("vacancy_reply_id", String.valueOf(getVacanciesReplyId()));

                                    Log.d(TAG, "user_id " + USER_ID);
                                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                    Log.d(TAG, "vacancy_reply_id " + String.valueOf(getVacanciesReplyId()));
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
                                        setSnackbar(getCoordinatorLayout(),"Something went wrong here ", "info");
                                        throw error;
                                    }
                                }
                            });
                            MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                        }
                    }
                });

                holder.buttonApplicationShortlistVacancy.setText("Shortlist");
                holder.buttonApplicationShortlistVacancy.setTypeface(AppConstants.mTypefaceHeading);
                holder.buttonApplicationShortlistVacancy.setBackgroundColor(ContextCompat.getColor(
                        holder.buttonApplicationShortlistVacancy.getContext(),
                        R.color.ColorWarning));
                holder.buttonApplicationShortlistVacancy.setTextColor(ContextCompat.getColor(
                        holder.buttonApplicationShortlistVacancy.getContext(), R.color.ColorWhite));
                holder.buttonApplicationShortlistVacancy.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        // VOLLEY CODE FOR SHORTLIST
                        final ProgressDialog progressDialog;
                        progressDialog = new ProgressDialog(view.getContext());
                        progressDialog.setMessage("Shortlisting candidate ....");
                        progressDialog.setTitle("Candidate shortlist");
                        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                        progressDialog.show();

                        setSnackbar(getCoordinatorLayout(), "Shortlisting candidate ... ", "info");
                        String url = URL_API + VACANCY_SHORTLIST_CANDIDATE;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if (IS_COMPRESSED > 0) {
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response buttonApplicationShortlistVacancy " + response);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    ResponseObjectModel responseObjectModel;
                                    boolean error, result;
                                    String errorMessage;
                                    progressDialog.dismiss();

                                    responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                    error = responseObjectModel.isError();
                                    errorMessage = responseObjectModel.getErrorMessage();

                                    if (error) {
                                        setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                    } else {
                                        result = responseObjectModel.getResponse();
                                        if (result) {
                                            setSnackbar(getCoordinatorLayout(), "Candidate has been shortlisted", "confirm");
                                            adapter.removeItem(position);
                                            adapter.notifyDataSetChanged();
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                        }
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    setSnackbar(getCoordinatorLayout(), "Could not shortlist the candidate. Please Try again", "alert");
                                    error.printStackTrace();
                                    progressDialog.dismiss();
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

                                    params.put("vacancy_reply_id", String.valueOf(getVacanciesReplyId()));

                                    Log.d(TAG, "user_id " + USER_ID);
                                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                    Log.d(TAG, "vacancy_reply_id " + String.valueOf(getVacanciesReplyId()));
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
                                    Log.d(TAG, "Response buttonApplicationShortlistVacancy " + response);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    ResponseObjectModel responseObjectModel;
                                    boolean error, result;
                                    String errorMessage;
                                    progressDialog.dismiss();

                                    responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                    error = responseObjectModel.isError();
                                    errorMessage = responseObjectModel.getErrorMessage();

                                    if (error) {
                                        setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                    } else {
                                        result = responseObjectModel.getResponse();
                                        if (result) {
                                            setSnackbar(getCoordinatorLayout(), "Candidate has been shortlisted", "confirm");
                                            adapter.removeItem(position);
                                            adapter.notifyDataSetChanged();
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                        }
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    setSnackbar(getCoordinatorLayout(), "Could not shortlist the candidate. Please Try again", "alert");
                                    error.printStackTrace();
                                    progressDialog.dismiss();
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

                                    params.put("vacancy_reply_id", String.valueOf(getVacanciesReplyId()));

                                    Log.d(TAG, "user_id " + USER_ID);
                                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                    Log.d(TAG, "vacancy_reply_id " + String.valueOf(getVacanciesReplyId()));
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

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    CANDIDATE_JOB_PROFILE_ID = getCandidateJobProfileId();
                    CANDIDATE_HAS_RESUME = getCandidateHasResume();
                    CANDIDATE_RESUME_LINK = getResumeLink();
                    CANDIDATE_USER_ID = getCandidateUserId();
                    CANDIDATE_HAS_JOB_PROFILE = 1;
                    Intent intentCandidateProfileActivity = new Intent(view.getContext(), CandidateProfileActivity.class);
                    intentCandidateProfileActivity.putExtra("activity_title", getUserName());
                    view.getContext().startActivity(intentCandidateProfileActivity);
                }
            });

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getUserName() != null && getUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewApplyingForPostVacancy, getUserName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
        
        setVacanciesAdapterPosition(holder.getAdapterPosition());
    }

    @Override

    public boolean filter(String constraint) {
        String name = "";
        if (getUserName() != null) {
            name = getUserName();
            Log.v(TAG, "filter called! " + getUserName().toLowerCase().trim().contains(constraint));
        }
        return (getUserName() != null && name.toLowerCase().trim().contains(constraint));
    }

    public void setSnackbar(final View coordinatorLayout, final String message, String type) {
        switch (type) {
            case "alert":
                Snackbar snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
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
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewUserName, textViewWorkExperienceVacancy, textViewQualificationVacancy, textViewCurrentlyWorkingAtVacancy;
        private TextView textViewDateOfBirth, textViewAgeVacancy, textViewBioVacancy, textViewApplyingForPostVacancy;
        private CardView cardViewRootLayout;
        private Button buttonApplicationRejectVacancy, buttonApplicationShortlistVacancy;
        public Context mContext;
        private CircleImageView circleImageViewUserPic;
        private ImageView imageViewPicFavorite;
        private TextView textViewSubjectExperience;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);
            this.imageViewPicFavorite = view.findViewById(R.id.image_view_favorite);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewWorkExperienceVacancy = view.findViewById(R.id.text_view_work_experience_vacancy);
            this.textViewSubjectExperience = view.findViewById(R.id.text_view_subject_experience_vacancy);

            this.textViewQualificationVacancy = view.findViewById(R.id.text_view_qualification_vacancy);

            this.textViewCurrentlyWorkingAtVacancy = view.findViewById(R.id.text_view_currently_working_at_vacancy);
            this.textViewDateOfBirth = view.findViewById(R.id.text_view_date_of_birth_vacancy);
            this.textViewAgeVacancy = view.findViewById(R.id.text_view_age_vacancy);
            this.textViewBioVacancy = view.findViewById(R.id.text_view_bio_vacancy);
            this.textViewApplyingForPostVacancy = view.findViewById(R.id.text_view_applying_for_post);

            this.buttonApplicationRejectVacancy = view.findViewById(R.id.button_application_reject_vacancy);
            this.buttonApplicationShortlistVacancy = view.findViewById(R.id.button_application_shortlist_vacancy);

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
        return "VacanciesRepliesSimpleItem[" + super.toString() + "]";
    }

}