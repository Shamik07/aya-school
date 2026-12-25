package in.thinktek.aayaa.ui.fragment.social.event;


import static android.view.View.GONE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.EVENTS_CANCEL_RSVP_EVENT;
import static in.thinktek.aayaa.tools.AppConstants.EVENTS_RSVP_EVENT;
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
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.Map;

import cn.iwgang.countdownview.CountdownView;
import cn.iwgang.countdownview.DynamicConfig;
import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.lists.social.event.EventUserModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.social.event.CreateEditViewEventActivity;

/**
 * A simple {@link Fragment} subclass.
 */
public class EventAboutFragment extends Fragment {

    public static final String TAG = EventAboutFragment.class.getSimpleName();

    View layout;
    View coordinatorLayout;

    String eventUserModelString;
    EventUserModel eventUserModel;

    RelativeLayout relativeLayoutRootLayout;

    CardView cardViewEvent;
    SquareLayout squareLayoutPicEvent;
    ImageView imageViewPicEvent;
    TextView textViewTitle;

    RelativeLayout relativeLayoutEventPicMain;
    CircleImageView circleImageViewEventPic;
    RelativeLayout relativeLayoutInnerTextViewEventAbb;
    TextView textViewEventAbb;

    LinearLayout linearLayoutTitleAdminMain;
    TextView textViewStartsIn;
    CountdownView countdownViewStartsInCountDown;
    ImageView imageViewIsAdmin;
    TextView textViewFrom;
    TextView textViewTo;
    TextView textViewOpenToPublic;
    TextView textViewFee;
    TextView textViewNumberOfItineraries;
    TextView textViewLocation;
    TextView textViewNumberOfAttendeesTag;
    TextView textViewNumberOfAttendees;
    TextView textViewDescription;
    LinearLayout linearLayoutButtons;
    Button buttonEventRsvp;
    Button buttonEventEdit;

    private int eventId;
    private String eventTitle;
    private int eventHasTitleImage;
    private String eventTitleImageLink;
    private int eventHasImage;
    private String eventImageLink;
    private String eventAbb;
    private int eventHasRsvp;
    private int eventNumberOfAttendees;
    private int eventIsOpenToPublic;
    private String eventShortDescription;
    private String eventFee;
    private int eventNumberOfItineraries;
    private int eventIsLive;
    private int eventIsExpired;
    private int eventIsEventCoordinator;
    private int eventStartTimeMilliseconds;
    private int isAdmin;
    private int isClubEvent;
    private int creatorId;
    private String eventFrom;
    private String eventTo;
    private String eventLocation;
    private String eventStartsInTime;
    

    public Snackbar snackbar;

    public EventAboutFragment() {
        // Required empty public constructor
    }

