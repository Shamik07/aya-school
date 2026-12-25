package in.thinktek.aayaa.ui.fragment.applications;


import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_HAS_JOB_PROFILE;
import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_JOB_PROFILE_ID;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.IS_VIEWING_CANDIDATE;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VACANCY_GET_INDIVIDUAL_JOB_PROFILE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.General.isOnline;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.Map;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.individual.IndividualJobProfileModel;
import in.thinktek.aayaa.model.individual.IndividualJobProfileObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.ui.activity.createEditView.applications.CreateEditApplicationBioActivity;

/**
 * A simple {@link Fragment} subclass.
 */
public class ApplicationsBioFragment extends Fragment{

    public static final String TAG = ApplicationsBioFragment.class.getSimpleName();

    public SwipeRefreshLayout swipeRefreshLayout;
    public View layout;
    public FloatingActionButton fab;
    private RelativeLayout relativeLayoutRootLayout;
    private CardView cardViewDetails;
    private LinearLayout linearLayoutDetails;
    private TextInputLayout textInputLayoutHighestQualification,textInputLayoutTeachingExperienceInYears,
            textInputLayoutDateOfBirth,textInputLayoutLastJob,textInputLayoutAboutYou;
    private EditText editTextHighestQualification,editTextTeachingExperienceInYears,editTextDateOfBirth,
    editTextLastJob,editTextAboutYou;
    private ProgressDialog progressDialog;
    private String highestQualification = "", dateOfBirth = "", lastJob = "", aboutYou = "";
    private int jobProfileId = 0,experienceInYears = 0;
    private SharedPreferences sharedPreferences;
    View coordinatorLayout;
    public Snackbar snackbar;

    public ApplicationsBioFragment() {
        // Required empty public constructor
    }
    
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        layout = inflater.inflate(R.layout.fragment_applications_bio, container, false);
        // Inflate the layout for this fragment

        relativeLayoutRootLayout = layout.findViewById(R.id.root_layout);
        cardViewDetails = layout.findViewById(R.id.card_view_details);
        linearLayoutDetails = layout.findViewById(R.id.linear_layout_details);
        swipeRefreshLayout = layout.findViewById(R.id.swipe_refresh_layout);

        coordinatorLayout = getActivity().findViewById(android.R.id.content);

        relativeLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorBackground()));
        cardViewDetails.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorCardBackground()));

        swipeRefreshLayout.setDistanceToTriggerSync(390);
        swipeRefreshLayout.setEnabled(true);
        swipeRefreshLayout.setProgressBackgroundColorSchemeResource(R.color.ColorBackground);
        swipeRefreshLayout.setColorSchemeResources(
                android.R.color.holo_purple, android.R.color.holo_blue_light,
                android.R.color.holo_green_light, android.R.color.holo_orange_light);

        textInputLayoutHighestQualification = layout.findViewById(R.id.text_input_layout_highest_qualification);
        textInputLayoutTeachingExperienceInYears = layout.findViewById(R.id.text_input_layout_teaching_experience_in_years);
        textInputLayoutDateOfBirth = layout.findViewById(R.id.text_input_layout_date_of_birth);
        textInputLayoutLastJob = layout.findViewById(R.id.text_input_layout_last_job);
        textInputLayoutAboutYou = layout.findViewById(R.id.text_input_layout_about_you);

        editTextHighestQualification = layout.findViewById(R.id.edit_text_highest_qualification);
        editTextTeachingExperienceInYears = layout.findViewById(R.id.edit_text_teaching_experience_in_years);
        editTextDateOfBirth = layout.findViewById(R.id.edit_text_date_of_birth);
        editTextLastJob = layout.findViewById(R.id.edit_text_last_job);
        editTextAboutYou = layout.findViewById(R.id.edit_text_about_you);

        editTextHighestQualification.setTextColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimaryText()));
        editTextTeachingExperienceInYears.setTextColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimaryText()));
        editTextDateOfBirth.setTextColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimaryText()));
        editTextLastJob.setTextColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimaryText()));
        editTextAboutYou.setTextColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorPrimaryText()));

        sharedPreferences = getActivity().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        if (settingTheme == 2) {
            textInputLayoutHighestQualification.setHint("");
            editTextHighestQualification.setHint("Highest qualification");
            editTextHighestQualification.setHintTextColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorSecondaryText()));

            textInputLayoutTeachingExperienceInYears.setHint("");
            editTextTeachingExperienceInYears.setHint("Teaching experience in years");
            editTextTeachingExperienceInYears.setHintTextColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorSecondaryText()));

            textInputLayoutDateOfBirth.setHint("");
            editTextDateOfBirth.setHint("Date of birth");
            editTextDateOfBirth.setHintTextColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorSecondaryText()));

            textInputLayoutLastJob.setHint("");
            editTextLastJob.setHint("Last job");
            editTextLastJob.setHintTextColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorSecondaryText()));

            textInputLayoutAboutYou.setHint("");
            editTextAboutYou.setHint("About you");
            editTextAboutYou.setHintTextColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorSecondaryText()));
        } else {
            editTextHighestQualification.setHint("");
            textInputLayoutHighestQualification.setHint("Highest qualification");

            editTextTeachingExperienceInYears.setHint("");
            textInputLayoutTeachingExperienceInYears.setHint("Teaching experience in years");

            editTextDateOfBirth.setHint("");
            textInputLayoutDateOfBirth.setHint("Date of birth");

            editTextLastJob.setHint("");
            textInputLayoutLastJob.setHint("Last job");

            editTextAboutYou.setHint("");
            textInputLayoutAboutYou.setHint("About you");
        }

        fab = layout.findViewById(R.id.fab_button_1);
        fab.setSize(FloatingActionButton.SIZE_MINI);
        fab.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        if(CANDIDATE_HAS_JOB_PROFILE > 0){
            fab.setImageResource(R.drawable.ic_edit_white_24dp);
            fab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(view.getContext(), CreateEditApplicationBioActivity.class);
                    intent.putExtra("type","update");
                    getActivity().overridePendingTransition(R.anim.open_next, R.anim.close_main);
                    startActivity(intent);
                }
            });
        }else{
            fab.setImageResource(R.drawable.ic_add_white_24dp);
            fab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(view.getContext(), CreateEditApplicationBioActivity.class);
                    intent.putExtra("type","create");
                    getActivity().overridePendingTransition(R.anim.open_next, R.anim.close_main);
                    startActivity(intent);
                }
            });
        }

        if(CANDIDATE_HAS_JOB_PROFILE > 0){
            swipeRefreshLayout.setRefreshing(true);
            fetchBio(swipeRefreshLayout.getContext());
        }

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                swipeRefreshLayout.setRefreshing(true);
                fetchBio(swipeRefreshLayout.getContext());
            }
        });

        setViews(getActivity());
        return layout;
    }

    private void fetchBio(Context mContext) {
        progressDialog = new ProgressDialog(mContext);
        progressDialog.setMessage("Downloading ....");
        progressDialog.setTitle("Fetching your job profile details");
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.show();

        final Context context = mContext;
        if (isOnline()) {
            String url = URL_API + VACANCY_GET_INDIVIDUAL_JOB_PROFILE;
            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
            final String key = "jsonIndividualJobProfile" +"_"+ USER_ID + "_" + String.valueOf(USER_PRIME_ID) + "_" +
                    String.valueOf(USER_ACCOUNT_ID) + "_" + USER_SUB_ACCOUNT_TYPE + "_" + VACANCY_GET_INDIVIDUAL_JOB_PROFILE + String.valueOf(jobProfileId);
            if(IS_COMPRESSED > 0){
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        swipeRefreshLayout.setRefreshing(false);
                        Log.d(TAG, "Response VACANCY_GET_INDIVIDUAL_JOB_PROFILE " + response);

                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error;
                        IndividualJobProfileModel individualJobProfileModel;

                        if (!response.isEmpty()) {
                            General.saveResponse(response, key, context);
                            IndividualJobProfileObjectModel individualJobProfileObjectModel = mGson.fromJson(response, IndividualJobProfileObjectModel.class);
                            error = individualJobProfileObjectModel.isError();
                            if (error) {
                                setSnackbar("Unable to get job profile details. Please try again", "info");
                                progressDialog.dismiss();
                            } else {
                                individualJobProfileModel = individualJobProfileObjectModel.getIndividualJobProfileModel();
                                if (individualJobProfileModel != null) {
                                    /*Set model variables and call setView*/
                                    jobProfileId = individualJobProfileModel.getJobProfileId();
                                    /*hasResume = individualJobProfileModel.getHasResume();
                                    resumeLink = individualJobProfileModel.getResumeLink();*/
                                    highestQualification = individualJobProfileModel.getHighestQualification();
                                    experienceInYears = individualJobProfileModel.getExp();
                                    lastJob = individualJobProfileModel.getLastJob();
                                    dateOfBirth = individualJobProfileModel.getDateOfBirth();
                                    aboutYou = individualJobProfileModel.getBio();
                                    /*age = individualJobProfileModel.getAge();*/

                                    setViews(context);
                                    progressDialog.dismiss();
                                } else {
                                    setSnackbar("Unable to get job profile details. Please try again", "info");
                                    progressDialog.dismiss();
                                }
                            }
                        } else {
                            setSnackbar("Unable to get job profile details. Please try again", "info");
                            progressDialog.dismiss();
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        swipeRefreshLayout.setRefreshing(false);
                        setSnackbar("Unable to get job profile details. Please try again", "info");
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

                        params.put("job_profile_id", String.valueOf(CANDIDATE_JOB_PROFILE_ID));
                        Log.d(TAG, "job_profile_id " + String.valueOf(CANDIDATE_JOB_PROFILE_ID));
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
                        if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                            /* Restart app maybe */
                            setSnackbar("Something went wrong here ", "info");
                            throw error;
                        }
                    }
                });

                MySingleton.getInstance(getActivity()).addToRequestQueue(gZipRequest);
            }else{
                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        swipeRefreshLayout.setRefreshing(false);
                        Log.d(TAG, "Response VACANCY_GET_INDIVIDUAL_JOB_PROFILE " + response);

                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error;
                        IndividualJobProfileModel individualJobProfileModel;

                        if (!response.isEmpty()) {
                            General.saveResponse(response, key, context);
                            IndividualJobProfileObjectModel individualJobProfileObjectModel = mGson.fromJson(response, IndividualJobProfileObjectModel.class);
                            error = individualJobProfileObjectModel.isError();
                            if (error) {
                                setSnackbar("Unable to get job profile details. Please try again", "info");
                                progressDialog.dismiss();
                            } else {
                                individualJobProfileModel = individualJobProfileObjectModel.getIndividualJobProfileModel();
                                if (individualJobProfileModel != null) {
                                    /*Set model variables and call setView*/
                                    jobProfileId = individualJobProfileModel.getJobProfileId();
                                    /*hasResume = individualJobProfileModel.getHasResume();
                                    resumeLink = individualJobProfileModel.getResumeLink();*/
                                    highestQualification = individualJobProfileModel.getHighestQualification();
                                    experienceInYears = individualJobProfileModel.getExp();
                                    lastJob = individualJobProfileModel.getLastJob();
                                    dateOfBirth = individualJobProfileModel.getDateOfBirth();
                                    aboutYou = individualJobProfileModel.getBio();
                                    /*age = individualJobProfileModel.getAge();*/

                                    setViews(context);
                                    progressDialog.dismiss();
                                } else {
                                    setSnackbar("Unable to get job profile details. Please try again", "info");
                                    progressDialog.dismiss();
                                }
                            }
                        } else {
                            setSnackbar("Unable to get job profile details. Please try again", "info");
                            progressDialog.dismiss();
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        swipeRefreshLayout.setRefreshing(false);
                        setSnackbar("Unable to get job profile details. Please try again", "info");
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

                        params.put("job_profile_id", String.valueOf(CANDIDATE_JOB_PROFILE_ID));
                        Log.d(TAG, "job_profile_id " + String.valueOf(CANDIDATE_JOB_PROFILE_ID));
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
                        if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                            /* Restart app maybe */
                            setSnackbar("Something went wrong here ", "info");
                            throw error;
                        }
                    }
                });

                MySingleton.getInstance(getActivity()).addToRequestQueue(stringRequest);
            }
        }else{
            setSnackbar("Please check your internet connection","alert");
        }
    }

    public void setViews(Context context) {
        if(IS_VIEWING_CANDIDATE){
            fab.hide();
        }else{
            fab.show();
        }

        textInputLayoutHighestQualification.setEnabled(false);
        textInputLayoutTeachingExperienceInYears.setEnabled(false);
        textInputLayoutDateOfBirth.setEnabled(false);
        textInputLayoutLastJob.setEnabled(false);
        textInputLayoutAboutYou.setEnabled(false);

        editTextHighestQualification.setEnabled(false);
        editTextTeachingExperienceInYears.setEnabled(false);
        editTextDateOfBirth.setEnabled(false);
        editTextLastJob.setEnabled(false);
        editTextAboutYou.setEnabled(false);

        if (!highestQualification.equalsIgnoreCase("")) {
            editTextHighestQualification.setText(highestQualification);
        }

        if (!String.valueOf(experienceInYears).equalsIgnoreCase("") && experienceInYears > 0) {
            editTextTeachingExperienceInYears.setText(String.valueOf(experienceInYears));
        }

        if (!dateOfBirth.equalsIgnoreCase("")) {
            editTextDateOfBirth.setText(dateOfBirth);
        }

        if (!lastJob.equalsIgnoreCase("")) {
            editTextLastJob.setText(lastJob);
        }

        if (!aboutYou.equalsIgnoreCase("")) {
            editTextAboutYou.setText(aboutYou);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d("FragmentLifecycleTest", "onResume of fragment "+TAG);
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d("FragmentLifecycleTest", "onPause of fragment "+TAG);
    }

    @Override
    public void onStop() {
        super.onStop();
        Log.d("FragmentLifecycleTest", "onStop of fragment "+TAG);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        freeMemory();
        Log.d("FragmentLifecycleTest", "onDestroy of fragment "+TAG);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        unbindDrawables(layout);
        freeMemory();
        Log.d("FragmentLifecycleTest", "onDestroyView of fragment "+TAG);
    }

    @Override
    public void onDetach() {
        super.onDetach();
        Log.d("FragmentLifecycleTest", "onDetach of fragment "+TAG);
    }

    public void freeMemory(){
        System.runFinalization();
        Runtime.getRuntime().gc();
        System.gc();
    }

    private void unbindDrawables(View view)
    {
        if (view != null) {
            if (view.getBackground() != null) {
                view.getBackground().setCallback(null);
            }
            if (view instanceof ViewGroup && !(view instanceof AdapterView)) {
                for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                    unbindDrawables(((ViewGroup) view).getChildAt(i));
                }
                ((ViewGroup) view).removeAllViews();
            }
        }
    }

    public void setSnackbar(final String message, String type) {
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
}
