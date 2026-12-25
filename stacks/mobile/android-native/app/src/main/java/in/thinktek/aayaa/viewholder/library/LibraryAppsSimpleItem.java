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
import android.content.pm.PackageManager;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.Button;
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
import in.thinktek.aayaa.tools.MyApplication;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;

/**
 * Created by shamik on 20-07-2016.
 */

public class LibraryAppsSimpleItem extends LibraryAppsAbstractModelItem<LibraryAppsSimpleItem.ParentViewHolder>
        implements IFlexible<LibraryAppsSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = LibraryAppsSimpleItem.class.getSimpleName();

    public LibraryAppsSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_library_apps;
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
            holder.rootLayout.setVisibility(getLibraryAppsRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setCardBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.rootLayout.setRadius(holder.rootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.rootLayout.setCardElevation(holder.rootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.rootLayout.setUseCompatPadding(false);

            if(USER_SUB_ACCOUNT_TYPE.equalsIgnoreCase("MaleStudentJr") ||
                    USER_SUB_ACCOUNT_TYPE.equalsIgnoreCase("FemaleStudentJr")){
                holder.squareLayoutKidsLibraryPic.setVisibility(View.VISIBLE);
                holder.linearLayoutMain.setVisibility(View.GONE);

                String libraryAppsImage = getLibraryAppsImageLink();
                if (libraryAppsImage != null) {
                    if (libraryAppsImage.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(libraryAppsImage)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewKidsLibraryPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(libraryAppsImage)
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
                holder.squareLayoutLibraryAppsPic.setVisibility(View.VISIBLE);
                holder.textViewLibraryAppsTitle.setText(getLibraryAppsTitle());
                holder.textViewLibraryAppsTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewLibraryAppsTitle.setTextColor(ContextCompat.getColor(
                        holder.textViewLibraryAppsTitle.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewLibraryAppsAuthor.setText(getLibraryAppsAuthor());
                holder.textViewLibraryAppsAuthor.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLibraryAppsAuthor.setTextColor(ContextCompat.getColor(
                        holder.textViewLibraryAppsAuthor.getContext(), ColorProvider.ColorPrimaryText()));

                holder.textViewLibraryAppsRatings.setText(getLibraryAppsRatings());
                holder.textViewLibraryAppsRatings.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLibraryAppsRatings.setTextColor(ContextCompat.getColor(
                        holder.textViewLibraryAppsRatings.getContext(), ColorProvider.ColorPrimaryText()));

                holder.textViewLibraryAppsDescription.setText(getLibraryAppsDescription());
                holder.textViewLibraryAppsDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLibraryAppsDescription.setTextColor(ContextCompat.getColor(
                        holder.textViewLibraryAppsDescription.getContext(), ColorProvider.ColorSecondaryText()));

                String libraryAppsImage = getLibraryAppsImageLink();
                if (libraryAppsImage != null) {
                    if (libraryAppsImage.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(libraryAppsImage)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewLibraryAppsPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(libraryAppsImage)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewLibraryAppsPic);
                    }
                } else {
                    Glide.with(holder.imageViewLibraryAppsPic.getContext()).clear(
                            holder.imageViewLibraryAppsPic.getRootView());
                    holder.imageViewLibraryAppsPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                boolean appInstalled = appInstalledOrNot(getLibraryAppsPackageName());
                if (appInstalled) {
                    holder.buttonLibraryAppsButton.setText(R.string.open);
                    holder.buttonLibraryAppsButton.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary("Main")));
                } else {
                    holder.buttonLibraryAppsButton.setText(R.string.download);
                    holder.buttonLibraryAppsButton.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary("Guest")));
                }

                holder.buttonLibraryAppsButton.setOnClickListener(new View.OnClickListener() {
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
                if (getLibraryAppsTitle() != null && getLibraryAppsTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewLibraryAppsTitle, getLibraryAppsTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setLibraryAppsAdapterPosition(holder.getAdapterPosition());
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

                    params.put("library_item_id", String.valueOf(getLibraryAppsId()));
                    params.put("type", "app");

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    Log.d(TAG, "library_item_id " + String.valueOf(getLibraryAppsId()));
                    Log.d(TAG, "type " + "app");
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

                    params.put("library_item_id", String.valueOf(getLibraryAppsId()));
                    params.put("type", "app");

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    Log.d(TAG, "library_item_id " + String.valueOf(getLibraryAppsId()));
                    Log.d(TAG, "type " + "app");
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

        if (appInstalledOrNot(getLibraryAppsPackageName())) {
            Intent LaunchIntent = view.getContext().getPackageManager()
                    .getLaunchIntentForPackage(getLibraryAppsPackageName());
            view.getContext().startActivity(LaunchIntent);
        } else {
            try {
                view.getContext().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getLibraryAppsPackageName())));
            } catch (android.content.ActivityNotFoundException anfe) {
                view.getContext().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + getLibraryAppsPackageName())));
            }
        }
    }

    private boolean appInstalledOrNot(String uri) {
        PackageManager pm = MyApplication.getAppContext().getPackageManager();
        boolean app_installed;
        try {
            pm.getPackageInfo(uri, PackageManager.GET_ACTIVITIES);
            app_installed = true;
        } catch (PackageManager.NameNotFoundException e) {
            app_installed = false;
        }
        return app_installed;
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";
        if (getLibraryAppsTitle() != null) {
            name = getLibraryAppsTitle();
            Log.v(TAG, "filter called! " + getLibraryAppsTitle().toLowerCase().trim().contains(constraint));
        }
        return (getLibraryAppsTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewLibraryAppsTitle, textViewLibraryAppsAuthor, textViewLibraryAppsRatings,
                textViewLibraryAppsDescription;
        private CardView rootLayout;
        private SquareLayout squareLayoutKidsLibraryPic;
        private ImageView imageViewKidsLibraryPic;
        private LinearLayout linearLayoutMain;
        private SquareLayout squareLayoutLibraryAppsPic;
        private ImageView imageViewLibraryAppsPic;
        private Button buttonLibraryAppsButton;
        public Context mContext;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.rootLayout = view.findViewById(R.id.root_layout);
            this.squareLayoutKidsLibraryPic = view.findViewById(R.id.square_layout_kids_library_apps_pic);
            this.imageViewKidsLibraryPic = view.findViewById(R.id.image_view_kids_library_apps_pic);
            this.linearLayoutMain = view.findViewById(R.id.linear_layout_main);
            this.squareLayoutLibraryAppsPic = view.findViewById(R.id.square_layout_library_apps_pic);
            this.imageViewLibraryAppsPic = view.findViewById(R.id.image_view_library_apps_pic);
            this.textViewLibraryAppsTitle = view.findViewById(R.id.text_view_library_apps_title);
            this.textViewLibraryAppsAuthor = view.findViewById(R.id.text_view_library_apps_author);
            this.textViewLibraryAppsRatings = view.findViewById(R.id.text_view_library_apps_ratings);
            this.textViewLibraryAppsDescription = view.findViewById(R.id.text_view_library_apps_description);
            this.buttonLibraryAppsButton = view.findViewById(R.id.button_library_apps_button);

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
        return "PopQuizLeaderBoardSimpleItem[" + super.toString() + "]";
    }

}