    public static EventAboutFragment newInstance(String eventUserModelString) {
        Bundle bundle = new Bundle();
        bundle.putString("event_user_model", eventUserModelString);
        EventAboutFragment fragment = new EventAboutFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    private void readBundle(Bundle bundle) {
        if (bundle != null) {
            eventUserModelString = bundle.getString("event_user_model",eventUserModelString);
            Gson gson = new Gson();
            eventUserModel = gson.fromJson(eventUserModelString, EventUserModel.class);

            eventId = eventUserModel.getEventId();
            eventTitle = eventUserModel.getEventTitle();
            eventHasTitleImage = eventUserModel.getEventHasTitleImage();
            eventTitleImageLink = eventUserModel.getEventTitleImageLink();
            eventHasImage = eventUserModel.getEventHasImage();
            eventImageLink = eventUserModel.getEventImageLink();
            eventAbb = eventUserModel.getEventAbb();
            eventHasRsvp = eventUserModel.getEventHasRsvp();
            eventNumberOfAttendees = eventUserModel.getEventNumberOfAttendees();
            eventIsOpenToPublic = eventUserModel.getEventIsOpenToPublic();
            eventShortDescription = eventUserModel.getEventShortDescription();
            eventFee = eventUserModel.getEventFee();
            eventNumberOfItineraries = eventUserModel.getEventNumberOfItineraries();
            eventIsLive = eventUserModel.getEventIsLive();
            eventIsExpired = eventUserModel.getEventIsExpired();
            eventIsEventCoordinator = eventUserModel.getEventIsEventCoordinator();
            eventStartTimeMilliseconds = eventUserModel.getEventStartTimeMilliseconds();
            isAdmin = eventUserModel.getIsAdmin();
            eventFrom = eventUserModel.getEventFrom();
            eventTo = eventUserModel.getEventTo();
            eventLocation = eventUserModel.getEventLocation();
            isClubEvent = eventUserModel.getIsClubEvent();
            creatorId = eventUserModel.getEventCreatorId();
            eventStartsInTime = eventUserModel.getEventTimeStamp();
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        layout = inflater.inflate(R.layout.fragment_event_about, container, false);
        Log.d(TAG, "onCreateView of fragment ");

        relativeLayoutRootLayout = layout.findViewById(R.id.root_layout);
        relativeLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(getActivity(),
                ColorProvider.ColorBackground()));

        coordinatorLayout = getActivity().findViewById(android.R.id.content);
        readBundle(getArguments());

        cardViewEvent = layout.findViewById(R.id.card_view_event);
        squareLayoutPicEvent = layout.findViewById(R.id.square_layout_pic_event);
        imageViewPicEvent = layout.findViewById(R.id.image_view_pic_event);
        textViewTitle = layout.findViewById(R.id.text_view_title);

        relativeLayoutEventPicMain = layout.findViewById(R.id.relative_layout_event_pic_main);
        circleImageViewEventPic = layout.findViewById(R.id.circle_image_view_pic_event);
        relativeLayoutInnerTextViewEventAbb = layout.findViewById(R.id.relative_layout_inner_text_view_abb_event);
        textViewEventAbb = layout.findViewById(R.id.text_view_abb_event);

        linearLayoutTitleAdminMain = layout.findViewById(R.id.linear_layout_title_admin_main);
        textViewStartsIn = layout.findViewById(R.id.text_view_starts_in);
        countdownViewStartsInCountDown = layout.findViewById(R.id.count_down_view_starts_in_countdown);
        imageViewIsAdmin = layout.findViewById(R.id.image_view_is_admin);
        textViewFrom = layout.findViewById(R.id.text_view_from);
        textViewTo = layout.findViewById(R.id.text_view_to);
        textViewOpenToPublic = layout.findViewById(R.id.text_view_open_to_public);
        textViewFee = layout.findViewById(R.id.text_view_fee);
        textViewNumberOfItineraries = layout.findViewById(R.id.text_view_number_of_itineraries);
        textViewLocation = layout.findViewById(R.id.text_view_location);
        textViewNumberOfAttendeesTag = layout.findViewById(R.id.text_view_no_of_attendees_tag);
        textViewNumberOfAttendees = layout.findViewById(R.id.text_view_no_of_attendees);
        textViewDescription = layout.findViewById(R.id.text_view_description);

        linearLayoutButtons = layout.findViewById(R.id.linear_layout_buttons);
        buttonEventRsvp = layout.findViewById(R.id.button_event_rsvp_edit);
        buttonEventEdit = layout.findViewById(R.id.button_event_edit);

        setViews(layout.getContext());
        return layout;
    }

    private void setViews(Context context) {
        cardViewEvent.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorCardBackground()));

