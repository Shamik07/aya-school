package in.thinktek.aayaa.viewholder.social.club;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.UserProfileViewActivity;
import in.thinktek.aayaa.ui.activity.createEditView.social.club.CreateEditViewClubImageActivity;
import in.thinktek.aayaa.ui.activity.viewpager.ClubActivity;
import in.thinktek.aayaa.ui.fragment.SingleImageDialogFragment;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClubImagesSimpleItem extends ClubImagesAbstractModelItem<ClubImagesSimpleItem.ParentViewHolder>
        implements IFlexible<ClubImagesSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = ClubImagesSimpleItem.class.getSimpleName();

    public ClubImagesSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_club_image;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, List<Object> payloads) {
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getClubImageTitle() != null && getClubImageTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewImageTitle, getClubImageTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.rootLayout.setRadius(holder.rootLayout.getContext().getResources().getDimension(
                    R.dimen.card_elevation));
            holder.rootLayout.setCardElevation(holder.rootLayout.getContext().getResources().getDimension(
                    R.dimen.card_radius));
            holder.rootLayout.setUseCompatPadding(false);


            String imageTitleLink = getClubImageTitle();
            if (imageTitleLink != null) {
                if (imageTitleLink.endsWith("gif")) {
                    Glide.with(holder.itemView.getContext())
                            .load(imageTitleLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewClubImage);
                } else {
                    Glide.with(holder.itemView.getContext())
                            .asBitmap()
                            .load(imageTitleLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewClubImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(holder.imageViewClubImage.getContext()).clear(
                        holder.imageViewClubImage.getRootView());
                // remove the placeholder (optional); read comments below
                holder.imageViewClubImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            holder.textViewImageTitle.setText(getClubImageTitle());
            holder.textViewImageTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewImageTitle.setTextColor(ContextCompat.getColor(holder.textViewImageTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewUserName.setText(getUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));

            holder.textViewDate.setText(getDateCreated());
            holder.textViewDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDate.setTextColor(ContextCompat.getColor(holder.textViewDate.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.squareLayoutClubImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Bundle bundle = new Bundle();
                    bundle.putSerializable("image", getClubImageTitle());
                    bundle.putString("name", getClubImageTitle());
                    bundle.putString("date", getDateCreated());

                    ClubActivity clubActivity = (ClubActivity) view.getContext();
                    FragmentTransaction ft = clubActivity.getSupportFragmentManager().beginTransaction();
                    SingleImageDialogFragment newFragment = SingleImageDialogFragment.newInstance();
                    newFragment.setArguments(bundle);
                    newFragment.show(ft, "slideshow");
                }
            });

            if (IS_PRIME) {
                holder.relativeLayoutClubPicMain.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("user_name", getUserName());
                        launchNewIntent.putExtra("user_abb", getUserAbb());
                        launchNewIntent.putExtra("user_has_image", getUserHasImage());
                        launchNewIntent.putExtra("user_image_link", getUserImageLink());
                        launchNewIntent.putExtra("user_sub_account_type", getCreatedByUserSubAccountType());
                        launchNewIntent.putExtra("user_is_online", 0);
                        launchNewIntent.putExtra("user_prime_id", getCreatedByUserPrimeId());
                        launchNewIntent.putExtra("user_account_id", getCreatedByUserAccountId());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }

            if (getIsAdmin() > 0) {
                holder.linearLayoutMain.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewClubImageActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("club_id", getClubId());
                        launchNewIntent.putExtra("is_admin", getIsAdmin());
                        launchNewIntent.putExtra("club_image_id", getClubImageId());
                        launchNewIntent.putExtra("is_deleted", 0);
                        launchNewIntent.putExtra("image_link", getClubImageLink());
                        launchNewIntent.putExtra("title", getClubImageTitle());
                        launchNewIntent.putExtra("created_by_user_name", getUserName());
                        launchNewIntent.putExtra("created_by_user_abb", getUserAbb());
                        launchNewIntent.putExtra("created_by_user_has_image", getUserHasImage());
                        launchNewIntent.putExtra("created_by_user_image_link", getUserImageLink());
                        launchNewIntent.putExtra("created_by_user_sub_account_type", getCreatedByUserSubAccountType());
                        launchNewIntent.putExtra("created_by_date_created", getDateCreated());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }

            if (getUserHasImage() > 0) {
                holder.circleImageViewClubPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewClubPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewClubAbb.setVisibility(View.GONE);
                holder.textViewClubAbb.setVisibility(View.GONE);

                String imageLink = getUserImageLink();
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
                        ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));
                holder.circleImageViewClubPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewClubPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewClubPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewClubAbb.setVisibility(View.VISIBLE);
                holder.textViewClubAbb.setVisibility(View.VISIBLE);

                holder.textViewClubAbb.setText(getUserAbb());
                holder.textViewClubAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewClubAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewClubAbb.getContext(),
                        CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                holder.textViewClubAbb.setBackground(ContextCompat.getDrawable(holder.textViewClubAbb.getContext(),
                        CircleProvider.ColorPrimary(getCreatedByUserSubAccountType())));
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getClubImageTitle() != null) {
            name = getClubImageTitle();
            Log.v(TAG, "filter called! " + getClubImageTitle().toLowerCase().trim().contains(constraint));
        }
        return (getClubImageTitle() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout linearLayoutRootLayoutClubImage;
        private CardView rootLayout;
        private RelativeLayout relativeLayoutClubPicMain, relativeLayoutImageViewClubPic, relativeLayoutInnerTextViewClubAbb;
        private CircleImageView circleImageViewClubPic;
        private TextView textViewClubAbb;
        private SquareLayout squareLayoutClubImage;
        private ImageView imageViewClubImage;
        private LinearLayout linearLayoutMain;

        private TextView textViewImageTitle, textViewUserName, textViewDate;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);
            this.rootLayout = (CardView) view.findViewById(R.id.root_layout);

            this.squareLayoutClubImage = view.findViewById(R.id.square_layout_club_image);
            this.imageViewClubImage = view.findViewById(R.id.image_view_club_image);

            this.relativeLayoutClubPicMain = (RelativeLayout) view.findViewById(R.id.relative_layout_club_pic_main);

            this.relativeLayoutImageViewClubPic = (RelativeLayout) view.findViewById(R.id.relative_layout_circle_image_view_club);
            this.circleImageViewClubPic = (CircleImageView) view.findViewById(R.id.circle_image_view_pic_club);

            this.relativeLayoutInnerTextViewClubAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_abb_club);
            this.textViewClubAbb = (TextView) view.findViewById(R.id.text_view_abb_club);

            this.linearLayoutMain = view.findViewById(R.id.linear_layout_main);
            this.textViewImageTitle = (TextView) view.findViewById(R.id.text_view_image_title);
            this.textViewUserName = (TextView) view.findViewById(R.id.text_view_user_name);
            this.textViewDate = (TextView) view.findViewById(R.id.text_view_date);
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
        return "FeesPaidSimpleItem[" + super.toString() + "]";
    }

}