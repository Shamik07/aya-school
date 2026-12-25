package in.thinktek.aayaa.viewholder.library.quiz;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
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
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.list.quiz.QuizChapterListActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizMainSubjectListSubItem extends QuizMainSubjectListAbstractModelItem<QuizMainSubjectListSubItem.ChildViewHolder>
        implements ISectionable<QuizMainSubjectListSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = QuizMainSubjectListSubItem.class.getSimpleName();

    private IHeader header;

    public QuizMainSubjectListSubItem(String id) {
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
        return R.layout.list_item_quiz_main_subjects;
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
            holder.rootLayout.setVisibility(getQuizMainSubjectListRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if(holder.rootLayout.getVisibility() == View.VISIBLE){
            holder.rootLayout.setBackgroundColor(
                    ContextCompat.getColor(holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);

            holder.textViewSubjectTitle.setText(getQuizMainSubjectTitle());
            holder.textViewSubjectTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSubjectTitle.setTextColor(ContextCompat.getColor(holder.textViewSubjectTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewRankOneDetails.setText(getQuizMainRankOneDetails());
            holder.textViewRankOneDetails.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewRankOneDetails.setTextColor(ContextCompat.getColor(holder.textViewRankOneDetails.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewRankUserDetails.setText("You are ranked "+getQuizMainRankUserDetails());
            holder.textViewRankUserDetails.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewRankUserDetails.setTextColor(ContextCompat.getColor(holder.textViewRankUserDetails.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if(getQuizMainSubjectHasImage() > 0) {
                holder.circleImageViewSubjectPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewSubjectPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewSubjectAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewSubjectAbb.setVisibility(View.GONE);
                holder.textViewSubjectAbb.setVisibility(View.GONE);

                String imageLink = getQuizMainSubjectImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSubjectPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSubjectPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewSubjectPic.getContext()).clear(
                            holder.circleImageViewSubjectPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewSubjectPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewSubjectPic.setBorderColor(ContextCompat.getColor(
                        holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewSubjectPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            }else{
                holder.circleImageViewSubjectPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewSubjectPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewSubjectAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewSubjectAbb.setVisibility(View.VISIBLE);
                holder.textViewSubjectAbb.setVisibility(View.VISIBLE);

                holder.textViewSubjectAbb.setText(getQuizMainSubjectAbb());
                holder.textViewSubjectAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewSubjectAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewSubjectAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewSubjectAbb.setBackground(ContextCompat.getDrawable(holder.textViewSubjectAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), QuizChapterListActivity.class);
                    launchNewIntent.putExtra("subject_id", getQuizMainSubjectId());
                    launchNewIntent.putExtra("activity_title", getQuizMainSubjectTitle());
                    view.getContext().startActivity(launchNewIntent);
                }
            });

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getQuizMainSubjectTitle() != null && getQuizMainSubjectTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSubjectTitle, getQuizMainSubjectTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getQuizMainSubjectTitle() != null) {
            name = getQuizMainSubjectTitle();
            Log.v(TAG, "filter called! " + getQuizMainSubjectTitle().toLowerCase().trim().contains(constraint));
        }
        return (getQuizMainSubjectTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutOuterTextViewSubjectAbb,
                relativeLayoutInnerTextViewSubjectAbb,relativeLayoutImageViewSubjectPic;
        private TextView textViewSubjectAbb, textViewSubjectTitle, textViewRankOneDetails, textViewRankUserDetails;
        private CircleImageView circleImageViewSubjectPic;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout_quiz_main_subject);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewSubjectPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_subject_pic);
            this.circleImageViewSubjectPic = (CircleImageView) view.findViewById(R.id.circle_image_view_subject_pic);
            
            this.relativeLayoutOuterTextViewSubjectAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_subject_abb);
            this.relativeLayoutInnerTextViewSubjectAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_subject_abb);
            this.textViewSubjectAbb = (TextView) view.findViewById(R.id.text_view_subject_abb);

            this.textViewSubjectTitle = (TextView) view.findViewById(R.id.text_view_subject_title);
            this.textViewRankOneDetails = (TextView) view.findViewById(R.id.text_view_rank_one_details);
            this.textViewRankUserDetails = (TextView) view.findViewById(R.id.text_view_rank_user_details);
            this.viewDivider = (View) view.findViewById(R.id.view_divider);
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
        return "VacanciesMessagesSubItem[" + super.toString() + "]";
    }

}