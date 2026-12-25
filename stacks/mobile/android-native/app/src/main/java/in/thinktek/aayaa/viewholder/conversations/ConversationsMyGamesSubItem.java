package in.thinktek.aayaa.viewholder.conversations;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.app.Activity;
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
import in.thinktek.aayaa.ui.activity.viewpager.ConversationGameActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ConversationsMyGamesSubItem extends ConversationsMyGamesAbstractModelItem<ConversationsMyGamesSubItem.ChildViewHolder>
        implements ISectionable<ConversationsMyGamesSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ConversationsMyGamesSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public ConversationsMyGamesSubItem(String id) {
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
        return R.layout.list_item_conversation_my_games;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        {
            try {
                holder.rootLayout.setVisibility(getRootLayout());
            }catch (Exception e){
                Log.d(TAG, "Unable to set UI");
            }

            if(holder.rootLayout.getVisibility() == View.VISIBLE) {
                holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                        holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

                if(getIsCreator() > 0){
                    holder.textViewTitle.setText(getTitle()+"\n- Created by you");
                }else{
                    holder.textViewTitle.setText(getTitle());
                }

                holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

                if(getIsCreator() > 0){
                    holder.textViewUserName.setText("Created by you");
                }else{
                    holder.textViewUserName.setText("Created by - "+getUserName());
                }
                holder.textViewUserName.setVisibility(View.VISIBLE);
                holder.textViewUserName.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                        ColorProvider.ColorUserPrimaryText(getUserSubAccountType())));

                holder.textViewPointsTag.setVisibility(View.VISIBLE);
                holder.textViewPointsTag.setText("Your points - ");
                holder.textViewPointsTag.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewPointsTag.setTextColor(ContextCompat.getColor(holder.textViewPoints.getContext(), ColorProvider.ColorPrimaryText()));

                holder.textViewPoints.setVisibility(View.VISIBLE);
                holder.textViewPoints.setText(String.valueOf(getPoints()));
                holder.textViewPoints.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewPoints.setTextColor(ContextCompat.getColor(holder.textViewPoints.getContext(), R.color.ColorWhite));
                holder.textViewPoints.setBackground(ContextCompat.getDrawable(holder.textViewPoints.getContext(),
                        CircleProvider.BubbleChat(USER_SUB_ACCOUNT_TYPE)));

                if(getIsLeader() > 0){
                    holder.textViewLeaderPoints.setVisibility(View.GONE);

                    holder.textViewLeaderUserName.setText("You are leading in this game");
                    holder.textViewLeaderUserName.setVisibility(View.VISIBLE);
                    holder.textViewLeaderUserName.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewLeaderUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                            ColorProvider.ColorUserPrimaryText(getUserSubAccountType())));
                }else{
                    holder.textViewLeaderUserName.setVisibility(View.VISIBLE);
                    holder.textViewLeaderUserName.setText("Leader - "+getLeaderUserName());
                    holder.textViewLeaderUserName.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLeaderUserName.setTextColor(ContextCompat.getColor(holder.textViewLeaderUserName.getContext(), R.color.ColorWhite));
                    holder.textViewLeaderUserName.setBackground(ContextCompat.getDrawable(holder.textViewLeaderUserName.getContext(),
                            R.drawable.bg_bubble_evaluation_exceptional));

                    holder.textViewLeaderPoints.setVisibility(View.VISIBLE);
                    holder.textViewLeaderPoints.setText(String.valueOf(getLeaderPoints()));
                    holder.textViewLeaderPoints.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLeaderPoints.setTextColor(ContextCompat.getColor(holder.textViewLeaderPoints.getContext(), R.color.ColorWhite));
                    holder.textViewLeaderPoints.setBackground(ContextCompat.getDrawable(holder.textViewLeaderPoints.getContext(),
                            R.drawable.bg_bubble_evaluation_exceptional));
                }

                holder.textViewDateCreated.setText(getDateCreated());
                holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDateCreated.setTextColor(ContextCompat.getColor(holder.textViewDateCreated.getContext(), ColorProvider.ColorSecondaryText()));

                if(getUserHasProfilePic() > 0) {
                    holder.circleImageViewUserPic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                    holder.textViewUserAbb.setVisibility(View.GONE);

                    String imageLink = getUserProfilePic();
                    Log.d("JSON", "imageLink Post " + imageLink);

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
                            ColorProvider.ColorPrimary(getUserSubAccountType())));
                    holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                }else{
                    holder.circleImageViewUserPic.setVisibility(View.GONE);

                    holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                    holder.textViewUserAbb.setVisibility(View.VISIBLE);

                    holder.textViewUserAbb.setText(getUserAbb());
                    holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                    holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUserAbb.getContext(),
                            CircleProvider.ColorDark(getUserSubAccountType())));
                    holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                            CircleProvider.ColorDark(getUserSubAccountType())));
                }
            }

            String filter = adapter.getFilter(String.class);
            if (adapter.hasFilter()) {
                Context context = holder.itemView.getContext();
                if (filter != null) {
                    if (getTitle() != null && getTitle().toLowerCase().trim().contains(filter)) {
                        FlexibleUtils.highlightText(holder.textViewTitle, getTitle(), adapter.getFilter(String.class),
                                context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                    }
                }
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), ConversationGameActivity.class);
                launchNewIntent.putExtra("conversation_game_id", getConversationGameId());
                launchNewIntent.putExtra("activity_title", getTitle());
                launchNewIntent.putExtra("is_creator", getIsCreator());
                launchNewIntent.putExtra("is_closed", getIsClosed());
                view.getContext().startActivity(launchNewIntent);
                ((Activity)view.getContext()).finish();
            }
        });

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getTitle() != null) {
            name = getTitle();
            Log.v(TAG, "filter called! " + getTitle().toLowerCase().trim().contains(constraint));
        }
        return (getTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb,textViewTitle,textViewUserName,textViewLeaderUserName,textViewDateCreated,
                textViewLeaderPoints, textViewPoints,textViewPointsTag;

        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);

            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);
            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewTitle = view.findViewById(R.id.text_view_title);
            this.textViewUserName = view.findViewById(R.id.text_view_user_name);

            this.textViewPointsTag = view.findViewById(R.id.text_view_your_points_tag);
            this.textViewPoints = view.findViewById(R.id.text_view_points);

            this.textViewLeaderUserName = view.findViewById(R.id.text_view_leader_user_name);
            this.textViewLeaderPoints = view.findViewById(R.id.text_view_leader_points);

            this.textViewDateCreated = view.findViewById(R.id.text_view_user_date_created);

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
        return "ManageSchoolsGuestSchoolEnquirySubItem[" + super.toString() + "]";
    }

}