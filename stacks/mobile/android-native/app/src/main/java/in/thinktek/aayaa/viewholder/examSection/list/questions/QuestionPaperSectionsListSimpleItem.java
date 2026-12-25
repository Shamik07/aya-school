package in.thinktek.aayaa.viewholder.examSection.list.questions;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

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
import in.thinktek.aayaa.ui.activity.createEditView.examSection.questionBank.CreateEditViewQuestionPaperSectionActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuestionPaperSectionsListSimpleItem extends QuestionPaperSectionsListAbstractModelItem<QuestionPaperSectionsListSimpleItem.ParentViewHolder>
        implements IFlexible<QuestionPaperSectionsListSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = QuestionPaperSectionsListSimpleItem.class.getSimpleName();
    private Snackbar snackbar;

    public QuestionPaperSectionsListSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public String toString() {
        return "QuestionPaperSectionsListSimpleItem[" + super.toString() + "]";
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_question_paper_section_list;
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

            holder.textViewSectionNumber.setText("Section number - "+String.valueOf(getSectionNumber()));
            holder.textViewSectionNumber.setTextColor(ContextCompat.getColor(holder.textViewSectionNumber.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            holder.textViewSectionNumber.setTypeface(AppConstants.mTypefaceHeading);

            if (!getErrorMessage().equalsIgnoreCase("na")) {
                holder.textViewError.setVisibility(View.VISIBLE);
                holder.textViewError.setText("Error - " + getErrorMessage());
                holder.textViewError.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewError.setTextColor(ContextCompat.getColor(holder.textViewSectionNumber.getContext(),
                        R.color.ColorRed));
            } else {
                holder.textViewError.setVisibility(View.GONE);
            }

            if(getHasMultipleChoice() > 0){
                holder.textViewIsMultipleChoice.setText("Has multiple choice - Yes");
            }else{
                holder.textViewIsMultipleChoice.setText("Has multiple choice - No");
            }
            holder.textViewIsMultipleChoice.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewIsMultipleChoice.setTextColor(ContextCompat.getColor(holder.textViewIsMultipleChoice.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewMarks.setText("Marks - "+String.valueOf(getMarks()));
            holder.textViewMarks.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewMarks.setTextColor(ContextCompat.getColor(holder.textViewMarks.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewMinDifficulty.setText("Minimum difficulty - "+String.valueOf(getMinDifficulty()));
            holder.textViewMinDifficulty.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewMinDifficulty.setTextColor(ContextCompat.getColor(holder.textViewMinDifficulty.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewMaxDifficulty.setText("Maximum difficulty - "+String.valueOf(getMaxDifficulty()));
            holder.textViewMaxDifficulty.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewMaxDifficulty.setTextColor(ContextCompat.getColor(holder.textViewMaxDifficulty.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if(getTimeNeeded() > 1){
                holder.textViewTimeNeeded.setText("Time needed - "+String.valueOf(getTimeNeeded())+" minutes");
            }else{
                holder.textViewTimeNeeded.setText("Time needed - "+String.valueOf(getTimeNeeded())+" minute");
            }
            holder.textViewTimeNeeded.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTimeNeeded.setTextColor(ContextCompat.getColor(holder.textViewTimeNeeded.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfQuestions.setText("Number of questions - "+String.valueOf(getNumberOfQuestions()));
            holder.textViewNumberOfQuestions.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfQuestions.setTextColor(ContextCompat.getColor(holder.textViewNumberOfQuestions.getContext(),
                    ColorProvider.ColorSecondaryText()));
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (String.valueOf(getSectionNumber()).toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSectionNumber, String.valueOf(getSectionNumber()),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        holder.rootLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewQuestionPaperSectionActivity.class);
                launchNewIntent.putExtra("type", "view"); // int
                launchNewIntent.putExtra("question_paper_section_id", getQuestionPaperSectionId()); // string
                launchNewIntent.putExtra("min_difficulty", getMinDifficulty());
                launchNewIntent.putExtra("max_difficulty", getMaxDifficulty());
                launchNewIntent.putExtra("number_of_questions", getNumberOfQuestions());
                launchNewIntent.putExtra("has_multiple_choice", getHasMultipleChoice());
                launchNewIntent.putExtra("marks", getMarks());
                launchNewIntent.putExtra("time_needed", getTimeNeeded());
                launchNewIntent.putExtra("section_number", getSectionNumber());
                launchNewIntent.putExtra("question_paper_is_set", getQuestionPaperIsSet());
                launchNewIntent.putExtra("is_creator", 1);
                view.getContext().startActivity(launchNewIntent);
            }
        });

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        name = String.valueOf(getSectionNumber());
        Log.v(TAG, "filter called! " + name.toLowerCase().trim().contains(constraint));

        return (name != null && name.toLowerCase().trim().contains(constraint));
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

        private TextView textViewSectionNumber, textViewIsMultipleChoice, textViewMarks, textViewMinDifficulty,
                textViewTimeNeeded, textViewMaxDifficulty, textViewNumberOfQuestions, textViewError;

        private CardView rootLayout;
        public Context mContext;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.rootLayout = view.findViewById(R.id.root_layout);

            this.textViewSectionNumber = view.findViewById(R.id.text_view_section_number);

            this.textViewIsMultipleChoice = view.findViewById(R.id.text_view_is_multiple_choice);
            this.textViewMarks = view.findViewById(R.id.text_view_marks);
            this.textViewMinDifficulty = view.findViewById(R.id.text_view_min_difficulty);
            this.textViewMaxDifficulty = view.findViewById(R.id.text_view_max_difficulty);
            this.textViewTimeNeeded = view.findViewById(R.id.text_view_time_needed);
            this.textViewNumberOfQuestions = view.findViewById(R.id.text_view_number_of_questions);

            this.textViewError = view.findViewById(R.id.text_view_error);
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