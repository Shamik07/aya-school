package in.thinktek.aayaa.viewholder.social.club;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.CLUB_APPLY_TO_JOIN_MEMBER_CLUB;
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

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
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
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.viewpager.ClubActivity;
import in.thinktek.aayaa.ui.activity.viewpager.SocialActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClubSubItem extends ClubAbstractModelItem<ClubSubItem.ChildViewHolder>
        implements ISectionable<ClubSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ClubSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public ClubSubItem(String id) {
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
        return R.layout.list_item_club;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getClubTitle() != null && getClubTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewClubTitle, getClubTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.cardViewClub.setVisibility(getClubYoursRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewClub.getVisibility() == View.VISIBLE) {
            holder.cardViewClub.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewClub.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewClub.setRadius(holder.cardViewClub.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewClub.setCardElevation(holder.cardViewClub.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewClub.setUseCompatPadding(false);

            if(getIsOthers() == 0){
                if (getHasTitleImage() > 0) {
                    holder.squareLayoutTitlePicClub.setVisibility(View.VISIBLE);
                    holder.imageViewTitlePicClub.setVisibility(View.VISIBLE);

                    String clubImageLink = getTitleImage();
                    if (clubImageLink != null) {
                        if (clubImageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(clubImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.imageViewTitlePicClub);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(clubImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .centerCrop())
                                    .into(holder.imageViewTitlePicClub);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.imageViewTitlePicClub.getContext()).clear(
                                holder.imageViewTitlePicClub.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.imageViewTitlePicClub.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                } else {
                    holder.squareLayoutTitlePicClub.setVisibility(View.GONE);
                    holder.imageViewTitlePicClub.setVisibility(View.GONE);
                }

                holder.textViewClubTitle.setText(getClubTitle());
                holder.textViewClubTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewClubTitle.setTextColor(ContextCompat.getColor(holder.textViewClubTitle.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.buttonClubApplication.setVisibility(View.GONE);
                holder.textViewDescription.setVisibility(View.GONE);

                if (getClubUnReadMessageCount() > 0) {
                    holder.textViewNumberOfUnReadMessages.setVisibility(View.VISIBLE);
                    holder.textViewNumberOfUnReadMessages.setText(String.valueOf(getClubUnReadMessageCount()));
                    holder.textViewNumberOfUnReadMessages.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewNumberOfUnReadMessages.setTextColor(ContextCompat.getColor(
                            holder.textViewNumberOfUnReadMessages.getContext(), R.color.ColorWhite));
                    holder.textViewNumberOfUnReadMessages.setBackground(ContextCompat.getDrawable(
                            holder.textViewNumberOfUnReadMessages.getContext(),
                            R.drawable.circle_user_available));
                } else {
                    holder.textViewNumberOfUnReadMessages.setVisibility(View.GONE);
                }

                if(getClubLastMessage().equalsIgnoreCase("")){
                    holder.textViewLastMessage.setVisibility(View.GONE);
                }else{
                    holder.textViewLastMessage.setText("Last message - " + getClubLastMessage());
                    holder.textViewLastMessage.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewLastMessage.setTextColor(ContextCompat.getColor(
                            holder.textViewLastMessage.getContext(), ColorProvider.ColorPrimaryText()));
                }

                holder.textViewNumberOfMembersTag.setText("No of Members");
                holder.textViewNumberOfMembersTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfMembersTag.setTextColor(ContextCompat.getColor(
                        holder.textViewNumberOfMembersTag.getContext(), ColorProvider.ColorSecondaryText()));

                holder.textViewNumberOfMembers.setText(String.valueOf(getClubNumberOfMembers())); //getNumberOfMembersTag()
                holder.textViewNumberOfMembers.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfMembers.setTextColor(ContextCompat.getColor(
                        holder.textViewNumberOfMembers.getContext(), R.color.ColorWhite));
                holder.textViewNumberOfMembers.setBackground(ContextCompat.getDrawable(
                        holder.textViewNumberOfMembers.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                if (getClubIsAdmin() > 0) {
                    holder.linearLayoutTitleAdminMain.setWeightSum(10);
                    holder.imageViewClubIsAdmin.setVisibility(View.VISIBLE);
                } else {
                    holder.linearLayoutTitleAdminMain.setWeightSum(9);
                    holder.imageViewClubIsAdmin.setVisibility(View.GONE);
                }

                if (getClubHasImage() > 0) {

                    holder.circleImageViewClubPic.setVisibility(View.VISIBLE);
                    holder.relativeLayoutImageViewClubPic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutOuterTextViewClubAbb.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewClubAbb.setVisibility(View.GONE);
                    holder.textViewClubAbb.setVisibility(View.GONE);

                    String imageLink = getClubImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewClubPic);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewClubPic);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewClubPic.getContext()).clear(
                                holder.circleImageViewClubPic.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewClubPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    holder.circleImageViewClubPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.circleImageViewClubPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    holder.circleImageViewClubPic.setVisibility(View.GONE);
                    holder.relativeLayoutImageViewClubPic.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewClubAbb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewClubAbb.setVisibility(View.VISIBLE);
                    holder.textViewClubAbb.setVisibility(View.VISIBLE);

                    holder.textViewClubAbb.setText(getClubAbb());
                    holder.textViewClubAbb.setTypeface(mTypefaceHeading);
                    holder.relativeLayoutInnerTextViewClubAbb.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewClubAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewClubAbb.setBackground(ContextCompat.getDrawable(holder.textViewClubAbb.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                }

                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Gson gson = new Gson();
                        String myJson = gson.toJson(getClubYoursModel());
                        Log.d(TAG, "myJson is " + myJson);

                        Intent launchNewIntent = new Intent(view.getContext(), ClubActivity.class);
                        launchNewIntent.putExtra("club_id", getClubId());
                        launchNewIntent.putExtra("is_admin", getClubIsAdmin());
                        launchNewIntent.putExtra("pager_position", 0);
                        launchNewIntent.putExtra("activity_title", getClubTitle());
                        launchNewIntent.putExtra("club_model", myJson);
                        view.getContext().startActivity(launchNewIntent);
                        //((Activity) view.getContext()).finish();
                    }
                });
            }else{
                /*Is others*/
                if (getClubHasTitleImage() > 0) {
                    holder.squareLayoutTitlePicClub.setVisibility(View.VISIBLE);
                    holder.imageViewTitlePicClub.setVisibility(View.VISIBLE);
                    String clubImageLink = getClubTitleImageLink();
                    if (clubImageLink != null) {
                        if (clubImageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(clubImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.imageViewTitlePicClub);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(clubImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .centerCrop())
                                    .into(holder.imageViewTitlePicClub);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.imageViewTitlePicClub.getContext()).clear(
                                holder.imageViewTitlePicClub.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.imageViewTitlePicClub.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }
                } else {
                    holder.squareLayoutTitlePicClub.setVisibility(View.GONE);
                    holder.imageViewTitlePicClub.setVisibility(View.GONE);
                }

                holder.textViewClubTitle.setText(getClubTitle());
                holder.textViewClubTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewClubTitle.setTextColor(ContextCompat.getColor(holder.textViewClubTitle.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.buttonClubApplication.setVisibility(View.VISIBLE);
                holder.textViewDescription.setVisibility(View.VISIBLE);
                holder.textViewLastMessage.setVisibility(View.VISIBLE);

                holder.textViewNumberOfUnReadMessages.setVisibility(View.GONE);
                holder.imageViewClubIsAdmin.setVisibility(View.GONE);
                holder.linearLayoutTitleAdminMain.setWeightSum(9);

                holder.buttonClubApplication.setTypeface(AppConstants.mTypefaceHeading);

                if (getClubHasApplied() > 0) {
                    holder.buttonClubApplication.setBackgroundColor(ContextCompat.getColor(
                            holder.buttonClubApplication.getContext(), R.color.ColorShortlist));
                    holder.buttonClubApplication.setText("Application Pending");
                } else {
                    final ChildViewHolder childViewHolderFinal = holder;
                    holder.buttonClubApplication.setBackgroundColor(ContextCompat.getColor(
                            holder.buttonClubApplication.getContext(), R.color.MainColorPrimary));
                    holder.buttonClubApplication.setText("Apply");
                    holder.buttonClubApplication.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            String url = URL_API + CLUB_APPLY_TO_JOIN_MEMBER_CLUB;
                            final View finalView = view;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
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
                                        if (error) {
                                            childViewHolderFinal.buttonClubApplication.setText("Apply again please");
                                            try {
                                                ((SocialActivity) finalView.getContext()).setSnackbar(errorMessage, "alert");
                                            } catch (Exception e) {
                                                // ignore
                                            }
                                        } else {
                                            if (returnResponse) {
                                                childViewHolderFinal.buttonClubApplication.setBackgroundColor(ContextCompat.getColor(childViewHolderFinal.buttonClubApplication.getContext(), R.color.ColorShortlist));
                                                childViewHolderFinal.buttonClubApplication.setText("Application Pending");
                                                try {
                                                    ((SocialActivity) finalView.getContext()).setSnackbar("Succesfuly sent application !", "info");
                                                } catch (Exception e) {
                                                    // ignore
                                                }
                                            } else {
                                                childViewHolderFinal.buttonClubApplication.setText("Apply again please");
                                                try {
                                                    ((SocialActivity) finalView.getContext()).setSnackbar("Try again please !", "alert");
                                                } catch (Exception e) {
                                                    // ignore
                                                }
                                            }
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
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

                                        Log.d(TAG, "user_id " + USER_ID);
                                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                        params.put("club_id", String.valueOf(getClubId()));
                                        Log.d(TAG, "club_id " + String.valueOf(getClubId()));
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
                                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                                            /* Restart app maybe */
                                            throw error;
                                        }
                                    }
                                });
                                MySingleton.getInstance(view.getContext()).addToRequestQueue(gZipRequest);
                            } else {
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
                                        if (error) {
                                            childViewHolderFinal.buttonClubApplication.setText("Apply again please");
                                            try {
                                                ((SocialActivity) finalView.getContext()).setSnackbar(errorMessage, "alert");
                                            } catch (Exception e) {
                                                // ignore
                                            }
                                        } else {
                                            if (returnResponse) {
                                                childViewHolderFinal.buttonClubApplication.setBackgroundColor(ContextCompat.getColor(childViewHolderFinal.buttonClubApplication.getContext(), R.color.ColorShortlist));
                                                childViewHolderFinal.buttonClubApplication.setText("Application Pending");
                                                try {
                                                    ((SocialActivity) finalView.getContext()).setSnackbar("Succesfuly sent application !", "info");
                                                } catch (Exception e) {
                                                    // ignore
                                                }
                                            } else {
                                                childViewHolderFinal.buttonClubApplication.setText("Apply again please");
                                                try {
                                                    ((SocialActivity) finalView.getContext()).setSnackbar("Try again please !", "alert");
                                                } catch (Exception e) {
                                                    // ignore
                                                }
                                            }
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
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

                                        Log.d(TAG, "user_id " + USER_ID);
                                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                                        params.put("club_id", String.valueOf(getClubId()));
                                        Log.d(TAG, "club_id " + String.valueOf(getClubId()));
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
                                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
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

                holder.textViewDescription.setText(getClubDescription());
                holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewLastMessage.setText("Created since - " + getClubCreatedSince());
                holder.textViewLastMessage.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLastMessage.setTextColor(ContextCompat.getColor(holder.textViewLastMessage.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfMembersTag.setText("No of Members");
                holder.textViewNumberOfMembersTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfMembersTag.setTextColor(ContextCompat.getColor(holder.textViewNumberOfMembersTag.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewNumberOfMembers.setText(String.valueOf(getClubNumberOfMembers())); //getNumberOfMembersTag()
                holder.textViewNumberOfMembers.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfMembers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfMembers.getContext(),
                        R.color.ColorWhite));
                holder.textViewNumberOfMembers.setBackground(ContextCompat.getDrawable(holder.textViewNumberOfMembers.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                if (getClubHasImage() > 0) {
                    holder.circleImageViewClubPic.setVisibility(View.VISIBLE);
                    holder.relativeLayoutImageViewClubPic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutOuterTextViewClubAbb.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewClubAbb.setVisibility(View.GONE);
                    holder.textViewClubAbb.setVisibility(View.GONE);

                    String imageLink = getClubImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewClubPic);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewClubPic);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewClubPic.getContext()).clear(
                                holder.circleImageViewClubPic.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewClubPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    holder.circleImageViewClubPic.setBorderColor(ContextCompat.getColor(
                            holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.circleImageViewClubPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                } else {
                    holder.circleImageViewClubPic.setVisibility(View.GONE);
                    holder.relativeLayoutImageViewClubPic.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewClubAbb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewClubAbb.setVisibility(View.VISIBLE);
                    holder.textViewClubAbb.setVisibility(View.VISIBLE);

                    holder.textViewClubAbb.setText(getClubAbb());
                    holder.textViewClubAbb.setTypeface(mTypefaceHeading);
                    holder.relativeLayoutInnerTextViewClubAbb.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewClubAbb.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewClubAbb.setBackground(ContextCompat.getDrawable(holder.textViewClubAbb.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                }

                if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")) {
                    holder.buttonClubApplication.setVisibility(View.GONE);
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Gson gson = new Gson();
                            String myJson = gson.toJson(getClubOthersModel());
                            Log.d(TAG, "myJson is " + myJson);

                            Intent launchNewIntent = new Intent(view.getContext(), ClubActivity.class);
                            launchNewIntent.putExtra("club_id", getClubId());
                            launchNewIntent.putExtra("is_admin", 1);
                            launchNewIntent.putExtra("pager_position", 0);
                            launchNewIntent.putExtra("activity_title", getClubTitle());
                            launchNewIntent.putExtra("club_model", myJson);
                            view.getContext().startActivity(launchNewIntent);
                            //((Activity) view.getContext()).finish();
                        }
                    });
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        return false;
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout linearLayoutTitleAdminMain;
        private CardView cardViewClub;
        private SquareLayout squareLayoutTitlePicClub;
        private ImageView imageViewTitlePicClub;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewClubPic, relativeLayoutOuterTextViewClubAbb,
                relativeLayoutInnerTextViewClubAbb;
        private CircleImageView circleImageViewClubPic;
        private TextView textViewClubAbb, textViewClubTitle, textViewLastMessage, textViewDescription, textViewNumberOfMembers,
                textViewNumberOfMembersTag, textViewNumberOfUnReadMessages;
        private ImageView imageViewClubIsAdmin;
        private Button buttonClubApplication;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewClub = view.findViewById(R.id.root_layout_club);

            this.squareLayoutTitlePicClub = view.findViewById(R.id.square_layout_title_pic_club);
            this.imageViewTitlePicClub = view.findViewById(R.id.image_view_title_pic_club);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_club_pic_main);

            this.relativeLayoutImageViewClubPic = view.findViewById(R.id.relative_layout_circle_image_view_club);
            this.circleImageViewClubPic = view.findViewById(R.id.circle_image_view_pic_club);

            this.relativeLayoutOuterTextViewClubAbb = view.findViewById(R.id.relative_layout_outer_text_view_abb_club);
            this.relativeLayoutInnerTextViewClubAbb = view.findViewById(R.id.relative_layout_inner_text_view_abb_club);
            this.textViewClubAbb = view.findViewById(R.id.text_view_abb_club);
            this.textViewNumberOfUnReadMessages = view.findViewById(R.id.text_view_number_of_un_read_messages);

            this.linearLayoutTitleAdminMain = view.findViewById(R.id.linear_layout_title_admin_main);
            this.textViewClubTitle = view.findViewById(R.id.text_view_title);
            this.imageViewClubIsAdmin = view.findViewById(R.id.image_view_is_admin);

            this.textViewLastMessage = view.findViewById(R.id.text_view_last_message);
            this.textViewDescription = view.findViewById(R.id.text_view_description);

            this.textViewNumberOfMembersTag = view.findViewById(R.id.text_view_no_of_members_tag);
            this.textViewNumberOfMembers = view.findViewById(R.id.text_view_no_of_members);

            this.buttonClubApplication = view.findViewById(R.id.button_club_application);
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
        return "ClubSubItem[" + super.toString() + "]";
    }

}