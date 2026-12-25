package in.thinktek.aayaa.viewholder.social.news;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.NEWS_FAV_NEWS_ARTICLE;
import static in.thinktek.aayaa.tools.AppConstants.NEWS_LIKE_NEWS_ARTICLE;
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

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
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
import in.thinktek.aayaa.ui.activity.NewsReadActivity;
import in.thinktek.aayaa.ui.activity.UserProfileViewActivity;
import in.thinktek.aayaa.ui.activity.chat.NewsChatActivity;
import in.thinktek.aayaa.ui.activity.createEditView.social.news.CreateEditViewNewsActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class NewsViewSubItem extends NewsViewAbstractModelItem<NewsViewSubItem.ChildViewHolder>
        implements ISectionable<NewsViewSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = NewsViewSubItem.class.getSimpleName();

    private IHeader header;
    private Snackbar snackbar;

    public NewsViewSubItem(String id) {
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
        return R.layout.list_item_view_news;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        try {
            holder.cardViewRootLayout.setVisibility(getNewsRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            final ChildViewHolder childViewHolder = holder;

            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.textViewUserName.setText(getStudentName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            if (getStudentUserSubAccountType() != null) {
                holder.textViewUserName.setTextColor(ContextCompat.getColor(
                        holder.textViewUserName.getContext(),
                        ColorProvider.ColorPrimary(getStudentUserSubAccountType())));
            }

            if (getIsPublished() > 0) {
                holder.textViewLikeCount.setVisibility(View.VISIBLE);
                holder.textViewCommentCount.setVisibility(View.VISIBLE);
                holder.imageViewLikeCount.setVisibility(View.VISIBLE);
                holder.imageViewCommentCount.setVisibility(View.VISIBLE);
                holder.linearLayoutViewNewsBottomButton.setVisibility(View.VISIBLE);
            } else {
                holder.textViewLikeCount.setVisibility(View.GONE);
                holder.textViewCommentCount.setVisibility(View.GONE);
                holder.imageViewLikeCount.setVisibility(View.GONE);
                holder.imageViewCommentCount.setVisibility(View.GONE);
                holder.linearLayoutViewNewsBottomButton.setVisibility(View.GONE);
            }

            holder.imageViewLikeCount.setImageDrawable(ContextCompat.getDrawable(
                    holder.imageViewLikeCount.getContext(),
                    R.drawable.ic_like_red_24dp));
            holder.imageViewCommentCount.setImageDrawable(ContextCompat.getDrawable(
                    holder.imageViewCommentCount.getContext(),
                    R.drawable.ic_comment_grey_800_24dp));

            holder.textViewLikeCount.setText(String.valueOf(getLikeCount()));
            holder.textViewLikeCount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLikeCount.setTextColor(ContextCompat.getColor(
                    holder.textViewLikeCount.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewCommentCount.setText(String.valueOf(getCommentCount()));
            holder.textViewCommentCount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCommentCount.setTextColor(ContextCompat.getColor(
                    holder.textViewCommentCount.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getHasFloatingHeadline()) {
                holder.textViewHeadline.setVisibility(View.GONE);
            } else {
                holder.textViewHeadline.setText(String.valueOf(getArticleHeadline()));
                holder.textViewHeadline.setVisibility(View.VISIBLE);
                holder.textViewHeadline.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewHeadline.setTextColor(ContextCompat.getColor(
                        holder.textViewHeadline.getContext(),
                        ColorProvider.ColorPrimaryText()));
            }

            if (getDatePublished() != null) {
                holder.textViewDate.setText(getDatePublished());
                holder.textViewDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDate.setTextColor(ContextCompat.getColor(
                        holder.textViewDate.getContext(),
                        ColorProvider.ColorSecondaryText()));
            }

            if (getStudentHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getStudentImageLink();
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

                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary(getStudentUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getStudentAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.textViewUserAbb.setTextColor(ContextCompat.getColor(holder.textViewUserAbb.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getStudentUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorPrimary(getStudentUserSubAccountType())));
            }


            String imageLinkNews = getArticleHeadlineImageLink();
            if (imageLinkNews != null) {
                if (imageLinkNews.endsWith("gif")) {
                    if (getHasViewed() > 0) {
                        Glide.with(holder.imageViewViewNewsPic.getContext())
                                .load(imageLinkNews)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewViewNewsPic);
                    } else {
                        Glide.with(holder.imageViewViewNewsPic.getContext())
                                .asBitmap()
                                .load(imageLinkNews)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewViewNewsPic);
                    }
                } else {
                    if (getHasViewed() > 0) {
                        Glide.with(holder.imageViewViewNewsPic.getContext())
                                .asBitmap()
                                .load(imageLinkNews)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter()
                                .bitmapTransform(
                                        new jp.wasabeef.glide.transformations.GrayscaleTransformation()))
                                .into(holder.imageViewViewNewsPic);

                        /*Glide.with(holder.imageViewViewNewsPic.getContext())
                                .asBitmap()
                                .load(imageLinkNews)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewViewNewsPic);

                        ColorMatrix colorMatrix = new ColorMatrix();
                        colorMatrix.setSaturation(0);
                        ColorMatrixColorFilter colorMatrixColorFilter =
                                new ColorMatrixColorFilter(colorMatrix);
                        holder.imageViewViewNewsPic.setColorFilter(colorMatrixColorFilter);*/
                    } else {
                        Glide.with(holder.imageViewViewNewsPic.getContext())
                                .asBitmap()
                                .load(imageLinkNews)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewViewNewsPic);
                    }
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(holder.imageViewViewNewsPic.getContext()).clear(
                        holder.imageViewViewNewsPic.getRootView());
                // remove the placeholder (optional); read comments below
                holder.imageViewViewNewsPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            holder.imageViewViewNewsPic.setContentDescription("News article front image for - " + getArticleHeadline());

            if (String.valueOf(USER_SUB_ACCOUNT_TYPE).equals("Guest")) {
                holder.imageViewComment.setVisibility(View.GONE);
                holder.imageViewFav.setVisibility(View.GONE);
                holder.linearLayoutViewNewsBottomButton.setWeightSum(1);

                holder.textViewViewNewsClassDivision.setText("School - " + getSchoolName());
                holder.textViewViewNewsClassDivision.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewViewNewsClassDivision.setTextColor(ContextCompat.getColor(holder.textViewViewNewsClassDivision.getContext(),
                        ColorProvider.ColorPrimaryText()));
            } else {
                holder.imageViewComment.setVisibility(View.VISIBLE);
                holder.imageViewFav.setVisibility(View.VISIBLE);
                holder.linearLayoutViewNewsBottomButton.setWeightSum(3);

                holder.textViewViewNewsClassDivision.setText("Class - " + getClassName() + ". Division - " + getDivName());
                holder.textViewViewNewsClassDivision.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewViewNewsClassDivision.setTextColor(ContextCompat.getColor(holder.textViewViewNewsClassDivision.getContext(),
                        ColorProvider.ColorPrimaryText()));
            }

            if (getHasLiked() > 0) {
                holder.imageViewLike.setImageDrawable(ContextCompat.getDrawable(holder.imageViewLike.getContext(),
                        R.drawable.ic_like_red_24dp));
            } else {
                holder.imageViewLike.setImageDrawable(ContextCompat.getDrawable(holder.imageViewLike.getContext(),
                        R.drawable.ic_like_border_grey_800_24dp));
            }

            if (IS_PRIME) {
                holder.imageViewUserIsOnline.setVisibility(View.VISIBLE);
                if (getStudentIsOnline() > 0) {
                    holder.imageViewUserIsOnline.setBackground(ContextCompat.getDrawable(holder.imageViewUserIsOnline.getContext(),
                            R.drawable.circle_user_available));
                } else {
                    holder.imageViewUserIsOnline.setBackground(ContextCompat.getDrawable(holder.imageViewUserIsOnline.getContext(),
                            R.drawable.circle_user_not_available));
                }
            } else {
                holder.imageViewUserIsOnline.setVisibility(View.GONE);
            }

            if (getHasCommented() > 0) {
                holder.imageViewComment.setImageDrawable(ContextCompat.getDrawable(holder.imageViewComment.getContext(),
                        R.drawable.ic_comment_main_24dp));
            } else {
                holder.imageViewComment.setImageDrawable(ContextCompat.getDrawable(holder.imageViewComment.getContext(),
                        R.drawable.ic_comment_grey_800_24dp));
            }

            if (getHasFav() > 0) {
                holder.imageViewFav.setImageDrawable(ContextCompat.getDrawable(holder.imageViewFav.getContext(),
                        R.drawable.ic_fav_yellow_24dp));
            } else {
                holder.imageViewFav.setImageDrawable(ContextCompat.getDrawable(holder.imageViewFav.getContext(),
                        R.drawable.ic_fav_border_grey_800_24dp));
            }

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            holder.imageViewLike.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    String url = URL_API + NEWS_LIKE_NEWS_ARTICLE;
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    if (General.isOnline()) {
                        if (IS_COMPRESSED > 0) {
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response register " + response);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;

                                    if (!response.isEmpty()) {
                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                        error = responseObjectModel.isError();
                                        errorMessage = responseObjectModel.getErrorMessage();
                                        if (error) {
                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                        } else {
                                            result = responseObjectModel.getResponse();
                                            if (result) {
                                                if (getHasLiked() > 0) {
                                                    childViewHolder.imageViewLike.setImageDrawable(ContextCompat.getDrawable(
                                                            childViewHolder.imageViewLike.getContext(),
                                                            R.drawable.ic_like_border_grey_800_24dp));
                                                    setHasLiked(0);
                                                } else {
                                                    childViewHolder.imageViewLike.setImageDrawable(ContextCompat.getDrawable(
                                                            childViewHolder.imageViewLike.getContext(),
                                                            R.drawable.ic_like_red_24dp));
                                                    setSnackbar(getCoordinatorLayout(), "Liked !", "confirm");
                                                    setHasLiked(1);
                                                }
                                            } else {
                                                if (getHasLiked() > 0) {
                                                    setSnackbar(getCoordinatorLayout(), "Error while trying to unlike article. Please try again !", "alert");
                                                } else {
                                                    setSnackbar(getCoordinatorLayout(), "Error while trying to like article. Please try again !", "alert");
                                                }
                                            }
                                        }
                                    } else {
                                        if (getHasLiked() > 0) {
                                            setSnackbar(getCoordinatorLayout(), "Error while trying to unlike article. Please try again !", "alert");
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), "Error while trying to like article. Please try again !", "alert");
                                        }
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    error.printStackTrace();
                                    if (getHasLiked() > 0) {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to unlike article. Please try again !", "alert");
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to like article. Please try again !", "alert");
                                    }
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

                                    params.put("news_published_id", String.valueOf(getNewsPublishedId()));
                                    Log.d(TAG, "news_published_id " + String.valueOf(getNewsPublishedId()));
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
                                    Log.d(TAG, "Response register " + response);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;

                                    if (!response.isEmpty()) {
                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                        error = responseObjectModel.isError();
                                        errorMessage = responseObjectModel.getErrorMessage();
                                        if (error) {
                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                        } else {
                                            result = responseObjectModel.getResponse();
                                            if (result) {
                                                if (getHasLiked() > 0) {
                                                    childViewHolder.imageViewLike.setImageDrawable(ContextCompat.getDrawable(
                                                            childViewHolder.imageViewLike.getContext(),
                                                            R.drawable.ic_like_border_grey_800_24dp));
                                                    setHasLiked(0);
                                                } else {
                                                    childViewHolder.imageViewLike.setImageDrawable(ContextCompat.getDrawable(
                                                            childViewHolder.imageViewLike.getContext(),
                                                            R.drawable.ic_like_red_24dp));
                                                    setSnackbar(getCoordinatorLayout(), "Liked !", "confirm");
                                                    setHasLiked(1);
                                                }
                                            } else {
                                                if (getHasLiked() > 0) {
                                                    setSnackbar(getCoordinatorLayout(), "Error while trying to unlike article. Please try again !", "alert");
                                                } else {
                                                    setSnackbar(getCoordinatorLayout(), "Error while trying to like article. Please try again !", "alert");
                                                }
                                            }
                                        }
                                    } else {
                                        if (getHasLiked() > 0) {
                                            setSnackbar(getCoordinatorLayout(), "Error while trying to unlike article. Please try again !", "alert");
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), "Error while trying to like article. Please try again !", "alert");
                                        }
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    error.printStackTrace();
                                    if (getHasLiked() > 0) {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to unlike article. Please try again !", "alert");
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to like article. Please try again !", "alert");
                                    }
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

                                    params.put("news_published_id", String.valueOf(getNewsPublishedId()));
                                    Log.d(TAG, "news_published_id " + String.valueOf(getNewsPublishedId()));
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
                    } else {
                        if (getHasLiked() > 0) {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to unlike article. No internet connection found!", "alert");
                        } else {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to like article.No internet connection found!", "alert");
                        }
                    }
                }
            });

            holder.imageViewFav.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    String url = URL_API + NEWS_FAV_NEWS_ARTICLE;
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                    if (General.isOnline()) {
                        if (IS_COMPRESSED > 0) {
                            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    Log.d(TAG, "Response register " + response);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;

                                    if (!response.isEmpty()) {
                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                        error = responseObjectModel.isError();
                                        errorMessage = responseObjectModel.getErrorMessage();
                                        if (error) {
                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                        } else {
                                            result = responseObjectModel.getResponse();
                                            if (result) {
                                                if (getHasFav() > 0) {
                                                    childViewHolder.imageViewFav.setImageDrawable(ContextCompat.getDrawable(childViewHolder.imageViewFav.getContext(),
                                                            R.drawable.ic_fav_border_grey_800_24dp));
                                                    setHasFav(0);
                                                } else {
                                                    childViewHolder.imageViewFav.setImageDrawable(ContextCompat.getDrawable(childViewHolder.imageViewFav.getContext(),
                                                            R.drawable.ic_fav_yellow_24dp));
                                                    setSnackbar(getCoordinatorLayout(), "Added to favorites !", "confirm");
                                                    setHasFav(1);
                                                }
                                            } else {
                                                if (getHasFav() > 0) {
                                                    setSnackbar(getCoordinatorLayout(), "Error while trying to un favorite article. Please try again !", "alert");
                                                } else {
                                                    setSnackbar(getCoordinatorLayout(), "Error while trying to favorite article. Please try again !", "alert");
                                                }
                                            }
                                        }
                                    } else {
                                        if (getHasFav() > 0) {
                                            setSnackbar(getCoordinatorLayout(), "Error while trying to un favorite article. Please try again !", "alert");
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), "Error while trying to favorite article. Please try again !", "alert");
                                        }
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    error.printStackTrace();
                                    if (getHasFav() > 0) {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to un favorite article. Please try again !", "alert");
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to favorite article. Please try again !", "alert");
                                    }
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

                                    params.put("news_published_id", String.valueOf(getNewsPublishedId()));
                                    Log.d(TAG, "news_published_id " + String.valueOf(getNewsPublishedId()));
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
                                    Log.d(TAG, "Response register " + response);
                                    GsonBuilder builder = new GsonBuilder();
                                    Gson mGson = builder.create();
                                    boolean error, result;
                                    String errorMessage;

                                    if (!response.isEmpty()) {
                                        ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                        error = responseObjectModel.isError();
                                        errorMessage = responseObjectModel.getErrorMessage();
                                        if (error) {
                                            setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                        } else {
                                            result = responseObjectModel.getResponse();
                                            if (result) {
                                                if (getHasFav() > 0) {
                                                    childViewHolder.imageViewFav.setImageDrawable(ContextCompat.getDrawable(
                                                            childViewHolder.imageViewFav.getContext(),
                                                            R.drawable.ic_fav_border_grey_800_24dp));
                                                    setHasFav(0);
                                                } else {
                                                    childViewHolder.imageViewFav.setImageDrawable(ContextCompat.getDrawable(
                                                            childViewHolder.imageViewFav.getContext(),
                                                            R.drawable.ic_fav_yellow_24dp));
                                                    setSnackbar(getCoordinatorLayout(), "Added to favorites !", "confirm");
                                                    setHasFav(1);
                                                }
                                            } else {
                                                if (getHasFav() > 0) {
                                                    setSnackbar(getCoordinatorLayout(), "Error while trying to un favorite article. Please try again !", "alert");
                                                } else {
                                                    setSnackbar(getCoordinatorLayout(), "Error while trying to favorite article. Please try again !", "alert");
                                                }
                                            }
                                        }
                                    } else {
                                        if (getHasFav() > 0) {
                                            setSnackbar(getCoordinatorLayout(), "Error while trying to un favorite article. Please try again !", "alert");
                                        } else {
                                            setSnackbar(getCoordinatorLayout(), "Error while trying to favorite article. Please try again !", "alert");
                                        }
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    error.printStackTrace();
                                    if (getHasFav() > 0) {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to un favorite article. Please try again !", "alert");
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to favorite article. Please try again !", "alert");
                                    }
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

                                    params.put("news_published_id", String.valueOf(getNewsPublishedId()));
                                    Log.d(TAG, "news_published_id " + String.valueOf(getNewsPublishedId()));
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
                    } else {
                        if (getHasFav() > 0) {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to un favorite article. No internet connection found !", "alert");
                        } else {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to favorite article. No internet connection found !", "alert");
                        }
                    }
                }
            });

            holder.imageViewComment.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), NewsChatActivity.class);
                    launchNewIntent.putExtra("news_title", getArticleHeadline());
                    launchNewIntent.putExtra("room", getRoom());
                    launchNewIntent.putExtra("news_published_id", getNewsPublishedId());
                    launchNewIntent.putExtra("is_mute", getIsMute());
                    launchNewIntent.putExtra("news_sub_title", "By - " + getStudentName());
                    launchNewIntent.putExtra("news_image_link", getArticleHeadlineImageLink());
                    launchNewIntent.putExtra("news_description", getClassName());
                    launchNewIntent.putExtra("news_user_sub_account_type", getStudentUserSubAccountType());
                    launchNewIntent.putExtra("date_created", getDatePublished());
                    view.getContext().startActivity(launchNewIntent);
                }
            });

            if (IS_PRIME) {
                holder.relativeLayoutImageMain.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("user_is_prime", 1);
                        launchNewIntent.putExtra("user_id", "1");
                        launchNewIntent.putExtra("user_name", getStudentName());
                        launchNewIntent.putExtra("user_abb", getStudentAbb());
                        launchNewIntent.putExtra("user_has_image", getStudentHasImage());
                        launchNewIntent.putExtra("user_image_link", getStudentImageLink());
                        launchNewIntent.putExtra("user_sub_account_type", getStudentUserSubAccountType());
                        launchNewIntent.putExtra("user_is_online", getStudentIsOnline());
                        launchNewIntent.putExtra("user_prime_id", getStudentUserPrimeId());
                        launchNewIntent.putExtra("user_account_id", getStudentId());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }

            if (getIsPublished() > 0) {
                holder.squareLayoutNewsPic.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), NewsReadActivity.class);
                        launchNewIntent.putExtra("news_published_id", getNewsPublishedId());
                        launchNewIntent.putExtra("is_creator", getIsCreator());
                        launchNewIntent.putExtra("has_liked", getHasLiked());
                        launchNewIntent.putExtra("has_viewed", getHasViewed());
                        launchNewIntent.putExtra("has_commented", getHasCommented());
                        launchNewIntent.putExtra("is_mute", getIsMute());
                        launchNewIntent.putExtra("has_fav", getHasFav());
                        launchNewIntent.putExtra("news_article_headline", getArticleHeadline());
                        launchNewIntent.putExtra("news_article_headline_image_link", getStudentImageLink());
                        launchNewIntent.putExtra("room", getRoom());
                        launchNewIntent.putExtra("student_name", getStudentName());
                        launchNewIntent.putExtra("student_user_sub_account_type", getStudentUserSubAccountType());
                        launchNewIntent.putExtra("student_has_image", getStudentHasImage());
                        launchNewIntent.putExtra("student_image_link", getStudentImageLink());
                        launchNewIntent.putExtra("student_abb", getStudentAbb());
                        launchNewIntent.putExtra("student_class_division", "Division - " + getDivName() + ", Class - " + getClassName());
                        launchNewIntent.putExtra("like_count", getLikeCount());
                        launchNewIntent.putExtra("comment_count", getCommentCount());
                        launchNewIntent.putExtra("news_date_published", getDatePublished());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });

                holder.linearLayoutUserDetails.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), NewsReadActivity.class);
                        launchNewIntent.putExtra("news_published_id", getNewsPublishedId());
                        launchNewIntent.putExtra("is_creator", getIsCreator());
                        launchNewIntent.putExtra("has_liked", getHasLiked());
                        launchNewIntent.putExtra("has_viewed", getHasViewed());
                        launchNewIntent.putExtra("has_commented", getHasCommented());
                        launchNewIntent.putExtra("is_mute", getIsMute());
                        launchNewIntent.putExtra("has_fav", getHasFav());
                        launchNewIntent.putExtra("news_article_headline", getArticleHeadline());
                        launchNewIntent.putExtra("news_article_headline_image_link", getStudentImageLink());
                        launchNewIntent.putExtra("news_comment_room", getRoom());
                        launchNewIntent.putExtra("news_student_name", getStudentName());
                        launchNewIntent.putExtra("news_student_user_sub_account_type", getStudentUserSubAccountType());
                        launchNewIntent.putExtra("news_student_has_image", getStudentHasImage());
                        launchNewIntent.putExtra("news_student_image_link", getStudentImageLink());
                        launchNewIntent.putExtra("news_student_abb", getStudentAbb());
                        launchNewIntent.putExtra("news_school_name", getSchoolName());
                        launchNewIntent.putExtra("news_class_name", getClassName());
                        launchNewIntent.putExtra("news_division_name", getDivName());
                        launchNewIntent.putExtra("news_like_count", getLikeCount());
                        launchNewIntent.putExtra("news_comment_count", getCommentCount());
                        launchNewIntent.putExtra("news_date_published", getDatePublished());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            } else {
                if (IS_PRIME) {
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewNewsActivity.class);
                            launchNewIntent.putExtra("type", "edit");
                            launchNewIntent.putExtra("activity_title", "Edit article - " + getArticleHeadline());
                            launchNewIntent.putExtra("news_id", getNewsId());
                            launchNewIntent.putExtra("is_creator", getIsCreator());
                            launchNewIntent.putExtra("headline", getArticleHeadline());
                            launchNewIntent.putExtra("image_link", getArticleHeadlineImageLink());
                            launchNewIntent.putExtra("is_published", getIsPublished());
                            launchNewIntent.putExtra("is_reviewed", getIsReviewed());
                            launchNewIntent.putExtra("review_text", getReviewText());
                            launchNewIntent.putExtra("is_submitted", getIsSubmitted());
                            launchNewIntent.putExtra("can_review", getCanReview());
                            view.getContext().startActivity(launchNewIntent);
                        }
                    });
                }
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getStudentName() != null && getStudentName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getStudentName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getStudentName() != null) {
            name = getStudentName();
            Log.v(TAG, "filter called! " + getStudentName().toLowerCase().trim().contains(constraint));
        }
        return (getStudentName() != null && name.toLowerCase().trim().contains(constraint));
    }

    public void setSnackbar(final View coordinatorLayout, final String message, String type) {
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
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewUserName, textViewViewNewsClassDivision, textViewLikeCount,
                textViewCommentCount, textViewDate, textViewUserAbb;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewUserPic,
                relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private ImageView imageViewViewNewsPic, imageViewLikeCount, imageViewCommentCount, imageViewLike,
                imageViewComment, imageViewFav, imageViewUserIsOnline;
        private CardView cardViewRootLayout;
        private LinearLayout linearLayoutViewNewsBottomButton, linearLayoutUserDetails;
        private TextView textViewHeadline;
        private SquareLayout squareLayoutNewsPic;
        private View viewDivider;


        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.view_news_root_layout);

            this.imageViewViewNewsPic = view.findViewById(R.id.image_view_headline_image);
            this.squareLayoutNewsPic = view.findViewById(R.id.square_layout_headline_image);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewUserPic = view.findViewById(R.id.relative_layout_image_view_user_pic);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);
            this.imageViewUserIsOnline = view.findViewById(R.id.image_view_user_is_online);

            this.linearLayoutUserDetails = view.findViewById(R.id.linear_layout_user_details);

            this.textViewUserName = view.findViewById(R.id.view_news_text_view_user_name);
            this.textViewViewNewsClassDivision = view.findViewById(R.id.view_news_text_view_user_division);

            this.imageViewLikeCount = view.findViewById(R.id.view_news_image_view_like_count);
            this.textViewLikeCount = view.findViewById(R.id.view_news_text_view_like_count);

            this.imageViewCommentCount = view.findViewById(R.id.image_view_comment_count);
            this.textViewCommentCount = view.findViewById(R.id.view_news_text_view_comment_count);

            this.textViewDate = view.findViewById(R.id.view_news_text_view_date);
            this.textViewHeadline = view.findViewById(R.id.text_view_headline);

            this.linearLayoutViewNewsBottomButton = view.findViewById(R.id.view_news_linear_layout_bottom_button);

            this.imageViewLike = view.findViewById(R.id.view_news_image_view_like);
            this.imageViewComment = view.findViewById(R.id.view_news_image_view_comment);
            this.imageViewFav = view.findViewById(R.id.view_news_image_view_fav);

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
        return "NoticeMySubItem[" + super.toString() + "]";
    }

}