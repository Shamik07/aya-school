package in.thinktek.aayaa.viewholder.conversations.player;

import static in.thinktek.aayaa.tools.AppConstants.CONVERSATIONS_WORD_CAUGHT;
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

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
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
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;

/**
 * Created by shamik on 20-07-2016.
 */

public class ConversationsPlayerGameQuestionsSubItem extends ConversationsPlayerGameQuestionsAbstractModelItem<ConversationsPlayerGameQuestionsSubItem.ChildViewHolder>
        implements ISectionable<ConversationsPlayerGameQuestionsSubItem.ChildViewHolder, IHeader>,  IFilterable<String> {

    public static final String TAG = ConversationsPlayerGameQuestionsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;
    private Snackbar snackbar;

    public ConversationsPlayerGameQuestionsSubItem(String id) {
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
        return R.layout.list_item_conversation_player_game_question;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        // this will be highlighted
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

            if (getIsClosed() > 0) {
                holder.buttonCaught.setVisibility(View.GONE);
            } else if (getIsAnswered() > 0) {
                holder.buttonCaught.setVisibility(View.GONE);
            } else if (getIsPending() > 0) {
                holder.buttonCaught.setText("Pending");
                holder.buttonCaught.setVisibility(View.VISIBLE);
                holder.buttonCaught.setTypeface(AppConstants.mTypefaceHeading);
                holder.buttonCaught.setBackgroundColor(ContextCompat.getColor(holder.buttonCaught.getContext(),
                        R.color.ColorWarning));
                holder.buttonCaught.setTextColor(ContextCompat.getColor(holder.buttonCaught.getContext(),
                        R.color.ColorWhite));
            } else {
                holder.buttonCaught.setText("Caught");
                holder.buttonCaught.setVisibility(View.VISIBLE);
                holder.buttonCaught.setTypeface(AppConstants.mTypefaceHeading);
                holder.buttonCaught.setBackgroundColor(ContextCompat.getColor(holder.buttonCaught.getContext(),
                        R.color.MainColorPrimary));
                holder.buttonCaught.setTextColor(ContextCompat.getColor(holder.buttonCaught.getContext(),
                        R.color.ColorWhite));

                final ChildViewHolder childViewHolder = holder;
                holder.buttonCaught.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        childViewHolder.progressBar.setVisibility(View.VISIBLE);
                        childViewHolder.progressBar.animate();
                        childViewHolder.buttonCaught.setEnabled(false);

                        if (snackbar != null) {
                            snackbar.dismiss();
                        }
                        setSnackbar(getCoordinatorLayout(), "Sending. Please wait !", "info");

                        String url = URL_API + CONVERSATIONS_WORD_CAUGHT;
                        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                        if (IS_COMPRESSED > 0) {
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response CONVERSATIONS_WORD_CAUGHT " + response);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;
                                    childViewHolder.buttonCaught.setEnabled(true);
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
                                        setSnackbar(getCoordinatorLayout(), "Unable to complete action. Please try again", "alert");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    childViewHolder.buttonCaught.setEnabled(true);
                                    if (snackbar != null) {
                                        snackbar.dismiss();
                                    }
                                    childViewHolder.progressBar.setVisibility(View.GONE);
                                    setSnackbar(getCoordinatorLayout(), "Unable to complete action. Please try again", "alert");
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

                            MySingleton.getInstance(childViewHolder.buttonCaught.getContext()).addToRequestQueue(gZipRequest);
                        } else {
                            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response CONVERSATIONS_WORD_CAUGHT " + response);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;
                                    childViewHolder.buttonCaught.setEnabled(true);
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
                                        setSnackbar(getCoordinatorLayout(), "Unable to complete action. Please try again", "alert");
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    childViewHolder.buttonCaught.setEnabled(true);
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

                            MySingleton.getInstance(childViewHolder.buttonCaught.getContext()).addToRequestQueue(stringRequest);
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

        private LinearLayout linearLayoutQuestion;
        private SquareLayout squareLayoutPic;
        private ImageView imageViewPic;
        private TextView textViewWord;

        private Button buttonCaught;
        private ProgressBar progressBar;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.linearLayoutQuestion = view.findViewById(R.id.linear_layout_question);
            this.squareLayoutPic = view.findViewById(R.id.square_layout_pic);
            this.imageViewPic = view.findViewById(R.id.image_view_pic);
            this.textViewWord = view.findViewById(R.id.text_view_word);

            this.buttonCaught = view.findViewById(R.id.button_caught);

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