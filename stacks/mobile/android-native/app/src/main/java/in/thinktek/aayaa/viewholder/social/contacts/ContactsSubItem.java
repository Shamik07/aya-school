package in.thinktek.aayaa.viewholder.social.contacts;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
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

public class ContactsSubItem extends ContactsAbstractModelItem<ContactsSubItem.ChildViewHolder>
        implements ISectionable<ContactsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ContactsSubItem.class.getSimpleName();

    private IHeader header;

    public ContactsSubItem(String id) {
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
        return R.layout.list_item_contact;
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
            if (filter != null) {
                if (getUserName() != null && getUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getUserName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.linearLayoutContactRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutContactRootLayout.getVisibility() == View.VISIBLE) {
            holder.linearLayoutContactRootLayout.setBackgroundColor(
                    ContextCompat.getColor(holder.linearLayoutContactRootLayout.getContext(),
                            ColorProvider.ColorCardBackground()));

            holder.textViewUserName.setText(getUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    ColorProvider.ColorPrimary(getUserSubAccountType())));

            holder.textViewUserStatus.setText(getUserStatus());
            holder.textViewUserStatus.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUserLastSeen.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewUserLastSeen.setText(getUserLastSeen());
            holder.textViewUserLastSeen.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUserLastSeen.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            if (getUserHasProfilePic() > 0) {
                holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);
                holder.textViewUserOnlineOne.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserOnlineTwo.setVisibility(View.GONE);

                holder.textViewUserOnlineOne.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUserOnlineOne.setTextColor(ContextCompat.getColor(holder.textViewUserOnlineOne.getContext(),
                        R.color.ColorWhite));

                if (getUserOnline() > 0) {
                    holder.textViewUserOnlineOne.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                            R.drawable.circle_user_available));
                } else {
                    holder.textViewUserOnlineOne.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                            R.drawable.circle_user_not_available));
                }

                holder.textViewUserOnlineOne.setText(String.valueOf(""));

                String imageLink = getUserProfilePic();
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

            } else {
                holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);
                holder.textViewUserOnlineOne.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserOnlineTwo.setVisibility(View.VISIBLE);

                holder.textViewUserOnlineTwo.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUserOnlineTwo.setTextColor(ContextCompat.getColor(holder.textViewUserOnlineTwo.getContext(),
                        R.color.ColorWhite));

                if (getUserOnline() > 0) {
                    holder.textViewUserOnlineTwo.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                            R.drawable.circle_user_available));
                } else {
                    holder.textViewUserOnlineTwo.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                            R.drawable.circle_user_not_available));
                }

                holder.textViewUserOnlineTwo.setText(String.valueOf(""));

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setText(getUserAbb());
                holder.textViewUserAbb.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUserAbb.setTextColor(ContextCompat.getColor(holder.textViewUserAbb.getContext(),
                        R.color.ColorWhite));

                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUserAbb.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }
        }

        switch (getHeaderType()) {
            case "fixed":
            case "Fixed":
            case "other":
            case "Other": {
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                        launchNewIntent.putExtra("has_contact_id", 1);
                        launchNewIntent.putExtra("contact_id", getContactId());
                        launchNewIntent.putExtra("has_chat", getHasChat());
                        launchNewIntent.putExtra("chat_id", getChatId());
                        launchNewIntent.putExtra("chat_room", getChatRoom());
                        launchNewIntent.putExtra("user_name", getUserName());
                        launchNewIntent.putExtra("user_email", getUserEmail());
                        launchNewIntent.putExtra("user_status", getUserStatus());
                        launchNewIntent.putExtra("user_abb", getUserAbb());
                        launchNewIntent.putExtra("user_has_image", getUserHasProfilePic());
                        launchNewIntent.putExtra("user_image_link", getUserProfilePic());
                        launchNewIntent.putExtra("user_online", getUserOnline());
                        launchNewIntent.putExtra("user_last_seen", getUserLastSeen());
                        launchNewIntent.putExtra("user_prime_id", getUserPrimeId());
                        launchNewIntent.putExtra("user_account_id", getUserAccountId());
                        launchNewIntent.putExtra("user_sub_account_type", getUserSubAccountType());

                        Log.d(TAG, "has_contact_id" + 1);
                        Log.d(TAG, "contact_id is " + getContactId());
                        Log.d(TAG, "has_chat is " + getHasChat());
                        Log.d(TAG, "chat_id is " + getChatId());
                        Log.d(TAG, "chat_room is " + getChatRoom());
                        Log.d(TAG, "user_name is " + getUserName());
                        Log.d(TAG, "user_email is " + getUserEmail());
                        Log.d(TAG, "user_status is " + getUserStatus());
                        Log.d(TAG, "user_abb is " + getUserAbb());
                        Log.d(TAG, "user_has_image is " + getUserHasProfilePic());
                        Log.d(TAG, "user_image_link is " + getUserProfilePic());
                        Log.d(TAG, "user_online is " + getUserOnline());
                        Log.d(TAG, "user_last_seen is " + getUserLastSeen());
                        Log.d(TAG, "headerType is " + getHeaderType());
                        Log.d(TAG, "user_prime_id is " + String.valueOf(getUserPrimeId()));
                        Log.d(TAG, "user_account_id is " + String.valueOf(getUserAccountId()));
                        Log.d(TAG, "user_sub_account_type is " + getUserSubAccountType());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }
            break;

            case "requests":
            case "Requests": {
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                        launchNewIntent.putExtra("has_contact_id", 0);
                        launchNewIntent.putExtra("contact_request_id", getContactRequestId());
                        launchNewIntent.putExtra("has_chat", getHasChat());
                        launchNewIntent.putExtra("chat_id", getChatId());
                        launchNewIntent.putExtra("chat_room", getChatRoom());
                        launchNewIntent.putExtra("user_name", getUserName());
                        launchNewIntent.putExtra("user_email", getUserEmail());
                        launchNewIntent.putExtra("user_status", getUserStatus());
                        launchNewIntent.putExtra("user_abb", getUserAbb());
                        launchNewIntent.putExtra("user_has_image", getUserHasProfilePic());
                        launchNewIntent.putExtra("user_image_link", getUserProfilePic());
                        launchNewIntent.putExtra("user_online", getUserOnline());
                        launchNewIntent.putExtra("user_last_seen", getUserLastSeen());
                        launchNewIntent.putExtra("user_prime_id", getUserPrimeId());
                        launchNewIntent.putExtra("user_account_id", getUserAccountId());
                        launchNewIntent.putExtra("user_sub_account_type", getUserSubAccountType());

                        Log.d(TAG, "has_contact_id" + 0);
                        Log.d(TAG, "contact_request_id is " + getContactRequestId());
                        Log.d(TAG, "has_chat is " + getHasChat());
                        Log.d(TAG, "chat_id is " + getChatId());
                        Log.d(TAG, "chat_room is " + getChatRoom());
                        Log.d(TAG, "user_name is " + getUserName());
                        Log.d(TAG, "user_email is " + getUserEmail());
                        Log.d(TAG, "user_status is " + getUserStatus());
                        Log.d(TAG, "user_abb is " + getUserAbb());
                        Log.d(TAG, "user_has_image is " + getUserHasProfilePic());
                        Log.d(TAG, "user_image_link is " + getUserProfilePic());
                        Log.d(TAG, "user_online is " + getUserOnline());
                        Log.d(TAG, "user_last_seen is " + getUserLastSeen());
                        Log.d(TAG, "headerType is " + getHeaderType());
                        Log.d(TAG, "user_prime_id is " + String.valueOf(getUserPrimeId()));
                        Log.d(TAG, "user_account_id is " + String.valueOf(getUserAccountId()));
                        Log.d(TAG, "user_sub_account_type is " + getUserSubAccountType());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }
            break;
        }
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String userEmail = "";
        String name = "";
        String userAccountType = "";

        if (getUserEmail() != null) {
            userEmail = getUserEmail();
            Log.v(TAG, "filter called! " + getUserEmail().toLowerCase().trim().contains(constraint));
        }
        if (getUserName() != null) {
            name = getUserName();
            Log.v(TAG, "filter called! " + getUserName().toLowerCase().trim().contains(constraint));
        }
        if (getUserSubAccountType() != null) {
            userAccountType = getUserSubAccountType();
            Log.v(TAG, "filter called! " + getUserSubAccountType().toLowerCase().trim().contains(constraint));
        }
        return (getUserEmail() != null && userEmail.toLowerCase().trim().contains(constraint)) ||
                (getUserName() != null && name.toLowerCase().trim().contains(constraint)) ||
                (getUserSubAccountType() != null && userAccountType.toLowerCase().trim().contains(constraint));
        // || (String.valueOf(getUserOnline()) != null && userOnline.toLowerCase().trim().contains(constraint)));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewUserName, textViewUserStatus, textViewUserLastSeen, textViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private LinearLayout linearLayoutContactRootLayout;
        private RelativeLayout relativeLayoutImageViewUserPic, relativeLayoutOuterTextViewUserAbb, relativeLayoutInnerTextViewUserAbb;
        private LinearLayout linearLayoutLayoutImageMain;
        private TextView textViewUserOnlineOne, textViewUserOnlineTwo;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter); // contact_root_layout
            this.linearLayoutContactRootLayout = (LinearLayout) view.findViewById(R.id.root_layout_linear_layout);

            this.linearLayoutLayoutImageMain = (LinearLayout) view.findViewById(R.id.linear_layout_main);

            this.relativeLayoutImageViewUserPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_user_pic);
            this.circleImageViewUserPic = (CircleImageView) view.findViewById(R.id.image_view_user_pic);

            this.relativeLayoutOuterTextViewUserAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_user_abb);
            this.relativeLayoutInnerTextViewUserAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = (TextView) view.findViewById(R.id.text_view_user_abb);

            this.textViewUserOnlineOne = (TextView) view.findViewById(R.id.text_view_user_online_one);
            this.textViewUserOnlineTwo = (TextView) view.findViewById(R.id.text_view_user_online_two);

            this.textViewUserName = (TextView) view.findViewById(R.id.text_view_user_name);
            this.textViewUserLastSeen = (TextView) view.findViewById(R.id.text_view_user_last_seen);

            this.textViewUserStatus = (TextView) view.findViewById(R.id.text_view_user_status);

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
        return "ContactsSubItem[" + super.toString() + "]";
    }

}