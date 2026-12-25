package in.thinktek.aayaa.ui.fragment.social.club;


import static android.view.View.GONE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.CLUB_DELETE_CLUB;
import static in.thinktek.aayaa.tools.AppConstants.CLUB_LEAVE_MEMBER_CLUB;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_10_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.lists.social.club.ClubOthersModel;
import in.thinktek.aayaa.model.lists.social.club.ClubYoursModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.social.club.CreateEditViewClubActivity;

/**
 * A simple {@link Fragment} subclass.
 */
public class ClubAboutFragment extends Fragment {

    public static final String TAG = ClubAboutFragment.class.getSimpleName();

    View layout;
    View coordinatorLayout;

    public Snackbar snackbar;

    RelativeLayout relativeLayoutRootLayout;
    CardView cardViewClub;
    SquareLayout squareLayoutPicClub;
    ImageView imageViewPicClub;
    RelativeLayout relativeLayoutClubPicMain;
    CircleImageView circleImageViewPicClub;
    RelativeLayout relativeLayoutInnerTextViewAbbClub;
    TextView textViewAbbClub;
    TextView textViewNumberOfUnReadMessages;
    LinearLayout linearLayoutTitleAdminMain;
    TextView textViewTitle;
    ImageView imageViewIsAdmin;
    TextView textViewLastMessage;
    TextView textViewNumberOfMembersTag;
    TextView textViewNumberOfMembers;
    TextView textViewDescription;
    LinearLayout linearLayoutButtons;
    Button buttonClubLeave,buttonClubEdit;

    int clubId = 0;
    int clubHasTitleImage = 0;
    String clubTitleImageLink = "";
    String clubTitle = "";
    String clubDescription = "";
    int clubNumberOfMembers = 0;
    int clubHasImage = 0;
    String clubAbb = "";
    String clubImageLink = "";
    int isAdmin = 0;
    String lastMessage = "";
    int unreadMessagesCount = 0;

    public static ClubAboutFragment newInstance(String clubModelString) {
        Bundle bundle = new Bundle();
        bundle.putString("club_model", clubModelString);
        ClubAboutFragment fragment = new ClubAboutFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    private void readBundle(Bundle bundle) {
        if (bundle != null) {
            Gson gson = new Gson();
            String clubModelString = bundle.getString("club_model");
            if(USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")){
                ClubOthersModel clubOthersModel;
                clubOthersModel = gson.fromJson(clubModelString, ClubOthersModel.class);

                clubId = clubOthersModel.getClubId();
                clubHasTitleImage = clubOthersModel.getClubHasTitleImage();
                clubTitleImageLink = clubOthersModel.getClubTitleImageLink();
                clubTitle = clubOthersModel.getClubTitle();
                clubDescription = clubOthersModel.getClubDescription();
                clubNumberOfMembers = clubOthersModel.getClubNumberOfMembers();
                Log.d(TAG, "clubNumberOfMembers  is "+String.valueOf(clubNumberOfMembers));
                clubHasImage = clubOthersModel.getClubHasImage();
                clubAbb = clubOthersModel.getClubAbb();
                clubImageLink = clubOthersModel.getClubImageLink();
                unreadMessagesCount = 0;
                isAdmin = 1;
                
            }else{
                ClubYoursModel clubYoursModel;
                clubYoursModel = gson.fromJson(clubModelString, ClubYoursModel.class);

                clubId = clubYoursModel.getClubId();
                clubHasTitleImage = clubYoursModel.getHasTitleImage();
                clubTitleImageLink = clubYoursModel.getTitleImageLink();
                clubTitle = clubYoursModel.getClubTitle();
                clubDescription = clubYoursModel.getClubDescription();
                clubNumberOfMembers = clubYoursModel.getClubNumberOfMembers();
                clubHasImage = clubYoursModel.getClubHasImage();
                clubAbb = clubYoursModel.getClubAbb();
                clubImageLink = clubYoursModel.getClubImageLink();
                isAdmin = clubYoursModel.getClubIsAdmin();
                lastMessage = clubYoursModel.getClubLastMessage();
                unreadMessagesCount = clubYoursModel.getClubUnReadMessageCount();
            }
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
        Log.d(TAG, "onCreate of fragment ");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        layout = inflater.inflate(R.layout.fragment_club_about, container, false);
        Log.d(TAG, "onCreateView of fragment ");

        relativeLayoutRootLayout = layout.findViewById(R.id.root_layout);
        relativeLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(getActivity(),
                ColorProvider.ColorBackground()));

        coordinatorLayout = getActivity().findViewById(android.R.id.content);
        readBundle(getArguments());

        cardViewClub = layout.findViewById(R.id.card_view_club);
        squareLayoutPicClub = layout.findViewById(R.id.square_layout_title_pic_club);
        imageViewPicClub = layout.findViewById(R.id.image_view_title_pic_club);
        relativeLayoutClubPicMain = layout.findViewById(R.id.relative_layout_club_pic_main);
        circleImageViewPicClub = layout.findViewById(R.id.circle_image_view_pic_club);
        relativeLayoutInnerTextViewAbbClub = layout.findViewById(R.id.relative_layout_inner_text_view_abb_club);
        textViewAbbClub = layout.findViewById(R.id.text_view_abb_club);
        textViewNumberOfUnReadMessages = layout.findViewById(R.id.text_view_number_of_un_read_messages);

        linearLayoutTitleAdminMain = layout.findViewById(R.id.linear_layout_title_admin_main);
        textViewTitle = layout.findViewById(R.id.text_view_title);
        imageViewIsAdmin = layout.findViewById(R.id.image_view_is_admin);
        textViewLastMessage = layout.findViewById(R.id.text_view_last_message);
        textViewNumberOfMembersTag = layout.findViewById(R.id.text_view_no_of_members_tag);
        textViewNumberOfMembers = layout.findViewById(R.id.text_view_no_of_members);
        textViewDescription = layout.findViewById(R.id.text_view_description);

        linearLayoutButtons = layout.findViewById(R.id.linear_layout_buttons);
        buttonClubLeave = layout.findViewById(R.id.button_club_leave);
        buttonClubEdit = layout.findViewById(R.id.button_club_edit);

        setViews(layout.getContext());
        return layout;
    }

    private void setViews(Context context) {
        cardViewClub.setCardBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorCardBackground()));

