package in.thinktek.aayaa.viewholder.library.quiz.leaderboard;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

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
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.list.quiz.QuizLeaderBoardActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizListOfChaptersLeaderboardSubItem extends QuizListOfChaptersLeaderboardAbstractModelItem<QuizListOfChaptersLeaderboardSubItem.ChildViewHolder>
        implements ISectionable<QuizListOfChaptersLeaderboardSubItem.ChildViewHolder, IHeader>,  IFilterable<String> {

    public static final String TAG = QuizListOfChaptersLeaderboardSubItem.class.getSimpleName();

    private IHeader header;

    public QuizListOfChaptersLeaderboardSubItem(String id) {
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
        return R.layout.list_item_chapter_leader_board;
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

        if(holder.rootLayout.getVisibility() == View.VISIBLE){
            holder.rootLayout.setBackgroundColor(
                    ContextCompat.getColor(holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);

            holder.textViewSubjectTitle.setText(getLeaderboardTitle());
            holder.textViewSubjectTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSubjectTitle.setTextColor(ContextCompat.getColor(holder.textViewSubjectTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewRankOneDetails.setText("Rank one - "+getRankOneDetails());
            holder.textViewRankOneDetails.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewRankOneDetails.setTextColor(ContextCompat.getColor(holder.textViewRankOneDetails.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewRankUserDetails.setText(getRankUserDetails());
            holder.textViewRankUserDetails.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewRankUserDetails.setTextColor(ContextCompat.getColor(holder.textViewRankUserDetails.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.circleImageViewSubjectPic.setVisibility(View.VISIBLE);
            holder.relativeLayoutImageViewSubjectPic.setVisibility(View.VISIBLE);

            String imageLink = getLeaderBoardImageLink();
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

            holder.circleImageViewSubjectPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            holder.circleImageViewSubjectPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), QuizLeaderBoardActivity.class);
                    launchNewIntent.putExtra("subject_id", getSubjectId());
                    launchNewIntent.putExtra("is_subject", 1);
                    launchNewIntent.putExtra("activity_title", "Chapter "+getLeaderboardTitle());
                    view.getContext().startActivity(launchNewIntent);
                }
            });

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getLeaderboardTitle() != null) {
            name = getLeaderboardTitle();
            Log.v(TAG, "filter called! " + getLeaderboardTitle().toLowerCase().trim().contains(constraint));
        }
        return (getLeaderboardTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain,
        relativeLayoutImageViewSubjectPic;
        private TextView textViewSubjectTitle, textViewRankOneDetails, textViewRankUserDetails;
        private CircleImageView circleImageViewSubjectPic;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewSubjectPic = view.findViewById(R.id.relative_layout_image_view_subject_pic);
            this.circleImageViewSubjectPic = view.findViewById(R.id.circle_image_view_subject_pic);

            this.textViewSubjectTitle = view.findViewById(R.id.text_view_subject_title);
            this.textViewRankOneDetails = view.findViewById(R.id.text_view_rank_one_details);
            this.textViewRankUserDetails = view.findViewById(R.id.text_view_rank_user_details);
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
        return "VacanciesMessagesSubItem[" + super.toString() + "]";
    }

}