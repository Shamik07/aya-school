package in.thinktek.aayaa.viewholder.manageContent;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.manageContent.CreateEditViewManageContentQuizActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentQuizSimpleItem extends ManageContentQuizAbstractModelItem<ManageContentQuizSimpleItem.ParentViewHolder>
        implements IFlexible<ManageContentQuizSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = ManageContentQuizSimpleItem.class.getSimpleName();

    public ManageContentQuizSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_manage_content_quiz;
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
            holder.cardViewRootLayout.setVisibility(getManageContentQuizRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setBackgroundColor(
                    ContextCompat.getColor(holder.cardViewRootLayout.getContext(),
                            ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(
                    holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(
                    holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            if (getManageContentQuizQuestionHasText() > 0) {
                holder.textViewQuestion.setVisibility(View.VISIBLE);
                holder.textViewQuestion.setText(getManageContentQuizQuestion());
                holder.textViewQuestion.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewQuestion.setTextColor(ContextCompat.getColor(holder.textViewQuestion.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));
            } else {
                holder.textViewQuestion.setVisibility(View.GONE);
            }

            holder.textViewSubjectName.setText("Subject - " + getManageContentQuizSubjectTitle());
            holder.textViewSubjectName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSubjectName.setTextColor(ContextCompat.getColor(holder.textViewSubjectName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewChapterName.setText("Chapter - " + getManageContentQuizChapterTitle());
            holder.textViewChapterName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewChapterName.setTextColor(ContextCompat.getColor(holder.textViewChapterName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewUsedCount.setText("Used - " + String.valueOf(getUsedCount()));
            holder.textViewUsedCount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUsedCount.setTextColor(ContextCompat.getColor(holder.textViewUsedCount.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewCorrectCount.setText("Correctly answered - " + String.valueOf(getCorrectlyAnsweredCount()));
            holder.textViewCorrectCount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCorrectCount.setTextColor(ContextCompat.getColor(holder.textViewCorrectCount.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfOptions.setText("Number of options - " + String.valueOf(getQuizDatabaseNumberOfOptions()));
            holder.textViewNumberOfOptions.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfOptions.setTextColor(ContextCompat.getColor(holder.textViewNumberOfOptions.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewDateCreated.setText("Date - " + getDateCreated());
            holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateCreated.setTextColor(ContextCompat.getColor(holder.textViewDateCreated.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getManageContentQuizHasImage() > 0) {
                holder.squareLayoutPicManageContentQuiz.setVisibility(View.VISIBLE);
                holder.imageViewManageContentQuiz.setVisibility(View.VISIBLE);

                String imageLink = getManageContentQuizImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewManageContentQuiz);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewManageContentQuiz);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.imageViewManageContentQuiz.getContext()).clear(
                            holder.imageViewManageContentQuiz.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.imageViewManageContentQuiz.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
            } else {
                holder.squareLayoutPicManageContentQuiz.setVisibility(View.GONE);
                holder.imageViewManageContentQuiz.setVisibility(View.GONE);
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageContentQuizActivity.class);
                launchNewIntent.putExtra("type", "edit");
                launchNewIntent.putExtra("activity_title", "Quiz Id - " + String.valueOf(getManageContentQuizId()));
                launchNewIntent.putExtra("quiz_database_id", getManageContentQuizId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getManageContentQuizSubjectTitle() != null && getManageContentQuizSubjectTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSubjectName, getManageContentQuizSubjectTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setManageContentQuizAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getManageContentQuizSubjectTitle() != null) {
            name = getManageContentQuizSubjectTitle();
            Log.v(TAG, "filter called! " + getManageContentQuizSubjectTitle().toLowerCase().trim().contains(constraint));
        }
        return (getManageContentQuizSubjectTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private SquareLayout squareLayoutPicManageContentQuiz;
        private TextView textViewQuestion, textViewUsedCount, textViewDateCreated;
        private ImageView imageViewManageContentQuiz;
        private CardView cardViewRootLayout;
        private TextView textViewSubjectName, textViewChapterName, textViewCorrectCount, textViewNumberOfOptions;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout_manage_content_quiz);
            this.squareLayoutPicManageContentQuiz = view.findViewById(R.id.square_layout_pic_manage_content_quiz);
            this.imageViewManageContentQuiz = view.findViewById(R.id.image_view_pic_manage_content_quiz);

            this.textViewQuestion = view.findViewById(R.id.text_view_question);
            this.textViewSubjectName = view.findViewById(R.id.text_view_subject_name);
            this.textViewChapterName = view.findViewById(R.id.text_view_chapter_name);

            this.textViewUsedCount = view.findViewById(R.id.text_view_used_count);
            this.textViewCorrectCount = view.findViewById(R.id.text_view_correct_count);
            this.textViewNumberOfOptions = view.findViewById(R.id.text_view_number_of_options);

            this.textViewDateCreated = view.findViewById(R.id.text_view_user_date_created);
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
        return "ManageContentQuizSimpleItem[" + super.toString() + "]";
    }

}