package in.thinktek.aayaa.viewholder.social.discuss;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DISCUSS_DELETE_DISCUSS;
import static in.thinktek.aayaa.tools.AppConstants.DISCUSS_FAVORITE_DISCUSS;
import static in.thinktek.aayaa.tools.AppConstants.DISCUSS_FLAG_DISCUSS;
import static in.thinktek.aayaa.tools.AppConstants.DISCUSS_FLAG_REVIEWED_DISCUSS;
import static in.thinktek.aayaa.tools.AppConstants.DISCUSS_LIKE_DISCUSS;
import static in.thinktek.aayaa.tools.AppConstants.DISCUSS_SUBMIT_POLL_ANSWER_DISCUSS;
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
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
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
import com.daasuu.ahp.AnimateHorizontalProgressBar;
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
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.chat.DiscussCommentsChatActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class DiscussSimpleItem extends DiscussAbstractModelItem<DiscussSimpleItem.ParentViewHolder>
        implements IFlexible<DiscussSimpleItem.ParentViewHolder>, IFilterable<String>{

    public static final String TAG = DiscussSimpleItem.class.getSimpleName();

    public DiscussSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_discuss;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(final FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               final int position, List<Object> payloads) {

        final ParentViewHolder parentViewHolder = holder;

        try {
            holder.cardViewDiscuss.setVisibility(getDiscussRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewDiscuss.getVisibility() == View.VISIBLE) {
            holder.cardViewDiscuss.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewDiscuss.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewDiscuss.setRadius(holder.cardViewDiscuss.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewDiscuss.setCardElevation(holder.cardViewDiscuss.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewDiscuss.setUseCompatPadding(false);

            // Setting Header
            if (getCanReview() > 0) {
                holder.linearLayoutFlagCount.setVisibility(View.VISIBLE);

                holder.textViewFlagCount.setText(String.valueOf(getFlagCount()));
                holder.textViewFlagCount.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewFlagCount.setTextColor(ContextCompat.getColor(holder.textViewFlagCount.getContext(),
                        ColorProvider.ColorSecondaryText()));
            } else {
                holder.linearLayoutFlagCount.setVisibility(View.GONE);
            }

            holder.viewDividerOne.setBackgroundColor(ContextCompat.getColor(holder.viewDividerOne.getContext(),
                    ColorProvider.ColorBackground()));

            holder.viewDividerTwo.setBackgroundColor(ContextCompat.getColor(holder.viewDividerTwo.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewLikeCount.setText(String.valueOf(getDiscussLikeCount()));
            holder.textViewLikeCount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLikeCount.setTextColor(ContextCompat.getColor(holder.textViewLikeCount.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDate.setText(getDiscussDateCreated());
            holder.textViewDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDate.setTextColor(ContextCompat.getColor(holder.textViewDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewCommentCount.setText(String.valueOf(getDiscussMessagesCount()));
            holder.textViewCommentCount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCommentCount.setTextColor(ContextCompat.getColor(holder.textViewCommentCount.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewFavCount.setText(String.valueOf(getDiscussFavCount()));
            holder.textViewFavCount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFavCount.setTextColor(ContextCompat.getColor(holder.textViewFavCount.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getDiscussCreatedByDiscussUserHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutOuterCircleImageViewUser.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUser.setVisibility(View.GONE);
                holder.textViewAbbUser.setVisibility(View.GONE);

                String imageLink = getDiscussCreatedByDiscussUserImageLink();

                Log.d("JSON", "imageLink Pre " + imageLink);
                if (imageLink == null) {
                    imageLink = "http:\\/\\/scontent-a-fra.cdninstagram.com\\/hphotos-xpf1\\/t51.2885-15\\/s306x306\\/e15\\/10665483_429615813855717_1490926670_n.jpg";
                }

                imageLink = getDiscussCreatedByDiscussUserImageLink();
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
                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getDiscussCreatedByDiscussUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);
                holder.relativeLayoutOuterCircleImageViewUser.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUser.setVisibility(View.VISIBLE);
                holder.textViewAbbUser.setVisibility(View.VISIBLE);

                holder.textViewAbbUser.setText(getDiscussCreatedByDiscussUserAbb());
                holder.textViewAbbUser.setTypeface(mTypefaceHeading);
                holder.textViewAbbUser.setTextColor(ContextCompat.getColor(holder.textViewAbbUser.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewUser.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUser.getContext(),
                        CircleProvider.ColorDark(getDiscussCreatedByDiscussUserSubAccountType())));
                holder.textViewAbbUser.setBackground(ContextCompat.getDrawable(holder.textViewAbbUser.getContext(),
                        CircleProvider.ColorPrimary(getDiscussCreatedByDiscussUserSubAccountType())));
            }

            holder.textViewUserName.setText(getDiscussCreatedByDiscussUserName());
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorPrimary(getDiscussCreatedByDiscussUserSubAccountType())));
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);

            if (getDiscussSubtitle().equalsIgnoreCase("")) {
                holder.textViewSubTitle.setVisibility(View.GONE);
            } else {
                holder.textViewSubTitle.setVisibility(View.VISIBLE);
                holder.textViewSubTitle.setText(getDiscussSubtitle());
                holder.textViewSubTitle.setTextColor(ContextCompat.getColor(holder.textViewSubTitle.getContext(),
                        ColorProvider.ColorPrimaryText()));
                holder.textViewSubTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            }

            if (getDiscussUserIsDiscussCreator() > 0) {
                holder.imageViewFlagDelete.setImageDrawable(ContextCompat.getDrawable(holder.imageViewFlagDelete.getContext(), R.drawable.ic_delete_grey_800_24dp));
                holder.relativeLayoutImageViewFlagDelete.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewFlagDelete.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        deleteDiscuss(parentViewHolder.relativeLayoutImageViewFlagDelete.getContext(), adapter, position);
                    }
                });
            } else {
                holder.relativeLayoutImageViewFlagDelete.setVisibility(View.VISIBLE);
                if (getDiscussUserHasFlagged() > 0) {
                    holder.imageViewFlagDelete.setImageDrawable(ContextCompat.getDrawable(holder.imageViewFavorite.getContext(),
                            R.drawable.ic_flag_red_24dp));
                } else {
                    holder.imageViewFlagDelete.setImageDrawable(ContextCompat.getDrawable(holder.imageViewFavorite.getContext(),
                            R.drawable.ic_flag_outline_grey_800_24dp));
                }

                holder.relativeLayoutImageViewFlagDelete.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (getDiscussUserHasFlagged() == 1) {
                            flagDiscuss(view.getContext(), 0, parentViewHolder.imageViewFlagDelete, adapter);
                        } else {
                            flagDiscuss(view.getContext(), 1, parentViewHolder.imageViewFlagDelete, adapter);
                        }
                    }
                });
            }

            if (getDiscussUserHasFav() > 0) {
                holder.imageViewFavorite.setImageDrawable(ContextCompat.getDrawable(holder.imageViewFavorite.getContext(),
                        R.drawable.ic_fav_yellow_24dp));
            } else {
                holder.imageViewFavorite.setImageDrawable(ContextCompat.getDrawable(holder.imageViewFavorite.getContext(),
                        R.drawable.ic_fav_border_grey_800_24dp));
            }

            holder.imageViewFavorite.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (getDiscussUserHasFav() > 0) {
                        favDiscus(view.getContext(), 0, parentViewHolder.imageViewFavorite, adapter);
                    } else {
                        favDiscus(view.getContext(), 1, parentViewHolder.imageViewFavorite, adapter);
                    }
                }
            });

            if (getDiscussUserHasLiked() == 1) {
                holder.imageViewLike.setImageDrawable(ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.ic_like_red_24dp));
            } else {
                holder.imageViewLike.setImageDrawable(ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.ic_like_border_grey_800_24dp));
            }

            holder.imageViewLike.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (getDiscussUserHasLiked() == 1) {
                        likeDiscuss(view.getContext(), 0, parentViewHolder.imageViewLike, adapter);
                    } else {
                        likeDiscuss(view.getContext(), 1, parentViewHolder.imageViewLike, adapter);
                    }
                }
            });

            if (getDiscussHasImage() > 0) {
                holder.squareLayoutPic.setVisibility(View.VISIBLE);
                holder.imageViewPic.setVisibility(View.VISIBLE);

                String image = getDiscussImageLink();
                if (image != null) {
                    if (image.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(image)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(image)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPic);
                    }
                } else {
                    Glide.with(holder.circleImageViewUserPic.getContext()).clear(
                            holder.circleImageViewUserPic.getRootView());
                    holder.imageViewPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
            } else {
                holder.squareLayoutPic.setVisibility(View.GONE);
                holder.imageViewPic.setVisibility(View.GONE);
            }

            if (getHasMessage() > 0) {
                holder.textViewMessage.setVisibility(View.VISIBLE);
                holder.textViewMessage.setText(getDiscussMessage());
                holder.textViewMessage.setTypeface(mTypefaceHeading);
                holder.textViewMessage.setTextColor(ContextCompat.getColor(holder.textViewMessage.getContext(),
                        ColorProvider.ColorPrimaryText()));
            } else {
                holder.textViewMessage.setVisibility(View.GONE);
            }
        }

        setShowResultsOpened(false);

        if (getDiscussHasPoll() > 0) {
            holder.linearLayoutPollMain.setVisibility(View.VISIBLE);
            holder.linearLayoutPollButton.setVisibility(View.VISIBLE);
            holder.imageViewPollButton.setVisibility(View.VISIBLE);
            holder.textViewPollButton.setVisibility(View.VISIBLE);
            holder.textViewPollButton.setTypeface(mTypefaceSubHeading);

            holder.linearLayoutPollButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (getDiscussUserHasAnsweredPoll() == 1) {
                        Log.d(TAG, "linearLayoutPollResultMain onClick ");
                        if (isShowResultsOpened()) {
                            parentViewHolder.textViewPollButton.setText(R.string.show_results);
                            parentViewHolder.imageViewPollButton.setImageDrawable(
                                    ContextCompat.getDrawable(parentViewHolder.itemView.getContext(),
                                            R.drawable.ic_keyboard_arrow_down_grey_800_24dp));
                            setShowResultsOpened(false);
                            AnimationHelper.collapse(parentViewHolder.linearLayoutPollResultMain);
                            Log.d(TAG, "linearLayoutPollResultMain isShowResultsOpened collapse ");
                        } else {
                            parentViewHolder.textViewPollButton.setText(R.string.hide_results);
                            parentViewHolder.imageViewPollButton.setImageDrawable(
                                    ContextCompat.getDrawable(parentViewHolder.itemView.getContext(),
                                            R.drawable.ic_keyboard_arrow_up_grey_800_24dp));
                            setShowResultsOpened(true);
                            AnimationHelper.expand(parentViewHolder.linearLayoutPollResultMain);
                            Log.d(TAG, "linearLayoutPollResultMain isShowResultsOpened expand ");
                        }
                    } else {
                        setSnackbar(getCoordinatorLayout(), "Answer the poll first to view results !", "info");
                    }
                }
            });

            if (getDiscussUserHasAnsweredPoll() == 1) {

                if (isShowResultsOpened()) {
                    holder.textViewPollButton.setText(R.string.hide_results);
                    holder.imageViewPollButton.setImageDrawable(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.ic_keyboard_arrow_up_grey_800_24dp));
                } else {
                    holder.textViewPollButton.setText(R.string.show_results);
                    holder.imageViewPollButton.setImageDrawable(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.ic_keyboard_arrow_down_grey_800_24dp));
                }

                AnimationHelper.collapse(holder.linearLayoutPollResultMain);

                switch (getDiscussNumberOfOptions()) {
                    case 0: {
                        // Cant be 0 options
                    }
                    break;

                    case 1: {
                        // Cant be 1 options
                    }
                    break;

                    case 2: {
                        holder.linearLayoutPollResultOne.setVisibility(View.VISIBLE);

                        holder.textViewPollResultOne.setText("1.");
                        holder.textViewPollResultOne.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollResultOne.setTextColor(ContextCompat.getColor(holder.textViewPollResultOne.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollResultValueOne.setText(String.valueOf(getPollOneVoteCount()));
                        holder.textViewPollResultValueOne.setTypeface(mTypefaceHeading);
                        if (getDiscussUserAnsweredPollId() == getPollOneId()) {
                            holder.textViewPollResultOne.setTextColor(ContextCompat.getColor(holder.textViewPollResultOne.getContext(),
                                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        } else {
                            holder.textViewPollResultOne.setTextColor(ContextCompat.getColor(holder.textViewPollResultOne.getContext(),
                                    ColorProvider.ColorPrimaryText()));
                        }

                        holder.animateProgressBarOne.setProgress(getPollOneVoteCount());
                        holder.animateProgressBarOne.setMax(getDiscussTotalVoteCount());


                        holder.linearLayoutPollResultTwo.setVisibility(View.VISIBLE);

                        holder.textViewPollResultTwo.setText("2.");
                        holder.textViewPollResultTwo.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollResultTwo.setTextColor(ContextCompat.getColor(holder.textViewPollResultTwo.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollResultValueTwo.setText(String.valueOf(getPollTwoVoteCount()));
                        holder.textViewPollResultValueTwo.setTypeface(mTypefaceHeading);
                        if (getDiscussUserAnsweredPollId() == getPollTwoId()) {
                            holder.textViewPollResultTwo.setTextColor(ContextCompat.getColor(holder.textViewPollResultTwo.getContext(),
                                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        } else {
                            holder.textViewPollResultTwo.setTextColor(ContextCompat.getColor(holder.textViewPollResultTwo.getContext(),
                                    ColorProvider.ColorPrimaryText()));
                        }

                        holder.animateProgressBarTwo.setProgress(getPollTwoVoteCount());
                        holder.animateProgressBarTwo.setMax(getDiscussTotalVoteCount());


                        holder.linearLayoutPollResultThree.setVisibility(View.GONE);
                        holder.linearLayoutPollResultFour.setVisibility(View.GONE);
                        holder.linearLayoutPollResultFive.setVisibility(View.GONE);

                        holder.linearLayoutPollOne.setVisibility(View.VISIBLE);
                        holder.textViewPollTagOne.setVisibility(View.VISIBLE);
                        holder.checkBoxPollOne.setVisibility(View.VISIBLE);
                        holder.textViewPollOne.setVisibility(View.VISIBLE);

                        holder.linearLayoutPollTwo.setVisibility(View.VISIBLE);
                        holder.textViewPollTagTwo.setVisibility(View.VISIBLE);
                        holder.checkBoxPollTwo.setVisibility(View.VISIBLE);
                        holder.textViewPollTwo.setVisibility(View.VISIBLE);


                        holder.textViewPollTagOne.setText("1.");
                        holder.textViewPollTagOne.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagOne.setTextColor(ContextCompat.getColor(holder.textViewPollTagOne.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollOne.setText(getPollOneTitle());
                        holder.textViewPollOne.setTypeface(mTypefaceHeading);
                        holder.textViewPollOne.setTextColor(ContextCompat.getColor(holder.textViewPollOne.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.textViewPollTagTwo.setText("2.");
                        holder.textViewPollTagTwo.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagTwo.setTextColor(ContextCompat.getColor(holder.textViewPollTagTwo.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollTwo.setText(getPollTwoTitle());
                        holder.textViewPollTwo.setTypeface(mTypefaceHeading);
                        holder.textViewPollTwo.setTextColor(ContextCompat.getColor(holder.textViewPollTwo.getContext(),
                                ColorProvider.ColorPrimaryText()));


                        if (getDiscussUserAnsweredPollId() == getPollOneId()) {
                            holder.checkBoxPollOne.setClickable(false);
                            holder.checkBoxPollOne.setChecked(true);

                            holder.checkBoxPollTwo.setClickable(false);
                            holder.checkBoxPollTwo.setChecked(false);
                            holder.checkBoxPollTwo.setVisibility(View.INVISIBLE);
                        }

                        if (getDiscussUserAnsweredPollId() == getPollTwoId()) {
                            holder.checkBoxPollTwo.setClickable(false);
                            holder.checkBoxPollTwo.setChecked(true);

                            holder.checkBoxPollOne.setClickable(false);
                            holder.checkBoxPollOne.setChecked(false);
                            holder.checkBoxPollOne.setVisibility(View.INVISIBLE);
                        }

                        holder.linearLayoutPollThree.setVisibility(View.GONE);
                        holder.textViewPollTagThree.setVisibility(View.GONE);
                        holder.checkBoxPollThree.setVisibility(View.GONE);
                        holder.textViewPollThree.setVisibility(View.GONE);

                        holder.linearLayoutPollFour.setVisibility(View.GONE);
                        holder.textViewPollTagFour.setVisibility(View.GONE);
                        holder.checkBoxPollFour.setVisibility(View.GONE);
                        holder.textViewPollFour.setVisibility(View.GONE);

                        holder.linearLayoutPollFive.setVisibility(View.GONE);
                        holder.textViewPollTagFive.setVisibility(View.GONE);
                        holder.checkBoxPollFive.setVisibility(View.GONE);
                        holder.textViewPollFive.setVisibility(View.GONE);
                    }
                    break;

                    case 3: {
                        holder.linearLayoutPollResultOne.setVisibility(View.VISIBLE);

                        holder.textViewPollResultOne.setText("1.");
                        holder.textViewPollResultOne.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollResultOne.setTextColor(ContextCompat.getColor(holder.textViewPollResultOne.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollResultValueOne.setText(String.valueOf(getPollOneVoteCount()));
                        holder.textViewPollResultValueOne.setTypeface(mTypefaceHeading);
                        if (getDiscussUserAnsweredPollId() == getPollOneId()) {
                            holder.textViewPollResultOne.setTextColor(ContextCompat.getColor(holder.textViewPollResultOne.getContext(),
                                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        } else {
                            holder.textViewPollResultOne.setTextColor(ContextCompat.getColor(holder.textViewPollResultOne.getContext(),
                                    ColorProvider.ColorPrimaryText()));
                        }

                        holder.animateProgressBarOne.setProgress(getPollOneVoteCount());
                        holder.animateProgressBarOne.setMax(getDiscussTotalVoteCount());


                        holder.linearLayoutPollResultTwo.setVisibility(View.VISIBLE);

                        holder.textViewPollResultTwo.setText("2.");
                        holder.textViewPollResultTwo.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollResultTwo.setTextColor(ContextCompat.getColor(holder.textViewPollResultTwo.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollResultValueTwo.setText(String.valueOf(getPollTwoVoteCount()));
                        holder.textViewPollResultValueTwo.setTypeface(mTypefaceHeading);
                        if (getDiscussUserAnsweredPollId() == getPollTwoId()) {
                            holder.textViewPollResultTwo.setTextColor(ContextCompat.getColor(holder.textViewPollResultTwo.getContext(),
                                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        } else {
                            holder.textViewPollResultTwo.setTextColor(ContextCompat.getColor(holder.textViewPollResultTwo.getContext(),
                                    ColorProvider.ColorPrimaryText()));
                        }

                        holder.animateProgressBarTwo.setProgress(getPollTwoVoteCount());
                        holder.animateProgressBarTwo.setMax(getDiscussTotalVoteCount());


                        holder.linearLayoutPollResultThree.setVisibility(View.VISIBLE);

                        holder.textViewPollResultThree.setText("3.");
                        holder.textViewPollResultThree.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollResultThree.setTextColor(ContextCompat.getColor(holder.textViewPollResultThree.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollResultValueThree.setText(String.valueOf(getPollThreeVoteCount()));
                        holder.textViewPollResultValueThree.setTypeface(mTypefaceHeading);
                        if (getDiscussUserAnsweredPollId() == getPollThreeId()) {
                            holder.textViewPollResultThree.setTextColor(ContextCompat.getColor(holder.textViewPollResultThree.getContext(),
                                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        } else {
                            holder.textViewPollResultThree.setTextColor(ContextCompat.getColor(holder.textViewPollResultThree.getContext(),
                                    ColorProvider.ColorPrimaryText()));
                        }

                        holder.animateProgressBarThree.setProgress(getPollThreeVoteCount());
                        holder.animateProgressBarThree.setMax(getDiscussTotalVoteCount());


                        holder.linearLayoutPollResultFour.setVisibility(View.GONE);
                        holder.linearLayoutPollResultFive.setVisibility(View.GONE);

                        holder.linearLayoutPollOne.setVisibility(View.VISIBLE);
                        holder.textViewPollTagOne.setVisibility(View.VISIBLE);
                        holder.checkBoxPollOne.setVisibility(View.VISIBLE);
                        holder.textViewPollOne.setVisibility(View.VISIBLE);

                        holder.linearLayoutPollTwo.setVisibility(View.VISIBLE);
                        holder.textViewPollTagTwo.setVisibility(View.VISIBLE);
                        holder.checkBoxPollTwo.setVisibility(View.VISIBLE);
                        holder.textViewPollTwo.setVisibility(View.VISIBLE);

                        holder.linearLayoutPollThree.setVisibility(View.VISIBLE);
                        holder.textViewPollTagThree.setVisibility(View.VISIBLE);
                        holder.checkBoxPollThree.setVisibility(View.VISIBLE);
                        holder.textViewPollThree.setVisibility(View.VISIBLE);


                        holder.textViewPollTagOne.setText("1.");
                        holder.textViewPollTagOne.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagOne.setTextColor(ContextCompat.getColor(holder.textViewPollTagOne.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollOne.setText(getPollOneTitle());
                        holder.textViewPollOne.setTypeface(mTypefaceHeading);
                        holder.textViewPollOne.setTextColor(ContextCompat.getColor(holder.textViewPollOne.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.textViewPollTagTwo.setText("2.");
                        holder.textViewPollTagTwo.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagTwo.setTextColor(ContextCompat.getColor(holder.textViewPollTagTwo.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollTwo.setText(getPollTwoTitle());
                        holder.textViewPollTwo.setTypeface(mTypefaceHeading);
                        holder.textViewPollTwo.setTextColor(ContextCompat.getColor(holder.textViewPollTwo.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.textViewPollTagThree.setText("3.");
                        holder.textViewPollTagThree.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagThree.setTextColor(ContextCompat.getColor(holder.textViewPollTagThree.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollThree.setText(getPollThreeTitle());
                        holder.textViewPollThree.setTypeface(mTypefaceHeading);
                        holder.textViewPollThree.setTextColor(ContextCompat.getColor(holder.textViewPollThree.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        if (getDiscussUserAnsweredPollId() == getPollOneId()) {
                            holder.checkBoxPollOne.setClickable(false);
                            holder.checkBoxPollOne.setChecked(true);

                            holder.checkBoxPollTwo.setClickable(false);
                            holder.checkBoxPollTwo.setChecked(false);
                            holder.checkBoxPollTwo.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollThree.setClickable(false);
                            holder.checkBoxPollThree.setChecked(false);
                            holder.checkBoxPollThree.setVisibility(View.INVISIBLE);
                        }

                        if (getDiscussUserAnsweredPollId() == getPollTwoId()) {
                            holder.checkBoxPollTwo.setClickable(false);
                            holder.checkBoxPollTwo.setChecked(true);

                            holder.checkBoxPollOne.setClickable(false);
                            holder.checkBoxPollOne.setChecked(false);
                            holder.checkBoxPollOne.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollThree.setClickable(false);
                            holder.checkBoxPollThree.setChecked(false);
                            holder.checkBoxPollThree.setVisibility(View.INVISIBLE);
                        }

                        if (getDiscussUserAnsweredPollId() == getPollThreeId()) {
                            holder.checkBoxPollThree.setClickable(false);
                            holder.checkBoxPollThree.setChecked(true);

                            holder.checkBoxPollOne.setClickable(false);
                            holder.checkBoxPollOne.setChecked(false);
                            holder.checkBoxPollOne.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollTwo.setClickable(false);
                            holder.checkBoxPollTwo.setChecked(false);
                            holder.checkBoxPollTwo.setVisibility(View.INVISIBLE);
                        }

                        holder.linearLayoutPollFour.setVisibility(View.GONE);
                        holder.textViewPollTagFour.setVisibility(View.GONE);
                        holder.checkBoxPollFour.setVisibility(View.GONE);
                        holder.textViewPollFour.setVisibility(View.GONE);

                        holder.linearLayoutPollFive.setVisibility(View.GONE);
                        holder.textViewPollTagFive.setVisibility(View.GONE);
                        holder.checkBoxPollFive.setVisibility(View.GONE);
                        holder.textViewPollFive.setVisibility(View.GONE);
                    }
                    break;

                    case 4: {
                        holder.linearLayoutPollResultOne.setVisibility(View.VISIBLE);

                        holder.textViewPollResultOne.setText("1.");
                        holder.textViewPollResultOne.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollResultOne.setTextColor(ContextCompat.getColor(holder.textViewPollResultOne.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollResultValueOne.setText(String.valueOf(getPollOneVoteCount()));
                        holder.textViewPollResultValueOne.setTypeface(mTypefaceHeading);
                        if (getDiscussUserAnsweredPollId() == getPollOneId()) {
                            holder.textViewPollResultOne.setTextColor(ContextCompat.getColor(holder.textViewPollResultOne.getContext(),
                                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        } else {
                            holder.textViewPollResultOne.setTextColor(ContextCompat.getColor(holder.textViewPollResultOne.getContext(),
                                    ColorProvider.ColorPrimaryText()));
                        }

                        holder.animateProgressBarOne.setProgress(getPollOneVoteCount());
                        holder.animateProgressBarOne.setMax(getDiscussTotalVoteCount());


                        holder.linearLayoutPollResultTwo.setVisibility(View.VISIBLE);

                        holder.textViewPollResultTwo.setText("2.");
                        holder.textViewPollResultTwo.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollResultTwo.setTextColor(ContextCompat.getColor(holder.textViewPollResultTwo.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollResultValueTwo.setText(String.valueOf(getPollTwoVoteCount()));
                        holder.textViewPollResultValueTwo.setTypeface(mTypefaceHeading);
                        if (getDiscussUserAnsweredPollId() == getPollTwoId()) {
                            holder.textViewPollResultTwo.setTextColor(ContextCompat.getColor(holder.textViewPollResultTwo.getContext(),
                                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        } else {
                            holder.textViewPollResultTwo.setTextColor(ContextCompat.getColor(holder.textViewPollResultTwo.getContext(),
                                    ColorProvider.ColorPrimaryText()));
                        }

                        holder.animateProgressBarTwo.setProgress(getPollTwoVoteCount());
                        holder.animateProgressBarTwo.setMax(getDiscussTotalVoteCount());


                        holder.linearLayoutPollResultThree.setVisibility(View.VISIBLE);

                        holder.textViewPollResultThree.setText("3.");
                        holder.textViewPollResultThree.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollResultThree.setTextColor(ContextCompat.getColor(holder.textViewPollResultThree.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollResultValueThree.setText(String.valueOf(getPollThreeVoteCount()));
                        holder.textViewPollResultValueThree.setTypeface(mTypefaceHeading);
                        if (getDiscussUserAnsweredPollId() == getPollThreeId()) {
                            holder.textViewPollResultThree.setTextColor(ContextCompat.getColor(holder.textViewPollResultThree.getContext(),
                                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        } else {
                            holder.textViewPollResultThree.setTextColor(ContextCompat.getColor(holder.textViewPollResultThree.getContext(),
                                    ColorProvider.ColorPrimaryText()));
                        }

                        holder.animateProgressBarThree.setProgress(getPollThreeVoteCount());
                        holder.animateProgressBarThree.setMax(getDiscussTotalVoteCount());


                        holder.linearLayoutPollResultFour.setVisibility(View.VISIBLE);

                        holder.textViewPollResultFour.setText("4.");
                        holder.textViewPollResultFour.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollResultFour.setTextColor(ContextCompat.getColor(holder.textViewPollResultFour.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollResultValueFour.setText(String.valueOf(getPollFourVoteCount()));
                        holder.textViewPollResultValueFour.setTypeface(mTypefaceHeading);
                        if (getDiscussUserAnsweredPollId() == getPollFourId()) {
                            holder.textViewPollResultFour.setTextColor(ContextCompat.getColor(holder.textViewPollResultFour.getContext(),
                                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        } else {
                            holder.textViewPollResultFour.setTextColor(ContextCompat.getColor(holder.textViewPollResultFour.getContext(),
                                    ColorProvider.ColorPrimaryText()));
                        }

                        holder.animateProgressBarFour.setProgress(getPollFourVoteCount());
                        holder.animateProgressBarFour.setMax(getDiscussTotalVoteCount());


                        holder.linearLayoutPollResultFive.setVisibility(View.GONE);

                        holder.linearLayoutPollOne.setVisibility(View.VISIBLE);
                        holder.textViewPollTagOne.setVisibility(View.VISIBLE);
                        holder.checkBoxPollOne.setVisibility(View.VISIBLE);
                        holder.textViewPollOne.setVisibility(View.VISIBLE);

                        holder.linearLayoutPollTwo.setVisibility(View.VISIBLE);
                        holder.textViewPollTagTwo.setVisibility(View.VISIBLE);
                        holder.checkBoxPollTwo.setVisibility(View.VISIBLE);
                        holder.textViewPollTwo.setVisibility(View.VISIBLE);

                        holder.linearLayoutPollThree.setVisibility(View.VISIBLE);
                        holder.textViewPollTagThree.setVisibility(View.VISIBLE);
                        holder.checkBoxPollThree.setVisibility(View.VISIBLE);
                        holder.textViewPollThree.setVisibility(View.VISIBLE);

                        holder.linearLayoutPollFour.setVisibility(View.VISIBLE);
                        holder.textViewPollTagFour.setVisibility(View.VISIBLE);
                        holder.checkBoxPollFour.setVisibility(View.VISIBLE);
                        holder.textViewPollFour.setVisibility(View.VISIBLE);

                        holder.textViewPollTagOne.setText("1.");
                        holder.textViewPollTagOne.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagOne.setTextColor(ContextCompat.getColor(holder.textViewPollTagOne.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollOne.setText(getPollOneTitle());
                        holder.textViewPollOne.setTypeface(mTypefaceHeading);
                        holder.textViewPollOne.setTextColor(ContextCompat.getColor(holder.textViewPollOne.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.textViewPollTagTwo.setText("2.");
                        holder.textViewPollTagTwo.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagTwo.setTextColor(ContextCompat.getColor(holder.textViewPollTagTwo.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollTwo.setText(getPollTwoTitle());
                        holder.textViewPollTwo.setTypeface(mTypefaceHeading);
                        holder.textViewPollTwo.setTextColor(ContextCompat.getColor(holder.textViewPollTwo.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.textViewPollTagThree.setText("3.");
                        holder.textViewPollTagThree.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagThree.setTextColor(ContextCompat.getColor(holder.textViewPollTagThree.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollThree.setText(getPollThreeTitle());
                        holder.textViewPollThree.setTypeface(mTypefaceHeading);
                        holder.textViewPollThree.setTextColor(ContextCompat.getColor(holder.textViewPollThree.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.textViewPollTagFour.setText("4.");
                        holder.textViewPollTagFour.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagFour.setTextColor(ContextCompat.getColor(holder.textViewPollTagFour.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollFour.setText(getPollFourTitle());
                        holder.textViewPollFour.setTypeface(mTypefaceHeading);
                        holder.textViewPollFour.setTextColor(ContextCompat.getColor(holder.textViewPollFour.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        if (getDiscussUserAnsweredPollId() == getPollOneId()) {
                            holder.checkBoxPollOne.setClickable(false);
                            holder.checkBoxPollOne.setChecked(true);

                            holder.checkBoxPollTwo.setClickable(false);
                            holder.checkBoxPollTwo.setChecked(false);
                            holder.checkBoxPollTwo.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollThree.setClickable(false);
                            holder.checkBoxPollThree.setChecked(false);
                            holder.checkBoxPollThree.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollFour.setClickable(false);
                            holder.checkBoxPollFour.setChecked(false);
                            holder.checkBoxPollFour.setVisibility(View.INVISIBLE);
                        }

                        if (getDiscussUserAnsweredPollId() == getPollTwoId()) {
                            holder.checkBoxPollTwo.setClickable(false);
                            holder.checkBoxPollTwo.setChecked(true);

                            holder.checkBoxPollOne.setClickable(false);
                            holder.checkBoxPollOne.setChecked(false);
                            holder.checkBoxPollOne.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollThree.setClickable(false);
                            holder.checkBoxPollThree.setChecked(false);
                            holder.checkBoxPollThree.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollFour.setClickable(false);
                            holder.checkBoxPollFour.setChecked(false);
                            holder.checkBoxPollFour.setVisibility(View.INVISIBLE);
                        }

                        if (getDiscussUserAnsweredPollId() == getPollThreeId()) {
                            holder.checkBoxPollThree.setClickable(false);
                            holder.checkBoxPollThree.setChecked(true);

                            holder.checkBoxPollOne.setClickable(false);
                            holder.checkBoxPollOne.setChecked(false);
                            holder.checkBoxPollOne.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollTwo.setClickable(false);
                            holder.checkBoxPollTwo.setChecked(false);
                            holder.checkBoxPollTwo.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollFour.setClickable(false);
                            holder.checkBoxPollFour.setChecked(false);
                            holder.checkBoxPollFour.setVisibility(View.INVISIBLE);
                        }

                        if (getDiscussUserAnsweredPollId() == getPollFourId()) {
                            holder.checkBoxPollFour.setClickable(false);
                            holder.checkBoxPollFour.setChecked(true);

                            holder.checkBoxPollOne.setClickable(false);
                            holder.checkBoxPollOne.setChecked(false);
                            holder.checkBoxPollOne.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollTwo.setClickable(false);
                            holder.checkBoxPollTwo.setChecked(false);
                            holder.checkBoxPollTwo.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollThree.setClickable(false);
                            holder.checkBoxPollThree.setChecked(false);
                            holder.checkBoxPollThree.setVisibility(View.INVISIBLE);
                        }

                        holder.linearLayoutPollFive.setVisibility(View.GONE);
                        holder.textViewPollTagFive.setVisibility(View.GONE);
                        holder.checkBoxPollFive.setVisibility(View.GONE);
                        holder.textViewPollFive.setVisibility(View.GONE);
                    }
                    break;

                    case 5: {
                        holder.linearLayoutPollResultOne.setVisibility(View.VISIBLE);

                        holder.textViewPollResultOne.setText("1.");
                        holder.textViewPollResultOne.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollResultOne.setTextColor(ContextCompat.getColor(holder.textViewPollResultOne.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollResultValueOne.setText(String.valueOf(getPollOneVoteCount()));
                        holder.textViewPollResultValueOne.setTypeface(mTypefaceHeading);
                        if (getDiscussUserAnsweredPollId() == getPollOneId()) {
                            holder.textViewPollResultOne.setTextColor(ContextCompat.getColor(holder.textViewPollResultOne.getContext(),
                                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        } else {
                            holder.textViewPollResultOne.setTextColor(ContextCompat.getColor(holder.textViewPollResultOne.getContext(),
                                    ColorProvider.ColorPrimaryText()));
                        }

                        holder.animateProgressBarOne.setProgress(getPollOneVoteCount());
                        holder.animateProgressBarOne.setMax(getDiscussTotalVoteCount());


                        holder.linearLayoutPollResultTwo.setVisibility(View.VISIBLE);

                        holder.textViewPollResultTwo.setText("2.");
                        holder.textViewPollResultTwo.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollResultTwo.setTextColor(ContextCompat.getColor(holder.textViewPollResultTwo.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollResultValueTwo.setText(String.valueOf(getPollTwoVoteCount()));
                        holder.textViewPollResultValueTwo.setTypeface(mTypefaceHeading);
                        if (getDiscussUserAnsweredPollId() == getPollTwoId()) {
                            holder.textViewPollResultTwo.setTextColor(ContextCompat.getColor(holder.textViewPollResultTwo.getContext(),
                                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        } else {
                            holder.textViewPollResultTwo.setTextColor(ContextCompat.getColor(holder.textViewPollResultTwo.getContext(),
                                    ColorProvider.ColorPrimaryText()));
                        }

                        holder.animateProgressBarTwo.setProgress(getPollTwoVoteCount());
                        holder.animateProgressBarTwo.setMax(getDiscussTotalVoteCount());


                        holder.linearLayoutPollResultThree.setVisibility(View.VISIBLE);

                        holder.textViewPollResultThree.setText("3.");
                        holder.textViewPollResultThree.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollResultThree.setTextColor(ContextCompat.getColor(holder.textViewPollResultThree.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollResultValueThree.setText(String.valueOf(getPollThreeVoteCount()));
                        holder.textViewPollResultValueThree.setTypeface(mTypefaceHeading);
                        if (getDiscussUserAnsweredPollId() == getPollThreeId()) {
                            holder.textViewPollResultThree.setTextColor(ContextCompat.getColor(holder.textViewPollResultThree.getContext(),
                                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        } else {
                            holder.textViewPollResultThree.setTextColor(ContextCompat.getColor(holder.textViewPollResultThree.getContext(),
                                    ColorProvider.ColorPrimaryText()));
                        }

                        holder.animateProgressBarThree.setProgress(getPollThreeVoteCount());
                        holder.animateProgressBarThree.setMax(getDiscussTotalVoteCount());


                        holder.linearLayoutPollResultFour.setVisibility(View.VISIBLE);

                        holder.textViewPollResultFour.setText("4.");
                        holder.textViewPollResultFour.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollResultFour.setTextColor(ContextCompat.getColor(holder.textViewPollResultFour.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollResultValueFour.setText(String.valueOf(getPollFourVoteCount()));
                        holder.textViewPollResultValueFour.setTypeface(mTypefaceHeading);
                        if (getDiscussUserAnsweredPollId() == getPollFourId()) {
                            holder.textViewPollResultFour.setTextColor(ContextCompat.getColor(holder.textViewPollResultFour.getContext(),
                                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        } else {
                            holder.textViewPollResultFour.setTextColor(ContextCompat.getColor(holder.textViewPollResultFour.getContext(),
                                    ColorProvider.ColorPrimaryText()));
                        }

                        holder.animateProgressBarFour.setProgress(getPollFourVoteCount());
                        holder.animateProgressBarFour.setMax(getDiscussTotalVoteCount());


                        holder.linearLayoutPollResultFive.setVisibility(View.VISIBLE);

                        holder.textViewPollResultFive.setText("5.");
                        holder.textViewPollResultFive.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollResultFive.setTextColor(ContextCompat.getColor(holder.textViewPollResultFive.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollResultValueFive.setText(String.valueOf(getPollFiveVoteCount()));
                        holder.textViewPollResultValueFive.setTypeface(mTypefaceHeading);
                        if (getDiscussUserAnsweredPollId() == getPollFiveId()) {
                            holder.textViewPollResultFive.setTextColor(ContextCompat.getColor(holder.textViewPollResultFive.getContext(),
                                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        } else {
                            holder.textViewPollResultFive.setTextColor(ContextCompat.getColor(holder.textViewPollResultFive.getContext(),
                                    ColorProvider.ColorPrimaryText()));
                        }

                        holder.animateProgressBarFive.setProgress(getPollFiveVoteCount());
                        holder.animateProgressBarFive.setMax(getDiscussTotalVoteCount());


                        holder.linearLayoutPollOne.setVisibility(View.VISIBLE);
                        holder.textViewPollTagOne.setVisibility(View.VISIBLE);
                        holder.checkBoxPollOne.setVisibility(View.VISIBLE);
                        holder.textViewPollOne.setVisibility(View.VISIBLE);

                        holder.linearLayoutPollTwo.setVisibility(View.VISIBLE);
                        holder.textViewPollTagTwo.setVisibility(View.VISIBLE);
                        holder.checkBoxPollTwo.setVisibility(View.VISIBLE);
                        holder.textViewPollTwo.setVisibility(View.VISIBLE);

                        holder.linearLayoutPollThree.setVisibility(View.VISIBLE);
                        holder.textViewPollTagThree.setVisibility(View.VISIBLE);
                        holder.checkBoxPollThree.setVisibility(View.VISIBLE);
                        holder.textViewPollThree.setVisibility(View.VISIBLE);

                        holder.linearLayoutPollFour.setVisibility(View.VISIBLE);
                        holder.textViewPollTagFour.setVisibility(View.VISIBLE);
                        holder.checkBoxPollFour.setVisibility(View.VISIBLE);
                        holder.textViewPollFour.setVisibility(View.VISIBLE);

                        holder.linearLayoutPollFive.setVisibility(View.VISIBLE);
                        holder.textViewPollTagFive.setVisibility(View.VISIBLE);
                        holder.checkBoxPollFive.setVisibility(View.VISIBLE);
                        holder.textViewPollFive.setVisibility(View.VISIBLE);

                        holder.textViewPollTagOne.setText("1.");
                        holder.textViewPollTagOne.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagOne.setTextColor(ContextCompat.getColor(holder.textViewPollTagOne.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollOne.setText(getPollOneTitle());
                        holder.textViewPollOne.setTypeface(mTypefaceHeading);
                        holder.textViewPollOne.setTextColor(ContextCompat.getColor(holder.textViewPollOne.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.textViewPollTagTwo.setText("2.");
                        holder.textViewPollTagTwo.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagTwo.setTextColor(ContextCompat.getColor(holder.textViewPollTagTwo.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollTwo.setText(getPollTwoTitle());
                        holder.textViewPollTwo.setTypeface(mTypefaceHeading);
                        holder.textViewPollTwo.setTextColor(ContextCompat.getColor(holder.textViewPollTwo.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.textViewPollTagThree.setText("3.");
                        holder.textViewPollTagThree.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagThree.setTextColor(ContextCompat.getColor(holder.textViewPollTagThree.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollThree.setText(getPollThreeTitle());
                        holder.textViewPollThree.setTypeface(mTypefaceHeading);
                        holder.textViewPollThree.setTextColor(ContextCompat.getColor(holder.textViewPollThree.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.textViewPollTagFour.setText("4.");
                        holder.textViewPollTagFour.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagFour.setTextColor(ContextCompat.getColor(holder.textViewPollTagFour.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollFour.setText(getPollFourTitle());
                        holder.textViewPollFour.setTypeface(mTypefaceHeading);
                        holder.textViewPollFour.setTextColor(ContextCompat.getColor(holder.textViewPollFour.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.textViewPollTagFive.setText("5.");
                        holder.textViewPollTagFive.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagFive.setTextColor(ContextCompat.getColor(holder.textViewPollTagFive.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollFive.setText(getPollFiveTitle());
                        holder.textViewPollFive.setTypeface(mTypefaceHeading);
                        holder.textViewPollFive.setTextColor(ContextCompat.getColor(holder.textViewPollFive.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        if (getDiscussUserAnsweredPollId() == getPollOneId()) {
                            holder.checkBoxPollOne.setClickable(false);
                            holder.checkBoxPollOne.setChecked(true);

                            holder.checkBoxPollTwo.setClickable(false);
                            holder.checkBoxPollTwo.setChecked(false);
                            holder.checkBoxPollTwo.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollThree.setClickable(false);
                            holder.checkBoxPollThree.setChecked(false);
                            holder.checkBoxPollThree.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollFour.setClickable(false);
                            holder.checkBoxPollFour.setChecked(false);
                            holder.checkBoxPollFour.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollFive.setClickable(false);
                            holder.checkBoxPollFive.setChecked(false);
                            holder.checkBoxPollFive.setVisibility(View.INVISIBLE);
                        }

                        if (getDiscussUserAnsweredPollId() == getPollTwoId()) {
                            holder.checkBoxPollTwo.setClickable(false);
                            holder.checkBoxPollTwo.setChecked(true);

                            holder.checkBoxPollOne.setClickable(false);
                            holder.checkBoxPollOne.setChecked(false);
                            holder.checkBoxPollOne.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollThree.setClickable(false);
                            holder.checkBoxPollThree.setChecked(false);
                            holder.checkBoxPollThree.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollFour.setClickable(false);
                            holder.checkBoxPollFour.setChecked(false);
                            holder.checkBoxPollFour.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollFive.setClickable(false);
                            holder.checkBoxPollFive.setChecked(false);
                            holder.checkBoxPollFive.setVisibility(View.INVISIBLE);
                        }

                        if (getDiscussUserAnsweredPollId() == getPollThreeId()) {
                            holder.checkBoxPollThree.setClickable(false);
                            holder.checkBoxPollThree.setChecked(true);

                            holder.checkBoxPollOne.setClickable(false);
                            holder.checkBoxPollOne.setChecked(false);
                            holder.checkBoxPollOne.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollTwo.setClickable(false);
                            holder.checkBoxPollTwo.setChecked(false);
                            holder.checkBoxPollTwo.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollFour.setClickable(false);
                            holder.checkBoxPollFour.setChecked(false);
                            holder.checkBoxPollFour.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollFive.setClickable(false);
                            holder.checkBoxPollFive.setChecked(false);
                            holder.checkBoxPollFive.setVisibility(View.INVISIBLE);
                        }

                        if (getDiscussUserAnsweredPollId() == getPollFourId()) {
                            holder.checkBoxPollFour.setClickable(false);
                            holder.checkBoxPollFour.setChecked(true);

                            holder.checkBoxPollOne.setClickable(false);
                            holder.checkBoxPollOne.setChecked(false);
                            holder.checkBoxPollOne.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollTwo.setClickable(false);
                            holder.checkBoxPollTwo.setChecked(false);
                            holder.checkBoxPollTwo.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollThree.setClickable(false);
                            holder.checkBoxPollThree.setChecked(false);
                            holder.checkBoxPollThree.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollFive.setClickable(false);
                            holder.checkBoxPollFive.setChecked(false);
                            holder.checkBoxPollFive.setVisibility(View.INVISIBLE);
                        }

                        if (getDiscussUserAnsweredPollId() == getPollFiveId()) {
                            holder.checkBoxPollFive.setClickable(false);
                            holder.checkBoxPollFive.setChecked(true);

                            holder.checkBoxPollOne.setClickable(false);
                            holder.checkBoxPollOne.setChecked(false);
                            holder.checkBoxPollOne.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollTwo.setClickable(false);
                            holder.checkBoxPollTwo.setChecked(false);
                            holder.checkBoxPollTwo.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollThree.setClickable(false);
                            holder.checkBoxPollThree.setChecked(false);
                            holder.checkBoxPollThree.setVisibility(View.INVISIBLE);

                            holder.checkBoxPollFour.setClickable(false);
                            holder.checkBoxPollFour.setChecked(false);
                            holder.checkBoxPollFour.setVisibility(View.INVISIBLE);
                        }
                    }
                    break;
                }
            } else {
                holder.textViewPollButton.setText(R.string.poll_results_locked);
                holder.imageViewPollButton.setImageDrawable(ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.ic_lock_grey_800_24dp));
                AnimationHelper.collapse(holder.linearLayoutPollResultMain);

                holder.linearLayoutPollMain.setVisibility(View.VISIBLE);

                if (getDiscussNumberOfOptions() > 0) {
                    holder.checkBoxPollOne.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            submitPoll(view.getContext(), getPollOneId(), adapter, parentViewHolder.linearLayoutPollResultMain);
                        }
                    });
                }

                if (getDiscussNumberOfOptions() > 1) {
                    holder.checkBoxPollTwo.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            submitPoll(view.getContext(), getPollTwoId(), adapter, parentViewHolder.linearLayoutPollResultMain);
                        }
                    });
                }

                if (getDiscussNumberOfOptions() > 2) {
                    holder.checkBoxPollThree.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            submitPoll(view.getContext(), getPollThreeId(), adapter, parentViewHolder.linearLayoutPollResultMain);
                        }
                    });
                }

                if (getDiscussNumberOfOptions() > 3) {
                    holder.checkBoxPollFour.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            submitPoll(view.getContext(), getPollFourId(), adapter, parentViewHolder.linearLayoutPollResultMain);
                        }
                    });
                }

                if (getDiscussNumberOfOptions() > 4) {
                    holder.checkBoxPollFive.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            submitPoll(view.getContext(), getPollFiveId(), adapter, parentViewHolder.linearLayoutPollResultMain);
                        }
                    });
                }

                switch (getDiscussNumberOfOptions()) {
                    case 0: {
                        // Cant be 0 options
                    }
                    break;

                    case 1: {
                        // Cant be 1 options
                    }
                    break;

                    case 2: {
                        holder.linearLayoutPollOne.setVisibility(View.VISIBLE);
                        holder.textViewPollTagOne.setVisibility(View.VISIBLE);
                        holder.checkBoxPollOne.setVisibility(View.VISIBLE);
                        holder.textViewPollOne.setVisibility(View.VISIBLE);

                        holder.textViewPollTagOne.setText("1.");
                        holder.textViewPollTagOne.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagOne.setTextColor(ContextCompat.getColor(holder.textViewPollTagOne.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollOne.setText(getPollOneTitle());
                        holder.textViewPollOne.setTypeface(mTypefaceHeading);
                        holder.textViewPollOne.setTextColor(ContextCompat.getColor(holder.textViewPollOne.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.checkBoxPollOne.setClickable(true);
                        holder.checkBoxPollOne.setChecked(false);
                        holder.checkBoxPollOne.setVisibility(View.VISIBLE);


                        holder.linearLayoutPollTwo.setVisibility(View.VISIBLE);
                        holder.textViewPollTagTwo.setVisibility(View.VISIBLE);
                        holder.checkBoxPollTwo.setVisibility(View.VISIBLE);
                        holder.textViewPollTwo.setVisibility(View.VISIBLE);

                        holder.textViewPollTagTwo.setText("2.");
                        holder.textViewPollTagTwo.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagTwo.setTextColor(ContextCompat.getColor(holder.textViewPollTagTwo.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollTwo.setText(getPollTwoTitle());
                        holder.textViewPollTwo.setTypeface(mTypefaceHeading);
                        holder.textViewPollTwo.setTextColor(ContextCompat.getColor(holder.textViewPollTwo.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.checkBoxPollTwo.setClickable(true);
                        holder.checkBoxPollTwo.setChecked(false);
                        holder.checkBoxPollTwo.setVisibility(View.VISIBLE);


                        holder.linearLayoutPollThree.setVisibility(View.GONE);
                        holder.textViewPollTagThree.setVisibility(View.GONE);
                        holder.checkBoxPollThree.setVisibility(View.GONE);
                        holder.textViewPollThree.setVisibility(View.GONE);

                        holder.linearLayoutPollFour.setVisibility(View.GONE);
                        holder.textViewPollTagFour.setVisibility(View.GONE);
                        holder.checkBoxPollFour.setVisibility(View.GONE);
                        holder.textViewPollFour.setVisibility(View.GONE);

                        holder.linearLayoutPollFive.setVisibility(View.GONE);
                        holder.textViewPollTagFive.setVisibility(View.GONE);
                        holder.checkBoxPollFive.setVisibility(View.GONE);
                        holder.textViewPollFive.setVisibility(View.GONE);
                    }
                    break;

                    case 3: {
                        holder.linearLayoutPollOne.setVisibility(View.VISIBLE);
                        holder.textViewPollTagOne.setVisibility(View.VISIBLE);
                        holder.checkBoxPollOne.setVisibility(View.VISIBLE);
                        holder.textViewPollOne.setVisibility(View.VISIBLE);

                        holder.textViewPollTagOne.setText("1.");
                        holder.textViewPollTagOne.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagOne.setTextColor(ContextCompat.getColor(holder.textViewPollTagOne.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollOne.setText(getPollOneTitle());
                        holder.textViewPollOne.setTypeface(mTypefaceHeading);
                        holder.textViewPollOne.setTextColor(ContextCompat.getColor(holder.textViewPollOne.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.checkBoxPollOne.setClickable(true);
                        holder.checkBoxPollOne.setChecked(false);
                        holder.checkBoxPollOne.setVisibility(View.VISIBLE);


                        holder.linearLayoutPollTwo.setVisibility(View.VISIBLE);
                        holder.textViewPollTagTwo.setVisibility(View.VISIBLE);
                        holder.checkBoxPollTwo.setVisibility(View.VISIBLE);
                        holder.textViewPollTwo.setVisibility(View.VISIBLE);

                        holder.textViewPollTagTwo.setText("2.");
                        holder.textViewPollTagTwo.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagTwo.setTextColor(ContextCompat.getColor(holder.textViewPollTagTwo.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollTwo.setText(getPollTwoTitle());
                        holder.textViewPollTwo.setTypeface(mTypefaceHeading);
                        holder.textViewPollTwo.setTextColor(ContextCompat.getColor(holder.textViewPollTwo.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.checkBoxPollTwo.setClickable(true);
                        holder.checkBoxPollTwo.setChecked(false);
                        holder.checkBoxPollTwo.setVisibility(View.VISIBLE);


                        holder.linearLayoutPollThree.setVisibility(View.VISIBLE);
                        holder.textViewPollTagThree.setVisibility(View.VISIBLE);
                        holder.checkBoxPollThree.setVisibility(View.VISIBLE);
                        holder.textViewPollThree.setVisibility(View.VISIBLE);

                        holder.textViewPollTagThree.setText("3.");
                        holder.textViewPollTagThree.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagThree.setTextColor(ContextCompat.getColor(holder.textViewPollTagThree.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollThree.setText(getPollThreeTitle());
                        holder.textViewPollThree.setTypeface(mTypefaceHeading);
                        holder.textViewPollThree.setTextColor(ContextCompat.getColor(holder.textViewPollThree.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.checkBoxPollThree.setClickable(true);
                        holder.checkBoxPollThree.setChecked(false);
                        holder.checkBoxPollThree.setVisibility(View.VISIBLE);


                        holder.linearLayoutPollFour.setVisibility(View.GONE);
                        holder.textViewPollTagFour.setVisibility(View.GONE);
                        holder.checkBoxPollFour.setVisibility(View.GONE);
                        holder.textViewPollFour.setVisibility(View.GONE);

                        holder.linearLayoutPollFive.setVisibility(View.GONE);
                        holder.textViewPollTagFive.setVisibility(View.GONE);
                        holder.checkBoxPollFive.setVisibility(View.GONE);
                        holder.textViewPollFive.setVisibility(View.GONE);
                    }
                    break;

                    case 4: {
                        holder.linearLayoutPollOne.setVisibility(View.VISIBLE);
                        holder.textViewPollTagOne.setVisibility(View.VISIBLE);
                        holder.checkBoxPollOne.setVisibility(View.VISIBLE);
                        holder.textViewPollOne.setVisibility(View.VISIBLE);

                        holder.textViewPollTagOne.setText("1.");
                        holder.textViewPollTagOne.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagOne.setTextColor(ContextCompat.getColor(holder.textViewPollTagOne.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollOne.setText(getPollOneTitle());
                        holder.textViewPollOne.setTypeface(mTypefaceHeading);
                        holder.textViewPollOne.setTextColor(ContextCompat.getColor(holder.textViewPollOne.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.checkBoxPollOne.setClickable(true);
                        holder.checkBoxPollOne.setChecked(false);
                        holder.checkBoxPollOne.setVisibility(View.VISIBLE);


                        holder.linearLayoutPollTwo.setVisibility(View.VISIBLE);
                        holder.textViewPollTagTwo.setVisibility(View.VISIBLE);
                        holder.checkBoxPollTwo.setVisibility(View.VISIBLE);
                        holder.textViewPollTwo.setVisibility(View.VISIBLE);

                        holder.textViewPollTagTwo.setText("2.");
                        holder.textViewPollTagTwo.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagTwo.setTextColor(ContextCompat.getColor(holder.textViewPollTagTwo.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollTwo.setText(getPollTwoTitle());
                        holder.textViewPollTwo.setTypeface(mTypefaceHeading);
                        holder.textViewPollTwo.setTextColor(ContextCompat.getColor(holder.textViewPollTwo.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.checkBoxPollTwo.setClickable(true);
                        holder.checkBoxPollTwo.setChecked(false);
                        holder.checkBoxPollTwo.setVisibility(View.VISIBLE);


                        holder.linearLayoutPollThree.setVisibility(View.VISIBLE);
                        holder.textViewPollTagThree.setVisibility(View.VISIBLE);
                        holder.checkBoxPollThree.setVisibility(View.VISIBLE);
                        holder.textViewPollThree.setVisibility(View.VISIBLE);

                        holder.textViewPollTagThree.setText("3.");
                        holder.textViewPollTagThree.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagThree.setTextColor(ContextCompat.getColor(holder.textViewPollTagThree.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollThree.setText(getPollThreeTitle());
                        holder.textViewPollThree.setTypeface(mTypefaceHeading);
                        holder.textViewPollThree.setTextColor(ContextCompat.getColor(holder.textViewPollThree.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.checkBoxPollThree.setClickable(true);
                        holder.checkBoxPollThree.setChecked(false);
                        holder.checkBoxPollThree.setVisibility(View.VISIBLE);


                        holder.linearLayoutPollFour.setVisibility(View.VISIBLE);
                        holder.textViewPollTagFour.setVisibility(View.VISIBLE);
                        holder.checkBoxPollFour.setVisibility(View.VISIBLE);
                        holder.textViewPollFour.setVisibility(View.VISIBLE);

                        holder.textViewPollTagFour.setText("4.");
                        holder.textViewPollTagFour.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagFour.setTextColor(ContextCompat.getColor(holder.textViewPollTagFour.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollFour.setText(getPollFourTitle());
                        holder.textViewPollFour.setTypeface(mTypefaceHeading);
                        holder.textViewPollFour.setTextColor(ContextCompat.getColor(holder.textViewPollFour.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.checkBoxPollFour.setClickable(true);
                        holder.checkBoxPollFour.setChecked(false);
                        holder.checkBoxPollFour.setVisibility(View.VISIBLE);


                        holder.linearLayoutPollFive.setVisibility(View.GONE);
                        holder.textViewPollTagFive.setVisibility(View.GONE);
                        holder.checkBoxPollFive.setVisibility(View.GONE);
                        holder.textViewPollFive.setVisibility(View.GONE);
                    }
                    break;

                    case 5: {
                        holder.linearLayoutPollOne.setVisibility(View.VISIBLE);
                        holder.textViewPollTagOne.setVisibility(View.VISIBLE);
                        holder.checkBoxPollOne.setVisibility(View.VISIBLE);
                        holder.textViewPollOne.setVisibility(View.VISIBLE);

                        holder.textViewPollTagOne.setText("1.");
                        holder.textViewPollTagOne.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagOne.setTextColor(ContextCompat.getColor(holder.textViewPollTagOne.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollOne.setText(getPollOneTitle());
                        holder.textViewPollOne.setTypeface(mTypefaceHeading);
                        holder.textViewPollOne.setTextColor(ContextCompat.getColor(holder.textViewPollOne.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.checkBoxPollOne.setClickable(true);
                        holder.checkBoxPollOne.setChecked(false);
                        holder.checkBoxPollOne.setVisibility(View.VISIBLE);


                        holder.linearLayoutPollTwo.setVisibility(View.VISIBLE);
                        holder.textViewPollTagTwo.setVisibility(View.VISIBLE);
                        holder.checkBoxPollTwo.setVisibility(View.VISIBLE);
                        holder.textViewPollTwo.setVisibility(View.VISIBLE);

                        holder.textViewPollTagTwo.setText("2.");
                        holder.textViewPollTagTwo.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagTwo.setTextColor(ContextCompat.getColor(holder.textViewPollTagTwo.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollTwo.setText(getPollTwoTitle());
                        holder.textViewPollTwo.setTypeface(mTypefaceHeading);
                        holder.textViewPollTwo.setTextColor(ContextCompat.getColor(holder.textViewPollTwo.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.checkBoxPollTwo.setClickable(true);
                        holder.checkBoxPollTwo.setChecked(false);
                        holder.checkBoxPollTwo.setVisibility(View.VISIBLE);


                        holder.linearLayoutPollThree.setVisibility(View.VISIBLE);
                        holder.textViewPollTagThree.setVisibility(View.VISIBLE);
                        holder.checkBoxPollThree.setVisibility(View.VISIBLE);
                        holder.textViewPollThree.setVisibility(View.VISIBLE);

                        holder.textViewPollTagThree.setText("3.");
                        holder.textViewPollTagThree.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagThree.setTextColor(ContextCompat.getColor(holder.textViewPollTagThree.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollThree.setText(getPollThreeTitle());
                        holder.textViewPollThree.setTypeface(mTypefaceHeading);
                        holder.textViewPollThree.setTextColor(ContextCompat.getColor(holder.textViewPollThree.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.checkBoxPollThree.setClickable(true);
                        holder.checkBoxPollThree.setChecked(false);
                        holder.checkBoxPollThree.setVisibility(View.VISIBLE);


                        holder.linearLayoutPollFour.setVisibility(View.VISIBLE);
                        holder.textViewPollTagFour.setVisibility(View.VISIBLE);
                        holder.checkBoxPollFour.setVisibility(View.VISIBLE);
                        holder.textViewPollFour.setVisibility(View.VISIBLE);

                        holder.textViewPollTagFour.setText("4.");
                        holder.textViewPollTagFour.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagFour.setTextColor(ContextCompat.getColor(holder.textViewPollTagFour.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollFour.setText(getPollFourTitle());
                        holder.textViewPollFour.setTypeface(mTypefaceHeading);
                        holder.textViewPollFour.setTextColor(ContextCompat.getColor(holder.textViewPollFour.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.checkBoxPollFour.setClickable(true);
                        holder.checkBoxPollFour.setChecked(false);
                        holder.checkBoxPollFour.setVisibility(View.VISIBLE);


                        holder.linearLayoutPollFive.setVisibility(View.VISIBLE);
                        holder.textViewPollTagFive.setVisibility(View.VISIBLE);
                        holder.checkBoxPollFive.setVisibility(View.VISIBLE);
                        holder.textViewPollFive.setVisibility(View.VISIBLE);

                        holder.textViewPollTagFive.setText("5.");
                        holder.textViewPollTagFive.setTypeface(mTypefaceSubHeading);
                        holder.textViewPollTagFive.setTextColor(ContextCompat.getColor(holder.textViewPollTagFive.getContext(),
                                ColorProvider.ColorSecondaryText()));

                        holder.textViewPollFive.setText(getPollFiveTitle());
                        holder.textViewPollFive.setTypeface(mTypefaceHeading);
                        holder.textViewPollFive.setTextColor(ContextCompat.getColor(holder.textViewPollFive.getContext(),
                                ColorProvider.ColorPrimaryText()));

                        holder.checkBoxPollFive.setClickable(true);
                        holder.checkBoxPollFive.setChecked(false);
                        holder.checkBoxPollFive.setVisibility(View.VISIBLE);
                    }
                    break;
                }
            }
        } else {
            holder.linearLayoutPollMain.setVisibility(View.GONE);

            holder.linearLayoutPollOne.setVisibility(View.GONE);
            holder.textViewPollTagOne.setVisibility(View.GONE);
            holder.checkBoxPollOne.setVisibility(View.GONE);
            holder.textViewPollOne.setVisibility(View.GONE);

            holder.linearLayoutPollTwo.setVisibility(View.GONE);
            holder.textViewPollTagTwo.setVisibility(View.GONE);
            holder.checkBoxPollTwo.setVisibility(View.GONE);
            holder.textViewPollTwo.setVisibility(View.GONE);

            holder.linearLayoutPollThree.setVisibility(View.GONE);
            holder.textViewPollTagThree.setVisibility(View.GONE);
            holder.checkBoxPollThree.setVisibility(View.GONE);
            holder.textViewPollThree.setVisibility(View.GONE);

            holder.linearLayoutPollFour.setVisibility(View.GONE);
            holder.textViewPollTagFour.setVisibility(View.GONE);
            holder.checkBoxPollFour.setVisibility(View.GONE);
            holder.textViewPollFour.setVisibility(View.GONE);

            holder.linearLayoutPollFive.setVisibility(View.GONE);
            holder.textViewPollTagFive.setVisibility(View.GONE);
            holder.checkBoxPollFive.setVisibility(View.GONE);
            holder.textViewPollFive.setVisibility(View.GONE);

            holder.linearLayoutPollButton.setVisibility(View.GONE);
            holder.imageViewPollButton.setVisibility(View.GONE);
            holder.textViewPollButton.setVisibility(View.GONE);

            holder.linearLayoutPollResultMain.setVisibility(View.GONE);

            holder.linearLayoutPollResultOne.setVisibility(View.GONE);
            holder.textViewPollResultOne.setVisibility(View.GONE);
            holder.animateProgressBarOne.setVisibility(View.GONE);
            holder.textViewPollResultValueOne.setVisibility(View.GONE);

            holder.linearLayoutPollResultTwo.setVisibility(View.GONE);
            holder.textViewPollResultTwo.setVisibility(View.GONE);
            holder.animateProgressBarTwo.setVisibility(View.GONE);
            holder.textViewPollResultValueTwo.setVisibility(View.GONE);

            holder.linearLayoutPollResultThree.setVisibility(View.GONE);
            holder.textViewPollResultThree.setVisibility(View.GONE);
            holder.animateProgressBarThree.setVisibility(View.GONE);
            holder.textViewPollResultValueThree.setVisibility(View.GONE);

            holder.linearLayoutPollResultFour.setVisibility(View.GONE);
            holder.textViewPollResultFour.setVisibility(View.GONE);
            holder.animateProgressBarFour.setVisibility(View.GONE);
            holder.textViewPollResultValueFour.setVisibility(View.GONE);

            holder.linearLayoutPollResultFive.setVisibility(View.GONE);
            holder.textViewPollResultFive.setVisibility(View.GONE);
            holder.animateProgressBarFive.setVisibility(View.GONE);
            holder.textViewPollResultValueFive.setVisibility(View.GONE);
        }


        if (getCanReview() > 0) {
            if (getIsFlagged() > 0) {
                if (getDiscussIsReviewed() > 0) {
                    holder.buttonReReview.setVisibility(View.VISIBLE);
                    holder.linearLayoutBottomButton.setVisibility(View.GONE);

                    holder.buttonReReview.setBackgroundColor(ContextCompat.getColor(holder.buttonReReview.getContext(), R.color.MainColorPrimary));
                    holder.buttonReReview.setTypeface(AppConstants.mTypefaceHeading);
                    holder.buttonReReview.setText("Re - Review");
                    holder.buttonReReview.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            AnimationHelper.expand(parentViewHolder.linearLayoutBottomButton);
                            parentViewHolder.buttonReReview.setVisibility(View.GONE);
                            parentViewHolder.linearLayoutBottomButton.setVisibility(View.VISIBLE);
                            setDiscussIsReviewed(0);
                        }
                    });
                } else {
                    holder.buttonReReview.setVisibility(View.GONE);
                    holder.linearLayoutBottomButton.setVisibility(View.VISIBLE);
                    AnimationHelper.expand(holder.linearLayoutBottomButton);

                    holder.buttonApproveReview.setBackgroundColor(ContextCompat.getColor(holder.buttonApproveReview.getContext(),
                            R.color.ColorAttendancePresent));
                    holder.buttonApproveReview.setTypeface(AppConstants.mTypefaceHeading);
                    holder.buttonApproveReview.setText("Approve");
                    holder.buttonApproveReview.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            reviewDiscuss(view.getContext(), 0, adapter, parentViewHolder.buttonReReview, parentViewHolder.linearLayoutBottomButton);
                        }
                    });

                    holder.buttonDeclineReview.setBackgroundColor(ContextCompat.getColor(holder.buttonDeclineReview.getContext(),
                            R.color.ColorAttendanceAbsent));
                    holder.buttonDeclineReview.setTypeface(AppConstants.mTypefaceHeading);
                    holder.buttonDeclineReview.setText("Decline");
                    holder.buttonDeclineReview.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            reviewDiscuss(view.getContext(), 1, adapter, parentViewHolder.buttonReReview, parentViewHolder.linearLayoutBottomButton);
                        }
                    });
                }
            } else {
                holder.linearLayoutBottomButton.setVisibility(View.GONE);
                holder.buttonReReview.setVisibility(View.GONE);
            }
        } else {
            holder.linearLayoutBottomButtonFlagReview.setVisibility(View.GONE);
            holder.buttonReReview.setVisibility(View.GONE);
        }

        if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
            if (getDiscussType().equalsIgnoreCase("subject")) {
                holder.linearLayoutTeacherAnswer.setVisibility(View.VISIBLE);
                holder.imageViewTeacherAnswer.setVisibility(View.VISIBLE);
                holder.textViewTeacherAnswer.setVisibility(View.VISIBLE);

                holder.linearLayoutTeacherAnswer.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), DiscussCommentsChatActivity.class);
                        launchNewIntent.putExtra("discuss_id", getDiscussId());
                        launchNewIntent.putExtra("room", getDiscussTeacherAnswerRoom());
                        launchNewIntent.putExtra("has_message", getHasMessage());
                        launchNewIntent.putExtra("discuss_message", getDiscussMessage());
                        launchNewIntent.putExtra("discuss_has_image", getDiscussHasImage());
                        launchNewIntent.putExtra("discuss_image_link", getDiscussImageLink());
                        launchNewIntent.putExtra("is_teacher_answer", 1);
                        launchNewIntent.putExtra("can_post", 1);
                        launchNewIntent.putExtra("is_mute", getDiscussUserIsMute());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }
        } else if (getDiscussTeacherMessagesCount() > 0) {
            holder.linearLayoutTeacherAnswer.setVisibility(View.VISIBLE);
            holder.imageViewTeacherAnswer.setVisibility(View.VISIBLE);
            holder.textViewTeacherAnswer.setVisibility(View.VISIBLE);

            holder.linearLayoutTeacherAnswer.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), DiscussCommentsChatActivity.class);
                    launchNewIntent.putExtra("discuss_id", getDiscussId());
                    launchNewIntent.putExtra("room", getDiscussTeacherAnswerRoom());
                    launchNewIntent.putExtra("has_message", getHasMessage());
                    launchNewIntent.putExtra("discuss_message", getDiscussMessage());
                    launchNewIntent.putExtra("discuss_has_image", getDiscussHasImage());
                    launchNewIntent.putExtra("discuss_image_link", getDiscussImageLink());
                    launchNewIntent.putExtra("is_teacher_answer", 1);
                    launchNewIntent.putExtra("can_post", 0);
                    launchNewIntent.putExtra("is_mute", getDiscussUserIsMute());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        } else {
            holder.linearLayoutTeacherAnswer.setVisibility(View.GONE);
            holder.imageViewTeacherAnswer.setVisibility(View.GONE);
            holder.textViewTeacherAnswer.setVisibility(View.GONE);
        }

        holder.imageViewComment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), DiscussCommentsChatActivity.class);
                launchNewIntent.putExtra("discuss_id", getDiscussId());
                launchNewIntent.putExtra("room", getDiscussAnswerRoom());
                launchNewIntent.putExtra("has_message", getHasMessage());
                launchNewIntent.putExtra("discuss_message", getDiscussMessage());
                launchNewIntent.putExtra("discuss_has_image", getDiscussHasImage());
                launchNewIntent.putExtra("discuss_image_link", getDiscussImageLink());
                launchNewIntent.putExtra("is_teacher_answer", 0);
                launchNewIntent.putExtra("can_post", 1);
                launchNewIntent.putExtra("is_mute", getDiscussUserIsMute());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getDiscussCreatedByDiscussUserName() != null && getDiscussCreatedByDiscussUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getDiscussCreatedByDiscussUserName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setDiscussAdapterPosition(holder.getAdapterPosition());
    }

    private void favDiscus(final Context context, final int favorite, final ImageView imageViewFavorite, final FlexibleAdapter adapter) {
        String url = URL_API + DISCUSS_FAVORITE_DISCUSS;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (General.isOnline()) {
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response register " + response);
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error;
                        String errorMessage;
                        boolean result;
                        if (!response.isEmpty()) {
                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                            error = responseObjectModel.isError();
                            errorMessage = responseObjectModel.getErrorMessage();
                            result = responseObjectModel.getResponse();

                            if (error) {
                                if (favorite > 0) {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                } else {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                }
                            } else {
                                if (result) {
                                    if (favorite > 0) {
                                        imageViewFavorite.setImageDrawable(ContextCompat.getDrawable(context,
                                                R.drawable.ic_fav_yellow_24dp));
                                        setSnackbar(getCoordinatorLayout(), "Favoured !", "confirm");
                                    } else {
                                        imageViewFavorite.setImageDrawable(ContextCompat.getDrawable(context,
                                                R.drawable.ic_fav_border_grey_800_24dp));
                                    }
                                    setDiscussUserHasFav(favorite);
                                    adapter.notifyDataSetChanged();
                                } else {
                                    if (favorite > 0) {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to favorite discussion. Please try again !", "alert");
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to un-favorite discussion. Please try again !", "alert");
                                    }
                                }
                            }
                        } else {
                            if (favorite > 0) {
                                setSnackbar(getCoordinatorLayout(), "Error while trying to favorite discussion. Please try again !", "alert");
                            } else {
                                setSnackbar(getCoordinatorLayout(), "Error while trying to un-favorite discussion. Please try again !", "alert");
                            }
                            Log.d(TAG, "Response is empty error");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        if (favorite > 0) {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to favorite discussion. Please try again !", "alert");
                        } else {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to un-favorite discussion. Please try again !", "alert");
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

                        params.put("discuss_id", String.valueOf(getDiscussId()));
                        Log.d(TAG, "discuss_id " + String.valueOf(getDiscussId()));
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
                MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
            } else {
                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error;
                        String errorMessage;
                        boolean result;
                        if (!response.isEmpty()) {
                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                            error = responseObjectModel.isError();
                            errorMessage = responseObjectModel.getErrorMessage();
                            result = responseObjectModel.getResponse();

                            if (error) {
                                if (favorite > 0) {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                } else {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                }
                            } else {
                                if (result) {
                                    if (favorite > 0) {
                                        imageViewFavorite.setImageDrawable(ContextCompat.getDrawable(context,
                                                R.drawable.ic_fav_yellow_24dp));
                                        setSnackbar(getCoordinatorLayout(), "Favoured !", "confirm");
                                    } else {
                                        imageViewFavorite.setImageDrawable(ContextCompat.getDrawable(context,
                                                R.drawable.ic_fav_border_grey_800_24dp));
                                    }
                                    setDiscussUserHasFav(favorite);
                                    adapter.notifyDataSetChanged();
                                } else {
                                    if (favorite > 0) {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to favorite discussion. Please try again !", "alert");
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to un-favorite discussion. Please try again !", "alert");
                                    }
                                }
                            }
                        } else {
                            if (favorite > 0) {
                                setSnackbar(getCoordinatorLayout(), "Error while trying to favorite discussion. Please try again !", "alert");
                            } else {
                                setSnackbar(getCoordinatorLayout(), "Error while trying to un-favorite discussion. Please try again !", "alert");
                            }
                            Log.d(TAG, "Response is empty error");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        if (favorite > 0) {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to favorite discussion. Please try again !", "alert");
                        } else {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to un-favorite discussion. Please try again !", "alert");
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

                        params.put("discuss_id", String.valueOf(getDiscussId()));
                        Log.d(TAG, "discuss_id " + String.valueOf(getDiscussId()));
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
                MySingleton.getInstance(context).addToRequestQueue(stringRequest);
            }
        } else {
            if (favorite > 0) {
                setSnackbar(getCoordinatorLayout(), "Error while trying to favorite discussion.No internet connection found!", "alert");
            } else {
                setSnackbar(getCoordinatorLayout(), "Error while trying to un-favorite discussion. No internet connection found!", "alert");
            }
        }
    }

    private void likeDiscuss(final Context context, final int like, final ImageView imageViewLike, final FlexibleAdapter adapter) {
        String url = URL_API + DISCUSS_LIKE_DISCUSS;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (General.isOnline()) {
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response register " + response);
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error;
                        String errorMessage;
                        boolean result;
                        if (!response.isEmpty()) {
                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                            error = responseObjectModel.isError();
                            errorMessage = responseObjectModel.getErrorMessage();
                            result = responseObjectModel.getResponse();

                            if (error) {
                                if (like > 0) {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                } else {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                }
                            } else {
                                if (result) {
                                    Log.d(TAG, "Response register " + response);
                                    if (like > 0) {
                                        imageViewLike.setImageDrawable(ContextCompat.getDrawable(context,
                                                R.drawable.ic_like_red_24dp));
                                        setSnackbar(getCoordinatorLayout(), "Liked !", "confirm");
                                    } else {
                                        imageViewLike.setImageDrawable(ContextCompat.getDrawable(context,
                                                R.drawable.ic_like_border_grey_800_24dp));
                                    }
                                    setDiscussUserHasLiked(like);
                                    adapter.notifyDataSetChanged();
                                } else {
                                    if (like > 0) {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to like discussion. Please try again !", "alert");
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to unlike discussion. Please try again !", "alert");
                                    }
                                }
                            }
                        } else {
                            if (like > 0) {
                                setSnackbar(getCoordinatorLayout(), "Error while trying to like discussion. Please try again !", "alert");
                            } else {
                                setSnackbar(getCoordinatorLayout(), "Error while trying to unlike discussion. Please try again !", "alert");
                            }
                            Log.d(TAG, "Response is empty error");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        if (like > 0) {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to like discussion. Please try again !", "alert");
                        } else {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to unlike discussion. Please try again !", "alert");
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

                        params.put("discuss_id", String.valueOf(getDiscussId()));
                        Log.d(TAG, "discuss_id " + String.valueOf(getDiscussId()));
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
                MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
            } else {
                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response register " + response);
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error;
                        String errorMessage;
                        boolean result;
                        if (!response.isEmpty()) {
                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                            error = responseObjectModel.isError();
                            errorMessage = responseObjectModel.getErrorMessage();
                            result = responseObjectModel.getResponse();

                            if (error) {
                                if (like > 0) {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                } else {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                }
                            } else {
                                if (result) {
                                    Log.d(TAG, "Response register " + response);
                                    if (like > 0) {
                                        imageViewLike.setImageDrawable(ContextCompat.getDrawable(context,
                                                R.drawable.ic_like_red_24dp));
                                        setSnackbar(getCoordinatorLayout(), "Liked !", "confirm");
                                    } else {
                                        imageViewLike.setImageDrawable(ContextCompat.getDrawable(context,
                                                R.drawable.ic_like_border_grey_800_24dp));
                                    }
                                    setDiscussUserHasLiked(like);
                                    adapter.notifyDataSetChanged();
                                } else {
                                    if (like > 0) {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to like discussion. Please try again !", "alert");
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to unlike discussion. Please try again !", "alert");
                                    }
                                }
                            }
                        } else {
                            if (like > 0) {
                                setSnackbar(getCoordinatorLayout(), "Error while trying to like discussion. Please try again !", "alert");
                            } else {
                                setSnackbar(getCoordinatorLayout(), "Error while trying to unlike discussion. Please try again !", "alert");
                            }
                            Log.d(TAG, "Response is empty error");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        if (like > 0) {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to like discussion. Please try again !", "alert");
                        } else {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to unlike discussion. Please try again !", "alert");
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

                        params.put("discuss_id", String.valueOf(getDiscussId()));
                        Log.d(TAG, "discuss_id " + String.valueOf(getDiscussId()));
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
                MySingleton.getInstance(context).addToRequestQueue(stringRequest);
            }
        } else {
            if (like > 0) {
                setSnackbar(getCoordinatorLayout(), "Error while trying to like discussion.No internet connection found!", "alert");
            } else {
                setSnackbar(getCoordinatorLayout(), "Error while trying to unlike discussion. No internet connection found!", "alert");
            }
        }
    }

    private void flagDiscuss(final Context context, final int flag, final ImageView imageViewFlag, final FlexibleAdapter adapter) {
        String url = URL_API + DISCUSS_FLAG_DISCUSS;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (General.isOnline()) {
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response register " + response);
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error;
                        String errorMessage;
                        boolean result;
                        if (!response.isEmpty()) {
                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                            error = responseObjectModel.isError();
                            errorMessage = responseObjectModel.getErrorMessage();
                            result = responseObjectModel.getResponse();

                            if (error) {
                                if (flag > 0) {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                } else {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                }
                            } else {
                                if (result) {
                                    Log.d(TAG, "Response register " + response);
                                    if (flag > 0) {
                                        imageViewFlag.setImageDrawable(ContextCompat.getDrawable(context,
                                                R.drawable.ic_flag_red_24dp));
                                        setSnackbar(getCoordinatorLayout(), "Flagged !", "confirm");
                                    } else {
                                        imageViewFlag.setImageDrawable(ContextCompat.getDrawable(context,
                                                R.drawable.ic_flag_outline_grey_800_24dp));
                                    }
                                    setDiscussUserHasFlagged(flag);
                                    adapter.notifyDataSetChanged();
                                } else {
                                    if (flag > 0) {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to flag discussion. Please try again !", "alert");
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to un-flag discussion. Please try again !", "alert");
                                    }
                                }
                            }
                        } else {
                            if (flag > 0) {
                                setSnackbar(getCoordinatorLayout(), "Error while trying to flag discussion. Please try again !", "alert");
                            } else {
                                setSnackbar(getCoordinatorLayout(), "Error while trying to un-flag discussion. Please try again !", "alert");
                            }
                            Log.d(TAG, "Response is empty error");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        if (flag > 0) {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to flag discussion. Please try again !", "alert");
                        } else {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to un-flag discussion. Please try again !", "alert");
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

                        params.put("discuss_id", String.valueOf(getDiscussId()));
                        Log.d(TAG, "discuss_id " + String.valueOf(getDiscussId()));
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
                MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
            } else {
                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response register " + response);
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error;
                        String errorMessage;
                        boolean result;
                        if (!response.isEmpty()) {
                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                            error = responseObjectModel.isError();
                            errorMessage = responseObjectModel.getErrorMessage();
                            result = responseObjectModel.getResponse();

                            if (error) {
                                if (flag > 0) {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                } else {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                }
                            } else {
                                if (result) {
                                    Log.d(TAG, "Response register " + response);
                                    if (flag > 0) {
                                        imageViewFlag.setImageDrawable(ContextCompat.getDrawable(context,
                                                R.drawable.ic_flag_red_24dp));
                                        setSnackbar(getCoordinatorLayout(), "Flagged !", "confirm");
                                    } else {
                                        imageViewFlag.setImageDrawable(ContextCompat.getDrawable(context,
                                                R.drawable.ic_flag_outline_grey_800_24dp));
                                    }
                                    setDiscussUserHasFlagged(flag);
                                    adapter.notifyDataSetChanged();
                                } else {
                                    if (flag > 0) {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to flag discussion. Please try again !", "alert");
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to un-flag discussion. Please try again !", "alert");
                                    }
                                }
                            }
                        } else {
                            if (flag > 0) {
                                setSnackbar(getCoordinatorLayout(), "Error while trying to flag discussion. Please try again !", "alert");
                            } else {
                                setSnackbar(getCoordinatorLayout(), "Error while trying to un-flag discussion. Please try again !", "alert");
                            }
                            Log.d(TAG, "Response is empty error");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        if (flag > 0) {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to flag discussion. Please try again !", "alert");
                        } else {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to un-flag discussion. Please try again !", "alert");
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

                        params.put("discuss_id", String.valueOf(getDiscussId()));
                        Log.d(TAG, "discuss_id " + String.valueOf(getDiscussId()));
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
                MySingleton.getInstance(context).addToRequestQueue(stringRequest);
            }
        } else {
            if (flag > 0) {
                setSnackbar(getCoordinatorLayout(), "Error while trying to flag discussion.No internet connection found!", "alert");
            } else {
                setSnackbar(getCoordinatorLayout(), "Error while trying to un-flag discussion. No internet connection found!", "alert");
            }
        }
    }

    private void reviewDiscuss(final Context context, final int review,
                               final FlexibleAdapter adapter, final Button buttonReReview,
                               final LinearLayout linearLayoutBottomButton) {
        String url = URL_API + DISCUSS_FLAG_REVIEWED_DISCUSS;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (General.isOnline()) {
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response register " + response);
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error;
                        String errorMessage;
                        boolean result;
                        if (!response.isEmpty()) {
                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                            error = responseObjectModel.isError();
                            errorMessage = responseObjectModel.getErrorMessage();
                            result = responseObjectModel.getResponse();

                            if (error) {
                                if (review > 0) {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                } else {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                }
                            } else {
                                if (result) {
                                    Log.d(TAG, "Response register " + response);

                                    buttonReReview.setVisibility(View.VISIBLE);
                                    linearLayoutBottomButton.setVisibility(View.GONE);
                                    setSnackbar(getCoordinatorLayout(), "Discussion reviewed !", "confirm");
                                    setDiscussIsReviewed(review);
                                    adapter.notifyDataSetChanged();
                                } else {
                                    if (review > 0) {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to delete discussion. Please try again !", "alert");
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to review discussion. Please try again !", "alert");
                                    }
                                }
                            }
                        } else {
                            if (review > 0) {
                                setSnackbar(getCoordinatorLayout(), "Error while trying to delete discussion. Please try again !", "alert");
                            } else {
                                setSnackbar(getCoordinatorLayout(), "Error while trying to review discussion. Please try again !", "alert");
                            }
                            Log.d(TAG, "Response is empty error");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        if (review > 0) {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to delete discussion. Please try again !", "alert");
                        } else {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to review discussion. Please try again !", "alert");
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

                        params.put("discuss_id", String.valueOf(getDiscussId()));
                        params.put("is_deleted", String.valueOf(review));
                        Log.d(TAG, "discuss_id " + String.valueOf(getDiscussId()));
                        Log.d(TAG, "is_deleted " + String.valueOf(review));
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
                MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
            } else {
                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response register " + response);
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error;
                        String errorMessage;
                        boolean result;
                        if (!response.isEmpty()) {
                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                            error = responseObjectModel.isError();
                            errorMessage = responseObjectModel.getErrorMessage();
                            result = responseObjectModel.getResponse();

                            if (error) {
                                if (review > 0) {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                } else {
                                    setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                                }
                            } else {
                                if (result) {
                                    Log.d(TAG, "Response register " + response);

                                    buttonReReview.setVisibility(View.VISIBLE);
                                    linearLayoutBottomButton.setVisibility(View.GONE);
                                    setSnackbar(getCoordinatorLayout(), "Discussion reviewed !", "confirm");
                                    setDiscussIsReviewed(review);
                                    adapter.notifyDataSetChanged();
                                } else {
                                    if (review > 0) {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to delete discussion. Please try again !", "alert");
                                    } else {
                                        setSnackbar(getCoordinatorLayout(), "Error while trying to review discussion. Please try again !", "alert");
                                    }
                                }
                            }
                        } else {
                            if (review > 0) {
                                setSnackbar(getCoordinatorLayout(), "Error while trying to delete discussion. Please try again !", "alert");
                            } else {
                                setSnackbar(getCoordinatorLayout(), "Error while trying to review discussion. Please try again !", "alert");
                            }
                            Log.d(TAG, "Response is empty error");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        if (review > 0) {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to delete discussion. Please try again !", "alert");
                        } else {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to review discussion. Please try again !", "alert");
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

                        params.put("discuss_id", String.valueOf(getDiscussId()));
                        params.put("is_deleted", String.valueOf(review));
                        Log.d(TAG, "discuss_id " + String.valueOf(getDiscussId()));
                        Log.d(TAG, "is_deleted " + String.valueOf(review));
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
                MySingleton.getInstance(context).addToRequestQueue(stringRequest);
            }
        } else {
            if (review > 0) {
                setSnackbar(getCoordinatorLayout(), "Error while trying to delete discussion. Please try again !", "alert");
            } else {
                setSnackbar(getCoordinatorLayout(), "Error while trying to review discussion. Please try again !", "alert");
            }
        }
    }

    private void submitPoll(Context context, final int pollId,
                            final FlexibleAdapter adapter,
                            final LinearLayout linearLayoutPollResultMain) {
        String url = URL_API + DISCUSS_SUBMIT_POLL_ANSWER_DISCUSS;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (General.isOnline()) {
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response register " + response);
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error;
                        String errorMessage;
                        boolean result;
                        if (!response.isEmpty()) {
                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                            error = responseObjectModel.isError();
                            errorMessage = responseObjectModel.getErrorMessage();
                            result = responseObjectModel.getResponse();

                            if (error) {
                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                            } else {
                                if (result) {
                                    Log.d(TAG, "Response register " + response);
                                    setSnackbar(getCoordinatorLayout(), "Poll answered !", "confirm");
                                    setDiscussUserHasAnsweredPoll(1);
                                    setShowResultsOpened(true);
                                    AnimationHelper.collapse(linearLayoutPollResultMain);
                                    setDiscussUserAnsweredPollId(pollId);
                                    adapter.notifyDataSetChanged();
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "Error while trying to submit poll answer. Please try again !", "alert");
                                }
                            }
                        } else {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to submit poll answer. Please try again !", "alert");
                            Log.d(TAG, "Response is empty error");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        setSnackbar(getCoordinatorLayout(), "Error while trying to submit poll answer. Please try again !", "alert");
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

                        params.put("discuss_poll_id", String.valueOf(pollId));
                        Log.d(TAG, "discuss_poll_id " + String.valueOf(pollId));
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
                MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
            } else {
                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response register " + response);
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error;
                        String errorMessage;
                        boolean result;
                        if (!response.isEmpty()) {
                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                            error = responseObjectModel.isError();
                            errorMessage = responseObjectModel.getErrorMessage();
                            result = responseObjectModel.getResponse();

                            if (error) {
                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                            } else {
                                if (result) {
                                    Log.d(TAG, "Response register " + response);
                                    setSnackbar(getCoordinatorLayout(), "Poll answered !", "confirm");
                                    setDiscussUserHasAnsweredPoll(1);
                                    setShowResultsOpened(true);
                                    AnimationHelper.collapse(linearLayoutPollResultMain);
                                    setDiscussUserAnsweredPollId(pollId);
                                    adapter.notifyDataSetChanged();
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "Error while trying to submit poll answer. Please try again !", "alert");
                                }
                            }
                        } else {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to submit poll answer. Please try again !", "alert");
                            Log.d(TAG, "Response is empty error");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        setSnackbar(getCoordinatorLayout(), "Error while trying to submit poll answer. Please try again !", "alert");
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

                        params.put("discuss_poll_id", String.valueOf(pollId));
                        Log.d(TAG, "discuss_poll_id " + String.valueOf(pollId));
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
                MySingleton.getInstance(context).addToRequestQueue(stringRequest);
            }
        } else {
            setSnackbar(getCoordinatorLayout(), "Error while trying to submit poll. No internet connection found!", "alert");
        }
    }

    private void deleteDiscuss(final Context context, final FlexibleAdapter adapter, final int position) {
        String url = URL_API + DISCUSS_DELETE_DISCUSS;
        final int isDeleted = 1;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (General.isOnline()) {
            if (IS_COMPRESSED > 0) {
                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response register " + response);
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error;
                        String errorMessage;
                        boolean result;
                        if (!response.isEmpty()) {
                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                            error = responseObjectModel.isError();
                            errorMessage = responseObjectModel.getErrorMessage();
                            result = responseObjectModel.getResponse();

                            if (error) {
                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                            } else {
                                if (result) {
                                    Log.d(TAG, "Response register " + response);
                                    setSnackbar(getCoordinatorLayout(), "Deleted !", "confirm");
                                    adapter.removeItem(position);
                                    adapter.notifyDataSetChanged();
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "Error while trying to delete discussion. Please try again !", "alert");
                                }
                            }
                        } else {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to delete discussion. Please try again !", "alert");
                            Log.d(TAG, "Response is empty error");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        setSnackbar(getCoordinatorLayout(), "Error while trying to delete discussion. Please try again !", "alert");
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

                        params.put("discuss_id", String.valueOf(getDiscussId()));
                        params.put("is_deleted", String.valueOf(isDeleted));
                        Log.d(TAG, "discuss_id " + String.valueOf(getDiscussId()));
                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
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
                MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
            } else {
                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d(TAG, "Response register " + response);
                        GsonBuilder builder = new GsonBuilder();
                        Gson mGson = builder.create();
                        boolean error;
                        String errorMessage;
                        boolean result;
                        if (!response.isEmpty()) {
                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                            error = responseObjectModel.isError();
                            errorMessage = responseObjectModel.getErrorMessage();
                            result = responseObjectModel.getResponse();

                            if (error) {
                                setSnackbar(getCoordinatorLayout(), errorMessage, "alert");
                            } else {
                                if (result) {
                                    Log.d(TAG, "Response register " + response);
                                    setSnackbar(getCoordinatorLayout(), "Deleted !", "confirm");
                                    adapter.removeItem(position);
                                    adapter.notifyDataSetChanged();
                                } else {
                                    setSnackbar(getCoordinatorLayout(), "Error while trying to delete discussion. Please try again !", "alert");
                                }
                            }
                        } else {
                            setSnackbar(getCoordinatorLayout(), "Error while trying to delete discussion. Please try again !", "alert");
                            Log.d(TAG, "Response is empty error");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        setSnackbar(getCoordinatorLayout(), "Error while trying to delete discussion. Please try again !", "alert");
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

                        params.put("discuss_id", String.valueOf(getDiscussId()));
                        params.put("is_deleted", String.valueOf(isDeleted));
                        Log.d(TAG, "discuss_id " + String.valueOf(getDiscussId()));
                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));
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
                MySingleton.getInstance(context).addToRequestQueue(stringRequest);
            }
        } else {
            setSnackbar(getCoordinatorLayout(), "Error while trying to delete discussion. No internet connection found!", "alert");
        }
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

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";

        if (getDiscussCreatedByDiscussUserName() != null) {
            name = getDiscussCreatedByDiscussUserName();
            Log.v(TAG, "filter called! " + getDiscussCreatedByDiscussUserName().toLowerCase().trim().contains(constraint));
        }
        return (getDiscussCreatedByDiscussUserName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private CardView cardViewDiscuss;

        private RelativeLayout relativeLayoutOuterCircleImageViewUser, relativeLayoutInnerTextViewUser;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewAbbUser;

        private TextView textViewUserName;
        private TextView textViewSubTitle;

        private TextView textViewLikeCount;
        private ImageView imageViewLikeCount;

        private TextView textViewCommentCount;
        private ImageView imageViewCommentCount;

        private TextView textViewFavCount;
        private ImageView imageViewFavCount;

        private LinearLayout linearLayoutFlagCount;
        private TextView textViewFlagCount;
        private ImageView imageViewFlagCount;

        private TextView textViewDate;
        private ImageView imageViewDate;

        private RelativeLayout relativeLayoutImageViewFlagDelete;
        private ImageView imageViewFlagDelete;

        private SquareLayout squareLayoutPic;
        private ImageView imageViewPic;

        private TextView textViewMessage;

        private LinearLayout linearLayoutPollMain;

        private LinearLayout linearLayoutPollOne;
        private TextView textViewPollTagOne;
        private CheckBox checkBoxPollOne;
        private TextView textViewPollOne;

        private LinearLayout linearLayoutPollTwo;
        private TextView textViewPollTagTwo;
        private CheckBox checkBoxPollTwo;
        private TextView textViewPollTwo;

        private LinearLayout linearLayoutPollThree;
        private TextView textViewPollTagThree;
        private CheckBox checkBoxPollThree;
        private TextView textViewPollThree;

        private LinearLayout linearLayoutPollFour;
        private TextView textViewPollTagFour;
        private CheckBox checkBoxPollFour;
        private TextView textViewPollFour;

        private LinearLayout linearLayoutPollFive;
        private TextView textViewPollTagFive;
        private CheckBox checkBoxPollFive;
        private TextView textViewPollFive;

        private LinearLayout linearLayoutPollButton;
        private TextView textViewPollButton;
        private ImageView imageViewPollButton;

        private LinearLayout linearLayoutTeacherAnswer;
        private TextView textViewTeacherAnswer;
        private ImageView imageViewTeacherAnswer;

        private View viewDividerOne;


        private LinearLayout linearLayoutPollResultMain;

        private LinearLayout linearLayoutPollResultOne;
        private TextView textViewPollResultOne;
        private TextView textViewPollResultValueOne;
        private AnimateHorizontalProgressBar animateProgressBarOne;

        private LinearLayout linearLayoutPollResultTwo;
        private TextView textViewPollResultTwo;
        private TextView textViewPollResultValueTwo;
        private AnimateHorizontalProgressBar animateProgressBarTwo;

        private LinearLayout linearLayoutPollResultThree;
        private TextView textViewPollResultThree;
        private TextView textViewPollResultValueThree;
        private AnimateHorizontalProgressBar animateProgressBarThree;

        private LinearLayout linearLayoutPollResultFour;
        private TextView textViewPollResultFour;
        private TextView textViewPollResultValueFour;
        private AnimateHorizontalProgressBar animateProgressBarFour;

        private LinearLayout linearLayoutPollResultFive;
        private TextView textViewPollResultFive;
        private TextView textViewPollResultValueFive;
        private AnimateHorizontalProgressBar animateProgressBarFive;

        private View viewDividerTwo;

        private LinearLayout linearLayoutBottomButton;
        private ImageView imageViewFavorite;
        private ImageView imageViewLike;
        private ImageView imageViewComment;

        private LinearLayout linearLayoutBottomButtonFlagReview;
        private Button buttonDeclineReview;
        private Button buttonApproveReview;
        private Button buttonReReview;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewDiscuss = view.findViewById(R.id.root_layout);

            this.relativeLayoutOuterCircleImageViewUser = view.findViewById(R.id.relative_layout_outer_circle_image_view_user);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_pic_user);
            this.relativeLayoutInnerTextViewUser = view.findViewById(R.id.relative_layout_inner_text_view_user);
            this.textViewAbbUser = view.findViewById(R.id.text_view_abb_user);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewSubTitle = view.findViewById(R.id.text_view_sub_title);

            this.textViewLikeCount = view.findViewById(R.id.text_view_like_count);
            this.imageViewLikeCount = view.findViewById(R.id.image_view_like_count);

            this.textViewCommentCount = view.findViewById(R.id.text_view_comment_count);
            this.imageViewCommentCount = view.findViewById(R.id.image_view_comment_count);

            this.textViewFavCount = view.findViewById(R.id.text_view_fav_count);
            this.imageViewFavCount = view.findViewById(R.id.image_view_fav_count);

            this.linearLayoutFlagCount = view.findViewById(R.id.linear_layout_flag_count);
            this.textViewFlagCount = view.findViewById(R.id.text_view_flag_count);
            this.imageViewFlagCount = view.findViewById(R.id.image_view_flag_count);

            this.textViewDate = view.findViewById(R.id.text_view_date);
            this.imageViewDate = view.findViewById(R.id.image_view_date);

            this.relativeLayoutImageViewFlagDelete = view.findViewById(R.id.relative_layout_image_view_flag_delete);
            this.imageViewFlagDelete = view.findViewById(R.id.image_view_flag_delete);


            this.squareLayoutPic = view.findViewById(R.id.square_layout_pic);
            this.imageViewPic = view.findViewById(R.id.image_view_pic);

            this.textViewMessage = view.findViewById(R.id.text_view_message);

            // Poll
            this.linearLayoutPollMain = view.findViewById(R.id.linear_layout_poll_main);

            // Poll One
            this.linearLayoutPollOne = view.findViewById(R.id.linear_layout_poll_one);
            this.textViewPollTagOne = view.findViewById(R.id.text_view_poll_tag_one);
            this.checkBoxPollOne = view.findViewById(R.id.check_box_poll_one);
            this.textViewPollOne = view.findViewById(R.id.text_view_poll_one);

            // Poll Two
            this.linearLayoutPollTwo = view.findViewById(R.id.linear_layout_poll_two);
            this.textViewPollTagTwo = view.findViewById(R.id.text_view_poll_tag_two);
            this.checkBoxPollTwo = view.findViewById(R.id.check_box_poll_two);
            this.textViewPollTwo = view.findViewById(R.id.text_view_poll_two);

            // Poll Three
            this.linearLayoutPollThree = view.findViewById(R.id.linear_layout_poll_three);
            this.textViewPollTagThree = view.findViewById(R.id.text_view_poll_tag_three);
            this.checkBoxPollThree = view.findViewById(R.id.check_box_poll_three);
            this.textViewPollThree = view.findViewById(R.id.text_view_poll_three);

            // Poll Four
            this.linearLayoutPollFour = view.findViewById(R.id.linear_layout_poll_four);
            this.textViewPollTagFour = view.findViewById(R.id.text_view_poll_tag_four);
            this.checkBoxPollFour = view.findViewById(R.id.check_box_poll_four);
            this.textViewPollFour = view.findViewById(R.id.text_view_poll_four);

            // Poll Five
            this.linearLayoutPollFive = view.findViewById(R.id.linear_layout_poll_five);
            this.textViewPollTagFive = view.findViewById(R.id.text_view_poll_tag_five);
            this.checkBoxPollFive = view.findViewById(R.id.check_box_poll_five);
            this.textViewPollFive = view.findViewById(R.id.text_view_poll_five);

            // Poll Button
            this.linearLayoutPollButton = view.findViewById(R.id.linear_layout_poll_button);
            this.imageViewPollButton = view.findViewById(R.id.image_view_poll_button);
            this.textViewPollButton = view.findViewById(R.id.text_view_poll_button);

            // Poll Teacher Answer
            this.linearLayoutTeacherAnswer = view.findViewById(R.id.linear_layout_teacher_answer);
            this.imageViewTeacherAnswer = view.findViewById(R.id.image_view_teacher_answer);
            this.textViewTeacherAnswer = view.findViewById(R.id.text_view_teacher_answer);

            this.viewDividerOne = view.findViewById(R.id.view_divider_one);


            // Poll Result
            this.linearLayoutPollResultMain = view.findViewById(R.id.linear_layout_poll_result_main);

            // Poll Result One
            this.linearLayoutPollResultOne = view.findViewById(R.id.linear_layout_poll_result_one);
            this.textViewPollResultOne = view.findViewById(R.id.text_view_poll_result_one);
            this.animateProgressBarOne = view.findViewById(R.id.animate_progress_bar_one);
            this.textViewPollResultValueOne = view.findViewById(R.id.text_view_poll_result_value_one);

            // Poll Result Two
            this.linearLayoutPollResultTwo = view.findViewById(R.id.linear_layout_poll_result_two);
            this.textViewPollResultTwo = view.findViewById(R.id.text_view_poll_result_two);
            this.animateProgressBarTwo = view.findViewById(R.id.animate_progress_bar_two);
            this.textViewPollResultValueTwo = view.findViewById(R.id.text_view_poll_result_value_two);

            // Poll Result Three
            this.linearLayoutPollResultThree = view.findViewById(R.id.linear_layout_poll_result_three);
            this.textViewPollResultThree = view.findViewById(R.id.text_view_poll_result_three);
            this.animateProgressBarThree = view.findViewById(R.id.animate_progress_bar_three);
            this.textViewPollResultValueThree = view.findViewById(R.id.text_view_poll_result_value_three);

            // Poll Result Four
            this.linearLayoutPollResultFour = view.findViewById(R.id.linear_layout_poll_result_four);
            this.textViewPollResultFour = view.findViewById(R.id.text_view_poll_result_four);
            this.animateProgressBarFour = view.findViewById(R.id.animate_progress_bar_four);
            this.textViewPollResultValueFour = view.findViewById(R.id.text_view_poll_result_value_four);

            // Poll Result Five
            this.linearLayoutPollResultFive = view.findViewById(R.id.linear_layout_poll_result_five);
            this.textViewPollResultFive = view.findViewById(R.id.text_view_poll_result_five);
            this.animateProgressBarFive = view.findViewById(R.id.animate_progress_bar_five);
            this.textViewPollResultValueFive = view.findViewById(R.id.text_view_poll_result_value_five);

            this.viewDividerTwo = view.findViewById(R.id.view_divider_two);

            // LinearLayout Card Bottom
            this.linearLayoutBottomButton = view.findViewById(R.id.linear_layout_bottom_button);
            this.imageViewLike = view.findViewById(R.id.image_view_like);
            this.imageViewComment = view.findViewById(R.id.image_view_comment);
            this.imageViewFavorite = view.findViewById(R.id.image_view_favorite);

            // Body
            this.linearLayoutBottomButtonFlagReview = view.findViewById(R.id.linear_layout_bottom_buttons_flag_review);
            this.buttonDeclineReview = view.findViewById(R.id.button_decline_review);
            this.buttonApproveReview = view.findViewById(R.id.button_approve_review);
            this.buttonReReview = view.findViewById(R.id.button_re_review);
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
        return "DiscussSimpleItem[" + super.toString() + "]";
    }

}