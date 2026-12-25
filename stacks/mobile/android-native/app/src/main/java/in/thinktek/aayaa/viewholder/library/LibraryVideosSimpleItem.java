package in.thinktek.aayaa.viewholder.library;

import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.ITEM_CLICK_COUNT_LIBRARY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.YoutubeVideoActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class LibraryVideosSimpleItem extends LibraryVideosAbstractModelItem<LibraryVideosSimpleItem.ParentViewHolder>
        implements IFlexible<LibraryVideosSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = LibraryVideosSimpleItem.class.getSimpleName();

    public LibraryVideosSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_library_videos;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, List<Object> payloads) {
        try {
            holder.cardViewLibraryVideos.setVisibility(getLibraryVideosRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewLibraryVideos.getVisibility() == View.VISIBLE) {
            holder.cardViewLibraryVideos.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewLibraryVideos.getContext(), ColorProvider.ColorCardBackground()));
            holder.cardViewLibraryVideos.setRadius(holder.cardViewLibraryVideos.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewLibraryVideos.setCardElevation(holder.cardViewLibraryVideos.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewLibraryVideos.setUseCompatPadding(false);

            if(USER_SUB_ACCOUNT_TYPE.equalsIgnoreCase("MaleStudentJr") ||
                    USER_SUB_ACCOUNT_TYPE.equalsIgnoreCase("FemaleStudentJr")){
                holder.squareLayoutKidsLibraryPic.setVisibility(View.VISIBLE);
                holder.linearLayoutMain.setVisibility(View.GONE);

                String libraryVideosImage = getLibraryVideosImageLink();
                if (libraryVideosImage != null) {
                    if (libraryVideosImage.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(libraryVideosImage)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewKidsLibraryPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(libraryVideosImage)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewKidsLibraryPic);
                    }
                } else {
                    Glide.with(holder.imageViewKidsLibraryPic.getContext()).clear(
                            holder.imageViewKidsLibraryPic.getRootView());
                    holder.imageViewKidsLibraryPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.imageViewKidsLibraryPic.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Log.d(TAG, "buttonClickCode Reached");
                        buttonClickCode(view);
                    }
                });
            }else{
                holder.squareLayoutKidsLibraryPic.setVisibility(View.GONE);

                holder.linearLayoutMain.setVisibility(View.VISIBLE);
                holder.squareLayoutLibraryVideosPic.setVisibility(View.VISIBLE);
                holder.textViewLibraryVideosTitle.setText(getLibraryVideosTitle());
                holder.textViewLibraryVideosTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewLibraryVideosTitle.setTextColor(ContextCompat.getColor(
                        holder.textViewLibraryVideosTitle.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewLibraryVideosAuthor.setText(getLibraryVideosAuthor());
                holder.textViewLibraryVideosAuthor.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLibraryVideosAuthor.setTextColor(ContextCompat.getColor(
                        holder.textViewLibraryVideosAuthor.getContext(), ColorProvider.ColorPrimaryText()));

                holder.textViewLibraryVideosDuration.setText(getLibraryVideosDuration());
                holder.textViewLibraryVideosDuration.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLibraryVideosDuration.setTextColor(ContextCompat.getColor(
                        holder.textViewLibraryVideosDuration.getContext(), ColorProvider.ColorPrimaryText()));

                holder.textViewLibraryVideosDescription.setText(getLibraryVideosDescription());
                holder.textViewLibraryVideosDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLibraryVideosDescription.setTextColor(ContextCompat.getColor(
                        holder.textViewLibraryVideosDescription.getContext(), ColorProvider.ColorSecondaryText()));

                String libraryVideosImage = getLibraryVideosImageLink();
                if (libraryVideosImage != null) {
                    if (libraryVideosImage.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(libraryVideosImage)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewLibraryVideosPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(libraryVideosImage)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewLibraryVideosPic);
                    }
                } else {
                    Glide.with(holder.imageViewLibraryVideosPic.getContext()).clear(
                            holder.imageViewLibraryVideosPic.getRootView());
                    holder.imageViewLibraryVideosPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.imageViewLibraryVideosPic.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        buttonClickCode(view);
                    }
                });
            }
        }
        
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getLibraryVideosTitle() != null && getLibraryVideosTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewLibraryVideosTitle, getLibraryVideosTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setLibraryVideosAdapterPosition(holder.getAdapterPosition());
    }

    private void buttonClickCode(View view){
        String url = URL_API + ITEM_CLICK_COUNT_LIBRARY;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response register " + response);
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

                    params.put("library_item_id", String.valueOf(getLibraryVideosId()));
                    params.put("type", "video");

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    Log.d(TAG, "library_item_id " + String.valueOf(getLibraryVideosId()));
                    Log.d(TAG, "type " + "video");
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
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
                    Log.d(TAG, "Response register " + response);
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

                    params.put("library_item_id", String.valueOf(getLibraryVideosId()));
                    params.put("type", "video");

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    Log.d(TAG, "library_item_id " + String.valueOf(getLibraryVideosId()));
                    Log.d(TAG, "type " + "video");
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
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                        /* Restart app maybe */
                        throw error;
                    }
                }
            });
            MySingleton.getInstance(view.getContext()).addToRequestQueue(stringRequest);
        }

        Intent launchNewIntent = new Intent(view.getContext(), YoutubeVideoActivity.class); //  YoutubeVideoActivity
        launchNewIntent.putExtra("video_id", getLibraryVideosYoutubeId());
        view.getContext().startActivity(launchNewIntent);

                        /*Intent intentBackUpPlayer = new Intent(view.getContext(), WebActivity.class);
                        intentBackUpPlayer.putExtra("URL",getLibraryVideosLink());
                        view.getContext().startActivity(intentBackUpPlayer);*/
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";
        if (getLibraryVideosTitle() != null) {
            name = getLibraryVideosTitle();
            Log.v(TAG, "filter called! " + getLibraryVideosTitle().toLowerCase().trim().contains(constraint));
        }
        return (getLibraryVideosTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewLibraryVideosTitle, textViewLibraryVideosAuthor, textViewLibraryVideosDuration,
                textViewLibraryVideosDescription;
        private CardView cardViewLibraryVideos;
        private SquareLayout squareLayoutKidsLibraryPic;
        private ImageView imageViewKidsLibraryPic;
        private LinearLayout linearLayoutMain;
        private SquareLayout squareLayoutLibraryVideosPic;
        private ImageView imageViewLibraryVideosPic;
        public Context mContext;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewLibraryVideos = view.findViewById(R.id.root_layout_library_videos);
            this.squareLayoutKidsLibraryPic = view.findViewById(R.id.square_layout_kids_library_videos_pic);
            this.imageViewKidsLibraryPic = view.findViewById(R.id.image_view_kids_library_videos_pic);
            this.linearLayoutMain = view.findViewById(R.id.linear_layout_main);
            this.squareLayoutLibraryVideosPic = view.findViewById(R.id.square_layout_library_videos_pic);
            this.imageViewLibraryVideosPic = view.findViewById(R.id.image_view_library_videos_pic);
            this.textViewLibraryVideosTitle = view.findViewById(R.id.text_view_library_videos_title);
            this.textViewLibraryVideosAuthor = view.findViewById(R.id.text_view_library_videos_author);
            this.textViewLibraryVideosDuration = view.findViewById(R.id.text_view_library_videos_duration);
            this.textViewLibraryVideosDescription = view.findViewById(R.id.text_view_library_videos_description);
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
        return "LibraryVideosSimpleItem[" + super.toString() + "]";
    }

}