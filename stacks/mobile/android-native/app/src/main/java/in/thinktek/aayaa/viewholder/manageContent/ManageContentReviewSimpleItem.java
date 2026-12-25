package in.thinktek.aayaa.viewholder.manageContent;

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
import androidx.cardview.widget.CardView;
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
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.manageContent.CreateEditViewManageContentReview;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentReviewSimpleItem extends ManageContentReviewAbstractModelItem<ManageContentReviewSimpleItem.ParentViewHolder>
        implements IFlexible<ManageContentReviewSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = ManageContentReviewSimpleItem.class.getSimpleName();

    public ManageContentReviewSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_manage_content_review;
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
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorBackground()));

            holder.cardViewReview.setBackgroundColor(
                    ContextCompat.getColor(holder.cardViewReview.getContext(),
                            ColorProvider.ColorCardBackground()));
            holder.cardViewReview.setRadius(
                    holder.cardViewReview.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewReview.setCardElevation(
                    holder.cardViewReview.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewReview.setUseCompatPadding(false);

            if (getQuestionHasImage() > 0) {
                holder.squareLayoutPicQuestion.setVisibility(View.VISIBLE);
                holder.imageViewPicQuestion.setVisibility(View.VISIBLE);

                String imageLink = getQuestionImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPicQuestion);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPicQuestion);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.imageViewPicQuestion.getContext()).clear(
                            holder.imageViewPicQuestion.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.imageViewPicQuestion.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

            } else {
                holder.squareLayoutPicQuestion.setVisibility(View.GONE);
                holder.imageViewPicQuestion.setVisibility(View.GONE);
            }

            if (getQuestionHasText() > 0) {
                holder.textViewQuestion.setVisibility(View.VISIBLE);
                holder.textViewQuestion.setText(getQuestionText());
                holder.textViewQuestion.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewQuestion.setTextColor(ContextCompat.getColor(holder.textViewQuestion.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
            } else {
                holder.textViewQuestion.setVisibility(View.GONE);
            }

            holder.textViewSubjectTitle.setVisibility(View.VISIBLE);
            holder.textViewSubjectTitle.setText(getSubjectName());
            holder.textViewSubjectTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSubjectTitle.setTextColor(ContextCompat.getColor(holder.textViewSubjectTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewChapterName.setVisibility(View.VISIBLE);
            holder.textViewChapterName.setText(getChapterName());
            holder.textViewChapterName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewChapterName.setTextColor(ContextCompat.getColor(holder.textViewChapterName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewFavCount.setVisibility(View.VISIBLE);
            holder.textViewFavCount.setText("Fav count - " + getFavCount());
            holder.textViewFavCount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewFavCount.setTextColor(ContextCompat.getColor(holder.textViewFavCount.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewDateCreated.setVisibility(View.VISIBLE);
            holder.textViewDateCreated.setText(getDateCreated());
            holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateCreated.setTextColor(ContextCompat.getColor(holder.textViewDateCreated.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getSubjectHasImage() > 0) {
                holder.relativeLayoutCircleImageViewSubject.setVisibility(View.VISIBLE);
                holder.circleImageViewSubject.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewSubjectAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewSubjectAbb.setVisibility(View.GONE);
                holder.textViewSubjectAbb.setVisibility(View.GONE);

                String imageLink = getSubjectImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSubject);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSubject);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewSubject.getContext()).clear(
                            holder.circleImageViewSubject.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewSubject.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewSubject.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewSubject.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                holder.relativeLayoutCircleImageViewSubject.setVisibility(View.GONE);
                holder.circleImageViewSubject.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewSubjectAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewSubjectAbb.setVisibility(View.VISIBLE);
                holder.textViewSubjectAbb.setVisibility(View.VISIBLE);

                holder.textViewSubjectAbb.setText(getSubjectAbb());
                holder.textViewSubjectAbb.setTypeface(AppConstants.mTypefaceHeading);

                holder.relativeLayoutInnerTextViewSubjectAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewSubjectAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageContentReview.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", "Edit review");
                    launchNewIntent.putExtra("review_id", getReviewId());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getQuestionText() != null && getQuestionText().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSubjectTitle, getQuestionText(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";
        if (getQuestionText() != null) {
            name = getQuestionText();
            Log.v(TAG, "filter called! " + getQuestionText().toLowerCase().trim().contains(constraint));
        }
        return (getQuestionText() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewSubjectAbb, textViewSubjectTitle, textViewChapterName, textViewFavCount;
        private TextView textViewDateCreated, textViewQuestion;
        private LinearLayout rootLayout;
        private CircleImageView circleImageViewSubject;
        private ImageView imageViewPicQuestion;
        private RelativeLayout relativeLayoutCircleImageViewSubject, relativeLayoutOuterTextViewSubjectAbb,
                relativeLayoutInnerTextViewSubjectAbb, relativeLayoutMain;
        public Context mContext;
        private CardView cardViewReview;
        private SquareLayout squareLayoutPicQuestion;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout_review);
            this.cardViewReview = view.findViewById(R.id.card_view_review);

            this.relativeLayoutMain = view.findViewById(R.id.relative_layout_main);
            this.textViewQuestion = view.findViewById(R.id.text_view_question);

            this.squareLayoutPicQuestion = view.findViewById(R.id.square_layout_pic_question);
            this.imageViewPicQuestion = view.findViewById(R.id.image_view_pic_question);

            this.relativeLayoutCircleImageViewSubject = view.findViewById(R.id.relative_layout_circle_image_view_user_review);
            this.circleImageViewSubject = view.findViewById(R.id.circle_image_view_user_pic_review);

            this.relativeLayoutOuterTextViewSubjectAbb = view.findViewById(R.id.relative_layout_outer_text_view_user_abb_review);
            this.relativeLayoutInnerTextViewSubjectAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb_review);
            this.textViewSubjectAbb = view.findViewById(R.id.text_view_user_abb_review);

            this.textViewSubjectTitle = view.findViewById(R.id.text_view_subject_title);
            this.textViewChapterName = view.findViewById(R.id.text_view_chapter_name);
            this.textViewFavCount = view.findViewById(R.id.text_view_fav_count);
            this.textViewDateCreated = view.findViewById(R.id.text_view_date_created);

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
        return "DailyTakeAttendanceStudentListSimpleItem[" + super.toString() + "]";
    }

}