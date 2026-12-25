package in.thinktek.aayaa.viewholder.guest;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_DELETE_GUEST_SCHOOL_REVIEW;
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
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RatingBar;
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

public class GuestSchoolReviewSimpleItem extends GuestSchoolReviewAbstractModelItem<GuestSchoolReviewSimpleItem.ParentViewHolder>
        implements IFlexible<GuestSchoolReviewSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = GuestSchoolReviewSimpleItem.class.getSimpleName();

    public GuestSchoolReviewSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_guest_school_review;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, final List<Object> payloads) {
        try {
            holder.cardViewRootLayout.setVisibility(getGuestSchoolRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            final ParentViewHolder parentViewHolder = holder;

            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.ratingBar.setMax(5);
            holder.ratingBar.setNumStars(getStars());
            holder.ratingBar.setEnabled(false);

            holder.textViewTitle.setText(getTitle());
            holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewName.setText(getReviewUserName());
            holder.textViewName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewName.setTextColor(ContextCompat.getColor(holder.textViewName.getContext(),
                    ColorProvider.ColorPrimary(getReviewUserSubAccountType())));

            switch (getStars()) {
                case 0: {
                    holder.textViewWordRating.setText("Very bad");
                }
                break;

                case 1: {
                    holder.textViewWordRating.setText("Not good");
                }
                break;

                case 2: {
                    holder.textViewWordRating.setText("Quite okay");
                }
                break;

                case 3: {
                    holder.textViewWordRating.setText("Good");
                }
                break;

                case 4: {
                    holder.textViewWordRating.setText("Very good");
                }
                break;

                case 5: {
                    holder.textViewWordRating.setText("Excellent !!");
                }
                break;
            }

            holder.textViewWordRating.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewWordRating.setTextColor(ContextCompat.getColor(holder.textViewWordRating.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDate.setText("Date - " + getDateCreated());
            holder.textViewDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDate.setTextColor(ContextCompat.getColor(holder.textViewDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDescription.setText(getDescription());
            holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getReviewUserHasImage() > 0) {
                holder.circleImageViewPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutCircleImageView.setVisibility(View.VISIBLE);

                holder.relativeLayoutTextViewAbb.setVisibility(View.GONE);
                holder.textViewAbb.setVisibility(View.GONE);

                String imageLink = getReviewUserImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewPic.getContext()).clear(
                            holder.circleImageViewPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary(getReviewUserSubAccountType())));
                holder.circleImageViewPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewPic.setVisibility(View.GONE);
                holder.relativeLayoutCircleImageView.setVisibility(View.GONE);

                holder.relativeLayoutTextViewAbb.setVisibility(View.VISIBLE);
                holder.textViewAbb.setVisibility(View.VISIBLE);

                holder.textViewAbb.setText(getReviewUserAbb());
                holder.textViewAbb.setTypeface(mTypefaceHeading);

                holder.relativeLayoutTextViewAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutTextViewAbb.getContext(), CircleProvider.ColorDark(getReviewUserSubAccountType())));
                holder.textViewAbb.setBackground(ContextCompat.getDrawable(holder.textViewAbb.getContext(), CircleProvider.ColorDark(getReviewUserSubAccountType())));
            }

            if (getCanGoToContacts() > 0) {
                holder.relativeLayoutCircleMain.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("user_name", getReviewUserName());
                        launchNewIntent.putExtra("user_abb", getReviewUserAbb());
                        launchNewIntent.putExtra("user_has_image", getReviewUserHasImage());
                        launchNewIntent.putExtra("user_image_link", getReviewUserImageLink());
                        launchNewIntent.putExtra("user_sub_account_type", getReviewUserSubAccountType());
                        launchNewIntent.putExtra("user_is_online", 0);
                        launchNewIntent.putExtra("user_prime_id", getReviewUserPrimeId());
                        launchNewIntent.putExtra("user_account_id", getReviewUserAccountId());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin") ||
                    USER_ACCOUNT_TYPE.equalsIgnoreCase("main")) {
                holder.imageViewDelete.setVisibility(View.VISIBLE);
            } else if (getIsCreator() > 0) {
                holder.imageViewDelete.setVisibility(View.VISIBLE);
            } else {
                holder.imageViewDelete.setVisibility(View.GONE);
            }

            holder.imageViewDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                            view.getContext());
                    builder.setTitle("Remove review");
                    builder.setMessage("Do you want to delete this review ?");
                    builder.setNegativeButton("NO",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.dismiss();
                                }
                            });
                    builder.setPositiveButton("YES",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog,
                                                    int which) {
                                    dialog.dismiss();
                                    parentViewHolder.imageViewDelete.setEnabled(false);
                                    final ProgressDialog progressDialog;
                                    progressDialog = new ProgressDialog(parentViewHolder.imageViewDelete.getContext());
                                    progressDialog.setMessage("Deleting ....");
                                    progressDialog.setTitle("Delete review");
                                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                    progressDialog.show();
                                    String url = URL_API + SCHOOL_DELETE_GUEST_SCHOOL_REVIEW;
                                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                    if (IS_COMPRESSED > 0) {
                                        GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                Log.d(TAG, "Response SCHOOL_DELETE_GUEST_SCHOOL_REVIEW " + response);

                                                GsonBuilder builder = new GsonBuilder();
                                                Gson mGson = builder.create();
                                                boolean error, result;
                                                String errorMessage;
                                                parentViewHolder.imageViewDelete.setEnabled(true);
                                                if (!response.isEmpty()) {
                                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                    error = responseObjectModel.isError();
                                                    errorMessage = responseObjectModel.getErrorMessage();
                                                    if (error) {
                                                        setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                    } else {
                                                        result = responseObjectModel.getResponse();
                                                        if (result) {
                                                            setSnackbar(getCoordinatorLayout(), "Review deleted", "info");
                                                            adapter.removeItem(parentViewHolder.getAdapterPosition(), payloads);
                                                            adapter.notifyItemRangeChanged(parentViewHolder.getAdapterPosition(),
                                                                    adapter.getItemCount());
                                                            adapter.notifyDataSetChanged();
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to delete review. Please try again", "alert");
                                                        }
                                                    }
                                                    progressDialog.dismiss();
                                                } else {
                                                    setSnackbar(getCoordinatorLayout(), "Unable to delete review. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                    Log.d(TAG, "Response is empty error");
                                                }
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                parentViewHolder.imageViewDelete.setEnabled(true);
                                                setSnackbar(getCoordinatorLayout(), "Unable to delete review. Please try again", "alert");
                                                progressDialog.dismiss();
                                                error.printStackTrace();
                                                Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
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

                                                params.put("guest_review_id", String.valueOf(getGuestReviewId()));
                                                Log.d(TAG, "guest_review_id " + String.valueOf(getGuestReviewId()));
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
                                                    setSnackbar(getCoordinatorLayout(), "Something went wrong here ", "info");
                                                    throw error;
                                                }
                                            }
                                        });

                                        MySingleton.getInstance(parentViewHolder.imageViewDelete.getContext()).addToRequestQueue(gZipRequest);
                                    } else {
                                        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                            @Override
                                            public void onResponse(String response) {
                                                Log.d(TAG, "Response SCHOOL_DELETE_GUEST_SCHOOL_REVIEW " + response);

                                                GsonBuilder builder = new GsonBuilder();
                                                Gson mGson = builder.create();
                                                boolean error, result;
                                                String errorMessage;
                                                parentViewHolder.imageViewDelete.setEnabled(true);
                                                if (!response.isEmpty()) {
                                                    ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                    error = responseObjectModel.isError();
                                                    errorMessage = responseObjectModel.getErrorMessage();
                                                    if (error) {
                                                        setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                                    } else {
                                                        result = responseObjectModel.getResponse();
                                                        if (result) {
                                                            setSnackbar(getCoordinatorLayout(), "Review deleted", "info");
                                                            adapter.removeItem(parentViewHolder.getAdapterPosition(), payloads);
                                                            adapter.notifyItemRangeChanged(parentViewHolder.getAdapterPosition(),
                                                                    adapter.getItemCount());
                                                            adapter.notifyDataSetChanged();
                                                        } else {
                                                            setSnackbar(getCoordinatorLayout(), "Unable to delete review. Please try again", "alert");
                                                        }
                                                    }
                                                    progressDialog.dismiss();
                                                } else {
                                                    setSnackbar(getCoordinatorLayout(), "Unable to delete review. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                    Log.d(TAG, "Response is empty error");
                                                }
                                            }
                                        }, new Response.ErrorListener() {
                                            @Override
                                            public void onErrorResponse(VolleyError error) {
                                                parentViewHolder.imageViewDelete.setEnabled(true);
                                                setSnackbar(getCoordinatorLayout(), "Unable to delete review. Please try again", "alert");
                                                progressDialog.dismiss();
                                                error.printStackTrace();
                                                Log.d(TAG, "Response onErrorResponse " + String.valueOf(error));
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

                                                params.put("guest_review_id", String.valueOf(getGuestReviewId()));
                                                Log.d(TAG, "guest_review_id " + String.valueOf(getGuestReviewId()));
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
                                                    setSnackbar(getCoordinatorLayout(), "Something went wrong here ", "info");
                                                    throw error;
                                                }
                                            }
                                        });

                                        MySingleton.getInstance(parentViewHolder.imageViewDelete.getContext()).addToRequestQueue(stringRequest);
                                    }
                                }
                            });
                    builder.show();
                }
            });
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getReviewUserName() != null && getReviewUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewName, getReviewUserName(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setGuestSchoolAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getName().toLowerCase().trim().contains(constraint));
        String name = "";
        if (getReviewUserName() != null) {
            name = getReviewUserName();
            Log.v(TAG, "filter called! " + getReviewUserName().toLowerCase().trim().contains(constraint));
        }
        return (getReviewUserName() != null && name.toLowerCase().trim().contains(constraint));
    }

    public void setSnackbar(final View coordinatorLayout, final String message, String type) {
        switch (type) {
            case "alert":
                Snackbar snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "info":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "info_long":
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


        private CardView cardViewRootLayout;
        private ImageView imageViewDelete;
        private RatingBar ratingBar;
        private TextView textViewWordRating;

        private RelativeLayout relativeLayoutCircleMain;
        private RelativeLayout relativeLayoutCircleImageView;
        private CircleImageView circleImageViewPic;

        private RelativeLayout relativeLayoutTextViewAbb;
        private TextView textViewAbb;

        private TextView textViewName;
        private TextView textViewDate;
        private TextView textViewTitle;
        private TextView textViewDescription;
        public Context mContext;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.imageViewDelete = view.findViewById(R.id.image_view_delete);

            this.ratingBar = view.findViewById(R.id.rating_bar);
            this.textViewWordRating = view.findViewById(R.id.text_view_word_rating);

            this.relativeLayoutCircleMain = view.findViewById(R.id.relative_layout_circle_main);

            this.relativeLayoutCircleImageView = view.findViewById(R.id.relative_layout_circle_image_view_pic);
            this.circleImageViewPic = view.findViewById(R.id.circle_image_view_pic);

            this.relativeLayoutTextViewAbb = view.findViewById(R.id.relative_layout_inner_text_view_abb);
            this.textViewAbb = view.findViewById(R.id.text_view_abb);

            this.textViewName = view.findViewById(R.id.text_view_name);
            this.textViewDate = view.findViewById(R.id.text_view_date);
            this.textViewTitle = view.findViewById(R.id.text_view_review_title);
            this.textViewDescription = view.findViewById(R.id.text_view_description);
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
        return "GuestSchoolReviewSimpleItem[" + super.toString() + "]";
    }

}