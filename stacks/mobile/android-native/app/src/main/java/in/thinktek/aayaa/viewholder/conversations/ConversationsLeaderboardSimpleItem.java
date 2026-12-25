package in.thinktek.aayaa.viewholder.conversations;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.CONVERSATIONS_REMOVE_CONVERSATION_USER;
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
import in.thinktek.aayaa.ui.activity.UserProfileViewActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ConversationsLeaderboardSimpleItem extends ConversationsLeaderboardAbstractModelItem<ConversationsLeaderboardSimpleItem.ParentViewHolder>
        implements IFlexible<ConversationsLeaderboardSimpleItem.ParentViewHolder>, IFilterable<String>{

    public static final String TAG = ConversationsLeaderboardSimpleItem.class.getSimpleName();
    private Snackbar snackbar;

    public ConversationsLeaderboardSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_conversation_leader_board;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, List<Object> payloads) {
        // this will be highlighted
        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);

            holder.textViewUserName.setText(getUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorUserPrimaryText(getUserSubAccountType())));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewRank.setText(String.valueOf(getRank() + 1));
            holder.textViewRank.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewRank.setTextColor(ContextCompat.getColor(holder.textViewRank.getContext(),
                    R.color.ColorWhite));
            holder.textViewRank.setBackground(ContextCompat.getDrawable(holder.textViewRank.getContext(),
                    CircleProvider.ColorDark(getUserSubAccountType())));

            holder.textViewPointsTag.setText("Points - ");
            holder.textViewPointsTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewPointsTag.setTextColor(ContextCompat.getColor(holder.textViewPointsTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewPoints.setText(getPoints());
            holder.textViewPoints.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewPoints.setTextColor(ContextCompat.getColor(holder.textViewPoints.getContext(),
                    R.color.ColorWhite));
            holder.textViewPoints.setBackground(ContextCompat.getDrawable(holder.textViewPoints.getContext(),
                    CircleProvider.BubbleChat(getUserSubAccountType())));

            if (getUserHasProfilePic() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getUserProfilePic();
                Log.d("JSON", "imageLink Post " + imageLink);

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
                    Glide.with(holder.circleImageViewUserPic.getContext()).clear(
                            holder.circleImageViewUserPic.getRootView());
                    holder.circleImageViewUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.circleImageViewUserPic.getContext(),
                        ColorProvider.ColorPrimary(getUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getUserAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(getUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getUserSubAccountType())));
            }
        }

        if (getIsCreator() > 0) {
            if (getCurrentPlayerIsCreator() > 0) {
                if (getIsClosed() > 0) {
                    holder.buttonRemove.setVisibility(View.GONE);
                    holder.relativeLayoutImageMain.setEnabled(false);
                } else {
                    holder.buttonRemove.setVisibility(View.VISIBLE);
                    holder.relativeLayoutImageMain.setEnabled(true);
                }
            } else {
                holder.buttonRemove.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageMain.setEnabled(true);
            }
        } else {
            holder.buttonRemove.setVisibility(View.GONE);
            holder.relativeLayoutImageMain.setEnabled(true);
        }

        holder.buttonRemove.setTypeface(mTypefaceHeading);
        holder.buttonRemove.setBackgroundColor(ContextCompat.getColor(holder.buttonRemove.getContext(),
                R.color.ColorRed));
        holder.buttonRemove.setText("REMOVE");
        holder.buttonRemove.setTextColor(ContextCompat.getColor(holder.buttonRemove.getContext(),
                R.color.ColorWhite));

        final ParentViewHolder parentViewHolder = holder;
        final List tempPayloads = payloads;
        holder.buttonRemove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                parentViewHolder.progressBar.setVisibility(View.VISIBLE);
                parentViewHolder.progressBar.animate();
                parentViewHolder.buttonRemove.setEnabled(false);
                snackbar.dismiss();
                setSnackbar(getCoordinatorLayout(), "Removing subject. Please wait !", "info");

                String url = URL_API + CONVERSATIONS_REMOVE_CONVERSATION_USER;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if (IS_COMPRESSED > 0) {
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response CONVERSATIONS_REMOVE_CONVERSATION_USER " + response);
                            GsonBuilder builder = new GsonBuilder();
                            Gson mGson = builder.create();
                            boolean error, result;
                            String errorMessage;
                            parentViewHolder.buttonRemove.setEnabled(true);
                            parentViewHolder.progressBar.setVisibility(View.GONE);
                            snackbar.dismiss();
                            if (!response.isEmpty()) {
                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                error = responseObjectModel.isError();
                                errorMessage = responseObjectModel.getErrorMessage();
                                if (error) {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                } else {
                                    result = responseObjectModel.getResponse();
                                    if (result) {
                                        setSnackbar(getCoordinatorLayout(), "Player removed", "info");
                                        adapter.removeItem(parentViewHolder.getAdapterPosition(), tempPayloads);
                                        adapter.notifyItemRangeChanged(parentViewHolder.getAdapterPosition(),
                                                adapter.getItemCount());
                                        adapter.notifyDataSetChanged();
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                    }
                                }
                            } else {
                                setSnackbar(getCoordinatorLayout(), "Unable to remove player. Please try again", "alert");
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            parentViewHolder.buttonRemove.setEnabled(true);
                            snackbar.dismiss();
                            parentViewHolder.progressBar.setVisibility(View.GONE);
                            setSnackbar(getCoordinatorLayout(), "Unable to remove subject. Please try again", "alert");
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

                            params.put("conversation_player_id", String.valueOf(getConversationPlayerId()));
                            Log.d(TAG, "conversation_player_id " + String.valueOf(getConversationPlayerId()));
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
                            Log.d(TAG, "Response CONVERSATIONS_REMOVE_CONVERSATION_USER " + response);
                            GsonBuilder builder = new GsonBuilder();
                            Gson mGson = builder.create();
                            boolean error, result;
                            String errorMessage;
                            parentViewHolder.buttonRemove.setEnabled(true);
                            parentViewHolder.progressBar.setVisibility(View.GONE);
                            snackbar.dismiss();
                            if (!response.isEmpty()) {
                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                error = responseObjectModel.isError();
                                errorMessage = responseObjectModel.getErrorMessage();
                                if (error) {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                } else {
                                    result = responseObjectModel.getResponse();
                                    if (result) {
                                        setSnackbar(getCoordinatorLayout(), "Player removed", "info");
                                        adapter.removeItem(parentViewHolder.getAdapterPosition(), tempPayloads);
                                        adapter.notifyItemRangeChanged(parentViewHolder.getAdapterPosition(),
                                                adapter.getItemCount());
                                        adapter.notifyDataSetChanged();
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                    }
                                }
                            } else {
                                setSnackbar(getCoordinatorLayout(), "Unable to remove player. Please try again", "alert");
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            parentViewHolder.buttonRemove.setEnabled(true);
                            snackbar.dismiss();
                            parentViewHolder.progressBar.setVisibility(View.GONE);
                            setSnackbar(getCoordinatorLayout(), "Unable to remove player. Please try again", "alert");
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

                            params.put("conversation_player_id", String.valueOf(getConversationPlayerId()));
                            Log.d(TAG, "conversation_player_id " + String.valueOf(getConversationPlayerId()));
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
                launchNewIntent.putExtra("user_sub_account_type", getUserSubAccountType());
                launchNewIntent.putExtra("user_is_online", 0);
                launchNewIntent.putExtra("user_prime_id", getUserPrimeId());
                launchNewIntent.putExtra("user_account_id", getUserAccountId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getUserName() != null && getUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getUserName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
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

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewRank, textViewUserName, textViewPointsTag,
                textViewPoints;
        private Button buttonRemove;
        private View viewDivider;
        private ProgressBar progressBar;


        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewRank = view.findViewById(R.id.text_view_rank);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewPointsTag = view.findViewById(R.id.text_view_points_tag);
            this.textViewPoints = view.findViewById(R.id.text_view_points);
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
        return "AlumniManagementYearSimpleItem[" + super.toString() + "]";
    }

}