        if(eventHasTitleImage > 0){
            squareLayoutPicEvent.setVisibility(View.VISIBLE);
            imageViewPicEvent.setVisibility(View.VISIBLE);
            
            if (eventTitleImageLink != null) {
                if (eventTitleImageLink.endsWith("gif")) {
                    Glide.with(context)
                            .load(eventTitleImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewPicEvent);
                } else {
                    Glide.with(context)
                            .asBitmap()
                            .load(eventTitleImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewPicEvent);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(imageViewPicEvent.getContext()).clear(
                        imageViewPicEvent.getRootView());
                // remove the placeholder (optional); read comments below
                imageViewPicEvent.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
        }else{
            squareLayoutPicEvent.setVisibility(View.GONE);
            imageViewPicEvent.setVisibility(View.GONE);
        }

        textViewTitle.setText(eventTitle);
        textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
        textViewTitle.setTextColor(ContextCompat.getColor(textViewTitle.getContext(),
                ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

        textViewDescription.setText(eventShortDescription);
        textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewDescription.setTextColor(ContextCompat.getColor(textViewDescription.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewNumberOfAttendeesTag.setText("No of Attendees");
        textViewNumberOfAttendeesTag.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewNumberOfAttendeesTag.setTextColor(ContextCompat.getColor(textViewNumberOfAttendeesTag.getContext(), 
                R.color.ColorWhite));

        textViewNumberOfAttendees.setText(String.valueOf(eventNumberOfAttendees));
        textViewNumberOfAttendees.setTypeface(AppConstants.mTypefaceHeading);
        textViewNumberOfAttendees.setTextColor(ContextCompat.getColor(textViewNumberOfAttendees.getContext(), 
                R.color.ColorWhite));
        textViewNumberOfAttendees.setBackground(ContextCompat.getDrawable(textViewNumberOfAttendees.getContext(),
                CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewFrom.setText("From - "+ eventFrom);
        textViewFrom.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewFrom.setTextColor(ContextCompat.getColor(textViewFrom.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewTo.setText("To - "+ eventTo);
        textViewTo.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewTo.setTextColor(ContextCompat.getColor(textViewTo.getContext(),
                ColorProvider.ColorSecondaryText()));

        if(eventIsOpenToPublic > 0){
            textViewOpenToPublic.setText("Open to public - Yes");
        }else{
            textViewOpenToPublic.setText("Open to public - No");
        }

        textViewOpenToPublic.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewOpenToPublic.setTextColor(ContextCompat.getColor(textViewOpenToPublic.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewFee.setText("Fee - "+eventFee);
        textViewFee.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewFee.setTextColor(ContextCompat.getColor(textViewFee.getContext(), ColorProvider.ColorSecondaryText()));

        textViewLocation.setText("Location - "+ eventLocation);
        textViewLocation.setTypeface(AppConstants.mTypefaceSubHeading);
        textViewLocation.setTextColor(ContextCompat.getColor(textViewLocation.getContext(),
                ColorProvider.ColorSecondaryText()));

        if(eventNumberOfItineraries > 0){
            textViewNumberOfItineraries.setText("Number of itineraries : "+ String.valueOf(eventNumberOfItineraries));
            textViewNumberOfItineraries.setVisibility(View.VISIBLE);
            textViewNumberOfItineraries.setTypeface(AppConstants.mTypefaceSubHeading);
            textViewNumberOfItineraries.setTextColor(ContextCompat.getColor(textViewNumberOfItineraries.getContext(),
                    ColorProvider.ColorSecondaryText()));
        }else{
            textViewNumberOfItineraries.setVisibility(View.GONE);
        }

        if(eventIsEventCoordinator > 0){
            imageViewIsAdmin.setVisibility(View.VISIBLE);
            linearLayoutTitleAdminMain.setWeightSum(10);

            buttonEventEdit.setVisibility(View.VISIBLE);
            
            linearLayoutButtons.setWeightSum(2f);

            buttonEventEdit.setTypeface(AppConstants.mTypefaceHeading);
            buttonEventEdit.setTextColor(ContextCompat.getColor(buttonEventEdit.getContext(),R.color.ColorWhite));
            buttonEventEdit.setBackgroundColor(ContextCompat.getColor(buttonEventEdit.getContext(),R.color.MainColorPrimary));
            buttonEventEdit.setText("Edit");

            buttonEventEdit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewEventActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("event_id", eventId);
                    launchNewIntent.putExtra("is_admin", isAdmin);
                    launchNewIntent.putExtra("is_club_event", isClubEvent);
                    launchNewIntent.putExtra("club_id", creatorId);
                    launchNewIntent.putExtra("activity_title", eventTitle);
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }else{
            imageViewIsAdmin.setVisibility(View.GONE);
            linearLayoutTitleAdminMain.setWeightSum(9);

            buttonEventEdit.setVisibility(View.GONE);

            linearLayoutButtons.setWeightSum(1f);
        }

        if(eventHasImage > 0) {
            circleImageViewEventPic.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewEventAbb.setVisibility(GONE);
            textViewEventAbb.setVisibility(GONE);

            String imageLink = eventImageLink;
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(context)
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewEventPic);
                } else {
                    Glide.with(context)
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewEventPic);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewEventPic.getContext()).clear(
                        circleImageViewEventPic.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewEventPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            circleImageViewEventPic.setBorderColor(ContextCompat.getColor(context, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewEventPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
        }else{
            circleImageViewEventPic.setVisibility(GONE);

            relativeLayoutInnerTextViewEventAbb.setVisibility(View.VISIBLE);
            textViewEventAbb.setVisibility(View.VISIBLE);

            textViewEventAbb.setText(eventAbb);
            textViewEventAbb.setTypeface(mTypefaceHeading);
            relativeLayoutInnerTextViewEventAbb.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewEventAbb.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewEventAbb.setBackground(ContextCompat.getDrawable(textViewEventAbb.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
        }

        buttonEventRsvp.setTypeface(AppConstants.mTypefaceHeading);
        if(eventIsExpired > 0){
            if(eventHasRsvp > 0){
                buttonEventRsvp.setBackgroundColor(ContextCompat.getColor(buttonEventRsvp.getContext(),R.color.ColorAttendancePresent));
                buttonEventRsvp.setText("Attended");
            }else{
                buttonEventRsvp.setBackgroundColor(ContextCompat.getColor(buttonEventRsvp.getContext(),R.color.ColorWarning));
                buttonEventRsvp.setText("Missed");
            }

            linearLayoutTitleAdminMain.setWeightSum(1f);
            textViewStartsIn.setText("Ended - "+ eventStartsInTime);
            textViewStartsIn.setVisibility(View.VISIBLE);
            textViewStartsIn.setTypeface(AppConstants.mTypefaceSubHeading);
            textViewStartsIn.setTextColor(ContextCompat.getColor(textViewStartsIn.getContext(), 
                    ColorProvider.ColorSecondaryText()));
            countdownViewStartsInCountDown.setVisibility(GONE);
        }else{
            linearLayoutTitleAdminMain.setWeightSum(2f);
            countdownViewStartsInCountDown.setVisibility(View.VISIBLE);


            textViewStartsIn.setText("Starts in ");
            textViewStartsIn.setVisibility(View.VISIBLE);
            textViewStartsIn.setTypeface(AppConstants.mTypefaceSubHeading);
            textViewStartsIn.setTextColor(ContextCompat.getColor(textViewStartsIn.getContext(), ColorProvider.ColorSecondaryText()));

            DynamicConfig.Builder dynamicConfigBuilder = new DynamicConfig.Builder();
            dynamicConfigBuilder.setTimeTextColor(ContextCompat.getColor(textViewTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
            countdownViewStartsInCountDown.setVisibility(View.VISIBLE);
            countdownViewStartsInCountDown.start(eventStartTimeMilliseconds);
            countdownViewStartsInCountDown.dynamicShow(dynamicConfigBuilder.build());
            countdownViewStartsInCountDown.setOnCountdownEndListener(new CountdownView.OnCountdownEndListener() {
                @Override
                public void onEnd(CountdownView cv) {
                    countdownViewStartsInCountDown.setVisibility(View.GONE);
                    textViewStartsIn.setText("Event is LIVE !");
                    textViewStartsIn.setTypeface(AppConstants.mTypefaceHeading);
                    textViewStartsIn.setTextColor(ContextCompat.getColor(textViewStartsIn.getContext(),
                            ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                }
            });
            
            if(eventHasRsvp > 0){
                buttonEventRsvp.setBackgroundColor(ContextCompat.getColor(buttonEventRsvp.getContext(),R.color.ColorAttendancePresent));
                buttonEventRsvp.setText("Your Attending");
            }else{
                buttonEventRsvp.setBackgroundColor(ContextCompat.getColor(buttonEventRsvp.getContext(),R.color.MainColorPrimary));
                buttonEventRsvp.setText("RSVP");
            }

            buttonEventRsvp.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    buttonEventRsvp.setEnabled(false);
                    if(eventHasRsvp > 0){
                        String url = URL_API + EVENTS_CANCEL_RSVP_EVENT;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if(IS_COMPRESSED > 0){
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    buttonEventRsvp.setEnabled(true);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, returnResponse;
                                    String errorMessage;
                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                    error = responseObjectModel.isError();
                                    returnResponse = responseObjectModel.getResponse();
                                    errorMessage = responseObjectModel.getErrorMessage();
                                    if(error){
                                        buttonEventRsvp.setText("Apply again please");
                                        try {
                                            setSnackbar(errorMessage,"alert");
                                        } catch (Exception e) {
                                            // ignore
                                        }
                                    }else{
                                        if(returnResponse){
                                            buttonEventRsvp.setBackgroundColor(ContextCompat.getColor(buttonEventRsvp.getContext(),R.color.ColorAttendancePresent));
                                            buttonEventRsvp.setText("Your Attending");
                                            try {
                                                setSnackbar("Succesfuly rsvp ed !","info");
                                            } catch (Exception e) {
                                                // ignore
                                            }
                                        }else{
                                            buttonEventRsvp.setText("Apply again please");
                                            try {
                                                setSnackbar("Try again please !","alert");
                                            } catch (Exception e) {
                                                // ignore
                                            }
                                        }
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    buttonEventRsvp.setEnabled(true);
                                    // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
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

                                    params.put("event_id",String.valueOf(eventId));

                                    Log.d(TAG, "user_id " + USER_ID);
                                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                    Log.d(TAG, "event_id " + String.valueOf(eventId));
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
                                    buttonEventRsvp.setEnabled(true);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, returnResponse;
                                    String errorMessage;
                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                    error = responseObjectModel.isError();
                                    returnResponse = responseObjectModel.getResponse();
                                    errorMessage = responseObjectModel.getErrorMessage();
                                    if(error){
                                        buttonEventRsvp.setText("Apply again please");
                                        try {
                                            setSnackbar(errorMessage,"alert");
                                        } catch (Exception e) {
                                            // ignore
                                        }
                                    }else{
                                        if(returnResponse){
                                            buttonEventRsvp.setBackgroundColor(ContextCompat.getColor(buttonEventRsvp.getContext(),R.color.ColorAttendancePresent));
                                            buttonEventRsvp.setText("Your Attending");
                                            try {
                                                setSnackbar("Succesfuly rsvp ed !","info");
                                            } catch (Exception e) {
                                                // ignore
                                            }
                                        }else{
                                            buttonEventRsvp.setText("Apply again please");
                                            try {
                                                setSnackbar("Try again please !","alert");
                                            } catch (Exception e) {
                                                // ignore
                                            }
                                        }
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    buttonEventRsvp.setEnabled(true);
                                    // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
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

                                    params.put("event_id",String.valueOf(eventId));

                                    Log.d(TAG, "user_id " + USER_ID);
                                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                    Log.d(TAG, "event_id " + String.valueOf(eventId));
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
                    }else{
                        String url = URL_API + EVENTS_RSVP_EVENT; // "http://52.29.164.171/Aayaa/public/api/plan";
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if(IS_COMPRESSED > 0){
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    buttonEventRsvp.setEnabled(true);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, returnResponse;
                                    String errorMessage;
                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                    error = responseObjectModel.isError();
                                    returnResponse = responseObjectModel.getResponse();
                                    errorMessage = responseObjectModel.getErrorMessage();
                                    if(error){
                                        buttonEventRsvp.setText("Apply again please");
                                        try {
                                            setSnackbar(errorMessage,"alert");
                                        } catch (Exception e) {
                                            // ignore
                                        }
                                    }else{
                                        if(returnResponse){
                                            buttonEventRsvp.setBackgroundColor(ContextCompat.getColor(buttonEventRsvp.getContext(),R.color.ColorAttendancePresent));
                                            buttonEventRsvp.setText("Your Attending");
                                            try {
                                                setSnackbar("Succesfuly rsvp ed !","info");
                                            } catch (Exception e) {
                                                // ignore
                                            }
                                        }else{
                                            buttonEventRsvp.setText("Apply again please");
                                            try {
                                                setSnackbar("Try again please !","alert");
                                            } catch (Exception e) {
                                                // ignore
                                            }
                                        }
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    buttonEventRsvp.setEnabled(true);
                                    // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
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

                                    params.put("event_id",String.valueOf(eventId));

                                    Log.d(TAG, "user_id " + USER_ID);
                                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                    Log.d(TAG, "event_id " + String.valueOf(eventId));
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
                                    buttonEventRsvp.setEnabled(true);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, returnResponse;
                                    String errorMessage;
                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                    error = responseObjectModel.isError();
                                    returnResponse = responseObjectModel.getResponse();
                                    errorMessage = responseObjectModel.getErrorMessage();
                                    if(error){
                                        buttonEventRsvp.setText("Apply again please");
                                        try {
                                            setSnackbar(errorMessage,"alert");
                                        } catch (Exception e) {
                                            // ignore
                                        }
                                    }else{
                                        if(returnResponse){
                                            buttonEventRsvp.setBackgroundColor(ContextCompat.getColor(buttonEventRsvp.getContext(),R.color.ColorAttendancePresent));
                                            buttonEventRsvp.setText("Your Attending");
                                            try {
                                                setSnackbar("Succesfuly rsvp ed !","info");
                                            } catch (Exception e) {
                                                // ignore
                                            }
                                        }else{
                                            buttonEventRsvp.setText("Apply again please");
                                            try {
                                                setSnackbar("Try again please !","alert");
                                            } catch (Exception e) {
                                                // ignore
                                            }
                                        }
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    buttonEventRsvp.setEnabled(true);
                                    // Toast.makeText(this,"Error...",Toast.LENGTH_SHORT).show();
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

                                    params.put("event_id",String.valueOf(eventId));

                                    Log.d(TAG, "user_id " + USER_ID);
                                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                    Log.d(TAG, "event_id " + String.valueOf(eventId));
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
                }
            });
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
        Log.d("FragmentLifecycleTest", "onDestroy of fragment "+TAG);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d("FragmentLifecycleTest", "onDestroyView of fragment "+TAG);
    }

    @Override
    public void onDetach() {
        super.onDetach();
        Log.d("FragmentLifecycleTest", "onDetach of fragment "+TAG);
    }
}
