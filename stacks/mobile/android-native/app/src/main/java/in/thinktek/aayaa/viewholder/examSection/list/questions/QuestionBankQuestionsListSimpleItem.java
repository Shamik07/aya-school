package in.thinktek.aayaa.viewholder.examSection.list.questions;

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
import com.google.android.material.snackbar.Snackbar;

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
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.examSection.questionBank.CreateEditViewQuestionBankQuestionActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuestionBankQuestionsListSimpleItem extends QuestionBankQuestionsListAbstractModelItem<QuestionBankQuestionsListSimpleItem.ParentViewHolder>
        implements IFlexible<QuestionBankQuestionsListSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = QuestionBankQuestionsListSimpleItem.class.getSimpleName();
    private Snackbar snackbar;

    public QuestionBankQuestionsListSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public String toString() {
        return "NewsPagesListSimpleItem[" + super.toString() + "]";
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_question_bank_question_list;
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
            holder.rootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.rootLayout.setRadius(
                    holder.rootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.rootLayout.setCardElevation(
                    holder.rootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.rootLayout.setUseCompatPadding(false);

            if(getIsCreator() > 0){
                holder.textViewUserName.setText("Created by - You");
                holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }else{
                holder.textViewUserName.setText("Created by - "+getCreatedByUserName());
                holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                        ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));
            }

            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);

            if (getQuestionHasText() > 0) {
                Log.d(TAG, "Unable to set UI");

                holder.textViewText.setVisibility(View.VISIBLE);
                holder.textViewText.setText(getQuestionText());
                holder.textViewText.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewText.setTextColor(ContextCompat.getColor(holder.textViewText.getContext(),
                        ColorProvider.ColorPrimaryText()));
            } else {
                holder.textViewText.setVisibility(View.GONE);
            }

            if (getQuestionHasImage() > 0) {
                holder.squareLayoutImage.setVisibility(View.VISIBLE);
                holder.imageViewImage.setVisibility(View.VISIBLE);

                String imageLink = getQuestionImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewImage);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewImage);
                    }
                } else {
                    Glide.with(holder.imageViewImage.getContext()).clear(
                            holder.imageViewImage.getRootView());
                    holder.imageViewImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
            } else {
                holder.squareLayoutImage.setVisibility(View.GONE);
                holder.imageViewImage.setVisibility(View.GONE);
            }

            if (getShowChapterName() > 0) {
                holder.textViewChapter.setVisibility(View.VISIBLE);
                holder.textViewChapter.setText("Chapter - " + getChapterTitle());
                holder.textViewChapter.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewChapter.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                        ColorProvider.ColorSecondaryText()));
            } else {
                holder.textViewChapter.setVisibility(View.GONE);
            }

            if (getShowSubjectName() > 0) {
                holder.textViewSubject.setVisibility(View.VISIBLE);
                holder.textViewSubject.setText("Subject - " + getSubjectTitle());
                holder.textViewSubject.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewSubject.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                        ColorProvider.ColorSecondaryText()));
            } else {
                holder.textViewSubject.setVisibility(View.GONE);
            }

            if(getIsMultipleChoice() > 0){
                holder.textViewIsMultipleChoice.setText("Is multiple choice - Yes");
            }else{
                holder.textViewIsMultipleChoice.setText("Is multiple choice - No");
            }
            holder.textViewIsMultipleChoice.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewIsMultipleChoice.setTextColor(ContextCompat.getColor(holder.textViewIsMultipleChoice.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if(getIsPublic() > 0){
                holder.textViewIsPublic.setText("Is public - Yes");
            }else{
                holder.textViewIsPublic.setText("Is public - No");
            }
            holder.textViewIsPublic.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewIsPublic.setTextColor(ContextCompat.getColor(holder.textViewIsPublic.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDifficulty.setText("Difficulty - "+String.valueOf(getDifficulty()));
            holder.textViewDifficulty.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDifficulty.setTextColor(ContextCompat.getColor(holder.textViewDifficulty.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewTimeNeeded.setText("Time needed - "+String.valueOf(getTimeNeeded())+" seconds");
            holder.textViewTimeNeeded.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTimeNeeded.setTextColor(ContextCompat.getColor(holder.textViewTimeNeeded.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewUsedCount.setText("Used count - "+String.valueOf(getUsedCount()));
            holder.textViewUsedCount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUsedCount.setTextColor(ContextCompat.getColor(holder.textViewUsedCount.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewSchoolUsedCount.setText("School used count - "+String.valueOf(getSchoolUsedCount()));
            holder.textViewSchoolUsedCount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSchoolUsedCount.setTextColor(ContextCompat.getColor(holder.textViewSchoolUsedCount.getContext(),
                    ColorProvider.ColorSecondaryText()));
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if(getShowSubjectName() > 0){
                    if (getSubjectTitle() != null && getSubjectTitle().toLowerCase().trim().contains(filter)) {
                        FlexibleUtils.highlightText(holder.textViewSubject, getSubjectTitle(),
                                adapter.getFilter(String.class),
                                context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                    }
                }else if(getShowChapterName() > 0){
                    if (getChapterTitle() != null && getChapterTitle().toLowerCase().trim().contains(filter)) {
                        FlexibleUtils.highlightText(holder.textViewChapter, getChapterTitle(),
                                adapter.getFilter(String.class),
                                context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                    }
                }else if(getQuestionHasText() > 0){
                    if (getQuestionText() != null && getQuestionText().toLowerCase().trim().contains(filter)) {
                        FlexibleUtils.highlightText(holder.textViewText, getQuestionText(),
                                adapter.getFilter(String.class),
                                context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                    }
                }
            }
        }

        holder.rootLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewQuestionBankQuestionActivity.class);
                launchNewIntent.putExtra("type", "view"); // int
                launchNewIntent.putExtra("question_bank_id", getQuestionBankId()); // string
                view.getContext().startActivity(launchNewIntent);
            }
        });

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if(getShowSubjectName() > 0){
            if (getSubjectTitle() != null) {
                name = getSubjectTitle();
                Log.v(TAG, "filter called! " + name.toLowerCase().trim().contains(constraint));
            }
            return (name != null && name.toLowerCase().trim().contains(constraint));
        }else if(getShowChapterName() > 0){
            if (getChapterTitle() != null) {
                name = getChapterTitle();
                Log.v(TAG, "filter called! " + name.toLowerCase().trim().contains(constraint));
            }
            return (name != null && name.toLowerCase().trim().contains(constraint));
        }else if(getQuestionHasText() > 0){
            if (getQuestionText() != null) {
                name = getQuestionText();
                Log.v(TAG, "filter called! " + name.toLowerCase().trim().contains(constraint));
            }
            return (name != null && name.toLowerCase().trim().contains(constraint));
        }else{
            return false;
        }
    }

    public void setSnackbar(final View coordinatorLayout, final String message, String type) {
        switch (type) {
            case "alert":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "info":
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

        private TextView textViewUserName, textViewIsMultipleChoice, textViewIsPublic, textViewDifficulty,
                textViewTimeNeeded, textViewUsedCount, textViewSchoolUsedCount, textViewSubject, textViewChapter;

        private CardView rootLayout;

        private TextView textViewText;
        private SquareLayout squareLayoutImage;
        private ImageView imageViewImage;
        public Context mContext;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.rootLayout = view.findViewById(R.id.root_layout);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewSubject = view.findViewById(R.id.text_view_subject);
            this.textViewChapter = view.findViewById(R.id.text_view_chapter);
            this.textViewIsMultipleChoice = view.findViewById(R.id.text_view_is_multiple_choice);
            this.textViewIsPublic = view.findViewById(R.id.text_view_is_public);
            this.textViewDifficulty = view.findViewById(R.id.text_view_difficulty);
            this.textViewTimeNeeded = view.findViewById(R.id.text_view_time_needed);
            this.textViewUsedCount = view.findViewById(R.id.text_view_used_count);
            this.textViewSchoolUsedCount = view.findViewById(R.id.text_view_school_used_count);

            this.squareLayoutImage = view.findViewById(R.id.square_layout_image);
            this.imageViewImage = view.findViewById(R.id.image_view_image);
            this.textViewText = view.findViewById(R.id.text_view_text);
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
}