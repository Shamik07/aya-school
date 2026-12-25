package in.thinktek.aayaa.viewholder.library.quiz.leaderboard;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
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
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.list.quiz.QuizLeaderBoardActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizMainLeaderBoardSubItem extends QuizMainLeaderBoardAbstractModelItem<QuizMainLeaderBoardSubItem.ChildViewHolder>
        implements ISectionable<QuizMainLeaderBoardSubItem.ChildViewHolder, IHeader>,  IFilterable<String> {

    public static final String TAG = QuizMainLeaderBoardSubItem.class.getSimpleName();

    private IHeader header;

    public QuizMainLeaderBoardSubItem(String id) {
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
        return R.layout.list_item_quiz_main_leader_board;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        // this will be highlighted
        try {
            holder.rootLayout.setVisibility(getQuizMainLeaderBoardRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if(holder.rootLayout.getVisibility() == View.VISIBLE){
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.textViewYourPoints.setText("Your points - "+getQuizMainLeaderBoardPoints());
            holder.textViewYourPoints.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewYourPoints.setTextColor(ContextCompat.getColor(holder.textViewYourPoints.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewRankOneDetails.setText(String.valueOf(getQuizMainRankOneDetails()));
            holder.textViewRankOneDetails.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewRankOneDetails.setTextColor(ContextCompat.getColor(
                    holder.textViewRankOneDetails.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewClassRank.setText("Your class Rank - "+getQuizMainLeaderBoardClassRank());
            holder.textViewClassRank.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewClassRank.setTextColor(ContextCompat.getColor(holder.textViewClassRank.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewAppRank.setText("Your app Rank - "+getQuizMainLeaderBoardAppRank());
            holder.textViewAppRank.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewAppRank.setTextColor(ContextCompat.getColor(holder.textViewAppRank.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.VISIBLE);
            holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
            holder.textViewUserAbb.setVisibility(View.VISIBLE);

            if(getQuizMainLeaderBoardHasImage() > 0) {

                holder.circleImageViewLeaderBoardPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewLeaderBoardPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getQuizMainLeaderBoardImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewLeaderBoardPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewLeaderBoardPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewLeaderBoardPic.getContext()).clear(
                            holder.circleImageViewLeaderBoardPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewLeaderBoardPic.setImageResource(
                            R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewLeaderBoardPic.setBorderColor(ContextCompat.getColor(
                        holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.circleImageViewLeaderBoardPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            }else{
                holder.circleImageViewLeaderBoardPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewLeaderBoardPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getQuizMainLeaderBoardAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), QuizLeaderBoardActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("subject_id", 0);
                    launchNewIntent.putExtra("is_subject", 0);
                    launchNewIntent.putExtra("activity_title", "Overall Leader Board");
                    view.getContext().startActivity(launchNewIntent);
                }
            });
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
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewLeaderBoardPic,
                relativeLayoutOuterTextViewUserAbb, relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewLeaderBoardPic;
        private TextView textViewUserAbb, textViewYourPoints, textViewRankOneDetails,
                textViewClassRank, textViewAppRank;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout_quiz_main_leader_board);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewLeaderBoardPic = view.findViewById(R.id.relative_layout_image_view_leader_board_pic);
            this.circleImageViewLeaderBoardPic = view.findViewById(R.id.circle_image_view_leader_board_pic);

            this.relativeLayoutOuterTextViewUserAbb = view.findViewById(R.id.relative_layout_outer_text_view_leader_board_abb);
            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_leader_board_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_leader_board_abb);

            this.textViewYourPoints = view.findViewById(R.id.text_view_your_points);
            this.textViewRankOneDetails = view.findViewById(R.id.text_view_rank_one_details);
            this.textViewClassRank = view.findViewById(R.id.text_view_class_rank);
            this.textViewAppRank = view.findViewById(R.id.text_view_app_rank);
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
        return "QuizMainLeaderBoardSubItem[" + super.toString() + "]";
    }

}