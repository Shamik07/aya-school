package in.thinktek.aayaa.viewholder.vacancies;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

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
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.CreateEditGuestTeacherReviewActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacanciesTeacherReviewsSubItem extends VacanciesTeacherReviewsAbstractModelItem<VacanciesTeacherReviewsSubItem.ChildViewHolder>
        implements ISectionable<VacanciesTeacherReviewsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = VacanciesTeacherReviewsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public VacanciesTeacherReviewsSubItem(String id) {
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
        return R.layout.list_item_guest_teacher_review;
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
            holder.linearLayoutRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayout.getVisibility() == View.VISIBLE) {
            holder.linearLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            if (getReviewLeft() > 0) {
                holder.textViewReviewTitle.setVisibility(View.VISIBLE);

                holder.textViewUserName.setText("Teacher - " + getTeacherName());
                holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewReviewTitle.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewSubject.setText("Hired for the post of  - " + getHiredForThePostOf());
                holder.textViewSubject.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewSubject.setTextColor(ContextCompat.getColor(holder.textViewSubject.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewDescription.setText("Description - " + getReviewDescription());
                holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewDateCreated.setText(getDateApproved());
                holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDateCreated.setTextColor(ContextCompat.getColor(holder.textViewDateCreated.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutCircleImageView.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewAbb.setVisibility(View.GONE);
                holder.textViewSelectAbb.setVisibility(View.GONE);

                String imageLink = getTeacherImageLink();
                Log.d("JSON", "imageLink Pre " + imageLink);
                if (imageLink == null) {
                    imageLink = "http:\\/\\/scontent-a-fra.cdninstagram.com\\/hphotos-xpf1\\/t51.2885-15\\/s306x306\\/e15\\/10665483_429615813855717_1490926670_n.jpg";
                }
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
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewUserPic.getContext()).clear(
                            holder.circleImageViewUserPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);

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
            } else {
                holder.textViewReviewTitle.setText(getReviewTitle());
                holder.textViewReviewTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewReviewTitle.setTextColor(ContextCompat.getColor(holder.textViewReviewTitle.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewUserName.setText("Teacher - " + getTeacherName());
                holder.textViewUserName.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewSubject.setText("Hired for the post of  - " + getHiredForThePostOf());
                holder.textViewSubject.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewSubject.setTextColor(ContextCompat.getColor(holder.textViewSubject.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewDescription.setText("Description - " + getReviewDescription());
                holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewDateCreated.setText(getDateApproved());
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
                }


                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutCircleImageView.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewAbb.setVisibility(View.GONE);
                holder.textViewSelectAbb.setVisibility(View.GONE);

                String imageLink = getTeacherImageLink();
                Log.d("JSON", "imageLink Pre " + imageLink);
                if (imageLink == null) {
                    imageLink = "http:\\/\\/scontent-a-fra.cdninstagram.com\\/hphotos-xpf1\\/t51.2885-15\\/s306x306\\/e15\\/10665483_429615813855717_1490926670_n.jpg";
                }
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
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewUserPic.getContext()).clear(
                            holder.circleImageViewUserPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getTeacherName() != null && getTeacherName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getTeacherName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setVacanciesTeacherReviewAdapterPosition(holder.getAdapterPosition());

        if (getReviewLeft() > 0) {
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditGuestTeacherReviewActivity.class);
                    launchNewIntent.putExtra("type", "update");
                    launchNewIntent.putExtra("guest_teacher_review_id", getGuestTeacherReviewId());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        } else {
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditGuestTeacherReviewActivity.class);
                    launchNewIntent.putExtra("type", "create");
                    launchNewIntent.putExtra("guest_teacher_review_id", getGuestTeacherReviewId());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getTeacherName() != null) {
            name = getTeacherName();
            Log.v(TAG, "filter called! " + getTeacherName().toLowerCase().trim().contains(constraint));
        }
        return (getTeacherName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends ExpandableViewHolder {

        private TextView textViewReviewTitle, textViewUserName, textViewSubject, textViewDescription, textViewDateCreated,
                textViewReview, textViewSelectAbb;
        private CircleImageView circleImageViewUserPic;
        private RelativeLayout relativeLayoutCircleImageView, relativeLayoutOuterTextViewAbb, relativeLayoutInnerTextViewAbb;
        private LinearLayout linearLayoutRootLayout;
        public Context mContext;
        private View viewDivider;
        private ImageView imageViewReview;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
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
        return "VacanciesTeacherReviewsSubItem[" + super.toString() + "]";
    }

}