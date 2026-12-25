package in.thinktek.aayaa.viewholder.social.chat;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.ImageView;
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
import in.thinktek.aayaa.ui.activity.chat.ChatActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ChatListSubItem extends ChatListAbstractModelItem<ChatListSubItem.ChildViewHolder>
        implements ISectionable<ChatListSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ChatListSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public ChatListSubItem(String id) {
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
        return R.layout.list_item_chat;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getTitle() != null && getTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.textViewUserName.setText(getTitle());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    ColorProvider.ColorPrimary(getChatCircleColor())));

            if (getChatIsActive() > 0) {
                holder.textViewLastMessage.setText(getLastMessage());
                holder.textViewLastMessage.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLastMessage.setTextColor(ContextCompat.getColor(holder.textViewLastMessage.getContext(),
                        ColorProvider.ColorPrimaryText()));
            } else {
                holder.textViewLastMessage.setText("Inactive right now");
                holder.textViewLastMessage.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLastMessage.setTextColor(ContextCompat.getColor(holder.textViewLastMessage.getContext(),
                        R.color.ColorWhite));
                holder.textViewLastMessage.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        R.drawable.bg_bubble_attendance_absent));

            }

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            if (getChatHasImage() > 0) {
                holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);

                String imageLink = getChatImageLink();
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
                        ColorProvider.ColorPrimary(getChatCircleColor())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);
                holder.circleImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getChatAbb());
                holder.textViewUserAbb.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUserAbb.setTextColor(ContextCompat.getColor(holder.textViewUserAbb.getContext(),
                        R.color.ColorWhite));

                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getChatCircleColor())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.textViewUserAbb.getContext(), CircleProvider.ColorDark(getChatCircleColor())));
            }

            holder.textViewUserOnlineMessageNumber.setVisibility(View.VISIBLE);
            holder.textViewUserOnlineMessageNumber.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserOnlineMessageNumber.setTextColor(ContextCompat.getColor(
                    holder.textViewUserOnlineMessageNumber.getContext(),
                    R.color.ColorWhite));

            if (getChatOnline() > 0) {
                holder.textViewUserOnlineMessageNumber.setBackground(ContextCompat.getDrawable(
                        holder.itemView.getContext(),
                        R.drawable.circle_user_available));
            } else {
                holder.textViewUserOnlineMessageNumber.setBackground(ContextCompat.getDrawable(
                        holder.itemView.getContext(),
                        R.drawable.circle_user_not_available));
            }

            if (getUnReadMessageCount() > 0) {
                holder.textViewUserOnlineMessageNumber.setText(String.valueOf(getUnReadMessageCount()));
                holder.textViewUserOnlineMessageNumber.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                        holder.textViewUserOnlineMessageNumber.getContext().getResources().getDimension(
                                R.dimen.list_item_sub_heading_text_size));
            } else {
                holder.textViewUserOnlineMessageNumber.setText(String.valueOf(""));
                holder.textViewUserOnlineMessageNumber.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                        holder.textViewUserOnlineMessageNumber.getContext().getResources().getDimension(
                                R.dimen.list_item_small_text_size));
            }

            if (getIsAdmin() > 0) {
                holder.imageViewIsAdmin.setVisibility(View.VISIBLE);
            } else {
                holder.imageViewIsAdmin.setVisibility(View.GONE);
            }

            if (getMuteByUser() > 0) {
                holder.imageViewIsMute.setVisibility(View.VISIBLE);
            } else {
                holder.imageViewIsMute.setVisibility(View.GONE);
            }

            holder.textViewLastSeen.setText(getChatLastSeen());
            holder.textViewLastSeen.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLastSeen.setTextColor(ContextCompat.getColor(holder.textViewLastSeen.getContext(),
                    ColorProvider.ColorPrimaryText()));
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), ChatActivity.class);
                launchNewIntent.putExtra("chat_id", getChatId());
                launchNewIntent.putExtra("chat_title", getTitle());
                launchNewIntent.putExtra("chat_sub_title", getLastMessage());
                launchNewIntent.putExtra("chat_abb", getChatAbb());
                launchNewIntent.putExtra("chat_has_image", getChatHasImage());
                launchNewIntent.putExtra("chat_image_link", getChatImageLink());
                launchNewIntent.putExtra("chat_user_sub_account_type", getChatCircleColor());
                launchNewIntent.putExtra("chat_description", getDescription());
                launchNewIntent.putExtra("user_last_seen", getChatLastSeen());
                launchNewIntent.putExtra("chat_is_active", getChatIsActive());
                launchNewIntent.putExtra("room", getChatRoom());
                launchNewIntent.putExtra("is_mute", getMuteByUser());
                launchNewIntent.putExtra("is_admin", getIsAdmin());
                launchNewIntent.putExtra("chat_type", getChatType());
                view.getContext().startActivity(launchNewIntent);
            }
        });
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        String userAccountType = "";

        if (getTitle() != null) {
            name = getTitle();
            Log.v(TAG, "filter called! " + getTitle().toLowerCase().trim().contains(constraint));
        }
        if (getChatCircleColor() != null) {
            userAccountType = getChatCircleColor();
            Log.v(TAG, "filter called! " + getChatCircleColor().toLowerCase().trim().contains(constraint));
        }
        return (getTitle() != null && name.toLowerCase().trim().contains(constraint)) ||
                (getChatCircleColor() != null && userAccountType.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout, linearLayoutLayoutImageMain;
        private RelativeLayout relativeLayoutInnerTextViewUserAbb, relativeLayoutImageViewUserPic;
        private TextView textViewUserAbb, textViewUserName, textViewLastMessage,
                textViewLastSeen;
        private CircleImageView circleImageViewUserPic;
        private View viewDivider;
        private ImageView imageViewIsAdmin, imageViewIsMute;
        private TextView textViewUserOnlineMessageNumber;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout_chat);

            this.linearLayoutLayoutImageMain = view.findViewById(R.id.linear_layout_main);
            this.relativeLayoutImageViewUserPic = view.findViewById(R.id.relative_layout_image_view_user);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewUserOnlineMessageNumber = view.findViewById(R.id.text_view_message_number);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewLastMessage = view.findViewById(R.id.text_view_last_message);

            this.textViewLastSeen = view.findViewById(R.id.text_view_last_seen);

            this.imageViewIsAdmin = view.findViewById(R.id.image_view_is_admin);
            this.imageViewIsMute = view.findViewById(R.id.image_view_is_mute);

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