        if(isAdmin > 0){
            imageViewIsAdmin.setVisibility(View.VISIBLE);
            linearLayoutTitleAdminMain.setWeightSum(10);

            buttonClubEdit.setVisibility(View.VISIBLE);

            linearLayoutButtons.setWeightSum(2f);

            buttonClubEdit.setTypeface(AppConstants.mTypefaceHeading);
            buttonClubEdit.setTextColor(ContextCompat.getColor(buttonClubEdit.getContext(),R.color.ColorWhite));
            buttonClubEdit.setBackgroundColor(ContextCompat.getColor(buttonClubEdit.getContext(),R.color.MainColorPrimary));
            buttonClubEdit.setText("Edit");

            buttonClubEdit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewClubActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("club_id", clubId);
                    launchNewIntent.putExtra("is_admin", isAdmin);
                    launchNewIntent.putExtra("activity_title", clubTitle);
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }else{
            imageViewIsAdmin.setVisibility(View.GONE);
            linearLayoutTitleAdminMain.setWeightSum(9);

            buttonClubEdit.setVisibility(View.GONE);

            buttonClubEdit.setVisibility(View.VISIBLE);

            linearLayoutButtons.setWeightSum(1f);
        }
        
        buttonClubLeave.setTypeface(AppConstants.mTypefaceHeading);
        buttonClubLeave.setTextColor(ContextCompat.getColor(buttonClubLeave.getContext(),R.color.ColorWhite));
        buttonClubLeave.setBackgroundColor(ContextCompat.getColor(buttonClubLeave.getContext(),R.color.ColorRed));
        
        if(USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")){
            buttonClubLeave.setText("Delete");
            buttonClubLeave.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    String url = URL_API + CLUB_DELETE_CLUB;
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    buttonClubLeave.setEnabled(false);
                    if(IS_COMPRESSED > 0){
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, returnResponse;
                                String errorMessage;
                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                error = responseObjectModel.isError();
                                returnResponse = responseObjectModel.getResponse();
                                errorMessage = responseObjectModel.getErrorMessage();
                                if(error){
                                    setSnackbar(errorMessage,"alert");
                                }else{
                                    if(returnResponse){
                                        setSnackbar("Club deleted !","info");
                                        getActivity().finish();
                                    }else{
                                        setSnackbar("Try again please !","alert");
                                    }
                                }
                                buttonClubLeave.setEnabled(true);
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
                                error.printStackTrace();
                                buttonClubLeave.setEnabled(true);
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

                                params.put("club_id",String.valueOf(clubId));

                                Log.d(TAG, "user_id " + USER_ID);
                                Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                Log.d(TAG, "club_id " + String.valueOf(clubId));
                                return params;
                            }

                        };

