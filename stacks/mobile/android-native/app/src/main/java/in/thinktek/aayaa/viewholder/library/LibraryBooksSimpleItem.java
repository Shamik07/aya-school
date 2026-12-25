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
import android.content.pm.PackageManager;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.browser.customtabs.CustomTabsIntent;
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

public class LibraryBooksSimpleItem extends LibraryBooksAbstractModelItem<LibraryBooksSimpleItem.ParentViewHolder>
        implements IFlexible<LibraryBooksSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = LibraryBooksSimpleItem.class.getSimpleName();

    public LibraryBooksSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_library_books;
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
            holder.cardViewRootLayout.setVisibility(getLibraryBooksRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(
                    holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            if(USER_SUB_ACCOUNT_TYPE.equalsIgnoreCase("MaleStudentJr") ||
                    USER_SUB_ACCOUNT_TYPE.equalsIgnoreCase("FemaleStudentJr")) {
                holder.squareLayoutKidsLibraryPic.setVisibility(View.VISIBLE);
                holder.linearLayoutMain.setVisibility(View.GONE);

                String libraryBooksImage = getLibraryBooksImageLink();
                if (libraryBooksImage != null) {
                    if (libraryBooksImage.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(libraryBooksImage)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewKidsLibraryPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(libraryBooksImage)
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
                holder.squareLayoutLibraryBooksPic.setVisibility(View.VISIBLE);
                holder.textViewLibraryBooksTitle.setText(getLibraryBooksTitle());
                holder.textViewLibraryBooksTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewLibraryBooksTitle.setTextColor(ContextCompat.getColor(
                        holder.textViewLibraryBooksTitle.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewLibraryBooksAuthor.setText(getLibraryBooksAuthor());
                holder.textViewLibraryBooksAuthor.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLibraryBooksAuthor.setTextColor(ContextCompat.getColor(
                        holder.textViewLibraryBooksAuthor.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewLibraryBooksPages.setText(getLibraryBooksPages());
                holder.textViewLibraryBooksPages.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLibraryBooksPages.setTextColor(ContextCompat.getColor(
                        holder.textViewLibraryBooksPages.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewLibraryBooksDescription.setText(getLibraryBooksDescription());
                holder.textViewLibraryBooksDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLibraryBooksDescription.setTextColor(ContextCompat.getColor(
                        holder.textViewLibraryBooksDescription.getContext(),
                        ColorProvider.ColorSecondaryText()));

                String libraryBooksImage = getLibraryBooksImageLink();
                if (libraryBooksImage != null) {
                    if (libraryBooksImage.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(libraryBooksImage)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewLibraryBooksPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(libraryBooksImage)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewLibraryBooksPic);
                    }
                } else {
                    Glide.with(holder.imageViewLibraryBooksPic.getContext()).clear(
                            holder.imageViewLibraryBooksPic.getRootView());
                    holder.imageViewLibraryBooksPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.buttonLibraryBooksButton.setText(R.string.open);
                holder.buttonLibraryBooksButton.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary("Main")));
            /*
            boolean appInstalled = appInstalledOrNot(getLibraryBooksStoreId());

            if(appInstalled){
                holder.buttonLibraryBooksButton.setText(R.string.open);
                holder.buttonLibraryBooksButton.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                 ColorProvider.ColorPrimary("Main")));
            }else{
                holder.buttonLibraryBooksButton.setText(R.string.download);
                holder.buttonLibraryBooksButton.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                ColorProvider.ColorPrimary("Guest")));
            }
            */
                holder.buttonLibraryBooksButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                    /*
                    if(appInstalledOrNot(getLibraryBooksStoreId())){
                        Intent LaunchIntent = view.getContext().getPackageManager()
                                .getLaunchIntentForPackage(getLibraryBooksStoreId());
                        view.getContext().startActivity(LaunchIntent);
                    }else{
                        try {
                            view.getContext().startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("market://details?id=" + getLibraryBooksStoreId())));
                        } catch (android.content.ActivityNotFoundException anfe) {
                            view.getContext().startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://play.google.com/store/books/details?id=" + getLibraryBooksStoreId())));
                        }
                    }
                    */
                        buttonClickCode(view);
                    }
                });
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getLibraryBooksTitle() != null && getLibraryBooksTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewLibraryBooksTitle, getLibraryBooksTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setLibraryBooksAdapterPosition(holder.getAdapterPosition());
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

                    params.put("library_item_id", String.valueOf(getLibraryBooksId()));
                    params.put("type", "book");

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    Log.d(TAG, "library_item_id " + String.valueOf(getLibraryBooksId()));
                    Log.d(TAG, "type " + "book");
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

                    params.put("library_item_id", String.valueOf(getLibraryBooksId()));
                    params.put("type", "book");

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    Log.d(TAG, "library_item_id " + String.valueOf(getLibraryBooksId()));
                    Log.d(TAG, "type " + "book");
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

        Uri uri = Uri.parse(getLibraryBooksLink());
        // create an intent builder
        CustomTabsIntent.Builder intentBuilder = new CustomTabsIntent.Builder();
        // Begin customizing
        // set toolbar colors
        intentBuilder.setToolbarColor(ContextCompat.getColor(view.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        intentBuilder.setSecondaryToolbarColor(ContextCompat.getColor(view.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        // set start and exit animations
        intentBuilder.setStartAnimations(view.getContext(), android.R.anim.slide_out_right,
                android.R.anim.slide_in_left);
        intentBuilder.setExitAnimations(view.getContext(), android.R.anim.slide_in_left,
                android.R.anim.slide_out_right);
        // build custom tabs intent
        CustomTabsIntent customTabsIntent = intentBuilder.build();
        // launch the url
        customTabsIntent.launchUrl(view.getContext(), uri);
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

        if (getLibraryBooksTitle() != null) {
            name = getLibraryBooksTitle();
            Log.v(TAG, "filter called! " + getLibraryBooksTitle().toLowerCase().trim().contains(constraint));
        }

        return (getLibraryBooksTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewLibraryBooksTitle, textViewLibraryBooksAuthor, textViewLibraryBooksPages,
                textViewLibraryBooksDescription;
        private CardView cardViewRootLayout;
        private SquareLayout squareLayoutKidsLibraryPic;
        private ImageView imageViewKidsLibraryPic;
        private LinearLayout linearLayoutMain;
        private SquareLayout squareLayoutLibraryBooksPic;
        private ImageView imageViewLibraryBooksPic;
        private Button buttonLibraryBooksButton;
        public Context mContext;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = view.findViewById(R.id.root_layout);
            this.squareLayoutKidsLibraryPic = view.findViewById(R.id.square_layout_kids_library_books_pic);
            this.imageViewKidsLibraryPic = view.findViewById(R.id.image_view_kids_library_books_pic);
            this.linearLayoutMain = view.findViewById(R.id.linear_layout_main);
            this.squareLayoutLibraryBooksPic = view.findViewById(R.id.square_layout_library_books_pic);
            this.imageViewLibraryBooksPic = view.findViewById(R.id.image_view_library_books_pic);
            this.textViewLibraryBooksTitle = view.findViewById(R.id.text_view_library_books_title);
            this.textViewLibraryBooksAuthor = view.findViewById(R.id.text_view_library_books_author);
            this.textViewLibraryBooksPages = view.findViewById(R.id.text_view_library_books_pages);
            this.textViewLibraryBooksDescription = view.findViewById(R.id.text_view_library_books_description);
            this.buttonLibraryBooksButton = view.findViewById(R.id.button_library_books_button);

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
        return "LibraryBooksSimpleItem[" + super.toString() + "]";
    }

}