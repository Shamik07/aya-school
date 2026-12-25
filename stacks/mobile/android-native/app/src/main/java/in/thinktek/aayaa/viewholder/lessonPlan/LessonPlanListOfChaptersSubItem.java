package in.thinktek.aayaa.viewholder.lessonPlan;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import java.util.List;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.ReviewActivity;
import in.thinktek.aayaa.ui.activity.list.examSection.QuestionBankListActivity;
import in.thinktek.aayaa.ui.activity.list.lessonPlanReview.LessonPlanListActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class LessonPlanListOfChaptersSubItem extends LessonPlanListOfChaptersAbstractModelItem<LessonPlanListOfChaptersSubItem.ChildViewHolder>
        implements ISectionable<LessonPlanListOfChaptersSubItem.ChildViewHolder, IHeader>, IFilterable<String>{

    public static final String TAG = LessonPlanListOfChaptersSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public LessonPlanListOfChaptersSubItem(String id) {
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
        return R.layout.list_item_lesson_plan_list_of_chapters;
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
                holder.rootLayout.setVisibility(getRootLayout());
            } catch (Exception e) {
                Log.d(TAG, "Unable to set UI");
            }

            if (holder.rootLayout.getVisibility() == View.VISIBLE) {
                holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                        ColorProvider.ColorCardBackground()));

                holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                        ColorProvider.ColorBackground()));

                holder.textViewChapterTitle.setText(getChapterTitle());
                holder.textViewChapterTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewChapterTitle.setTextColor(ContextCompat.getColor(
                        holder.textViewChapterTitle.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewChapterDescription.setText(getChapterDescription());
                holder.textViewChapterDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewChapterDescription.setTextColor(ContextCompat.getColor(
                        holder.textViewChapterDescription.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.relativeLayoutOuterTextViewChapterNumber.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewChapterNumber.setVisibility(View.VISIBLE);
                holder.textViewChapterNumber.setVisibility(View.VISIBLE);

                holder.textViewChapterNumber.setText(getChapterNumber());
                holder.textViewChapterNumber.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewChapterNumber.setBackground(
                        ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewChapterNumber.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewChapterNumber.setBackground(ContextCompat.getDrawable(holder.textViewChapterNumber.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(getIsReview() == 1){
                            Intent launchNewIntent = new Intent(view.getContext(), ReviewActivity.class);
                            if(isSendToMy()){
                                launchNewIntent.putExtra("select_id", getChapterId());
                                launchNewIntent.putExtra("type", "subject");
                                launchNewIntent.putExtra("show_favorites", 1);
                                launchNewIntent.putExtra("activity_title", "Favorite subject reviews - "+getActivityTitle());
                            }else{
                                if(getIsEntireSubject() > 0){
                                    launchNewIntent.putExtra("select_id", getChapterId());
                                    launchNewIntent.putExtra("type", "subject");
                                    launchNewIntent.putExtra("show_favorites", 0);
                                    launchNewIntent.putExtra("activity_title", "Subject reviews - "+getActivityTitle());
                                }else{
                                    launchNewIntent.putExtra("select_id", getChapterId());
                                    launchNewIntent.putExtra("type", "chapter");
                                    launchNewIntent.putExtra("show_favorites", 0);
                                    launchNewIntent.putExtra("activity_title", "Chapter reviews - "+getChapterNumber()+" - "+getChapterTitle());
                                }
                            }
                            view.getContext().startActivity(launchNewIntent);
                        }else{
                            Intent launchNewIntent;
                            if(getIsReview() == 2){
                                launchNewIntent = new Intent(view.getContext(), QuestionBankListActivity.class);
                            }else{
                                launchNewIntent = new Intent(view.getContext(), LessonPlanListActivity.class);
                            }

                            if(isSendToMy()){
                                launchNewIntent.putExtra("select_id", getChapterId());
                                launchNewIntent.putExtra("type", "my_subject");
                                launchNewIntent.putExtra("send_to_my", true);
                                launchNewIntent.putExtra("activity_title", getActivityTitle());
                            }else{
                                launchNewIntent.putExtra("select_id", getChapterId());
                                launchNewIntent.putExtra("type", "chapter");
                                launchNewIntent.putExtra("send_to_my", false);
                                launchNewIntent.putExtra("activity_title", getChapterNumber()+" - "+getChapterTitle());
                            }
                            view.getContext().startActivity(launchNewIntent);
                        }
                    }
                });
            }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getChapterTitle() != null && getChapterTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewChapterTitle, getChapterTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getChapterTitle() != null) {
            name = getChapterTitle();
            Log.v(TAG, "filter called! " + getChapterTitle().toLowerCase().trim().contains(constraint));
        }
        return (getChapterTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewChapterNumber, textViewChapterTitle,textViewChapterDescription;
        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain,
                relativeLayoutOuterTextViewChapterNumber,
                relativeLayoutInnerTextViewChapterNumber;
        public Context mContext;
        private View viewDivider;


        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.rootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutOuterTextViewChapterNumber = view.findViewById(R.id.relative_layout_outer_text_view_chapter_number);
            this.relativeLayoutInnerTextViewChapterNumber = view.findViewById(R.id.relative_layout_inner_text_view_chapter_number);
            this.textViewChapterNumber = view.findViewById(R.id.text_view_chapter_number);

            this.textViewChapterTitle = view.findViewById(R.id.text_view_chapter_title);
            this.textViewChapterDescription = view.findViewById(R.id.text_view_chapter_description);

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
        return "QuizListOfChaptersSubItem[" + super.toString() + "]";
    }

}