                        gZipRequest.setRetryPolicy(new RetryPolicy() {
                            @Override
                            public int getCurrentTimeout() {
                                Log.d(TAG, "getCurrentTimeout called");
                                return VOLLEY_TIME_OUT_10_SECONDS;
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
                                    throw error;
                                }
                            }
                        });
                        MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                    }else{
                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, returnResponse;
                                String errorMessage;
                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                error = responseObjectModel.isError();
                                returnResponse = responseObjectModel.getResponse();
                                errorMessage = responseObjectModel.getErrorMessage();
                                if(error){
                                    setSnackbar(errorMessage,"alert");
                                }else{
                                    if(returnResponse){
                                        setSnackbar("Club deleted !","info");
                                        getActivity().finish();
                                    }else{
                                        setSnackbar("Try again please !","alert");
                                    }
                                }
                                buttonClubLeave.setEnabled(true);
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
                                error.printStackTrace();
                                buttonClubLeave.setEnabled(true);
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

                                params.put("club_id",String.valueOf(clubId));

                                Log.d(TAG, "user_id " + USER_ID);
                                Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                Log.d(TAG, "club_id " + String.valueOf(clubId));
                                return params;
                            }

                        };

                        stringRequest.setRetryPolicy(new RetryPolicy() {
                            @Override
                            public int getCurrentTimeout() {
                                Log.d(TAG, "getCurrentTimeout called");
                                return VOLLEY_TIME_OUT_10_SECONDS;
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
                                    throw error;
                                }
                            }
                        });
                        MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                    }
                }
            });
        }else{
            buttonClubLeave.setText("Leave");
            buttonClubLeave.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    String url = URL_API + CLUB_LEAVE_MEMBER_CLUB;
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    buttonClubLeave.setEnabled(false);
                    if(IS_COMPRESSED > 0){
                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, returnResponse;
                                String errorMessage;
                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                error = responseObjectModel.isError();
                                returnResponse = responseObjectModel.getResponse();
                                errorMessage = responseObjectModel.getErrorMessage();
                                if(error){
                                    setSnackbar(errorMessage,"alert");
                                }else{
                                    if(returnResponse){
                                        setSnackbar("You are no longer in this club !","info");
                                        getActivity().finish();
                                    }else{
                                        setSnackbar("Try again please !","alert");
                                    }
                                }
                                buttonClubLeave.setEnabled(true);
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
                                error.printStackTrace();
                                buttonClubLeave.setEnabled(true);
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

                                params.put("club_id",String.valueOf(clubId));

                                Log.d(TAG, "user_id " + USER_ID);
                                Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                Log.d(TAG, "club_id " + String.valueOf(clubId));
                                return params;
                            }

                        };

                        gZipRequest.setRetryPolicy(new RetryPolicy() {
                            @Override
                            public int getCurrentTimeout() {
                                Log.d(TAG, "getCurrentTimeout called");
                                return VOLLEY_TIME_OUT_10_SECONDS;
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
                                    throw error;
                                }
                            }
                        });
                        MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                    }else{
                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                GsonBuilder builder = new GsonBuilder();
                                Gson mGson = builder.create();
                                boolean error, returnResponse;
                                String errorMessage;
                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                error = responseObjectModel.isError();
                                returnResponse = responseObjectModel.getResponse();
                                errorMessage = responseObjectModel.getErrorMessage();
                                if(error){
                                    setSnackbar(errorMessage,"alert");
                                }else{
                                    if(returnResponse){
                                        setSnackbar("You are no longer in this club !","info");
                                        getActivity().finish();
                                    }else{
                                        setSnackbar("Try again please !","alert");
                                    }
                                }
                                buttonClubLeave.setEnabled(true);
                            }
                        }, new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
                                error.printStackTrace();
                                buttonClubLeave.setEnabled(true);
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

                                params.put("club_id",String.valueOf(clubId));

                                Log.d(TAG, "user_id " + USER_ID);
                                Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                Log.d(TAG, "club_id " + String.valueOf(clubId));
                                return params;
                            }

                        };

                        stringRequest.setRetryPolicy(new RetryPolicy() {
                            @Override
                            public int getCurrentTimeout() {
                                Log.d(TAG, "getCurrentTimeout called");
                                return VOLLEY_TIME_OUT_10_SECONDS;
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
                                    throw error;
                                }
                            }
                        });
                        MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
                    }
                }
            });
        }
        
        if(unreadMessagesCount> 0){
            textViewNumberOfUnReadMessages.setVisibility(View.VISIBLE);
            textViewNumberOfUnReadMessages.setText(String.valueOf(unreadMessagesCount));
            textViewNumberOfUnReadMessages.setTypeface(AppConstants.mTypefaceHeading);
            textViewNumberOfUnReadMessages.setTextColor(ContextCompat.getColor(textViewNumberOfUnReadMessages.getContext(), R.color.ColorWhite));
            textViewNumberOfUnReadMessages.setBackground(ContextCompat.getDrawable(textViewNumberOfUnReadMessages.getContext(),
                    R.drawable.circle_user_available));
        }else{
            textViewNumberOfUnReadMessages.setVisibility(View.GONE);
        }

        if(lastMessage.equalsIgnoreCase("")){
            textViewLastMessage.setVisibility(View.GONE);
        }else{
            textViewLastMessage.setText(lastMessage);
            textViewLastMessage.setVisibility(View.VISIBLE);
            textViewLastMessage.setTypeface(AppConstants.mTypefaceSubHeading);
            textViewLastMessage.setTextColor(ContextCompat.getColor(textViewLastMessage.getContext(),
                    ColorProvider.ColorSecondaryText()));
        }
        
        if(clubHasTitleImage > 0){
            squareLayoutPicClub.setVisibility(View.VISIBLE);
            imageViewPicClub.setVisibility(View.VISIBLE);

            if (clubTitleImageLink != null) {
                if (clubTitleImageLink.endsWith("gif")) {
                    Glide.with(context)
                            .load(clubTitleImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(imageViewPicClub);
                } else {
                    Glide.with(context)
                            .asBitmap()
                            .load(clubTitleImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .centerCrop())
                            .into(imageViewPicClub);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(imageViewPicClub.getContext()).clear(
                        imageViewPicClub.getRootView());
                // remove the placeholder (optional); read comments below
                imageViewPicClub.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
        }else{
            squareLayoutPicClub.setVisibility(View.GONE);
            imageViewPicClub.setVisibility(View.GONE);
        }

        textViewTitle.setText(clubTitle);
        textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
        textViewTitle.setTextColor(ContextCompat.getColor(textViewTitle.getContext(),
                ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

        textViewDescription.setText(clubDescription);
        textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewDescription.setTextColor(ContextCompat.getColor(textViewDescription.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewNumberOfMembersTag.setText("No of Members");
        textViewNumberOfMembersTag.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewNumberOfMembersTag.setTextColor(ContextCompat.getColor(textViewNumberOfMembersTag.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewNumberOfMembers.setText(String.valueOf(clubNumberOfMembers));
        textViewNumberOfMembers.setTypeface(AppConstants.mTypefaceHeading);
        textViewNumberOfMembers.setTextColor(ContextCompat.getColor(textViewNumberOfMembers.getContext(),
                R.color.ColorWhite));
        textViewNumberOfMembers.setBackground(ContextCompat.getDrawable(textViewNumberOfMembers.getContext(),
                CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        if(clubHasImage > 0) {
            circleImageViewPicClub.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewAbbClub.setVisibility(GONE);
            textViewAbbClub.setVisibility(GONE);

            String imageLink = clubImageLink;
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(context)
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(circleImageViewPicClub);
                } else {
                    Glide.with(context)
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicClub);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicClub.getContext()).clear(
                        circleImageViewPicClub.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicClub.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            circleImageViewPicClub.setBorderColor(ContextCompat.getColor(context, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicClub.setBorderWidth(CIRCLE_STROKE_MEDIUM);
        }else{
            circleImageViewPicClub.setVisibility(GONE);

            relativeLayoutInnerTextViewAbbClub.setVisibility(View.VISIBLE);
            textViewAbbClub.setVisibility(View.VISIBLE);

            textViewAbbClub.setText(clubAbb);
            textViewAbbClub.setTypeface(mTypefaceHeading);
            relativeLayoutInnerTextViewAbbClub.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewAbbClub.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbClub.setBackground(ContextCompat.getDrawable(textViewAbbClub.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
        }
    }

    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume of fragment ");
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d(TAG, "onPause of fragment ");
    }

    @Override
    public void onStop() {
        super.onStop();
        Log.d(TAG, "onStop of fragment ");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy of fragment ");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d(TAG, "onDestroyView of fragment ");
    }

    @Override
    public void onDetach() {
        super.onDetach();
        Log.d(TAG, "onDetach of fragment ");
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
