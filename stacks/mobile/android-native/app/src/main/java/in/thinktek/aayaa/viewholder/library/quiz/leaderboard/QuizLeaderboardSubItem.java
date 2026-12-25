package in.thinktek.aayaa.viewholder.library.quiz.leaderboard;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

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
import in.thinktek.aayaa.ui.activity.UserProfileViewActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizLeaderboardSubItem extends QuizLeaderboardAbstractModelItem<QuizLeaderboardSubItem.ChildViewHolder>
        implements ISectionable<QuizLeaderboardSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = QuizLeaderboardSubItem.class.getSimpleName();

    private IHeader header;

    public QuizLeaderboardSubItem(String id) {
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
        return R.layout.list_item_quiz_user_leader_board;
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

            if (getIsCurrentStudent() > 0) {
                holder.textViewUserName.setText("You");
                holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            } else {
                holder.textViewUserName.setText(getStudentName());
                holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getStudentUserSubAccountType())));
            }
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);


            holder.textViewPoints.setText("Points - " + String.valueOf(getPoints()));
            holder.textViewPoints.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewPoints.setTextColor(ContextCompat.getColor(holder.textViewPoints.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getIsCurrentStudent() > 0) {
                holder.textViewSchoolDivisionTag.setVisibility(View.GONE);
            } else {
                holder.textViewSchoolDivisionTag.setVisibility(View.VISIBLE);
            }
            holder.textViewSchoolDivisionTag.setText(getStudentDivisionSchoolTag());
            holder.textViewSchoolDivisionTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSchoolDivisionTag.setTextColor(ContextCompat.getColor(
                    holder.textViewSchoolDivisionTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            if (getIsCurrentStudent() > 0) {
                holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);
                holder.textViewRank.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setText("You");
                holder.textViewUserAbb.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUserAbb.setTextColor(ContextCompat.getColor(holder.textViewUserAbb.getContext(),
                        R.color.ColorWhite));

                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.textViewUserAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewRank.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            } else {
                if (getStudentHasImage() > 0) {
                    holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);

                    String imageLink = getStudentImageLink();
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
                    holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(getStudentUserSubAccountType())));
                    holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);

                } else {
                    holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);
                    holder.textViewRank.setVisibility(View.GONE);

                    holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                    holder.textViewUserAbb.setText(getStudentAbb());
                    holder.textViewUserAbb.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewUserAbb.setTextColor(ContextCompat.getColor(holder.textViewUserAbb.getContext(),
                            R.color.ColorWhite));

                    holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                            holder.relativeLayoutInnerTextViewUserAbb.getContext(),
                            CircleProvider.ColorDark(getStudentUserSubAccountType())));
                    holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(
                            holder.textViewUserAbb.getContext(),
                            CircleProvider.ColorDark(getStudentUserSubAccountType())));
                }

                holder.textViewRank.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        CircleProvider.ColorPrimary(getStudentUserSubAccountType())));
            }

            holder.textViewRank.setVisibility(View.VISIBLE);
            holder.textViewRank.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewRank.setTextColor(ContextCompat.getColor(holder.textViewRank.getContext(),
                    R.color.ColorWhite));
            holder.textViewRank.setText(getRank());

        }

        if (getIsCurrentStudent() > 0) {
            /*Do nothing*/
        } else {
            if (getIsCurrentSchool() > 0) {
                if (USER_PRIME_ID == getStudentUserPrimeId()) {
                    /*Do nothing*/
                } else if (USER_ACCOUNT_ID == getStudentId()) {
                    /*Do nothing*/
                } else {
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                            launchNewIntent.putExtra("type", "view");
                            launchNewIntent.putExtra("user_is_prime", 1);
                            launchNewIntent.putExtra("user_id", "1");
                            launchNewIntent.putExtra("user_name", getStudentName());
                            launchNewIntent.putExtra("user_abb", getStudentAbb());
                            launchNewIntent.putExtra("user_has_image", getStudentHasImage());
                            launchNewIntent.putExtra("user_image_link", getStudentImageLink());
                            launchNewIntent.putExtra("user_sub_account_type", getStudentUserSubAccountType());
                            launchNewIntent.putExtra("user_is_online", 0);
                            launchNewIntent.putExtra("user_prime_id", getStudentUserPrimeId());
                            launchNewIntent.putExtra("user_account_id", getStudentId());
                            view.getContext().startActivity(launchNewIntent);
                        }
                    });
                }
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getStudentName() != null && getStudentName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getStudentName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getStudentName() != null) {
            name = getStudentName();
            Log.v(TAG, "filter called! " + getStudentName().toLowerCase().trim().contains(constraint));
        }
        return (getStudentName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout, linearLayoutLayoutImageMain;
        private RelativeLayout relativeLayoutInnerTextViewUserAbb, relativeLayoutImageViewUserPic;
        private TextView textViewUserAbb, textViewUserName, textViewSchoolDivisionTag,
                textViewPoints;
        private CircleImageView circleImageViewUserPic;
        private View viewDivider;
        private TextView textViewRank;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout_chat);

            this.linearLayoutLayoutImageMain = view.findViewById(R.id.linear_layout_main);
            this.relativeLayoutImageViewUserPic = view.findViewById(R.id.relative_layout_image_view_user);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewRank = view.findViewById(R.id.text_view_rank);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewPoints = view.findViewById(R.id.text_view_points);
            this.textViewSchoolDivisionTag = view.findViewById(R.id.text_view_school_division);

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
        return "FeedbackReceiveDoubtsListSubItem[" + super.toString() + "]";
    }

}