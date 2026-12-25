package in.thinktek.aayaa.viewholder.conversations;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.CONVERSATIONS_WORD_CAUGHT_APPROVED;
import static in.thinktek.aayaa.tools.AppConstants.CONVERSATIONS_WORD_CAUGHT_REJECTED;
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
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_5_SECONDS;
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
import android.widget.ProgressBar;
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
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.UserProfileViewActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ConversationsMyGameQuestionsSubItem extends ConversationsMyGameQuestionsAbstractModelItem<ConversationsMyGameQuestionsSubItem.ChildViewHolder>
        implements ISectionable<ConversationsMyGameQuestionsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ConversationsMyGameQuestionsSubItem.class.getSimpleName();

    private IHeader header;
    private Snackbar snackbar;

    public ConversationsMyGameQuestionsSubItem(String id) {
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
        return R.layout.list_item_conversation_my_game_question;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, final List<Object> payloads) {
        // this will be highlighted
        try {
            holder.cardViewRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.linearLayoutUser.setVisibility(View.VISIBLE);

            holder.textViewUserName.setText(getUserName());
            holder.textViewUserName.setVisibility(View.VISIBLE);
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorUserPrimaryText(getPlayerUserSubAccountType())));

            if (getUserHasProfilePic() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getUserProfilePic();
                Log.d(TAG, "imageLink Post " + imageLink);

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
                        ColorProvider.ColorPrimary(getPlayerUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getUserAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getPlayerUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getPlayerUserSubAccountType())));
            }

            holder.relativeLayoutImageMain.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("user_is_prime", 1);
                    launchNewIntent.putExtra("user_id", "1");
                    launchNewIntent.putExtra("user_name", getUserName());
                    launchNewIntent.putExtra("user_abb", getUserAbb());
                    launchNewIntent.putExtra("user_has_image", getUserHasProfilePic());
                    launchNewIntent.putExtra("user_image_link", getUserProfilePic());
                    launchNewIntent.putExtra("user_sub_account_type", getPlayerUserSubAccountType());
                    launchNewIntent.putExtra("user_is_online", 0);
                    launchNewIntent.putExtra("user_prime_id", getPlayerUserPrimeId());
                    launchNewIntent.putExtra("user_account_id", getPlayerUserAccountId());
                    view.getContext().startActivity(launchNewIntent);
                }
            });

            holder.linearLayoutQuestion.setVisibility(View.VISIBLE);

            holder.textViewWord.setText(getWord());
            holder.textViewWord.setVisibility(View.VISIBLE);
            holder.textViewWord.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewWord.setTextColor(ContextCompat.getColor(holder.textViewWord.getContext(),
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));

            if (getHasImage() > 0) {
                holder.linearLayoutQuestion.setWeightSum(10);
                holder.squareLayoutPic.setVisibility(View.VISIBLE);
                holder.imageViewPic.setVisibility(View.VISIBLE);

                String imageLink = getImageLink();
                Log.d("JSON", "imageLink Post " + imageLink);

                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPic);
                    }
                } else {
                    Glide.with(holder.imageViewPic.getContext()).clear(
                            holder.imageViewPic.getRootView());
                    holder.imageViewPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
            } else {
                holder.linearLayoutQuestion.setWeightSum(6);
                holder.squareLayoutPic.setVisibility(View.GONE);
            }

            holder.linearLayoutButtons.setVisibility(View.VISIBLE);
            if (getIsAnswered() > 0) {
                holder.linearLayoutButtons.setVisibility(View.GONE);
            } else {
                holder.linearLayoutButtons.setWeightSum(2);
                holder.buttonAccept.setVisibility(View.VISIBLE);
                holder.buttonReject.setVisibility(View.VISIBLE);

                holder.buttonAccept.setText("Accept");
                holder.buttonAccept.setTypeface(AppConstants.mTypefaceHeading);
                holder.buttonAccept.setBackgroundColor(ContextCompat.getColor(holder.buttonAccept.getContext(),
                        R.color.GuestColorAccent));
                holder.buttonAccept.setTextColor(ContextCompat.getColor(holder.buttonAccept.getContext(),
                        R.color.ColorWhite));

                holder.buttonReject.setText("Reject");
                holder.buttonReject.setTypeface(AppConstants.mTypefaceHeading);
                holder.buttonReject.setBackgroundColor(ContextCompat.getColor(holder.buttonReject.getContext(),
                        R.color.ColorRed));
                holder.buttonReject.setTextColor(ContextCompat.getColor(holder.buttonReject.getContext(),
                        R.color.ColorWhite));

                final ChildViewHolder childViewHolder = holder;
                holder.buttonAccept.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        childViewHolder.progressBar.setVisibility(View.VISIBLE);
                        childViewHolder.progressBar.animate();
                        childViewHolder.buttonAccept.setEnabled(false);

                        if (snackbar != null) {
                            snackbar.dismiss();
                        }
                        setSnackbar(getCoordinatorLayout(), "Accepted. Please wait !", "info");

                        String url = URL_API + CONVERSATIONS_WORD_CAUGHT_APPROVED;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if (IS_COMPRESSED > 0) {
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response CONVERSATIONS_WORD_CAUGHT_APPROVED " + response);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;
                                    childViewHolder.buttonAccept.setEnabled(true);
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
                                            result = responseObjectModel.getResponse();
                                            if (result) {
                                                setSnackbar(getCoordinatorLayout(), "Done", "info");
                                                setIsAnswered(1);
                                                adapter.notifyDataSetChanged();
                                            } else {
                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                            }
                                        }
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Unable to accept word. Please try again", "alert");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    childViewHolder.buttonAccept.setEnabled(true);
                                    if (snackbar != null) {
                                        snackbar.dismiss();
                                    }
                                    childViewHolder.progressBar.setVisibility(View.GONE);
                                    setSnackbar(getCoordinatorLayout(), "Unable to accept word. Please try again", "alert");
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

                                    params.put("conversation_word_id", String.valueOf(getConversationWordId()));
                                    Log.d(TAG, "conversation_word_id " + String.valueOf(getConversationWordId()));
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

                            MySingleton.getInstance(childViewHolder.buttonAccept.getContext()).addToRequestQueue(gZipRequest);
                        } else {
                            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response CONVERSATIONS_WORD_CAUGHT_APPROVED " + response);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;
                                    childViewHolder.buttonAccept.setEnabled(true);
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
                                            result = responseObjectModel.getResponse();
                                            if (result) {
                                                setSnackbar(getCoordinatorLayout(), "Done", "info");
                                                setIsAnswered(1);
                                                adapter.notifyDataSetChanged();
                                            } else {
                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                            }
                                        }
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Unable to accept word. Please try again", "alert");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    childViewHolder.buttonAccept.setEnabled(true);
                                    if (snackbar != null) {
                                        snackbar.dismiss();
                                    }
                                    childViewHolder.progressBar.setVisibility(View.GONE);
                                    setSnackbar(getCoordinatorLayout(), "Unable to accept word. Please try again", "alert");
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

                                    params.put("conversation_word_id", String.valueOf(getConversationWordId()));
                                    Log.d(TAG, "conversation_word_id " + String.valueOf(getConversationWordId()));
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

                            MySingleton.getInstance(childViewHolder.buttonAccept.getContext()).addToRequestQueue(stringRequest);
                        }
                    }
                });

                holder.buttonReject.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        childViewHolder.progressBar.setVisibility(View.VISIBLE);
                        childViewHolder.progressBar.animate();
                        childViewHolder.buttonReject.setEnabled(false);

                        if (snackbar != null) {
                            snackbar.dismiss();
                        }

                        setSnackbar(getCoordinatorLayout(), "Rejected. Please wait !", "info");

                        String url = URL_API + CONVERSATIONS_WORD_CAUGHT_REJECTED;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if (IS_COMPRESSED > 0) {
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response CONVERSATIONS_WORD_CAUGHT_REJECTED " + response);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;
                                    childViewHolder.buttonReject.setEnabled(true);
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
                                            result = responseObjectModel.getResponse();
                                            if (result) {
                                                setSnackbar(getCoordinatorLayout(), "Done", "info");
                                                setIsAnswered(0);
                                                setIsPending(0);
                                                adapter.removeItem(childViewHolder.getAdapterPosition(), payloads);
                                                adapter.notifyItemRangeChanged(childViewHolder.getAdapterPosition(),
                                                        adapter.getItemCount());
                                                adapter.notifyDataSetChanged();
                                            } else {
                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                            }
                                        }
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Unable to reject word. Please try again", "alert");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    childViewHolder.buttonReject.setEnabled(true);
                                    if (snackbar != null) {
                                        snackbar.dismiss();
                                    }
                                    childViewHolder.progressBar.setVisibility(View.GONE);
                                    setSnackbar(getCoordinatorLayout(), "Unable to reject word. Please try again", "alert");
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

                                    params.put("conversation_word_id", String.valueOf(getConversationWordId()));
                                    Log.d(TAG, "conversation_word_id " + String.valueOf(getConversationWordId()));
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

                            MySingleton.getInstance(childViewHolder.buttonReject.getContext()).addToRequestQueue(gZipRequest);
                        } else {
                            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response CONVERSATIONS_WORD_CAUGHT_REJECTED " + response);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;
                                    childViewHolder.buttonReject.setEnabled(true);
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
                                            result = responseObjectModel.getResponse();
                                            if (result) {
                                                setSnackbar(getCoordinatorLayout(), "Done", "info");
                                                setIsAnswered(0);
                                                setIsPending(0);
                                                adapter.removeItem(childViewHolder.getAdapterPosition(), payloads);
                                                adapter.notifyItemRangeChanged(childViewHolder.getAdapterPosition(),
                                                        adapter.getItemCount());
                                                adapter.notifyDataSetChanged();
                                            } else {
                                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                            }
                                        }
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Unable to reject word. Please try again", "alert");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    childViewHolder.buttonReject.setEnabled(true);
                                    if (snackbar != null) {
                                        snackbar.dismiss();
                                    }
                                    childViewHolder.progressBar.setVisibility(View.GONE);
                                    setSnackbar(getCoordinatorLayout(), "Unable to reject word. Please try again", "alert");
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

                                    params.put("conversation_word_id", String.valueOf(getConversationWordId()));
                                    Log.d(TAG, "conversation_word_id " + String.valueOf(getConversationWordId()));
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

                            MySingleton.getInstance(childViewHolder.buttonReject.getContext()).addToRequestQueue(stringRequest);
                        }
                    }
                });
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getWord() != null && getWord().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewWord, getWord(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getWord() != null) {
            name = getWord();
            Log.v(TAG, "filter called! " + getWord().toLowerCase().trim().contains(constraint));
        }
        return (getWord() != null && name.toLowerCase().trim().contains(constraint));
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
    static final class ChildViewHolder extends FlexibleViewHolder {

        private CardView cardViewRootLayout;

        private LinearLayout linearLayoutUser;
        private RelativeLayout relativeLayoutImageMain;
        private CircleImageView circleImageViewUserPic;
        private RelativeLayout relativeLayoutInnerTextViewUserAbb;
        private TextView textViewUserAbb;
        private TextView textViewUserName;

        private LinearLayout linearLayoutQuestion;
        private SquareLayout squareLayoutPic;
        private ImageView imageViewPic;
        private TextView textViewWord;

        private LinearLayout linearLayoutButtons;
        private Button buttonAccept;
        private Button buttonReject;
        private ProgressBar progressBar;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.linearLayoutUser = view.findViewById(R.id.linear_layout_user);
            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);
            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);

            this.linearLayoutQuestion = view.findViewById(R.id.linear_layout_question);
            this.squareLayoutPic = view.findViewById(R.id.square_layout_pic);
            this.imageViewPic = view.findViewById(R.id.image_view_pic);
            this.textViewWord = view.findViewById(R.id.text_view_word);

            this.linearLayoutButtons = view.findViewById(R.id.linear_layout_buttons);
            this.buttonAccept = view.findViewById(R.id.button_accept);
            this.buttonReject = view.findViewById(R.id.button_reject);

            this.progressBar = view.findViewById(R.id.progress_bar);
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
        return "ManageSchoolsGuestSchoolEnquirySubItem[" + super.toString() + "]";
    }

}