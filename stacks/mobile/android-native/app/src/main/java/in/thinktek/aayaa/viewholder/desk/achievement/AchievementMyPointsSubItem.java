package in.thinktek.aayaa.viewholder.desk.achievement;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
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
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;

/**
 * Created by shamik on 20-07-2016.
 */

public class AchievementMyPointsSubItem extends AchievementMyPointsAbstractModelItem<AchievementMyPointsSubItem.ChildViewHolder>
        implements ISectionable<AchievementMyPointsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = AchievementMyPointsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public AchievementMyPointsSubItem(String id) {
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
        return R.layout.list_item_student_achievement_points;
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
            holder.rootLayout.setVisibility(getStudentAchievementPointsRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if(holder.rootLayout.getVisibility() == View.VISIBLE){
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);

            if(getType().equalsIgnoreCase("student")){
                holder.textViewAchievementRank.setVisibility(View.VISIBLE);
                holder.textViewAchievementRank.setText("Rank - "+getAchievementRankingRank());
                holder.textViewAchievementRank.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewAchievementRank.setTextColor(ContextCompat.getColor(
                        holder.textViewAchievementRank.getContext(), ColorProvider.ColorPrimaryText()));
            }else{
                holder.textViewAchievementRank.setVisibility(View.GONE);
            }

            holder.textViewAchievementPoints.setText("Points - "+getAchievementRankingPoints());
            holder.textViewAchievementPoints.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAchievementPoints.setTextColor(ContextCompat.getColor(holder.textViewAchievementPoints.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            holder.relativeLayoutOuterTextViewAchievementRankingAbb.setVisibility(View.VISIBLE);
            holder.relativeLayoutInnerTextViewAchievementRankingAbb.setVisibility(View.VISIBLE);
            holder.textViewAchievementRankingAbb.setVisibility(View.VISIBLE);

            if(getAchievementRankingHasImage() > 0) {
                holder.circleImageViewAchievementRankingPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewAchievementRankingPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewAchievementRankingAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewAchievementRankingAbb.setVisibility(View.GONE);
                holder.textViewAchievementRankingAbb.setVisibility(View.GONE);

                String imageLink = getAchievementRankingImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewAchievementRankingPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewAchievementRankingPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewAchievementRankingPic.getContext()).clear(
                            holder.circleImageViewAchievementRankingPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewAchievementRankingPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewAchievementRankingPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewAchievementRankingPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            }else{
                holder.circleImageViewAchievementRankingPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewAchievementRankingPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewAchievementRankingAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewAchievementRankingAbb.setVisibility(View.VISIBLE);
                holder.textViewAchievementRankingAbb.setVisibility(View.VISIBLE);

                holder.textViewAchievementRankingAbb.setText(getAchievementRankingAbb());
                holder.textViewAchievementRankingAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewAchievementRankingAbb.setBackground(
                        ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewAchievementRankingAbb.getContext(),
                                CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewAchievementRankingAbb.setBackground(ContextCompat.getDrawable(holder.textViewAchievementRankingAbb.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        return false;
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewAchievementRankingPic,
                relativeLayoutOuterTextViewAchievementRankingAbb, relativeLayoutInnerTextViewAchievementRankingAbb;
        private CircleImageView circleImageViewAchievementRankingPic;
        private TextView textViewAchievementRankingAbb, textViewAchievementPoints, textViewAchievementRank;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout_student_achievement_points);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewAchievementRankingPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_achievement_ranking_pic);
            this.circleImageViewAchievementRankingPic = (CircleImageView) view.findViewById(R.id.circle_image_view_achievement_ranking_pic);

            this.relativeLayoutOuterTextViewAchievementRankingAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_achievement_ranking_abb);
            this.relativeLayoutInnerTextViewAchievementRankingAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_achievement_ranking_abb);
            this.textViewAchievementRankingAbb = (TextView) view.findViewById(R.id.text_view_achievement_ranking_abb);

            this.textViewAchievementPoints = (TextView) view.findViewById(R.id.text_view_achievement_points);
            this.textViewAchievementRank = (TextView) view.findViewById(R.id.text_view_achievement_rank);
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
        return "AchievementMyPointsSubItem[" + super.toString() + "]";
    }

}