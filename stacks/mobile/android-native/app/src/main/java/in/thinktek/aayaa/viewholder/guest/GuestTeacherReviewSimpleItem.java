package in.thinktek.aayaa.viewholder.guest;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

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

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestTeacherReviewSimpleItem extends GuestTeacherReviewAbstractModelItem<GuestTeacherReviewSimpleItem.ParentViewHolder>
        implements IFlexible<GuestTeacherReviewSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = GuestTeacherReviewSimpleItem.class.getSimpleName();

    public GuestTeacherReviewSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_guest_teacher_review;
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
            holder.linearLayoutRootLayout.setVisibility(getGuestTeacherReviewRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayout.getVisibility() == View.VISIBLE) {
            holder.linearLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutRootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.textViewReviewTitle.setText(getReviewTitle());
            holder.textViewReviewTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewReviewTitle.setTextColor(ContextCompat.getColor(holder.textViewReviewTitle.getContext(),
                    ColorProvider.ColorPrimary(getUserSubAccountType())));

            holder.textViewUserName.setText(getUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewSubject.setText("Subject - " + getSubjectTitle());
            holder.textViewSubject.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSubject.setTextColor(ContextCompat.getColor(holder.textViewSubject.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewDescription.setText("Description - " + getReviewDescription());
            holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewDateCreated.setText(getReviewTimeStamp());
            holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateCreated.setTextColor(ContextCompat.getColor(holder.textViewDateCreated.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
            holder.relativeLayoutCircleImageView.setVisibility(View.VISIBLE);

            switch (getReview()) {
                case 1: {
                    holder.textViewReview.setText("Terrible");
                    holder.textViewReview.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewReview.setTextColor(ContextCompat.getColor(holder.textViewReview.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    holder.imageViewReview.setImageResource(R.drawable.review_emoji_terrible);
                }
                break;

                case 2: {
                    holder.textViewReview.setText("Bad");
                    holder.textViewReview.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewReview.setTextColor(ContextCompat.getColor(holder.textViewReview.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    holder.imageViewReview.setImageResource(R.drawable.review_emoji_bad);
                }
                break;

                case 3: {
                    holder.textViewReview.setText("Okay");
                    holder.textViewReview.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewReview.setTextColor(ContextCompat.getColor(holder.textViewReview.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    holder.imageViewReview.setImageResource(R.drawable.review_emoji_okay);
                }
                break;

                case 4: {
                    holder.textViewReview.setText("Good");
                    holder.textViewReview.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewReview.setTextColor(ContextCompat.getColor(holder.textViewReview.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    holder.imageViewReview.setImageResource(R.drawable.review_emoji_good);
                }
                break;

                case 5: {
                    holder.textViewReview.setText("Great");
                    holder.textViewReview.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewReview.setTextColor(ContextCompat.getColor(holder.textViewReview.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    holder.imageViewReview.setImageResource(R.drawable.review_emoji_great);
                }
                break;

                default: {
                    holder.textViewReview.setText("Okay");
                    holder.textViewReview.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewReview.setTextColor(ContextCompat.getColor(holder.textViewReview.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    holder.imageViewReview.setImageResource(R.drawable.review_emoji_okay);
                }
                break;
            }

            if (getUserHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutCircleImageView.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewAbb.setVisibility(View.GONE);
                holder.textViewSelectAbb.setVisibility(View.GONE);

                String imageLink = getUserImageLink();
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
                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary(getUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);
                holder.relativeLayoutCircleImageView.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewAbb.setVisibility(View.VISIBLE);
                holder.textViewSelectAbb.setVisibility(View.VISIBLE);

                holder.textViewSelectAbb.setText(getUserAbb());
                holder.textViewSelectAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewAbb.getContext(), CircleProvider.ColorDark(getUserSubAccountType())));
                holder.textViewSelectAbb.setBackground(ContextCompat.getDrawable(holder.textViewSelectAbb.getContext(), CircleProvider.ColorDark(getUserSubAccountType())));
            }
               /* if(getReviewIsPending() > 0){
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent launchNewIntent = new Intent(view.getContext(), CreateEditGuestTeacherReviewActivity.class);
                            launchNewIntent.putExtra("type", "create");
                            launchNewIntent.putExtra("guest_teacher_review_id", getGuestTeacherReviewId());
                            view.getContext().startActivity(launchNewIntent);
                        }
                    });
                }*/
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getReviewTitle() != null && getReviewTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewReviewTitle, getReviewTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setGuestTeacherReviewAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";

        if (getSubjectTitle() != null) {
            name = getSubjectTitle();
            Log.v(TAG, "filter called! " + name.toLowerCase().trim().contains(constraint));
        }

        return (name != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewReviewTitle, textViewUserName, textViewSubject, textViewDescription, textViewDateCreated,
                textViewReview, textViewSelectAbb;
        private CircleImageView circleImageViewUserPic;
        private RelativeLayout relativeLayoutCircleImageView, relativeLayoutOuterTextViewAbb, relativeLayoutInnerTextViewAbb;
        private LinearLayout linearLayoutRootLayout;
        public Context mContext;
        private View viewDivider;
        private ImageView imageViewReview;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.linearLayoutRootLayout = view.findViewById(R.id.root_layout_select);

            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_pic);
            this.relativeLayoutCircleImageView = view.findViewById(R.id.relative_layout_circle_image_view_pic);

            this.relativeLayoutOuterTextViewAbb = view.findViewById(R.id.relative_layout_text_view_abb);
            this.relativeLayoutInnerTextViewAbb = view.findViewById(R.id.relative_layout_inner_text_view_abb);
            this.textViewSelectAbb = view.findViewById(R.id.text_view_abb);

            this.textViewReviewTitle = view.findViewById(R.id.text_view_title);
            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewSubject = view.findViewById(R.id.text_view_subject);
            this.textViewDateCreated = view.findViewById(R.id.text_view_date_created);

            this.textViewDescription = view.findViewById(R.id.text_view_description);

            this.imageViewReview = view.findViewById(R.id.image_view_review);
            this.textViewReview = view.findViewById(R.id.text_view_review);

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
        return "GuestTeacherReviewSimpleItem[" + super.toString() + "]";
    }

}